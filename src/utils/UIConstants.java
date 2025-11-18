package utils;

import java.awt.*;

public class UIConstants {
    // Color scheme
    public static final Color PRIMARY_COLOR = new Color(25, 118, 210);    // Material Blue
    public static final Color SECONDARY_COLOR = new Color(66, 66, 66);    // Dark Gray
    public static final Color BACKGROUND_COLOR = new Color(245, 245, 245); // Light Gray
    public static final Color SUCCESS_COLOR = new Color(76, 175, 80);     // Material Green
    public static final Color ERROR_COLOR = new Color(244, 67, 54);       // Material Red
    public static final Color TEXT_COLOR = new Color(33, 33, 33);         // Almost Black
    public static final Color BUTTON_HOVER_COLOR = new Color(30, 136, 229); // Lighter Blue
    
    // Font settings
    public static final Font TITLE_FONT = new Font("SansSerif", Font.BOLD, 24);
    public static final Font HEADING_FONT = new Font("SansSerif", Font.BOLD, 18);
    public static final Font NORMAL_FONT = new Font("SansSerif", Font.PLAIN, 14);
    public static final Font SMALL_FONT = new Font("SansSerif", Font.PLAIN, 12);
    
    // Custom button styling
    public static class CustomButton extends Button {
        public CustomButton(String label) {
            super(label);
            setFont(NORMAL_FONT);
            setForeground(Color.WHITE);
            setBackground(PRIMARY_COLOR);
            
            // Add hover effect
            addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseEntered(java.awt.event.MouseEvent evt) {
                    setBackground(BUTTON_HOVER_COLOR);
                }

                public void mouseExited(java.awt.event.MouseEvent evt) {
                    setBackground(PRIMARY_COLOR);
                }
            });
        }
    }
    
    // Custom text field styling
    public static class CustomTextField extends TextField {
        public CustomTextField(int columns) {
            super(columns);
            setFont(NORMAL_FONT);
            setBackground(Color.WHITE);
            setForeground(TEXT_COLOR);
        }
    }
    
    // Custom choice styling
    public static class CustomChoice extends Choice {
        public CustomChoice() {
            setFont(NORMAL_FONT);
            setBackground(Color.WHITE);
            setForeground(TEXT_COLOR);
        }
    }
}