package net.bittercat.plerocottage.machine.config;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.fml.util.thread.SidedThreadGroups;

public final class MachineSyncedConfig {
    public record Snapshot(boolean cuttingBoardCompat, boolean cookingPotCompat) {
        public static final StreamCodec<RegistryFriendlyByteBuf, Snapshot> STREAM_CODEC =
            StreamCodec.composite(
                ByteBufCodecs.BOOL, Snapshot::cuttingBoardCompat,
                ByteBufCodecs.BOOL, Snapshot::cookingPotCompat,
                Snapshot::new);
    }

    private static volatile Snapshot snapshot;

    private MachineSyncedConfig() {
    }

    public static Snapshot clientSnapshot() {
        // 单人游戏两端共享静态字段，服务端不能读取客户端快照。
        return Thread.currentThread().getThreadGroup() == SidedThreadGroups.SERVER ? null : snapshot;
    }

    public static void update(Snapshot value) {
        snapshot = value;
    }

    public static void clear() {
        snapshot = null;
    }
}
