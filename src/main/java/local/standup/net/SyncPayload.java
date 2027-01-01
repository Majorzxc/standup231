package local.standup.net;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import java.util.UUID;

public record SyncPayload(UUID playerId, boolean forced) implements CustomPacketPayload {
    public static final Type<SyncPayload> TYPE = new Type<>(
            Identifier.fromNamespaceAndPath("standup", "sync"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SyncPayload> CODEC =
            StreamCodec.of(
                    (buf, p) -> { buf.writeUUID(p.playerId); buf.writeBoolean(p.forced); },
                    buf -> new SyncPayload(buf.readUUID(), buf.readBoolean())
            );

    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
}