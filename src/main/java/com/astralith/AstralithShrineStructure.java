package com.astralith;

import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

public class AstralithShrineStructure extends Structure {
	public static final MapCodec<AstralithShrineStructure> CODEC = RecordCodecBuilder.mapCodec(
			instance -> instance.group(
					settingsCodec(instance),
					Codec.STRING.fieldOf("mode").forGetter(s -> s.mode),
					Codec.STRING.optionalFieldOf("ore", "").forGetter(s -> s.ore)
			).apply(instance, AstralithShrineStructure::new));

	private final String mode;

	private final String ore;

	public AstralithShrineStructure(StructureSettings settings, String mode, String ore) {
		super(settings);
		this.mode = mode;
		this.ore = ore;
	}

	@Override
	protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
		ChunkPos chunk = context.chunkPos();
		int x = chunk.getMinBlockX() + 3;
		int z = chunk.getMinBlockZ() + 3;
		int y = switch (mode) {
			case "deep" -> -52 + context.random().nextInt(12);
			case "nether" -> 36 + context.random().nextInt(40);
			case "sky" -> 200 + context.random().nextInt(30);
			case "end" -> 70 + context.random().nextInt(20);
			case "ocean" -> context.chunkGenerator().getFirstOccupiedHeight(x + 4, z + 4,
					Heightmap.Types.OCEAN_FLOOR_WG, context.heightAccessor(), context.randomState());
			default -> context.chunkGenerator().getFirstOccupiedHeight(x + 4, z + 4,
					Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
		};
		boolean nether = mode.equals("nether");
		return Optional.of(new GenerationStub(new BlockPos(x + 4, y, z + 4),
				builder -> builder.addPiece(new ShrinePiece(x, y, z, nether, ore))));
	}

	@Override
	public StructureType<?> type() {
		return ModStructures.SHRINE;
	}
}
