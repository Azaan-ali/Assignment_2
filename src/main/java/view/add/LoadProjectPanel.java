package org.example.customComponents.add;

import org.example.customComponents.upload.ModernButton;

import javax.swing.*;
import java.awt.*;

public class LoadProjectPanel extends JPanel {
    public JComboBox<String> projectCombo;
    public ModernButton okBtn, cancelBtn;

    public LoadProjectPanel() {
        setLayout(new BorderLayout(8, 8));
        setPreferredSize(new Dimension(420, 130));

        // Center area!! label and combo in a horizontal flow
        JPanel center = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 16));
        JLabel lbl = new JLabel("Select project:");
        center.add(lbl);
        projectCombo = new JComboBox<>();
        projectCombo.setPreferredSize(new Dimension(260, 28));
        center.add(projectCombo);

        add(center, BorderLayout.CENTER);

        // Buttons at the bottom right
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        okBtn = new JButton("OK");
        cancelBtn = new JButton("Cancel");
        bottom.add(okBtn);
        bottom.add(cancelBtn);
        add(bottom, BorderLayout.SOUTH);
    }
}
