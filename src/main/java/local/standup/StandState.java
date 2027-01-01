package local.standup;

import java.util.UUID;

/** Общий флаг для клиента и встроенного сервера одиночной игры. */
public final class StandState {
    public static volatile UUID forced;

    public static boolean isForced(Object entity) {
        return entity instanceof net.minecraft.world.entity.player.Player player
                && player.getUUID().equals(forced);
    }
}
