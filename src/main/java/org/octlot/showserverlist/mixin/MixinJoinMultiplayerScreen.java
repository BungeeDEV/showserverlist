package org.octlot.showserverlist.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.multiplayer.ServerData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(JoinMultiplayerScreen.class)
public class MixinJoinMultiplayerScreen {
    @Shadow
    private Button selectButton;
    @Unique
    private Button directConnectionButton;

    @Redirect(
            method = "init",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/layouts/LinearLayout;addChild(Lnet/minecraft/client/gui/layouts/LayoutElement;)Lnet/minecraft/client/gui/layouts/LayoutElement;",
                    ordinal = 3
            )
    )
    public LayoutElement showserverlist$redirectCreateDirectConnectButton(LinearLayout instance, LayoutElement child) {
        if (isInWorld() && child instanceof Button button) {
            this.directConnectionButton = button;
        }
        return instance.addChild(child);
    }
    @Unique
    private boolean isInWorld() {
        return Minecraft.getInstance().player != null && Minecraft.getInstance().level != null;
    }
    @Inject(method = "join", at = @At("HEAD"), cancellable = true)
    public void showserverlist$cancelJoin(ServerData data, CallbackInfo ci){
        if (isInWorld()) {
            ci.cancel();
        }
    }
    @Inject(method = "init", at = @At("TAIL"))
    public void showserverlist$onInit(CallbackInfo ci){
        disableJoinButtons();
    }

    @Inject(method = "onSelectedChange", at = @At("TAIL"))
    public void showserverlist$onSelectedChange(CallbackInfo ci){
        disableJoinButtons();
    }

    // Joining is not possible while connected; the buttons may be missing if another mod changes the screen.
    @Unique
    private void disableJoinButtons() {
        if (!isInWorld()) {
            return;
        }
        if (this.selectButton != null) {
            this.selectButton.active = false;
        }
        if (this.directConnectionButton != null) {
            this.directConnectionButton.active = false;
        }
    }
}
