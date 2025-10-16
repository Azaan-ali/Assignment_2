import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import org.example.dao.*;
import org.example.model.*;
import org.example.customComponents.upload.*;
import java.util.List;
import java.time.format.DateTimeFormatter;
import java.awt.Font;
import javax.swing.BorderFactory;
import java.awt.Window;
import javax.swing.JOptionPane;
import javax.swing.JDialog;
import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;


public class dashboard extends JFrame {
    private JTable tab;
    private static String[] colNames = {"Id", "Task", "Start", "End", "Dependencies", "Resources"};
    private Object[][] data;

    // Button dimension var
    private static final Dimension BTN_SIZE = new Dimension(180, 30); // <---- size of btns
    private ModernButton analyzeBtn;
    private ModernButton visualizeBtn;
    private JLabel projectLabel;
    public dashboard(Object[][] tableData) { 
        this.data = tableData;

        setTitle("Project Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Main panel
        JPanel maiPanel = new JPanel(new BorderLayout());

        // Top panel with BoxLayout
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));

        // Upper top panel buttons
        JPanel upperTopPanel = new JPanel(new FlowLayout());
        ModernButton btnNew = new JButton("[New]");
        ModernButton btnLoad = new JButton("[Load]");
        ModernButton btnSave = new JButton("[Save]");
        ModernButton btnClose = new JButton("[Close]");

        // Set button size using BTN_SIZE
        ModernButton[] upperBtns = {btnNew,btnLoad, btnSave, btnClose};
        for (ModernButton b : upperBtns) {
            b.setPreferredSize(BTN_SIZE);
            b.setMaximumSize(BTN_SIZE);
        }

    // Project name label
    String projectName = (Data.project != null) ? Data.project.getProjectName() : "________________";
    projectLabel = new JLabel("Project: " + projectName);
    projectLabel.setFont(new Font(projectLabel.getFont().getName(), Font.BOLD, 18));
    projectLabel.setBorder(BorderFactory.createEmptyBorder(0, 25, 0, 0));
        upperTopPanel.add(btnNew);
        upperTopPanel.add(btnLoad);
        upperTopPanel.add(btnSave);
        upperTopPanel.add(btnClose);
        upperTopPanel.add(projectLabel);

        // Lower top panel buttons
        JPanel lowerTopPanel = new JPanel(new FlowLayout());
        ModernButton btnAddTask = new JButton("[Add Tasks]");
        ModernButton btnAddResources = new JButton("[Add Resources]");
        ModernButton btnUploadTasks = new JButton("[Upload Tasks]");
        ModernButton btnUploadResources = new JButton("[Upload Resources]");
    analyzeBtn = new JButton("[Analyze]");
    visualizeBtn = new JButton("[Visualize]");

    ModernButton[] lowerBtns = {btnAddTask, btnAddResources, btnUploadTasks, btnUploadResources, analyzeBtn, visualizeBtn};
        for (ModernButton b : lowerBtns) {
            b.setPreferredSize(BTN_SIZE);
            b.setMaximumSize(BTN_SIZE);
            b.setAlignmentX(Component.CENTER_ALIGNMENT);
            lowerTopPanel.add(b);
        }


        topPanel.add(upperTopPanel);
        topPanel.add(lowerTopPanel);

        // Center panel for JTable
        JPanel centerPanel = new JPanel(new BorderLayout());
        DefaultTableModel tableModel = new DefaultTableModel(data, colNames) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JScrollPane scrollPane = createCustomTable(tableModel);
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        // Bottom panel for label
        JPanel bottomPanel = new JPanel(new FlowLayout());
        JLabel label = new JLabel("* Resources with partial allocation");
        bottomPanel.add(label);

        // Add panels to main panel
        maiPanel.add(topPanel, BorderLayout.NORTH);
        maiPanel.add(centerPanel, BorderLayout.CENTER);
        maiPanel.add(bottomPanel, BorderLayout.SOUTH);

        //listeners
        // Upper panel buttons
btnNew.addActionListener(e -> newBtnLogic());
btnLoad.addActionListener(e-> loadBtnLogic());
btnSave.addActionListener(e -> saveBtnLogic());
btnClose.addActionListener(e -> closeBtnLogic());

// Lower panel buttons
btnUploadTasks.addActionListener(e -> uploadTaskBtnLogic());
btnUploadResources.addActionListener(e -> uploadResourceBtnLogic());
analyzeBtn.addActionListener(e -> analyzeBtnLogic());
visualizeBtn.addActionListener(e -> visualizeBtnLogic());
btnAddTask.addActionListener(e-> addTaskBtnLogic());
btnAddResources.addActionListener(e-> addResourceBtnLogic());

    // initial enabled state according to Data validity
    boolean enabled = (Data.tasks != null && Data.resources != null);
    analyzeBtn.setEnabled(enabled);
    visualizeBtn.setEnabled(enabled);

        add(maiPanel);

        // Maximize window
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setVisible(true);

    }

    
    
    private java.util.List<String> readProjectsFile() throws java.io.IOException {
        String projectsFile = "C://Users//ahmad//IdeaProjects//SCD_Assignments//ass2//src//main//resources//uploadedFiles//Projects//projects.txt";
        java.io.File f = new java.io.File(projectsFile);
        if (!f.exists()) return new ArrayList<>();
        return java.nio.file.Files.readAllLines(f.toPath());
    }

    private void writeProjectsFile(java.util.List<String> lines) throws java.io.IOException {
        String projectsFile = "C://Users//ahmad//IdeaProjects//SCD_Assignments//ass2//src//main//resources//uploadedFiles//Projects//projects.txt";
        java.io.File f = new java.io.File(projectsFile);
        f.getParentFile().mkdirs();
        java.nio.file.Files.write(f.toPath(), lines);
    }

    public void newBtnLogic(){
        String name = JOptionPane.showInputDialog(this, "Enter new project name:", "New Project", JOptionPane.PLAIN_MESSAGE);
        if (name == null) return; // cancelled
        name = name.trim(); if (name.isEmpty()) { JOptionPane.showMessageDialog(this, "Name required", "Error", JOptionPane.ERROR_MESSAGE); return; }
        try {
            java.util.List<String> projects = readProjectsFile();
            int maxId = 0; for (String l : projects) { if (l.trim().isEmpty()) continue; String[] p = l.split(","); try { maxId = Math.max(maxId, Integer.parseInt(p[0].trim())); } catch (Exception ignored) {} }
            int newId = maxId + 1;
            String tasksFileName = "tasks" + newId + ".txt";
            String allocFileName = "allocations" + newId + ".txt";
            projects.add(newId + "," + name + "," + tasksFileName + "," + allocFileName);
            writeProjectsFile(projects);
            // create empty files
            String base = "C://Users//ahmad//IdeaProjects//SCD_Assignments//ass2//src//main//resources//uploadedFiles";
            java.io.File tf = new java.io.File(base + "//Tasks//" + tasksFileName); tf.getParentFile().mkdirs(); tf.createNewFile();
            java.io.File af = new java.io.File(base + "//Resources//" + allocFileName); af.getParentFile().mkdirs(); af.createNewFile();
            // set current project
            Data.project = new Project(newId, name);
            writeCurrentProjectFile(newId);
            reloadData(); refreshTableData();
            projectLabel.setText("Project: " + name);
            JOptionPane.showMessageDialog(this, "Project created and loaded", "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE); }
    }

    public void loadBtnLogic(){
        try {
            java.util.List<String> projects = readProjectsFile();
            if (projects.isEmpty()) { JOptionPane.showMessageDialog(this, "No projects available", "Info", JOptionPane.INFORMATION_MESSAGE); return; }
            java.util.List<String> names = new ArrayList<>();
            java.util.List<Integer> ids = new ArrayList<>();
            for (String l : projects) { if (l.trim().isEmpty()) continue; String[] p = l.split(","); if (p.length>=4) { ids.add(Integer.parseInt(p[0].trim())); names.add(p[1].trim()); } }

            // Show custom Load Project dialog
            org.example.customComponents.add.LoadProjectPanel panel = new org.example.customComponents.add.LoadProjectPanel();
            for (String n : names) panel.projectCombo.addItem(n);
            JDialog dialog = new JDialog(this, "Load Project", true);
            dialog.getContentPane().add(panel);
            dialog.pack(); dialog.setLocationRelativeTo(this);

            final boolean[] confirmed = {false};
            panel.cancelBtn.addActionListener(e -> dialog.dispose());
            panel.okBtn.addActionListener(e -> { confirmed[0] = true; dialog.dispose(); });
            dialog.setVisible(true);
            if (!confirmed[0]) return; // cancelled

            int selIdx = panel.projectCombo.getSelectedIndex();
            if (selIdx < 0) return;
            int id = ids.get(selIdx);
            java.util.Map<Integer,String[]> map = Data.getProjectsMap();
            String[] p = map.get(id);
            if (p == null) { JOptionPane.showMessageDialog(this, "Project metadata missing", "Error", JOptionPane.ERROR_MESSAGE); return; }

            // Validate task and allocation files for the selected project before switching
            String base = "C://Users//ahmad//IdeaProjects//SCD_Assignments//ass2//src//main//resources//uploadedFiles";
            String tasksFilePath = base + "//Tasks//" + p[1];
            String allocationsFilePath = base + "//Resources//" + p[2];
            boolean[] tasksOk = new boolean[1];
            boolean[] resourcesOk = new boolean[1];
            java.util.List<org.example.model.Task> tmpTasks = org.example.model.TaskFileReader.readFile(tasksFilePath, tasksOk);
            java.util.List<org.example.model.Resource> tmpResources = org.example.model.ResourceFileReader.readFile(allocationsFilePath, resourcesOk);
            if (tmpTasks == null || tmpResources == null || !tasksOk[0] || !resourcesOk[0]) {
                JOptionPane.showMessageDialog(this, "Selected project has invalid task or resource file format. Load aborted.", "Load Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // additional runtime dependency checks
            String runtimeValidationMsg = org.example.model.TaskFileReader.validateTasksRuntime(tmpTasks);
            if (runtimeValidationMsg != null) {
                JOptionPane.showMessageDialog(this, "Selected project's tasks failed validation: \n" + runtimeValidationMsg + "\nLoad aborted.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            //  the switch
            Data.project = new Project(id, p[0]);
            // Update only currentProject.txt
            writeCurrentProjectFile(id);
            // assign validated data into Data and refresh
            Data.tasks = tmpTasks;
            Data.resources = tmpResources;
            reloadData(); refreshTableData();
            projectLabel.setText("Project: " + p[0]);
            JOptionPane.showMessageDialog(this, "Project loaded", "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE); }
    }

    public void saveBtnLogic(){
        if (Data.project == null) { JOptionPane.showMessageDialog(this, "No project loaded", "Error", JOptionPane.ERROR_MESSAGE); return; }
        try { writeSaveFile(Data.project.getProjectId()); writeCurrentProjectFile(Data.project.getProjectId()); JOptionPane.showMessageDialog(this, "Current project saved", "Success", JOptionPane.INFORMATION_MESSAGE); }
        catch (Exception ex) { JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE); }
    }

    private void updateCurrentAndSave(int projectId) throws java.io.IOException {
        writeCurrentProjectFile(projectId);
        writeSaveFile(projectId);
    }

    private void writeCurrentProjectFile(int projectId) throws java.io.IOException {
        String base = "C://Users//ahmad//IdeaProjects//SCD_Assignments//ass2//src//main//resources//uploadedFiles";
        java.io.File current = new java.io.File(base + "//CurrentProject//currentProject.txt"); current.getParentFile().mkdirs(); java.nio.file.Files.write(current.toPath(), java.util.Arrays.asList(String.valueOf(projectId)));
    }

    private void writeSaveFile(int projectId) throws java.io.IOException {
        String base = "C://Users//ahmad//IdeaProjects//SCD_Assignments//ass2//src//main//resources//uploadedFiles";
        java.io.File save = new java.io.File(base + "//Save//save.txt"); save.getParentFile().mkdirs(); java.nio.file.Files.write(save.toPath(), java.util.Arrays.asList(String.valueOf(projectId)));
    }
    public void closeBtnLogic(){
       for (Window w : Window.getWindows()) {
    if (w instanceof JFrame) {
        w.dispose(); 
    }
}
    }
    public void uploadTaskBtnLogic(){
        uploadTask u = new uploadTask();
        u.setVisible(true);
    }
    public void uploadResourceBtnLogic(){
        uploadResource u = new uploadResource();
        u.setVisible(true);
    }
    public void analyzeBtnLogic(){
        try {
            org.example.customComponents.analyze.AnalyzePanel ap = new org.example.customComponents.analyze.AnalyzePanel();
            ap.setVisible(true);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Unable to open Analyze panel: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    public void visualizeBtnLogic(){
        ganttChart g =new ganttChart();
        g.setVisible(true);
    }

    
    public void addTaskBtnLogic(){
        org.example.customComponents.add.AddTaskPanel panel = new org.example.customComponents.add.AddTaskPanel();
        JDialog dialog = new JDialog(this, "Add Task", true);
        dialog.getContentPane().add(panel);
        dialog.pack();
        dialog.setLocationRelativeTo(this);

        panel.cancelBtn.addActionListener(e -> dialog.dispose());
        panel.addBtn.addActionListener(e -> {
            String id = panel.idField.getText().trim();
            String name = panel.nameField.getText().trim();
            String startDate = panel.startDateField.getText().trim();
            String startTime = panel.startTimeField.getText().trim();
            String endDate = panel.endDateField.getText().trim();
            String endTime = panel.endTimeField.getText().trim();
            String deps = panel.dependenciesField.getText().trim();

            // Basic validation
            if (id.isEmpty() || name.isEmpty() || startDate.isEmpty() || startTime.isEmpty() || endDate.isEmpty() || endTime.isEmpty()) {
                JOptionPane.showMessageDialog(this, "All fields except dependencies are required!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!id.matches("\\d+")) { JOptionPane.showMessageDialog(this, "Task ID must be numeric", "Error", JOptionPane.ERROR_MESSAGE); return; }
            if (!startDate.matches("\\d{8}") || !endDate.matches("\\d{8}")) { JOptionPane.showMessageDialog(this, "Dates must be yyyyMMdd", "Error", JOptionPane.ERROR_MESSAGE); return; }
            if (!startTime.matches("\\d{4}") || !endTime.matches("\\d{4}")) { JOptionPane.showMessageDialog(this, "Times must be HHmm", "Error", JOptionPane.ERROR_MESSAGE); return; }
            // validate hours/minutes
            try {
                int sh = Integer.parseInt(startTime.substring(0,2));
                int sm = Integer.parseInt(startTime.substring(2,4));
                int eh = Integer.parseInt(endTime.substring(0,2));
                int em = Integer.parseInt(endTime.substring(2,4));
                if (sh<0||sh>23||eh<0||eh>23||sm<0||sm>59||em<0||em>59) { JOptionPane.showMessageDialog(this, "Hour 0-23 and minute 0-59 required", "Error", JOptionPane.ERROR_MESSAGE); return; }
                java.time.LocalDateTime sdt = java.time.LocalDateTime.of(Integer.parseInt(startDate.substring(0,4)), Integer.parseInt(startDate.substring(4,6)), Integer.parseInt(startDate.substring(6,8)), sh, sm);
                java.time.LocalDateTime edt = java.time.LocalDateTime.of(Integer.parseInt(endDate.substring(0,4)), Integer.parseInt(endDate.substring(4,6)), Integer.parseInt(endDate.substring(6,8)), eh, em);
                if (!edt.isAfter(sdt)) { JOptionPane.showMessageDialog(this, "End date/time must be after start date/time", "Error", JOptionPane.ERROR_MESSAGE); return; }
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Invalid date/time values", "Error", JOptionPane.ERROR_MESSAGE); return; }

                // Ensure unique ID and validate dependencies
                try {
                    String base = "C://Users//ahmad//IdeaProjects//SCD_Assignments//ass2//src//main//resources//uploadedFiles";
                    String tasksFilePath = base + "//Tasks//tasks.txt"; // default
                    if (Data.project != null) {
                        tasksFilePath = base + "//Tasks//" + Data.getTasksFilenameForProject(Data.project.getProjectId());
                    }
                    File file = new File(tasksFilePath);
                    List<String> lines = file.exists() ? Files.readAllLines(file.toPath()) : new ArrayList<>();
                    Set<String> existingIds = new HashSet<>();
                    for (String line : lines) {
                        String[] parts = line.split(",");
                        if (parts.length > 0) existingIds.add(parts[0].trim());
                    }
                    if (existingIds.contains(id)) {
                        JOptionPane.showMessageDialog(this, "Task ID already exists", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    // Validate dependencies 
                    if (!deps.isEmpty()) {
                        if (!deps.matches("\\d+(,\\d+)*")) {
                            JOptionPane.showMessageDialog(this, "Dependencies must be comma-separated numbers with no spaces (e.g. 1,2,3)", "Error", JOptionPane.ERROR_MESSAGE);
                            return;
                        }

                        String[] depArr = deps.split(",");
                        int newId = Integer.parseInt(id);
                        for (String d : depArr) {
                            int depId = Integer.parseInt(d);
                            // dependency must exist already
                            if (!existingIds.contains(String.valueOf(depId))) {
                                JOptionPane.showMessageDialog(this, "Dependency task id " + depId + " does not exist", "Error", JOptionPane.ERROR_MESSAGE);
                                return;
                            }
                            // dependency cannot be >= new task id
                            if (depId >= newId) {
                                JOptionPane.showMessageDialog(this, "Dependency ids must be less than the new task id (cannot depend on self or future tasks)", "Error", JOptionPane.ERROR_MESSAGE);
                                return;
                            }
                        }
                    }

                    StringBuilder sb = new StringBuilder();
                    sb.append(id).append(", ").append(name).append(", ")
                      .append(startDate).append("+").append(startTime).append(", ")
                      .append(endDate).append("+").append(endTime);
                    if (!deps.isEmpty()) sb.append(", ").append(deps);
                    lines.add(sb.toString());
                    Files.write(file.toPath(), lines);
                    reloadData();
                    refreshTableData();
                    JOptionPane.showMessageDialog(this, "Task added", "Success", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Error: "+ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE); }
        });

        dialog.setVisible(true);
    }

    public void addResourceBtnLogic(){
        org.example.customComponents.add.AddResourcePanel panel = new org.example.customComponents.add.AddResourcePanel();
        try {
            String base = "C://Users//ahmad//IdeaProjects//SCD_Assignments//ass2//src//main//resources//uploadedFiles";
            String allocFilePath = base + "//Resources//allocations.txt";
            if (Data.project != null) allocFilePath = base + "//Resources//" + Data.getAllocFilenameForProject(Data.project.getProjectId());
            File file = new File(allocFilePath);
            if (file.exists()) {
                for (String line : Files.readAllLines(file.toPath())) {
                    String[] parts = line.split(",",2); if (parts.length>0) { String n = parts[0].trim(); if (n.length()>0) panel.nameCombo.addItem(n); }
                }
            }
        } catch (Exception ignored) {}

        JDialog dialog = new JDialog(this, "Add Resource", true);
        dialog.getContentPane().add(panel);
        dialog.pack(); dialog.setLocationRelativeTo(this);

        panel.cancelBtn.addActionListener(e -> dialog.dispose());
        panel.addBtn.addActionListener(e -> {
            String name = ((String)panel.nameCombo.getEditor().getItem()).trim();
            String taskId = panel.taskIdField.getText().trim();
            String percent = panel.percentField.getText().trim();
            if (name.isEmpty() || taskId.isEmpty() || percent.isEmpty()) { JOptionPane.showMessageDialog(this, "All fields required", "Error", JOptionPane.ERROR_MESSAGE); return; }
            if (!taskId.matches("\\d+")) { JOptionPane.showMessageDialog(this, "Task ID numeric", "Error", JOptionPane.ERROR_MESSAGE); return; }
            if (!percent.matches("\\d{1,3}")) { JOptionPane.showMessageDialog(this, "Percent numeric", "Error", JOptionPane.ERROR_MESSAGE); return; }
            int p = Integer.parseInt(percent); if (p<0||p>100) { JOptionPane.showMessageDialog(this, "Percent 0-100", "Error", JOptionPane.ERROR_MESSAGE); return; }
            // check task exists
            try {
                String base = "C://Users//ahmad//IdeaProjects//SCD_Assignments//ass2//src//main//resources//uploadedFiles";
                String tasksFilePath = base + "//Tasks//tasks.txt";
                if (Data.project != null) tasksFilePath = base + "//Tasks//" + Data.getTasksFilenameForProject(Data.project.getProjectId());
                File tasksFile = new File(tasksFilePath);
                Set<String> valid = new HashSet<>();
                if (tasksFile.exists()) { for (String L : Files.readAllLines(tasksFile.toPath())) { String[] pss = L.split(","); if (pss.length>0) valid.add(pss[0].trim()); } }
                if (!valid.contains(taskId)) { JOptionPane.showMessageDialog(this, "Task ID does not exist", "Error", JOptionPane.ERROR_MESSAGE); return; }
                // update allocations file
                String allocFilePath = base + "//Resources//allocations.txt";
                if (Data.project != null) allocFilePath = base + "//Resources//" + Data.getAllocFilenameForProject(Data.project.getProjectId());
                File allocFile = new File(allocFilePath);
                List<String> lines = allocFile.exists() ? Files.readAllLines(allocFile.toPath()) : new ArrayList<>();
                boolean found=false;
                for (int i=0;i<lines.size();i++){
                    String L = lines.get(i); String[] parts = L.split(",",2);
                    if (parts.length>0 && parts[0].trim().equalsIgnoreCase(name)) { lines.set(i, L + ", " + taskId + ":" + percent); found=true; break; }
                }
                if (!found) lines.add(name + ", " + taskId + ":" + percent);
                Files.write(allocFile.toPath(), lines);
                reloadData(); refreshTableData();
                JOptionPane.showMessageDialog(this, "Resource updated", "Success", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Error: "+ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE); }
        });

        dialog.setVisible(true);
    }

    private void reloadData() {
        try {
            String base = "C://Users//ahmad//IdeaProjects//SCD_Assignments//ass2//src//main//resources//uploadedFiles";
            String tasksFilePath = base + "//Tasks//tasks.txt";
            String allocationsFilePath = base + "//Resources//allocations.txt";
            if (Data.project != null) {
                tasksFilePath = base + "//Tasks//" + Data.getTasksFilenameForProject(Data.project.getProjectId());
                allocationsFilePath = base + "//Resources//" + Data.getAllocFilenameForProject(Data.project.getProjectId());
            }
            Data.tasks = TaskFileReader.readFile(tasksFilePath);
            Data.resources = ResourceFileReader.readFile(allocationsFilePath);
            // rebuild project
            int pid = (Data.project != null) ? Data.project.getProjectId() : 1;
            String pname = (Data.project != null) ? Data.project.getProjectName() : "Default";
            Data.project = new Project(pid, pname);
            for (Task task : Data.tasks) {
                if (task.getDependencyIds().isEmpty()) Data.project.addTask(task);
                else {
                    GroupTask gt = new GroupTask(task.getTaskId(), task.getTitle()+" (Group)", task.getStartDate(), task.getStartTime(), task.getEndDate(), task.getEndTime());
                    gt.addSubTask(task); Data.project.addTask(gt);
                }
            }
            for (Resource r : Data.resources) Data.project.addResource(r);
        } catch (Exception ex) {
            // issay baad mein dekhtay hain!
        }
        // Disable analyze/visualize when data is invalid (null)
        boolean enabled = (Data.tasks != null && Data.resources != null);
        if (analyzeBtn != null) analyzeBtn.setEnabled(enabled);
        if (visualizeBtn != null) visualizeBtn.setEnabled(enabled);
    }


    private JScrollPane createCustomTable(DefaultTableModel tableModel) {
        org.example.customComponents.table.CustomTable ct = new org.example.customComponents.table.CustomTable(tableModel);
        tab = ct.getTable();

        // Column width 
        int[] widths = {60, 240, 160, 160, 180, 220};
        for (int i = 0; i < widths.length && i < tab.getColumnCount(); i++) {
            tab.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        return ct;
    }

    private void refreshTableData() {
        Object[][] newData = buildTableData();
        DefaultTableModel model = (DefaultTableModel) tab.getModel();
        model.setDataVector(newData, colNames);
    }

    private static Object[][] buildTableData() {
        List<Task> tasks = Data.tasks;
        List<Resource> resources = Data.resources;

        Object[][] data = new Object[tasks.size()][colNames.length];

        for (int i = 0; i < tasks.size(); i++) {
            Task t = tasks.get(i);

            data[i][0] = t.getTaskId();
            data[i][1] = t.getTitle();
            DateTimeFormatter dateFmt = DateTimeFormatter.ofPattern("yyyyMMdd");
            DateTimeFormatter timeFmt = DateTimeFormatter.ofPattern("HHmm");
            String sd = t.getStartDate().format(dateFmt);
            String st = t.getStartTime().format(timeFmt);
            String ed = t.getEndDate().format(dateFmt);
            String et = t.getEndTime().format(timeFmt);
            // single-line format: YYYYMMDD +HHmm
            data[i][2] = sd + " +" + st;
            data[i][3] = ed + " +" + et;

            // Dependencies comma separated string
            List<Integer> deps = t.getDependencyIds();
            data[i][4] = deps.isEmpty() ? "" : String.join(", ", deps.stream()
                                                    .map(String::valueOf)
                                                    .toArray(String[]::new));

            // Resources assigned to this task
            StringBuilder resourceNames = new StringBuilder();
            for (Resource r : resources) {
                for (Allocation alloc : r.getAllocations()) {
                    if (alloc.getTaskId() == t.getTaskId()) {
                        if (resourceNames.length() > 0) resourceNames.append(", ");
                        String name = r.getName();
                        if (alloc.getPercentage() < 100) {
                            name += "*";
                        }
                        resourceNames.append(name);
                    }
                }
            }
            data[i][5] = resourceNames.toString();
        }

        return data;
    }

    public static void main(String[] args) {
        if (Data.tasks == null || Data.resources == null) {
            System.out.println("No tasks or resources loaded!");
            return;
        }

        Object[][] data = buildTableData();
        new dashboard(data);
    }
}
