package net.bittercat.plerocottage.machine.init;

import com.google.common.collect.ImmutableSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.bittercat.plerocottage.machine.PleroCottageMachine;
import net.bittercat.plerocottage.init.BlockRegistry;

import java.util.function.Supplier;

public class VillagerRegistry {
    public static final DeferredRegister<PoiType> POT_TYPE = DeferredRegister.create(Registries.POINT_OF_INTEREST_TYPE, PleroCottageMachine.MOD_ID);
    public static final DeferredRegister<VillagerProfession> VILLAGER_PROFESSION = DeferredRegister.create(Registries.VILLAGER_PROFESSION, PleroCottageMachine.MOD_ID);

    public static final DeferredHolder<PoiType, PoiType> CHEF_POI = poiRegister("chef_poi", BlockRegistry.OVEN);
    public static final DeferredHolder<VillagerProfession, VillagerProfession> CHEF = professionRegister("chef", CHEF_POI);

    public static final DeferredHolder<PoiType, PoiType> BARTENDER_POI = poiRegister("bartender_poi", BlockRegistry.FERMENTER);
    public static final DeferredHolder<VillagerProfession, VillagerProfession> BARTENDER = professionRegister("bartender", BARTENDER_POI);

    public static final DeferredHolder<PoiType, PoiType> ORCHARDIST_POI = poiRegister("orchardist_poi", BlockRegistry.TEAPOT);
    public static final DeferredHolder<VillagerProfession, VillagerProfession> ORCHARDIST = professionRegister("orchardist", ORCHARDIST_POI);

    public static DeferredHolder<PoiType, PoiType> poiRegister(String name, Supplier<Block> block) {
        return POT_TYPE.register(
                name,
                () -> new PoiType(
                        ImmutableSet.copyOf(block.get().getStateDefinition().getPossibleStates()),
                        1,
                        1
                )
        );
    }

    public static DeferredHolder<VillagerProfession, VillagerProfession> professionRegister(String name, Supplier<PoiType> poiType) {
        return VILLAGER_PROFESSION.register(
                name,
                () -> new VillagerProfession(
                        name,
                        poiTypeHolder -> poiTypeHolder.value() == poiType.get(),
                        poiTypeHolder -> poiTypeHolder.value() == poiType.get(),
                        ImmutableSet.of(),
                        ImmutableSet.of(),
                        null
                )
        );
    }
}
