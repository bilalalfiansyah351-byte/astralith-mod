package com.astralith;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBlockTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

public final class ModEnchantments {
	public static final ResourceKey<Enchantment> SOLAR_GUARD = key("solar_guard");
	public static final ResourceKey<Enchantment> AUTO_SMELT = key("auto_smelt");
	public static final ResourceKey<Enchantment> VEIN_MINER = key("vein_miner");
	public static final ResourceKey<Enchantment> TREE_FELLER = key("tree_feller");

	private static final int VEIN_LIMIT = 64;
	private static final int TREE_LIMIT = 256;
	// Blocks broken by these enchantments must not start another chain.
	private static boolean chaining;

	private static ResourceKey<Enchantment> key(String name) {
		return ResourceKey.create(Registries.ENCHANTMENT, AstralithMod.id(name));
	}

	public static boolean has(ItemStack stack, ResourceKey<Enchantment> enchantment) {
		return stack.getEnchantments().keySet().stream().anyMatch(holder -> holder.is(enchantment));
	}

	public static void init() {
		PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, blockEntity) -> {
			if (chaining || player.isShiftKeyDown() || !(player instanceof ServerPlayer serverPlayer)) {
				return;
			}
			ItemStack tool = player.getMainHandItem();
			int tier = Cosmos.tier(tool);
			int radius = CosmicDiggerItem.radius(tool);
			boolean ore = state.is(ConventionalBlockTags.ORES);
			if (tier >= 4 && state.getBlock() instanceof CropBlock crop && crop.isMaxAge(state)) {
				level.setBlockAndUpdate(pos, crop.getStateForAge(0));
			} else if ((has(tool, VEIN_MINER) || (tier >= 3 && tool.is(ItemTags.PICKAXES))) && ore) {
				breakAll(serverPlayer, connected((ServerLevel) level, pos, state, VEIN_LIMIT));
			} else if ((has(tool, TREE_FELLER) || (tier >= 2 && tool.is(ItemTags.AXES))) && state.is(BlockTags.LOGS)) {
				List<BlockPos> logs = connected((ServerLevel) level, pos, state, TREE_LIMIT);
				// Only natural trees: a log house has no non-persistent leaves next to it.
				if (isTree((ServerLevel) level, pos, logs)) {
					breakAll(serverPlayer, logs);
				}
			} else if (radius > 0 && tool.isCorrectToolForDrops(state)) {
				breakAll(serverPlayer, area(serverPlayer, (ServerLevel) level, pos, radius, tool));
			}
		});

		LootTableEvents.MODIFY_DROPS.register((table, context, drops) -> {
			ItemStack tool = context.getOptionalParameter(LootContextParams.TOOL);
			if (tool == null || context.getOptionalParameter(LootContextParams.BLOCK_STATE) == null
					|| !(has(tool, AUTO_SMELT) || (Cosmos.tier(tool) >= 1 && tool.is(ItemTags.PICKAXES)
							&& !hasSilkTouch(tool)))) {
				return;
			}
			ServerLevel level = context.getLevel();
			drops.replaceAll(stack -> smelt(level, stack));
		});
	}

	private static boolean hasSilkTouch(ItemStack stack) {
		return stack.getEnchantments().keySet().stream().anyMatch(holder -> holder.is(Enchantments.SILK_TOUCH));
	}

	/** A square facing the player, limited to blocks the tool is meant for. */
	private static List<BlockPos> area(ServerPlayer player, ServerLevel level, BlockPos origin, int radius, ItemStack tool) {
		boolean vertical = Math.abs(player.getXRot()) > 45;
		boolean alongX = player.getDirection().getAxis() == Direction.Axis.X;
		List<BlockPos> found = new ArrayList<>();
		for (int a = -radius; a <= radius; a++) {
			for (int b = -radius; b <= radius; b++) {
				BlockPos next = vertical ? origin.offset(a, 0, b)
						: alongX ? origin.offset(0, b, a) : origin.offset(a, b, 0);
				BlockState state = level.getBlockState(next);
				if (!next.equals(origin) && !state.isAir() && state.getDestroySpeed(level, next) >= 0
						&& level.getBlockEntity(next) == null && tool.isCorrectToolForDrops(state)) {
					found.add(next);
				}
			}
		}
		return found;
	}

	private static ItemStack smelt(ServerLevel level, ItemStack stack) {
		SingleRecipeInput input = new SingleRecipeInput(stack);
		return level.recipeAccess().getRecipeFor(RecipeType.SMELTING, input, level)
				.map(recipe -> recipe.value().assemble(input, level.registryAccess()))
				.filter(result -> !result.isEmpty())
				.map(result -> result.copyWithCount(result.getCount() * stack.getCount()))
				.orElse(stack);
	}

	/** Blocks of the same type touching the origin (diagonals included), origin excluded. */
	private static List<BlockPos> connected(ServerLevel level, BlockPos origin, BlockState type, int limit) {
		List<BlockPos> found = new ArrayList<>();
		Set<BlockPos> seen = new HashSet<>();
		ArrayDeque<BlockPos> queue = new ArrayDeque<>();
		seen.add(origin);
		queue.add(origin);
		while (!queue.isEmpty() && found.size() < limit) {
			BlockPos current = queue.poll();
			for (BlockPos near : BlockPos.betweenClosed(current.offset(-1, -1, -1), current.offset(1, 1, 1))) {
				BlockPos next = near.immutable();
				if (found.size() < limit && seen.add(next) && level.getBlockState(next).is(type.getBlock())) {
					found.add(next);
					queue.add(next);
				}
			}
		}
		return found;
	}

	private static boolean isTree(ServerLevel level, BlockPos origin, List<BlockPos> logs) {
		List<BlockPos> all = new ArrayList<>(logs);
		all.add(origin);
		for (BlockPos log : all) {
			for (BlockPos near : BlockPos.betweenClosed(log.offset(-1, 0, -1), log.offset(1, 1, 1))) {
				BlockState state = level.getBlockState(near);
				boolean naturalLeaves = state.getBlock() instanceof LeavesBlock && !state.getValue(LeavesBlock.PERSISTENT);
				if (naturalLeaves || state.is(BlockTags.WART_BLOCKS)) {
					return true;
				}
			}
		}
		return false;
	}

	private static void breakAll(ServerPlayer player, List<BlockPos> positions) {
		chaining = true;
		try {
			for (BlockPos pos : positions) {
				ItemStack tool = player.getMainHandItem();
				// Stop before the tool would break.
				if (tool.isEmpty() || (tool.isDamageableItem() && tool.getDamageValue() >= tool.getMaxDamage() - 1)) {
					break;
				}
				player.gameMode.destroyBlock(pos);
			}
		} finally {
			chaining = false;
		}
	}
}
