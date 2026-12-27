package piantilag.f1xal.su;

import org.bukkit.entity.EntityType;

import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.StringJoiner;

 
                                                          
 
public final class CleanupStats {

    public enum Category {
        MOB,
        ITEM,
        PROJECTILE
    }

    private final EnumMap<Category, Integer> byCategory = new EnumMap<>(Category.class);
    private final Map<EntityType, Integer> byType = new HashMap<>();

    public CleanupStats() {
        for (Category category : Category.values()) {
            byCategory.put(category, 0);
        }
    }

    public void add(Category category, EntityType type) {
        byCategory.merge(category, 1, Integer::sum);
        byType.merge(type, 1, Integer::sum);
    }

    public void merge(CleanupStats other) {
        if (other == null) {
            return;
        }
        for (Category category : Category.values()) {
            byCategory.merge(category, other.byCategory.getOrDefault(category, 0), Integer::sum);
        }
        other.byType.forEach((type, amount) -> byType.merge(type, amount, Integer::sum));
    }

    public CleanupStats copy() {
        CleanupStats copy = new CleanupStats();
        copy.merge(this);
        return copy;
    }

    public int get(Category category) {
        return byCategory.getOrDefault(category, 0);
    }

    public int mobs() {
        return get(Category.MOB);
    }

    public int items() {
        return get(Category.ITEM);
    }

    public int projectiles() {
        return get(Category.PROJECTILE);
    }

    public int total() {
        return mobs() + items() + projectiles();
    }

    public String top(int limit) {
        if (byType.isEmpty()) {
            return "—";
        }

        StringJoiner joiner = new StringJoiner("&7, &f");
        byType.entrySet().stream()
                .sorted(Map.Entry.<EntityType, Integer>comparingByValue(Comparator.reverseOrder())
                        .thenComparing(entry -> entry.getKey().name()))
                .limit(Math.max(1, limit))
                .forEach(entry -> joiner.add(entry.getKey().name() + " &8×&f" + entry.getValue()));
        return joiner.toString();
    }

    public String toConsoleString() {
        StringJoiner types = new StringJoiner(", ");
        byType.entrySet().stream()
                .sorted(Map.Entry.<EntityType, Integer>comparingByValue(Comparator.reverseOrder()))
                .forEach(entry -> types.add(entry.getKey().name() + "=" + entry.getValue()));
        return "total=" + total()
                + " mobs=" + mobs()
                + " items=" + items()
                + " fireballs=" + projectiles()
                + (byType.isEmpty() ? "" : " [" + types + "]");
    }
}
