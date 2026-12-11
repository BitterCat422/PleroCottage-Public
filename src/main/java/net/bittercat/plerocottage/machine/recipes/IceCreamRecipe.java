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
import net.neoforged.neoforge.fluids.FluidStack;
import net.bittercat.plerocottage.machine.blockentities.IceCreamMachineBlockEntity;
import net.bittercat.plerocottage.machine.compat.plerocottage.PleroCottageCompat;
import net.bittercat.plerocottage.init.RecipeRegistry;

import static net.bittercat.plerocottage.machine.blockentities.IceCreamMachineBlockEntity.*;

public class IceCreamRecipe extends BaseRecipe<IceCreamMachineBlockEntity> implements HasFluidRecipe, HasContainerItem {
    public final boolean isTowFlavor;
    public final FluidStack fluidStack;
    public final Ingredient container;
    public final NonNullList<Ingredient> input;

    public IceCreamRecipe(boolean isTowFlavor, FluidStack fluidStack, NonNullList<Ingredient> input, ItemStack output) {
        this(isTowFlavor, fluidStack, Ingredient.EMPTY, input, output);
    }

    public IceCreamRecipe(boolean isTowFlavor, FluidStack fluidStack, Ingredient container, NonNullList<Ingredient> input, ItemStack output) {
        super(output);
        this.isTowFlavor = isTowFlavor;
        this.fluidStack = fluidStack;
        this.container = container;
        this.input = padIngredients(input, MATERIAL_SLOTS.length);
    }

    @Override
    public boolean matches(IceCreamMachineBlockEntity pContainer, Level pLevel) {
        if (!this.isFluidStackMatch(pContainer.fluidTank)) return false;
        ItemStack container = pContainer.getItem(CONTAINER_SLOT);
        if (this.hasContainer() && !this.isContainerMatch(container)) return false;
        if (!this.hasContainer() && !PleroCottageCompat.isIceCreamCone(container)) return false;
        if (!pContainer.getItem(OUTPUT_SLOT).isEmpty()) return false;
        if (!this.input.get(0).test(pContainer.getItem(LEFT_INPUT_SLOT))) return false;
        boolean hasRightInput = !pContainer.getItem(RIGHT_INPUT_SLOT).isEmpty();
        if (this.isTowFlavor != hasRightInput) return false;
        return !hasRightInput || this.input.get(1).test(pContainer.getItem(RIGHT_INPUT_SLOT));
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return RecipeRegistry.ICE_CREAM_RECIPE_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return RecipeRegistry.ICE_CREAM_RECIPE_TYPE.get();
    }

    @Override
    public FluidStack getFluidStack() {
        return this.fluidStack;
    }

    @Override
    public Ingredient getContainer() {
        return this.container;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> ingredients = NonNullList.withSize(1 + this.input.size(), Ingredient.EMPTY);
        ingredients.set(2, this.container.isEmpty()
                ? Ingredient.of(PleroCottageCompat.getPleroCottageItem("ice_cream_cone"))
                : this.container);
        ingredients.set(0, this.input.get(0));
        ingredients.set(1, this.input.get(1));
        return ingredients;
    }

    @Override
    public boolean isIncomplete() {
        return false;
    }

    public static class Serializer extends BaseRecipeSerializer<IceCreamRecipe> {
        private static final MapCodec<IceCreamRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.BOOL.fieldOf("two_flavor").forGetter(recipe -> recipe.isTowFlavor),
            FluidStack.CODEC.fieldOf("fluid").forGetter(recipe -> recipe.fluidStack),
            Ingredient.CODEC_NONEMPTY.fieldOf("container").forGetter(recipe -> recipe.container),
            INGREDIENT_LIST_CODEC.fieldOf("input").forGetter(recipe -> recipe.input),
            ItemStack.CODEC.fieldOf("output").forGetter(recipe -> recipe.output)
        ).apply(instance, IceCreamRecipe::new));

        private static final StreamCodec<RegistryFriendlyByteBuf, IceCreamRecipe> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, recipe -> recipe.isTowFlavor,
            FluidStack.STREAM_CODEC, recipe -> recipe.fluidStack,
            Ingredient.CONTENTS_STREAM_CODEC, recipe -> recipe.container,
            INGREDIENT_LIST_STREAM_CODEC, recipe -> recipe.input,
            ItemStack.STREAM_CODEC, recipe -> recipe.output,
            IceCreamRecipe::new);

        @Override
        public MapCodec<IceCreamRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, IceCreamRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
