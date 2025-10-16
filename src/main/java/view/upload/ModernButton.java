package org.example.customComponents.upload;

import javax.swing.*;

public class ModernButton extends JButton {
    public ModernButton(String text) {
        super(text);
        // Keep default look and behavior; no custom colors or painting.
        setFocusPainted(false);
    }
}
