package com.viteview.client;

import com.viteview.ViteView;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * Клиентская команда /vv: открывает меню настроек.
 */
public final class VvCommand {

    @SubscribeEvent
    public static void onRegisterCommands(RegisterClientCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("vv")
                .executes(ctx -> {
                    Minecraft mc = Minecraft.getInstance();
                    if (mc.player == null) return 0;
                    // открываем меню на клиентском потоке
                    mc.execute(() -> mc.setScreen(new VvScreen()));
                    return 1;
                })
                .then(Commands.literal("on").executes(ctx -> {
                    ClientLodCache.enabled = true;
                    Minecraft.getInstance().player.displayClientMessage(
                            Component.translatable("viteview.msg.enabled"), true);
                    return 1;
                }))
                .then(Commands.literal("off").executes(ctx -> {
                    ClientLodCache.enabled = false;
                    Minecraft.getInstance().player.displayClientMessage(
                            Component.translatable("viteview.msg.disabled"), true);
                    return 1;
                }))
                .then(Commands.literal("clear").executes(ctx -> {
                    ClientLodCache.clear();
                    Minecraft.getInstance().player.displayClientMessage(
                            Component.literal("ViteView: кэш LOD очищен"), true);
                    return 1;
                }))
        );
    }
}
