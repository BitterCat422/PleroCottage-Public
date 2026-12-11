package net.bittercat.plerocottage.items;

import net.bittercat.plerocottage.PleroCottage;
import net.bittercat.plerocottage.client.renderer.model.StageFiveHatModels;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public final class WearableHatItem extends ArmorItem {
    public static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS =
        DeferredRegister.create(Registries.ARMOR_MATERIAL, PleroCottage.MODID);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> HAT_MATERIAL = material("hat", 4.0F);
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> LIGHT_HAT_MATERIAL = material("light_hat", 0.0F);

    private static DeferredHolder<ArmorMaterial, ArmorMaterial> material(String name, float toughness) {
        return ARMOR_MATERIALS.register(name, () -> new ArmorMaterial(
            Map.of(Type.HELMET, 2),
            1,
            SoundEvents.ARMOR_EQUIP_LEATHER,
            () -> Ingredient.EMPTY,
            List.of(new ArmorMaterial.Layer(
                ResourceLocation.fromNamespaceAndPath(PleroCottage.MODID, "hat"))),
            toughness,
            0.0F));
    }

    private final String texture;

    public WearableHatItem(String name, int toughness, Properties properties) {
        super(toughness > 0 ? HAT_MATERIAL : LIGHT_HAT_MATERIAL, Type.HELMET, properties);
        this.texture = name.substring(name.indexOf(':') + 1, name.length() - "_helmet".length());
    }

    @Override
    public ResourceLocation getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot,
                                            ArmorMaterial.Layer layer, boolean innerModel) {
        return ResourceLocation.fromNamespaceAndPath(PleroCottage.MODID, "textures/entities/" + this.texture + ".png");
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private HumanoidModel<?> model;

            @Override
            @OnlyIn(Dist.CLIENT)
            public HumanoidModel<?> getHumanoidArmorModel(LivingEntity living,
                    ItemStack stack, EquipmentSlot slot, HumanoidModel<?> defaultModel) {
                if (model == null) {
                    ModelLayerLocation layer = switch (texture) {
                        case "chef_hat" -> StageFiveHatModels.CHEF_HAT;
                        case "christmas_hat" -> StageFiveHatModels.CHRISTMAS_HAT;
                        case "miner_hat" -> StageFiveHatModels.MINER_HAT;
                        case "pastry_chef_hat" -> StageFiveHatModels.PASTRY_CHEF_HAT;
                        default -> throw new IllegalStateException("Unknown stage-five hat: " + texture);
                    };
                    ModelPart hatHead = Minecraft.getInstance().getEntityModels().bakeLayer(layer).getChild("head");
                    model = new HumanoidModel<>(new ModelPart(Collections.emptyList(), Map.of(
                        "head", hatHead,
                        "hat", new ModelPart(Collections.emptyList(), Collections.emptyMap()),
                        "body", new ModelPart(Collections.emptyList(), Collections.emptyMap()),
                        "right_arm", new ModelPart(Collections.emptyList(), Collections.emptyMap()),
                        "left_arm", new ModelPart(Collections.emptyList(), Collections.emptyMap()),
                        "right_leg", new ModelPart(Collections.emptyList(), Collections.emptyMap()),
                        "left_leg", new ModelPart(Collections.emptyList(), Collections.emptyMap()))));
                }
                model.crouching = living.isShiftKeyDown();
                model.riding = defaultModel.riding;
                model.young = living.isBaby();
                return model;
            }
        });
    }
}
