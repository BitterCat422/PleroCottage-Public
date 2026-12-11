package net.bittercat.plerocottage.machine.blockentities;

import net.bittercat.plerocottage.blockentities.DisplayContainerBlockEntity;
import net.bittercat.plerocottage.blockentities.FurnitureBlockEntity;
import net.bittercat.plerocottage.content.blockentities.BlockEntityContent;
import net.bittercat.plerocottage.init.BlockEntityRegistry;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.minecraft.core.Direction;

public final class MachineCapabilities {

    private MachineCapabilities() {
    }

    public static void register(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, BlockEntityRegistry.FRYER.get(),
            (FryerBlockEntity be, Direction side) -> be.getFluidHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, BlockEntityRegistry.ICE_CREAM_MACHINE.get(),
            (IceCreamMachineBlockEntity be, Direction side) -> be.getFluidHandler());

        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, BlockEntityRegistry.ICE_CREAM_MACHINE.get(),
            (BaseHasItemBlockEntity be, Direction side) -> be.getCapability(be, side));
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, BlockEntityRegistry.FRYER.get(),
            (BaseHasItemBlockEntity be, Direction side) -> be.getCapability(be, side));
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, BlockEntityRegistry.OVEN.get(),
            (BaseHasItemBlockEntity be, Direction side) -> be.getCapability(be, side));
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, BlockEntityRegistry.TEAPOT.get(),
            (BaseHasItemBlockEntity be, Direction side) -> be.getCapability(be, side));
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, BlockEntityRegistry.FERMENTER.get(),
            (BaseHasItemBlockEntity be, Direction side) -> be.getCapability(be, side));
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, BlockEntityRegistry.BLENDER.get(),
            (BaseHasItemBlockEntity be, Direction side) -> be.getCapability(be, side));
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, BlockEntityRegistry.CUTTING_BOARD.get(),
            (BaseHasItemBlockEntity be, Direction side) -> be.getCapability(be, side));
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, BlockEntityRegistry.STOCK_POT.get(),
            (BaseHasItemBlockEntity be, Direction side) -> be.getCapability(be, side));
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, BlockEntityRegistry.SAUCEPAN_AND_WHISK.get(),
            (BaseHasItemBlockEntity be, Direction side) -> be.getCapability(be, side));

        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, BlockEntityContent.CABINET.get(),
            (FurnitureBlockEntity be, Direction side) -> be.getCapability(be, side));
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, BlockEntityContent.DRAWER.get(),
            (FurnitureBlockEntity be, Direction side) -> be.getCapability(be, side));
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, BlockEntityContent.HAY_NEST.get(),
            (DisplayContainerBlockEntity be, Direction side) -> be.getCapability(be, side));
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, BlockEntityContent.EGG_INCUBATOR.get(),
            (DisplayContainerBlockEntity be, Direction side) -> be.getCapability(be, side));
    }
}
