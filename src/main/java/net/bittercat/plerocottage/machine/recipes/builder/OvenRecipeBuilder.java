package net.bittercat.plerocottage.machine.recipes.builder;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.bittercat.plerocottage.machine.recipes.OvenRecipe;

public class OvenRecipeBuilder extends BaseRecipeBuilder {
    public final int temperature;
    public final int cookingTime;
    public final Ingredient container;
    public final NonNullList<Ingredient> input;
    public final Item output;
    public final int outputCount;

    public OvenRecipeBuilder(int temperature, int cookingTime, NonNullList<Ingredient> input,
                             Item output, int outputCount) {
        this(temperature, cookingTime, Ingredient.EMPTY, input, output, outputCount);
    }

    public OvenRecipeBuilder(int temperature, int cookingTime, Ingredient container,
                             NonNullList<Ingredient> input, Item output, int outputCount) {
        this.temperature = temperature;
        this.cookingTime = cookingTime;
        this.container = container;
        this.input = input;
        this.output = output;
        this.outputCount = outputCount;
    }

    @Override
    public String getRecipePath() {
        return "oven/";
    }

    @Override
    public Recipe<?> createResult() {
        return new OvenRecipe(this.temperature, this.cookingTime, this.container, this.input,
            new ItemStack(this.output, this.outputCount));
    }
}
