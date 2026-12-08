package com.example.command;

import com.example.entity.Ability;
import com.example.entity.Godzilla;
import com.example.entity.GodzillaSettings;
import com.example.event.GodzillaAlert;
import com.example.event.GodzillaEvents;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

/**
 * /godzilla spawn | arrive | alert | remove | ability <name> | destruction <true|false> | random <true|false>
 */
public final class GodzillaCommand {
	private GodzillaCommand() {
	}

	public static void register() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
			LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("godzilla");
			root.then(Commands.literal("spawn").executes(ctx -> spawn(ctx.getSource())));
			root.then(Commands.literal("arrive").executes(ctx -> arrive(ctx.getSource())));
			root.then(Commands.literal("alert").executes(ctx -> {
				GodzillaAlert.trigger(ctx.getSource().getServer());
				return 1;
			}));
			root.then(Commands.literal("remove").executes(ctx -> remove(ctx.getSource())));

			LiteralArgumentBuilder<CommandSourceStack> ab = Commands.literal("ability");
			for (Ability a : Ability.values()) {
				if (a == Ability.NONE) {
					continue;
				}
				ab.then(Commands.literal(a.commandName()).executes(ctx -> ability(ctx.getSource(), a)));
			}
			root.then(ab);

			root.then(Commands.literal("destruction").then(Commands.argument("enabled", BoolArgumentType.bool())
				.executes(ctx -> {
					GodzillaSettings.destruction = BoolArgumentType.getBool(ctx, "enabled");
					say(ctx.getSource(), "Zerstörung: " + (GodzillaSettings.destruction ? "AN" : "AUS"));
					return 1;
				})));
			root.then(Commands.literal("random").then(Commands.argument("enabled", BoolArgumentType.bool())
				.executes(ctx -> {
					GodzillaSettings.randomArrivals = BoolArgumentType.getBool(ctx, "enabled");
					say(ctx.getSource(), "Zufälliges Auftauchen aus dem Meer: " + (GodzillaSettings.randomArrivals ? "AN" : "AUS"));
					return 1;
				})));
			dispatcher.register(root);
		});
	}

	private static void say(CommandSourceStack source, String text) {
		source.sendSuccess(() -> Component.literal(text), true);
	}

	private static int spawn(CommandSourceStack source) {
		ServerLevel level = source.getLevel();
		Vec3 pos = source.getPosition();
		Vec2 rot = source.getRotation();
		float yaw = rot.y;
		float rad = yaw * ((float) Math.PI / 180F);
		double x = pos.x - Mth.sin(rad) * 80.0;
		double z = pos.z + Mth.cos(rad) * 80.0;
		int y = level.getHeight(Heightmap.Types.OCEAN_FLOOR, (int) Math.floor(x), (int) Math.floor(z));
		GodzillaAlert.trigger(source.getServer());
		GodzillaEvents.spawn(level, x, y, z, yaw + 180.0F, false);
		say(source, "Godzilla ist erschienen!");
		return 1;
	}

	private static int arrive(CommandSourceStack source) {
		ServerLevel level = source.getLevel();
		if (GodzillaEvents.arriveFromSea(level, BlockPos.containing(source.getPosition()))) {
			say(source, "Godzilla steigt aus dem Meer!");
			return 1;
		}
		source.sendFailure(Component.literal("Kein tiefes Wasser in 90-150 Blöcken Entfernung gefunden. Geh näher an einen Ozean."));
		return 0;
	}

	private static int remove(CommandSourceStack source) {
		int n = 0;
		for (Godzilla g : GodzillaEvents.findGodzillas(source.getLevel())) {
			g.discard();
			n++;
		}
		int removed = n;
		say(source, removed + " Godzilla entfernt.");
		return removed;
	}

	private static int ability(CommandSourceStack source, Ability a) {
		Vec3 pos = source.getPosition();
		Godzilla best = null;
		double bestDist = Double.MAX_VALUE;
		for (Godzilla g : GodzillaEvents.findGodzillas(source.getLevel())) {
			double d = g.position().distanceToSqr(pos);
			if (d < bestDist) {
				bestDist = d;
				best = g;
			}
		}
		if (best == null) {
			source.sendFailure(Component.literal("Es gibt keinen Godzilla. Nutze erst /godzilla spawn."));
			return 0;
		}
		if (!best.forceAbility(a)) {
			source.sendFailure(Component.literal("Godzilla taucht gerade erst auf."));
			return 0;
		}
		say(source, "Godzilla nutzt: " + a.commandName());
		return 1;
	}
}
