package com.medicareplus.gui;

import javax.swing.*;

public class MainApplication {
    public static void main(String[] args) {
        // Set look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        SwingUtilities.invokeLater(() -> {
            MainMenuWindow mainMenu = new MainMenuWindow();
            mainMenu.setVisible(true);
        });
    }
}

