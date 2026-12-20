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

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

public class Cooldowns {
    private static final int CLEANUP_THRESHOLD = 256;

    private final long durationMillis;
    private final Map<UUID, Long> expirations = new ConcurrentHashMap<>();

    public Cooldowns(long durationMillis) {
        this.durationMillis = Math.max(0, durationMillis);
    }

    public boolean tryUse(UUID uuid) {
        long now = System.currentTimeMillis();
        if (expirations.size() > CLEANUP_THRESHOLD) expirations.values().removeIf(expiration -> expiration <= now);
        if (durationMillis == 0) return true;
        Long expiration = expirations.get(uuid);
        if (expiration != null && expiration > now) return false;
        expirations.put(uuid, now + durationMillis);
        return true;
    }

    public long remainingSeconds(UUID uuid) {
        Long expiration = expirations.get(uuid);
        if (expiration == null) return 0;
        long left = expiration - System.currentTimeMillis();
        return left <= 0 ? 0 : Math.max(1, TimeUnit.MILLISECONDS.toSeconds(left + 999));
    }
}
