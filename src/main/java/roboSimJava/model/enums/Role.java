package roboSimJava.model.enums;

import roboSimJava.util.LanguageManager;

/**
 * Роли пользователей в системе с поддержкой локализации
 */
public enum Role {
    SUPER_ADMIN("role.superadmin"),
    ADMIN("role.admin"),
    USER("role.user");

    private final String localizationKey;

    Role(String localizationKey) {
        this.localizationKey = localizationKey;
    }

    public String getLocalizationKey() {
        return localizationKey;
    }

    /**
     * Возвращает локализованное название роли
     */
    public String getDisplayName() {
        return LanguageManager.get(localizationKey);
    }

    /**
     * Возвращает локализованное название роли с форматированием
     */
    public String getDisplayName(Object... args) {
        return LanguageManager.get(localizationKey, args);
    }

    @Override
    public String toString() {
        return getDisplayName();
    }
}