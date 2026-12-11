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
import net.neoforged.neoforge.items.wrapper.RecipeWrapper;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.bittercat.plerocottage.machine.blockentities.StockPotBlockEntity;
import net.bittercat.plerocottage.machine.compat.plerocottage.PleroCottageCompat;
import net.bittercat.plerocottage.init.RecipeRegistry;

import static net.bittercat.plerocottage.machine.blockentities.StockPotBlockEntity.*;

public class StockPotRecipe extends BaseRecipe<RecipeWrapper> implements CookingTimeRecipe, HasContainerItem, TwoInputRecipe {
    public final int maxCookingTime;
    public final Ingredient container;
    public final NonNullList<Ingredient> mainInput;
    public final NonNullList<Ingredient> secondaryInput;

    public StockPotRecipe(int maxCookingTime, Ingredient container, NonNullList<Ingredient> mainInput, NonNullList<Ingredient> secondaryInput, ItemStack output) {
        super(output);
        this.maxCookingTime = maxCookingTime;
        this.container = container;
        this.mainInput = padIngredients(mainInput, MAIN_INPUT_SLOTS.length);
        this.secondaryInput = padIngredients(secondaryInput, SECONDARY_INPUT_SLOTS.length);
    }

    @Override
    public boolean matches(RecipeWrapper pContainer, Level pLevel) {
        if (!this.isContainerMatch(pContainer.getItem(CONTAINER))) return false;
        return this.isInputMatch(getInput(pContainer, MAIN_INPUT_SLOTS), getInput(pContainer, SECONDARY_INPUT_SLOTS));
    }

    public boolean matches(StockPotBlockEntity pContainer, Level pLevel) {
        ItemStackHandler inventory = new ItemStackHandler(StockPotBlockEntity.ITEMS_SIZE);
        for (int slot = 0; slot < StockPotBlockEntity.ITEMS_SIZE; slot++) {
            inventory.setStackInSlot(slot, pContainer.getItem(slot));
        }
        return this.matches(new RecipeWrapper(inventory), pLevel);
    }

    @Override
    public ItemStack assemble(RecipeWrapper pContainer, HolderLookup.Provider pRegistryAccess) {
        ItemStack output = this.output.copy();
        int count = output.getCount();
        int multiple = Math.min(pContainer.getItem(CONTAINER).getMaxStackSize(), output.getMaxStackSize()) / count;
        for (int slot : INPUT_SLOTS) {
            ItemStack input = pContainer.getItem(slot);
            if (!input.isEmpty()) {
                multiple = Math.min(multiple, input.getCount());
            }
        }
        return output.copyWithCount(count * multiple);
    }

    public ItemStack assemble(StockPotBlockEntity pContainer, HolderLookup.Provider pRegistryAccess) {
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

    private static NonNullList<ItemStack> getInput(RecipeWrapper container, int[] slots) {
        NonNullList<ItemStack> input = NonNullList.withSize(slots.length, ItemStack.EMPTY);
        for (int index = 0; index < slots.length; index++) {
            input.set(index, container.getItem(slots[index]));
        }
        return input;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return RecipeRegistry.STOCK_POT_RECIPE_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return RecipeRegistry.STOCK_POT_RECIPE_TYPE.get();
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

    public static class Serializer extends BaseRecipeSerializer<StockPotRecipe> {
        private static final MapCodec<StockPotRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.INT.fieldOf("cookingTime").forGetter(recipe -> recipe.maxCookingTime),
            OPTIONAL_INGREDIENT_CODEC.optionalFieldOf("container", Ingredient.EMPTY).forGetter(recipe -> recipe.container),
            INGREDIENT_LIST_CODEC.fieldOf("mainInput").forGetter(recipe -> recipe.mainInput),
            INGREDIENT_LIST_CODEC.optionalFieldOf("secondaryInput",
                NonNullList.withSize(SECONDARY_INPUT_SLOTS.length, Ingredient.EMPTY)).forGetter(recipe -> recipe.secondaryInput),
            ItemStack.CODEC.fieldOf("output").forGetter(recipe -> recipe.output)
        ).apply(instance, StockPotRecipe::new));

        private static final StreamCodec<RegistryFriendlyByteBuf, StockPotRecipe> STREAM_CODEC =
            StreamCodec.composite(
                ByteBufCodecs.INT, recipe -> recipe.maxCookingTime,
                Ingredient.CONTENTS_STREAM_CODEC, recipe -> recipe.container,
                INGREDIENT_LIST_STREAM_CODEC, recipe -> recipe.mainInput,
                INGREDIENT_LIST_STREAM_CODEC, recipe -> recipe.secondaryInput,
                ItemStack.STREAM_CODEC, recipe -> recipe.output,
                StockPotRecipe::new);

        @Override
        public MapCodec<StockPotRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, StockPotRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
