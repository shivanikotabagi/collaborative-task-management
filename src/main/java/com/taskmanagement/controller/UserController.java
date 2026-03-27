package com.taskmanagement.controller;

import com.taskmanagement.model.Task;
import com.taskmanagement.model.User;
import com.taskmanagement.repository.UserRepository;
import com.taskmanagement.service.TaskService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
@CrossOrigin(origins = "*")
public class UserController {

    private final TaskService taskService;
    private final UserRepository userRepository;

    public UserController(TaskService taskService, UserRepository userRepository) {
        this.taskService = taskService;
        this.userRepository = userRepository;
    }

    // GET MY TASKS
    @GetMapping("/tasks")
    public ResponseEntity<List<Task>> getMyTasks() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();

        User user = userRepository.findByUsername(username).orElse(null);
        if (user == null) return ResponseEntity.ok(List.of());

        return ResponseEntity.ok(taskService.getUserTasks(user.getId()));
    }

    // UPDATE TASK STATUS
    @PutMapping("/tasks/{taskId}/status")
    public ResponseEntity<Task> updateStatus(@PathVariable Long taskId,
                                             @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(taskService.updateStatus(taskId, body.get("status")));
    }
}