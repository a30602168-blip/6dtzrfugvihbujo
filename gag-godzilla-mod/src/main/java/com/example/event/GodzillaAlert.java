package com.example.event;

import com.example.sound.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;

/**
 * Die Warnung an alle Spieler: roter, blinkender Text, rote Leiste ganz oben und Alarm-Sirene.
 */
public final class GodzillaAlert {
	private static final int DURATION = 220;
	private static final String TITLE = "WARNING TO ALL CITIZENS";
	private static String subtitle = "GODZILLA HAS ARRIVED";

	private static int ticksLeft;
	private static ServerBossEvent bar;

	private GodzillaAlert() {
	}

	public static void trigger(MinecraftServer server) {
		trigger(server, "GODZILLA HAS ARRIVED");
	}

	public static void trigger(MinecraftServer server, String text) {
		subtitle = text;
		ticksLeft = DURATION;
		if (bar != null) {
			bar.removeAllPlayers();
		}
		bar = new ServerBossEvent(text(TITLE + " - " + subtitle, true), BossEvent.BossBarColor.RED,
			BossEvent.BossBarOverlay.PROGRESS);
		bar.setProgress(1.0F);
		for (ServerPlayer p : server.getPlayerList().getPlayers()) {
			bar.addPlayer(p);
			p.connection.send(new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(ModSounds.ALARM),
				SoundSource.MASTER, p.getX(), p.getY(), p.getZ(), 1.0F, 1.0F, p.getRandom().nextLong()));
		}
		sendTitles(server, true);
	}

	public static void tick(MinecraftServer server) {
		if (ticksLeft <= 0) {
			return;
		}
		ticksLeft--;
		if (bar != null) {
			bar.setProgress(ticksLeft / (float) DURATION);
			if (ticksLeft % 10 == 0) {
				bar.setName(text(TITLE + " - " + subtitle, (ticksLeft / 10) % 2 == 0));
			}
			for (ServerPlayer p : server.getPlayerList().getPlayers()) {
				bar.addPlayer(p); // wer später beitritt, sieht sie auch
			}
		}
		if (ticksLeft % 10 == 0 && ticksLeft > 20) {
			sendTitles(server, (ticksLeft / 10) % 2 == 0);
		}
		if (ticksLeft <= 0 && bar != null) {
			bar.removeAllPlayers();
			bar = null;
		}
	}

	private static Component text(String s, boolean bright) {
		return Component.literal(s).withStyle(ChatFormatting.BOLD, bright ? ChatFormatting.RED : ChatFormatting.DARK_RED);
	}

	private static void sendTitles(MinecraftServer server, boolean bright) {
		ClientboundSetTitlesAnimationPacket timing = new ClientboundSetTitlesAnimationPacket(0, 14, 6);
		ClientboundSetSubtitleTextPacket sub = new ClientboundSetSubtitleTextPacket(text(subtitle, bright));
		ClientboundSetTitleTextPacket title = new ClientboundSetTitleTextPacket(text(TITLE, bright));
		for (ServerPlayer p : server.getPlayerList().getPlayers()) {
			p.connection.send(timing);
			p.connection.send(sub);
			p.connection.send(title);
		}
	}
}
