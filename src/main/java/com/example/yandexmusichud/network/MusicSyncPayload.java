package com.example.yandexmusichud.network;

import net.minecraft.class_2960;
import net.minecraft.class_8710;
import net.minecraft.class_9129;
import net.minecraft.class_9139;

public record MusicSyncPayload(byte[] data) implements class_8710 {
    public static final class_8710.class_9154<MusicSyncPayload> TYPE =
            new class_8710.class_9154<>(class_2960.method_60655("yandexmusichud", "sync"));

    public static final class_9139<class_9129, MusicSyncPayload> CODEC = class_8710.method_56484(
            (payload, buf) -> {
                if (payload.data != null && payload.data.length > 0) {
                    buf.writeBytes(payload.data);
                }
            },
            buf -> {
                int len = buf.readableBytes();
                byte[] bytes = new byte[Math.max(0, len)];
                if (len > 0) {
                    buf.readBytes(bytes);
                }
                return new MusicSyncPayload(bytes);
            }
    );

    @Override
    public class_8710.class_9154<? extends class_8710> method_56479() {
        return TYPE;
    }
}
