package roboSimJava.view;

import roboSimJava.model.User;
import roboSimJava.util.LanguageManager;
import roboSimJava.util.ThemeManager;
import roboSimJava.view.auth.LoginFrame;
import roboSimJava.view.profile.ProfileDialog;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;


public abstract class BaseFrame extends JFrame {

    protected final User currentUser;
    protected final LoginFrame loginFrame;
    protected JButton logoutButton;
    protected JButton themeToggleButton;
    protected JButton languageToggleButton;
    protected JButton profileButton;
    protected JPanel headerPanel;
    protected JPanel contentPanel;
    protected JLabel userRoleLabel;
    protected JLabel userNameLabel;
    protected JLabel userAvatar;

    public BaseFrame(User user, LoginFrame loginFrame) {
        this.currentUser = user;
        this.loginFrame = loginFrame;
        initBaseUI();
    }

    private void initBaseUI() {
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                handleWindowClosing();
            }
        });
    }

    protected JPanel createHeaderPanelWithControls() {
        headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        headerPanel.setBackground(new Color(52, 152, 219));

        JPanel userInfoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        userInfoPanel.setOpaque(false);

        userAvatar = new JLabel(getUserAvatar());
        userAvatar.setFont(new Font("Segoe UI", Font.BOLD, 18));
        userAvatar.setForeground(Color.WHITE);
        userInfoPanel.add(userAvatar);

        userNameLabel = new JLabel(currentUser.getFullName());
        userNameLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        userNameLabel.setForeground(Color.WHITE);
        userInfoPanel.add(userNameLabel);

        userRoleLabel = new JLabel("(" + currentUser.getRole().getDisplayName() + ")");
        userRoleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        userRoleLabel.setForeground(new Color(230, 240, 255));
        userInfoPanel.add(userRoleLabel);

        headerPanel.add(userInfoPanel, BorderLayout.WEST);

        headerPanel.add(Box.createHorizontalGlue(), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 5));
        buttonPanel.setOpaque(false);

        profileButton = new JButton(LanguageManager.get("profile.button"));
        profileButton.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        profileButton.setPreferredSize(new Dimension(100, 32));
        profileButton.setMinimumSize(new Dimension(100, 30));
        profileButton.setFocusPainted(false);
        profileButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        profileButton.addActionListener(e -> openProfileDialog());
        buttonPanel.add(profileButton);

        languageToggleButton = new JButton(getLanguageButtonText());
        languageToggleButton.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        languageToggleButton.setPreferredSize(new Dimension(100, 32));
        languageToggleButton.setMinimumSize(new Dimension(80, 30));
        languageToggleButton.setFocusPainted(false);
        languageToggleButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        languageToggleButton.addActionListener(e -> toggleLanguage());
        buttonPanel.add(languageToggleButton);

        themeToggleButton = new JButton(getThemeButtonText());
        themeToggleButton.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        themeToggleButton.setPreferredSize(new Dimension(100, 32));
        themeToggleButton.setMinimumSize(new Dimension(80, 30));
        themeToggleButton.setFocusPainted(false);
        themeToggleButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        themeToggleButton.addActionListener(e -> toggleTheme());
        buttonPanel.add(themeToggleButton);

        logoutButton = new JButton(LanguageManager.get("user.logout"));
        logoutButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        logoutButton.setPreferredSize(new Dimension(100, 32));
        logoutButton.setMinimumSize(new Dimension(80, 30));
        logoutButton.setFocusPainted(false);
        logoutButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logoutButton.addActionListener(e -> handleLogout());
        buttonPanel.add(logoutButton);

        headerPanel.add(buttonPanel, BorderLayout.EAST);

        return headerPanel;
    }

    private String getUserAvatar() {
        String fullName = currentUser.getFullName();
        if (fullName != null && !fullName.isEmpty()) {
            return String.valueOf(fullName.charAt(0)).toUpperCase();
        }
        return "U";
    }

    private void openProfileDialog() {
        ProfileDialog dialog = new ProfileDialog(this, currentUser);
        dialog.setVisible(true);

        if (dialog.isProfileUpdated()) {
            updateUserInfo();
        }
    }

    protected void updateUserInfo() {
        if (userAvatar != null) {
            userAvatar.setText(getUserAvatar());
        }
        if (userNameLabel != null) {
            userNameLabel.setText(currentUser.getFullName());
        }
        if (userRoleLabel != null) {
            userRoleLabel.setText("(" + currentUser.getRole().getDisplayName() + ")");
        }
        headerPanel.revalidate();
        headerPanel.repaint();
    }

    public void updateLanguage() {
        setTitle(LanguageManager.get("user.title"));

        if (userRoleLabel != null) {
            userRoleLabel.setText("(" + currentUser.getRole().getDisplayName() + ")");
        }

        updateButtonTexts();

        this.revalidate();
        this.repaint();
    }

    private String getThemeButtonText() {
        if (ThemeManager.getCurrentTheme() == ThemeManager.Theme.DARK) {
            return LanguageManager.get("theme.light");
        } else {
            return LanguageManager.get("theme.dark");
        }
    }

    private String getLanguageButtonText() {
        LanguageManager.Language lang = LanguageManager.getCurrent();
        switch (lang) {
            case RUSSIAN:
                return "Русский";
            case GERMAN:
                return "Deutsch";
            default:
                return "English";
        }
    }

    protected void updateButtonTexts() {
        if (themeToggleButton != null) {
            themeToggleButton.setText(getThemeButtonText());
        }
        if (languageToggleButton != null) {
            languageToggleButton.setText(getLanguageButtonText());
        }
        if (logoutButton != null) {
            logoutButton.setText(LanguageManager.get("user.logout"));
        }
        if (profileButton != null) {
            profileButton.setText(LanguageManager.get("profile.button"));
        }
    }

    protected void toggleLanguage() {
        LanguageManager.toggle();
        updateLanguage();
        updateAllWindows();
    }

    protected void toggleTheme() {
        ThemeManager.toggleTheme();
        updateButtonTexts();
        updateAllWindows();
    }

    private void updateAllWindows() {
        SwingUtilities.invokeLater(() -> {
            for (Window window : Window.getWindows()) {
                if (window.isVisible()) {
                    SwingUtilities.updateComponentTreeUI(window);
                    window.revalidate();
                    window.repaint();
                }
            }
        });
    }

    protected void handleLogout() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                LanguageManager.get("user.logout.confirm"),
                LanguageManager.get("user.logout"),
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            this.dispose();

            if (loginFrame != null) {
                loginFrame.setVisible(true);
                loginFrame.clearFields();
                loginFrame.setDefaultCredentials();
                loginFrame.setLocationRelativeTo(null);
                loginFrame.toFront();
                loginFrame.updateLanguage();
                SwingUtilities.updateComponentTreeUI(loginFrame);
                loginFrame.repaint();
            } else {
                new LoginFrame().setVisible(true);
            }

            System.out.println(LanguageManager.get("user.logout.success", currentUser.getUsername()));
        }
    }

    protected void handleWindowClosing() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                LanguageManager.get("app.close.confirm"),
                LanguageManager.get("app.title"),
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        if (confirm == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }
}