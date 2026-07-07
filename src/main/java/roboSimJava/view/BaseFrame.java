package roboSimJava.view;

import roboSimJava.model.User;
import roboSimJava.storage.UserStorage;
import roboSimJava.util.LanguageManager;
import roboSimJava.util.ThemeManager;
import roboSimJava.view.auth.LoginFrame;
import roboSimJava.view.profile.ProfileDialog;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * Базовый класс для всех окон с поддержкой языков
 */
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
    protected JLabel userAvatarLabel;
    protected ImageIcon userAvatarIcon;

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

    /**
     * Создает верхнюю панель с пользователем и кнопками управления
     */
    protected JPanel createHeaderPanelWithControls() {
        headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        headerPanel.setBackground(new Color(52, 152, 219));

        // Левая часть - информация о пользователе
        JPanel userInfoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        userInfoPanel.setOpaque(false);

        // Аватар пользователя (круглый)
        userAvatarLabel = new JLabel();
        userAvatarLabel.setPreferredSize(new Dimension(40, 40));
        userAvatarLabel.setMinimumSize(new Dimension(40, 40));
        userAvatarLabel.setMaximumSize(new Dimension(40, 40));
        userAvatarLabel.setHorizontalAlignment(SwingConstants.CENTER);
        userAvatarLabel.setVerticalAlignment(SwingConstants.CENTER);
        userAvatarLabel.setOpaque(true);
        userAvatarLabel.setBackground(new Color(52, 152, 219));
        userAvatarLabel.setForeground(Color.WHITE);
        userAvatarLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));

        // Делаем аватар круглым
        userAvatarLabel.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));

        // Загружаем фото пользователя
        loadUserAvatar();

        userInfoPanel.add(userAvatarLabel);

        userNameLabel = new JLabel(currentUser.getFullName());
        userNameLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        userNameLabel.setForeground(Color.WHITE);
        userInfoPanel.add(userNameLabel);

        // Отображаем роль и отдел
        String roleDisplay = currentUser.getRole().getDisplayName();
        String department = currentUser.getDepartment();
        String roleText = "(" + roleDisplay + (department != null && !department.isEmpty() ? " | " + department : "") + ")";
        userRoleLabel = new JLabel(roleText);
        userRoleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        userRoleLabel.setForeground(new Color(230, 240, 255));
        userInfoPanel.add(userRoleLabel);

        headerPanel.add(userInfoPanel, BorderLayout.WEST);

        // Центральная часть - заглушка
        headerPanel.add(Box.createHorizontalGlue(), BorderLayout.CENTER);

        // Правая часть - кнопки управления
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 5));
        buttonPanel.setOpaque(false);

        // Кнопка профиля
        profileButton = new JButton(LanguageManager.get("profile.button"));
        profileButton.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        profileButton.setPreferredSize(new Dimension(80, 32));
        profileButton.setMinimumSize(new Dimension(70, 30));
        profileButton.setFocusPainted(false);
        profileButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        profileButton.addActionListener(e -> openProfileDialog());
        buttonPanel.add(profileButton);

        // Кнопка смены языка
        languageToggleButton = new JButton(getLanguageButtonText());
        languageToggleButton.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        languageToggleButton.setPreferredSize(new Dimension(100, 32));
        languageToggleButton.setMinimumSize(new Dimension(80, 30));
        languageToggleButton.setFocusPainted(false);
        languageToggleButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        languageToggleButton.addActionListener(e -> toggleLanguage());
        buttonPanel.add(languageToggleButton);

        // Кнопка смены темы
        themeToggleButton = new JButton(getThemeButtonText());
        themeToggleButton.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        themeToggleButton.setPreferredSize(new Dimension(100, 32));
        themeToggleButton.setMinimumSize(new Dimension(80, 30));
        themeToggleButton.setFocusPainted(false);
        themeToggleButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        themeToggleButton.addActionListener(e -> toggleTheme());
        buttonPanel.add(themeToggleButton);

        // Кнопка выхода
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

    /**
     * Загружает аватар пользователя
     */
    private void loadUserAvatar() {
        if (userAvatarLabel == null) return;

        // Проверяем, есть ли сохраненное фото
        if (currentUser.getPhotoPath() != null && !currentUser.getPhotoPath().isEmpty()) {
            try {
                byte[] photoData = UserStorage.loadUserPhoto(currentUser.getPhotoPath());
                if (photoData != null && photoData.length > 0) {
                    ImageIcon icon = new ImageIcon(photoData);
                    Image image = icon.getImage().getScaledInstance(40, 40, Image.SCALE_SMOOTH);
                    userAvatarIcon = new ImageIcon(image);
                    userAvatarLabel.setIcon(userAvatarIcon);
                    userAvatarLabel.setText("");
                    userAvatarLabel.setBackground(Color.WHITE);
                    userAvatarLabel.setOpaque(false);
                    return;
                }
            } catch (Exception e) {
                // Если не удалось загрузить фото, показываем инициалы
            }
        }

        // Показываем инициалы
        userAvatarLabel.setIcon(null);
        userAvatarLabel.setBackground(new Color(52, 152, 219));
        userAvatarLabel.setOpaque(true);
        userAvatarLabel.setText(getUserInitials());
        userAvatarLabel.setForeground(Color.WHITE);
        userAvatarLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
    }

    /**
     * Возвращает инициалы пользователя
     */
    private String getUserInitials() {
        String fullName = currentUser.getFullName();
        if (fullName != null && !fullName.isEmpty()) {
            String[] parts = fullName.trim().split(" ");
            if (parts.length >= 2) {
                String first = parts[0].substring(0, 1).toUpperCase();
                String second = parts[1].substring(0, 1).toUpperCase();
                return first + second;
            }
            return String.valueOf(fullName.charAt(0)).toUpperCase();
        }
        return "U";
    }

    /**
     * Открывает диалог редактирования профиля
     */
    private void openProfileDialog() {
        ProfileDialog dialog = new ProfileDialog(this, currentUser);
        dialog.setVisible(true);

        // Обновляем информацию о пользователе после закрытия диалога
        if (dialog.isProfileUpdated()) {
            updateUserInfo();
        }
    }

    /**
     * Обновляет информацию о пользователе в заголовке
     */
    public void updateUserInfo() {
        // Обновляем имя
        if (userNameLabel != null) {
            userNameLabel.setText(currentUser.getFullName());
        }

        // Обновляем роль и отдел
        if (userRoleLabel != null) {
            String roleDisplay = currentUser.getRole().getDisplayName();
            String department = currentUser.getDepartment();
            String roleText = "(" + roleDisplay + (department != null && !department.isEmpty() ? " | " + department : "") + ")";
            userRoleLabel.setText(roleText);
        }

        // Обновляем аватар
        loadUserAvatar();

        headerPanel.revalidate();
        headerPanel.repaint();
    }

    /**
     * Обновляет язык на всех компонентах
     */
    public void updateLanguage() {
        // Обновляем заголовок окна
        setTitle(LanguageManager.get("user.title"));

        // Обновляем роль пользователя
        if (userRoleLabel != null) {
            String roleDisplay = currentUser.getRole().getDisplayName();
            String department = currentUser.getDepartment();
            String roleText = "(" + roleDisplay + (department != null && !department.isEmpty() ? " | " + department : "") + ")";
            userRoleLabel.setText(roleText);
        }

        // Обновляем кнопки
        updateButtonTexts();

        // Перерисовываем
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