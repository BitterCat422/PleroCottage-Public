package net.bittercat.plerocottage.network;

import java.util.ArrayList;
import java.util.List;

import net.bittercat.plerocottage.PleroCottage;
import net.bittercat.plerocottage.client.ClientConfigSyncEvents;
import net.bittercat.plerocottage.config.ConfigValidation;
import net.bittercat.plerocottage.config.SyncedConfig;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ServerConfigSyncPacket(SyncedConfig.Snapshot snapshot) implements CustomPacketPayload {
    public static final Type<ServerConfigSyncPacket> TYPE =
        new Type<>(ResourceLocation.fromNamespaceAndPath(PleroCottage.MODID, "config_sync"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ServerConfigSyncPacket> STREAM_CODEC =
        StreamCodec.of(ServerConfigSyncPacket::encode, ServerConfigSyncPacket::decode);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    private static void encode(RegistryFriendlyByteBuf buffer, ServerConfigSyncPacket packet) {
        var value = packet.snapshot();
        buffer.writeDouble(value.rareVariantChance());
        buffer.writeDouble(value.leavesCanFruitChance());
        buffer.writeDouble(value.leavesBlossomChance());
        buffer.writeDouble(value.leavesFruitChance());
        buffer.writeDouble(value.leavesDropChance());
        buffer.writeDouble(value.leavesFlowerDecayChance());
        buffer.writeDouble(value.blackDirtGrowTruffleChance());
        buffer.writeBoolean(value.enableMediterraneanPlain());
        writeList(buffer, value.mentholAwakeningBlacklist());
        writeList(buffer, value.mentholAwakeningWhitelist());
        writeList(buffer, value.gemExcavationBlacklist());
        writeList(buffer, value.gemExcavationWhitelist());
        writeList(buffer, value.incubatorHatchingMappings());
    }

    private static ServerConfigSyncPacket decode(RegistryFriendlyByteBuf buffer) {
        return new ServerConfigSyncPacket(new SyncedConfig.Snapshot(
            buffer.readDouble(), buffer.readDouble(), buffer.readDouble(), buffer.readDouble(),
            buffer.readDouble(), buffer.readDouble(), buffer.readDouble(), buffer.readBoolean(),
            readList(buffer), readList(buffer), readList(buffer), readList(buffer), readList(buffer)));
    }

    public static void handle(ServerConfigSyncPacket payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientConfigSyncEvents.apply(payload.snapshot()));
    }

    private static void writeList(RegistryFriendlyByteBuf buffer, List<String> values) {
        if (!ConfigValidation.fitsNetworkLimits(values)) {
            throw new IllegalArgumentException("Configuration list exceeds network limits");
        }
        buffer.writeVarInt(values.size());
        for (String value : values) {
            buffer.writeUtf(value, ConfigValidation.MAX_STRING_LENGTH);
        }
    }

    private static List<String> readList(RegistryFriendlyByteBuf buffer) {
        int start = buffer.readerIndex();
        int size = buffer.readVarInt();
        if (size < 0 || size > ConfigValidation.MAX_LIST_ENTRIES) {
            throw new IllegalArgumentException("Invalid configuration list size: " + size);
        }
        List<String> values = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            values.add(buffer.readUtf(ConfigValidation.MAX_STRING_LENGTH));
            if (buffer.readerIndex() - start > ConfigValidation.MAX_LIST_BYTES) {
                throw new IllegalArgumentException("Configuration list exceeds encoded size limit");
            }
        }
        return values;
    }
}
