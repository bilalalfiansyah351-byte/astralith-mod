package com.abadi;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class Immortality {
	public static boolean fullSet(LivingEntity entity) {
		return wears(entity, EquipmentSlot.HEAD) && wears(entity, EquipmentSlot.CHEST)
				&& wears(entity, EquipmentSlot.LEGS) && wears(entity, EquipmentSlot.FEET);
	}

	private static boolean wears(LivingEntity entity, EquipmentSlot slot) {
		return entity.getItemBySlot(slot).getItem() instanceof AbadiArmorItem armor
				&& armor.getEquipmentSlot() == slot;
	}

	// Every kind of damage is refused.
	@SubscribeEvent(priority = EventPriority.HIGHEST)
	public static void onAttack(LivingAttackEvent event) {
		if (fullSet(event.getEntity())) {
			event.setCanceled(true);
		}
	}

	// Safety net for deaths that skip the damage step, such as health being set to zero.
	@SubscribeEvent(priority = EventPriority.HIGHEST)
	public static void onDeath(LivingDeathEvent event) {
		LivingEntity entity = event.getEntity();
		if (fullSet(entity)) {
			event.setCanceled(true);
			entity.setHealth(entity.getMaxHealth());
		}
	}
}
