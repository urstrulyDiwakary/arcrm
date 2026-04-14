package com.arcrm.service.impl;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.arcrm.model.Task;
import com.arcrm.model.TaskTransition;
import com.arcrm.repository.TaskRepository;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class TaskService {

	@Autowired
	private TaskRepository taskRepository;

	@Autowired
	private TaskTransitionService taskTransitionService;

	public List<Task> getAllTasks() {
		return taskRepository.findAll();
	}

	public Task getTaskById(Long id) {
		return taskRepository.findById(id).orElse(null);
	}

	// Create a new task
	public Task createTask(Task task) {
		try {
			log.info("📥 Received Task Data: {}", task);

			// ✅ Save Task to DB
			Task savedTask = taskRepository.save(task);
			taskTransitionService.addTaskTransition(generateTaskTransition(savedTask));
			log.info("✅ Task Saved Successfully: {}", savedTask);
			return savedTask;

		} catch (Exception e) {
			log.error("❌ Error Creating Task: {}", e.getMessage());
			return null;
		}
	}

	private TaskTransition generateTaskTransition(Task savedTask) {
		TaskTransition taskTransition = new TaskTransition();
		taskTransition.setTaskId(savedTask.getTaskId());
		taskTransition.setTaskName(savedTask.getTaskName());
		taskTransition.setStatus(savedTask.getStatus());
		taskTransition.setAssignedTo(savedTask.getAssignedTo());
		taskTransition.setComments(savedTask.getComments());
		taskTransition.setCar(savedTask.getCar());
		taskTransition.setSiteVisitImage(savedTask.getSiteVisitImage());
		taskTransition.setCreatedTime(LocalDateTime.ofInstant(new Date().toInstant(), java.time.ZoneId.systemDefault()));
		taskTransition.setModifiedTime(LocalDateTime.ofInstant(new Date().toInstant(), java.time.ZoneId.systemDefault()));
		taskTransition.setFieldExecutive(savedTask.getFieldExecutive());
		return taskTransition;
	}

	// Update an existing task
	public Task updateTask(Long id, Task updatedTask, boolean taskStatusUpdated) {
		if (updatedTask != null){
				taskTransitionService.addTaskTransition(generateTaskTransition(updatedTask));
			return taskRepository.save(updatedTask);
		}
		else
			return null;

	}

	// Delete a task
	public void deleteTask(Long id) {
		taskRepository.deleteById(id);
	}

}