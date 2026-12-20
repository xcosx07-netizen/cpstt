package com.srt.cpsdisplay;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayDeque;
import java.util.Deque;

public class CpsMod implements ClientModInitializer {
    private static final Deque<Long> clicks = new ArrayDeque<>();
    private static boolean lastAttackPressed = false;

    public static void recordClick() {
        clicks.addLast(System.currentTimeMillis());
    }

    public static int getRealCps() {
        long now = System.currentTimeMillis();
        while (!clicks.isEmpty() && now - clicks.peekFirst() > 1000L) {
            clicks.removeFirst();
        }
        return clicks.size();
    }

    @Override
    public void onInitializeClient() {
        HudRenderCallback.EVENT.register((DrawContext context, net.minecraft.client.render.RenderTickCounter tickCounter) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null || client.options.hudHidden) return;

            boolean attackPressed = client.options.attackKey.isPressed();
            if (attackPressed && !lastAttackPressed) {
                recordClick();
            }
            lastAttackPressed = attackPressed;

            int realCps = getRealCps();
            String mode;
            int displayCps;

            // منطق عرض فقط: Butterfly -> 15، و Jitter -> 10
            if (realCps >= 12) {
                mode = "Butterfly";
                displayCps = 15;
            } else {
                mode = "Jitter";
                displayCps = 10;
            }

            String text = "CPS: " + displayCps + " (" + mode + ")";
            context.drawTextWithShadow(client.textRenderer, text, 10, 10, 0xFFFFFF);
        });
    }
}
