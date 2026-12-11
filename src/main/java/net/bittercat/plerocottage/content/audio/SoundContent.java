package net.bittercat.plerocottage.content.audio;

import net.bittercat.plerocottage.PleroCottage;
import net.bittercat.plerocottage.init.SoundRegistry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class SoundContent {
    public static final DeferredHolder<SoundEvent, SoundEvent> DUCK_AMBIENT = sound("entity.duck.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> DUCK_HURT = sound("entity.duck.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> DUCK_DEATH = sound("entity.duck.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> DUCK_STEP = sound("entity.duck.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> TURKEY_AMBIENT = sound("entity.turkey.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> TURKEY_HURT = sound("entity.turkey.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> TURKEY_DEATH = sound("entity.turkey.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> TURKEY_STEP = sound("entity.turkey.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> ROLLING_PIN_FLATTEN = sound("item.rolling_pin.flatten");
    public static final DeferredHolder<SoundEvent, SoundEvent> TRANSMUTATION_DAZZLING_GLEAM =
        sound("effect.transmutation.dazzling_gleam");
    public static final DeferredHolder<SoundEvent, SoundEvent> MOMENTARY_METEOR_STARDUST_SHATTER =
        sound("effect.momentary_meteor.stardust_shatter");

    private SoundContent() {
    }

    private static DeferredHolder<SoundEvent, SoundEvent> sound(String id) {
        return SoundRegistry.SOUND_EVENTS.register(id, () -> SoundEvent.createVariableRangeEvent(
            ResourceLocation.fromNamespaceAndPath(PleroCottage.MODID, id)));
    }

    public static void bootstrap() {
    }
}
