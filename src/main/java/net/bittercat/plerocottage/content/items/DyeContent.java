package net.bittercat.plerocottage.content.items;

import static net.bittercat.plerocottage.init.CreativeTabRegistry.Tab.BUILDING;
import static net.bittercat.plerocottage.init.CreativeTabRegistry.Tab.MAIN;

import java.util.Map;

import net.bittercat.plerocottage.init.ItemRegistry;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class DyeContent {
    private static final Map<String, DeferredHolder<Item, Item>> DYES = Map.of(
        "snow", item("snow_dye"),
        "lavender", item("lavender_dye"),
        "turquoise", item("turquoise_dye"));

    private DyeContent() {
    }

    private static DeferredHolder<Item, Item> item(String id) {
        return ItemRegistry.register(id, () -> new Item(new Item.Properties()));
    }

    public static void bootstrap() {
        for (DeferredHolder<Item, Item> dye : DYES.values()) {

        }
    }

    public static DeferredHolder<Item, Item> dye(String color) {
        DeferredHolder<Item, Item> dye = DYES.get(color);
        if (dye == null) {
            throw new IllegalArgumentException("未知染料颜色：" + color);
        }
        return dye;
    }

    public static Map<String, DeferredHolder<Item, Item>> all() {
        return DYES;
    }
}
