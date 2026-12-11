package net.bittercat.plerocottage.machine.network.client.packet;

import net.bittercat.plerocottage.PleroCottage;
import net.bittercat.plerocottage.machine.client.events.MachineClientConfigSyncEvents;
import net.bittercat.plerocottage.machine.config.MachineSyncedConfig;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ServerConfigSyncPacket(MachineSyncedConfig.Snapshot snapshot) implements CustomPacketPayload {
    public static final Type<ServerConfigSyncPacket> TYPE =
        new Type<>(ResourceLocation.fromNamespaceAndPath(PleroCottage.MODID, "machine_config_sync"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ServerConfigSyncPacket> STREAM_CODEC =
        StreamCodec.composite(
            MachineSyncedConfig.Snapshot.STREAM_CODEC, ServerConfigSyncPacket::snapshot,
            ServerConfigSyncPacket::new);
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ServerConfigSyncPacket payload, IPayloadContext context) {
        context.enqueueWork(() -> MachineClientConfigSyncEvents.apply(payload.snapshot()));
    }
}
