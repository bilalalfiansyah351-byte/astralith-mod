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
					Codec.STRING.fieldOf("mode").forGetter(s -> s.mode)
			).apply(instance, AstralithShrineStructure::new));

	private final String mode;

	public AstralithShrineStructure(StructureSettings settings, String mode) {
		super(settings);
		this.mode = mode;
	}

	@Override
	protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
		ChunkPos chunk = context.chunkPos();
		int x = chunk.getMinBlockX() + 3;
		int z = chunk.getMinBlockZ() + 3;
		int y = switch (mode) {
			case "deep" -> -52 + context.random().nextInt(12);
			case "nether" -> 36 + context.random().nextInt(40);
			default -> context.chunkGenerator().getFirstOccupiedHeight(x + 4, z + 4,
					Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
		};
		boolean nether = mode.equals("nether");
		return Optional.of(new GenerationStub(new BlockPos(x + 4, y, z + 4),
				builder -> builder.addPiece(new ShrinePiece(x, y, z, nether))));
	}

	@Override
	public StructureType<?> type() {
		return ModStructures.SHRINE;
	}
}
