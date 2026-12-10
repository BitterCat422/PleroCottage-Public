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
import net.bittercat.plerocottage.machine.blockentities.OvenBlockEntity;
import net.bittercat.plerocottage.machine.compat.plerocottage.PleroCottageCompat;
import net.bittercat.plerocottage.init.RecipeRegistry;

import static net.bittercat.plerocottage.machine.blockentities.OvenBlockEntity.*;

public class OvenRecipe extends BaseRecipe<OvenBlockEntity> implements CookingTimeRecipe, HasContainerItem, OneInputRecipe {
    public final int temperature;
    public final int maxCookingTime;
    public final Ingredient container;
    public final NonNullList<Ingredient> input;

    public OvenRecipe(int temperature, int maxCookingTime, Ingredient container,
                      NonNullList<Ingredient> input, ItemStack output) {
        super(output);
        this.temperature = temperature;
        this.maxCookingTime = maxCookingTime;
        this.container = container;
        this.input = padIngredients(input, INPUT_SLOTS.length);
    }

    public boolean isTemperatureMatch(OvenBlockEntity pContainer) {
        return this.temperature == pContainer.temperature.temperature;
    }

    public boolean isStateMatch(OvenBlockEntity pContainer) {
        return this.isTemperatureMatch(pContainer) && this.maxCookingTime == pContainer.cookingTime;
    }

    @Override
    public boolean matches(OvenBlockEntity pContainer, Level pLevel) {
        if (pLevel.isClientSide()) return false;
        if (this.hasContainer()
                && (!this.isContainerMatch(pContainer.getItem(CONTAINER))
                || pContainer.getItem(CONTAINER).getCount() < this.output.getCount())) {
            return false;
        }
        return this.isInputMatch(pContainer.getInput());
    }

    @Override
    public ItemStack assemble(OvenBlockEntity pContainer, HolderLookup.Provider pRegistryAccess) {
        ItemStack output = this.output.copy();
        int count = output.getCount();
        int multiple = Math.min(pContainer.getMaxStackSize(), output.getMaxStackSize()) / count;
        if (this.hasContainer()) {
            multiple = Math.min(multiple, pContainer.getItem(CONTAINER).getCount() / count);
        }
        for (int slot : INPUT_SLOTS) {
            ItemStack input = pContainer.getItem(slot);
            if (input.isEmpty()) continue;
            if (PleroCottageCompat.isDamageableMaterial(input)) {
                multiple = Math.min(multiple, input.getMaxDamage() - input.getDamageValue());
            } else {
                multiple = Math.min(multiple, input.getCount());
            }
        }
        pContainer.outputMultiple = multiple;
        return this.output.copyWithCount(count * multiple);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return RecipeRegistry.OVEN_RECIPE_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return RecipeRegistry.OVEN_RECIPE_TYPE.get();
    }

    @Override
    public int getMaxCookingTime() {
        return this.maxCookingTime;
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
        NonNullList<Ingredient> ingredients = NonNullList.withSize(
                this.input.size() + (this.hasContainer() ? 1 : 0),
                Ingredient.EMPTY
        );
        for (int index = 0; index < this.input.size(); index++) {
            ingredients.set(index, this.input.get(index));
        }
        if (this.hasContainer()) {
            ingredients.set(this.input.size(), this.container);
        }
        return ingredients;
    }

    @Override
    public boolean isIncomplete() {
        return false;
    }

    public static class Serializer extends BaseRecipeSerializer<OvenRecipe> {
        private static final MapCodec<OvenRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.INT.fieldOf("temperature").forGetter(recipe -> recipe.temperature),
            Codec.INT.fieldOf("cookingTime").forGetter(recipe -> recipe.maxCookingTime),
            OPTIONAL_INGREDIENT_CODEC.optionalFieldOf("container", Ingredient.EMPTY).forGetter(recipe -> recipe.container),
            INGREDIENT_LIST_CODEC.fieldOf("input").forGetter(recipe -> recipe.input),
            ItemStack.CODEC.fieldOf("output").forGetter(recipe -> recipe.output)
        ).apply(instance, OvenRecipe::new));

        private static final StreamCodec<RegistryFriendlyByteBuf, OvenRecipe> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT, recipe -> recipe.temperature,
            ByteBufCodecs.INT, recipe -> recipe.maxCookingTime,
            Ingredient.CONTENTS_STREAM_CODEC, recipe -> recipe.container,
            INGREDIENT_LIST_STREAM_CODEC, recipe -> recipe.input,
            ItemStack.STREAM_CODEC, recipe -> recipe.output,
            OvenRecipe::new);

        @Override
        public MapCodec<OvenRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, OvenRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
