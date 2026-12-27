package com.abadi.test;

import com.abadi.Immortality;
import com.abadi.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("abadi")
@PrefixGameTestTemplate(false)
public class AbadiTests {
	private static void equip(LivingEntity entity) {
		entity.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ModItems.HELMET.get()));
		entity.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ModItems.CHESTPLATE.get()));
		entity.setItemSlot(EquipmentSlot.LEGS, new ItemStack(ModItems.LEGGINGS.get()));
		entity.setItemSlot(EquipmentSlot.FEET, new ItemStack(ModItems.BOOTS.get()));
	}

	private static void attack(ServerLevel level, LivingEntity entity) {
		var sources = level.damageSources();
		entity.kill();
		for (var source : new net.minecraft.world.damagesource.DamageSource[] { sources.fellOutOfWorld(), sources.magic(),
				sources.wither(), sources.drown(), sources.starve(), sources.lava(), sources.fall(), sources.generic() }) {
			entity.invulnerableTime = 0;
			entity.hurt(source, 1000.0F);
		}
	}

	@GameTest(template = "empty")
	public static void mobIsImmortalOnlyWithFullSet(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		var pig = helper.spawnWithNoFreeWill(EntityType.PIG, new BlockPos(2, 2, 2));
		equip(pig);
		float before = pig.getHealth();
		attack(level, pig);
		helper.assertTrue(pig.isAlive() && pig.getHealth() == before, "full set took damage");

		pig.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
		pig.kill();
		helper.assertTrue(!pig.isAlive(), "incomplete set should die");
		helper.succeed();
	}

	@GameTest(template = "empty")
	public static void playerIsImmortalAndGetsNothingElse(GameTestHelper helper) {
		Player player = helper.makeMockPlayer();
		equip(player);
		float before = player.getHealth();
		attack(helper.getLevel(), player);
		helper.assertTrue(player.isAlive() && player.getHealth() == before, "player took damage");
		helper.assertTrue(player.getActiveEffects().isEmpty(), "got a status effect");
		helper.assertTrue(player.getArmorValue() == 0, "armor value " + player.getArmorValue());
		helper.assertTrue(player.getMaxHealth() == 20.0F, "max health changed");
		helper.assertTrue(!player.getAbilities().mayfly, "got flight");

		player.setItemSlot(EquipmentSlot.FEET, ItemStack.EMPTY);
		player.invulnerableTime = 0;
		player.hurt(helper.getLevel().damageSources().magic(), 5.0F);
		helper.assertTrue(player.getHealth() < before, "incomplete set should take damage");
		helper.succeed();
	}

	@GameTest(template = "empty")
	public static void healthAndHungerRefill(GameTestHelper helper) {
		Player player = helper.makeMockPlayer();
		player.setHealth(4.0F);
		player.getFoodData().setFoodLevel(3);
		player.getFoodData().setSaturation(0.0F);
		Immortality.restore(player, 0);
		helper.assertTrue(player.getHealth() == 4.0F && player.getFoodData().getFoodLevel() == 3, "worked without armor");

		equip(player);
		Immortality.restore(player, 0);
		helper.assertTrue(player.getHealth() == 5.0F, "health " + player.getHealth());
		helper.assertTrue(player.getFoodData().getFoodLevel() == 20, "food not full");
		helper.assertTrue(player.getFoodData().getSaturationLevel() == 20.0F, "saturation not full");
		for (int time = 1; time <= 100; time++) {
			Immortality.restore(player, time);
		}
		helper.assertTrue(player.getHealth() == player.getMaxHealth(), "health not refilled");
		helper.assertTrue(player.getActiveEffects().isEmpty(), "got a status effect");
		helper.succeed();
	}
}
