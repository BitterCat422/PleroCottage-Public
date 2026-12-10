package net.bittercat.plerocottage.machine.recipes;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public interface HasListOutgrowthRecipe {
    record Outgrowth(ItemStack item, float chance) {
        static final Codec<Outgrowth> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ItemStack.CODEC.fieldOf("item").forGetter(Outgrowth::item),
            Codec.FLOAT.fieldOf("chance").forGetter(Outgrowth::chance)
        ).apply(instance, Outgrowth::new));
    }

    Codec<Map<ItemStack, Float>> OUTGROWTHS_CODEC = Outgrowth.CODEC.listOf().xmap(
        list -> {
            Map<ItemStack, Float> map = new HashMap<>();
            list.forEach(entry -> map.put(entry.item(), entry.chance()));
            return map;
        },
        map -> map.entrySet().stream()
            .map(entry -> new Outgrowth(entry.getKey(), entry.getValue()))
            .toList());

    StreamCodec<RegistryFriendlyByteBuf, Map<ItemStack, Float>> OUTGROWTHS_STREAM_CODEC =
        StreamCodec.composite(
            ItemStack.STREAM_CODEC.apply(ByteBufCodecs.list()), map -> map.keySet().stream().toList(),
            ByteBufCodecs.FLOAT.apply(ByteBufCodecs.list()), map -> map.values().stream().toList(),
            (items, chances) -> {
                Map<ItemStack, Float> outgrowths = new HashMap<>();
                for (int i = 0; i < items.size(); i++) {
                    outgrowths.put(items.get(i), chances.get(i));
                }
                return outgrowths;
            });

    Map<ItemStack, Float> getOutgrowths();

    default boolean hasOutgrowth() {
        return !this.getOutgrowths().keySet().stream().allMatch(ItemStack::isEmpty);
    }

    default List<ItemStack> rollForOutgrowths(Level level) {
        List<ItemStack> outgrowths = new ArrayList<>();
        this.getOutgrowths().forEach((itemStack, chance) -> {
            if (level.random.nextFloat() < chance) {
                outgrowths.add(itemStack.copy());
            }
        });
        return outgrowths;
    }
}
