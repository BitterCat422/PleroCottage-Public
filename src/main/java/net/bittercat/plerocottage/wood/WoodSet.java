package net.bittercat.plerocottage.wood;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.CeilingHangingSignBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.WallHangingSignBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.neoforged.neoforge.registries.DeferredHolder;

public record WoodSet(
    String name,
    WoodType woodType,
    DeferredHolder<Block, RotatedPillarBlock> log,
    DeferredHolder<Block, RotatedPillarBlock> wood,
    DeferredHolder<Block, RotatedPillarBlock> strippedLog,
    DeferredHolder<Block, RotatedPillarBlock> strippedWood,
    DeferredHolder<Block, Block> planks,
    DeferredHolder<Block, StairBlock> stairs,
    DeferredHolder<Block, SlabBlock> slab,
    DeferredHolder<Block, FenceBlock> fence,
    DeferredHolder<Block, FenceGateBlock> fenceGate,
    DeferredHolder<Block, DoorBlock> door,
    DeferredHolder<Block, TrapDoorBlock> trapdoor,
    DeferredHolder<Block, PressurePlateBlock> pressurePlate,
    DeferredHolder<Block, ButtonBlock> button,
    DeferredHolder<Block, StandingSignBlock> sign,
    DeferredHolder<Block, WallSignBlock> wallSign,
    DeferredHolder<Block, CeilingHangingSignBlock> hangingSign,
    DeferredHolder<Block, WallHangingSignBlock> wallHangingSign,
    DeferredHolder<Item, Item> signItem,
    DeferredHolder<Item, Item> hangingSignItem,
    DeferredHolder<Item, Item> vehicleItem,
    DeferredHolder<Item, Item> chestVehicleItem,
    boolean stalkStyle,
    boolean raft
) {

    public String blockTexture(String suffix) {
        return name + suffix;
    }
}
