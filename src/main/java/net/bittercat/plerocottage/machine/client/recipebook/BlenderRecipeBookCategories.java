package net.bittercat.plerocottage.machine.client.recipebook;

import com.google.common.collect.ImmutableList;
import net.minecraft.client.RecipeBookCategories;
import net.neoforged.neoforge.client.event.RegisterRecipeBookCategoriesEvent;
import net.bittercat.plerocottage.machine.PleroCottageMachine;
import net.bittercat.plerocottage.init.RecipeRegistry;

public final class BlenderRecipeBookCategories {
    public static final RecipeBookCategories SEARCH =
        RecipeBookCategories.valueOf("PLEROCOTTAGE_BLENDER_SEARCH");
    public static final RecipeBookCategories RECIPES =
        RecipeBookCategories.valueOf("PLEROCOTTAGE_BLENDER_RECIPES");

    private BlenderRecipeBookCategories() {
    }

    public static void register(RegisterRecipeBookCategoriesEvent event) {
        event.registerBookCategories(
                PleroCottageMachine.RECIPE_TYPE_BLENDER,
                ImmutableList.of(SEARCH, RECIPES)
        );
        event.registerAggregateCategory(SEARCH, ImmutableList.of(RECIPES));
        event.registerRecipeCategoryFinder(RecipeRegistry.BLENDER_RECIPE_TYPE.get(), recipe -> RECIPES);
    }
}
