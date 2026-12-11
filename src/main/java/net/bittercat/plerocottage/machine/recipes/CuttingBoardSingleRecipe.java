package net.bittercat.plerocottage.machine.recipes;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.bittercat.plerocottage.init.RecipeRegistry;

import java.util.Map;

import static net.bittercat.plerocottage.machine.blockentities.CuttingBoardBlockEntity.CuttingBoardCraftContainer;

public class CuttingBoardSingleRecipe extends BaseRecipe<CuttingBoardCraftContainer> implements SingleInputRecipe, HasListOutgrowthRecipe {
    public final Ingredient tool;
    public final Ingredient input;
    public final Map<ItemStack, Float> outgrowths;

    public CuttingBoardSingleRecipe(Ingredient tool, Ingredient input, ItemStack output, Map<ItemStack, Float> outgrowths) {
        super(output);
        this.tool = tool;
        this.input = input;
        this.outgrowths = outgrowths;
    }

    @Override
    public boolean matches(CuttingBoardCraftContainer pContainer, Level pLevel) {
        if (!this.tool.test(pContainer.tool)) return false;
        return this.isInputMatch(pContainer.getMaterial());
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return RecipeRegistry.CUTTING_BOARD_SINGLE_RECIPE_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return RecipeRegistry.CUTTING_BOARD_SINGLE_RECIPE_TYPE.get();
    }

    @Override
    public Ingredient getInput() {
        return this.input;
    }

    @Override
    public Map<ItemStack, Float> getOutgrowths() {
        return this.outgrowths;
    }

    public static class Serializer extends BaseRecipeSerializer<CuttingBoardSingleRecipe> {
        private static final MapCodec<CuttingBoardSingleRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Ingredient.CODEC_NONEMPTY.fieldOf("tool").forGetter(recipe -> recipe.tool),
            Ingredient.CODEC_NONEMPTY.fieldOf("input").forGetter(recipe -> recipe.input),
            ItemStack.CODEC.fieldOf("output").forGetter(recipe -> recipe.output),
            HasListOutgrowthRecipe.OUTGROWTHS_CODEC.optionalFieldOf("outgrowths", Map.of()).forGetter(recipe -> recipe.outgrowths)
        ).apply(instance, CuttingBoardSingleRecipe::new));

        private static final StreamCodec<RegistryFriendlyByteBuf, CuttingBoardSingleRecipe> STREAM_CODEC =
            StreamCodec.composite(
                Ingredient.CONTENTS_STREAM_CODEC, recipe -> recipe.tool,
                Ingredient.CONTENTS_STREAM_CODEC, recipe -> recipe.input,
                ItemStack.STREAM_CODEC, recipe -> recipe.output,
                HasListOutgrowthRecipe.OUTGROWTHS_STREAM_CODEC, recipe -> recipe.outgrowths,
                CuttingBoardSingleRecipe::new);

        @Override
        public MapCodec<CuttingBoardSingleRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, CuttingBoardSingleRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
