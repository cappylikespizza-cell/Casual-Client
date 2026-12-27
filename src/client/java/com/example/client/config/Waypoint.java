package com.example.client.config;

import java.util.UUID;

/**
 * Represents a single saved building waypoint in a specific dimension.
 */
public class Waypoint {
	public String id;
	public String name;
	public String dimension;
	public int x;
	public int y;
	public int z;
	public int color; // ARGB
	public boolean visible;

	public static final int[] PALETTE = new int[] {
		0xFFE87822, // Dawn Orange
		0xFF22C55E, // Emerald Green
		0xFFA855F7, // Casual Purple
		0xFF38BDF8, // Sky Blue
		0xFFFACC15, // Gold
		0xFFF43F5E, // Rose Red
		0xFF14B8A6, // Teal
		0xFFFFFFFF  // White
	};

	public Waypoint() {
		this.id = UUID.randomUUID().toString();
		this.name = "Waypoint";
		this.dimension = "minecraft:overworld";
		this.color = PALETTE[0];
		this.visible = true;
	}

	public Waypoint(String name, String dimension, int x, int y, int z, int color) {
		this.id = UUID.randomUUID().toString();
		this.name = name;
		this.dimension = dimension;
		this.x = x;
		this.y = y;
		this.z = z;
		this.color = color | 0xFF000000;
		this.visible = true;
	}

	public void cycleColor() {
		for (int i = 0; i < PALETTE.length; i++) {
			if (PALETTE[i] == (this.color | 0xFF000000)) {
				this.color = PALETTE[(i + 1) % PALETTE.length];
				return;
			}
		}
		this.color = PALETTE[0];
	}

	public double distanceTo(double px, double py, double pz) {
		double dx = (this.x + 0.5) - px;
		double dy = (this.y + 0.5) - py;
		double dz = (this.z + 0.5) - pz;
		return Math.sqrt(dx * dx + dy * dy + dz * dz);
	}
}
