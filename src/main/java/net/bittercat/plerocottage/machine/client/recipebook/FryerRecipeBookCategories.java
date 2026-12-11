package net.bittercat.plerocottage.machine.client.recipebook;

import com.google.common.base.Suppliers;
import com.google.common.collect.ImmutableList;
import net.minecraft.client.RecipeBookCategories;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.neoforge.client.event.RegisterRecipeBookCategoriesEvent;
import net.minecraft.nbt.CompoundTag;
import net.bittercat.plerocottage.machine.PleroCottageMachine;
import net.bittercat.plerocottage.init.ItemRegistry;
import net.bittercat.plerocottage.init.RecipeRegistry;

import java.util.function.Supplier;

public final class FryerRecipeBookCategories {
    public static final RecipeBookCategories SEARCH = RecipeBookCategories.valueOf("PLEROCOTTAGE_FRYER_SEARCH");
    public static final RecipeBookCategories FAST_RECIPES = RecipeBookCategories.valueOf("PLEROCOTTAGE_FRYER_FAST_RECIPES");
    public static final RecipeBookCategories SLOW_RECIPES = RecipeBookCategories.valueOf("PLEROCOTTAGE_FRYER_SLOW_RECIPES");
    public static final RecipeBookCategories SMOKING_RECIPES = RecipeBookCategories.valueOf("PLEROCOTTAGE_FRYER_SMOKING_RECIPES");

    private FryerRecipeBookCategories() {
    }

    private static ItemStack createIcon(String icon) {
        ItemStack stack = new ItemStack(ItemRegistry.FRYER.get());
        CompoundTag tag = new CompoundTag();
        tag.putString(RecipeBookIconModelProperties.NBT_KEY, icon);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        return stack;
    }

    public static void register(RegisterRecipeBookCategoriesEvent event) {
        event.registerBookCategories(
                PleroCottageMachine.RECIPE_TYPE_FRYER,
                ImmutableList.of(SEARCH, FAST_RECIPES, SLOW_RECIPES, SMOKING_RECIPES)
        );
        event.registerAggregateCategory(
                SEARCH,
                ImmutableList.of(FAST_RECIPES, SLOW_RECIPES, RecipeBookCategories.SMOKER_FOOD)
        );
        event.registerRecipeCategoryFinder(
                RecipeRegistry.FAST_FRY_RECIPE_TYPE.get(),
                recipe -> FAST_RECIPES
        );
        event.registerRecipeCategoryFinder(
                RecipeRegistry.SLOW_FRY_RECIPE_TYPE.get(),
                recipe -> SLOW_RECIPES
        );
        event.registerAggregateCategory(
                SMOKING_RECIPES,
                ImmutableList.of(RecipeBookCategories.SMOKER_FOOD)
        );
    }
}
