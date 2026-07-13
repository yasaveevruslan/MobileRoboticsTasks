package roboSimJava.view.user;

import roboSimJava.model.User;
import roboSimJava.util.IconLoader;
import roboSimJava.util.LanguageManager;
import roboSimJava.util.ThemeManager;
import roboSimJava.view.BaseFrame;
import roboSimJava.view.auth.LoginFrame;
import roboSimJava.view.components.SidebarPanel;
import roboSimJava.view.profile.ProfileDialog;

import javax.swing.*;
import java.awt.*;

public class UserFrame extends BaseFrame {

    private JPanel dashboardPanel;
    private JPanel myTasksPanel;
    private JPanel executionPanel;
    private JPanel deadlinesPanel;
    private JPanel statisticsPanel;
    private JPanel settingsPanel;

    public UserFrame(User user, LoginFrame loginFrame) {
        super(user, loginFrame);
        initMainUI();
        setupContent();
        SwingUtilities.invokeLater(() -> {
            sidebarPanel.selectButton(0);
            showContentPanel("dashboard");
        });
    }

    @Override
    protected SidebarPanel createSidebarPanel() {
        SidebarPanel panel = new SidebarPanel();

        panel.addButton("dashboard", LanguageManager.get("feature.dashboard"), () -> {
            switchToPanel("dashboard", 0);
        });
        panel.addSeparator();
        panel.addButton("mytasks", LanguageManager.get("feature.mytasks"), () -> {
            switchToPanel("mytasks", 1);
        });
        panel.addButton("execution", LanguageManager.get("feature.execution"), () -> {
            switchToPanel("execution", 2);
        });
        panel.addButton("deadlines", LanguageManager.get("feature.deadlines"), () -> {
            switchToPanel("deadlines", 3);
        });
        panel.addSeparator();
        panel.addButton("statistics", LanguageManager.get("feature.personalstats"), () -> {
            switchToPanel("statistics", 4);
        });
        panel.addSeparator();
        panel.addButton("settings", LanguageManager.get("feature.settings"), () -> {
            switchToPanel("settings", 5);
        });

        return panel;
    }

    private void setupContent() {
        dashboardPanel = createDashboardPanel();
        myTasksPanel = createMyTasksPanel();
        executionPanel = createExecutionPanel();
        deadlinesPanel = createDeadlinesPanel();
        statisticsPanel = createStatisticsPanel();
        settingsPanel = createSettingsPanel();

        addContentPanel("dashboard", dashboardPanel);
        addContentPanel("mytasks", myTasksPanel);
        addContentPanel("execution", executionPanel);
        addContentPanel("deadlines", deadlinesPanel);
        addContentPanel("statistics", statisticsPanel);
        addContentPanel("settings", settingsPanel);
    }

    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        panel.setBackground(ThemeManager.getContentBackground());

        JLabel title = new JLabel(LanguageManager.get("feature.dashboard"));
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(ThemeManager.getCurrentTheme() == ThemeManager.Theme.DARK ? Color.WHITE : Color.BLACK);
        panel.add(title, BorderLayout.NORTH);

        JPanel statsPanel = new JPanel(new GridLayout(2, 3, 20, 20));
        statsPanel.setOpaque(false);
        statsPanel.setBorder(BorderFactory.createEmptyBorder(30, 0, 0, 0));

        statsPanel.add(createStatCard("mytasks", "Всего задач", "12", new Color(52, 152, 219)));
        statsPanel.add(createStatCard("execution", "Выполнено", "7", new Color(46, 204, 113)));
        statsPanel.add(createStatCard("deadlines", "В работе", "3", new Color(241, 196, 15)));
        statsPanel.add(createStatCard("logout", "Просрочено", "2", new Color(231, 76, 60)));
        statsPanel.add(createStatCard("statistics", "Прогресс", "58%", new Color(155, 89, 182)));
        statsPanel.add(createStatCard("settings", "Рейтинг", "4", new Color(52, 152, 219)));

        panel.add(statsPanel, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createStatCard(String iconName, String title, String value, Color color) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color, 2),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        card.setBackground(ThemeManager.getCurrentTheme() == ThemeManager.Theme.DARK ?
                new Color(60, 60, 70) : new Color(240, 240, 245));

        JLabel iconLabel = new JLabel();
        ImageIcon icon = IconLoader.getCardIcon(iconName);
        if (icon != null) {
            iconLabel.setIcon(icon);
        } else {
            iconLabel.setText("•");
            iconLabel.setFont(new Font("Segoe UI", Font.BOLD, 30));
        }
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(iconLabel);
        card.add(Box.createVerticalStrut(10));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        titleLabel.setForeground(Color.GRAY);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(titleLabel);
        card.add(Box.createVerticalStrut(5));

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        valueLabel.setForeground(color);
        valueLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(valueLabel);

        return card;
    }

    private JPanel createMyTasksPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        panel.setBackground(ThemeManager.getContentBackground());

        JLabel title = new JLabel(LanguageManager.get("feature.mytasks"));
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(ThemeManager.getCurrentTheme() == ThemeManager.Theme.DARK ? Color.WHITE : Color.BLACK);
        panel.add(title, BorderLayout.NORTH);

        JTextArea info = new JTextArea(
                "Список задач, назначенных мне\n\n" +
                        "• Активные задачи\n" +
                        "• Задачи на проверке\n" +
                        "• Завершенные задачи\n" +
                        "• Просроченные задачи\n" +
                        "• Фильтрация по статусу"
        );
        info.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        info.setForeground(ThemeManager.getCurrentTheme() == ThemeManager.Theme.DARK ? Color.WHITE : Color.BLACK);
        info.setBackground(ThemeManager.getContentBackground());
        info.setEditable(false);
        info.setBorder(BorderFactory.createEmptyBorder(30, 0, 0, 0));
        panel.add(info, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createExecutionPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        panel.setBackground(ThemeManager.getContentBackground());

        JLabel title = new JLabel(LanguageManager.get("feature.execution"));
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(ThemeManager.getCurrentTheme() == ThemeManager.Theme.DARK ? Color.WHITE : Color.BLACK);
        panel.add(title, BorderLayout.NORTH);

        JTextArea info = new JTextArea(
                "Выполнение задач\n\n" +
                        "• Отметка выполнения\n" +
                        "• Чек-листы\n" +
                        "• Загрузка файлов\n" +
                        "• Комментарии\n" +
                        "• Отправка на проверку"
        );
        info.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        info.setForeground(ThemeManager.getCurrentTheme() == ThemeManager.Theme.DARK ? Color.WHITE : Color.BLACK);
        info.setBackground(ThemeManager.getContentBackground());
        info.setEditable(false);
        info.setBorder(BorderFactory.createEmptyBorder(30, 0, 0, 0));
        panel.add(info, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createDeadlinesPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        panel.setBackground(ThemeManager.getContentBackground());

        JLabel title = new JLabel(LanguageManager.get("feature.deadlines"));
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(ThemeManager.getCurrentTheme() == ThemeManager.Theme.DARK ? Color.WHITE : Color.BLACK);
        panel.add(title, BorderLayout.NORTH);

        JTextArea info = new JTextArea(
                "Управление дедлайнами\n\n" +
                        "• Просмотр дедлайнов\n" +
                        "• Уведомления о приближении\n" +
                        "• Отслеживание просрочек\n" +
                        "• Календарь задач\n" +
                        "• Приоритеты"
        );
        info.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        info.setForeground(ThemeManager.getCurrentTheme() == ThemeManager.Theme.DARK ? Color.WHITE : Color.BLACK);
        info.setBackground(ThemeManager.getContentBackground());
        info.setEditable(false);
        info.setBorder(BorderFactory.createEmptyBorder(30, 0, 0, 0));
        panel.add(info, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createStatisticsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        panel.setBackground(ThemeManager.getContentBackground());

        JLabel title = new JLabel(LanguageManager.get("feature.personalstats"));
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(ThemeManager.getCurrentTheme() == ThemeManager.Theme.DARK ? Color.WHITE : Color.BLACK);
        panel.add(title, BorderLayout.NORTH);

        JTextArea info = new JTextArea(
                "Личная статистика\n\n" +
                        "• Выполненные задачи\n" +
                        "• Среднее время выполнения\n" +
                        "• Прогресс по проектам\n" +
                        "• Диаграммы успехов\n" +
                        "• Рейтинг в команде"
        );
        info.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        info.setForeground(ThemeManager.getCurrentTheme() == ThemeManager.Theme.DARK ? Color.WHITE : Color.BLACK);
        info.setBackground(ThemeManager.getContentBackground());
        info.setEditable(false);
        info.setBorder(BorderFactory.createEmptyBorder(30, 0, 0, 0));
        panel.add(info, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createSettingsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        panel.setBackground(ThemeManager.getContentBackground());

        JLabel title = new JLabel(LanguageManager.get("feature.settings"));
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(ThemeManager.getCurrentTheme() == ThemeManager.Theme.DARK ? Color.WHITE : Color.BLACK);
        panel.add(title, BorderLayout.NORTH);

        JPanel settingsContent = createSettingsContent();
        panel.add(settingsContent, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createSettingsContent() {
        JPanel settingsContent = new JPanel(new GridBagLayout());
        settingsContent.setOpaque(false);
        settingsContent.setBorder(BorderFactory.createEmptyBorder(30, 0, 0, 0));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        Color labelColor = ThemeManager.getCurrentTheme() == ThemeManager.Theme.DARK ? Color.WHITE : Color.BLACK;

        // Профиль
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 1;
        JLabel profileLabel = new JLabel(LanguageManager.get("profile.title"));
        profileLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        profileLabel.setForeground(labelColor);
        settingsContent.add(profileLabel, gbc);

        gbc.gridx = 1;
        JButton profileButton = new JButton(LanguageManager.get("profile.button"));
        profileButton.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        profileButton.setPreferredSize(new Dimension(150, 35));
        ImageIcon profileIcon = IconLoader.getButtonIcon("profile");
        if (profileIcon != null) {
            profileButton.setIcon(profileIcon);
        }
        profileButton.addActionListener(e -> {
            ProfileDialog dialog = new ProfileDialog(this, currentUser);
            dialog.setVisible(true);
            if (dialog.isProfileUpdated()) {
                refreshUserInfo();
            }
        });
        settingsContent.add(profileButton, gbc);

        // Язык
        gbc.gridx = 0;
        gbc.gridy = 1;
        JLabel languageLabel = new JLabel(LanguageManager.get("theme.language"));
        languageLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        languageLabel.setForeground(labelColor);
        settingsContent.add(languageLabel, gbc);

        gbc.gridx = 1;
        JPanel languagePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        languagePanel.setOpaque(false);

        JLabel langIconLabel = new JLabel();
        ImageIcon langIcon = IconLoader.getButtonIcon("language");
        if (langIcon != null) {
            langIconLabel.setIcon(langIcon);
        }
        languagePanel.add(langIconLabel);

        String[] languages = {"Русский", "English", "Deutsch"};
        JComboBox<String> languageCombo = new JComboBox<>(languages);
        languageCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        languageCombo.setPreferredSize(new Dimension(150, 35));

        String currentLang = LanguageManager.getCurrent().getDisplayName();
        for (int i = 0; i < languages.length; i++) {
            if (languages[i].equals(currentLang)) {
                languageCombo.setSelectedIndex(i);
                break;
            }
        }

        languageCombo.addActionListener(e -> {
            String selected = (String) languageCombo.getSelectedItem();
            LanguageManager.Language lang;
            if (selected.equals("Русский")) {
                lang = LanguageManager.Language.RUSSIAN;
            } else if (selected.equals("English")) {
                lang = LanguageManager.Language.ENGLISH;
            } else {
                lang = LanguageManager.Language.GERMAN;
            }
            LanguageManager.getInstance().loadLanguage(lang);
            updateLanguageOnly();
        });
        languagePanel.add(languageCombo);
        settingsContent.add(languagePanel, gbc);

        // Тема
        gbc.gridx = 0;
        gbc.gridy = 2;
        JLabel themeLabel = new JLabel(LanguageManager.get("theme.toggle"));
        themeLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        themeLabel.setForeground(labelColor);
        settingsContent.add(themeLabel, gbc);

        gbc.gridx = 1;
        JPanel themePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        themePanel.setOpaque(false);

        JLabel themeIconLabel = new JLabel();
        ImageIcon themeIcon = IconLoader.getButtonIcon("theme");
        if (themeIcon != null) {
            themeIconLabel.setIcon(themeIcon);
        }
        themePanel.add(themeIconLabel);

        String[] themes = {LanguageManager.get("theme.dark"), LanguageManager.get("theme.light")};
        JComboBox<String> themeCombo = new JComboBox<>(themes);
        themeCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        themeCombo.setPreferredSize(new Dimension(150, 35));

        String currentTheme = ThemeManager.getCurrentTheme().getDisplayName();
        for (int i = 0; i < themes.length; i++) {
            if (themes[i].equals(currentTheme)) {
                themeCombo.setSelectedIndex(i);
                break;
            }
        }

        themeCombo.addActionListener(e -> {
            String selected = (String) themeCombo.getSelectedItem();
            if (selected.equals(LanguageManager.get("theme.dark"))) {
                ThemeManager.loadTheme(ThemeManager.Theme.DARK);
            } else {
                ThemeManager.loadTheme(ThemeManager.Theme.LIGHT);
            }
            updateThemeOnly();
        });
        themePanel.add(themeCombo);
        settingsContent.add(themePanel, gbc);

        return settingsContent;
    }

    private void updateLanguageOnly() {
        setTitle(LanguageManager.get("user.title"));
        updateUserRoleLabel();
        updateSidebarTexts();
        updateHeaderControls();
        updateCurrentPanelLanguage();
        this.revalidate();
        this.repaint();
    }

    private void updateThemeOnly() {
        ThemeManager.updateAllWindows();
        updateCurrentPanelTheme();
    }

    private void updateCurrentPanelLanguage() {
        switch (currentPanelName) {
            case "dashboard": updateDashboardPanel(); break;
            case "mytasks": updateMyTasksPanel(); break;
            case "execution": updateExecutionPanel(); break;
            case "deadlines": updateDeadlinesPanel(); break;
            case "statistics": updateStatisticsPanel(); break;
            case "settings": updateSettingsPanel(); break;
        }
    }

    private void updateCurrentPanelTheme() {
        switch (currentPanelName) {
            case "dashboard":
                dashboardPanel = createDashboardPanel();
                contentPanel.remove(dashboardPanel);
                contentPanel.add(dashboardPanel, "dashboard");
                break;
            case "mytasks":
                myTasksPanel = createMyTasksPanel();
                contentPanel.remove(myTasksPanel);
                contentPanel.add(myTasksPanel, "mytasks");
                break;
            case "execution":
                executionPanel = createExecutionPanel();
                contentPanel.remove(executionPanel);
                contentPanel.add(executionPanel, "execution");
                break;
            case "deadlines":
                deadlinesPanel = createDeadlinesPanel();
                contentPanel.remove(deadlinesPanel);
                contentPanel.add(deadlinesPanel, "deadlines");
                break;
            case "statistics":
                statisticsPanel = createStatisticsPanel();
                contentPanel.remove(statisticsPanel);
                contentPanel.add(statisticsPanel, "statistics");
                break;
            case "settings":
                settingsPanel = createSettingsPanel();
                contentPanel.remove(settingsPanel);
                contentPanel.add(settingsPanel, "settings");
                break;
        }
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void updateDashboardPanel() {
        if (dashboardPanel != null) {
            for (Component comp : dashboardPanel.getComponents()) {
                if (comp instanceof JLabel) {
                    JLabel label = (JLabel) comp;
                    if (label.getText() != null && label.getFont().getSize() == 24) {
                        label.setText(LanguageManager.get("feature.dashboard"));
                        break;
                    }
                }
            }
        }
    }

    private void updateMyTasksPanel() {
        if (myTasksPanel != null) {
            for (Component comp : myTasksPanel.getComponents()) {
                if (comp instanceof JLabel) {
                    JLabel label = (JLabel) comp;
                    if (label.getText() != null && label.getFont().getSize() == 24) {
                        label.setText(LanguageManager.get("feature.mytasks"));
                        break;
                    }
                }
            }
        }
    }

    private void updateExecutionPanel() {
        if (executionPanel != null) {
            for (Component comp : executionPanel.getComponents()) {
                if (comp instanceof JLabel) {
                    JLabel label = (JLabel) comp;
                    if (label.getText() != null && label.getFont().getSize() == 24) {
                        label.setText(LanguageManager.get("feature.execution"));
                        break;
                    }
                }
            }
        }
    }

    private void updateDeadlinesPanel() {
        if (deadlinesPanel != null) {
            for (Component comp : deadlinesPanel.getComponents()) {
                if (comp instanceof JLabel) {
                    JLabel label = (JLabel) comp;
                    if (label.getText() != null && label.getFont().getSize() == 24) {
                        label.setText(LanguageManager.get("feature.deadlines"));
                        break;
                    }
                }
            }
        }
    }

    private void updateStatisticsPanel() {
        if (statisticsPanel != null) {
            for (Component comp : statisticsPanel.getComponents()) {
                if (comp instanceof JLabel) {
                    JLabel label = (JLabel) comp;
                    if (label.getText() != null && label.getFont().getSize() == 24) {
                        label.setText(LanguageManager.get("feature.personalstats"));
                        break;
                    }
                }
            }
        }
    }

    private void updateSettingsPanel() {
        if (settingsPanel != null) {
            settingsPanel.removeAll();
            JLabel title = new JLabel(LanguageManager.get("feature.settings"));
            title.setFont(new Font("Segoe UI", Font.BOLD, 24));
            title.setForeground(ThemeManager.getCurrentTheme() == ThemeManager.Theme.DARK ? Color.WHITE : Color.BLACK);
            settingsPanel.add(title, BorderLayout.NORTH);

            JPanel content = createSettingsContent();
            settingsPanel.add(content, BorderLayout.CENTER);

            settingsPanel.revalidate();
            settingsPanel.repaint();
        }
    }

    @Override
    protected void updateSidebarTexts() {
        java.util.Map<String, String> buttonTexts = new java.util.LinkedHashMap<>();
        buttonTexts.put("0", LanguageManager.get("feature.dashboard"));
        buttonTexts.put("1", LanguageManager.get("feature.mytasks"));
        buttonTexts.put("2", LanguageManager.get("feature.execution"));
        buttonTexts.put("3", LanguageManager.get("feature.deadlines"));
        buttonTexts.put("4", LanguageManager.get("feature.personalstats"));
        buttonTexts.put("5", LanguageManager.get("feature.settings"));
        sidebarPanel.updateButtonTexts(buttonTexts);
    }
}