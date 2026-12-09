package com.viteview.client;

import com.viteview.ViteView;
import com.viteview.net.S2CLodChunk;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Клиентский кэш LOD-чанков и общих настроек ViteView.
 */
public final class ClientLodCache {

    /** Настройки (меняются через /vv, позже — конфиг). */
    public static volatile boolean enabled = true;
    public static volatile int distanceChunks = 64;
    public static volatile int vanillaDistance = 0; // обновляется каждый кадр из options
    public static volatile int quality = 2;         // 0..3: мин/сред/выс/макс
    public static volatile boolean slod = false;    // false=LOD, true=SLOD (базовая: одинаковы)

    /** cx,cz (упаковано ChunkPos.asLong) -> данные. */
    public static final Map<Long, int[]> CHUNKS = new ConcurrentHashMap<>();

    private ClientLodCache() {}

    public static void accept(S2CLodChunk msg) {
        CHUNKS.put(net.minecraft.world.level.ChunkPos.asLong(msg.cx, msg.cz), msg.data);
    }

    public static int[] get(int cx, int cz) {
        return CHUNKS.get(net.minecraft.world.level.ChunkPos.asLong(cx, cz));
    }

    public static void clear() {
        CHUNKS.clear();
    }
}
