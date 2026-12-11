package net.bittercat.plerocottage.machine.recipes.builder;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.bittercat.plerocottage.machine.recipes.TeapotRecipe;

public class TeapotRecipeBuilder extends BaseRecipeBuilder {
    public final Ingredient container;
    public final NonNullList<Ingredient> input;
    public final Item output;

    public TeapotRecipeBuilder(Ingredient container, NonNullList<Ingredient> input, Item output) {
        this.container = container;
        this.input = input;
        this.output = output;
    }

    @Override
    public String getRecipePath() {
        return "teapot/";
    }

    @Override
    public Recipe<?> createResult() {
        return new TeapotRecipe(this.container, this.input, new ItemStack(this.output));
    }
}
