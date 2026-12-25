package com.astralith;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class AstralithSwordItem extends Item {
	public AstralithSwordItem(Properties properties) {
		super(properties);
	}

	@Override
	public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
		super.hurtEnemy(stack, target, attacker);
		target.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 1), attacker);
		target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 1), attacker);

		if (target.level() instanceof ServerLevel level) {
			double x = target.getX();
			double y = target.getY() + target.getBbHeight() / 2.0;
			double z = target.getZ();
			level.sendParticles(new DustParticleOptions(0x2A1A7A, 1.5F), x, y, z, 20, 0.4, 0.6, 0.4, 0.0);
			level.sendParticles(new DustParticleOptions(0x8A3FE0, 1.2F), x, y, z, 15, 0.5, 0.7, 0.5, 0.0);
			level.sendParticles(ParticleTypes.REVERSE_PORTAL, x, y, z, 25, 0.2, 0.3, 0.2, 0.08);
		}
	}
}
