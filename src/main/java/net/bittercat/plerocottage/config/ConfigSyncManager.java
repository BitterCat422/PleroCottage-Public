package net.bittercat.plerocottage.config;

import net.neoforged.fml.common.EventBusSubscriber;
import net.bittercat.plerocottage.PleroCottage;
import net.bittercat.plerocottage.network.ServerConfigSyncPacket;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

public final class ConfigSyncManager {
    private ConfigSyncManager() {
    }

    public static void send(ServerPlayer player) {
        PacketDistributor.sendToPlayer(player,
            new ServerConfigSyncPacket(SyncedConfig.localSnapshot()));
    }

    @EventBusSubscriber(modid = PleroCottage.MODID)
    public static final class ForgeEvents {
        @SubscribeEvent
        public static void onServerStart(ServerAboutToStartEvent event) {
            ConfigValidation.checkHatchingRegistries();
        }

        @SubscribeEvent
        public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
            if (event.getEntity() instanceof ServerPlayer player) {
                send(player);
            }
        }
    }

    @EventBusSubscriber(modid = PleroCottage.MODID, bus = EventBusSubscriber.Bus.MOD)
    public static final class ModEvents {
        @SubscribeEvent
        public static void onReload(ModConfigEvent.Reloading event) {
            if (event.getConfig().getSpec() != Config.COMMON_CONFIG) {
                return;
            }
            var server = ServerLifecycleHooks.getCurrentServer();
            if (server != null) {
                server.execute(() -> {
                    if (ServerLifecycleHooks.getCurrentServer() == server) {
                        ConfigValidation.checkHatchingRegistries();
                        PacketDistributor.sendToAllPlayers(
                            new ServerConfigSyncPacket(SyncedConfig.localSnapshot()));
                    }
                });
            }
        }
    }
}
