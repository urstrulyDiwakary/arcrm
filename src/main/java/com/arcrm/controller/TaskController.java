package com.arcrm.controller;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

import org.hibernate.Hibernate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.arcrm.exceptions.ResourceNotFoundException;
import com.arcrm.model.Lead;
import com.arcrm.model.Task;
import com.arcrm.model.TaskStatus;
import com.arcrm.model.TaskTransition;
import com.arcrm.model.User;
import com.arcrm.repository.LeadRepository;
import com.arcrm.repository.TaskRepository;
import com.arcrm.repository.UserRepository;
import com.arcrm.service.impl.NotificationService;
import com.arcrm.service.impl.TaskService;
import com.arcrm.service.impl.TaskTransitionService;

import lombok.extern.slf4j.Slf4j;

import java.util.Map;

@RestController
@RequestMapping("/api/tasks")
@Slf4j
public class TaskController {

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private LeadRepository leadRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TaskTransitionService taskTransitionService;

    @Autowired
    private TaskService taskService;

    @Autowired
    private NotificationService notificationService;

    @GetMapping
    @Transactional
    public ResponseEntity<?> getAllTasks() {
        try {
            String authority = getCurrentUserAuthority();
            List<Task> tasks = null;
            if("ADMIN".equalsIgnoreCase(authority)){
            tasks = taskRepository.findAll(Sort.by(Order.desc("createdTime")));
        } else if("EMPLOYEE".equalsIgnoreCase(authority)) {
            User currentUser = userRepository.findById(getCurrentUsername())
                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));
            tasks = taskRepository.findByAssignedToOrCreatedByOrderByCreatedTimeDesc(currentUser.getUsername(), currentUser.getUsername());
            }else if("MANAGER".equalsIgnoreCase(authority)) {
                User currentUser = userRepository.findById(getCurrentUsername())
                        .orElseThrow(() -> new ResourceNotFoundException("User not found"));
                List<String> reportees = userRepository.findUserNameByManagerName(currentUser.getUsername());
                reportees.add(currentUser.getUsername());
                log.info("Reportees : {}",reportees);
            tasks = taskRepository.findByAssignedToInOrCreatedByInOrderByCreatedTimeDesc(reportees, reportees);
        } 

            // Initialize lazy-loaded relationships
            tasks.forEach(task -> {
                if (task.getLead() != null) {
                    Hibernate.initialize(task.getLead());
                }
            });

            return ResponseEntity.ok(tasks);
        } catch (Exception e) {
            log.error("Exception in getAllTasks",e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error fetching tasks: " + e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getTaskById(@PathVariable Long id) {
        try {
            Optional<Task> task = taskRepository.findById(id);
            if (task.isPresent()) {
                // Initialize lazy-loaded relationships
                if (task.get().getLead() != null) {
                    Hibernate.initialize(task.get().getLead());
                }
                return ResponseEntity.ok(task.get());
            }
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error fetching task: " + e.getMessage());
        }
    }

    @PatchMapping("/{taskId}/view")
    public ResponseEntity<?> updateTaskLastViewedTime(@PathVariable Long taskId) {
        try {
            Task task = taskRepository.findById(taskId)
                    .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + taskId));

            task.setLastViewed(LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS));
            taskRepository.save(task);

            return ResponseEntity.ok().build();
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error updating last viewed time: " + e.getMessage());
        }
    }

    @PostMapping
    public ResponseEntity<?> createTask(@RequestBody Task task) {
        try {
            // Validate required fields
            if (task.getTaskName() == null || task.getTaskName().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Task name is required");
            }

            if (task.getAssignedTo() == null || task.getAssignedTo().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Task name is required");
            }

            // Set formatted timestamps (without nanoseconds)
            LocalDateTime now = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
            task.setCreatedTime(now);
            task.setModifiedTime(now);
            task.setLastViewed(now);
            if(task.getAssignedToEmail()==null || task.getAssignedToEmail().isEmpty())
                updateAssignedToEmail(task);
            User currentUser = userRepository.findByemail(getCurrentUsername());
            task.setCreatedBy(currentUser.getUsername());
            Task savedTask = taskService.createTask(task);
            updateLeadAssignedManager(task);
            sendNotification(15L, savedTask);
            sendNotification(16L, savedTask);
            sendNotification(4L, savedTask);
            sendNotification(5L, savedTask);
            sendNotification(20L, savedTask);
			sendNotification(23L, savedTask);
            sendNotification(13L, savedTask);
            sendNotification(30L, savedTask);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedTask);

        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body("Error creating task: " + e.getMessage());
        }
    }

    private void updateAssignedToEmail(Task task) {
        User assignedUser = userRepository.findByusername(task.getAssignedTo());
        task.setAssignedToEmail(assignedUser.getEmail());
    }

    private void updateLeadAssignedManager(Task task) {
        log.info("Inside updateLeadAssignedManager");
        try {
            Lead lead = task.getLead();
            lead.setAssignedManager(task.getAssignedTo());
            lead = leadRepository.save(lead);
            task.setLead(lead);
        } catch (Exception e){
            log.error("Exception in updateLeadAssignedManager",e);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateTask(@PathVariable Long id, @RequestBody Task taskData) {
        try {
            log.info("Task Data : {}", taskData);
            // Check if task exists
            Task existingTask = taskRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));
            boolean taskStatusUpdated = false;
            // Update fields
            if (taskData.getStatus() != null) {
                if ((taskData.getStatus() == TaskStatus.APPROVED ||
                        taskData.getStatus() == TaskStatus.REJECTED ||
                        taskData.getStatus() == TaskStatus.TRANSFERRED || 
                        taskData.getStatus() == TaskStatus.SITEVISITCLOSED ||
                        taskData.getStatus() == TaskStatus.OFFICEVISIT) &&
                        (taskData.getComments() == null || taskData.getComments().trim().isEmpty())) {
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Comments are required for this status");
                }

                if(taskData.getStatus() == TaskStatus.APPROVED && taskData.getCar()==null) {
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Car is required for this status");
                }

                if(taskData.getStatus() == TaskStatus.SITEVISITCLOSED && taskData.getSiteVisitImage()==null) {
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Image should be upload for this status");
                }
                    
            }
            if (taskData.getTaskName() != null) {
                existingTask.setTaskName(taskData.getTaskName().toString());
            }

            if (taskData.getDescription() != null) {
                existingTask.setDescription(taskData.getDescription());
            }

            if (taskData.getStatus() != null) {
                taskStatusUpdated = !existingTask.getStatus().equals(taskData.getStatus());
                existingTask.setStatus(taskData.getStatus());
            }

            if (taskData.getAssignedTo() != null) {
                existingTask.setAssignedTo(taskData.getAssignedTo());
            }

            if (taskData.getDueDate() != null) {
                existingTask.setDueDate(taskData.getDueDate());
                if(taskData.getDueDate().compareTo(existingTask.getDueDate())!=0){
                    sendNotification(15L, existingTask);
                    sendNotification(16L, existingTask);
                    sendNotification(4L, existingTask);
                    sendNotification(5L, existingTask);
                    sendNotification(20L, existingTask);
                    sendNotification(23L, existingTask);
                    sendNotification(13L, existingTask);
                }
            }
            
            if (taskData.getComments() != null) {
                existingTask.setComments(taskData.getComments());
            }

            if (taskData.getCar() != null) {
                existingTask.setCar(taskData.getCar());
            }

            updateAssignedToEmail(taskData);
            if (taskData.getAssignedToEmail()!= null) {
                if(!taskData.getAssignedToEmail().equalsIgnoreCase(existingTask.getAssignedToEmail())){
                    sendNotification(15L, taskData);
                    sendNotification(16L, taskData);
                    sendNotification(4L, taskData);
                    sendNotification(5L, taskData);
                    sendNotification(20L, taskData);
                    sendNotification(23L, taskData);
                    sendNotification(13L, taskData);
                } else if (taskData.getDueDate()!=null && !taskData.getDueDate().isEqual(existingTask.getDueDate())){
                    sendNotification(15L, taskData);
                    sendNotification(16L, taskData);
                    sendNotification(4L, taskData);
                    sendNotification(5L, taskData);
                    sendNotification(20L, taskData);
                    sendNotification(23L, taskData);
                    sendNotification(13L, taskData);
                }

                existingTask.setAssignedToEmail(taskData.getAssignedToEmail());
            }

            if(taskData.getFieldExecutive()!=null){
                if(taskData.getFieldExecutive()!=null && !taskData.getFieldExecutive().equalsIgnoreCase(existingTask.getFieldExecutive())){
                    sendNotification(30L, taskData);
                }
                existingTask.setFieldExecutive(taskData.getFieldExecutive());
                existingTask.setFieldExecutiveEmail(taskData.getFieldExecutiveEmail());

            }
            existingTask.setSiteVisitImage(taskData.getSiteVisitImage());
            // Handle lead update
            if (taskData.getLead() != null) {
                Optional<Lead> lead = leadRepository.findById(taskData.getLead().getLeadId());
                if (lead.isPresent()) {
                    existingTask.setLead(lead.get());
                }
            } else {
                existingTask.setLead((Lead) null); // Explicit cast to avoid ambiguity
            }

            // Update timestamp
            existingTask.setModifiedTime(LocalDateTime.now());

            // Save updates
            Task updatedTask = taskService.updateTask(id, existingTask, taskStatusUpdated);

            return ResponseEntity.ok(updatedTask);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Invalid status value");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error updating task: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTask(@PathVariable Long id) {
        try {
            if (!taskRepository.existsById(id)) {
                return ResponseEntity.notFound().build();
            }

            taskRepository.deleteById(id);
            return ResponseEntity.noContent().build();

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error deleting task: " + e.getMessage());
        }
    }

    @GetMapping("/taskTransition/{taskId}")
    public ResponseEntity<?> getTaskTransitionByTaskId(@PathVariable Long taskId) {
        try {
            List<TaskTransition> taskTransitions = taskTransitionService.getTaskTransitionByTaskId(taskId);
            return ResponseEntity.ok(taskTransitions);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error fetching task transitions: " + e.getMessage());
        }
    }

    public void sendNotification(Long notificationTemplateId, Task task){
		CompletableFuture.runAsync(() -> {
			try {
                log.info("Notification for {} {}",notificationTemplateId, task.getTaskName());
                Map<String, Object> data = null;
                if(notificationTemplateId!=30L){
                    data = getTaskDetails(task);
                } else {
                    data = getFieldExecutiveTaskDetails(task);
                }
				if(task.getDueDate() != null) {
					data.put("dateOfSchedule", task.getDueDate().toString());
				}
				notificationService.sendNotification(notificationTemplateId, data);
			} catch (Exception e) {
				log.error("Error sending notification", e);
			}
		});
	}

    private Map<String, Object> getTaskDetails(Task task) {
        Map<String, Object> data = new HashMap<>(); 
        data.put("id", task.getTaskId() != null ? task.getTaskId() : "");
        data.put("taskName", task.getTaskName() != null ? task.getTaskName() : "");
        data.put("description", task.getDescription() != null ? task.getDescription() : "");
        data.put("status", task.getStatus() != null ? task.getStatus().name() : "");
        data.put("assignedTo", task.getAssignedTo() != null ? task.getAssignedTo() : "");
        data.put("assigneeEmail", task.getAssignedToEmail() != null ? task.getAssignedToEmail() : "");
        data.put("dueDate", task.getDueDate() != null ? task.getDueDate().toString() : "");
        data.put("comments", task.getComments() != null ? task.getComments() : "");
        data.put("car", task.getCar() != null ? task.getCar() : "");
        data.put("module","task");
        data.put("fieldExecutive", task.getFieldExecutive() != null ? task.getFieldExecutive() : "");
        data.put("fieldExecutiveEmail", task.getFieldExecutiveEmail() != null ? task.getFieldExecutiveEmail() : "");
        return data;
    }

    private Map<String, Object> getFieldExecutiveTaskDetails(Task task) {
        Map<String, Object> data = new HashMap<>();
        data.put("id", task.getTaskId() != null ? task.getTaskId() : "");
        data.put("taskName", task.getTaskName() != null ? task.getTaskName() : "");
        data.put("description", task.getDescription() != null ? task.getDescription() : "");
        data.put("status", task.getStatus() != null ? task.getStatus().name() : "");
        data.put("dueDate", task.getDueDate() != null ? task.getDueDate().toString() : "");
        data.put("comments", task.getComments() != null ? task.getComments() : "");
        data.put("car", task.getCar() != null ? task.getCar() : "");
        data.put("module","task");
        data.put("assignedTo", task.getFieldExecutive() != null ? task.getFieldExecutive() : "");
        data.put("assigneeEmail", task.getFieldExecutiveEmail() != null ? task.getFieldExecutiveEmail() : "");
        return data;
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
    
}

/*
 * @RestController
 * 
 * @RequestMapping("/api/tasks") public class TaskController {
 * 
 * @Autowired private TaskService taskService;
 * 
 * // Get all tasks
 * 
 * @GetMapping public List<Task> getAllTasks() { return
 * taskService.getAllTasks(); }
 * 
 * // Get a specific task by ID
 * 
 * @GetMapping("/{id}") public Task getTaskById(@PathVariable Long id) { return
 * taskService.getTaskById(id); }
 * 
 * // Create a new task
 * 
 * public ResponseEntity<?> createTask(@RequestBody Task task) { try {
 * System.out.println("📥 Received Task Data: " + task);
 * 
 * // ✅ Save Task to DB Task savedTask = taskService.createTask(task);
 * System.out.println("✅ Task Saved Successfully: " + savedTask); return
 * ResponseEntity.ok(savedTask);
 * 
 * } catch (Exception e) { System.err.println("❌ Error Creating Task: " +
 * e.getMessage()); return
 * ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).
 * body("Error creating task."); } }
 * 
 * // Update an existing task
 * 
 * @PutMapping("/{id}") public Task updateTask(@PathVariable Long
 * id, @RequestBody Task updatedTask) { if (updatedTask != null) return
 * taskService.updateTask(id, updatedTask); else return null;
 * 
 * }
 * 
 * // Delete a task
 * 
 * @DeleteMapping("/{id}") public void deleteTask(@PathVariable Long id) {
 * taskService.deleteTask(id); } }
 */