package net.bittercat.plerocottage.machine.recipes.builder;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.bittercat.plerocottage.machine.recipes.BrightFermentationRecipe;

public class BrightFermentationRecipeBuilder extends BaseFermentationRecipeBuilder {
    public BrightFermentationRecipeBuilder(int cookingTime, NonNullList<Ingredient> input, Item output) {
        super(cookingTime, input, output);
    }

    public BrightFermentationRecipeBuilder(int cookingTime, Ingredient container, NonNullList<Ingredient> input, Item output) {
        super(cookingTime, container, input, output);
    }

    @Override
    public String getRecipePath() {
        return "bright_fermentation/";
    }

    @Override
    public Recipe<?> createResult() {
        return new BrightFermentationRecipe(this.maxCookingTime, this.container, this.input, new ItemStack(this.output));
    }
}