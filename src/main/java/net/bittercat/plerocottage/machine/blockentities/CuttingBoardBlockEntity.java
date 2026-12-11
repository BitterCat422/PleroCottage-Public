package net.bittercat.plerocottage.machine.blockentities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.wrapper.InvWrapper;
import net.bittercat.plerocottage.machine.compat.farmersdelight.CuttingBoardRecipeCompat;
import net.bittercat.plerocottage.machine.compat.plerocottage.PleroCottageCompat;
import net.bittercat.plerocottage.machine.recipes.CuttingBoardMultipleRecipe;
import net.bittercat.plerocottage.machine.recipes.CuttingBoardSingleRecipe;
import net.bittercat.plerocottage.init.BlockEntityRegistry;
import net.bittercat.plerocottage.init.RecipeRegistry;
import net.bittercat.plerocottage.init.SoundRegistry;
import net.bittercat.plerocottage.machine.util.MachineUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CuttingBoardBlockEntity extends BaseHasItemBlockEntity {
    public static final int ITEMS_SIZE = 6;
    public final RecipeManager.CachedCheck<CuttingBoardBlockEntity.CuttingBoardCraftContainer, CuttingBoardSingleRecipe> singleRecipeCheck;
    public final RecipeManager.CachedCheck<CuttingBoardBlockEntity.CuttingBoardCraftContainer, CuttingBoardMultipleRecipe> multipleRecipeCheck;
    public final NonNullList<ItemStack> items = NonNullList.withSize(ITEMS_SIZE, ItemStack.EMPTY);
    public int craftIndex = 5;
    public boolean inCraft = false;

    public CuttingBoardBlockEntity(BlockPos pPos, BlockState pBlockState) {
        super(BlockEntityRegistry.CUTTING_BOARD.get(), pPos, pBlockState);
        this.singleRecipeCheck = RecipeManager.createCheck(RecipeRegistry.CUTTING_BOARD_SINGLE_RECIPE_TYPE.get());
        this.multipleRecipeCheck = RecipeManager.createCheck(RecipeRegistry.CUTTING_BOARD_MULTIPLE_RECIPE_TYPE.get());
    }

    public boolean craftSingleItem(Player player, ItemStack tool) {
        CuttingBoardCraftContainer container = new CuttingBoardCraftContainer(this, tool);
        boolean flag = false;
        while (this.craftIndex >= 0) {
            Optional<CuttingBoardSingleRecipe> recipe = this.getSingleRecipe(container);
            if (recipe.isPresent() && this.getItem(this.craftIndex + 1).isEmpty()) {
                CuttingBoardSingleRecipe cuttingBoardSingleRecipe = recipe.get();
                this.toolHurt(player, tool);
                ItemStack remaining = MachineUtil.getCraftRemaining(this.getItem(this.craftIndex), 1);
                ItemStack output = cuttingBoardSingleRecipe.assemble(container, this.level.registryAccess());
                this.setItem(this.craftIndex, ItemStack.EMPTY);
                if (!remaining.isEmpty()) {
                    this.dropItemStack(remaining);
                }
                this.dropItemStack(output);
                List<ItemStack> outgrowth = cuttingBoardSingleRecipe.rollForOutgrowths(this.level);
                if (!outgrowth.isEmpty()) {
                    outgrowth.forEach(this::dropItemStack);
                }
                if (PleroCottageCompat.isKnife(tool) || PleroCottageCompat.isAxe(tool)) {
                    this.level.playSound(null, this.getBlockPos(), SoundRegistry.CUTTING_BOARD_CUTTING.get(), SoundSource.BLOCKS);
                } else if (PleroCottageCompat.isRollingPin(tool)) {
                    this.level.playSound(null, this.getBlockPos(), SoundRegistry.CUTTING_BOARD_ROLL_OUT.get(), SoundSource.BLOCKS);
                }
                this.craftIndex--;
                this.inCraft = true;
                flag = true;
                break;
            }
            this.craftIndex--;
        }
        if (this.craftIndex < 0) {
            this.inCraft = false;
            this.resetCraftIndex();
        }
        return flag;
    }

    public boolean craftMultipleItem(Player player, ItemStack tool) {
        CuttingBoardCraftContainer container = new CuttingBoardCraftContainer(this, tool);
        Optional<CuttingBoardMultipleRecipe> recipe = this.getMultipleRecipe(container);
        if (recipe.isPresent()) {
            List<ItemStack> craftRemaining = new ArrayList<>();
            for (int i = 0; i < ITEMS_SIZE; i++) {
                ItemStack input = this.getItem(i);
                if (input.isEmpty()) continue;
                ItemStack remaining = MachineUtil.getCraftRemaining(input, 1);
                if (PleroCottageCompat.isDamageableMaterial(input)) {
                    PleroCottageCompat.damageItem(input, this.level);
                    if (!input.isEmpty()) {
                        remaining = input.copy();
                    }
                }
                if (!remaining.isEmpty()) {
                    craftRemaining.add(remaining);
                }
            }
            this.clearContent();
            craftRemaining.forEach(this::dropItemStack);
            this.dropItemStack(recipe.get().assemble(container, this.level.registryAccess()));
            List<ItemStack> outgrowth = recipe.get().rollForOutgrowths(this.level);
            if (!outgrowth.isEmpty()) {
                outgrowth.forEach(this::dropItemStack);
            }
            this.toolHurt(player, tool);
            if (tool.isEmpty()) {
                this.level.playSound(null, this.getBlockPos(), SoundRegistry.CUTTING_BOARD_CRAFTING.get(), SoundSource.BLOCKS);
            } else if (PleroCottageCompat.isKnife(tool) || PleroCottageCompat.isAxe(tool)) {
                this.level.playSound(null, this.getBlockPos(), SoundRegistry.CUTTING_BOARD_CUTTING.get(), SoundSource.BLOCKS);
            } else if (PleroCottageCompat.isRollingPin(tool)) {
                this.level.playSound(null, this.getBlockPos(), SoundRegistry.CUTTING_BOARD_ROLL_OUT.get(), SoundSource.BLOCKS);
            }
            return true;
        }
        return false;
    }

    public void toolHurt(Player player, ItemStack tool) {
        if (!tool.isEmpty()) {
            tool.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
        }
    }

    public void dropItemStack(ItemStack itemStack) {
        BlockPos blockPos = this.getBlockPos();
        Containers.dropItemStack(this.level, blockPos.getX(), blockPos.getY(), blockPos.getZ(), itemStack);
    }

    public void resetCraftIndex() {
        this.craftIndex = 5;
        this.setChanged();
    }

    public Optional<CuttingBoardSingleRecipe> getSingleRecipe(CuttingBoardCraftContainer container) {
        Optional<CuttingBoardSingleRecipe> recipe = this.singleRecipeCheck.getRecipeFor(container, this.level).map(RecipeHolder::value);
        if (recipe.isEmpty()) {
            for (CuttingBoardSingleRecipe singleRecipe : CuttingBoardRecipeCompat.recipes()) {
                if (singleRecipe.matches(container, this.level)) {
                    return Optional.of(singleRecipe);
                }
            }
        }
        return recipe;
    }

    public Optional<CuttingBoardMultipleRecipe> getMultipleRecipe(CuttingBoardCraftContainer container) {
        return this.multipleRecipeCheck.getRecipeFor(container, this.level).map(RecipeHolder::value);
    }

    @Override
    public NonNullList<ItemStack> getItems() {
        return this.items;
    }

    @Override
    public IItemHandler getItemHandler() {
        return new InvWrapper(this);
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    public void loadAdditional(CompoundTag pTag, HolderLookup.Provider registries) {
        super.loadAdditional(pTag, registries);
        this.craftIndex = pTag.getInt("craftIndex");
    }

    @Override
    protected void saveAdditional(CompoundTag pTag, HolderLookup.Provider registries) {
        super.saveAdditional(pTag, registries);
        pTag.putInt("craftIndex", this.craftIndex);
    }

    public static class CuttingBoardCraftContainer implements Container, RecipeInput {
        public CuttingBoardBlockEntity blockEntity;
        public ItemStack tool;

        public CuttingBoardCraftContainer(CuttingBoardBlockEntity blockEntity, ItemStack tool) {
            this.blockEntity = blockEntity;
            this.tool = tool;
        }

        @Override
        public int size() {
            return this.getContainerSize();
        }

        public ItemStack getMaterial() {
            return this.blockEntity.getItem(this.blockEntity.craftIndex);
        }

        public NonNullList<ItemStack> getAllItem() {
            return this.blockEntity.items;
        }

        @Override
        public int getContainerSize() {
            return 0;
        }

        @Override
        public boolean isEmpty() {
            return false;
        }

        @Override
        public ItemStack getItem(int pSlot) {
            return null;
        }

        @Override
        public ItemStack removeItem(int pSlot, int pAmount) {
            return null;
        }

        @Override
        public ItemStack removeItemNoUpdate(int pSlot) {
            return null;
        }

        @Override
        public void setItem(int pSlot, ItemStack pStack) {

        }

        @Override
        public void setChanged() {
        }

        @Override
        public boolean stillValid(Player pPlayer) {
            return false;
        }

        @Override
        public void clearContent() {
        }
    }
}
