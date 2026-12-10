package net.bittercat.plerocottage.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.bittercat.plerocottage.PleroCottage;
import net.bittercat.plerocottage.machine.recipes.*;

public final class RecipeRegistry {
    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES = DeferredRegister.create(Registries.RECIPE_TYPE, PleroCottage.MODID);
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, PleroCottage.MODID);

    public static final DeferredHolder<RecipeType<?>, RecipeType<IceCreamRecipe>> ICE_CREAM_RECIPE_TYPE = registerRecipeType("ice_cream");
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<IceCreamRecipe>> ICE_CREAM_RECIPE_SERIALIZER = RECIPE_SERIALIZERS.register("ice_cream", IceCreamRecipe.Serializer::new);

    public static final DeferredHolder<RecipeType<?>, RecipeType<FastFryRecipe>> FAST_FRY_RECIPE_TYPE = registerRecipeType("fast_fry");
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<FastFryRecipe>> FAST_FRY_RECIPE_SERIALIZER = RECIPE_SERIALIZERS.register("fast_fry", FastFryRecipe.Serializer::new);

    public static final DeferredHolder<RecipeType<?>, RecipeType<SlowFryRecipe>> SLOW_FRY_RECIPE_TYPE = registerRecipeType("slow_fry");
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<SlowFryRecipe>> SLOW_FRY_RECIPE_SERIALIZER = RECIPE_SERIALIZERS.register("slow_fry", SlowFryRecipe.Serializer::new);

    public static final DeferredHolder<RecipeType<?>, RecipeType<OvenRecipe>> OVEN_RECIPE_TYPE = registerRecipeType("oven");
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<OvenRecipe>> OVEN_RECIPE_SERIALIZER = RECIPE_SERIALIZERS.register("oven", OvenRecipe.Serializer::new);

    public static final DeferredHolder<RecipeType<?>, RecipeType<TeapotRecipe>> TEAPOT_RECIPE_TYPE = registerRecipeType("teapot");
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<TeapotRecipe>> TEAPOT_RECIPE_SERIALIZER = RECIPE_SERIALIZERS.register("teapot", TeapotRecipe.Serializer::new);

    public static final DeferredHolder<RecipeType<?>, RecipeType<DimFermentationRecipe>> DIM_FERMENTATION_RECIPE_TYPE = registerRecipeType("dim_fermentation");
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<DimFermentationRecipe>> DIM_FERMENTATION_RECIPE_SERIALIZER = RECIPE_SERIALIZERS.register("dim_fermentation", DimFermentationRecipe.Serializer::new);

    public static final DeferredHolder<RecipeType<?>, RecipeType<NormalFermentationRecipe>> NORMAL_FERMENTATION_RECIPE_TYPE = registerRecipeType("normal_fermentation");
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<NormalFermentationRecipe>> NORMAL_FERMENTATION_RECIPE_SERIALIZER = RECIPE_SERIALIZERS.register("normal_fermentation", NormalFermentationRecipe.Serializer::new);

    public static final DeferredHolder<RecipeType<?>, RecipeType<BrightFermentationRecipe>> BRIGHT_FERMENTATION_RECIPE_TYPE = registerRecipeType("bright_fermentation");
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<BrightFermentationRecipe>> BRIGHT_FERMENTATION_RECIPE_SERIALIZER = RECIPE_SERIALIZERS.register("bright_fermentation", BrightFermentationRecipe.Serializer::new);

    public static final DeferredHolder<RecipeType<?>, RecipeType<BlenderRecipe>> BLENDER_RECIPE_TYPE = registerRecipeType("blender");
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<BlenderRecipe>> BLENDER_RECIPE_SERIALIZER = RECIPE_SERIALIZERS.register("blender", BlenderRecipe.Serializer::new);

    public static final DeferredHolder<RecipeType<?>, RecipeType<CuttingBoardSingleRecipe>> CUTTING_BOARD_SINGLE_RECIPE_TYPE = registerRecipeType("cutting_board_single");
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<CuttingBoardSingleRecipe>> CUTTING_BOARD_SINGLE_RECIPE_SERIALIZER = RECIPE_SERIALIZERS.register("cutting_board_single", CuttingBoardSingleRecipe.Serializer::new);

    public static final DeferredHolder<RecipeType<?>, RecipeType<CuttingBoardMultipleRecipe>> CUTTING_BOARD_MULTIPLE_RECIPE_TYPE = registerRecipeType("cutting_board_multiple");
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<CuttingBoardMultipleRecipe>> CUTTING_BOARD_MULTIPLE_RECIPE_SERIALIZER = RECIPE_SERIALIZERS.register("cutting_board_multiple", CuttingBoardMultipleRecipe.Serializer::new);

    public static final DeferredHolder<RecipeType<?>, RecipeType<StockPotRecipe>> STOCK_POT_RECIPE_TYPE = registerRecipeType("stock_pot");
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<StockPotRecipe>> STOCK_POT_RECIPE_SERIALIZER = RECIPE_SERIALIZERS.register("stock_pot", StockPotRecipe.Serializer::new);

    public static final DeferredHolder<RecipeType<?>, RecipeType<SaucepanAndWhiskRecipe>> SAUCEPAN_AND_WHISK_RECIPE_TYPE = registerRecipeType("saucepan_and_whisk");
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<SaucepanAndWhiskRecipe>> SAUCEPAN_AND_WHISK_RECIPE_SERIALIZER = RECIPE_SERIALIZERS.register("saucepan_and_whisk", SaucepanAndWhiskRecipe.Serializer::new);

    public static final DeferredHolder<RecipeType<?>, RecipeType<ShakerRecipe>> SHAKER_RECIPE_TYPE = registerRecipeType("shaker");
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<ShakerRecipe>> SHAKER_RECIPE_SERIALIZER = RECIPE_SERIALIZERS.register("shaker", ShakerRecipe.Serializer::new);

    public static <T extends Recipe<?>> DeferredHolder<RecipeType<?>, RecipeType<T>> registerRecipeType(String name) {
        return RECIPE_TYPES.register(name, () -> new RecipeType<>() {
            @Override
            public String toString() {
                return name;
            }
        });
    }
}
