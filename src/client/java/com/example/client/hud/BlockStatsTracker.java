package com.example.client.hud;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * Tracks builder session stats (blocks placed/broken), held block inventory count,
 * and a recent 5-block builder palette on tick so the HUD render path stays fast.
 */
public final class BlockStatsTracker {
	private BlockStatsTracker() {}

	public static int blocksPlaced = 0;
	public static int blocksBroken = 0;

	public static ItemStack heldStack = ItemStack.EMPTY;
	public static int heldTotalCount = 0;

	public static final List<PaletteEntry> recentPalette = new ArrayList<>();

	public record PaletteEntry(Item item, ItemStack sample, int count) {}

	private static final List<Item> recentItems = new ArrayList<>();

	public static void resetSession() {
		blocksPlaced = 0;
		blocksBroken = 0;
		recentItems.clear();
		recentPalette.clear();
	}

	public static void onBlockPlaced(Item item) {
		blocksPlaced++;
		recordRecent(item);
	}

	public static void onBlockBroken() {
		blocksBroken++;
	}

	public static void recordRecent(Item item) {
		if (item == null || !(item instanceof BlockItem)) return;
		recentItems.remove(item);
		recentItems.add(0, item);
		if (recentItems.size() > 5) {
			recentItems.remove(recentItems.size() - 1);
		}
	}

	public static void tick(Minecraft mc) {
		if (mc.player == null) {
			heldStack = ItemStack.EMPTY;
			heldTotalCount = 0;
			recentPalette.clear();
			return;
		}
		Inventory inv = mc.player.getInventory();
		ItemStack main = mc.player.getMainHandItem();
		if (main.isEmpty() && !mc.player.getOffhandItem().isEmpty()) {
			main = mc.player.getOffhandItem();
		}
		heldStack = main;
		heldTotalCount = main.isEmpty() ? 0 : countItem(inv, main.getItem());
		if (!main.isEmpty() && main.getItem() instanceof BlockItem) {
			recordRecent(main.getItem());
		}

		recentPalette.clear();
		for (Item item : recentItems) {
			recentPalette.add(new PaletteEntry(item, new ItemStack(item), countItem(inv, item)));
		}
	}

	private static int countItem(Inventory inv, Item target) {
		int total = 0;
		int size = inv.getContainerSize();
		for (int i = 0; i < size; i++) {
			ItemStack stack = inv.getItem(i);
			if (!stack.isEmpty() && stack.is(target)) {
				total += stack.getCount();
			}
		}
		return total;
	}
}
