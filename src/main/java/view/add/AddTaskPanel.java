package org.example.customComponents.add;

import org.example.customComponents.upload.ModernButton;

import javax.swing.*;
import java.awt.*;

public class AddTaskPanel extends JPanel {
    public JTextField idField, nameField, startDateField, startTimeField, endDateField, endTimeField, dependenciesField;
    public ModernButton addBtn, cancelBtn;

    public AddTaskPanel() {
        setLayout(new GridBagLayout());
        setPreferredSize(new Dimension(560, 380));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 12, 8, 12);

        // Row 0 - Task ID
        c.gridx = 0; c.gridy = 0; c.anchor = GridBagConstraints.EAST; c.fill = GridBagConstraints.NONE; c.weightx = 0;
        add(new JLabel("Task ID:"), c);

        c.gridx = 1; c.gridy = 0; c.anchor = GridBagConstraints.WEST; c.fill = GridBagConstraints.HORIZONTAL; c.weightx = 1.0;
        idField = new JTextField();
        idField.setPreferredSize(new Dimension(220, 28));
        add(idField, c);

        // Row 1 - Name
        c.gridx = 0; c.gridy = 1; c.anchor = GridBagConstraints.EAST; c.fill = GridBagConstraints.NONE; c.weightx = 0;
        add(new JLabel("Name:"), c);

        c.gridx = 1; c.gridy = 1; c.anchor = GridBagConstraints.WEST; c.fill = GridBagConstraints.HORIZONTAL; c.weightx = 1.0;
        nameField = new JTextField();
        nameField.setPreferredSize(new Dimension(360, 28));
        add(nameField, c);

        // Row 2 - Start Date
        c.gridx = 0; c.gridy = 2; c.anchor = GridBagConstraints.EAST; c.fill = GridBagConstraints.NONE; c.weightx = 0;
        add(new JLabel("Start Date (yyyyMMdd):"), c);

        c.gridx = 1; c.gridy = 2; c.anchor = GridBagConstraints.WEST; c.fill = GridBagConstraints.HORIZONTAL; c.weightx = 1.0;
        startDateField = new JTextField();
        startDateField.setPreferredSize(new Dimension(160, 28));
        add(startDateField, c);

        // Row 3 - Start Time
        c.gridx = 0; c.gridy = 3; c.anchor = GridBagConstraints.EAST; c.fill = GridBagConstraints.NONE; c.weightx = 0;
        add(new JLabel("Start Time (HHmm):"), c);

        c.gridx = 1; c.gridy = 3; c.anchor = GridBagConstraints.WEST; c.fill = GridBagConstraints.HORIZONTAL; c.weightx = 1.0;
        startTimeField = new JTextField();
        startTimeField.setPreferredSize(new Dimension(120, 28));
        add(startTimeField, c);

        // Row 4 - End Date
        c.gridx = 0; c.gridy = 4; c.anchor = GridBagConstraints.EAST; c.fill = GridBagConstraints.NONE; c.weightx = 0;
        add(new JLabel("End Date (yyyyMMdd):"), c);

        c.gridx = 1; c.gridy = 4; c.anchor = GridBagConstraints.WEST; c.fill = GridBagConstraints.HORIZONTAL; c.weightx = 1.0;
        endDateField = new JTextField();
        endDateField.setPreferredSize(new Dimension(160, 28));
        add(endDateField, c);

        // Row 5 - End Time
        c.gridx = 0; c.gridy = 5; c.anchor = GridBagConstraints.EAST; c.fill = GridBagConstraints.NONE; c.weightx = 0;
        add(new JLabel("End Time (HHmm):"), c);

        c.gridx = 1; c.gridy = 5; c.anchor = GridBagConstraints.WEST; c.fill = GridBagConstraints.HORIZONTAL; c.weightx = 1.0;
        endTimeField = new JTextField();
        endTimeField.setPreferredSize(new Dimension(120, 28));
        add(endTimeField, c);

        // Row 6 - Dependencies
        c.gridx = 0; c.gridy = 6; c.anchor = GridBagConstraints.EAST; c.fill = GridBagConstraints.NONE; c.weightx = 0;
        add(new JLabel("Dependencies (comma separated IDs):"), c);

        c.gridx = 1; c.gridy = 6; c.anchor = GridBagConstraints.WEST; c.fill = GridBagConstraints.HORIZONTAL; c.weightx = 1.0;
        dependenciesField = new JTextField();
        dependenciesField.setPreferredSize(new Dimension(360, 28));
        add(dependenciesField, c);

        // Row 7 - Buttons
        c.gridx = 0; c.gridy = 7; c.gridwidth = 2; c.anchor = GridBagConstraints.SOUTHEAST; c.fill = GridBagConstraints.NONE; c.weightx = 0;
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        addBtn = new JButton("Add Task");
        cancelBtn = new JButton("Cancel");
        p.add(addBtn);
        p.add(cancelBtn);
        add(p, c);
    }
}
