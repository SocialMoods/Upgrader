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
import cn.nukkit.entity.Entity;
import cn.nukkit.entity.data.EntityMetadata;
import cn.nukkit.entity.passive.EntityNPCEntity;
import cn.nukkit.form.window.FormWindowDialog;
import cn.nukkit.network.protocol.AddEntityPacket;
import cn.nukkit.network.protocol.NPCDialoguePacket;
import cn.nukkit.network.protocol.RemoveEntityPacket;
import cn.nukkit.network.protocol.SetEntityDataPacket;
import cn.nukkit.network.session.NetworkPlayerSession;
import lombok.extern.slf4j.Slf4j;
import ru.SocialMoods.Upgrader.Settings;

@Slf4j
public class DialogueSender {

    public static boolean spawnNpc(Player player, long entityId, UpgraderView view) {
        AddEntityPacket packet = new AddEntityPacket();
        packet.entityUniqueId = entityId;
        packet.entityRuntimeId = entityId;
        packet.type = EntityNPCEntity.NETWORK_ID;
        packet.id = "minecraft:npc";
        packet.x = (float) player.x;
        packet.y = (float) (player.y + 3);
        packet.z = (float) player.z;
        packet.yaw = (float) player.yaw;
        packet.headYaw = packet.yaw;
        packet.metadata = dialogueMetadata(DialogueCodec.title(view), DialogueCodec.dialogue(view), view.getActionJson())
                .putString(Entity.DATA_NPC_SKIN_DATA, new FormWindowDialog("", "", player).getSkinData())
                .putLong(Entity.DATA_FLAGS, (1L << Entity.DATA_FLAG_INVISIBLE) | (1L << Entity.DATA_FLAG_IMMOBILE))
                .putFloat(Entity.DATA_SCALE, 1)
                .putFloat(Entity.DATA_BOUNDING_BOX_WIDTH, 0.6f)
                .putFloat(Entity.DATA_BOUNDING_BOX_HEIGHT, 2.1f)
                .putInt(Entity.DATA_VARIANT, 0);
        boolean accepted = player.dataPacket(packet);
        if (Settings.global().isDebug()) {
            log.info("Outgoing AddEntityPacket for {} (NPC {}, accepted={})", player.getName(), entityId, accepted);
        }
        return accepted;
    }

    public static void removeNpc(Player player, long entityId) {
        RemoveEntityPacket packet = new RemoveEntityPacket();
        packet.eid = entityId;
        player.dataPacket(packet);
    }

    public static boolean open(Player player, long entityId, String sceneName, UpgraderView view) {
        String title = DialogueCodec.title(view);
        String dialogue = DialogueCodec.dialogue(view);
        if (view.getScreen() == 1) {
            SetEntityDataPacket packet = new SetEntityDataPacket();
            packet.eid = entityId;
            packet.metadata = dialogueMetadata(title, dialogue, view.getActionJson());
            boolean accepted = player.dataPacket(packet);
            if (Settings.global().isDebug()) {
                log.info("Outgoing SetActorDataPacket for {} (NPC {}, scene {}, accepted={})",
                        player.getName(), entityId, sceneName, accepted);
            }
            if (!accepted) return false;
        }
        return send(player, packet(entityId, NPCDialoguePacket.Action.OPEN, dialogue, sceneName, title, view.getActionJson()));
    }

    private static EntityMetadata dialogueMetadata(String title, String dialogue, String actions) {
        return new EntityMetadata()
                .putByte(Entity.DATA_HAS_NPC_COMPONENT, 1)
                .putString(Entity.DATA_NAMETAG, title)
                .putString(Entity.DATA_NPC_ACTIONS, actions)
                .putString(Entity.DATA_INTERACTIVE_TAG, dialogue);
    }

    public static void close(Player player, long entityId, String sceneName) {
        send(player, packet(entityId, NPCDialoguePacket.Action.CLOSE, "", sceneName, "", "[]"));
    }

    public static void queueSpinFrame(NetworkPlayerSession network, int protocol, long entityId,
                                      String sceneName, UpgraderView view) {
        NPCDialoguePacket packet = packet(entityId, NPCDialoguePacket.Action.OPEN, DialogueCodec.dialogue(view),
                sceneName, DialogueCodec.title(view), view.getActionJson());
        packet.protocol = protocol;
        network.sendPacket(packet);
        if (Settings.global().isDebug()) {
            log.info("Queued spin frame for entity {} (scene {}, arrow {})", entityId, sceneName, view.getArrow());
        }
    }

    private static boolean send(Player player, NPCDialoguePacket packet) {
        boolean accepted = player.dataPacket(packet);
        if (Settings.global().isDebug()) {
            log.info("Outgoing NPCDialoguePacket for {} (accepted={}): {}",
                    player.getName(), accepted, packet.toString().replace("§", "\\u00a7"));
        }
        return accepted;
    }

    private static NPCDialoguePacket packet(long entityId, NPCDialoguePacket.Action action, String dialogue,
                                            String sceneName, String npcName, String actionJson) {
        NPCDialoguePacket packet = new NPCDialoguePacket();
        packet.setUniqueEntityId(entityId);
        packet.setAction(action);
        packet.setDialogue(dialogue);
        packet.setSceneName(sceneName);
        packet.setNpcName(npcName);
        packet.setActionJson(actionJson);
        return packet;
    }
}
