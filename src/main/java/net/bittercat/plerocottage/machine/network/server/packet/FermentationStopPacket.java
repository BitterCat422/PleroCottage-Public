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

public record FermentationStopPacket(BlockPos blockPos) implements CustomPacketPayload {
    public static final Type<FermentationStopPacket> TYPE =
        new Type<>(ResourceLocation.fromNamespaceAndPath(PleroCottage.MODID, "fermentation_stop"));

    public static final StreamCodec<RegistryFriendlyByteBuf, FermentationStopPacket> STREAM_CODEC = StreamCodec.composite(
        BlockPos.STREAM_CODEC, FermentationStopPacket::blockPos,
        FermentationStopPacket::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(FermentationStopPacket payload, IPayloadContext context) {
        context.enqueueWork(() -> ServerPacketHandler.handlerFermentationStop(payload, context));
    }
}