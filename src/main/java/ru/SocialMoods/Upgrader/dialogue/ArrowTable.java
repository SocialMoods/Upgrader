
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

import cn.nukkit.plugin.Plugin;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class ArrowTable {
    private final int[] angles;

    private ArrowTable(int[] angles) {
        this.angles = angles;
    }

    public static ArrowTable load(Plugin plugin) throws IOException {
        List<Integer> values = new ArrayList<>(DialogueCodec.ARROW_FRAMES);
        try (InputStream in = plugin.getResource("wheel-angles.txt")) {
            if (in == null) throw new IOException("Missing resource wheel-angles.txt");
            BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.isBlank()) values.add(Integer.parseInt(line.trim()));
            }
        }
        if (values.size() != DialogueCodec.ARROW_FRAMES)
            throw new IOException("Invalid wheel angle table length: " + values.size());
        return new ArrowTable(values.stream().mapToInt(Integer::intValue).toArray());
    }

    public int indexFor(double degrees) {
        double normalized = ((degrees % 360.0) + 360.0) % 360.0;
        int target = (int) Math.round(normalized * 100.0);
        int low = 0;
        int high = angles.length - 1;
        while (low < high) {
            int middle = (low + high) >>> 1;
            if (angles[middle] < target) low = middle + 1;
            else high = middle;
        }
        if (low > 0 && Math.abs(angles[low - 1] - target) <= Math.abs(angles[low] - target)) return low - 1;
        return low;
    }
}
