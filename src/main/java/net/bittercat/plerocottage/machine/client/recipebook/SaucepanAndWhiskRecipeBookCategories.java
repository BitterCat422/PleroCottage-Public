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

public final class SaucepanAndWhiskRecipeBookCategories {
    public static final RecipeBookCategories SEARCH = RecipeBookCategories.valueOf("PLEROCOTTAGE_SAUCEPAN_AND_WHISK_SEARCH");
    public static final RecipeBookCategories RECIPES =
        RecipeBookCategories.valueOf("PLEROCOTTAGE_SAUCEPAN_AND_WHISK_RECIPES");

    private SaucepanAndWhiskRecipeBookCategories() {
    }

    public static void register(RegisterRecipeBookCategoriesEvent event) {
        event.registerBookCategories(
                PleroCottageMachine.RECIPE_TYPE_SAUCEPAN_AND_WHISK,
                ImmutableList.of(SEARCH, RECIPES)
        );
        event.registerAggregateCategory(SEARCH, ImmutableList.of(RECIPES));
        event.registerRecipeCategoryFinder(
                RecipeRegistry.SAUCEPAN_AND_WHISK_RECIPE_TYPE.get(),
                recipe -> RECIPES
        );
    }
}
