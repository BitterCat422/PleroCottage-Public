package net.bittercat.plerocottage.blocks;

import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.material.PushReaction;
import java.util.List;

import net.bittercat.plerocottage.content.blockentities.BlockEntityContent;
import net.bittercat.plerocottage.blockentities.ColoredShulkerBoxBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

public final class ColoredShulkerBoxBlock extends ShulkerBoxBlock {
    private final String color;

    public ColoredShulkerBoxBlock(String color) {
        // 属性与原版潜影盒一致：打开时不算完整方块，被活塞推动时破坏并掉落
        super(null, BlockBehaviour.Properties.of()
            .mapColor(mapColor(color))
            .forceSolidOn()
            .strength(2.0F)
            .dynamicShape()
            .noOcclusion()
            .isSuffocating(ColoredShulkerBoxBlock::isClosed)
            .isViewBlocking(ColoredShulkerBoxBlock::isClosed)
            .pushReaction(PushReaction.DESTROY)
            .isRedstoneConductor((state, level, pos) -> true));
        this.color = color;
    }

    private static boolean isClosed(BlockState state, BlockGetter level, BlockPos pos) {
        return !(level.getBlockEntity(pos) instanceof ShulkerBoxBlockEntity shulkerBox) || shulkerBox.isClosed();
    }

    public String colorName() {
        return color;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ColoredShulkerBoxBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
        Level level, BlockState state, BlockEntityType<T> type) {
        return createTickerHelper(type, BlockEntityContent.COLORED_SHULKER_BOX.get(),
            ShulkerBoxBlockEntity::tick);
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        ItemStack stack = super.getCloneItemStack(level, pos, state);
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof ColoredShulkerBoxBlockEntity colored) {
            colored.saveToItem(stack, level.registryAccess());
        }
        return stack;
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        List<ItemStack> drops = super.getDrops(state, builder);
        BlockEntity blockEntity = builder.getOptionalParameter(
            LootContextParams.BLOCK_ENTITY);
        if (blockEntity instanceof ColoredShulkerBoxBlockEntity shulker && !drops.isEmpty()) {
            shulker.saveToItem(drops.get(0), builder.getLevel().registryAccess());
        }
        return drops;
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!level.isClientSide && player.isCreative()
            && blockEntity instanceof ColoredShulkerBoxBlockEntity shulker && !shulker.isEmpty()) {
            ItemStack stack = new ItemStack(this);
            shulker.saveToItem(stack, level.registryAccess());
            if (shulker.hasCustomName()) {
                stack.set(DataComponents.CUSTOM_NAME, shulker.getCustomName());
            }
            ItemEntity itemEntity = new ItemEntity(level, pos.getX() + 0.5D, pos.getY() + 0.5D,
                pos.getZ() + 0.5D, stack);
            itemEntity.setDefaultPickUpDelay();
            level.addFreshEntity(itemEntity);
            shulker.clearContent();
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    private static MapColor mapColor(String color) {
        return switch (color) {
            case "lavender" -> MapColor.COLOR_PURPLE;
            case "turquoise" -> MapColor.DIAMOND;
            default -> MapColor.SNOW;
        };
    }
}
