package com.astralith;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SmithingTemplateItem;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.level.block.Block;

public final class ModItems {
	private static final List<Item> ALL = new ArrayList<>();

	public static final TagKey<Item> REPAIR = TagKey.create(Registries.ITEM, AstralithMod.id("astralith_repair"));
	public static final TagKey<Block> INCORRECT = TagKey.create(Registries.BLOCK,
			AstralithMod.id("incorrect_for_astralith_tool"));

	// durability, mining speed, damage bonus, enchantability
	public static final ToolMaterial TOOL = new ToolMaterial(INCORRECT, 5000, 40.0F, 10.0F, 22, REPAIR);

	public static final ResourceKey<EquipmentAsset> ASSET = ResourceKey.create(EquipmentAssets.ROOT_ID,
			AstralithMod.id("astralith"));
	public static final ArmorMaterial ARMOR = new ArmorMaterial(140,
			Map.of(ArmorType.HELMET, 5, ArmorType.CHESTPLATE, 11, ArmorType.LEGGINGS, 8,
					ArmorType.BOOTS, 4, ArmorType.BODY, 22),
			22, SoundEvents.ARMOR_EQUIP_NETHERITE, 6.0F, 0.25F, REPAIR, ASSET);

	public static final Item RAW_ASTRALITH = register("raw_astralith", Item::new, base());
	public static final Item ASTRALITH_INGOT = register("astralith_ingot", Item::new, base());
	public static final Item ASTRARITE_INGOT = register("astrarite_ingot", Item::new, base().rarity(Rarity.EPIC));
	public static final Item UPGRADE_TEMPLATE = register("astralith_upgrade_smithing_template",
			ModItems::createTemplate, base().rarity(Rarity.EPIC));

	// Shown attack damage = 1 (player) + 10 (material) + value below.
	public static final Item SWORD = register("astralith_sword", AstralithSwordItem::new,
			gear().sword(TOOL, 5.0F, -1.8F));
	public static final Item PICKAXE = register("astralith_pickaxe", Item::new,
			gear().pickaxe(TOOL, -1.0F, -2.6F));
	public static final Item AXE = register("astralith_axe", p -> new AxeItem(TOOL, 7.0F, -2.8F, p), gear());
	public static final Item SHOVEL = register("astralith_shovel", p -> new ShovelItem(TOOL, 0.0F, -2.8F, p), gear());
	public static final Item HOE = register("astralith_hoe", p -> new HoeItem(TOOL, -6.0F, 0.0F, p), gear());

	public static final Item HELMET = armor("astralith_helmet", ArmorType.HELMET);
	public static final Item CHESTPLATE = armor("astralith_chestplate", ArmorType.CHESTPLATE);
	public static final Item LEGGINGS = armor("astralith_leggings", ArmorType.LEGGINGS);
	public static final Item BOOTS = armor("astralith_boots", ArmorType.BOOTS);

	static {
		blockItem("astralith_ore", ModBlocks.ASTRALITH_ORE);
		blockItem("deepslate_astralith_ore", ModBlocks.DEEPSLATE_ASTRALITH_ORE);
		blockItem("nether_astralith_ore", ModBlocks.NETHER_ASTRALITH_ORE);
		blockItem("astralith_block", ModBlocks.ASTRALITH_BLOCK);
	}

	private static Item.Properties base() {
		return new Item.Properties().fireResistant().rarity(Rarity.RARE);
	}

	private static Item.Properties gear() {
		// The glint override is what makes worn armor shimmer; armor layers cannot be animated.
		return new Item.Properties().fireResistant().rarity(Rarity.EPIC)
				.component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
	}

	private static Item armor(String name, ArmorType type) {
		return register(name, Item::new, gear().humanoidArmor(ARMOR, type));
	}

	private static void blockItem(String name, Block block) {
		register(name, p -> new BlockItem(block, p), base().useBlockDescriptionPrefix());
	}

	private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, AstralithMod.id(name));
		Item item = Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
		ALL.add(item);
		return item;
	}

	private static Item createTemplate(Item.Properties properties) {
		return new SmithingTemplateItem(
				text("applies_to").withStyle(ChatFormatting.BLUE),
				text("ingredients").withStyle(ChatFormatting.BLUE),
				text("base_slot"),
				text("additions_slot"),
				slots("helmet", "sword", "chestplate", "pickaxe", "leggings", "axe", "boots", "hoe", "shovel"),
				slots("ingot"),
				properties);
	}

	private static net.minecraft.network.chat.MutableComponent text(String key) {
		return Component.translatable("item.astralith.smithing_template." + key);
	}

	private static List<Identifier> slots(String... names) {
		List<Identifier> ids = new ArrayList<>();
		for (String name : names) {
			ids.add(Identifier.withDefaultNamespace("container/slot/" + name));
		}
		return ids;
	}

	public static void init() {
		CreativeModeTab tab = FabricItemGroup.builder()
				.title(Component.translatable("itemGroup.astralith"))
				.icon(() -> new ItemStack(SWORD))
				.displayItems((params, output) -> ALL.forEach(output::accept))
				.build();
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, AstralithMod.id("main"), tab);
	}
}
