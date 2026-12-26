package com.astralith;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.level.Level;

public class CosmicShovelItem extends ShovelItem {
	public CosmicShovelItem(ToolMaterial material, Properties properties) {
		super(material, 0.0F, -2.8F, properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		return CosmicDiggerItem.cycle(player, player.getItemInHand(hand));
	}
}
