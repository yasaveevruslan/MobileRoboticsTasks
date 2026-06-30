package roboSimJava.util;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLightLaf;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.awt.*;
import java.io.InputStream;
import java.util.Properties;

public class ThemeManager {
    private static final Logger logger = LoggerFactory.getLogger(ThemeManager.class);

    public enum Theme {
        DARK("Dark", "/themes/dark.theme.properties"),
        LIGHT("Light", "/themes/light.theme.properties");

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

    public static void loadTheme(Theme theme) {
        try (InputStream input = ThemeManager.class.getResourceAsStream(theme.getResourcePath())) {
            if (input == null) {
                logger.error("Theme file not found: {}", theme.getResourcePath());
                return;
            }

            themeProperties.load(input);
            currentTheme = theme;
            applyThemeToUI(theme);

            logger.info("Theme loaded: {}", theme.getDisplayName());

        } catch (Exception e) {
            logger.error("Error loading theme: {}", theme.getDisplayName(), e);
        }
    }

    private static void applyThemeToUI(Theme theme) {
        try {
            if (theme == Theme.DARK) {
                UIManager.setLookAndFeel(new FlatDarkLaf());
            } else {
                UIManager.setLookAndFeel(new FlatLightLaf());
            }

            UIManager.put("Button.arc", getInt("borderRadius", 10));
            UIManager.put("Component.arc", getInt("borderRadius", 10));
            UIManager.put("ProgressBar.arc", getInt("borderRadius", 10));
            UIManager.put("TextComponent.arc", getInt("borderRadius", 10));

            for (Window window : Window.getWindows()) {
                SwingUtilities.updateComponentTreeUI(window);
                window.repaint();
            }

        } catch (Exception e) {
            logger.error("Error applying theme", e);
        }
    }

    public static void toggleTheme() {
        if (currentTheme == Theme.DARK) {
            loadTheme(Theme.LIGHT);
        } else {
            loadTheme(Theme.DARK);
        }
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

    public static Color getColor(String key, Color defaultColor) {
        String hex = themeProperties.getProperty(key);
        if (hex != null && !hex.isEmpty()) {
            try {
                return Color.decode(hex);
            } catch (NumberFormatException e) {
                logger.warn("Invalid color value for key: {}", key);
            }
        }
        return defaultColor;
    }

    public static String getColorHex(String key, String defaultHex) {
        return themeProperties.getProperty(key, defaultHex);
    }

    public static Font getFont(String key) {
        String family = getString("fontFamily", "Segoe UI");
        int size = getInt("fontSize", 14);
        return new Font(family, Font.PLAIN, size);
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