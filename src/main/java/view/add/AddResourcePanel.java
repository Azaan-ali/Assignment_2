package org.example.customComponents.add;

import org.example.customComponents.upload.ModernButton;

import javax.swing.*;
import java.awt.*;

public class AddResourcePanel extends JPanel {
    public JComboBox<String> nameCombo;
    public JTextField taskIdField, percentField;
    public ModernButton addBtn, cancelBtn;

    public AddResourcePanel() {
        setLayout(new GridBagLayout());
        setPreferredSize(new Dimension(520, 220));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 10, 8, 10);

        // Row 0 - Resource Name
        c.gridx = 0; c.gridy = 0; c.anchor = GridBagConstraints.EAST;
        add(new JLabel("Resource Name:"), c);

        c.gridx = 1; c.gridy = 0; c.anchor = GridBagConstraints.WEST; c.fill = GridBagConstraints.HORIZONTAL; c.weightx = 1.0;
        nameCombo = new JComboBox<>();
        nameCombo.setEditable(true);
        nameCombo.setPreferredSize(new Dimension(260, 28));
        add(nameCombo, c);

        // Row 1 - Task ID
        c.gridx = 0; c.gridy = 1; c.anchor = GridBagConstraints.EAST; c.fill = GridBagConstraints.NONE; c.weightx = 0;
        add(new JLabel("Task ID:"), c);

        c.gridx = 1; c.gridy = 1; c.anchor = GridBagConstraints.WEST; c.fill = GridBagConstraints.HORIZONTAL; c.weightx = 1.0;
        taskIdField = new JTextField();
        taskIdField.setPreferredSize(new Dimension(120, 28));
        add(taskIdField, c);

        // Row 2 - Allocation %
        c.gridx = 0; c.gridy = 2; c.anchor = GridBagConstraints.EAST; c.fill = GridBagConstraints.NONE; c.weightx = 0;
        add(new JLabel("Allocation % (0-100):"), c);

        c.gridx = 1; c.gridy = 2; c.anchor = GridBagConstraints.WEST; c.fill = GridBagConstraints.HORIZONTAL; c.weightx = 1.0;
        percentField = new JTextField();
        percentField.setPreferredSize(new Dimension(120, 28));
        add(percentField, c);

        // Row 3 - Buttons
        c.gridx = 0; c.gridy = 3; c.gridwidth = 2; c.anchor = GridBagConstraints.SOUTHEAST; c.fill = GridBagConstraints.NONE; c.weightx = 0;
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        addBtn = new JButton("Add Resource");
        cancelBtn = new JButton("Cancel");
        p.add(addBtn);
        p.add(cancelBtn);
        add(p, c);
    }
}
