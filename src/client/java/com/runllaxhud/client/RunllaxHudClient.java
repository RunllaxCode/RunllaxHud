package com.runllaxhud.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;

public class RunllaxHudClient implements ClientModInitializer {

    private int lastArmorLevel = 0;
    private long armorDisplayTicks = 0;

    @Override
    public void onInitializeClient() {
        HudRenderCallback.EVENT.register((guiGraphics, deltaTracker) -> {
            Minecraft client = Minecraft.getInstance();
            Player player = client.player;

            if (player != null && !client.options.hideGui && !player.isSpectator() && !player.getAbilities().instabuild) {
                int screenWidth = guiGraphics.guiWidth();
                int screenHeight = guiGraphics.guiHeight();

                int totalWidth = 140;
                int startX = (screenWidth - totalWidth) / 2;

                // Позиция: Оставляем низко, как в твоем коде (-40)
                int startY = screenHeight - 40;

                // --- РЯД 1: HP (Теперь высота 8px) ---
                float health = player.getHealth();
                float maxHealth = player.getMaxHealth();
                int hpWidth = (int) (totalWidth * (health / maxHealth));

                guiGraphics.fill(startX, startY, startX + totalWidth, startY + 8, 0xFF333333);
                guiGraphics.fill(startX, startY, startX + hpWidth, startY + 8, 0xFFCC0000);
                // Масштаб шрифта изменен с 0.85f на 0.6f
                drawText(guiGraphics, client, (int)health + " / " + (int)maxHealth + " HP", startX, startY, totalWidth, 8, 0.6f);

                // --- РЯД 2: ARMOR | LVL(XP) | FOOD (Высота 8px, Зазор 1px) ---
                // row2Y теперь startY + 9 (8px плашка + 1px зазор)
                int row2Y = startY + 9;
                int barWidth = 46; // (140 - 2 зазора по 1px) / 3

                // 1. Armor (Слева)
                int armor = player.getArmorValue();
                if (armor != lastArmorLevel) { armorDisplayTicks = 100; lastArmorLevel = armor; }
                if (armorDisplayTicks > 0) armorDisplayTicks--;

                int armFill = (int) (barWidth * (Math.min(armor, 20) / 20.0f));
                guiGraphics.fill(startX, row2Y, startX + barWidth, row2Y + 8, 0xFF333333);
                if (armor > 0 || armorDisplayTicks > 0) {
                    guiGraphics.fill(startX, row2Y, startX + armFill, row2Y + 8, 0xFF0055CC);
                }
                drawText(guiGraphics, client, "Arm: " + armor, startX, row2Y, barWidth, 8, 0.6f);

                // 2. LVL + XP Bar (Центр)
                int lvlX = startX + barWidth + 1;
                int level = player.experienceLevel;
                float xpProgress = player.experienceProgress;
                int xpFill = (int) (barWidth * xpProgress);

                guiGraphics.fill(lvlX, row2Y, lvlX + barWidth, row2Y + 8, 0xFF333333);
                if (xpFill > 0) {
                    guiGraphics.fill(lvlX, row2Y, lvlX + xpFill, row2Y + 8, 0xFF31FF31);
                }
                drawText(guiGraphics, client, "Lvl: " + level, lvlX, row2Y, barWidth, 8, 0.6f);

                // 3. Food (Справа)
                int foodX = lvlX + barWidth + 1;
                int food = player.getFoodData().getFoodLevel();
                int foodFill = (int) (barWidth * (food / 20.0f));

                guiGraphics.fill(foodX, row2Y, foodX + barWidth, row2Y + 8, 0xFF333333);
                guiGraphics.fill(foodX, row2Y, foodX + foodFill, row2Y + 8, 0xFFE69900);
                drawText(guiGraphics, client, "Food: " + food, foodX, row2Y, barWidth, 8, 0.6f);
            }
        });
    }

    private void drawText(GuiGraphics gui, Minecraft client, String text, int x, int y, int w, int h, float scale) {
        gui.pose().pushPose();
        gui.pose().translate(x + w / 2.0f, y + h / 2.0f, 0);
        gui.pose().scale(scale, scale, scale);
        int tw = client.font.width(text);
        gui.drawString(client.font, text, -tw / 2, -client.font.lineHeight / 2 + 1, 0xFFFFFF, true);
        gui.pose().popPose();
    }
}