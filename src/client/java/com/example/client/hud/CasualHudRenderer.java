package com.example.client.hud;

import com.example.client.config.ClientConfig;
import com.example.client.config.Waypoint;
import com.example.client.config.WaypointManager;
import com.example.client.ui.UiDraw;
import com.example.client.ui.UiTheme;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.List;

/**
 * Renders all Casual Client in-game HUD overlays:
 * - Enhanced Dawn-styled Locator Bar (compass + waypoints + players + XYZ)
 * - Block Counts HUD (held item total, stack breakdown, session stats, builder palette)
 * - 2D Projected 3D Waypoints with off-screen edge arrows
 * - Sleek toggle toast pill
 */
public final class CasualHudRenderer {
	private CasualHudRenderer() {}

	private static String toastMessage = "";
	private static int toastColor = UiTheme.ORANGE;
	private static long toastExpireMs = 0L;

	public static void showToast(String message, int accentColor) {
		toastMessage = message;
		toastColor = accentColor;
		toastExpireMs = System.currentTimeMillis() + 2000L;
	}

	public static void render(GuiGraphics g, DeltaTracker deltaTracker) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.level == null || mc.options.hideGui) return;
		ClientConfig cfg = ClientConfig.get();
		Font font = mc.font;
		int sw = g.guiWidth();
		int sh = g.guiHeight();

		if (cfg.waypointsEnabled) {
			renderWaypoints(g, mc, font, sw, sh);
		}
		if (cfg.locatorBarEnabled) {
			renderLocatorBar(g, mc, font, sw);
		}
		if (cfg.blockCountsEnabled) {
			renderBlockCounts(g, font, cfg, sw, sh);
		}
		renderToast(g, font, sw, sh);
	}

	private static String currentDimension(Minecraft mc) {
		return mc.level.dimension().identifier().toString();
	}

	// ---------------- ENHANCED LOCATOR BAR ----------------
	private static void renderLocatorBar(GuiGraphics g, Minecraft mc, Font font, int sw) {
		ClientConfig cfg = ClientConfig.get();
		int barW = Math.min(260, sw - 40);
		int barH = 22;
		int x = (sw - barW) / 2;
		int y = 6;

		// Sleek glass rounded bar
		UiDraw.card(g, x, y, barW, barH, 6, 0xCC0F1116, UiTheme.BORDER_SUBTLE);
		// Subtle top accent shimmer
		UiDraw.drawHorizontalGradient(g, x + 6, y + 1, barW - 12, 1, UiTheme.ORANGE_GLOW, UiTheme.ORANGE);

		float yaw = Mth.wrapDegrees(mc.player.getYRot()); // 0 = S, 90 = W, 180 = N, -90 = E
		float centerAngle = yaw;
		float fovRange = 130.0f; // total degrees visible across bar
		int cx = x + barW / 2;

		// Cardinal ticks
		final String[] labels = { "S", "SW", "W", "NW", "N", "NE", "E", "SE" };
		final float[] angles = { 0f, 45f, 90f, 135f, 180f, -135f, -90f, -45f };

		g.enableScissor(x + 4, y + 2, x + barW - 4, y + barH - 2);
		for (int deg = -180; deg < 180; deg += 15) {
			float diff = Mth.wrapDegrees(deg - centerAngle);
			if (Math.abs(diff) <= fovRange / 2f) {
				int px = cx + Math.round((diff / (fovRange / 2f)) * (barW / 2f - 10));
				int tickH = (deg % 45 == 0) ? 5 : 3;
				g.fill(px, y + barH - tickH - 1, px + 1, y + barH - 1, 0x55FFFFFF);
			}
		}

		for (int i = 0; i < labels.length; i++) {
			float diff = Mth.wrapDegrees(angles[i] - centerAngle);
			if (Math.abs(diff) <= fovRange / 2f) {
				int px = cx + Math.round((diff / (fovRange / 2f)) * (barW / 2f - 12));
				boolean cardinal = labels[i].length() == 1;
				int col = labels[i].equals("N") ? UiTheme.ORANGE_BRIGHT : (cardinal ? UiTheme.TEXT_PRIMARY : UiTheme.TEXT_MUTED);
				int lw = font.width(labels[i]);
				g.drawString(font, labels[i], px - lw / 2, y + 5, col, false);
			}
		}

		// Waypoint pips on locator bar
		if (cfg.locatorBarShowWaypoints) {
			List<Waypoint> wps = WaypointManager.getForDimension(currentDimension(mc));
			double pxx = mc.player.getX();
			double pyy = mc.player.getY();
			double pzz = mc.player.getZ();
			for (Waypoint wp : wps) {
				double dx = (wp.x + 0.5) - pxx;
				double dz = (wp.z + 0.5) - pzz;
				double dist = wp.distanceTo(pxx, pyy, pzz);
				if (dist > cfg.waypointMaxDistance) continue;
				float targetYaw = (float) (Math.toDegrees(Math.atan2(-dx, dz)));
				float diff = Mth.wrapDegrees(targetYaw - centerAngle);
				if (Math.abs(diff) <= fovRange / 2f) {
					int px = cx + Math.round((diff / (fovRange / 2f)) * (barW / 2f - 12));
					g.fill(px - 2, y + barH - 7, px + 3, y + barH - 2, wp.color);
					g.fill(px - 1, y + barH - 8, px + 2, y + barH - 1, wp.color);
				}
			}
		}

		// Nearby multiplayer player pips
		if (cfg.locatorBarShowPlayers && mc.level.players().size() > 1) {
			double pxx = mc.player.getX();
			double pzz = mc.player.getZ();
			for (AbstractClientPlayer other : mc.level.players()) {
				if (other == mc.player) continue;
				double dx = other.getX() - pxx;
				double dz = other.getZ() - pzz;
				float targetYaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
				float diff = Mth.wrapDegrees(targetYaw - centerAngle);
				if (Math.abs(diff) <= fovRange / 2f) {
					int px = cx + Math.round((diff / (fovRange / 2f)) * (barW / 2f - 12));
					g.fill(px - 2, y + 3, px + 2, y + 7, UiTheme.GREEN);
				}
			}
		}
		g.disableScissor();

		// Center orange caret
		g.fill(cx - 1, y, cx + 1, y + 4, UiTheme.ORANGE);
		g.fill(cx - 2, y + barH - 2, cx + 2, y + barH, UiTheme.ORANGE);

		// Optional compact XYZ + facing pill right underneath
		if (cfg.locatorBarShowCoords) {
			BlockPos pos = mc.player.blockPosition();
			String facing = facingLabel(yaw);
			String info = String.format("%d, %d, %d  •  %s", pos.getX(), pos.getY(), pos.getZ(), facing);
			int iw = font.width(info) + 12;
			int ix = (sw - iw) / 2;
			int iy = y + barH + 3;
			UiDraw.fillRounded(g, ix, iy, iw, 13, 4, 0xBB101216);
			UiDraw.outlineRounded(g, ix, iy, iw, 13, 4, UiTheme.BORDER_SUBTLE);
			g.drawString(font, info, ix + 6, iy + 3, UiTheme.TEXT_SECONDARY, false);
		}
	}

	private static String facingLabel(float yaw) {
		float a = Mth.wrapDegrees(yaw);
		if (a >= -22.5f && a < 22.5f) return "S";
		if (a >= 22.5f && a < 67.5f) return "SW";
		if (a >= 67.5f && a < 112.5f) return "W";
		if (a >= 112.5f && a < 157.5f) return "NW";
		if (a >= -67.5f && a < -22.5f) return "SE";
		if (a >= -112.5f && a < -67.5f) return "E";
		if (a >= -157.5f && a < -112.5f) return "NE";
		return "N";
	}

	// ---------------- BLOCK COUNTS HUD ----------------
	private static void renderBlockCounts(GuiGraphics g, Font font, ClientConfig cfg, int sw, int sh) {
		ItemStack held = BlockStatsTracker.heldStack;
		int count = BlockStatsTracker.heldTotalCount;
		int cardW = 148;
		int cardH = 38;
		if (cfg.blockCountsShowSessionStats) cardH += 14;
		if (cfg.blockCountsShowPalette && !BlockStatsTracker.recentPalette.isEmpty()) cardH += 24;

		int x = switch (cfg.blockCountsCorner) {
			case TOP_RIGHT, BOTTOM_RIGHT -> sw - cardW - 8;
			case TOP_LEFT, BOTTOM_LEFT -> 8;
		};
		int y = switch (cfg.blockCountsCorner) {
			case TOP_RIGHT, TOP_LEFT -> 8;
			case BOTTOM_RIGHT, BOTTOM_LEFT -> sh - cardH - 34;
		};

		UiDraw.card(g, x, y, cardW, cardH, 6, 0xCC12141A, UiTheme.BORDER_SUBTLE);
		// Left orange strip accent
		g.fill(x + 1, y + 6, x + 3, y + cardH - 6, UiTheme.ORANGE);

		// Header / held item count
		int curY = y + 6;
		if (!held.isEmpty()) {
			g.renderItem(held, x + 8, curY);
			String name = held.getHoverName().getString();
			if (name.length() > 16) name = name.substring(0, 15) + "…";
			g.drawString(font, name, x + 28, curY + 1, UiTheme.TEXT_PRIMARY, false);
			int stacks = count / 64;
			int rem = count % 64;
			String breakdown = stacks > 0 ? String.format("%d  (%ds+%d)", count, stacks, rem) : String.valueOf(count);
			int countCol = count == 0 ? UiTheme.RED : (count < 16 ? UiTheme.ORANGE_BRIGHT : UiTheme.GREEN);
			g.drawString(font, breakdown, x + 28, curY + 12, countCol, false);
		} else {
			g.drawString(font, "Block Counter", x + 10, curY + 2, UiTheme.TEXT_PRIMARY, false);
			g.drawString(font, "Hold any block", x + 10, curY + 13, UiTheme.TEXT_MUTED, false);
		}
		curY += 27;

		// Session placed/broken stats
		if (cfg.blockCountsShowSessionStats) {
			g.fill(x + 8, curY - 1, x + cardW - 8, curY, 0x33FFFFFF);
			String stats = "▲ " + BlockStatsTracker.blocksPlaced + "   ▼ " + BlockStatsTracker.blocksBroken;
			g.drawString(font, "Session", x + 10, curY + 3, UiTheme.TEXT_MUTED, false);
			int swText = font.width(stats);
			g.drawString(font, stats, x + cardW - swText - 8, curY + 3, UiTheme.TEXT_SECONDARY, false);
			curY += 15;
		}

		// Recent 5-block builder palette
		if (cfg.blockCountsShowPalette && !BlockStatsTracker.recentPalette.isEmpty()) {
			g.fill(x + 8, curY - 1, x + cardW - 8, curY, 0x33FFFFFF);
			int slotX = x + 9;
			for (BlockStatsTracker.PaletteEntry entry : BlockStatsTracker.recentPalette) {
				g.renderItem(entry.sample(), slotX, curY + 2);
				String cStr = entry.count() >= 1000 ? (entry.count() / 1000) + "k" : String.valueOf(entry.count());
				int cCol = entry.count() == 0 ? UiTheme.RED : (entry.count() < 16 ? UiTheme.ORANGE_BRIGHT : UiTheme.TEXT_PRIMARY);
				g.drawString(font, cStr, slotX + 14 - font.width(cStr), curY + 12, cCol, true);
				slotX += 26;
			}
		}
	}

	// ---------------- 2D PROJECTED 3D WAYPOINTS ----------------
	private static void renderWaypoints(GuiGraphics g, Minecraft mc, Font font, int sw, int sh) {
		List<Waypoint> wps = WaypointManager.getForDimension(currentDimension(mc));
		if (wps.isEmpty()) return;

		Camera cam = mc.gameRenderer.getMainCamera();
		Vec3 camPos = cam.position();
		Quaternionf invRot = new Quaternionf(cam.rotation()).conjugate();
		double fovDeg = mc.options.fov().get();
		double focal = (sh / 2.0) / Math.tan(Math.toRadians(fovDeg / 2.0));
		int maxDist = ClientConfig.get().waypointMaxDistance;
		boolean arrows = ClientConfig.get().waypointShowOffscreenArrows;

		for (Waypoint wp : wps) {
			double dist = wp.distanceTo(camPos.x, camPos.y, camPos.z);
			if (dist > maxDist || dist < 1.5) continue;

			Vector3f rel = new Vector3f(
				(float) ((wp.x + 0.5) - camPos.x),
				(float) ((wp.y + 1.2) - camPos.y),
				(float) ((wp.z + 0.5) - camPos.z)
			);
			invRot.transform(rel);

			// In camera space, forward is -Z
			float forward = -rel.z;
			boolean behind = forward <= 0.1f;

			if (!behind) {
				int sx = (int) Math.round(sw / 2.0 + (rel.x / forward) * focal);
				int sy = (int) Math.round(sh / 2.0 - (rel.y / forward) * focal);
				if (sx >= 16 && sx <= sw - 16 && sy >= 16 && sy <= sh - 16) {
					drawWaypointMarker(g, font, sx, sy, wp, (int) Math.round(dist));
					continue;
				}
			}

			if (arrows) {
				float angle = (float) Math.atan2(rel.x, behind ? -Math.abs(forward) : forward);
				int margin = 18;
				int ex = angle >= 0 ? sw - margin : margin;
				int ey = Mth.clamp(sh / 2 + (int) Math.round(-rel.y * 8.0), 42, sh - 42);
				String arrow = angle >= 0 ? "▶" : "◀";
				UiDraw.fillRounded(g, ex - 10, ey - 7, 20, 14, 4, 0xCC12141A);
				UiDraw.outlineRounded(g, ex - 10, ey - 7, 20, 14, 4, wp.color);
				g.drawString(font, arrow, ex - font.width(arrow) / 2, ey - 4, wp.color, false);
			}
		}
	}

	private static void drawWaypointMarker(GuiGraphics g, Font font, int sx, int sy, Waypoint wp, int meters) {
		String text = wp.name + "  " + meters + "m";
		int tw = font.width(text);
		int bw = tw + 12;
		int bh = 14;
		int bx = sx - bw / 2;
		int by = sy - bh - 5;

		// Diamond beacon pip
		g.fill(sx - 3, sy - 3, sx + 3, sy + 3, wp.color);
		g.fill(sx - 1, sy - 4, sx + 1, sy + 4, wp.color);
		g.fill(sx - 4, sy - 1, sx + 4, sy + 1, wp.color);

		// Name + distance pill
		UiDraw.fillRounded(g, bx, by, bw, bh, 4, 0xCC0F1116);
		UiDraw.outlineRounded(g, bx, by, bw, bh, 4, wp.color);
		g.drawString(font, text, bx + 6, by + 3, UiTheme.TEXT_PRIMARY, false);
	}

	// ---------------- TOAST PILL ----------------
	private static void renderToast(GuiGraphics g, Font font, int sw, int sh) {
		long remaining = toastExpireMs - System.currentTimeMillis();
		if (remaining <= 0 || toastMessage.isEmpty()) return;
		int tw = font.width(toastMessage) + 18;
		int x = (sw - tw) / 2;
		int y = sh - 58;
		UiDraw.fillRounded(g, x, y, tw, 18, 6, 0xE6101216);
		UiDraw.outlineRounded(g, x, y, tw, 18, 6, toastColor);
		g.drawString(font, toastMessage, x + 9, y + 5, UiTheme.TEXT_PRIMARY, false);
	}
}
