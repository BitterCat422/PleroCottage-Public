package net.bittercat.plerocottage.machine.network.server;

import javax.annotation.Nullable;
import net.minecraft.world.Container;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.bittercat.plerocottage.machine.blockentities.*;
import net.bittercat.plerocottage.machine.network.server.packet.*;
import net.bittercat.plerocottage.init.SoundRegistry;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class ServerPacketHandler {
    /** 坐标来自客户端：只认已加载、且玩家够得着的机器，否则可以远程操作别人的机器或让服务端加载任意区块。 */
    @Nullable
    private static BlockEntity machineAt(@Nullable Player player, BlockPos pos) {
        if (player == null || !player.level().isLoaded(pos)) {
            return null;
        }
        BlockEntity blockEntity = player.level().getBlockEntity(pos);
        return blockEntity instanceof Container container && container.stillValid(player) ? blockEntity : null;
    }

    public static void handlerIceCreamCraft(IceCreamCraftPacket payload, IPayloadContext context) {
        Player player = context.player();
        if (machineAt(player, payload.blockPos()) instanceof IceCreamMachineBlockEntity blockEntity) {
            blockEntity.craftItem();
        }
    }

    public static void handlerFryerStart(FryingStartPacket payload, IPayloadContext context) {
        Player player = context.player();
        if (machineAt(player, payload.blockPos()) instanceof FryerBlockEntity blockEntity) {
            blockEntity.startRunning();
        }
    }

    public static void handlerFriedItemCraft(StopFryingPacket payload, IPayloadContext context) {
        Player player = context.player();
        if (machineAt(player, payload.blockPos()) instanceof FryerBlockEntity blockEntity) {
            blockEntity.stopRunning();
        }
    }

    public static void handlerSyncOvenTimeOrTemperature(SyncOvenTimeOrTemperaturePacket payload, IPayloadContext context) {
        Player player = context.player();
        if (machineAt(player, payload.blockPos()) instanceof OvenBlockEntity blockEntity) {
            if (blockEntity.isRunning) {
                return;
            }
            switch (payload.button()) {
                case 0 -> blockEntity.setTemperature(payload.value());
                case 1 -> blockEntity.setMaxCookingTime(payload.value());
            }
            blockEntity.getLevel().playSound(null, blockEntity.getBlockPos(), SoundRegistry.OVEN_KNOB_TURN.get(), SoundSource.BLOCKS);
        }
    }

    public static void handlerBakeItemCraft(BakeItemCraftPacket payload, IPayloadContext context) {
        Player player = context.player();
        if (machineAt(player, payload.blockPos()) instanceof OvenBlockEntity blockEntity) {
            blockEntity.startRunning();
        }
    }

    public static void handlerBrewingStart(BrewingStartPacket payload, IPayloadContext context) {
        Player player = context.player();
        if (machineAt(player, payload.blockPos()) instanceof TeapotBlockEntity blockEntity) {
            blockEntity.startRunning();
        }
    }

    public static void handlerFermentationStart(FermentationStartPacket payload, IPayloadContext context) {
        Player player = context.player();
        if (machineAt(player, payload.blockPos()) instanceof FermenterBlockEntity blockEntity) {
            blockEntity.startRunning();
        }
    }

    public static void handlerFermentationStop(FermentationStopPacket payload, IPayloadContext context) {
        Player player = context.player();
        if (machineAt(player, payload.blockPos()) instanceof FermenterBlockEntity blockEntity) {
            blockEntity.stopRunning();
        }
    }

    public static void handlerBlenderStart(BlenderStartPacket payload, IPayloadContext context) {
        Player player = context.player();
        if (machineAt(player, payload.blockPos()) instanceof BlenderBlockEntity blockEntity) {
            blockEntity.startRunning();
        }
    }

    public static void handlerStockPotStart(StockPotStartPacket payload, IPayloadContext context) {
        Player player = context.player();
        if (machineAt(player, payload.blockPos()) instanceof StockPotBlockEntity blockEntity) {
            blockEntity.startRunning();
        }
    }

    public static void handlerStockPotStop(StockPotStopPacket payload, IPayloadContext context) {
        Player player = context.player();
        if (machineAt(player, payload.blockPos()) instanceof StockPotBlockEntity blockEntity) {
            blockEntity.stopRunning();
        }
    }

    public static void handlerTrySaucepanAndWhiskCraft(TrySaucepanAndWhiskCraftPacket payload, IPayloadContext context) {
        Player player = context.player();
        if (machineAt(player, payload.blockPos()) instanceof SaucepanAndWhiskBlockEntity blockEntity) {
            blockEntity.addStirsCount();
            blockEntity.triggerAnim("saucepan_and_whisk", "animation.saucepan_and_whisk.working");
            BlockPos blockPos = blockEntity.getBlockPos();
            if (blockEntity.stirsCount >= SaucepanAndWhiskBlockEntity.MAX_STIRS_COUNT) {
                blockEntity.getLevel().playSound(
                        null,
                        blockPos,
                        SoundRegistry.SAUCEPAN_AND_WHISK_DONE.get(),
                        SoundSource.BLOCKS,
                        1,
                        1
                );
            } else {
                blockEntity.getLevel().playSound(
                        null,
                        blockPos,
                        blockEntity.stirsCount % 2 == 1
                                ? SoundRegistry.SAUCEPAN_AND_WHISK_STIRS_1.get()
                                : SoundRegistry.SAUCEPAN_AND_WHISK_STIRS_2.get(),
                        SoundSource.BLOCKS,
                        1.5F,
                        1
                );
            }
            if (blockEntity.stirsCount >= SaucepanAndWhiskBlockEntity.MAX_STIRS_COUNT) {
                blockEntity.craftItem();
                blockEntity.setStirsCount(SaucepanAndWhiskBlockEntity.MAX_STIRS_COUNT);
            }
        }
    }
}
