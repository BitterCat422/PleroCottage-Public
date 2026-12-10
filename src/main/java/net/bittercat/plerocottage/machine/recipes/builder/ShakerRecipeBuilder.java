package net.bittercat.plerocottage.machine.recipes.builder;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.bittercat.plerocottage.machine.recipes.ShakerRecipe;

public class ShakerRecipeBuilder extends BaseRecipeBuilder {
    public final Ingredient container;
    public final NonNullList<Ingredient> input;
    public final Item output;

    public ShakerRecipeBuilder(Ingredient container, NonNullList<Ingredient> input, Item output) {
        this.container = container;
        this.input = input;
        this.output = output;
    }

    @Override
    public String getRecipePath() {
        return "shaker/";
    }

    @Override
    public Recipe<?> createResult() {
        return new ShakerRecipe(this.container, this.input, new ItemStack(this.output));
    }
}
