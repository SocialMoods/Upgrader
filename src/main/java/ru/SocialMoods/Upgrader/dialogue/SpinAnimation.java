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

package ru.SocialMoods.Upgrader.dialogue;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.scheduler.TaskHandler;
import ru.SocialMoods.Upgrader.UpgraderPlugin;

import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.function.LongSupplier;
import java.util.function.Predicate;

public class SpinAnimation implements Runnable {
    private static final double EASE_POWER = 3.0;
    private static final long FRAME_MILLIS = 40;
    private static final long FRAME_NANOS = TimeUnit.MILLISECONDS.toNanos(FRAME_MILLIS);
    private static final int RESULT_FRAME_INTERVAL = 2;

    private final Player player;
    private final UpgraderView base;
    private final int startIndex;
    private final int distance;
    private final boolean win;
    private final long spinNanos;
    private final int fadeTicks;
    private final int glowTicks;
    private final LongSupplier reveal;
    private final Runnable finish;
    private final Consumer<RuntimeException> failure;
    private final Consumer<UpgraderView> sendSpinFrame;
    private final Predicate<UpgraderView> sendFrame;

    private ScheduledFuture<?> spinTask;
    private TaskHandler handler;
    private UpgraderView revealed;
    private long startedAt;
    private long lastFrame = -1;
    private int startTick;
    private boolean cancelled;

    public SpinAnimation(Player player, UpgraderView base, int startIndex, int distance, boolean win,
                         int spinTicks, int fadeTicks, int glowTicks,
                         LongSupplier reveal, Runnable finish, Consumer<RuntimeException> failure,
                         Consumer<UpgraderView> sendSpinFrame, Predicate<UpgraderView> sendFrame) {
        this.player = player;
        this.base = base;
        this.startIndex = startIndex;
        this.distance = distance;
        this.win = win;
        this.spinNanos = TimeUnit.MILLISECONDS.toNanos(spinTicks * 50L);
        this.fadeTicks = fadeTicks;
        this.glowTicks = glowTicks;
        this.reveal = reveal;
        this.finish = finish;
        this.failure = failure;
        this.sendSpinFrame = sendSpinFrame;
        this.sendFrame = sendFrame;
    }

    private static void onServerThread(Runnable task) {
        Server.getInstance().getScheduler().scheduleTask(UpgraderPlugin.getInstance(), task);
    }

    private static int glowLevel(int step) {
        int phase = step % 32;
        return phase <= 16 ? 1 + phase : 1 + (32 - phase);
    }

    public synchronized void start(ScheduledExecutorService executor) {
        startedAt = System.nanoTime();
        spinTask = executor.scheduleAtFixedRate(this::spin, 0, FRAME_MILLIS, TimeUnit.MILLISECONDS);
    }

    private synchronized void spin() {
        if (cancelled) return;
        long elapsed = System.nanoTime() - startedAt;
        long frame = elapsed / FRAME_NANOS;
        if (frame == lastFrame && elapsed < spinNanos) return;
        lastFrame = frame;
        try {
            double progress = Math.min(1.0, (double) elapsed / spinNanos);
            long position = startIndex + Math.round(distance * (1.0 - Math.pow(1.0 - progress, EASE_POWER)));
            int arrow = Math.floorMod(position, DialogueCodec.ARROW_FRAMES);
            sendSpinFrame.accept(base.toBuilder().arrow(arrow).fade(DialogueCodec.FADE_MAX).spinCover(true).build());
            if (elapsed < spinNanos) return;
            spinTask.cancel(false);
            onServerThread(this::startResult);
        } catch (RuntimeException e) {
            spinTask.cancel(false);
            onServerThread(() -> {
                if (!cancelled) {
                    cancel();
                    failure.accept(e);
                }
            });
        }
    }

    private void startResult() {
        if (cancelled || !player.isOnline()) return;
        Server server = Server.getInstance();
        startTick = server.getTick();
        handler = server.getScheduler().scheduleDelayedRepeatingTask(
                UpgraderPlugin.getInstance(), this, RESULT_FRAME_INTERVAL, RESULT_FRAME_INTERVAL);
        run();
    }

    public synchronized void cancel() {
        cancelled = true;
        if (spinTask != null) spinTask.cancel(false);
        if (handler != null) handler.cancel();
    }

    @Override
    public void run() {
        if (cancelled) return;
        if (!player.isOnline()) {
            cancel();
            return;
        }
        try {
            advance(Math.max(1, Server.getInstance().getTick() - startTick));
        } catch (RuntimeException e) {
            cancel();
            failure.accept(e);
        }
    }

    private void advance(int fadeStep) {
        if (revealed == null) {
            revealed = base.toBuilder().balance(reveal.getAsLong()).win(win).spinCover(false)
                    .arrow(finalArrow()).result(DialogueCodec.FADE_MAX).build();
        }
        if (fadeStep <= fadeTicks) {
            int fade = Math.round((float) DialogueCodec.FADE_MAX * (fadeTicks - fadeStep) / fadeTicks);
            send(revealed.toBuilder().fade(fade).result(DialogueCodec.FADE_MAX - fade).build());
            return;
        }
        int glowStep = fadeStep - fadeTicks;
        if (win && glowStep <= glowTicks) {
            send(revealed.toBuilder().glow(glowLevel(glowStep)).build());
            return;
        }
        send(revealed);
        cancel();
        finish.run();
    }

    private int finalArrow() {
        return (int) ((startIndex + (long) distance) % DialogueCodec.ARROW_FRAMES);
    }

    private void send(UpgraderView view) {
        if (!sendFrame.test(view)) {
            throw new IllegalStateException("The server rejected the NPCDialoguePacket for an animation frame");
        }
    }
}
