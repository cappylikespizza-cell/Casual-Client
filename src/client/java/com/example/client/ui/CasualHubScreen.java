package com.example.client.ui;

import com.example.client.config.ClientConfig;
import com.example.client.hud.BlockStatsTracker;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * In-game Casual Client Hub (Right Shift) for toggling modules and customizing HUD settings.
 */
public class CasualHubScreen extends Screen {
	private final Screen parent;
	private final List<ClickRegion> regions = new ArrayList<>();

	private record ClickRegion(int x, int y, int w, int h, Runnable action) {
		boolean contains(double mx, double my) {
			return mx >= x && mx <= x + w && my >= y && my <= y + h;
		}
	}

	public CasualHubScreen(Screen parent) {
		super(Component.literal("Casual Client Hub"));
		this.parent = parent;
	}

	@Override
	public void render(GuiGraphics g, int mx, int my, float partialTick) {
		regions.clear();
		Font font = this.font;
		ClientConfig cfg = ClientConfig.get();

		// Dim backdrop
		g.fill(0, 0, width, height, 0xCC090A0D);

		int panelW = Math.min(480, width - 32);
		int panelH = Math.min(285, height - 28);
		int px = (width - panelW) / 2;
		int py = (height - panelH) / 2;

		UiDraw.card(g, px, py, panelW, panelH, 10, UiTheme.CARD_BG, UiTheme.BORDER_STRONG);
		// Header accent bar
		UiDraw.drawHorizontalGradient(g, px + 10, py + 1, panelW - 20, 2, UiTheme.ORANGE, UiTheme.PURPLE);
		g.drawString(font, "Casual Client — Building Hub", px + 14, py + 12, UiTheme.TEXT_PRIMARY, true);

		// Close button
		int closeX = px + panelW - 58, closeY = py + 8;
		boolean cHov = UiDraw.isHovered(mx, my, closeX, closeY, 46, 18);
		UiDraw.drawButton(g, font, closeX, closeY, 46, 18, "Done", cHov, UiTheme.CARD_ELEVATED, UiTheme.CARD_HOVER, UiTheme.BORDER_STRONG, UiTheme.TEXT_PRIMARY);
		regions.add(new ClickRegion(closeX, closeY, 46, 18, () -> minecraft.setScreen(parent)));

		int colGap = 10;
		int cardW = (panelW - 28 - colGap) / 2;
		int cardH = 42;
		int startX = px + 14;
		int startY = py + 34;

		drawToggleCard(g, font, startX, startY, cardW, cardH, "Fullbright [G]", "Max cave visibility", cfg.fullbrightEnabled, mx, my, () -> {
			cfg.fullbrightEnabled = !cfg.fullbrightEnabled;
			ClientConfig.save();
		});
		drawToggleCard(g, font, startX + cardW + colGap, startY, cardW, cardH, "Waypoints [M]", "3D projected build markers", cfg.waypointsEnabled, mx, my, () -> {
			cfg.waypointsEnabled = !cfg.waypointsEnabled;
			ClientConfig.save();
		});

		startY += cardH + 8;
		drawToggleCard(g, font, startX, startY, cardW, cardH, "Block Counts [K]", "Inventory totals & palette", cfg.blockCountsEnabled, mx, my, () -> {
			cfg.blockCountsEnabled = !cfg.blockCountsEnabled;
			ClientConfig.save();
		});
		drawToggleCard(g, font, startX + cardW + colGap, startY, cardW, cardH, "Locator Bar [L]", "Top compass + waypoints", cfg.locatorBarEnabled, mx, my, () -> {
			cfg.locatorBarEnabled = !cfg.locatorBarEnabled;
			ClientConfig.save();
		});

		startY += cardH + 8;
		drawToggleCard(g, font, startX, startY, cardW, cardH, "Custom Title Screen", "Dawn-style main menu", cfg.customTitleScreenEnabled, mx, my, () -> {
			cfg.customTitleScreenEnabled = !cfg.customTitleScreenEnabled;
			ClientConfig.save();
		});
		drawToggleCard(g, font, startX + cardW + colGap, startY, cardW, cardH, "Custom Loading Screen", "Dark Casual splash screen", cfg.customLoadingScreenEnabled, mx, my, () -> {
			cfg.customLoadingScreenEnabled = !cfg.customLoadingScreenEnabled;
			ClientConfig.save();
		});

		// Secondary utility action row
		startY += cardH + 10;
		int btnH = 22;
		int uW = (panelW - 28 - 16) / 3;
		String cornerLabel = "HUD: " + cfg.blockCountsCorner.label;
		boolean h1 = UiDraw.isHovered(mx, my, startX, startY, uW, btnH);
		UiDraw.drawButton(g, font, startX, startY, uW, btnH, cornerLabel, h1, UiTheme.CARD_ELEVATED, UiTheme.CARD_HOVER, UiTheme.BORDER_SUBTLE, UiTheme.TEXT_PRIMARY);
		regions.add(new ClickRegion(startX, startY, uW, btnH, () -> {
			cfg.blockCountsCorner = cfg.blockCountsCorner.next();
			ClientConfig.save();
		}));

		int u2X = startX + uW + 8;
		boolean h2 = UiDraw.isHovered(mx, my, u2X, startY, uW, btnH);
		UiDraw.drawButton(g, font, u2X, startY, uW, btnH, "Reset Block Stats", h2, UiTheme.CARD_ELEVATED, UiTheme.CARD_HOVER, UiTheme.BORDER_SUBTLE, UiTheme.ORANGE_BRIGHT);
		regions.add(new ClickRegion(u2X, startY, uW, btnH, BlockStatsTracker::resetSession));

		int u3X = u2X + uW + 8;
		boolean h3 = UiDraw.isHovered(mx, my, u3X, startY, uW, btnH);
		UiDraw.drawButton(g, font, u3X, startY, uW, btnH, "Coords on Bar: " + (cfg.locatorBarShowCoords ? "ON" : "OFF"), h3, UiTheme.CARD_ELEVATED, UiTheme.CARD_HOVER, UiTheme.BORDER_SUBTLE, UiTheme.TEXT_PRIMARY);
		regions.add(new ClickRegion(u3X, startY, uW, btnH, () -> {
			cfg.locatorBarShowCoords = !cfg.locatorBarShowCoords;
			ClientConfig.save();
		}));

		// Bottom navigation buttons
		int botY = py + panelH - 34;
		int halfW = (panelW - 28 - 10) / 2;
		boolean wHov = UiDraw.isHovered(mx, my, startX, botY, halfW, 24);
		UiDraw.drawGreenPlayButton(g, font, startX, botY, halfW, 24, "Manage Waypoints", wHov);
		regions.add(new ClickRegion(startX, botY, halfW, 24, () -> minecraft.setScreen(new WaypointsScreen(this))));

		boolean aHov = UiDraw.isHovered(mx, my, startX + halfW + 10, botY, halfW, 24);
		UiDraw.drawButton(g, font, startX + halfW + 10, botY, halfW, 24, "Offline Accounts", aHov, UiTheme.BLUE_CARD, 0xFF3B82F6, 0xFF60A5FA, 0xFFFFFFFF);
		regions.add(new ClickRegion(startX + halfW + 10, botY, halfW, 24, () -> minecraft.setScreen(new AccountsScreen(this))));
	}

	private void drawToggleCard(GuiGraphics g, Font font, int x, int y, int w, int h, String title, String sub, boolean enabled, int mx, int my, Runnable action) {
		boolean hov = UiDraw.isHovered(mx, my, x, y, w, h);
		int border = enabled ? UiTheme.ORANGE : (hov ? UiTheme.BORDER_STRONG : UiTheme.BORDER_SUBTLE);
		UiDraw.card(g, x, y, w, h, 7, hov ? UiTheme.CARD_HOVER : UiTheme.CARD_ELEVATED, border);
		g.drawString(font, title, x + 10, y + 9, UiTheme.TEXT_PRIMARY, true);
		g.drawString(font, sub, x + 10, y + 22, UiTheme.TEXT_MUTED, false);

		String pill = enabled ? "ON" : "OFF";
		int pillCol = enabled ? UiTheme.GREEN : UiTheme.TEXT_MUTED;
		int pw = font.width(pill) + 12;
		UiDraw.fillRounded(g, x + w - pw - 8, y + (h - 15) / 2, pw, 15, 4, (pillCol & 0x00FFFFFF) | 0x33000000);
		g.drawString(font, pill, x + w - pw - 2, y + (h - 8) / 2, pillCol, false);

		regions.add(new ClickRegion(x, y, w, h, action));
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
		for (ClickRegion r : regions) {
			if (r.contains(event.x(), event.y())) {
				r.action().run();
				return true;
			}
		}
		return super.mouseClicked(event, doubled);
	}

	@Override
	public void onClose() {
		minecraft.setScreen(parent);
	}
}
