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

public final class TeapotRecipeBookCategories {
    public static final RecipeBookCategories SEARCH = RecipeBookCategories.valueOf("PLEROCOTTAGE_TEAPOT_SEARCH");
    public static final RecipeBookCategories RECIPES = RecipeBookCategories.valueOf("PLEROCOTTAGE_TEAPOT_RECIPES");

    private TeapotRecipeBookCategories() {
    }

    public static void register(RegisterRecipeBookCategoriesEvent event) {
        event.registerBookCategories(
                PleroCottageMachine.RECIPE_TYPE_TEAPOT,
                ImmutableList.of(SEARCH, RECIPES)
        );
        event.registerAggregateCategory(SEARCH, ImmutableList.of(RECIPES));
        event.registerRecipeCategoryFinder(
                RecipeRegistry.TEAPOT_RECIPE_TYPE.get(),
                recipe -> RECIPES
        );
    }
}
