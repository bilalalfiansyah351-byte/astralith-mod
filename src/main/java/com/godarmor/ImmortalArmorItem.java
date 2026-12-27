package com.godarmor;

import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;

public class ImmortalArmorItem extends ArmorItem {
	public ImmortalArmorItem(Type type) {
		super(ImmortalMaterial.INSTANCE, type, new Properties().fireResistant().rarity(Rarity.EPIC));
	}

	@Override
	public boolean isDamageable(ItemStack stack) {
		return false;
	}

	@Override
	public boolean isFoil(ItemStack stack) {
		return true;
	}
}
