package com.astralith;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** "Starfall": needs no arrows, its shots home in on monsters. */
public class OmniumBowItem extends Item {
	private static final List<Arrow> HOMING = new ArrayList<>();

	public OmniumBowItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		player.startUsingItem(hand);
		return InteractionResult.CONSUME;
	}

	@Override
	public ItemUseAnimation getUseAnimation(ItemStack stack) {
		return ItemUseAnimation.BOW;
	}

	@Override
	public int getUseDuration(ItemStack stack, LivingEntity user) {
		return 72000;
	}

	@Override
	public boolean releaseUsing(ItemStack stack, Level level, LivingEntity user, int timeLeft) {
		int drawn = getUseDuration(stack, user) - timeLeft;
		if (drawn < 5 || !(level instanceof ServerLevel server) || !(user instanceof Player player)) {
			return false;
		}
		boolean full = drawn >= 20;
		if (full && player.isShiftKeyDown()) {
			meteorRain(server, player, stack);
		} else {
			int count = full ? 7 : 1;
			for (int i = 0; i < count; i++) {
				float yaw = player.getYRot() + (i - count / 2) * 6.0F;
				Arrow arrow = arrow(server, player, stack);
				arrow.shootFromRotation(player, player.getXRot(), yaw, 0.0F, full ? 3.0F : 2.0F, 0.0F);
				server.addFreshEntity(arrow);
				HOMING.add(arrow);
			}
		}
		server.playSound(null, player.blockPosition(), SoundEvents.TRIDENT_THUNDER.value(), SoundSource.PLAYERS, 0.6F, 1.6F);
		return true;
	}

	private static Arrow arrow(ServerLevel level, Player player, ItemStack bow) {
		Arrow arrow = new Arrow(level, player, new ItemStack(Items.ARROW), bow);
		arrow.setBaseDamage(8.0);
		arrow.pickup = AbstractArrow.Pickup.DISALLOWED;
		return arrow;
	}

	/** Arrows falling on the spot the player looks at; they never break blocks. */
	private static void meteorRain(ServerLevel level, Player player, ItemStack bow) {
		HitResult hit = player.pick(64.0, 1.0F, false);
		Vec3 at = hit.getLocation();
		for (int i = 0; i < 40; i++) {
			Arrow arrow = arrow(level, player, bow);
			arrow.setPos(at.x + level.random.nextDouble() * 10 - 5, at.y + 20 + level.random.nextDouble() * 8,
					at.z + level.random.nextDouble() * 10 - 5);
			arrow.setDeltaMovement(0, -2.5, 0);
			arrow.igniteForSeconds(10.0F);
			level.addFreshEntity(arrow);
		}
		player.getCooldowns().addCooldown(bow, 200);
	}

	public static void init() {
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> HOMING.clear());
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			for (Iterator<Arrow> it = HOMING.iterator(); it.hasNext();) {
				Arrow arrow = it.next();
				if (!arrow.isAlive() || arrow.tickCount > 100 || !(arrow.level() instanceof ServerLevel level)
						|| arrow.getDeltaMovement().lengthSqr() < 0.1) {
					it.remove();
					continue;
				}
				level.sendParticles(ParticleTypes.END_ROD, arrow.getX(), arrow.getY(), arrow.getZ(), 1, 0, 0, 0, 0);
				LivingEntity best = null;
				double bestDistance = Double.MAX_VALUE;
				for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class,
						arrow.getBoundingBox().inflate(12.0), e -> e instanceof Enemy && e.isAlive())) {
					double distance = target.distanceToSqr(arrow);
					if (distance < bestDistance) {
						best = target;
						bestDistance = distance;
					}
				}
				if (best != null) {
					Vec3 wanted = best.getBoundingBox().getCenter().subtract(arrow.position()).normalize();
					double speed = arrow.getDeltaMovement().length();
					Vec3 current = arrow.getDeltaMovement().normalize();
					arrow.setDeltaMovement(current.scale(0.6).add(wanted.scale(0.4)).normalize().scale(speed));
					arrow.hurtMarked = true;
				}
			}
		});
	}
}
