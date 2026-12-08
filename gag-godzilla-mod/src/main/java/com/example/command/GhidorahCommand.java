package com.example.command;

import com.example.entity.Godzilla;
import com.example.entity.GhidorahAbility;
import com.example.entity.KingGhidorah;
import com.example.event.GodzillaAlert;
import com.example.event.GodzillaEvents;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

/** /ghidorah spawn | fight | remove | ability <name> */
public final class GhidorahCommand {
	private GhidorahCommand() {
	}

	public static void register() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
			LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("ghidorah");
			root.then(Commands.literal("spawn").executes(ctx -> spawn(ctx.getSource())));
			root.then(Commands.literal("fight").executes(ctx -> fight(ctx.getSource())));
			root.then(Commands.literal("remove").executes(ctx -> remove(ctx.getSource())));
			LiteralArgumentBuilder<CommandSourceStack> ab = Commands.literal("ability");
			for (GhidorahAbility a : GhidorahAbility.values()) {
				if (a == GhidorahAbility.NONE) {
					continue;
				}
				ab.then(Commands.literal(a.commandName()).executes(ctx -> ability(ctx.getSource(), a)));
			}
			root.then(ab);
			dispatcher.register(root);
		});
	}

	private static void say(CommandSourceStack source, String text) {
		source.sendSuccess(() -> Component.literal(text), true);
	}

	/** Punkt "ahead" Blöcke vor dem Spieler, seitlich versetzt um "side" Blöcke. */
	private static Vec3 spot(CommandSourceStack source, double ahead, double side) {
		Vec3 pos = source.getPosition();
		Vec2 rot = source.getRotation();
		float rad = rot.y * ((float) Math.PI / 180F);
		double fx = -Mth.sin(rad);
		double fz = Mth.cos(rad);
		return new Vec3(pos.x + fx * ahead - fz * side, pos.y, pos.z + fz * ahead + fx * side);
	}

	private static int spawn(CommandSourceStack source) {
		ServerLevel level = source.getLevel();
		Vec3 p = spot(source, 90.0, 0.0);
		int ground = level.getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(p.x), Mth.floor(p.z));
		GodzillaAlert.trigger(source.getServer(), "KING GHIDORAH HAS ARRIVED");
		GodzillaEvents.spawnGhidorah(level, p.x, ground + 70.0, p.z, source.getRotation().y + 180.0F);
		say(source, "King Ghidorah ist erschienen!");
		return 1;
	}

	/** Beide Monster, einander gegenüber, und sofort im Kampf. */
	private static int fight(CommandSourceStack source) {
		ServerLevel level = source.getLevel();
		float yaw = source.getRotation().y;
		Vec3 a = spot(source, 110.0, -60.0);
		Vec3 b = spot(source, 110.0, 60.0);
		int ga = level.getHeight(Heightmap.Types.OCEAN_FLOOR, Mth.floor(a.x), Mth.floor(a.z));
		int gb = level.getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(b.x), Mth.floor(b.z));
		GodzillaAlert.trigger(source.getServer(), "GODZILLA AND KING GHIDORAH HAVE ARRIVED");
		Godzilla godzilla = GodzillaEvents.spawn(level, a.x, ga, a.z, yaw - 90.0F, false);
		KingGhidorah gh = GodzillaEvents.spawnGhidorah(level, b.x, gb + 60.0, b.z, yaw + 90.0F);
		godzilla.setTarget(gh);
		gh.setTarget(godzilla);
		say(source, "Der Kampf der Titanen beginnt!");
		return 1;
	}

	private static int remove(CommandSourceStack source) {
		int n = 0;
		for (KingGhidorah g : GodzillaEvents.findGhidorahs(source.getLevel())) {
			g.discard();
			n++;
		}
		say(source, n + " King Ghidorah entfernt.");
		return n;
	}

	private static int ability(CommandSourceStack source, GhidorahAbility a) {
		Vec3 pos = source.getPosition();
		KingGhidorah best = null;
		double bestDist = Double.MAX_VALUE;
		for (KingGhidorah g : GodzillaEvents.findGhidorahs(source.getLevel())) {
			double d = g.position().distanceToSqr(pos);
			if (d < bestDist) {
				bestDist = d;
				best = g;
			}
		}
		if (best == null) {
			source.sendFailure(Component.literal("Es gibt keinen King Ghidorah. Nutze erst /ghidorah spawn."));
			return 0;
		}
		best.forceAbility(a);
		say(source, "King Ghidorah nutzt: " + a.commandName());
		return 1;
	}
}
