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

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import ru.SocialMoods.Upgrader.utils.NumberFormatter;

import java.util.List;

public class DialogueCodec {
    public static final String SCENE_PREFIX = "upgrader:";
    public static final int SLOT_CUSTOM_BET = 5;
    public static final int SLOT_MULTIPLIER_FIRST = 6;
    public static final int SLOT_CUSTOM_CHANCE = 12;
    public static final int SLOT_START = 13;
    public static final int SLOT_CLOSE = 14;
    public static final int SLOT_FAST = 15;
    public static final int SLOT_COUNT = 16;
    public static final String BUTTON_CLOSE = "x";
    public static final String BUTTON_FAST = "fast";
    public static final int CUSTOM_MULTIPLIER_INDEX = 6;
    public static final int FADE_MAX = 8;
    public static final int ARROW_FRAMES = 1824;
    private static final int ARROW_FRAME_STEP = 4;

    private static final int COMMAND_VERSION = 42;
    private static final double[] FONT_SCALES = {2.2, 2.2, 1.9, 1.61, 1.3, 1.16, 1.04, 0.9, 0.77, 0.62};
    private static final double GLYPH_WIDTH = 5.5;
    private static final double BOX_WIDTH = 64;

    public static String title(UpgraderView view) {
        String balance = NumberFormatter.format(view.getBalance());
        return "§6§l" + balance + "§d" + digit(fontIndex(balance.length())) + "§u§p§g" + digit(view.getScreen());
    }

    public static String dialogue(UpgraderView view) {
        String payout = NumberFormatter.format(view.getPayout());
        StringBuilder text = new StringBuilder(160);
        text.append("§e§l").append(payout).append("§u§p§g");
        text.append("§c").append(digits(view.getChance(), 2)).append("§h");
        text.append(view.getScreen() == 2 ? "§0§0§6" : "§0§0§0");
        text.append("§j").append(digit(view.isWin() ? 1 : 0));
        text.append("§m").append(digit(view.getBetIndex()));
        text.append("§n").append(digit(view.getMultiplierIndex()));
        text.append("§a").append(digit(view.getBetCount()));
        text.append("§b").append(digit(view.getMultiplierCount()));
        text.append("§s").append(digit(1));
        text.append("§d").append(digit(fontIndex(NumberFormatter.format(view.getBalance()).length())));
        text.append("§e").append(digit(fontIndex(payout.length()))).append("§r");
        text.append("§q§b").append(digit(view.isFast() ? 1 : 0));

        if (view.getArrow() >= 0) {
            int arrow = (view.getArrow() + ARROW_FRAME_STEP / 2) / ARROW_FRAME_STEP * ARROW_FRAME_STEP % ARROW_FRAMES;
            text.append("§q§d").append(digits(arrow / 32, 2));
            text.append("§q§f").append(digits(arrow % 32, 2));
            text.append("§q§i").append(digit(view.getFade()));
            text.append("§q§t").append(digit(view.getResult()));
            text.append("§q§e").append(digits(view.getGlow(), 2));
        }
        if (view.isSpinCover()) text.append("§q§p§1");
        return text.toString();
    }

    public static String actions(List<String> names) {
        JsonArray array = new JsonArray();
        for (int i = 0; i < SLOT_COUNT; i++) {
            JsonObject command = new JsonObject();
            command.addProperty("cmd_line", "");
            command.addProperty("cmd_ver", COMMAND_VERSION);
            JsonArray data = new JsonArray();
            data.add(command);

            JsonObject button = new JsonObject();
            button.addProperty("button_name", i < names.size() ? names.get(i) : "");
            button.add("data", data);
            button.addProperty("mode", 0);
            button.addProperty("text", "");
            button.addProperty("type", 1);
            array.add(button);
        }
        return array.toString();
    }

    private static int fontIndex(int length) {
        if (length <= 3) return 0;
        for (int i = 1; i < FONT_SCALES.length; i++) {
            if (length * GLYPH_WIDTH * FONT_SCALES[i] <= BOX_WIDTH) return i;
        }
        return FONT_SCALES.length - 1;
    }

    private static String digit(int value) {
        return "§" + value;
    }

    private static String digits(int value, int width) {
        String text = Integer.toString(Math.max(0, value));
        StringBuilder builder = new StringBuilder(Math.max(width, text.length()) * 2);
        builder.append("§0".repeat(Math.max(0, width - text.length())));
        for (char c : text.toCharArray()) builder.append('§').append(c);
        return builder.toString();
    }
}
