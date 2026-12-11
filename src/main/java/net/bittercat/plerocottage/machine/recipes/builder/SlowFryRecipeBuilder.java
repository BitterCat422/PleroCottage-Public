package net.bittercat.plerocottage.machine.recipes.builder;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.bittercat.plerocottage.machine.recipes.SlowFryRecipe;

public class SlowFryRecipeBuilder extends BaseRecipeBuilder {
    public final Ingredient input;
    public final Item output;

    public SlowFryRecipeBuilder(Ingredient input, Item output) {
        this.input = input;
        this.output = output;
    }

    @Override
    public String getRecipePath() {
        return "slow_fry/";
    }

    @Override
    public Recipe<?> createResult() {
        return new SlowFryRecipe(this.input, new ItemStack(this.output));
    }
}
