package net.bittercat.plerocottage.content.food;

import java.util.List;

import net.bittercat.plerocottage.items.SeasoningItem;
import net.bittercat.plerocottage.init.ItemRegistry;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredHolder;

import static net.bittercat.plerocottage.init.CreativeTabRegistry.Tab.PROCESSED;

public final class SeasoningContent {

    public static final DeferredHolder<Item, Item> CAVIAR = register("caviar");
    public static final DeferredHolder<Item, Item> RICE_VINEGAR = register("rice_vinegar");
    public static final DeferredHolder<Item, Item> GANACHE = register("ganache");
    public static final DeferredHolder<Item, Item> ORANGE_BLOSSOM_WATER = register("orange_blossom_water");
    public static final DeferredHolder<Item, Item> ROSA_WATER = register("rosa_water");
    public static final DeferredHolder<Item, Item> CHAMOY = register("chamoy");
    public static final DeferredHolder<Item, Item> LAVENDER_ESSENTIAL_OIL = register("lavender_essential_oil");
    public static final DeferredHolder<Item, Item> JALAPENO_POWDER = register("jalapeno_powder");
    public static final DeferredHolder<Item, Item> MIXED_SPICE = register("mixed_spice");
    public static final DeferredHolder<Item, Item> CARAMEL_SYRUP = register("caramel_syrup");
    public static final DeferredHolder<Item, Item> CUSTARD = register("custard");
    public static final DeferredHolder<Item, Item> CONDENSED_MILK = register("condensed_milk");
    public static final DeferredHolder<Item, Item> BOTTLED_OLIVE_OIL = register("bottled_olive_oil");
    public static final DeferredHolder<Item, Item> GRENADINE = register("grenadine");
    public static final DeferredHolder<Item, Item> SALT_SHAKER = register("salt_shaker");

    private SeasoningContent() {
    }

    public static void bootstrap() {
        
    }

    private static DeferredHolder<Item, Item> register(String name) {
        return ItemRegistry.register(name, SeasoningItem::new);
    }
}
