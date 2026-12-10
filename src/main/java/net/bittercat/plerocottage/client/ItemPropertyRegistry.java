package net.bittercat.plerocottage.client;

import net.neoforged.fml.common.EventBusSubscriber;
import net.bittercat.plerocottage.PleroCottage;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

@EventBusSubscriber(modid = PleroCottage.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ItemPropertyRegistry {

    private ItemPropertyRegistry() {
    }

    @SubscribeEvent
    public static void registerItemProperties(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            Item wrappedCandy = BuiltInRegistries.ITEM.get(
                ResourceLocation.fromNamespaceAndPath(PleroCottage.MODID, "wrapped_candy"));
            ItemProperties.register(wrappedCandy,
                ResourceLocation.fromNamespaceAndPath(PleroCottage.MODID, "wrapped_candy_texture_number"),
                (stack, level, entity, seed) -> (stack.getMaxStackSize() - stack.getCount()) % 4);
            registerStackTextureProperty("rainbow_chocolate_candies");
            registerStackTextureProperty("eyeball_jelly");
        });
    }

    private static void registerStackTextureProperty(String itemName) {
        Item item = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath(PleroCottage.MODID, itemName));
        ItemProperties.register(item,
            ResourceLocation.fromNamespaceAndPath(PleroCottage.MODID, itemName + "_texture_number"),
            (stack, level, entity, seed) -> (stack.getMaxStackSize() - stack.getCount()) % 4);
    }
}
