package org.example.model;

import java.time.LocalDateTime;
import java.util.*;

public class Project {
    private Integer projectId;
    private String projectName;
    private List<BaseTask> tasks;  
    private List<Resource> resources;

    public Project(Integer projectId, String projectName) {
        this.projectId = projectId;
        this.projectName = projectName;
        this.tasks = new ArrayList<>();
        this.resources = new ArrayList<>();
    }

    // Getters
    public Integer getProjectId() { return projectId; }
    public String getProjectName() { return projectName; }
    public List<BaseTask> getTasks() { return tasks; } 
    public List<Resource> getResources() { return resources; }

    public void addTask(BaseTask task) {  
        tasks.add(task);
    }

    public void addResource(Resource resource) {
        resources.add(resource);
    }

    public LocalDateTime calculateCompletionTime() {
        LocalDateTime latestEnd = null;
        
        for (BaseTask task : tasks) {
            LocalDateTime taskEnd = LocalDateTime.of(task.getEndDate(), task.getEndTime());
            if (latestEnd == null || taskEnd.isAfter(latestEnd)) {
                if (canTaskFinishOnTime(task)) {
                    latestEnd = taskEnd;
                }
            }
        }
        
        return latestEnd;
    }
    
    private boolean canTaskFinishOnTime(BaseTask task) {
        LocalDateTime taskStart = LocalDateTime.of(task.getStartDate(), task.getStartTime());
        
        List<Integer> dependencyIds = new ArrayList<>();
        
        // Get dependencies based on task type
        if (task instanceof Task) {
            Task individualTask = (Task) task;
            dependencyIds = individualTask.getDependencyIds();
        } else if (task instanceof GroupTask) {
            GroupTask groupTask = (GroupTask) task;
            // For GroupTask, get dependencies from its subtasks
            if (!groupTask.getSubTasks().isEmpty()) {
                Task subTask = groupTask.getSubTasks().get(0);
                dependencyIds = subTask.getDependencyIds();
            }
        }
        
        // Check dependencies
        for (Integer depId : dependencyIds) {
            BaseTask dependency = findTaskById(depId);
            if (dependency != null) {
                LocalDateTime depEnd = LocalDateTime.of(dependency.getEndDate(), dependency.getEndTime());
                if (depEnd.isAfter(taskStart)) {
                    return false;
                }
            }
        }
        return true;
    }
    
    private BaseTask findTaskById(Integer taskId) {
        return tasks.stream()
            .filter(t -> t.getTaskId().equals(taskId))
            .findFirst()
            .orElse(null);
    }

    public long calculateTotalDuration() {
        LocalDateTime earliestStart = null;
        LocalDateTime latestEnd = null;
        
        for (BaseTask task : tasks) {
            LocalDateTime taskStart = LocalDateTime.of(task.getStartDate(), task.getStartTime());
            LocalDateTime taskEnd = LocalDateTime.of(task.getEndDate(), task.getEndTime());
            
            if (earliestStart == null || taskStart.isBefore(earliestStart)) {
                earliestStart = taskStart;
            }
            if (latestEnd == null || taskEnd.isAfter(latestEnd)) {
                latestEnd = taskEnd;
            }
        }
        
        if (earliestStart != null && latestEnd != null) {
            return java.time.Duration.between(earliestStart, latestEnd).toHours();
        }
        return 0;
    }

    public void detectOverlaps() {
        System.out.println("\n=== OVERLAPPING TASKS ANALYSIS ===");
        
        // Checking for general time overlaps
        boolean foundTimeOverlaps = false;
        for (int i = 0; i < tasks.size(); i++) {
            for (int j = i + 1; j < tasks.size(); j++) {
                if (tasks.get(i).isOverlapping(tasks.get(j))) {
                    System.out.println("WARNING: Tasks " + tasks.get(i).getTaskId() + " ('" + tasks.get(i).getTitle() + "') and " + 
                                     tasks.get(j).getTaskId() + " ('" + tasks.get(j).getTitle() + "') are overlapping.");
                    foundTimeOverlaps = true;
                }
            }
        }
        
        if (!foundTimeOverlaps) {
            System.out.println("No general time overlaps found between tasks.");
        }
        
        // Checking for dependency violations --checking both individual and group tasks
        System.out.println("\n--- Dependency Violation Analysis ---");
        boolean foundDependencyViolations = false;
        
        for (BaseTask task : tasks) {
            List<Integer> dependencyIds = new ArrayList<>();
            
            // Get dependencies based on task type
            if (task instanceof Task) {
                Task individualTask = (Task) task;
                dependencyIds = individualTask.getDependencyIds();
            } else if (task instanceof GroupTask) {
                GroupTask groupTask = (GroupTask) task;
                // For GroupTask, get dependencies from its subtasks
                if (!groupTask.getSubTasks().isEmpty()) {
                    Task subTask = groupTask.getSubTasks().get(0);
                    dependencyIds = subTask.getDependencyIds();
                }
            }
            
            if (!dependencyIds.isEmpty()) {
                LocalDateTime taskStart = LocalDateTime.of(task.getStartDate(), task.getStartTime());
                
                for (Integer dependencyId : dependencyIds) {
                    BaseTask dependencyTask = tasks.stream()
                        .filter(t -> t.getTaskId().equals(dependencyId))
                        .findFirst()
                        .orElse(null);
                    
                    if (dependencyTask != null) {
                        LocalDateTime dependencyEnd = LocalDateTime.of(dependencyTask.getEndDate(), dependencyTask.getEndTime());
                        
                        if (taskStart.isBefore(dependencyEnd)) {
                            System.out.println("DEPENDENCY VIOLATION: Task " + task.getTaskId() + " ('" + task.getTitle() + 
                                             "') starts at " + taskStart + " before its dependency Task " + dependencyId + 
                                             " ('" + dependencyTask.getTitle() + "') completes at " + dependencyEnd + "!");
                            foundDependencyViolations = true;
                        }
                    }
                }
            }
        }
        
        if (!foundDependencyViolations) {
            System.out.println("No dependency violations found. All tasks start after their dependencies complete.");
        }
    }

    // duration * allocation percentage/100
    public Map<String, Double> calculateEfforts() {
        Map<String, Double> effortMap = new HashMap<>();
        for (Resource resource : resources) {
            double totalEffort = 0;
            for (Allocation allocation : resource.getAllocations()) {
                for (BaseTask task : tasks) {
                    if (allocation.getTaskId().equals(task.getTaskId())) {
                        double effort = (task.getDuration() * allocation.getPercentage()) / 100;
                        totalEffort += effort;
                    }
                }
            }
            effortMap.put(resource.getName(), totalEffort);
        }
        return effortMap;
    }

    public Map<Integer, String> getTeamForTask(Integer taskId) {
        Map<Integer, String> resourceMap = new HashMap<>();
        for (Resource resource : resources) {
            for (Allocation allocation : resource.getAllocations()) {
                if (allocation.getTaskId().equals(taskId)) {
                    resourceMap.put(resource.getResourceId(), resource.getName());
                }
            }
        }
        return resourceMap;
    }

    public Map<String, Double> getTeamForTaskWithPercentages(Integer taskId) {
        Map<String, Double> teamMap = new HashMap<>();
        for (Resource resource : resources) {
            for (Allocation allocation : resource.getAllocations()) {
                if (allocation.getTaskId().equals(taskId)) {
                    teamMap.put(resource.getName(), allocation.getPercentage());
                }
            }
        }
        return teamMap;
    }
}
