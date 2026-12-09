package com.viteview;

import com.mojang.logging.LogUtils;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;

/**
 * ViteView — лёгкий LOD/SLOD мод для дальней прорисовки мира.
 *
 * Точка входа. Здесь только регистрация шины событий и общий логгер;
 * серверные и клиентские подсистемы подключаются из ViteViewClient / ViteViewServer
 * (через @Mod.EventBusSubscriber / отдельные классы).
 */
@Mod(ViteView.MODID)
public class ViteView {
    public static final String MODID = "viteview";
    public static final Logger LOGGER = LogUtils.getLogger();

    public ViteView() {
        LOGGER.info("ViteView {} загружается", MODID);
    }
}
