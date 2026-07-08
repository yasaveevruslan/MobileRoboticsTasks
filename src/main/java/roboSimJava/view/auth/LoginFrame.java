package roboSimJava.view.auth;

import roboSimJava.model.User;
import roboSimJava.model.enums.Role;
import roboSimJava.service.AuthService;
import roboSimJava.service.AuthenticationException;
import roboSimJava.util.IconLoader;
import roboSimJava.util.LanguageManager;
import roboSimJava.util.ThemeManager;
import roboSimJava.view.admin.AdminFrame;
import roboSimJava.view.superadmin.SuperAdminFrame;
import roboSimJava.view.user.UserFrame;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class LoginFrame extends JFrame {
    private static final Logger logger = LoggerFactory.getLogger(LoginFrame.class);

    private final AuthService authService;

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton clearButton;
    private JButton exitButton;
    private JButton themeToggleButton;
    private JButton languageToggleButton;
    private JCheckBox showPasswordCheckBox;
    private JLabel statusLabel;
    private JLabel logoLabel;
    private JLabel subtitleLabel;
    private JLabel usernameLabel;
    private JLabel passwordLabel;
    private JLabel infoTitle;
    private JPanel mainPanel;

    public LoginFrame() {
        this.authService = new AuthService();
        initUI();
        setupListeners();
        setDefaultCredentials();
        updateLanguage();
    }

    private void initUI() {
        setTitle(LanguageManager.get("app.title") + " - " + LanguageManager.get("login.title"));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(550, 620);
        setLocationRelativeTo(null);
        setResizable(false);
        setMinimumSize(new Dimension(500, 580));

        mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(35, 35, 30, 35));

        JPanel headerPanel = createHeaderPanel();
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        JPanel formPanel = createFormPanel();
        mainPanel.add(formPanel, BorderLayout.CENTER);

        add(mainPanel);

        ThemeManager.loadTheme(ThemeManager.Theme.DARK);
        updateButtons();

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                usernameField.requestFocusInWindow();
            }
        });

        getRootPane().setDefaultButton(loginButton);
    }

    private JPanel createHeaderPanel() {
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
        header.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Логотип с иконкой
        JPanel logoPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        logoPanel.setOpaque(false);

        JLabel logoIcon = new JLabel();
        ImageIcon appIcon = IconLoader.loadIcon("app_icon", 48, 48);
        if (appIcon != null) {
            logoIcon.setIcon(appIcon);
        } else {
            // Если иконки нет, показываем текст
            logoIcon.setText("📋");
            logoIcon.setFont(new Font("Segoe UI", Font.PLAIN, 48));
        }
        logoPanel.add(logoIcon);

        logoLabel = new JLabel(LanguageManager.get("app.title"));
        logoLabel.setFont(new Font("Segoe UI", Font.BOLD, 34));
        logoLabel.setForeground(new Color(52, 152, 219));
        logoPanel.add(logoLabel);

        header.add(logoPanel);
        header.add(Box.createVerticalStrut(5));

        subtitleLabel = new JLabel(LanguageManager.get("app.subtitle"));
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        subtitleLabel.setForeground(Color.GRAY);
        header.add(subtitleLabel);
        header.add(Box.createVerticalStrut(15));

        JSeparator separator = new JSeparator();
        separator.setAlignmentX(Component.CENTER_ALIGNMENT);
        separator.setMaximumSize(new Dimension(380, 2));
        header.add(separator);

        return header;
    }

    private JPanel createFormPanel() {
        JPanel form = new JPanel();
        form.setLayout(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(10, 5, 5, 5));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        // Username
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 1;
        gbc.weightx = 0.2;

        usernameLabel = new JLabel(LanguageManager.get("login.username"));
        usernameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        form.add(usernameLabel, gbc);

        gbc.gridx = 1;
        gbc.gridwidth = 2;
        gbc.weightx = 0.8;

        usernameField = new JTextField();
        usernameField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        usernameField.setPreferredSize(new Dimension(220, 35));
        usernameField.setMinimumSize(new Dimension(180, 35));
        form.add(usernameField, gbc);

        // Password
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        gbc.weightx = 0.2;

        passwordLabel = new JLabel(LanguageManager.get("login.password"));
        passwordLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        form.add(passwordLabel, gbc);

        gbc.gridx = 1;
        gbc.gridwidth = 2;
        gbc.weightx = 0.8;

        passwordField = new JPasswordField();
        passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        passwordField.setPreferredSize(new Dimension(220, 35));
        passwordField.setMinimumSize(new Dimension(180, 35));
        form.add(passwordField, gbc);

        // Controls row - Language and Theme
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 1;
        gbc.weightx = 0.2;
        form.add(new JLabel(""), gbc);

        gbc.gridx = 1;
        gbc.gridwidth = 1;
        gbc.weightx = 0.3;

        languageToggleButton = new JButton(getLanguageButtonText());
        languageToggleButton.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        languageToggleButton.setPreferredSize(new Dimension(120, 30));
        languageToggleButton.setFocusPainted(false);
        languageToggleButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        languageToggleButton.addActionListener(e -> toggleLanguage());
        form.add(languageToggleButton, gbc);

        gbc.gridx = 2;
        gbc.gridwidth = 1;
        gbc.weightx = 0.3;
        gbc.anchor = GridBagConstraints.EAST;

        themeToggleButton = new JButton(getThemeButtonText());
        themeToggleButton.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        themeToggleButton.setPreferredSize(new Dimension(120, 30));
        themeToggleButton.setFocusPainted(false);
        themeToggleButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        themeToggleButton.addActionListener(e -> toggleTheme());
        form.add(themeToggleButton, gbc);

        // Show password
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 3;
        gbc.weightx = 1.0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(5, 10, 5, 10);

        showPasswordCheckBox = new JCheckBox(LanguageManager.get("login.show.password"));
        showPasswordCheckBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        showPasswordCheckBox.setPreferredSize(new Dimension(140, 30));
        showPasswordCheckBox.addActionListener(e -> {
            if (showPasswordCheckBox.isSelected()) {
                passwordField.setEchoChar((char) 0);
            } else {
                passwordField.setEchoChar('*');
            }
        });
        form.add(showPasswordCheckBox, gbc);

        // Test accounts info
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 3;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(15, 5, 10, 5);
        gbc.anchor = GridBagConstraints.CENTER;

        JPanel infoPanel = createInfoPanel();
        form.add(infoPanel, gbc);

        // Status
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 3;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.CENTER;

        statusLabel = new JLabel(" ");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        statusLabel.setPreferredSize(new Dimension(400, 28));
        form.add(statusLabel, gbc);

        // Buttons
        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.gridwidth = 3;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(15, 5, 5, 5);
        gbc.anchor = GridBagConstraints.CENTER;

        JPanel buttonPanel = createButtonPanel();
        form.add(buttonPanel, gbc);

        return form;
    }

    private JPanel createInfoPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(12, 15, 12, 15)
        ));
        panel.setBackground(new Color(245, 245, 245));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);

        infoTitle = new JLabel(LanguageManager.get("login.test.accounts"));
        infoTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        infoTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(infoTitle);
        panel.add(Box.createVerticalStrut(8));

        String[][] testAccounts = {
                {LanguageManager.get("login.test.superadmin"), "superadmin", "admin123"},
                {LanguageManager.get("login.test.admin"), "admin", "admin123"},
                {LanguageManager.get("login.test.user"), "user", "user123"}
        };

        for (String[] account : testAccounts) {
            JPanel rowPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 2));
            rowPanel.setOpaque(false);

            JLabel roleLabel = new JLabel(account[0]);
            roleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            roleLabel.setPreferredSize(new Dimension(130, 22));
            rowPanel.add(roleLabel);

            JLabel loginLabel = new JLabel("login: " + account[1]);
            loginLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            loginLabel.setForeground(new Color(52, 152, 219));
            loginLabel.setPreferredSize(new Dimension(140, 22));
            rowPanel.add(loginLabel);

            JLabel passLabel = new JLabel("pass: " + account[2]);
            passLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            passLabel.setForeground(new Color(46, 204, 113));
            rowPanel.add(passLabel);

            panel.add(rowPanel);
        }

        return panel;
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 5));
        panel.setOpaque(false);

        // Кнопка "Очистить"
        clearButton = new JButton(LanguageManager.get("login.clear"));
        clearButton.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        clearButton.setPreferredSize(new Dimension(130, 40));
        clearButton.setMinimumSize(new Dimension(110, 35));
        clearButton.setFocusPainted(false);
        clearButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        // Устанавливаем иконку
        ImageIcon clearIcon = IconLoader.getButtonIcon("clear");
        if (clearIcon != null) {
            clearButton.setIcon(clearIcon);
        }
        panel.add(clearButton);

        // Кнопка "Войти"
        loginButton = new JButton(LanguageManager.get("login.login"));
        loginButton.setFont(new Font("Segoe UI", Font.BOLD, 15));
        loginButton.setPreferredSize(new Dimension(130, 40));
        loginButton.setMinimumSize(new Dimension(110, 35));
        loginButton.setFocusPainted(false);
        loginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginButton.setBackground(new Color(52, 152, 219));
        loginButton.setForeground(Color.WHITE);
        loginButton.setBorderPainted(false);
        // Устанавливаем иконку
        ImageIcon loginIcon = IconLoader.getButtonIcon("login");
        if (loginIcon != null) {
            loginButton.setIcon(loginIcon);
        }
        panel.add(loginButton);

        // Кнопка "Выход"
        exitButton = new JButton(LanguageManager.get("login.exit"));
        exitButton.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        exitButton.setPreferredSize(new Dimension(130, 40));
        exitButton.setMinimumSize(new Dimension(110, 35));
        exitButton.setFocusPainted(false);
        exitButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        // Устанавливаем иконку
        ImageIcon exitIcon = IconLoader.getButtonIcon("exit");
        if (exitIcon != null) {
            exitButton.setIcon(exitIcon);
        }
        panel.add(exitButton);

        return panel;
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

    public void updateLanguage() {
        setTitle(LanguageManager.get("app.title") + " - " + LanguageManager.get("login.title"));

        if (logoLabel != null) logoLabel.setText(LanguageManager.get("app.title"));
        if (subtitleLabel != null) subtitleLabel.setText(LanguageManager.get("app.subtitle"));
        if (usernameLabel != null) usernameLabel.setText(LanguageManager.get("login.username"));
        if (passwordLabel != null) passwordLabel.setText(LanguageManager.get("login.password"));
        if (infoTitle != null) infoTitle.setText(LanguageManager.get("login.test.accounts"));

        updateButtons();

        this.revalidate();
        this.repaint();
    }

    private void toggleLanguage() {
        LanguageManager.toggle();
        updateLanguage();
        updateAllWindows();
        logger.info("Language switched to: {}", LanguageManager.getCurrent().getDisplayName());
    }

    private void toggleTheme() {
        ThemeManager.toggleTheme();
        updateButtons();
        updateAllWindows();
        logger.info("Theme switched to: {}", ThemeManager.getCurrentTheme().getDisplayName());
    }

    private void updateButtons() {
        if (themeToggleButton != null) {
            themeToggleButton.setText(getThemeButtonText());
        }
        if (languageToggleButton != null) {
            languageToggleButton.setText(getLanguageButtonText());
        }
        if (loginButton != null) {
            loginButton.setText(LanguageManager.get("login.login"));
            // Переустанавливаем иконку
            ImageIcon icon = IconLoader.getButtonIcon("login");
            if (icon != null) loginButton.setIcon(icon);
        }
        if (clearButton != null) {
            clearButton.setText(LanguageManager.get("login.clear"));
            ImageIcon icon = IconLoader.getButtonIcon("clear");
            if (icon != null) clearButton.setIcon(icon);
        }
        if (exitButton != null) {
            exitButton.setText(LanguageManager.get("login.exit"));
            ImageIcon icon = IconLoader.getButtonIcon("exit");
            if (icon != null) exitButton.setIcon(icon);
        }
        if (showPasswordCheckBox != null) {
            showPasswordCheckBox.setText(LanguageManager.get("login.show.password"));
        }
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

    private void setupListeners() {
        loginButton.addActionListener(e -> performLogin());
        clearButton.addActionListener(e -> clearFields());
        exitButton.addActionListener(e -> exitApplication());

        Action enterAction = new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                performLogin();
            }
        };
        usernameField.addActionListener(enterAction);
        passwordField.addActionListener(enterAction);
    }

    private void exitApplication() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                LanguageManager.get("app.exit.confirm"),
                LanguageManager.get("app.title"),
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        if (confirm == JOptionPane.YES_OPTION) {
            logger.info("Application closed by user");
            System.exit(0);
        }
    }

    public void setDefaultCredentials() {
        usernameField.setText("superadmin");
        passwordField.setText("admin123");
        statusLabel.setText(" ");
        statusLabel.setForeground(Color.BLACK);
        setLoginEnabled(true);
    }

    private void performLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty()) {
            showStatus(LanguageManager.get("login.status.enter.username"), Color.RED);
            usernameField.requestFocusInWindow();
            return;
        }

        if (password.isEmpty()) {
            showStatus(LanguageManager.get("login.status.enter.password"), Color.RED);
            passwordField.requestFocusInWindow();
            return;
        }

        setLoginEnabled(false);
        showStatus(LanguageManager.get("login.status.checking"), Color.ORANGE);

        SwingWorker<User, Void> worker = new SwingWorker<>() {
            @Override
            protected User doInBackground() throws Exception {
                Thread.sleep(400);
                return authService.login(username, password);
            }

            @Override
            protected void done() {
                try {
                    User user = get();
                    showStatus(LanguageManager.get("login.status.welcome", user.getFullName()), new Color(46, 204, 113));
                    logger.info("User {} logged in", user.getUsername());

                    setVisible(false);
                    openMainWindow(user);

                } catch (Exception e) {
                    Throwable cause = e.getCause();
                    String errorMessage = (cause instanceof AuthenticationException)
                            ? cause.getMessage()
                            : LanguageManager.get("login.status.error");

                    showStatus(errorMessage, Color.RED);
                    logger.warn("Login error: {}", errorMessage);

                    passwordField.setText("");
                    passwordField.requestFocusInWindow();
                    setLoginEnabled(true);
                }
            }
        };
        worker.execute();
    }

    private void openMainWindow(User user) {
        SwingUtilities.invokeLater(() -> {
            JFrame mainFrame;
            switch (user.getRole()) {
                case SUPER_ADMIN:
                    mainFrame = new SuperAdminFrame(user, this);
                    break;
                case ADMIN:
                    mainFrame = new AdminFrame(user, this);
                    break;
                case USER:
                    mainFrame = new UserFrame(user, this);
                    break;
                default:
                    throw new IllegalArgumentException("Unknown role: " + user.getRole());
            }
            mainFrame.setVisible(true);
        });
    }

    public void clearFields() {
        usernameField.setText("");
        passwordField.setText("");
        statusLabel.setText(" ");
        statusLabel.setForeground(Color.BLACK);
        setLoginEnabled(true);
        usernameField.requestFocusInWindow();
    }

    private void showStatus(String message, Color color) {
        statusLabel.setText(message);
        statusLabel.setForeground(color);
    }

    private void setLoginEnabled(boolean enabled) {
        loginButton.setEnabled(enabled);
        usernameField.setEnabled(enabled);
        passwordField.setEnabled(enabled);
        clearButton.setEnabled(enabled);
        showPasswordCheckBox.setEnabled(enabled);
        themeToggleButton.setEnabled(enabled);
        languageToggleButton.setEnabled(enabled);
        exitButton.setEnabled(enabled);
    }
}