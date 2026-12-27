package com.example.client.mixin;

import com.example.client.config.ClientConfig;
import com.example.client.ui.CasualTitleScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Replaces the vanilla TitleScreen with the Dawn-inspired CasualTitleScreen when enabled.
 */
@Mixin(Minecraft.class)
public class TitleScreenMixin {
	@Inject(method = "setScreen", at = @At("HEAD"), cancellable = true)
	private void casual$replaceTitleScreen(Screen screen, CallbackInfo ci) {
		if (screen instanceof TitleScreen && ClientConfig.get().customTitleScreenEnabled) {
			Minecraft self = (Minecraft) (Object) this;
			if (!(self.screen instanceof CasualTitleScreen)) {
				self.setScreen(new CasualTitleScreen());
				ci.cancel();
			}
		}
	}
}
