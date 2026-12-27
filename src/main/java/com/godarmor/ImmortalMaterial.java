package com.godarmor;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;

public enum ImmortalMaterial implements ArmorMaterial {
	INSTANCE;

	@Override
	public int getDurabilityForType(ArmorItem.Type type) {
		return 1000;
	}

	@Override
	public int getDefenseForType(ArmorItem.Type type) {
		return switch (type) {
			case HELMET, BOOTS -> 10;
			case CHESTPLATE -> 15;
			case LEGGINGS -> 12;
		};
	}

	@Override
	public int getEnchantmentValue() {
		return 30;
	}

	@Override
	public SoundEvent getEquipSound() {
		return SoundEvents.ARMOR_EQUIP_NETHERITE;
	}

	@Override
	public Ingredient getRepairIngredient() {
		return Ingredient.EMPTY;
	}

	@Override
	public String getName() {
		return "godarmor:immortal";
	}

	@Override
	public float getToughness() {
		return 20.0F;
	}

	@Override
	public float getKnockbackResistance() {
		return 0.25F;
	}
}
