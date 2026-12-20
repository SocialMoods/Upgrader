/*
 *
 *  _________               .__        .__   _____                    .___
 *  /   _____/ ____   ____  |__|____   |  | /     \  ____   ____   __| _/______
 *  \_____  \ /  _ \_/ ___\ |  \__  \  |  |/  \ /  \/  _ \ /  _ \ / __ |/  ___/
 *  /        (  <_> )  \___|  |/ __ \_|  /    Y    (  <_> |  <_> ) /_/ |\___ \
 *  /_______  /\____/ \___  >__(____  /____/\____|__  /\____/ \____/\____ /____  >
 *          \/            \/        \/              \/                    \/
 *
 * Created by SocialMoods · 2026
 * Telegram  @socialmoods
 * Discord   socialmoods
 */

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

package ru.SocialMoods.Upgrader.listener;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.event.EventHandler;
import cn.nukkit.event.EventPriority;
import cn.nukkit.event.Listener;
import cn.nukkit.event.player.PlayerDeathEvent;
import cn.nukkit.event.player.PlayerGameModeChangeEvent;
import cn.nukkit.event.player.PlayerQuitEvent;
import cn.nukkit.event.player.PlayerTeleportEvent;
import cn.nukkit.event.server.DataPacketReceiveEvent;
import cn.nukkit.network.protocol.NPCRequestPacket;
import ru.SocialMoods.Upgrader.UpgraderPlugin;
import ru.SocialMoods.Upgrader.dialogue.DialogueCodec;
import ru.SocialMoods.Upgrader.service.UpgraderService;

public class UpgraderListener implements Listener {

    @EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
    public void onPacket(DataPacketReceiveEvent event) {
        if (!(event.getPacket() instanceof NPCRequestPacket packet)) return;

        String scene = packet.sceneName;
        if (scene == null || !scene.startsWith(DialogueCodec.SCENE_PREFIX)) return;

        NPCRequestPacket.RequestType type = packet.requestType;
        if (type != NPCRequestPacket.RequestType.EXECUTE_ACTION
                && type != NPCRequestPacket.RequestType.EXECUTE_CLOSING_COMMANDS) return;
        event.setCancelled();

        Player player = event.getPlayer();
        long entityId = packet.entityRuntimeId;
        int actionIndex = packet.actionType;
        boolean closing = type == NPCRequestPacket.RequestType.EXECUTE_CLOSING_COMMANDS;
        Server.getInstance().getScheduler().scheduleTask(UpgraderPlugin.getInstance(),
                () -> UpgraderService.getInstance().handleDialogueResponse(player, entityId, scene, closing, actionIndex));
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onTeleport(PlayerTeleportEvent event) {
        UpgraderService.getInstance().close(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onGameModeChange(PlayerGameModeChangeEvent event) {
        if (event.getNewGamemode() == Player.CREATIVE) UpgraderService.getInstance().close(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDeath(PlayerDeathEvent event) {
        UpgraderService.getInstance().close(event.getEntity());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        UpgraderService.getInstance().releaseSession(event.getPlayer());
    }

}
