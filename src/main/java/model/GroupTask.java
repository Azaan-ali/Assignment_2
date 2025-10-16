package org.example.model;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class GroupTask extends BaseTask {
    private List<Task> subTasks;

    public GroupTask(Integer taskId, String title, LocalDate startDate, LocalTime startTime, LocalDate endDate, LocalTime endTime) {
        super(taskId, title, startDate, startTime, endDate, endTime);
        this.subTasks = new ArrayList<>();
    }

    public void addSubTask(Task task) {
        subTasks.add(task);
    }

    public List<Task> getSubTasks() {
        return subTasks;
    }

    @Override
    public long getDuration() {
        if (subTasks.isEmpty()) {
            // No subtasks, using own start/end times
            LocalDateTime start = LocalDateTime.of(startDate, startTime);
            LocalDateTime end = LocalDateTime.of(endDate, endTime);
            return Duration.between(start, end).toHours();
        }
        
        LocalDateTime earliestStart = null;
        LocalDateTime latestEnd = null;
        
        for (Task subTask : subTasks) {
            LocalDateTime taskStart = LocalDateTime.of(subTask.getStartDate(), subTask.getStartTime());
            LocalDateTime taskEnd = LocalDateTime.of(subTask.getEndDate(), subTask.getEndTime());
            
            if (earliestStart == null || taskStart.isBefore(earliestStart)) {
                earliestStart = taskStart;
            }
            if (latestEnd == null || taskEnd.isAfter(latestEnd)) {
                latestEnd = taskEnd;
            }
        }
        
        return Duration.between(earliestStart, latestEnd).toHours();
    }
}