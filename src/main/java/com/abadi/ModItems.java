package com.abadi;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
	public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, AbadiMod.MODID);
	public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB,
			AbadiMod.MODID);

	public static final RegistryObject<Item> HELMET = armor("abadi_helmet", ArmorItem.Type.HELMET);
	public static final RegistryObject<Item> CHESTPLATE = armor("abadi_chestplate", ArmorItem.Type.CHESTPLATE);
	public static final RegistryObject<Item> LEGGINGS = armor("abadi_leggings", ArmorItem.Type.LEGGINGS);
	public static final RegistryObject<Item> BOOTS = armor("abadi_boots", ArmorItem.Type.BOOTS);

	static {
		TABS.register("main", () -> CreativeModeTab.builder()
				.title(Component.translatable("itemGroup.abadi"))
				.icon(() -> new ItemStack(CHESTPLATE.get()))
				.displayItems((params, output) -> ITEMS.getEntries().forEach(item -> output.accept(item.get())))
				.build());
	}

	private static RegistryObject<Item> armor(String name, ArmorItem.Type type) {
		return ITEMS.register(name, () -> new AbadiArmorItem(type));
	}
}
