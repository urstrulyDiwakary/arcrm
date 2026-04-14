package com.arcrm.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.arcrm.model.TaskTransition;

@Repository
public interface TaskTransitionRepository extends JpaRepository<TaskTransition, Long> {
    // Custom query methods can be defined here if needed
    // For example, to find transitions by task ID:
    List<TaskTransition> findByTaskId(Long taskId);

}
