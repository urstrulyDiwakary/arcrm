package com.arcrm.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.arcrm.repository.TaskTransitionRepository;
import com.arcrm.model.TaskTransition;

import java.util.List;

@Service
public class TaskTransitionService {

    @Autowired
    private TaskTransitionRepository taskTransitionRepository;

    public void addTaskTransition(TaskTransition taskTransition) {
        taskTransitionRepository.save(taskTransition);
    }

    public List<TaskTransition> getTaskTransitionByTaskId(Long taskId) {
        return taskTransitionRepository.findByTaskId(taskId);
    }
}
