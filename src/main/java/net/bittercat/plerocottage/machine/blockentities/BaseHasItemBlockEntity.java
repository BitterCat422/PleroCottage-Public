package net.bittercat.plerocottage.machine.blockentities;

import net.minecraft.world.item.crafting.Ingredient;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.ICapabilityProvider;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.wrapper.InvWrapper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public abstract class BaseHasItemBlockEntity extends BlockEntity implements Container,
        ICapabilityProvider<BaseHasItemBlockEntity, Direction, IItemHandler> {
    public IItemHandler itemHandler = null;

    public BaseHasItemBlockEntity(BlockEntityType<?> pType, BlockPos pPos, BlockState pBlockState) {
        super(pType, pPos, pBlockState);
        this.loadAndRevive();
    }

    public abstract NonNullList<ItemStack> getItems();

    public abstract IItemHandler getItemHandler();

    @Override
    public @Nullable IItemHandler getCapability(BaseHasItemBlockEntity holder, Direction side) {
        return this.itemHandler;
    }

    public void loadAndRevive() {
        this.itemHandler = new InvWrapper(this) {
            // 漏斗和管道只能取走成品：原料、容器等槽位被抽走会让进行中的配方按失败结算
            @Override
            public @NotNull ItemStack extractItem(int slot, int amount, boolean simulate) {
                return isOutputSlot(slot) ? super.extractItem(slot, amount, simulate) : ItemStack.EMPTY;
            }

            @Override
            public int getSlotLimit(int slot) {
                return automationSlotLimit(slot);
            }
        };
    }

    /** 自动化能否把物品放进这个槽位，规则要和界面里手动放入的一致。默认不能。 */
    protected boolean canAutomationInsert(int slot, ItemStack stack) {
        return false;
    }

    /** 这个槽位在界面里的堆叠上限，漏斗放入时同样遵守。 */
    protected int automationSlotLimit(int slot) {
        return this.getMaxStackSize();
    }

    protected static boolean accepts(List<Ingredient> limit, ItemStack stack) {
        return limit.stream().anyMatch(ingredient -> ingredient.test(stack));
    }

    /** 自动化可以取出物品的槽位，默认没有。 */
    protected boolean isOutputSlot(int slot) {
        return false;
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        this.saveAdditional(tag, registries);
        return tag;
    }

    @Override
    public void loadAdditional(CompoundTag pTag, HolderLookup.Provider registries) {
        super.loadAdditional(pTag, registries);
        this.getItems().clear();
        ContainerHelper.loadAllItems(pTag, this.getItems(), registries);
    }

    @Override
    protected void saveAdditional(CompoundTag pTag, HolderLookup.Provider registries) {
        super.saveAdditional(pTag, registries);
        ContainerHelper.saveAllItems(pTag, this.getItems(), registries);
    }

    @Override
    public boolean canPlaceItem(int pIndex, ItemStack pStack) {
        return this.canAutomationInsert(pIndex, pStack);
    }

    @Override
    public boolean canTakeItem(Container pTarget, int pIndex, ItemStack pStack) {
        return false;
    }

    @Override
    public int getContainerSize() {
        return this.getItems().size();
    }

    public boolean isFull() {
        int count = 0;
        for (ItemStack itemstack : this.getItems()) {
            if (!itemstack.isEmpty()) {
                count++;
            }
        }
        return count == this.getContainerSize();
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack itemstack : this.getItems()) {
            if (!itemstack.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public ItemStack getItem(int pSlot) {
        return pSlot >= 0 && pSlot < this.getItems().size() ? this.getItems().get(pSlot) : ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItem(int pSlot, int pAmount) {
        ItemStack itemstack = ContainerHelper.removeItem(this.getItems(), pSlot, pAmount);
        if (!itemstack.isEmpty()) {
            this.setChanged();
        }
        return itemstack;
    }

    @Override
    public ItemStack removeItemNoUpdate(int pSlot) {
        ItemStack itemstack = this.getItems().get(pSlot);
        if (itemstack.isEmpty()) {
            return ItemStack.EMPTY;
        } else {
            this.getItems().set(pSlot, ItemStack.EMPTY);
            return itemstack;
        }
    }

    @Override
    public void setItem(int pSlot, ItemStack pStack) {
        this.getItems().set(pSlot, pStack);
        if (!pStack.isEmpty() && pStack.getCount() > this.getMaxStackSize()) {
            pStack.setCount(this.getMaxStackSize());
        }
        this.setChanged();
    }

    @Override
    public boolean stillValid(Player pPlayer) {
        return Container.stillValidBlockEntity(this, pPlayer);
    }

    @Override
    public void clearContent() {
        this.getItems().clear();
        this.setChanged();
    }
}
