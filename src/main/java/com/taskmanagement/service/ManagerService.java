/*package com.taskmanagement.service;

import com.taskmanagement.dto.TaskDTO;
import com.taskmanagement.exception.ResourceNotFoundException;
import com.taskmanagement.model.Task;
import com.taskmanagement.model.Team;
import com.taskmanagement.model.User;
import com.taskmanagement.repository.TaskRepository;
import com.taskmanagement.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ManagerService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final TeamService teamService;
    private final UserService userService;
    private final AuditService auditService;

    public ManagerService(TaskRepository taskRepository,
                          UserRepository userRepository,
                          TeamService teamService,
                          UserService userService,
                          AuditService auditService) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
        this.teamService = teamService;
        this.userService = userService;
        this.auditService = auditService;
    }

    // ✅ CREATE TASK
    @Transactional
    public Task createTask(TaskDTO taskDTO, Long managerId) {

        Task task = new Task();
        task.setTitle(taskDTO.getTitle());
        task.setDescription(taskDTO.getDescription());

        // ✅ SAFE ENUM
        if (taskDTO.getPriority() != null) {
            task.setPriority(Task.Priority.valueOf(taskDTO.getPriority().toUpperCase()));
        }

        task.setDeadline(taskDTO.getDeadline());

        User manager = userService.getUserById(managerId);
        task.setCreatedBy(manager);

        // ✅ ASSIGN USER (optional)
        if (taskDTO.getAssignedToId() != null) {
            User assignedUser = userService.getUserById(taskDTO.getAssignedToId());
            task.setAssignedTo(assignedUser);
            task.setTeam(assignedUser.getTeam());
        }

        Task savedTask = taskRepository.save(task);

        auditService.logActivity(
                "CREATE_TASK",
                "Task",
                savedTask.getId().toString(),
                "Created task: " + savedTask.getTitle()
        );

        return savedTask;
    }

    // ✅ UPDATE TASK (FIX FOR YOUR ERROR)
    @Transactional
    public Task updateTask(Long taskId, TaskDTO taskDTO) {

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found"));

        task.setTitle(taskDTO.getTitle());
        task.setDescription(taskDTO.getDescription());

        if (taskDTO.getPriority() != null) {
            task.setPriority(Task.Priority.valueOf(taskDTO.getPriority().toUpperCase()));
        }

        if (taskDTO.getStatus() != null) {
            task.setStatus(Task.Status.valueOf(taskDTO.getStatus().toUpperCase()));

            if (task.getStatus() == Task.Status.COMPLETED) {
                task.setCompletedAt(LocalDateTime.now());
            }
        }

        task.setDeadline(taskDTO.getDeadline());

        Task updatedTask = taskRepository.save(task);

        auditService.logActivity(
                "UPDATE_TASK",
                "Task",
                taskId.toString(),
                "Updated task: " + task.getTitle()
        );

        return updatedTask;
    }

    // ✅ ASSIGN TASK
    @Transactional
    public Task assignTask(Long taskId, Long userId) {

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found"));

        User user = userService.getUserById(userId);

        task.setAssignedTo(user);
        task.setTeam(user.getTeam());

        return taskRepository.save(task);
    }

    // ✅ GET TEAM TASKS
    public List<Task> getTeamTasks(Long managerId) {
        User manager = userService.getUserById(managerId);

        if (manager.getTeam() == null) {
            return new ArrayList<>();
        }

        return taskRepository.findByTeamId(manager.getTeam().getId());
    }

    // ✅ FILTER TASKS
    public List<Task> filterTasks(Long managerId,
                                 String priority,
                                 String status,
                                 LocalDateTime deadline) {

        List<Task> tasks = getTeamTasks(managerId);

        return tasks.stream()
                .filter(t -> priority == null ||
                        t.getPriority().name().equalsIgnoreCase(priority))
                .filter(t -> status == null ||
                        t.getStatus().name().equalsIgnoreCase(status))
                .filter(t -> deadline == null ||
                        (t.getDeadline() != null &&
                                (t.getDeadline().isBefore(deadline)
                                        || t.getDeadline().isEqual(deadline))))
                .collect(Collectors.toList());
    }

    // ✅ TEAM PRODUCTIVITY
    public Map<String, Object> getTeamProductivity(Long managerId) {

        User manager = userService.getUserById(managerId);
        Team team = manager.getTeam();

        Map<String, Object> data = new HashMap<>();

        if (team == null) {
            return data;
        }

        List<Task> tasks = taskRepository.findByTeamId(team.getId());

        long completed = tasks.stream()
                .filter(t -> t.getStatus() == Task.Status.COMPLETED)
                .count();

        data.put("teamName", team.getName());
        data.put("totalTasks", tasks.size());
        data.put("completedTasks", completed);

        return data;
    }
}*/



package com.taskmanagement.service;

import com.taskmanagement.dto.TaskDTO;
import com.taskmanagement.exception.ResourceNotFoundException;
import com.taskmanagement.model.Task;
import com.taskmanagement.model.Team;
import com.taskmanagement.model.User;
import com.taskmanagement.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ManagerService {

    private final TaskRepository taskRepository;
    private final UserService userService;
    private final AuditService auditService;

    public ManagerService(TaskRepository taskRepository,
                          UserService userService,
                          AuditService auditService) {
        this.taskRepository = taskRepository;
        this.userService = userService;
        this.auditService = auditService;
    }

    // ───────────────────────────── CREATE TASK ─────────────────────────────
    @Transactional
    public Task createTask(TaskDTO taskDTO, Long managerId) {

        Task task = new Task();
        task.setTitle(taskDTO.getTitle());
        task.setDescription(taskDTO.getDescription());

        if (taskDTO.getPriority() != null) {
            task.setPriority(
                Task.Priority.valueOf(taskDTO.getPriority().toUpperCase())
            );
        }

        task.setStatus(
            taskDTO.getStatus() != null
                ? Task.Status.valueOf(taskDTO.getStatus().toUpperCase())
                : Task.Status.TODO
        );

        // ✅ FIX: TaskDTO has LocalDateTime deadline, Task has LocalDate dueDate
        // Convert LocalDateTime → LocalDate using toLocalDate()
        if (taskDTO.getDeadline() != null) {
            task.setDueDate(taskDTO.getDeadline().toLocalDate());
        }

        if (taskDTO.getAssignedToId() != null) {
            User assignedUser = userService.getUserById(taskDTO.getAssignedToId());
            task.setAssignedTo(assignedUser);
            task.setTeam(assignedUser.getTeam());
        }

        Task saved = taskRepository.save(task);
        auditService.log("CREATE", "Manager created task: " + saved.getTitle());
        return saved;
    }

    // ───────────────────────────── UPDATE TASK ─────────────────────────────
    @Transactional
    public Task updateTask(Long taskId, TaskDTO taskDTO) {

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + taskId));

        task.setTitle(taskDTO.getTitle());
        task.setDescription(taskDTO.getDescription());

        if (taskDTO.getPriority() != null) {
            task.setPriority(
                Task.Priority.valueOf(taskDTO.getPriority().toUpperCase())
            );
        }

        if (taskDTO.getStatus() != null) {
            task.setStatus(
                Task.Status.valueOf(taskDTO.getStatus().toUpperCase())
            );
        }

        // ✅ FIX: Convert LocalDateTime → LocalDate
        if (taskDTO.getDeadline() != null) {
            task.setDueDate(taskDTO.getDeadline().toLocalDate());
        }

        Task updated = taskRepository.save(task);
        auditService.log("UPDATE", "Manager updated task: " + updated.getTitle());
        return updated;
    }

    // ───────────────────────────── ASSIGN TASK ─────────────────────────────
    @Transactional
    public Task assignTask(Long taskId, Long userId) {

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + taskId));

        User user = userService.getUserById(userId);
        task.setAssignedTo(user);
        task.setTeam(user.getTeam());

        return taskRepository.save(task);
    }

    // ───────────────────────────── DELETE TASK ─────────────────────────────
    @Transactional
    public void deleteTask(Long taskId) {

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + taskId));

        taskRepository.delete(task);
        auditService.log("DELETE", "Manager deleted task: " + task.getTitle());
    }

    // ─────────────────────────── GET TEAM TASKS ────────────────────────────
    public List<Task> getTeamTasks(Long managerId) {

        User manager = userService.getUserById(managerId);
        Team team = manager.getTeam();

        if (team == null) return new ArrayList<>();

        return taskRepository.findByTeam(team);
    }

    // ─────────────────────────── FILTER TASKS ──────────────────────────────
    public List<Task> filterTasks(Long managerId,
                                  String priority,
                                  String status) {

        return getTeamTasks(managerId).stream()
                .filter(t -> priority == null ||
                        (t.getPriority() != null &&
                         t.getPriority().name().equalsIgnoreCase(priority)))
                .filter(t -> status == null ||
                        (t.getStatus() != null &&
                         t.getStatus().name().equalsIgnoreCase(status)))
                .collect(Collectors.toList());
    }

    // ─────────────────────────── TEAM PRODUCTIVITY ─────────────────────────
    public Map<String, Object> getTeamProductivity(Long managerId) {

        User manager = userService.getUserById(managerId);
        Team team = manager.getTeam();

        Map<String, Object> data = new LinkedHashMap<>();
        if (team == null) return data;

        List<Task> tasks = taskRepository.findByTeam(team);

        long completed = tasks.stream()
                .filter(t -> t.getStatus() == Task.Status.DONE)
                .count();

        long inProgress = tasks.stream()
                .filter(t -> t.getStatus() == Task.Status.IN_PROGRESS)
                .count();

        long todo = tasks.stream()
                .filter(t -> t.getStatus() == Task.Status.TODO)
                .count();

        double completionRate = tasks.isEmpty()
                ? 0.0
                : Math.round((completed * 100.0 / tasks.size()) * 10.0) / 10.0;

        data.put("teamName",       team.getName());
        data.put("totalTasks",     tasks.size());
        data.put("completedTasks", completed);
        data.put("inProgress",     inProgress);
        data.put("todo",           todo);
        data.put("completionRate", completionRate + "%");

        return data;
    }
}