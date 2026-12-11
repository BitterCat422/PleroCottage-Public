package net.bittercat.plerocottage.machine.recipes.builder;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.bittercat.plerocottage.machine.recipes.NormalFermentationRecipe;

public class NormalFermentationRecipeBuilder extends BaseFermentationRecipeBuilder {
    public NormalFermentationRecipeBuilder(int cookingTime, NonNullList<Ingredient> input, Item output) {
        super(cookingTime, input, output);
    }

    public NormalFermentationRecipeBuilder(int cookingTime, Ingredient container, NonNullList<Ingredient> input, Item output) {
        super(cookingTime, container, input, output);
    }

    @Override
    public String getRecipePath() {
        return "normal_fermentation/";
    }

    @Override
    public Recipe<?> createResult() {
        return new NormalFermentationRecipe(this.maxCookingTime, this.container, this.input, new ItemStack(this.output));
    }
}