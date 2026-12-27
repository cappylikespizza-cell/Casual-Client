package com.example.client.ui;

import com.example.client.config.Waypoint;
import com.example.client.config.WaypointManager;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Dawn-styled Waypoints Manager for creating, toggling, coloring, and deleting build waypoints.
 */
public class WaypointsScreen extends Screen {
	private final Screen parent;
	private EditBox nameBox;
	private final List<ClickRegion> regions = new ArrayList<>();
	private int scrollOffset = 0;

	private record ClickRegion(int x, int y, int w, int h, Runnable action) {
		boolean contains(double mx, double my) {
			return mx >= x && mx <= x + w && my >= y && my <= y + h;
		}
	}

	public WaypointsScreen(Screen parent) {
		super(Component.literal("Waypoints"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		int panelW = Math.min(460, width - 32);
		int panelH = Math.min(280, height - 28);
		int px = (width - panelW) / 2;
		int py = (height - panelH) / 2;

		this.nameBox = new EditBox(this.font, px + 14, py + 34, panelW - 148, 20, Component.literal("Waypoint Name"));
		this.nameBox.setMaxLength(32);
		this.nameBox.setHint(Component.literal("Base, Quarry, Nether Hub..."));
		this.addRenderableWidget(this.nameBox);
	}

	@Override
	public void render(GuiGraphics g, int mx, int my, float partialTick) {
		regions.clear();
		Font font = this.font;
		g.fill(0, 0, width, height, 0xCC090A0D);

		int panelW = Math.min(460, width - 32);
		int panelH = Math.min(280, height - 28);
		int px = (width - panelW) / 2;
		int py = (height - panelH) / 2;

		UiDraw.card(g, px, py, panelW, panelH, 10, UiTheme.CARD_BG, UiTheme.BORDER_STRONG);
		UiDraw.drawHorizontalGradient(g, px + 10, py + 1, panelW - 20, 2, UiTheme.PURPLE, UiTheme.ORANGE);
		g.drawString(font, "Waypoints Manager", px + 14, py + 12, UiTheme.TEXT_PRIMARY, true);

		int closeX = px + panelW - 58, closeY = py + 8;
		boolean cHov = UiDraw.isHovered(mx, my, closeX, closeY, 46, 18);
		UiDraw.drawButton(g, font, closeX, closeY, 46, 18, "Done", cHov, UiTheme.CARD_ELEVATED, UiTheme.CARD_HOVER, UiTheme.BORDER_STRONG, UiTheme.TEXT_PRIMARY);
		regions.add(new ClickRegion(closeX, closeY, 46, 18, () -> minecraft.setScreen(parent)));

		// Add current position button
		int addX = px + panelW - 126, addY = py + 34, addW = 112, addH = 20;
		boolean aHov = UiDraw.isHovered(mx, my, addX, addY, addW, addH);
		UiDraw.drawGreenPlayButton(g, font, addX, addY, addW, addH, "Add Here", aHov);
		regions.add(new ClickRegion(addX, addY, addW, addH, this::addWaypointHere));

		// Render EditBox widget
		super.render(g, mx, my, partialTick);

		// List waypoints
		List<Waypoint> wps = WaypointManager.getAll();
		int listY = py + 62;
		int listH = panelH - 72;
		int rowH = 28;
		int maxVisible = Math.max(1, listH / (rowH + 4));

		if (wps.isEmpty()) {
			String empty = "No waypoints saved yet. Enter a name and click 'Add Here'.";
			g.drawString(font, empty, px + (panelW - font.width(empty)) / 2, listY + 30, UiTheme.TEXT_MUTED, false);
			return;
		}

		if (scrollOffset > Math.max(0, wps.size() - maxVisible)) {
			scrollOffset = Math.max(0, wps.size() - maxVisible);
		}

		for (int i = 0; i < maxVisible && (i + scrollOffset) < wps.size(); i++) {
			Waypoint wp = wps.get(i + scrollOffset);
			int ry = listY + i * (rowH + 4);
			UiDraw.card(g, px + 14, ry, panelW - 28, rowH, 6, UiTheme.CARD_ELEVATED, wp.visible ? UiTheme.BORDER_STRONG : UiTheme.BORDER_SUBTLE);

			// Color swatch (click to cycle color)
			int swX = px + 22, swY = ry + 7;
			UiDraw.fillRounded(g, swX, swY, 14, 14, 4, wp.color);
			regions.add(new ClickRegion(swX, swY, 14, 14, () -> {
				wp.cycleColor();
				WaypointManager.save();
			}));

			// Name & coords
			String dimShort = wp.dimension.replace("minecraft:", "");
			g.drawString(font, wp.name, swX + 20, ry + 5, wp.visible ? UiTheme.TEXT_PRIMARY : UiTheme.TEXT_MUTED, true);
			g.drawString(font, wp.x + ", " + wp.y + ", " + wp.z + " • " + dimShort, swX + 20, ry + 16, UiTheme.TEXT_MUTED, false);

			// Delete button
			int delX = px + panelW - 44;
			boolean dHov = UiDraw.isHovered(mx, my, delX, ry + 5, 22, 18);
			UiDraw.drawButton(g, font, delX, ry + 5, 22, 18, "✕", dHov, UiTheme.CARD_BG, 0xFF4C1D24, dHov ? UiTheme.RED : UiTheme.BORDER_SUBTLE, dHov ? UiTheme.RED : UiTheme.TEXT_SECONDARY);
			regions.add(new ClickRegion(delX, ry + 5, 22, 18, () -> WaypointManager.remove(wp.id)));

			// Visibility toggle button
			int visX = delX - 48;
			boolean vHov = UiDraw.isHovered(mx, my, visX, ry + 5, 42, 18);
			UiDraw.drawButton(g, font, visX, ry + 5, 42, 18, wp.visible ? "SHOW" : "HIDE", vHov,
				wp.visible ? 0x3322C55E : UiTheme.CARD_BG, UiTheme.CARD_HOVER,
				wp.visible ? UiTheme.GREEN : UiTheme.BORDER_SUBTLE,
				wp.visible ? UiTheme.GREEN : UiTheme.TEXT_MUTED);
			regions.add(new ClickRegion(visX, ry + 5, 42, 18, () -> {
				wp.visible = !wp.visible;
				WaypointManager.save();
			}));
		}
	}

	private void addWaypointHere() {
		String name = nameBox.getValue().trim();
		if (name.isEmpty()) name = "Build #" + (WaypointManager.getAll().size() + 1);
		if (minecraft.player != null && minecraft.level != null) {
			BlockPos pos = minecraft.player.blockPosition();
			String dim = minecraft.level.dimension().identifier().toString();
			int color = Waypoint.PALETTE[WaypointManager.getAll().size() % Waypoint.PALETTE.length];
			WaypointManager.add(new Waypoint(name, dim, pos.getX(), pos.getY(), pos.getZ(), color));
		} else {
			int color = Waypoint.PALETTE[WaypointManager.getAll().size() % Waypoint.PALETTE.length];
			WaypointManager.add(new Waypoint(name, "minecraft:overworld", 0, 64, 0, color));
		}
		nameBox.setValue("");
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
	public boolean mouseScrolled(double mx, double my, double horiz, double vert) {
		if (vert < 0) scrollOffset++;
		else if (vert > 0 && scrollOffset > 0) scrollOffset--;
		return true;
	}

	@Override
	public void onClose() {
		minecraft.setScreen(parent);
	}
}
