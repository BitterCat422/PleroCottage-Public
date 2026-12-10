package net.bittercat.plerocottage.machine;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.loading.FMLEnvironment;
import net.minecraft.world.inventory.RecipeBookType;
import net.bittercat.plerocottage.PleroCottage;
import net.bittercat.plerocottage.machine.blockentities.MachineCapabilities;
import net.bittercat.plerocottage.machine.events.CommonEventManager;
import net.bittercat.plerocottage.machine.network.PleroCottageMachinePacket;
import net.bittercat.plerocottage.init.*;

public class PleroCottageMachine {
    public static final String MOD_ID = PleroCottage.MODID;
    public static final RecipeBookType RECIPE_TYPE_ICE_CREAM_MACHINE =
        RecipeBookType.valueOf("PLEROCOTTAGE_ICE_CREAM_MACHINE");
    public static final RecipeBookType RECIPE_TYPE_STOCK_POT =
        RecipeBookType.valueOf("PLEROCOTTAGE_STOCK_POT");
    public static final RecipeBookType RECIPE_TYPE_BLENDER =
        RecipeBookType.valueOf("PLEROCOTTAGE_BLENDER");
    public static final RecipeBookType RECIPE_TYPE_SAUCEPAN_AND_WHISK =
        RecipeBookType.valueOf("PLEROCOTTAGE_SAUCEPAN_AND_WHISK");
    public static final RecipeBookType RECIPE_TYPE_OVEN =
        RecipeBookType.valueOf("PLEROCOTTAGE_OVEN");
    public static final RecipeBookType RECIPE_TYPE_FRYER =
        RecipeBookType.valueOf("PLEROCOTTAGE_FRYER");
    public static final RecipeBookType RECIPE_TYPE_TEAPOT =
        RecipeBookType.valueOf("PLEROCOTTAGE_TEAPOT");
    public static final RecipeBookType RECIPE_TYPE_FERMENTER =
        RecipeBookType.valueOf("PLEROCOTTAGE_FERMENTER");

    public static void initialize(IEventBus modEventBus) {
        IEventBus forgeEventBus = NeoForge.EVENT_BUS;
        CommonEventManager.init(modEventBus, forgeEventBus);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            PleroCottageMachineClient.init(modEventBus, forgeEventBus);
        }
        net.bittercat.plerocottage.machine.init.VillagerRegistry.POT_TYPE.register(modEventBus);
        net.bittercat.plerocottage.machine.init.VillagerRegistry.VILLAGER_PROFESSION.register(modEventBus);
        modEventBus.addListener(MachineCapabilities::register);
        modEventBus.addListener(PleroCottageMachinePacket::register);
    }
}
