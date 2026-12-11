package net.bittercat.plerocottage.machine.client.recipebook;

import com.google.common.base.Suppliers;
import com.google.common.collect.ImmutableList;
import net.minecraft.client.RecipeBookCategories;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.neoforge.client.event.RegisterRecipeBookCategoriesEvent;
import net.bittercat.plerocottage.machine.PleroCottageMachine;
import net.bittercat.plerocottage.init.ItemRegistry;
import net.bittercat.plerocottage.init.RecipeRegistry;

import java.util.function.Supplier;

public final class FermenterRecipeBookCategories {
    public static final RecipeBookCategories SEARCH = RecipeBookCategories.valueOf("PLEROCOTTAGE_FERMENTER_SEARCH");
    public static final RecipeBookCategories DIM = RecipeBookCategories.valueOf("PLEROCOTTAGE_FERMENTER_DIM");
    public static final RecipeBookCategories NORMAL = RecipeBookCategories.valueOf("PLEROCOTTAGE_FERMENTER_NORMAL");
    public static final RecipeBookCategories BRIGHT = RecipeBookCategories.valueOf("PLEROCOTTAGE_FERMENTER_BRIGHT");

    private FermenterRecipeBookCategories() {
    }

    private static ItemStack createIcon(String icon) {
        ItemStack stack = new ItemStack(ItemRegistry.FERMENTER.get());
        CompoundTag tag = new CompoundTag();
        tag.putString(RecipeBookIconModelProperties.NBT_KEY, icon);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        return stack;
    }

    public static void register(RegisterRecipeBookCategoriesEvent event) {
        event.registerBookCategories(
                PleroCottageMachine.RECIPE_TYPE_FERMENTER,
                ImmutableList.of(SEARCH, DIM, NORMAL, BRIGHT)
        );
        event.registerAggregateCategory(
                SEARCH,
                ImmutableList.of(DIM, NORMAL, BRIGHT)
        );
        event.registerRecipeCategoryFinder(
                RecipeRegistry.DIM_FERMENTATION_RECIPE_TYPE.get(),
                recipe -> DIM
        );
        event.registerRecipeCategoryFinder(
                RecipeRegistry.NORMAL_FERMENTATION_RECIPE_TYPE.get(),
                recipe -> NORMAL
        );
        event.registerRecipeCategoryFinder(
                RecipeRegistry.BRIGHT_FERMENTATION_RECIPE_TYPE.get(),
                recipe -> BRIGHT
        );
    }
}
