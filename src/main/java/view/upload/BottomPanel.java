package org.example.customComponents.upload;
import javax.swing.*;
import java.awt.*;

public class BottomPanel extends JPanel {
    public BottomPanel(String text) {
        JLabel footer = new JLabel("Upload "+ text +" File (.txt)");
        footer.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        add(footer);
    }
}
