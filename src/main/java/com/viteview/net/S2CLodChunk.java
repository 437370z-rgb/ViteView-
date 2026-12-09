package com.viteview.net;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Сервер -> клиент: LOD-данные одного чанка (256 колонн: height+color). */
public class S2CLodChunk {
    public final int cx, cz;
    public final int[] data; // [height,color] * 256

    public S2CLodChunk(int cx, int cz, int[] data) {
        this.cx = cx;
        this.cz = cz;
        this.data = data;
    }

    public static void encode(S2CLodChunk msg, FriendlyByteBuf buf) {
        buf.writeInt(msg.cx);
        buf.writeInt(msg.cz);
        buf.writeVarInt(msg.data.length);
        for (int v : msg.data) buf.writeVarInt(v < 0 ? 0 : v);
    }

    public static S2CLodChunk decode(FriendlyByteBuf buf) {
        int cx = buf.readInt();
        int cz = buf.readInt();
        int len = buf.readVarInt();
        int[] data = new int[len];
        for (int i = 0; i < len; i++) data[i] = buf.readVarInt();
        return new S2CLodChunk(cx, cz, data);
    }

    public static void handle(S2CLodChunk msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                        com.viteview.client.ClientLodCache.accept(msg)));
        ctx.get().setPacketHandled(true);
    }
}
