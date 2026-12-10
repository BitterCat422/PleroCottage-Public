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

public class NormalFermentationRecipe extends BaseFermentationRecipe {
    public static final FermenterBlockEntity.LightState LIGHT_STATE = FermenterBlockEntity.LightState.NORMAL;

    public NormalFermentationRecipe(int cookingTime, Ingredient container, NonNullList<Ingredient> input, ItemStack output) {
        super(LIGHT_STATE, cookingTime, container, input, output);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return RecipeRegistry.NORMAL_FERMENTATION_RECIPE_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return RecipeRegistry.NORMAL_FERMENTATION_RECIPE_TYPE.get();
    }

    public static class Serializer extends BaseFermentationRecipeSerializer<NormalFermentationRecipe> {
        @Override
        public NormalFermentationRecipe createRecipe(int cookingTime, Ingredient container, NonNullList<Ingredient> input, ItemStack output) {
            return new NormalFermentationRecipe(cookingTime, container, input, output);
        }

        @Override
        public MapCodec<NormalFermentationRecipe> codec() {
            return this.mapCodec();
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, NormalFermentationRecipe> streamCodec() {
            return this.networkCodec();
        }
    }
}