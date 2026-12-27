package com.example.client.ui;

import com.example.client.config.ClientConfig;
import com.example.client.util.OfflineAuthHelper;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Offline / Cracked profile switcher for singleplayer and offline-mode (online-mode=false) servers.
 */
public class AccountsScreen extends Screen {
	private final Screen parent;
	private EditBox nameBox;
	private String statusText = "";
	private int statusColor = UiTheme.TEXT_MUTED;
	private final List<ClickRegion> regions = new ArrayList<>();

	private record ClickRegion(int x, int y, int w, int h, Runnable action) {
		boolean contains(double mx, double my) {
			return mx >= x && mx <= x + w && my >= y && my <= y + h;
		}
	}

	public AccountsScreen(Screen parent) {
		super(Component.literal("Offline Accounts"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		int panelW = Math.min(400, width - 32);
		int panelH = Math.min(250, height - 32);
		int px = (width - panelW) / 2;
		int py = (height - panelH) / 2;

		this.nameBox = new EditBox(this.font, px + 14, py + 48, panelW - 122, 20, Component.literal("Offline Username"));
		this.nameBox.setMaxLength(16);
		this.nameBox.setHint(Component.literal("Enter username (3-16 chars)"));
		this.addRenderableWidget(this.nameBox);
	}

	@Override
	public void render(GuiGraphics g, int mx, int my, float partialTick) {
		regions.clear();
		Font font = this.font;
		g.fill(0, 0, width, height, 0xCC090A0D);

		int panelW = Math.min(400, width - 32);
		int panelH = Math.min(250, height - 32);
		int px = (width - panelW) / 2;
		int py = (height - panelH) / 2;

		UiDraw.card(g, px, py, panelW, panelH, 10, UiTheme.CARD_BG, UiTheme.BORDER_STRONG);
		UiDraw.drawHorizontalGradient(g, px + 10, py + 1, panelW - 20, 2, UiTheme.BLUE_CARD, UiTheme.ORANGE);
		g.drawString(font, "Offline / Cracked Profile Switcher", px + 14, py + 12, UiTheme.TEXT_PRIMARY, true);
		g.drawString(font, "Active: " + minecraft.getUser().getName(), px + 14, py + 28, UiTheme.GREEN, false);

		int closeX = px + panelW - 58, closeY = py + 8;
		boolean cHov = UiDraw.isHovered(mx, my, closeX, closeY, 46, 18);
		UiDraw.drawButton(g, font, closeX, closeY, 46, 18, "Done", cHov, UiTheme.CARD_ELEVATED, UiTheme.CARD_HOVER, UiTheme.BORDER_STRONG, UiTheme.TEXT_PRIMARY);
		regions.add(new ClickRegion(closeX, closeY, 46, 18, () -> minecraft.setScreen(parent)));

		int swX = px + panelW - 100, swY = py + 48, swW = 86, swH = 20;
		boolean sHov = UiDraw.isHovered(mx, my, swX, swY, swW, swH);
		UiDraw.drawGreenPlayButton(g, font, swX, swY, swW, swH, "Switch", sHov);
		regions.add(new ClickRegion(swX, swY, swW, swH, this::switchTyped));

		super.render(g, mx, my, partialTick);

		if (!statusText.isEmpty()) {
			g.drawString(font, statusText, px + 14, py + 72, statusColor, false);
		} else {
			g.drawString(font, "For singleplayer & offline-mode (online-mode=false) servers.", px + 14, py + 72, UiTheme.TEXT_MUTED, false);
		}

		// Saved profiles list
		List<String> profiles = ClientConfig.get().offlineProfiles;
		int listY = py + 90;
		g.drawString(font, "Saved Offline Profiles", px + 14, listY - 10, UiTheme.TEXT_SECONDARY, false);

		if (profiles.isEmpty()) {
			g.drawString(font, "No saved profiles yet.", px + 14, listY + 12, UiTheme.TEXT_MUTED, false);
			return;
		}

		for (int i = 0; i < Math.min(5, profiles.size()); i++) {
			String name = profiles.get(i);
			int ry = listY + i * 28;
			boolean isCurrent = name.equalsIgnoreCase(minecraft.getUser().getName());
			UiDraw.card(g, px + 14, ry, panelW - 28, 24, 6, UiTheme.CARD_ELEVATED, isCurrent ? UiTheme.GREEN : UiTheme.BORDER_SUBTLE);
			g.fill(px + 22, ry + 7, px + 32, ry + 17, isCurrent ? UiTheme.GREEN : UiTheme.PURPLE);
			g.drawString(font, name, px + 38, ry + 8, UiTheme.TEXT_PRIMARY, true);

			int delX = px + panelW - 42;
			boolean dHov = UiDraw.isHovered(mx, my, delX, ry + 4, 20, 16);
			UiDraw.drawButton(g, font, delX, ry + 4, 20, 16, "✕", dHov, UiTheme.CARD_BG, 0xFF4C1D24, dHov ? UiTheme.RED : UiTheme.BORDER_SUBTLE, UiTheme.TEXT_SECONDARY);
			regions.add(new ClickRegion(delX, ry + 4, 20, 16, () -> ClientConfig.get().removeOfflineProfile(name)));

			int useX = delX - 54;
			boolean uHov = UiDraw.isHovered(mx, my, useX, ry + 4, 48, 16);
			UiDraw.drawButton(g, font, useX, ry + 4, 48, 16, isCurrent ? "Active" : "Use", uHov,
				isCurrent ? 0x3322C55E : UiTheme.CARD_BG, UiTheme.CARD_HOVER,
				isCurrent ? UiTheme.GREEN : UiTheme.BORDER_STRONG,
				isCurrent ? UiTheme.GREEN : UiTheme.TEXT_PRIMARY);
			regions.add(new ClickRegion(useX, ry + 4, 48, 16, () -> applyProfile(name)));
		}
	}

	private void switchTyped() {
		String typed = nameBox.getValue().trim();
		applyProfile(typed);
	}

	private void applyProfile(String name) {
		if (OfflineAuthHelper.applyOfflineProfile(name)) {
			statusText = "Switched to offline profile: " + name;
			statusColor = UiTheme.GREEN;
			nameBox.setValue("");
		} else {
			statusText = "Invalid username (use 3-16 letters, numbers, or _).";
			statusColor = UiTheme.RED;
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

	@Override
	public void onClose() {
		minecraft.setScreen(parent);
	}
}
