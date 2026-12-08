package com.example.fx;

import com.example.entity.Godzilla;
import com.example.entity.GodzillaSettings;
import com.example.sound.ModSounds;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Atomexplosion am Einschlagpunkt von Godzilla Minus Ones Atemstrahl:
 * Feuerball, Pilzwolke aus leuchtenden Block-Displays, Druckwelle, riesiger Krater und gewaltiger Schaden.
 */
public final class NukeFx {
	private static final List<NukeFx> ACTIVE = new ArrayList<>();
	private static final double CRATER_RADIUS = 55.0;
	private static final double BLAST_RADIUS = 100.0;
	private static final double DAMAGE_RADIUS = 140.0;
	private static final int LIFETIME = 170;

	private final ServerLevel level;
	private final Vec3 center;
	private final LivingEntity owner;
	private int age;
	private double carvedRadius;
	private double blastCarved;
	private final ArrayDeque<Long> pending = new ArrayDeque<>();

	private DisplayFx.Box ball0, ball1, ball2, ballCore, stemIn, stemOut, capLow, capTop0, capTop1, capDark, ring;

	private NukeFx(ServerLevel level, LivingEntity owner, Vec3 center) {
		this.level = level;
		this.owner = owner;
		this.center = center;
	}

	/** Bodenhöhe um den Einschlag: niedrigster Wert von 9 Messpunkten (Häuser/Bäume zählen so kaum mit). */
	private static int groundLevel(ServerLevel level, Vec3 p) {
		int best = Integer.MAX_VALUE;
		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				int x = Mth.floor(p.x) + dx * 20;
				int z = Mth.floor(p.z) + dz * 20;
				if (!level.hasChunkAt(new BlockPos(x, 64, z))) {
					continue;
				}
				best = Math.min(best, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z));
			}
		}
		int py = Mth.floor(p.y);
		return best == Integer.MAX_VALUE ? py : Math.min(best, py + 2);
	}

	/** Zündet die Atomexplosion auf dem Boden unter/an der Stelle {@code impact}. */
	public static void detonate(ServerLevel level, LivingEntity owner, Vec3 impact) {
		Vec3 center = new Vec3(impact.x, groundLevel(level, impact), impact.z);
		NukeFx fx = new NukeFx(level, owner, center);
		ACTIVE.add(fx);
		fx.start();
	}

	/** Wird jeden Server-Tick aufgerufen. */
	public static void tickAll() {
		if (ACTIVE.isEmpty()) {
			return;
		}
		Iterator<NukeFx> it = ACTIVE.iterator();
		while (it.hasNext()) {
			NukeFx fx = it.next();
			if (!fx.tick()) {
				it.remove();
			}
		}
	}

	private void start() {
		this.level.playSound(null, this.center.x, this.center.y, this.center.z, ModSounds.NUKE, SoundSource.HOSTILE, 90.0F, 1.0F);
		Vec3 c = this.center;
		this.ball0 = DisplayFx.spawn(this.level, c, "minecraft:orange_stained_glass");
		this.ball1 = DisplayFx.spawn(this.level, c, "minecraft:orange_stained_glass");
		this.ball2 = DisplayFx.spawn(this.level, c, "minecraft:yellow_stained_glass");
		this.ballCore = DisplayFx.spawn(this.level, c, "minecraft:white_concrete");
		this.stemIn = DisplayFx.spawn(this.level, c, "minecraft:orange_stained_glass");
		this.stemOut = DisplayFx.spawn(this.level, c, "minecraft:gray_stained_glass", 9);
		this.capLow = DisplayFx.spawn(this.level, c, "minecraft:orange_stained_glass");
		this.capTop0 = DisplayFx.spawn(this.level, c, "minecraft:gray_stained_glass", 9);
		this.capTop1 = DisplayFx.spawn(this.level, c, "minecraft:gray_stained_glass", 9);
		this.capDark = DisplayFx.spawn(this.level, c, "minecraft:black_stained_glass", 6);
		this.ring = DisplayFx.spawn(this.level, c, "minecraft:white_stained_glass");
		this.level.explode(this.owner, c.x, c.y, c.z, 8.0F, Level.ExplosionInteraction.NONE);
	}

	private boolean tick() {
		this.age++;
		if (GodzillaSettings.destruction) {
			this.carveStep();
		}
		if (this.age == 3) {
			this.damageWave(DAMAGE_RADIUS, 420.0F, 3.5);
		} else if (this.age == 14) {
			this.damageWave(DAMAGE_RADIUS * 0.7, 160.0F, 2.0);
		}
		if (this.age <= 14) {
			this.burst();
		}
		if (this.age % 2 == 0) {
			this.updateDisplays();
		}
		if (this.age >= LIFETIME) {
			this.finish();
			return false;
		}
		return true;
	}

	// ------------------------------------------------------------------
	// Zerstörung
	// ------------------------------------------------------------------
	private void carveStep() {
		double target = Math.min(CRATER_RADIUS, this.age * 2.2);
		if (target > this.carvedRadius) {
			this.generateShell(this.carvedRadius, target);
			this.carvedRadius = target;
		}
		double bt = Math.min(BLAST_RADIUS, this.age * 3.2);
		if (bt > this.blastCarved) {
			this.generateBlast(this.blastCarved, bt);
			this.blastCarved = bt;
		}
		int budget = 5000;
		while (budget > 0 && !this.pending.isEmpty()) {
			BlockPos p = BlockPos.of(this.pending.poll());
			BlockState st = this.level.getBlockState(p);
			if (st.isAir() || st.getBlock() instanceof LiquidBlock || st.getDestroySpeed(this.level, p) < 0.0F) {
				continue;
			}
			this.level.setBlock(p, Blocks.AIR.defaultBlockState(), 18);
			budget--;
		}
	}

	/**
	 * Druckwelle: alles über Bodenhöhe im Ring r0..r1 verschwindet (Bäume, Häuser, Hügel); nur das Gelände darunter bleibt.
	 */
	private void generateBlast(double r0, double r1) {
		BlockPos c = BlockPos.containing(this.center);
		int ri = Mth.ceil(r1);
		double a = r0 * r0;
		double b = r1 * r1;
		int bottom = c.getY() - 1;
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (int dx = -ri; dx <= ri; dx++) {
			for (int dz = -ri; dz <= ri; dz++) {
				double d2 = dx * dx + dz * dz;
				if (d2 < a || d2 >= b) {
					continue;
				}
				int x = c.getX() + dx;
				int z = c.getZ() + dz;
				if (!this.level.hasChunkAt(new BlockPos(x, 64, z))) {
					continue;
				}
				int top = Math.min(this.level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z), bottom + 60);
				for (int y = bottom; y < top; y++) {
					pos.set(x, y, z);
					BlockState st = this.level.getBlockState(pos);
					if (st.isAir() || st.getBlock() instanceof LiquidBlock) {
						continue;
					}
					this.pending.add(pos.asLong());
				}
			}
		}
	}

	private void generateShell(double r0, double r1) {
		BlockPos c = BlockPos.containing(this.center);
		int ri = Mth.ceil(r1);
		double a = r0 * r0;
		double b = r1 * r1;
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (int dx = -ri; dx <= ri; dx++) {
			for (int dy = -ri; dy <= ri; dy++) {
				for (int dz = -ri; dz <= ri; dz++) {
					double d2 = dx * dx + dy * dy + dz * dz;
					if (d2 < a || d2 >= b) {
						continue;
					}
					pos.set(c.getX() + dx, c.getY() + dy, c.getZ() + dz);
					if (!this.level.hasChunkAt(pos)) {
						continue;
					}
					BlockState st = this.level.getBlockState(pos);
					if (st.isAir() || st.getBlock() instanceof LiquidBlock) {
						continue;
					}
					this.pending.add(pos.asLong());
				}
			}
		}
	}

	// ------------------------------------------------------------------
	// Schaden
	// ------------------------------------------------------------------
	private boolean isVictim(LivingEntity e) {
		if (!e.isAlive() || e instanceof Godzilla) {
			return false;
		}
		return !(e instanceof Player p && (p.isCreative() || p.isSpectator()));
	}

	private void damageWave(double radius, float maxDamage, double kb) {
		AABB box = new AABB(this.center.x - radius, this.center.y - radius, this.center.z - radius,
			this.center.x + radius, this.center.y + radius, this.center.z + radius);
		DamageSource source = this.level.damageSources().explosion(this.owner, this.owner);
		for (LivingEntity e : this.level.getEntitiesOfClass(LivingEntity.class, box, this::isVictim)) {
			Vec3 diff = e.position().subtract(this.center);
			double d = diff.length();
			if (d > radius) {
				continue;
			}
			double f = 1.0 - d / radius;
			e.hurtServer(this.level, source, (float) (maxDamage * f * f + 3.0 * f));
			double resist = 1.0 - e.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE);
			if (resist > 0.0) {
				double len = Math.max(d, 1.0E-3);
				double strength = kb * (0.3 + f) * resist;
				e.setDeltaMovement(e.getDeltaMovement().add(diff.x / len * strength, (1.0 * f + 0.3) * resist, diff.z / len * strength));
				e.hurtMarked = true;
			}
		}
	}

	// ------------------------------------------------------------------
	// Partikel-Ausbruch (ergänzt die Displays)
	// ------------------------------------------------------------------
	private void burst() {
		for (int i = 0; i < 6; i++) {
			double a = this.level.getRandom().nextDouble() * Math.PI * 2.0;
			double r = this.level.getRandom().nextDouble() * 26.0;
			double y = this.level.getRandom().nextDouble() * 18.0;
			this.level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, this.center.x + Math.cos(a) * r, this.center.y + y,
				this.center.z + Math.sin(a) * r, 1, 0.0, 0.0, 0.0, 0.0);
		}
		this.level.sendParticles(ParticleTypes.LARGE_SMOKE, this.center.x, this.center.y + 6.0, this.center.z, 60, 14.0, 8.0, 14.0, 0.3);
		this.level.sendParticles(ParticleTypes.FLAME, this.center.x, this.center.y + 4.0, this.center.z, 60, 12.0, 6.0, 12.0, 0.4);
	}

	// ------------------------------------------------------------------
	// Feuerball und Pilzwolke
	// ------------------------------------------------------------------
	private static float smooth(float x) {
		float v = Mth.clamp(x, 0.0F, 1.0F);
		return v * v * (3.0F - 2.0F * v);
	}

	private void box(DisplayFx.Box b, double cx, double cy, double cz, float sx, float sy, float sz, Quaternionf q) {
		DisplayFx.set(this.level, b, new Vec3(cx, cy, cz), new Vector3f(Math.max(sx, 0.02F), Math.max(sy, 0.02F), Math.max(sz, 0.02F)), q, 2);
	}

	private void updateDisplays() {
		float t = this.age;
		float fade = 1.0F - smooth((t - 110.0F) / 55.0F);
		Vec3 c = this.center;

		// Feuerball: wächst in 1 Sekunde auf Größe, steigt auf, schrumpft später
		float r = t <= 60.0F ? 55.0F * smooth(t / 20.0F) : 55.0F * (1.0F - smooth((t - 60.0F) / 50.0F));
		double by = c.y + r * 0.55 + t * 0.25;
		Quaternionf id = new Quaternionf();
		Quaternionf qy = new Quaternionf().rotateY((float) (Math.PI / 4.0));
		Quaternionf qxy = new Quaternionf().rotateX((float) (Math.PI / 4.0)).rotateY((float) (Math.PI / 4.0));
		Quaternionf spin = new Quaternionf().rotationXYZ(t * 0.05F, t * 0.07F, t * 0.03F);
		this.box(this.ball0, c.x, by, c.z, 2.0F * r, 2.0F * r, 2.0F * r, id);
		this.box(this.ball1, c.x, by, c.z, 2.0F * r, 2.0F * r, 2.0F * r, qy);
		this.box(this.ball2, c.x, by, c.z, 1.5F * r, 1.5F * r, 1.5F * r, qxy);
		this.box(this.ballCore, c.x, by, c.z, 0.9F * r, 0.9F * r, 0.9F * r, spin);

		// Stiel
		float hs = t < 6.0F ? 0.0F : Math.min(130.0F, (t - 6.0F) * 4.2F);
		float ws = 12.0F + Math.min(10.0F, Math.max(0.0F, t - 6.0F) * 0.15F);
		float hf = hs * fade;
		this.box(this.stemIn, c.x, c.y + hf / 2.0, c.z, ws * fade, hf, ws * fade, id);
		this.box(this.stemOut, c.x, c.y + hf / 2.0, c.z, ws * 1.7F * fade, hf, ws * 1.7F * fade, id);

		// Pilzhut
		float u = smooth((t - 22.0F) / 35.0F) * fade;
		double top = c.y + hs;
		this.box(this.capLow, c.x, top - 2.0, c.z, 60.0F * u, 13.0F * u, 60.0F * u, id);
		this.box(this.capTop0, c.x, top + 10.0, c.z, 92.0F * u, 23.0F * u, 92.0F * u, id);
		this.box(this.capTop1, c.x, top + 10.0, c.z, 92.0F * u, 23.0F * u, 92.0F * u, qy);
		this.box(this.capDark, c.x, top + 26.0, c.z, 68.0F * u, 13.0F * u, 68.0F * u, qy);

		// Druckwelle am Boden
		float rr = Math.min(150.0F, 5.0F * t);
		float rf = t <= 40.0F ? 1.0F : 0.0F;
		this.box(this.ring, c.x, c.y + 0.6, c.z, 2.0F * rr * rf, 1.2F * rf, 2.0F * rr * rf, id);
	}

	private void finish() {
		DisplayFx.kill(this.level, this.ball0);
		DisplayFx.kill(this.level, this.ball1);
		DisplayFx.kill(this.level, this.ball2);
		DisplayFx.kill(this.level, this.ballCore);
		DisplayFx.kill(this.level, this.stemIn);
		DisplayFx.kill(this.level, this.stemOut);
		DisplayFx.kill(this.level, this.capLow);
		DisplayFx.kill(this.level, this.capTop0);
		DisplayFx.kill(this.level, this.capTop1);
		DisplayFx.kill(this.level, this.capDark);
		DisplayFx.kill(this.level, this.ring);
	}
}
