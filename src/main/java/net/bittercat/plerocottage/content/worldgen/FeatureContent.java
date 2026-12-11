package net.bittercat.plerocottage.content.worldgen;

import net.bittercat.plerocottage.init.FeatureRegistry;
import net.bittercat.plerocottage.worldgen.StructureTemplateFeature;
import net.bittercat.plerocottage.worldgen.StructureTemplateFeatureConfig;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class FeatureContent {
    public static final DeferredHolder<Feature<?>, StructureTemplateFeature> STRUCTURE_FEATURE =
        FeatureRegistry.FEATURES.register("structure_feature",
            () -> new StructureTemplateFeature(StructureTemplateFeatureConfig.CODEC));

    private FeatureContent() {
    }

    public static void bootstrap() {
    }
}
