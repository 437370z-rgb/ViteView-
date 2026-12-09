package com.viteview.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Меню /vv.
 */
public class VvScreen extends Screen {

    public VvScreen() {
        super(Component.translatable("viteview.gui.title"));
    }

    @Override
    protected void init() {
        int cx = width / 2;
        int y = height / 2 - 70;

        // Вкл/Выкл
        addRenderableWidget(Button.builder(
                        Component.translatable("viteview.gui.enabled").append(": ")
                                .append(Component.literal(ClientLodCache.enabled ? "да" : "нет")),
                        b -> {
                            ClientLodCache.enabled = !ClientLodCache.enabled;
                            b.setMessage(Component.translatable("viteview.gui.enabled").append(": ")
                                    .append(Component.literal(ClientLodCache.enabled ? "да" : "нет")));
                        })
                .bounds(cx - 100, y, 200, 20).build());

        // Дальность: кнопки -16/+16
        y += 26;
        addRenderableWidget(Button.builder(
                Component.literal("-16"),
                b -> { ClientLodCache.distanceChunks = Math.max(vanillaMin(), ClientLodCache.distanceChunks - 16); })
                .bounds(cx - 100, y, 40, 20).build());
        addRenderableWidget(Button.builder(
                Component.translatable("viteview.gui.distance").append(": " + ClientLodCache.distanceChunks + " ").append(Component.translatable("viteview.gui.chunks")),
                b -> {})
                .bounds(cx - 56, y, 152, 20).build());
        addRenderableWidget(Button.builder(
                Component.literal("+16"),
                b -> { ClientLodCache.distanceChunks = Math.min(1024, ClientLodCache.distanceChunks + 16); })
                .bounds(cx + 100, y, 40, 20).build());

        // Качество
        y += 26;
        addRenderableWidget(Button.builder(
                Component.translatable("viteview.gui.quality").append(": " + qualityName()),
                b -> {
                    ClientLodCache.quality = (ClientLodCache.quality + 1) % 4;
                    b.setMessage(Component.translatable("viteview.gui.quality").append(": " + qualityName()));
                })
                .bounds(cx - 100, y, 200, 20).build());

        // Режим LOD/SLOD
        y += 26;
        addRenderableWidget(Button.builder(
                Component.translatable("viteview.gui.mode").append(": ")
                        .append(Component.translatable(ClientLodCache.slod ? "viteview.gui.mode.slod" : "viteview.gui.mode.lod")),
                b -> {
                    ClientLodCache.slod = !ClientLodCache.slod;
                    b.setMessage(Component.translatable("viteview.gui.mode").append(": ")
                            .append(Component.translatable(ClientLodCache.slod ? "viteview.gui.mode.slod" : "viteview.gui.mode.lod")));
                })
                .bounds(cx - 100, y, 200, 20).build());

        // Закрыть
        y += 32;
        addRenderableWidget(Button.builder(Component.literal("Готово"), b -> onClose())
                .bounds(cx - 100, y, 200, 20).build());
    }

    private int vanillaMin() {
        int v = Minecraft.getInstance().options.renderDistance().get();
        return v + 4;
    }

    private String qualityName() {
        return switch (ClientLodCache.quality) {
            case 0 -> "мин";
            case 1 -> "сред";
            case 2 -> "высок";
            default -> "макс";
        };
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        renderBackground(g);
        g.drawCenteredString(font, title, width / 2, height / 2 - 100, 0xFFFFFF);
        super.render(g, mx, my, pt);
        int v = Minecraft.getInstance().options.renderDistance().get();
        g.drawCenteredString(font, "Ванильная прорисовка: " + v + " чанков, минимум LOD: " + (v + 4),
                width / 2, height / 2 + 50, 0xAAAAAA);
        g.drawCenteredString(font, "Кэш: " + ClientLodCache.CHUNKS.size() + " чанков",
                width / 2, height / 2 + 62, 0xAAAAAA);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
