package net.bittercat.plerocottage.machine.compat.farmersdelight;

import java.util.LinkedHashMap;
import java.util.Arrays;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.bittercat.plerocottage.machine.recipes.CuttingBoardSingleRecipe;
import net.bittercat.plerocottage.init.RecipeRegistry;
import net.neoforged.fml.util.thread.SidedThreadGroups;
import vectorwing.farmersdelight.common.crafting.CuttingBoardRecipe;
import vectorwing.farmersdelight.common.crafting.ingredient.ChanceResult;
import vectorwing.farmersdelight.common.registry.ModRecipeTypes;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CuttingBoardRecipeCompat {
    private static volatile List<CuttingBoardSingleRecipe> serverRecipes = List.of();
    private static volatile List<CuttingBoardSingleRecipe> clientRecipes = List.of();

    public static List<CuttingBoardSingleRecipe> recipes() {
        return isServerThread() ? serverRecipes : clientRecipes;
    }

    private static boolean isServerThread() {
        return Thread.currentThread().getThreadGroup() == SidedThreadGroups.SERVER;
    }

    private static void update(List<CuttingBoardSingleRecipe> recipes) {
        if (isServerThread()) {
            serverRecipes = List.copyOf(recipes);
        } else {
            clientRecipes = List.copyOf(recipes);
        }
    }

    public static void reset(RecipeManager recipeManager) {
        List<CuttingBoardSingleRecipe> recipes = new ArrayList<>();
        List<RecipeHolder<CuttingBoardRecipe>> cuttingRecipes = recipeManager.getAllRecipesFor(ModRecipeTypes.CUTTING.get());
        List<RecipeHolder<CuttingBoardSingleRecipe>> singleRecipes = recipeManager.getAllRecipesFor(RecipeRegistry.CUTTING_BOARD_SINGLE_RECIPE_TYPE.get());
        cuttingRecipes.forEach(holder -> {
            CuttingBoardRecipe recipe = holder.value();
            // 本模组的配方格式里主产物必出：对方主产物带概率的配方不转换，否则概率产物会变成必出
            if (recipe.getResults().size() <= 6
                    && !recipe.getRollableResults().isEmpty()
                    && recipe.getRollableResults().get(0).chance() >= 1.0F
                    // Ingredient 没有按内容比较的 equals，只能看本模组配方的原料是否接受对方的任一物品
                    && singleRecipes.stream().noneMatch(singleHolder -> Arrays.stream(
                            recipe.getIngredients().get(0).getItems()).anyMatch(singleHolder.value().input::test))) {
                recipes.add(toCuttingBoardRecipe(holder));
            }
        });
        update(recipes);
    }

    public static void init(RecipeManager recipeManager) {
        if (!FarmersDelightCompat.canCuttingBoardCompat() || !FarmersDelightCompat.isLoad()) {
            update(List.of());
            return;
        }
        reset(recipeManager);
    }

    public static void clearClient() {
        clientRecipes = List.of();
    }

    public static CuttingBoardSingleRecipe toCuttingBoardRecipe(RecipeHolder<CuttingBoardRecipe> holder) {
        CuttingBoardRecipe recipe = holder.value();
        Map<ItemStack, Float> outgrowths = new LinkedHashMap<>();
        for (int i = 1; i < recipe.getRollableResults().size(); i++) {
            ChanceResult chanceResult = recipe.getRollableResults().get(i);
            outgrowths.put(chanceResult.stack(), chanceResult.chance());
        }
        return new CuttingBoardSingleRecipe(
                recipe.getTool(),
                recipe.getIngredients().get(0),
                recipe.getResultItem(null),
                outgrowths
        );
    }
}
