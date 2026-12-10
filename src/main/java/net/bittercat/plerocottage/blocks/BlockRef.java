package net.bittercat.plerocottage.blocks;

import java.util.function.Supplier;

import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class BlockRef implements Supplier<Block> {

    private DeferredHolder<Block, ? extends Block> block;

    public void fill(DeferredHolder<Block, ? extends Block> block) {
        this.block = block;
    }

    @Override
    public Block get() {
        return block.get();
    }
}
