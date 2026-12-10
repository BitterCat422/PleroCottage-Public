package net.bittercat.plerocottage.items;

import java.util.List;

import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.neoforged.neoforge.common.ItemAbility;
import net.neoforged.neoforge.common.ItemAbilities;

public final class TieredSwordItem extends SwordItem {
    private final Item repairMaterial;
    private final int burnTime;

    public TieredSwordItem(Tier tier, int attackDamage, Item repairMaterial, int burnTime) {
        super(tier, new Item.Properties().durability(tier.getUses())
            .attributes(SwordItem.createAttributes(tier, attackDamage - 1 - (int) tier.getAttackDamageBonus(), -2.0F)));
        this.repairMaterial = repairMaterial;
        this.burnTime = burnTime;
    }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack repair) {
        return repairMaterial != null ? repair.is(repairMaterial) : super.isValidRepairItem(stack, repair);
    }

    @Override
    public int getBurnTime(ItemStack stack, RecipeType<?> recipeType) {
        return burnTime;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        return UtensilFoodInteraction.eat(context);
    }

    public void restoreFoodOnHit(Player player) {
        FoodData food = player.getFoodData();
        food.eat(1, player.getRandom().nextInt(100) < 67 ? 1.0F : 0.0F);
    }

    @Override
    public boolean canPerformAction(ItemStack stack, ItemAbility toolAction) {
        return toolAction != ItemAbilities.SWORD_SWEEP && super.canPerformAction(stack, toolAction);
    }

    @Override
    public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
        return !enchantment.is(Enchantments.SWEEPING_EDGE) && super.supportsEnchantment(stack, enchantment);
    }

    @Override
    public boolean isBookEnchantable(ItemStack stack, ItemStack book) {
        return EnchantmentHelper.getEnchantmentsForCrafting(book).keySet().stream()
            .noneMatch(enchantment -> enchantment.is(Enchantments.SWEEPING_EDGE))
            && super.isBookEnchantable(stack, book);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context,
                                List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable("tips.plerocottage.utensil_eating"));
    }
}
