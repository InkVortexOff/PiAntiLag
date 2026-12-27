package piantilag.f1xal.su;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

 
                                                                      
 
public final class Messages {

    private final JavaPlugin plugin;
    private final Map<String, String> defaults = new LinkedHashMap<>();
    private final List<String> defaultHelp = new ArrayList<>();

    private String prefix = "";

    public Messages(JavaPlugin plugin) {
        this.plugin = plugin;
        registerDefaults();
        reload();
    }

    public void reload() {
        FileConfiguration config = plugin.getConfig();
        this.prefix = ColorUtil.color(config.getString("messages.prefix", defaults.get("prefix")));
    }

    private void registerDefaults() {
        defaults.put("prefix", "&#8BE9FD&lP&#6EE7B7&lI&#FFD166&lA&#FF7B72&lL &#8B949E» &r");
        defaults.put("no-permission", "&cНедостаточно прав.");
        defaults.put("player-only", "&cЭта команда доступна только игроку.");

        defaults.put("cleanup.started", "&e⏳ Запускаю очистку &7(%mode%)&e...");
        defaults.put("cleanup.busy", "&cОчистка уже выполняется, подождите.");
        defaults.put("cleanup.invalid-mode",
                "&cНеверный режим. Используйте: &fall&c, &fmobs&c, &fitems&c, &ffireballs&c.");
        defaults.put("cleanup.done", """
                &a✦ Очистка завершена за &f%time% &a• &f%total% &aсущностей
                &8  ├ &7Мобы: &f%mobs% &8| &7Предметы: &f%items% &8| &7Снаряды: &f%fireballs%
                &8  └ &7Топ: &f%top%""");
        defaults.put("cleanup.clean", "&a✔ Сервер уже чист — удалять нечего.");

        defaults.put("countdown.actionbar", "&7⏳ Очистка через &e%seconds% &7сек.");
        defaults.put("countdown.chat", "&7⏳ Очистка через &e%seconds% &7сек.");

        defaults.put("reload.success", "&a✔ Конфигурация перезагружена. Автоочистка: &f%state%&a.");
        defaults.put("toggle.on", "&a✔ Автоочистка включена. Интервал: &f%interval%&a.");
        defaults.put("toggle.off", "&c✖ Автоочистка выключена.");

        defaults.put("stats", """
                &8&m────────&r &b&lСтатистика PiAntiLag &8&m────────
                &8• &7Автоочистка: &f%state%
                &8• &7Интервал: &f%interval%
                &8• &7Следующий: &f%next%
                &8• &7Последняя: &f%last% &8(&f%last_total%&8)
                &8• &7Запусков за сеанс: &f%runs%
                &8• &7Удалено за сеанс: &f%total% &8(&7мобы &f%mobs%&8, &7предметы &f%items%&8, &7снаряды &f%fireballs%&8)
                &8&m─────────────────────────────────────""");

        defaultHelp.add("&8&m────────&r &b&lPiAntiLag &8&m────────");
        defaultHelp.add("&b/pal clean [all|mobs|items|fireballs] &8— &7очистить сейчас");
        defaultHelp.add("&b/pal stats &8— &7статистика и состояние");
        defaultHelp.add("&b/pal toggle &8— &7вкл/выкл автоочистку");
        defaultHelp.add("&b/pal reload &8— &7перезагрузить конфиг");
        defaultHelp.add("&8&m─────────────────────────────");
    }

    public String prefix() {
        return prefix;
    }

    public String raw(String key, String... placeholders) {
        String text = plugin.getConfig().getString("messages." + key, defaults.get(key));
        if (text == null) {
            text = "&c[missing message: " + key + "]";
        }
        text = replace(text, placeholders);
        return ColorUtil.color(text.stripTrailing());
    }

    public void send(CommandSender sender, String key, String... placeholders) {
        String text = raw(key, placeholders);
        String[] lines = text.split("\\n", -1);
        for (int index = 0; index < lines.length; index++) {
            String line = (index == 0 ? prefix : "") + lines[index];
            if (!line.isEmpty()) {
                sender.sendMessage(line);
            }
        }
    }

    public void broadcast(String key, String... placeholders) {
        for (Player player : Bukkit.getOnlinePlayers()) {
            send(player, key, placeholders);
        }
    }

    public void broadcastExcept(UUID excluded, String key, String... placeholders) {
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (excluded != null && player.getUniqueId().equals(excluded)) {
                continue;
            }
            send(player, key, placeholders);
        }
    }

    public void sendList(CommandSender sender, String key) {
        List<String> lines = plugin.getConfig().getStringList("messages." + key);
        if (lines.isEmpty()) {
            lines = defaultHelp;
        }
        for (String line : lines) {
            sender.sendMessage(ColorUtil.color(line));
        }
    }

    public void actionBarAll(String key, String... placeholders) {
        String text = raw(key, placeholders);
        for (Player player : Bukkit.getOnlinePlayers()) {
            player.sendActionBar(text);
        }
    }

    public void actionBar(Player player, String key, String... placeholders) {
        player.sendActionBar(raw(key, placeholders));
    }

    public void chatTo(Player player, String key, String... placeholders) {
        send(player, key, placeholders);
    }

    public static String formatClock(int seconds) {
        int safe = Math.max(0, seconds);
        return String.format(Locale.ROOT, "%d:%02d", safe / 60, safe % 60);
    }

    public static String formatDuration(long millis) {
        if (millis < 1000L) {
            return millis + " мс";
        }
        return String.format(Locale.ROOT, "%.1f с", millis / 1000.0D);
    }

    private static String replace(String text, String... placeholders) {
        if (text == null || placeholders.length < 2) {
            return text == null ? "" : text;
        }
        String result = text;
        for (int index = 0; index + 1 < placeholders.length; index += 2) {
            String name = placeholders[index];
            String value = placeholders[index + 1];
            if (name != null) {
                result = result.replace("%" + name + "%", value == null ? "" : value);
            }
        }
        return result;
    }
}
