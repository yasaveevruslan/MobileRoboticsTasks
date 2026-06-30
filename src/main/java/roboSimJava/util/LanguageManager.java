package roboSimJava.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.text.MessageFormat;
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.PropertyResourceBundle;
import java.util.ResourceBundle;

public class LanguageManager {
    private static final Logger logger = LoggerFactory.getLogger(LanguageManager.class);

    private static LanguageManager instance;

    public enum Language {
        RUSSIAN("Русский", new Locale("ru"), "ru"),
        ENGLISH("English", Locale.ENGLISH, "en"),
        GERMAN("Deutsch", Locale.GERMAN, "de");

        private final String displayName;
        private final Locale locale;
        private final String code;

        Language(String displayName, Locale locale, String code) {
            this.displayName = displayName;
            this.locale = locale;
            this.code = code;
        }

        public String getDisplayName() {
            return displayName;
        }

        public Locale getLocale() {
            return locale;
        }

        public String getCode() {
            return code;
        }
    }

    private Language currentLanguage = Language.RUSSIAN;
    private ResourceBundle resourceBundle;
    private static final String BASE_NAME = "messages.messages";

    private LanguageManager() {
        loadLanguage(currentLanguage);
    }

    public static LanguageManager getInstance() {
        if (instance == null) {
            instance = new LanguageManager();
        }
        return instance;
    }

    public void loadLanguage(Language language) {
        try {
            currentLanguage = language;

            String resourceName = BASE_NAME;
            if (!language.getCode().equals("ru")) {
                resourceName = BASE_NAME + "_" + language.getCode();
            }

            String path = "/" + resourceName.replace('.', '/') + ".properties";
            InputStream input = LanguageManager.class.getResourceAsStream(path);

            if (input != null) {
                resourceBundle = new PropertyResourceBundle(
                        new InputStreamReader(input, StandardCharsets.UTF_8)
                );
                logger.info("Language loaded: {}", language.getDisplayName());
            } else {

                InputStream fallbackInput = LanguageManager.class.getResourceAsStream("/messages/messages_ru.properties");
                if (fallbackInput != null) {
                    resourceBundle = new PropertyResourceBundle(
                            new InputStreamReader(fallbackInput, StandardCharsets.UTF_8)
                    );
                    currentLanguage = Language.RUSSIAN;
                    logger.info("Fallback to Russian language");
                }
            }

            updateAllWindows();

        } catch (Exception e) {
            logger.error("Error loading language: {}", language.getDisplayName(), e);
        }
    }

    public String getString(String key) {
        try {
            if (resourceBundle != null && resourceBundle.containsKey(key)) {
                return resourceBundle.getString(key);
            }
        } catch (MissingResourceException e) {
            logger.warn("Key not found: {}", key);
        }
        return key;
    }

    public String getString(String key, Object... args) {
        String pattern = getString(key);
        try {
            return MessageFormat.format(pattern, args);
        } catch (Exception e) {
            logger.warn("Error formatting string for key: {}", key);
            return pattern;
        }
    }

    public void toggleLanguage() {
        Language[] languages = Language.values();
        int currentIndex = -1;
        for (int i = 0; i < languages.length; i++) {
            if (languages[i] == currentLanguage) {
                currentIndex = i;
                break;
            }
        }
        int nextIndex = (currentIndex + 1) % languages.length;
        loadLanguage(languages[nextIndex]);
    }

    public Language getCurrentLanguage() {
        return currentLanguage;
    }

    public String[] getLanguageNames() {
        Language[] languages = Language.values();
        String[] names = new String[languages.length];
        for (int i = 0; i < languages.length; i++) {
            names[i] = languages[i].getDisplayName();
        }
        return names;
    }


    public Language getLanguageByDisplayName(String displayName) {
        for (Language lang : Language.values()) {
            if (lang.getDisplayName().equals(displayName)) {
                return lang;
            }
        }
        return Language.RUSSIAN;
    }

    private void updateAllWindows() {
        SwingUtilities.invokeLater(() -> {
            for (java.awt.Window window : java.awt.Window.getWindows()) {
                if (window.isVisible()) {
                    if (window instanceof javax.swing.JFrame) {
                        javax.swing.JFrame frame = (javax.swing.JFrame) window;
                        String title = frame.getTitle();
                        if (title != null && title.contains("TeamTracker")) {
                            if (frame instanceof roboSimJava.view.BaseFrame) {
                                ((roboSimJava.view.BaseFrame) frame).updateLanguage();
                            } else if (frame instanceof roboSimJava.view.auth.LoginFrame) {
                                ((roboSimJava.view.auth.LoginFrame) frame).updateLanguage();
                            }
                        }
                    }
                    javax.swing.SwingUtilities.updateComponentTreeUI(window);
                    window.revalidate();
                    window.repaint();
                }
            }
        });
    }

    public static String get(String key) {
        return getInstance().getString(key);
    }

    public static String get(String key, Object... args) {
        return getInstance().getString(key, args);
    }

    public static void toggle() {
        getInstance().toggleLanguage();
    }

    public static Language getCurrent() {
        return getInstance().getCurrentLanguage();
    }
}