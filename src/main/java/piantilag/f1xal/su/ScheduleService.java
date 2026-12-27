package piantilag.f1xal.su;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

 
                           
  
                                                                         
                                                                       
                                                                          
                                                              
                                                 
 
public final class ScheduleService {

    private final JavaPlugin plugin;
    private final Settings settings;
    private final Messages messages;
    private final CleanupService cleanupService;

    private final Set<Integer> warnedThresholds = ConcurrentHashMap.newKeySet();

    private BukkitTask countdownTask;
    private BukkitTask autoTask;
    private volatile long nextRunAt;
    private volatile int secondsUntilNextRun = -1;

    public ScheduleService(JavaPlugin plugin, Settings settings, Messages messages,
                           CleanupService cleanupService) {
        this.plugin = plugin;
        this.settings = settings;
        this.messages = messages;
        this.cleanupService = cleanupService;
    }

                                                                      
    public void restart() {
        stop();
        if (!settings.isAutoEnabled()) {
            return;
        }

        warnedThresholds.clear();
        secondsUntilNextRun = settings.getInitialDelaySeconds();

        long intervalTicks = settings.getIntervalSeconds() * 20L;
        long initialDelayTicks = settings.getInitialDelaySeconds() * 20L;
        nextRunAt = System.currentTimeMillis() + settings.getInitialDelaySeconds() * 1000L;

        autoTask = Bukkit.getScheduler().runTaskTimer(plugin,
                this::runScheduled, initialDelayTicks, intervalTicks);
        countdownTask = Bukkit.getScheduler().runTaskTimer(plugin, this::advanceSecond, 20L, 20L);

        plugin.getLogger().info("Автоочистка: каждые " + settings.getIntervalSeconds()
                + " сек, первая через " + settings.getInitialDelaySeconds() + " сек.");
    }

    public void stop() {
        if (countdownTask != null) {
            countdownTask.cancel();
            countdownTask = null;
        }
        if (autoTask != null) {
            autoTask.cancel();
            autoTask = null;
        }
        warnedThresholds.clear();
        secondsUntilNextRun = -1;
    }

                                                                   
    private void advanceSecond() {
        int remaining = secondsUntilNextRun;
        if (remaining < 0) {
            return;
        }
        if (remaining > 0) {
            sendWarnings(remaining);
            secondsUntilNextRun = remaining - 1;
        }
        if (secondsUntilNextRun <= 0) {
            secondsUntilNextRun = settings.getIntervalSeconds();
        }
    }

                           
    private void runScheduled() {
        if (!settings.isAutoEnabled()) {
            return;
        }

        warnedThresholds.clear();
        secondsUntilNextRun = settings.getIntervalSeconds();
        nextRunAt = System.currentTimeMillis() + settings.getIntervalSeconds() * 1000L;

        if (!cleanupService.run(CleanupService.Mode.ALL, null, true)
                && settings.isDebug()) {
            plugin.getLogger().warning("Автоочистка пропущена: предыдущая ещё выполняется.");
        }
    }

    private void sendWarnings(int remainingSeconds) {
        if (!settings.isCountdownEnabled()) {
            return;
        }

        int selected = -1;
        for (int threshold : settings.getCountdownThresholds()) {
            if (remainingSeconds <= threshold) {
                selected = threshold;
            } else {
                break;
            }
        }

        if (selected <= 0 || !warnedThresholds.add(selected)) {
            return;
        }

        String seconds = String.valueOf(remainingSeconds);
        if (settings.isCountdownActionbar()) {
            messages.actionBarAll("countdown.actionbar", "seconds", seconds);
        }
        if (settings.isCountdownChat()) {
            messages.broadcast("countdown.chat", "seconds", seconds);
        }

        if (settings.isCountdownSoundEnabled()) {
            boolean finale = remainingSeconds <= settings.getCountdownFinalThreshold();
            String key = finale && settings.getCountdownFinalSoundKey() != null
                    && !settings.getCountdownFinalSoundKey().isBlank()
                    ? settings.getCountdownFinalSoundKey()
                    : settings.getCountdownSoundKey();
            if (key == null || key.isBlank()) {
                return;
            }
            float pitch = finale
                    ? settings.getCountdownFinalSoundPitch()
                    : settings.getCountdownSoundPitch();
            for (Player player : Bukkit.getOnlinePlayers()) {
                player.playSound(player.getLocation(), key,
                        settings.getCountdownSoundVolume(), pitch);
            }
        }
    }

    public int getSecondsUntilNextRun() {
        if (!settings.isAutoEnabled() || autoTask == null) {
            return -1;
        }
        return Math.max(0, secondsUntilNextRun);
    }

                                               
    public long getNextRunAt() {
        return nextRunAt;
    }
}
