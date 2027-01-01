package local.standup;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.phys.AABB;
import org.lwjgl.glfw.GLFW;

import java.util.UUID;

public class StandUp implements ClientModInitializer {
    private static boolean autoJump;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("standup", "main"));
        KeyMapping stand = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.standup.stand", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, category));
        KeyMapping climb = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.standup.climb", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, category));
        KeyMapping jump = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.standup.jump", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_H, category));

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            StandState.forced = null;
            if (autoJump) client.options.keyJump.setDown(false);
            autoJump = false;
        });

        // Держим кнопку прыжка нажатой, пока режим включён
        ClientTickEvents.START_CLIENT_TICK.register(client -> {
            if (autoJump && client.player != null) client.options.keyJump.setDown(true);
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (stand.consumeClick()) toggle(client);
            while (climb.consumeClick()) climbOut(client);
            while (jump.consumeClick()) toggleJump(client);
        });
    }

    private static void toggleJump(Minecraft client) {
        if (client.player == null) return;
        autoJump = !autoJump;
        if (!autoJump) client.options.keyJump.setDown(false);
        client.player.displayClientMessage(
                Component.literal(autoJump ? "Автопрыжок включён" : "Автопрыжок выключен"), true);
    }

    private static void toggle(Minecraft client) {
        if (client.player == null) return;
        if (client.getSingleplayerServer() == null) {
            client.player.displayClientMessage(Component.literal("Только для одиночной игры"), true);
            return;
        }
        boolean on = StandState.forced == null;
        StandState.forced = on ? client.player.getUUID() : null;
        client.player.displayClientMessage(Component.literal(on ? "Стою" : "Обычный режим"), true);
    }

    private static void climbOut(Minecraft client) {
        MinecraftServer server = client.getSingleplayerServer();
        if (client.player == null || server == null) return;
        UUID id = client.player.getUUID();

        server.execute(() -> {
            ServerPlayer player = server.getPlayerList().getPlayer(id);
            if (player == null) return;

            // Работает только когда над головой низко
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
            StandState.forced = null;
            player.teleportTo(x, y, z);
        });
    }

    private static boolean fits(ServerPlayer player, double x, double y, double z) {
        AABB box = player.getDimensions(Pose.STANDING).makeBoundingBox(x, y, z).deflate(1.0E-7);
        return player.level().noCollision(player, box);
    }
}
