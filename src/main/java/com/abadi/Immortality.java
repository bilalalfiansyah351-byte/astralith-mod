package com.abadi;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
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

	@SubscribeEvent
	public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
		Player player = event.player;
		if (event.phase == TickEvent.Phase.END && !player.level().isClientSide) {
			restore(player, player.tickCount);
		}
	}

	// Refills health and hunger directly, so no status effect or particles are involved.
	public static void restore(Player player, int time) {
		if (!player.isAlive() || !fullSet(player)) {
			return;
		}
		if (time % 5 == 0 && player.getHealth() < player.getMaxHealth()) {
			player.heal(1.0F);
		}
		player.getFoodData().setFoodLevel(20);
		player.getFoodData().setSaturation(20.0F);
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
