package roboSimJava.view.profile;

import roboSimJava.model.User;
import roboSimJava.storage.UserStorage;
import roboSimJava.util.LanguageManager;
import roboSimJava.util.PasswordHasher;
import roboSimJava.view.BaseFrame;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

/**
 * Диалог редактирования профиля пользователя с сохранением
 */
public class ProfileDialog extends JDialog {

    private final BaseFrame parentFrame;
    private final User currentUser;
    private boolean profileUpdated = false;
    private byte[] newPhotoData = null;
    private String newPhotoExtension = null;

    // Компоненты
    private JTextField fullNameField;
    private JTextField phoneField;
    private JTextField emailField;
    private JTextField loginField;
    private JTextField departmentField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JButton saveButton;
    private JButton cancelButton;
    private JButton changePhotoButton;
    private JLabel photoLabel;
    private JPanel mainPanel;
    private TitledBorder photoBorder;

    public ProfileDialog(BaseFrame parent, User user) {
        super(parent, LanguageManager.get("profile.title"), true);
        this.parentFrame = parent;
        this.currentUser = user;
        initUI();
        loadUserData();
        updateLanguage();
        setLocationRelativeTo(parent);
        setMinimumSize(new Dimension(500, 620));
    }

    private void initUI() {
        setSize(540, 650);
        setResizable(false);
        setLayout(new BorderLayout(10, 10));

        mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));
        mainPanel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        // ===== Фото пользователя =====
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        gbc.anchor = GridBagConstraints.CENTER;

        JPanel photoPanel = new JPanel(new BorderLayout(10, 10));
        photoPanel.setBackground(Color.WHITE);
        photoBorder = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.GRAY, 1),
                LanguageManager.get("profile.photo"),
                TitledBorder.CENTER,
                TitledBorder.TOP
        );
        photoPanel.setBorder(photoBorder);

        // Создаем photoLabel ДО вызова getUserAvatar()
        photoLabel = new JLabel("", SwingConstants.CENTER);
        photoLabel.setFont(new Font("Segoe UI", Font.BOLD, 56));
        photoLabel.setForeground(Color.WHITE);
        photoLabel.setOpaque(true);
        photoLabel.setBackground(new Color(52, 152, 219));
        photoLabel.setPreferredSize(new Dimension(120, 120));
        photoLabel.setMaximumSize(new Dimension(120, 120));
        photoLabel.setMinimumSize(new Dimension(120, 120));
        photoLabel.setBorder(BorderFactory.createLineBorder(Color.WHITE, 3));
        photoLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        photoLabel.setHorizontalAlignment(SwingConstants.CENTER);
        photoLabel.setVerticalAlignment(SwingConstants.CENTER);
        photoLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                changePhoto();
            }
        });

        // Устанавливаем начальный текст (инициалы)
        String initials = getInitials();
        photoLabel.setText(initials);
        photoLabel.setIcon(null);

        JPanel photoWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 5));
        photoWrapper.setBackground(Color.WHITE);
        photoWrapper.add(photoLabel);
        photoPanel.add(photoWrapper, BorderLayout.CENTER);

        changePhotoButton = new JButton(LanguageManager.get("profile.change.photo"));
        changePhotoButton.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        changePhotoButton.setPreferredSize(new Dimension(150, 30));
        changePhotoButton.setFocusPainted(false);
        changePhotoButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        changePhotoButton.addActionListener(e -> changePhoto());

        JPanel buttonWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 5));
        buttonWrapper.setBackground(Color.WHITE);
        buttonWrapper.add(changePhotoButton);
        photoPanel.add(buttonWrapper, BorderLayout.SOUTH);

        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(5, 8, 15, 8);
        mainPanel.add(photoPanel, gbc);
        gbc.insets = new Insets(6, 8, 6, 8);

        // ===== ФИО =====
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        gbc.weightx = 0.3;
        gbc.anchor = GridBagConstraints.WEST;

        JLabel fullNameLabel = new JLabel(LanguageManager.get("profile.fullname") + ":");
        fullNameLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        fullNameLabel.setPreferredSize(new Dimension(120, 28));
        mainPanel.add(fullNameLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.7;
        gbc.anchor = GridBagConstraints.CENTER;
        fullNameField = new JTextField();
        fullNameField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        fullNameField.setPreferredSize(new Dimension(250, 32));
        fullNameField.setMinimumSize(new Dimension(200, 32));
        mainPanel.add(fullNameField, gbc);

        // ===== Телефон =====
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0.3;
        gbc.anchor = GridBagConstraints.WEST;

        JLabel phoneLabel = new JLabel(LanguageManager.get("profile.phone") + ":");
        phoneLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        phoneLabel.setPreferredSize(new Dimension(120, 28));
        mainPanel.add(phoneLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.7;
        gbc.anchor = GridBagConstraints.CENTER;
        phoneField = new JTextField();
        phoneField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        phoneField.setPreferredSize(new Dimension(250, 32));
        phoneField.setMinimumSize(new Dimension(200, 32));
        mainPanel.add(phoneField, gbc);

        // ===== Email =====
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.weightx = 0.3;
        gbc.anchor = GridBagConstraints.WEST;

        JLabel emailLabel = new JLabel(LanguageManager.get("profile.email") + ":");
        emailLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        emailLabel.setPreferredSize(new Dimension(120, 28));
        mainPanel.add(emailLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.7;
        gbc.anchor = GridBagConstraints.CENTER;
        emailField = new JTextField();
        emailField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        emailField.setPreferredSize(new Dimension(250, 32));
        emailField.setMinimumSize(new Dimension(200, 32));
        mainPanel.add(emailField, gbc);

        // ===== Отдел =====
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.weightx = 0.3;
        gbc.anchor = GridBagConstraints.WEST;

        JLabel departmentLabel = new JLabel(LanguageManager.get("profile.department") + ":");
        departmentLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        departmentLabel.setPreferredSize(new Dimension(120, 28));
        mainPanel.add(departmentLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.7;
        gbc.anchor = GridBagConstraints.CENTER;
        departmentField = new JTextField();
        departmentField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        departmentField.setPreferredSize(new Dimension(250, 32));
        departmentField.setMinimumSize(new Dimension(200, 32));
        mainPanel.add(departmentField, gbc);

        // ===== Логин =====
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.weightx = 0.3;
        gbc.anchor = GridBagConstraints.WEST;

        JLabel loginLabel = new JLabel(LanguageManager.get("profile.login") + ":");
        loginLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        loginLabel.setPreferredSize(new Dimension(120, 28));
        mainPanel.add(loginLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.7;
        gbc.anchor = GridBagConstraints.CENTER;
        loginField = new JTextField();
        loginField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        loginField.setPreferredSize(new Dimension(250, 32));
        loginField.setMinimumSize(new Dimension(200, 32));
        loginField.setEditable(false);
        loginField.setBackground(new Color(235, 235, 235));
        mainPanel.add(loginField, gbc);

        // ===== Новый пароль =====
        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.weightx = 0.3;
        gbc.anchor = GridBagConstraints.WEST;

        JLabel passwordLabel = new JLabel(LanguageManager.get("profile.new.password") + ":");
        passwordLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        passwordLabel.setPreferredSize(new Dimension(120, 28));
        mainPanel.add(passwordLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.7;
        gbc.anchor = GridBagConstraints.CENTER;
        passwordField = new JPasswordField();
        passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        passwordField.setPreferredSize(new Dimension(250, 32));
        passwordField.setMinimumSize(new Dimension(200, 32));
        passwordField.setToolTipText(LanguageManager.get("profile.password.tip"));
        mainPanel.add(passwordField, gbc);

        // ===== Подтверждение пароля =====
        gbc.gridx = 0;
        gbc.gridy = 7;
        gbc.weightx = 0.3;
        gbc.anchor = GridBagConstraints.WEST;

        JLabel confirmLabel = new JLabel(LanguageManager.get("profile.confirm.password") + ":");
        confirmLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        confirmLabel.setPreferredSize(new Dimension(120, 28));
        mainPanel.add(confirmLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.7;
        gbc.anchor = GridBagConstraints.CENTER;
        confirmPasswordField = new JPasswordField();
        confirmPasswordField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        confirmPasswordField.setPreferredSize(new Dimension(250, 32));
        confirmPasswordField.setMinimumSize(new Dimension(200, 32));
        mainPanel.add(confirmPasswordField, gbc);

        // ===== Кнопки =====
        gbc.gridx = 0;
        gbc.gridy = 8;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(25, 8, 5, 8);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 5));
        buttonPanel.setBackground(Color.WHITE);

        saveButton = new JButton(LanguageManager.get("profile.save"));
        saveButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        saveButton.setPreferredSize(new Dimension(140, 40));
        saveButton.setMinimumSize(new Dimension(110, 35));
        saveButton.setBackground(new Color(52, 152, 219));
        saveButton.setForeground(Color.WHITE);
        saveButton.setFocusPainted(false);
        saveButton.setBorderPainted(false);
        saveButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        saveButton.addActionListener(e -> saveProfile());
        buttonPanel.add(saveButton);

        cancelButton = new JButton(LanguageManager.get("profile.cancel"));
        cancelButton.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cancelButton.setPreferredSize(new Dimension(140, 40));
        cancelButton.setMinimumSize(new Dimension(110, 35));
        cancelButton.setFocusPainted(false);
        cancelButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        cancelButton.addActionListener(e -> dispose());
        buttonPanel.add(cancelButton);

        mainPanel.add(buttonPanel, gbc);

        add(mainPanel, BorderLayout.CENTER);
    }

    /**
     * Возвращает инициалы пользователя
     */
    private String getInitials() {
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
     * Загружает данные пользователя в поля
     */
    private void loadUserData() {
        fullNameField.setText(currentUser.getFullName());
        phoneField.setText(currentUser.getPhone() != null ? currentUser.getPhone() : "");
        emailField.setText(currentUser.getEmail());
        departmentField.setText(currentUser.getDepartment() != null ? currentUser.getDepartment() : "");
        loginField.setText(currentUser.getUsername());
        passwordField.setText("");
        confirmPasswordField.setText("");

        // Загружаем фото
        loadUserPhoto();
    }

    /**
     * Загружает фото пользователя
     */
    private void loadUserPhoto() {
        if (photoLabel == null) return;

        // Проверяем, есть ли сохраненное фото
        if (currentUser.getPhotoPath() != null && !currentUser.getPhotoPath().isEmpty()) {
            try {
                byte[] photoData = UserStorage.loadUserPhoto(currentUser.getPhotoPath());
                if (photoData != null && photoData.length > 0) {
                    ImageIcon icon = new ImageIcon(photoData);
                    Image image = icon.getImage().getScaledInstance(120, 120, Image.SCALE_SMOOTH);
                    photoLabel.setIcon(new ImageIcon(image));
                    photoLabel.setText("");
                    photoLabel.setBackground(Color.WHITE);
                    photoLabel.setOpaque(false);
                    return;
                }
            } catch (Exception e) {
                // Если не удалось загрузить фото, показываем инициалы
            }
        }

        // Показываем инициалы
        photoLabel.setIcon(null);
        photoLabel.setBackground(new Color(52, 152, 219));
        photoLabel.setOpaque(true);
        photoLabel.setText(getInitials());
        photoLabel.setForeground(Color.WHITE);
    }

    /**
     * Смена фото через диалог выбора файла
     */
    private void changePhoto() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle(LanguageManager.get("profile.select.photo"));
        fileChooser.setFileFilter(new FileNameExtensionFilter(
                "Images (*.jpg, *.jpeg, *.png, *.gif)",
                "jpg", "jpeg", "png", "gif"
        ));

        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            try {
                byte[] imageData = Files.readAllBytes(selectedFile.toPath());

                // Проверяем размер (максимум 2MB)
                if (imageData.length > 2 * 1024 * 1024) {
                    JOptionPane.showMessageDialog(
                            this,
                            LanguageManager.get("profile.error.photo.size"),
                            LanguageManager.get("profile.error.title"),
                            JOptionPane.ERROR_MESSAGE
                    );
                    return;
                }

                // Сохраняем данные фото
                newPhotoData = imageData;
                String fileName = selectedFile.getName();
                int dotIndex = fileName.lastIndexOf('.');
                newPhotoExtension = dotIndex > 0 ? fileName.substring(dotIndex + 1) : "jpg";

                // Показываем превью
                ImageIcon icon = new ImageIcon(imageData);
                Image image = icon.getImage().getScaledInstance(120, 120, Image.SCALE_SMOOTH);
                photoLabel.setIcon(new ImageIcon(image));
                photoLabel.setText("");
                photoLabel.setBackground(Color.WHITE);
                photoLabel.setOpaque(false);
                photoLabel.repaint();

            } catch (IOException e) {
                JOptionPane.showMessageDialog(
                        this,
                        LanguageManager.get("profile.error.photo.load"),
                        LanguageManager.get("profile.error.title"),
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }

    /**
     * Сохранение профиля
     */
    private void saveProfile() {
        String fullName = fullNameField.getText().trim();
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();
        String department = departmentField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());

        // Валидация
        if (fullName.isEmpty()) {
            showError(LanguageManager.get("profile.error.fullname"));
            fullNameField.requestFocus();
            return;
        }

        if (email.isEmpty() || !email.contains("@") || !email.contains(".")) {
            showError(LanguageManager.get("profile.error.email"));
            emailField.requestFocus();
            return;
        }

        // Проверка пароля
        if (!password.isEmpty() || !confirmPassword.isEmpty()) {
            if (!password.equals(confirmPassword)) {
                showError(LanguageManager.get("profile.error.password.match"));
                passwordField.setText("");
                confirmPasswordField.setText("");
                passwordField.requestFocus();
                return;
            }
            if (password.length() < 4) {
                showError(LanguageManager.get("profile.error.password.length"));
                passwordField.setText("");
                confirmPasswordField.setText("");
                passwordField.requestFocus();
                return;
            }
        }

        // Сохраняем изменения
        currentUser.setFullName(fullName);
        currentUser.setPhone(phone);
        currentUser.setEmail(email);
        currentUser.setDepartment(department);

        if (department != null && !department.isEmpty()) {
            String key = "department." + department.toLowerCase().replace(" ", "_");
            currentUser.setDepartmentKey(key);
        } else {
            currentUser.setDepartmentKey("");
        }

        if (!password.isEmpty()) {
            currentUser.setPasswordHash(PasswordHasher.hashPassword(password));
        }

        // Сохраняем фото
        if (newPhotoData != null) {
            String photoPath = UserStorage.saveUserPhoto(currentUser.getId(), newPhotoData, newPhotoExtension);
            if (photoPath != null) {
                if (currentUser.getPhotoPath() != null && !currentUser.getPhotoPath().isEmpty()) {
                    UserStorage.deleteUserPhoto(currentUser.getPhotoPath());
                }
                currentUser.setPhotoPath(photoPath);
            }
        }

        // Сохраняем в хранилище
        UserStorage.updateUser(currentUser);

        profileUpdated = true;

        // Обновляем родительское окно через публичный метод
        if (parentFrame != null) {
            parentFrame.refreshUserInfo();
        }

        JOptionPane.showMessageDialog(
                this,
                LanguageManager.get("profile.save.success"),
                LanguageManager.get("profile.title"),
                JOptionPane.INFORMATION_MESSAGE
        );

        dispose();
    }

    /**
     * Показывает ошибку
     */
    private void showError(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                LanguageManager.get("profile.error.title"),
                JOptionPane.ERROR_MESSAGE
        );
    }

    /**
     * Обновляет язык
     */
    public void updateLanguage() {
        setTitle(LanguageManager.get("profile.title"));

        // Обновляем заголовки полей
        for (Component comp : mainPanel.getComponents()) {
            if (comp instanceof JPanel) {
                updatePanelLanguage((JPanel) comp);
            }
        }

        // Обновляем кнопки
        if (saveButton != null) saveButton.setText(LanguageManager.get("profile.save"));
        if (cancelButton != null) cancelButton.setText(LanguageManager.get("profile.cancel"));
        if (changePhotoButton != null) changePhotoButton.setText(LanguageManager.get("profile.change.photo"));

        // Обновляем подсказку
        if (passwordField != null) {
            passwordField.setToolTipText(LanguageManager.get("profile.password.tip"));
        }

        // Обновляем заголовок панели фото
        if (photoBorder != null) {
            photoBorder.setTitle(LanguageManager.get("profile.photo"));
        }

        this.revalidate();
        this.repaint();
    }

    private void updatePanelLanguage(JPanel panel) {
        for (Component comp : panel.getComponents()) {
            if (comp instanceof JPanel) {
                updatePanelLanguage((JPanel) comp);
            }
        }
    }

    public boolean isProfileUpdated() {
        return profileUpdated;
    }
}