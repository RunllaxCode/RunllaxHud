package com.runllaxhud.client.mixin;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.DeltaTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class HideVanillaHudMixin {

    // Скрываем ХП, Еду и Броню (через отмену вызова родителя)
    @Inject(method = "renderPlayerHealth", at = @At("HEAD"), cancellable = true)
    private void hideHealth(GuiGraphics guiGraphics, CallbackInfo ci) {
        ci.cancel();
    }

    // Скрываем полоску опыта
    @Inject(method = "renderExperienceBar", at = @At("HEAD"), cancellable = true)
    private void hideExpBar(GuiGraphics guiGraphics, int i, CallbackInfo ci) {
        ci.cancel();
    }

    // Скрываем цифру уровня
    @Inject(method = "renderExperienceLevel", at = @At("HEAD"), cancellable = true)
    private void hideExpLevel(GuiGraphics guiGraphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        ci.cancel();
    }
}