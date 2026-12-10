package net.bittercat.plerocottage.machine.network.server.packet;

import net.bittercat.plerocottage.PleroCottage;
import net.bittercat.plerocottage.machine.items.ShakerItem;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ShakerSelectPacket(int containerId, int slotIndex, int selectedSlot)
        implements CustomPacketPayload {
    public static final Type<ShakerSelectPacket> TYPE =
        new Type<>(ResourceLocation.fromNamespaceAndPath(PleroCottage.MODID, "shaker_select"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ShakerSelectPacket> STREAM_CODEC =
        StreamCodec.composite(
            ByteBufCodecs.VAR_INT, ShakerSelectPacket::containerId,
            ByteBufCodecs.VAR_INT, ShakerSelectPacket::slotIndex,
            ByteBufCodecs.VAR_INT, ShakerSelectPacket::selectedSlot,
            ShakerSelectPacket::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ShakerSelectPacket payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                payload.apply(player);
            }
        });
    }

    private void apply(ServerPlayer player) {
        AbstractContainerMenu menu = player.containerMenu;
        if (menu.containerId != containerId || slotIndex < 0 || slotIndex >= menu.slots.size()) return;
        Slot slot = menu.getSlot(slotIndex);
        if (!slot.allowModification(player) || !(slot.getItem().getItem() instanceof ShakerItem)) return;
        ItemStack shaker = slot.getItem();
        ItemStackHandler contents = ShakerItem.contents(shaker, player.level().registryAccess());
        if (!ShakerItem.selectExtractionSlot(shaker, contents, selectedSlot)) return;
        slot.setChanged();
        menu.broadcastChanges();
    }
}
