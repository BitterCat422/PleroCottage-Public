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

public record StockPotStartPacket(BlockPos blockPos) implements CustomPacketPayload {
    public static final Type<StockPotStartPacket> TYPE =
        new Type<>(ResourceLocation.fromNamespaceAndPath(PleroCottage.MODID, "stock_pot_start"));

    public static final StreamCodec<RegistryFriendlyByteBuf, StockPotStartPacket> STREAM_CODEC = StreamCodec.composite(
        BlockPos.STREAM_CODEC, StockPotStartPacket::blockPos,
        StockPotStartPacket::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(StockPotStartPacket payload, IPayloadContext context) {
        context.enqueueWork(() -> ServerPacketHandler.handlerStockPotStart(payload, context));
    }
}