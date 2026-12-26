package com.astralith;

import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/** Per-player saved flags, the starting guide book and the per-tick ability check. */
public final class Progress {
	public static final AttachmentType<Boolean> GOT_GUIDE = AttachmentRegistry.create(AstralithMod.id("got_guide"),
			builder -> builder.persistent(Codec.BOOL).copyOnDeath());
	public static final AttachmentType<Boolean> FLIGHT = AttachmentRegistry.create(AstralithMod.id("flight"),
			builder -> builder.persistent(Codec.BOOL).copyOnDeath());

	public static void init() {
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			ServerPlayer player = handler.getPlayer();
			if (!player.getAttachedOrElse(GOT_GUIDE, false)) {
				ItemStack book = GuideItem.book(false);
				if (!player.getInventory().add(book)) {
					player.drop(book, false);
				}
				player.setAttached(GOT_GUIDE, true);
			}
		});
		ServerTickEvents.END_SERVER_TICK.register(server ->
				server.getPlayerList().getPlayers().forEach(CosmicPowers::timeStop));
	}
}
