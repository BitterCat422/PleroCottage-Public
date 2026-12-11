package net.bittercat.plerocottage.events;

import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.fml.common.EventBusSubscriber;
import net.minecraft.tags.DamageTypeTags;
import net.bittercat.plerocottage.config.Config;
import net.bittercat.plerocottage.content.effects.MobEffectContent;
import net.bittercat.plerocottage.content.audio.SoundContent;
import net.bittercat.plerocottage.content.particles.ParticleContent;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.player.Player;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.bittercat.plerocottage.items.AnimalKnifeItem;

import java.util.UUID;
import java.util.List;

@EventBusSubscriber(modid = "plerocottage")
public final class MobEffectEvents {

    private static final String TRANSMUTATION_REENTRY_TAG = "PleroCottageTransmutationReentry";
    private static final String TRANSMUTATION_TARGET_TAG = "PleroCottageTransmutationTarget";
    private static final String TRANSMUTATION_COUNT_TAG = "PleroCottageTransmutationCount";
    private static final String MOMENTARY_METEOR_PENDING_TARGET_TAG = "PleroCottageMomentaryMeteorPendingTarget";
    private static final String MENTHOL_AWAKENING_REENTRY_TAG = "PleroCottageMentholAwakeningReentry";
    private static final String MENTHOL_AWAKENING_PENDING_UPGRADES_TAG = "PleroCottageMentholAwakeningPendingUpgrades";
    private static final String MENTHOL_AWAKENING_PENDING_DOWNGRADE_TAG = "PleroCottageMentholAwakeningPendingDowngrade";
    private static final String MENTHOL_AWAKENING_ACTIVE_LAST_TICK_TAG = "PleroCottageMentholAwakeningActiveLastTick";
    private static final int MAX_EFFECT_DURATION = 72_000;
    private static final String BERRY_ARMOR_TICKS = "PleroCottageBerryArmorTicks";
    private static final ResourceLocation BERRY_ARMOR_MODIFIER_ID =
        ResourceLocation.fromNamespaceAndPath("plerocottage", "berry_armor");
    private static final ResourceLocation LURKING_DANGER_MODIFIER_ID =
        ResourceLocation.fromNamespaceAndPath("plerocottage", "lurking_danger_speed");

    private MobEffectEvents() {
    }

    @SubscribeEvent
    public static void onLivingAttack(LivingIncomingDamageEvent event) {
        LivingEntity target = event.getEntity();

        if (target.hasEffect(MobEffectContent.ROSA_HEDGE)) {
            int amplifier = target.getEffect(MobEffectContent.ROSA_HEDGE).getAmplifier();
            if (event.getAmount() <= 2.0F + 0.25F * (amplifier + 1)
                && !event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
                event.setCanceled(true);
            }
        }

        if (target.hasEffect(MobEffectContent.HACKED_THORNS) && event.getSource().getDirectEntity() instanceof Projectile) {
            event.setCanceled(true);
        }
        if (event.isCanceled()) {
            return;
        }

        if (event.getSource().getEntity() instanceof Player attacker
            && attacker.hasEffect(MobEffectContent.BURSTING_BERRY)
            && isCritical(event.getSource(), attacker)) {
            applyTemporaryArmorBreak(target);
        }

        if (event.getSource().getEntity() instanceof Player attacker
            && attacker.hasEffect(MobEffectContent.LURKING_DANGER)) {
            attacker.getPersistentData().putInt("PleroCottageLurkingTicks", -10);
        }

    }

    private static boolean isCritical(DamageSource source, Player player) {
        if (source.getDirectEntity() instanceof AbstractArrow arrow) {
            return arrow.isCritArrow();
        }
        return source.getDirectEntity() == player
            && player.fallDistance > 0 && !player.onGround() && !player.isInWater()
            && !player.hasEffect(MobEffects.BLINDNESS) && !player.isPassenger() && !player.isSprinting()
            && AttackCharge.of(player) >= 0.9F;
    }

    private static void applyTemporaryArmorBreak(LivingEntity target) {
        if (target.level().isClientSide()) {
            return;
        }
        var armor = target.getAttribute(Attributes.ARMOR);
        if (armor == null) {
            return;
        }
        AttributeModifier modifier = new AttributeModifier(BERRY_ARMOR_MODIFIER_ID,
            -1.0D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        if (armor.getModifier(BERRY_ARMOR_MODIFIER_ID) != null) {
            armor.removeModifier(BERRY_ARMOR_MODIFIER_ID);
        }
        armor.addTransientModifier(modifier);
        target.getPersistentData().putInt(BERRY_ARMOR_TICKS, 60);
    }

    @SubscribeEvent
    public static void onLivingTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof LivingEntity entity)) {
            return;
        }
        if (entity.level().isClientSide()) {
            return;
        }
        processMentholAwakeningChanges(entity);
        var data = entity.getPersistentData();
        int ticks = data.getInt(BERRY_ARMOR_TICKS);
        if (ticks <= 0) {
            return;
        }
        var armor = entity.getAttribute(Attributes.ARMOR);
        if (armor != null && armor.getModifier(BERRY_ARMOR_MODIFIER_ID) == null) {
            armor.addTransientModifier(new AttributeModifier(BERRY_ARMOR_MODIFIER_ID, -1.0D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
        if (ticks == 1) {
            if (armor != null) {
                armor.removeModifier(BERRY_ARMOR_MODIFIER_ID);
            }
            data.remove(BERRY_ARMOR_TICKS);
        } else {
            data.putInt(BERRY_ARMOR_TICKS, ticks - 1);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onTransmutationAttack(LivingIncomingDamageEvent event) {
        LivingEntity target = event.getEntity();
        LivingEntity attacker = event.getSource().getEntity() instanceof LivingEntity living ? living : null;
        if (target.level().isClientSide() || event.isCanceled()
            || target.getPersistentData().getBoolean(TRANSMUTATION_REENTRY_TAG)
            || !(attacker instanceof Player player) || event.getSource().getDirectEntity() != attacker
            || player.getPersistentData().getBoolean("PleroCottageHappySweep")
            || AttackCharge.of(player) < 0.9F
            || !attacker.hasEffect(MobEffectContent.TRANSMUTATION_ELIXIR)) {
            return;
        }
        var data = attacker.getPersistentData();
        String targetId = target.getStringUUID();
        if (!data.getString(TRANSMUTATION_TARGET_TAG).equals(targetId)) {
            data.putString(TRANSMUTATION_TARGET_TAG, targetId);
            data.putInt(TRANSMUTATION_COUNT_TAG, 0);
        }
        int count = data.getInt(TRANSMUTATION_COUNT_TAG) + 1;
        data.putInt(TRANSMUTATION_COUNT_TAG, count % 3);
        if (count % 3 == 0) {
            int amplifier = attacker.getEffect(MobEffectContent.TRANSMUTATION_ELIXIR).getAmplifier();
            float baseRatio = 0.45F + 0.025F * (amplifier + 1);
            float randomMultiplier = 0.15F + target.getRandom().nextFloat() * 1.10F;
            float ratio = Math.min(0.85F, Math.round(baseRatio * randomMultiplier * 100.0F) / 100.0F);
            float extraDamage = target.getHealth() * ratio;
            target.getPersistentData().putBoolean(TRANSMUTATION_REENTRY_TAG, true);
            boolean damaged;
            try {
                damaged = target.hurt(target.damageSources().magic(), extraDamage);
            } finally {
                target.getPersistentData().remove(TRANSMUTATION_REENTRY_TAG);
            }
            if (damaged) {
                target.level().playSound(null, target.getX(), target.getY(), target.getZ(),
                    SoundContent.TRANSMUTATION_DAZZLING_GLEAM.get(), SoundSource.PLAYERS, 1.25F, 1.0F);
                if (player.level() instanceof ServerLevel level) {
                    var targetBox = target.getBoundingBox();
                    double collisionScale = Math.max(
                        targetBox.getXsize() / 0.6D,
                        targetBox.getYsize() / 1.8D);
                    double scale = 1.0D + (collisionScale - 1.0D) * 0.25D;
                    
                    level.sendParticles(ParticleContent.TRANSMUTATION_MAGIC_CIRCLE.get(),
                        targetBox.getCenter().x, targetBox.getCenter().y, targetBox.getCenter().z,
                        0, scale, 0.0D, 0.0D, 1.0D);
                }
                if (player.hasEffect(MobEffectContent.HAPPY_AURA)) {
                    applyHappyAuraSweep(player, target, extraDamage);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onLivingHurt(LivingDamageEvent.Pre event) {
        LivingEntity target = event.getEntity();
        var damageSource = event.getSource();
        var attacker = damageSource.getEntity();

        if (target instanceof Animal animal && !animal.isBaby()
            && damageSource.getDirectEntity() == attacker
            && attacker instanceof LivingEntity livingAttacker
            && livingAttacker.getMainHandItem().getItem() instanceof AnimalKnifeItem) {
            event.setNewDamage(event.getNewDamage() * 2.0F);
        }

        if (target.hasEffect(MobEffectContent.DARK_WRATH) && attacker instanceof LivingEntity) {
            int amplifier = target.getEffect(MobEffectContent.DARK_WRATH).getAmplifier();
            event.setNewDamage(event.getNewDamage() * (1.0F - Math.min(1.0F, 0.50F + 0.05F * (amplifier + 1))));
        }

        if (attacker instanceof Player livingAttacker && damageSource.getDirectEntity() == livingAttacker
            && !livingAttacker.getPersistentData().getBoolean("PleroCottageHappySweep")
            && livingAttacker.hasEffect(MobEffectContent.DARK_WRATH)) {
            int amplifier = livingAttacker.getEffect(MobEffectContent.DARK_WRATH).getAmplifier();
            event.setNewDamage(event.getNewDamage() * (1.5F + 0.05F * (amplifier + 1)));
        }

        if (attacker instanceof Player livingAttacker
            && !livingAttacker.getPersistentData().getBoolean("PleroCottageHappySweep")
            && isCritical(event)
            && livingAttacker.hasEffect(MobEffectContent.BURSTING_BERRY)) {
            int amplifier = livingAttacker.getEffect(MobEffectContent.BURSTING_BERRY).getAmplifier();
            event.setNewDamage(event.getNewDamage() * (1.0F + 0.50F + 0.05F * (amplifier + 1)));
        }

        if (attacker instanceof Player livingAttacker && damageSource.getDirectEntity() == livingAttacker
            && !livingAttacker.getPersistentData().getBoolean("PleroCottageHappySweep")
            && livingAttacker.hasEffect(MobEffectContent.MOMENTARY_METEOR)
            && AttackCharge.of(livingAttacker) >= 0.9F) {
            int amplifier = livingAttacker.getEffect(MobEffectContent.MOMENTARY_METEOR).getAmplifier();
            event.setNewDamage(event.getNewDamage() * (5.0F + 0.15F * (amplifier + 1)));
            livingAttacker.getPersistentData().putString(
                MOMENTARY_METEOR_PENDING_TARGET_TAG, target.getStringUUID());
        }

        if (attacker instanceof Player player && damageSource.getDirectEntity() == player
            && !player.getPersistentData().getBoolean("PleroCottageHappySweep")
            && player.hasEffect(MobEffectContent.HAPPY_AURA)) {
            applyHappyAuraSweep(player, target, event.getNewDamage());
        }

        if (target.hasEffect(MobEffectContent.KIWING_WHEREABOUTS)) {
            int amplifier = target.getEffect(MobEffectContent.KIWING_WHEREABOUTS).getAmplifier();
            if (attacker instanceof LivingEntity && !target.level().isClientSide()) {
                int duration = 10 + (amplifier + 1) * 2;
                target.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, duration, 0, false, false));
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, duration, 2, false, false));
                target.invulnerableTime = Math.max(target.invulnerableTime, duration + 10);
            }
            if (damageSource.is(DamageTypeTags.IS_FALL)) {
                event.setNewDamage(event.getNewDamage() * (1.0F - (0.4F + (amplifier + 1) * 0.04F)));
            }
        }

        if (target.hasEffect(MobEffectContent.ICE_BARRIER)) {
            reduceWithIceBarrier(event);
        }

        if (target.hasEffect(MobEffectContent.SNOW_VEIL)) {
            reduceWithSnowVeil(event);
        }

        if (target.hasEffect(MobEffectContent.AURORA_VEIL)) {
            reduceWithAuroraVeil(event);
        }

        if (target.hasEffect(MobEffectContent.HACKED_THORNS) && attacker instanceof LivingEntity
            && damageSource.getDirectEntity() == attacker && !damageSource.is(DamageTypes.THORNS)) {
            int amplifier = target.getEffect(MobEffectContent.HACKED_THORNS).getAmplifier();
            Vec3 direction = attacker.position().subtract(target.position()).normalize()
                .scale(0.35 * (amplifier + 1));
            attacker.setDeltaMovement(direction);
            float reflected = event.getNewDamage() * target.getArmorValue()
                * (0.05F + 0.005F * (amplifier + 1));
            if (reflected > 0) {
                attacker.hurt(target.damageSources().thorns(target), reflected);
            }
            target.level().playSound(null, target.blockPosition(),
                SoundEvents.PLAYER_ATTACK_KNOCKBACK,
                SoundSource.PLAYERS, 0.8F, 1.5F);
        }

        if (target.hasEffect(MobEffectContent.POISON_HEAL_MEDICINE) && damageSource.is(DamageTypes.MAGIC)) {
            int amplifier = target.getEffect(MobEffectContent.POISON_HEAL_MEDICINE).getAmplifier();
            float heal = event.getNewDamage() * (0.70F + 0.05F * (amplifier + 1));
            event.setNewDamage(0.0F);
            target.heal(heal);
        }
    }

    @SubscribeEvent
    public static void onLivingDamage(LivingDamageEvent.Pre event) {
        if (!(event.getSource().getDirectEntity() instanceof Player player)) {
            return;
        }
        var data = player.getPersistentData();
        if (!data.getString(MOMENTARY_METEOR_PENDING_TARGET_TAG).equals(event.getEntity().getStringUUID())) {
            return;
        }
        data.remove(MOMENTARY_METEOR_PENDING_TARGET_TAG);
        if (event.getNewDamage() > 0.0F && player.level() instanceof ServerLevel level) {
            level.playSound(null, event.getEntity().getX(), event.getEntity().getY(), event.getEntity().getZ(),
                SoundContent.MOMENTARY_METEOR_STARDUST_SHATTER.get(), SoundSource.PLAYERS, 1.15F, 1.0F);
            spawnMomentaryMeteorStars(level, event.getEntity());
        }
        if (event.getNewDamage() < event.getEntity().getHealth()) {
            player.removeEffect(MobEffectContent.MOMENTARY_METEOR);
        }
    }

    private static void spawnMomentaryMeteorStars(ServerLevel level, LivingEntity target) {
        Vec3 center = target.getBoundingBox().getCenter();
        level.sendParticles(ParticleContent.MOMENTARY_METEOR_STARS.get(),
            center.x, center.y, center.z, 5,
            0.15D, 0.15D, 0.15D, 0.30D);
    }

    private static boolean isCritical(LivingDamageEvent.Pre event) {
        if (event.getSource().getDirectEntity() instanceof AbstractArrow arrow) {
            return arrow.isCritArrow();
        }
        return event.getSource().getEntity() instanceof Player player
            && event.getSource().getDirectEntity() == player
            && player.fallDistance > 0 && !player.onGround() && !player.isInWater()
            && !player.hasEffect(MobEffects.BLINDNESS) && !player.isPassenger() && !player.isSprinting()
            && AttackCharge.of(player) >= 0.9F;
    }

    private static void applyHappyAuraSweep(Player player, LivingEntity target, float damage) {
        int amplifier = player.getEffect(MobEffectContent.HAPPY_AURA).getAmplifier();
        float sweepDamage = damage * (0.70F + 0.05F * (amplifier + 1));
        for (LivingEntity nearby : player.level().getEntitiesOfClass(LivingEntity.class,
            target.getBoundingBox().inflate(1.0D, 0.25D, 1.0D),
            other -> other != target && other != player
                && !other.hasEffect(MobEffectContent.HAPPY_AURA)
                && !(other instanceof TamableAnimal tamable && tamable.isTame()))) {
            player.getPersistentData().putBoolean("PleroCottageHappySweep", true);
            try {
                nearby.hurt(player.damageSources().playerAttack(player), sweepDamage);
            } finally {
                player.getPersistentData().remove("PleroCottageHappySweep");
            }
        }
    }

    private static void reduceWithIceBarrier(LivingDamageEvent.Pre event) {
        LivingEntity entity = event.getEntity();
        var source = event.getSource();
        int amplifier = entity.getEffect(MobEffectContent.ICE_BARRIER).getAmplifier();
        float temperature = entity.level().getBiome(entity.blockPosition()).value().getBaseTemperature() * 100.0F;
        float threshold = (float) Math.floor((amplifier + 1) * 0.5F)
            + (temperature < 15.0F ? 14.0F : temperature > 150.0F ? 2.0F : 6.0F);
        boolean meleeAttack = source.is(DamageTypes.MOB_ATTACK) || source.is(DamageTypes.MOB_ATTACK_NO_AGGRO)
            || source.is(DamageTypes.PLAYER_ATTACK);
        boolean fireDamage = source.is(DamageTypeTags.IS_FIRE);
        boolean depleted = event.getNewDamage() >= threshold || meleeAttack || fireDamage;
        event.setNewDamage(event.getNewDamage() * 0.55F);
        entity.setTicksFrozen(Math.max(entity.getTicksFrozen(), 40));
        if (depleted) {
            entity.level().playSound(null, entity.blockPosition(),
                SoundEvents.GLASS_BREAK,
                SoundSource.PLAYERS, 0.8F, 1.2F);
            entity.level().levelEvent(2001, entity.blockPosition().above(),
                Block.getId(
                    Blocks.ICE.defaultBlockState()));
            entity.removeEffect(MobEffectContent.ICE_BARRIER);
        } else {
            entity.level().playSound(null, entity.blockPosition(),
                SoundEvents.PLAYER_HURT_FREEZE,
                SoundSource.PLAYERS, 1.25F, 1.0F);
        }
    }

    private static void reduceWithSnowVeil(LivingDamageEvent.Pre event) {
        LivingEntity entity = event.getEntity();
        int amplifier = entity.getEffect(MobEffectContent.SNOW_VEIL).getAmplifier();
        if (event.getSource().is(DamageTypeTags.IS_FIRE)) {
            entity.level().playSound(null, entity.blockPosition(),
                SoundEvents.POWDER_SNOW_BREAK,
                SoundSource.PLAYERS, 2.0F, 1.0F);
            entity.removeEffect(MobEffectContent.SNOW_VEIL);
            return;
        }
        if (!(event.getSource().getEntity() instanceof LivingEntity)) {
            return;
        }

        float temperature = entity.level().getBiome(entity.blockPosition()).value().getBaseTemperature() * 100.0F;
        float reduction = temperature > 150.0F
            ? (amplifier + 1) * 0.05F + 0.05F
            : (amplifier + 1) * 0.05F + 0.25F;
        event.setNewDamage(event.getNewDamage() * (1.0F - reduction));
        entity.setTicksFrozen(Math.max(entity.getTicksFrozen(), 80));
    }

    private static void reduceWithAuroraVeil(LivingDamageEvent.Pre event) {
        LivingEntity entity = event.getEntity();
        int amplifier = entity.getEffect(MobEffectContent.AURORA_VEIL).getAmplifier();
        entity.setTicksFrozen(Math.max(entity.getTicksFrozen(), 40));

        boolean livingAttacker = event.getSource().getEntity() instanceof LivingEntity;
        float reduction = livingAttacker
            ? Math.min(1.0F, 0.35F + 0.05F * (amplifier + 1))
            : 0.75F;
        event.setNewDamage(event.getNewDamage() * (1.0F - reduction));

        if (event.getSource().is(DamageTypeTags.IS_FIRE)) {
            entity.level().playSound(null, entity.blockPosition(),
                SoundEvents.POWDER_SNOW_BREAK,
                SoundSource.PLAYERS, 2.0F, 1.0F);
            entity.removeEffect(MobEffectContent.AURORA_VEIL);
        }
    }

    @SubscribeEvent
    public static void onExperienceDrop(LivingExperienceDropEvent event) {
        Player player = event.getAttackingPlayer();
        if (player == null || !player.hasEffect(MobEffectContent.RUTIN_LIMONENE)
            || !(event.getEntity().level() instanceof ServerLevel level)) {
            return;
        }
        int amplifier = player.getEffect(MobEffectContent.RUTIN_LIMONENE).getAmplifier();
        int extraExperience = (int) Math.floor(event.getDroppedExperience()
            * (0.8 + 0.05 * (amplifier + 1)));
        if (extraExperience > 0) {
            level.addFreshEntity(new ExperienceOrb(level, event.getEntity().getX(), event.getEntity().getY(),
                event.getEntity().getZ(), extraExperience));
        }
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (!(event.getSource().getEntity() instanceof LivingEntity attacker)) {
            return;
        }
        if (attacker.hasEffect(MobEffectContent.DARK_WRATH)) {
            attacker.removeEffect(MobEffectContent.DARK_WRATH);
        }
        if (!attacker.hasEffect(MobEffectContent.ORIGINAL_EVOLUTION)) {
            return;
        }
        int amplifier = attacker.getEffect(MobEffectContent.ORIGINAL_EVOLUTION).getAmplifier();
        int addedDuration = (int) ((15.0D + 0.2D * (amplifier + 1)) * 20.0D);
        for (MobEffectInstance instance : attacker.getActiveEffects()) {
            if (instance.getEffect().value().getCategory() != MobEffectCategory.BENEFICIAL
                || isFruitEffect(instance)) {
                continue;
            }
            int newDuration = Math.min(MAX_EFFECT_DURATION, instance.getDuration() + addedDuration);
            attacker.addEffect(new MobEffectInstance(instance.getEffect(), newDuration,
                instance.getAmplifier(), instance.isAmbient(), instance.isVisible(), instance.showIcon()));
        }
    }

    private static boolean isFruitEffect(MobEffectInstance instance) {
        MobEffect effect = instance.getEffect().value();
        return effect == MobEffectContent.ROSA_HEDGE.get()
            || effect == MobEffectContent.RUTIN_LIMONENE.get()
            || effect == MobEffectContent.BURSTING_BERRY.get()
            || effect == MobEffectContent.CHERRY_BLOSSOMS_WEEPING.get()
            || effect == MobEffectContent.MOMENTARY_METEOR.get()
            || effect == MobEffectContent.SUMMER_HEATWAVE.get()
            || effect == MobEffectContent.ORIGINAL_EVOLUTION.get()
            || effect == MobEffectContent.MELON_GRAVITY.get()
            || effect == MobEffectContent.SEA_TOUCH.get()
            || effect == MobEffectContent.HACKED_THORNS.get()
            || effect == MobEffectContent.KIWING_WHEREABOUTS.get()
            || effect == MobEffectContent.LURKING_DANGER.get()
            || effect == MobEffectContent.GEM_EXCAVATION.get()
            || effect == MobEffectContent.POISON_HEAL_MEDICINE.get()
            || effect == MobEffectContent.HAPPY_AURA.get()
            || effect == MobEffectContent.DARK_WRATH.get()
            || effect == MobEffectContent.TRANSMUTATION_ELIXIR.get();
    }

    @SubscribeEvent
    public static void onEffectRemoved(MobEffectEvent.Remove event) {
        if (event.getEffect() == MobEffectContent.MENTHOL_AWAKENING.get()
            && !event.getEntity().level().isClientSide()) {
            event.getEntity().getPersistentData().putBoolean(MENTHOL_AWAKENING_PENDING_DOWNGRADE_TAG, true);
        }
        if (event.getEffect() == MobEffectContent.TRANSMUTATION_ELIXIR.get()) {
            event.getEntity().getPersistentData().remove(TRANSMUTATION_TARGET_TAG);
            event.getEntity().getPersistentData().remove(TRANSMUTATION_COUNT_TAG);
        }
        if (event.getEffect() == MobEffectContent.MOMENTARY_METEOR.get()) {
            event.getEntity().getPersistentData().remove(MOMENTARY_METEOR_PENDING_TARGET_TAG);
        }
        if (event.getEffect() != MobEffectContent.LURKING_DANGER.get()) {
            return;
        }
        LivingEntity entity = event.getEntity();
        var movementSpeed = entity.getAttribute(Attributes.MOVEMENT_SPEED);
        if (movementSpeed != null && movementSpeed.getModifier(LURKING_DANGER_MODIFIER_ID) != null) {
            entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 20, 4, false, true));
            movementSpeed.removeModifier(LURKING_DANGER_MODIFIER_ID);
        }
        entity.getPersistentData().putInt("PleroCottageLurkingTicks", 0);
    }

    @SubscribeEvent
    public static void onEffectAdded(MobEffectEvent.Added event) {
        MobEffectInstance instance = event.getEffectInstance();
        LivingEntity entity = event.getEntity();
        if (!entity.level().isClientSide()
            && !entity.getPersistentData().getBoolean(MENTHOL_AWAKENING_REENTRY_TAG)) {
            if (instance.getEffect() == MobEffectContent.MENTHOL_AWAKENING.get()) {
                entity.getPersistentData().putBoolean(MENTHOL_AWAKENING_REENTRY_TAG, true);
                try {
                    // 只在首次获得时升级：效果还在时续上不再加级，结束时只会降一级
                    if (event.getOldEffectInstance() == null) {
                        for (MobEffectInstance activeEffect : entity.getActiveEffects().stream().toList()) {
                            if (activeEffect.getEffect().value() != MobEffectContent.MENTHOL_AWAKENING.get()
                                && activeEffect.getEffect().value().getCategory() == MobEffectCategory.BENEFICIAL
                                && isMentholAffectedEffect(activeEffect.getEffect().value())) {
                                upgradeBeneficialEffect(entity, activeEffect);
                            }
                        }
                    }
                } finally {
                    entity.getPersistentData().remove(MENTHOL_AWAKENING_REENTRY_TAG);
                }
            } else if (instance.getEffect().value().getCategory() == MobEffectCategory.BENEFICIAL
                && shouldUpgradeNewBeneficialEffect(event)
                && isMentholAffectedEffect(instance.getEffect().value())) {
                String effectId = BuiltInRegistries.MOB_EFFECT.getKey(instance.getEffect().value()).toString();
                ListTag pending = entity.getPersistentData().getList(MENTHOL_AWAKENING_PENDING_UPGRADES_TAG, 8);
                if (!pending.contains(StringTag.valueOf(effectId))) {
                    pending.add(StringTag.valueOf(effectId));
                    entity.getPersistentData().put(MENTHOL_AWAKENING_PENDING_UPGRADES_TAG, pending);
                }
            }
        }
        if (!entity.level().isClientSide()
            && (instance.getEffect() == MobEffectContent.ICE_BARRIER
                || instance.getEffect() == MobEffectContent.SNOW_VEIL)) {
            var pairedEffect = instance.getEffect() == MobEffectContent.ICE_BARRIER
                ? MobEffectContent.SNOW_VEIL
                : MobEffectContent.ICE_BARRIER;
            MobEffectInstance pairedInstance = entity.getEffect(pairedEffect);
            if (pairedInstance != null) {
                MobEffectInstance selected = selectAuroraVeilSource(instance, pairedInstance);
                entity.removeEffect(MobEffectContent.ICE_BARRIER);
                entity.removeEffect(MobEffectContent.SNOW_VEIL);
                entity.addEffect(new MobEffectInstance(MobEffectContent.AURORA_VEIL,
                    selected.getDuration(), selected.getAmplifier()));
            }
        }
        if (instance.getEffect() != MobEffectContent.WALLNUT_FIRST_AID
            || event.getOldEffectInstance() == null) {
            return;
        }
        MobEffectInstance old = event.getOldEffectInstance();
        int amplifier = Math.max(old.getAmplifier(), instance.getAmplifier());
        float newGranted = (float) Math.floor((0.60F + (amplifier + 1) * 0.15F) * entity.getMaxHealth());
        float oldGranted = entity.getPersistentData().getFloat("PleroCottageWallnutAbsorption");
        float otherAbsorption = Math.max(0,
            entity.getAbsorptionAmount() - Math.min(oldGranted, entity.getAbsorptionAmount()));
        entity.setAbsorptionAmount(otherAbsorption + newGranted);
        entity.getPersistentData().putFloat("PleroCottageWallnutAbsorption", newGranted);
    }

    private static void upgradeBeneficialEffect(LivingEntity entity, MobEffectInstance instance) {
        if (instance.getAmplifier() >= 255) {
            return;
        }
        entity.getPersistentData().putBoolean(MENTHOL_AWAKENING_REENTRY_TAG, true);
        try {
            entity.addEffect(new MobEffectInstance(instance.getEffect(), instance.getDuration(),
                instance.getAmplifier() + 1, instance.isAmbient(), instance.isVisible(), instance.showIcon()));
        } finally {
            entity.getPersistentData().remove(MENTHOL_AWAKENING_REENTRY_TAG);
        }
    }

    private static boolean shouldUpgradeNewBeneficialEffect(MobEffectEvent.Added event) {
        MobEffectInstance old = event.getOldEffectInstance();
        return old == null || event.getEffectInstance().getAmplifier() > old.getAmplifier();
    }

    private static void downgradeBeneficialEffect(LivingEntity entity, MobEffectInstance instance) {
        entity.getPersistentData().putBoolean(MENTHOL_AWAKENING_REENTRY_TAG, true);
        try {
            entity.removeEffect(instance.getEffect());
            entity.addEffect(new MobEffectInstance(instance.getEffect(), instance.getDuration(),
                Math.max(0, instance.getAmplifier() - 1), instance.isAmbient(), instance.isVisible(), instance.showIcon()));
        } finally {
            entity.getPersistentData().remove(MENTHOL_AWAKENING_REENTRY_TAG);
        }
    }

    private static void processMentholAwakeningChanges(LivingEntity entity) {
        var data = entity.getPersistentData();
        boolean active = entity.hasEffect(MobEffectContent.MENTHOL_AWAKENING);
        if (data.getBoolean(MENTHOL_AWAKENING_ACTIVE_LAST_TICK_TAG) && !active) {
            data.putBoolean(MENTHOL_AWAKENING_PENDING_DOWNGRADE_TAG, true);
        }
        // 每个生物每刻都会走到这里，只在状态变化时才写数据
        if (data.getBoolean(MENTHOL_AWAKENING_ACTIVE_LAST_TICK_TAG) != active) {
            if (active) {
                data.putBoolean(MENTHOL_AWAKENING_ACTIVE_LAST_TICK_TAG, true);
            } else {
                data.remove(MENTHOL_AWAKENING_ACTIVE_LAST_TICK_TAG);
            }
        }
        if (data.getBoolean(MENTHOL_AWAKENING_PENDING_DOWNGRADE_TAG)) {
            data.remove(MENTHOL_AWAKENING_PENDING_DOWNGRADE_TAG);
            if (!entity.hasEffect(MobEffectContent.MENTHOL_AWAKENING)) {
                for (MobEffectInstance instance : entity.getActiveEffects().stream().toList()) {
                    if (instance.getEffect().value().getCategory() == MobEffectCategory.BENEFICIAL
                        && instance.getAmplifier() > 0
                        && isMentholAffectedEffect(instance.getEffect().value())) {
                        downgradeBeneficialEffect(entity, instance);
                    }
                }
            }
        }
        if (!active) {
            data.remove(MENTHOL_AWAKENING_PENDING_UPGRADES_TAG);
            return;
        }
        ListTag pending = data.getList(MENTHOL_AWAKENING_PENDING_UPGRADES_TAG, 8);
        data.remove(MENTHOL_AWAKENING_PENDING_UPGRADES_TAG);
        for (int i = 0; i < pending.size(); i++) {
            ResourceLocation effectId = ResourceLocation.tryParse(pending.getString(i));
            var effectHolder = effectId == null ? null
                : BuiltInRegistries.MOB_EFFECT.getHolder(effectId).orElse(null);
            if (effectHolder == null) {
                continue;
            }
            MobEffectInstance instance = entity.getEffect(effectHolder);
            MobEffect effect = effectHolder.value();
            if (instance != null && effect.getCategory() == MobEffectCategory.BENEFICIAL
                && effect != MobEffectContent.MENTHOL_AWAKENING.get() && isMentholAffectedEffect(effect)) {
                upgradeBeneficialEffect(entity, instance);
            }
        }
    }

    private static boolean isMentholAffectedEffect(MobEffect effect) {
        ResourceLocation id = BuiltInRegistries.MOB_EFFECT.getKey(effect);
        if (id == null) {
            return false;
        }
        List<? extends String> whitelist = Config.mentholAwakeningWhitelist();
        String idString = id.toString();
        if (!whitelist.isEmpty()) {
            return whitelist.contains(idString);
        }
        return !Config.mentholAwakeningBlacklist().contains(idString);
    }

    @SubscribeEvent
    public static void onEffectApplicable(MobEffectEvent.Applicable event) {
        if (event.getEntity().hasEffect(MobEffectContent.AURORA_VEIL)
            && (event.getEffectInstance().getEffect() == MobEffectContent.ICE_BARRIER.get()
                || event.getEffectInstance().getEffect() == MobEffectContent.SNOW_VEIL.get())) {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        }
    }

    private static MobEffectInstance selectAuroraVeilSource(
        MobEffectInstance first,
        MobEffectInstance second
    ) {
        if (first.getAmplifier() != second.getAmplifier()) {
            return first.getAmplifier() > second.getAmplifier() ? first : second;
        }
        return first.getDuration() > second.getDuration() ? first : second;
    }

}
