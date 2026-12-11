package net.bittercat.plerocottage.machine.recipes;

import java.util.List;

import com.mojang.serialization.Codec;

import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;

public abstract class BaseRecipeSerializer<T extends BaseRecipe<?>> implements RecipeSerializer<T> {

    protected static final Codec<NonNullList<Ingredient>> INGREDIENT_LIST_CODEC =
        Ingredient.CODEC_NONEMPTY.listOf().xmap(
            list -> NonNullList.of(Ingredient.EMPTY, list.toArray(Ingredient[]::new)),
            List::copyOf);

    protected static final Codec<Ingredient> OPTIONAL_INGREDIENT_CODEC = Ingredient.CODEC;

    protected static final StreamCodec<RegistryFriendlyByteBuf, NonNullList<Ingredient>> INGREDIENT_LIST_STREAM_CODEC =
        Ingredient.CONTENTS_STREAM_CODEC.apply(ByteBufCodecs.list()).map(
            list -> NonNullList.of(Ingredient.EMPTY, list.toArray(Ingredient[]::new)),
            List::copyOf);

    protected static final StreamCodec<RegistryFriendlyByteBuf, ItemStack> ITEM_STACK_STREAM_CODEC =
        ItemStack.STREAM_CODEC;
}
