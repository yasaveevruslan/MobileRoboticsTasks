package roboSimJava.view;

import roboSimJava.model.User;
import roboSimJava.storage.UserStorage;
import roboSimJava.util.IconLoader;
import roboSimJava.util.LanguageManager;
import roboSimJava.util.ThemeManager;
import roboSimJava.view.auth.LoginFrame;
import roboSimJava.view.components.SidebarPanel;
import roboSimJava.view.profile.ProfileDialog;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * Базовый класс для всех окон с боковой панелью
 */
public abstract class BaseFrame extends JFrame {

    protected final User currentUser;
    protected final LoginFrame loginFrame;
    protected SidebarPanel sidebarPanel;
    protected JPanel contentPanel;
    protected JPanel mainPanel;
    protected JPanel headerPanel;
    protected CardLayout cardLayout;
    protected String currentPanelName = "dashboard";

    // Компоненты шапки
    protected JLabel userRoleLabel;
    protected JLabel userNameLabel;
    protected JLabel userAvatarLabel;
    protected ImageIcon userAvatarIcon;
    protected JButton logoutButton;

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
     * Инициализирует основной интерфейс с боковой панелью
     */
    protected void initMainUI() {
        setTitle(LanguageManager.get("user.title"));
        setSize(1200, 750);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(900, 600));

        mainPanel = new JPanel(new BorderLayout());
        mainPanel.setOpaque(true);
        mainPanel.setBackground(ThemeManager.getContentBackground());

        // Создаем боковую панель
        sidebarPanel = createSidebarPanel();
        mainPanel.add(sidebarPanel, BorderLayout.WEST);

        // Создаем центральную панель
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setOpaque(true);
        centerPanel.setBackground(ThemeManager.getContentBackground());

        // Верхняя панель (шапка)
        headerPanel = createHeaderPanel();
        centerPanel.add(headerPanel, BorderLayout.NORTH);

        // Контент с CardLayout
        contentPanel = new JPanel();
        cardLayout = new CardLayout();
        contentPanel.setLayout(cardLayout);
        contentPanel.setOpaque(true);
        contentPanel.setBackground(ThemeManager.getContentBackground());
        centerPanel.add(contentPanel, BorderLayout.CENTER);

        mainPanel.add(centerPanel, BorderLayout.CENTER);
        add(mainPanel);

        // Применяем цвета темы
        updateThemeColors();
    }

    /**
     * Создает боковую панель с кнопками навигации
     */
    protected abstract SidebarPanel createSidebarPanel();

    /**
     * Создает верхнюю панель - только информация о пользователе и кнопка выхода
     */
    private JPanel createHeaderPanel() {
        headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        headerPanel.setOpaque(true);
        headerPanel.setBackground(ThemeManager.getHeaderBackground());
        headerPanel.setName("header");

        // Левая часть - информация о пользователе
        JPanel userInfoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        userInfoPanel.setOpaque(false);

        // Аватар пользователя
        userAvatarLabel = new JLabel();
        userAvatarLabel.setPreferredSize(new Dimension(40, 40));
        userAvatarLabel.setMinimumSize(new Dimension(40, 40));
        userAvatarLabel.setMaximumSize(new Dimension(40, 40));
        userAvatarLabel.setHorizontalAlignment(SwingConstants.CENTER);
        userAvatarLabel.setVerticalAlignment(SwingConstants.CENTER);
        userAvatarLabel.setOpaque(true);
        userAvatarLabel.setBackground(new Color(108, 92, 231));
        userAvatarLabel.setForeground(Color.WHITE);
        userAvatarLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        userAvatarLabel.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));

        loadUserAvatar();
        userInfoPanel.add(userAvatarLabel);

        userNameLabel = new JLabel(currentUser.getFullName());
        userNameLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        userNameLabel.setForeground(Color.WHITE);
        userInfoPanel.add(userNameLabel);

        userRoleLabel = new JLabel();
        userRoleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        userRoleLabel.setForeground(new Color(230, 220, 245));
        updateUserRoleLabel();
        userInfoPanel.add(userRoleLabel);

        headerPanel.add(userInfoPanel, BorderLayout.WEST);

        // Центральная часть
        headerPanel.add(Box.createHorizontalGlue(), BorderLayout.CENTER);

        // Правая часть - только кнопка выхода
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 5));
        controlPanel.setOpaque(false);

        // Кнопка выхода
        logoutButton = new JButton(LanguageManager.get("user.logout"));
        logoutButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        logoutButton.setPreferredSize(new Dimension(110, 32));
        logoutButton.setFocusPainted(false);
        logoutButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logoutButton.setBackground(new Color(231, 76, 60));
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setBorderPainted(false);

        ImageIcon logoutIcon = IconLoader.getButtonIcon("logout");
        if (logoutIcon != null) {
            logoutButton.setIcon(logoutIcon);
        }
        logoutButton.addActionListener(e -> handleLogout());
        controlPanel.add(logoutButton);

        headerPanel.add(controlPanel, BorderLayout.EAST);

        return headerPanel;
    }

    protected void updateUserRoleLabel() {
        if (userRoleLabel == null) return;

        String roleDisplay = currentUser.getRole().getDisplayName();
        String departmentDisplay = currentUser.getLocalizedDepartment();

        StringBuilder roleText = new StringBuilder("(");
        roleText.append(roleDisplay);
        if (departmentDisplay != null && !departmentDisplay.isEmpty() && !departmentDisplay.equals("null")) {
            roleText.append(" | ").append(departmentDisplay);
        }
        roleText.append(")");

        userRoleLabel.setText(roleText.toString());
        userRoleLabel.revalidate();
        userRoleLabel.repaint();
    }

    protected void loadUserAvatar() {
        if (userAvatarLabel == null) return;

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

        userAvatarLabel.setIcon(null);
        userAvatarLabel.setBackground(new Color(108, 92, 231));
        userAvatarLabel.setOpaque(true);
        userAvatarLabel.setText(getUserInitials());
        userAvatarLabel.setForeground(Color.WHITE);
        userAvatarLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
    }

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

    protected void addContentPanel(String name, JPanel panel) {
        panel.setOpaque(true);
        panel.setBackground(ThemeManager.getContentBackground());
        contentPanel.add(panel, name);
    }

    protected void showContentPanel(String name) {
        cardLayout.show(contentPanel, name);
    }

    /**
     * Быстрое переключение панели
     */
    protected void switchToPanel(String panelName, int buttonIndex) {
        currentPanelName = panelName;
        sidebarPanel.selectButton(buttonIndex);
        showContentPanel(panelName);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    public void updateLanguage() {
        setTitle(LanguageManager.get("user.title"));
        updateUserRoleLabel();
        updateSidebarTexts();
        updateHeaderControls();
        this.revalidate();
        this.repaint();
    }

    protected void updateSidebarTexts() {
        // Переопределяется в дочерних классах
    }

    protected void updateHeaderControls() {
        if (logoutButton != null) {
            logoutButton.setText(LanguageManager.get("user.logout"));
        }
    }

    public void refreshUserInfo() {
        if (userNameLabel != null) {
            userNameLabel.setText(currentUser.getFullName());
        }
        updateUserRoleLabel();
        loadUserAvatar();
        if (headerPanel != null) {
            headerPanel.revalidate();
            headerPanel.repaint();
        }
    }

    /**
     * Обновляет цвета темы
     */
    public void updateThemeColors() {
        // Обновляем фон главной панели
        if (mainPanel != null) {
            mainPanel.setBackground(ThemeManager.getContentBackground());
        }

        // Обновляем шапку
        if (headerPanel != null) {
            headerPanel.setBackground(ThemeManager.getHeaderBackground());
            headerPanel.revalidate();
            headerPanel.repaint();
        }

        // Обновляем контент
        if (contentPanel != null) {
            contentPanel.setBackground(ThemeManager.getContentBackground());
            for (Component comp : contentPanel.getComponents()) {
                if (comp instanceof JPanel) {
                    comp.setBackground(ThemeManager.getContentBackground());
                }
            }
            contentPanel.revalidate();
            contentPanel.repaint();
        }

        // Обновляем боковую панель
        if (sidebarPanel != null) {
            sidebarPanel.updateThemeColors();
        }

        // Обновляем само окно
        this.revalidate();
        this.repaint();
    }

    private void updateAllWindows() {
        SwingUtilities.invokeLater(() -> {
            for (Window window : Window.getWindows()) {
                if (window.isVisible()) {
                    if (window instanceof BaseFrame) {
                        ((BaseFrame) window).updateLanguage();
                        ((BaseFrame) window).updateThemeColors();
                    }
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