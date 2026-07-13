package roboSimJava.util;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLightLaf;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.awt.*;
import java.io.InputStream;
import java.util.Properties;

/**
 * Менеджер тем для всего приложения
 */
public class ThemeManager {
    private static final Logger logger = LoggerFactory.getLogger(ThemeManager.class);

    public enum Theme {
        DARK("Темная", "/themes/dark.theme.properties"),
        LIGHT("Светлая", "/themes/light.theme.properties");

        private final String displayName;
        private final String resourcePath;

        Theme(String displayName, String resourcePath) {
            this.displayName = displayName;
            this.resourcePath = resourcePath;
        }

        public String getDisplayName() {
            return displayName;
        }

        public String getResourcePath() {
            return resourcePath;
        }
    }

    private static Theme currentTheme = Theme.DARK;
    private static Properties themeProperties = new Properties();

    // Основные цвета для кастомных компонентов
    public static Color HEADER_BG_DARK = new Color(45, 27, 61);
    public static Color HEADER_BG_LIGHT = new Color(108, 92, 231);
    public static Color SIDEBAR_BG_DARK = new Color(26, 16, 37);
    public static Color SIDEBAR_BG_LIGHT = new Color(245, 245, 250);
    public static Color CONTENT_BG_DARK = new Color(35, 35, 45);
    public static Color CONTENT_BG_LIGHT = new Color(245, 245, 250);

    static {
        loadTheme(currentTheme);
    }

    public static void loadTheme(Theme theme) {
        try {
            currentTheme = theme;

            try (InputStream input = ThemeManager.class.getResourceAsStream(theme.getResourcePath())) {
                if (input != null) {
                    themeProperties.load(input);
                }
            }

            applyFlatLafTheme(theme);
            updateAllWindows();

            logger.info("Theme loaded: {}", theme.getDisplayName());

        } catch (Exception e) {
            logger.error("Error loading theme: {}", theme.getDisplayName(), e);
        }
    }

    private static void applyFlatLafTheme(Theme theme) throws Exception {
        if (theme == Theme.DARK) {
            UIManager.setLookAndFeel(new FlatDarkLaf());
        } else {
            UIManager.setLookAndFeel(new FlatLightLaf());
        }

        UIManager.put("Button.arc", 10);
        UIManager.put("Component.arc", 10);
        UIManager.put("ProgressBar.arc", 10);
        UIManager.put("TextComponent.arc", 10);
    }

    public static void toggleTheme() {
        if (currentTheme == Theme.DARK) {
            loadTheme(Theme.LIGHT);
        } else {
            loadTheme(Theme.DARK);
        }
    }

    public static void updateAllWindows() {
        SwingUtilities.invokeLater(() -> {
            for (Window window : Window.getWindows()) {
                if (window.isVisible()) {
                    SwingUtilities.updateComponentTreeUI(window);

                    if (window instanceof roboSimJava.view.BaseFrame) {
                        ((roboSimJava.view.BaseFrame) window).updateThemeColors();
                    }

                    window.revalidate();
                    window.repaint();
                }
            }
        });
    }

    public static Color getHeaderBackground() {
        return currentTheme == Theme.DARK ? HEADER_BG_DARK : HEADER_BG_LIGHT;
    }

    public static Color getSidebarBackground() {
        return currentTheme == Theme.DARK ? SIDEBAR_BG_DARK : SIDEBAR_BG_LIGHT;
    }

    public static Color getContentBackground() {
        return currentTheme == Theme.DARK ? CONTENT_BG_DARK : CONTENT_BG_LIGHT;
    }

    public static Theme getCurrentTheme() {
        return currentTheme;
    }

    public static String getString(String key, String defaultValue) {
        return themeProperties.getProperty(key, defaultValue);
    }

    public static int getInt(String key, int defaultValue) {
        try {
            String value = themeProperties.getProperty(key);
            if (value != null) {
                return Integer.parseInt(value);
            }
        } catch (NumberFormatException e) {
            logger.warn("Invalid integer value for key: {}", key);
        }
        return defaultValue;
    }

    public static Font getFont(int size) {
        String family = getString("fontFamily", "Segoe UI");
        return new Font(family, Font.PLAIN, size);
    }

    public static Font getFont(int style, int size) {
        String family = getString("fontFamily", "Segoe UI");
        return new Font(family, style, size);
    }
}