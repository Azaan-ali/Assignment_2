package org.example.model;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class TaskFileReader {
    public static List<Task> readFile(String filePath) {
        boolean[] ok = new boolean[1];
        List<Task> res = readFile(filePath, ok);
        return res == null ? new ArrayList<>() : res;
    }

  
    public static List<Task> readFile(String filePath, boolean[] valid) {
        List<Task> tasks = new ArrayList<Task>();
        DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("yyyyMMdd+HHmm");
        valid[0] = false;
        try(BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            int lineNo = 0;
            while((line = br.readLine())!=null) {
                lineNo++;
                if (line.trim().isEmpty()) continue;
                String[] lineArray = line.split(",");
                if (lineArray.length < 4) {
                    System.err.println("Task file format error at line " + lineNo + ": expected at least 4 columns");
                    return null;
                }

                Integer taskId;
                try {
                    taskId = Integer.parseInt(lineArray[0].trim());
                } catch (NumberFormatException nfe) {
                    System.err.println("Task file format error at line " + lineNo + ": invalid task id");
                    return null;
                }

                String taskTitle = lineArray[1].trim();
                if (taskTitle.isEmpty()) {
                    System.err.println("Task file format error at line " + lineNo + ": empty title");
                    return null;
                }

                LocalDateTime startDateTime;
                LocalDate startDate;
                LocalTime startTime;
                LocalDateTime endDateTime;
                LocalDate endDate;
                LocalTime endTime;
                try {
                    startDateTime = LocalDateTime.parse(lineArray[2].trim(), inputFormatter);
                    startDate = startDateTime.toLocalDate();
                    startTime = startDateTime.toLocalTime();

                    endDateTime = LocalDateTime.parse(lineArray[3].trim(), inputFormatter);
                    endDate = endDateTime.toLocalDate();
                    endTime = endDateTime.toLocalTime();
                } catch (Exception ex) {
                    System.err.println("Task file format error at line " + lineNo + ": invalid datetime format");
                    return null;
                }

                Task task = new Task(taskId, taskTitle, startDate, startTime, endDate, endTime);

                // dependencies
                for(int i=4;i<lineArray.length;i++) {
                    String dep = lineArray[i].trim();
                    if (dep.isEmpty()) continue;
                    try {
                        task.addDependency(Integer.parseInt(dep));
                    } catch (NumberFormatException nfe) {
                        System.err.println("Task file format error at line " + lineNo + ": invalid dependency id");
                        return null;
                    }
                }

                tasks.add(task);
            }
            valid[0] = true;
            return tasks;
        }
        catch (IOException e) {
            System.err.println("Error reading task file: " + e.getMessage());
            return null;
        }
    }

 
    public static String validateTasksRuntime(List<Task> tasks) {
        if (tasks == null) return "Tasks list is null";
        java.util.Set<Integer> ids = new java.util.HashSet<>();
        for (Task t : tasks) ids.add(t.getTaskId());

        for (Task t : tasks) {
            int id = t.getTaskId();
            if (id <= 0) return "Invalid task id " + id + ". Ids must be positive.";
            for (Integer dep : t.getDependencyIds()) {
                if (dep == null) return "Null dependency on task " + id;
                if (dep <= 0) return "Invalid dependency id " + dep + " on task " + id + ". Must be positive.";
                if (dep == id) return "Task " + id + " depends on itself.";
                if (!ids.contains(dep)) return "Task " + id + " has dependency on non-existent task " + dep + ".";
            }
        }
        return null;
    }
}
