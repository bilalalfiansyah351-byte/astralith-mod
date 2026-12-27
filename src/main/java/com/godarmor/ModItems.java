package com.godarmor;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Unit;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;

public final class ModItems {
	private static final List<Item> ALL = new ArrayList<>();
	private static final TagKey<Item> REPAIR = TagKey.create(Registries.ITEM, GodArmorMod.id("repair"));
	private static final ResourceKey<EquipmentAsset> ASSET = ResourceKey.create(EquipmentAssets.ROOT_ID,
			GodArmorMod.id("immortal"));
	private static final ArmorMaterial MATERIAL = new ArmorMaterial(100,
			Map.of(ArmorType.HELMET, 10, ArmorType.CHESTPLATE, 15, ArmorType.LEGGINGS, 12,
					ArmorType.BOOTS, 10, ArmorType.BODY, 30),
			30, SoundEvents.ARMOR_EQUIP_NETHERITE, 20.0F, 0.25F, REPAIR, ASSET);

	public static final Item HELMET = armor("immortal_helmet", ArmorType.HELMET);
	public static final Item CHESTPLATE = armor("immortal_chestplate", ArmorType.CHESTPLATE);
	public static final Item LEGGINGS = armor("immortal_leggings", ArmorType.LEGGINGS);
	public static final Item BOOTS = armor("immortal_boots", ArmorType.BOOTS);

	private static Item armor(String name, ArmorType type) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, GodArmorMod.id(name));
		Item.Properties properties = new Item.Properties().setId(key).fireResistant().rarity(Rarity.EPIC)
				.component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)
				.humanoidArmor(MATERIAL, type)
				.component(DataComponents.UNBREAKABLE, Unit.INSTANCE);
		Item item = Registry.register(BuiltInRegistries.ITEM, key, new Item(properties));
		ALL.add(item);
		return item;
	}

	public static void init() {
		CreativeModeTab tab = FabricItemGroup.builder()
				.title(Component.translatable("itemGroup.godarmor"))
				.icon(() -> new ItemStack(CHESTPLATE))
				.displayItems((params, output) -> ALL.forEach(output::accept))
				.build();
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, GodArmorMod.id("main"), tab);
	}
}
