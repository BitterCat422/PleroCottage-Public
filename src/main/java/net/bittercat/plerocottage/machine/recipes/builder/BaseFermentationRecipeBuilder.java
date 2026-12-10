package net.bittercat.plerocottage.machine.recipes.builder;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;

public abstract class BaseFermentationRecipeBuilder extends BaseRecipeBuilder {
    public final int maxCookingTime;
    public final Ingredient container;
    public final NonNullList<Ingredient> input;
    public final Item output;

    public BaseFermentationRecipeBuilder(int maxCookingTime, NonNullList<Ingredient> input, Item output) {
        this(maxCookingTime, Ingredient.EMPTY, input, output);
    }

    public BaseFermentationRecipeBuilder(int maxCookingTime, Ingredient container, NonNullList<Ingredient> input, Item output) {
        this.maxCookingTime = maxCookingTime;
        this.container = container;
        this.input = input;
        this.output = output;
    }
}
