package com.example.client;

import com.example.client.config.ClientConfig;
import com.example.client.config.Waypoint;
import com.example.client.config.WaypointManager;
import com.example.client.hud.BlockStatsTracker;
import com.example.client.hud.CasualHudRenderer;
import com.example.client.ui.CasualHubScreen;
import com.example.client.ui.UiTheme;
import com.example.client.ui.WaypointsScreen;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

/**
 * Main client entrypoint for Casual Client (Minecraft 1.21.11 / Fabric).
 */
public class CasualClientClient implements ClientModInitializer {
	public static final String MOD_ID = "casual-client";

	private static KeyMapping openHubKey;
	private static KeyMapping toggleFullbrightKey;
	private static KeyMapping quickWaypointKey;
	private static KeyMapping openWaypointsKey;
	private static KeyMapping toggleBlockCountsKey;
	private static KeyMapping toggleLocatorBarKey;

	@Override
	public void onInitializeClient() {
		ClientConfig.load();
		WaypointManager.load();

		// Register keybindings
		KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "casual"));
		openHubKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
			"key.casual-client.hub", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));
		toggleFullbrightKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
			"key.casual-client.fullbright", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, category));
		quickWaypointKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
			"key.casual-client.quick_waypoint", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_B, category));
		openWaypointsKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
			"key.casual-client.waypoints", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_M, category));
		toggleBlockCountsKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
			"key.casual-client.block_counts", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, category));
		toggleLocatorBarKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
			"key.casual-client.locator_bar", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_L, category));

		// Register HUD overlay using 1.21.11 HudElementRegistry
		HudElementRegistry.attachElementAfter(
			VanillaHudElements.HOTBAR,
			Identifier.fromNamespaceAndPath(MOD_ID, "hud_overlay"),
			CasualHudRenderer::render
		);

		// Client tick loop for keybinds and block counter caching
		ClientTickEvents.END_CLIENT_TICK.register(mc -> {
			BlockStatsTracker.tick(mc);
			if (mc.player == null) return;

			while (openHubKey.consumeClick()) {
				mc.setScreen(new CasualHubScreen(mc.screen));
			}
			while (toggleFullbrightKey.consumeClick()) {
				ClientConfig cfg = ClientConfig.get();
				cfg.fullbrightEnabled = !cfg.fullbrightEnabled;
				ClientConfig.save();
				CasualHudRenderer.showToast(
					"Fullbright: " + (cfg.fullbrightEnabled ? "ON" : "OFF"),
					cfg.fullbrightEnabled ? UiTheme.GREEN : UiTheme.TEXT_MUTED
				);
			}
			while (quickWaypointKey.consumeClick()) {
				if (mc.level != null) {
					BlockPos pos = mc.player.blockPosition();
					String dim = mc.level.dimension().identifier().toString();
					String name = "Build #" + (WaypointManager.getAll().size() + 1);
					int color = Waypoint.PALETTE[WaypointManager.getAll().size() % Waypoint.PALETTE.length];
					WaypointManager.add(new Waypoint(name, dim, pos.getX(), pos.getY(), pos.getZ(), color));
					CasualHudRenderer.showToast("Saved Waypoint: " + name + " (" + pos.getX() + ", " + pos.getY() + ", " + pos.getZ() + ")", color);
				}
			}
			while (openWaypointsKey.consumeClick()) {
				mc.setScreen(new WaypointsScreen(mc.screen));
			}
			while (toggleBlockCountsKey.consumeClick()) {
				ClientConfig cfg = ClientConfig.get();
				cfg.blockCountsEnabled = !cfg.blockCountsEnabled;
				ClientConfig.save();
				CasualHudRenderer.showToast(
					"Block Counts HUD: " + (cfg.blockCountsEnabled ? "ON" : "OFF"),
					cfg.blockCountsEnabled ? UiTheme.ORANGE : UiTheme.TEXT_MUTED
				);
			}
			while (toggleLocatorBarKey.consumeClick()) {
				ClientConfig cfg = ClientConfig.get();
				cfg.locatorBarEnabled = !cfg.locatorBarEnabled;
				ClientConfig.save();
				CasualHudRenderer.showToast(
					"Locator Bar: " + (cfg.locatorBarEnabled ? "ON" : "OFF"),
					cfg.locatorBarEnabled ? UiTheme.PURPLE : UiTheme.TEXT_MUTED
				);
			}
		});
	}
}