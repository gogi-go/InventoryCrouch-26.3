package com.example.client.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class InventoryCrouchMixin {

    @Unique
    private boolean ic$keepCrouch;

    @Inject(method = "setScreen", at = @At("HEAD"))
    private void ic$onSetScreen(Screen newScreen, CallbackInfo ci) {
        Minecraft mc = (Minecraft) (Object) this;
        if (mc.player == null) return;

        if (mc.screen == null && newScreen != null && mc.player.isShiftKeyDown()) {
            ic$keepCrouch = true;
        } else if (newScreen == null) {
            ic$keepCrouch = false;
        }
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void ic$onTick(CallbackInfo ci) {
        Minecraft mc = (Minecraft) (Object) this;
        if (mc.player == null || mc.screen == null || !ic$keepCrouch) return;

        mc.options.keyShift.setDown(true);
    }
}
