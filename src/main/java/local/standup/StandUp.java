package local.standup;

import local.standup.net.ClimbPayload;
import local.standup.net.SyncPayload;
import local.standup.net.TogglePayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.phys.AABB;

public class StandUp implements ModInitializer {
    @Override
    public void onInitialize() {
        PayloadTypeRegistry.playC2S().register(TogglePayload.TYPE, TogglePayload.CODEC);
        PayloadTypeRegistry.playC2S().register(ClimbPayload.TYPE, ClimbPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(SyncPayload.TYPE, SyncPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(TogglePayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            boolean on = StandState.toggle(player.getUUID());
            ServerPlayNetworking.send(player, new SyncPayload(player.getUUID(), on));
            player.displayClientMessage(
                    Component.literal(on ? "Стою" : "Обычный режим"), true);
        });

        ServerPlayNetworking.registerGlobalReceiver(ClimbPayload.TYPE, (payload, context) ->
                tryClimb(context.player()));

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
                StandState.clear(handler.getPlayer().getUUID()));
    }

    private static void tryClimb(ServerPlayer player) {
        if (fits(player, player.getX(), player.getY(), player.getZ())) {
            player.displayClientMessage(Component.literal("Здесь и так можно встать"), true);
            return;
        }
        double y = Math.floor(player.getY()) + 2;
        double x = player.getX();
        double z = player.getZ();
        if (!fits(player, x, y, z)) {
            x = Math.floor(x) + 0.5;
            z = Math.floor(z) + 0.5;
        }
        if (!fits(player, x, y, z)) {
            player.displayClientMessage(Component.literal("Наверху нет места"), true);
            return;
        }
        StandState.clear(player.getUUID());
        ServerPlayNetworking.send(player, new SyncPayload(player.getUUID(), false));
        player.teleportTo(x, y, z);
    }

    private static boolean fits(ServerPlayer player, double x, double y, double z) {
        AABB box = player.getDimensions(Pose.STANDING).makeBoundingBox(x, y, z).deflate(1.0E-7);
        return player.level().noCollision(player, box);
    }
}