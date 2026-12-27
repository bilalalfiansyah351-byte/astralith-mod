package com.godarmor;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class Powers {
	private static final double BONUS_HEALTH = 80.0;
	// Long enough that night vision never starts flickering.
	private static final int DURATION = 400;
	private static final Set<UUID> FLIGHT = new HashSet<>();
	private static final Map<UUID, Safe> SAFE = new HashMap<>();

	private record Safe(ResourceKey<Level> dimension, Vec3 pos) {
	}

	public static boolean fullSet(LivingEntity entity) {
		return entity.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.HELMET)
				&& entity.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.CHESTPLATE)
				&& entity.getItemBySlot(EquipmentSlot.LEGS).is(ModItems.LEGGINGS)
				&& entity.getItemBySlot(EquipmentSlot.FEET).is(ModItems.BOOTS);
	}

	public static void init() {
		ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
			if (fullSet(entity)) {
				// Mobs that attack the wearer die; players are left alone.
				if (source.getEntity() instanceof LivingEntity attacker && attacker != entity
						&& !(attacker instanceof Player) && !fullSet(attacker)
						&& entity.level() instanceof ServerLevel level) {
					attacker.hurtServer(level, level.damageSources().thorns(entity), 10000.0F);
				}
				return false;
			}
			return !(source.is(DamageTypeTags.IS_FALL) && entity.getItemBySlot(EquipmentSlot.FEET).is(ModItems.BOOTS));
		});
		ServerLivingEntityEvents.ALLOW_DEATH.register((entity, source, amount) -> {
			if (!fullSet(entity)) {
				return true;
			}
			entity.setHealth(entity.getMaxHealth());
			return false;
		});
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			for (ServerPlayer player : server.getPlayerList().getPlayers()) {
				if (player.isAlive()) {
					tick(player, server.getTickCount());
				}
			}
		});
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
			FLIGHT.clear();
			SAFE.clear();
		});
	}

	private static void tick(ServerPlayer player, int time) {
		boolean full = fullSet(player);
		flight(player, player.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.CHESTPLATE));
		if (full) {
			rescueFromVoid(player);
			player.clearFire();
			player.setTicksFrozen(0);
			player.setAirSupply(player.getMaxAirSupply());
		}
		if (time % 10 != 0) {
			return;
		}
		health(player, full);
		if (player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.HELMET)) {
			apply(player, MobEffects.NIGHT_VISION, 0);
			apply(player, MobEffects.WATER_BREATHING, 0);
			apply(player, MobEffects.SATURATION, 0);
		}
		if (player.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.CHESTPLATE)) {
			apply(player, MobEffects.STRENGTH, 9);
		}
		if (player.getItemBySlot(EquipmentSlot.LEGS).is(ModItems.LEGGINGS)) {
			apply(player, MobEffects.SPEED, 2);
			apply(player, MobEffects.HASTE, 4);
		}
		if (player.getItemBySlot(EquipmentSlot.FEET).is(ModItems.BOOTS)) {
			apply(player, MobEffects.JUMP_BOOST, 2);
			apply(player, MobEffects.FIRE_RESISTANCE, 0);
		}
		if (full) {
			apply(player, MobEffects.RESISTANCE, 3);
			apply(player, MobEffects.REGENERATION, 4);
			for (MobEffectInstance effect : List.copyOf(player.getActiveEffects())) {
				if (effect.getEffect().value().getCategory() == MobEffectCategory.HARMFUL) {
					player.removeEffect(effect.getEffect());
				}
			}
			magnet(player);
		}
	}

	private static void apply(ServerPlayer player, Holder<MobEffect> effect, int amplifier) {
		MobEffectInstance current = player.getEffect(effect);
		if (current == null || current.getAmplifier() < amplifier
				|| (current.getAmplifier() == amplifier && !current.isInfiniteDuration()
						&& current.getDuration() < DURATION - 100)) {
			player.addEffect(new MobEffectInstance(effect, DURATION, amplifier, true, false, true));
		}
	}

	private static void health(ServerPlayer player, boolean full) {
		AttributeInstance health = player.getAttribute(Attributes.MAX_HEALTH);
		if (health == null || full == health.hasModifier(GodArmorMod.id("health"))) {
			return;
		}
		if (full) {
			health.addPermanentModifier(new AttributeModifier(GodArmorMod.id("health"), BONUS_HEALTH,
					AttributeModifier.Operation.ADD_VALUE));
			player.setHealth(player.getMaxHealth());
		} else {
			health.removeModifier(GodArmorMod.id("health"));
			player.setHealth(Math.min(player.getHealth(), player.getMaxHealth()));
		}
	}

	private static void flight(ServerPlayer player, boolean allowed) {
		if (allowed && !player.getAbilities().mayfly) {
			player.getAbilities().mayfly = true;
			FLIGHT.add(player.getUUID());
			player.onUpdateAbilities();
		} else if (!allowed && FLIGHT.remove(player.getUUID()) && player.gameMode.getGameModeForPlayer().isSurvival()) {
			player.getAbilities().mayfly = false;
			player.getAbilities().flying = false;
			player.onUpdateAbilities();
		}
	}

	private static void rescueFromVoid(ServerPlayer player) {
		ResourceKey<Level> dimension = player.level().dimension();
		if (player.onGround()) {
			SAFE.put(player.getUUID(), new Safe(dimension, player.position()));
		}
		if (player.getY() < player.level().getMinY() - 16) {
			Safe safe = SAFE.get(player.getUUID());
			Vec3 to = safe != null && safe.dimension() == dimension ? safe.pos()
					: new Vec3(player.getX(), player.level().getMaxY(), player.getZ());
			player.setDeltaMovement(Vec3.ZERO);
			player.fallDistance = 0;
			player.teleportTo(to.x, to.y, to.z);
		}
	}

	private static void magnet(ServerPlayer player) {
		if (player.isShiftKeyDown() || player.isSpectator()) {
			return;
		}
		for (ItemEntity item : player.level().getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(8.0),
				e -> e.isAlive() && !e.hasPickUpDelay())) {
			item.playerTouch(player);
		}
	}
}
