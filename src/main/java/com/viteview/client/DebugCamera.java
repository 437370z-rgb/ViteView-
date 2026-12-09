package com.viteview.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.viteview.ViteView;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

/**
 * Дебаг-камера: клавиша "\" (по умолчанию) включает свободный полёт.
 * Базовая версия: телепортирует игрока-наблюдателя? Нет — двигаем саму камеру
 * через Entity view. На базовом этапе: включаем/выключаем флаг + логируем,
 * полноценная камера будет реализована в следующей итерации.
 */
@Mod.EventBusSubscriber(modid = ViteView.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class DebugCamera {

    public static final KeyMapping TOGGLE = new KeyMapping(
            "key.viteview.camera", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_BACKSLASH, "key.categories.viteview");

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(TOGGLE);
    }

    public static volatile boolean active = false;

    @Mod.EventBusSubscriber(modid = ViteView.MODID, value = Dist.CLIENT)
    public static final class ForgeEvents {
        @SubscribeEvent
        public static void onClientTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) return;
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null) return;
            while (TOGGLE.consumeClick()) {
                active = !active;
                mc.player.displayClientMessage(
                        net.minecraft.network.chat.Component.literal(
                                active ? "ViteView: дебаг-камера ВКЛ (базовая версия — заглушка)"
                                       : "ViteView: дебаг-камера ВЫКЛ"), true);
            }
        }
    }
}
