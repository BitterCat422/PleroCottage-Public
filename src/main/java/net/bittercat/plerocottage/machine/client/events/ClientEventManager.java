package net.bittercat.plerocottage.machine.client.events;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.IEventBus;

@OnlyIn(Dist.CLIENT)
public class ClientEventManager {
    public static void init(IEventBus modEventBus, IEventBus forgeEventBus) {
        ClientEventManager.modBusListener(modEventBus);
        ClientEventManager.forgeBusListener(forgeEventBus);
    }

    public static void modBusListener(IEventBus modEventBus) {
        modEventBus.addListener(ClientEventHandler::handlerRegisterRecipeBookCategoriesEvent);
        modEventBus.addListener(ClientEventHandler::handlerRegisterMenuScreens);
        modEventBus.addListener(ClientEventHandler::handlerFMLClientSetupEvent);
        modEventBus.addListener(ClientEventHandler::handlerEntityRenderersEvent$RegisterRenderers);
        modEventBus.addListener(ClientEventHandler::handlerBuildCreativeModeTabContentsEvent);
        modEventBus.addListener(ClientEventHandler::handlerRegisterParticleProvidersEvent);
        modEventBus.addListener(ClientEventHandler::handlerAddPackFindersEvent);
    }

    public static void forgeBusListener(IEventBus forgeEventBus) {
        forgeEventBus.addListener(ClientEventHandler::handlerRecipesUpdatedEvent);
        forgeEventBus.addListener(ShakerClientEvents::onMouseScrolled);
        forgeEventBus.addListener(ShakerClientEvents::onRenderPost);
    }
}
