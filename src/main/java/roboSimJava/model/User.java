package roboSimJava.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import roboSimJava.model.enums.Role;
import roboSimJava.util.LanguageManager;

/**
 * Модель пользователя с полным профилем
 */
public class User {
    private int id;
    private String username;
    private String passwordHash;
    private String fullName;
    private String email;
    private String phone;
    private Role role;
    private String department;
    private String departmentKey;
    private String photoPath;
    private boolean active;

    public User() {
        this.active = true;
        this.departmentKey = "";
    }

    public User(int id, String username, String passwordHash, String fullName,
                String email, Role role, String department) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
        this.department = department;
        this.departmentKey = generateDepartmentKey(department);
        this.phone = "";
        this.photoPath = "";
        this.active = true;
    }

    private String generateDepartmentKey(String department) {
        if (department == null || department.isEmpty()) {
            return "";
        }
        String key = department.toLowerCase().replace(" ", "_");
        return "department." + key;
    }

    // Getters и Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) {
        this.department = department;
        if (department != null && !department.isEmpty()) {
            this.departmentKey = generateDepartmentKey(department);
        } else {
            this.departmentKey = "";
        }
    }

    @JsonProperty("departmentKey")
    public String getDepartmentKey() { return departmentKey; }

    @JsonProperty("departmentKey")
    public void setDepartmentKey(String departmentKey) {
        this.departmentKey = departmentKey;
    }

    /**
     * Возвращает локализованное название отдела
     */
    @JsonIgnore
    public String getLocalizedDepartment() {
        // Проверяем, есть ли ключ
        if (departmentKey != null && !departmentKey.isEmpty()) {
            // Пробуем получить локализованное значение
            String localized = LanguageManager.get(departmentKey);

            // Выводим для отладки
            System.out.println("DEBUG: departmentKey=" + departmentKey + ", localized=" + localized);

            // Если локализованное значение не равно ключу и не пустое - возвращаем его
            if (!localized.equals(departmentKey) && !localized.isEmpty()) {
                return localized;
            }

            // Если локализация не найдена, пробуем найти по оригинальному названию
            if (department != null && !department.isEmpty()) {
                String fallbackKey = generateDepartmentKey(department);
                String fallbackLocalized = LanguageManager.get(fallbackKey);
                if (!fallbackLocalized.equals(fallbackKey) && !fallbackLocalized.isEmpty()) {
                    System.out.println("DEBUG: fallback localized=" + fallbackLocalized);
                    return fallbackLocalized;
                }
            }
        }

        // Если ключа нет или локализация не найдена
        System.out.println("DEBUG: returning original department=" + department);
        return department != null ? department : "";
    }

    public String getPhotoPath() { return photoPath; }
    public void setPhotoPath(String photoPath) { this.photoPath = photoPath; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    @Override
    public String toString() {
        return fullName + " (" + username + ")";
    }
}