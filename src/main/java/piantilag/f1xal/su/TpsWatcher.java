package piantilag.f1xal.su;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

 
                            
  
                                                                  
                                                                   
                          
 
public final class TpsWatcher {

    private final JavaPlugin plugin;
    private final Settings settings;
    private final CleanupService cleanupService;

    private BukkitTask task;
    private double lowTpsSeconds;
    private long lastCheckAt;

    public TpsWatcher(JavaPlugin plugin, Settings settings, CleanupService cleanupService) {
        this.plugin = plugin;
        this.settings = settings;
        this.cleanupService = cleanupService;
    }

    public void restart() {
        stop();
        if (settings.getTpsThreshold() <= 0) {
            return;
        }
        lastCheckAt = System.currentTimeMillis();
        task = Bukkit.getScheduler().runTaskTimer(plugin, this::check, 20L, 20L);
    }

    public void stop() {
        if (task != null) {
            task.cancel();
            task = null;
        }
        lowTpsSeconds = 0D;
    }

    private void check() {
        long now = System.currentTimeMillis();
        double elapsed = Math.max(0D, (now - lastCheckAt) / 1000.0D);
        lastCheckAt = now;

        if (!settings.isAutoEnabled() || cleanupService.isBusy()) {
            lowTpsSeconds = 0D;
            return;
        }

        double tps = tpsAverage();
        if (tps >= settings.getTpsThreshold()) {
            lowTpsSeconds = 0D;
            return;
        }

        lowTpsSeconds += elapsed;
        if (lowTpsSeconds < settings.getTpsTriggerSeconds()) {
            return;
        }

        lowTpsSeconds = 0D;
        String message = String.format(
                "TPS %.1f ниже порога %d — запускаю аварийную очистку.",
                tps, settings.getTpsThreshold());
        if (settings.isDebug()) {
            plugin.getLogger().warning(message);
        } else {
            plugin.getLogger().info(message);
        }
        cleanupService.run(CleanupService.Mode.ALL, null, true);
    }

    private static double tpsAverage() {
        try {
            double[] tps = Bukkit.getTPS();
            if (tps != null && tps.length > 0) {
                return tps[0];
            }
        } catch (RuntimeException ignored) {
            
        }
        return 20.0D;
    }
}
