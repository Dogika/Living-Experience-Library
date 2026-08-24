package com.dogika.lel.mixin;

import com.dogika.lel.mixininterfaces.SpriteContentsExtension;
import com.dogika.lel.mixininterfaces.TickerExtension;
import net.minecraft.client.renderer.texture.SpriteContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(SpriteContents.class)
public class SpriteContentsMixin implements SpriteContentsExtension {

    @Unique
    private TickerExtension lel$cachedTicker;

    @Unique
    private boolean lel$checkedTicker = false;

    @Unique
    @Override
    public TickerExtension lel$getTicker() {
        if (!this.lel$checkedTicker) {
            this.lel$checkedTicker = true;
            try {
                for (java.lang.reflect.Field field : SpriteContents.class.getDeclaredFields()) {
                    if (TickerExtension.class.isAssignableFrom(field.getType())) {
                        field.setAccessible(true);
                        this.lel$cachedTicker = (TickerExtension) field.get(this);
                        break;
                    }
                }
            } catch (Exception ignored) {
            }
        }
        return this.lel$cachedTicker;
    }
}