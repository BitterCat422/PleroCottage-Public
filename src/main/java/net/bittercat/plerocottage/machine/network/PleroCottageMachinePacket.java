package net.bittercat.plerocottage.machine.network;

import net.bittercat.plerocottage.machine.network.client.packet.ServerConfigSyncPacket;
import net.bittercat.plerocottage.machine.network.server.packet.BakeItemCraftPacket;
import net.bittercat.plerocottage.machine.network.server.packet.BlenderStartPacket;
import net.bittercat.plerocottage.machine.network.server.packet.BrewingStartPacket;
import net.bittercat.plerocottage.machine.network.server.packet.FermentationStartPacket;
import net.bittercat.plerocottage.machine.network.server.packet.FermentationStopPacket;
import net.bittercat.plerocottage.machine.network.server.packet.FryingStartPacket;
import net.bittercat.plerocottage.machine.network.server.packet.IceCreamCraftPacket;
import net.bittercat.plerocottage.machine.network.server.packet.ShakerSelectPacket;
import net.bittercat.plerocottage.machine.network.server.packet.StockPotStartPacket;
import net.bittercat.plerocottage.machine.network.server.packet.StockPotStopPacket;
import net.bittercat.plerocottage.machine.network.server.packet.StopFryingPacket;
import net.bittercat.plerocottage.machine.network.server.packet.SyncOvenTimeOrTemperaturePacket;
import net.bittercat.plerocottage.machine.network.server.packet.TrySaucepanAndWhiskCraftPacket;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public class PleroCottageMachinePacket {
    public static final String VERSION = "4";

    public static void sendToServer(CustomPacketPayload payload) {
        PacketDistributor.sendToServer(payload);
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(VERSION);

        registrar.playToServer(IceCreamCraftPacket.TYPE, IceCreamCraftPacket.STREAM_CODEC,
            IceCreamCraftPacket::handle);
        registrar.playToServer(StopFryingPacket.TYPE, StopFryingPacket.STREAM_CODEC,
            StopFryingPacket::handle);
        registrar.playToServer(FryingStartPacket.TYPE, FryingStartPacket.STREAM_CODEC,
            FryingStartPacket::handle);
        registrar.playToServer(SyncOvenTimeOrTemperaturePacket.TYPE,
            SyncOvenTimeOrTemperaturePacket.STREAM_CODEC, SyncOvenTimeOrTemperaturePacket::handle);
        registrar.playToServer(BakeItemCraftPacket.TYPE, BakeItemCraftPacket.STREAM_CODEC,
            BakeItemCraftPacket::handle);
        registrar.playToServer(BrewingStartPacket.TYPE, BrewingStartPacket.STREAM_CODEC,
            BrewingStartPacket::handle);
        registrar.playToServer(FermentationStartPacket.TYPE, FermentationStartPacket.STREAM_CODEC,
            FermentationStartPacket::handle);
        registrar.playToServer(FermentationStopPacket.TYPE, FermentationStopPacket.STREAM_CODEC,
            FermentationStopPacket::handle);
        registrar.playToServer(BlenderStartPacket.TYPE, BlenderStartPacket.STREAM_CODEC,
            BlenderStartPacket::handle);
        registrar.playToServer(StockPotStartPacket.TYPE, StockPotStartPacket.STREAM_CODEC,
            StockPotStartPacket::handle);
        registrar.playToServer(StockPotStopPacket.TYPE, StockPotStopPacket.STREAM_CODEC,
            StockPotStopPacket::handle);
        registrar.playToServer(TrySaucepanAndWhiskCraftPacket.TYPE,
            TrySaucepanAndWhiskCraftPacket.STREAM_CODEC, TrySaucepanAndWhiskCraftPacket::handle);
        registrar.playToServer(ShakerSelectPacket.TYPE, ShakerSelectPacket.STREAM_CODEC,
            ShakerSelectPacket::handle);

        registrar.playToClient(ServerConfigSyncPacket.TYPE, ServerConfigSyncPacket.STREAM_CODEC,
            ServerConfigSyncPacket::handle);
    }
}
