package net.bittercat.plerocottage.events;

import net.neoforged.fml.common.EventBusSubscriber;
import net.bittercat.plerocottage.PleroCottage;
import net.bittercat.plerocottage.effects.FlattenState;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.EntityEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;

@EventBusSubscriber(modid = PleroCottage.MODID)
public final class FlattenEvents {
    private FlattenEvents() {
    }

    @SubscribeEvent
    public static void onEntitySize(EntityEvent.Size event) {
        // 尺寸事件也在实体构造期间触发，此时同步数据尚未初始化。
        if (event.getEntity() instanceof LivingEntity entity && entity.isAddedToLevel()
            && ((FlattenState) entity).pleroCottage$isFlattened()) {
            EntityDimensions size = event.getNewSize();
            event.setNewSize(size.scale(1.3F, 0.5F));
        }
    }
}
