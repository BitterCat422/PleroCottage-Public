package net.bittercat.plerocottage.machine.client.recipebook;

import com.google.common.base.Suppliers;
import com.google.common.collect.ImmutableList;
import net.minecraft.client.RecipeBookCategories;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.client.event.RegisterRecipeBookCategoriesEvent;
import net.bittercat.plerocottage.machine.PleroCottageMachine;
import net.bittercat.plerocottage.machine.compat.farmersdelight.FarmersDelightCompat;
import net.bittercat.plerocottage.init.ItemRegistry;
import net.bittercat.plerocottage.init.RecipeRegistry;
import vectorwing.farmersdelight.client.recipebook.RecipeCategories;
import vectorwing.farmersdelight.common.registry.ModItems;

import java.util.function.Supplier;
import java.util.List;

public final class StockPotRecipeBookCategories {
    public static final RecipeBookCategories SEARCH = RecipeBookCategories.valueOf("PLEROCOTTAGE_STOCK_POT_SEARCH");
    private static final RecipeBookCategories NATIVE_SEARCH =
        RecipeBookCategories.valueOf("PLEROCOTTAGE_STOCK_POT_NATIVE_SEARCH");
    public static final RecipeBookCategories NATIVE_RECIPES = RecipeBookCategories.valueOf("PLEROCOTTAGE_STOCK_POT_NATIVE_RECIPES");
    public static final RecipeBookCategories FARMERS_DELIGHT_RECIPES =
        RecipeBookCategories.valueOf("PLEROCOTTAGE_STOCK_POT_FARMERS_DELIGHT_RECIPES");

    private StockPotRecipeBookCategories() {
    }

    public static List<RecipeBookCategories> categories() {
        if (FarmersDelightCompat.isLoad() && FarmersDelightCompat.canCookingPotCompat()) {
            return ImmutableList.of(SEARCH, NATIVE_RECIPES, FARMERS_DELIGHT_RECIPES);
        }
        return ImmutableList.of(NATIVE_SEARCH, NATIVE_RECIPES);
    }

    public static void register(RegisterRecipeBookCategoriesEvent event) {
        
        event.registerAggregateCategory(NATIVE_SEARCH, ImmutableList.of(NATIVE_RECIPES));
        event.registerBookCategories(
                PleroCottageMachine.RECIPE_TYPE_STOCK_POT,
                FarmersDelightCompat.isLoad()
                        ? ImmutableList.of(SEARCH, NATIVE_RECIPES, FARMERS_DELIGHT_RECIPES)
                        : ImmutableList.of(SEARCH, NATIVE_RECIPES)
        );
        event.registerAggregateCategory(SEARCH, FarmersDelightCompat.isLoad()
                ? ImmutableList.of(
                        NATIVE_RECIPES,
                        RecipeCategories.COOKING_MEALS,
                        RecipeCategories.COOKING_DRINKS,
                        RecipeCategories.COOKING_MISC
                )
                : ImmutableList.of(NATIVE_RECIPES));
        event.registerRecipeCategoryFinder(
                RecipeRegistry.STOCK_POT_RECIPE_TYPE.get(),
                recipe -> NATIVE_RECIPES
        );
        if (FarmersDelightCompat.isLoad()) {
            
            event.registerAggregateCategory(
                    FARMERS_DELIGHT_RECIPES,
                    ImmutableList.of(
                    RecipeCategories.COOKING_MEALS,
                    RecipeCategories.COOKING_DRINKS,
                    RecipeCategories.COOKING_MISC
                    )
            );
        }
    }
}
