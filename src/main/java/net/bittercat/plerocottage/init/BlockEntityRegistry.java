package net.bittercat.plerocottage.init;

import net.minecraft.core.registries.BuiltInRegistries;
import net.bittercat.plerocottage.PleroCottage;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.bittercat.plerocottage.machine.blockentities.*;

public final class BlockEntityRegistry {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
        DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, PleroCottage.MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPE = BLOCK_ENTITIES;
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<IceCreamMachineBlockEntity>> ICE_CREAM_MACHINE =
        BLOCK_ENTITIES.register("ice_cream_machine", () -> BlockEntityType.Builder.of(IceCreamMachineBlockEntity::new, BlockRegistry.ICE_CREAM_MACHINE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FryerBlockEntity>> FRYER =
        BLOCK_ENTITIES.register("fryer", () -> BlockEntityType.Builder.of(FryerBlockEntity::new, BlockRegistry.FRYER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<OvenBlockEntity>> OVEN =
        BLOCK_ENTITIES.register("oven", () -> BlockEntityType.Builder.of(OvenBlockEntity::new, BlockRegistry.OVEN.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TeapotBlockEntity>> TEAPOT =
        BLOCK_ENTITIES.register("teapot", () -> BlockEntityType.Builder.of(TeapotBlockEntity::new, BlockRegistry.TEAPOT.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FermenterBlockEntity>> FERMENTER =
        BLOCK_ENTITIES.register("fermenter", () -> BlockEntityType.Builder.of(FermenterBlockEntity::new, BlockRegistry.FERMENTER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BlenderBlockEntity>> BLENDER =
        BLOCK_ENTITIES.register("blender", () -> BlockEntityType.Builder.of(BlenderBlockEntity::new, BlockRegistry.BLENDER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CuttingBoardBlockEntity>> CUTTING_BOARD =
        BLOCK_ENTITIES.register("cutting_board", () -> BlockEntityType.Builder.of(CuttingBoardBlockEntity::new, BlockRegistry.CUTTING_BOARD.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<StockPotBlockEntity>> STOCK_POT =
        BLOCK_ENTITIES.register("stock_pot", () -> BlockEntityType.Builder.of(StockPotBlockEntity::new, BlockRegistry.STOCK_POT.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SaucepanAndWhiskBlockEntity>> SAUCEPAN_AND_WHISK =
        BLOCK_ENTITIES.register("saucepan_and_whisk", () -> BlockEntityType.Builder.of(SaucepanAndWhiskBlockEntity::new, BlockRegistry.SAUCEPAN_AND_WHISK.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CooktopBlockEntity>> COOKTOP =
        BLOCK_ENTITIES.register("cooktop", () -> BlockEntityType.Builder.of(CooktopBlockEntity::new, BlockRegistry.COOKTOP.get()).build(null));

    private BlockEntityRegistry() {
    }
}
