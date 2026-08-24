package com.dogika.lel.mixin;

import com.dogika.lel.mixininterfaces.TickerExtension;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.client.renderer.texture.SpriteContents$Ticker")
public class SpriteTickerMixin implements TickerExtension {
    @Unique
    private boolean lel$isPlaying = true;

    @Override
    public void lel$setPlaying(boolean playing) {
        this.lel$isPlaying = playing;
    }

    @Inject(method = "tickAndUpload", at = @At("HEAD"), cancellable = true)
    private void lel$pauseTick(CallbackInfo ci) {
        if (!lel$isPlaying) {
            ci.cancel();
        }
    }
}