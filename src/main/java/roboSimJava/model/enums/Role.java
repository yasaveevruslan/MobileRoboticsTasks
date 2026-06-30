package roboSimJava.model.enums;

import roboSimJava.util.LanguageManager;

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

    public String getDisplayName() {
        return LanguageManager.get(localizationKey);
    }

    public String getDisplayName(Object... args) {
        return LanguageManager.get(localizationKey, args);
    }

    @Override
    public String toString() {
        return getDisplayName();
    }
}