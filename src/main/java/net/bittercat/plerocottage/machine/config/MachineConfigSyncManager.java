package net.bittercat.plerocottage.machine.config;

import net.neoforged.fml.common.EventBusSubscriber;
import net.bittercat.plerocottage.machine.PleroCottageMachine;
import net.bittercat.plerocottage.machine.PleroCottageMachineConfig;
import net.bittercat.plerocottage.machine.network.client.packet.ServerConfigSyncPacket;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;

@EventBusSubscriber(modid = PleroCottageMachine.MOD_ID)
public final class MachineConfigSyncManager {
    private MachineConfigSyncManager() {
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            PacketDistributor.sendToPlayer(player,
                new ServerConfigSyncPacket(PleroCottageMachineConfig.localSnapshot()));
        }
    }
}
