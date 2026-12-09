package com.viteview.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.viteview.ViteView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.level.ChunkPos;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.joml.Matrix4f;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.culling.Frustum;
import org.joml.Vector3f;

/**
 * Базовый LOD-рендер: рисует плоские "крыши" чанков за пределами ванильной
 * прорисовки. Цвет берётся из карты цветов блока (MapColor), все чанки чанков
 * сглаживаются по высоте. SLOD: та же поверхность (в базовой версии геометрия
 * одинаковая, разница будет позже — только видимые грани).
 */
public final class LodRenderer {

    @SubscribeEvent
    public static void onRenderStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_SOLID_BLOCKS) return;
        if (!ClientLodCache.enabled) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;

        int vanilla = mc.options.renderDistance().get();
        ClientLodCache.vanillaDistance = vanilla;
        int maxDist = Math.min(ClientLodCache.distanceChunks, 512);
        int minR = vanilla + 1;

        ChunkPos center = mc.player.chunkPosition();
        Frustum frustum = event.getFrustum();
        PoseStack pose = event.getPoseStack();
        Vector3f cam = event.getCamera().getPosition().toVector3f();

        Tesselator tess = Tesselator.getInstance();
        BufferBuilder buf = tess.getBuilder();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.depthMask(false);
        buf.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);

        pose.pushPose();
        pose.translate(-cam.x, -cam.y, -cam.z);
        Matrix4f m = pose.last().pose();

        int drawn = 0;
        int maxR = Math.min(maxDist - center.x, maxDist + center.x); // not used
        for (int r = minR; r <= maxDist; r++) {
            for (int dz = -r; dz <= r; dz++) {
                for (int dx = -r; dx <= r; dx++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != r) continue;
                    int cx = center.x + dx, cz = center.z + dz;
                    int[] data = ClientLodCache.get(cx, cz);
                    if (data == null) continue;

                    // цвет: средний по чанку
                    long sumH = 0, sumR = 0, sumG = 0, sumB = 0;
                    int n = 0;
                    for (int i = 0; i < 256; i++) {
                        int h = data[i * 2];
                        int c = data[i * 2 + 1];
                        if (h <= 0) continue;
                        sumH += h;
                        sumR += (c >> 16) & 0xFF;
                        sumG += (c >> 8) & 0xFF;
                        sumB += c & 0xFF;
                        n++;
                    }
                    if (n == 0) continue;
                    float avgH = sumH / (float) n;
                    float rC = (sumR / (float) n) / 255f;
                    float gC = (sumG / (float) n) / 255f;
                    float bC = (sumB / (float) n) / 255f;

                    float x0 = cx * 16f, z0 = cz * 16f;
                    float x1 = x0 + 16f, z1 = z0 + 16f;
                    float y = avgH + 0.15f;

                    buf.vertex(m, x0, y, z0).color(rC, gC, bC, 1f).endVertex();
                    buf.vertex(m, x0, y, z1).color(rC, gC, bC, 1f).endVertex();
                    buf.vertex(m, x1, y, z1).color(rC, gC, bC, 1f).endVertex();
                    buf.vertex(m, x1, y, z0).color(rC, gC, bC, 1f).endVertex();
                    drawn++;
                }
            }
        }
        pose.popPose();
        BufferUploader.drawWithShader(buf.end());

        RenderSystem.depthMask(true);
        RenderSystem.disableBlend();
        RenderSystem.enableCull();

        if (drawn > 0 && mc.player.tickCount % 400 == 0) {
            ViteView.LOGGER.info("ViteView: нарисовано {} LOD-чанков (радиус {})", drawn, maxDist);
        }
    }
}
