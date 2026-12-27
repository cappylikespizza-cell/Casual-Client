package com.example.client.ui;

import com.example.client.config.ClientConfig;
import com.example.client.config.WaypointManager;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Custom Dawn Client inspired Title Screen for Casual Client.
 * Features left icon sidebar, top orange-accent tabs, hero voxel sunset banner,
 * emerald green Play button, right-hand live module/news cards, and a Profiles grid tab.
 */
public class CasualTitleScreen extends Screen {
	private enum TopTab { CASUAL, PROFILES }

	private TopTab activeTab = TopTab.CASUAL;
	private final List<ClickRegion> regions = new ArrayList<>();

	private record ClickRegion(int x, int y, int w, int h, Runnable action) {
		boolean contains(double mx, double my) {
			return mx >= x && mx <= x + w && my >= y && my <= y + h;
		}
	}

	public CasualTitleScreen() {
		super(Component.literal("Casual Client"));
	}

	@Override
	public boolean shouldCloseOnEsc() {
		return false;
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
		regions.clear();
		Font font = this.font;
		int sw = this.width;
		int sh = this.height;

		// Full dark obsidian base
		g.fill(0, 0, sw, sh, UiTheme.BG_DARK);

		int sidebarW = 36;
		renderSidebar(g, font, sidebarW, sh, mouseX, mouseY);

		int topBarH = 38;
		int contentX = sidebarW + 14;
		int contentW = sw - contentX - 14;

		renderTopBar(g, font, contentX, contentW, topBarH, mouseX, mouseY);

		int bodyY = topBarH + 8;
		int bodyH = sh - bodyY - 12;

		if (activeTab == TopTab.CASUAL) {
			renderHomeView(g, font, contentX, bodyY, contentW, bodyH, mouseX, mouseY);
		} else {
			renderProfilesView(g, font, contentX, bodyY, contentW, bodyH, mouseX, mouseY);
		}
	}

	private void renderSidebar(GuiGraphics g, Font font, int sidebarW, int sh, int mx, int my) {
		g.fill(0, 0, sidebarW, sh, UiTheme.SIDEBAR_BG);
		g.fill(sidebarW - 1, 0, sidebarW, sh, UiTheme.BORDER_SUBTLE);

		String[] icons = { "⌂", "⊞", "◈", "✦", "◎", "⚙" };
		boolean[] active = {
			activeTab == TopTab.CASUAL,
			activeTab == TopTab.PROFILES,
			false, false, false, false
		};
		Runnable[] actions = {
			() -> activeTab = TopTab.CASUAL,
			() -> activeTab = TopTab.PROFILES,
			() -> minecraft.setScreen(new CasualHubScreen(this)),
			() -> minecraft.setScreen(new WaypointsScreen(this)),
			() -> minecraft.setScreen(new AccountsScreen(this)),
			() -> minecraft.setScreen(new OptionsScreen(this, minecraft.options))
		};

		int startY = 14;
		for (int i = 0; i < icons.length; i++) {
			int bx = 6;
			int by = startY + i * 28;
			int bw = 24;
			int bh = 22;
			boolean hov = UiDraw.isHovered(mx, my, bx, by, bw, bh);
			if (active[i]) {
				UiDraw.fillRounded(g, bx, by, bw, bh, 6, UiTheme.ORANGE_GLOW);
				UiDraw.outlineRounded(g, bx, by, bw, bh, 6, UiTheme.ORANGE);
			} else if (hov) {
				UiDraw.fillRounded(g, bx, by, bw, bh, 6, UiTheme.CARD_HOVER);
			}
			int col = active[i] ? UiTheme.ORANGE_BRIGHT : (hov ? UiTheme.TEXT_PRIMARY : UiTheme.TEXT_SECONDARY);
			int tw = font.width(icons[i]);
			g.drawString(font, icons[i], bx + (bw - tw) / 2, by + 7, col, false);
			regions.add(new ClickRegion(bx, by, bw, bh, actions[i]));
		}

		// Bottom quit button icon
		int qx = 6, qy = sh - 30, qw = 24, qh = 22;
		boolean qHov = UiDraw.isHovered(mx, my, qx, qy, qw, qh);
		UiDraw.fillRounded(g, qx, qy, qw, qh, 6, qHov ? 0x44F43F5E : UiTheme.CARD_ELEVATED);
		g.drawString(font, "⏻", qx + (qw - font.width("⏻")) / 2, qy + 7, qHov ? UiTheme.RED : UiTheme.TEXT_MUTED, false);
		regions.add(new ClickRegion(qx, qy, qw, qh, minecraft::stop));
	}

	private void renderTopBar(GuiGraphics g, Font font, int x, int w, int h, int mx, int my) {
		int y = 9;
		int tabH = 24;
		// Top tabs styled like Dawn / MCPVP pill bar
		int t1W = 92;
		boolean t1Hov = UiDraw.isHovered(mx, my, x, y, t1W, tabH);
		boolean t1Act = activeTab == TopTab.CASUAL;
		UiDraw.fillRounded(g, x, y, t1W, tabH, 6, t1Act ? UiTheme.ORANGE : (t1Hov ? UiTheme.CARD_HOVER : UiTheme.CARD_BG));
		UiDraw.outlineRounded(g, x, y, t1W, tabH, 6, t1Act ? UiTheme.ORANGE_BRIGHT : UiTheme.BORDER_SUBTLE);
		String s1 = "CASUAL";
		g.drawString(font, s1, x + (t1W - font.width(s1)) / 2, y + 8, t1Act ? 0xFFFFFFFF : UiTheme.TEXT_SECONDARY, true);
		regions.add(new ClickRegion(x, y, t1W, tabH, () -> activeTab = TopTab.CASUAL));

		int t2X = x + t1W + 6;
		int t2W = 92;
		boolean t2Hov = UiDraw.isHovered(mx, my, t2X, y, t2W, tabH);
		boolean t2Act = activeTab == TopTab.PROFILES;
		UiDraw.fillRounded(g, t2X, y, t2W, tabH, 6, t2Act ? UiTheme.ORANGE : (t2Hov ? UiTheme.CARD_HOVER : UiTheme.CARD_BG));
		UiDraw.outlineRounded(g, t2X, y, t2W, tabH, 6, t2Act ? UiTheme.ORANGE_BRIGHT : UiTheme.BORDER_SUBTLE);
		String s2 = "PROFILES";
		g.drawString(font, s2, t2X + (t2W - font.width(s2)) / 2, y + 8, t2Act ? 0xFFFFFFFF : UiTheme.TEXT_SECONDARY, true);
		regions.add(new ClickRegion(t2X, y, t2W, tabH, () -> activeTab = TopTab.PROFILES));

		// Right-side Account switcher pill & Quit button
		String userName = minecraft.getUser().getName();
		int accW = Math.max(88, font.width(userName) + 26);
		int quitW = 54;
		int quitX = x + w - quitW;
		int accX = quitX - accW - 6;

		boolean accHov = UiDraw.isHovered(mx, my, accX, y, accW, tabH);
		UiDraw.card(g, accX, y, accW, tabH, 6, accHov ? UiTheme.CARD_HOVER : UiTheme.CARD_BG, UiTheme.BORDER_STRONG);
		g.fill(accX + 6, y + 7, accX + 16, y + 17, UiTheme.PURPLE);
		g.drawString(font, userName, accX + 21, y + 8, UiTheme.TEXT_PRIMARY, false);
		regions.add(new ClickRegion(accX, y, accW, tabH, () -> minecraft.setScreen(new AccountsScreen(this))));

		boolean quitHov = UiDraw.isHovered(mx, my, quitX, y, quitW, tabH);
		UiDraw.drawButton(g, font, quitX, y, quitW, tabH, "Quit", quitHov, UiTheme.CARD_BG, 0xFF3B1A22, quitHov ? UiTheme.RED : UiTheme.BORDER_SUBTLE, quitHov ? UiTheme.RED : UiTheme.TEXT_SECONDARY);
		regions.add(new ClickRegion(quitX, y, quitW, tabH, minecraft::stop));
	}

	private void renderHomeView(GuiGraphics g, Font font, int x, int y, int w, int h, int mx, int my) {
		int rightW = Math.min(185, Math.max(145, w / 3));
		int gap = 12;
		int mainW = w - rightW - gap;

		// ---- LEFT HERO BANNER ----
		int bottomStripH = 54;
		int heroH = Math.max(96, h - bottomStripH - 12);

		UiDraw.card(g, x, y, mainW, heroH, 8, UiTheme.CARD_BG, UiTheme.BORDER_SUBTLE);
		// Draw hero banner texture clipped cleanly inside card
		g.enableScissor(x + 2, y + 2, x + mainW - 2, y + heroH - 2);
		UiDraw.blitFull(g, UiTheme.HERO_BANNER, x + 1, y + 1, mainW - 2, heroH - 2, 1280, 720);
		// Subtle dark vignette at bottom for text legibility
		g.fill(x + 1, y + heroH - 42, x + mainW - 1, y + heroH - 1, 0x990A0B0E);
		g.disableScissor();
		UiDraw.outlineRounded(g, x, y, mainW, heroH, 8, UiTheme.BORDER_STRONG);

		// Centered Casual Client Logo
		int logoW = Math.min(260, mainW - 36);
		int logoH = (int) (logoW * (414.0 / 1024.0));
		int logoX = x + (mainW - logoW) / 2;
		int logoY = y + Math.max(8, (heroH - logoH) / 2 - 8);
		UiDraw.blitFull(g, UiTheme.LOGO, logoX, logoY, logoW, logoH, 1024, 414);

		// Bottom floating username + profile pill inside hero
		String playerName = minecraft.getUser().getName();
		int pillW = Math.max(110, font.width(playerName) + 28);
		int pillX = x + (mainW - pillW) / 2;
		int pillY = y + heroH - 24;
		UiDraw.card(g, pillX, pillY, pillW, 18, 6, 0xE6101216, UiTheme.BORDER_STRONG);
		g.fill(pillX + 6, pillY + 5, pillX + 14, pillY + 13, UiTheme.ORANGE);
		g.drawString(font, playerName, pillX + 19, pillY + 5, UiTheme.TEXT_PRIMARY, false);
		regions.add(new ClickRegion(pillX, pillY, pillW, 18, () -> minecraft.setScreen(new AccountsScreen(this))));

		// ---- BOTTOM QUICK LAUNCH BAR (like Dawn "Last Played Profiles") ----
		int barY = y + heroH + 10;
		g.drawString(font, "Quick Launch", x + 2, barY - 9, UiTheme.TEXT_SECONDARY, false);
		UiDraw.card(g, x, barY, mainW, bottomStripH, 8, UiTheme.CARD_BG, UiTheme.BORDER_SUBTLE);

		// Mini icon badge
		UiDraw.fillRounded(g, x + 10, barY + 11, 32, 32, 6, UiTheme.ORANGE_GLOW);
		UiDraw.outlineRounded(g, x + 10, barY + 11, 32, 32, 6, UiTheme.ORANGE);
		g.drawString(font, "CC", x + 20, barY + 23, UiTheme.ORANGE_BRIGHT, true);

		g.drawString(font, "Casual Client 1.21.11", x + 50, barY + 15, UiTheme.TEXT_PRIMARY, true);
		g.drawString(font, "Fabric • Building Edition", x + 50, barY + 28, UiTheme.TEXT_MUTED, false);

		int gearW = 28;
		int playW = 82;
		int mpW = 80;
		int gearX = x + mainW - gearW - 10;
		int playX = gearX - playW - 6;
		int mpX = playX - mpW - 6;
		int btnY = barY + 14;
		int btnH = 26;

		boolean mpHov = UiDraw.isHovered(mx, my, mpX, btnY, mpW, btnH);
		if (mpX > x + 135) {
			UiDraw.drawButton(g, font, mpX, btnY, mpW, btnH, "Multiplayer", mpHov, UiTheme.CARD_ELEVATED, UiTheme.CARD_HOVER, UiTheme.BORDER_STRONG, UiTheme.TEXT_PRIMARY);
			regions.add(new ClickRegion(mpX, btnY, mpW, btnH, () -> minecraft.setScreen(new JoinMultiplayerScreen(this))));
		}

		boolean playHov = UiDraw.isHovered(mx, my, playX, btnY, playW, btnH);
		UiDraw.drawGreenPlayButton(g, font, playX, btnY, playW, btnH, "Play", playHov);
		regions.add(new ClickRegion(playX, btnY, playW, btnH, () -> minecraft.setScreen(new SelectWorldScreen(this))));

		boolean gearHov = UiDraw.isHovered(mx, my, gearX, btnY, gearW, btnH);
		UiDraw.drawButton(g, font, gearX, btnY, gearW, btnH, "⚙", gearHov, UiTheme.CARD_ELEVATED, UiTheme.CARD_HOVER, UiTheme.BORDER_STRONG, UiTheme.TEXT_PRIMARY);
		regions.add(new ClickRegion(gearX, btnY, gearW, btnH, () -> minecraft.setScreen(new CasualHubScreen(this))));

		// ---- RIGHT SIDEBAR CARDS (like Dawn "Latest News") ----
		int rx = x + mainW + gap;
		ClientConfig cfg = ClientConfig.get();
		g.drawString(font, "● Client Modules", rx + 2, y, UiTheme.ORANGE_BRIGHT, false);

		int cardY = y + 14;
		int cardH = Math.max(46, (h - 76) / 3);

		drawFeatureCard(g, font, rx, cardY, rightW, cardH,
			cfg.fullbrightEnabled ? "ON" : "OFF",
			cfg.fullbrightEnabled ? UiTheme.GREEN : UiTheme.TEXT_MUTED,
			"Fullbright",
			"Toggle maximum cave light [G]",
			mx, my,
			() -> { cfg.fullbrightEnabled = !cfg.fullbrightEnabled; ClientConfig.save(); });
		cardY += cardH + 6;

		drawFeatureCard(g, font, rx, cardY, rightW, cardH,
			"NEW", UiTheme.ORANGE,
			"Block Counts HUD",
			"Inventory totals & palette [K]",
			mx, my,
			() -> { cfg.blockCountsEnabled = !cfg.blockCountsEnabled; ClientConfig.save(); });
		cardY += cardH + 6;

		drawFeatureCard(g, font, rx, cardY, rightW, cardH,
			WaypointManager.getAll().size() + " PTS", UiTheme.PURPLE,
			"Waypoints & Locator",
			"Manage build markers [M]",
			mx, my,
			() -> minecraft.setScreen(new WaypointsScreen(this)));

		// Blue bottom action card (matching Aternos accent slot)
		int blueY = y + h - 48;
		int blueH = 48;
		boolean bHov = UiDraw.isHovered(mx, my, rx, blueY, rightW, blueH);
		UiDraw.card(g, rx, blueY, rightW, blueH, 8, bHov ? 0xFF3170F2 : UiTheme.BLUE_CARD, 0xFF60A5FA);
		String bt = "OFFLINE PROFILES";
		g.drawString(font, bt, rx + (rightW - font.width(bt)) / 2, blueY + 12, 0xFFFFFFFF, true);
		String bs = "Switch username for LAN / local";
		g.drawString(font, bs, rx + (rightW - font.width(bs)) / 2, blueY + 26, 0xFFE0F2FE, false);
		regions.add(new ClickRegion(rx, blueY, rightW, blueH, () -> minecraft.setScreen(new AccountsScreen(this))));
	}

	private void drawFeatureCard(GuiGraphics g, Font font, int x, int y, int w, int h, String badge, int badgeCol, String title, String desc, int mx, int my, Runnable action) {
		boolean hov = UiDraw.isHovered(mx, my, x, y, w, h);
		UiDraw.card(g, x, y, w, h, 8, hov ? UiTheme.CARD_HOVER : UiTheme.CARD_BG, hov ? UiTheme.ORANGE : UiTheme.BORDER_SUBTLE);
		UiDraw.drawPill(g, font, x + 8, y + 7, badge, (badgeCol & 0x00FFFFFF) | 0x33000000, badgeCol);
		g.drawString(font, title, x + 8, y + 23, UiTheme.TEXT_PRIMARY, true);
		if (h >= 46) {
			g.drawString(font, desc, x + 8, y + 34, UiTheme.TEXT_MUTED, false);
		}
		regions.add(new ClickRegion(x, y, w, h, action));
	}

	// ---- PROFILES / SHORTCUTS GRID (matches second Dawn screenshot) ----
	private void renderProfilesView(GuiGraphics g, Font font, int x, int y, int w, int h, int mx, int my) {
		g.drawString(font, "Building Client Profiles", x + 2, y + 2, UiTheme.TEXT_PRIMARY, true);
		String[] titles = { "Singleplayer Worlds", "Multiplayer Servers", "Waypoints Manager", "Modules & HUD", "Offline Accounts", "Vanilla Options" };
		String[] tags = { "Fabric 1.21.11", "Online / Offline", WaypointManager.getAll().size() + " saved", "Fullbright / HUD", minecraft.getUser().getName(), "Video / Keys" };
		int[] accents = { UiTheme.GREEN, UiTheme.BLUE_CARD, UiTheme.PURPLE, UiTheme.ORANGE, UiTheme.ORANGE_BRIGHT, UiTheme.TEXT_SECONDARY };
		Runnable[] actions = {
			() -> minecraft.setScreen(new SelectWorldScreen(this)),
			() -> minecraft.setScreen(new JoinMultiplayerScreen(this)),
			() -> minecraft.setScreen(new WaypointsScreen(this)),
			() -> minecraft.setScreen(new CasualHubScreen(this)),
			() -> minecraft.setScreen(new AccountsScreen(this)),
			() -> minecraft.setScreen(new OptionsScreen(this, minecraft.options))
		};

		int cols = 3;
		int gap = 10;
		int cardW = (w - gap * (cols - 1)) / cols;
		int cardH = Math.max(82, (h - 34) / 2);

		for (int i = 0; i < titles.length; i++) {
			int col = i % cols;
			int row = i / cols;
			int cx = x + col * (cardW + gap);
			int cy = y + 20 + row * (cardH + gap);

			boolean hov = UiDraw.isHovered(mx, my, cx, cy, cardW, cardH);
			UiDraw.card(g, cx, cy, cardW, cardH, 8, hov ? UiTheme.CARD_HOVER : UiTheme.CARD_BG, hov ? accents[i] : UiTheme.BORDER_SUBTLE);
			// Banner header strip
			UiDraw.fillRounded(g, cx + 4, cy + 4, cardW - 8, 28, 6, (accents[i] & 0x00FFFFFF) | 0x33000000);
			g.drawString(font, titles[i], cx + 10, cy + 38, UiTheme.TEXT_PRIMARY, true);
			g.drawString(font, tags[i], cx + 10, cy + 50, UiTheme.TEXT_MUTED, false);

			int btnW = cardW - 20;
			int btnH = 20;
			int bx = cx + 10;
			int by = cy + cardH - btnH - 8;
			boolean bHov = UiDraw.isHovered(mx, my, bx, by, btnW, btnH);
			UiDraw.drawGreenPlayButton(g, font, bx, by, btnW, btnH, "Open", bHov);
			regions.add(new ClickRegion(bx, by, btnW, btnH, actions[i]));
		}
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
}
