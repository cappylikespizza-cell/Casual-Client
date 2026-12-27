package com.example.client.mixin;

import com.example.client.hud.BlockStatsTracker;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Feeds BlockStatsTracker whenever the player successfully places or breaks a block.
 */
@Mixin(MultiPlayerGameMode.class)
public class MultiPlayerGameModeMixin {
	@Inject(method = "destroyBlock", at = @At("RETURN"))
	private void casual$onBlockBroken(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
		if (cir.getReturnValue()) {
			BlockStatsTracker.onBlockBroken();
		}
	}

	@Inject(method = "useItemOn", at = @At("RETURN"))
	private void casual$onBlockPlaced(LocalPlayer player, InteractionHand hand, BlockHitResult hit, CallbackInfoReturnable<InteractionResult> cir) {
		InteractionResult res = cir.getReturnValue();
		if (res != null && res.consumesAction()) {
			ItemStack stack = player.getItemInHand(hand);
			if (!stack.isEmpty() && stack.getItem() instanceof BlockItem) {
				BlockStatsTracker.onBlockPlaced(stack.getItem());
			}
		}
	}
}
