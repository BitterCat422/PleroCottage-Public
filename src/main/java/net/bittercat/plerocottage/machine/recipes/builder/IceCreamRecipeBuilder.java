package net.bittercat.plerocottage.machine.recipes.builder;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.neoforged.neoforge.fluids.FluidStack;
import net.bittercat.plerocottage.machine.recipes.IceCreamRecipe;

public class IceCreamRecipeBuilder extends BaseRecipeBuilder {
    public final FluidStack fluidStack;
    public final Ingredient container;
    public final NonNullList<Ingredient> input;
    public final Item output;

    public IceCreamRecipeBuilder(FluidStack fluidStack, NonNullList<Ingredient> input, Item output) {
        this(fluidStack, Ingredient.EMPTY, input, output);
    }

    public IceCreamRecipeBuilder(FluidStack fluidStack, Ingredient container, NonNullList<Ingredient> input, Item output) {
        this.fluidStack = fluidStack;
        this.container = container;
        this.input = input;
        this.output = output;
    }

    @Override
    public String getRecipePath() {
        return "ice_cream/";
    }

    @Override
    public Recipe<?> createResult() {
        return new IceCreamRecipe(!this.input.isEmpty() && this.input.size() > 1 && !this.input.get(1).isEmpty(),
            this.fluidStack, this.container, this.input, new ItemStack(this.output));
    }
}
