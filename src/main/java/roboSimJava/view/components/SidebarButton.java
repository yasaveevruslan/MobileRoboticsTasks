package roboSimJava.view.components;

import roboSimJava.util.IconLoader;
import roboSimJava.util.ThemeManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class SidebarButton extends JPanel {

    private JLabel iconLabel;
    private JLabel textLabel;
    private boolean isExpanded = true;
    private Runnable onClickAction;
    private Color hoverColor = new Color(60, 40, 80);
    private Color defaultColor = new Color(26, 16, 37);
    private Color selectedColor = new Color(108, 92, 231);
    private boolean isSelected = false;
    private String iconName;
    private String text;

    public SidebarButton(String iconName, String text, Runnable action) {
        this.iconName = iconName;
        this.text = text;
        this.onClickAction = action;
        initUI();
        setupListeners();
        setDoubleBuffered(true);
    }

    private void initUI() {
        setLayout(new BorderLayout(5, 0));
        setOpaque(true);
        setBackground(defaultColor);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        iconLabel = new JLabel();
        iconLabel.setHorizontalAlignment(SwingConstants.CENTER);
        iconLabel.setVerticalAlignment(SwingConstants.CENTER);
        ImageIcon icon = IconLoader.getSidebarIcon(iconName);
        if (icon != null) {
            iconLabel.setIcon(icon);
        } else {
            iconLabel.setText("?");
            iconLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
            iconLabel.setForeground(Color.WHITE);
        }
        iconLabel.setPreferredSize(new Dimension(30, 30));
        add(iconLabel, BorderLayout.WEST);

        textLabel = new JLabel(text);
        textLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        textLabel.setForeground(new Color(200, 180, 220));
        textLabel.setBorder(BorderFactory.createEmptyBorder(0, 5, 0, 0));
        add(textLabel, BorderLayout.CENTER);
    }

    private void setupListeners() {
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (!isSelected) {
                    setBackground(hoverColor);
                }
            }
            @Override
            public void mouseExited(MouseEvent e) {
                if (!isSelected) {
                    setBackground(defaultColor);
                }
            }
            @Override
            public void mouseClicked(MouseEvent e) {
                if (onClickAction != null) {
                    SwingUtilities.invokeLater(onClickAction);
                }
            }
        });
    }

    public void setSelected(boolean selected) {
        this.isSelected = selected;
        if (selected) {
            setBackground(selectedColor);
            textLabel.setForeground(Color.WHITE);
        } else {
            setBackground(defaultColor);
            textLabel.setForeground(new Color(200, 180, 220));
        }
        repaint();
    }

    public void setExpanded(boolean expanded) {
        this.isExpanded = expanded;
        textLabel.setVisible(expanded);
        revalidate();
        repaint();
    }

    public void updateText(String text) {
        this.text = text;
        textLabel.setText(text);
        revalidate();
        repaint();
    }

    /**
     * Обновляет цвета при смене темы
     */
    public void updateThemeColors() {
        defaultColor = ThemeManager.getSidebarBackground();
        selectedColor = new Color(108, 92, 231);

        if (isSelected) {
            setBackground(selectedColor);
            textLabel.setForeground(Color.WHITE);
        } else {
            setBackground(defaultColor);
            textLabel.setForeground(new Color(200, 180, 220));
        }
        repaint();
    }
}