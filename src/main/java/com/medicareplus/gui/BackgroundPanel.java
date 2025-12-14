package com.medicareplus.gui;

import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;
import javax.swing.JPanel;

/**
 * Custom JPanel that displays a background image
 */
public class BackgroundPanel extends JPanel {
    private Image backgroundImage;
    private boolean scaleToFit;
    
    public BackgroundPanel(String imagePath) {
        this(imagePath, true);
    }
    
    public BackgroundPanel(String[] imagePaths) {
        this(imagePaths, true);
    }
    
    public BackgroundPanel(String imagePath, boolean scaleToFit) {
        this.scaleToFit = scaleToFit;
        loadBackgroundImage(imagePath);
        setOpaque(false);
    }
    
    public BackgroundPanel(String[] imagePaths, boolean scaleToFit) {
        this.scaleToFit = scaleToFit;
        loadBackgroundImageFromMultiplePaths(imagePaths);
        setOpaque(false);
    }
    
    private void loadBackgroundImageFromMultiplePaths(String[] imagePaths) {
        for (String imagePath : imagePaths) {
            if (loadBackgroundImage(imagePath)) {
                System.out.println("Successfully loaded background image from: " + imagePath);
                return; // Successfully loaded, exit
            }
        }
        System.out.println("Warning: Could not find background image in any of the specified paths.");
        System.out.println("Using default gradient background instead.");
    }
    
    private boolean loadBackgroundImage(String imagePath) {
        try {
            // Try to load from file system first
            File imageFile = new File(imagePath);
            if (imageFile.exists() && imageFile.isFile()) {
                backgroundImage = ImageIO.read(imageFile);
                System.out.println("Background image loaded from: " + imageFile.getAbsolutePath());
                return true;
            }
            
            // Try to load from resources folder
            imageFile = new File("resources/" + imagePath);
            if (imageFile.exists() && imageFile.isFile()) {
                backgroundImage = ImageIO.read(imageFile);
                System.out.println("Background image loaded from resources: " + imageFile.getAbsolutePath());
                return true;
            }
            
            // Try to load from images folder
            imageFile = new File("images/" + imagePath);
            if (imageFile.exists() && imageFile.isFile()) {
                backgroundImage = ImageIO.read(imageFile);
                System.out.println("Background image loaded from images folder: " + imageFile.getAbsolutePath());
                return true;
            }
            
            // Try to load from classpath
            try {
                java.io.InputStream is = getClass().getResourceAsStream("/" + imagePath);
                if (is != null) {
                    backgroundImage = ImageIO.read(is);
                    System.out.println("Background image loaded from classpath: " + imagePath);
                    return true;
                }
            } catch (Exception e) {
                // Ignore classpath loading errors
            }
            
            return false;
        } catch (IOException e) {
            System.err.println("Error loading background image from " + imagePath + ": " + e.getMessage());
            return false;
        }
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        
        if (backgroundImage != null) {
            Graphics2D g2d = (Graphics2D) g.create();
            
            // Set rendering hints for better quality
            g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            if (scaleToFit) {
                // Scale image to fit the panel
                g2d.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
            } else {
                // Draw image at original size, centered
                int x = (getWidth() - backgroundImage.getWidth(this)) / 2;
                int y = (getHeight() - backgroundImage.getHeight(this)) / 2;
                g2d.drawImage(backgroundImage, x, y, this);
            }
            
            // Add a semi-transparent overlay for better text readability
            g2d.setColor(new Color(255, 255, 255, 180)); // White with transparency
            g2d.fillRect(0, 0, getWidth(), getHeight());
            
            g2d.dispose();
        } else {
            // Draw gradient background if image not found
            Graphics2D g2d = (Graphics2D) g;
            GradientPaint gradient = new GradientPaint(
                0, 0, new Color(230, 240, 255),
                getWidth(), getHeight(), new Color(200, 220, 255)
            );
            g2d.setPaint(gradient);
            g2d.fillRect(0, 0, getWidth(), getHeight());
        }
    }
}

