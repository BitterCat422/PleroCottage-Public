package net.bittercat.plerocottage.content.food;

import net.bittercat.plerocottage.init.ItemRegistry;
import net.bittercat.plerocottage.items.DigestiveTabletsItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class DigestiveTabletsContent {
    public static final DeferredHolder<Item, Item> DIGESTIVE_TABLETS =
        ItemRegistry.register("digestive_tablets", DigestiveTabletsItem::new);

    private DigestiveTabletsContent() {
    }

    public static void bootstrap() {
    }
}
