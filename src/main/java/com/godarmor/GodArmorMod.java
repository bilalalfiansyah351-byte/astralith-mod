package com.godarmor;

import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;

public class GodArmorMod implements ModInitializer {
	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath("godarmor", path);
	}

	@Override
	public void onInitialize() {
		ModItems.init();
		Powers.init();
	}
}
