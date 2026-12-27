package piantilag.f1xal.su;

import org.bukkit.plugin.java.JavaPlugin;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

 
                                                                                 
 
public final class CleanupLogger {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final JavaPlugin plugin;
    private final Settings settings;
    private boolean warned;

    public CleanupLogger(JavaPlugin plugin, Settings settings) {
        this.plugin = plugin;
        this.settings = settings;
    }

    public void reload() {
        warned = false;
    }

    public synchronized void log(String trigger, CleanupStats stats, long durationMillis) {
        if (!settings.isLogFile()) {
            return;
        }

        Path directory = plugin.getDataFolder().toPath().resolve("logs");
        Path file = directory.resolve("cleanup-" + LocalDate.now() + ".log");
        String line = "[" + LocalDateTime.now().format(TIME) + "] "
                + trigger + " | " + stats.toConsoleString()
                + " | " + durationMillis + "ms" + System.lineSeparator();

        try {
            Files.createDirectories(directory);
            Files.writeString(file, line, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException exception) {
            if (!warned) {
                warned = true;
                plugin.getLogger().warning("Не удалось записать лог очистки: " + exception.getMessage());
            }
        }
    }

    public void close() {
        
    }
}
