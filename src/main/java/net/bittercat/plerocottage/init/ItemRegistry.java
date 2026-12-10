package net.bittercat.plerocottage.init;

import net.minecraft.core.registries.BuiltInRegistries;
import net.bittercat.plerocottage.PleroCottage;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.function.Supplier;
import net.bittercat.plerocottage.machine.items.ShakerItem;

public final class ItemRegistry {

    public static final DeferredRegister<Item> ITEMS =
        DeferredRegister.create(BuiltInRegistries.ITEM, PleroCottage.MODID);
    public static final DeferredRegister<Item> ITEM = ITEMS;
    public static final DeferredHolder<Item, Item> ICE_CREAM_MACHINE =
        ITEMS.register("ice_cream_machine", () -> new BlockItem(BlockRegistry.ICE_CREAM_MACHINE.get(), new Item.Properties()));
    public static final DeferredHolder<Item, Item> FRYER =
        ITEMS.register("fryer", () -> new BlockItem(BlockRegistry.FRYER.get(), new Item.Properties()));
    public static final DeferredHolder<Item, Item> OVEN =
        ITEMS.register("oven", () -> new BlockItem(BlockRegistry.OVEN.get(), new Item.Properties()));
    public static final DeferredHolder<Item, Item> TEAPOT =
        ITEMS.register("teapot", () -> new BlockItem(BlockRegistry.TEAPOT.get(), new Item.Properties()));
    public static final DeferredHolder<Item, Item> FERMENTER =
        ITEMS.register("fermenter", () -> new BlockItem(BlockRegistry.FERMENTER.get(), new Item.Properties()));
    public static final DeferredHolder<Item, Item> BLENDER =
        ITEMS.register("blender", () -> new BlockItem(BlockRegistry.BLENDER.get(), new Item.Properties()));
    public static final DeferredHolder<Item, Item> CUTTING_BOARD =
        ITEMS.register("cutting_board", () -> new BlockItem(BlockRegistry.CUTTING_BOARD.get(), new Item.Properties()));
    public static final DeferredHolder<Item, Item> STOCK_POT =
        ITEMS.register("stock_pot", () -> new BlockItem(BlockRegistry.STOCK_POT.get(), new Item.Properties()));
    public static final DeferredHolder<Item, Item> SAUCEPAN_AND_WHISK =
        ITEMS.register("saucepan_and_whisk", () -> new BlockItem(BlockRegistry.SAUCEPAN_AND_WHISK.get(), new Item.Properties()));
    public static final DeferredHolder<Item, Item> SHAKER = ITEMS.register("shaker", ShakerItem::new);
    public static final DeferredHolder<Item, Item> COOKTOP =
        ITEMS.register("cooktop", () -> new BlockItem(BlockRegistry.COOKTOP.get(), new Item.Properties()));

    private ItemRegistry() {
    }

    public static DeferredHolder<Item, Item> register(String id, Supplier<? extends Item> factory) {
        return ITEMS.register(id, factory);
    }

    public static DeferredHolder<Item, Item> register(String id) {
        return register(id, () -> new Item(new Item.Properties()));
    }

    public static DeferredHolder<Item, Item> register(String id, Item.Properties properties) {
        return register(id, () -> new Item(properties));
    }

    public static DeferredHolder<Item, Item> registerBlockItem(String id, DeferredHolder<Block, ? extends Block> block) {
        return register(id, () -> new BlockItem(block.get(), new Item.Properties()));
    }
}
