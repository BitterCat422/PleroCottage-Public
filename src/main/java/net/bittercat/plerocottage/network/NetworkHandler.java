package net.bittercat.plerocottage.network;

import java.util.List;

import net.bittercat.plerocottage.PleroCottage;
import net.bittercat.plerocottage.content.effects.MobEffectContent;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class NetworkHandler {
    private static final String PROTOCOL_VERSION = "4";
    private static final String GEM_EXCAVATION_PARTICLE_TICK = "PleroCottageGemExcavationParticleTick";

    private NetworkHandler() {
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(PROTOCOL_VERSION);
        registrar.playToClient(TomatoKnowledgeMessage.TYPE, TomatoKnowledgeMessage.STREAM_CODEC,
            TomatoKnowledgeMessage::handle);
        registrar.playToServer(GemExcavationParticlesMessage.TYPE, GemExcavationParticlesMessage.STREAM_CODEC,
            GemExcavationParticlesMessage::handle);
        registrar.playToClient(ServerConfigSyncPacket.TYPE, ServerConfigSyncPacket.STREAM_CODEC,
            ServerConfigSyncPacket::handle);
    }

    public static void init() {
    }

    public static void syncTomatoKnowledge(ServerPlayer player, boolean value) {
        PacketDistributor.sendToPlayer(player, new TomatoKnowledgeMessage(value));
    }

    public record GemExcavationParticlesMessage() implements CustomPacketPayload {
        public static final Type<GemExcavationParticlesMessage> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(PleroCottage.MODID, "gem_excavation_particles"));

        public static final StreamCodec<RegistryFriendlyByteBuf, GemExcavationParticlesMessage> STREAM_CODEC =
            StreamCodec.unit(new GemExcavationParticlesMessage());

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }

        public static void handle(GemExcavationParticlesMessage payload, IPayloadContext context) {
            context.enqueueWork(() -> {
                if (!(context.player() instanceof ServerPlayer player)
                    || !player.hasEffect(MobEffectContent.GEM_EXCAVATION)) {
                    return;
                }
                var data = player.getPersistentData();
                int elapsed = player.tickCount - data.getInt(GEM_EXCAVATION_PARTICLE_TICK);
                // 为网络时序留出余量，同时限制客户端重复请求。
                if (data.contains(GEM_EXCAVATION_PARTICLE_TICK) && elapsed >= 0 && elapsed < 80) {
                    return;
                }
                data.putInt(GEM_EXCAVATION_PARTICLE_TICK, player.tickCount);
                var level = player.serverLevel();
                for (int i = 0; i < 16; i++) {
                    double x = player.getRandomX(1.0D);
                    double y = player.getRandomY();
                    double z = player.getRandomZ(1.0D);
                    for (ServerPlayer viewer : level.players()) {
                        if (viewer.distanceToSqr(player) <= 32.0D * 32.0D) {
                            level.sendParticles(viewer, DustParticleOptions.REDSTONE, false,
                                x, y, z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                        }
                    }
                }
            });
        }
    }

    public record TomatoKnowledgeMessage(boolean hasEatenTomato) implements CustomPacketPayload {
        public static final Type<TomatoKnowledgeMessage> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(PleroCottage.MODID, "tomato_knowledge"));

        public static final StreamCodec<RegistryFriendlyByteBuf, TomatoKnowledgeMessage> STREAM_CODEC =
            StreamCodec.composite(
                ByteBufCodecs.BOOL, TomatoKnowledgeMessage::hasEatenTomato,
                TomatoKnowledgeMessage::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }

        public static void handle(TomatoKnowledgeMessage payload, IPayloadContext context) {
            context.enqueueWork(() -> TomatoKnowledgeClientHandler.handle(payload.hasEatenTomato));
        }
    }
}
