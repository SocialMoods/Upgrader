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

package ru.SocialMoods.Upgrader.command.subcommand;

import cn.nukkit.command.CommandSender;
import ru.SocialMoods.Upgrader.command.BaseSubCommand;
import ru.SocialMoods.Upgrader.service.UpgraderService;
import ru.SocialMoods.Upgrader.utils.Language;

import java.util.Map;

public class ReloadSubCommand extends BaseSubCommand {

    public ReloadSubCommand() {
        super("reload");
        setPermission("upgrader.admin");
    }

    @Override
    public void execute(CommandSender sender, String label, Map<Integer, String> args) {
        if (!testPermission(sender)) return;
        UpgraderService.getInstance().reload();
        sender.sendMessage(Language.get("command-reloaded"));
    }
}
