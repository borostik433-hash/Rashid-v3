package ru.rashid.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.renderer.fog.FogRenderer;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import ru.rashid.Rashid;

@Mixin(FogRenderer.class)
public class FogMixin {
    @ModifyReturnValue(method = "computeFogColor", at = @At("RETURN"), require = 0)
    private Vector4f rashid$fog(Vector4f color) {
        if (Rashid.preset == 0) return color;
        int c = Rashid.SKY[Rashid.preset];
        return new Vector4f((c >> 16 & 255) / 255f, (c >> 8 & 255) / 255f, (c & 255) / 255f, color.w);
    }
}
