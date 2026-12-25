package com.astralith;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public final class ModWorldgen {
	public static void init() {
		add("ore_astralith_overworld", BiomeSelectors.foundInOverworld());
		// Richer in the three favoured biomes, sparse in the two forests.
		add("ore_astralith_nether_rich", BiomeSelectors.includeByKey(
				Biomes.NETHER_WASTES, Biomes.SOUL_SAND_VALLEY, Biomes.BASALT_DELTAS));
		add("ore_astralith_nether_sparse", BiomeSelectors.includeByKey(
				Biomes.CRIMSON_FOREST, Biomes.WARPED_FOREST));
	}

	private static void add(String name,
			java.util.function.Predicate<net.fabricmc.fabric.api.biome.v1.BiomeSelectionContext> selector) {
		ResourceKey<PlacedFeature> key = ResourceKey.create(Registries.PLACED_FEATURE, AstralithMod.id(name));
		BiomeModifications.addFeature(selector, GenerationStep.Decoration.UNDERGROUND_DECORATION, key);
	}
}
