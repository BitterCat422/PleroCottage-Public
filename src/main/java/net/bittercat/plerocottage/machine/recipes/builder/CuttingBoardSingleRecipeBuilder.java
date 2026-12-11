package net.bittercat.plerocottage.machine.recipes.builder;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.bittercat.plerocottage.machine.recipes.CuttingBoardSingleRecipe;

public class CuttingBoardSingleRecipeBuilder extends BaseRecipeBuilder {
    public final Ingredient tool;
    public final Ingredient input;
    public final Item output;
    public final int outputCount;
    public final Map<Item, Float> outgrowths;

    public CuttingBoardSingleRecipeBuilder(Ingredient tool, Ingredient input, Item output) {
        this(tool, input, output, 1, new HashMap<>());
    }

    public CuttingBoardSingleRecipeBuilder(Ingredient tool, Ingredient input, Item output, int outputCount) {
        this(tool, input, output, outputCount, new HashMap<>());
    }

    public CuttingBoardSingleRecipeBuilder(Ingredient tool, Ingredient input, Item output, int outputCount, Map<Item, Float> outgrowths) {
        this.tool = tool;
        this.input = input;
        this.output = output;
        this.outputCount = outputCount;
        this.outgrowths = outgrowths;
    }

    @Override
    public String getRecipePath() {
        return "cutting_board_single/";
    }

    @Override
    public Recipe<?> createResult() {
        Map<ItemStack, Float> stacks = new HashMap<>();
        this.outgrowths.forEach((item, chance) -> stacks.put(new ItemStack(item), chance));
        return new CuttingBoardSingleRecipe(this.tool, this.input,
            new ItemStack(this.output, this.outputCount), stacks);
    }
}
