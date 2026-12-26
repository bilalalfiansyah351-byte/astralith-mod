package com.astralith;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Armor powers, run every 10 ticks. Each tier includes all lower ones. */
final class CosmicPowers {
	private static final Map<String, Long> COOLDOWNS = new HashMap<>();
	private static final Map<UUID, Long> LAST_SNEAK = new HashMap<>();
	private static final Map<UUID, Boolean> WAS_SNEAKING = new HashMap<>();

	static void flight(ServerPlayer player, boolean allowed) {
		boolean granted = player.getAttachedOrElse(Progress.FLIGHT, false);
		if (allowed && !player.getAbilities().mayfly) {
			player.getAbilities().mayfly = true;
			player.setAttached(Progress.FLIGHT, true);
			player.onUpdateAbilities();
		} else if (!allowed && granted) {
			player.setAttached(Progress.FLIGHT, false);
			if (player.gameMode.getGameModeForPlayer().isSurvival()) {
				player.getAbilities().mayfly = false;
				player.getAbilities().flying = false;
				player.onUpdateAbilities();
			}
		}
	}

	private static boolean ready(ServerPlayer player, String power, int ticks) {
		long now = player.level().getGameTime();
		String key = player.getUUID() + power;
		Long until = COOLDOWNS.get(key);
		// A far-future value belongs to another world from the same game session.
		if (until != null && now < until && until - now <= ticks) {
			return false;
		}
		COOLDOWNS.put(key, now + ticks);
		return true;
	}

	private static void effect(ServerPlayer player, net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> effect,
			int duration, int amplifier) {
		player.addEffect(new MobEffectInstance(effect, duration, amplifier, true, false, true));
	}

	static void tick(ServerPlayer player, int tier) {
		ServerLevel level = (ServerLevel) player.level();
		boolean sneaking = player.isShiftKeyDown();
		if (tier >= 1) {
			effect(player, MobEffects.NIGHT_VISION, 320, 0);
			effect(player, MobEffects.JUMP_BOOST, 40, 1);
			effect(player, MobEffects.WATER_BREATHING, 40, 0);
		}
		if (tier >= 2 && player.getHealth() < player.getMaxHealth() * 0.3F && ready(player, "phoenix", 1200)) {
			for (LivingEntity near : monsters(level, player, 6)) {
				near.igniteForSeconds(8.0F);
				near.hurtServer(level, level.damageSources().magic(), 12.0F);
			}
			player.heal(10.0F);
			level.sendParticles(ParticleTypes.FLAME, player.getX(), player.getY() + 1, player.getZ(), 120, 2, 1, 2, 0.1);
		}
		if (tier >= 3) {
			boolean voidBelow = level.dimension() == Level.END && player.getY() < 0 || player.getY() < level.getMinY();
			if (voidBelow) {
				effect(player, MobEffects.LEVITATION, 100, 30);
				effect(player, MobEffects.SLOW_FALLING, 600, 0);
			}
			if (sneaking) {
				effect(player, MobEffects.INVISIBILITY, 30, 0);
			} else {
				for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(8),
						e -> !e.hasPickUpDelay())) {
					item.setPos(player.getX(), player.getY(), player.getZ());
				}
			}
		}
		if (tier >= 4) {
			player.fallDistance = 0;
			for (MobEffectInstance active : java.util.List.copyOf(player.getActiveEffects())) {
				if (active.getEffect().value().getCategory() == MobEffectCategory.HARMFUL) {
					player.removeEffect(active.getEffect());
				}
			}
			if (player.getAbsorptionAmount() <= 0 && ready(player, "halo", 300)) {
				effect(player, MobEffects.ABSORPTION, 300, 1);
			}
		}
		if (tier >= 5 && sneaking) {
			for (LivingEntity near : monsters(level, player, 10)) {
				Vec3 pull = player.position().subtract(near.position()).normalize().scale(0.6);
				near.setDeltaMovement(pull);
				near.hurtMarked = true;
				near.hurtServer(level, level.damageSources().magic(), 4.0F);
			}
			level.sendParticles(ParticleTypes.PORTAL, player.getX(), player.getY() + 1, player.getZ(), 40, 1, 1, 1, 0.5);
		}
	}

	/** Omnium time stop: sneak twice within one second. Called every tick. */
	static void timeStop(ServerPlayer player) {
		boolean sneaking = player.isShiftKeyDown();
		boolean pressed = sneaking && !WAS_SNEAKING.getOrDefault(player.getUUID(), false);
		WAS_SNEAKING.put(player.getUUID(), sneaking);
		if (!pressed || Cosmos.armorTier(player) != Cosmos.OMNIUM) {
			return;
		}
		ServerLevel level = (ServerLevel) player.level();
		long now = level.getGameTime();
		Long previous = LAST_SNEAK.put(player.getUUID(), now);
		if (previous == null || now - previous > 20 || now < previous) {
			return;
		}
		if (!ready(player, "timestop", 1200)) {
			player.sendSystemMessage(Component.literal("Time Stop masih cooldown"), true);
			return;
		}
		for (LivingEntity near : monsters(level, player, 16)) {
			near.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 100, 9), player);
			near.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 9), player);
			near.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0), player);
		}
		player.sendSystemMessage(Component.literal("Time Stop!"), true);
	}

	private static java.util.List<LivingEntity> monsters(ServerLevel level, ServerPlayer player, double range) {
		return level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(range),
				e -> e instanceof Enemy && e.isAlive());
	}
}
