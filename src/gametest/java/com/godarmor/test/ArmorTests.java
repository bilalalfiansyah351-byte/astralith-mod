package com.godarmor.test;

import com.godarmor.ModItems;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;

public class ArmorTests {
	private static void check(GameTestHelper helper, boolean condition, String message) {
		helper.assertTrue(condition, Component.literal(message));
	}

	private static void equip(LivingEntity entity) {
		entity.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ModItems.HELMET));
		entity.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ModItems.CHESTPLATE));
		entity.setItemSlot(EquipmentSlot.LEGS, new ItemStack(ModItems.LEGGINGS));
		entity.setItemSlot(EquipmentSlot.FEET, new ItemStack(ModItems.BOOTS));
	}

	@GameTest
	public void noRecipes(GameTestHelper helper) {
		check(helper, helper.getLevel().getServer().getRecipeManager().getRecipes().stream()
				.noneMatch(r -> r.id().identifier().getNamespace().equals("godarmor")), "found a recipe");
		helper.succeed();
	}

	@GameTest
	public void fullSetIsImmortal(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		var pig = helper.spawnWithNoFreeWill(EntityType.PIG, new BlockPos(2, 2, 2));
		equip(pig);
		float before = pig.getHealth();
		pig.hurtServer(level, level.damageSources().genericKill(), Float.MAX_VALUE);
		pig.hurtServer(level, level.damageSources().fellOutOfWorld(), 1000.0F);
		pig.hurtServer(level, level.damageSources().magic(), 1000.0F);
		check(helper, pig.isAlive() && pig.getHealth() == before, "full set took damage");

		pig.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
		pig.hurtServer(level, level.damageSources().genericKill(), Float.MAX_VALUE);
		check(helper, !pig.isAlive(), "incomplete set should die");
		helper.succeed();
	}

	@GameTest(maxTicks = 100)
	public void playerGetsAndLosesPowers(GameTestHelper helper) {
		ServerPlayer player = helper.makeMockServerPlayerInLevel();
		player.setGameMode(GameType.SURVIVAL);
		equip(player);
		helper.runAfterDelay(25, () -> {
			check(helper, player.getMaxHealth() == 100.0F, "max health " + player.getMaxHealth());
			check(helper, player.getAbilities().mayfly, "no flight");
			check(helper, player.hasEffect(MobEffects.NIGHT_VISION), "no night vision");
			player.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
		});
		helper.runAfterDelay(50, () -> {
			check(helper, player.getMaxHealth() == 20.0F, "bonus health stayed");
			check(helper, !player.getAbilities().mayfly, "flight stayed");
			helper.getLevel().getServer().getPlayerList().remove(player);
			helper.succeed();
		});
	}
}
