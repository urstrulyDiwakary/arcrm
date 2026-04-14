package com.arcrm.controller;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.jfree.util.Log;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.method.P;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.arcrm.dto.SearchCriteria;
import com.arcrm.dto.SearchCriteriaList;
import com.arcrm.model.CallRecordDataEntity;
import com.arcrm.model.Lead;
import com.arcrm.model.LeadHistory;
import com.arcrm.model.SourceInfo;
import com.arcrm.model.Webhook;
import com.arcrm.model.WebhookLogs;
import com.arcrm.service.AuditLogService;
import com.arcrm.service.WebhookLogsService;
import com.arcrm.service.WebhookService;
import com.arcrm.service.impl.LeadService;
import com.arcrm.service.impl.LeadService.BulkImportResult;
import com.google.api.Http;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;

import com.arcrm.repository.LeadRepository;

@RestController
@RequestMapping("/api")
@Slf4j
public class LeadController {

	
	//*****  STARTED added  Srinath code
	
	@Autowired
	private LeadService leadService;
	@Autowired
	private WebhookLogsService webhookLogsService; // ✅ Use instance variable
	@Autowired
	private WebhookService webhookService;
	private final LeadRepository leadRepository; // ✅ Use instance variable

	@Autowired
	private AuditLogService auditLogService;// ✅ Use instance variable

    public LeadController(LeadRepository leadRepository) {
        this.leadRepository = leadRepository;
    }
  //*****  ENDED added  Srinath code
    
    
	
//	@Autowired
//	private LeadService leadService;   ********** comented because of duplicated changes because of srinath code **********

	// fetch all the leads which are present in database
	@GetMapping("/leads")
	public List<Lead> getAllTheLeads() {
		//System.out.println(leadService.getAllLeads());
		//return leadService.getAllLeads();    OLD CODE
		
		
		 List<Lead> leads = leadService.getAllLeads();
		 return leads;

	}

	// fetch leads based on user who are currently logged in
	@GetMapping("/leadsUser")
	public List<Lead> getLeadsByCurrentUser() {
		List<Lead> l = leadService.getAllLeadsByUser();
		//System.out.println(l);
		return l;

	}

	// this method will delete the leads in leads table based on lead Id's
	@DeleteMapping("/delete")
	public ResponseEntity<String> deleteLeads(@RequestBody List<Long> leadIds, HttpServletRequest request) {
		if (leadIds == null || leadIds.isEmpty()) {
			return new ResponseEntity<>("No lead IDs provided", HttpStatus.BAD_REQUEST);
		}

		try {
			// Gather audit info
	        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
	        String username = (auth != null) ? auth.getName() : "Anonymous";
	        String device = request.getHeader("User-Agent");
	        String ip = request.getRemoteAddr();

	        // Log audit
	        auditLogService.log(
	            username,
	            "Leads",
	            "BULK DELETE",
	            "Deleted lead IDs: " + leadIds.toString(),
	            device,
	            ip
	        );
			
			leadService.deleteLeads(leadIds);
			return new ResponseEntity<>("Leads deleted successfully", HttpStatus.OK);
		} catch (Exception e) {
			return new ResponseEntity<>("Failed to delete leads: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@DeleteMapping("/deleteOneLead")
	public ResponseEntity<String> deleteOnelead(@RequestBody Lead lead, HttpServletRequest request) {
		if (lead == null || lead.getLeadId() == null) {
			return new ResponseEntity<>("No lead provided or lead ID is missing", HttpStatus.BAD_REQUEST);
		}

		try {
			Authentication auth = SecurityContextHolder.getContext().getAuthentication();
	        String username = (auth != null) ? auth.getName() : "Anonymous";
	        String device = request.getHeader("User-Agent");
	        String ip = request.getRemoteAddr();

	        // Log the delete action
	        auditLogService.log(
	            username,
	            "Leads",
	            "DELETED",
	            "Deleted Lead with ID: " + lead.getLeadId(),
	            device,
	            ip
	        );
			// Assuming you have a service to handle deletion
			leadService.deleteLead(lead.getLeadId());
			System.out.println(lead);
			return new ResponseEntity<>("Lead deleted successfully", HttpStatus.OK);
		} catch (Exception e) {
			return new ResponseEntity<>("Failed to delete lead: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	// to add the new lead into the Database
	@PostMapping("/add")
	public ResponseEntity<?> addLead(@RequestBody Lead lead, HttpServletRequest request) {
		try{
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
	        String username = (auth != null) ? auth.getName() : "Anonymous";

	        // Device & IP (location)
	        String device = request.getHeader("User-Agent");
	        String ip = request.getRemoteAddr();

		auditLogService.log(
             username,
             "Leads",
             "CREATED",
             "Created Lead",
             device,
             ip
     );}
		catch(Exception e) {

		}
		lead = leadService.addLead(lead);
		return ResponseEntity.ok(lead);
	}

	// Get list of leadStages which are present in database
	@GetMapping("/leadstages")
	public ResponseEntity<Set<String>> getLeadStages() {
		Set<String> leadStages = leadService.getLeadStages();
		System.out.println(leadStages);
		return ResponseEntity.ok(leadStages);
	}

//	// fetch lead by lead Id
//	@GetMapping("/{id}")
//	public ResponseEntity<Lead> getLeadById(@PathVariable Long id) {
//		try {
//			Lead lead = leadService.fetchLead(id);
//			if (lead != null) {
//				return ResponseEntity.ok(lead);
//			} else {
//				return ResponseEntity.notFound().build();
//			}
//		} catch (Exception e) {
//			return ResponseEntity.internalServerError().build();
//		}
//	}
//	
//	// ✅ Fetch Lead by leadId    ***********  added srinath code to fetch leads ***********  START
//		@GetMapping("/leads/{id}")
//		public ResponseEntity<Lead> getLeadById(@PathVariable Long id) {
//		    Optional<Lead> lead = leadRepository.findById(id);
//		    return lead.map(ResponseEntity::ok)
//		               .orElseGet(() -> ResponseEntity.notFound().build());
//		}
//	
//		// ✅ Fetch Lead by leadId    ***********  added srinath code to fetch leads ***********  END
	
	
	
	@GetMapping({"/leads/{id}", "/{id}"})
	public ResponseEntity<Lead> getLeadById(@PathVariable Long id) {
	    try {
	        Optional<Lead> lead = leadRepository.findById(id);
	        return lead.map(ResponseEntity::ok)
	                   .orElseGet(() -> ResponseEntity.notFound().build());
	    } catch (Exception e) {
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
	    }
	}

	

	@GetMapping("/{leadId}")
	public ResponseEntity<Lead> getLead(@PathVariable Long leadId) {
		Lead lead = leadService.fetchLead(leadId);
		return ResponseEntity.ok(lead);
	}

	@PutMapping("/update")
	public ResponseEntity<String> updateLead(@RequestBody Lead lead, HttpServletRequest request) {

		System.out.println(lead);

		if (lead.getLeadId() == null) {
			return ResponseEntity.badRequest().body("Lead ID is required");
		}

		try{
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
	    String username = (auth != null) ? auth.getName() : "Anonymous";
	    String device = request.getHeader("User-Agent");
	    String ip = request.getRemoteAddr();

	    auditLogService.log(
	        username,
	        "Leads",
	        "UPDATED",
	        "Updated ",
	        device,
	        ip
	    );
	} catch (Exception e) {}
		leadService.updateLead(lead.getLeadId(), lead);
		return ResponseEntity.ok("Lead updated");
	}

	@PutMapping("/{leadId}")
	public ResponseEntity<Lead> updateLead(@PathVariable Long leadId, @RequestBody Lead lead) {
		log.info("Lead to updated : {}",lead);

		if (lead == null || !leadId.equals(lead.getLeadId())) {
			return ResponseEntity.badRequest().build();
		}

		// Ensure leadHistory exists and set modified time
		if (lead.getLeadHistory() == null) {
			lead.setLeadHistory(new LeadHistory());
		}
		lead.getLeadHistory().setModifiedTime(LocalDateTime.now());

		Lead updatedLead = leadService.updateLead(lead);
		return ResponseEntity.ok(updatedLead);
	}

	@PatchMapping("/{leadId}/history")
	public ResponseEntity<Lead> updateLeadHistory(@PathVariable Long leadId, @RequestBody LeadHistory leadHistory) {
		log.info("Lead History : {}",leadHistory);
		Lead updatedLead = leadService.updateLeadHistory(leadId, leadHistory);
		return ResponseEntity.ok(updatedLead);
	}

	@DeleteMapping("/{leadId}")
	public ResponseEntity<String> deleteLead(@PathVariable Long leadId) {
		leadService.deleteLead(leadId);
		return ResponseEntity.ok("Lead deleted");
	}


	// Bulk lead import endpoint
	@PostMapping("/import")
	public ResponseEntity<?> importBulkLeads(@RequestBody List<Lead> leads, 
	                                       @RequestParam(required = false) String filename, HttpServletRequest request) {
		// System.out.println(leads.size());
		// leads.stream().forEach(lead -> System.out.println(lead));
		
	    try {
	        if (leads == null || leads.isEmpty()) {
	            return ResponseEntity.badRequest()
	                .body(Map.of("status", "error", 
	                            "message", "No leads provided",
	                            "errorType", "VALIDATION_ERROR"));
	        }
	        
	        if (leads.size() > 10000) {
	            return ResponseEntity.badRequest()
	                .body(Map.of("status", "error",
	                            "message", "Maximum 10000 leads per import allowed",
	                            "errorType", "VALIDATION_ERROR"));
	        }

			try {
				Authentication auth = SecurityContextHolder.getContext().getAuthentication();
	        String username = (auth != null) ? auth.getName() : "Anonymous";
	        String device = request.getHeader("User-Agent");
	        String ip = request.getRemoteAddr();

	        // Audit message
	        String details = "Imported " + leads.size() + " leads"
	                + (filename != null ? " from file: " + filename : "");

	        auditLogService.log(
	                username,
	                "Leads",
	                "IMPORT",
	                details,
	                device,
	                ip
	        );

			} catch (Exception e) {
				// TODO: handle exception
			}
	        
	        BulkImportResult result = leadService.processLeads(leads, filename);
	        return ResponseEntity.ok(result);
	        
	    } catch (Exception e) {
	        log.error("Import failed", e);
	        return ResponseEntity.internalServerError()
	            .body(Map.of("status", "error", 
	                        "message", "Import failed: " + e.getMessage(),
							"errorType", "SERVER_ERROR"));
		}
	}

	@PutMapping("bulk-update")
	public ResponseEntity<?> updateBulkLeads(@RequestBody List<Lead> leads) {
		//System.out.println(leads);
		return leadService.bulkLeadsMassUpdate(leads);
	}

	@PostMapping("/advanced-search")
	public ResponseEntity<Page<Lead>> advancedSearch(
			@RequestBody SearchCriteriaList searchCriteriaList,
			@RequestParam(required = false, defaultValue = "0") int page,
			@RequestParam(required = false, defaultValue = "10") int size,
			@RequestParam(required = false, defaultValue = "leadId") String sortBy,
			@RequestParam(required = false, defaultValue = "desc") String sortDirection) {
		try {
			Pageable pageable = PageRequest.of(page, size);
			if (sortDirection.equalsIgnoreCase("desc")) {
				pageable = PageRequest.of(page, size, org.springframework.data.domain.Sort.by(sortBy).descending());
			} else {
				pageable = PageRequest.of(page, size, org.springframework.data.domain.Sort.by(sortBy).ascending());
			}
			Page<Lead> leads = leadService.advancedSearch(searchCriteriaList, pageable);
			// if (leads.isEmpty()) {
			// 	return ResponseEntity.noContent().build();
			// }
			return ResponseEntity.ok(leads);
		} catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(null);
		}
	}

	@GetMapping("/basic-search")
    public ResponseEntity<Page<Lead>> basicSearch(
            @RequestParam Map<String, String> params) {
        return ResponseEntity.ok(leadService.basicSearch(params));
    }

	@PostMapping("/webhook-lead")
	public ResponseEntity<String> createLeadFromWebhook(@RequestParam(required = true) Long id, @RequestBody Lead lead, HttpServletRequest request) {
		log.info("Received webhook lead from source: {}", id);
		log.info("Username : {} and Email : {}",request.getAttribute("leadOwner"), request.getAttribute("leadOwnerEmail"));
		
		WebhookLogs webhookLog = new WebhookLogs();
		webhookLog.setWebHookId(id);
		try {
			Webhook webhook = webhookService.getWebhookById(id);
			if(lead.getSourceInfo() == null) {
				SourceInfo sourceInfo = new SourceInfo();
				sourceInfo.setLeadSource(webhook.getLeadSource());
				lead.setSourceInfo(sourceInfo);
			} else {
				lead.getSourceInfo().setLeadSource(webhook.getLeadSource());
			}
			lead.setLeadOwner((String) request.getAttribute("leadOwner"));
			lead.setLeadOwnerEmail((String) request.getAttribute("leadOwnerEmail"));
			leadService.addLead(lead);
			webhookLog.setCreatedAt(LocalDateTime.now());
			webhookLog.setStatus("SUCCESS");
			webhookLogsService.addWebhookLog(webhookLog);
			return ResponseEntity.ok("Lead created successfully from webhook!");
		} catch (Exception e) {
			log.error("Failed to create lead from webhook", e);
			webhookLog.setCreatedAt(LocalDateTime.now());
			webhookLog.setStatus("FAILED");
			webhookLog.setFailedReason(e.getMessage());
			webhookLogsService.addWebhookLog(webhookLog);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to create lead: " + e.getMessage());
		}
	}
}
