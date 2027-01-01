package local.standup.net;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record TogglePayload() implements CustomPacketPayload {
    public static final TogglePayload INSTANCE = new TogglePayload();
    public static final Type<TogglePayload> TYPE = new Type<>(
            Identifier.fromNamespaceAndPath("standup", "toggle"));
    public static final StreamCodec<RegistryFriendlyByteBuf, TogglePayload> CODEC =
            StreamCodec.unit(INSTANCE);

    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
}