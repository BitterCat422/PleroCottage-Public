package net.bittercat.plerocottage.init;

import net.minecraft.core.registries.BuiltInRegistries;
import net.bittercat.plerocottage.PleroCottage;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.bittercat.plerocottage.machine.menus.*;

public final class MenuRegistry {

    public static final DeferredRegister<MenuType<?>> MENU_TYPES =
        DeferredRegister.create(BuiltInRegistries.MENU, PleroCottage.MODID);
    public static final DeferredRegister<MenuType<?>> MENU_TYPE = MENU_TYPES;
    public static final DeferredHolder<MenuType<?>, MenuType<IceCreamMachineMenu>> ICE_CREAM_MACHINE = MENU_TYPES.register("ice_cream_machine_menu", () -> IMenuTypeExtension.create(IceCreamMachineMenu::new));
    public static final DeferredHolder<MenuType<?>, MenuType<FryerMenu>> FRYER = MENU_TYPES.register("fryer", () -> IMenuTypeExtension.create(FryerMenu::new));
    public static final DeferredHolder<MenuType<?>, MenuType<OvenMenu>> OVEN = MENU_TYPES.register("oven", () -> IMenuTypeExtension.create(OvenMenu::new));
    public static final DeferredHolder<MenuType<?>, MenuType<TeapotMenu>> TEAPOT = MENU_TYPES.register("teapot", () -> IMenuTypeExtension.create(TeapotMenu::new));
    public static final DeferredHolder<MenuType<?>, MenuType<FermenterMenu>> FERMENTER = MENU_TYPES.register("fermenter", () -> IMenuTypeExtension.create(FermenterMenu::new));
    public static final DeferredHolder<MenuType<?>, MenuType<BlenderMenu>> BLENDER = MENU_TYPES.register("blender", () -> IMenuTypeExtension.create(BlenderMenu::new));
    public static final DeferredHolder<MenuType<?>, MenuType<StockPotMenu>> STOCK_POT = MENU_TYPES.register("stock_pot", () -> IMenuTypeExtension.create(StockPotMenu::new));
    public static final DeferredHolder<MenuType<?>, MenuType<SaucepanAndWhiskMenu>> SAUCEPAN_AND_WHISK = MENU_TYPES.register("saucepan_and_whisk", () -> IMenuTypeExtension.create(SaucepanAndWhiskMenu::new));

    private MenuRegistry() {
    }
}
