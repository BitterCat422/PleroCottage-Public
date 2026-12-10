package net.bittercat.plerocottage.machine.client.recipebook;

import com.google.common.base.Suppliers;
import com.google.common.collect.ImmutableList;
import net.minecraft.client.RecipeBookCategories;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.client.event.RegisterRecipeBookCategoriesEvent;
import net.bittercat.plerocottage.machine.PleroCottageMachine;
import net.bittercat.plerocottage.init.BlockRegistry;
import net.bittercat.plerocottage.init.RecipeRegistry;

import java.util.function.Supplier;

public final class IceCreamMachineRecipeBookCategories {
    public static final RecipeBookCategories SEARCH = RecipeBookCategories.valueOf("PLEROCOTTAGE_ICE_CREAM_MACHINE_SEARCH");
    public static final RecipeBookCategories RECIPES = RecipeBookCategories.valueOf("PLEROCOTTAGE_ICE_CREAM_MACHINE_RECIPES");

    private IceCreamMachineRecipeBookCategories() {
    }

    public static void register(RegisterRecipeBookCategoriesEvent event) {
        event.registerBookCategories(PleroCottageMachine.RECIPE_TYPE_ICE_CREAM_MACHINE,
                ImmutableList.of(SEARCH, RECIPES));
        event.registerAggregateCategory(SEARCH, ImmutableList.of(RECIPES));
        event.registerRecipeCategoryFinder(RecipeRegistry.ICE_CREAM_RECIPE_TYPE.get(),
                recipe -> RECIPES);
    }
}
