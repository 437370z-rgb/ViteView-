package com.viteview.client;

import com.viteview.ViteView;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/**
 * Клиентская инициализация ViteView.
 * Здесь будут: /vv, дебаг-камера, LOD-рендер, клиент-конфиг.
 */
@Mod.EventBusSubscriber(modid = ViteView.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ViteViewClient {

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        ViteView.LOGGER.info("ViteView: клиент инициализирован");
        // TODO: конфиг клиента, регистрация рендер-пайплайна, /vv, дебаг-камера
    }
}
