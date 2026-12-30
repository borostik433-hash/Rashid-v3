package ru.rashid.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.world.level.ColorResolver;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import ru.rashid.Rashid;

@Mixin(ClientLevel.class)
public class TintMixin {
    @ModifyReturnValue(method = "getBlockTint", at = @At("RETURN"))
    private int rashid$tint(int color, @Local(argsOnly = true) ColorResolver resolver) {
        if (Rashid.preset == 0) return color;
        return resolver == BiomeColors.WATER_COLOR_RESOLVER ? Rashid.WATER[Rashid.preset] : Rashid.LEAVES[Rashid.preset];
    }
}
