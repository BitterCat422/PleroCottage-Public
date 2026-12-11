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
import net.bittercat.plerocottage.machine.blockentities.SaucepanAndWhiskBlockEntity;
import net.bittercat.plerocottage.machine.compat.plerocottage.PleroCottageCompat;
import net.bittercat.plerocottage.init.RecipeRegistry;

import static net.bittercat.plerocottage.machine.blockentities.SaucepanAndWhiskBlockEntity.*;

public class SaucepanAndWhiskRecipe extends BaseRecipe<SaucepanAndWhiskBlockEntity> implements HasContainerItem, TwoInputRecipe {
    public final HeatState heatState;
    public final Ingredient container;
    public final NonNullList<Ingredient> mainInput;
    public final NonNullList<Ingredient> secondaryInput;

    public SaucepanAndWhiskRecipe(String heatState, Ingredient container, NonNullList<Ingredient> mainInput, NonNullList<Ingredient> secondaryInput, ItemStack output) {
        super(output);
        this.heatState = this.getHeatState(heatState);
        this.container = container;
        this.mainInput = padIngredients(mainInput, MAIN_INPUT_SLOTS.length);
        this.secondaryInput = padIngredients(secondaryInput, SECONDARY_INPUT_SLOTS.length);
    }

    public HeatState getHeatState(String heatState) {
        return switch (heatState) {
            case "no_need", "NO_NEED" -> HeatState.NO_NEED;
            case "no_check", "NO_CHECK" -> HeatState.NO_CHECK;
            default -> HeatState.NEED;
        };
    }

    public boolean checkHeatState(SaucepanAndWhiskBlockEntity blockEntity) {
        if (this.heatState == HeatState.NO_CHECK) {
            return true;
        } else {
            boolean onHeat = blockEntity.isOnHeatBlock();
            return onHeat && this.heatState == HeatState.NEED
                    || !onHeat && this.heatState == HeatState.NO_NEED;
        }
    }

    public boolean matches(SaucepanAndWhiskBlockEntity container) {
        if (!this.checkHeatState(container)) return false;
        if (!this.isContainerMatch(container.getItem(CONTAINER))) return false;
        if (!container.getItem(RESULT).isEmpty()) return false;
        return this.isInputMatch(container.getMainInput(), container.getSecondaryInput());
    }

    @Override
    public boolean matches(SaucepanAndWhiskBlockEntity pContainer, Level pLevel) {
        return this.matches(pContainer);
    }

    @Override
    public ItemStack assemble(SaucepanAndWhiskBlockEntity pContainer, HolderLookup.Provider pRegistryAccess) {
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
        pContainer.outputMultiple = multiple;
        return this.output.copyWithCount(count * multiple);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return RecipeRegistry.SAUCEPAN_AND_WHISK_RECIPE_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return RecipeRegistry.SAUCEPAN_AND_WHISK_RECIPE_TYPE.get();
    }

    @Override
    public Ingredient getContainer() {
        return this.container;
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
                MAIN_INPUT_SLOTS.length + SECONDARY_INPUT_SLOTS.length + 1,
                Ingredient.EMPTY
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

    public enum HeatState {
        NEED,
        NO_NEED,
        NO_CHECK
    }

    public static class Serializer extends BaseRecipeSerializer<SaucepanAndWhiskRecipe> {
        private static final MapCodec<SaucepanAndWhiskRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.STRING.optionalFieldOf("heatState", "").forGetter(recipe -> recipe.heatState.toString().toLowerCase()),
            OPTIONAL_INGREDIENT_CODEC.optionalFieldOf("container", Ingredient.EMPTY).forGetter(recipe -> recipe.container),
            INGREDIENT_LIST_CODEC.fieldOf("mainInput").forGetter(recipe -> recipe.mainInput),
            INGREDIENT_LIST_CODEC.optionalFieldOf("secondaryInput",
                NonNullList.withSize(SECONDARY_INPUT_SLOTS.length, Ingredient.EMPTY)).forGetter(recipe -> recipe.secondaryInput),
            ItemStack.CODEC.fieldOf("output").forGetter(recipe -> recipe.output)
        ).apply(instance, SaucepanAndWhiskRecipe::new));

        private static final StreamCodec<RegistryFriendlyByteBuf, SaucepanAndWhiskRecipe> STREAM_CODEC =
            StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, recipe -> recipe.heatState.toString().toLowerCase(),
                Ingredient.CONTENTS_STREAM_CODEC, recipe -> recipe.container,
                INGREDIENT_LIST_STREAM_CODEC, recipe -> recipe.mainInput,
                INGREDIENT_LIST_STREAM_CODEC, recipe -> recipe.secondaryInput,
                ItemStack.STREAM_CODEC, recipe -> recipe.output,
                SaucepanAndWhiskRecipe::new);

        @Override
        public MapCodec<SaucepanAndWhiskRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, SaucepanAndWhiskRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
