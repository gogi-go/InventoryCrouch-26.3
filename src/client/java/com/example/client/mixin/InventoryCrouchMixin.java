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

    @Unique
    private boolean ic$hadScreen;

    @Inject(method = "tick", at = @At("HEAD"), require = 0)
    private void ic$onTickHead(CallbackInfo ci) {
        Minecraft mc = (Minecraft) (Object) this;
        if (mc.player == null) {
            ic$keepCrouch = false;
            ic$hadScreen = false;
            return;
        }

        Screen currentScreen = mc.screen;
        boolean hasScreen = currentScreen != null;

        if (!ic$hadScreen && hasScreen) {
            if (mc.player.isShiftKeyDown() || mc.player.isCrouching() || mc.options.keyShift.isDown()) {
                ic$keepCrouch = true;
            }
        }

        if (ic$hadScreen && !hasScreen) {
            ic$keepCrouch = false;
        }

        ic$hadScreen = hasScreen;
    }

    @Inject(method = "tick", at = @At("TAIL"), require = 0)
    private void ic$onTickTail(CallbackInfo ci) {
        Minecraft mc = (Minecraft) (Object) this;
        if (mc.player == null || mc.screen == null || !ic$keepCrouch) return;

        mc.options.keyShift.setDown(true);
        mc.player.setShiftKeyDown(true);
    }
}
