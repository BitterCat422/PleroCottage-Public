package net.bittercat.plerocottage.machine.recipes.builder;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.bittercat.plerocottage.machine.recipes.BlenderRecipe;

public class BlenderRecipeBuilder extends BaseRecipeBuilder {
    public final Ingredient container;
    public final NonNullList<Ingredient> mainInput;
    public final NonNullList<Ingredient> secondaryInput;
    public final Item output;
    public final int outputCount;
    public final Item outgrowth;
    public final float outgrowthChance;

    public BlenderRecipeBuilder(NonNullList<Ingredient> mainInput, NonNullList<Ingredient> secondaryInput, Item output) {
        this(Ingredient.EMPTY, mainInput, secondaryInput, output, 1, Items.AIR, 0);
    }

    public BlenderRecipeBuilder(NonNullList<Ingredient> mainInput, NonNullList<Ingredient> secondaryInput, Item output, Item outgrowth, float outgrowthChance) {
        this(Ingredient.EMPTY, mainInput, secondaryInput, output, 1, outgrowth, outgrowthChance);
    }

    public BlenderRecipeBuilder(Ingredient container, NonNullList<Ingredient> mainInput, NonNullList<Ingredient> secondaryInput, Item output) {
        this(container, mainInput, secondaryInput, output, 1, Items.AIR, 0);
    }

    public BlenderRecipeBuilder(Ingredient container, NonNullList<Ingredient> mainInput, NonNullList<Ingredient> secondaryInput, Item output, Item outgrowth, float outgrowthChance) {
        this(container, mainInput, secondaryInput, output, 1, outgrowth, outgrowthChance);
    }

    public BlenderRecipeBuilder(NonNullList<Ingredient> mainInput, NonNullList<Ingredient> secondaryInput, Item output, int outputCount) {
        this(Ingredient.EMPTY, mainInput, secondaryInput, output, outputCount, Items.AIR, 0);
    }

    public BlenderRecipeBuilder(NonNullList<Ingredient> mainInput, NonNullList<Ingredient> secondaryInput, Item output, int outputCount, Item outgrowth, float outgrowthChance) {
        this(Ingredient.EMPTY, mainInput, secondaryInput, output, outputCount, outgrowth, outgrowthChance);
    }

    public BlenderRecipeBuilder(Ingredient container, NonNullList<Ingredient> mainInput, NonNullList<Ingredient> secondaryInput, Item output, int outputCount) {
        this(container, mainInput, secondaryInput, output, outputCount, Items.AIR, 0);
    }

    public BlenderRecipeBuilder(Ingredient container, NonNullList<Ingredient> mainInput, NonNullList<Ingredient> secondaryInput, Item output, int outputCount, Item outgrowth, float outgrowthChance) {
        this.container = container;
        this.mainInput = mainInput;
        this.secondaryInput = secondaryInput;
        this.output = output;
        this.outputCount = outputCount;
        this.outgrowth = outgrowth;
        this.outgrowthChance = outgrowthChance;
    }

    @Override
    public String getRecipePath() {
        return "blender/";
    }

    @Override
    public Recipe<?> createResult() {
        return new BlenderRecipe(this.container, this.mainInput, this.secondaryInput,
            new ItemStack(this.output, this.outputCount),
            this.outgrowth == Items.AIR ? ItemStack.EMPTY : new ItemStack(this.outgrowth),
            this.outgrowthChance);
    }
}