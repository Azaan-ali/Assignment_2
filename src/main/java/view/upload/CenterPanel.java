package org.example.customComponents.upload;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;


public class CenterPanel extends JPanel {

    private final String filePath;
    private final String targetFileName;

    public CenterPanel(String filePath) {
        this(filePath, null);
    }

    public CenterPanel(String filePath, String targetFileName) {
        this.filePath = filePath;
        this.targetFileName = targetFileName;

        // vertical centering
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(225, 225, 225)),
                BorderFactory.createEmptyBorder(60, 100, 60, 100)
        ));

        JButton uploadBtn = new JButton("Choose & Upload");
        uploadBtn.setAlignmentX(Component.CENTER_ALIGNMENT); // horizontal center
        uploadBtn.setPreferredSize(new Dimension(220, 80));
        uploadBtn.setMaximumSize(new Dimension(220, 80));
   // prevent full width
        uploadBtn.addActionListener(e -> openSystemFileChooser());

        // glue to prevent center btn
        add(Box.createVerticalGlue());
        add(uploadBtn);
        add(Box.createVerticalGlue());
    }

    private void openSystemFileChooser() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Select a .txt file");
        chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);

        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = chooser.getSelectedFile();
            saveFile(selectedFile);
        }
    }

    private void saveFile(File file) {
        try {
            File destDir = new File(filePath);
            destDir.mkdirs();

            String destFileName;
            boolean isTask = false, isResource = false;
            if (filePath.contains("Tasks")) {
                destFileName = (targetFileName != null && !targetFileName.isEmpty()) ? targetFileName : "tasks.txt";
                isTask = true;
            } else if (filePath.contains("Resources")) {
                destFileName = (targetFileName != null && !targetFileName.isEmpty()) ? targetFileName : "allocations.txt";
                isResource = true;
            } else {
                destFileName = file.getName();
            }

            File destFile = new File(destDir, destFileName);

            java.util.List<String> newLines = java.nio.file.Files.readAllLines(file.toPath());
            java.util.List<String> existingLines = destFile.exists() ? java.nio.file.Files.readAllLines(destFile.toPath()) : new java.util.ArrayList<>();

            if (isTask) {
                // First validate uploaded file format using TaskFileReader
                java.nio.file.Path tmp = null;
                java.util.List<org.example.model.Task> uploadedTasks = null;
                try {
                    tmp = java.nio.file.Files.createTempFile("uploaded_tasks_", ".tmp");
                    java.nio.file.Files.write(tmp, newLines);
                    boolean[] ok = new boolean[1];
                    uploadedTasks = org.example.model.TaskFileReader.readFile(tmp.toString(), ok);
                    if (uploadedTasks == null || !ok[0]) {
                        JOptionPane.showMessageDialog(this,
                                "Uploaded tasks file has invalid format. Please fix and try again.",
                                "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                } finally {
                    try { if (tmp != null) java.nio.file.Files.deleteIfExists(tmp); } catch (Exception ignored) {}
                }

                // Parse existing tasks and dependencies 
                java.util.List<org.example.model.Task> existingTasks = new java.util.ArrayList<>();
                if (destFile.exists()) {
                    boolean[] ok2 = new boolean[1];
                    java.util.List<org.example.model.Task> tmpExisting = org.example.model.TaskFileReader.readFile(destFile.toPath().toString(), ok2);
                    if (tmpExisting != null && ok2[0]) existingTasks.addAll(tmpExisting);
                }
                java.util.List<org.example.model.Task> combined = new java.util.ArrayList<>();
                combined.addAll(existingTasks);
                if (uploadedTasks != null) combined.addAll(uploadedTasks);

                String runtimeValidationMsg = org.example.model.TaskFileReader.validateTasksRuntime(combined);
                if (runtimeValidationMsg != null) {
                    JOptionPane.showMessageDialog(this,
                            "Uploaded tasks failed runtime validation:\n" + runtimeValidationMsg,
                            "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // Check for duplicate task IDs
                java.util.Set<String> existingIds = new java.util.HashSet<>();
                for (String line : existingLines) {
                    String[] parts = line.split(",");
                    if (parts.length > 0) existingIds.add(parts[0].trim());
                }
                for (String line : newLines) {
                    String[] parts = line.split(",");
                    if (parts.length > 0 && existingIds.contains(parts[0].trim())) {
                        JOptionPane.showMessageDialog(this,
                                "Some tasks already exist (duplicate IDs).",
                                "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                }
                // Append new tasks
                existingLines.addAll(newLines);
                java.nio.file.Files.write(destFile.toPath(), existingLines);
                JOptionPane.showMessageDialog(this,
                        "Tasks uploaded successfully!",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
        notifyDashboardToReload();
            } else if (isResource) {
                // Validate uploaded resource file format using ResourceFileReader
                java.nio.file.Path tmp = null;
                try {
                    tmp = java.nio.file.Files.createTempFile("uploaded_resources_", ".tmp");
                    java.nio.file.Files.write(tmp, newLines);
                    boolean[] ok = new boolean[1];
                    java.util.List<org.example.model.Resource> uploadedResources = org.example.model.ResourceFileReader.readFile(tmp.toString(), ok);
                    if (uploadedResources == null || !ok[0]) {
                        JOptionPane.showMessageDialog(this,
                                "Uploaded resources file has invalid format. Please fix and try again.",
                                "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                } finally {
                    try { if (tmp != null) java.nio.file.Files.deleteIfExists(tmp); } catch (Exception ignored) {}
                }
                // Get all valid task IDs from tasks.txt
                File tasksFile = new File(destDir.getParentFile(), "Tasks/tasks.txt");
                java.util.Set<String> validTaskIds = new java.util.HashSet<>();
                if (tasksFile.exists()) {
                    for (String line : java.nio.file.Files.readAllLines(tasksFile.toPath())) {
                        String[] parts = line.split(",");
                        if (parts.length > 0) validTaskIds.add(parts[0].trim());
                    }
                }
                // Parse existing resources
                java.util.Map<String, StringBuilder> resourceMap = new java.util.HashMap<>();
                for (String line : existingLines) {
                    String[] parts = line.split(",", 2);
                    if (parts.length > 0) resourceMap.put(parts[0].trim(), new StringBuilder(line));
                }
                for (String line : newLines) {
                    String[] parts = line.split(",");
                    if (parts.length < 2) continue;
                    String name = parts[0].trim();
                    StringBuilder allocations = new StringBuilder();
                    for (int i = 1; i < parts.length; i++) {
                        String alloc = parts[i].trim();
                        String[] allocParts = alloc.split(":");
                        if (allocParts.length == 2) {
                            String tidStr = allocParts[0].trim();
                            String percStr = allocParts[1].trim();
                            // validate numbers
                            try {
                                int tid = Integer.parseInt(tidStr);
                                double perc = Double.parseDouble(percStr);
                                if (tid < 0 || perc < 0) {
                                    JOptionPane.showMessageDialog(this,
                                            "Negative numbers are not allowed in allocations (task id or percentage).",
                                            "Error", JOptionPane.ERROR_MESSAGE);
                                    return;
                                }
                                if (!validTaskIds.contains(tidStr)) {
                                    JOptionPane.showMessageDialog(this,
                                            "Some tasks do not exist in tasks.txt!",
                                            "Error", JOptionPane.ERROR_MESSAGE);
                                    return;
                                }
                                allocations.append(", ").append(alloc);
                            } catch (NumberFormatException nfe) {
                                JOptionPane.showMessageDialog(this,
                                        "Invalid allocation token: " + alloc + "\nExpected format taskId:percentage",
                                        "Error", JOptionPane.ERROR_MESSAGE);
                                return;
                            }
                        }
                    }
                    if (resourceMap.containsKey(name)) {
                        resourceMap.get(name).append(allocations);
                    } else {
                        resourceMap.put(name, new StringBuilder(line));
                    }
                }
                // Write back
                java.util.List<String> outLines = new java.util.ArrayList<>();
                for (StringBuilder sb : resourceMap.values()) {
                    outLines.add(sb.toString());
                }
                java.nio.file.Files.write(destFile.toPath(), outLines);
                JOptionPane.showMessageDialog(this,
                        "Resources uploaded successfully!",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
        notifyDashboardToReload();
            } else {
                Files.copy(file.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                JOptionPane.showMessageDialog(this,
                        "File uploaded successfully:\n" + destFile.getAbsolutePath(),
                        "Success", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Error saving file: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void notifyDashboardToReload() {
        try {
            for (Window w : Window.getWindows()) {
                if (w == null) continue;
                Class<?> cls = w.getClass();
                if (cls.getSimpleName().equals("dashboard")) {
                    try {
                        java.lang.reflect.Method reload = cls.getDeclaredMethod("reloadData");
                        reload.setAccessible(true);
                        reload.invoke(w);
                    } catch (NoSuchMethodException ignored) {}
                    try {
                        java.lang.reflect.Method refresh = cls.getDeclaredMethod("refreshTableData");
                        refresh.setAccessible(true);
                        refresh.invoke(w);
                    } catch (NoSuchMethodException ignored) {}
                }
            }
        } catch (Exception ex) {
        }
    }
}