package piantilag.f1xal.su;

import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

 
                                                                          
               
 
public final class PiAntiLag extends JavaPlugin {

    private Settings settings;
    private Messages messages;
    private CleanupLogger cleanupLogger;
    private CleanupService cleanupService;
    private ScheduleService scheduleService;
    private TpsWatcher tpsWatcher;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        settings = new Settings(this);
        settings.load();
        messages = new Messages(this);
        cleanupLogger = new CleanupLogger(this, settings);
        cleanupService = new CleanupService(this, settings, messages, cleanupLogger);
        scheduleService = new ScheduleService(this, settings, messages, cleanupService);
        tpsWatcher = new TpsWatcher(this, settings, cleanupService);

        PluginCommand command = getCommand("piantilag");
        if (command == null) {
            getLogger().severe("Команда /piantilag не найдена в plugin.yml. Плагин отключается.");
            Bukkit.getPluginManager().disablePlugin(this);
            return;
        }
        AntiLagCommand executor = new AntiLagCommand(
                this, settings, messages, cleanupService, scheduleService);
        command.setExecutor(executor);
        command.setTabCompleter(executor);

        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new PiAntiLagPlaceholders(this).register();
            getLogger().info("PlaceholderAPI найден, плейсхолдеры зарегистрированы.");
        }

        scheduleService.restart();

        pi6.f1xal.lib.Startup.printManaged(this, "PiAntiLag", new String[]{
                "automation.interval-seconds"});
    }

    @Override
    public void onDisable() {
        if (scheduleService != null) {
            scheduleService.stop();
        }
        if (cleanupService != null) {
            cleanupService.shutdown();
        }
        if (cleanupLogger != null) {
            cleanupLogger.close();
        }
        pi6.f1xal.lib.Startup.printDisable("PiAntiLag");
    }

    public void reloadEverything() {
        reloadConfig();
        settings.load();
        messages.reload();
        cleanupLogger.reload();
        cleanupService.reload();
        scheduleService.restart();
        tpsWatcher.restart();
    }

    public void toggleAuto() {
        settings.setAutoEnabled(!settings.isAutoEnabled());
        if (settings.isAutoEnabled()) {
            scheduleService.restart();
            tpsWatcher.restart();
        } else {
            scheduleService.stop();
            tpsWatcher.stop();
        }
    }

    public Settings getSettings() {
        return settings;
    }

    public Messages getMessages() {
        return messages;
    }

    public CleanupService getCleanupService() {
        return cleanupService;
    }

                                                  
    public CleanupStats sessionStats() {
        return cleanupService == null ? new CleanupStats() : cleanupService.getSessionStats();
    }

                                                         
    public double tps() {
        try {
            double[] tps = Bukkit.getTPS();
            if (tps != null && tps.length > 0) {
                return tps[0];
            }
        } catch (RuntimeException ignored) {
        }
        return 20.0D;
    }

    public ScheduleService getScheduleService() {
        return scheduleService;
    }
}
