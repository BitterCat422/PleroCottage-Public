package net.bittercat.plerocottage.wood;

import net.neoforged.neoforge.registries.DeferredHolder;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public record FurnitureSet(
    String name,
    DeferredHolder<Block, Block> cabinet,
    DeferredHolder<Item, Item> cabinetItem,
    DeferredHolder<Block, Block> drawer,
    DeferredHolder<Item, Item> drawerItem
) {
}
