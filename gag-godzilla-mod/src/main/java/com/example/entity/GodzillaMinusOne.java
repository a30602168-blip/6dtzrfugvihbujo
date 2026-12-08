package com.example.entity;

import com.example.fx.RegenRaysFx;
import com.example.sound.ModSounds;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Godzilla Minus One (2023). Atemstrahl mit Atomexplosion. Stirbt er, bleibt der Körper liegen,
 * blaue Strahlen schießen heraus; nach 2 Minuten steht er größer, stärker und detaillierter wieder auf
 * (Minus One 2026). Die wiedergeborene Form erkennt man an der Skalierung (> 11).
 */
public class GodzillaMinusOne extends Godzilla {
	/** 2 Minuten = 2400 Ticks. */
	public static final int REVIVE_TICKS = 2400;
	public static final float REBORN_SCALE = 12.0F;

	private int corpseTicks;
	private RegenRaysFx rays;

	public GodzillaMinusOne(EntityType<? extends Godzilla> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createMinusOneAttributes() {
		return Godzilla.createAttributes()
			.add(Attributes.MAX_HEALTH, 1200.0)
			.add(Attributes.MOVEMENT_SPEED, 0.17)
			.add(Attributes.ATTACK_DAMAGE, 40.0);
	}

	public boolean isReborn() {
		return this.getScale() > 11.0F;
	}

	/** Wiedergeborene Form: größer, stärker, volle Lebenspunkte. */
	public void makeReborn() {
		this.setBase(Attributes.MAX_HEALTH, 1800.0);
		this.setBase(Attributes.ATTACK_DAMAGE, 55.0);
		this.setBase(Attributes.MOVEMENT_SPEED, 0.19);
		this.setBase(Attributes.SCALE, REBORN_SCALE);
		this.refreshDimensions();
		this.setHealth(this.getMaxHealth());
	}

	private void setBase(Holder<Attribute> attribute, double value) {
		AttributeInstance inst = this.getAttribute(attribute);
		if (inst != null) {
			inst.setBaseValue(value);
		}
	}

	/** Für den Befehl: Wiedergeburt sofort. */
	public void skipToRevive() {
		this.corpseTicks = REVIVE_TICKS - 1;
	}

	@Override
	public Ability breathAbility() {
		return Ability.NUCLEAR_BREATH;
	}

	@Override
	protected SoundEvent roarSound() {
		return ModSounds.MINUS_ROAR;
	}

	@Override
	public void tick() {
		super.tick();
		if (!this.isDeadOrDying() && this.deathTime > 0) {
			this.deathTime = 0; // nach der Wiedergeburt wieder aufrecht (Client + Server)
		}
	}

	// ------------------------------------------------------------------
	// Tod: Körper bleibt liegen, Strahlen, später Wiedergeburt
	// ------------------------------------------------------------------
	@Override
	protected void tickDeath() {
		if (this.deathTime < 20) {
			this.deathTime++;
		}
		this.corpseTicks++;
		if (this.level() instanceof ServerLevel level) {
			this.corpseFx(level);
			if (this.corpseTicks >= REVIVE_TICKS) {
				this.revive(level);
			}
		} else {
			this.corpseSmoke();
		}
	}

	/** Richtung, in die der Körper beim Umfallen liegt (seine linke Seite). */
	private Vec3 leftVec() {
		Vec3 f = this.forwardVec();
		return new Vec3(f.z, 0.0, -f.x);
	}

	private void corpseFx(ServerLevel level) {
		if (this.deathTime < 20) {
			return;
		}
		float s = this.getScale();
		if (this.rays == null) {
			this.rays = new RegenRaysFx();
		}
		Vec3 left = this.leftVec();
		this.rays.update(level, this.position(), left, s, this.corpseTicks, this.corpseTicks / (float) REVIVE_TICKS);
		if (this.corpseTicks % 120 == 20) {
			this.playSound(ModSounds.GROWL, 14.0F, 0.5F);
		}
		if (this.corpseTicks > REVIVE_TICKS - 60 && this.corpseTicks % 10 == 0) {
			Vec3 p = this.position().add(left.scale(this.random.nextDouble() * 6.5 * s));
			LightningBolt bolt = new LightningBolt(EntityType.LIGHTNING_BOLT, level);
			bolt.setPos(p.x, p.y, p.z);
			bolt.setVisualOnly(true);
			level.addFreshEntity(bolt);
		}
	}

	private void revive(ServerLevel level) {
		this.stopRays(level);
		this.makeReborn();
		this.deathTime = 0;
		this.corpseTicks = 0;
		this.resetCombatState();
		this.setDeltaMovement(Vec3.ZERO);
		float s = this.getScale();
		Vec3 p = this.position();
		for (int i = 0; i < 6; i++) {
			double a = i / 6.0 * Math.PI * 2.0;
			LightningBolt bolt = new LightningBolt(EntityType.LIGHTNING_BOLT, level);
			bolt.setPos(p.x + Math.cos(a) * 1.5 * s, p.y, p.z + Math.sin(a) * 1.5 * s);
			bolt.setVisualOnly(true);
			level.addFreshEntity(bolt);
		}
		level.explode(this, p.x, p.y + 1.0, p.z, 6.0F, Level.ExplosionInteraction.NONE);
		level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, p.x, p.y + 6.0, p.z, 6, 8.0, 4.0, 8.0, 0.0);
		this.playSound(this.roarSound(), 24.0F, 0.8F);
		this.shockwave(level, s * 8.0, 3.0, 1.0, 40.0F);
	}

	private void stopRays(ServerLevel level) {
		if (this.rays != null) {
			this.rays.stop(level);
			this.rays = null;
		}
	}

	@Override
	public void remove(Entity.RemovalReason reason) {
		if (this.level() instanceof ServerLevel level) {
			this.stopRays(level);
		}
		super.remove(reason);
	}

	/** Rauch aus dem Kopf des liegenden Körpers (Client). */
	private void corpseSmoke() {
		if (this.deathTime < 15) {
			return;
		}
		float s = this.getScale();
		Vec3 f = this.forwardVec();
		Vec3 left = this.leftVec();
		Vec3 head = this.position().add(left.scale(6.9 * s)).add(f.scale(2.4 * s)).add(0.0, 1.3 * s, 0.0);
		for (int i = 0; i < 3; i++) {
			double ox = (this.random.nextDouble() - 0.5) * 6.0;
			double oz = (this.random.nextDouble() - 0.5) * 6.0;
			this.level().addAlwaysVisibleParticle(ParticleTypes.LARGE_SMOKE, head.x + ox, head.y + this.random.nextDouble() * 3.0, head.z + oz, 0.0, 0.25, 0.0);
		}
		this.level().addAlwaysVisibleParticle(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, head.x, head.y + 2.0, head.z, 0.0, 0.1, 0.0);
		for (int i = 0; i < 4; i++) {
			Vec3 b = this.position().add(left.scale(this.random.nextDouble() * 6.5 * s)).add(0.0, 1.2 * s, 0.0);
			this.level().addAlwaysVisibleParticle(ParticleTypes.ELECTRIC_SPARK, b.x + (this.random.nextDouble() - 0.5) * 8.0,
				b.y + this.random.nextDouble() * 6.0, b.z + (this.random.nextDouble() - 0.5) * 8.0, 0.0, 0.2, 0.0);
		}
	}
}
