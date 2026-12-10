package net.bittercat.plerocottage.machine.recipes.builder;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.bittercat.plerocottage.machine.recipes.CuttingBoardMultipleRecipe;

public class CuttingBoardMultipleRecipeBuilder extends BaseRecipeBuilder {
    public final boolean isShaped;
    public final Ingredient tool;
    public final NonNullList<Ingredient> input;
    public final Item output;
    public final Map<Item, Float> outgrowths;

    public CuttingBoardMultipleRecipeBuilder(boolean isShaped, NonNullList<Ingredient> input, Item output) {
        this(isShaped, Ingredient.EMPTY, input, output, new HashMap<>());
    }

    public CuttingBoardMultipleRecipeBuilder(boolean isShaped, Ingredient tool, NonNullList<Ingredient> input, Item output) {
        this(isShaped, tool, input, output, new HashMap<>());
    }

    public CuttingBoardMultipleRecipeBuilder(boolean isShaped, Ingredient tool, NonNullList<Ingredient> input, Item output, Map<Item, Float> outgrowths) {
        this.isShaped = isShaped;
        this.tool = tool;
        this.input = input;
        this.output = output;
        this.outgrowths = outgrowths;
    }

    @Override
    public String getRecipePath() {
        return "cutting_board_multiple/";
    }

    @Override
    public Recipe<?> createResult() {
        Map<ItemStack, Float> stacks = new HashMap<>();
        this.outgrowths.forEach((item, chance) -> stacks.put(new ItemStack(item), chance));
        return new CuttingBoardMultipleRecipe(this.isShaped, this.tool, this.input, new ItemStack(this.output), stacks);
    }
}
