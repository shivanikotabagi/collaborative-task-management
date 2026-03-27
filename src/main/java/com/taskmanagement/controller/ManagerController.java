package com.taskmanagement.controller;

import com.taskmanagement.dto.TaskDTO;
import com.taskmanagement.model.Task;
import com.taskmanagement.service.ManagerService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/manager")
@CrossOrigin(origins = "*")
public class ManagerController {

    private final ManagerService managerService;

    public ManagerController(ManagerService managerService) {
        this.managerService = managerService;
    }

    // GET TEAM TASKS
    @GetMapping("/tasks")
    public ResponseEntity<List<Task>> getTeamTasks() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Long managerId = Long.parseLong(auth.getName()); // or get from user service if needed
        return ResponseEntity.ok(managerService.getTeamTasks(managerId));
    }

    // CREATE TASK
    @PostMapping("/tasks")
    public ResponseEntity<Task> createTask(@RequestBody TaskDTO taskDTO) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Long managerId = Long.parseLong(auth.getName());
        return ResponseEntity.ok(managerService.createTask(taskDTO, managerId));
    }

    // UPDATE TASK
    @PutMapping("/tasks/{taskId}")
    public ResponseEntity<Task> updateTask(@PathVariable Long taskId,
                                           @RequestBody TaskDTO taskDTO) {
        return ResponseEntity.ok(managerService.updateTask(taskId, taskDTO));
    }

    // DELETE TASK
    @DeleteMapping("/tasks/{taskId}")
    public ResponseEntity<String> deleteTask(@PathVariable Long taskId) {
        managerService.deleteTask(taskId);
        return ResponseEntity.ok("Task deleted");
    }

    // ASSIGN TASK TO USER
    @PutMapping("/tasks/{taskId}/assign/{userId}")
    public ResponseEntity<Task> assignTask(@PathVariable Long taskId,
                                           @PathVariable Long userId) {
        return ResponseEntity.ok(managerService.assignTask(taskId, userId));
    }

    // FILTER TASKS
    @GetMapping("/tasks/filter")
    public ResponseEntity<List<Task>> filterTasks(
            @RequestParam(required = false) String priority,
            @RequestParam(required = false) String status) {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Long managerId = Long.parseLong(auth.getName());

        return ResponseEntity.ok(managerService.filterTasks(managerId, priority, status));
    }

    // TEAM PRODUCTIVITY
    @GetMapping("/team-productivity")
    public ResponseEntity<Map<String, Object>> getTeamProductivity() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Long managerId = Long.parseLong(auth.getName());

        return ResponseEntity.ok(managerService.getTeamProductivity(managerId));
    }
}