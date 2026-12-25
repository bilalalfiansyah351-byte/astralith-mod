package com.astralith;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;

public final class SetBonus {
	// Effects are refreshed only when they run low, so Regeneration keeps its normal heal rhythm.
	private static final int DURATION = 320;
	private static final int REFRESH_BELOW = 220;

	private static final Identifier HEALTH_ID = AstralithMod.id("full_set_health");

	public static void init() {
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (server.getTickCount() % 10 != 0) {
				return;
			}
			for (ServerPlayer player : server.getPlayerList().getPlayers()) {
				boolean fullSet = player.isAlive() && wearsFullSet(player);
				updateHealth(player, fullSet);
				if (fullSet) {
					apply(player, MobEffects.RESISTANCE, 1);
					apply(player, MobEffects.FIRE_RESISTANCE, 0);
					apply(player, MobEffects.REGENERATION, 0);
					apply(player, MobEffects.SPEED, 0);
				}
			}
		});
	}

	private static void updateHealth(ServerPlayer player, boolean fullSet) {
		AttributeInstance health = player.getAttribute(Attributes.MAX_HEALTH);
		if (health == null) {
			return;
		}
		if (fullSet && !health.hasModifier(HEALTH_ID)) {
			health.addPermanentModifier(new AttributeModifier(HEALTH_ID, 20.0, AttributeModifier.Operation.ADD_VALUE));
		} else if (!fullSet && health.hasModifier(HEALTH_ID)) {
			health.removeModifier(HEALTH_ID);
			if (player.getHealth() > player.getMaxHealth()) {
				player.setHealth(player.getMaxHealth());
			}
		}
	}

	private static boolean wearsFullSet(ServerPlayer player) {
		return player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.HELMET)
				&& player.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.CHESTPLATE)
				&& player.getItemBySlot(EquipmentSlot.LEGS).is(ModItems.LEGGINGS)
				&& player.getItemBySlot(EquipmentSlot.FEET).is(ModItems.BOOTS);
	}

	private static void apply(ServerPlayer player, Holder<MobEffect> effect, int amplifier) {
		MobEffectInstance current = player.getEffect(effect);
		if (current == null || current.getAmplifier() < amplifier
				|| (current.getAmplifier() == amplifier && !current.isInfiniteDuration()
						&& current.getDuration() < REFRESH_BELOW)) {
			player.addEffect(new MobEffectInstance(effect, DURATION, amplifier, true, false, true));
		}
	}
}
