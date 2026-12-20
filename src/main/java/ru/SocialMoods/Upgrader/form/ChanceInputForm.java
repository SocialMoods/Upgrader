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
import com.formconstructor.form.element.custom.Slider;
import ru.SocialMoods.Upgrader.Settings;
import ru.SocialMoods.Upgrader.service.UpgraderService;
import ru.SocialMoods.Upgrader.utils.Language;
import ru.SocialMoods.Upgrader.utils.result.OperationResult;
import ru.SocialMoods.Upgrader.utils.result.Result;

public class ChanceInputForm {

    private static final String ELEMENT_CHANCE = "chance";

    public static void sendTo(Player player, int current) {
        CustomForm form = new CustomForm(Language.raw("form-chance-title"));
        form.setSubmitButton(Language.raw("form-submit"));
        form.addElement(ELEMENT_CHANCE, new Slider(Language.raw("form-chance-slider-name"),
                Settings.CHANCE_MIN, Settings.CHANCE_MAX, Settings.CHANCE_STEP, current));

        form.setHandler((clicked, response) -> {
            int value;
            try {
                value = Math.round(response.getSlider(ELEMENT_CHANCE).getValue());
            } catch (Exception e) {
                clicked.sendMessage(Language.get("generic-invalid-argument"));
                UpgraderService.getInstance().reopen(clicked);
                return;
            }
            Result<OperationResult> result = UpgraderService.getInstance().setCustomChance(clicked, value);
            if (result.isFailure()) clicked.sendMessage(Language.get("generic-invalid-argument"));
            UpgraderService.getInstance().reopen(clicked);
        });
        form.setCloseHandler(clicked -> UpgraderService.getInstance().reopen(clicked));

        form.send(player);
    }
}
