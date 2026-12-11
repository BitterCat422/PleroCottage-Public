package net.bittercat.plerocottage.machine.recipes;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.bittercat.plerocottage.init.RecipeRegistry;

import java.util.Map;

import static net.bittercat.plerocottage.machine.blockentities.CuttingBoardBlockEntity.CuttingBoardCraftContainer;
import static net.bittercat.plerocottage.machine.blockentities.CuttingBoardBlockEntity.ITEMS_SIZE;

public class CuttingBoardMultipleRecipe extends BaseRecipe<CuttingBoardCraftContainer> implements OneInputRecipe, HasListOutgrowthRecipe {
    public final boolean isShaped;
    public final Ingredient tool;
    public final NonNullList<Ingredient> input;
    public final Map<ItemStack, Float> outgrowths;

    public CuttingBoardMultipleRecipe(boolean isShaped, Ingredient tool, NonNullList<Ingredient> input, ItemStack output, Map<ItemStack, Float> outgrowths) {
        super(output);
        this.tool = tool;
        this.isShaped = isShaped;
        this.input = padIngredients(input, ITEMS_SIZE);
        this.outgrowths = outgrowths;
    }

    public boolean hasTool() {
        return !this.tool.isEmpty();
    }

    public boolean isToolMatch(ItemStack itemStack) {
        return this.tool.test(itemStack);
    }

    @Override
    public boolean matches(CuttingBoardCraftContainer pContainer, Level pLevel) {
        if (!this.isToolMatch(pContainer.tool)) return false;
        if (isShaped) {
            for (int i = 0; i < this.input.size(); i++) {
                if (!this.input.get(i).test(pContainer.getAllItem().get(i))) {
                    return false;
                }
            }
            return true;
        }
        return this.isInputMatch(pContainer.getAllItem());
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return RecipeRegistry.CUTTING_BOARD_MULTIPLE_RECIPE_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return RecipeRegistry.CUTTING_BOARD_MULTIPLE_RECIPE_TYPE.get();
    }

    @Override
    public NonNullList<Ingredient> getInput() {
        return this.input;
    }

    @Override
    public Map<ItemStack, Float> getOutgrowths() {
        return this.outgrowths;
    }

    public static class Serializer extends BaseRecipeSerializer<CuttingBoardMultipleRecipe> {
        private static final MapCodec<CuttingBoardMultipleRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.BOOL.fieldOf("isShaped").forGetter(recipe -> recipe.isShaped),
            OPTIONAL_INGREDIENT_CODEC.optionalFieldOf("tool", Ingredient.EMPTY).forGetter(recipe -> recipe.tool),
            INGREDIENT_LIST_CODEC.fieldOf("input").forGetter(recipe -> recipe.input),
            ItemStack.CODEC.fieldOf("output").forGetter(recipe -> recipe.output),
            HasListOutgrowthRecipe.OUTGROWTHS_CODEC.optionalFieldOf("outgrowths", Map.of()).forGetter(recipe -> recipe.outgrowths)
        ).apply(instance, CuttingBoardMultipleRecipe::new));

        private static final StreamCodec<RegistryFriendlyByteBuf, CuttingBoardMultipleRecipe> STREAM_CODEC =
            StreamCodec.composite(
                ByteBufCodecs.BOOL, recipe -> recipe.isShaped,
                Ingredient.CONTENTS_STREAM_CODEC, recipe -> recipe.tool,
                INGREDIENT_LIST_STREAM_CODEC, recipe -> recipe.input,
                ItemStack.STREAM_CODEC, recipe -> recipe.output,
                HasListOutgrowthRecipe.OUTGROWTHS_STREAM_CODEC, recipe -> recipe.outgrowths,
                CuttingBoardMultipleRecipe::new);

        @Override
        public MapCodec<CuttingBoardMultipleRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, CuttingBoardMultipleRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
