package com.godarmor.test;

import com.godarmor.ModItems;
import com.godarmor.Powers;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("godarmor")
@PrefixGameTestTemplate(false)
public class ArmorTests {
	private static void equip(LivingEntity entity) {
		entity.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ModItems.HELMET.get()));
		entity.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ModItems.CHESTPLATE.get()));
		entity.setItemSlot(EquipmentSlot.LEGS, new ItemStack(ModItems.LEGGINGS.get()));
		entity.setItemSlot(EquipmentSlot.FEET, new ItemStack(ModItems.BOOTS.get()));
	}

	@GameTest(template = "empty")
	public static void noRecipes(GameTestHelper helper) {
		helper.assertTrue(helper.getLevel().getServer().getRecipeManager().getRecipes().stream()
				.noneMatch(r -> r.getId().getNamespace().equals("godarmor")), "found a recipe");
		helper.succeed();
	}

	@GameTest(template = "empty")
	public static void fullSetIsImmortal(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		var pig = helper.spawnWithNoFreeWill(EntityType.PIG, new BlockPos(2, 2, 2));
		equip(pig);
		float before = pig.getHealth();
		pig.kill();
		pig.hurt(level.damageSources().fellOutOfWorld(), 1000.0F);
		pig.hurt(level.damageSources().magic(), 1000.0F);
		helper.assertTrue(pig.isAlive() && pig.getHealth() == before, "full set took damage");

		pig.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
		pig.kill();
		helper.assertTrue(!pig.isAlive(), "incomplete set should die");
		helper.succeed();
	}

	@GameTest(template = "empty")
	public static void playerGetsAndLosesPowers(GameTestHelper helper) {
		ServerPlayer player = FakePlayerFactory.getMinecraft(helper.getLevel());
		player.setGameMode(GameType.SURVIVAL);
		BlockPos stand = helper.absolutePos(new BlockPos(2, 2, 2));
		player.setPos(stand.getX() + 0.5, stand.getY(), stand.getZ() + 0.5);
		equip(player);
		Powers.tick(player, 0);
		helper.assertTrue(player.getMaxHealth() == 100.0F, "max health " + player.getMaxHealth());
		helper.assertTrue(player.getAbilities().mayfly, "no flight");
		helper.assertTrue(player.hasEffect(MobEffects.NIGHT_VISION), "no night vision");
		player.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
		Powers.tick(player, 10);
		helper.assertTrue(player.getMaxHealth() == 20.0F, "bonus health stayed");
		helper.assertTrue(!player.getAbilities().mayfly, "flight stayed");
		helper.succeed();
	}
}
