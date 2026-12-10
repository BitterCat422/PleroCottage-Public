package net.bittercat.plerocottage.worldgen;

import java.util.Optional;

import net.bittercat.plerocottage.PleroCottage;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;

public final class ModTreeGrower {

    private ModTreeGrower() {
    }

    public static TreeGrower create(String name) {
        return create(ResourceKey.create(Registries.CONFIGURED_FEATURE,
            ResourceLocation.fromNamespaceAndPath(PleroCottage.MODID, name + "_tree")));
    }

    public static TreeGrower create(ResourceKey<ConfiguredFeature<?, ?>> feature) {
        return new TreeGrower(name(feature), Optional.empty(), Optional.of(feature), Optional.empty());
    }

    private static String name(ResourceKey<ConfiguredFeature<?, ?>> feature) {
        return feature.location().getPath();
    }
}
