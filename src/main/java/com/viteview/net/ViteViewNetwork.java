package com.viteview.net;

import com.viteview.ViteView;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

/**
 * Сетевой канал ViteView: отдаём клиенту LOD-колонны чанков.
 */
public final class ViteViewNetwork {
    private static final String VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(ViteView.MODID, "main"),
            () -> VERSION, VERSION::equals, VERSION::equals);

    private static int id = 0;

    public static void init() {
        CHANNEL.registerMessage(id++, S2CLodChunk.class,
                S2CLodChunk::encode, S2CLodChunk::decode, S2CLodChunk::handle);
        ViteView.LOGGER.info("ViteView: сетевой канал зарегистрирован");
    }

    public static void sendLodChunk(ServerPlayer player, int cx, int cz, int[] data) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new S2CLodChunk(cx, cz, data));
    }
}
