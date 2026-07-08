package roboSimJava.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.text.MessageFormat;
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.PropertyResourceBundle;
import java.util.ResourceBundle;

/**
 * Менеджер локализации для поддержки нескольких языков
 */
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
    private boolean isLoaded = false;

    private LanguageManager() {
        loadLanguage(currentLanguage);
    }

    public static LanguageManager getInstance() {
        if (instance == null) {
            instance = new LanguageManager();
        }
        return instance;
    }

    /**
     * Загружает язык с поддержкой UTF-8
     */
    public void loadLanguage(Language language) {
        try {
            currentLanguage = language;
            isLoaded = false;

            logger.info("Loading language: {}", language.getDisplayName());

            // Пробуем разные пути для загрузки
            String[] paths = {
                    "/messages/messages_" + language.getCode() + ".properties",
                    "/messages/messages.properties",
                    "/roboSimJava/resources/messages/messages_" + language.getCode() + ".properties",
                    "/roboSimJava/resources/messages/messages.properties"
            };

            InputStream input = null;
            String loadedPath = null;

            for (String path : paths) {
                input = LanguageManager.class.getResourceAsStream(path);
                if (input != null) {
                    loadedPath = path;
                    break;
                }
            }

            if (input != null) {
                resourceBundle = new PropertyResourceBundle(
                        new InputStreamReader(input, StandardCharsets.UTF_8)
                );
                isLoaded = true;
                logger.info("Language loaded: {} from {}", language.getDisplayName(), loadedPath);

                // Проверяем ключи
                testKeys();
            } else {
                logger.error("Resource file not found for language: {}", language.getCode());
                // Создаем пустой бандл для fallback
                resourceBundle = new PropertyResourceBundle(
                        new InputStreamReader(
                                LanguageManager.class.getResourceAsStream("/messages/messages_ru.properties"),
                                StandardCharsets.UTF_8
                        )
                );
                isLoaded = true;
                logger.info("Using fallback language: Russian");
            }

            updateAllWindows();

        } catch (Exception e) {
            logger.error("Error loading language: {}", language.getDisplayName(), e);
        }
    }

    /**
     * Тестирует наличие ключей
     */
    private void testKeys() {
        if (resourceBundle == null) return;

        String[] testKeys = {
                "feature.dashboard", "feature.tasks", "feature.users",
                "feature.reports", "feature.settings", "app.title"
        };

        for (String key : testKeys) {
            try {
                String value = resourceBundle.getString(key);
                logger.debug("Key '{}' = '{}'", key, value);
            } catch (MissingResourceException e) {
                logger.warn("Key '{}' NOT FOUND in bundle", key);
            }
        }
    }

    /**
     * Возвращает строку по ключу
     */
    public String getString(String key) {
        if (!isLoaded || resourceBundle == null) {
            logger.warn("Resource bundle not loaded, returning key: {}", key);
            return key;
        }

        try {
            if (resourceBundle.containsKey(key)) {
                String value = resourceBundle.getString(key);
                if (value != null && !value.isEmpty()) {
                    return value;
                }
            }
        } catch (MissingResourceException e) {
            logger.debug("Key not found: {}", key);
        }

        // Если ключ не найден, пробуем найти без префикса
        String fallbackKey = key;
        if (key.startsWith("feature.")) {
            fallbackKey = key.substring("feature.".length());
        }

        try {
            if (resourceBundle.containsKey(fallbackKey)) {
                String value = resourceBundle.getString(fallbackKey);
                if (value != null && !value.isEmpty()) {
                    return value;
                }
            }
        } catch (MissingResourceException e) {
            // Игнорируем
        }

        // Если ничего не найдено, возвращаем ключ
        logger.warn("Key not found in bundle: {}", key);
        return key;
    }

    /**
     * Возвращает строку по ключу с форматированием
     */
    public String getString(String key, Object... args) {
        String pattern = getString(key);
        try {
            return MessageFormat.format(pattern, args);
        } catch (Exception e) {
            logger.warn("Error formatting string for key: {}", key);
            return pattern;
        }
    }

    /**
     * Переключает язык по кругу
     */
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

    /**
     * Возвращает текущий язык
     */
    public Language getCurrentLanguage() {
        return currentLanguage;
    }

    /**
     * Возвращает массив названий языков для ComboBox
     */
    public String[] getLanguageNames() {
        Language[] languages = Language.values();
        String[] names = new String[languages.length];
        for (int i = 0; i < languages.length; i++) {
            names[i] = languages[i].getDisplayName();
        }
        return names;
    }

    /**
     * Возвращает язык по его отображаемому имени
     */
    public Language getLanguageByDisplayName(String displayName) {
        for (Language lang : Language.values()) {
            if (lang.getDisplayName().equals(displayName)) {
                return lang;
            }
        }
        return Language.RUSSIAN;
    }

    /**
     * Обновляет все открытые окна
     */
    private void updateAllWindows() {
        javax.swing.SwingUtilities.invokeLater(() -> {
            for (java.awt.Window window : java.awt.Window.getWindows()) {
                if (window.isVisible()) {
                    if (window instanceof roboSimJava.view.BaseFrame) {
                        ((roboSimJava.view.BaseFrame) window).updateLanguage();
                    } else if (window instanceof roboSimJava.view.auth.LoginFrame) {
                        ((roboSimJava.view.auth.LoginFrame) window).updateLanguage();
                    }
                    javax.swing.SwingUtilities.updateComponentTreeUI(window);
                    window.revalidate();
                    window.repaint();
                }
            }
        });
    }

    // Статические методы для удобства использования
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