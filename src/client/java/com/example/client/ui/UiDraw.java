package com.example.client.ui;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

/**
 * Lightweight rounded-card, pill, gradient, and button drawing utilities for GuiGraphics.
 */
public final class UiDraw {
	private UiDraw() {}

	public static void fillRounded(GuiGraphics g, int x, int y, int w, int h, int radius, int color) {
		if (w <= 0 || h <= 0) return;
		int r = Math.max(0, Math.min(radius, Math.min(w, h) / 2));
		if (r == 0) {
			g.fill(x, y, x + w, y + h, color);
			return;
		}
		// Center body
		g.fill(x + r, y, x + w - r, y + h, color);
		// Left & right strips
		g.fill(x, y + r, x + r, y + h - r, color);
		g.fill(x + w - r, y + r, x + w, y + h - r, color);
		// Rounded corners via scanlines
		for (int i = 0; i < r; i++) {
			int dy = r - i - 1;
			int dx = (int) Math.ceil(r - Math.sqrt(r * r - dy * dy));
			// Top-left & top-right
			g.fill(x + dx, y + i, x + r, y + i + 1, color);
			g.fill(x + w - r, y + i, x + w - dx, y + i + 1, color);
			// Bottom-left & bottom-right
			g.fill(x + dx, y + h - 1 - i, x + r, y + h - i, color);
			g.fill(x + w - r, y + h - 1 - i, x + w - dx, y + h - i, color);
		}
	}

	public static void outlineRounded(GuiGraphics g, int x, int y, int w, int h, int radius, int color) {
		if (w <= 2 || h <= 2) return;
		int r = Math.max(0, Math.min(radius, Math.min(w, h) / 2));
		// Straight edges
		g.fill(x + r, y, x + w - r, y + 1, color);
		g.fill(x + r, y + h - 1, x + w - r, y + h, color);
		g.fill(x, y + r, x + 1, y + h - r, color);
		g.fill(x + w - 1, y + r, x + w, y + h - r, color);
		// Corner dots
		for (int i = 0; i < r; i++) {
			int dy = r - i - 1;
			int dx = (int) Math.ceil(r - Math.sqrt(r * r - dy * dy));
			g.fill(x + dx, y + i, x + dx + 1, y + i + 1, color);
			g.fill(x + w - dx - 1, y + i, x + w - dx, y + i + 1, color);
			g.fill(x + dx, y + h - 1 - i, x + dx + 1, y + h - i, color);
			g.fill(x + w - dx - 1, y + h - 1 - i, x + w - dx, y + h - i, color);
		}
	}

	public static void card(GuiGraphics g, int x, int y, int w, int h, int radius, int fill, int border) {
		fillRounded(g, x, y, w, h, radius, fill);
		outlineRounded(g, x, y, w, h, radius, border);
	}

	public static void drawPill(GuiGraphics g, Font font, int x, int y, String text, int bg, int fg) {
		int tw = font.width(text);
		int pw = tw + 10;
		int ph = 13;
		fillRounded(g, x, y, pw, ph, 4, bg);
		g.drawString(font, text, x + 5, y + 3, fg, false);
	}

	public static void drawHorizontalGradient(GuiGraphics g, int x, int y, int w, int h, int startArgb, int endArgb) {
		if (w <= 0 || h <= 0) return;
		int steps = Math.min(w, 64);
		int sa = (startArgb >>> 24) & 0xFF, sr = (startArgb >>> 16) & 0xFF, sg = (startArgb >>> 8) & 0xFF, sb = startArgb & 0xFF;
		int ea = (endArgb >>> 24) & 0xFF, er = (endArgb >>> 16) & 0xFF, eg = (endArgb >>> 8) & 0xFF, eb = endArgb & 0xFF;
		for (int i = 0; i < steps; i++) {
			float t = steps == 1 ? 0f : (float) i / (steps - 1);
			int a = (int) (sa + (ea - sa) * t);
			int r = (int) (sr + (er - sr) * t);
			int gr = (int) (sg + (eg - sg) * t);
			int b = (int) (sb + (eb - sb) * t);
			int col = (a << 24) | (r << 16) | (gr << 8) | b;
			int x0 = x + (i * w) / steps;
			int x1 = x + ((i + 1) * w) / steps;
			g.fill(x0, y, Math.max(x0 + 1, x1), y + h, col);
		}
	}

	public static void drawButton(GuiGraphics g, Font font, int x, int y, int w, int h, String label, boolean hovered, int fill, int hoverFill, int border, int textColor) {
		int bg = hovered ? hoverFill : fill;
		fillRounded(g, x, y, w, h, 5, bg);
		if (border != 0) {
			outlineRounded(g, x, y, w, h, 5, border);
		}
		int tw = font.width(label);
		g.drawString(font, label, x + (w - tw) / 2, y + (h - 8) / 2, textColor, false);
	}

	public static void drawGreenPlayButton(GuiGraphics g, Font font, int x, int y, int w, int h, String label, boolean hovered) {
		int bg = hovered ? UiTheme.GREEN_HOVER : UiTheme.GREEN;
		fillRounded(g, x, y, w, h, 6, bg);
		// Subtle bottom bevel like Dawn Client Play button
		fillRounded(g, x, y + h - 3, w, 3, 2, UiTheme.GREEN_DARK);
		outlineRounded(g, x, y, w, h, 6, hovered ? 0xFF86EFAC : 0xFF16A34A);
		String txt = "▶ " + label;
		int tw = font.width(txt);
		g.drawString(font, txt, x + (w - tw) / 2, y + (h - 9) / 2, 0xFFFFFFFF, true);
	}

	public static void blitFull(GuiGraphics g, Identifier texture, int x, int y, int w, int h, int texW, int texH) {
		g.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, 0.0f, 0.0f, w, h, texW, texH, texW, texH);
	}

	public static boolean isHovered(double mx, double my, int x, int y, int w, int h) {
		return mx >= x && mx <= x + w && my >= y && my <= y + h;
	}
}
