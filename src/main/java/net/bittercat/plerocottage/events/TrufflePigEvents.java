package net.bittercat.plerocottage.events;

import net.neoforged.fml.common.EventBusSubscriber;
import net.bittercat.plerocottage.PleroCottage;
import net.bittercat.plerocottage.entities.ai.TruffleDigGoal;
import net.minecraft.world.entity.animal.Pig;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;

@EventBusSubscriber(modid = PleroCottage.MODID)
public final class TrufflePigEvents {

    private TrufflePigEvents() {
    }

    @SubscribeEvent
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (!(event.getEntity() instanceof Pig pig) || event.getLevel().isClientSide()) {
            return;
        }
        boolean alreadyAdded = pig.goalSelector.getAvailableGoals().stream()
            .anyMatch(goal -> goal.getGoal() instanceof TruffleDigGoal);
        if (!alreadyAdded) {
            pig.goalSelector.addGoal(4, new TruffleDigGoal(pig));
        }
    }
}
