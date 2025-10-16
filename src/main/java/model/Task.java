package org.example.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

public class Task extends BaseTask {
    private List<Integer> dependencyIds;

    public Task(Integer taskId, String title, LocalDate startDate, LocalTime startTime, LocalDate endDate, LocalTime endTime) {
        super(taskId, title, startDate, startTime, endDate, endTime);
        this.dependencyIds = new ArrayList<>();
    }

    // Getters
    public List<Integer> getDependencyIds() { return dependencyIds; }

    public void addDependency(Integer taskId) {
        dependencyIds.add(taskId);
    }

    @Override
    public long getDuration() {
        return java.time.Duration.between(
            java.time.LocalDateTime.of(startDate, startTime),
            java.time.LocalDateTime.of(endDate, endTime)
        ).toHours();
    }

    public boolean isOverlapping(Task other) {
        return super.isOverlapping(other);
    }

    public List<Integer> getDependencies() {
        return dependencyIds;
    }
}
