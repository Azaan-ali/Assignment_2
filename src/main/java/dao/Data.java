package org.example.dao;
import org.example.model.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;


public class Data {
    public static List<Task> tasks;
    public static List<Resource> resources;
    public static Project project;

    static {
        try {
            String base = "C://Users//ahmad//IdeaProjects//SCD_Assignments//ass2//src//main//resources//uploadedFiles";
            String projectsFile = base + "//Projects//projects.txt";
            String saveFile = base + "//Save//save.txt";
            String currentProjectFile = base + "//CurrentProject//currentProject.txt";

            // Read and validate projects file 4 cols rule
            java.util.Map<Integer, String[]> projectsMap = new java.util.HashMap<>();
            int defaultProjectId = -1;
            java.util.List<String> projectLines = new java.util.ArrayList<>();
            try (java.io.BufferedReader br = new java.io.BufferedReader(new java.io.FileReader(projectsFile))) {
                String line; while ((line = br.readLine()) != null) {
                    if (line.trim().isEmpty()) continue;
                    projectLines.add(line);
                }
            }

            if (projectLines.isEmpty()) {
                throw new IllegalStateException("projects.txt is empty — at least one project must be defined");
            }

            int lineNo = 0;
            for (String line : projectLines) {
                lineNo++;
                String[] parts = line.split(",");
                if (parts.length != 4) {
                    throw new IllegalStateException("projects.txt format error at line " + lineNo + ": expected 4 comma-separated columns (id,name,tasksFile,allocFile)");
                }
                String idStr = parts[0].trim();
                String name = parts[1].trim();
                String tasksFileName = parts[2].trim();
                String allocFileName = parts[3].trim();
                if (idStr.isEmpty() || name.isEmpty() || tasksFileName.isEmpty() || allocFileName.isEmpty()) {
                    throw new IllegalStateException("projects.txt format error at line " + lineNo + ": none of the columns may be empty");
                }
                int id;
                try {
                    id = Integer.parseInt(idStr);
                } catch (NumberFormatException nfe) {
                    throw new IllegalStateException("projects.txt format error at line " + lineNo + ": project id must be numeric");
                }
                if (id <= 0) throw new IllegalStateException("projects.txt format error at line " + lineNo + ": project id must be positive");
                if (projectsMap.containsKey(id)) throw new IllegalStateException("Duplicate project id " + id + " in projects.txt at line " + lineNo);
                projectsMap.put(id, new String[]{name, tasksFileName, allocFileName});
                if (defaultProjectId == -1) defaultProjectId = id;
            }

            // Validate save.txt 
            int projectToLoad = -1;
            try {
                java.util.List<String> saveLines = new java.util.ArrayList<>();
                try (java.io.BufferedReader br = new java.io.BufferedReader(new java.io.FileReader(saveFile))) {
                    String s; while ((s = br.readLine()) != null) { if (!s.trim().isEmpty()) saveLines.add(s.trim()); }
                }
                if (!saveLines.isEmpty()) {
                    if (saveLines.size() > 1) throw new IllegalStateException("save.txt has multiple lines — expected a single project id");
                    String s = saveLines.get(0);
                    try { projectToLoad = Integer.parseInt(s); } catch (NumberFormatException nfe) { throw new IllegalStateException("save.txt contains non-numeric project id"); }
                    if (projectToLoad <= 0) throw new IllegalStateException("save.txt contains invalid project id (must be positive)");
                    if (!projectsMap.containsKey(projectToLoad)) throw new IllegalStateException("save.txt project id " + projectToLoad + " not found in projects.txt");
                }
            } catch (java.io.FileNotFoundException ignored) {
                //
            }

            // Validate currentProject.txt
            try {
                java.util.List<String> curLines = new java.util.ArrayList<>();
                try (java.io.BufferedReader br = new java.io.BufferedReader(new java.io.FileReader(currentProjectFile))) {
                    String s; while ((s = br.readLine()) != null) { if (!s.trim().isEmpty()) curLines.add(s.trim()); }
                }
                if (!curLines.isEmpty()) {
                    if (curLines.size() > 1) throw new IllegalStateException("currentProject.txt has multiple lines — expected a single project id");
                    String s = curLines.get(0);
                    int curId;
                    try { curId = Integer.parseInt(s); } catch (NumberFormatException nfe) { throw new IllegalStateException("currentProject.txt contains non-numeric project id"); }
                    if (curId <= 0) throw new IllegalStateException("currentProject.txt contains invalid project id (must be positive)");
                    if (!projectsMap.containsKey(curId)) throw new IllegalStateException("currentProject.txt project id " + curId + " not found in projects.txt");
                    // If current project present and save not set, prefer currentProject
                    if (projectToLoad == -1) projectToLoad = curId;
                }
            } catch (java.io.FileNotFoundException ignored) {
            }

            // default proj 1
            if (projectToLoad == -1) projectToLoad = defaultProjectId == -1 ? 1 : defaultProjectId;

            // projs task and res file
            String tasksFilePath;
            String allocationsFilePath;
            String projectName = "Default";
            if (projectsMap.containsKey(projectToLoad)) {
                String[] p = projectsMap.get(projectToLoad);
                projectName = p[0];
                tasksFilePath = base + "//Tasks//" + p[1];
                allocationsFilePath = base + "//Resources//" + p[2];
            } else {
                tasksFilePath = base + "//Tasks//tasks.txt";
                allocationsFilePath = base + "//Resources//allocations.txt";
            }

            boolean[] tasksOk = new boolean[1];
            boolean[] resourcesOk = new boolean[1];
            List<Task> tlist = null;
            List<Resource> rlist = null;

            //  System.err
            java.io.ByteArrayOutputStream errBuf = new java.io.ByteArrayOutputStream();
            java.io.PrintStream oldErr = System.err;
            try (java.io.PrintStream ps = new java.io.PrintStream(errBuf)) {
                System.setErr(ps);
                tlist = TaskFileReader.readFile(tasksFilePath, tasksOk);
                rlist = ResourceFileReader.readFile(allocationsFilePath, resourcesOk);
            } catch (Exception ex) {
                // restore below
            } finally {
                System.setErr(oldErr);
            }

            String parserMessages = errBuf.toString().trim();
            if (!tasksOk[0] || !resourcesOk[0] || tlist == null || rlist == null) {
                String details = parserMessages.isEmpty() ? "Task or Resource file format invalid." : parserMessages;
                final String msg = "Startup error: " + details + "\nDisabling data-driven features. Please fix the task/resource files under 'src/main/resources/uploadedFiles' and restart.";
                try {
                    final String dlg = msg;
                    javax.swing.SwingUtilities.invokeLater(() -> javax.swing.JOptionPane.showMessageDialog(null, dlg, "Startup error", javax.swing.JOptionPane.ERROR_MESSAGE));
                } catch (Exception ex) {
                    System.err.println(msg);
                }
                tasks = null;
                resources = null;
                project = null;
            } else {
                tasks = tlist;
                resources = rlist;

                System.out.println("Successfully loaded data from files!");

                // Creating project
                project = new Project(projectToLoad, projectName);

                for (Task task : tasks) {
                    if (task.getDependencyIds().isEmpty()) {
                        project.addTask(task);
                    } else {
                        GroupTask groupTask = new GroupTask(
                            task.getTaskId(),
                            task.getTitle() + " (Group)",
                            task.getStartDate(), task.getStartTime(),
                            task.getEndDate(), task.getEndTime()
                        );
                        groupTask.addSubTask(task);
                        project.addTask(groupTask);
                    }
                }

                for (Resource resource : resources) {
                    project.addResource(resource);
                }

                System.out.println("\nSuccessfully created project with " + project.getTasks().size() + " tasks!");
            }

            try (java.io.PrintWriter pw = new java.io.PrintWriter(currentProjectFile)) {
                pw.println(projectToLoad);
            } catch (Exception ignored) {}

        } catch (Exception e) {
            try {
                final String msg = "Startup error: " + e.getMessage() + "\nPlease check the files under 'src/main/resources/uploadedFiles' (projects.txt, save.txt, currentProject.txt, tasks/resources files).";
                javax.swing.SwingUtilities.invokeLater(() -> javax.swing.JOptionPane.showMessageDialog(null, msg, "Startup error", javax.swing.JOptionPane.ERROR_MESSAGE));
            } catch (Exception ex) {
                System.err.println("Startup error: " + e.getMessage());
            }
            tasks = null;
            resources = null;
            project = null;
        }
    }

    public static void demonstrateProjectAnalysis() {
        if (project == null) return;

        System.out.println("\nProject Completion Time and Duration:");
        LocalDateTime completionTime = project.calculateCompletionTime();
        long totalDuration = project.calculateTotalDuration();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        System.out.println("Completion Time: " + completionTime.format(formatter));
        System.out.println("Total Duration: " + totalDuration + " hours");

        System.out.println("\nOverlapping Tasks Analysis:");
        project.detectOverlaps();

        System.out.println("\nTeam Formation for Tasks:");
        for (BaseTask task : project.getTasks()) {
            System.out.println("\nTask " + task.getTaskId() + " ('" + task.getTitle() + "'):");
            Map<Integer, String> team = project.getTeamForTask(task.getTaskId());
            Map<String, Double> teamWithPercentages = project.getTeamForTaskWithPercentages(task.getTaskId());

            if (!team.isEmpty()) {
                for (Map.Entry<Integer, String> member : team.entrySet()) {
                    String memberName = member.getValue();
                    Double percentage = teamWithPercentages.get(memberName);
                    System.out.println("  - " + memberName + ", " + percentage + "% allocation");
                }
            } else {
                System.out.println("  - No resources allocated");
            }
        }

        System.out.println("\nTotal Effort by Each Resource:");
        Map<String, Double> effortMap = project.calculateEfforts();
        for (Map.Entry<String, Double> entry : effortMap.entrySet()) {
            System.out.println("  - " + entry.getKey() + ": " + entry.getValue() + " hours");
        }
    }

    public static java.util.Map<Integer, String[]> getProjectsMap() {
        java.util.Map<Integer, String[]> projectsMap = new java.util.HashMap<>();
        String base = "C://Users//ahmad//IdeaProjects//SCD_Assignments//ass2//src//main//resources//uploadedFiles";
        String projectsFile = base + "//Projects//projects.txt";
        try (java.io.BufferedReader br = new java.io.BufferedReader(new java.io.FileReader(projectsFile))) {
            String line; while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(",");
                if (parts.length >= 4) {
                    try {
                        int id = Integer.parseInt(parts[0].trim());
                        String name = parts[1].trim();
                        String tasksFile = parts[2].trim();
                        String allocFile = parts[3].trim();
                        projectsMap.put(id, new String[]{name, tasksFile, allocFile});
                    } catch (NumberFormatException ignored) {}
                }
            }
        } catch (Exception ignored) {}
        return projectsMap;
    }

    public static String getTasksFilenameForProject(int projectId) {
        java.util.Map<Integer, String[]> m = getProjectsMap();
        if (m.containsKey(projectId)) return m.get(projectId)[1];
        return "tasks.txt";
    }

    public static String getAllocFilenameForProject(int projectId) {
        java.util.Map<Integer, String[]> m = getProjectsMap();
        if (m.containsKey(projectId)) return m.get(projectId)[2];
        return "allocations.txt";
    }
}
