package com.example.client.mixin;

import com.example.client.config.ClientConfig;
import net.minecraft.client.renderer.LightTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Clean Fullbright override directly inside LightTexture brightness calculation,
 * avoiding vanilla OptionInstance gamma range (0.0 - 1.0) validation errors.
 */
@Mixin(LightTexture.class)
public class LightTextureMixin {
	@ModifyVariable(method = "updateLightTexture", at = @At("STORE"), ordinal = 0)
	private float casual$overrideGamma(float original) {
		if (ClientConfig.get().fullbrightEnabled) {
			return (float) ClientConfig.get().fullbrightStrength;
		}
		return original;
	}
}
