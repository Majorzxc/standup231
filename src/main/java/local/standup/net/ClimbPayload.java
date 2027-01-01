package local.standup.net;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record ClimbPayload() implements CustomPacketPayload {
    public static final ClimbPayload INSTANCE = new ClimbPayload();
    public static final Type<ClimbPayload> TYPE = new Type<>(
            Identifier.fromNamespaceAndPath("standup", "climb"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ClimbPayload> CODEC =
            StreamCodec.unit(INSTANCE);

    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
}