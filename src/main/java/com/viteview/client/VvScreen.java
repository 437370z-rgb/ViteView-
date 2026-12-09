package com.viteview.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * Меню /vv — нормальная вёрстка: панель, логотип, слайдер дальности,
 * сегментированные переключатели качества и режима.
 */
public class VvScreen extends Screen {

    private static final int PANEL_W = 360;
    private static final int PANEL_H = 306;
    private static final ResourceLocation LOGO =
            new ResourceLocation("viteview", "textures/gui/logo.png");

    private static final String[] QUALITY_LABELS = {"Мин", "Сред", "Высок", "Макс"};
    private static final String[] MODE_LABELS = {"LOD", "SLOD"};

    private int px, py;
    private Button enabledButton;
    private DistanceSlider distanceSlider;
    private final Button[] qualityButtons = new Button[4];
    private final Button[] modeButtons = new Button[2];

    public VvScreen() {
        super(Component.literal("ViteView"));
    }

    @Override
    protected void init() {
        px = (width - PANEL_W) / 2;
        py = (height - PANEL_H) / 2;

        int left = px + 24;
        int wInner = PANEL_W - 48;

        // 1) Вкл/Выкл
        enabledButton = addRenderableWidget(Button.builder(enabledText(), b -> {
            ClientLodCache.enabled = !ClientLodCache.enabled;
            b.setMessage(enabledText());
        }).bounds(left, py + 100, wInner, 20).build());

        // 2) Дальность — слайдер
        distanceSlider = addRenderableWidget(new DistanceSlider(left, py + 134, wInner, 20));

        // 3) Качество — 4 кнопки
        int qy = py + 178;
        int gap = 4;
        int bw = (wInner - gap * 3) / 4;
        for (int i = 0; i < 4; i++) {
            final int qi = i;
            qualityButtons[i] = addRenderableWidget(Button.builder(
                    Component.literal(QUALITY_LABELS[i]), b -> {
                        ClientLodCache.quality = qi;
                        refreshSelection();
                    }).bounds(left + i * (bw + gap), qy, bw, 20).build());
        }

        // 4) Режим — 2 кнопки
        int my = py + 222;
        int mw = (wInner - gap) / 2;
        for (int i = 0; i < 2; i++) {
            final int mi = i;
            modeButtons[i] = addRenderableWidget(Button.builder(
                    Component.literal(MODE_LABELS[i]), b -> {
                        ClientLodCache.slod = (mi == 1);
                        refreshSelection();
                    }).bounds(left + i * (mw + gap), my, mw, 20).build());
        }

        // 5) Готово
        addRenderableWidget(Button.builder(Component.literal("Готово"), b -> onClose())
                .bounds(left, py + PANEL_H - 32, wInner, 20).build());

        refreshSelection();
    }

    private Component enabledText() {
        return Component.literal("Включено: " + (ClientLodCache.enabled ? "§aДа" : "§cНет"));
    }

    private void refreshSelection() {
        for (int i = 0; i < 4; i++) {
            boolean sel = ClientLodCache.quality == i;
            qualityButtons[i].setMessage(Component.literal((sel ? "§e" : "§7") + QUALITY_LABELS[i]));
        }
        for (int i = 0; i < 2; i++) {
            boolean sel = ClientLodCache.slod == (i == 1);
            modeButtons[i].setMessage(Component.literal((sel ? "§e" : "§7") + MODE_LABELS[i]));
        }
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        // затемнение мира
        renderBackground(g);

        // панель: тёмная с фиолетовой рамкой (под цвет логотипа)
        g.fill(px - 2, py - 2, px + PANEL_W + 2, py + PANEL_H + 2, 0xFF7B5CD6);
        g.fill(px - 1, py - 1, px + PANEL_W + 1, py + PANEL_H + 1, 0xFF2A1F4A);
        g.fill(px, py, px + PANEL_W, py + PANEL_H, 0xF0120D1E);

        // логотип 64x64
        g.blit(LOGO, px + (PANEL_W - 64) / 2, py + 10, 0, 0, 64, 64, 64, 64);

        // заголовок
        g.drawCenteredString(font, "§d§lViteView", px + PANEL_W / 2, py + 78, 0xFFD7B4FF);

        // подписи секций
        g.drawString(font, "§7Качество", px + 24, py + 166, 0xBBBBBB);
        g.drawString(font, "§7Режим", px + 24, py + 210, 0xBBBBBB);

        super.render(g, mx, my, pt);

        // обводка выбранных кнопок (рисуем поверх)
        outlineSelected(g, qualityButtons[ClientLodCache.quality]);
        outlineSelected(g, modeButtons[ClientLodCache.slod ? 1 : 0]);

        // инфо-строки
        int vanilla = Minecraft.getInstance().options.renderDistance().get();
        int infoY = py + 252;
        g.drawCenteredString(font,
                "§7Ванильная прорисовка: §f" + vanilla + "§7 чанков  ·  минимум: §f" + (vanilla + 4),
                px + PANEL_W / 2, infoY, 0x999999);
        g.drawCenteredString(font,
                "§7LOD-кэш: §f" + ClientLodCache.CHUNKS.size() + " §7чанков",
                px + PANEL_W / 2, infoY + 12, 0x999999);
    }

    private void outlineSelected(GuiGraphics g, Button b) {
        if (b == null) return;
        int c = 0xFFE8C66A;
        int x = b.getX() - 1, y = b.getY() - 1, x2 = b.getX() + b.getWidth() + 1, y2 = b.getY() + b.getHeight() + 1;
        g.fill(x, y, x2, y + 1, c);
        g.fill(x, y2 - 1, x2, y2, c);
        g.fill(x, y, x + 1, y2, c);
        g.fill(x2 - 1, y, x2, y2, c);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    /** Слайдер дальности: от (ванильная + 4) до 1024 чанков, шаг 4. */
    private static class DistanceSlider extends AbstractSliderButton {
        private final int minChunks;
        private final int maxChunks = 1024;

        DistanceSlider(int x, int y, int w, int h) {
            super(x, y, w, h, Component.empty(), 0.0);
            int vanilla = Minecraft.getInstance().options.renderDistance().get();
            this.minChunks = vanilla + 4;
            int chunks = Mth.clamp(ClientLodCache.distanceChunks, minChunks, maxChunks);
            ClientLodCache.distanceChunks = chunks;
            this.value = (chunks - minChunks) / (double) (maxChunks - minChunks);
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            setMessage(Component.literal("§7Дальность: §f" + ClientLodCache.distanceChunks
                    + " §7чанков  §8(мин " + minChunks + ")"));
        }

        @Override
        protected void applyValue() {
            int chunks = (int) Math.round((minChunks + value * (maxChunks - minChunks)) / 4.0) * 4;
            chunks = Mth.clamp(chunks, minChunks, maxChunks);
            ClientLodCache.distanceChunks = chunks;
        }
    }
}
