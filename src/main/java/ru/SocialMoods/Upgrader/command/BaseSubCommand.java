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

import cn.nukkit.command.CommandSender;
import cn.nukkit.command.data.CommandParameter;
import lombok.Getter;
import lombok.Setter;
import ru.SocialMoods.Upgrader.utils.Language;

import java.util.Locale;
import java.util.Map;

@Getter
public abstract class BaseSubCommand {
    private final String name;
    private final String description;
    @Setter
    private String[] aliases = new String[0];
    @Setter
    private String permission;

    protected BaseSubCommand(String name) {
        this(name, name);
    }

    protected BaseSubCommand(String name, String description) {
        this.name = name.toLowerCase(Locale.ROOT);
        this.description = description;
    }

    public CommandParameter[] getParameters() {
        return new CommandParameter[0];
    }

    public abstract void execute(CommandSender sender, String label, Map<Integer, String> args);

    public boolean testPermission(CommandSender sender) {
        if (permission == null || permission.isEmpty()) return true;
        for (String node : permission.split(";")) if (sender.hasPermission(node)) return true;
        sender.sendMessage(Language.get("command-no-permission"));
        return false;
    }

}
