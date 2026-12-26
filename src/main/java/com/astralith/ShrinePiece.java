package com.astralith;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.storage.loot.LootTable;

public class ShrinePiece extends StructurePiece {
	public static final ResourceKey<LootTable> LOOT = ResourceKey.create(Registries.LOOT_TABLE,
			AstralithMod.id("chests/astralith_shrine"));

	private final boolean nether;

	private final String oreName;

	public ShrinePiece(int x, int y, int z, boolean nether, String oreName) {
		super(ModStructures.SHRINE_PIECE, 0, new BoundingBox(x, y, z, x + 8, y + 6, z + 8));
		this.nether = nether;
		this.oreName = oreName;
		setOrientation(Direction.SOUTH);
	}

	public ShrinePiece(CompoundTag tag) {
		super(ModStructures.SHRINE_PIECE, tag);
		this.nether = tag.getBooleanOr("Nether", false);
		this.oreName = tag.getStringOr("Ore", "");
	}

	@Override
	protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
		tag.putBoolean("Nether", nether);
		tag.putString("Ore", oreName);
	}

	@Override
	public void postProcess(WorldGenLevel level, StructureManager structures, ChunkGenerator generator,
			RandomSource random, BoundingBox box, ChunkPos chunkPos, BlockPos pos) {
		BlockState floor = (nether ? Blocks.POLISHED_BLACKSTONE_BRICKS : Blocks.DEEPSLATE_TILES).defaultBlockState();
		BlockState pillar = (nether ? Blocks.CHISELED_POLISHED_BLACKSTONE : Blocks.CHISELED_DEEPSLATE)
				.defaultBlockState();
		BlockState ore = (nether ? ModBlocks.NETHER_ASTRALITH_ORE : ModBlocks.DEEPSLATE_ASTRALITH_ORE)
				.defaultBlockState();
		if (!oreName.isEmpty()) {
			ore = BuiltInRegistries.BLOCK.getValue(AstralithMod.id(oreName)).defaultBlockState();
		}
		BlockState air = Blocks.AIR.defaultBlockState();

		generateBox(level, box, 0, 0, 0, 8, 0, 8, floor, floor, false);
		generateBox(level, box, 0, 1, 0, 8, 6, 8, air, air, false);

		for (int x : new int[] {0, 8}) {
			for (int z : new int[] {0, 8}) {
				generateBox(level, box, x, 1, z, x, 4, z, pillar, pillar, false);
				placeBlock(level, Blocks.CRYING_OBSIDIAN.defaultBlockState(), x, 5, z, box);
			}
		}

		// Central dais with the chest on top
		generateBox(level, box, 3, 1, 3, 5, 1, 5, floor, floor, false);
		placeBlock(level, ore, 3, 2, 3, box);
		placeBlock(level, ore, 5, 2, 5, box);
		placeBlock(level, ore, 1, 0, 4, box);
		placeBlock(level, ore, 7, 0, 4, box);
		placeBlock(level, Blocks.AMETHYST_BLOCK.defaultBlockState(), 4, 0, 4, box);
		if (!oreName.isEmpty()) {
			// Ore structures are the only source of their metal, so they hold a full cluster.
			generateBox(level, box, 3, 0, 3, 5, 0, 5, ore, ore, false);
		}
		createChest(level, box, random, 4, 2, 4, LOOT);
	}
}
