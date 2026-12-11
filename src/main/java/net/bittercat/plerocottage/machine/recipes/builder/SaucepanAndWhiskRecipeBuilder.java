package net.bittercat.plerocottage.machine.recipes.builder;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.bittercat.plerocottage.machine.recipes.SaucepanAndWhiskRecipe;

import static net.bittercat.plerocottage.machine.recipes.SaucepanAndWhiskRecipe.HeatState;

public class SaucepanAndWhiskRecipeBuilder extends BaseRecipeBuilder {
    public final HeatState heatState;
    public final Ingredient container;
    public final NonNullList<Ingredient> mainInput;
    public final NonNullList<Ingredient> secondaryInput;
    public final Item output;

    public SaucepanAndWhiskRecipeBuilder(HeatState heatState, Ingredient container, NonNullList<Ingredient> mainInput, NonNullList<Ingredient> secondaryInput, Item output) {
        this.heatState = heatState;
        this.container = container;
        this.mainInput = mainInput;
        this.secondaryInput = secondaryInput;
        this.output = output;
    }

    @Override
    public String getRecipePath() {
        return "saucepan_and_whisk/";
    }

    @Override
    public Recipe<?> createResult() {
        return new SaucepanAndWhiskRecipe(this.heatState.name(), this.container, this.mainInput,
            this.secondaryInput, new ItemStack(this.output));
    }
}
