package ru.rashid.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.client.renderer.state.SkyRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.rashid.Rashid;

@Mixin(SkyRenderer.class)
public class SkyMixin {
    @Inject(method = "extractRenderState", at = @At("TAIL"), require = 0)
    private void rashid$sky(CallbackInfo ci, @Local(argsOnly = true) SkyRenderState state) {
        if (Rashid.preset > 0) state.skyColor = Rashid.SKY[Rashid.preset];
    }
}
