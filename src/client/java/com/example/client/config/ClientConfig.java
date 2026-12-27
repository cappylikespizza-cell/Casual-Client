package com.example.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Persistent configuration for Casual Client saved at config/casual-client/config.json.
 */
public class ClientConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path CONFIG_DIR = FabricLoader.getInstance().getConfigDir().resolve("casual-client");
	private static final Path CONFIG_FILE = CONFIG_DIR.resolve("config.json");

	public enum HudCorner {
		TOP_RIGHT("Top Right"),
		TOP_LEFT("Top Left"),
		BOTTOM_RIGHT("Bottom Right"),
		BOTTOM_LEFT("Bottom Left");

		public final String label;

		HudCorner(String label) {
			this.label = label;
		}

		public HudCorner next() {
			HudCorner[] values = values();
			return values[(ordinal() + 1) % values.length];
		}
	}

	public boolean fullbrightEnabled = true;
	public double fullbrightStrength = 15.0;

	public boolean blockCountsEnabled = true;
	public HudCorner blockCountsCorner = HudCorner.TOP_RIGHT;
	public boolean blockCountsShowPalette = true;
	public boolean blockCountsShowSessionStats = true;

	public boolean waypointsEnabled = true;
	public int waypointMaxDistance = 2000;
	public boolean waypointShowOffscreenArrows = true;

	public boolean locatorBarEnabled = true;
	public boolean locatorBarShowCoords = true;
	public boolean locatorBarShowWaypoints = true;
	public boolean locatorBarShowPlayers = true;

	public boolean customTitleScreenEnabled = true;
	public boolean customLoadingScreenEnabled = true;

	public String lastOfflineUsername = "";
	public List<String> offlineProfiles = new ArrayList<>();

	private static ClientConfig INSTANCE = new ClientConfig();

	public static ClientConfig get() {
		return INSTANCE;
	}

	public static void load() {
		try {
			Files.createDirectories(CONFIG_DIR);
			if (Files.exists(CONFIG_FILE)) {
				try (Reader reader = Files.newBufferedReader(CONFIG_FILE)) {
					ClientConfig loaded = GSON.fromJson(reader, ClientConfig.class);
					if (loaded != null) {
						if (loaded.offlineProfiles == null) loaded.offlineProfiles = new ArrayList<>();
						if (loaded.blockCountsCorner == null) loaded.blockCountsCorner = HudCorner.TOP_RIGHT;
						if (loaded.lastOfflineUsername == null) loaded.lastOfflineUsername = "";
						INSTANCE = loaded;
						return;
					}
				}
			}
		} catch (IOException | RuntimeException e) {
			System.err.println("[CasualClient] Failed to load config: " + e.getMessage());
		}
		INSTANCE = new ClientConfig();
		save();
	}

	public static void save() {
		try {
			Files.createDirectories(CONFIG_DIR);
			try (Writer writer = Files.newBufferedWriter(CONFIG_FILE)) {
				GSON.toJson(INSTANCE, writer);
			}
		} catch (IOException e) {
			System.err.println("[CasualClient] Failed to save config: " + e.getMessage());
		}
	}

	public void addOfflineProfile(String username) {
		if (username == null || username.isBlank()) return;
		String clean = username.trim();
		offlineProfiles.removeIf(p -> p.equalsIgnoreCase(clean));
		offlineProfiles.add(0, clean);
		if (offlineProfiles.size() > 12) {
			offlineProfiles = new ArrayList<>(offlineProfiles.subList(0, 12));
		}
		lastOfflineUsername = clean;
		save();
	}

	public void removeOfflineProfile(String username) {
		offlineProfiles.removeIf(p -> p.equalsIgnoreCase(username));
		if (lastOfflineUsername.equalsIgnoreCase(username)) {
			lastOfflineUsername = "";
		}
		save();
	}
}
