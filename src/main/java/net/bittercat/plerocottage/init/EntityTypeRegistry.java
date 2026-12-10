package net.bittercat.plerocottage.init;

import net.minecraft.core.registries.BuiltInRegistries;
import net.bittercat.plerocottage.PleroCottage;
import net.minecraft.world.entity.EntityType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class EntityTypeRegistry {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
        DeferredRegister.create(BuiltInRegistries.ENTITY_TYPE, PleroCottage.MODID);

    private EntityTypeRegistry() {
    }
}
