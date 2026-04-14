
package com.arcrm.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.arcrm.model.Task;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByAssignedToEmail(String email);

    List<Task> findByAssignedToEmailIn(List<String> reportees);

    List<Task> findByAssignedToInOrCreatedByInOrderByCreatedTimeDesc(List<String> reportees, List<String> reportees2);

    List<Task> findByAssignedToOrCreatedByOrderByCreatedTimeDesc(String email, String createdBy);
}
