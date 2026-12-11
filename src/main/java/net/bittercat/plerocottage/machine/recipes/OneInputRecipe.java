package net.bittercat.plerocottage.machine.recipes;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.util.RecipeMatcher;

public interface OneInputRecipe {
    NonNullList<Ingredient> getInput();

    default boolean isInputMatch(NonNullList<ItemStack> input) {
        return RecipeMatcher.findMatches(input, this.getInput()) != null;
    }
}
