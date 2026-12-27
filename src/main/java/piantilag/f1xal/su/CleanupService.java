package piantilag.f1xal.su;

import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Item;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.Tameable;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

 
                                                                
                                           
  
                                                                       
                                                                    
                                                                    
                                                             
 
public final class CleanupService {

    public enum Mode {
        ALL,
        MOBS,
        ITEMS,
        PROJECTILES
    }

    private final JavaPlugin plugin;
    private final Settings settings;
    private final Messages messages;
    private final CleanupLogger cleanupLogger;
    private final NamespacedKey keepKey;

    private final CleanupStats sessionStats = new CleanupStats();
    private volatile CleanupStats lastStats = new CleanupStats();
    private volatile LocalDateTime lastRunAt;
    private volatile long lastDurationMillis;
    private volatile int runs;
    private final AtomicBoolean busy = new AtomicBoolean(false);
    private BukkitTask task;

    public CleanupService(JavaPlugin plugin, Settings settings, Messages messages,
                          CleanupLogger cleanupLogger) {
        this.plugin = plugin;
        this.settings = settings;
        this.messages = messages;
        this.cleanupLogger = cleanupLogger;
        this.keepKey = new NamespacedKey(plugin, "keep");
    }

    public boolean run(Mode mode, CommandSender initiator, boolean automatic) {
        if (!busy.compareAndSet(false, true)) {
            return false;
        }

        long startedAt = System.currentTimeMillis();
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            List<Candidate> candidates;
            try {
                candidates = collect(mode);
            } catch (RuntimeException exception) {
                plugin.getLogger().warning("Не удалось собрать список сущностей: "
                        + exception.getMessage());
                candidates = List.of();
            }
            List<Candidate> snapshot = candidates;
            Bukkit.getScheduler().runTask(plugin,
                    () -> startRemoval(snapshot, automatic, initiator, startedAt));
        });
        return true;
    }

    private void startRemoval(List<Candidate> candidates, boolean automatic,
                              CommandSender initiator, long startedAt) {
        if (!plugin.isEnabled()) {
            
            busy.set(false);
            return;
        }

        if (candidates.isEmpty()) {
            finish(automatic, initiator, new CleanupStats(), startedAt);
            return;
        }

        CleanupStats stats = new CleanupStats();
        task = Bukkit.getScheduler().runTaskTimer(plugin, new Runnable() {
            private int index;

            @Override
            public void run() {
                int processed = 0;
                int perTick = settings.getEntitiesPerTick();

                while (index < candidates.size() && processed < perTick) {
                    Candidate candidate = candidates.get(index++);
                    if (removeIfStillValid(candidate, stats)) {
                        processed++;
                    }
                }

                if (index >= candidates.size()) {
                    if (task != null) {
                        task.cancel();
                        task = null;
                    }
                    finish(automatic, initiator, stats, startedAt);
                }
            }
        }, 1L, 1L);
    }

     
                                                                       
                                                                       
                                                       
     
    private boolean removeIfStillValid(Candidate candidate, CleanupStats stats) {
        Entity entity = Bukkit.getEntity(candidate.uuid());
        if (entity == null || !entity.isValid() || entity.isDead()) {
            return false;
        }

        if (classify(entity, candidate.mode()) == null) {
            return false;
        }

        entity.remove();
        stats.add(candidate.category(), candidate.type());
        return true;
    }

    private List<Candidate> collect(Mode mode) {
        List<Candidate> candidates = new ArrayList<>();
        for (World world : Bukkit.getWorlds()) {
            if (!settings.isWorldEnabled(world)) {
                continue;
            }
            for (Entity entity : world.getEntities()) {
                if (!entity.isValid()) {
                    continue;
                }
                CleanupStats.Category category = classify(entity, mode);
                if (category != null) {
                    candidates.add(new Candidate(entity.getUniqueId(), category,
                            entity.getType(), mode));
                }
            }
        }
        return candidates;
    }

    private CleanupStats.Category classify(Entity entity, Mode mode) {
        if ((mode == Mode.ALL || mode == Mode.MOBS)
                && settings.isMobsEnabled()
                && entity instanceof Mob
                && settings.getMobTypes().contains(entity.getType())
                && !isProtectedMob(entity)) {
            return CleanupStats.Category.MOB;
        }

        if ((mode == Mode.ALL || mode == Mode.ITEMS)
                && settings.isItemsEnabled()
                && entity instanceof Item item
                && !isProtectedItem(item)) {
            return CleanupStats.Category.ITEM;
        }

        if ((mode == Mode.ALL || mode == Mode.PROJECTILES)
                && settings.isProjectilesEnabled()
                && entity instanceof Projectile
                && settings.getProjectileTypes().contains(entity.getType())
                && !isProtectedProjectile(entity)) {
            return CleanupStats.Category.PROJECTILE;
        }

        return null;
    }

    private boolean isProtectedMob(Entity entity) {
        
        if (entity.hasMetadata("NPC")) {
            return true;
        }
        if (settings.isIgnoreNamed() && entity.customName() != null) {
            return true;
        }
        if (settings.isIgnoreTamed() && entity instanceof Tameable tameable && tameable.isTamed()) {
            return true;
        }
        if (settings.isIgnorePersistent() && entity.isPersistent()) {
            return true;
        }
        if (settings.isIgnoreSpawner()
                && entity.getEntitySpawnReason() == CreatureSpawnEvent.SpawnReason.SPAWNER) {
            return true;
        }
        return settings.isIgnoreLeashed()
                && entity instanceof LivingEntity living
                && living.isLeashed();
    }

    private boolean isProtectedItem(Item item) {
        if (item.getTicksLived() < settings.getItemMinAgeTicks()) {
            return true;
        }

        ItemStack stack = item.getItemStack();
        ItemMeta meta = stack.getItemMeta();
        if (settings.isItemKeepCustomNamed() && meta != null && meta.hasDisplayName()) {
            return true;
        }
        if (settings.isItemKeepTagged()) {
            if (meta != null
                    && meta.getPersistentDataContainer().has(keepKey, PersistentDataType.BYTE)) {
                return true;
            }
            if (item.getPersistentDataContainer().has(keepKey, PersistentDataType.BYTE)) {
                return true;
            }
        }
        return false;
    }

                                                                                
    private boolean isProtectedProjectile(Entity entity) {
        return entity instanceof org.bukkit.entity.AbstractArrow arrow && arrow.getPickupStatus()
                != org.bukkit.entity.AbstractArrow.PickupStatus.DISALLOWED;
    }

    private void finish(boolean automatic, CommandSender initiator,
                        CleanupStats stats, long startedAt) {
        busy.set(false);
        task = null;

        long duration = System.currentTimeMillis() - startedAt;
        sessionStats.merge(stats);
        runs++;
        lastStats = stats.copy();
        lastDurationMillis = duration;
        lastRunAt = LocalDateTime.now();

        cleanupLogger.log(automatic ? "AUTO" : "MANUAL", stats, duration);

        if (settings.isLogConsole()) {
            plugin.getLogger().info((automatic ? "Автоочистка" : "Ручная очистка")
                    + ": " + stats.toConsoleString() + " за " + duration + " мс");
        }

        String[] placeholders = {
                "total", String.valueOf(stats.total()),
                "mobs", String.valueOf(stats.mobs()),
                "items", String.valueOf(stats.items()),
                "fireballs", String.valueOf(stats.projectiles()),
                "time", Messages.formatDuration(duration),
                "top", stats.top(3)
        };

        if (automatic) {
            if (stats.total() > 0) {
                messages.broadcast("cleanup.done", placeholders);
                playDoneSound();
            }
            return;
        }

        if (initiator != null) {
            if (stats.total() == 0) {
                messages.send(initiator, "cleanup.clean");
            } else {
                messages.send(initiator, "cleanup.done", placeholders);
            }
        }
    }

    private void playDoneSound() {
        if (!settings.isCleanupSoundEnabled()) {
            return;
        }
        String key = settings.getCleanupSoundKey();
        if (key == null || key.isBlank()) {
            return;
        }
        for (Player player : Bukkit.getOnlinePlayers()) {
            player.playSound(player.getLocation(), key,
                    settings.getCleanupSoundVolume(), settings.getCleanupSoundPitch());
        }
    }

    public void shutdown() {
        if (task != null) {
            task.cancel();
            task = null;
        }
        busy.set(false);
    }

    public void reload() {
        
    }

    public boolean isBusy() {
        return busy.get();
    }

    public CleanupStats getSessionStats() {
        return sessionStats.copy();
    }

    public CleanupStats getLastStats() {
        return lastStats.copy();
    }

    public LocalDateTime getLastRunAt() {
        return lastRunAt;
    }

    public long getLastDurationMillis() {
        return lastDurationMillis;
    }

    public int getRuns() {
        return runs;
    }

    private record Candidate(UUID uuid, CleanupStats.Category category,
                             EntityType type, Mode mode) {
    }
}
