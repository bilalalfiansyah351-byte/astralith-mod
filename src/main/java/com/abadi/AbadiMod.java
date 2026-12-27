package com.abadi;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(AbadiMod.MODID)
public class AbadiMod {
	public static final String MODID = "abadi";

	public AbadiMod() {
		var bus = FMLJavaModLoadingContext.get().getModEventBus();
		ModItems.ITEMS.register(bus);
		ModItems.TABS.register(bus);
		MinecraftForge.EVENT_BUS.register(Immortality.class);
	}
}
