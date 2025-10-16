package org.example.customComponents.upload;
import javax.swing.*;
import java.awt.*;

public class TopPanel extends JPanel {

    public TopPanel(String titleText) {
        // Removed custom background color and padding to use default look
        JLabel title = new JLabel(titleText);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        add(title);
        setLayout(new FlowLayout(FlowLayout.LEFT, 10, 0));
    }
}
