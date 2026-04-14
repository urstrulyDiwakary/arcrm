package com.arcrm.service.impl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.arcrm.model.AuditLog;
import com.arcrm.model.CallRecordDataEntity;
import com.arcrm.model.Lead;
import com.arcrm.model.Report;
import com.arcrm.model.Task;
import com.arcrm.model.User;
import com.arcrm.repository.ReportRepository;
import com.arcrm.repository.UserRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Tuple;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Order;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Selection;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class ReportService {
	@Autowired
	private ReportRepository reportRepository;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private EntityManager entityManager;

	// Add methods to handle report-related operations
	// For example, you can add methods to create, update, delete, and retrieve
	// reports
	// Example method to get all reports
	public List<Report> getAllReports() {
		return reportRepository.findAll();
	}

	// Example method to get a report by ID
	public Report getReportById(Long reportId) {
		return reportRepository.findById(reportId).orElse(null);
	}

	// Example method to create a new report
	public Report createReport(Report report) {
		return reportRepository.save(report);
	}

	// Example method to update an existing report
	public Report updateReport(Long reportId, Report report) {
		Report existingReport = reportRepository.findById(reportId).orElse(null);
		if (existingReport != null) {
			if (report.getReportName() != null && !report.getReportName().isEmpty()) {
				existingReport.setReportName(report.getReportName());
			}
			if (report.getReportDescription() != null && !report.getReportDescription().isEmpty()) {
				existingReport.setReportDescription(report.getReportDescription());
			}
			if (report.getFieldSelection() != null && !report.getFieldSelection().isEmpty()) {
				existingReport.setFieldSelection(report.getFieldSelection());
			}
			if (report.getFilters() != null && !report.getFilters().isEmpty()) {
				existingReport.setFilters(report.getFilters());
			}
			if (report.getFilterCriteria() != null && !report.getFilterCriteria().isEmpty()) {
				existingReport.setFilterCriteria(report.getFilterCriteria());
			}
			if (report.getGroupSelection() != null && !report.getGroupSelection().isEmpty()) {
				existingReport.setGroupSelection(report.getGroupSelection());
			}
			// Save the updated report back to the database
			return reportRepository.save(existingReport);
		}
		return null;
	}

	public List<Report> getReportsByUserId(String userId) {
		return reportRepository.findByCreatedBy(userId);
	}

	public ResponseEntity<?> generateReport(Long reportId, String entityName, Long drillDownSize,Map<String, Object> params) {
		Report report = reportRepository.findById(reportId).orElse(null);
		return generateReport(report, params, entityName, drillDownSize);
	}

	public ResponseEntity<?> generateReportNormal(Long reportId, String entityName, Map<String, Object > params,
			Integer page, Integer size, Integer groupSize) {
		Report report = reportRepository.findById(reportId).orElse(null);
		return generateReportNormal(report, params, page, size, groupSize, entityName);
	}

	public ResponseEntity<?> generateReport(Report report, Map<String, Object> params, String entityName, Long drillDownSize) {
		try {

			// Parse filters and field selection from JSON strings
			ObjectMapper objectMapper = new ObjectMapper();
			Map<String, Object> filters = objectMapper.readValue(report.getFilterCriteria(),
					new TypeReference<Map<String, Object>>() {
					});
			Map<String, List<Map<String, String>>> fieldSelection = objectMapper.readValue(report.getFieldSelection(),
					new TypeReference<Map<String, List<Map<String, String>>>>() {
					});
			int rowIndex = drillDownSize.intValue();

			// Build the query
			CriteriaBuilder cb = entityManager.getCriteriaBuilder();
			CriteriaQuery<Object[]> cq = cb.createQuery(Object[].class);
			Root<?> root = null;

			switch (entityName) {
				case "lead":
					root = cq.from(Lead.class);
					break;
				case "callHistory":
					root = cq.from(CallRecordDataEntity.class);
					break;
				case "task":
					root = cq.from(Task.class);
					break;
				default:
					throw new IllegalArgumentException("Invalid entity name: " + entityName);
			}
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd['T'HH:mm]");

			// Apply filters (similar to advanced search)
			List<Predicate> predicates = new ArrayList<>();
			for (int i=0;i < ((List<Map<String,String>>)filters.get("criteriaList")).size();i++ ) {
				Map<String, String> filter = ((List<Map<String,String>>)filters.get("criteriaList")).get(i);
				String field = filter.get("fieldId");
				String value = filter.get("value");
				String operation = filter.get("operator");
				boolean isJsonPath = field.contains("ExtnAttr");
				String jsonField = isJsonPath ? field.substring(field.lastIndexOf(".") + 1) : null;
				if (isJsonPath) {
					field = field.substring(0, field.lastIndexOf("."));
				}
				Path<?> path = getPath(root, field);
				if (path == null)
					continue;

				try {
					Predicate predicate = null;
					if ("date".equalsIgnoreCase(operation) || "dateTime".equalsIgnoreCase(operation)) {
						predicate = getDatePredicate(cb, path, value, formatter, jsonField);
					} else {
						predicate = getOtherPredicate(cb, path, operation, value, jsonField);
					}

					if (predicate != null) {
						if (i != 0) {
							String conjunction = ((List<String>)params.get("operations")).get(i - 1);

							if ("and".equalsIgnoreCase(conjunction) && !predicates.isEmpty()) {
								Predicate lastPredicate = predicates.remove(predicates.size() - 1);
								predicates.add(cb.and(lastPredicate, predicate));
							} else if ("or".equalsIgnoreCase(conjunction) && !predicates.isEmpty()) {
								Predicate lastPredicate = predicates.remove(predicates.size() - 1);
								predicates.add(cb.or(lastPredicate, predicate));
							} else {
								predicates.add(predicate);
							}
						} else {
							predicates.add(predicate);
						}
					}
				} catch (Exception e) {
					log.error("Error processing field: " + field, e);
				}
			}

			for (int i=0;i < ((List<Map<String,String>>)params.get("criteriaList")).size();i++ ) {
				Map<String, String> filter = ((List<Map<String,String>>)params.get("criteriaList")).get(i);
				String field = filter.get("fieldId");
				String value = filter.get("value");
				String operation = filter.get("operator");
				Path<?> path = getPath(root, field);
				boolean isJsonPath = field.contains("ExtnAttr");
				String jsonField = isJsonPath ? field.substring(field.lastIndexOf(".") + 1) : null;
				if (isJsonPath) {
					field = field.substring(0, field.lastIndexOf("."));
				}
				if (path == null)
					continue;

				try {
					Predicate predicate = null;
					if ("date".equalsIgnoreCase(operation) || "dateTime".equalsIgnoreCase(operation)) {
						predicate = getDatePredicate(cb, path, value, formatter, jsonField);
					} else {
						predicate = getOtherPredicate(cb, path, operation, value, jsonField);
					}

					if (predicate != null) {
						if (i != 0) {
							String conjunction = ((List<String>)params.get("operations")).get(i - 1);

							if ("and".equalsIgnoreCase(conjunction) && !predicates.isEmpty()) {
								Predicate lastPredicate = predicates.remove(predicates.size() - 1);
								predicates.add(cb.and(lastPredicate, predicate));
							} else if ("or".equalsIgnoreCase(conjunction) && !predicates.isEmpty()) {
								Predicate lastPredicate = predicates.remove(predicates.size() - 1);
								predicates.add(cb.or(lastPredicate, predicate));
							} else {
								predicates.add(predicate);
							}
						} else {
							predicates.add(predicate);
						}
					}
				} catch (Exception e) {
					log.error("Error processing field: " + field, e);
				}
			}

			Predicate predicate = getAuthorityPredicate(root, cb, entityName);
			if (predicate != null) {
				predicates.add(predicate);
			}
			if (!predicates.isEmpty()) {
				cq.where(cb.and(predicates.toArray(new Predicate[0])));
			}

			// Group by rows and columns
			List<Expression<?>> groupByExpressions = new ArrayList<>();
			// for (Map<String, String> row : fieldSelection.get("row")) {
			groupByExpressions.add(getGroupingExpression(cb, getPath(root, fieldSelection.get("row").get(rowIndex).get("fieldId"))));
			// }
			for (Map<String, String> column : fieldSelection.get("column")) {
				groupByExpressions.add(getGroupingExpression(cb, getPath(root, column.get("fieldId"))));
			}
			cq.groupBy(groupByExpressions);

			// Select fields and apply aggregation
			List<Selection<?>> selections = new ArrayList<>();
			// for (Map<String, String> row : fieldSelection.get("row")) {
			// selections.add(getPath(root, row.get("fieldId")));
			// }
			selections.add(getGroupingExpression(cb, getPath(root, fieldSelection.get("row").get(rowIndex).get("fieldId"))));
			for (Map<String, String> column : fieldSelection.get("column")) {
				selections.add(getGroupingExpression(cb, getPath(root, column.get("fieldId"))));
			}
			for (Map<String, String> data : fieldSelection.get("data")) {
				String fieldId = data.get("fieldId");
				String aggregationType = data.get("aggregationType");
				Path<?> path = getPath(root, fieldId);

				Class<?> javaType = path.getJavaType();

				if ("Count".equalsIgnoreCase(aggregationType)) {
					selections.add(cb.count(path));
				} else if (Boolean.class.equals(javaType) || boolean.class.equals(javaType)) {
					// Custom boolean to integer conversion for aggregation
					Expression<Integer> numericBoolean = cb.<Integer>selectCase()
							.when(cb.isTrue(path.as(Boolean.class)), 1)
							.otherwise(0);

					if ("Sum".equalsIgnoreCase(aggregationType)) {
						selections.add(cb.sum(numericBoolean));
					} else if ("Avg".equalsIgnoreCase(aggregationType)) {
						selections.add(cb.avg(numericBoolean));
					} else if ("Max".equalsIgnoreCase(aggregationType)) {
						selections.add(cb.max(numericBoolean));
					} else if ("Min".equalsIgnoreCase(aggregationType)) {
						selections.add(cb.min(numericBoolean));
					}
				} else if (Number.class.isAssignableFrom(javaType)) {
					// For numeric fields
					Expression<BigDecimal> numericPath = path.as(BigDecimal.class);

					if ("Sum".equalsIgnoreCase(aggregationType)) {
						selections.add(cb.sum(numericPath));
					} else if ("Avg".equalsIgnoreCase(aggregationType)) {
						selections.add(cb.avg(numericPath));
					} else if ("Max".equalsIgnoreCase(aggregationType)) {
						selections.add(cb.max(numericPath));
					} else if ("Min".equalsIgnoreCase(aggregationType)) {
						selections.add(cb.min(numericPath));
					}
				}
			}
			cq.multiselect(selections);

			// Execute the query
			List<Object[]> results = entityManager.createQuery(cq).getResultList();

			// Prepare the response
			List<Map<String, Object>> response = new ArrayList<>();
            for (Object[] result : results) {
				Map<String, Object> row = new HashMap<>();
				int index = 0;

				// for (Map<String, String> rowField : fieldSelection.get("row")) {
				if (index == 0)
					row.put(fieldSelection.get("row").get(rowIndex).get("fieldName"), result[index++]);
				// }
				for (Map<String, String> columnField : fieldSelection.get("column")) {
					row.put(columnField.get("fieldName"), result[index++]);
				}
				for (Map<String, String> dataField : fieldSelection.get("data")) {
					row.put(dataField.get("fieldName"), result[index++]);
				}
				response.add(row);
			}

			return ResponseEntity.ok(response);
		} catch (Exception e) {
			log.error("Error generating report", e);
			return ResponseEntity.status(500).body("Error generating report: " + e.getMessage());
		}
	}

	public ResponseEntity<?> generateReportNormal(Report report, Map<String, Object> params, Integer page,
			Integer size, Integer groupSize, String entityName) {
		try {
			ObjectMapper objectMapper = new ObjectMapper();
			Map<String, List<Map<String, String>>> fieldSelection = objectMapper.readValue(
					report.getFieldSelection(), new TypeReference<>() {
					});
			List<Map<String, String>> groupSelection = objectMapper.readValue(
					report.getGroupSelection(), new TypeReference<>() {
					});
			Map<String, Object> filters = objectMapper.readValue(
					report.getFilterCriteria(), new TypeReference<>() {
					});
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd['T'HH:mm]");

			CriteriaBuilder cb = entityManager.getCriteriaBuilder();

			// Step 1: Get all distinct group keys
			CriteriaQuery<Tuple> groupQuery = cb.createTupleQuery();

			Root<?> groupRoot;
			switch (entityName) {
				case "lead":
					groupRoot = groupQuery.from(Lead.class);
					break;
				case "callHistory":
					groupRoot = groupQuery.from(CallRecordDataEntity.class);
					break;
				case "task":
					groupRoot = groupQuery.from(Task.class);
					break;
				default:
					throw new IllegalArgumentException("Invalid entity name: " + entityName);
			}

			List<Expression<?>> groupByExprs = groupSelection.stream()
					.map(g -> getGroupingExpression(cb, getPath(groupRoot, g.get("fieldId"))))
					.collect(Collectors.toList());

			groupQuery.multiselect(groupByExprs.toArray(new Expression<?>[0]));
			groupQuery.groupBy(groupByExprs);
			List<Tuple> allGroups = entityManager.createQuery(groupQuery).getResultList();

			int totalGroups = allGroups.size();
			int totalPages = (int) Math.ceil((double) totalGroups / groupSize);

			// Step 2: Get current page groups
			List<Tuple> currentGroupTuples = allGroups.stream()
					.skip((long) page * groupSize)
					.limit(groupSize)
					.collect(Collectors.toList());

			List<List<Object>> groupKeyValues = currentGroupTuples.stream()
					.map(t -> {
						List<Object> keys = new ArrayList<>();
						for (int i = 0; i < groupSelection.size(); i++) {
							keys.add(t.get(i));
						}
						return keys;
					}).collect(Collectors.toList());

			// Step 3: Build main data query
			CriteriaQuery<Object[]> cq = cb.createQuery(Object[].class);
			Root<?> root = null;
			switch (entityName) {
				case "lead":
					root = cq.from(Lead.class);
					break;
				case "callHistory":
					root = cq.from(CallRecordDataEntity.class);
					break;
				case "task":
					root = cq.from(Task.class);
					break;
				default:
					throw new IllegalArgumentException("Invalid entity name: " + entityName);
			}
			List<Predicate> predicates = new ArrayList<>();

			// Filters
			if (params != null) {
				filters.putAll(params);
			}

			for (int i=0;i < ((List<Map<String,String>>)filters.get("criteriaList")).size();i++ ) {
				Map<String, String> filter = ((List<Map<String,String>>)filters.get("criteriaList")).get(i);
				String field = filter.get("fieldId");
				String value = filter.get("value");
				String operation = filter.get("operator");
				boolean isJsonPath = field.contains("ExtnAttr");
				String jsonField = isJsonPath ? field.substring(field.lastIndexOf(".") + 1) : null;
				if (isJsonPath) {
					field = field.substring(0, field.lastIndexOf("."));
				}
				Path<?> path = getPath(root, field);
				if (path == null)
					continue;

				Predicate predicate = switch (operation.toLowerCase()) {
					case "date", "datetime" -> getDatePredicate(cb, path, value, formatter, jsonField);
					default -> getOtherPredicate(cb, path, operation, value, jsonField);
				};
				if (predicate != null)
					if (i != 0) {
						String conjunction = ((List<String>)params.get("operations")).get(i - 1);

						if ("and".equalsIgnoreCase(conjunction) && !predicates.isEmpty()) {
							Predicate lastPredicate = predicates.remove(predicates.size() - 1);
							predicates.add(cb.and(lastPredicate, predicate));
						} else if ("or".equalsIgnoreCase(conjunction) && !predicates.isEmpty()) {
							Predicate lastPredicate = predicates.remove(predicates.size() - 1);
							predicates.add(cb.or(lastPredicate, predicate));
						} else {
							predicates.add(predicate);
						}
					} else {
						predicates.add(predicate);
					}
			}
			Predicate authorityPredicate = getAuthorityPredicate(root, cb, entityName);
			if (authorityPredicate != null) {
				predicates.add(authorityPredicate);
			}

			// Group predicates
			List<Predicate> groupPredicates = new ArrayList<>();
			for (List<Object> keyVals : groupKeyValues) {
				List<Predicate> keyPreds = new ArrayList<>();
				for (int i = 0; i < groupSelection.size(); i++) {
					String fieldId = groupSelection.get(i).get("fieldId");
					boolean isJsonPath = fieldId.contains("ExtnAttr");
					if (isJsonPath) {
						fieldId = fieldId.substring(0, fieldId.lastIndexOf("."));
					}
					Path<?> path = getPath(root, fieldId);
					keyPreds.add(cb.equal(path, keyVals.get(i)));
				}
				groupPredicates.add(cb.and(keyPreds.toArray(new Predicate[0])));
			}

			if (!groupPredicates.isEmpty()) {
				predicates.add(cb.or(groupPredicates.toArray(new Predicate[0])));
			}

			if (!predicates.isEmpty()) {
				cq.where(cb.and(predicates.toArray(new Predicate[0])));
			}

			// Select fields
			List<Selection<?>> selections = new ArrayList<>();
			for (Map<String, String> field : fieldSelection.get("row")) {
				String fieldId = field.get("fieldId");
				boolean isJsonPath = fieldId.contains("ExtnAttr");
				if (isJsonPath) {
					fieldId = fieldId.substring(0, fieldId.lastIndexOf("."));
				}
				selections.add(getPath(root, fieldId));
			}
			for (Map<String, String> column : groupSelection) {
				String fieldId = column.get("fieldId");
				boolean isJsonPath = fieldId.contains("ExtnAttr");
				if (isJsonPath) {
					fieldId = fieldId.substring(0, fieldId.lastIndexOf("."));
				}
				selections.add(getPath(root, fieldId));
			}
			cq.multiselect(selections);

			// Sorting
			List<Order> orders = new ArrayList<>();
			for (Map<String, String> field : fieldSelection.get("row")) {
				String orderBy = field.get("orderBy");
				String fieldId = field.get("fieldId");
				boolean isJsonPath = fieldId.contains("ExtnAttr");
				if (isJsonPath) {
					fieldId = fieldId.substring(0, fieldId.lastIndexOf("."));
				}
				Path<?> path = getPath(root, fieldId);
				if ("Asc".equalsIgnoreCase(orderBy)) {
					orders.add(cb.asc(path));
				} else if ("Desc".equalsIgnoreCase(orderBy)) {
					orders.add(cb.desc(path));
				}
			}
			for (Map<String, String> group : groupSelection) {
				String orderBy = group.get("orderBySelect");
				String fieldId = group.get("fieldId");
				boolean isJsonPath = fieldId.contains("ExtnAttr");
				if (isJsonPath) {
					fieldId = fieldId.substring(0, fieldId.lastIndexOf("."));
				}
				Path<?> path = getPath(root, fieldId);
				if ("Asc".equalsIgnoreCase(orderBy)) {
					orders.add(cb.asc(path));
				} else if ("Desc".equalsIgnoreCase(orderBy)) {
					orders.add(cb.desc(path));
				}
			}
			cq.orderBy(orders);

			List<Object[]> results = entityManager.createQuery(cq).getResultList();

			// Step 4: Process result and group by key
			Map<String, Map<String, Object>> groupedData = new LinkedHashMap<>();

			for (Object[] rowData : results) {
				int index = 0;

				Map<String, Object> rowDataMap = new HashMap<>();
				for (Map<String, String> field : fieldSelection.get("row")) {
					String fieldId = field.get("fieldId");
					boolean isJsonPath = fieldId.contains("ExtnAttr");
					if (isJsonPath) {
						fieldId = fieldId.substring(fieldId.lastIndexOf(".") + 1);
						rowDataMap.put(field.get("fieldName"), ((Map<String, Object>) rowData[index++]).get(fieldId));
					} else {
						rowDataMap.put(field.get("fieldName"), rowData[index++]);
					}
				}

				StringBuilder groupKeyBuilder = new StringBuilder();
				Map<String, Object> groupValues = new LinkedHashMap<>();
				for (Map<String, String> group : groupSelection) {
					Object value = rowData[index++];
					if (group.get("fieldId").contains("ExtnAttr")) {
						String fieldId = group.get("fieldId").substring(group.get("fieldId").lastIndexOf(".") + 1);
						value = ((Map<String, Object>) value).get(group.get(fieldId));
					}
					groupValues.put(group.get("fieldName"), value);
					groupKeyBuilder.append(value).append("|");
				}
				String groupKey = groupKeyBuilder.toString();

				if (!groupedData.containsKey(groupKey)) {
					Map<String, Object> groupEntry = new LinkedHashMap<>(groupValues);
					groupEntry.put("rowData", new ArrayList<Map<String, Object>>());
					groupedData.put(groupKey, groupEntry);
				}

				@SuppressWarnings("unchecked")
				List<Map<String, Object>> rowList = (List<Map<String, Object>>) groupedData.get(groupKey)
						.get("rowData");

				// Limit records per group to 'size'
				if (rowList.size() < size) {
					rowList.add(rowDataMap);
				}
			}

			List<Map<String, Object>> response = new ArrayList<>(groupedData.values());

			Map<String, Object> finalResult = new HashMap<>();
			finalResult.put("data", response);
			finalResult.put("currentPage", page);
			finalResult.put("recordsPerGroup", size);
			finalResult.put("groupsPerPage", groupSize);
			finalResult.put("totalGroups", totalGroups);
			finalResult.put("totalPages", totalPages);

			return ResponseEntity.ok(finalResult);
		} catch (Exception e) {
			log.error("Error generating report", e);
			return ResponseEntity.status(500).body("Error generating report: " + e.getMessage());
		}
	}

	public ResponseEntity<?> generateReportUsage(Long reportId, List<Map<String, String>> params, String entityName) {
		try {
			Report report = reportRepository.findById(reportId).orElse(null);
			ObjectMapper objectMapper = new ObjectMapper();
			Map<String, List<Map<String, String>>> fieldSelection = objectMapper.readValue(
					report.getFieldSelection(), new TypeReference<>() {
					});

			List<Map<String, String>> groupSelection = objectMapper.readValue(
					report.getGroupSelection(), new TypeReference<>() {
					});
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd['T'HH:mm]");

			CriteriaBuilder cb = entityManager.getCriteriaBuilder();

			// Query the users table

			List<String> selectedFields = fieldSelection.get("row").stream()
					.map(field -> field.get("fieldId"))
					.filter(fieldId -> fieldId.startsWith("user."))
					.map(fieldId -> fieldId.substring("user.".length()))
					.collect(Collectors.toList());

			log.info("Selected user fields: {}", selectedFields);
			if (!selectedFields.contains("email")) {
				selectedFields.add("email");
			}
			log.info("Final user fields: {}", selectedFields);
			CriteriaQuery<Tuple> userFieldQuery = cb.createTupleQuery();
			Root<User> userRoot = userFieldQuery.from(User.class);

			List<Selection<?>> userSelections = selectedFields.stream()
					.map(field -> userRoot.get(field).alias(field))
					.collect(Collectors.toList());
			log.info("User selections: {}", userSelections);
			userFieldQuery.multiselect(userSelections);

			List<Tuple> userTuples = entityManager.createQuery(userFieldQuery).getResultList();

			// Prepare the response grouped by time categories
			Map<String, List<Map<String, Object>>> groupedData = new LinkedHashMap<>();
			groupedData.put("Today", new ArrayList<>());
			groupedData.put("Yesterday", new ArrayList<>());
			groupedData.put("Last 3 Days", new ArrayList<>());
			groupedData.put("Last 7 Days", new ArrayList<>());
			groupedData.put("More Than 7 Days", new ArrayList<>());

			// Iterate through each user and fetch the latest audit log entry
			for (Tuple user : userTuples) {
				log.info("Processing user: {}", user.get(0));
				CriteriaQuery<Tuple> auditLogQuery = cb.createTupleQuery();
				Root<AuditLog> auditLogRoot = auditLogQuery.from(AuditLog.class);

				List<String> auditSelectedFields = fieldSelection.get("row").stream()
						.map(field -> field.get("fieldId"))
						.filter(fieldId -> fieldId.startsWith("audit."))
						.map(fieldId -> fieldId.substring("audit.".length()))
						.collect(Collectors.toList());

				if (!auditSelectedFields.contains("time")) {
					auditSelectedFields.add("time");
				}

				List<Selection<?>> auditSelections = auditSelectedFields.stream()
						.map(field -> auditLogRoot.get(field).alias(field))
						.collect(Collectors.toList());
				auditLogQuery.multiselect(auditSelections);

				Predicate userPredicate = cb.equal(auditLogRoot.get("user"), user.get("email"));
				auditLogQuery.where(userPredicate);
				auditLogQuery.orderBy(cb.desc(auditLogRoot.get("time")));

				List<Tuple> auditLogs = entityManager.createQuery(auditLogQuery).setMaxResults(1).getResultList();
				if (!auditLogs.isEmpty()) {

					Tuple latestLog = auditLogs.get(0);
					log.info("Latest log : {}", latestLog);
					LocalDateTime logTime = latestLog.get("time", LocalDateTime.class);

					// Determine the time category
					String category;
					if (logTime.toLocalDate().isEqual(LocalDate.now())) {
						category = "Today";
					} else if (logTime.toLocalDate().isEqual(LocalDate.now().minusDays(1))) {
						category = "Yesterday";
					} else if (logTime.isAfter(LocalDateTime.now().minusDays(3))) {
						category = "Last 3 Days";
					} else if (logTime.isAfter(LocalDateTime.now().minusDays(7))) {
						category = "Last 7 Days";
					} else {
						category = "More Than 7 Days";
					}

					// Add the user and their latest log to the appropriate category
					Map<String, Object> userLogData = new HashMap<>();
					Map<String, Object> userData = new HashMap<>();
					for (String field : selectedFields) {
						userData.put(field, user.get(field));
					}
					userLogData.put("user", userData);

					Map<String, Object> logData = new HashMap<>();
					for (String field : auditSelectedFields) {
						logData.put(field, latestLog.get(field));
					}
					userLogData.put("audit", logData);
					groupedData.get(category).add(userLogData);
					log.info("Grouped data for category '{}': {}", category, groupedData);
				} else {
					log.info("No audit logs found for user: {}", user.get("email"));
				}
			}

			// Prepare the final result
			Map<String, Object> finalResult = new HashMap<>();
			finalResult.put("data", groupedData);

			return ResponseEntity.ok(finalResult);
		} catch (Exception e) {
			log.error("Error generating report", e);
			return ResponseEntity.status(500).body("Error generating report: " + e.getMessage());
		}
	}

	private Expression<?> getGroupingExpression(CriteriaBuilder cb, Path<?> path) {
		Class<?> javaType = path.getJavaType();
		if (LocalDateTime.class.equals(javaType) || java.sql.Timestamp.class.equals(javaType)
				|| java.util.Date.class.equals(javaType)) {
			return cb.function("date", LocalDate.class, path);
		}
		return path;
	}

	private Predicate getAuthorityPredicate(Root<?> root, CriteriaBuilder criteriaBuilder, String entityName) {
		String authority = getCurrentUserAuthority();
		User currentUser = userRepository.findByemail(getCurrentUsername());
		switch (entityName) {
			case "lead":
				if (authority.equalsIgnoreCase("EMPLOYEE")) {
					return criteriaBuilder.equal(root.get("leadOwner"), currentUser.getUsername());
				} else if (authority.equalsIgnoreCase("MANAGER")) {
					List<String> reportees = userRepository.findUserNameByManagerName(currentUser.getUsername());
					return root.get("leadOwner").in(reportees);
				}
				break;
			case "callHistory":
				if (authority.equalsIgnoreCase("EMPLOYEE")) {
					return criteriaBuilder.equal(root.get("callerName"), currentUser.getUsername());
				} else if (authority.equalsIgnoreCase("MANAGER")) {
					List<String> reportees = userRepository.findUserNameByManagerName(currentUser.getUsername());
					return root.get("callerName").in(reportees);
				}
				break;
			case "task":
				if (authority.equalsIgnoreCase("EMPLOYEE")) {
					return criteriaBuilder.equal(root.get("assignedTo"), currentUser.getUsername());
				} else if (authority.equalsIgnoreCase("MANAGER")) {
					List<String> reportees = userRepository.findUserNameByManagerName(currentUser.getUsername());
					return root.get("assignedTo").in(reportees);
				}
				break;

			default:
				break;
		}

		return null;
	}

	private Predicate getOtherPredicate(CriteriaBuilder criteriaBuilder, Path<?> path, String operation, String value,
			String jsonField) {
		Predicate predicate = null;
		boolean isJsonPath = jsonField != null;

		Expression<String> jsonPath = isJsonPath
				? criteriaBuilder.function("jsonb_extract_path_text", String.class, path,
						criteriaBuilder.literal(jsonField))
				: path.as(String.class);
		switch (operation) {
			case "equals":
				if (value.contains(",")) {
					if (isJsonPath) {
						predicate = criteriaBuilder.or(Arrays.stream(value.split(","))
								.map(v -> criteriaBuilder.equal(jsonPath, v)).toArray(Predicate[]::new));
					} else {
						String[] parts = value.split(",");
						List<Object> typedValues = Arrays.stream(parts)
								.map(v -> convertValue(path.getJavaType(), v))
								.toList();

						predicate = path.in(typedValues);
					}
				} else {
					predicate = isJsonPath ? criteriaBuilder.equal(jsonPath, value)
							: criteriaBuilder.equal(path, convertValue(path.getJavaType(), value));
					;
				}
				break;

			case "notEquals":
				if (value.contains(",")) {
					if (isJsonPath) {
						predicate = criteriaBuilder.and(Arrays.stream(value.split(","))
								.map(v -> criteriaBuilder.notEqual(jsonPath, v)).toArray(Predicate[]::new));
					} else {
						String[] parts = value.split(",");
						List<Object> typedValues = Arrays.stream(parts)
								.map(v -> convertValue(path.getJavaType(), v))
								.toList();

						predicate = criteriaBuilder.not(path.in(typedValues));
					}
				} else {
					predicate = isJsonPath ? criteriaBuilder.notEqual(jsonPath, value)
							: criteriaBuilder.notEqual(path, convertValue(path.getJavaType(), value));
				}
				break;

			case "like":
			case "contains":
				Predicate[] likePredicates = Arrays.stream(value.split(","))
						.map(v -> criteriaBuilder.like(isJsonPath ? jsonPath : path.as(String.class), "%" + v + "%"))
						.toArray(Predicate[]::new);
				predicate = criteriaBuilder.or(likePredicates);
				break;

			case "noContains":
				Predicate[] notLikePredicates = Arrays.stream(value.split(","))
						.map(v -> criteriaBuilder.notLike(isJsonPath ? jsonPath : path.as(String.class), "%" + v + "%"))
						.toArray(Predicate[]::new);
				predicate = criteriaBuilder.and(notLikePredicates);
				break;

			case "beginsWith":
				Predicate[] beginsWithPredicates = Arrays.stream(value.split(","))
						.map(v -> criteriaBuilder.like(isJsonPath ? jsonPath : path.as(String.class), v + "%"))
						.toArray(Predicate[]::new);
				predicate = criteriaBuilder.or(beginsWithPredicates);
				break;

			case "endsWith":
				Predicate[] endsWithPredicates = Arrays.stream(value.split(","))
						.map(v -> criteriaBuilder.like(isJsonPath ? jsonPath : path.as(String.class), "%" + v))
						.toArray(Predicate[]::new);
				predicate = criteriaBuilder.or(endsWithPredicates);
				break;

			case "isEmpty":
				predicate = isJsonPath ? criteriaBuilder.isNull(jsonPath) : criteriaBuilder.isNull(path);
				break;

			case "isNotEmpty":
				predicate = isJsonPath ? criteriaBuilder.isNotNull(jsonPath) : criteriaBuilder.isNotNull(path);
				break;

			default:
				throw new IllegalArgumentException("Invalid operation: " + operation);
		}
		return predicate;
	}

	private Path<?> getPath(Root<?> root, String key) {
		String[] parts = key.split("\\.");
		Path<?> path = root;
		for (String part : parts) {
			path = path.get(part);
			log.info("Path: " + path.getAlias() + " - " + path);
		}
		return path;
	}

	private Predicate getDatePredicate(CriteriaBuilder criteriaBuilder, Path<?> path,
			String value, DateTimeFormatter formatter, String jsonField) {
		Predicate predicate = null;

		Expression<String> jsonPath = null;
		if (jsonField != null) {
			jsonPath = criteriaBuilder.function("jsonb_extract_path_text", String.class, path,
					criteriaBuilder.literal(jsonField));
		}

		switch (value) {
			case "Today":
				predicate = criteriaBuilder.between(
						jsonField != null ? jsonPath.as(LocalDateTime.class) : path.as(LocalDateTime.class),
						LocalDateTime.now().toLocalDate().atStartOfDay(),
						LocalDateTime.now().toLocalDate().atTime(23, 59, 59));
				break;
			case "Yesterday":
				predicate = criteriaBuilder.between(
						jsonField != null ? jsonPath.as(LocalDateTime.class) : path.as(LocalDateTime.class),
						LocalDateTime.now().minusDays(1).toLocalDate().atStartOfDay(),
						LocalDateTime.now().minusDays(1).toLocalDate().atTime(23, 59, 59));
				break;
			case "Tomorrow":
				predicate = criteriaBuilder.between(
						jsonField != null ? jsonPath.as(LocalDateTime.class) : path.as(LocalDateTime.class),
						LocalDateTime.now().plusDays(1).toLocalDate().atStartOfDay(),
						LocalDateTime.now().plusDays(1).toLocalDate().atTime(23, 59, 59));
				break;
			case "Last_7_Days":
				predicate = criteriaBuilder.between(
						jsonField != null ? jsonPath.as(LocalDateTime.class) : path.as(LocalDateTime.class),
						LocalDateTime.now().minusDays(7),
						LocalDateTime.now());
				break;
			case "Next_7_Days":
				predicate = criteriaBuilder.between(
						jsonField != null ? jsonPath.as(LocalDateTime.class) : path.as(LocalDateTime.class),
						LocalDateTime.now(),
						LocalDateTime.now().plusDays(7));
				break;
			case "Last_30_Days":
				predicate = criteriaBuilder.between(
						jsonField != null ? jsonPath.as(LocalDateTime.class) : path.as(LocalDateTime.class),
						LocalDateTime.now().minusDays(30),
						LocalDateTime.now());
				break;
			case "Next_30_Days":
				predicate = criteriaBuilder.between(
						jsonField != null ? jsonPath.as(LocalDateTime.class) : path.as(LocalDateTime.class),
						LocalDateTime.now(),
						LocalDateTime.now().plusDays(30));
				break;
			case "Last_60_Days":
				predicate = criteriaBuilder.between(
						jsonField != null ? jsonPath.as(LocalDateTime.class) : path.as(LocalDateTime.class),
						LocalDateTime.now().minusDays(60),
						LocalDateTime.now());
				break;
			case "Next_60_Days":
				predicate = criteriaBuilder.between(
						jsonField != null ? jsonPath.as(LocalDateTime.class) : path.as(LocalDateTime.class),
						LocalDateTime.now(),
						LocalDateTime.now().plusDays(60));
				break;
			case "Last_90_Days":
				predicate = criteriaBuilder.between(
						jsonField != null ? jsonPath.as(LocalDateTime.class) : path.as(LocalDateTime.class),
						LocalDateTime.now().minusDays(90),
						LocalDateTime.now());
				break;
			case "Next_90_Days":
				predicate = criteriaBuilder.between(
						jsonField != null ? jsonPath.as(LocalDateTime.class) : path.as(LocalDateTime.class),
						LocalDateTime.now(),
						LocalDateTime.now().plusDays(90));
				break;
			case "Current_Week":
				predicate = criteriaBuilder.between(
						jsonField != null ? jsonPath.as(LocalDateTime.class) : path.as(LocalDateTime.class),
						LocalDateTime.now().with(java.time.DayOfWeek.MONDAY).toLocalDate().atStartOfDay(),
						LocalDateTime.now().with(java.time.DayOfWeek.SUNDAY).toLocalDate().atTime(23, 59, 59));
				break;
			case "Last_Week":
				predicate = criteriaBuilder.between(
						jsonField != null ? jsonPath.as(LocalDateTime.class) : path.as(LocalDateTime.class),
						LocalDateTime.now().minusWeeks(1).with(java.time.DayOfWeek.MONDAY).toLocalDate().atStartOfDay(),
						LocalDateTime.now().minusWeeks(1).with(java.time.DayOfWeek.SUNDAY).toLocalDate().atTime(23, 59,
								59));
				break;
			case "Next_Week":
				predicate = criteriaBuilder.between(
						jsonField != null ? jsonPath.as(LocalDateTime.class) : path.as(LocalDateTime.class),
						LocalDateTime.now().plusWeeks(1).with(java.time.DayOfWeek.MONDAY).toLocalDate().atStartOfDay(),
						LocalDateTime.now().plusWeeks(1).with(java.time.DayOfWeek.SUNDAY).toLocalDate().atTime(23, 59,
								59));
				break;
			case "Last_Month":
				predicate = criteriaBuilder.between(
						jsonField != null ? jsonPath.as(LocalDateTime.class) : path.as(LocalDateTime.class),
						LocalDateTime.now().minusMonths(1).withDayOfMonth(1).toLocalDate().atStartOfDay(),
						LocalDateTime.now().minusMonths(1)
								.withDayOfMonth(LocalDateTime.now().minusMonths(1).toLocalDate().lengthOfMonth())
								.toLocalDate().atTime(23, 59, 59));
				break;
			case "Current_Month":
				predicate = criteriaBuilder.between(
						jsonField != null ? jsonPath.as(LocalDateTime.class) : path.as(LocalDateTime.class),
						LocalDateTime.now().withDayOfMonth(1).toLocalDate().atStartOfDay(),
						LocalDateTime.now().withDayOfMonth(LocalDateTime.now().toLocalDate().lengthOfMonth())
								.toLocalDate().atTime(23, 59, 59));
				break;
			case "Next_Month":
				predicate = criteriaBuilder.between(
						jsonField != null ? jsonPath.as(LocalDateTime.class) : path.as(LocalDateTime.class),
						LocalDateTime.now().plusMonths(1).withDayOfMonth(1).toLocalDate().atStartOfDay(),
						LocalDateTime.now().plusMonths(1)
								.withDayOfMonth(LocalDateTime.now().plusMonths(1).toLocalDate().lengthOfMonth())
								.toLocalDate().atTime(23, 59, 59));
				break;
			case "Current_Year":
				predicate = criteriaBuilder.between(
						jsonField != null ? jsonPath.as(LocalDateTime.class) : path.as(LocalDateTime.class),
						LocalDateTime.now().withDayOfYear(1).toLocalDate().atStartOfDay(),
						LocalDateTime.now().withDayOfYear(LocalDateTime.now().toLocalDate().lengthOfYear())
								.toLocalDate().atTime(23, 59, 59));
				break;
			case "Last_Year":
				predicate = criteriaBuilder.between(
						jsonField != null ? jsonPath.as(LocalDateTime.class) : path.as(LocalDateTime.class),
						LocalDateTime.now().minusYears(1).withDayOfYear(1).toLocalDate().atStartOfDay(),
						LocalDateTime.now().minusYears(1)
								.withDayOfYear(LocalDateTime.now().minusYears(1).toLocalDate().lengthOfYear())
								.toLocalDate().atTime(23, 59, 59));
				break;
			case "Next_Year":
				predicate = criteriaBuilder.between(
						jsonField != null ? jsonPath.as(LocalDateTime.class) : path.as(LocalDateTime.class),
						LocalDateTime.now().plusYears(1).withDayOfYear(1).toLocalDate().atStartOfDay(),
						LocalDateTime.now().plusYears(1)
								.withDayOfYear(LocalDateTime.now().plusYears(1).toLocalDate().lengthOfYear())
								.toLocalDate().atTime(23, 59, 59));
				break;
			case "1_Quarter":
				predicate = criteriaBuilder.between(
						jsonField != null ? jsonPath.as(LocalDateTime.class) : path.as(LocalDateTime.class),
						LocalDateTime.now().withMonth(1).withDayOfMonth(1).toLocalDate().atStartOfDay(),
						LocalDateTime.now().withMonth(3).withDayOfMonth(31).toLocalDate().atTime(23, 59, 59));
				break;
			case "2_Quarter":
				predicate = criteriaBuilder.between(
						jsonField != null ? jsonPath.as(LocalDateTime.class) : path.as(LocalDateTime.class),
						LocalDateTime.now().withMonth(4).withDayOfMonth(1).toLocalDate().atStartOfDay(),
						LocalDateTime.now().withMonth(6).withDayOfMonth(30).toLocalDate().atTime(23, 59, 59));
				break;
			case "3_Quarter":
				predicate = criteriaBuilder.between(
						jsonField != null ? jsonPath.as(LocalDateTime.class) : path.as(LocalDateTime.class),
						LocalDateTime.now().withMonth(7).withDayOfMonth(1).toLocalDate().atStartOfDay(),
						LocalDateTime.now().withMonth(9).withDayOfMonth(30).toLocalDate().atTime(23, 59, 59));
				break;
			case "4_Quarter":
				predicate = criteriaBuilder.between(
						jsonField != null ? jsonPath.as(LocalDateTime.class) : path.as(LocalDateTime.class),
						LocalDateTime.now().withMonth(10).withDayOfMonth(1).toLocalDate().atStartOfDay(),
						LocalDateTime.now().withMonth(12).withDayOfMonth(31).toLocalDate().atTime(23, 59, 59));
				break;
			case "Last_Quarter":
				LocalDateTime lastQuarterStart = LocalDateTime.now().minusMonths(3).withDayOfMonth(1)
						.withMonth(((LocalDateTime.now().getMonthValue() - 1) / 3) * 3 + 1);
				LocalDateTime lastQuarterEnd = lastQuarterStart.plusMonths(2)
						.withDayOfMonth(lastQuarterStart.plusMonths(2).toLocalDate().lengthOfMonth());
				predicate = criteriaBuilder.between(
						jsonField != null ? jsonPath.as(LocalDateTime.class) : path.as(LocalDateTime.class),
						lastQuarterStart.toLocalDate().atStartOfDay(),
						lastQuarterEnd.toLocalDate().atTime(23, 59, 59));
				break;
			case "Current_Quarter":
				LocalDateTime currentQuarterStart = LocalDateTime.now().withDayOfMonth(1)
						.withMonth(((LocalDateTime.now().getMonthValue() - 1) / 3) * 3 + 1);
				LocalDateTime currentQuarterEnd = currentQuarterStart.plusMonths(2)
						.withDayOfMonth(currentQuarterStart.plusMonths(2).toLocalDate().lengthOfMonth());
				predicate = criteriaBuilder.between(
						jsonField != null ? jsonPath.as(LocalDateTime.class) : path.as(LocalDateTime.class),
						currentQuarterStart.toLocalDate().atStartOfDay(),
						currentQuarterEnd.toLocalDate().atTime(23, 59, 59));
				break;
			case "Next_Quarter":
				LocalDateTime nextQuarterStart = LocalDateTime.now().plusMonths(3).withDayOfMonth(1)
						.withMonth(((LocalDateTime.now().getMonthValue() - 1) / 3) * 3 + 1);
				LocalDateTime nextQuarterEnd = nextQuarterStart.plusMonths(2)
						.withDayOfMonth(nextQuarterStart.plusMonths(2).toLocalDate().lengthOfMonth());
				predicate = criteriaBuilder.between(
						jsonField != null ? jsonPath.as(LocalDateTime.class) : path.as(LocalDateTime.class),
						nextQuarterStart.toLocalDate().atStartOfDay(),
						nextQuarterEnd.toLocalDate().atTime(23, 59, 59));
				break;
			case "QTD":
				LocalDateTime qtdStart = LocalDateTime.now().withDayOfMonth(1)
						.withMonth(((LocalDateTime.now().getMonthValue() - 1) / 3) * 3 + 1);
				predicate = criteriaBuilder.between(
						jsonField != null ? jsonPath.as(LocalDateTime.class) : path.as(LocalDateTime.class),
						qtdStart.toLocalDate().atStartOfDay(),
						LocalDateTime.now());
				break;
			case "MTD":
				LocalDateTime mtdStart = LocalDateTime.now().withDayOfMonth(1);
				predicate = criteriaBuilder.between(
						jsonField != null ? jsonPath.as(LocalDateTime.class) : path.as(LocalDateTime.class),
						mtdStart.toLocalDate().atStartOfDay(),
						LocalDateTime.now());
				break;
			case "YTD":
				LocalDateTime ytdStart = LocalDateTime.now().withDayOfYear(1);
				predicate = criteriaBuilder.between(
						jsonField != null ? jsonPath.as(LocalDateTime.class) : path.as(LocalDateTime.class),
						ytdStart.toLocalDate().atStartOfDay(),
						LocalDateTime.now());
				break;
			case "Date_is_not_empty":
				predicate = criteriaBuilder
						.isNotNull(jsonField != null ? jsonPath.as(String.class) : path.as(LocalDateTime.class));
				if (jsonField != null) {
					predicate = criteriaBuilder.and(predicate, criteriaBuilder.notEqual(jsonPath, ""));
				}
				break;
			case "Date_is_empty":
				predicate = criteriaBuilder
						.isNull(jsonField != null ? jsonPath.as(String.class) : path.as(LocalDateTime.class));
				if (jsonField != null) {
					predicate = criteriaBuilder.and(predicate, criteriaBuilder.equal(jsonPath, ""));
				}
				break;
			case "Last_6_Months":
				predicate = criteriaBuilder.between(
						jsonField != null ? jsonPath.as(LocalDateTime.class) : path.as(LocalDateTime.class),
						LocalDateTime.now().minusMonths(6),
						LocalDateTime.now());
				break;
			case "Next_6_Months":
				predicate = criteriaBuilder.between(
						jsonField != null ? jsonPath.as(LocalDateTime.class) : path.as(LocalDateTime.class),
						LocalDateTime.now(),
						LocalDateTime.now().plusMonths(6));
				break;
			default:
				if (value.startsWith("{") && value.endsWith("}")) {
					// Assuming JSON contains "startDate" and "endDate"
					ObjectMapper objectMapper = new ObjectMapper();
					Map<String, String> dateRange;
					try {
						dateRange = objectMapper.readValue(value, new TypeReference<Map<String, String>>() {
						});
					} catch (JsonProcessingException e) {
						throw new IllegalArgumentException("Invalid JSON format for date range: " + value, e);
					}
					LocalDateTime startDate = LocalDateTime.parse(dateRange.get("startDate"), formatter);
					LocalDateTime endDate = LocalDateTime.parse(dateRange.get("endDate"), formatter);
					predicate = criteriaBuilder.between(
							jsonField != null ? jsonPath.as(LocalDateTime.class) : path.as(LocalDateTime.class),
							startDate, endDate);
				} else {
					LocalDateTime date = LocalDateTime.parse(value, formatter);
					predicate = criteriaBuilder.equal(
							jsonField != null ? jsonPath.as(LocalDateTime.class) : path.as(LocalDateTime.class),
							date);
				}
		}
		if (jsonField != null) {
			predicate = criteriaBuilder.and(predicate, criteriaBuilder.notEqual(jsonPath, ""));
		}
		return predicate;
	}

	private String getCurrentUsername() {

		org.springframework.security.core.Authentication authentication = SecurityContextHolder.getContext()
				.getAuthentication();

		return authentication != null ? authentication.getName() : "system";

	}

	private String getCurrentUserAuthority() {
		org.springframework.security.core.Authentication authentication = SecurityContextHolder.getContext()
				.getAuthentication();

		if (authentication != null && authentication.getAuthorities() != null) {
			return authentication.getAuthorities().stream().findFirst().get().toString();
		}
		return null;
	}

	private Object convertValue(Class<?> type, String value) {
		if (type.isEnum()) {
			@SuppressWarnings("unchecked")
			Class<? extends Enum> enumType = (Class<? extends Enum>) type;
			return Enum.valueOf(enumType, value);
		}
		if (type.equals(Integer.class) || type.equals(int.class)) {
			return Integer.valueOf(value);
		}
		if (type.equals(Long.class) || type.equals(long.class)) {
			return Long.valueOf(value);
		}
		if (type.equals(Boolean.class) || type.equals(boolean.class)) {
			return Boolean.valueOf(value);
		}
		if (type.equals(Double.class) || type.equals(double.class)) {
			return Double.valueOf(value);
		}
		return value; // fallback: assume string
	}

}
