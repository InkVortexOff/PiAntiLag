package piantilag.f1xal.su;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;

 
                                             
  
                                            
                                                                 
                                              
                                                   
                                                         
 
public final class PiAntiLagPlaceholders extends PlaceholderExpansion {

    private final PiAntiLag plugin;

    public PiAntiLagPlaceholders(PiAntiLag plugin) {
        this.plugin = plugin;
    }

    @Override
    public @NotNull String getIdentifier() {
        return "piantilag";
    }

    @Override
    public @NotNull String getAuthor() {
        return "f1xal";
    }

    @Override
    public @NotNull String getVersion() {
        return "1.1.0";
    }

    @Override
    public String onRequest(OfflinePlayer player, @NotNull String params) {
        if (params.equalsIgnoreCase("tps")) {
            return String.format(java.util.Locale.ROOT, "%.1f", plugin.tps());
        }
        if (params.equalsIgnoreCase("total_removed")) {
            return String.valueOf(plugin.sessionStats().total());
        }
        if (params.equalsIgnoreCase("mobs")) {
            return String.valueOf(plugin.sessionStats().mobs());
        }
        if (params.equalsIgnoreCase("items")) {
            return String.valueOf(plugin.sessionStats().items());
        }
        if (params.equalsIgnoreCase("projectiles")) {
            return String.valueOf(plugin.sessionStats().projectiles());
        }
        return null;
    }
}