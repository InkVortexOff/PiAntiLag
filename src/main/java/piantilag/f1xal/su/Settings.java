package piantilag.f1xal.su;

import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.EntityType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;

 
                                                                         
                                                    
 
public final class Settings {

    private final JavaPlugin plugin;
    private FileConfiguration config;

    private volatile boolean autoEnabled;
    private int intervalSeconds;
    private int initialDelaySeconds;
    private int entitiesPerTick;
    private int tpsThreshold;
    private double tpsTriggerSeconds;

    private final Set<String> worldWhitelist = new HashSet<>();
    private final Set<String> worldBlacklist = new HashSet<>();

    private boolean mobsEnabled;
    private final Set<EntityType> mobTypes = new HashSet<>();
    private boolean ignoreNamed;
    private boolean ignoreTamed;
    private boolean ignorePersistent;
    private boolean ignoreSpawner;
    private boolean ignoreLeashed;

    private boolean itemsEnabled;
    private int itemMinAgeTicks;
    private boolean itemKeepCustomNamed;
    private boolean itemKeepTagged;

    private boolean projectilesEnabled;
    private final Set<EntityType> projectileTypes = new HashSet<>();

    private boolean countdownEnabled;
    private int[] countdownThresholds = new int[0];
    private boolean countdownActionbar;
    private boolean countdownChat;

    private boolean countdownSoundEnabled;
    private String countdownSoundKey;
    private String countdownFinalSoundKey;
    private float countdownSoundVolume;
    private float countdownSoundPitch;
    private float countdownFinalSoundPitch;
    private int countdownFinalThreshold;

    private boolean cleanupSoundEnabled;
    private String cleanupSoundKey;
    private float cleanupSoundVolume;
    private float cleanupSoundPitch;

    private boolean logConsole;
    private boolean logFile;
    private boolean debug;

    public Settings(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void load() {
        this.config = plugin.getConfig();

        autoEnabled = config.getBoolean("automation.enabled", true);
        intervalSeconds = Math.max(10, config.getInt("automation.interval-seconds", 300));
        initialDelaySeconds = Math.max(0, config.getInt("automation.initial-delay-seconds", 300));
        entitiesPerTick = Math.max(1, Math.min(5000, config.getInt("automation.entities-per-tick", 250)));
        tpsThreshold = Math.max(0, Math.min(20, config.getInt("automation.tps-threshold", 15)));
        tpsTriggerSeconds = Math.max(0.0D, Math.min(600.0D,
                config.getDouble("automation.tps-trigger-seconds", 30.0D)));

        worldWhitelist.clear();
        worldBlacklist.clear();
        for (String world : config.getStringList("worlds.whitelist")) {
            if (world != null && !world.isBlank()) {
                worldWhitelist.add(world.trim().toLowerCase(Locale.ROOT));
            }
        }
        for (String world : config.getStringList("worlds.blacklist")) {
            if (world != null && !world.isBlank()) {
                worldBlacklist.add(world.trim().toLowerCase(Locale.ROOT));
            }
        }

        mobsEnabled = config.getBoolean("cleanup.mobs.enabled", true);
        mobTypes.clear();
        mobTypes.addAll(parseEntityTypes("cleanup.mobs.types",
                new String[]{"CREEPER", "ZOMBIE", "SKELETON"}));
        ignoreNamed = config.getBoolean("cleanup.mobs.ignore-named", false);
        ignoreTamed = config.getBoolean("cleanup.mobs.ignore-tamed", false);
        ignorePersistent = config.getBoolean("cleanup.mobs.ignore-persistent", false);
        ignoreSpawner = config.getBoolean("cleanup.mobs.ignore-spawner", false);
        ignoreLeashed = config.getBoolean("cleanup.mobs.ignore-leashed", false);

        itemsEnabled = config.getBoolean("cleanup.items.enabled", true);
        int minAgeSeconds = Math.max(0, config.getInt("cleanup.items.min-age-seconds", 60));
        itemMinAgeTicks = minAgeSeconds * 20;
        itemKeepCustomNamed = config.getBoolean("cleanup.items.keep-custom-named", true);
        itemKeepTagged = config.getBoolean("cleanup.items.keep-tagged", true);

        projectilesEnabled = config.getBoolean("cleanup.projectiles.enabled", true);
        projectileTypes.clear();
        projectileTypes.addAll(parseEntityTypes("cleanup.projectiles.types",
                new String[]{"SMALL_FIREBALL"}));

        countdownEnabled = config.getBoolean("countdown.enabled", true);
        countdownActionbar = config.getBoolean("countdown.actionbar", true);
        countdownChat = config.getBoolean("countdown.chat", false);
        countdownThresholds = parseThresholds();

        countdownSoundEnabled = config.getBoolean("sounds.countdown.enabled", true);
        countdownSoundKey = config.getString("sounds.countdown.key", "block.note_block.pling");
        countdownFinalSoundKey = config.getString("sounds.countdown.final-key", "block.note_block.bass");
        countdownSoundVolume = (float) config.getDouble("sounds.countdown.volume", 0.7D);
        countdownSoundPitch = (float) config.getDouble("sounds.countdown.pitch", 1.5D);
        countdownFinalSoundPitch = (float) config.getDouble("sounds.countdown.final-pitch", 0.9D);
        countdownFinalThreshold = Math.max(1, config.getInt("sounds.countdown.final-threshold", 5));

        cleanupSoundEnabled = config.getBoolean("sounds.cleanup.enabled", true);
        cleanupSoundKey = config.getString("sounds.cleanup.key", "entity.player.levelup");
        cleanupSoundVolume = (float) config.getDouble("sounds.cleanup.volume", 0.55D);
        cleanupSoundPitch = (float) config.getDouble("sounds.cleanup.pitch", 1.3D);

        logConsole = config.getBoolean("logging.console", true);
        logFile = config.getBoolean("logging.file", true);
        debug = config.getBoolean("logging.debug", false);
    }

    private Set<EntityType> parseEntityTypes(String path, String[] fallback) {
        List<String> raw = config.getStringList(path);
        if (raw.isEmpty()) {
            raw = new ArrayList<>();
            Collections.addAll(raw, fallback);
        }

        Set<EntityType> result = new HashSet<>();
        for (String value : raw) {
            if (value == null || value.isBlank()) {
                continue;
            }
            String normalized = value.trim().toUpperCase(Locale.ROOT);
            if (normalized.startsWith("MINECRAFT:")) {
                normalized = normalized.substring("MINECRAFT:".length());
            }
            normalized = normalized.replace(' ', '_');
            try {
                result.add(EntityType.valueOf(normalized));
            } catch (IllegalArgumentException exception) {
                plugin.getLogger().warning("Неизвестный тип сущности в " + path + ": " + value);
            }
        }
        return result;
    }

    private int[] parseThresholds() {
        List<Integer> raw = config.getIntegerList("countdown.thresholds");
        if (raw.isEmpty()) {
            raw = List.of(60, 30, 15, 10, 5, 4, 3, 2, 1);
        }

        TreeSet<Integer> sorted = new TreeSet<>(Collections.reverseOrder());
        for (Integer value : raw) {
            if (value != null && value > 0) {
                sorted.add(value);
            }
        }

        int[] result = new int[sorted.size()];
        int index = 0;
        for (Integer value : sorted) {
            result[index++] = value;
        }
        return result;
    }

    public boolean isWorldEnabled(World world) {
        String name = world.getName().toLowerCase(Locale.ROOT);
        if (worldBlacklist.contains(name)) {
            return false;
        }
        return worldWhitelist.isEmpty() || worldWhitelist.contains(name);
    }

    public boolean isAutoEnabled() {
        return autoEnabled;
    }

    public void setAutoEnabled(boolean autoEnabled) {
        this.autoEnabled = autoEnabled;
    }

    public int getIntervalSeconds() {
        return intervalSeconds;
    }

    public int getInitialDelaySeconds() {
        return initialDelaySeconds;
    }

    public int getEntitiesPerTick() {
        return entitiesPerTick;
    }

    public boolean isMobsEnabled() {
        return mobsEnabled;
    }

    public Set<EntityType> getMobTypes() {
        return mobTypes;
    }

    public boolean isIgnoreNamed() {
        return ignoreNamed;
    }

    public boolean isIgnoreTamed() {
        return ignoreTamed;
    }

    public boolean isIgnorePersistent() {
        return ignorePersistent;
    }

    public boolean isIgnoreSpawner() {
        return ignoreSpawner;
    }

    public boolean isIgnoreLeashed() {
        return ignoreLeashed;
    }

    public boolean isItemsEnabled() {
        return itemsEnabled;
    }

    public int getItemMinAgeTicks() {
        return itemMinAgeTicks;
    }

    public boolean isItemKeepCustomNamed() {
        return itemKeepCustomNamed;
    }

    public boolean isItemKeepTagged() {
        return itemKeepTagged;
    }

    public boolean isProjectilesEnabled() {
        return projectilesEnabled;
    }

    public Set<EntityType> getProjectileTypes() {
        return projectileTypes;
    }

    public boolean isCountdownEnabled() {
        return countdownEnabled;
    }

    public int[] getCountdownThresholds() {
        return countdownThresholds;
    }

    public boolean isCountdownActionbar() {
        return countdownActionbar;
    }

    public boolean isCountdownChat() {
        return countdownChat;
    }

    public boolean isCountdownSoundEnabled() {
        return countdownSoundEnabled;
    }

    public String getCountdownSoundKey() {
        return countdownSoundKey;
    }

    public String getCountdownFinalSoundKey() {
        return countdownFinalSoundKey;
    }

    public float getCountdownSoundVolume() {
        return countdownSoundVolume;
    }

    public float getCountdownSoundPitch() {
        return countdownSoundPitch;
    }

    public float getCountdownFinalSoundPitch() {
        return countdownFinalSoundPitch;
    }

    public int getCountdownFinalThreshold() {
        return countdownFinalThreshold;
    }

    public boolean isCleanupSoundEnabled() {
        return cleanupSoundEnabled;
    }

    public String getCleanupSoundKey() {
        return cleanupSoundKey;
    }

    public float getCleanupSoundVolume() {
        return cleanupSoundVolume;
    }

    public float getCleanupSoundPitch() {
        return cleanupSoundPitch;
    }

    public boolean isLogConsole() {
        return logConsole;
    }

    public boolean isLogFile() {
        return logFile;
    }

    public boolean isDebug() {
        return debug;
    }

                                                                              
    public int getTpsThreshold() {
        return tpsThreshold;
    }

                                                                           
    public double getTpsTriggerSeconds() {
        return tpsTriggerSeconds;
    }
}
