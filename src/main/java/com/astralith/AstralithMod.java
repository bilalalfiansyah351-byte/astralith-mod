package com.astralith;

import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;

public class AstralithMod implements ModInitializer {
	public static final String MOD_ID = "astralith";

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		ModBlocks.init();
		Cosmos.init();
		ModItems.init();
		ModWorldgen.init();
		ModStructures.init();
		ModLoot.init();
		SetBonus.init();
		ModEnchantments.init();
		OmniumBowItem.init();
		Progress.init();
	}
}
