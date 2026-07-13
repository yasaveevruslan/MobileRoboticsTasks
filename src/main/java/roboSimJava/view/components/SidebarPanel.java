package roboSimJava.view.components;

import roboSimJava.util.IconLoader;
import roboSimJava.util.ThemeManager;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class SidebarPanel extends JPanel {

    private List<ButtonData> buttonDataList = new ArrayList<>();
    private JPanel buttonPanel;
    private JPanel headerPanel;
    private JLabel titleLabel;
    private JButton toggleButton;
    private boolean isExpanded = false;
    private Runnable onToggle;
    private int selectedIndex = -1;
    private List<SidebarButton> buttons = new ArrayList<>();

    private static class ButtonData {
        String iconName;
        String text;
        Runnable action;
        ButtonData(String iconName, String text, Runnable action) {
            this.iconName = iconName;
            this.text = text;
            this.action = action;
        }
    }

    public SidebarPanel() {
        initUI();
        setDoubleBuffered(true);
        setPreferredSize(new Dimension(50, 0));
        setMaximumSize(new Dimension(50, Integer.MAX_VALUE));
    }

    private void initUI() {
        setLayout(new BorderLayout());
        setOpaque(true);
        setBackground(ThemeManager.getSidebarBackground());

        headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(true);
        headerPanel.setBackground(ThemeManager.getHeaderBackground());
        headerPanel.setPreferredSize(new Dimension(50, 50));
        headerPanel.setMinimumSize(new Dimension(50, 50));

        titleLabel = new JLabel("");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 5, 0, 0));
        headerPanel.add(titleLabel, BorderLayout.CENTER);

        toggleButton = new JButton();
        toggleButton.setIcon(IconLoader.getButtonIcon("arrow"));
        toggleButton.setForeground(Color.WHITE);
        toggleButton.setBackground(new Color(88, 72, 211));
        toggleButton.setBorderPainted(false);
        toggleButton.setFocusPainted(false);
        toggleButton.setPreferredSize(new Dimension(40, 40));
        toggleButton.addActionListener(e -> toggleSidebar());
        headerPanel.add(toggleButton, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        buttonPanel = new JPanel();
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.Y_AXIS));
        buttonPanel.setOpaque(true);
        buttonPanel.setBackground(ThemeManager.getSidebarBackground());
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        JScrollPane scrollPane = new JScrollPane(buttonPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(10);
        scrollPane.setOpaque(true);
        scrollPane.setBackground(ThemeManager.getSidebarBackground());
        scrollPane.getVerticalScrollBar().setPreferredSize(new Dimension(5, 0));
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        add(scrollPane, BorderLayout.CENTER);
    }

    public void addButton(String iconName, String text, Runnable action) {
        buttonDataList.add(new ButtonData(iconName, text, action));
        rebuildButtons();
    }

    public void addSeparator() {
        buttonDataList.add(null);
        rebuildButtons();
    }

    public void addSpacing(int height) {
        for (int i = 0; i < height / 5; i++) {
            buttonDataList.add(null);
        }
        rebuildButtons();
    }

    public void selectButton(int index) {
        if (selectedIndex >= 0 && selectedIndex < buttons.size()) {
            buttons.get(selectedIndex).setSelected(false);
        }
        if (index >= 0 && index < buttons.size()) {
            buttons.get(index).setSelected(true);
            selectedIndex = index;
        }
        repaint();
    }

    public void setOnToggle(Runnable onToggle) {
        this.onToggle = onToggle;
    }

    public void updateButtonTexts(java.util.Map<String, String> buttonTexts) {
        int textIndex = 0;
        for (ButtonData data : buttonDataList) {
            if (data != null) {
                String newText = buttonTexts.get(String.valueOf(textIndex));
                if (newText != null) {
                    data.text = newText;
                }
                textIndex++;
            }
        }
        rebuildButtons();
    }

    private void toggleSidebar() {
        isExpanded = !isExpanded;
        if (isExpanded) {
            setPreferredSize(new Dimension(200, 0));
            setMaximumSize(new Dimension(200, Integer.MAX_VALUE));
            titleLabel.setText(" TeamTracker");
        } else {
            setPreferredSize(new Dimension(50, 0));
            setMaximumSize(new Dimension(50, Integer.MAX_VALUE));
            titleLabel.setText("");
        }
        rebuildButtons();
        if (onToggle != null) {
            SwingUtilities.invokeLater(onToggle);
        }
        revalidate();
        repaint();
    }

    private void rebuildButtons() {
        buttonPanel.removeAll();
        buttons.clear();
        int buttonIndex = 0;
        for (ButtonData data : buttonDataList) {
            if (data == null) {
                JSeparator separator = new JSeparator();
                separator.setForeground(new Color(60, 40, 80));
                separator.setBackground(new Color(60, 40, 80));
                separator.setPreferredSize(new Dimension(isExpanded ? 200 : 50, 2));
                separator.setMaximumSize(new Dimension(isExpanded ? 200 : 50, 2));
                buttonPanel.add(separator);
                buttonPanel.add(Box.createVerticalStrut(5));
            } else {
                SidebarButton button = new SidebarButton(data.iconName, data.text, data.action);
                button.setExpanded(isExpanded);
                if (isExpanded) {
                    button.setPreferredSize(new Dimension(200, 40));
                    button.setMaximumSize(new Dimension(200, 40));
                    button.setMinimumSize(new Dimension(200, 40));
                } else {
                    button.setPreferredSize(new Dimension(50, 40));
                    button.setMaximumSize(new Dimension(50, 40));
                    button.setMinimumSize(new Dimension(50, 40));
                }
                if (buttonIndex == selectedIndex) {
                    button.setSelected(true);
                }
                buttonPanel.add(button);
                buttons.add(button);
                buttonIndex++;
            }
        }
        buttonPanel.revalidate();
        buttonPanel.repaint();
    }

    public List<SidebarButton> getButtons() {
        return buttons;
    }

    public boolean isExpanded() {
        return isExpanded;
    }

    /**
     * Обновляет цвета при смене темы
     */
    public void updateThemeColors() {
        Color bg = ThemeManager.getSidebarBackground();
        setBackground(bg);
        buttonPanel.setBackground(bg);
        headerPanel.setBackground(ThemeManager.getHeaderBackground());

        // Обновляем фон скролла
        for (Component comp : getComponents()) {
            if (comp instanceof JScrollPane) {
                JScrollPane scrollPane = (JScrollPane) comp;
                scrollPane.setBackground(bg);
                scrollPane.getViewport().setBackground(bg);
            }
        }

        // Обновляем все кнопки
        for (SidebarButton button : buttons) {
            button.updateThemeColors();
        }

        revalidate();
        repaint();
    }
}