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
				int tier = player.isAlive() ? Cosmos.armorTier(player) : -1;
				updateHealth(player, tier);
				CosmicPowers.flight(player, tier == Cosmos.OMNIUM);
				if (tier >= 0) {
					apply(player, MobEffects.RESISTANCE, tier >= 5 ? 2 : 1);
					apply(player, MobEffects.FIRE_RESISTANCE, 0);
					apply(player, MobEffects.REGENERATION, tier >= 4 ? 1 : 0);
					apply(player, MobEffects.SPEED, tier >= 3 ? 1 : 0);
					CosmicPowers.tick(player, tier);
				}
			}
		});
	}

	// Total max health: tier 0 = 40, +4 per tier, Omnium = 120 (60 hearts).
	private static double bonusHealth(int tier) {
		return tier < 0 ? 0.0 : tier == Cosmos.OMNIUM ? 100.0 : 20.0 + tier * 4.0;
	}

	private static void updateHealth(ServerPlayer player, int tier) {
		AttributeInstance health = player.getAttribute(Attributes.MAX_HEALTH);
		if (health == null) {
			return;
		}
		AttributeModifier current = health.getModifier(HEALTH_ID);
		double wanted = bonusHealth(tier);
		if (wanted == (current == null ? 0.0 : current.amount())) {
			return;
		}
		health.removeModifier(HEALTH_ID);
		if (wanted > 0) {
			health.addPermanentModifier(new AttributeModifier(HEALTH_ID, wanted, AttributeModifier.Operation.ADD_VALUE));
		}
		if (player.getHealth() > player.getMaxHealth()) {
			player.setHealth(player.getMaxHealth());
		}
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
