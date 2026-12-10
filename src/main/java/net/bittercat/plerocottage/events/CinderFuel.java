package net.bittercat.plerocottage.events;

import net.neoforged.fml.common.EventBusSubscriber;
import net.bittercat.plerocottage.PleroCottage;
import net.bittercat.plerocottage.content.core.CoreContent;
import net.neoforged.neoforge.event.furnace.FurnaceFuelBurnTimeEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;

@EventBusSubscriber(modid = PleroCottage.MODID)
public final class CinderFuel {

    private CinderFuel() {
    }

    @SubscribeEvent
    public static void onFuel(FurnaceFuelBurnTimeEvent event) {
        if (event.getItemStack().is(CoreContent.CINDER.get())) {
            event.setBurnTime(30);
        }
    }
}
