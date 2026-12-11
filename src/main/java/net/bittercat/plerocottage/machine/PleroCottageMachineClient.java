package net.bittercat.plerocottage.machine;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.IEventBus;
import net.bittercat.plerocottage.machine.client.events.ClientEventManager;

@OnlyIn(Dist.CLIENT)
public class PleroCottageMachineClient {
    public static void init(IEventBus modEventBus, IEventBus forgeEventBus) {
        ClientEventManager.init(modEventBus, forgeEventBus);
    }
}
