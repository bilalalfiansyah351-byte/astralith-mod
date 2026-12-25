package com.astralith;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;

public final class ModStructures {
	public static StructureType<AstralithShrineStructure> SHRINE;
	public static StructurePieceType SHRINE_PIECE;

	public static void init() {
		SHRINE_PIECE = Registry.register(BuiltInRegistries.STRUCTURE_PIECE, AstralithMod.id("shrine_piece"),
				(StructurePieceType.ContextlessType) ShrinePiece::new);
		StructureType<AstralithShrineStructure> type = () -> AstralithShrineStructure.CODEC;
		SHRINE = Registry.register(BuiltInRegistries.STRUCTURE_TYPE, AstralithMod.id("shrine"), type);
	}
}
