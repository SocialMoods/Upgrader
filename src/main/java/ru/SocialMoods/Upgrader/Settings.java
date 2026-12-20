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

package ru.SocialMoods.Upgrader;

import cn.nukkit.plugin.Plugin;
import cn.nukkit.utils.Config;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Getter
public class Settings {
    public static final int BET_SLOTS = 5;
    public static final int MULTIPLIER_SLOTS = 6;
    public static final int CHANCE_MIN = 5;
    public static final int CHANCE_MAX = 90;
    public static final int CHANCE_STEP = 5;
    private static final int TICKS_PER_SECOND = 20;

    private static volatile Settings instance;

    private final String language;
    private final boolean debug;
    private final long commandCooldown;
    private final long minBet;
    private final long maxBet;
    private final List<Long> bets;
    private final List<Double> multipliers;
    private final int defaultMultiplierIndex;
    private final int houseEdge;
    private final int spinTicks;
    private final int fastSpinTicks;
    private final int fadeTicks;
    private final int glowTicks;
    private final int spinTurns;

    private Settings(Plugin plugin) {
        Config config = plugin.getConfig();
        this.language = config.getString("language", "rus");
        this.debug = config.getBoolean("debug", false);
        this.commandCooldown = TimeUnit.SECONDS.toMillis(Math.max(0, config.getInt("command-cooldown", 2)));
        this.minBet = Math.max(1, config.getLong("min-bet", 10));
        this.maxBet = Math.max(this.minBet, config.getLong("max-bet", 1_000_000));
        this.bets = readBets(config);
        this.multipliers = readMultipliers(config);
        this.defaultMultiplierIndex = Math.max(0, Math.min(config.getInt("default-multiplier-index", 1), multipliers.size() - 1));
        this.houseEdge = Math.max(0, Math.min(config.getInt("house-edge", 10), 50));
        this.spinTicks = ticks(config.getDouble("animation.spin-seconds", 5.6), 10);
        this.fastSpinTicks = ticks(config.getDouble("animation.fast-spin-seconds", 1.2), 5);
        this.fadeTicks = ticks(config.getDouble("animation.fade-seconds", 0.4), 2);
        this.glowTicks = ticks(config.getDouble("animation.glow-seconds", 2.0), 0);
        this.spinTurns = Math.max(1, config.getInt("animation.spin-turns", 2));
    }

    public static void load(Plugin plugin) {
        instance = new Settings(plugin);
    }

    public static Settings global() {
        Settings current = instance;
        if (current == null) throw new IllegalStateException("Settings have not been loaded");
        return current;
    }

    private static int ticks(double seconds, int minimum) {
        return Math.max(minimum, (int) Math.round(seconds * TICKS_PER_SECOND));
    }

    private static List<Long> readBets(Config config) {
        List<Long> result = new ArrayList<>();
        List<?> raw = config.getList("bets");
        if (raw != null) {
            for (Object value : raw) {
                if (value instanceof Number number && number.longValue() > 0 && result.size() < BET_SLOTS) {
                    result.add(number.longValue());
                }
            }
        }
        if (result.isEmpty()) result.addAll(List.of(100L, 1000L, 5000L, 10000L, 50000L));
        return List.copyOf(result);
    }

    private static List<Double> readMultipliers(Config config) {
        List<Double> result = new ArrayList<>();
        List<?> raw = config.getList("multipliers");
        if (raw != null) {
            for (Object value : raw) {
                if (value instanceof Number number && number.doubleValue() > 1.0 && result.size() < MULTIPLIER_SLOTS) {
                    result.add(number.doubleValue());
                }
            }
        }
        if (result.isEmpty()) result.addAll(List.of(1.2, 1.5, 2.0, 3.0, 6.0, 18.0));
        return List.copyOf(result);
    }
}
