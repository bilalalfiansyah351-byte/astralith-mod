package com.godarmor;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(GodArmorMod.MODID)
public class GodArmorMod {
	public static final String MODID = "godarmor";

	public GodArmorMod() {
		var bus = FMLJavaModLoadingContext.get().getModEventBus();
		ModItems.ITEMS.register(bus);
		ModItems.TABS.register(bus);
		MinecraftForge.EVENT_BUS.register(Powers.class);
	}
}
