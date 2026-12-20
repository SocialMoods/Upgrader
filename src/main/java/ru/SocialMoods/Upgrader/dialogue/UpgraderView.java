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

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder(toBuilder = true)
public class UpgraderView {
    private final int screen;
    private final long balance;
    private final long payout;
    private final int chance;
    private final int betIndex;
    private final int multiplierIndex;
    private final int betCount;
    private final int multiplierCount;
    private final boolean fast;
    private final boolean win;
    private final boolean spinCover;
    @Builder.Default
    private final int arrow = -1;
    private final int fade;
    private final int result;
    private final int glow;
    private final String actionJson;
}
