package local.standup;

import net.minecraft.world.entity.player.Player;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class StandState {
    private static final Set<UUID> FORCED = ConcurrentHashMap.newKeySet();

    public static boolean isForced(Object entity) {
        return entity instanceof Player player && FORCED.contains(player.getUUID());
    }

    /** Возвращает новое состояние. */
    public static boolean toggle(UUID id) {
        if (FORCED.remove(id)) return false;
        FORCED.add(id);
        return true;
    }

    public static void set(UUID id, boolean on) {
        if (on) FORCED.add(id); else FORCED.remove(id);
    }

    public static void clear(UUID id) { FORCED.remove(id); }
    public static void clearAll() { FORCED.clear(); }
}