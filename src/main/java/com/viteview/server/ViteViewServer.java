package com.viteview.server;

import com.viteview.ViteView;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLDedicatedServerSetupEvent;

/**
 * Серверная инициализация ViteView.
 * Здесь будут: LOD-генератор (Anvil/память), кэш-регионы, сетевые пакеты, лимиты темпа.
 */
@Mod.EventBusSubscriber(modid = ViteView.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.DEDICATED_SERVER)
public final class ViteViewServer {

    @SubscribeEvent
    public static void onServerSetup(FMLDedicatedServerSetupEvent event) {
        ViteView.LOGGER.info("ViteView: сервер инициализирован");
        // TODO: инициализация кэша LOD, регистрация канала
    }
}
