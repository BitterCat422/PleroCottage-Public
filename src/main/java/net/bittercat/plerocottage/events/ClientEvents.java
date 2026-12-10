package net.bittercat.plerocottage.events;

import net.neoforged.fml.common.EventBusSubscriber;
import net.bittercat.plerocottage.PleroCottage;
import net.bittercat.plerocottage.client.particle.FallingLeafParticle;
import net.bittercat.plerocottage.client.particle.MagicCircleParticle;
import net.bittercat.plerocottage.client.particle.MomentaryMeteorStarParticle;
import net.bittercat.plerocottage.client.renderer.model.StageFiveHatModels;
import net.bittercat.plerocottage.content.particles.ParticleContent;
import net.bittercat.plerocottage.content.plants.Flowers;
import net.bittercat.plerocottage.content.wood.WoodTypeContent;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.core.particles.ParticleType;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.bittercat.plerocottage.client.gui.FurnitureScreen;
import net.bittercat.plerocottage.menus.FurnitureMenu;
import net.bittercat.plerocottage.content.menus.MenuContent;

@EventBusSubscriber(modid = PleroCottage.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientEvents {

    private ClientEvents() {
    }

    @SubscribeEvent
    public static void onRegisterBlockColors(RegisterColorHandlersEvent.Block event) {
        var colors = event.getBlockColors();
        for (String name : Flowers.petalNames()) {
            if (Flowers.petalStemTexture(name).equals("flower_petals_stem")) {
                event.register((state, level, pos, tintIndex) ->
                    colors.getColor(Blocks.PINK_PETALS.defaultBlockState(), level, pos, tintIndex),
                    Flowers.block(name).get());
            }
        }
    }

    @SubscribeEvent
    public static void onRegisterParticleProviders(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ParticleContent.TRANSMUTATION_MAGIC_CIRCLE.get(),
            MagicCircleParticle.Provider::new);
        event.registerSpriteSet(ParticleContent.MOMENTARY_METEOR_STARS.get(),
            MomentaryMeteorStarParticle.Provider::new);
        for (DeferredHolder<ParticleType<?>, SimpleParticleType> particle : ParticleContent.leafParticles()) {
            event.registerSpriteSet(particle.get(), FallingLeafParticle.Provider::new);
        }
    }

    @SubscribeEvent
    public static void onRegisterLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(StageFiveHatModels.CHEF_HAT, StageFiveHatModels::createChefHat);
        event.registerLayerDefinition(StageFiveHatModels.CHRISTMAS_HAT,
            StageFiveHatModels::createChristmasHat);
        event.registerLayerDefinition(StageFiveHatModels.MINER_HAT, StageFiveHatModels::createMinerHat);
        event.registerLayerDefinition(StageFiveHatModels.PASTRY_CHEF_HAT,
            StageFiveHatModels::createPastryChefHat);
    }

    @SubscribeEvent
    public static void onRegisterMenuScreens(RegisterMenuScreensEvent event) {
        event.<FurnitureMenu, FurnitureScreen>register(MenuContent.CABINET.get(),
            (menu, inventory, title) -> new FurnitureScreen(menu, inventory, title, false));
        event.<FurnitureMenu, FurnitureScreen>register(MenuContent.DRAWER.get(),
            (menu, inventory, title) -> new FurnitureScreen(menu, inventory, title, true));
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            for (WoodType woodType : WoodTypeContent.all()) {
                Sheets.addWoodType(woodType);
            }
            PleroCottage.LOGGER.debug("Registered {} wood types with the sign sheet.",
                WoodTypeContent.all().size());
        });
    }
}
