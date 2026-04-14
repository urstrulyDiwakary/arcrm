package com.arcrm.service.impl;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.arcrm.dto.SearchCriteria;
import com.arcrm.dto.SearchCriteriaList;
import com.arcrm.model.Lead;
import com.arcrm.model.User;
import com.arcrm.repository.UserRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.persistence.Entity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class FieldSearchService {

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private UserRepository userRepository;

    public ResponseEntity<List<String>> fieldSearch(String entityName, String fieldId, String value) {
        try {
            log.info("Searching in entity: {}, field: {}, value: {}", entityName, fieldId, value);
            Class<?> entityClass = Class.forName("com.arcrm.model." + entityName);
            CriteriaBuilder cb = entityManager.getCriteriaBuilder();
            CriteriaQuery<String> cq = cb.createQuery(String.class);
            Root<?> root = cq.from(entityClass);

            boolean isJsonPath = fieldId.contains("ExtnAttr");
            String jsonField = isJsonPath ? fieldId.substring(fieldId.lastIndexOf(".") + 1) : null;
            if (isJsonPath) {
                fieldId = fieldId.substring(0, fieldId.lastIndexOf("."));
            }
            Path<?> path = getPath(root, fieldId);

            if (isJsonPath) {
                cq.select(cb.function("jsonb_extract_path_text", String.class, path, cb.literal(jsonField))
                        .alias("result"))
                        .distinct(true)
                        .where(cb.like(
                                cb.lower(cb.function("jsonb_extract_path_text", String.class, path,
                                        cb.literal(jsonField))),
                                "%" + value.toLowerCase() + "%"));
            } else {
                cq.select(path.as(String.class).alias("result"))
                        .distinct(true)
                        .where(cb.like(
                                cb.lower(path.as(String.class)),
                                "%" + value.toLowerCase() + "%"));
            }
            List<String> results = entityManager.createQuery(cq).getResultList();
            if (results.isEmpty()) {
                return ResponseEntity.ok(List.of("No results found for " + fieldId + " with value: " + value));
            }
            return ResponseEntity.ok(results);
        } catch (ClassNotFoundException e) {
            return ResponseEntity.badRequest().body(List.of("Entity not found: " + entityName));
        }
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

    @Transactional
    public ResponseEntity<Map<String, Object>> advancedSearch(String entityName, SearchCriteriaList searchCriteria,
            Pageable pageable) {
        try {
            log.info("Advanced search in entity: {}, criteria: {}, pageable: {}", entityName, searchCriteria, pageable);
            Class<?> entityClass = Class.forName("com.arcrm.model." + entityName);
            CriteriaBuilder cb = entityManager.getCriteriaBuilder();
            CriteriaQuery<?> cq = cb.createQuery(entityClass);
            Root<?> root = cq.from(entityClass);

            List<Predicate> predicates = buildPredicates(cb, root, searchCriteria);
            if(entityName.equalsIgnoreCase("CallRecordDataEntity")){
                Predicate authorityPredicate = getAuthorityPredicate(root, cb, "callerName");
                if(authorityPredicate != null){
                    predicates.add(authorityPredicate);
                }
            }
            if(entityName.equalsIgnoreCase("Task")){
                Predicate authorityPredicate = getAuthorityPredicate(root, cb, "assignedTo");
                if(authorityPredicate != null){
                    predicates.add(authorityPredicate);
                }
                Predicate createdByauthorityPredicate = getAuthorityPredicate(root, cb, "createdBy");
                if(authorityPredicate != null){
                    predicates.add(createdByauthorityPredicate);
                }
            }
            cq.where(cb.and(predicates.toArray(new Predicate[0])));
            cq.orderBy(pageable.getSort().stream()
                    .map(order -> order.isAscending() ? cb.asc(root.get(order.getProperty()))
                            : cb.desc(root.get(order.getProperty())))
                    .toList());

            List<?> results = entityManager.createQuery(cq)
                    .setFirstResult(pageable.getPageNumber() * pageable.getPageSize())
                    .setMaxResults(pageable.getPageSize()).getResultList();
            // Get total records
            CriteriaQuery<Long> countQuery = cb.createQuery(Long.class);
            Root<?> countRoot = countQuery.from(entityClass);
            List<Predicate> countPredicates = buildPredicates(cb, countRoot, searchCriteria);
            if(entityName.equalsIgnoreCase("CallRecordDataEntity")){
                Predicate authorityPredicate = getAuthorityPredicate(countRoot, cb, "callerName");
                if(authorityPredicate != null){
                    countPredicates.add(authorityPredicate);
                }
            }
            countQuery.select(cb.count(countRoot));
            countQuery.where(cb.and(countPredicates.toArray(new Predicate[0])));

            Long totalRecords = entityManager.createQuery(countQuery).getSingleResult();

            // Calculate total pages
            int pageSize = pageable.getPageSize();
            int totalPages = (int) Math.ceil((double) totalRecords / pageSize);

            // Add pagination details to the response
            Map<String, Object> response = new HashMap<>();

            response.put("totalRecords", totalRecords);
            response.put("totalPages", totalPages);
            response.put("currentPage", pageable.getPageNumber() + 1);
            response.put("data", results);

            return ResponseEntity.ok(response);
        } catch (ClassNotFoundException e) {
            return ResponseEntity.badRequest().body(Map.of("error", "Entity not found: " + entityName));
        } catch (Exception e) {
            log.error("Error during advanced search: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().body(Map.of("error", "An error occurred during the search."));
        }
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

    private Predicate getAuthorityPredicate(Root<?> root, CriteriaBuilder criteriaBuilder, String userFieldName) {
		String authority = getCurrentUserAuthority();
		User currentUser = userRepository.findByemail(getCurrentUsername());
		if (authority.equalsIgnoreCase("EMPLOYEE")) {
			return criteriaBuilder.equal(root.get(userFieldName), currentUser.getUsername());
		} else if (authority.equalsIgnoreCase("MANAGER")) {
			List<String> reportees = userRepository.findUserNameByManagerName(currentUser.getUsername());
			reportees.add(currentUser.getUsername());
			return root.get(userFieldName).in(reportees);
		}
		return null;
	}

    private List<Predicate> buildPredicates(CriteriaBuilder cb, Root<?> root, SearchCriteriaList searchCriteria) {
        List<Predicate> predicates = new ArrayList<>();

        for (int i = 0; i < searchCriteria.getCriteriaList().size(); i++) {
            SearchCriteria criteria = searchCriteria.getCriteriaList().get(i);
            String operation = criteria.getOperation();
            String value = criteria.getValue();
            String field = criteria.getKey();
            boolean isJsonPath = field.contains("ExtnAttr");
            String jsonField = isJsonPath ? field.substring(field.lastIndexOf(".") + 1) : null;
            if (isJsonPath) {
                field = field.substring(0, field.lastIndexOf("."));
            }
            Path<?> path = getPath(root, field);
            log.info("Processing criteria: key={}, operation={}, value={}", criteria.getKey(), operation, value);
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd['T'HH:mm]");

            Predicate predicate = null;
            if (operation.equalsIgnoreCase("date") || operation.equalsIgnoreCase("dateTime")) {
                predicate = getDatePredicate(cb, path, value, formatter, jsonField);
            } else
                predicate = getOtherPredicate(cb, path, operation, value, jsonField);

            if (i != 0) {
                String conjunction = searchCriteria.getOperations().get(i - 1);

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

        return predicates;
    }

    private static final List<DateTimeFormatter> SUPPORTED_FORMATTERS = List.of(
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"),
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"),
            DateTimeFormatter.ofPattern("yyyy-MM-dd"));

    public static LocalDateTime parseFlexibleDateTime(String input) {
        for (DateTimeFormatter formatter : SUPPORTED_FORMATTERS) {
            try {
                return LocalDateTime.parse(input, formatter);
            } catch (DateTimeParseException ignored) {
                // Try next
            }
        }
        throw new IllegalArgumentException("Unsupported date format: " + input);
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
            case "Before":
                predicate = criteriaBuilder.lessThan(
                        jsonField != null ? jsonPath.as(LocalDateTime.class) : path.as(LocalDateTime.class),
                        LocalDateTime.now());
                break;
            case "After":
                predicate = criteriaBuilder.greaterThan(
                        jsonField != null ? jsonPath.as(LocalDateTime.class) : path.as(LocalDateTime.class),
                        LocalDateTime.now());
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
                    LocalDateTime startDate = parseFlexibleDateTime(dateRange.get("startDate"));
                    LocalDateTime endDate = parseFlexibleDateTime(dateRange.get("endDate"));
                    predicate = criteriaBuilder.between(
                            jsonField != null ? jsonPath.as(LocalDateTime.class) : path.as(LocalDateTime.class),
                            startDate, endDate);
                } else {
                    LocalDateTime date = parseFlexibleDateTime(value);
                    predicate = criteriaBuilder.greaterThanOrEqualTo(
                            jsonField != null ? jsonPath.as(LocalDateTime.class) : path.as(LocalDateTime.class),
                            date);
                }
        }
        if (jsonField != null) {
            predicate = criteriaBuilder.and(predicate, criteriaBuilder.notEqual(jsonPath, ""));
        }
        return predicate;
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
                    } else if (path.getJavaType().isEnum()) {
                        predicate = criteriaBuilder.or(Arrays.stream(value.split(","))
                                .map(v -> criteriaBuilder.equal(path,
                                        Enum.valueOf((Class<Enum>) path.getJavaType(), value)))
                                .toArray(Predicate[]::new));
                    } else {
                        predicate = path.in(value.split(","));
                    }
                } else {
                    predicate = isJsonPath ? criteriaBuilder.equal(jsonPath, value)
                            : (path.getJavaType().isEnum()
                                    ? criteriaBuilder.equal(path, Enum.valueOf((Class<Enum>) path.getJavaType(), value))
                                    : criteriaBuilder.equal(path, value));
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

}
