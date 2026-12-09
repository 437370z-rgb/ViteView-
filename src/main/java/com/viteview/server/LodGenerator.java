package com.viteview.server;

import com.viteview.ViteView;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;

/**
 * Строит LOD-колонки: для каждого чанка (32x32 блока в LOD-представлении)
 * берём heightmap поверхности и усреднённый цвет верхнего блока.
 *
 * Базовая версия: LOD-колонка = один чанк (16x16 блоков), уровень детализации 1.
 * Позже: мульти-тайлы и LOD-уровни 2x/4x/8x.
 */
public final class LodGenerator {

    /** Размер LOD-ячейки в блоках (базовая версия — один чанк). */
    public static final int CELL = 16;

    private LodGenerator() {}

    /**
     * Возвращает массив колонн для чанка: [x*16+z] -> {height, colorRGB}.
     * height: Y первого непрозрачного блока сверху (от WORLD_MIN до WORLD_MAX).
     * color: усреднённый цвет MapColor верхнего слоя.
     */
    public static int[] generate(ServerLevel level, ChunkPos pos) {
        LevelChunk chunk = level.getChunkSource().getChunkNow(pos.x, pos.z);
        if (chunk == null) return null;

        int[] out = new int[CELL * CELL * 2]; // height, color
        int idx = 0;
        for (int z = 0; z < CELL; z++) {
            for (int x = 0; x < CELL; x++) {
                int wx = pos.getMinBlockX() + x;
                int wz = pos.getMinBlockZ() + z;
                int y = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE, wx, wz);
                BlockPos bp = new BlockPos(wx, Math.max(y - 1, level.getMinBuildHeight()), wz);
                BlockState state = chunk.getBlockState(bp);
                int color = 0x808080;
                try {
                    MapColor mc = state.getMapColor(level, bp);
                    color = mc.col;
                } catch (Throwable t) {
                    // fallback: серый
                }
                out[idx++] = y;
                out[idx++] = color;
            }
        }
        return out;
    }
}
