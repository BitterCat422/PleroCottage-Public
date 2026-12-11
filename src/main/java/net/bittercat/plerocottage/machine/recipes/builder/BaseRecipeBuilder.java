package net.bittercat.plerocottage.machine.recipes.builder;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Recipe;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.bittercat.plerocottage.machine.PleroCottageMachine;

public abstract class BaseRecipeBuilder {
    public abstract String getRecipePath();

    public abstract Recipe<?> createResult();

    public void save(RecipeOutput recipeOutput, Item item) {
        this.save(recipeOutput, BuiltInRegistries.ITEM.getKey(item));
    }

    public void save(RecipeOutput recipeOutput, ResourceLocation location) {
        ResourceLocation recipePath = ResourceLocation.fromNamespaceAndPath(PleroCottageMachine.MOD_ID,
            location.withPrefix(this.getRecipePath()).getPath());
        recipeOutput.accept(recipePath, this.createResult(), null);
    }
}
