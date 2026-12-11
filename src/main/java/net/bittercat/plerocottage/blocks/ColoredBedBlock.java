package net.bittercat.plerocottage.blocks;

import net.bittercat.plerocottage.blockentities.ColoredBedBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;

public final class ColoredBedBlock extends BedBlock {
    private final String color;

    public ColoredBedBlock(String color) {
        super(DyeColor.WHITE, BlockBehaviour.Properties.of()
            .mapColor(mapColor(color))
            .strength(0.2F)
            .sound(SoundType.WOOD)
            .noOcclusion());
        this.color = color;
    }

    public String colorName() {
        return color;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ColoredBedBlockEntity(pos, state);
    }

    private static MapColor mapColor(String color) {
        return switch (color) {
            case "lavender" -> MapColor.COLOR_PURPLE;
            case "turquoise" -> MapColor.DIAMOND;
            default -> MapColor.SNOW;
        };
    }
}
