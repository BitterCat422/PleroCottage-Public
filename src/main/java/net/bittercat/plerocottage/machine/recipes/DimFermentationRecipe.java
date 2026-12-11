package net.bittercat.plerocottage.machine.recipes;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.bittercat.plerocottage.machine.blockentities.FermenterBlockEntity;
import net.bittercat.plerocottage.init.RecipeRegistry;

public class DimFermentationRecipe extends BaseFermentationRecipe {
    public static final FermenterBlockEntity.LightState LIGHT_STATE = FermenterBlockEntity.LightState.DIM;

    public DimFermentationRecipe(int cookingTime, Ingredient container, NonNullList<Ingredient> input, ItemStack output) {
        super(LIGHT_STATE, cookingTime, container, input, output);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return RecipeRegistry.DIM_FERMENTATION_RECIPE_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return RecipeRegistry.DIM_FERMENTATION_RECIPE_TYPE.get();
    }

    public static class Serializer extends BaseFermentationRecipeSerializer<DimFermentationRecipe> {
        @Override
        public DimFermentationRecipe createRecipe(int cookingTime, Ingredient container, NonNullList<Ingredient> input, ItemStack output) {
            return new DimFermentationRecipe(cookingTime, container, input, output);
        }

        @Override
        public MapCodec<DimFermentationRecipe> codec() {
            return this.mapCodec();
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, DimFermentationRecipe> streamCodec() {
            return this.networkCodec();
        }
    }
}