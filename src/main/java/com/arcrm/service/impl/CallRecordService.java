package com.arcrm.service.impl;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

import com.arcrm.model.*;
import com.arcrm.repository.LeadCallHistoryReposity;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.weaver.ast.Call;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.RequestParam;

import com.arcrm.dto.CallAnalyticsResponse;
import com.arcrm.dto.CallRecordDTO;
import com.arcrm.dto.SearchCriteria;
import com.arcrm.dto.SearchCriteriaList;
import com.arcrm.repository.CallRecordDataEntityRepository;
import com.arcrm.repository.CallRecordFileRepository;
import com.arcrm.repository.UserRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import javax.swing.text.html.parser.Entity;

/**
 * CallRecordService is a service class that provides business logic for
 * managing call records.
 * It interacts with the `CallRecordDataEntityRepository` and
 * `CallRecordFileRepository` to perform
 * operations such as retrieving call records, performing searches, and
 * downloading recordings.
 *
 * Responsibilities:
 * - Retrieve all call records with pagination and sorting.
 * - Perform basic and advanced searches for call records.
 * - Create a ZIP file of call recordings for specified call record IDs.
 *
 * Annotations:
 * - `@Service`: Marks this class as a Spring service component.
 *
 * Dependencies:
 * - `CallRecordDataEntityRepository`: Repository for accessing call record data
 * entities.
 * - `CallRecordFileRepository`: Repository for accessing call record files.
 */
@Service
@Slf4j
public class CallRecordService {
    @Autowired
    private CallRecordDataEntityRepository callRecordDataEntityRepository;

    @Autowired
    private CallRecordFileRepository callRecordFileRepository;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private LeadService leadService;

    @Autowired
    private LeadCallHistoryReposity leadCallHistoryRepository;

    public ResponseEntity<List<CallRecordDTO>> getAnalytics(
            String startTime,
            String endTime,
            List<String> usernames,
            String callType // e.g., INCOMING, OUTGOING, MISSED, REJECTED
    ) {

        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<CallRecordDTO> cq = cb.createQuery(CallRecordDTO.class);
        Root<CallRecordDataEntity> root = cq.from(CallRecordDataEntity.class);

        List<Predicate> predicates = new ArrayList<>();
        if (startTime != null && endTime != null) {
            predicates.add(
                    cb.between(root.get("startTime"), LocalDateTime.parse(startTime), LocalDateTime.parse(endTime)));
        }

        if (usernames != null && !usernames.isEmpty()) {
            predicates.add(root.get("callerName").in(usernames));
        }

        if (callType != null) {
            if ("INCOMING".equalsIgnoreCase(callType) || "OUTGOING".equalsIgnoreCase(callType)) {
                predicates.add(cb.equal(root.get("callType"), callType.toUpperCase()));
            } else {
                predicates.add(cb.equal(root.get("callStatus"), callType.toUpperCase()));
            }
        }

        Predicate authorityPredicate = getAuthorityPredicate(root, cb);
                if(authorityPredicate != null){
                    predicates.add(authorityPredicate);
                }

        cq.select(cb.construct(CallRecordDTO.class,
                root.get("id"),
                root.get("callerName"),
                root.get("callType"),
                root.get("callStatus"),
                root.get("startTime"),
                root.get("endTime"),
                root.get("callDuration"),
                root.get("answered"),
                root.get("contactPhoneNumber"))).where(cb.and(predicates.toArray(new Predicate[0])));
        List<CallRecordDTO> results = entityManager.createQuery(cq).getResultList();

        // CallAnalyticsResponse response = buildAnalytics(results);
        return ResponseEntity.ok(results);
    }

    private CallAnalyticsResponse buildAnalytics(List<CallRecordDTO> records) {
        CallAnalyticsResponse res = new CallAnalyticsResponse();

        res.setTotalCalls(records.size());
        res.setConnectedCalls(records.stream().filter(CallRecordDTO::getAnswered).count());
        res.setConnectedDuration(
                records.stream()
                        .filter(CallRecordDTO::getAnswered)
                        .mapToLong(CallRecordDTO::getCallDuration)
                        .sum());
        res.setNotConnected(records.stream().filter(r -> !r.getAnswered()).count());

        res.setUniqueContacts(
                records.stream()
                        .map(CallRecordDTO::getContactPhoneNumber)
                        .collect(Collectors.toSet())
                        .size());

        res.setIncomingCalls(records.stream().filter(r -> "INCOMING".equalsIgnoreCase(r.getCallType())).count());
        res.setIncomingDuration(records.stream()
                .filter(r -> "INCOMING".equalsIgnoreCase(r.getCallType()))
                .mapToLong(CallRecordDTO::getCallDuration)
                .sum());

        res.setOutgoingCalls(records.stream().filter(r -> "OUTGOING".equalsIgnoreCase(r.getCallType())).count());
        res.setOutgoingDuration(records.stream()
                .filter(r -> "OUTGOING".equalsIgnoreCase(r.getCallType()))
                .mapToLong(CallRecordDTO::getCallDuration)
                .sum());

        res.setMissedCalls(records.stream().filter(r -> "MISSED".equalsIgnoreCase(r.getCallStatus())).count());
        res.setRejectedCalls(records.stream().filter(r -> "REJECTED".equalsIgnoreCase(r.getCallStatus())).count());

        return res;
    }

    /**
     * Retrieves all call records with pagination, sorting, and optional inclusion
     * of recordings.
     *
     * Parameters:
     * - `page` (int): The page number to retrieve.
     * - `size` (int): The number of records per page.
     * - `sortBy` (String): The field to sort by.
     * - `sortDirection` (String): The sort direction ("asc" or "desc").
     * - `fetchRecordings` (boolean): Whether to include call recordings in the
     * response.
     *
     * Logic:
     * - Fetches call records using the `CallRecordDataEntityRepository` with
     * pagination and sorting.
     * - If `fetchRecordings` is `true`, initializes the lazy-loaded recordings for
     * each call record.
     *
     * Returns:
     * - `Page<CallRecordDataEntity>`: A paginated list of call records.
     *
     * Example Usage:
     * ```
     * Page<CallRecordDataEntity> records = callRecordService.getAllCallRecords(0,
     * 10, "startTime", "desc", true);
     * ```
     */
    @Transactional
    public Page<CallRecordDataEntity> getAllCallRecords(int page, int size, String sortBy, String sortDirection,
            boolean fetchRecordings) {
        Pageable pageable = PageRequest.of(page, size);
        if (sortDirection.equalsIgnoreCase("asc")) {
            pageable = PageRequest.of(page, size, Sort.by(sortBy).ascending());
        } else {
            pageable = PageRequest.of(page, size, Sort.by(sortBy).descending());
        }

        Page<CallRecordDataEntity> callRecordsPaged = callRecordDataEntityRepository.findAll(pageable);
        if (fetchRecordings) {
            // Fetch recordings if needed
            List<UUID> ids = new ArrayList<>();
            List<CallRecordDataEntity> callRecords = callRecordsPaged.getContent();
            callRecords.parallelStream().forEach((callRecord) -> {
                // callRecord.getCallRecordFile().getId(); // Trigger lazy loading by accessing
                // a property
                ids.add(callRecord.getId());
            });
            List<CallRecordFile> callRecordFiles = callRecordFileRepository.findByCallRecordDataEntityIdIn(ids);
            callRecords.parallelStream().forEach((callRecord) -> {
                if (callRecord.getCallRecordFile() == null) {
                    List<CallRecordFile> callRecordFilesForRecord = callRecordFiles.stream()
                            .filter(file -> file.getCallRecordDataEntity().getId().equals(callRecord.getId()))
                            .toList();
                    if (callRecordFilesForRecord != null && !callRecordFilesForRecord.isEmpty()) {
                        callRecord.setCallRecordFile(callRecordFilesForRecord.get(0)); // Assuming you want the first
                                                                                       // one
                    }
                }
            });
            callRecords.parallelStream().forEach((callRecord) -> {
                if (callRecord.getCallRecordFile() != null) {
                    callRecord.getCallRecordFile().setCallRecordDataEntity(null);
                }
            });
            return new PageImpl<>(callRecords, pageable, callRecordsPaged.getTotalElements());
        }

        return callRecordsPaged;
    }

    /**
     * Performs a basic search for call records based on query parameters.
     *
     * Parameters:
     * - `params` (Map<String, String>): A map of query parameters representing the
     * search criteria.
     *
     * Logic:
     * - Constructs a specification for the search based on the provided parameters.
     * - Fetches the matching call records using the
     * `CallRecordDataEntityRepository` with the specification.
     *
     * Returns:
     * - `Page<CallRecordDataEntity>`: A paginated list of call records matching the
     * search criteria.
     *
     * Example Usage:
     * ```
     * Map<String, String> params = Map.of("callerPhoneNo", "1234567890");
     * Page<CallRecordDataEntity> records = callRecordService.basicSearch(params);
     * ```
     */
    @Transactional
    public Page<CallRecordDataEntity> basicSearch(Map<String, String> params) {
        int page = 10;
        int size = 5;
        String sortDir = "desc";
        String sortBy = "startTime";
        boolean fetchRecordings = false;
        if (params.containsKey("fetchRecordings")) {
            fetchRecordings = Boolean.parseBoolean(params.get("fetchRecordings"));
            params.remove("fetchRecordings");
        }
        if (params.containsKey("sortBy")) {
            sortBy = params.get("sortBy");
            params.remove("sortBy");
        }
        if (params.containsKey("sortDir")) {
            sortDir = params.get("sortDir");
            params.remove("sortDir");
        }
        if (params.containsKey("page")) {
            page = Integer.parseInt(params.get("page"));
            params.remove("page");
        }
        if (params.containsKey("size")) {
            size = Integer.parseInt(params.get("size"));
            params.remove("size");
        }
        Specification<CallRecordDataEntity> specification = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            for (Map.Entry<String, String> entry : params.entrySet()) {
                String field = entry.getKey();
                String value = entry.getValue();
                if ("startTime".equalsIgnoreCase(field) || "endTime".equalsIgnoreCase(field)) {
                    try {
                        LocalDateTime dateTime = "startTime".equalsIgnoreCase(field)
                                ? LocalDateTime.parse(value + "T00:00:00")
                                : LocalDateTime.parse(value + "T23:59:59");
                        if ("startTime".equalsIgnoreCase(field)) {
                            Predicate predicate = criteriaBuilder.greaterThanOrEqualTo(root.get(field), dateTime);
                            predicates.add(predicate);
                        } else if ("endTime".equalsIgnoreCase(field)) {
                            Predicate predicate = criteriaBuilder.lessThanOrEqualTo(root.get(field), dateTime);
                            predicates.add(predicate);
                        }
                    } catch (DateTimeParseException e) {
                        throw new IllegalArgumentException(
                                "Invalid date format for " + field + ". Expected format: YYYY-MM-DD " + value);
                    }
                } else if (StringUtils.hasText(field) && StringUtils.hasText(value)) {
                    Predicate predicate = criteriaBuilder.equal(root.get(field), value);
                    predicates.add(predicate);
                }
            }
            Predicate authorityPredicate = getAuthorityPredicate(root, criteriaBuilder);
            if (authorityPredicate != null) {
                predicates.add(authorityPredicate);
            }
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };

        Pageable pageable = PageRequest.of(page, size,
                sortDir.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending());

        Page<CallRecordDataEntity> callRecordsPaged = callRecordDataEntityRepository.findAll(specification, pageable);
        if (fetchRecordings) {
            // Fetch recordings if needed
            List<UUID> ids = new ArrayList<>();
            List<CallRecordDataEntity> callRecords = callRecordsPaged.getContent();
            callRecords.parallelStream().forEach((callRecord) -> {
                // callRecord.getCallRecordFile().getId(); // Trigger lazy loading by accessing
                // a property
                ids.add(callRecord.getId());
            });
            List<CallRecordFile> callRecordFiles = callRecordFileRepository.findByCallRecordDataEntityIdIn(ids);
            callRecords.parallelStream().forEach((callRecord) -> {
                if (callRecord.getCallRecordFile() == null) {
                    List<CallRecordFile> callRecordFilesForRecord = callRecordFiles.stream()
                            .filter(file -> file.getCallRecordDataEntity().getId().equals(callRecord.getId()))
                            .toList();
                    if (callRecordFilesForRecord != null && !callRecordFilesForRecord.isEmpty()) {
                        callRecord.setCallRecordFile(callRecordFilesForRecord.get(0)); // Assuming you want the first
                                                                                       // one
                    }
                }
            });
            callRecords.parallelStream().forEach((callRecord) -> {
                if (callRecord.getCallRecordFile() != null) {
                    callRecord.getCallRecordFile().setCallRecordDataEntity(null);
                }
            });
            return new PageImpl<>(callRecords, pageable, callRecordsPaged.getTotalElements());
        }

        return callRecordsPaged;
    }

    /**
     * Performs an advanced search for call records based on a list of search
     * criteria.
     *
     * Parameters:
     * - `criteriaList` (SearchCriteriaList): A list of search criteria.
     * - `pageable` (Pageable): Pagination and sorting information.
     * - `fetchRecordings` (boolean): Whether to include call recordings in the
     * response.
     *
     * Logic:
     * - Constructs a specification for the search based on the provided criteria.
     * - Fetches the matching call records using the
     * `CallRecordDataEntityRepository` with the specification.
     * - If `fetchRecordings` is `true`, initializes the lazy-loaded recordings for
     * each call record.
     *
     * Returns:
     * - `Page<CallRecordDataEntity>`: A paginated list of call records matching the
     * search criteria.
     *
     * Example Usage:
     * ```
     * SearchCriteriaList criteriaList = new SearchCriteriaList();
     * Pageable pageable = PageRequest.of(0, 10, Sort.by("startTime").descending());
     * Page<CallRecordDataEntity> records =
     * callRecordService.advancedSearch(criteriaList, pageable, true);
     * ```
     */
    @Transactional
    public Page<CallRecordDataEntity> advancedSearch(SearchCriteriaList criteriaList, Pageable pageable,
            boolean fetchRecordings) {
        Specification<CallRecordDataEntity> specification = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            for (int i = 0; i < criteriaList.getCriteriaList().size(); i++) {
                SearchCriteria criteria = criteriaList.getCriteriaList().get(i);
                String operation = criteria.getOperation(); // "and" or "or"
                Predicate predicate;
                String field = criteria.getKey();
                String value = criteria.getValue();
                switch (operation) {
                    case "equals":
                        predicate = criteriaBuilder.equal(root.get(field), value);
                        break;
                    case "notEquals":
                        predicate = criteriaBuilder.notEqual(root.get(field), value);
                        break;
                    case "like":
                    case "contains":
                        predicate = criteriaBuilder.like(root.get(field), "%" + value + "%");
                        break;
                    case "noContains":
                        predicate = criteriaBuilder.notLike(root.get(field), "%" + value + "%");
                        break;
                    case "beginsWith":
                        predicate = criteriaBuilder.like(root.get(field), value + "%");
                        break;
                    case "endsWith":
                        predicate = criteriaBuilder.like(root.get(field), "%" + value);
                        break;
                    case "isEmpty":
                        predicate = criteriaBuilder.isNull(root.get(field));
                        break;
                    case "isNotEmpty":
                        predicate = criteriaBuilder.isNotNull(root.get(field));
                        break;
                    case "greaterThan":
                        predicate = criteriaBuilder.greaterThan(root.get(field), value);
                        break;
                    case "lessThan":
                        predicate = criteriaBuilder.lessThan(root.get(field), value);
                        break;
                    default:
                        throw new IllegalArgumentException("Invalid operation: " + operation);
                }

                if (i != criteriaList.getCriteriaList().size() - 1) {
                    String conjunction = criteriaList.getOperations().get(i);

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

            Predicate authorityPredicate = getAuthorityPredicate(root, criteriaBuilder);
            if (authorityPredicate != null) {
                predicates.add(authorityPredicate);
            }
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };

        Page<CallRecordDataEntity> callRecordsPaged = callRecordDataEntityRepository.findAll(specification, pageable);
        if (fetchRecordings) {
            // Fetch recordings if needed
            List<UUID> ids = new ArrayList<>();
            List<CallRecordDataEntity> callRecords = callRecordsPaged.getContent();
            callRecords.parallelStream().forEach((callRecord) -> {
                // callRecord.getCallRecordFile().getId(); // Trigger lazy loading by accessing
                // a property
                ids.add(callRecord.getId());
            });
            List<CallRecordFile> callRecordFiles = callRecordFileRepository.findByCallRecordDataEntityIdIn(ids);
            callRecords.parallelStream().forEach((callRecord) -> {
                if (callRecord.getCallRecordFile() == null) {
                    List<CallRecordFile> callRecordFilesForRecord = callRecordFiles.stream()
                            .filter(file -> file.getCallRecordDataEntity().getId().equals(callRecord.getId()))
                            .toList();
                    if (callRecordFilesForRecord != null && !callRecordFilesForRecord.isEmpty()) {
                        callRecord.setCallRecordFile(callRecordFilesForRecord.get(0)); // Assuming you want the first
                                                                                       // one
                    }
                }
            });
            callRecords.parallelStream().forEach((callRecord) -> {
                if (callRecord.getCallRecordFile() != null) {
                    callRecord.getCallRecordFile().setCallRecordDataEntity(null);
                }
            });
            return new PageImpl<>(callRecords, pageable, callRecordsPaged.getTotalElements());
        }

        return callRecordsPaged;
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

    private Predicate getAuthorityPredicate(Root<CallRecordDataEntity> root, CriteriaBuilder criteriaBuilder) {
		String authority = getCurrentUserAuthority();
		User currentUser = userRepository.findByemail(getCurrentUsername());
		if (authority.equalsIgnoreCase("EMPLOYEE")) {
			return criteriaBuilder.equal(root.get("callerName"), currentUser.getUsername());
		} else if (authority.equalsIgnoreCase("MANAGER")) {
			List<String> reportees = userRepository.findUserNameByManagerName(currentUser.getUsername());
			reportees.add(currentUser.getUsername());
			return root.get("callerName").in(reportees);
		}
		return null;
	}
    /**
     * Creates a ZIP file containing the recordings for the specified call record
     * IDs.
     *
     * Parameters:
     * - `ids` (String): A comma-separated list of call record IDs (UUID format).
     *
     * Logic:
     * - Parses the IDs and fetches the corresponding call record files.
     * - Creates a ZIP file containing the audio files for the specified call
     * records.
     *
     * Returns:
     * - `byte[]`: The ZIP file as a byte array.
     *
     * Example Usage:
     * ```
     * byte[] zipFile =
     * callRecordService.createRecordingsZip("123e4567-e89b-12d3-a456-426614174000");
     * ```
     */
    @Transactional
    public byte[] createRecordingsZip(String ids) {
        List<String> idList = List.of(ids.split(","));
        List<UUID> uuids = new ArrayList<>();
        for (String id : idList) {
            try {
                uuids.add(UUID.fromString(id));
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Invalid UUID format: " + id);
            }
        }
        List<CallRecordFile> callRecordFiles = callRecordFileRepository.findByCallRecordDataEntityIdIn(uuids);
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();

        try (ZipOutputStream zipOutputStream = new ZipOutputStream(byteArrayOutputStream)) {
            for (CallRecordFile callRecordFile : callRecordFiles) {
                byte[] fileData = callRecordFile.getAudioFile(); // Assuming this method exists and returns byte[]
                if (fileData != null && fileData.length > 0) {
                    ZipEntry zipEntry = new ZipEntry("recording_" + callRecordFile.getId() + ".mp3"); // Example naming
                    zipOutputStream.putNextEntry(zipEntry);

                    zipOutputStream.write(fileData);

                    zipOutputStream.closeEntry();
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Error creating zip file", e);
        }
        return byteArrayOutputStream.toByteArray();
    }

    @Transactional
    public String createCallRecord(List<CallRecordDataEntity> callRecordDataEntities) {
        // Validate the call record data entity
        removeDuplicates(callRecordDataEntities);
        callRecordDataEntities.parallelStream().forEach(callRecordDataEntity -> {
            try {
                if (callRecordDataEntity == null) {
                    throw new IllegalArgumentException("Call record data entity cannot be null");
                }
                if (callRecordDataEntity.getCallerName() == null || callRecordDataEntity.getCallerName().isEmpty()) {
                    throw new IllegalArgumentException("Caller name cannot be null or empty");
                }
                if (callRecordDataEntity.getStartTime() == null) {
                    throw new IllegalArgumentException("Start time cannot be null");
                }
                if (callRecordDataEntity.getContactPhoneNumber() == null) {
                    throw new IllegalArgumentException("Contact phone number cannot be null");
                }
                if (callRecordDataEntity.getCallType() == null || callRecordDataEntity.getCallType().isEmpty()) {
                    throw new IllegalArgumentException("Call type cannot be null or empty");
                }
                log.info("Processing record for : {}", callRecordDataEntity.getContactPhoneNumber());
                // Check for duplicates before saving
                Specification<CallRecordDataEntity> spec = (root, query, cb) -> cb.and(
                        cb.equal(root.get("contactPhoneNumber"), callRecordDataEntity.getContactPhoneNumber()),
                        cb.equal(root.get("startTime"), callRecordDataEntity.getStartTime()),
                        cb.equal(root.get("callerName"), callRecordDataEntity.getCallerName()));
                if (callRecordDataEntityRepository.count(spec) > 0) {
                    log.info("Skipping duplicate call record for {} at {}", callRecordDataEntity.getContactPhoneNumber(),
                            callRecordDataEntity.getStartTime());
                    return; // Skip this record
                }

                CallRecordFile callRecordFile = null;
                if (callRecordDataEntity.getCallRecordFile() != null
                        && callRecordDataEntity.getCallRecordFile().getAudioFile() != null) {
                    callRecordFile = callRecordFileRepository.save(callRecordDataEntity.getCallRecordFile());
                }
                callRecordDataEntity.setCallType(callRecordDataEntity.getCallType() != null ? callRecordDataEntity.getCallType().toUpperCase() : callRecordDataEntity.getCallType());
                callRecordDataEntity.setCallStatus(callRecordDataEntity.getCallStatus() != null ? callRecordDataEntity.getCallStatus().toUpperCase() : callRecordDataEntity.getCallStatus());

                callRecordDataEntity.setCallRecordFile(callRecordFile);
                CallRecordDataEntity newCallRecordDataEntity = callRecordDataEntityRepository.save(callRecordDataEntity);
                if (newCallRecordDataEntity.getCallRecordFile() != null) {
                    // Set the call record data entity in the call record file
                    newCallRecordDataEntity.getCallRecordFile().setCallRecordDataEntity(newCallRecordDataEntity);
                    callRecordFileRepository.save(newCallRecordDataEntity.getCallRecordFile());
                } // Save the call record data entity
                CompletableFuture.runAsync(() -> {
                    updateLastCallDetailsInLead(newCallRecordDataEntity);
                });
                newCallRecordDataEntity.setCallRecordFile(null);
            } catch (Exception e) {
                log.error("Exception in saving callrecorddataentity : ", e);
            }
        });
        return "Data saved successfully";
    }

    private void removeDuplicates(List<CallRecordDataEntity> callRecordDataEntities) {
        List<CallRecordDataEntity> uniqueRecords = new ArrayList<>();
        List<String> seenRecords = new ArrayList<>();
        for (CallRecordDataEntity record : callRecordDataEntities) {
            String uniqueKey = record.getContactPhoneNumber().toString() + record.getStartTime().toString()+ record.getCallerName();
            if (!seenRecords.contains(uniqueKey)) {
                seenRecords.add(uniqueKey);
                uniqueRecords.add(record);
            } else {
                log.info("Duplicate record found for contact: {} at time: {}", record.getContactPhoneNumber(),
                        record.getStartTime());
            }
        }
        callRecordDataEntities.clear();
        callRecordDataEntities.addAll(uniqueRecords);
    }

    private void updateLastCallDetailsInLead(CallRecordDataEntity callRecordDataEntity) {
        List<Lead> leads = leadService.findLeadByMobileNumber(String.valueOf(callRecordDataEntity.getContactPhoneNumber()));
        if(leads!=null && !leads.isEmpty() && leads.get(0)!=null){
            Lead lead = leads.get(0);
            updateLeadCallHistory(lead, callRecordDataEntity);
            log.info("Call Record Data Entity : {}",callRecordDataEntity);
            lead.setCallRecordDataEntity(callRecordDataEntity);
            leadService.updateLead(lead);
        }
    }

    private void updateLeadCallHistory(Lead lead, CallRecordDataEntity callRecordDataEntity) {
        LeadCallHistory leadCallHistory = getAllCallRecordForLead(lead.getLeadId());
        log.info("Lead Call History : {}",leadCallHistory);
        if(leadCallHistory!=null && leadCallHistory.getCallRecordDataEntities()!=null){
            leadCallHistory.getCallRecordDataEntities().add(callRecordDataEntity);
            leadCallHistoryRepository.save(leadCallHistory);
        } else{
            LeadCallHistory newLeadCallHistory = new LeadCallHistory(lead.getLeadId(), List.of(callRecordDataEntity));
            leadCallHistoryRepository.save(newLeadCallHistory);
            log.info("After Saving the leadCallHistory");
        }
    }

    public LeadCallHistory getAllCallRecordForLead(Long leadId){
        return leadCallHistoryRepository.findById(leadId).orElse(null);
    }
}
