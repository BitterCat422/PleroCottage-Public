package net.bittercat.plerocottage.machine.blockentities;

import net.bittercat.plerocottage.machine.compat.plerocottage.SlotInputLimitManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.wrapper.InvWrapper;
import net.bittercat.plerocottage.machine.compat.plerocottage.PleroCottageCompat;
import net.bittercat.plerocottage.machine.menus.SaucepanAndWhiskMenu;
import net.bittercat.plerocottage.machine.recipes.SaucepanAndWhiskRecipe;
import net.bittercat.plerocottage.init.BlockEntityRegistry;
import net.bittercat.plerocottage.init.RecipeRegistry;
import net.bittercat.plerocottage.machine.util.MachineUtil;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.*;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SaucepanAndWhiskBlockEntity extends BaseMachineBlockEntity implements GeoBlockEntity {
    public static final int ITEMS_SIZE = 12;
    public static final int CONTAINER = 0;
    public static final int MAIN_TOP_LEFT = 1;
    public static final int MAIN_TOP_CENTER = 2;
    public static final int MAIN_TOP_RIGHT = 3;
    public static final int MAIN_BOTTOM_LEFT = 4;
    public static final int MAIN_BOTTOM_CENTER = 5;
    public static final int MAIN_BOTTOM_RIGHT = 6;
    public static final int SECONDARY_TOP_LEFT = 7;
    public static final int SECONDARY_TOP_RIGHT = 8;
    public static final int SECONDARY_BOTTOM_LEFT = 9;
    public static final int SECONDARY_BOTTOM_RIGHT = 10;
    public static final int RESULT = 11;
    public static final int[] MAIN_INPUT_SLOTS = {MAIN_TOP_LEFT, MAIN_TOP_CENTER, MAIN_TOP_RIGHT, MAIN_BOTTOM_LEFT, MAIN_BOTTOM_CENTER, MAIN_BOTTOM_RIGHT};
    public static final int[] SECONDARY_INPUT_SLOTS = {SECONDARY_TOP_LEFT, SECONDARY_TOP_RIGHT, SECONDARY_BOTTOM_LEFT, SECONDARY_BOTTOM_RIGHT};
    public static final int[] INPUT_SLOTS = {CONTAINER, MAIN_TOP_LEFT, MAIN_TOP_CENTER, MAIN_TOP_RIGHT, MAIN_BOTTOM_LEFT, MAIN_BOTTOM_CENTER, MAIN_BOTTOM_RIGHT, SECONDARY_TOP_LEFT, SECONDARY_TOP_RIGHT, SECONDARY_BOTTOM_LEFT, SECONDARY_BOTTOM_RIGHT};
    public static final int MAX_STIRS_COUNT = 6;
    public static final RawAnimation DEPLOY_ANIM = RawAnimation.begin().then("animation.saucepan_and_whisk.working", Animation.LoopType.PLAY_ONCE);
    public final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    public final RecipeManager.CachedCheck<SaucepanAndWhiskBlockEntity, SaucepanAndWhiskRecipe> recipeCheck;
    public final NonNullList<ItemStack> items = NonNullList.withSize(ITEMS_SIZE, ItemStack.EMPTY);
    public int stirsCount = 0;
    public ContainerData data = new ContainerData() {
        @Override
        public int get(int pIndex) {
            return switch (pIndex) {
                case 0 -> SaucepanAndWhiskBlockEntity.this.stirsCount;
                default -> 0;
            };
        }

        @Override
        public void set(int pIndex, int pValue) {
            switch (pIndex) {
                case 0 -> SaucepanAndWhiskBlockEntity.this.setStirsCount(pValue);
            }
        }

        @Override
        public int getCount() {
            return 1;
        }
    };
    public int outputMultiple = 0;

    public SaucepanAndWhiskBlockEntity(BlockPos pPos, BlockState pBlockState) {
        super(BlockEntityRegistry.SAUCEPAN_AND_WHISK.get(), pPos, pBlockState);
        this.recipeCheck = RecipeManager.createCheck(RecipeRegistry.SAUCEPAN_AND_WHISK_RECIPE_TYPE.get());
    }

    public void craftItem() {
        this.getRecipe().ifPresent(recipe -> {
            ItemStack output = recipe.assemble(this, this.level.registryAccess());
            List<ItemStack> craftRemaining = new ArrayList<>();
            for (int slot : INPUT_SLOTS) {
                ItemStack input = this.getItem(slot);
                if (input.isEmpty()) continue;
                ItemStack remaining = MachineUtil.getCraftRemaining(input, this.outputMultiple);
                if (PleroCottageCompat.isDamageableMaterial(input)) {
                    PleroCottageCompat.damageItem(this.outputMultiple, input, this.level);
                    if (!input.isEmpty()) {
                        remaining = ItemStack.EMPTY;
                    }
                } else {
                    input.shrink(this.outputMultiple);
                }
                if (input.isEmpty() && !remaining.isEmpty()) {
                    this.setItem(slot, remaining);
                } else if (!remaining.isEmpty()) {
                    craftRemaining.add(remaining);
                }
            }
            ItemStack outputRemaining = this.getItem(RESULT).copy();
            this.setItem(RESULT, output);
            this.insertCraftRemaining(craftRemaining);
            if (!outputRemaining.isEmpty()) {
                craftRemaining.add(outputRemaining);
            }
            this.popCraftRemaining(craftRemaining);
        });
        this.resetStirsCount();
    }

    public void insertCraftRemaining(List<ItemStack> craftRemaining) {
        MachineUtil.insertCraftRemaining(this, INPUT_SLOTS, craftRemaining);
    }

    public void popCraftRemaining(List<ItemStack> craftRemaining) {
        MachineUtil.popCraftRemaining(this.level, this.getBlockPos(), craftRemaining);
    }

    public boolean isOnHeatBlock() {
        return PleroCottageCompat.isSaucepanAndWhiskHeatBlock(this.level.getBlockState(this.getBlockPos().below()));
    }

    public void setStirsCount(int value) {
        this.stirsCount = value;
        if (this.stirsCount > MAX_STIRS_COUNT) {
            this.stirsCount = 0;
        }
        this.setChanged();
    }

    public void addStirsCount() {
        this.setStirsCount(this.stirsCount + 1);
    }

    public void resetStirsCount() {
        this.setStirsCount(0);
    }

    public Optional<SaucepanAndWhiskRecipe> getRecipe() {
        return this.recipeCheck.getRecipeFor(this, this.level).map(RecipeHolder::value);
    }

    public List<SaucepanAndWhiskRecipe> getAllRecipe() {
        return this.level.getRecipeManager().getAllRecipesFor(RecipeRegistry.SAUCEPAN_AND_WHISK_RECIPE_TYPE.get()).stream().map(RecipeHolder::value).toList();
    }

    public NonNullList<ItemStack> getMainInput() {
        NonNullList<ItemStack> input = NonNullList.withSize(MAIN_INPUT_SLOTS.length, ItemStack.EMPTY);
        for (int i = 0; i < input.size(); i++) {
            input.set(i, this.getItem(MAIN_INPUT_SLOTS[i]));
        }
        return input;
    }

    public NonNullList<ItemStack> getSecondaryInput() {
        NonNullList<ItemStack> input = NonNullList.withSize(SECONDARY_INPUT_SLOTS.length, ItemStack.EMPTY);
        for (int i = 0; i < input.size(); i++) {
            input.set(i, this.getItem(SECONDARY_INPUT_SLOTS[i]));
        }
        return input;
    }

    @Override
    public void setItem(int pSlot, ItemStack pStack) {
        this.resetStirsCount();
        super.setItem(pSlot, pStack);
    }

    @Override
    public ItemStack removeItem(int pSlot, int pAmount) {
        this.resetStirsCount();
        return super.removeItem(pSlot, pAmount);
    }

    @Override
    public NonNullList<ItemStack> getItems() {
        return this.items;
    }

    @Override
    protected boolean canAutomationInsert(int slot, ItemStack stack) {
        if (slot == CONTAINER) {
            return accepts(SlotInputLimitManager.SAUCEPAN_AND_WHISK_INPUT_LIMIT, stack);
        }
        return slot >= MAIN_TOP_LEFT && slot <= SECONDARY_BOTTOM_RIGHT;
    }

    @Override
    protected int automationSlotLimit(int slot) {
        return slot == RESULT ? super.automationSlotLimit(slot) : 4;
    }

    @Override
    protected boolean isOutputSlot(int slot) {
        return slot == RESULT;
    }

    @Override
    public IItemHandler getItemHandler() {
        return new InvWrapper(this);
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int pContainerId, Inventory pPlayerInventory, Player pPlayer) {
        return new SaucepanAndWhiskMenu(pContainerId, pPlayerInventory, this, this.data);
    }

    @Override
    public void loadAdditional(CompoundTag pTag, HolderLookup.Provider registries) {
        super.loadAdditional(pTag, registries);
        this.setStirsCount(pTag.getInt("stirsCount"));
    }

    @Override
    protected void saveAdditional(CompoundTag pTag, HolderLookup.Provider registries) {
        super.saveAdditional(pTag, registries);
        pTag.putInt("stirsCount", this.stirsCount);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(
                new AnimationController<>(
                        this,
                        "saucepan_and_whisk",
                        this::deployAnimController
                )
                        .triggerableAnim("animation.saucepan_and_whisk.working", DEPLOY_ANIM)
        );
    }

    protected <E extends SaucepanAndWhiskBlockEntity> PlayState deployAnimController(final AnimationState<E> state) {
        state.getController().setAnimation(DEPLOY_ANIM);
        return PlayState.STOP;
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}
