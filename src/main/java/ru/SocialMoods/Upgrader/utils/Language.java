/*
 * _________               .__        .__   _____                    .___
 * /   _____/ ____   ____  |__|____   |  | /     \  ____   ____   __| _/______
 * \_____  \ /  _ \_/ ___\ |  \__  \  |  |/  \ /  \/  _ \ /  _ \ / __ |/  ___/
 * /        (  <_> )  \___|  |/ __ \_|  /    Y    (  <_> |  <_> ) /_/ |\___ \
 * /_______  /\____/ \___  >__(____  /____/\____|__  /\____/ \____/\____ /____  >
 *         \/            \/        \/              \/                    \/
 *
 * Created by SocialMoods · 2026
 * Telegram  @socialmoods
 * Discord   socialmoods
 */

package ru.SocialMoods.Upgrader.utils;

import cn.nukkit.plugin.Plugin;
import cn.nukkit.utils.Config;
import cn.nukkit.utils.TextFormat;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
public class Language {
    private static final String LEGACY_PREFIX = "[§d*§f] ";
    private static final Map<String, String> messages = new ConcurrentHashMap<>();
    @Getter
    private static String language = "rus";

    public static void init(Plugin plugin) {
        messages.clear();
        language = plugin.getConfig().getString("language", "rus").toLowerCase(Locale.ROOT);
        String path = "lang/" + language + ".yml";
        try (InputStream resource = plugin.getResource(path)) {
            if (resource != null) {
                Config defaults = new Config(Config.YAML);
                if (defaults.load(resource)) load("", defaults.getAll());
            }
        } catch (IOException e) {
            log.warn("Failed to load bundled translations from {}", path, e);
        }
        plugin.saveResource(path);
        Config config = new Config(plugin.getDataFolder() + "/" + path, Config.YAML);
        load("", config.getAll());
    }

    private static void load(String prefix, Map<String, Object> data) {
        for (Map.Entry<String, Object> entry : data.entrySet()) {
            String key = prefix.isEmpty() ? entry.getKey() : prefix + "." + entry.getKey();
            Object value = entry.getValue();
            if (value instanceof Map<?, ?> nested) {
                Map<String, Object> map = new LinkedHashMap<>();
                nested.forEach((k, v) -> map.put(String.valueOf(k), v));
                load(key, map);
            } else if (value instanceof String message) {
                messages.put(key, message);
            }
        }
    }

    public static String get(String key, Object... replacements) {
        return raw(key, replacements);
    }

    public static String raw(String key, Object... replacements) {
        String message = TextFormat.colorize(messages.getOrDefault(key, key));
        if (message.startsWith(LEGACY_PREFIX)) message = message.substring(LEGACY_PREFIX.length());
        for (int i = 0; i < replacements.length; i++) {
            message = message.replace("[" + i + "]", String.valueOf(replacements[i]));
        }
        return message;
    }

    public static boolean has(String key) {
        return messages.containsKey(key);
    }

}
