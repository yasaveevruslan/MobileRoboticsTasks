package roboSimJava.view.user;

import roboSimJava.model.User;
import roboSimJava.util.LanguageManager;
import roboSimJava.util.ThemeManager;
import roboSimJava.view.BaseFrame;
import roboSimJava.view.auth.LoginFrame;

import javax.swing.*;
import java.awt.*;

public class UserFrame extends BaseFrame {

    private JLabel welcomeLabel;
    private JLabel roleLabel;
    private JPanel infoPanel;

    public UserFrame(User user, LoginFrame loginFrame) {
        super(user, loginFrame);
        initUI();
    }

    private void initUI() {
        setTitle(LanguageManager.get("user.title"));
        setSize(900, 650);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

        JPanel header = createHeaderPanelWithControls();
        mainPanel.add(header, BorderLayout.NORTH);

        JPanel contentPanel = createContentPanel();
        mainPanel.add(contentPanel, BorderLayout.CENTER);

        add(mainPanel);
    }

    @Override
    public void updateLanguage() {
        super.updateLanguage();
        if (welcomeLabel != null) {
            welcomeLabel.setText(LanguageManager.get("user.welcome", currentUser.getFullName()));
        }
        if (roleLabel != null) {
            roleLabel.setText(LanguageManager.get("user.role",
                    currentUser.getRole().getDisplayName(),  // Локализованная роль
                    currentUser.getDepartment()));
        }
        if (infoPanel != null) {
            updateFeatureCards(infoPanel);
        }
    }

    private void updateFeatureCards(JPanel panel) {
        panel.removeAll();
        panel.setLayout(new GridLayout(2, 2, 20, 20));
        panel.add(createFeatureCard(
                LanguageManager.get("feature.mytasks"),
                LanguageManager.get("feature.mytasks.desc"),
                new Color(52, 152, 219)
        ));
        panel.add(createFeatureCard(
                LanguageManager.get("feature.execution"),
                LanguageManager.get("feature.execution.desc"),
                new Color(46, 204, 113)
        ));
        panel.add(createFeatureCard(
                LanguageManager.get("feature.deadlines"),
                LanguageManager.get("feature.deadlines.desc"),
                new Color(155, 89, 182)
        ));
        panel.add(createFeatureCard(
                LanguageManager.get("feature.personalstats"),
                LanguageManager.get("feature.personalstats.desc"),
                new Color(231, 76, 60)
        ));
        panel.revalidate();
        panel.repaint();
    }

    private JPanel createContentPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JPanel welcomePanel = new JPanel(new BorderLayout());
        welcomePanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        welcomeLabel = new JLabel(LanguageManager.get("user.welcome", currentUser.getFullName()));
        welcomeLabel.setFont(ThemeManager.getFont(Font.BOLD, 26));
        welcomePanel.add(welcomeLabel, BorderLayout.NORTH);

        roleLabel = new JLabel(LanguageManager.get("user.role",
                currentUser.getRole().getDisplayName(),
                currentUser.getDepartment()));
        roleLabel.setFont(ThemeManager.getFont(Font.PLAIN, 14));
        roleLabel.setForeground(Color.GRAY);
        welcomePanel.add(roleLabel, BorderLayout.CENTER);

        panel.add(welcomePanel, BorderLayout.NORTH);

        infoPanel = new JPanel(new GridLayout(2, 2, 20, 20));
        infoPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        infoPanel.add(createFeatureCard(
                LanguageManager.get("feature.mytasks"),
                LanguageManager.get("feature.mytasks.desc"),
                new Color(52, 152, 219)
        ));
        infoPanel.add(createFeatureCard(
                LanguageManager.get("feature.execution"),
                LanguageManager.get("feature.execution.desc"),
                new Color(46, 204, 113)
        ));
        infoPanel.add(createFeatureCard(
                LanguageManager.get("feature.deadlines"),
                LanguageManager.get("feature.deadlines.desc"),
                new Color(155, 89, 182)
        ));
        infoPanel.add(createFeatureCard(
                LanguageManager.get("feature.personalstats"),
                LanguageManager.get("feature.personalstats.desc"),
                new Color(231, 76, 60)
        ));

        panel.add(infoPanel, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createFeatureCard(String title, String description, Color color) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color, 2),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        card.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(ThemeManager.getFont(Font.BOLD, 18));
        titleLabel.setForeground(color);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(titleLabel);
        card.add(Box.createVerticalStrut(10));

        JLabel descLabel = new JLabel("<html><center>" + description.replace("\n", "<br>") + "</center></html>");
        descLabel.setFont(ThemeManager.getFont(Font.PLAIN, 13));
        descLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(descLabel);

        return card;
    }
}