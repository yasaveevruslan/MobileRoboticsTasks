package roboSimJava.service;

import roboSimJava.model.User;
import roboSimJava.model.enums.Role;
import roboSimJava.util.PasswordHasher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AuthService {
    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    private static final List<User> users = new ArrayList<>();

    static {
        initializeTestUsers();
    }

    private static void initializeTestUsers() {

        User superAdmin = new User(
                1,
                "superadmin",
                PasswordHasher.hashPassword("admin123"),
                "Иван Иванов",
                "superadmin@teamtracker.com",
                Role.SUPER_ADMIN,
                "Управление"
        );
        users.add(superAdmin);

        User admin = new User(
                2,
                "admin",
                PasswordHasher.hashPassword("admin123"),
                "Петр Петров",
                "admin@teamtracker.com",
                Role.ADMIN,
                "Разработка"
        );
        users.add(admin);

        User user = new User(
                3,
                "user",
                PasswordHasher.hashPassword("user123"),
                "Сергей Сергеев",
                "user@teamtracker.com",
                Role.USER,
                "Тестирование"
        );
        users.add(user);

        logger.info("Инициализировано {} тестовых пользователей", users.size());
    }

    public User login(String username, String password) throws AuthenticationException {
        if (username == null || username.trim().isEmpty()) {
            throw new AuthenticationException("Введите имя пользователя");
        }

        if (password == null || password.trim().isEmpty()) {
            throw new AuthenticationException("Введите пароль");
        }

        Optional<User> foundUser = users.stream()
                .filter(u -> u.getUsername().equalsIgnoreCase(username.trim()))
                .findFirst();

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

        logger.info("Успешный вход пользователя: {} ({}), роль: {}",
                username, user.getFullName(), user.getRole().getDisplayName());

        return user;
    }

    public List<User> getAllUsers() {
        return new ArrayList<>(users);
    }

    public Optional<User> getUserById(int id) {
        return users.stream().filter(u -> u.getId() == id).findFirst();
    }

    public boolean isSuperAdmin(User user) {
        return user != null && user.getRole() == Role.SUPER_ADMIN;
    }

    public boolean isAdmin(User user) {
        return user != null && (user.getRole() == Role.ADMIN || user.getRole() == Role.SUPER_ADMIN);
    }
}