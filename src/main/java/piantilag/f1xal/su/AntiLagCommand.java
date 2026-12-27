package piantilag.f1xal.su;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.command.Command;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

 
                                     
 
public final class AntiLagCommand implements TabExecutor {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final PiAntiLag plugin;
    private final Settings settings;
    private final Messages messages;
    private final CleanupService cleanupService;
    private final ScheduleService scheduleService;

    public AntiLagCommand(PiAntiLag plugin, Settings settings, Messages messages,
                          CleanupService cleanupService, ScheduleService scheduleService) {
        this.plugin = plugin;
        this.settings = settings;
        this.messages = messages;
        this.cleanupService = cleanupService;
        this.scheduleService = scheduleService;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0 || args[0].equalsIgnoreCase("help")) {
            messages.sendList(sender, "help");
            return true;
        }

        String subcommand = args[0].toLowerCase(Locale.ROOT);
        switch (subcommand) {
            case "clean", "now" -> handleClean(sender, args);
            case "stats", "status" -> handleStats(sender);
            case "reload" -> handleReload(sender);
            case "toggle" -> handleToggle(sender);
            default -> messages.sendList(sender, "help");
        }
        return true;
    }

    private void handleClean(CommandSender sender, String[] args) {
        if (!hasPermission(sender, "piantilag.clean")) {
            return;
        }

        CleanupService.Mode mode = CleanupService.Mode.ALL;
        String label = "все";
        if (args.length >= 2) {
            switch (args[1].toLowerCase(Locale.ROOT)) {
                case "all", "все" -> {
                    mode = CleanupService.Mode.ALL;
                    label = "все";
                }
                case "mobs", "mob", "мобы" -> {
                    mode = CleanupService.Mode.MOBS;
                    label = "мобы";
                }
                case "items", "item", "предметы" -> {
                    mode = CleanupService.Mode.ITEMS;
                    label = "предметы";
                }
                case "fireballs", "fireball", "projectiles", "снаряды" -> {
                    mode = CleanupService.Mode.PROJECTILES;
                    label = "снаряды";
                }
                default -> {
                    messages.send(sender, "cleanup.invalid-mode");
                    return;
                }
            }
        }

        if (cleanupService.isBusy()) {
            messages.send(sender, "cleanup.busy");
            return;
        }

        messages.send(sender, "cleanup.started", "mode", label);
        cleanupService.run(mode, sender, false);
    }

    private void handleStats(CommandSender sender) {
        if (!hasPermission(sender, "piantilag.stats")) {
            return;
        }

        CleanupStats session = cleanupService.getSessionStats();
        CleanupStats last = cleanupService.getLastStats();
        int next = scheduleService.getSecondsUntilNextRun();
        String lastRun = cleanupService.getLastRunAt() == null
                ? "ещё не было"
                : cleanupService.getLastRunAt().format(TIME);

        messages.send(sender, "stats",
                "state", settings.isAutoEnabled() ? "включена" : "выключена",
                "interval", settings.getIntervalSeconds() + " сек",
                "next", next < 0 ? "—" : Messages.formatClock(next),
                "last", lastRun,
                "last_total", String.valueOf(last.total()),
                "runs", String.valueOf(cleanupService.getRuns()),
                "total", String.valueOf(session.total()),
                "mobs", String.valueOf(session.mobs()),
                "items", String.valueOf(session.items()),
                "fireballs", String.valueOf(session.projectiles()));
    }

    private void handleReload(CommandSender sender) {
        if (!hasPermission(sender, "piantilag.reload")) {
            return;
        }
        plugin.reloadEverything();
        messages.send(sender, "reload.success",
                "state", settings.isAutoEnabled() ? "включена" : "выключена");
    }

    private void handleToggle(CommandSender sender) {
        if (!hasPermission(sender, "piantilag.toggle")) {
            return;
        }
        plugin.toggleAuto();
        if (settings.isAutoEnabled()) {
            messages.send(sender, "toggle.on",
                    "interval", settings.getIntervalSeconds() + " сек");
        } else {
            messages.send(sender, "toggle.off");
        }
    }

    private boolean hasPermission(CommandSender sender, String permission) {
        if (sender.hasPermission(permission) || sender.hasPermission("piantilag.admin")) {
            return true;
        }
        messages.send(sender, "no-permission");
        return false;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command,
                                      String alias, String[] args) {
        List<String> result = new ArrayList<>();
        if (args.length == 1) {
            addMatching(result, args[0], List.of(
                    "help", "clean", "stats", "toggle", "reload"));
            return result;
        }
        if (args.length == 2) {
            switch (args[0].toLowerCase(Locale.ROOT)) {
                case "clean", "now" -> addMatching(result, args[1], List.of(
                        "all", "mobs", "items", "fireballs"));
                default -> {
                }
            }
        }
        return result;
    }

    private void addMatching(List<String> result, String prefix, List<String> values) {
        String lower = prefix.toLowerCase(Locale.ROOT);
        for (String value : values) {
            if (value.startsWith(lower)) {
                result.add(value);
            }
        }
    }
}
