package com.godarmor;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.minecraft.resources.ResourceKey;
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
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class Powers {
	private static final UUID HEALTH_ID = UUID.fromString("6f1b0c2e-9a4d-4b7e-9c55-2d8a1f3e7b10");
	private static final double BONUS_HEALTH = 80.0;
	private static final String FLIGHT_TAG = "godarmor_flight";
	// Long enough that night vision never starts flickering.
	private static final int DURATION = 400;
	private static final Map<UUID, Safe> SAFE = new HashMap<>();

	private record Safe(ResourceKey<Level> dimension, Vec3 pos) {
	}

	public static boolean fullSet(LivingEntity entity) {
		return wears(entity, EquipmentSlot.HEAD) && wears(entity, EquipmentSlot.CHEST)
				&& wears(entity, EquipmentSlot.LEGS) && wears(entity, EquipmentSlot.FEET);
	}

	private static boolean wears(LivingEntity entity, EquipmentSlot slot) {
		return entity.getItemBySlot(slot).getItem() instanceof ImmortalArmorItem armor
				&& armor.getEquipmentSlot() == slot;
	}

	@SubscribeEvent(priority = EventPriority.HIGHEST)
	public static void onAttack(LivingAttackEvent event) {
		LivingEntity entity = event.getEntity();
		if (entity.level().isClientSide || !fullSet(entity)) {
			return;
		}
		event.setCanceled(true);
		// Mobs that attack the wearer die; players are left alone.
		if (event.getSource().getEntity() instanceof LivingEntity attacker && attacker != entity
				&& !(attacker instanceof Player) && !fullSet(attacker)) {
			attacker.hurt(entity.damageSources().thorns(entity), 10000.0F);
		}
	}

	@SubscribeEvent(priority = EventPriority.HIGHEST)
	public static void onDeath(LivingDeathEvent event) {
		LivingEntity entity = event.getEntity();
		if (!entity.level().isClientSide && fullSet(entity)) {
			event.setCanceled(true);
			entity.setHealth(entity.getMaxHealth());
		}
	}

	@SubscribeEvent
	public static void onFall(LivingFallEvent event) {
		if (wears(event.getEntity(), EquipmentSlot.FEET)) {
			event.setCanceled(true);
		}
	}

	@SubscribeEvent
	public static void onStopped(ServerStoppedEvent event) {
		SAFE.clear();
	}

	@SubscribeEvent
	public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
		if (event.phase == TickEvent.Phase.END && event.player instanceof ServerPlayer player && player.isAlive()) {
			tick(player, player.tickCount);
		}
	}

	public static void tick(ServerPlayer player, int time) {
		boolean full = fullSet(player);
		flight(player, wears(player, EquipmentSlot.CHEST));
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
		if (wears(player, EquipmentSlot.HEAD)) {
			apply(player, MobEffects.NIGHT_VISION, 0);
			apply(player, MobEffects.WATER_BREATHING, 0);
			apply(player, MobEffects.SATURATION, 0);
		}
		if (wears(player, EquipmentSlot.CHEST)) {
			apply(player, MobEffects.DAMAGE_BOOST, 9);
		}
		if (wears(player, EquipmentSlot.LEGS)) {
			apply(player, MobEffects.MOVEMENT_SPEED, 2);
			apply(player, MobEffects.DIG_SPEED, 4);
		}
		if (wears(player, EquipmentSlot.FEET)) {
			apply(player, MobEffects.JUMP, 2);
			apply(player, MobEffects.FIRE_RESISTANCE, 0);
		}
		if (full) {
			apply(player, MobEffects.DAMAGE_RESISTANCE, 3);
			apply(player, MobEffects.REGENERATION, 4);
			for (MobEffectInstance effect : List.copyOf(player.getActiveEffects())) {
				if (effect.getEffect().getCategory() == MobEffectCategory.HARMFUL) {
					player.removeEffect(effect.getEffect());
				}
			}
			magnet(player);
		}
	}

	private static void apply(ServerPlayer player, MobEffect effect, int amplifier) {
		MobEffectInstance current = player.getEffect(effect);
		if (current == null || current.getAmplifier() < amplifier
				|| (current.getAmplifier() == amplifier && !current.isInfiniteDuration()
						&& current.getDuration() < DURATION - 100)) {
			player.addEffect(new MobEffectInstance(effect, DURATION, amplifier, true, false, true));
		}
	}

	private static void health(ServerPlayer player, boolean full) {
		AttributeInstance health = player.getAttribute(Attributes.MAX_HEALTH);
		if (health == null || full == (health.getModifier(HEALTH_ID) != null)) {
			return;
		}
		if (full) {
			health.addPermanentModifier(new AttributeModifier(HEALTH_ID, "godarmor health", BONUS_HEALTH,
					AttributeModifier.Operation.ADDITION));
			player.setHealth(player.getMaxHealth());
		} else {
			health.removeModifier(HEALTH_ID);
			player.setHealth(Math.min(player.getHealth(), player.getMaxHealth()));
		}
	}

	private static void flight(ServerPlayer player, boolean allowed) {
		var data = player.getPersistentData();
		if (allowed && !player.getAbilities().mayfly) {
			player.getAbilities().mayfly = true;
			data.putBoolean(FLIGHT_TAG, true);
			player.onUpdateAbilities();
		} else if (!allowed && data.getBoolean(FLIGHT_TAG)) {
			data.remove(FLIGHT_TAG);
			if (!player.isCreative() && !player.isSpectator()) {
				player.getAbilities().mayfly = false;
				player.getAbilities().flying = false;
				player.onUpdateAbilities();
			}
		}
	}

	private static void rescueFromVoid(ServerPlayer player) {
		ResourceKey<Level> dimension = player.level().dimension();
		if (player.onGround()) {
			SAFE.put(player.getUUID(), new Safe(dimension, player.position()));
		}
		if (player.getY() < player.level().getMinBuildHeight() - 16) {
			Safe safe = SAFE.get(player.getUUID());
			Vec3 to = safe != null && safe.dimension() == dimension ? safe.pos()
					: new Vec3(player.getX(), player.level().getMaxBuildHeight(), player.getZ());
			player.setDeltaMovement(Vec3.ZERO);
			player.resetFallDistance();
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
