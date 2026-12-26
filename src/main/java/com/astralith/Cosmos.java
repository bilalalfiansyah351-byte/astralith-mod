package com.astralith;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Metals, the five cosmic tiers and Omnium. Tier 0 is Astrarite, 6 is Omnium. */
public final class Cosmos {
	public static final String[] TIERS = {"astralith", "nebula", "inferno", "void", "celestial", "singularity", "omnium"};
	public static final int OMNIUM = 6;

	/** Four metals per tier; Genesis Core (tier 5) has no ore and is registered separately. */
	public static final String[][] METALS = {
			{"lunarite", "solarite", "zephyrite", "aquarite"},
			{"pyronite", "bloodstone", "voltite", "obsidrite"},
			{"voidium", "gravitite", "chronite", "phantomite"},
			{"verdantium", "cryonite", "aetherium", "fortunite"},
			{"novaite", "quasarite", "eclipsium"}};

	private static final String[] GEAR = {"sword", "pickaxe", "axe", "shovel", "hoe", "helmet", "chestplate", "leggings", "boots"};
	private static final Map<Item, Integer> TIER_OF = new java.util.HashMap<>();
	public static final List<Item> OMNIUM_GEAR = new ArrayList<>();

	public static Item GENESIS_CORE;
	public static Item OMNIUM_BOW;
	public static Item OMNIUM_TEMPLATE;
	public static Item GUIDE;
	public static Item RESTORED_PAGE;

	public static void init() {
		for (String[] tier : METALS) {
			for (String metal : tier) {
				registerMetal(metal);
			}
		}
		GENESIS_CORE = ModItems.register("genesis_core", Item::new, rare());
		for (int tier = 1; tier <= OMNIUM; tier++) {
			registerTier(tier);
		}
		OMNIUM_BOW = ModItems.register("omnium_bow", OmniumBowItem::new, unbreakable(rare().stacksTo(1).enchantable(30)));
		TIER_OF.put(OMNIUM_BOW, OMNIUM);
		OMNIUM_GEAR.add(OMNIUM_BOW);
		OMNIUM_TEMPLATE = ModItems.register("omnium_upgrade_smithing_template", ModItems::createTemplate, rare());
		GUIDE = ModItems.register("cosmoforge_guide", p -> new GuideItem(p, false), new Item.Properties().stacksTo(1));
		for (int i = 1; i <= 3; i++) {
			ModItems.register("torn_page_" + i, Item::new, rare().stacksTo(16));
		}
		RESTORED_PAGE = ModItems.register("restored_page", p -> new GuideItem(p, true), rare().stacksTo(1));
	}

	private static Item.Properties rare() {
		return new Item.Properties().fireResistant().rarity(Rarity.EPIC);
	}

	private static Item.Properties unbreakable(Item.Properties properties) {
		return properties.component(DataComponents.UNBREAKABLE, Unit.INSTANCE)
				.component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
	}

	private static void registerMetal(String metal) {
		Block ore = ModBlocks.register(metal + "_ore", Block::new, BlockBehaviour.Properties.of()
				.strength(30.0F, 1200.0F).requiresCorrectToolForDrops().sound(SoundType.STONE).lightLevel(s -> 5));
		Block block = ModBlocks.register(metal + "_block", Block::new, BlockBehaviour.Properties.of()
				.strength(50.0F, 1200.0F).requiresCorrectToolForDrops().sound(SoundType.METAL).lightLevel(s -> 7));
		ModItems.blockItem(metal + "_ore", ore);
		ModItems.blockItem(metal + "_block", block);
		ModItems.register("raw_" + metal, Item::new, rare());
		ModItems.register(metal + "_ingot", Item::new, rare());
	}

	private static void registerTier(int tier) {
		String name = TIERS[tier];
		TagKey<Item> repair = TagKey.create(Registries.ITEM, AstralithMod.id(name + "_repair"));
		TagKey<Block> incorrect = TagKey.create(Registries.BLOCK, AstralithMod.id("incorrect_for_" + name + "_tool"));
		ToolMaterial tool = new ToolMaterial(incorrect, 5000 + tier * 3000, 40.0F + tier * 10, 10.0F + tier * 4,
				22 + tier * 2, repair);
		ResourceKey<EquipmentAsset> asset = ResourceKey.create(EquipmentAssets.ROOT_ID, AstralithMod.id(name));
		ArmorMaterial armor = new ArmorMaterial(140 + tier * 60,
				Map.of(ArmorType.HELMET, 5 + tier, ArmorType.CHESTPLATE, 11 + tier, ArmorType.LEGGINGS, 8 + tier,
						ArmorType.BOOTS, 4 + tier, ArmorType.BODY, 22 + tier),
				22 + tier * 2, SoundEvents.ARMOR_EQUIP_NETHERITE, 6.0F + tier, 0.25F, repair, asset);

		ModItems.register(name + "_ingot", Item::new, rare());
		Block block = ModBlocks.register(name + "_block", Block::new, BlockBehaviour.Properties.of()
				.strength(60.0F, 1200.0F).requiresCorrectToolForDrops().sound(SoundType.NETHERITE_BLOCK).lightLevel(s -> 10));
		ModItems.blockItem(name + "_block", block);

		for (String gear : GEAR) {
			String id = name + "_" + gear;
			Item.Properties p = rare().component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
			if (tier == OMNIUM) {
				p = unbreakable(p);
			}
			Item item = switch (gear) {
				case "sword" -> ModItems.register(id, CosmicSwordItem::new, p.sword(tool, 5.0F, -1.8F));
				case "pickaxe" -> ModItems.register(id, CosmicDiggerItem::new, p.pickaxe(tool, -1.0F, -2.6F));
				case "axe" -> ModItems.register(id, props -> new AxeItem(tool, 7.0F, -2.8F, props), p);
				case "shovel" -> ModItems.register(id, props -> new CosmicShovelItem(tool, props), p);
				case "hoe" -> ModItems.register(id, props -> new HoeItem(tool, -6.0F, 0.0F, props), p);
				case "helmet" -> ModItems.register(id, Item::new, p.humanoidArmor(armor, ArmorType.HELMET));
				case "chestplate" -> ModItems.register(id, Item::new, p.humanoidArmor(armor, ArmorType.CHESTPLATE));
				case "leggings" -> ModItems.register(id, Item::new, p.humanoidArmor(armor, ArmorType.LEGGINGS));
				default -> ModItems.register(id, Item::new, p.humanoidArmor(armor, ArmorType.BOOTS));
			};
			TIER_OF.put(item, tier);
			if (tier == OMNIUM) {
				OMNIUM_GEAR.add(item);
			}
		}
	}

	/** Tier of a cosmic tool or armor piece, or -1 for anything else. */
	public static int tier(ItemStack stack) {
		Item item = stack.getItem();
		if (item == ModItems.SWORD || item == ModItems.PICKAXE || item == ModItems.AXE || item == ModItems.SHOVEL
				|| item == ModItems.HOE || item == ModItems.HELMET || item == ModItems.CHESTPLATE
				|| item == ModItems.LEGGINGS || item == ModItems.BOOTS) {
			return 0;
		}
		return TIER_OF.getOrDefault(item, -1);
	}

	/** The lowest tier among the four worn pieces; -1 if the set is incomplete. */
	public static int armorTier(LivingEntity entity) {
		int lowest = OMNIUM;
		for (EquipmentSlot slot : new EquipmentSlot[] {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS,
				EquipmentSlot.FEET}) {
			lowest = Math.min(lowest, tier(entity.getItemBySlot(slot)));
		}
		return lowest;
	}
}
