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

package ru.SocialMoods.Upgrader.economy;

import cn.nukkit.Player;
import me.onebone.economyapi.EconomyAPI;

public class EconomyProviderImpl implements EconomyProvider {

    @Override
    public long getMoney(Player player) {
        return (long) Math.floor(EconomyAPI.getInstance().myMoney(player));
    }

    @Override
    public boolean reduceMoney(Player player, long amount) {
        return EconomyAPI.getInstance().reduceMoney(player, amount) == EconomyAPI.RET_SUCCESS;
    }

    @Override
    public boolean addMoney(Player player, long amount) {
        return EconomyAPI.getInstance().addMoney(player, amount) == EconomyAPI.RET_SUCCESS;
    }
}
