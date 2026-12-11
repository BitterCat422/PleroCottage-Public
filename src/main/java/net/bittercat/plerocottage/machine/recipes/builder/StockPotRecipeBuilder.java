package net.bittercat.plerocottage.machine.recipes.builder;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.bittercat.plerocottage.machine.recipes.StockPotRecipe;

public class StockPotRecipeBuilder extends BaseRecipeBuilder {
    public final int maxCookingTime;
    public final Ingredient container;
    public final NonNullList<Ingredient> mainInput;
    public final NonNullList<Ingredient> secondaryInput;
    public final Item output;

    public StockPotRecipeBuilder(int maxCookingTime, Ingredient container, NonNullList<Ingredient> mainInput, NonNullList<Ingredient> secondaryInput, Item output) {
        this.maxCookingTime = maxCookingTime;
        this.container = container;
        this.mainInput = mainInput;
        this.secondaryInput = secondaryInput;
        this.output = output;
    }

    @Override
    public String getRecipePath() {
        return "stock_pot/";
    }

    @Override
    public Recipe<?> createResult() {
        return new StockPotRecipe(this.maxCookingTime, this.container, this.mainInput, this.secondaryInput,
            new ItemStack(this.output));
    }
}
