package net.bittercat.plerocottage.machine.client.events;

import net.minecraft.client.RecipeBookCategories;
import net.bittercat.plerocottage.init.RecipeRegistry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.crafting.RecipeManager;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RegisterRecipeBookCategoriesEvent;
import net.neoforged.neoforge.client.event.RecipesUpdatedEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.bittercat.plerocottage.machine.client.particle.OilSplashParticle;
import net.bittercat.plerocottage.machine.client.particle.SteamParticle;
import net.bittercat.plerocottage.machine.client.renderer.*;
import net.bittercat.plerocottage.machine.client.resource.FlatItemPackRepositorySource;
import net.bittercat.plerocottage.machine.client.resource.VanillaBlockPackRepositorySource;
import net.bittercat.plerocottage.machine.client.gui.*;
import net.bittercat.plerocottage.machine.client.recipebook.StockPotRecipeBookCategories;
import net.bittercat.plerocottage.machine.client.recipebook.BlenderRecipeBookCategories;
import net.bittercat.plerocottage.machine.client.recipebook.SaucepanAndWhiskRecipeBookCategories;
import net.bittercat.plerocottage.machine.client.recipebook.OvenRecipeBookCategories;
import net.bittercat.plerocottage.machine.client.recipebook.FryerRecipeBookCategories;
import net.bittercat.plerocottage.machine.client.recipebook.TeapotRecipeBookCategories;
import net.bittercat.plerocottage.machine.client.recipebook.FermenterRecipeBookCategories;
import net.bittercat.plerocottage.machine.client.recipebook.IceCreamMachineRecipeBookCategories;
import net.bittercat.plerocottage.machine.client.recipebook.RecipeBookIconModelProperties;
import net.bittercat.plerocottage.machine.compat.farmersdelight.CookingPotRecipeCompat;
import net.bittercat.plerocottage.machine.compat.farmersdelight.CuttingBoardRecipeCompat;
import net.bittercat.plerocottage.machine.compat.jei.RecipeOrderManager;
import net.bittercat.plerocottage.machine.compat.plerocottage.SlotInputLimitManager;
import net.bittercat.plerocottage.machine.compat.plerocottage.SmokingRecipeManager;
import net.bittercat.plerocottage.init.BlockEntityRegistry;
import net.bittercat.plerocottage.init.MenuRegistry;
import net.bittercat.plerocottage.init.ParticleTypeRegistry;

@OnlyIn(Dist.CLIENT)
public class ClientEventHandler {
    public static void handlerRegisterRecipeBookCategoriesEvent(RegisterRecipeBookCategoriesEvent event) {
        StockPotRecipeBookCategories.register(event);
        BlenderRecipeBookCategories.register(event);
        SaucepanAndWhiskRecipeBookCategories.register(event);
        OvenRecipeBookCategories.register(event);
        FryerRecipeBookCategories.register(event);
        TeapotRecipeBookCategories.register(event);
        FermenterRecipeBookCategories.register(event);
        IceCreamMachineRecipeBookCategories.register(event);
        // 这三种配方没有配方书界面：明确归到 UNKNOWN，否则每次同步配方时每条都会打一行警告
        event.registerRecipeCategoryFinder(RecipeRegistry.CUTTING_BOARD_SINGLE_RECIPE_TYPE.get(),
            recipe -> RecipeBookCategories.UNKNOWN);
        event.registerRecipeCategoryFinder(RecipeRegistry.CUTTING_BOARD_MULTIPLE_RECIPE_TYPE.get(),
            recipe -> RecipeBookCategories.UNKNOWN);
        event.registerRecipeCategoryFinder(RecipeRegistry.SHAKER_RECIPE_TYPE.get(),
            recipe -> RecipeBookCategories.UNKNOWN);
    }

    public static void handlerRegisterMenuScreens(RegisterMenuScreensEvent event) {
        event.register(MenuRegistry.ICE_CREAM_MACHINE.get(), IceCreamMachineScreen::new);
        event.register(MenuRegistry.FRYER.get(), FryerScreen::new);
        event.register(MenuRegistry.OVEN.get(), OvenScreen::new);
        event.register(MenuRegistry.TEAPOT.get(), TeapotScreen::new);
        event.register(MenuRegistry.FERMENTER.get(), FermenterScreen::new);
        event.register(MenuRegistry.BLENDER.get(), BlenderScreen::new);
        event.register(MenuRegistry.STOCK_POT.get(), StockPotScreen::new);
        event.register(MenuRegistry.SAUCEPAN_AND_WHISK.get(), SaucepanAndWhiskScreen::new);
    }

    public static void handlerFMLClientSetupEvent(FMLClientSetupEvent event) {
        event.enqueueWork(RecipeBookIconModelProperties::register);
    }

    public static void handlerEntityRenderersEvent$RegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(BlockEntityRegistry.ICE_CREAM_MACHINE.get(), IceCreamMachineBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(BlockEntityRegistry.FRYER.get(), FryerBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(BlockEntityRegistry.OVEN.get(), OvenBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(BlockEntityRegistry.BLENDER.get(), BlenderBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(BlockEntityRegistry.CUTTING_BOARD.get(), CuttingBoardBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(BlockEntityRegistry.SAUCEPAN_AND_WHISK.get(), SaucepanAndWhiskBlockEntityRenderer::new);
    }

    public static void handlerRecipesUpdatedEvent(RecipesUpdatedEvent event) {
        RecipeManager recipeManager = event.getRecipeManager();
        SmokingRecipeManager.init(recipeManager);
        MachineClientConfigSyncEvents.recipesUpdated(recipeManager);
        SlotInputLimitManager.init(recipeManager);
    }

    public static void handlerBuildCreativeModeTabContentsEvent(BuildCreativeModeTabContentsEvent event) {
        ResourceKey<CreativeModeTab> tabKey = event.getTabKey();
        if (!RecipeOrderManager.TAB_KEY.contains(tabKey)) {
            RecipeOrderManager.TAB_KEY.add(tabKey);
        } else {
            RecipeOrderManager.INITIALIZE = true;
        }
        if (!RecipeOrderManager.INITIALIZE) {
            event.getParentEntries().forEach(itemStack -> {
                if (!RecipeOrderManager.ITEM_ORDER.containsKey(itemStack.getItem())) {
                    RecipeOrderManager.ITEM_ORDER.put(itemStack.getItem(), RecipeOrderManager.INDEX);
                    RecipeOrderManager.INDEX++;
                }
            });
        }
    }

    public static void handlerRegisterParticleProvidersEvent(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ParticleTypeRegistry.COSY_STEAM.get(), SteamParticle.CosyProvider::new);
        event.registerSpriteSet(ParticleTypeRegistry.OIL_SPLASH.get(), OilSplashParticle.Provider::new);
    }

    public static void handlerAddPackFindersEvent(AddPackFindersEvent event) {
        if (event.getPackType() == PackType.CLIENT_RESOURCES) {
            event.addRepositorySource(new VanillaBlockPackRepositorySource());
            event.addRepositorySource(new FlatItemPackRepositorySource());
        }
    }
}
