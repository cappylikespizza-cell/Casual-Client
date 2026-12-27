package com.example.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Manages loading, saving, filtering, and mutating waypoints.
 */
public class WaypointManager {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path FILE = FabricLoader.getInstance()
		.getConfigDir()
		.resolve("casual-client")
		.resolve("waypoints.json");
	private static final Type LIST_TYPE = new TypeToken<ArrayList<Waypoint>>() {}.getType();

	private static List<Waypoint> WAYPOINTS = new ArrayList<>();

	public static List<Waypoint> getAll() {
		return WAYPOINTS;
	}

	public static List<Waypoint> getForDimension(String dimensionId) {
		List<Waypoint> result = new ArrayList<>();
		for (Waypoint wp : WAYPOINTS) {
			if (wp.visible && (dimensionId == null || wp.dimension.equals(dimensionId))) {
				result.add(wp);
			}
		}
		return result;
	}

	public static void add(Waypoint wp) {
		WAYPOINTS.add(wp);
		save();
	}

	public static void remove(String id) {
		WAYPOINTS.removeIf(w -> w.id.equals(id));
		save();
	}

	public static void load() {
		try {
			Files.createDirectories(FILE.getParent());
			if (Files.exists(FILE)) {
				try (Reader reader = Files.newBufferedReader(FILE)) {
					List<Waypoint> loaded = GSON.fromJson(reader, LIST_TYPE);
					if (loaded != null) {
						WAYPOINTS = loaded;
						return;
					}
				}
			}
		} catch (IOException | RuntimeException e) {
			System.err.println("[CasualClient] Failed to load waypoints: " + e.getMessage());
		}
		WAYPOINTS = new ArrayList<>();
		save();
	}

	public static void save() {
		try {
			Files.createDirectories(FILE.getParent());
			try (Writer writer = Files.newBufferedWriter(FILE)) {
				GSON.toJson(WAYPOINTS, writer);
			}
		} catch (IOException e) {
			System.err.println("[CasualClient] Failed to save waypoints: " + e.getMessage());
		}
	}
}
