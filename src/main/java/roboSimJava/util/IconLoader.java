package roboSimJava.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

/**
 * Утилита для загрузки иконок из ресурсов
 */
public class IconLoader {
    private static final Logger logger = LoggerFactory.getLogger(IconLoader.class);

    private static final Map<String, ImageIcon> iconCache = new HashMap<>();
    private static final int DEFAULT_ICON_SIZE = 24;

    /**
     * Загружает иконку с кэшированием
     */
    public static ImageIcon loadIcon(String name) {
        return loadIcon(name, DEFAULT_ICON_SIZE, DEFAULT_ICON_SIZE);
    }

    /**
     * Загружает иконку с указанным размером
     */
    public static ImageIcon loadIcon(String name, int width, int height) {
        String key = name + "_" + width + "x" + height;

        // Проверяем кэш
        if (iconCache.containsKey(key)) {
            return iconCache.get(key);
        }

        ImageIcon icon = null;

        // Пытаемся загрузить из ресурсов с разными путями
        String[] paths = {
                "/icons/" + name + ".png",
                "/icons/" + name + ".jpg",
                "/icons/" + name + ".gif",
                "/roboSimJava/resources/icons/" + name + ".png",
                "/roboSimJava/icons/" + name + ".png",
                "/resources/icons/" + name + ".png"
        };

        for (String path : paths) {
            logger.debug("Trying to load icon from: {}", path);
            try (InputStream input = IconLoader.class.getResourceAsStream(path)) {
                if (input != null) {
                    BufferedImage originalImage = ImageIO.read(input);
                    if (originalImage != null) {
                        Image scaledImage = originalImage.getScaledInstance(width, height, Image.SCALE_SMOOTH);
                        icon = new ImageIcon(scaledImage);
                        logger.info("✅ Loaded icon: {} from {}", name, path);
                        break;
                    }
                }
            } catch (IOException e) {
                logger.debug("Failed to load icon from {}: {}", path, e.getMessage());
            }
        }

        // Если иконка не найдена, создаем цветную заглушку
        if (icon == null) {
            logger.warn("❌ Icon not found: {}, creating fallback", name);
            icon = createFallbackIcon(name, width, height);
        }

        // Сохраняем в кэш
        iconCache.put(key, icon);
        return icon;
    }

    /**
     * Создает иконку-заглушку с цветным фоном и буквой
     */
    private static ImageIcon createFallbackIcon(String name, int width, int height) {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = image.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Цвет фона в зависимости от имени
        Color bgColor = getColorForName(name);
        g2d.setColor(bgColor);
        g2d.fillOval(0, 0, width, height);

        // Текст
        String text = getTextForName(name);
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Segoe UI", Font.BOLD, Math.max(width / 2, 10)));
        FontMetrics fm = g2d.getFontMetrics();
        int textWidth = fm.stringWidth(text);
        int textHeight = fm.getHeight();
        int x = (width - textWidth) / 2;
        int y = (height - textHeight) / 2 + fm.getAscent();
        g2d.drawString(text, x, y);

        g2d.dispose();
        return new ImageIcon(image);
    }

    private static Color getColorForName(String name) {
        switch (name) {
            case "dashboard": return new Color(52, 152, 219);
            case "tasks": return new Color(46, 204, 113);
            case "users": return new Color(155, 89, 182);
            case "reports": return new Color(231, 76, 60);
            case "settings": return new Color(241, 196, 15);
            case "team": return new Color(26, 188, 156);
            case "statistics": return new Color(52, 152, 219);
            case "mytasks": return new Color(46, 204, 113);
            case "execution": return new Color(155, 89, 182);
            case "deadlines": return new Color(231, 76, 60);
            case "personalstats": return new Color(241, 196, 15);
            case "profile": return new Color(52, 152, 219);
            case "logout": return new Color(231, 76, 60);
            case "login": return new Color(46, 204, 113);
            case "clear": return new Color(149, 165, 166);
            case "exit": return new Color(231, 76, 60);
            case "app_icon": return new Color(52, 152, 219);
            case "arrow": return new Color(52, 152, 219);
            default: return new Color(100, 100, 100);
        }
    }

    private static String getTextForName(String name) {
        switch (name) {
            case "dashboard": return "D";
            case "tasks": return "T";
            case "users": return "U";
            case "reports": return "R";
            case "settings": return "S";
            case "team": return "T";
            case "statistics": return "S";
            case "mytasks": return "M";
            case "execution": return "E";
            case "deadlines": return "D";
            case "personalstats": return "P";
            case "profile": return "P";
            case "logout": return "X";
            case "login": return "L";
            case "clear": return "C";
            case "exit": return "X";
            case "app_icon": return "TT";
            case "arrow": return "▶";
            default: return "?";
        }
    }

    /**
     * Загружает иконку для боковой панели
     */
    public static ImageIcon getSidebarIcon(String name) {
        return loadIcon(name, 24, 24);
    }

    /**
     * Загружает иконку для кнопок
     */
    public static ImageIcon getButtonIcon(String name) {
        return loadIcon(name, 20, 20);
    }

    /**
     * Загружает иконку для карточек
     */
    public static ImageIcon getCardIcon(String name) {
        return loadIcon(name, 32, 32);
    }
}