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

package ru.SocialMoods.Upgrader.repository;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Slf4j
public class JsonPreferenceRepository implements PreferenceRepository {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Type MAP_TYPE = new TypeToken<LinkedHashMap<String, PlayerPreferences>>() {
    }.getType();

    private final File file;
    private final Map<String, PlayerPreferences> values = new ConcurrentHashMap<>();
    private final ExecutorService executor = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "upgrader-storage");
        thread.setDaemon(true);
        return thread;
    });

    public JsonPreferenceRepository(File dataFolder) {
        this.file = new File(dataFolder, "preferences.json");
        load();
    }

    private void load() {
        if (!file.exists()) return;
        try (FileReader reader = new FileReader(file)) {
            Map<String, PlayerPreferences> loaded = GSON.fromJson(reader, MAP_TYPE);
            if (loaded != null) values.putAll(loaded);
        } catch (Exception e) {
            log.error("Failed to read preferences from {}", file.getAbsolutePath(), e);
        }
    }

    private void persist() {
        try (FileWriter writer = new FileWriter(file)) {
            GSON.toJson(new LinkedHashMap<>(values), MAP_TYPE, writer);
        } catch (IOException e) {
            log.error("Failed to save preferences to {}", file.getAbsolutePath(), e);
        }
    }

    @Override
    public CompletableFuture<PlayerPreferences> load(UUID uuid) {
        return CompletableFuture.supplyAsync(() -> {
            PlayerPreferences stored = values.get(uuid.toString());
            return stored == null ? new PlayerPreferences() : new PlayerPreferences(
                    stored.getBet(), stored.getBetIndex(), stored.getMultiplierIndex(), stored.getChance(), stored.isFast());
        }, executor);
    }

    @Override
    public CompletableFuture<Boolean> save(UUID uuid, PlayerPreferences preferences) {
        return CompletableFuture.supplyAsync(() -> {
            values.put(uuid.toString(), preferences);
            persist();
            return true;
        }, executor);
    }

    @Override
    public void close() {
        executor.shutdown();
    }
}
