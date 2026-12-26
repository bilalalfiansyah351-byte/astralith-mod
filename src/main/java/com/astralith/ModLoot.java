package com.astralith;

import java.util.Set;

import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;

public final class ModLoot {
	private static final Set<String> PRIORITY = Set.of(
			"chests/ancient_city", "chests/end_city_treasure", "chests/bastion_treasure", "chests/bastion_other",
			"chests/stronghold_corridor", "chests/stronghold_crossing", "chests/nether_bridge",
			"chests/simple_dungeon", "chests/abandoned_mineshaft", "chests/buried_treasure");

	public static void init() {
		LootTableEvents.MODIFY.register((key, table, source, registries) -> {
			Identifier id = key.identifier();
			if (id.getNamespace().equals("minecraft")) {
				switch (id.getPath()) {
					case "chests/ancient_city" -> table.withPool(page("torn_page_1", 0.30F));
					case "chests/end_city_treasure" -> table.withPool(page("torn_page_2", 0.30F));
					case "entities/wither" -> {
						table.withPool(page("torn_page_3", 1.0F));
						table.withPool(LootPool.lootPool().add(entry(Cosmos.GENESIS_CORE, 1)));
					}
					default -> {
					}
				}
			}
			if (!isEligible(id)) {
				return;
			}
			boolean priority = id.getNamespace().equals("minecraft") && PRIORITY.contains(id.getPath());

			table.withPool(LootPool.lootPool()
					.when(LootItemRandomChanceCondition.randomChance(priority ? 0.20F : 0.06F))
					.add(entry(ModItems.ASTRALITH_INGOT, 10))
					.add(entry(ModItems.UPGRADE_TEMPLATE, 3)));

			table.withPool(LootPool.lootPool()
					.when(LootItemRandomChanceCondition.randomChance(priority ? 0.025F : 0.008F))
					.add(entry(ModItems.SWORD, 1))
					.add(entry(ModItems.PICKAXE, 1))
					.add(entry(ModItems.HELMET, 1))
					.add(entry(ModItems.CHESTPLATE, 1))
					.add(entry(ModItems.LEGGINGS, 1))
					.add(entry(ModItems.BOOTS, 1)));
		});
	}

	private static LootPool.Builder page(String name, float chance) {
		Item item = BuiltInRegistries.ITEM.getValue(AstralithMod.id(name));
		return LootPool.lootPool().when(LootItemRandomChanceCondition.randomChance(chance)).add(entry(item, 1));
	}

	private static boolean isEligible(Identifier id) {
		String path = id.getPath();
		return !id.getNamespace().equals(AstralithMod.MOD_ID)
				&& path.contains("chests/")
				&& !path.contains("empty")
				&& !path.contains("player")
				&& !path.contains("spawn_bonus");
	}

	private static net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer.Builder<?> entry(
			Item item, int weight) {
		return LootItem.lootTableItem(item).setWeight(weight);
	}
}
