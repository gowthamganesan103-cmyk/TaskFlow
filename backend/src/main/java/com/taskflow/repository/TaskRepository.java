package com.taskflow.repository;

import com.taskflow.entity.Category;
import com.taskflow.entity.Priority;
import com.taskflow.entity.Task;
import com.taskflow.entity.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByUserId(Long userId);

    Optional<Task> findByIdAndUserId(Long id, Long userId);

    long countByUserId(Long userId);

    long countByUserIdAndStatus(Long userId, TaskStatus status);

    @Query("SELECT COUNT(t) FROM Task t WHERE t.user.id = :userId AND t.status <> :completedStatus AND t.dueDate < :today")
    long countOverdue(@Param("userId") Long userId, @Param("completedStatus") TaskStatus completedStatus, @Param("today") LocalDate today);

    @Query("SELECT COUNT(t) FROM Task t WHERE t.user.id = :userId AND t.status <> :completedStatus AND t.dueDate = :today")
    long countDueToday(@Param("userId") Long userId, @Param("completedStatus") TaskStatus completedStatus, @Param("today") LocalDate today);

    @Query("SELECT COUNT(t) FROM Task t WHERE t.user.id = :userId AND t.status <> :completedStatus AND t.dueDate > :today")
    long countUpcoming(@Param("userId") Long userId, @Param("completedStatus") TaskStatus completedStatus, @Param("today") LocalDate today);

    @Query("""
        SELECT t FROM Task t
        WHERE t.user.id = :userId
          AND (:search IS NULL OR LOWER(t.title) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(t.subject) LIKE LOWER(CONCAT('%', :search, '%')))
          AND (:status IS NULL OR t.status = :status)
          AND (:priority IS NULL OR t.priority = :priority)
          AND (:category IS NULL OR t.category = :category)
        """)
    List<Task> findFilteredTasks(
            @Param("userId") Long userId,
            @Param("search") String search,
            @Param("status") TaskStatus status,
            @Param("priority") Priority priority,
            @Param("category") Category category
    );

    @Query("SELECT t FROM Task t WHERE t.user.id = :userId AND t.dueDate = :today ORDER BY t.dueDate ASC, t.createdAt DESC")
    List<Task> findTodayTasks(@Param("userId") Long userId, @Param("today") LocalDate today);

    @Query("SELECT t FROM Task t WHERE t.user.id = :userId AND t.status <> :completedStatus AND t.dueDate > :today ORDER BY t.dueDate ASC, t.createdAt DESC")
    List<Task> findUpcomingTasks(@Param("userId") Long userId, @Param("completedStatus") TaskStatus completedStatus, @Param("today") LocalDate today);

    @Query("SELECT t FROM Task t WHERE t.user.id = :userId AND t.dueDate BETWEEN :startDate AND :endDate ORDER BY t.dueDate ASC, t.createdAt DESC")
    List<Task> findCalendarTasks(@Param("userId") Long userId, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    boolean existsByUserIdAndTitleIgnoreCaseAndSubjectIgnoreCaseAndDueDate(
            Long userId, String title, String subject, LocalDate dueDate
    );

    boolean existsByUserIdAndTitleIgnoreCaseAndSubjectIgnoreCaseAndDueDateAndIdNot(
            Long userId, String title, String subject, LocalDate dueDate, Long id
    );
}
