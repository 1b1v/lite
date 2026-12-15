package com.almarel.orion.framework.message;

import com.google.inject.Inject;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class MessageManager {

    private static final String CHAT_PREFIX_KEY = "chat.prefix";

    private final JavaPlugin plugin;
    private final Map<String, String> messages = new HashMap<>();
    private String chatPrefix = "";
    private final Map<String, List<String>> listMessages = new HashMap<>();

    private static final String[] RESOURCE_FILES = {
            "lang/chat.yml"
    };

    @Inject
    public MessageManager(JavaPlugin plugin) {
        this.plugin = plugin;
        load();
    }

    public void load() {
        messages.clear();
        listMessages.clear();
        chatPrefix = "";

        for (String path : RESOURCE_FILES) {
            YamlConfiguration internalConf = loadDefaultConfig(path);
            if (internalConf == null) {
                plugin.getLogger().warning("Could not find internal resource: " + path);
                continue;
            }

            parseConfig(internalConf);
        }

        String configuredPrefix = messages.remove(CHAT_PREFIX_KEY);
        if (configuredPrefix == null) {
            plugin.getLogger().warning("Missing " + CHAT_PREFIX_KEY + " in lang resources; chat prefix is disabled.");
        } else {
            chatPrefix = configuredPrefix;
        }
    }

    private YamlConfiguration loadDefaultConfig(String path) {
        InputStream stream = plugin.getResource(path);
        if (stream == null) return null;

        try (InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            return YamlConfiguration.loadConfiguration(reader);
        } catch (IOException e) {
            plugin.getLogger().severe("Could not load default resource " + path + ": " + e.getMessage());
            return null;
        }
    }

    private void parseConfig(FileConfiguration conf) {
        for (String key : conf.getKeys(true)) {
            if (conf.isString(key)) {
                messages.put(key, color(conf.getString(key)));
            } else if (conf.isList(key)) {
                List<String> rawList = conf.getStringList(key);
                List<String> coloredList = new ArrayList<>();
                for (String s : rawList) coloredList.add(color(s));
                listMessages.put(key, coloredList);
            }
        }
    }

    // --- Sending Logic ---

    public void send(CommandSender sender, OrionMessage message, Object... args) {
        if (sender == null) return;
        sender.sendMessage(render(message, args));
    }

    /** Отправляет уже legacy-форматированный текст в чат с общим префиксом, без Type-цвета. */
    public void sendChat(CommandSender sender, String text) {
        if (sender == null || text == null) return;
        sender.sendMessage(chatPrefix + text);
    }

    /** Отправляет Adventure-сообщение в чат, сохраняя его стили и интерактивные события. */
    public void sendChat(CommandSender sender, Component message) {
        if (sender == null || message == null) return;
        sender.sendMessage(withChatPrefix(message));
    }

    /** Добавляет общий chat-префикс к Adventure-компоненту без сериализации содержимого. */
    public Component withChatPrefix(Component message) {
        return withChatPrefix(chatPrefix, message);
    }

    static Component withChatPrefix(String prefix, Component message) {
        if (message == null) return Component.empty();
        return LegacyComponentSerializer.legacySection().deserialize(prefix).append(message);
    }

    /**
     * Отправка игроку по UUID с перебросом на главный поток.
     *
     * <p>Нужна тем, кто считает в async (Recolor Apply, разрешение быстрой палитры): писать
     * в чат из чужого потока нельзя, а держать в домене свой {@code TaskRunner} ради одной
     * строки — лишняя зависимость. Если игрок вышел, сообщение просто не уходит.</p>
     */
    public void sendAsync(UUID playerId, OrionMessage message, Object... args) {
        if (playerId == null) return;
        String text = render(message, args);
        Bukkit.getScheduler().runTask(plugin, () -> {
            Player player = Bukkit.getPlayer(playerId);
            if (player != null && player.isOnline()) {
                player.sendMessage(text);
            }
        });
    }

    /** Подставляет аргументы {@code {0}}…{@code {n}} и красит по типу сообщения. */
    private String render(OrionMessage message, Object... args) {
        String rawText = get(message.getKey());
        if (args != null) {
            for (int i = 0; i < args.length; i++) {
                String val = args[i] == null ? "null" : String.valueOf(args[i]);
                rawText = rawText.replace("{" + i + "}", val);
            }
        }
        return colorizeByType(rawText, message.getType());
    }

    private String colorizeByType(String text, OrionMessage.Type type) {
        String baseColor;
        boolean usePrefix = true;

        switch (type) {
            case ERROR -> baseColor = "§c";
            case SUCCESS, INFO -> baseColor = "§7";
            default -> {
                baseColor = "";
                usePrefix = false;
            }
        }

        String result = baseColor + text;
        if (usePrefix) result = chatPrefix + result;
        return result;
    }

    // --- Getters ---

    public String get(String key) {
        return messages.getOrDefault(key, "§cMessage not found: " + key);
    }

    @Deprecated
    public String get(String key, Object... args) {
        String msg = get(key);
        if (args == null || args.length == 0) return msg;
        for (int i = 0; i < args.length; i++) {
            msg = msg.replace("{" + i + "}", String.valueOf(args[i]));
        }
        return msg;
    }

    public List<String> getList(String key) {
        return listMessages.getOrDefault(key, new ArrayList<>());
    }

    public String get(OrionMessage message) { return get(message.getKey()); }
    public List<String> getList(OrionMessage message) { return getList(message.getKey()); }

    @Deprecated
    public void sendMessage(CommandSender sender, String key) { if (sender != null) sender.sendMessage(get(key)); }
    @Deprecated
    public void sendMessage(CommandSender sender, String key, Object... args) { if (sender != null) sender.sendMessage(get(key, args)); }

    private String color(String text) {
        return translateLegacyColors(text);
    }

    /** Переводит legacy-коды, включая hex-запись {@code &x&R&R&G&G&B&B}. */
    static String translateLegacyColors(String text) {
        if (text == null) return null;
        return ChatColor.translateAlternateColorCodes('&', translateHexColorCodes(text));
    }

    private static String translateHexColorCodes(String text) {
        StringBuilder translated = new StringBuilder(text.length());
        for (int i = 0; i < text.length();) {
            if (text.charAt(i) == '&' && i + 13 < text.length()
                    && (text.charAt(i + 1) == 'x' || text.charAt(i + 1) == 'X')) {
                boolean validHexColor = true;
                for (int digit = 0; digit < 6; digit++) {
                    int codeIndex = i + 2 + digit * 2;
                    if (text.charAt(codeIndex) != '&'
                            || Character.digit(text.charAt(codeIndex + 1), 16) < 0) {
                        validHexColor = false;
                        break;
                    }
                }
                if (validHexColor) {
                    translated.append('§').append('x');
                    for (int digit = 0; digit < 6; digit++) {
                        translated.append('§').append(text.charAt(i + 3 + digit * 2));
                    }
                    i += 14;
                    continue;
                }
            }
            translated.append(text.charAt(i++));
        }
        return translated.toString();
    }

    public String get(OrionMessage message, Object... args) {
        return get(message.getKey(), args);
    }
}