package com.example.client.util;

import com.example.client.config.ClientConfig;
import com.example.client.mixin.MinecraftAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.User;

import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.UUID;

/**
 * Offline / cracked-mode profile switcher for singleplayer and offline-mode (online-mode=false) servers.
 * Uses the standard Minecraft offline UUID formula: UUID.nameUUIDFromBytes("OfflinePlayer:<name>").
 */
public final class OfflineAuthHelper {
	private OfflineAuthHelper() {}

	public static boolean isValidUsername(String name) {
		if (name == null) return false;
		String trimmed = name.trim();
		if (trimmed.length() < 3 || trimmed.length() > 16) return false;
		for (int i = 0; i < trimmed.length(); i++) {
			char c = trimmed.charAt(i);
			boolean ok = (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || c == '_';
			if (!ok) return false;
		}
		return true;
	}

	public static UUID offlineUuid(String username) {
		return UUID.nameUUIDFromBytes(("OfflinePlayer:" + username).getBytes(StandardCharsets.UTF_8));
	}

	public static boolean applyOfflineProfile(String username) {
		if (!isValidUsername(username)) return false;
		String clean = username.trim();
		Minecraft mc = Minecraft.getInstance();
		UUID uuid = offlineUuid(clean);

		User offlineUser = new User(
			clean,
			uuid,
			"0",
			Optional.empty(),
			Optional.empty()
		);
		((MinecraftAccessor) mc).casual$setUser(offlineUser);
		ClientConfig.get().addOfflineProfile(clean);
		return true;
	}
}
