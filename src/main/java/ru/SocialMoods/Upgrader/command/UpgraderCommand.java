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

package ru.SocialMoods.Upgrader.command;

import cn.nukkit.Player;
import cn.nukkit.command.CommandSender;
import ru.SocialMoods.Upgrader.command.subcommand.ReloadSubCommand;
import ru.SocialMoods.Upgrader.service.UpgraderService;
import ru.SocialMoods.Upgrader.utils.Language;
import ru.SocialMoods.Upgrader.utils.result.OperationResult;

import java.util.Map;

public class UpgraderCommand extends BaseCommand {

    public UpgraderCommand() {
        super("upgrader", Language.raw("command-description"));
        setAliases(new String[]{"upg"});
        setPermission("upgrader.command");
        registerSubCommand(new BaseSubCommand("open") {
            @Override
            public void execute(CommandSender sender, String label, Map<Integer, String> args) {
                executeDefault(sender, label);
            }
        });
        registerSubCommand(new ReloadSubCommand());
    }

    @Override
    public boolean executeDefault(CommandSender sender, String label) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Language.get("command-in-game"));
            return true;
        }
        UpgraderService service = UpgraderService.getInstance();
        if (service.open(player).getResult() == OperationResult.COOLDOWN) {
            player.sendMessage(Language.get("command-cooldown", service.getRemainingCooldownSeconds(player)));
        }
        return true;
    }
}
