package com.taskflow.service;

import com.taskflow.dto.DashboardStatsResponse;
import com.taskflow.dto.TaskRequest;
import com.taskflow.dto.TaskResponse;
import com.taskflow.entity.Category;
import com.taskflow.entity.Priority;
import com.taskflow.entity.Task;
import com.taskflow.entity.TaskStatus;
import com.taskflow.entity.User;
import com.taskflow.exception.BadRequestException;
import com.taskflow.exception.ResourceNotFoundException;
import com.taskflow.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserService userService;

    public TaskService(TaskRepository taskRepository, UserService userService) {
        this.taskRepository = taskRepository;
        this.userService = userService;
    }

    public List<TaskResponse> getTasks(String search, String status, String priority, String category, String sortBy) {
        Long userId = userService.getCurrentUser().getId();

        String normalizedSearch = (search == null || search.isBlank()) ? null : search.trim();
        TaskStatus parsedStatus = (status == null || status.isBlank() || status.equalsIgnoreCase("All"))
                ? null : TaskStatus.fromValue(status);
        Priority parsedPriority = (priority == null || priority.isBlank() || priority.equalsIgnoreCase("All"))
                ? null : Priority.fromValue(priority);
        Category parsedCategory = (category == null || category.isBlank() || category.equalsIgnoreCase("All"))
                ? null : Category.fromValue(category);

        List<Task> tasks = taskRepository.findFilteredTasks(
                userId, normalizedSearch, parsedStatus, parsedPriority, parsedCategory
        );

        Comparator<Task> comparator = switch (sortBy == null ? "default" : sortBy.toLowerCase()) {
            case "priority" -> Comparator.comparingInt((Task t) -> t.getPriority().getRank()).reversed()
                    .thenComparing(Task::getDueDate);
            case "due", "duedate" -> Comparator.comparing(Task::getDueDate);
            case "newest" -> Comparator.comparing(Task::getCreatedAt).reversed();
            default -> Comparator.comparing(Task::getCreatedAt).reversed();
        };

        return tasks.stream()
                .sorted(comparator)
                .map(this::toResponse)
                .toList();
    }

    public TaskResponse getTaskById(Long id) {
        Long userId = userService.getCurrentUser().getId();
        Task task = taskRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));
        return toResponse(task);
    }

    @Transactional
    public TaskResponse createTask(TaskRequest request) {
        User user = userService.getCurrentUser();
        String title = request.title().trim();
        String subject = request.subject().trim();

        if (request.dueDate().isBefore(LocalDate.now())) {
            throw new BadRequestException("Due date cannot be in the past.");
        }

        if (taskRepository.existsByUserIdAndTitleIgnoreCaseAndSubjectIgnoreCaseAndDueDate(
                user.getId(), title, subject, request.dueDate()
        )) {
            throw new BadRequestException("A matching task already exists.");
        }

        Task task = new Task();
        task.setTitle(title);
        task.setSubject(subject);
        task.setDueDate(request.dueDate());
        task.setPriority(request.priority());
        task.setCategory(request.category());
        task.setStatus(request.status() == null ? TaskStatus.PENDING : request.status());
        task.setUser(user);

        return toResponse(taskRepository.save(task));
    }

    @Transactional
    public TaskResponse updateTask(Long id, TaskRequest request) {
        Long userId = userService.getCurrentUser().getId();
        Task task = taskRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));

        String title = request.title().trim();
        String subject = request.subject().trim();

        if (request.dueDate().isBefore(LocalDate.now()) && !task.getDueDate().equals(request.dueDate())) {
            throw new BadRequestException("Due date cannot be in the past.");
        }

        if (taskRepository.existsByUserIdAndTitleIgnoreCaseAndSubjectIgnoreCaseAndDueDateAndIdNot(
                userId, title, subject, request.dueDate(), id
        )) {
            throw new BadRequestException("A matching task already exists.");
        }

        task.setTitle(title);
        task.setSubject(subject);
        task.setDueDate(request.dueDate());
        task.setPriority(request.priority());
        task.setCategory(request.category());
        if (request.status() != null) {
            task.setStatus(request.status());
        }

        return toResponse(taskRepository.save(task));
    }

    @Transactional
    public TaskResponse updateTaskStatus(Long id, TaskStatus status) {
        Long userId = userService.getCurrentUser().getId();
        Task task = taskRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));
        task.setStatus(status);
        return toResponse(taskRepository.save(task));
    }

    @Transactional
    public void deleteTask(Long id) {
        Long userId = userService.getCurrentUser().getId();
        Task task = taskRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));
        taskRepository.delete(task);
    }

    public List<TaskResponse> getTodayTasks() {
        Long userId = userService.getCurrentUser().getId();
        return taskRepository.findTodayTasks(userId, LocalDate.now())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public List<TaskResponse> getUpcomingTasks() {
        Long userId = userService.getCurrentUser().getId();
        return taskRepository.findUpcomingTasks(userId, TaskStatus.COMPLETED, LocalDate.now())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public List<TaskResponse> getCalendarTasks(LocalDate startDate, LocalDate endDate) {
        Long userId = userService.getCurrentUser().getId();
        LocalDate start = startDate != null ? startDate : LocalDate.now().withDayOfMonth(1);
        LocalDate end = endDate != null ? endDate : start.withDayOfMonth(start.lengthOfMonth());
        if (end.isBefore(start)) {
            throw new BadRequestException("endDate must not be before startDate.");
        }
        return taskRepository.findCalendarTasks(userId, start, end)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public DashboardStatsResponse getDashboardStats() {
        Long userId = userService.getCurrentUser().getId();
        LocalDate today = LocalDate.now();

        long total = taskRepository.countByUserId(userId);
        long completed = taskRepository.countByUserIdAndStatus(userId, TaskStatus.COMPLETED);
        long pending = taskRepository.countByUserIdAndStatus(userId, TaskStatus.PENDING);
        long inProgress = taskRepository.countByUserIdAndStatus(userId, TaskStatus.IN_PROGRESS);
        long overdue = taskRepository.countOverdue(userId, TaskStatus.COMPLETED, today);
        long dueToday = taskRepository.countDueToday(userId, TaskStatus.COMPLETED, today);
        long upcoming = taskRepository.countUpcoming(userId, TaskStatus.COMPLETED, today);
        double percentage = total == 0 ? 0.0 : Math.round((completed * 100.0 / total) * 10.0) / 10.0;

        return new DashboardStatsResponse(
                total, completed, pending, inProgress, upcoming, overdue, dueToday, percentage
        );
    }

    private TaskResponse toResponse(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getSubject(),
                task.getDueDate(),
                task.getPriority(),
                task.getCategory(),
                task.getStatus(),
                task.getCreatedAt(),
                task.getUpdatedAt(),
                task.getUser().getId()
        );
    }
}
