package net.bittercat.plerocottage;

import com.mojang.logging.LogUtils;

import net.bittercat.plerocottage.config.Config;
import net.bittercat.plerocottage.machine.PleroCottageMachine;
import net.bittercat.plerocottage.init.ModContent;
import net.bittercat.plerocottage.init.ModRegistries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.bittercat.plerocottage.network.NetworkHandler;
import org.slf4j.Logger;

@Mod(PleroCottage.MODID)
public final class PleroCottage {

    public static final String MODID = "plerocottage";
    public static final Logger LOGGER = LogUtils.getLogger();

    public PleroCottage(IEventBus modEventBus) {
        ModContent.bootstrap();
        // 触发网络消息注册，确保客户端与服务端使用同一协议。
        NetworkHandler.init();
        ModRegistries.register(modEventBus);
        modEventBus.addListener(NetworkHandler::register);

        ModLoadingContext.get().getActiveContainer()
            .registerConfig(ModConfig.Type.COMMON, Config.COMMON_CONFIG);

        PleroCottageMachine.initialize(modEventBus);
    }
}
