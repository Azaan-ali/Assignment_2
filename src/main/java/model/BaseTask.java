package org.example.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;

public abstract class BaseTask {
    protected Integer taskId;
    protected String title;
    protected LocalDate startDate;
    protected LocalTime startTime;
    protected LocalDate endDate;
    protected LocalTime endTime;

    public BaseTask(Integer taskId, String title, LocalDate startDate, LocalTime startTime, LocalDate endDate, LocalTime endTime) {
        this.taskId = taskId;
        this.title = title;
        this.startDate = startDate;
        this.startTime = startTime;
        this.endDate = endDate;
        this.endTime = endTime;
    }

    // Getters
    public Integer getTaskId() { return taskId; }
    public String getTitle() { return title; }
    public LocalDate getStartDate() { return startDate; }
    public LocalTime getStartTime() { return startTime; }
    public LocalDate getEndDate() { return endDate; }
    public LocalTime getEndTime() { return endTime; }

    public abstract long getDuration();
    
    public boolean isOverlapping(BaseTask other) {
        LocalDateTime thisStart = LocalDateTime.of(startDate, startTime);
        LocalDateTime thisEnd = LocalDateTime.of(endDate, endTime);
        LocalDateTime otherStart = LocalDateTime.of(other.getStartDate(), other.getStartTime());
        LocalDateTime otherEnd = LocalDateTime.of(other.getEndDate(), other.getEndTime());

        return thisStart.isBefore(otherEnd) && otherStart.isBefore(thisEnd);
    }
}