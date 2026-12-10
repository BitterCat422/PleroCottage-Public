package net.bittercat.plerocottage.machine.recipes;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeInput;

public abstract class BaseRecipe<T extends RecipeInput> implements Recipe<T> {
    public final ItemStack output;

    public BaseRecipe(ItemStack output) {
        this.output = output;
    }

    protected static NonNullList<Ingredient> padIngredients(NonNullList<Ingredient> list, int size) {
        if (list.size() >= size) {
            return list;
        }
        NonNullList<Ingredient> padded = NonNullList.withSize(size, Ingredient.EMPTY);
        for (int i = 0; i < list.size(); i++) {
            padded.set(i, list.get(i));
        }
        return padded;
    }

    @Override
    public ItemStack assemble(T input, HolderLookup.Provider registries) {
        return this.output.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return this.output;
    }
}
