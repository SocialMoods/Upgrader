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

import lombok.Getter;
import lombok.Setter;
import ru.SocialMoods.Upgrader.dialogue.DialogueCodec;
import ru.SocialMoods.Upgrader.dialogue.SpinAnimation;

@Getter
@Setter
public class UpgraderSession {

    private static long dialogueSequence;
    private Phase phase = Phase.OPENING;
    private final long dialogueEntityId;
    private boolean npcSpawned;
    private long bet;
    private int betIndex;
    private int multiplierIndex;
    private int chance;
    private boolean fast;
    private long pendingPayout;
    private boolean settled = true;
    private SpinAnimation animation;
    private String scenePrefix;
    private volatile String currentScene;
    private String previousScene;
    private volatile int frame;

    public UpgraderSession(long dialogueEntityId) {
        this.dialogueEntityId = dialogueEntityId;
    }

    public void beginDialogue(int screen) {
        scenePrefix = DialogueCodec.SCENE_PREFIX + screen + ":" + (++dialogueSequence) + ":";
        frame = 0;
        previousScene = currentScene;
        currentScene = null;
    }

    public String nextFrame() {
        return scenePrefix + frame++;
    }

    public boolean matchesScene(String scene) {
        if (currentScene == null || !scene.startsWith(scenePrefix)) return false;
        try {
            int sceneFrame = Integer.parseInt(scene, scenePrefix.length(), scene.length(), 10);
            return sceneFrame >= 0 && sceneFrame < frame;
        } catch (NumberFormatException ignored) {
            return false;
        }
    }

    public enum Phase {OPENING, IDLE, SPINNING, RESULT, FORM}
}
