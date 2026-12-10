package net.bittercat.plerocottage.machine.recipes;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.bittercat.plerocottage.init.RecipeRegistry;

import static net.bittercat.plerocottage.machine.blockentities.FryerBlockEntity.*;

public class SlowFryRecipe extends BaseRecipe<FryerCraftContainer> implements SingleInputRecipe {
    public final Ingredient input;

    public SlowFryRecipe(Ingredient input, ItemStack output) {
        super(output);
        this.input = input;
    }

    @Override
    public boolean matches(FryerCraftContainer pContainer, Level pLevel) {
        if (pLevel.isClientSide()) return false;
        int cookingTime = pContainer.blockEntity.cookingTime;
        if (cookingTime < SLOW_COOKING_TIME || cookingTime > FAIL_COOKING_TIME)
            return false;
        return this.isInputMatch(pContainer.getItem());
    }

    @Override
    public ItemStack assemble(FryerCraftContainer pContainer, HolderLookup.Provider pRegistryAccess) {
        return this.output.copyWithCount(pContainer.getItem().getCount());
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return RecipeRegistry.SLOW_FRY_RECIPE_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return RecipeRegistry.SLOW_FRY_RECIPE_TYPE.get();
    }

    @Override
    public Ingredient getInput() {
        return this.input;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return NonNullList.of(Ingredient.EMPTY, this.input);
    }

    @Override
    public boolean isIncomplete() {
        return this.input.isEmpty();
    }

    public static class Serializer extends BaseRecipeSerializer<SlowFryRecipe> {
        private static final MapCodec<SlowFryRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Ingredient.CODEC_NONEMPTY.fieldOf("input").forGetter(recipe -> recipe.input),
            ItemStack.CODEC.fieldOf("output").forGetter(recipe -> recipe.output)
        ).apply(instance, SlowFryRecipe::new));

        private static final StreamCodec<RegistryFriendlyByteBuf, SlowFryRecipe> STREAM_CODEC = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC, recipe -> recipe.input,
            ItemStack.STREAM_CODEC, recipe -> recipe.output,
            SlowFryRecipe::new);

        @Override
        public MapCodec<SlowFryRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, SlowFryRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
