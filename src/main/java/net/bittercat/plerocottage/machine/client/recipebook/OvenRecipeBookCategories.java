package net.bittercat.plerocottage.machine.client.recipebook;

import com.google.common.base.Suppliers;
import com.google.common.collect.ImmutableList;
import net.minecraft.client.RecipeBookCategories;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.client.event.RegisterRecipeBookCategoriesEvent;
import net.bittercat.plerocottage.machine.PleroCottageMachine;
import net.bittercat.plerocottage.init.ItemRegistry;
import net.bittercat.plerocottage.init.RecipeRegistry;

import java.util.function.Supplier;

public final class OvenRecipeBookCategories {
    public static final RecipeBookCategories SEARCH = RecipeBookCategories.valueOf("PLEROCOTTAGE_OVEN_SEARCH");
    public static final RecipeBookCategories NATIVE_RECIPES = RecipeBookCategories.valueOf("PLEROCOTTAGE_OVEN_NATIVE_RECIPES");
    public static final RecipeBookCategories SMOKING_RECIPES = RecipeBookCategories.valueOf("PLEROCOTTAGE_OVEN_SMOKING_RECIPES");

    private OvenRecipeBookCategories() {
    }

    public static void register(RegisterRecipeBookCategoriesEvent event) {
        event.registerBookCategories(
                PleroCottageMachine.RECIPE_TYPE_OVEN,
                ImmutableList.of(SEARCH, NATIVE_RECIPES, SMOKING_RECIPES)
        );
        event.registerAggregateCategory(
                SEARCH,
                ImmutableList.of(NATIVE_RECIPES, RecipeBookCategories.SMOKER_FOOD)
        );
        event.registerRecipeCategoryFinder(
                RecipeRegistry.OVEN_RECIPE_TYPE.get(),
                recipe -> NATIVE_RECIPES
        );
        // 原版烟熏配方直接归入 SMOKER_FOOD，搜索页也必须聚合这个叶分类。
        event.registerAggregateCategory(SMOKING_RECIPES, ImmutableList.of(RecipeBookCategories.SMOKER_FOOD));
    }
}
