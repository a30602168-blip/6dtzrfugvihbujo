package com.example.fx;

import java.util.Locale;
import java.util.UUID;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Hilfsklasse für große, leuchtende Effekte aus Block-Displays (echte Geometrie statt kleiner Partikel).
 * Die Displays werden per Befehl erzeugt/verändert; alle tragen den Tag "gag_fx".
 */
public final class DisplayFx {
	private DisplayFx() {
	}

	/** Ein einzelnes Display (ein Quader). Die Position bleibt fest, bewegt wird per Transformation. */
	public static final class Box {
		final UUID id = UUID.randomUUID();
		final Vec3 base;

		Box(Vec3 base) {
			this.base = base;
		}
	}

	private static String f(float v) {
		return String.format(Locale.ROOT, "%.4f", v) + "f";
	}

	private static void run(ServerLevel level, String command) {
		MinecraftServer server = level.getServer();
		CommandSourceStack source = server.createCommandSourceStack().withSuppressedOutput().withLevel(level);
		server.getCommands().performPrefixedCommand(source, command);
	}

	public static void runGlobal(MinecraftServer server, String command) {
		server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), command);
	}

	/** Erzeugt ein vollhelles Block-Display an {@code base}. */
	public static Box spawn(ServerLevel level, Vec3 base, String blockId) {
		return spawn(level, base, blockId, 15);
	}

	/** Wie oben, aber mit wählbarer Helligkeit (0-15), z. B. für dunklen Rauch. */
	public static Box spawn(ServerLevel level, Vec3 base, String blockId, int brightness) {
		Box b = new Box(base);
		long m = b.id.getMostSignificantBits();
		long l = b.id.getLeastSignificantBits();
		run(level, String.format(Locale.ROOT,
			"summon minecraft:block_display %.3f %.3f %.3f {UUID:[I;%d,%d,%d,%d],block_state:{Name:\"%s\"},Tags:[\"gag_fx\"],"
				+ "brightness:{sky:%d,block:%d},view_range:8f,width:400f,height:400f,shadow_radius:0f,interpolation_duration:2,"
				+ "transformation:{left_rotation:[0f,0f,0f,1f],right_rotation:[0f,0f,0f,1f],scale:[0.01f,0.01f,0.01f],translation:[0f,0f,0f]}}",
			base.x, base.y, base.z, (int) (m >> 32), (int) m, (int) (l >> 32), (int) l, blockId, brightness, brightness));
		return b;
	}

	/** Setzt Mitte, Größe und Drehung des Quaders (mit weicher Überblendung über {@code interp} Ticks). */
	public static void set(ServerLevel level, Box b, Vec3 center, Vector3f size, Quaternionf q, int interp) {
		Vector3f off = new Vector3f(size).mul(0.5F);
		q.transform(off);
		float tx = (float) (center.x - b.base.x) - off.x;
		float ty = (float) (center.y - b.base.y) - off.y;
		float tz = (float) (center.z - b.base.z) - off.z;
		run(level, "data merge entity " + b.id + " {interpolation_duration:" + interp + ",start_interpolation:0,transformation:{left_rotation:["
			+ f(q.x) + "," + f(q.y) + "," + f(q.z) + "," + f(q.w) + "],right_rotation:[0f,0f,0f,1f],scale:["
			+ f(size.x) + "," + f(size.y) + "," + f(size.z) + "],translation:[" + f(tx) + "," + f(ty) + "," + f(tz) + "]}}");
	}

	/** Quader als Linie von a nach b mit quadratischem Querschnitt {@code width}. */
	public static void setLine(ServerLevel level, Box box, Vec3 a, Vec3 b, float width, int interp) {
		Vec3 d = b.subtract(a);
		double len = d.length();
		if (len < 1.0E-3) {
			return;
		}
		Vec3 n = d.scale(1.0 / len);
		Quaternionf q = new Quaternionf().rotationTo(0.0F, 0.0F, 1.0F, (float) n.x, (float) n.y, (float) n.z);
		set(level, box, a.add(b).scale(0.5), new Vector3f(width, width, (float) len), q, interp);
	}

	public static void kill(ServerLevel level, Box b) {
		if (b == null) {
			return;
		}
		Entity e = level.getEntity(b.id);
		if (e != null) {
			e.discard();
		}
	}
}
