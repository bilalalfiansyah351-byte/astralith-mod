package com.astralith.test;

import com.astralith.ModEnchantments;
import com.astralith.AstralithMod;
import com.astralith.ModItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;

public class AstralithGameTests {
	private static void check(GameTestHelper helper, boolean condition, String message) {
		helper.assertTrue(condition, Component.literal(message));
	}

	private static Holder<Enchantment> enchantment(GameTestHelper helper, ResourceKey<Enchantment> key) {
		return helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(key);
	}

	private static ServerPlayer miner(GameTestHelper helper, Item item) {
		ServerPlayer player = FakePlayer.get(helper.getLevel());
		player.setGameMode(GameType.SURVIVAL);
		BlockPos stand = helper.absolutePos(new BlockPos(1, 2, 3));
		player.setPos(stand.getX() + 0.5, stand.getY(), stand.getZ() + 0.5);
		player.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(item));
		return player;
	}

	@GameTest
	public void gearAcceptsVanillaEnchantments(GameTestHelper helper) {
		check(helper, enchantment(helper, Enchantments.SHARPNESS).value().canEnchant(new ItemStack(ModItems.SWORD)), "sharpness");
		check(helper, enchantment(helper, Enchantments.PROTECTION).value().canEnchant(new ItemStack(ModItems.CHESTPLATE)), "protection");
		check(helper, enchantment(helper, Enchantments.MENDING).value().canEnchant(new ItemStack(ModItems.PICKAXE)), "mending");
		check(helper, new ItemStack(ModItems.HELMET).isEnchantable(), "helmet enchanting table");
		helper.succeed();
	}

	@GameTest
	public void veinMinerWithAutoSmelt(GameTestHelper helper) {
		for (int x = 1; x <= 4; x++) {
			helper.setBlock(new BlockPos(x, 2, 1), Blocks.IRON_ORE);
		}
		ServerPlayer player = miner(helper, ModItems.PICKAXE);
		player.getMainHandItem().enchant(enchantment(helper, ModEnchantments.VEIN_MINER), 1);
		player.getMainHandItem().enchant(enchantment(helper, ModEnchantments.AUTO_SMELT), 1);
		player.gameMode.destroyBlock(helper.absolutePos(new BlockPos(1, 2, 1)));
		for (int x = 1; x <= 4; x++) {
			helper.assertBlockPresent(Blocks.AIR, new BlockPos(x, 2, 1));
		}
		helper.assertItemEntityPresent(Items.IRON_INGOT, new BlockPos(2, 2, 1), 5.0);
		helper.assertItemEntityNotPresent(Items.RAW_IRON, new BlockPos(2, 2, 1), 5.0);
		helper.succeed();
	}

	@GameTest
	public void treeFellerCutsWholeTreeButNotPlainLogs(GameTestHelper helper) {
		for (int y = 1; y <= 4; y++) {
			helper.setBlock(new BlockPos(1, y, 1), Blocks.OAK_LOG);
			helper.setBlock(new BlockPos(5, y, 5), Blocks.OAK_LOG);
		}
		helper.setBlock(new BlockPos(1, 5, 1), Blocks.OAK_LEAVES);
		ServerPlayer player = miner(helper, ModItems.AXE);
		player.getMainHandItem().enchant(enchantment(helper, ModEnchantments.TREE_FELLER), 1);
		player.gameMode.destroyBlock(helper.absolutePos(new BlockPos(1, 1, 1)));
		player.gameMode.destroyBlock(helper.absolutePos(new BlockPos(5, 1, 5)));
		helper.assertBlockPresent(Blocks.AIR, new BlockPos(1, 4, 1));
		helper.assertBlockPresent(Blocks.OAK_LOG, new BlockPos(5, 2, 5));
		helper.succeed();
	}

	@GameTest
	public void solarGuardBurnsAttacker(GameTestHelper helper) {
		var victim = helper.spawnWithNoFreeWill(EntityType.PIG, new BlockPos(2, 2, 2));
		var attacker = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(3, 2, 2));
		ItemStack chest = new ItemStack(ModItems.CHESTPLATE);
		chest.enchant(enchantment(helper, ModEnchantments.SOLAR_GUARD), 1);
		victim.setItemSlot(EquipmentSlot.CHEST, chest);
		attacker.doHurtTarget(helper.getLevel(), victim);
		check(helper, attacker.getRemainingFireTicks() > 0, "attacker should burn");
		helper.succeed();
	}

	@GameTest(maxTicks = 100)
	public void fullSetGivesFortyHealth(GameTestHelper helper) {
		ServerPlayer player = helper.makeMockServerPlayerInLevel();
		player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ModItems.HELMET));
		player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ModItems.CHESTPLATE));
		player.setItemSlot(EquipmentSlot.LEGS, new ItemStack(ModItems.LEGGINGS));
		player.setItemSlot(EquipmentSlot.FEET, new ItemStack(ModItems.BOOTS));
		helper.runAfterDelay(30, () -> {
			check(helper, player.getMaxHealth() == 40.0F, "max health " + player.getMaxHealth());
			player.setItemSlot(EquipmentSlot.FEET, ItemStack.EMPTY);
			helper.runAfterDelay(30, () -> {
				check(helper, player.getMaxHealth() == 20.0F, "bonus removed " + player.getMaxHealth());
				helper.getLevel().getServer().getPlayerList().remove(player);
				helper.succeed();
			});
		});
	}

	@GameTest
	public void cosmicRecipesAndOresLoaded(GameTestHelper helper) {
		var recipes = helper.getLevel().getServer().getRecipeManager().getRecipes();
		for (String name : new String[] {"nebula_ingot", "singularity_ingot", "omnium_ingot", "restored_page",
				"omnium_bow_smithing", "omnium_boots_smithing", "lunarite_block"}) {
			check(helper, recipes.stream().anyMatch(r -> r.id().identifier().getPath().equals(name)), "recipe " + name);
		}
		ItemStack nebula = item("nebula_pickaxe");
		ItemStack singularity = item("singularity_pickaxe");
		var obsidrite = block("obsidrite_ore").defaultBlockState();
		var eclipsium = block("eclipsium_ore").defaultBlockState();
		check(helper, nebula.isCorrectToolForDrops(obsidrite), "nebula mines tier 2");
		check(helper, !new ItemStack(Items.NETHERITE_PICKAXE).isCorrectToolForDrops(obsidrite), "netherite blocked");
		check(helper, !nebula.isCorrectToolForDrops(eclipsium), "nebula blocked from tier 5");
		check(helper, singularity.isCorrectToolForDrops(eclipsium), "singularity mines tier 5");
		helper.succeed();
	}

	@GameTest
	public void singularityPickaxeMinesThreeByThree(GameTestHelper helper) {
		for (int x = 0; x <= 2; x++) {
			for (int y = 1; y <= 3; y++) {
				helper.setBlock(new BlockPos(x, y, 1), Blocks.STONE);
			}
		}
		ServerPlayer player = miner(helper, item("singularity_pickaxe").getItem());
		// Look horizontally along Z so the mined square is the X/Y plane.
		player.setYRot(helper.getTestRotation().rotate(net.minecraft.core.Direction.NORTH).toYRot());
		player.setXRot(0.0F);
		player.gameMode.destroyBlock(helper.absolutePos(new BlockPos(1, 2, 1)));
		helper.assertBlockPresent(Blocks.AIR, new BlockPos(0, 1, 1));
		helper.assertBlockPresent(Blocks.AIR, new BlockPos(2, 3, 1));
		helper.succeed();
	}

	@GameTest(maxTicks = 100)
	public void omniumSetIsUnbreakableAndFlies(GameTestHelper helper) {
		ServerPlayer player = helper.makeMockServerPlayerInLevel();
		player.setGameMode(GameType.SURVIVAL);
		player.setItemSlot(EquipmentSlot.HEAD, item("omnium_helmet"));
		player.setItemSlot(EquipmentSlot.CHEST, item("omnium_chestplate"));
		player.setItemSlot(EquipmentSlot.LEGS, item("omnium_leggings"));
		player.setItemSlot(EquipmentSlot.FEET, item("omnium_boots"));
		check(helper, !item("omnium_chestplate").isDamageableItem(), "unbreakable");
		helper.runAfterDelay(30, () -> {
			check(helper, player.getMaxHealth() == 120.0F, "max health " + player.getMaxHealth());
			check(helper, player.getAbilities().mayfly, "can fly");
			player.setItemSlot(EquipmentSlot.FEET, item("nebula_boots"));
			helper.runAfterDelay(30, () -> {
				check(helper, player.getMaxHealth() == 44.0F, "mixed set uses lowest tier " + player.getMaxHealth());
				check(helper, !player.getAbilities().mayfly, "flight removed");
				helper.getLevel().getServer().getPlayerList().remove(player);
				helper.succeed();
			});
		});
	}

	private static ItemStack item(String name) {
		return new ItemStack(BuiltInRegistries.ITEM.getValue(AstralithMod.id(name)));
	}

	private static net.minecraft.world.level.block.Block block(String name) {
		return BuiltInRegistries.BLOCK.getValue(AstralithMod.id(name));
	}
}
