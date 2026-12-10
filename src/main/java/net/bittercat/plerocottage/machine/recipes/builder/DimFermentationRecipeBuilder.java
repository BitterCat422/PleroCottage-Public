package net.bittercat.plerocottage.machine.recipes.builder;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.bittercat.plerocottage.machine.recipes.DimFermentationRecipe;

public class DimFermentationRecipeBuilder extends BaseFermentationRecipeBuilder {
    public DimFermentationRecipeBuilder(int cookingTime, NonNullList<Ingredient> input, Item output) {
        super(cookingTime, input, output);
    }

    public DimFermentationRecipeBuilder(int cookingTime, Ingredient container, NonNullList<Ingredient> input, Item output) {
        super(cookingTime, container, input, output);
    }

    @Override
    public String getRecipePath() {
        return "dim_fermentation/";
    }

    @Override
    public Recipe<?> createResult() {
        return new DimFermentationRecipe(this.maxCookingTime, this.container, this.input, new ItemStack(this.output));
    }
}