package com.arcrm.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.arcrm.dto.DailyCallSummary;
import com.arcrm.model.CallRecordDataEntity;
import com.arcrm.model.User;
import com.arcrm.repository.UserRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Predicate;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class CallTrackingService {

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private UserRepository userRepository;

    public List<DailyCallSummary> getDailySummary(LocalDate start, LocalDate end, List<String> userNames) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Object[]> cq = cb.createQuery(Object[].class);
        Root<CallRecordDataEntity> root = cq.from(CallRecordDataEntity.class);

        Expression<LocalDate> dateExpr = cb.function("date", LocalDate.class, root.get("startTime"));
        Path<String> callerNamePath = root.get("callerName");

        Expression<Long> dialedCalls = cb.sum(cb.<Long>selectCase()
                .when(cb.equal(root.get("callType"), "OUTGOING"), 1L)
                .otherwise(0L));

        Expression<Long> receivedCalls = cb.sum(cb.<Long>selectCase()
                .when(cb.equal(root.get("callType"), "INCOMING"), 1L)
                .otherwise(0L));

        Expression<Long> missedCalls = cb.sum(cb.<Long>selectCase()
                .when(cb.isFalse(root.get("answered")), 1L)
                .otherwise(0L));

        Expression<Long> longestCall = cb.max(root.get("callDuration"));
        Expression<Long> totalDuration = cb.sum(root.get("callDuration"));

        List<Predicate> predicates = new ArrayList<>();
        predicates.add(cb.between(cb.function("date", LocalDate.class, root.get("startTime")), start, end));

        if (userNames != null && !userNames.isEmpty()) {
            predicates.add(root.get("callerName").in(userNames));
        }

        
        Predicate authorityPredicate = getAuthorityPredicate(root, cb);
                if(authorityPredicate != null){
                    predicates.add(authorityPredicate);
                }

        cq.multiselect(
                callerNamePath,
                dialedCalls,
                receivedCalls,
                missedCalls,
                longestCall,
                totalDuration
        ).where(cb.and(predicates.toArray(new Predicate[0])))
         .groupBy(callerNamePath);
//         .orderBy(cb.asc(dateExpr));

        List<Object[]> results = entityManager.createQuery(cq).getResultList();

        List<DailyCallSummary> summaries = new ArrayList<>();
        for (Object[] row : results) {
            summaries.add(new DailyCallSummary(
                    null,
                    (String) row[0],
                    (Long) row[1],
                    (Long) row[2],
                    (Long) row[3],
                    (Long) row[4],
                    (Long) row[5]
            ));
        }

        return summaries;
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

}
