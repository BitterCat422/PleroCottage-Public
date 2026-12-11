package net.bittercat.plerocottage.machine.blockentities;

import net.bittercat.plerocottage.machine.compat.plerocottage.SlotInputLimitManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.ContainerOpenersCounter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.wrapper.InvWrapper;
import net.bittercat.plerocottage.machine.blocks.BlenderBlock;
import net.bittercat.plerocottage.machine.compat.plerocottage.PleroCottageCompat;
import net.bittercat.plerocottage.machine.menus.BlenderMenu;
import net.bittercat.plerocottage.machine.recipes.BlenderRecipe;
import net.bittercat.plerocottage.init.BlockEntityRegistry;
import net.bittercat.plerocottage.init.RecipeRegistry;
import net.bittercat.plerocottage.init.SoundRegistry;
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

public class BlenderBlockEntity extends BaseMachineBlockEntity implements GeoBlockEntity {
    public static final int ITEMS_SIZE = 13;
    public static final int CONTAINER = 0;
    public static final int MAIN_TOP_LEFT = 1;
    public static final int MAIN_TOP_RIGHT = 2;
    public static final int MAIN_CENTER_LEFT = 3;
    public static final int MAIN_CENTER_RIGHT = 4;
    public static final int MAIN_BOTTOM_LEFT = 5;
    public static final int MAIN_BOTTOM_RIGHT = 6;
    public static final int SECONDARY_TOP_LEFT = 7;
    public static final int SECONDARY_TOP_RIGHT = 8;
    public static final int SECONDARY_BOTTOM_LEFT = 9;
    public static final int SECONDARY_BOTTOM_RIGHT = 10;
    public static final int SECONDARY_OUTPUT = 11;
    public static final int MAIN_OUTPUT = 12;
    public static final int[] MAIN_INPUT_SLOTS = {MAIN_TOP_LEFT, MAIN_TOP_RIGHT, MAIN_CENTER_LEFT, MAIN_CENTER_RIGHT, MAIN_BOTTOM_LEFT, MAIN_BOTTOM_RIGHT};
    public static final int[] SECONDARY_INPUT_SLOTS = {SECONDARY_TOP_LEFT, SECONDARY_TOP_RIGHT, SECONDARY_BOTTOM_LEFT, SECONDARY_BOTTOM_RIGHT};
    public static final int[] INPUT_SLOTS = {CONTAINER, MAIN_TOP_LEFT, MAIN_TOP_RIGHT, MAIN_CENTER_LEFT, MAIN_CENTER_RIGHT, MAIN_BOTTOM_LEFT, MAIN_BOTTOM_RIGHT, SECONDARY_TOP_LEFT, SECONDARY_TOP_RIGHT, SECONDARY_BOTTOM_LEFT, SECONDARY_BOTTOM_RIGHT};
    public static final RawAnimation DEPLOY_ANIM = RawAnimation.begin().then("animation.blender.working", Animation.LoopType.PLAY_ONCE);
    public final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    public final RecipeManager.CachedCheck<BlenderBlockEntity, BlenderRecipe> recipeCheck;
    public final NonNullList<ItemStack> items = NonNullList.withSize(ITEMS_SIZE, ItemStack.EMPTY);
    public boolean isRunning = false;
    public final ContainerOpenersCounter openersCounter = new ContainerOpenersCounter() {
        @Override
        protected void onOpen(Level pLevel, BlockPos pPos, BlockState pState) {
            BlenderBlockEntity.this.playBlenderOpenSound();
            BlenderBlockEntity.this.setOpen(true);
        }

        @Override
        protected void onClose(Level pLevel, BlockPos pPos, BlockState pState) {
            BlenderBlockEntity.this.playBlenderOpenSound();
            BlenderBlockEntity.this.setOpen(false);
        }

        @Override
        protected void openerCountChanged(Level pLevel, BlockPos pPos, BlockState pState, int pCount, int pOpenCount) {
        }

        @Override
        protected boolean isOwnContainer(Player pPlayer) {
            if (pPlayer.containerMenu instanceof BlenderMenu menu) {
                return menu.blockEntity == BlenderBlockEntity.this;
            }
            return false;
        }
    };
    public int cookingTime = 0;
    public final ContainerData data = new ContainerData() {
        @Override
        public int get(int pIndex) {
            return switch (pIndex) {
                case 0 -> BlenderBlockEntity.this.cookingTime;
                default -> 0;
            };
        }

        @Override
        public void set(int pIndex, int pValue) {
            switch (pIndex) {
                case 0 -> BlenderBlockEntity.this.setCookingTime(pValue);
            }
        }

        @Override
        public int getCount() {
            return 1;
        }
    };
    public int maxCookingTime = 60;
    public int outputMultiple = 0;

    public BlenderBlockEntity(BlockPos pPos, BlockState pBlockState) {
        super(BlockEntityRegistry.BLENDER.get(), pPos, pBlockState);
        this.recipeCheck = RecipeManager.createCheck(RecipeRegistry.BLENDER_RECIPE_TYPE.get());
    }

    public static void serverTick(Level pLevel, BlockPos pPos, BlockState pState, BlenderBlockEntity pBlockEntity) {
        // 和原版箱子一样每 5 刻核对一次打开界面的玩家，不必每刻都查周围的实体
        if (pBlockEntity.getLevel().getGameTime() % 5 == 0) {
            pBlockEntity.recheckOpen();
        }
        if (pBlockEntity.isRunning) {
            pBlockEntity.cookingTime++;
            if (pBlockEntity.cookingTime >= pBlockEntity.maxCookingTime) {
                pBlockEntity.craftItem();
            }
            pBlockEntity.setChanged();
        }
    }

    public void startRunning() {
        if (this.isRunning) return;
        if (!this.getItem(MAIN_OUTPUT).isEmpty() || !this.getItem(SECONDARY_OUTPUT).isEmpty()) return;
        if (this.getRecipe().isEmpty()) return;
        this.level.playSound(null, this.getBlockPos(), SoundRegistry.BLENDER_RUNNING.get(), SoundSource.BLOCKS);
        this.isRunning = true;
        this.setCookingTime(0);
        this.setOpen(false);
        this.triggerAnim("blender", "animation.blender.working");
    }

    public void stopRunning() {
        this.isRunning = false;
        this.setCookingTime(0);
        this.level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 2);
    }

    public void craftItem() {
        this.getRecipe().ifPresent(blenderRecipe -> {
            ItemStack output = blenderRecipe.assemble(this, this.level.registryAccess());
            List<ItemStack> craftRemaining = new ArrayList<>();
            for (int slot : INPUT_SLOTS) {
                ItemStack input = this.getItem(slot);
                if (input.isEmpty()) continue;
                if (slot == CONTAINER && !blenderRecipe.hasContainer()) continue;
                ItemStack remaining = MachineUtil.getCraftRemaining(input, this.outputMultiple);
                if (PleroCottageCompat.isDamageableMaterial(input)) {
                    PleroCottageCompat.damageItem(this.outputMultiple, input, this.level);
                    if (!input.isEmpty()) {
                        remaining = ItemStack.EMPTY;
                    }
                } else {
                    if (slot == CONTAINER) {
                        input.shrink(output.getCount());
                    } else {
                        input.shrink(this.outputMultiple);
                    }
                }
                if (input.isEmpty() && !remaining.isEmpty()) {
                    this.setItem(slot, remaining);
                } else if (!remaining.isEmpty()) {
                    craftRemaining.add(remaining);
                }
            }
            if (PleroCottageCompat.isOutputFluid(output)) {
                this.level.playSound(null, this.getBlockPos(), SoundRegistry.BLENDER_WATER_DONE.get(), SoundSource.BLOCKS);
            } else if (PleroCottageCompat.isOutputPowder(output)) {
                this.level.playSound(null, this.getBlockPos(), SoundRegistry.BLENDER_POWDER_DONE.get(), SoundSource.BLOCKS);
            } else {
                this.level.playSound(null, this.getBlockPos(), SoundEvents.WOOL_PLACE, SoundSource.BLOCKS);
            }
            this.setItem(MAIN_OUTPUT, output);
            ItemStack outgrowth = blenderRecipe.rollForOutgrowth(this.level, this.outputMultiple);
            if (!outgrowth.isEmpty()) {
                this.setItem(SECONDARY_OUTPUT, outgrowth);
            }
            this.insertCraftRemaining(craftRemaining);
            this.popCraftRemaining(craftRemaining);
        });
        this.stopRunning();
    }

    public void insertCraftRemaining(List<ItemStack> craftRemaining) {
        MachineUtil.insertCraftRemaining(this, INPUT_SLOTS, craftRemaining);
    }

    public void popCraftRemaining(List<ItemStack> craftRemaining) {
        MachineUtil.popCraftRemaining(this.level, this.getBlockPos(), craftRemaining);
    }

    public void setCookingTime(int value) {
        this.cookingTime = value;
        this.setChanged();
    }

    public Optional<BlenderRecipe> getRecipe() {
        return this.recipeCheck.getRecipeFor(this, this.level).map(RecipeHolder::value);
    }

    public List<BlenderRecipe> getAllRecipe() {
        return this.level.getRecipeManager().getAllRecipesFor(RecipeRegistry.BLENDER_RECIPE_TYPE.get()).stream().map(RecipeHolder::value).toList();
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

    public void playBlenderOpenSound() {
        this.level.playSound(null, this.getBlockPos(), SoundRegistry.BLENDER_OPEN.get(), SoundSource.BLOCKS);
    }

    public void setOpen(boolean open) {
        this.level.setBlockAndUpdate(this.getBlockPos(), this.getBlockState().setValue(BlenderBlock.OPEN, !this.isRunning && open));
    }

    @Override
    public void startOpen(Player pPlayer) {
        super.startOpen(pPlayer);
        if (!this.remove && !pPlayer.isSpectator()) {
            this.openersCounter.incrementOpeners(pPlayer, this.getLevel(), this.getBlockPos(), this.getBlockState());
        }
    }

    @Override
    public void stopOpen(Player pPlayer) {
        super.stopOpen(pPlayer);
        if (!this.remove && !pPlayer.isSpectator()) {
            this.openersCounter.decrementOpeners(pPlayer, this.getLevel(), this.getBlockPos(), this.getBlockState());
        }
    }

    public void recheckOpen() {
        if (!this.remove) {
            this.openersCounter.recheckOpeners(this.getLevel(), this.getBlockPos(), this.getBlockState());
        }
    }

    @Override
    public NonNullList<ItemStack> getItems() {
        return this.items;
    }

    @Override
    protected boolean canAutomationInsert(int slot, ItemStack stack) {
        if (this.isRunning) {
            return false;
        }
        if (slot == CONTAINER) {
            return accepts(SlotInputLimitManager.BLENDER_INPUT_LIMIT, stack);
        }
        return slot >= MAIN_TOP_LEFT && slot <= SECONDARY_BOTTOM_RIGHT;
    }

    @Override
    protected int automationSlotLimit(int slot) {
        return slot <= SECONDARY_BOTTOM_RIGHT ? 8 : super.automationSlotLimit(slot);
    }

    @Override
    protected boolean isOutputSlot(int slot) {
        return slot == MAIN_OUTPUT || slot == SECONDARY_OUTPUT;
    }

    @Override
    public IItemHandler getItemHandler() {
        return new InvWrapper(this);
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int pContainerId, Inventory pPlayerInventory, Player pPlayer) {
        return new BlenderMenu(pContainerId, pPlayerInventory, this, this.data);
    }

    @Override
    public void loadAdditional(CompoundTag pTag, HolderLookup.Provider registries) {
        super.loadAdditional(pTag, registries);
        this.isRunning = pTag.getBoolean("isRunning");
        this.cookingTime = pTag.getInt("cookingTime");
    }

    @Override
    protected void saveAdditional(CompoundTag pTag, HolderLookup.Provider registries) {
        super.saveAdditional(pTag, registries);
        pTag.putBoolean("isRunning", this.isRunning);
        pTag.putInt("cookingTime", this.cookingTime);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(
                new AnimationController<>(
                        this,
                        "blender",
                        this::deployAnimController
                )
                        .triggerableAnim("animation.blender.working", DEPLOY_ANIM)
        );
    }

    protected <E extends BlenderBlockEntity> PlayState deployAnimController(final AnimationState<E> state) {
        state.getController().setAnimation(DEPLOY_ANIM);
        return PlayState.STOP;
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}
