package com.astralith;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.level.Level;

/** Using the guide (or the restored page) hands out the written book it stands for. */
public class GuideItem extends Item {
	private final boolean secret;

	public GuideItem(Properties properties, boolean secret) {
		super(properties);
		this.secret = secret;
	}

	@Override
	public ItemStack getRecipeRemainder(ItemStack stack) {
		return secret ? stack.copyWithCount(1) : ItemStack.EMPTY;
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (!level.isClientSide()) {
			ItemStack book = book(secret);
			if (!player.getInventory().add(book)) {
				player.drop(book, false);
			}
			player.getCooldowns().addCooldown(player.getItemInHand(hand), 40);
		}
		return InteractionResult.SUCCESS;
	}

	public static ItemStack book(boolean secret) {
		String[] pages = secret ? SECRET : MAIN;
		List<Filterable<Component>> content = new ArrayList<>();
		for (String page : pages) {
			content.add(Filterable.passThrough(Component.literal(page)));
		}
		ItemStack book = new ItemStack(Items.WRITTEN_BOOK);
		book.set(DataComponents.WRITTEN_BOOK_CONTENT, new WrittenBookContent(
				Filterable.passThrough(secret ? "Rahasia Terakhir" : "Kitab Cosmoforge"), "Cosmoforge", 0, content, true));
		return book;
	}

	private static final String[] MAIN = {
			"KITAB COSMOFORGE\n\nLima tier cahaya menunggumu.\n\nSetiap tier mewarisi semua efek tier sebelumnya.",
			"AWAL\n\nTambang Astralith (pickaxe netherite).\n\nAstrarite = Astralith Ingot + Netherite Ingot.",
			"ALLOY\n\n4 ingot berbeda dalam satu tier = 1 ingot tier.\n\nUpgrade di Smithing Table: Template Astralith + gear lama + ingot tier.",
			"NEBULA\nLunarite: Overworld\nZephyrite: Overworld\nSolarite: Kuil Matahari (gurun)\nAquarite: Reruntuhan Tenggelam (laut)",
			"INFERNO\nPyronite: Nether\nVoltite: Nether\nBloodstone: Altar Darah (Nether)\nObsidrite: Benteng Magma (Nether)",
			"VOID\nVoidium: End\nGravitite: End\nChronite: Menara Jam (End)\nPhantomite: Katakomba (Deep Dark)",
			"CELESTIAL\nVerdantium, Cryonite, Fortunite: Overworld, sangat dalam\nAetherium: Kapal Langit (tinggi di atas gunung)",
			"SINGULARITY\nNovaite: End\nQuasarite: Nether\nEclipsium: Observatorium (End)\nGenesis Core: Wither",
			"EFEK ARMOR\n1: night vision, lompat, napas air\n2: ledakan api saat sekarat\n3: selamat dari void, magnet, hilang saat sneak",
			"4: tanpa damage jatuh, perisai, bersih efek buruk\n5: sneak untuk menyedot monster",
			"EFEK ALAT\n1: auto lebur\n2: pedang membakar, axe tebang pohon\n3: vein miner\n4: tanam ulang\n5: gali 3x3",
			"HALAMAN TERAKHIR\n\n~~~ sobek ~~~\n\n...tiga potong... Kota Kuno... kota di ujung dunia... tulang penyihir tiga kepala..."};

	private static final String[] SECRET = {
			"RAHASIA TERAKHIR\n\nOmnium: cahaya dari semua cahaya.",
			"OMNIUM INGOT\n\n5 block tier (Nebula sampai Singularity) + 1 Astralith Block + halaman ini = 4 ingot.\n\nHalaman ini tidak habis.",
			"TEMPLATE\n\nGenesis Core di tengah, 4 Nether Star, 4 Diamond Block.",
			"UPGRADE\n\nTemplate Omnium + gear Singularity + Omnium Ingot.\n\nBusur: Singularity Sword + Omnium Ingot.",
			"KEKUATAN\nTerbang, 60 hati, sneak 2x: Time Stop.\nPickaxe/shovel: sneak + klik kanan ganti mode.\nPedang: klik kanan tebasan jauh.",
			"BUSUR STARFALL\nTanpa panah, mengejar monster.\nTarik penuh: 7 panah.\nSneak + tarik penuh: hujan meteor."};
}
