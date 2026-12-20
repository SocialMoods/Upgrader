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

package ru.SocialMoods.Upgrader.form;

import cn.nukkit.Player;
import com.formconstructor.form.CustomForm;
import com.formconstructor.form.element.custom.Input;
import ru.SocialMoods.Upgrader.service.UpgraderService;
import ru.SocialMoods.Upgrader.utils.Language;
import ru.SocialMoods.Upgrader.utils.NumberFormatter;

public class BetInputForm {

    private static final String ELEMENT_VALUE = "value";

    public static void sendTo(Player player, long min, long max, long current) {
        CustomForm form = new CustomForm(Language.raw("form-bet-title"));
        form.setSubmitButton(Language.raw("form-submit"));
        form.addElement(ELEMENT_VALUE, new Input(
                Language.raw("form-bet-input-name", NumberFormatter.format(min), NumberFormatter.format(max)))
                .setPlaceholder(Language.raw("form-bet-input-placeholder"))
                .setDefaultValue(String.valueOf(current)));

        form.setHandler((clicked, response) -> {
            long value;
            try {
                value = Long.parseLong(response.getInput(ELEMENT_VALUE).getValue().trim().replace(" ", ""));
                if (value < min || value > max) throw new IllegalArgumentException();
            } catch (Exception e) {
                clicked.sendMessage(Language.get("generic-invalid-argument"));
                UpgraderService.getInstance().reopen(clicked);
                return;
            }
            UpgraderService.getInstance().setCustomBet(clicked, value);
            UpgraderService.getInstance().reopen(clicked);
        });
        form.setCloseHandler(clicked -> UpgraderService.getInstance().reopen(clicked));

        form.send(player);
    }
}
