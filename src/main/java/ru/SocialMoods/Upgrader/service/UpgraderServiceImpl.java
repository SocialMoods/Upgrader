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

package ru.SocialMoods.Upgrader.service;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.entity.Entity;
import cn.nukkit.network.session.NetworkPlayerSession;
import lombok.extern.slf4j.Slf4j;
import ru.SocialMoods.Upgrader.UpgraderPlugin;
import ru.SocialMoods.Upgrader.Settings;
import ru.SocialMoods.Upgrader.dialogue.*;
import ru.SocialMoods.Upgrader.economy.EconomyProvider;
import ru.SocialMoods.Upgrader.form.BetInputForm;
import ru.SocialMoods.Upgrader.form.ChanceInputForm;
import ru.SocialMoods.Upgrader.repository.PlayerPreferences;
import ru.SocialMoods.Upgrader.repository.PreferenceRepository;
import ru.SocialMoods.Upgrader.service.UpgraderSession.Phase;
import ru.SocialMoods.Upgrader.utils.Cooldowns;
import ru.SocialMoods.Upgrader.utils.Language;
import ru.SocialMoods.Upgrader.utils.NumberFormatter;
import ru.SocialMoods.Upgrader.utils.result.OperationResult;
import ru.SocialMoods.Upgrader.utils.result.Result;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledThreadPoolExecutor;

@Slf4j
public class UpgraderServiceImpl implements UpgraderService {
    private static final int START_ARROW_INDEX = 912;
    private static final double ZONE_MARGIN_DEGREES = 2.0;
    private static final double DEGREES_PER_PERCENT = 3.6;

    private final PreferenceRepository repository;
    private final EconomyProvider economy;
    private final ArrowTable arrowTable;
    private final Map<UUID, UpgraderSession> sessions = new ConcurrentHashMap<>();
    private final SecureRandom random = new SecureRandom();
    private final ScheduledThreadPoolExecutor spinFrames = new ScheduledThreadPoolExecutor(1, task -> {
        Thread thread = new Thread(task, "Upgrader-spin");
        thread.setDaemon(true);
        return thread;
    });
    private Cooldowns cooldowns;

    public UpgraderServiceImpl(PreferenceRepository repository, EconomyProvider economy, ArrowTable arrowTable) {
        this.repository = repository;
        this.economy = economy;
        this.arrowTable = arrowTable;
        this.cooldowns = new Cooldowns(Settings.global().getCommandCooldown());
        this.spinFrames.setRemoveOnCancelPolicy(true);
    }

    @Override
    public Result<OperationResult> open(Player player) {
        if (!player.isOnline() || !player.isAlive()) return Result.failure(OperationResult.PLAYER_OFFLINE);
        if (player.isCreative()) {
            player.sendMessage(Language.get("upgrader-creative-mode"));
            return Result.failure(OperationResult.UNSUPPORTED_GAME_MODE);
        }
        if (!cooldowns.tryUse(player.getUniqueId())) return Result.failure(OperationResult.COOLDOWN);

        UUID playerId = player.getUniqueId();
        UpgraderSession existing = sessions.get(playerId);
        if (existing != null) {
            if (existing.getPhase() == Phase.IDLE || existing.getPhase() == Phase.RESULT) {
                sendIdle(player, existing);
            }
            return Result.success(OperationResult.SUCCESS);
        }

        UpgraderSession session = new UpgraderSession(Entity.entityCount++);
        sessions.put(playerId, session);
        repository.load(playerId).whenComplete((preferences, error) -> runSync(() -> {
            if (sessions.get(playerId) != session) return;
            if (!player.isOnline() || !player.isAlive() || player.isCreative()) {
                endSession(player, session);
                return;
            }
            if (error != null) {
                log.error("Failed to load preferences for {}", player.getName(), error);
                endSession(player, session);
                player.sendMessage(Language.get("generic-error"));
                return;
            }
            showNewSession(player, session, preferences);
        }));
        return Result.success(OperationResult.SUCCESS);
    }

    @Override
    public void reopen(Player player) {
        UpgraderSession session = player == null ? null : sessions.get(player.getUniqueId());
        if (session == null || !player.isOnline() || session.getPhase() != Phase.FORM) return;
        if (player.isCreative()) {
            close(player);
            player.sendMessage(Language.get("upgrader-creative-mode"));
            return;
        }
        sendIdle(player, session);
    }

    @Override
    public void handleDialogueResponse(Player player, long entityId, String scene, boolean closing, int index) {
        UpgraderSession session = sessions.get(player.getUniqueId());
        if (session == null || !player.isOnline() || session.getPhase() == Phase.FORM
                || session.getDialogueEntityId() != entityId) return;

        if (closing) {
            if (session.getPhase() != Phase.SPINNING && scene.equals(session.getCurrentScene())) {
                close(player);
            }
            return;
        }

        boolean closeButton = index == DialogueCodec.SLOT_CLOSE;
        if (closeButton && session.getPhase() == Phase.SPINNING && scene.equals(session.getPreviousScene())) {
            close(player);
            return;
        }
        if (!session.matchesScene(scene)) return;
        if (closeButton) close(player);
        else if (index >= 0 && index < DialogueCodec.SLOT_COUNT) handleAction(player, session, index);
    }

    @Override
    public void close(Player player) {
        UpgraderSession session = sessions.get(player.getUniqueId());
        if (session == null) return;
        stopAnimation(session);
        try {
            if (session.getPhase() != Phase.FORM) hideDialogue(player, session);
        } finally {
            endSession(player, session);
        }
    }

    @Override
    public void releaseSession(Player player) {
        UpgraderSession session = sessions.get(player.getUniqueId());
        if (session != null) endSession(player, session);
    }

    @Override
    public void shutdown() {
        try {
            for (Player player : Server.getInstance().getOnlinePlayers().values()) close(player);
        } finally {
            spinFrames.shutdownNow();
            sessions.clear();
        }
    }

    @Override
    public void reload() {
        UpgraderPlugin plugin = UpgraderPlugin.getInstance();
        plugin.reloadConfig();
        Settings.load(plugin);
        Language.init(plugin);
        this.cooldowns = new Cooldowns(Settings.global().getCommandCooldown());
    }

    @Override
    public long getRemainingCooldownSeconds(Player player) {
        return cooldowns.remainingSeconds(player.getUniqueId());
    }

    private void handleAction(Player player, UpgraderSession session, int index) {
        if (session.getPhase() == Phase.SPINNING) {
            if (!session.isSettled()) return;
            stopAnimation(session);
        }

        Settings settings = Settings.global();
        if (index >= 0 && index < settings.getBets().size()) {
            session.setBet(settings.getBets().get(index));
            session.setBetIndex(index);
            changed(player, session);
        } else if (index == DialogueCodec.SLOT_CUSTOM_BET) {
            openForm(player, session, true);
        } else if (index >= DialogueCodec.SLOT_MULTIPLIER_FIRST
                && index < DialogueCodec.SLOT_MULTIPLIER_FIRST + settings.getMultipliers().size()) {
            int multiplierIndex = index - DialogueCodec.SLOT_MULTIPLIER_FIRST;
            session.setMultiplierIndex(multiplierIndex);
            session.setChance(chanceFor(settings.getMultipliers().get(multiplierIndex)));
            changed(player, session);
        } else if (index == DialogueCodec.SLOT_CUSTOM_CHANCE) {
            openForm(player, session, false);
        } else if (index == DialogueCodec.SLOT_START) {
            start(player, session);
        } else if (index == DialogueCodec.SLOT_FAST) {
            session.setFast(!session.isFast());
            changed(player, session);
        } else {
            sendIdle(player, session);
        }
    }

    @Override
    public Result<OperationResult> setCustomBet(Player player, long amount) {
        UpgraderSession session = sessions.get(player.getUniqueId());
        if (session == null) return Result.failure(OperationResult.NOT_FOUND);
        Settings settings = Settings.global();
        if (amount < settings.getMinBet() || amount > settings.getMaxBet()) {
            return Result.failure(OperationResult.INVALID_ARGUMENT);
        }
        session.setBet(amount);
        session.setBetIndex(DialogueCodec.SLOT_CUSTOM_BET);
        persist(player, session);
        return Result.success(OperationResult.SUCCESS);
    }

    @Override
    public Result<OperationResult> setCustomChance(Player player, int chance) {
        UpgraderSession session = sessions.get(player.getUniqueId());
        if (session == null) return Result.failure(OperationResult.NOT_FOUND);
        if (chance < Settings.CHANCE_MIN || chance > Settings.CHANCE_MAX || chance % Settings.CHANCE_STEP != 0) {
            return Result.failure(OperationResult.INVALID_ARGUMENT);
        }
        session.setChance(chance);
        session.setMultiplierIndex(DialogueCodec.CUSTOM_MULTIPLIER_INDEX);
        persist(player, session);
        return Result.success(OperationResult.SUCCESS);
    }

    private void start(Player player, UpgraderSession session) {
        Settings settings = Settings.global();
        long bet = session.getBet();
        if (bet < settings.getMinBet() || bet > settings.getMaxBet()) {
            player.sendMessage(Language.get("upgrader-bet-limits",
                    NumberFormatter.format(settings.getMinBet()), NumberFormatter.format(settings.getMaxBet())));
            sendIdle(player, session);
            return;
        }
        if (economy.getMoney(player) < bet) {
            player.sendMessage(Language.get("generic-no-money"));
            sendIdle(player, session);
            return;
        }
        if (!economy.reduceMoney(player, bet)) {
            player.sendMessage(Language.get("generic-error"));
            sendIdle(player, session);
            return;
        }

        int chance = session.getChance();
        boolean win = random.nextInt(100) < chance;
        session.setPendingPayout(win ? payout(bet, chance) : 0);
        session.setSettled(false);
        session.setPhase(Phase.SPINNING);

        double half = chance * DEGREES_PER_PERCENT / 2.0;
        double angle = win
                ? 180.0 - half + ZONE_MARGIN_DEGREES + random.nextDouble() * (2 * half - 2 * ZONE_MARGIN_DEGREES)
                : 180.0 + half + ZONE_MARGIN_DEGREES + random.nextDouble() * (360.0 - 2 * half - 2 * ZONE_MARGIN_DEGREES);
        int target = arrowTable.indexFor(angle);
        int distance = settings.getSpinTurns() * DialogueCodec.ARROW_FRAMES
                + Math.floorMod(target - START_ARROW_INDEX, DialogueCodec.ARROW_FRAMES);

        boolean fast = session.isFast();
        UpgraderView base = view(player, session).toBuilder().screen(2).build();
        session.beginDialogue(2);
        NetworkPlayerSession network = player.getNetworkSession();
        int protocol = player.protocol;
        long entityId = session.getDialogueEntityId();
        SpinAnimation animation = new SpinAnimation(player, base, START_ARROW_INDEX, distance, win,
                fast ? settings.getFastSpinTicks() : settings.getSpinTicks(),
                fast ? Math.min(settings.getFadeTicks(), 4) : settings.getFadeTicks(),
                fast ? Math.min(settings.getGlowTicks(), 10) : settings.getGlowTicks(),
                () -> settle(player, session),
                () -> finish(session),
                error -> {
                    log.warn("Upgrader animation failed for {}", player.getName(), error);
                    close(player);
                    player.sendMessage(Language.get("generic-error"));
                },
                frame -> {
                    String scene = session.nextFrame();
                    DialogueSender.queueSpinFrame(network, protocol, entityId, scene, frame);
                    session.setCurrentScene(scene);
                },
                frame -> sendFrame(player, session, frame));
        session.setAnimation(animation);
        animation.start(spinFrames);
    }

    private long settle(Player player, UpgraderSession session) {
        if (!session.isSettled()) {
            session.setSettled(true);
            long payout = session.getPendingPayout();
            if (payout > 0 && !economy.addMoney(player, payout)) {
                log.error("Failed to pay {} coins to {}", payout, player.getName());
            }
            String amount = NumberFormatter.format(payout > 0 ? payout : session.getBet());
            player.sendMessage(Language.get(payout > 0 ? "upgrader-win" : "upgrader-lose", amount, session.getChance()));
        }
        return economy.getMoney(player);
    }

    private void finish(UpgraderSession session) {
        session.setAnimation(null);
        session.setPhase(Phase.RESULT);
    }

    private void showNewSession(Player player, UpgraderSession session, PlayerPreferences preferences) {
        Settings settings = Settings.global();

        int betIndex = preferences.getBetIndex();
        if (betIndex >= 0 && betIndex < settings.getBets().size()) {
            session.setBetIndex(betIndex);
            session.setBet(settings.getBets().get(betIndex));
        } else if (betIndex == DialogueCodec.SLOT_CUSTOM_BET
                && preferences.getBet() >= settings.getMinBet() && preferences.getBet() <= settings.getMaxBet()) {
            session.setBetIndex(betIndex);
            session.setBet(preferences.getBet());
        } else {
            session.setBetIndex(0);
            session.setBet(settings.getBets().get(0));
        }

        int multiplierIndex = preferences.getMultiplierIndex();
        int chance = preferences.getChance();
        if (multiplierIndex == DialogueCodec.CUSTOM_MULTIPLIER_INDEX && chance >= Settings.CHANCE_MIN
                && chance <= Settings.CHANCE_MAX && chance % Settings.CHANCE_STEP == 0) {
            session.setMultiplierIndex(multiplierIndex);
            session.setChance(chance);
        } else {
            int index = multiplierIndex >= 0 && multiplierIndex < settings.getMultipliers().size()
                    ? multiplierIndex : settings.getDefaultMultiplierIndex();
            session.setMultiplierIndex(index);
            session.setChance(chanceFor(settings.getMultipliers().get(index)));
        }
        session.setFast(preferences.isFast());

        if (!DialogueSender.spawnNpc(player, session.getDialogueEntityId(), view(player, session))) {
            endSession(player, session);
            player.sendMessage(Language.get("generic-error"));
            return;
        }
        session.setNpcSpawned(true);
        Server.getInstance().getScheduler().scheduleDelayedTask(UpgraderPlugin.getInstance(), () -> {
            if (sessions.get(player.getUniqueId()) != session) return;
            if (!player.isOnline() || !player.isAlive() || player.isCreative()) {
                endSession(player, session);
                return;
            }
            sendIdle(player, session);
        }, 2);
    }

    private void endSession(Player player, UpgraderSession session) {
        stopAnimation(session);
        if (!sessions.remove(player.getUniqueId(), session)) return;
        try {
            if (session.isNpcSpawned() && player.isOnline()) {
                DialogueSender.removeNpc(player, session.getDialogueEntityId());
            }
        } finally {
            if (!session.isSettled()) settle(player, session);
        }
    }

    private void stopAnimation(UpgraderSession session) {
        if (session.getAnimation() != null) {
            session.getAnimation().cancel();
            session.setAnimation(null);
        }
    }

    private void changed(Player player, UpgraderSession session) {
        persist(player, session);
        sendIdle(player, session);
    }

    private void openForm(Player player, UpgraderSession session, boolean bet) {
        session.setPhase(Phase.FORM);
        hideDialogue(player, session);
        runSync(() -> {
            if (!player.isOnline() || sessions.get(player.getUniqueId()) != session || session.getPhase() != Phase.FORM)
                return;
            Settings settings = Settings.global();
            if (bet) BetInputForm.sendTo(player, settings.getMinBet(), settings.getMaxBet(), session.getBet());
            else ChanceInputForm.sendTo(player, session.getChance());
        });
    }

    private void sendIdle(Player player, UpgraderSession session) {
        session.setPhase(Phase.IDLE);
        session.beginDialogue(1);
        if (!sendFrame(player, session, view(player, session))) {
            endSession(player, session);
            player.sendMessage(Language.get("generic-error"));
        }
    }

    private boolean sendFrame(Player player, UpgraderSession session, UpgraderView view) {
        String scene = session.nextFrame();
        if (!DialogueSender.open(player, session.getDialogueEntityId(), scene, view)) return false;
        session.setCurrentScene(scene);
        return true;
    }

    private void hideDialogue(Player player, UpgraderSession session) {
        String scene = session.getCurrentScene();
        if (scene == null) scene = session.getPreviousScene();
        if (scene != null) DialogueSender.close(player, session.getDialogueEntityId(), scene);
    }

    private UpgraderView view(Player player, UpgraderSession session) {
        Settings settings = Settings.global();
        return UpgraderView.builder()
                .screen(1)
                .balance(economy.getMoney(player))
                .payout(payout(session.getBet(), session.getChance()))
                .chance(session.getChance())
                .betIndex(session.getBetIndex())
                .multiplierIndex(session.getMultiplierIndex())
                .betCount(settings.getBets().size())
                .multiplierCount(settings.getMultipliers().size())
                .fast(session.isFast())
                .actionJson(DialogueCodec.actions(labels(session)))
                .build();
    }

    private List<String> labels(UpgraderSession session) {
        Settings settings = Settings.global();
        List<String> names = new ArrayList<>(DialogueCodec.SLOT_COUNT);
        for (int i = 0; i < Settings.BET_SLOTS; i++) {
            names.add(i < settings.getBets().size() ? NumberFormatter.format(settings.getBets().get(i)) : "");
        }
        names.add(session.getBetIndex() == DialogueCodec.SLOT_CUSTOM_BET
                ? NumberFormatter.format(session.getBet()) : Language.raw("upgrader-button-custom-bet"));
        for (int i = 0; i < Settings.MULTIPLIER_SLOTS; i++) {
            names.add(i < settings.getMultipliers().size()
                    ? Language.raw("upgrader-button-multiplier", NumberFormatter.decimal(settings.getMultipliers().get(i))) : "");
        }
        names.add(session.getMultiplierIndex() == DialogueCodec.CUSTOM_MULTIPLIER_INDEX
                ? Language.raw("upgrader-button-chance-value", session.getChance()) : Language.raw("upgrader-button-custom-chance"));
        names.add(Language.raw("upgrader-button-start"));
        names.add(DialogueCodec.BUTTON_CLOSE);
        names.add(DialogueCodec.BUTTON_FAST);
        return names;
    }

    private void persist(Player player, UpgraderSession session) {
        PlayerPreferences preferences = new PlayerPreferences(session.getBet(), session.getBetIndex(),
                session.getMultiplierIndex(), session.getChance(), session.isFast());
        repository.save(player.getUniqueId(), preferences).exceptionally(throwable -> {
            log.error("Failed to save preferences for {}", player.getName(), throwable);
            return false;
        });
    }

    private int chanceFor(double multiplier) {
        double raw = (100.0 - Settings.global().getHouseEdge()) / multiplier;
        int stepped = (int) (Math.round(raw / Settings.CHANCE_STEP) * Settings.CHANCE_STEP);
        return Math.max(Settings.CHANCE_MIN, Math.min(Settings.CHANCE_MAX, stepped));
    }

    private long payout(long bet, int chance) {
        return bet * (100 - Settings.global().getHouseEdge()) / chance;
    }

    private void runSync(Runnable runnable) {
        Server.getInstance().getScheduler().scheduleTask(UpgraderPlugin.getInstance(), runnable);
    }
}
