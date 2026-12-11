package net.bittercat.plerocottage.blocks;

import net.bittercat.plerocottage.PleroCottage;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.AttachedStemBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;

public final class HamimelonAttachedStemBlock extends AttachedStemBlock {
    public HamimelonAttachedStemBlock() {
        super(blockKey("muskmelon"), blockKey("muskmelon_stem"),
            ResourceKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(PleroCottage.MODID, "muskmelon_seeds")),
            BlockBehaviour.Properties.of().sound(SoundType.CROP).instabreak().noCollission()
                .noOcclusion().pushReaction(PushReaction.DESTROY));
    }

    private static ResourceKey<Block> blockKey(String path) {
        return ResourceKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(PleroCottage.MODID, path));
    }
}
