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

package ru.SocialMoods.Upgrader;

import cn.nukkit.plugin.PluginBase;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import ru.SocialMoods.Upgrader.command.UpgraderCommand;
import ru.SocialMoods.Upgrader.dialogue.ArrowTable;
import ru.SocialMoods.Upgrader.economy.EconomyProvider;
import ru.SocialMoods.Upgrader.economy.EconomyProviderImpl;
import ru.SocialMoods.Upgrader.listener.UpgraderListener;
import ru.SocialMoods.Upgrader.repository.JsonPreferenceRepository;
import ru.SocialMoods.Upgrader.repository.PreferenceRepository;
import ru.SocialMoods.Upgrader.service.UpgraderService;
import ru.SocialMoods.Upgrader.service.UpgraderServiceImpl;
import ru.SocialMoods.Upgrader.utils.Language;

@Slf4j
public class UpgraderPlugin extends PluginBase {
    @Getter
    private static UpgraderPlugin instance;
    @Getter
    private PreferenceRepository repository;
    @Getter
    private UpgraderService upgraderService;
    @Getter
    private EconomyProvider economyProvider;

    @Override
    public void onLoad() {
        instance = this;
        this.saveDefaultConfig();

    }

    @Override
    public void onEnable() {
        Settings.load(this);
        Language.init(this);

        ArrowTable arrowTable;
        try {
            arrowTable = ArrowTable.load(this);
        } catch (Exception e) {
            log.error("Failed to load the wheel angle table", e);
            this.getServer().getPluginManager().disablePlugin(this);
            return;
        }

        this.economyProvider = new EconomyProviderImpl();
        this.repository = new JsonPreferenceRepository(getDataFolder());
        this.upgraderService = new UpgraderServiceImpl(this.repository, this.economyProvider, arrowTable);

        this.getServer().getPluginManager().registerEvents(new UpgraderListener(), this);
        this.getServer().getCommandMap().register("Upgrader", new UpgraderCommand());
    }

    @Override
    public void onDisable() {
        if (upgraderService != null) upgraderService.shutdown();
        if (repository != null) repository.close();
    }
}
