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
import ru.SocialMoods.Upgrader.UpgraderPlugin;
import ru.SocialMoods.Upgrader.utils.result.OperationResult;
import ru.SocialMoods.Upgrader.utils.result.Result;

public interface UpgraderService {
    static UpgraderService getInstance() {
        return UpgraderPlugin.getInstance().getUpgraderService();
    }

    Result<OperationResult> open(Player player);

    void reopen(Player player);

    void handleDialogueResponse(Player player, long entityId, String scene, boolean closing, int index);

    void close(Player player);

    Result<OperationResult> setCustomBet(Player player, long amount);

    Result<OperationResult> setCustomChance(Player player, int chance);

    long getRemainingCooldownSeconds(Player player);

    void releaseSession(Player player);

    void shutdown();

    void reload();
}
