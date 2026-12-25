package com.astralith;

import java.util.function.Function;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public final class ModBlocks {
	public static final Block ASTRALITH_ORE = register("astralith_ore",
			p -> new DropExperienceBlock(UniformInt.of(4, 8), p), ore(SoundType.STONE, 30.0F));
	public static final Block DEEPSLATE_ASTRALITH_ORE = register("deepslate_astralith_ore",
			p -> new DropExperienceBlock(UniformInt.of(4, 8), p), ore(SoundType.DEEPSLATE, 35.0F));
	public static final Block NETHER_ASTRALITH_ORE = register("nether_astralith_ore",
			p -> new DropExperienceBlock(UniformInt.of(4, 8), p), ore(SoundType.NETHER_GOLD_ORE, 30.0F));
	public static final Block ASTRALITH_BLOCK = register("astralith_block", Block::new,
			BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).strength(60.0F, 1200.0F)
					.requiresCorrectToolForDrops().sound(SoundType.NETHERITE_BLOCK).lightLevel(s -> 7));

	private static BlockBehaviour.Properties ore(SoundType sound, float hardness) {
		return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).strength(hardness, 1200.0F)
				.requiresCorrectToolForDrops().sound(sound).lightLevel(s -> 4);
	}

	private static Block register(String name, Function<BlockBehaviour.Properties, Block> factory,
			BlockBehaviour.Properties properties) {
		ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, AstralithMod.id(name));
		return Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(properties.setId(key)));
	}

	public static void init() {
	}
}
