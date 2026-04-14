package com.arcrm.service.impl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import jakarta.persistence.criteria.Order;
import javax.swing.text.html.parser.Entity;

import org.jfree.util.Log;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.method.P;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionCallbackWithoutResult;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.RequestBody;

import com.arcrm.dto.SearchCriteria;
import com.arcrm.dto.SearchCriteriaList;
import com.arcrm.model.Lead;
import com.arcrm.model.LeadHistory;
import com.arcrm.model.LeadImportHistory;
import com.arcrm.model.Report;
import com.arcrm.model.SourceInfo;
import com.arcrm.model.User;
import com.arcrm.model.WonInfo;
import com.arcrm.repository.ImportHistoryRepository;
import com.arcrm.repository.LeadHistoryRepository;
import com.arcrm.repository.LeadRepository;
import com.arcrm.repository.SourceInfoRepository;
import com.arcrm.repository.UserRepository;
import com.arcrm.repository.WonInfoRepository;
import com.arcrm.service.UserDetailsServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.Tuple;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Selection;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import java.time.format.DateTimeFormatter;

/**
 * Service class for managing Leads in the system.
 * Provides methods for CRUD operations, bulk processing, advanced search, and
 * reporting.
 * 
 * <p>
 * Dependencies:
 * - UserDetailsServiceImpl
 * - UserRepository
 * - LeadRepository
 * - SourceInfoRepository
 * - WonInfoRepository
 * - LeadHistoryRepository
 * - ImportHistoryRepository
 * - EntityManager
 * - TransactionTemplate
 * 
 * <p>
 * Features:
 * - Retrieve all leads or leads by user
 * - Add, update, and delete leads
 * - Bulk import and mass update of leads
 * - Advanced and basic search functionality
 * - Reporting on lead stages and other fields
 * - Validation and processing of child entities (e.g., SourceInfo, WonInfo,
 * LeadHistory)
 * 
 * <p>
 * Concurrency:
 * - Uses ForkJoinPool for parallel processing of bulk imports
 * - Transaction management with TransactionTemplate
 * 
 * <p>
 * Security:
 * - Retrieves the current authenticated user for certain operations
 * 
 * <p>
 * Search:
 * - Supports advanced search with dynamic criteria and operations
 * - Includes date-based filtering and JSON path support
 * 
 * <p>
 * Reporting:
 * - Provides methods to get counts and expected revenue by advanced search
 * criteria
 * - Supports grouping and filtering for reporting purposes
 * 
 * <p>
 * Note:
 * - Handles exceptions and logs errors during operations
 * - Ensures data integrity with transactional processing
 */
@Service
@Slf4j
public class LeadService {
	@Autowired
	private UserDetailsServiceImpl detailsServiceImpl;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private LeadRepository leadRepository;

	@Autowired
	private SourceInfoRepository sourceInfoRepository;

	@Autowired
	private WonInfoRepository wonInfoRepository;

	@Autowired
	private LeadHistoryRepository leadHistoryRepository;

	@Autowired
	private ImportHistoryRepository importHistoryRepository;

	@Autowired
	private EntityManager entityManager;

	@Autowired
	private NotificationService notificationService;

	private final TransactionTemplate transactionTemplate;

	public LeadService(PlatformTransactionManager transactionManager) {
		this.transactionTemplate = new TransactionTemplate(transactionManager);
	}

	private static final int TIMEOUT_MINUTES = 30;
	private static final int PARALLELISM_LEVEL = Runtime.getRuntime().availableProcessors();

	public List<Lead> getAllLeads() {

		return leadRepository.findAll();

		/*
		 * // return the current login User email(user name)
		 * String loginUserEmailId = detailsServiceImpl.getLoginUser();
		 * 
		 * if (loginUserEmailId == null) {
		 * throw new RuntimeException("User not authenticated");
		 * }
		 * // fetching data
		 * User logInUser = userRepository.findByemail(loginUserEmailId);
		 * List<String> usernames =
		 * userRepository.findUserNameByManagerName(loginUserEmailId);
		 * 
		 * 
		 * if (logInUser.getProfile().equals(Profile.ADMIN)) {
		 * return leadRepository.findAll();
		 * } else if (logInUser.getProfile().equals(Profile.MANAGER)) {
		 * return leadRepository.findByLeadOwnerIn(usernames);
		 * } else if (logInUser.getProfile().equals(Profile.EMPLOYEE)) {
		 * String UserName = userRepository.findUsernameByEmail(loginUserEmailId);
		 * System.out.println(UserName);
		 * return leadRepository.findByLeadOwner(UserName);
		 * }
		 * return null;
		 */
	}

	public List<Lead> getAllLeadsByUser() {
		// String UserName = userRepository.findUsernameByEmail("admin@gmail.com");
		return leadRepository.findByLeadOwner("divya");

		/*
		 * // return the current login User email(user name)
		 * String loginUserEmailId = detailsServiceImpl.getLoginUser();
		 * 
		 * if (loginUserEmailId == null) {
		 * throw new RuntimeException("User not authenticated");
		 * }
		 * // fetching data
		 * String UserName = userRepository.findUsernameByEmail(loginUserEmailId);
		 * return leadRepository.findByLeadOwner(UserName);
		 */
	}

	public void deleteLeads(List<Long> leadIds) {
		// Iterate the loop on each lead Id
		for (Long leadId : leadIds) {
			if (leadId != null) { // Check for null IDs
				try {
					Optional<Lead> lead = leadRepository.findById(leadId);
					System.out.println(lead.get().getSourceInfo().getSourceInfoId());
					System.out.println(leadId);
					leadRepository.deleteById(leadId);
					if (lead.get().getWonInfo().getWonInfoId() != null)
						wonInfoRepository.deleteById(lead.get().getWonInfo().getWonInfoId());
					if (lead.get().getSourceInfo().getSourceInfoId() != null)
						sourceInfoRepository.deleteById(lead.get().getSourceInfo().getSourceInfoId());
					if (lead.get().getLeadHistory().getLeadHistoryId() != null)
						leadHistoryRepository.deleteById(lead.get().getLeadHistory().getLeadHistoryId());

					System.out.println("Deleted lead with ID: " + leadId);
				} catch (Exception e) {
					System.err.println("Error deleting lead with ID: " + leadId + " - " + e.getMessage());
				}
			} else {
				System.out.println("Null lead ID encountered, skipping.");
			}
		}
	}

	public Set<String> getLeadStages() {
		// Assuming LeadStageRepository has a method to fetch stages
		List<Lead> leads = leadRepository.findAll();
		Set<String> leadStages = leads.stream().map(Lead::getLeadStage) // Extract lead stage
				.collect(Collectors.toSet()); // Collect into a Set
		return leadStages;

	}

	// to save new lead
	public Lead addLead(Lead lead) {
		// leadRepository.save(lead);
		if (lead != null) {
			if (lead.getLeadHistory() != null) {
				lead.getLeadHistory().setLeadCreation(LocalDateTime.now());
				lead.setLeadDate(LocalDate.now());
				if(lead.getSourceInfo()!=null){
					lead.getSourceInfo().setLeadDate(LocalDate.now());
				}else{
					lead.setSourceInfo(new SourceInfo());
					lead.getSourceInfo().setLeadDate(LocalDate.now());
				}
				leadRepository.save(lead);
			} else {
				LeadHistory history = new LeadHistory();
				history.setLeadCreation(LocalDateTime.now());
				lead.setLeadHistory(history);
				lead.setLeadDate(LocalDate.now());
				if(lead.getSourceInfo()!=null){
					lead.getSourceInfo().setLeadDate(LocalDate.now());
				}else{
					lead.setSourceInfo(new SourceInfo());
					lead.getSourceInfo().setLeadDate(LocalDate.now());
				}
				lead = leadRepository.save(lead);
			}
			sendNotification(1L, lead);
			sendNotification(8L, lead);
			sendNotification(18L, lead);

		}
		return lead;
	}

	// Fetch lead By leadId
	public Lead fetchLead(Long id) {
		try {
			Optional<Lead> dbLead = leadRepository.findById(id);
			if (dbLead.isPresent()) {
				return dbLead.get();
			} else
				return null;
		} catch (Exception e) {
			return null;
		}
	}

	// update lead using lead id
	public Lead updateLead(Long id, Lead leadDetails) {
		Optional<Lead> leadOptional = leadRepository.findById(id);

		if (leadOptional.isEmpty()) {
			return null;
		}

		Lead existingLead = leadOptional.get();

		// Update all fields from leadDetails to existingLead
		existingLead.setContactName(leadDetails.getContactName());
		existingLead.setMobileNumber(leadDetails.getMobileNumber());
		existingLead.setAlternateNumber(leadDetails.getAlternateNumber());
		existingLead.setEmailAddress(leadDetails.getEmailAddress());
		existingLead.setExpectedRevenue(leadDetails.getExpectedRevenue());
		existingLead.setLeadStage(leadDetails.getLeadStage());
		existingLead.setLeadOwner(leadDetails.getLeadOwner());
		
		existingLead.setLeadOwnerEmail(leadDetails.getLeadOwnerEmail());
		existingLead.setCategory(leadDetails.getCategory());
		existingLead.setAssignedManager(leadDetails.getAssignedManager());
		existingLead.setLeadTitle(leadDetails.getLeadTitle());
		existingLead.setExpectedClosingDate(leadDetails.getExpectedClosingDate());

		// Update source info if present
		if (leadDetails.getSourceInfo() != null) {
			if (existingLead.getSourceInfo() == null) {
				existingLead.setSourceInfo(leadDetails.getSourceInfo());
			} else {
				existingLead.getSourceInfo().setLeadSource(leadDetails.getSourceInfo().getLeadSource());
				existingLead.getSourceInfo().setCampaignTeam(leadDetails.getSourceInfo().getCampaignTeam());
				existingLead.getSourceInfo().setCampaignName(leadDetails.getSourceInfo().getCampaignName());
				existingLead.getSourceInfo().setCampaignContent(leadDetails.getSourceInfo().getCampaignContent());
			}
		}
		// update won info if it is present
		if (leadDetails.getWonInfo() != null) {
			if (existingLead.getWonInfo() == null) {
				existingLead.setWonInfo(leadDetails.getWonInfo());
			} else {
				existingLead.getWonInfo().setDealNoOfCents(leadDetails.getWonInfo().getDealNoOfCents());
				existingLead.getWonInfo().setDealDate(leadDetails.getWonInfo().getDealDate());
				existingLead.getWonInfo().setDealTotalValue(leadDetails.getWonInfo().getDealTotalValue());
				existingLead.getWonInfo().setDealDescription(leadDetails.getWonInfo().getDealDescription());
				existingLead.getWonInfo().setDealPrice(leadDetails.getWonInfo().getDealPrice());
			}
		}
		if (leadDetails.getLeadHistory() != null) {
			if (existingLead.getLeadHistory() == null) {
				existingLead.setLeadHistory(leadDetails.getLeadHistory());
			} else {
				existingLead.getLeadHistory().setLeadCreation(leadDetails.getLeadHistory().getLeadCreation());
				existingLead.getLeadHistory().setLastViewed(leadDetails.getLeadHistory().getLastViewed());
				existingLead.getLeadHistory().setModifiedTime(leadDetails.getLeadHistory().getModifiedTime());
			}
		}

		if (leadDetails.getLeadInfoExtnAttr() != null) {
			existingLead.setLeadInfoExtnAttr(leadDetails.getLeadInfoExtnAttr());
		}

		Lead updatedLead = leadRepository.save(existingLead);
		return updatedLead;
	}

	// from view leadform
	public Lead updateLead(Lead lead) {
		Lead existingLead = leadRepository.findById(lead.getLeadId())
				.orElseThrow(() -> new RuntimeException("Lead not found"));

		// Update all fields
		existingLead.setLeadTitle(lead.getLeadTitle());
		existingLead.setContactName(lead.getContactName());
		existingLead.setMobileNumber(lead.getMobileNumber());
		existingLead.setAlternateNumber(lead.getAlternateNumber());
		existingLead.setEmailAddress(lead.getEmailAddress());
		existingLead.setExpectedRevenue(lead.getExpectedRevenue());
		existingLead.setExpectedClosingDate(lead.getExpectedClosingDate());
		existingLead.setLeadOwner(lead.getLeadOwner());
		existingLead.setAssignedManager(lead.getAssignedManager());
		existingLead.setSiteVisited(lead.getSiteVisited());
		existingLead.setCategory(lead.getCategory());
		if(lead.getLeadOwnerEmail()!=null && !lead.getLeadOwnerEmail().isEmpty() && !lead.getLeadOwnerEmail().equalsIgnoreCase(existingLead.getLeadOwnerEmail())) {
			sendNotification(2L, existingLead);
			sendNotification(10L, existingLead);
			sendNotification(21L, lead);
		}
		if(lead.getAssignedManager()!=null && !lead.getAssignedManager().isEmpty() && !lead.getAssignedManager().equalsIgnoreCase(existingLead.getAssignedManager())) {
			sendNotification(2L, existingLead);
			sendNotification(10L, existingLead);
			sendNotification(21L, lead);
		}
		existingLead.setLeadOwnerEmail(lead.getLeadOwnerEmail());
		existingLead.setLeadStage(lead.getLeadStage());
		existingLead.setCategory(lead.getCategory());
		if(lead.getLeadInfoExtnAttr() != null && existingLead.getLeadInfoExtnAttr() != null) {
			if(lead.getLeadInfoExtnAttr().get("nextFollow-upOn")!=null &&
					!lead.getLeadInfoExtnAttr().get("nextFollow-upOn").equals(existingLead.getLeadInfoExtnAttr().get("nextFollow-upOn"))) {
				sendNotification(6L, existingLead);
				sendNotification(7L, existingLead);
				sendNotification(11L, existingLead);
				sendNotification(12L, existingLead);
				sendNotification(22L, lead);
				sendNotification(24L, lead);

			}
		}

		// Update sourceInfo
		if (lead.getSourceInfo() != null) {
			if (existingLead.getSourceInfo() == null) {
				existingLead.setSourceInfo(new SourceInfo());
			}
			existingLead.getSourceInfo().setLeadSource(lead.getSourceInfo().getLeadSource());
			existingLead.getSourceInfo().setCampaignName(lead.getSourceInfo().getCampaignName());
			existingLead.getSourceInfo().setCampaignTeam(lead.getSourceInfo().getCampaignTeam());
			existingLead.getSourceInfo().setCampaignContent(lead.getSourceInfo().getCampaignContent());
			existingLead.getSourceInfo().setSourceInfoExtnAttr(lead.getSourceInfo().getSourceInfoExtnAttr());
		}

		// Update leadHistory
		if (lead.getLeadHistory() != null) {
			if (existingLead.getLeadHistory() == null) {
				existingLead.setLeadHistory(new LeadHistory());
			}
			if (lead.getLeadHistory().getModifiedTime() != null) {
				existingLead.getLeadHistory().setModifiedTime(lead.getLeadHistory().getModifiedTime());
			}
			if (lead.getLeadHistory().getLastViewed() != null) {
				existingLead.getLeadHistory().setLastViewed(lead.getLeadHistory().getLastViewed());
			}
		}

		if (lead.getLeadInfoExtnAttr() != null) {
			existingLead.setLeadInfoExtnAttr(lead.getLeadInfoExtnAttr());
		}

		if(lead.getCallRecordDataEntity()!=null){
			existingLead.setCallRecordDataEntity(lead.getCallRecordDataEntity());
		}

		return leadRepository.save(existingLead);
	}

	public Lead updateLeadHistory(Long leadId, LeadHistory leadHistory) {
		Lead lead = leadRepository.findById(leadId).orElseThrow(() -> new RuntimeException("Lead not found"));

		if (lead.getLeadHistory() == null) {
			LeadHistory history = new LeadHistory();
			history.setLastViewed(leadHistory.getLastViewed());
			LeadHistory dbLead = leadHistoryRepository.save(history);

			lead.setLeadHistory(dbLead);
		} else
			lead.getLeadHistory().setLastViewed(leadHistory.getLastViewed());

		return leadRepository.save(lead);
	}

	// delete lead using leadiD
	public void deleteLead(Long leadId) {
		if (leadId != null) {

			try {
				Optional<Lead> lead = leadRepository.findById(leadId);
				System.out.println(lead.get().getSourceInfo().getSourceInfoId());
				System.out.println(leadId);
				leadRepository.deleteById(leadId);
				if (lead.get().getWonInfo().getWonInfoId() != null)
					wonInfoRepository.deleteById(lead.get().getWonInfo().getWonInfoId());
				if (lead.get().getSourceInfo().getSourceInfoId() != null)
					sourceInfoRepository.deleteById(lead.get().getSourceInfo().getSourceInfoId());
				if (lead.get().getLeadHistory().getLeadHistoryId() != null)
					leadHistoryRepository.deleteById(lead.get().getLeadHistory().getLeadHistoryId());

			} catch (Exception e) {
				System.err.println("Error deleting lead with ID: " + leadId + " - " + e.getMessage());
			}
		} else {
			System.out.println("Null lead ID encountered, skipping.");
		}

	}

	// import data bulk leads
	/**
	 * Processes a list of incoming leads and performs bulk import operations.
	 * Validates the leads, processes them in parallel, and updates the import
	 * result.
	 *
	 * @param incomingLeads The list of leads to be processed.
	 * @param filename      The name of the file associated with the import.
	 * @return A {@link BulkImportResult} object containing details of the import
	 *         operation,
	 *         including the number of inserted and rejected leads, or {@code null}
	 *         if an exception occurs.
	 * @throws IllegalArgumentException If validation of the leads fails.
	 */
	@Transactional
	public BulkImportResult processLeads(List<Lead> incomingLeads, String filename) {
		try {

			List<String> validationErrors = validateLeads(incomingLeads);
			if (!validationErrors.isEmpty()) {
				throw new IllegalArgumentException("Validation failed: " + String.join(", ", validationErrors));
			}

			BulkImportResult result = new BulkImportResult();
			result.setFileName(filename);
			result.setImportTime(LocalDateTime.now());
			result.setUpdatedBy(userRepository.findUsernameByEmail(getCurrentUsername()));

			ForkJoinPool forkJoinPool = new ForkJoinPool(PARALLELISM_LEVEL);
			ConcurrentLinkedQueue<Lead> rejectedLeads = new ConcurrentLinkedQueue<>();
			AtomicInteger insertedCount = new AtomicInteger(0);
			AtomicInteger rejectedCount = new AtomicInteger(0);

			try {
				forkJoinPool
						.submit(() -> incomingLeads.parallelStream().forEach(
								lead -> processSingleLead(lead, result, rejectedLeads, insertedCount, rejectedCount)))
						.get(TIMEOUT_MINUTES, TimeUnit.MINUTES);
			} catch (InterruptedException | ExecutionException | TimeoutException e) {
				log.error("Processing interrupted or timed out: {}", e.getMessage());
				Thread.currentThread().interrupt();
			} finally {
				forkJoinPool.close();
				forkJoinPool.shutdown();
			}

			result.setInserted(insertedCount.get());
			result.setRejected(rejectedCount.get());

			determineImportStatus(result, incomingLeads.size());
			saveImportHistory(result);

			return result;
		} catch (Exception e) {
			log.error("Exception in processLeads", e);
		}
		return null;
	}

	private List<String> validateLeads(List<Lead> leads) {
		List<String> errors = new ArrayList<>();
		for (int i = 0; i < leads.size(); i++) {
			Lead lead = leads.get(i);
			if (!StringUtils.hasText(lead.getMobileNumber())) {
				errors.add("Lead at index " + i + " has null or empty mobile number");
			}
			if (!StringUtils.hasText(lead.getLeadOwnerEmail())) {
				errors.add("Lead at index " + i + " has null or empty owner email");
			}
			if (lead.getLeadDate() == null) {
				errors.add("Lead at index " + i + " has null lead date");
			}
		}
		return errors;
	}

	private void processSingleLead(Lead newLead, BulkImportResult result,
			ConcurrentLinkedQueue<Lead> rejectedLeads,
			AtomicInteger insertedCount, AtomicInteger rejectedCount) {
		log.info("Processing : {} {}", newLead.getMobileNumber(), newLead.getLeadOwnerEmail());
		transactionTemplate.execute(new TransactionCallbackWithoutResult() {
			@Override
			protected void doInTransactionWithoutResult(TransactionStatus status) {
				Long existingLeadId = null;

				try {
					if (newLead.getSourceInfo() != null && newLead.getSourceInfo().getLeadSource() != null && newLead.getLeadOwnerEmail()!=null) {
						existingLeadId = entityManager.createQuery(
								"SELECT l.leadId FROM Lead l WHERE " +
										"l.mobileNumber = :mobileNumber" +
										" AND l.sourceInfo.leadSource = :leadSource" +
										" AND l.leadOwnerEmail = :leadOwnerEmail",
								Long.class)
								.setParameter("mobileNumber", newLead.getMobileNumber())
								.setParameter("leadSource", newLead.getSourceInfo().getLeadSource())
								.setParameter("leadOwnerEmail", newLead.getLeadOwnerEmail())
								.setMaxResults(1)
								.getSingleResult();
					}
				} catch (NoResultException e) {
					log.error("Error querying lead: {}", e);
				} catch (Exception e) {
					log.error("Error querying lead: {}", e);
//					rejectedLeads.add(newLead);
//					rejectedCount.incrementAndGet();
//					return;

				}

				if (existingLeadId != null) {
					insertedCount.incrementAndGet();
					return;
//					rejectedLeads.add(newLead);
//					rejectedCount.incrementAndGet();
//					newLead.setLeadId(existingLeadId);
				}
//				else {
					try {
						entityManager.merge(newLead);
						entityManager.flush();
						insertedCount.incrementAndGet();
					} catch (Exception e) {
						log.error("Error persisting lead: {}", e.getMessage());
						rejectedLeads.add(newLead);
						rejectedCount.incrementAndGet();
					}
//				}
			}
		});
	}

	private void updateLeadData(Lead existing, Lead newData) {
		existing.setLeadOwner(newData.getLeadOwner());
		existing.setContactName(newData.getContactName());
		existing.setAlternateNumber(newData.getAlternateNumber());
		existing.setEmailAddress(newData.getEmailAddress());
		existing.setLeadStage(newData.getLeadStage());
		existing.setExpectedRevenue(newData.getExpectedRevenue());
		existing.setSiteVisited(newData.getSiteVisited());
		existing.setLeadDate(newData.getLeadDate());
		existing.setLeadOwnerEmail(newData.getLeadOwnerEmail());
		existing.setLeadInfoExtnAttr(newData.getLeadInfoExtnAttr());
	}

	private void processChildEntities(Lead targetLead, Lead sourceLead) {
		// Process LeadHistory
		if (sourceLead.getLeadHistory() != null) {
			if (targetLead.getLeadHistory() == null) {
				targetLead.setLeadHistory(new LeadHistory());
			}
			updateLeadHistory(targetLead.getLeadHistory(), sourceLead.getLeadHistory());
		} else if (targetLead.getLeadHistory() == null) {
			LeadHistory history = new LeadHistory();
			history.setLeadCreation(LocalDateTime.now());
			targetLead.setLeadHistory(history);
		}

		// Process SourceInfo
		if (sourceLead.getSourceInfo() != null) {
			if (targetLead.getSourceInfo() == null) {
				targetLead.setSourceInfo(new SourceInfo());
			}
			updateSourceInfo(targetLead.getSourceInfo(), sourceLead.getSourceInfo());
		}

		// Process WonInfo
		if (sourceLead.getWonInfo() != null) {
			if (targetLead.getWonInfo() == null) {
				targetLead.setWonInfo(new WonInfo());
			}
			updateWonInfo(targetLead.getWonInfo(), sourceLead.getWonInfo());
		}
	}

	private void updateLeadHistory(LeadHistory target, LeadHistory source) {
		if (source.getLastViewed() != null)
			target.setLastViewed(source.getLastViewed());
		if (source.getModifiedTime() != null)
			target.setModifiedTime(source.getModifiedTime());
		if (target.getLeadCreation() == null)
			target.setLeadCreation(LocalDateTime.now());
	}

	private void updateSourceInfo(SourceInfo target, SourceInfo source) {
		if (source.getLeadSource() != null)
			target.setLeadSource(source.getLeadSource());
		if (source.getCampaignName() != null)
			target.setCampaignName(source.getCampaignName());
		if (source.getCampaignTeam() != null)
			target.setCampaignTeam(source.getCampaignTeam());
		if (source.getCampaignContent() != null)
			target.setCampaignContent(source.getCampaignContent());
		if (source.getLeadDate() != null)
			target.setLeadDate(source.getLeadDate());
		// Set createdBy to the current username
		target.setCreatedBy(getCurrentUsername());
	}

	private void updateWonInfo(WonInfo target, WonInfo source) {
		if (source.getDealDate() != null)
			target.setDealDate(source.getDealDate());
		if (source.getDealPrice() != 0)
			target.setDealPrice(source.getDealPrice());
		if (source.getDealNoOfCents() != 0)
			target.setDealNoOfCents(source.getDealNoOfCents());
		if (source.getDealTotalValue() != 0)
			target.setDealTotalValue(source.getDealTotalValue());
		if (source.getDealDescription() != null)
			target.setDealDescription(source.getDealDescription());
	}

	private void determineImportStatus(BulkImportResult result, int totalLeads) {
		if (result.getTotalProcessed() == totalLeads && result.getRejected() == 0) {
			result.setStatus(ImportStatus.SUCCESS);
		} else if (result.getRejected() == totalLeads) {
			result.setStatus(ImportStatus.FAILED);
		} else {
			result.setStatus(ImportStatus.PARTIAL_SUCCESS);
		}
	}

	private void saveImportHistory(BulkImportResult result) {
		LeadImportHistory history = new LeadImportHistory();
		history.setImportDate(result.getImportTime());
		history.setFileName(result.getFileName());
		history.setRecordsCreated(result.getInserted());
		history.setRecordsUpdated(result.getUpdated());
		history.setRecordsIgnored(result.getRejected());
		history.setStatus(result.getStatus().name());
		history.setUpdatedBy(result.getUpdatedBy());
		history.setUpdatedTime(LocalDateTime.now());
		importHistoryRepository.save(history);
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

	// Result and Status classes
	public static class BulkImportResult {
		private int inserted;
		private int updated;
		private int rejected;
		private List<Lead> rejectedLeads = new ArrayList<>();
		private String fileName;
		private LocalDateTime importTime;
		private String updatedBy;
		private ImportStatus status;

		public int getInserted() {
			return inserted;
		}

		public void setInserted(int inserted) {
			this.inserted = inserted;
		}

		public int getUpdated() {
			return updated;
		}

		public void setUpdated(int updated) {
			this.updated = updated;
		}

		public int getRejected() {
			return rejected;
		}

		public void setRejected(int rejected) {
			this.rejected = rejected;
		}

		public List<Lead> getRejectedLeads() {
			return rejectedLeads;
		}

		public void setRejectedLeads(List<Lead> rejectedLeads) {
			this.rejectedLeads = rejectedLeads;
		}

		public String getFileName() {
			return fileName;
		}

		public void setFileName(String fileName) {
			this.fileName = fileName;
		}

		public LocalDateTime getImportTime() {
			return importTime;
		}

		public void setImportTime(LocalDateTime importTime) {
			this.importTime = importTime;
		}

		public String getUpdatedBy() {
			return updatedBy;
		}

		public void setUpdatedBy(String updatedBy) {
			this.updatedBy = updatedBy;
		}

		public ImportStatus getStatus() {
			return status;
		}

		public void setStatus(ImportStatus status) {
			this.status = status;
		}

		public int getTotalProcessed() {
			return inserted + updated + rejected;
		}

		public void incrementInserted() {
			inserted++;
		}

		public void incrementUpdated() {
			updated++;
		}

		public void incrementRejected() {
			rejected++;
		}
	}

	public enum ImportStatus {
		SUCCESS, PARTIAL_SUCCESS, FAILED
	}

	// update bulk-leads data from mass edit
	public ResponseEntity<?> bulkLeadsMassUpdate(@RequestBody List<Lead> updatedLeads) {
		List<Lead> savedLeads = new ArrayList<>();
		List<String> errorMessages = new ArrayList<>();

		for (Lead updatedLead : updatedLeads) {
			try {
				// 1. Get existing lead reference
				Lead existingLead = leadRepository.findById(updatedLead.getLeadId())
						.orElseThrow(() -> new RuntimeException("Lead not found with id: " + updatedLead.getLeadId()));

				// 2. Update direct lead fields
				updateLeadFields(existingLead, updatedLead);

				// 3. Process WonInfo
				existingLead.setWonInfo(processWonInfo(updatedLead.getWonInfo(), existingLead.getWonInfo()));

				// 4. Process SourceInfo
				existingLead
						.setSourceInfo(processSourceInfo(updatedLead.getSourceInfo(), existingLead.getSourceInfo()));

				// 5. Save the lead
				savedLeads.add(leadRepository.save(existingLead));

			} catch (Exception e) {
				errorMessages.add("Lead ID " + updatedLead.getLeadId() + ": " + e.getMessage());
			}
		}

		Map<String, Object> response = new HashMap<>();
		response.put("successCount", savedLeads.size());
		response.put("failedCount", updatedLeads.size() - savedLeads.size());
		response.put("updatedLeads", savedLeads);

		if (!errorMessages.isEmpty()) {
			response.put("errors", errorMessages);
		}

		return ResponseEntity.ok(response);
	}

	private void updateLeadFields(Lead existing, Lead updated) {
		if (updated.getLeadStage() != null)
			existing.setLeadStage(updated.getLeadStage());
		if (updated.getLeadOwner() != null)
			existing.setLeadOwner(updated.getLeadOwner());
		if (updated.getLeadOwnerEmail() != null)
			existing.setLeadOwnerEmail(updated.getLeadOwnerEmail());
		if (updated.getContactName() != null)
			existing.setContactName(updated.getContactName());
		if (updated.getMobileNumber() != null)
			existing.setMobileNumber(updated.getMobileNumber());
		if (updated.getAlternateNumber() != null)
			existing.setAlternateNumber(updated.getAlternateNumber());
		if (updated.getEmailAddress() != null)
			existing.setEmailAddress(updated.getEmailAddress());
		if (updated.getExpectedRevenue() != null && updated.getExpectedRevenue().compareTo(BigDecimal.ZERO) != 0)
			existing.setExpectedRevenue(updated.getExpectedRevenue());
		if (updated.getExpectedClosingDate() != null)
			existing.setExpectedClosingDate(updated.getExpectedClosingDate());
		if (updated.getSiteVisited() != null)
			existing.setSiteVisited(updated.getSiteVisited());
		if (updated.getLeadDate() != null)
			existing.setLeadDate(updated.getLeadDate());
		if (updated.getCategory() != null)
			existing.setCategory(updated.getCategory());
		if (updated.getAssignedManager() != null)
			existing.setAssignedManager(updated.getAssignedManager());
		if (updated.getLeadTitle() != null)
			existing.setLeadTitle(updated.getLeadTitle());
		if (updated.getLeadInfoExtnAttr() != null)
			existing.setLeadInfoExtnAttr(updated.getLeadInfoExtnAttr());

	}

	private WonInfo processWonInfo(WonInfo updatedWonInfo, WonInfo existingWonInfo) {
		if (updatedWonInfo == null) {
			return null; // Remove the reference if null is passed
		}

		// Case 1: Updated WonInfo has ID - update existing record
		if (updatedWonInfo.getWonInfoId() != null) {
			WonInfo wonInfo = wonInfoRepository.findById(updatedWonInfo.getWonInfoId()).orElseThrow(
					() -> new RuntimeException("WonInfo not found with id: " + updatedWonInfo.getWonInfoId()));
			copyWonInfoData(updatedWonInfo, wonInfo);
			return wonInfoRepository.save(wonInfo);
		}

		// Case 2: No ID but has data - create new record
		if (hasWonInfoData(updatedWonInfo)) {
			WonInfo newWonInfo = new WonInfo();
			copyWonInfoData(updatedWonInfo, newWonInfo);
			return wonInfoRepository.save(newWonInfo);
		}

		// Case 3: No ID and no data - return existing record or null
		return existingWonInfo;
	}

	private boolean hasWonInfoData(WonInfo wonInfo) {
		return wonInfo != null && (wonInfo.getDealNoOfCents() != 0 || wonInfo.getDealTotalValue() != 0
				|| wonInfo.getDealPrice() != 0 || wonInfo.getDealDate() != null
				|| (wonInfo.getDealDescription() != null && !wonInfo.getDealDescription().isEmpty()));
	}

	private void copyWonInfoData(WonInfo source, WonInfo target) {
		if (source.getDealNoOfCents() != 0)
			target.setDealNoOfCents(source.getDealNoOfCents());
		if (source.getDealTotalValue() != 0)
			target.setDealTotalValue(source.getDealTotalValue());
		if (source.getDealPrice() != 0)
			target.setDealPrice(source.getDealPrice());
		if (source.getDealDate() != null)
			target.setDealDate(source.getDealDate());
		if (source.getDealDescription() != null)
			target.setDealDescription(source.getDealDescription());
	}

	private SourceInfo processSourceInfo(SourceInfo updatedSourceInfo, SourceInfo existingSourceInfo) {
		if (updatedSourceInfo == null) {
			return null; // Remove the reference if null is passed
		}

		// Case 1: Updated SourceInfo has ID - update existing record
		if (updatedSourceInfo.getSourceInfoId() != null) {
			SourceInfo sourceInfo = sourceInfoRepository.findById(updatedSourceInfo.getSourceInfoId()).orElseThrow(
					() -> new RuntimeException("SourceInfo not found with id: " + updatedSourceInfo.getSourceInfoId()));
			copySourceInfoData(updatedSourceInfo, sourceInfo);
			return sourceInfoRepository.save(sourceInfo);
		}

		// Case 2: No ID but has data - create new record
		if (hasSourceInfoData(updatedSourceInfo)) {
			SourceInfo newSourceInfo = new SourceInfo();
			copySourceInfoData(updatedSourceInfo, newSourceInfo);
			return sourceInfoRepository.save(newSourceInfo);
		}

		// Case 3: No ID and no data - return existing record or null
		return existingSourceInfo;
	}

	private boolean hasSourceInfoData(SourceInfo sourceInfo) {
		return sourceInfo != null && (sourceInfo.getLeadSource() != null || sourceInfo.getCampaignName() != null
				|| sourceInfo.getCampaignTeam() != null || sourceInfo.getCampaignContent() != null
				|| sourceInfo.getLeadDate() != null
				|| (sourceInfo.getCreatedBy() != null && !sourceInfo.getCreatedBy().isEmpty()));
	}

	private void copySourceInfoData(SourceInfo source, SourceInfo target) {
		if (source.getLeadSource() != null)
			target.setLeadSource(source.getLeadSource());
		if (source.getCampaignName() != null)
			target.setCampaignName(source.getCampaignName());
		if (source.getCampaignTeam() != null)
			target.setCampaignTeam(source.getCampaignTeam());
		if (source.getCampaignContent() != null)
			target.setCampaignContent(source.getCampaignContent());
		if (source.getLeadDate() != null)
			target.setLeadDate(source.getLeadDate());
		if (source.getCreatedBy() != null)
			target.setCreatedBy(source.getCreatedBy());
	}

	public Page<Lead> advancedSearch(SearchCriteriaList criteriaList, Pageable pageable) {
		Specification<Lead> specification = (root, query, criteriaBuilder) -> {
			List<Predicate> predicates = new ArrayList<>();
			boolean assignedManager = false;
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
				assignedManager = field.equalsIgnoreCase("assignedManager");
				if ((field.equalsIgnoreCase("leadOwner") || field.equalsIgnoreCase("assignedManager")) && (operation.equalsIgnoreCase("isCurrentUser")
						|| operation.equalsIgnoreCase("isNotCurrentUser")
						|| operation.equalsIgnoreCase("reportsTo"))) {
					User currentUser = userRepository.findByemail(getCurrentUsername());
					if (currentUser == null) {
						throw new RuntimeException("User not authenticated");
					}
					if (operation.equalsIgnoreCase("isCurrentUser")) {
						predicate = criteriaBuilder.equal(path, currentUser.getUsername());
					} else if (operation.equalsIgnoreCase("isNotCurrentUser")) {
						predicate = criteriaBuilder.notEqual(path, currentUser.getUsername());
					} else if (operation.equalsIgnoreCase("reportsTo")) {
						List<String> reportees = userRepository.findUserNameByManagerName(value);
						predicate = path.in(reportees);
					}
				} else if (operation.equalsIgnoreCase("date") || operation.equalsIgnoreCase("dateTime")) {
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

			Predicate predicate = getAuthorityPredicate(root, criteriaBuilder, assignedManager);
			if (predicate != null) {
				predicates.add(predicate);
			}
			return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
		};
		Page<Lead> leads = leadRepository.findAll(specification, pageable);
		log.info("Total leads found: " + leads.getTotalElements());
		return leads;
	}

	private Predicate getAuthorityPredicate(Root<Lead> root, CriteriaBuilder criteriaBuilder, boolean assignedManager) {
		String authority = getCurrentUserAuthority();
		User currentUser = userRepository.findByemail(getCurrentUsername());
		if(!assignedManager) {
			if (authority.equalsIgnoreCase("EMPLOYEE")) {
				return criteriaBuilder.equal(root.get("leadOwner"), currentUser.getUsername());
			} else if (authority.equalsIgnoreCase("MANAGER")) {
				List<String> reportees = userRepository.findUserNameByManagerName(currentUser.getUsername());
				reportees.add(currentUser.getUsername());
				return root.get("leadOwner").in(reportees);
			}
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

	private Path<?> getPath(Root<?> root, String key) {
		String[] parts = key.split("\\.");
		Path<?> path = root;
		for (String part : parts) {
			path = path.get(part);
			log.info("Path: " + path.getAlias() + " - " + path);
		}
		return path;
	}

	public Page<Lead> basicSearch(Map<String, String> params) {
		int page = 10;
		int size = 5;
		String sortDir = "asc";
		String sortBy = "leadId";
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
		Specification<Lead> specification = (root, query, criteriaBuilder) -> {
			List<Predicate> predicates = new ArrayList<>();

			for (Map.Entry<String, String> entry : params.entrySet()) {
				String key = entry.getKey();
				String value = entry.getValue();
				if (value == null || value.isEmpty()) {
					continue; // Skip empty values
				}
				predicates.add(criteriaBuilder.equal(getPath(root, key), value));
			}

//			Predicate predicate = getAuthorityPredicate(root, criteriaBuilder, assignedManager);
//			if (predicate != null) {
//				predicates.add(predicate);
//			}
			return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
		};

		Pageable pageable = PageRequest.of(page, size,
				sortDir.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending());

		return leadRepository.findAll(specification, pageable);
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

	public Long getLeadCountByAdvancedSearch(SearchCriteriaList searchCriteriaList) {
		Specification<Lead> specification = (root, query, criteriaBuilder) -> {
			List<Predicate> predicates = new ArrayList<>();
			boolean assignedManager = false;
			for (int i = 0; i < searchCriteriaList.getCriteriaList().size(); i++) {
				SearchCriteria criteria = searchCriteriaList.getCriteriaList().get(i);
				String operation = criteria.getOperation();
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

				if (field.equalsIgnoreCase("leadOwner") && (operation.equalsIgnoreCase("isCurrentUser")
						|| operation.equalsIgnoreCase("isNotCurrentUser")
						|| operation.equalsIgnoreCase("reportsTo"))) {
					User currentUser = userRepository.findByemail(getCurrentUsername());
					if (currentUser == null) {
						throw new RuntimeException("User not authenticated");
					}
					if (operation.equalsIgnoreCase("isCurrentUser")) {
						predicate = criteriaBuilder.equal(path, currentUser.getUsername());
					} else if (operation.equalsIgnoreCase("isNotCurrentUser")) {
						predicate = criteriaBuilder.notEqual(path, currentUser.getUsername());
					} else if (operation.equalsIgnoreCase("reportsTo")) {
						List<String> reportees = userRepository.findUserNameByManagerName(value);
						predicate = path.in(reportees);
					}
				} else if (operation.equalsIgnoreCase("date") || operation.equalsIgnoreCase("dateTime")) {
					predicate = getDatePredicate(criteriaBuilder, path, value, formatter, jsonField);
				} else {
					predicate = getOtherPredicate(criteriaBuilder, path, operation, value, jsonField);
				}

				if (i != 0) {
					String conjunction = searchCriteriaList.getOperations().get(i - 1);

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

			Predicate predicate = getAuthorityPredicate(root, criteriaBuilder, assignedManager);
			if (predicate != null) {
				predicates.add(predicate);
			}
			return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
		};

		return leadRepository.count(specification);
	}

	public BigDecimal getExpectedRevenueByAdvancedSearch(SearchCriteriaList searchCriteriaList) {
		CriteriaBuilder cb = entityManager.getCriteriaBuilder();
		CriteriaQuery<BigDecimal> cq = cb.createQuery(BigDecimal.class);
		Root<Lead> root = cq.from(Lead.class);

		cq.select(cb.sum(root.get("expectedRevenue")));

		List<Predicate> predicates = new ArrayList<>();
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd['T'HH:mm]");

		for (SearchCriteria criteria : searchCriteriaList.getCriteriaList()) {
			String operation = criteria.getOperation();
			String field = criteria.getKey();
			String value = criteria.getValue();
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
				if (field.equalsIgnoreCase("leadOwner") && (operation.equalsIgnoreCase("isCurrentUser")
						|| operation.equalsIgnoreCase("isNotCurrentUser")
						|| operation.equalsIgnoreCase("reportsTo"))) {
					User currentUser = userRepository.findByemail(getCurrentUsername());
					if (currentUser == null) {
						throw new RuntimeException("User not authenticated");
					}
					if (operation.equalsIgnoreCase("isCurrentUser")) {
						predicate = cb.equal(path, currentUser.getUsername());
					} else if (operation.equalsIgnoreCase("isNotCurrentUser")) {
						predicate = cb.notEqual(path, currentUser.getUsername());
					} else if (operation.equalsIgnoreCase("reportsTo")) {
						List<String> reportees = userRepository.findUserNameByManagerName(value);
						predicate = path.in(reportees);
					}
				} else if ("date".equalsIgnoreCase(operation) || "dateTime".equalsIgnoreCase(operation)) {
					predicate = getDatePredicate(cb, path, value, formatter, jsonField);
				} else {
					predicate = getOtherPredicate(cb, path, operation, value, jsonField);
				}

				if (predicate != null) {
					predicates.add(predicate);
				}
			} catch (Exception e) {
				log.error("Error processing field: " + field, e);
			}
		}

		Predicate predicate = getAuthorityPredicate(root, cb, false);
		if (predicate != null) {
			predicates.add(predicate);
		}
		if (!predicates.isEmpty()) {
			cq.where(cb.and(predicates.toArray(new Predicate[0])));
		}

		try {
			return entityManager.createQuery(cq).getSingleResult();
		} catch (Exception e) {
			log.error("Error in getExpectedRevenueByAdvancedSearch", e);
			return BigDecimal.ZERO;
		}
	}

	public List<Object[]> getCountByLeadStage() {
		List<String> excludedStages = Arrays.asList("CLOSED WON", "CLOSED LOST");
		CriteriaBuilder cb = entityManager.getCriteriaBuilder();
		CriteriaQuery<Object[]> cq = cb.createQuery(Object[].class);
		Root<Lead> root = cq.from(Lead.class);

		cq.multiselect(root.get("leadStage"), cb.count(root)).groupBy(root.get("leadStage"));
		cq.where(root.get("leadStage").in(excludedStages).not());
		cq.where(getAuthorityPredicate(root, cb, false));

		return entityManager.createQuery(cq).getResultList();
	}

	public List<Object[]> getCountByField(String fieldName, List<String> excludedStages, List<String> allowedStages) {
		CriteriaBuilder cb = entityManager.getCriteriaBuilder();
		CriteriaQuery<Object[]> cq = cb.createQuery(Object[].class);
		Root<Lead> root = cq.from(Lead.class);

		cq.multiselect(getPath(root, fieldName), cb.count(root)).groupBy(getPath(root, fieldName));
		if (excludedStages != null && !excludedStages.isEmpty()) {
			cq.where(cb.not(cb.lower(root.get("leadStage")).in(excludedStages.stream().map(String::toLowerCase).collect(Collectors.toList()))));
		}
		if (allowedStages != null && !allowedStages.isEmpty()) {
			cq.where(cb.lower(root.get("leadStage")).in(allowedStages.stream().map(String::toLowerCase).collect(Collectors.toList())));
		}
		Predicate authorityPredicate = getAuthorityPredicate(root, cb, false);
		if (authorityPredicate != null) {
			cq.where(authorityPredicate);
		}

		return entityManager.createQuery(cq).getResultList();
	}

	public void sendNotification(Long notificationTemplateId, Lead lead){
		CompletableFuture.runAsync(() -> {
			try {
				log.info("Notification for : {} {} {}", notificationTemplateId, lead.getAssignedManager(),
						lead.getLeadOwnerEmail());
				Map<String, Object> data = getLeadDetails(lead);
				if(data.get("leadInfoExtnAttr") != null) {
					data.put("dateOfSchedule", ((Map<String, Object>) data.get("leadInfoExtnAttr")).get("nextFollow-upOn"));
				}
				data.put("id",lead.getLeadId());
				data.put("module","lead");
				notificationService.sendNotification(notificationTemplateId, data);
			} catch (Exception e) {
				log.error("Error sending notification", e);
			}
		});
	}

	public Map<String,Object> getLeadDetails(Lead lead) {
		Map<String, Object> leadDetails = new HashMap<>();
		leadDetails.put("leadOwner", lead.getLeadOwner());
		leadDetails.put("contactName", lead.getContactName());
		leadDetails.put("mobileNumber", lead.getMobileNumber());
		leadDetails.put("alternateNumber", lead.getAlternateNumber());
		leadDetails.put("emailAddress", lead.getEmailAddress());
		leadDetails.put("leadStage", lead.getLeadStage());
		leadDetails.put("expectedRevenue", lead.getExpectedRevenue());
		leadDetails.put("expectedClosingDate", lead.getExpectedClosingDate());
		leadDetails.put("siteVisited", lead.getSiteVisited());
		leadDetails.put("leadTitle", lead.getLeadTitle());
		leadDetails.put("category", lead.getCategory());
		leadDetails.put("assignedManager", lead.getAssignedManager());
		leadDetails.put("leadDate", lead.getLeadDate());
		leadDetails.put("leadOwnerEmail", lead.getLeadOwnerEmail());

		if (lead.getSourceInfo() != null) {
			leadDetails.put("sourceInfo", lead.getSourceInfo());
		}
		if (lead.getWonInfo() != null) {
			leadDetails.put("wonInfo", lead.getWonInfo());
		}
		if (lead.getLeadHistory() != null) {
			leadDetails.put("leadHistory", lead.getLeadHistory());
		}
		if (lead.getCallRecordDataEntity() != null) {
			leadDetails.put("lastCallInfo", lead.getCallRecordDataEntity());
		}
		if (lead.getLeadInfoExtnAttr() != null) {
			leadDetails.put("leadInfoExtnAttr", lead.getLeadInfoExtnAttr());
		}

		return leadDetails;
	}

	public List<Lead> findLeadByMobileNumber(String mobileNumber){
		return leadRepository.findByMobileNumberIn(List.of(mobileNumber));
	}
}
