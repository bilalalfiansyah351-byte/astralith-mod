package com.abadi;

import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;

public class AbadiArmorItem extends ArmorItem {
	public AbadiArmorItem(Type type) {
		super(AbadiMaterial.INSTANCE, type, new Properties().fireResistant());
	}

	@Override
	public boolean isDamageable(ItemStack stack) {
		return false;
	}
}
