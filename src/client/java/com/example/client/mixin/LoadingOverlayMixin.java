package com.example.client.mixin;

import com.example.client.config.ClientConfig;
import com.example.client.ui.UiDraw;
import com.example.client.ui.UiTheme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.LoadingOverlay;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Custom dark Dawn-inspired Casual Client loading splash screen overlay.
 */
@Mixin(LoadingOverlay.class)
public class LoadingOverlayMixin {
	@Shadow @Final private Minecraft minecraft;
	@Shadow private float currentProgress;

	@Inject(method = "render", at = @At("TAIL"))
	private void casual$renderCustomOverlay(GuiGraphics g, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
		if (!ClientConfig.get().customLoadingScreenEnabled) return;
		int sw = g.guiWidth();
		int sh = g.guiHeight();
		Font font = minecraft.font;

		// Full obsidian background + softened sunset texture
		g.fill(0, 0, sw, sh, UiTheme.BG_DARK);
		UiDraw.blitFull(g, UiTheme.LOADING_BG, 0, 0, sw, sh, 1280, 720);

		// Subtle top/bottom accent bars
		UiDraw.drawHorizontalGradient(g, 0, 0, sw, 2, UiTheme.ORANGE, UiTheme.PURPLE);
		UiDraw.drawHorizontalGradient(g, 0, sh - 2, sw, 2, UiTheme.PURPLE, UiTheme.ORANGE);

		// Centered Casual Client logo
		int logoW = Math.min(300, sw - 48);
		int logoH = (int) (logoW * (414.0 / 1024.0));
		int logoX = (sw - logoW) / 2;
		int logoY = (sh / 2) - logoH / 2 - 22;
		UiDraw.blitFull(g, UiTheme.LOGO, logoX, logoY, logoW, logoH, 1024, 414);

		// Rounded Dawn-style progress bar
		float p = Mth.clamp(this.currentProgress, 0.0f, 1.0f);
		int barW = Math.min(260, sw - 64);
		int barH = 10;
		int bx = (sw - barW) / 2;
		int by = logoY + logoH + 22;

		UiDraw.card(g, bx, by, barW, barH, 5, 0xFF17191F, UiTheme.BORDER_STRONG);
		int fillW = Math.max(0, Math.round((barW - 4) * p));
		if (fillW > 0) {
			UiDraw.drawHorizontalGradient(g, bx + 2, by + 2, fillW, barH - 4, UiTheme.ORANGE, UiTheme.PURPLE_BRIGHT);
		}

		// Percentage + building tip
		String pct = "Loading Casual Client...  " + Math.round(p * 100.0f) + "%";
		g.drawString(font, pct, (sw - font.width(pct)) / 2, by + 16, UiTheme.TEXT_PRIMARY, false);

		String tip = "Press Right Shift in-game for Hub  •  [G] Fullbright  •  [M] Waypoints  •  [K] Block Counts";
		g.drawString(font, tip, (sw - font.width(tip)) / 2, sh - 20, UiTheme.TEXT_MUTED, false);
	}
}
