package net.bittercat.plerocottage.machine.network.server.packet;

import net.bittercat.plerocottage.PleroCottage;
import net.bittercat.plerocottage.machine.network.server.ServerPacketHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SyncOvenTimeOrTemperaturePacket(BlockPos blockPos, int button, int value)
        implements CustomPacketPayload {
    public static final Type<SyncOvenTimeOrTemperaturePacket> TYPE =
        new Type<>(ResourceLocation.fromNamespaceAndPath(PleroCottage.MODID, "sync_oven_time_or_temperature"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncOvenTimeOrTemperaturePacket> STREAM_CODEC =
        StreamCodec.composite(
            BlockPos.STREAM_CODEC, SyncOvenTimeOrTemperaturePacket::blockPos,
            ByteBufCodecs.INT, SyncOvenTimeOrTemperaturePacket::button,
            ByteBufCodecs.INT, SyncOvenTimeOrTemperaturePacket::value,
            SyncOvenTimeOrTemperaturePacket::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SyncOvenTimeOrTemperaturePacket payload, IPayloadContext context) {
        context.enqueueWork(() -> ServerPacketHandler.handlerSyncOvenTimeOrTemperature(payload, context));
    }
}
