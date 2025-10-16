package org.example.customComponents.analyze;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

import org.example.dao.Data;
import org.example.model.*;

public class AnalyzePanel extends JFrame {
    private JRadioButton rb1, rb2, rb3, rb4;
    private JTable table;
    private DefaultTableModel model;
    private JTextArea summaryArea;

    public AnalyzePanel() {
    setTitle("Project Analysis");
    setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    setExtendedState(JFrame.MAXIMIZED_BOTH);
    setLayout(new BorderLayout(8,8));

        // Top radio buttons
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 12));
        rb1 = new JRadioButton("Project Completion & Duration");
        rb2 = new JRadioButton("Overlapping Tasks Analysis");
        rb3 = new JRadioButton("Team Formation for Tasks");
        rb4 = new JRadioButton("Total Effort by Resource");

        //dotted focus rm
        JRadioButton[] rbs = {rb1, rb2, rb3, rb4};
        for (JRadioButton rb : rbs) {
            rb.setFocusPainted(false);
            rb.setFocusable(false);
            rb.setOpaque(false);
            rb.setBorder(BorderFactory.createEmptyBorder(4,4,4,4));
        }
        ButtonGroup bg = new ButtonGroup();
        bg.add(rb1); bg.add(rb2); bg.add(rb3); bg.add(rb4);
        rb1.setSelected(true);
        top.add(rb1); top.add(rb2); top.add(rb3); top.add(rb4);
        add(top, BorderLayout.NORTH);

        // Table
    model = new DefaultTableModel();
    org.example.customComponents.table.CustomTable ct = new org.example.customComponents.table.CustomTable(model);
    ct.getTable().setAutoResizeMode(JTable.AUTO_RESIZE_NEXT_COLUMN);
    add(ct, BorderLayout.CENTER);

        // Summary area
        summaryArea = new JTextArea(6, 80);
        summaryArea.setEditable(false);
        summaryArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane summaryScroll = new JScrollPane(summaryArea);
        add(summaryScroll, BorderLayout.SOUTH);

        // Listeners
        rb1.addActionListener(e -> showProjectSummary());
        rb2.addActionListener(e -> showOverlaps());
        rb3.addActionListener(e -> showTeamFormation());
        rb4.addActionListener(e -> showEfforts());

        // Default view
        showProjectSummary();
    }

    private void showProjectSummary() {
        summaryArea.setText("");
        if (Data.project == null) {
            model.setDataVector(new Object[][]{}, new String[]{"Message"});
            summaryArea.setText("No project loaded");
            return;
        }

        List<BaseTask> tasks = Data.project.getTasks();
        String[] cols = {"Id", "Title", "Type", "Duration (hours)"};
        Object[][] rows = new Object[tasks.size()][cols.length];
        for (int i = 0; i < tasks.size(); i++) {
            BaseTask t = tasks.get(i);
            rows[i][0] = t.getTaskId();
            rows[i][1] = t.getTitle();
            rows[i][2] = (t instanceof GroupTask) ? "Group Task" : "Individual Task";
            rows[i][3] = t.getDuration();
        }
        model.setDataVector(rows, cols);

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        String completion = (Data.project.calculateCompletionTime() == null) ? "N/A" : Data.project.calculateCompletionTime().format(fmt);
        long total = Data.project.calculateTotalDuration();

        StringBuilder sb = new StringBuilder();
        sb.append("Project Completion Time: ").append(completion).append("\n");
        sb.append("Total Project Duration: ").append(total).append(" hours\n\n");
        summaryArea.setText(sb.toString());
    }

    private void showOverlaps() {
        summaryArea.setText("");
        if (Data.project == null) {
            model.setDataVector(new Object[][]{}, new String[]{"Message"});
            summaryArea.setText("No project loaded");
            return;
        }

        List<BaseTask> tasks = Data.project.getTasks();
        java.util.List<Object[]> rowsList = new java.util.ArrayList<>();

        // Time overlaps
        for (int i = 0; i < tasks.size(); i++) {
            for (int j = i+1; j < tasks.size(); j++) {
                if (tasks.get(i).isOverlapping(tasks.get(j))) {
                    rowsList.add(new Object[]{"Overlap", tasks.get(i).getTaskId(), tasks.get(i).getTitle(), tasks.get(j).getTaskId(), tasks.get(j).getTitle(), "Overlapping"});
                }
            }
        }

        // Dependency violations
        for (BaseTask task : tasks) {
            java.util.List<Integer> dependencyIds = new java.util.ArrayList<>();
            if (task instanceof Task) dependencyIds = ((Task)task).getDependencyIds();
            else if (task instanceof GroupTask && !((GroupTask)task).getSubTasks().isEmpty()) dependencyIds = ((GroupTask)task).getSubTasks().get(0).getDependencyIds();

            if (!dependencyIds.isEmpty()) {
                java.time.LocalDateTime taskStart = java.time.LocalDateTime.of(task.getStartDate(), task.getStartTime());
                for (Integer depId : dependencyIds) {
                    BaseTask dep = tasks.stream().filter(t -> t.getTaskId().equals(depId)).findFirst().orElse(null);
                    if (dep != null) {
                        java.time.LocalDateTime depEnd = java.time.LocalDateTime.of(dep.getEndDate(), dep.getEndTime());
                        if (taskStart.isBefore(depEnd)) {
                            rowsList.add(new Object[]{"DependencyViolation", dep.getTaskId(), dep.getTitle(), task.getTaskId(), task.getTitle(),
                                    "Dependency violation: starts before dependency completes"});
                        }
                    }
                }
            }
        }

        String[] cols = {"Type", "A Id", "A Title", "B Id", "B Title", "Message"};
        Object[][] rows = new Object[rowsList.size()][cols.length];
        for (int i = 0; i < rowsList.size(); i++) rows[i] = rowsList.get(i);
        model.setDataVector(rows, cols);

        // textual summary 
        StringBuilder sb = new StringBuilder();
        sb.append("=== OVERLAPPING TASKS ANALYSIS ===\n");
        if (rowsList.isEmpty()) sb.append("No overlaps or dependency violations detected.\n");
        else {
            for (Object[] r : rowsList) {
                sb.append(r[0]).append(": ").append(r[2]).append(" <-> ").append(r[4]).append(" -> ").append(r[5]).append("\n");
            }
        }
        summaryArea.setText(sb.toString());
    }

    private void showTeamFormation() {
        summaryArea.setText("");
        if (Data.project == null) { model.setDataVector(new Object[][]{}, new String[]{"Message"}); summaryArea.setText("No project loaded"); return; }

        List<BaseTask> tasks = Data.project.getTasks();
        java.util.List<Object[]> rowsList = new java.util.ArrayList<>();
        for (BaseTask t : tasks) {
            Map<String, Double> team = Data.project.getTeamForTaskWithPercentages(t.getTaskId());
            if (team.isEmpty()) {
                rowsList.add(new Object[]{t.getTaskId(), t.getTitle(), (t instanceof GroupTask)?"Group Task":"Individual Task", "(No resources)", ""});
            } else {
                for (Map.Entry<String, Double> e : team.entrySet()) {
                    rowsList.add(new Object[]{t.getTaskId(), t.getTitle(), (t instanceof GroupTask)?"Group Task":"Individual Task", e.getKey(), e.getValue()});
                }
            }
        }
        String[] cols = {"TaskId", "TaskTitle", "Type", "MemberName", "Percentage"};
        Object[][] rows = new Object[rowsList.size()][cols.length];
        for (int i=0;i<rowsList.size();i++) rows[i]=rowsList.get(i);
        model.setDataVector(rows, cols);

        // textual summary
        StringBuilder sb = new StringBuilder();
        for (BaseTask t : tasks) {
            sb.append("Task ").append(t.getTaskId()).append(" ('").append(t.getTitle()).append("'):\n");
            sb.append("  Type: ").append((t instanceof GroupTask)?"Group Task":"Individual Task").append("\n");
            Map<String, Double> team = Data.project.getTeamForTaskWithPercentages(t.getTaskId());
            if (team.isEmpty()) sb.append("  Team members: (none)\n\n");
            else {
                sb.append("Team members:\n");
                for (Map.Entry<String, Double> e : team.entrySet()) sb.append("  - ").append(e.getKey()).append(", ").append(e.getValue()).append("% allocation\n");
                sb.append("\n");
            }
        }
        summaryArea.setText(sb.toString());
    }

    private void showEfforts() {
        summaryArea.setText("");
        if (Data.project == null) { model.setDataVector(new Object[][]{}, new String[]{"Message"}); summaryArea.setText("No project loaded"); return; }

        Map<String, Double> efforts = Data.project.calculateEfforts();
        String[] cols = {"Resource", "Effort (hours)"};
        Object[][] rows = new Object[efforts.size()][2];
        int i = 0;
        for (Map.Entry<String, Double> e : efforts.entrySet()) {
            rows[i][0] = e.getKey(); rows[i][1] = e.getValue(); i++;
        }
        model.setDataVector(rows, cols);

        StringBuilder sb = new StringBuilder();
        sb.append("Resource effort breakdown:\n");
        for (Map.Entry<String, Double> e : efforts.entrySet()) sb.append("  - ").append(e.getKey()).append(": ").append(e.getValue()).append(" hours\n");
        summaryArea.setText(sb.toString());
    }
}
