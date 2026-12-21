package com.baoer.menu.mixin;

import com.baoer.menu.screen.PremiumTitleScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftClient.class)
public class MinecraftClientMixin {

    @Inject(method = "setScreen", at = @At("HEAD"), cancellable = true)
    private void baoer$replaceTitleScreen(Screen screen, CallbackInfo ci) {
        MinecraftClient client = (MinecraftClient) (Object) this;
        if ((screen instanceof TitleScreen || (screen == null && client.world == null))
                && !(screen instanceof PremiumTitleScreen)) {
            ci.cancel();
            client.setScreen(new PremiumTitleScreen());
        }
    }
}
