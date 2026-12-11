package net.bittercat.plerocottage.init;

import net.bittercat.plerocottage.PleroCottage;
import net.bittercat.plerocottage.content.core.CoreContent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.fml.ModList;

public final class CreativeTabRegistry {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
        DeferredRegister.create(Registries.CREATIVE_MODE_TAB, PleroCottage.MODID);

    public enum Tab {
        MAIN,
        BUILDING,
        NATURAL,
        PROCESSED,
        MACHINE
    }

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN = CREATIVE_MODE_TABS.register("plerocottage",
        () -> tab(CreativeTabDefinition.Tab.MAIN, "plerocottage",
            CoreContent.MAIN_ICON).build());

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> BUILDING =
        CREATIVE_MODE_TABS.register("plerocottage_building",
            () -> tab(CreativeTabDefinition.Tab.BUILDING, "plerocottage_building",
                CoreContent.BUILDING_ICON)
                .withTabsBefore(MAIN.getId()).build());

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> NATURAL =
        CREATIVE_MODE_TABS.register("plerocottage_natural_products",
            () -> tab(CreativeTabDefinition.Tab.NATURAL, "plerocottage_natural_products",
                CoreContent.NATURAL_PRODUCTS_ICON)
                .withTabsBefore(BUILDING.getId()).build());

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> PROCESSED =
        CREATIVE_MODE_TABS.register("plerocottage_processed_products",
            () -> tab(CreativeTabDefinition.Tab.PROCESSED, "plerocottage_processed_products",
                CoreContent.PROCESSED_PRODUCTS_ICON)
                .withTabsBefore(NATURAL.getId()).build());

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MACHINE = 
        CREATIVE_MODE_TABS.register("plerocottage_machine",
            () -> tab(CreativeTabDefinition.Tab.MACHINE, "plerocottage_machine",
                CoreContent.MACHINE_ICON)
                .withTabsBefore(PROCESSED.getId()).build());

    private CreativeTabRegistry() {
    }

    private static CreativeModeTab.Builder tab(CreativeTabDefinition.Tab tab, String id,
                                               DeferredHolder<Item, Item> icon) {
        return CreativeModeTab.builder()
            .title(Component.translatable("item_group." + PleroCottage.MODID + "." + id))
            .icon(() -> new ItemStack(icon.get()))
            .displayItems((parameters, output) -> {
                for (CreativeTabDefinition.Entry entry : CreativeTabDefinition.ENTRIES) {
                    if (entry.tab() != tab) {
                        continue;
                    }
                    if (entry.requiredModId() != null && !ModList.get().isLoaded(entry.requiredModId())) {
                        continue;
                    }
                    ResourceLocation itemId = ResourceLocation.fromNamespaceAndPath(PleroCottage.MODID, entry.itemId());
                    Item item = BuiltInRegistries.ITEM.get(itemId);
                    if (item == Items.AIR) {
                        throw new IllegalStateException("创造模式物品栏引用了未知物品：" + itemId);
                    }
                    output.accept(new ItemStack(item));
                }
            });
    }
}
