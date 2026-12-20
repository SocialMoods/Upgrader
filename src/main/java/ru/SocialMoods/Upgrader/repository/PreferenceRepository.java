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

import ru.SocialMoods.Upgrader.UpgraderPlugin;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public interface PreferenceRepository {
    static PreferenceRepository getInstance() {
        return UpgraderPlugin.getInstance().getRepository();
    }

    CompletableFuture<PlayerPreferences> load(UUID uuid);

    CompletableFuture<Boolean> save(UUID uuid, PlayerPreferences preferences);

    default void close() {
    }
}
