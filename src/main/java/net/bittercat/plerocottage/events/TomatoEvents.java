package net.bittercat.plerocottage.events;

import net.neoforged.fml.common.EventBusSubscriber;
import net.bittercat.plerocottage.PleroCottage;
import net.bittercat.plerocottage.capability.TomatoKnowledge;
import net.bittercat.plerocottage.capability.TomatoKnowledgeProvider;
import net.bittercat.plerocottage.content.food.FoodContent;
import net.bittercat.plerocottage.content.plants.DoubleCrops;
import net.bittercat.plerocottage.network.NetworkHandler;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;

import java.util.List;

@EventBusSubscriber(modid = PleroCottage.MODID)
public final class TomatoEvents {
    private TomatoEvents() {
    }

    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            sync(player);
        }
    }

    @SubscribeEvent
    public static void respawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            sync(player);
        }
    }

    @SubscribeEvent
    public static void changedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            sync(player);
        }
    }

    @SubscribeEvent
    public static void finished(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !isTomato(event.getItem())) {
            return;
        }
        TomatoKnowledge knowledge = player.getData(TomatoKnowledgeProvider.TOMATO_KNOWLEDGE);
        if (!knowledge.hasEatenTomato()) {
            knowledge.setHasEatenTomato(true);
            player.level().playSound(null, player.blockPosition(),
                SoundEvents.PLAYER_LEVELUP,
                SoundSource.PLAYERS, 1.0F, 1.0F);
            NetworkHandler.syncTomatoKnowledge(player, true);
        }
    }

    @EventBusSubscriber(modid = PleroCottage.MODID, value = Dist.CLIENT)
    public static final class Client {
        private Client() {
        }

        @SubscribeEvent
        public static void tooltip(ItemTooltipEvent event) {
            if (!isTomato(event.getItemStack()) || event.getEntity() == null) {
                return;
            }
            boolean known = event.getEntity().getData(TomatoKnowledgeProvider.TOMATO_KNOWLEDGE)
                .hasEatenTomato();
            List<Component> tooltip = event.getToolTip();
            if (known) {
                tooltip.add(Component.translatable("tips.plerocottage.tomato_tips_after"));
            } else {
                tooltip.add(Component.translatable("effect.minecraft.poison")
                    .append(" ? (??:??)")
                    .withStyle(ChatFormatting.RED));
            }
        }
    }

    private static boolean isTomato(ItemStack stack) {
        return stack.is(DoubleCrops.TOMATO.get())
            || stack.is(FoodContent.item("tomato_slice").get());
    }

    private static void sync(ServerPlayer player) {
        TomatoKnowledge knowledge = player.getData(TomatoKnowledgeProvider.TOMATO_KNOWLEDGE);
        NetworkHandler.syncTomatoKnowledge(player, knowledge.hasEatenTomato());
    }
}
