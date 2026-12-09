package com.viteview.client;

import com.viteview.ViteView;
import com.viteview.net.ViteViewNetwork;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/**
 * Клиентская инициализация ViteView: /vv, рендер, камера.
 */
@Mod.EventBusSubscriber(modid = ViteView.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ViteViewClient {

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        ViteView.LOGGER.info("ViteView: клиент инициализирован");
        MinecraftForge.EVENT_BUS.addListener(LodRenderer::onRenderStage);
        MinecraftForge.EVENT_BUS.addListener(VvCommand::onRegisterCommands);
    }
}
