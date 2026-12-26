package com.astralith;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Keeps the Astralith on-hit effects and adds one effect per tier above it. */
public class CosmicSwordItem extends AstralithSwordItem {
	public CosmicSwordItem(Properties properties) {
		super(properties);
	}

	@Override
	public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
		super.hurtEnemy(stack, target, attacker);
		int tier = Cosmos.tier(stack);
		if (tier >= 1) {
			target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0), attacker);
		}
		if (tier >= 2) {
			target.igniteForSeconds(6.0F);
			attacker.heal(2.0F);
		}
		if (tier >= 3) {
			target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 1), attacker);
		}
		if (tier >= 4) {
			target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 6), attacker);
		}
		if (tier >= 5 && target.level() instanceof ServerLevel level) {
			for (LivingEntity near : level.getEntitiesOfClass(LivingEntity.class, target.getBoundingBox().inflate(4.0),
					e -> e != attacker && e != target && !(e instanceof Player))) {
				near.hurtServer(level, level.damageSources().magic(), 8.0F);
			}
		}
	}

	/** Omnium: a slash that reaches 20 blocks along the view direction. */
	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (Cosmos.tier(stack) != Cosmos.OMNIUM) {
			return InteractionResult.PASS;
		}
		if (level instanceof ServerLevel server) {
			Vec3 eye = player.getEyePosition();
			Vec3 look = player.getLookAngle();
			for (int i = 2; i <= 20; i++) {
				Vec3 at = eye.add(look.scale(i));
				server.sendParticles(ParticleTypes.SWEEP_ATTACK, at.x, at.y, at.z, 1, 0, 0, 0, 0);
			}
			for (LivingEntity target : server.getEntitiesOfClass(LivingEntity.class,
					player.getBoundingBox().inflate(20.0), e -> e != player && !(e instanceof Player))) {
				Vec3 to = target.getBoundingBox().getCenter().subtract(eye);
				double along = to.dot(look);
				if (along > 0 && along <= 20 && to.subtract(look.scale(along)).length() < 2.0) {
					target.hurtServer(server, server.damageSources().playerAttack(player), 30.0F);
				}
			}
			player.getCooldowns().addCooldown(stack, 30);
		}
		return InteractionResult.SUCCESS;
	}
}
