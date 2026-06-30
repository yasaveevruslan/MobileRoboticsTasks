package roboSimJava.view.profile;

import roboSimJava.model.User;
import roboSimJava.util.LanguageManager;
import roboSimJava.util.PasswordHasher;
import roboSimJava.view.BaseFrame;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class ProfileDialog extends JDialog {

    private final BaseFrame parentFrame;
    private final User currentUser;
    private boolean profileUpdated = false;

    private JTextField fullNameField;
    private JTextField phoneField;
    private JTextField emailField;
    private JTextField loginField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JButton saveButton;
    private JButton cancelButton;
    private JButton changePhotoButton;
    private JLabel photoLabel;
    private JPanel mainPanel;
    private JLabel fullNameLabel;
    private JLabel phoneLabel;
    private JLabel emailLabel;
    private JLabel loginLabel;
    private JLabel passwordLabel;
    private JLabel confirmLabel;
    private TitledBorder photoBorder;

    public ProfileDialog(BaseFrame parent, User user) {
        super(parent, LanguageManager.get("profile.title"), true);
        this.parentFrame = parent;
        this.currentUser = user;
        initUI();
        loadUserData();
        updateLanguage();
        setLocationRelativeTo(parent);
        setMinimumSize(new Dimension(480, 580));
    }

    private void initUI() {
        setSize(520, 620);
        setResizable(false);
        setLayout(new BorderLayout(10, 10));

        mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));
        mainPanel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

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

        photoLabel = new JLabel(getInitialsAvatar(), SwingConstants.CENTER);
        photoLabel.setFont(new Font("Segoe UI", Font.BOLD, 56));
        photoLabel.setForeground(Color.WHITE);
        photoLabel.setOpaque(true);
        photoLabel.setBackground(new Color(52, 152, 219));
        photoLabel.setPreferredSize(new Dimension(110, 110));
        photoLabel.setMaximumSize(new Dimension(110, 110));
        photoLabel.setMinimumSize(new Dimension(110, 110));
        photoLabel.setBorder(BorderFactory.createLineBorder(Color.WHITE, 3));

        JPanel photoWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 5));
        photoWrapper.setBackground(Color.WHITE);
        photoWrapper.add(photoLabel);
        photoPanel.add(photoWrapper, BorderLayout.CENTER);

        changePhotoButton = new JButton(LanguageManager.get("profile.change.photo"));
        changePhotoButton.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        changePhotoButton.setPreferredSize(new Dimension(140, 28));
        changePhotoButton.setFocusPainted(false);
        changePhotoButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        changePhotoButton.addActionListener(e -> changePhoto());

        JPanel buttonWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 5));
        buttonWrapper.setBackground(Color.WHITE);
        buttonWrapper.add(changePhotoButton);
        photoPanel.add(buttonWrapper, BorderLayout.SOUTH);

        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(5, 8, 10, 8);
        mainPanel.add(photoPanel, gbc);
        gbc.insets = new Insets(6, 8, 6, 8);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        gbc.weightx = 0.25;
        gbc.anchor = GridBagConstraints.WEST;

        fullNameLabel = new JLabel(LanguageManager.get("profile.fullname") + ":");
        fullNameLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        fullNameLabel.setPreferredSize(new Dimension(100, 28));
        mainPanel.add(fullNameLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.75;
        gbc.anchor = GridBagConstraints.CENTER;
        fullNameField = new JTextField();
        fullNameField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        fullNameField.setPreferredSize(new Dimension(220, 32));
        fullNameField.setMinimumSize(new Dimension(180, 32));
        mainPanel.add(fullNameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0.25;
        gbc.anchor = GridBagConstraints.WEST;

        phoneLabel = new JLabel(LanguageManager.get("profile.phone") + ":");
        phoneLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        phoneLabel.setPreferredSize(new Dimension(100, 28));
        mainPanel.add(phoneLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.75;
        gbc.anchor = GridBagConstraints.CENTER;
        phoneField = new JTextField();
        phoneField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        phoneField.setPreferredSize(new Dimension(220, 32));
        phoneField.setMinimumSize(new Dimension(180, 32));
        mainPanel.add(phoneField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.weightx = 0.25;
        gbc.anchor = GridBagConstraints.WEST;

        emailLabel = new JLabel(LanguageManager.get("profile.email") + ":");
        emailLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        emailLabel.setPreferredSize(new Dimension(100, 28));
        mainPanel.add(emailLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.75;
        gbc.anchor = GridBagConstraints.CENTER;
        emailField = new JTextField();
        emailField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        emailField.setPreferredSize(new Dimension(220, 32));
        emailField.setMinimumSize(new Dimension(180, 32));
        mainPanel.add(emailField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.weightx = 0.25;
        gbc.anchor = GridBagConstraints.WEST;

        loginLabel = new JLabel(LanguageManager.get("profile.login") + ":");
        loginLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        loginLabel.setPreferredSize(new Dimension(100, 28));
        mainPanel.add(loginLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.75;
        gbc.anchor = GridBagConstraints.CENTER;
        loginField = new JTextField();
        loginField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        loginField.setPreferredSize(new Dimension(220, 32));
        loginField.setMinimumSize(new Dimension(180, 32));
        loginField.setEditable(false);
        loginField.setBackground(new Color(235, 235, 235));
        mainPanel.add(loginField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.weightx = 0.25;
        gbc.anchor = GridBagConstraints.WEST;

        passwordLabel = new JLabel(LanguageManager.get("profile.new.password") + ":");
        passwordLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        passwordLabel.setPreferredSize(new Dimension(100, 28));
        mainPanel.add(passwordLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.75;
        gbc.anchor = GridBagConstraints.CENTER;
        passwordField = new JPasswordField();
        passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        passwordField.setPreferredSize(new Dimension(220, 32));
        passwordField.setMinimumSize(new Dimension(180, 32));
        passwordField.setToolTipText(LanguageManager.get("profile.password.tip"));
        mainPanel.add(passwordField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.weightx = 0.25;
        gbc.anchor = GridBagConstraints.WEST;

        confirmLabel = new JLabel(LanguageManager.get("profile.confirm.password") + ":");
        confirmLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        confirmLabel.setPreferredSize(new Dimension(100, 28));
        mainPanel.add(confirmLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.75;
        gbc.anchor = GridBagConstraints.CENTER;
        confirmPasswordField = new JPasswordField();
        confirmPasswordField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        confirmPasswordField.setPreferredSize(new Dimension(220, 32));
        confirmPasswordField.setMinimumSize(new Dimension(180, 32));
        mainPanel.add(confirmPasswordField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 7;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(20, 8, 5, 8);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 5));
        buttonPanel.setBackground(Color.WHITE);

        saveButton = new JButton(LanguageManager.get("profile.save"));
        saveButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        saveButton.setPreferredSize(new Dimension(130, 38));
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
        cancelButton.setPreferredSize(new Dimension(130, 38));
        cancelButton.setMinimumSize(new Dimension(110, 35));
        cancelButton.setFocusPainted(false);
        cancelButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        cancelButton.addActionListener(e -> dispose());
        buttonPanel.add(cancelButton);

        mainPanel.add(buttonPanel, gbc);

        add(mainPanel, BorderLayout.CENTER);
    }

    private String getInitialsAvatar() {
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

    private void loadUserData() {
        fullNameField.setText(currentUser.getFullName());
        phoneField.setText("");
        emailField.setText(currentUser.getEmail());
        loginField.setText(currentUser.getUsername());
        passwordField.setText("");
        confirmPasswordField.setText("");
    }

    private void changePhoto() {
        JOptionPane.showMessageDialog(
                this,
                LanguageManager.get("profile.photo.change.notice"),
                LanguageManager.get("profile.photo"),
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void saveProfile() {
        String fullName = fullNameField.getText().trim();
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());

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

        currentUser.setFullName(fullName);
        currentUser.setEmail(email);

        if (!password.isEmpty()) {
            currentUser.setPasswordHash(PasswordHasher.hashPassword(password));
        }

        profileUpdated = true;

        JOptionPane.showMessageDialog(
                this,
                LanguageManager.get("profile.save.success"),
                LanguageManager.get("profile.title"),
                JOptionPane.INFORMATION_MESSAGE
        );

        dispose();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                LanguageManager.get("profile.error.title"),
                JOptionPane.ERROR_MESSAGE
        );
    }

    public void updateLanguage() {
        setTitle(LanguageManager.get("profile.title"));

        if (fullNameLabel != null) fullNameLabel.setText(LanguageManager.get("profile.fullname") + ":");
        if (phoneLabel != null) phoneLabel.setText(LanguageManager.get("profile.phone") + ":");
        if (emailLabel != null) emailLabel.setText(LanguageManager.get("profile.email") + ":");
        if (loginLabel != null) loginLabel.setText(LanguageManager.get("profile.login") + ":");
        if (passwordLabel != null) passwordLabel.setText(LanguageManager.get("profile.new.password") + ":");
        if (confirmLabel != null) confirmLabel.setText(LanguageManager.get("profile.confirm.password") + ":");

        if (saveButton != null) saveButton.setText(LanguageManager.get("profile.save"));
        if (cancelButton != null) cancelButton.setText(LanguageManager.get("profile.cancel"));
        if (changePhotoButton != null) changePhotoButton.setText(LanguageManager.get("profile.change.photo"));

        if (passwordField != null) {
            passwordField.setToolTipText(LanguageManager.get("profile.password.tip"));
        }

        if (photoBorder != null) {
            photoBorder.setTitle(LanguageManager.get("profile.photo"));
            if (photoBorder.getTitle() != null) {
                SwingUtilities.updateComponentTreeUI(this);
            }
        }

        this.revalidate();
        this.repaint();
    }

    public boolean isProfileUpdated() {
        return profileUpdated;
    }
}