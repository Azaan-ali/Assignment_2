package org.example.model;

public class Allocation {
    private Integer allocationId;
    private Integer taskId;
    private double percentage;

    public Allocation(Integer allocationId, Integer taskId, double percentage) {
        this.allocationId = allocationId;
        this.taskId = taskId;
        this.percentage = percentage;
    }

    // Getters
    public Integer getAllocationId() { return allocationId; }
    public Integer getTaskId() { return taskId; }
    public double getPercentage() { return percentage; }
}
