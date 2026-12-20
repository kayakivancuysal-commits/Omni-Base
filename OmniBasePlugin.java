package com.omnibase;

import com.omnibase.core.BotManager;
import com.omnibase.core.Commands;
import com.omnibase.core.ModuleManager;
import com.omnibase.core.PanelListener;
import com.omnibase.modules.*;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public class OmniBasePlugin extends JavaPlugin {

    private ModuleManager modules;
    private BotManager bots;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        bots = new BotManager(this);
        bots.start();
        modules = new ModuleManager(this);
        modules.load();

        // Yeni modülleri buraya ekle
        modules.register(new HomesModule(this));
        modules.register(new DeathChestModule(this));
        modules.register(new NicknameModule(this));
        modules.register(new TeamsModule(this));
        modules.register(new WelcomeModule(this));
        modules.register(new CombatLogModule(this));
        modules.register(new PearlCooldownModule(this));
        modules.register(new BannedItemsModule(this));
        modules.register(new VeinMinerModule(this));
        modules.register(new CreeperNoGriefModule(this));
        modules.register(new VanishModule(this));
        modules.register(new AnnouncementsModule(this));
        modules.register(new TeleportsModule(this));
        modules.register(new TabListModule(this));
        modules.register(new HeadDropsModule(this));
        modules.register(new DamageLimitModule(this));
        modules.register(new BotsModule(this));
        modules.register(new ItemLimitsModule(this));
        modules.register(new EnchantLimitModule(this));
        modules.register(new OneTimeCraftsModule(this));
        modules.register(new WorldEditModule(this));
        modules.register(new PregenModule(this));
        modules.register(new PunishmentsModule(this));
        modules.register(new FreezeModule(this));
        modules.register(new BlockLogModule(this));
        modules.register(new StaffToolsModule(this));
        modules.register(new KitsModule(this));
        modules.register(new LagMonitorModule(this));
        modules.register(new ItemClearModule(this));
        modules.register(new MobLimiterModule(this));
        modules.register(new UnstableSmpModule(this));
        modules.register(new HopperLimiterModule(this));
        modules.register(new RedstoneLimiterModule(this));
        modules.register(new AntiCheatLiteModule(this));
        modules.register(new RanksModule(this));
        modules.register(new RulesModule(this));
        modules.register(new LifestealModule(this));
        modules.register(new DeathBanModule(this));
        modules.register(new BorderShrinkModule(this));
        modules.register(new ElytraRulesModule(this));
        modules.register(new WeaponCooldownsModule(this));
        modules.register(new KillstreakModule(this));
        modules.register(new RecipeBlockerModule(this));
        modules.register(new CustomRecipesModule(this));
        modules.register(new TreeCapitatorModule(this));
        modules.register(new AutoReplantModule(this));
        modules.register(new SleepVoteModule(this));
        modules.register(new AfkModule(this));
        modules.register(new DeathMessagesModule(this));
        modules.register(new ChatFilterModule(this));
        modules.register(new SkinModule(this));
        modules.register(new StaffModeModule(this));
        modules.register(new WarnsModule(this));
        modules.register(new EntityCleanerModule(this));
        modules.register(new BackpackModule(this));
        modules.register(new StatsModule(this));
        modules.register(new SpawnProtectionModule(this));
        modules.register(new FirstJoinKitModule(this));
        modules.register(new NearModule(this));
        modules.register(new RespawnProtectionModule(this));
        modules.register(new CombatRestrictionsModule(this));
        modules.register(new WeatherControlModule(this));
        modules.register(new NoMobGriefModule(this));
        modules.register(new NoFireSpreadModule(this));
        modules.register(new InfoCommandsModule(this));
        modules.register(new MessagesModule(this));
        modules.register(new StaffChatModule(this));
        modules.register(new CommandSpyModule(this));
        modules.register(new DailyRewardModule(this));
        modules.register(new AutoRestartModule(this));
        modules.register(new WarHornModule(this));
        modules.register(new BotDuelModule(this));
        modules.register(new BotWavesModule(this));
        modules.register(new TotemPopModule(this));
        modules.register(new KillEffectsModule(this));
        modules.register(new StaffUtilsModule(this));

        modules.enableConfigured();

        getServer().getPluginManager().registerEvents(new PanelListener(this), this);

        Commands cmds = new Commands(this);
        for (String name : new String[]{"omnibase", "sethome", "home", "delhome", "homes", "team", "nick", "vanish",
                "tpa", "tpaccept", "tpdeny", "back", "spawn", "rtp", "warp", "setwarp", "delwarp", "kit",
                "punish", "unpunish", "freeze", "blocklog", "invsee", "heal", "feed", "lag", "bot", "we",
                "pregen", "unstable", "rank", "rules", "hearts",
                "skin", "staffmode", "warn", "warns", "clearwarns", "backpack", "stats", "near",
                "msg", "r", "ignore", "sc", "broadcast", "clearchat", "cspy", "daily", "ping", "seen",
                "warhorn", "duel", "waves", "fly", "gmc", "gms", "gma", "gmsp", "repair"}) {
            PluginCommand pc = getCommand(name);
            if (pc != null) {
                pc.setExecutor(cmds);
                pc.setTabCompleter(cmds);
            }
        }
        getLogger().info("OmniBase hazır: " + modules.all().size() + " modül yüklendi.");
    }

    @Override
    public void onDisable() {
        if (modules != null) modules.disableAll();
        if (bots != null) bots.stop();
    }

    public BotManager bots() {
        return bots;
    }

    public ModuleManager modules() {
        return modules;
    }
}
