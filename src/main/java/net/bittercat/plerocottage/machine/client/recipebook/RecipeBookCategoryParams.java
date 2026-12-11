package net.bittercat.plerocottage.machine.client.recipebook;

import java.util.List;
import java.util.function.Supplier;

import net.bittercat.plerocottage.init.ItemRegistry;
import net.minecraft.client.RecipeBookCategories;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.neoforged.fml.common.asm.enumextension.EnumProxy;

public final class RecipeBookCategoryParams {

    private RecipeBookCategoryParams() {
    }

    public static final EnumProxy<RecipeBookCategories> TEAPOT_SEARCH = proxy(Items.COMPASS);
    public static final EnumProxy<RecipeBookCategories> TEAPOT_RECIPES = proxy(ItemRegistry.TEAPOT::get);

    public static final EnumProxy<RecipeBookCategories> STOCK_POT_SEARCH = proxy(Items.COMPASS);
    public static final EnumProxy<RecipeBookCategories> STOCK_POT_NATIVE_SEARCH = proxy(Items.COMPASS);
    public static final EnumProxy<RecipeBookCategories> STOCK_POT_NATIVE_RECIPES = proxy(ItemRegistry.STOCK_POT::get);
    public static final EnumProxy<RecipeBookCategories> STOCK_POT_FARMERS_DELIGHT_RECIPES =
        proxy(() -> new ItemStack(Items.CAMPFIRE));

    public static final EnumProxy<RecipeBookCategories> SAUCEPAN_AND_WHISK_SEARCH = proxy(Items.COMPASS);
    public static final EnumProxy<RecipeBookCategories> SAUCEPAN_AND_WHISK_RECIPES =
        proxy(ItemRegistry.SAUCEPAN_AND_WHISK::get);

    public static final EnumProxy<RecipeBookCategories> OVEN_SEARCH = proxy(Items.COMPASS);
    public static final EnumProxy<RecipeBookCategories> OVEN_NATIVE_RECIPES = proxy(ItemRegistry.OVEN::get);
    public static final EnumProxy<RecipeBookCategories> OVEN_SMOKING_RECIPES = proxy(Items.SMOKER);

    public static final EnumProxy<RecipeBookCategories> ICE_CREAM_MACHINE_SEARCH = proxy(Items.COMPASS);
    public static final EnumProxy<RecipeBookCategories> ICE_CREAM_MACHINE_RECIPES =
        proxy(ItemRegistry.ICE_CREAM_MACHINE::get);

    public static final EnumProxy<RecipeBookCategories> FRYER_SEARCH = proxy(Items.COMPASS);
    public static final EnumProxy<RecipeBookCategories> FRYER_FAST_RECIPES = proxy(ItemRegistry.FRYER::get);
    public static final EnumProxy<RecipeBookCategories> FRYER_SLOW_RECIPES = proxy(ItemRegistry.FRYER::get);
    public static final EnumProxy<RecipeBookCategories> FRYER_SMOKING_RECIPES = proxy(Items.SMOKER);

    public static final EnumProxy<RecipeBookCategories> FERMENTER_SEARCH = proxy(Items.COMPASS);
    public static final EnumProxy<RecipeBookCategories> FERMENTER_DIM = proxy(ItemRegistry.FERMENTER::get);
    public static final EnumProxy<RecipeBookCategories> FERMENTER_NORMAL = proxy(ItemRegistry.FERMENTER::get);
    public static final EnumProxy<RecipeBookCategories> FERMENTER_BRIGHT = proxy(ItemRegistry.FERMENTER::get);

    public static final EnumProxy<RecipeBookCategories> BLENDER_SEARCH = proxy(Items.COMPASS);
    public static final EnumProxy<RecipeBookCategories> BLENDER_RECIPES = proxy(ItemRegistry.BLENDER::get);

    private static EnumProxy<RecipeBookCategories> proxy(Supplier<ItemStack> icon) {
        return new EnumProxy<>(RecipeBookCategories.class,
            (Supplier<List<ItemStack>>) () -> List.of(icon.get()));
    }

    private static EnumProxy<RecipeBookCategories> proxy(ItemLike icon) {
        return proxy(() -> new ItemStack(icon));
    }
}
