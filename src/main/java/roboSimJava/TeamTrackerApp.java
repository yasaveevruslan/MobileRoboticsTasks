package roboSimJava;

import com.formdev.flatlaf.FlatDarkLaf;
import roboSimJava.util.IconLoader;
import roboSimJava.util.LanguageManager;
import roboSimJava.util.ThemeManager;
import roboSimJava.view.auth.LoginFrame;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.net.URL;

public class TeamTrackerApp {
    private static final Logger logger = LoggerFactory.getLogger(TeamTrackerApp.class);

    public static void main(String[] args) {
        try {
            // ТЕСТ: Проверяем загрузку иконок
            testIcons();

            ThemeManager.loadTheme(ThemeManager.Theme.DARK);
            LanguageManager.getInstance().loadLanguage(LanguageManager.Language.RUSSIAN);

            UIManager.put("Button.arc", 10);
            UIManager.put("Component.arc", 10);
            UIManager.put("ProgressBar.arc", 10);
            UIManager.put("TextComponent.arc", 10);

        } catch (Exception e) {
            logger.warn("Could not set theme", e);
        }

        SwingUtilities.invokeLater(() -> {
            try {
                LoginFrame loginFrame = new LoginFrame();
                loginFrame.setVisible(true);
                logger.info("Application started successfully");
            } catch (Exception e) {
                logger.error("Error starting application", e);
                JOptionPane.showMessageDialog(null,
                        "Error starting application:\n" + e.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        });
    }

    /**
     * Тест загрузки иконок
     */
    private static void testIcons() {
        logger.info("===== TESTING ICON LOADING =====");

        String[] testIcons = {
                "dashboard", "tasks", "users", "reports", "settings",
                "logout", "login", "app_icon"
        };

        for (String name : testIcons) {
            // Проверяем наличие файла в classpath
            String path = "/icons/" + name + ".png";
            URL url = TeamTrackerApp.class.getResource(path);
            if (url != null) {
                logger.info("✅ Found icon file: {} at {}", name, url);
            } else {
                logger.warn("❌ Icon file not found: {}", path);
            }

            // Проверяем загрузку через IconLoader
            ImageIcon icon = IconLoader.loadIcon(name);
            if (icon != null && icon.getImage() != null) {
                logger.info("✅ Icon loaded successfully: {}", name);
            } else {
                logger.warn("❌ Icon load failed: {}", name);
            }
        }

        logger.info("===== END ICON TEST =====");
    }
}