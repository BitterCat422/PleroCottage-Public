package net.bittercat.plerocottage.init;

import net.minecraft.core.registries.BuiltInRegistries;
import net.bittercat.plerocottage.PleroCottage;
import net.minecraft.core.particles.ParticleType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.minecraft.core.particles.SimpleParticleType;

public final class ParticleTypeRegistry {
    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES =
        DeferredRegister.create(BuiltInRegistries.PARTICLE_TYPE, PleroCottage.MODID);
    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPE = PARTICLE_TYPES;
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> COSY_STEAM =
        PARTICLE_TYPES.register("cosy_steam", () -> new SimpleParticleType(true));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> OIL_SPLASH =
        PARTICLE_TYPES.register("oil_splash", () -> new SimpleParticleType(false));

    private ParticleTypeRegistry() {
    }
}
