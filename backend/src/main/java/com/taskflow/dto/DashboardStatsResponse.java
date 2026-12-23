package com.taskflow.dto;

public record DashboardStatsResponse(
        long totalTasks,
        long completedTasks,
        long pendingTasks,
        long inProgressTasks,
        long upcomingTasks,
        long overdueTasks,
        long dueTodayTasks,
        double completionPercentage
) {}
