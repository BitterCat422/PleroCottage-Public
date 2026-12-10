package net.bittercat.plerocottage.content.items;

import java.util.List;

import net.bittercat.plerocottage.init.ItemRegistry;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredHolder;

import static net.bittercat.plerocottage.init.CreativeTabRegistry.Tab.NATURAL;
import static net.bittercat.plerocottage.init.CreativeTabRegistry.Tab.MAIN;
import static net.bittercat.plerocottage.init.CreativeTabRegistry.Tab.PROCESSED;

public final class OrdinaryItemContent {

    public static final DeferredHolder<Item, Item> BRILLIANT_DIAMOND = register("brilliant_diamond");
    public static final DeferredHolder<Item, Item> GARNET = register("garnet");
    public static final DeferredHolder<Item, Item> PEARL_ROCK = register("pearl_rock");
    public static final DeferredHolder<Item, Item> PINK_CRYSTAL = register("pink_crystal");
    public static final DeferredHolder<Item, Item> TOPAZ = register("topaz");
    public static final DeferredHolder<Item, Item> DUCK_DOWN = register("duck_down");
    public static final DeferredHolder<Item, Item> TURKEY_FEATHER = register("turkey_feather");
    public static final DeferredHolder<Item, Item> GREEN_TEA_LEAVES = register("green_tea_leaves");
    public static final DeferredHolder<Item, Item> BLACK_TEA_LEAVES = register("black_tea_leaves");
    public static final DeferredHolder<Item, Item> IKURA = register("ikura");
    public static final DeferredHolder<Item, Item> RAW_RICE = register("raw_rice");
    public static final DeferredHolder<Item, Item> SUPER_ANCIENT_MUSHROOM = register("super_ancient_mushroom");
    public static final DeferredHolder<Item, Item> TROPICAL_FISH_ROE = register("tropical_fish_roe");
    public static final DeferredHolder<Item, Item> CINNAMON = register("cinnamon");
    public static final DeferredHolder<Item, Item> CLOVE = register("cloves");
    public static final DeferredHolder<Item, Item> BAY_LEAVES = register("bay_leaves");
    public static final DeferredHolder<Item, Item> CREATIVITY_MECHANISM = register("creativity_mechanism");
    public static final DeferredHolder<Item, Item> BROWN_SUGAR = register("brown_sugar");
    public static final DeferredHolder<Item, Item> BUTTER = register("butter");
    public static final DeferredHolder<Item, Item> COCOA_POWDER = register("cocoa_powder");
    public static final DeferredHolder<Item, Item> COCOA_BUTTER = register("cocoa_butter");
    public static final DeferredHolder<Item, Item> APRICOT_KERNEL_POWDER = register("apricot_kernel_powder");
    public static final DeferredHolder<Item, Item> ALMOND_POWDER = register("almond_powder");
    public static final DeferredHolder<Item, Item> COFFEE_POWDER = register("coffee_powder");
    public static final DeferredHolder<Item, Item> CINNAMON_POWDER = register("cinnamon_powder");
    public static final DeferredHolder<Item, Item> SAGO = register("sago");
    public static final DeferredHolder<Item, Item> BOBA = register("boba");
    public static final DeferredHolder<Item, Item> FLOUR = register("flour");
    public static final DeferredHolder<Item, Item> CORN_FLOUR = register("corn_flour");
    public static final DeferredHolder<Item, Item> DOUGH = register("dough");
    public static final DeferredHolder<Item, Item> CORN_DOUGH = register("corn_dough");
    public static final DeferredHolder<Item, Item> SWEET_DOUGH = register("sweet_dough");
    public static final DeferredHolder<Item, Item> MATCHA_POWDER = register("matcha_powder");

    private OrdinaryItemContent() {
    }

    public static void bootstrap() {

    }

    private static DeferredHolder<Item, Item> register(String name) {
        return ItemRegistry.register(name);
    }
}
