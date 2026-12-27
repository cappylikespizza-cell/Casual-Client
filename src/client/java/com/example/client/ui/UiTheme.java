package com.example.client.ui;

import net.minecraft.resources.Identifier;

/**
 * Dawn Client inspired dark obsidian palette with orange accents, emerald play buttons,
 * and Casual Client purple highlights. All colors are ARGB.
 */
public final class UiTheme {
	private UiTheme() {}

	// Brand assets (1.21.11 uses Identifier)
	public static final Identifier LOGO = Identifier.fromNamespaceAndPath("casual-client", "textures/gui/casual_logo.png");
	public static final Identifier HERO_BANNER = Identifier.fromNamespaceAndPath("casual-client", "textures/gui/hero_banner.png");
	public static final Identifier LOADING_BG = Identifier.fromNamespaceAndPath("casual-client", "textures/gui/loading_bg.png");

	// Backgrounds & surfaces
	public static final int BG_DARK = 0xFF0C0D10;
	public static final int SIDEBAR_BG = 0xFF101216;
	public static final int CARD_BG = 0xFF17191F;
	public static final int CARD_BG_TRANSLUCENT = 0xD814161C;
	public static final int CARD_ELEVATED = 0xFF1F222A;
	public static final int CARD_HOVER = 0xFF262A34;

	// Borders
	public static final int BORDER_SUBTLE = 0xFF2A2E38;
	public static final int BORDER_STRONG = 0xFF3A404D;

	// Accents
	public static final int ORANGE = 0xFFE87822;
	public static final int ORANGE_BRIGHT = 0xFFF59342;
	public static final int ORANGE_DARK = 0xFFB85412;
	public static final int ORANGE_GLOW = 0x33E87822;

	public static final int GREEN = 0xFF22C55E;
	public static final int GREEN_HOVER = 0xFF34D36E;
	public static final int GREEN_DARK = 0xFF15803D;

	public static final int PURPLE = 0xFFA855F7;
	public static final int PURPLE_BRIGHT = 0xFFD946EF;
	public static final int BLUE_CARD = 0xFF2563EB;
	public static final int RED = 0xFFF43F5E;
	public static final int GOLD = 0xFFFACC15;

	// Text
	public static final int TEXT_PRIMARY = 0xFFF8FAFC;
	public static final int TEXT_SECONDARY = 0xFF9CA3AF;
	public static final int TEXT_MUTED = 0xFF6B7280;
}
