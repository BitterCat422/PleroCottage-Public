package net.bittercat.plerocottage.content.fluids;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.PushReaction;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import net.bittercat.plerocottage.PleroCottage;
import net.bittercat.plerocottage.init.BlockRegistry;
import net.bittercat.plerocottage.init.FluidRegistry;
import net.bittercat.plerocottage.init.ItemRegistry;
import net.bittercat.plerocottage.items.ModFlowingFluid;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class FluidContent {
    private static final List<String> FLUIDS = List.of(
        "vanilla_ice_cream_fluid",
        "blueberry_ice_cream_fluid",
        "cherries_ice_cream_fluid",
        "starfruit_ice_cream_fluid",
        "chocolate_ice_cream_fluid",
        "jalapeno_ice_cream_fluid",
        "olive_oil",
        "cake_liquid"
    );
    private static final Map<String, DeferredHolder<FluidType, FluidType>> TYPES = new HashMap<>();
    private static final Map<String, DeferredHolder<Fluid, FlowingFluid>> SOURCES = new HashMap<>();
    private static final Map<String, DeferredHolder<Fluid, FlowingFluid>> FLOWING = new HashMap<>();
    private static final Map<String, DeferredHolder<Block, LiquidBlock>> BLOCKS = new HashMap<>();
    private static final Map<String, DeferredHolder<Item, Item>> BUCKETS = new HashMap<>();

    private FluidContent() {
    }

    public static void bootstrap() {
        FLUIDS.forEach(FluidContent::registerFluid);
        FLUIDS.forEach(FluidContent::registerBlock);
        FLUIDS.forEach(FluidContent::registerBucket);
    }

    private static void registerFluid(String name) {
        TYPES.put(name, FluidRegistry.FLUID_TYPES.register(name + "_type", () -> new TexturedFluidType(name)));
        SOURCES.put(name, FluidRegistry.FLUIDS.<FlowingFluid>register(name, () -> new ModFlowingFluid.Source(name)));
        FLOWING.put(name, FluidRegistry.FLUIDS.<FlowingFluid>register("flowing_" + name,
            () -> new ModFlowingFluid.Flowing(name)));
    }

    private static void registerBlock(String name) {
        BLOCKS.put(name, BlockRegistry.register(name, () -> new LiquidBlock(
            source(name).get(),
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE).replaceable().noCollission()
                .strength(100.0F).pushReaction(PushReaction.DESTROY).noLootTable().liquid())));
    }

    private static void registerBucket(String name) {
        BUCKETS.put(name, ItemRegistry.register(name + "_bucket",
            () -> new BucketItem(source(name).get(),
                new Item.Properties().stacksTo(1).craftRemainder(Items.BUCKET))));
    }

    public static DeferredHolder<FluidType, FluidType> type(String name) {
        return TYPES.get(name);
    }

    public static DeferredHolder<Fluid, FlowingFluid> source(String name) {
        return SOURCES.get(name);
    }

    public static DeferredHolder<Fluid, FlowingFluid> flowing(String name) {
        return FLOWING.get(name);
    }

    public static DeferredHolder<Block, LiquidBlock> block(String name) {
        return BLOCKS.get(name);
    }

    public static DeferredHolder<Item, Item> bucket(String name) {
        return BUCKETS.get(name);
    }

    public static Collection<DeferredHolder<Item, Item>> buckets() {
        return BUCKETS.values();
    }

    private static final class TexturedFluidType extends FluidType {
        private final String name;

        private TexturedFluidType(String name) {
            super(Properties.create().canHydrate(true).supportsBoating(true)
                .sound(SoundActions.BUCKET_FILL,
                    SoundEvents.BUCKET_FILL)
                .sound(SoundActions.BUCKET_EMPTY,
                    SoundEvents.BUCKET_EMPTY));
            this.name = name;
        }

        @Override
        public void initializeClient(Consumer<IClientFluidTypeExtensions> consumer) {
            consumer.accept(new IClientFluidTypeExtensions() {
                @Override
                public ResourceLocation getStillTexture() {
                    return ResourceLocation.fromNamespaceAndPath(PleroCottage.MODID, "block/" + name + "_still");
                }

                @Override
                public ResourceLocation getFlowingTexture() {
                    return ResourceLocation.fromNamespaceAndPath(PleroCottage.MODID, "block/" + name + "_flow");
                }
            });
        }
    }
}
