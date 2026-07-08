package roboSimJava.storage;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import roboSimJava.model.User;
import roboSimJava.model.enums.Role;
import roboSimJava.util.PasswordHasher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Хранилище пользователей с сохранением в JSON файл
 */
public class UserStorage {
    private static final Logger logger = LoggerFactory.getLogger(UserStorage.class);
    private static final String STORAGE_DIR = "data";
    private static final String USERS_FILE = STORAGE_DIR + File.separator + "users.json";
    private static final String PHOTOS_DIR = STORAGE_DIR + File.separator + "photos";

    private static final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .enable(SerializationFeature.INDENT_OUTPUT);

    private static List<User> users = new ArrayList<>();

    static {
        createDirectories();
        loadUsers();
    }

    private static void createDirectories() {
        try {
            Path dataDir = Paths.get(STORAGE_DIR);
            if (!Files.exists(dataDir)) {
                Files.createDirectories(dataDir);
                logger.info("Created data directory: {}", STORAGE_DIR);
            }

            Path photosDir = Paths.get(PHOTOS_DIR);
            if (!Files.exists(photosDir)) {
                Files.createDirectories(photosDir);
                logger.info("Created photos directory: {}", PHOTOS_DIR);
            }
        } catch (IOException e) {
            logger.error("Error creating directories", e);
        }
    }

    private static void loadUsers() {
        File file = new File(USERS_FILE);
        if (file.exists()) {
            try {
                List<User> loadedUsers = objectMapper.readValue(file, new TypeReference<List<User>>() {});
                users = loadedUsers;
                logger.info("Loaded {} users from storage", users.size());

                // Выводим информацию о загруженных пользователях для отладки
                for (User user : users) {
                    logger.info("Loaded - User: {}, Department: {}, DepartmentKey: {}",
                            user.getUsername(), user.getDepartment(), user.getDepartmentKey());
                }
            } catch (IOException e) {
                logger.error("Error loading users from file", e);
                createDefaultUsers();
                saveUsers();
            }
        } else {
            createDefaultUsers();
            saveUsers();
        }
    }

    private static void createDefaultUsers() {
        users.clear();

        // Супер-администратор
        User superAdmin = new User(
                1,
                "superadmin",
                PasswordHasher.hashPassword("admin123"),
                "Иван Иванов",
                "superadmin@teamtracker.com",
                Role.SUPER_ADMIN,
                "Управление"
        );
        // Явно устанавливаем ключ для отдела
        superAdmin.setDepartmentKey("department.management");
        users.add(superAdmin);

        // Администратор
        User admin = new User(
                2,
                "admin",
                PasswordHasher.hashPassword("admin123"),
                "Петр Петров",
                "admin@teamtracker.com",
                Role.ADMIN,
                "Разработка"
        );
        admin.setDepartmentKey("department.development");
        users.add(admin);

        // Пользователь
        User user = new User(
                3,
                "user",
                PasswordHasher.hashPassword("user123"),
                "Сергей Сергеев",
                "user@teamtracker.com",
                Role.USER,
                "Тестирование"
        );
        user.setDepartmentKey("department.testing");
        users.add(user);

        logger.info("Created default users");

        // Выводим информацию о созданных пользователях для отладки
        for (User u : users) {
            logger.info("Created - User: {}, Department: {}, DepartmentKey: {}",
                    u.getUsername(), u.getDepartment(), u.getDepartmentKey());
        }
    }

    public static void saveUsers() {
        try {
            File file = new File(USERS_FILE);
            objectMapper.writeValue(file, users);
            logger.info("Saved {} users to storage", users.size());

            // Выводим сохраненные данные для отладки
            for (User user : users) {
                logger.info("Saved - User: {}, Department: {}, DepartmentKey: {}",
                        user.getUsername(), user.getDepartment(), user.getDepartmentKey());
            }
        } catch (IOException e) {
            logger.error("Error saving users to file", e);
        }
    }

    public static List<User> getAllUsers() {
        return new ArrayList<>(users);
    }

    public static Optional<User> getUserById(int id) {
        return users.stream().filter(u -> u.getId() == id).findFirst();
    }

    public static Optional<User> getUserByUsername(String username) {
        return users.stream()
                .filter(u -> u.getUsername().equalsIgnoreCase(username))
                .findFirst();
    }

    public static void saveUser(User user) {
        Optional<User> existing = getUserById(user.getId());
        if (existing.isPresent()) {
            int index = users.indexOf(existing.get());
            users.set(index, user);
        } else {
            users.add(user);
        }
        saveUsers();
    }

    public static String saveUserPhoto(int userId, byte[] imageData, String fileExtension) {
        try {
            String fileName = "user_" + userId + "." + fileExtension;
            Path photoPath = Paths.get(PHOTOS_DIR, fileName);
            Files.write(photoPath, imageData);
            logger.info("Saved photo for user {}: {}", userId, fileName);
            return photoPath.toString();
        } catch (IOException e) {
            logger.error("Error saving photo for user {}", userId, e);
            return null;
        }
    }

    public static byte[] loadUserPhoto(String photoPath) {
        try {
            if (photoPath != null && !photoPath.isEmpty()) {
                File file = new File(photoPath);
                if (file.exists()) {
                    return Files.readAllBytes(file.toPath());
                }
            }
        } catch (IOException e) {
            logger.error("Error loading photo: {}", photoPath, e);
        }
        return null;
    }

    public static boolean deleteUserPhoto(String photoPath) {
        try {
            if (photoPath != null && !photoPath.isEmpty()) {
                File file = new File(photoPath);
                if (file.exists()) {
                    return file.delete();
                }
            }
        } catch (Exception e) {
            logger.error("Error deleting photo: {}", photoPath, e);
        }
        return false;
    }

    public static void updateUser(User updatedUser) {
        Optional<User> existing = getUserById(updatedUser.getId());
        if (existing.isPresent()) {
            User user = existing.get();
            user.setFullName(updatedUser.getFullName());
            user.setEmail(updatedUser.getEmail());
            user.setPhone(updatedUser.getPhone());
            user.setDepartment(updatedUser.getDepartment());
            user.setDepartmentKey(updatedUser.getDepartmentKey());
            user.setPhotoPath(updatedUser.getPhotoPath());
            if (updatedUser.getPasswordHash() != null && !updatedUser.getPasswordHash().isEmpty()) {
                user.setPasswordHash(updatedUser.getPasswordHash());
            }

            logger.info("Updated user: {}, Department: {}, DepartmentKey: {}",
                    user.getUsername(), user.getDepartment(), user.getDepartmentKey());

            saveUsers();
        }
    }

    public static boolean userExists(String username) {
        return users.stream().anyMatch(u -> u.getUsername().equalsIgnoreCase(username));
    }
}