package net.bittercat.plerocottage.machine.recipes;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.NonNullList;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.bittercat.plerocottage.machine.blockentities.BlenderBlockEntity;
import net.bittercat.plerocottage.machine.compat.plerocottage.PleroCottageCompat;
import net.bittercat.plerocottage.init.RecipeRegistry;

import static net.bittercat.plerocottage.machine.blockentities.BlenderBlockEntity.*;

public class BlenderRecipe extends BaseRecipe<BlenderBlockEntity> implements HasContainerItem, TwoInputRecipe, HasOutgrowthRecipe {
    public final Ingredient container;
    public final NonNullList<Ingredient> mainInput;
    public final NonNullList<Ingredient> secondaryInput;
    public final ItemStack outgrowth;
    public final float outgrowthChance;

    public BlenderRecipe(Ingredient container, NonNullList<Ingredient> mainInput, NonNullList<Ingredient> secondaryInput, ItemStack output, ItemStack outgrowth, float outgrowthChance) {
        super(output);
        this.container = container;
        this.mainInput = padIngredients(mainInput, MAIN_INPUT_SLOTS.length);
        this.secondaryInput = padIngredients(secondaryInput, SECONDARY_INPUT_SLOTS.length);
        this.outgrowth = outgrowth;
        this.outgrowthChance = outgrowthChance;
    }

    @Override
    public boolean matches(BlenderBlockEntity pContainer, Level pLevel) {
        if (pLevel.isClientSide()) return false;
        ItemStack container = pContainer.getItem(CONTAINER);
        if (this.hasContainer() && !this.isContainerMatch(container)) return false;
        if (this.hasContainer() && container.getCount() < this.output.getCount()) return false;
        return this.isInputMatch(pContainer.getMainInput(), pContainer.getSecondaryInput());
    }

    @Override
    public ItemStack assemble(BlenderBlockEntity pContainer, HolderLookup.Provider pRegistryAccess) {
        ItemStack output = this.output.copy();
        ItemStack outgrowth = this.outgrowth.copy();
        int count = Math.max(output.getCount(), outgrowth.getCount());
        int multiple = Math.min(pContainer.getMaxStackSize(), output.getMaxStackSize()) / count;
        for (int slot : INPUT_SLOTS) {
            ItemStack input = pContainer.getItem(slot);
            if (input.isEmpty()) continue;
            if (slot == CONTAINER) {
                // 不需要容器的配方不看容器槽，里面放着的瓶子既不限制批数也不会被消耗
                if (this.hasContainer()) {
                    multiple = Math.min(multiple, input.getCount() / count);
                }
                continue;
            }
            if (PleroCottageCompat.isDamageableMaterial(input)) {
                multiple = Math.min(multiple, input.getMaxDamage() - input.getDamageValue());
            } else {
                multiple = Math.min(multiple, input.getCount());
            }
        }
        pContainer.outputMultiple = multiple;
        return output.copyWithCount(count * multiple);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return RecipeRegistry.BLENDER_RECIPE_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return RecipeRegistry.BLENDER_RECIPE_TYPE.get();
    }

    @Override
    public Ingredient getContainer() {
        return this.container;
    }

    @Override
    public ItemStack getOutgrowth() {
        return this.outgrowth;
    }

    @Override
    public float getOutgrowthChance() {
        return this.outgrowthChance;
    }

    @Override
    public NonNullList<Ingredient> getMainInput() {
        return this.mainInput;
    }

    @Override
    public NonNullList<Ingredient> getSecondaryInput() {
        return this.secondaryInput;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> ingredients = NonNullList.withSize(
                MAIN_INPUT_SLOTS.length + SECONDARY_INPUT_SLOTS.length + 1, Ingredient.EMPTY
        );
        for (int index = 0; index < MAIN_INPUT_SLOTS.length; index++) {
            ingredients.set(index, this.mainInput.get(index));
        }
        for (int index = 0; index < SECONDARY_INPUT_SLOTS.length; index++) {
            ingredients.set(MAIN_INPUT_SLOTS.length + index, this.secondaryInput.get(index));
        }
        ingredients.set(MAIN_INPUT_SLOTS.length + SECONDARY_INPUT_SLOTS.length, this.container);
        return ingredients;
    }

    @Override
    public boolean isIncomplete() {
        return false;
    }

    public static class Serializer extends BaseRecipeSerializer<BlenderRecipe> {
        private static final MapCodec<BlenderRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            OPTIONAL_INGREDIENT_CODEC.optionalFieldOf("container", Ingredient.EMPTY).forGetter(recipe -> recipe.container),
            INGREDIENT_LIST_CODEC.fieldOf("mainInput").forGetter(recipe -> recipe.mainInput),
            INGREDIENT_LIST_CODEC.optionalFieldOf("secondaryInput",
                NonNullList.withSize(SECONDARY_INPUT_SLOTS.length, Ingredient.EMPTY)).forGetter(recipe -> recipe.secondaryInput),
            ItemStack.CODEC.fieldOf("output").forGetter(recipe -> recipe.output),
            ItemStack.CODEC.optionalFieldOf("outgrowth", ItemStack.EMPTY).forGetter(recipe -> recipe.outgrowth),
            Codec.FLOAT.optionalFieldOf("outgrowthChance", 0.0F).forGetter(recipe -> recipe.outgrowthChance)
        ).apply(instance, BlenderRecipe::new));

        private static final StreamCodec<RegistryFriendlyByteBuf, BlenderRecipe> STREAM_CODEC = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC, recipe -> recipe.container,
            INGREDIENT_LIST_STREAM_CODEC, recipe -> recipe.mainInput,
            INGREDIENT_LIST_STREAM_CODEC, recipe -> recipe.secondaryInput,
            ItemStack.STREAM_CODEC, recipe -> recipe.output,
            ItemStack.OPTIONAL_STREAM_CODEC, recipe -> recipe.outgrowth,
            ByteBufCodecs.FLOAT, recipe -> recipe.outgrowthChance,
            BlenderRecipe::new);

        @Override
        public MapCodec<BlenderRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, BlenderRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
