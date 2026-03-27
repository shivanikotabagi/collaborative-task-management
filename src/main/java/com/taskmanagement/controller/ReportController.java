package com.taskmanagement.controller;

import com.taskmanagement.model.Task;
import com.taskmanagement.repository.TaskRepository;
import com.taskmanagement.repository.TeamRepository;
import com.taskmanagement.repository.UserRepository;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/reports")
@CrossOrigin(origins = "*")
public class ReportController {

    private final UserRepository userRepository;
    private final TeamRepository teamRepository;
    private final TaskRepository taskRepository;

    public ReportController(UserRepository userRepository,
                            TeamRepository teamRepository,
                            TaskRepository taskRepository) {
        this.userRepository = userRepository;
        this.teamRepository = teamRepository;
        this.taskRepository = taskRepository;
    }

    // Project Progress Report
    @GetMapping("/project-progress")
    public Map<String, Object> getProjectProgress() {
        Map<String, Object> report = new HashMap<>();

        long totalTasks = taskRepository.count();
        long completedTasks = taskRepository.countByStatus(Task.Status.DONE);
        long inProgressTasks = taskRepository.countByStatus(Task.Status.IN_PROGRESS);
        long todoTasks = taskRepository.countByStatus(Task.Status.TODO);


        report.put("totalTasks", totalTasks);
        report.put("completedTasks", completedTasks);
        report.put("inProgressTasks", inProgressTasks);
        report.put("todoTasks", todoTasks);

        return report;
    }

    // Team Productivity Report
    @GetMapping("/team-productivity")
    public Map<String, Object> getTeamProductivity() {
        Map<String, Object> report = new HashMap<>();

        report.put("totalUsers", userRepository.count());
        report.put("totalTeams", teamRepository.count());
        report.put("totalTasks", taskRepository.count());
        report.put("completedTasks", taskRepository.countByStatus(Task.Status.DONE));

        return report;
    }
}