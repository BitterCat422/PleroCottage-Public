package net.bittercat.plerocottage.init;

import net.neoforged.fml.common.EventBusSubscriber;
import java.util.List;

import net.bittercat.plerocottage.PleroCottage;
import net.bittercat.plerocottage.content.food.SeasoningContent;
import net.bittercat.plerocottage.content.plants.Flowers;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.neoforged.neoforge.common.brewing.IBrewingRecipe;
import net.neoforged.neoforge.event.brewing.RegisterBrewingRecipesEvent;
import net.neoforged.bus.api.SubscribeEvent;

@EventBusSubscriber(modid = PleroCottage.MODID)
public final class BrewingRecipesRegistry {

    private BrewingRecipesRegistry() {
    }

    @SubscribeEvent
    public static void register(RegisterBrewingRecipesEvent event) {
        recipes().forEach(recipe -> addRecipe(event, recipe));
    }

    public static List<Recipe> recipes() {
        return List.of(
            new Recipe(Potions.FIRE_RESISTANCE, Flowers.item("orange_blossom").get(),
                SeasoningContent.ORANGE_BLOSSOM_WATER.get()),
            new Recipe(Potions.INVISIBILITY, Flowers.item("rose").get(),
                SeasoningContent.ROSA_WATER.get()),
            new Recipe(Potions.REGENERATION, Flowers.item("lavender").get(),
                SeasoningContent.LAVENDER_ESSENTIAL_OIL.get()));
    }

    private static void addRecipe(RegisterBrewingRecipesEvent event, Recipe recipe) {
        event.getBuilder().addRecipe(new IBrewingRecipe() {
            @Override
            public boolean isInput(ItemStack input) {
                PotionContents contents = input.get(DataComponents.POTION_CONTENTS);
                return input.is(Items.POTION) && contents != null && contents.is(recipe.potion());
            }

            @Override
            public boolean isIngredient(ItemStack ingredient) {
                return ingredient.is(recipe.ingredient());
            }

            @Override
            public ItemStack getOutput(ItemStack input, ItemStack ingredient) {
                return isInput(input) && isIngredient(ingredient)
                    ? new ItemStack(recipe.output())
                    : ItemStack.EMPTY;
            }
        });
    }

    public record Recipe(Holder<Potion> potion, Item ingredient, Item output) {
        public ItemStack inputStack() {
            return PotionContents.createItemStack(Items.POTION, potion);
        }
    }
}
