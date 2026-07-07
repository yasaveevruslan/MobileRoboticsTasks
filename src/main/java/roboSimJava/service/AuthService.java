package roboSimJava.service;

import roboSimJava.model.User;
import roboSimJava.model.enums.Role;
import roboSimJava.storage.UserStorage;
import roboSimJava.util.PasswordHasher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

/**
 * Сервис аутентификации с использованием UserStorage
 */
public class AuthService {
    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    /**
     * Аутентификация пользователя
     */
    public User login(String username, String password) throws AuthenticationException {
        if (username == null || username.trim().isEmpty()) {
            throw new AuthenticationException("Введите имя пользователя");
        }

        if (password == null || password.trim().isEmpty()) {
            throw new AuthenticationException("Введите пароль");
        }

        // Ищем пользователя в хранилище
        Optional<User> foundUser = UserStorage.getUserByUsername(username.trim());

        if (foundUser.isEmpty()) {
            logger.warn("Попытка входа с несуществующим логином: {}", username);
            throw new AuthenticationException("Неверное имя пользователя или пароль");
        }

        User user = foundUser.get();

        if (!user.isActive()) {
            logger.warn("Попытка входа отключенного пользователя: {}", username);
            throw new AuthenticationException("Пользователь отключен. Обратитесь к администратору.");
        }

        if (!PasswordHasher.verifyPassword(password, user.getPasswordHash())) {
            logger.warn("Неверный пароль для пользователя: {}", username);
            throw new AuthenticationException("Неверное имя пользователя или пароль");
        }

        logger.info("Успешный вход пользователя: {} ({})", username, user.getFullName());
        return user;
    }

    /**
     * Возвращает всех пользователей
     */
    public List<User> getAllUsers() {
        return UserStorage.getAllUsers();
    }

    /**
     * Возвращает пользователя по ID
     */
    public Optional<User> getUserById(int id) {
        return UserStorage.getUserById(id);
    }

    /**
     * Проверяет, является ли пользователь супер-админом
     */
    public boolean isSuperAdmin(User user) {
        return user != null && user.getRole() == Role.SUPER_ADMIN;
    }

    /**
     * Проверяет, является ли пользователь админом
     */
    public boolean isAdmin(User user) {
        return user != null && (user.getRole() == Role.ADMIN || user.getRole() == Role.SUPER_ADMIN);
    }
}