package net.bittercat.plerocottage.machine.recipes;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.NonNullList;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.bittercat.plerocottage.machine.blockentities.TeapotBlockEntity;
import net.bittercat.plerocottage.machine.compat.plerocottage.PleroCottageCompat;
import net.bittercat.plerocottage.init.RecipeRegistry;

import static net.bittercat.plerocottage.machine.blockentities.TeapotBlockEntity.*;

public class TeapotRecipe extends BaseRecipe<TeapotBlockEntity> implements HasContainerItem, OneInputRecipe {
    public final Ingredient container;
    public final NonNullList<Ingredient> input;

    public TeapotRecipe(Ingredient container, NonNullList<Ingredient> input, ItemStack output) {
        super(output);
        this.container = container;
        this.input = padIngredients(input, INPUT_SLOTS.length);
    }

    @Override
    public boolean matches(TeapotBlockEntity pContainer, Level pLevel) {
        if (!pContainer.getItem(RESULT).isEmpty()) return false;
        if (!this.isContainerMatch(pContainer.getItem(CONTAINER))) return false;
        if (pContainer.getItem(CONTAINER).getCount() < this.output.getCount()) return false;
        if (!this.input.get(0).test(pContainer.getItem(DRINK))) return false;
        if (!this.input.get(1).test(pContainer.getItem(MATERIAL))) return false;
        return this.isInputMatch(pContainer.getInput());
    }

    @Override
    public ItemStack assemble(TeapotBlockEntity pContainer, HolderLookup.Provider pRegistryAccess) {
        ItemStack output = this.output.copy();
        int count = output.getCount();
        int multiple = Math.min(pContainer.getMaxStackSize(), output.getMaxStackSize()) / count;
        for (int slot : INPUT_SLOTS) {
            ItemStack input = pContainer.getItem(slot);
            if (input.isEmpty()) continue;
            if (PleroCottageCompat.isDamageableMaterial(input)) {
                multiple = Math.min(multiple, input.getMaxDamage() - input.getDamageValue());
            } else {
                multiple = Math.min(multiple, input.getCount());
            }
        }
        multiple = Math.min(multiple, pContainer.getItem(CONTAINER).getCount() / count);
        pContainer.outputMultiple = multiple;
        return this.output.copyWithCount(count * multiple);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return RecipeRegistry.TEAPOT_RECIPE_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return RecipeRegistry.TEAPOT_RECIPE_TYPE.get();
    }

    @Override
    public Ingredient getContainer() {
        return this.container;
    }

    @Override
    public NonNullList<Ingredient> getInput() {
        return this.input;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> ingredients = NonNullList.withSize(this.input.size() + 1, Ingredient.EMPTY);
        ingredients.set(0, this.container);
        for (int index = 0; index < this.input.size(); index++) {
            ingredients.set(index + 1, this.input.get(index));
        }
        return ingredients;
    }

    @Override
    public boolean isIncomplete() {
        return this.container.isEmpty() || this.input.stream().allMatch(Ingredient::isEmpty);
    }

    public static class Serializer extends BaseRecipeSerializer<TeapotRecipe> {
        private static final MapCodec<TeapotRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            OPTIONAL_INGREDIENT_CODEC.optionalFieldOf("container", Ingredient.EMPTY).forGetter(recipe -> recipe.container),
            INGREDIENT_LIST_CODEC.fieldOf("input").forGetter(recipe -> recipe.input),
            ItemStack.CODEC.fieldOf("output").forGetter(recipe -> recipe.output)
        ).apply(instance, TeapotRecipe::new));

        private static final StreamCodec<RegistryFriendlyByteBuf, TeapotRecipe> STREAM_CODEC = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC, recipe -> recipe.container,
            INGREDIENT_LIST_STREAM_CODEC, recipe -> recipe.input,
            ItemStack.STREAM_CODEC, recipe -> recipe.output,
            TeapotRecipe::new);

        @Override
        public MapCodec<TeapotRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, TeapotRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
