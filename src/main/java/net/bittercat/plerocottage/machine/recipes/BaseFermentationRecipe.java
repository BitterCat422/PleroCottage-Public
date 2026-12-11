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
import net.minecraft.world.level.Level;
import net.bittercat.plerocottage.machine.blockentities.FermenterBlockEntity;
import net.bittercat.plerocottage.machine.compat.plerocottage.PleroCottageCompat;

import static net.bittercat.plerocottage.machine.blockentities.FermenterBlockEntity.*;

public abstract class BaseFermentationRecipe extends BaseRecipe<FermenterBlockEntity> implements CookingTimeRecipe, HasContainerItem, OneInputRecipe {
    public final FermenterBlockEntity.LightState lightState;
    public final int maxCookingTime;
    public final Ingredient container;
    public final NonNullList<Ingredient> input;

    public BaseFermentationRecipe(FermenterBlockEntity.LightState lightState, int maxCookingTime, Ingredient container, NonNullList<Ingredient> input, ItemStack output) {
        super(output);
        this.lightState = lightState;
        this.maxCookingTime = maxCookingTime;
        this.container = container;
        this.input = padIngredients(input, MATERIAL_SLOTS.length);
    }

    @Override
    public boolean matches(FermenterBlockEntity pContainer, Level pLevel) {
        if (this.lightState != pContainer.getLightState()) return false;
        if (this.hasContainer() && !this.isContainerMatch(pContainer.getItem(CONTAINER))) return false;
        return this.isInputMatch(pContainer.getInput());
    }

    @Override
    public ItemStack assemble(FermenterBlockEntity pContainer, HolderLookup.Provider pRegistryAccess) {
        ItemStack output = this.output.copy();
        int count = output.getCount();
        int multiple = Math.min(pContainer.getMaxStackSize(), output.getMaxStackSize()) / count;
        for (int slot : INPUT_SLOTS) {
            ItemStack input = pContainer.getItem(slot);
            if (input.isEmpty()) continue;
            if (slot == CONTAINER && this.hasContainer()) {
                multiple = Math.min(multiple, input.getCount() / count);
                continue;
            }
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
        return this.input.stream().filter(ingredient -> !ingredient.isEmpty())
                .anyMatch(ingredient -> ingredient.getItems().length == 0)
                || (this.hasContainer() && this.container.getItems().length == 0);
    }

    public static abstract class BaseFermentationRecipeSerializer<T extends BaseFermentationRecipe>
            extends BaseRecipeSerializer<T> {
        public abstract T createRecipe(int cookingTime, Ingredient container, NonNullList<Ingredient> input,
                                       ItemStack output);

        protected MapCodec<T> mapCodec() {
            return RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.INT.fieldOf("cookingTime").forGetter(recipe -> recipe.maxCookingTime),
                OPTIONAL_INGREDIENT_CODEC.optionalFieldOf("container", Ingredient.EMPTY)
                    .forGetter(recipe -> recipe.container),
                INGREDIENT_LIST_CODEC.fieldOf("input").forGetter(recipe -> recipe.input),
                ItemStack.CODEC.fieldOf("output").forGetter(recipe -> recipe.output)
            ).apply(instance, this::createRecipe));
        }

        protected StreamCodec<RegistryFriendlyByteBuf, T> networkCodec() {
            return StreamCodec.composite(
                ByteBufCodecs.INT, recipe -> recipe.maxCookingTime,
                Ingredient.CONTENTS_STREAM_CODEC, recipe -> recipe.container,
                INGREDIENT_LIST_STREAM_CODEC, recipe -> recipe.input,
                ItemStack.STREAM_CODEC, recipe -> recipe.output,
                this::createRecipe);
        }
    }
}
