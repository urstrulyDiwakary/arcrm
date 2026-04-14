package com.arcrm.filter;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;

import com.arcrm.dto.SearchCriteria;
import com.arcrm.dto.SearchCriteriaList;
import com.arcrm.model.DistributionRule;
import com.arcrm.model.User;
import com.arcrm.service.impl.DistributionRuleService;
import com.arcrm.util.GlobalUserIndexManager;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class DistributionRuleFilter extends OncePerRequestFilter {

    @Autowired
    private DistributionRuleService distributionRuleService;

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		// Add your filter logic here
        log.info("DistributionRuleFilter is processing request: " + request.getRequestURI());
        // Fetch all distribution rules
        var distributionRules = distributionRuleService.getAllDistributionRules();
        if (distributionRules.isEmpty()) {
            log.warn("No distribution rules found. Skipping lead assignment.");
            filterChain.doFilter(request, response);
            return;
        }
        
        ContentCachingRequestWrapper requestWrapper = new ContentCachingRequestWrapper(request);

        for (DistributionRule rule : distributionRules) {
        	String searchCriteriaJson = (rule.getTemplate() != null) ? rule.getTemplate().getSearchCriteriaList() : null;
			if (matches(requestWrapper, searchCriteriaJson)) {
				log.info("Request matched distribution rule: {}", rule.getId());
	            List<User> users = rule.getUsers();
	            if (users == null || users.isEmpty()) {
	                log.warn("No users found in distribution rule: {}. Continuing to next rule.", rule.getId());
	                continue;
	            }

	            // Determine the next user in round-robin fashion
	            // Calculate next user index based on a custom logic or predefined field
	            int nextUserIndex = GlobalUserIndexManager.getNextUserIndex(rule.getId())!=null? GlobalUserIndexManager.getNextUserIndex(rule.getId()) :(rule.getId().hashCode() % users.size() + users.size()) % users.size();
	            User assignedUser = users.get(nextUserIndex);

	            // Update the request attributes with leadOwner and leadOwnerEmail
	            request.setAttribute("leadOwner", assignedUser.getUsername());
	            request.setAttribute("leadOwnerEmail", assignedUser.getEmail());

	            // Update the next user index for round-robin
	            // Assuming GlobalUserIndexManager is a utility class for managing user indices
	            // Define or import GlobalUserIndexManager in your project
	            GlobalUserIndexManager.setNextUserIndex(rule.getId(), (nextUserIndex + 1)%users.size());
	            log.info("Assigned leadOwner: {} and leadOwnerEmail: {} using distribution rule: {}", 
	                     assignedUser.getUsername(), assignedUser.getEmail(), rule.getId());
	            filterChain.doFilter(requestWrapper, response);
	            return;
			}
        }
        
        log.info("No distribution rule matched the request. Passing through without lead assignment.");
        filterChain.doFilter(requestWrapper, response);
	}

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        // Define conditions under which this filter should not apply
        String path = request.getRequestURI();
        log.info("Checking if DistributionRuleFilter should apply to path: {}", path);
        return !path.startsWith("/api/webhook-lead") && !path.startsWith("/api/facebook-lead-logs/create");
    }
    
    private boolean matches(ContentCachingRequestWrapper request, String searchCriteriaJson) throws IOException {
        if (searchCriteriaJson == null || searchCriteriaJson.isBlank()) {
            return true; // No criteria means it always matches.
        }
        
        ObjectMapper objectMapper = new ObjectMapper();
        SearchCriteriaList searchCriteria;
        try {
            searchCriteria = objectMapper.readValue(searchCriteriaJson, SearchCriteriaList.class);
        } catch (IOException e) {
            log.error("Error parsing search criteria JSON: {}", searchCriteriaJson, e);
            return false; // Don't match if criteria are broken.
        }

        if (searchCriteria.getCriteriaList() == null || searchCriteria.getCriteriaList().isEmpty()) {
            return true; // Empty criteria list means it matches.
        }

        Map<String, Object> bodyAsMap = getBodyAsMap(request, objectMapper);

        // Assuming AND operation for now, as per example.
        for (SearchCriteria item : searchCriteria.getCriteriaList()) {
            String requestValue = getValueFromRequest(request, bodyAsMap, item.getKey());
            
            if (!evaluateCriterion(item, requestValue)) {
                return false; // One criterion fails, the whole thing fails (for AND).
            }
        }
        
        return true;
    }

    private Map<String, Object> getBodyAsMap(ContentCachingRequestWrapper request, ObjectMapper mapper) {
        try {
            byte[] content = request.getContentAsByteArray();
            if (content.length > 0) {
                return mapper.readValue(content, new TypeReference<Map<String, Object>>() {});
            }
        } catch (IOException e) {
            log.warn("Could not parse request body as JSON.", e);
        }
        return Collections.emptyMap();
    }

    private String getValueFromRequest(ContentCachingRequestWrapper request, Map<String, Object> bodyMap, String key) {
        String value = request.getParameter(key);
        if (value != null) {
            return value;
        }
        if (bodyMap.containsKey(key)) {
            Object val = bodyMap.get(key);
            return (val != null) ? val.toString() : null;
        }
        return null;
    }

    private boolean evaluateCriterion(SearchCriteria item, String requestValue) {
        switch (item.getOperation().toLowerCase()) {
            case "isequals":
            case "equals":
                return item.getValue().equals(requestValue);
            case "notequals":
                if (requestValue == null) return true;
                List<String> valuesToNotMatch = Arrays.asList(item.getValue().split(","));
                return !valuesToNotMatch.contains(requestValue);
            case "iscurrentuser":
                log.warn("`isCurrentUser` operation is not supported in this context.");
                return false;
            default:
                log.warn("Unsupported operation in distribution rule criteria: {}", item.getOperation());
                return false;
        }
    }

}
