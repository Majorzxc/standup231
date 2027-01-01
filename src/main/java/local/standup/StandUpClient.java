package local.standup;

import com.mojang.blaze3d.platform.InputConstants;
import local.standup.net.ClimbPayload;
import local.standup.net.SyncPayload;
import local.standup.net.TogglePayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class StandUpClient implements ClientModInitializer {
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

        ClientPlayNetworking.registerGlobalReceiver(SyncPayload.TYPE, (payload, context) ->
                StandState.set(payload.playerId(), payload.forced()));

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            StandState.clearAll();
            if (autoJump) client.options.keyJump.setDown(false);
            autoJump = false;
        });

        ClientTickEvents.START_CLIENT_TICK.register(client -> {
            if (autoJump && client.player != null) client.options.keyJump.setDown(true);
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (stand.consumeClick()) toggle(client);
            while (climb.consumeClick()) climbOut(client);
            while (jump.consumeClick()) toggleJump(client);
        });
    }

    private static void toggle(Minecraft client) {
        if (client.player == null) return;
        if (!ClientPlayNetworking.canSend(TogglePayload.TYPE)) {
            client.player.displayClientMessage(
                    Component.literal("Сервер не поддерживает мод"), true);
            return;
        }
        ClientPlayNetworking.send(TogglePayload.INSTANCE);
    }

    private static void climbOut(Minecraft client) {
        if (client.player == null) return;
        if (!ClientPlayNetworking.canSend(ClimbPayload.TYPE)) return;
        ClientPlayNetworking.send(ClimbPayload.INSTANCE);
    }

    private static void toggleJump(Minecraft client) {
        if (client.player == null) return;
        autoJump = !autoJump;
        if (!autoJump) client.options.keyJump.setDown(false);
        client.player.displayClientMessage(
                Component.literal(autoJump ? "Автопрыжок включён" : "Автопрыжок выключен"), true);
    }
}