package com.viteview;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

/**
 * ViteView — лёгкий LOD-мод для дальней прорисовки мира (Forge 1.20.1).
 */
@Mod(ViteView.MODID)
public class ViteView {
    public static final String MODID = "viteview";
    public static final Logger LOGGER = LogUtils.getLogger();

    public ViteView() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        modBus.addListener(this::commonSetup);
        MinecraftForge.EVENT_BUS.register(com.viteview.server.LodDispatcher.class);
        LOGGER.info("ViteView {} запущен", MODID);
    }

    private void commonSetup(final net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent event) {
        event.enqueueWork(com.viteview.net.ViteViewNetwork::init);
    }
}
