package com.viteview.server;

import com.viteview.ViteView;
import com.viteview.net.ViteViewNetwork;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.server.ServerLifecycleHooks;

import java.util.ArrayDeque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Периодически собирает LOD-данные вокруг игроков и отправляет им.
 * Базовая версия: кольцо радиусом R чанков, по N чанков за тик на игрока.
 */
public final class LodDispatcher {

    public static final int RADIUS = 32;          // радиус LOD вокруг игрока, чанки
    public static final int PER_TICK = 6;          // сколько чанков за тик отдаём (на игрока)
    private static final int RESEND_EVERY = 200;   // тиков между повторными отправками

    /** Отправленные чанки: playerUUID -> (pos -> tick). Чисто для дедупликации. */
    private static final Map<java.util.UUID, Map<Long, Long>> SENT = new ConcurrentHashMap<>();

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        var server = ServerLifecycleHooks.getCurrentServer();
        if (server == null || server.getTickCount() % 10 != 0) return;

        ServerLevel level = server.overworld();
        if (level == null) return;
        long now = server.getTickCount();

        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            Map<Long, Long> sent = SENT.computeIfAbsent(player.getUUID(), k -> new ConcurrentHashMap<>());
            ChunkPos center = player.chunkPosition();

            int sentThisTick = 0;
            for (int r = 1; r <= RADIUS && sentThisTick < PER_TICK; r++) {
                for (int dz = -r; dz <= r && sentThisTick < PER_TICK; dz++) {
                    for (int dx = -r; dx <= r && sentThisTick < PER_TICK; dx++) {
                        if (Math.max(Math.abs(dx), Math.abs(dz)) != r) continue; // только периметр кольца
                        int cx = center.x + dx, cz = center.z + dz;
                        long key = ChunkPos.asLong(cx, cz);
                        Long last = sent.get(key);
                        if (last != null && now - last < RESEND_EVERY) continue;

                        int[] data = LodGenerator.generate(level, new ChunkPos(cx, cz));
                        if (data == null) continue;
                        ViteViewNetwork.sendLodChunk(player, cx, cz, data);
                        sent.put(key, now);
                        sentThisTick++;
                    }
                }
            }
        }
    }
}
