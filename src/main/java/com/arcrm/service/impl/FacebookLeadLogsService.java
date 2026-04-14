package com.arcrm.service.impl;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.arcrm.dto.LeadData;
import com.arcrm.dto.SearchCriteria;
import com.arcrm.dto.SearchCriteriaList;
import com.arcrm.model.FacebookData;
import com.arcrm.model.FacebookLeadLog;
import com.arcrm.model.Lead;
import com.arcrm.model.SourceInfo;
import com.arcrm.model.Webhook;
import com.arcrm.repository.FacebookLeadLogRepository;
import com.arcrm.service.WebhookService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class FacebookLeadLogsService {

	@Autowired
	private FacebookLeadLogRepository facebookLeadLogRepository;

	@Autowired
	private LeadService leadService;

	@Autowired
	private FacebookDataService facebookDataService;

	public void createFacebookLeadLog(String id,LeadData leadData, HttpServletRequest request) {
		FacebookLeadLog facebookLeadLog = new FacebookLeadLog();
		try {
			
			FacebookData facebookData = facebookDataService.getFacebookDataById(id); 
			facebookLeadLog = generatFacebookLeadLog(leadData, facebookData);
			Lead lead = setOtherLeadAttributes(leadData, facebookData);
			SourceInfo sourceInfo = new SourceInfo();
			sourceInfo.setLeadSource("Facebook Ad"); 
			lead.setSourceInfo(sourceInfo);
			lead.setLeadOwner((String) request.getAttribute("leadOwner"));
			lead.setLeadOwnerEmail((String) request.getAttribute("leadOwnerEmail"));
			leadService.addLead(lead);
			facebookLeadLog.setLeadStatus("SUCCESS");
		} catch (Exception e) {
			log.error("Error while saving Facebook Lead Log: ", e);
			facebookLeadLog.setLeadStatus("FAILED");
			facebookLeadLog.setFailedReason(e.getMessage());
		}
		facebookLeadLogRepository.save(facebookLeadLog);
	}

	private Lead setOtherLeadAttributes(LeadData leadData, FacebookData facebookData) {
		ObjectMapper objectMapper = new ObjectMapper();
		try {
			List<Map<String, String>> fieldMappings = objectMapper.readValue(facebookData.getMappings(),
					new TypeReference<List<Map<String, String>>>() {});
			Map<String, Object> leadDataMap = new HashMap<>();
			for (Map<String, String> fieldMapping : fieldMappings) {
				String fieldName = fieldMapping.get("fieldName");
				String facebookField = fieldMapping.get("facebookField");
				String defaultValue = fieldMapping.get("defaultValue");

					leadData.getField_data().forEach(fieldData -> {
						if (fieldData.getName().equals(facebookField)) {
							if (fieldName.contains(".")) {
								String[] parts = fieldName.split("\\.");
								String parentKey = parts[0];
								String childKey = parts[1];
								
								Map<String, Object> childMap = (Map<String, Object>) leadDataMap.getOrDefault(parentKey, new HashMap<>());
								childMap.put(childKey, fieldData.getValues().get(0));
								leadDataMap.put(parentKey, childMap);
							} else {
								leadDataMap.put(fieldName, fieldData.getValues().get(0));
							}
						} else if (defaultValue != null && !defaultValue.isEmpty()) {
							if (fieldName.contains(".")) {
								String[] parts = fieldName.split("\\.");
								String parentKey = parts[0];
								String childKey = parts[1];
								
								Map<String, Object> childMap = (Map<String, Object>) leadDataMap.getOrDefault(parentKey, new HashMap<>());
								childMap.put(childKey, defaultValue);
								leadDataMap.put(parentKey, childMap);
							} else {
								leadDataMap.put(fieldName, defaultValue);
							}
						}
					});

				}
			return objectMapper.convertValue(leadDataMap, Lead.class);
		} catch (JsonProcessingException e) {
			log.error("Error parsing Facebook data mapping: ", e);
		}
		return null;
	}


	private FacebookLeadLog generatFacebookLeadLog(LeadData leadData, FacebookData facebookData) {
		FacebookLeadLog facebookLeadLog = new FacebookLeadLog();
		facebookLeadLog.setAccountInfo(facebookData.getId());
		facebookLeadLog.setLeadId(leadData.getId());
		facebookLeadLog.setLeadData(leadData.toString());
		facebookLeadLog.setLeadCreatedTime(leadData.getCreated_time());
		facebookLeadLog.setLeadUpdatedTime(LocalDateTime.now());
		return facebookLeadLog;
	}

	public Page<FacebookLeadLog> advancedSearch(SearchCriteriaList criteriaList, Pageable pageable) {
		Specification<FacebookLeadLog> specification = (root, query, criteriaBuilder) -> {
			List<Predicate> predicates = new ArrayList<>();

			for (int i = 0; i < criteriaList.getCriteriaList().size(); i++) {
				SearchCriteria criteria = criteriaList.getCriteriaList().get(i);
				String operation = criteria.getOperation(); // "equals", "like", etc.
				Predicate predicate = null;
				String field = criteria.getKey();
				String value = criteria.getValue();
				boolean isJsonPath = field.contains("ExtnAttr");
				String jsonField = isJsonPath ? field.substring(field.lastIndexOf(".") + 1) : null;
				if (isJsonPath) {
					field = field.substring(0, field.lastIndexOf("."));
				}
				Path<?> path = getPath(root, field);
				DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd['T'HH:mm]");

				if (operation.equalsIgnoreCase("date") || operation.equalsIgnoreCase("dateTime")) {
					predicate = getDatePredicate(criteriaBuilder, path, value, formatter, jsonField);
				} else
					predicate = getOtherPredicate(criteriaBuilder, path, operation, value, jsonField);

				if (i != 0) {
					String conjunction = criteriaList.getOperations().get(i - 1);

					if ("and".equalsIgnoreCase(conjunction) && !predicates.isEmpty()) {
						Predicate lastPredicate = predicates.remove(predicates.size() - 1);
						predicates.add(criteriaBuilder.and(lastPredicate, predicate));
					} else if ("or".equalsIgnoreCase(conjunction) && !predicates.isEmpty()) {
						Predicate lastPredicate = predicates.remove(predicates.size() - 1);
						predicates.add(criteriaBuilder.or(lastPredicate, predicate));
					} else {
						predicates.add(predicate);
					}
				} else {
					predicates.add(predicate);
				}
			}

			return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
		};
		Page<FacebookLeadLog> facebookLeadLog = facebookLeadLogRepository.findAll(specification, pageable);
		return facebookLeadLog;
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
						predicate = path.in(value.split(","));
					}
				} else {
					predicate = isJsonPath ? criteriaBuilder.equal(jsonPath, value)
							: criteriaBuilder.equal(path, value);
				}
				break;

			case "notEquals":
				if (value.contains(",")) {
					if (isJsonPath) {
						predicate = criteriaBuilder.and(Arrays.stream(value.split(","))
								.map(v -> criteriaBuilder.notEqual(jsonPath, v)).toArray(Predicate[]::new));
					} else {
						predicate = criteriaBuilder.not(path.in(value.split(",")));
					}
				} else {
					predicate = isJsonPath ? criteriaBuilder.notEqual(jsonPath, value)
							: criteriaBuilder.notEqual(path, value);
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
					throw new IllegalArgumentException("Invalid date value: " + value);
				}
		}
		if (jsonField != null) {
			predicate = criteriaBuilder.and(predicate, criteriaBuilder.notEqual(jsonPath, ""));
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

}
