package com.astralith;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;

public class CosmicDiggerItem extends Item {
	public CosmicDiggerItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		return cycle(player, player.getItemInHand(hand));
	}

	/** Mining radius: 0 below tier 5, 1 at tier 5, selectable 1/2/4/0 for Omnium. */
	public static int radius(ItemStack stack) {
		int tier = Cosmos.tier(stack);
		if (tier < 5) {
			return 0;
		}
		if (tier < Cosmos.OMNIUM) {
			return 1;
		}
		return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getIntOr("Radius", 1);
	}

	static InteractionResult cycle(Player player, ItemStack stack) {
		if (Cosmos.tier(stack) != Cosmos.OMNIUM || !player.isShiftKeyDown()) {
			return InteractionResult.PASS;
		}
		if (player instanceof ServerPlayer server) {
			int next = switch (radius(stack)) {
				case 1 -> 2;
				case 2 -> 4;
				case 4 -> 0;
				default -> 1;
			};
			CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt("Radius", next));
			int size = next * 2 + 1;
			server.sendSystemMessage(Component.literal("Mode gali: " + size + "x" + size), true);
		}
		return InteractionResult.SUCCESS;
	}
}
