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

import cn.nukkit.command.Command;
import cn.nukkit.command.CommandSender;
import cn.nukkit.command.data.CommandParameter;
import lombok.Getter;
import ru.SocialMoods.Upgrader.utils.Language;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public abstract class BaseCommand extends Command {
    @Getter
    private final Map<String, BaseSubCommand> subcommands = new LinkedHashMap<>();

    public BaseCommand(String name, String description) {
        super(name, description);
        this.commandParameters.clear();
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {
        if (!testPermissionSilent(sender)) {
            sender.sendMessage(Language.get("command-no-permission"));
            return true;
        }
        if (args.length > 0) {
            BaseSubCommand subcommand = subcommands.get(args[0].toLowerCase(Locale.ROOT));
            if (subcommand != null) {
                Map<Integer, String> argumentMap = new LinkedHashMap<>();
                for (int i = 1; i < args.length; i++) argumentMap.put(i - 1, args[i]);
                subcommand.execute(sender, label, argumentMap);
                return true;
            }
            sender.sendMessage(Language.get("command-unknown-subcommand", args[0]));
            return true;
        }
        return executeDefault(sender, label);
    }

    public abstract boolean executeDefault(CommandSender sender, String label);

    public void registerSubCommand(BaseSubCommand subcommand) {
        subcommands.put(subcommand.getName(), subcommand);
        for (String alias : subcommand.getAliases()) subcommands.put(alias, subcommand);

        CommandParameter[] parameters = new CommandParameter[subcommand.getParameters().length + 1];
        parameters[0] = CommandParameter.newEnum(subcommand.getName(), false, new String[]{subcommand.getName()});
        System.arraycopy(subcommand.getParameters(), 0, parameters, 1, subcommand.getParameters().length);
        this.commandParameters.put(subcommand.getName(), parameters);
    }
}
