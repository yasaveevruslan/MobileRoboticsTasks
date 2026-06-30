package roboSimJava;

import roboSimJava.util.LanguageManager;
import roboSimJava.util.ThemeManager;
import roboSimJava.view.auth.LoginFrame;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;

public class TeamTrackerApp {
    private static final Logger logger = LoggerFactory.getLogger(TeamTrackerApp.class);

    public static void main(String[] args) {
        try {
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
}