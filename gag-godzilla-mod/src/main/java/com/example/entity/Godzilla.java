package com.example.entity;

import com.example.fx.AtomicBeamFx;
import com.example.fx.NukeFx;
import com.example.sound.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Godzilla (2019). Riesig (Skalierung {@link #SCALE}), watet durchs Meer, zerstört beim Laufen Blöcke,
 * hat Atemstrahl, Gebrüll, Schwanzschlag, Krallen, Biss und Stampfer.
 */
public class Godzilla extends PathfinderMob {
	/** Wie viel größer als das Modell-Grundmaß. 10 => ca. 70 Blöcke hoch. */
	public static final float SCALE = 10.0F;
	public static final float BASE_WIDTH = 2.0F;
	public static final float BASE_HEIGHT = 7.1F;
	public static final float BASE_EYE_HEIGHT = 6.65F;
	/** So lange (Ticks) dauert das Auftauchen aus dem Meer. */
	public static final int EMERGE_TICKS = 160;
	private static final float BEAM_RADIUS = 8.0F;

	private static final EntityDataAccessor<Integer> DATA_ABILITY =
		SynchedEntityData.defineId(Godzilla.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Boolean> DATA_EMERGING =
		SynchedEntityData.defineId(Godzilla.class, EntityDataSerializers.BOOLEAN);

	/** Ticks seit Start der aktuellen Fähigkeit (Server und Client zählen mit). */
	public int abilityTime;
	private int abilityCooldown = 80;

	/** Laufzyklus fürs Modell (Client + Server, damit Schritt-Sounds passen). */
	public float stridePhase, stridePhaseO, walkAmp, walkAmpO;
	private int lastStepIndex;
	private AtomicBeamFx beamFx;

	public Godzilla(EntityType<? extends Godzilla> type, Level level) {
		super(type, level);
		this.setPersistenceRequired();
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Mob.createMobAttributes()
			.add(Attributes.MAX_HEALTH, 1000.0)
			.add(Attributes.MOVEMENT_SPEED, 0.16)
			.add(Attributes.FOLLOW_RANGE, 300.0)
			.add(Attributes.ARMOR, 20.0)
			.add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
			.add(Attributes.ATTACK_DAMAGE, 30.0)
			.add(Attributes.SCALE, SCALE)
			.add(Attributes.STEP_HEIGHT, 6.0)
			.add(Attributes.WATER_MOVEMENT_EFFICIENCY, 1.0);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(DATA_ABILITY, 0);
		builder.define(DATA_EMERGING, false);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(1, new GodzillaCombatGoal(this));
		this.goalSelector.addGoal(5, new GodzillaWanderGoal(this));
		this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, KingGhidorah.class, false));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
	}

	// ------------------------------------------------------------------
	// Zustand
	// ------------------------------------------------------------------
	public Ability getAbility() {
		return Ability.byId(this.entityData.get(DATA_ABILITY));
	}

	private void setAbility(Ability ability) {
		this.entityData.set(DATA_ABILITY, ability.ordinal());
	}

	public boolean isEmerging() {
		return this.entityData.get(DATA_EMERGING);
	}

	public void setEmerging(boolean emerging) {
		this.entityData.set(DATA_EMERGING, emerging);
	}

	public int getAbilityCooldown() {
		return this.abilityCooldown;
	}

	@Override
	public void onSyncedDataUpdated(EntityDataAccessor<?> accessor) {
		super.onSyncedDataUpdated(accessor);
		if (DATA_ABILITY.equals(accessor)) {
			this.abilityTime = 0;
		}
	}

	/** Startet eine Fähigkeit, falls gerade keine läuft. */
	public boolean tryStartAbility(Ability ability) {
		if (this.isEmerging() || this.getAbility() != Ability.NONE || ability == Ability.NONE) {
			return false;
		}
		this.beginAbility(ability);
		return true;
	}

	/** Bricht die aktuelle Fähigkeit ab und startet eine neue (für den Befehl). */
	public boolean forceAbility(Ability ability) {
		if (this.isEmerging() || ability == Ability.NONE) {
			return false;
		}
		this.beginAbility(ability);
		return true;
	}

	private void beginAbility(Ability ability) {
		this.stopBeamFx();
		this.setAbility(ability);
		this.abilityTime = 0;
		float pitch = 0.9F + this.random.nextFloat() * 0.2F;
		switch (ability) {
			case ROAR -> this.playSound(this.roarSound(), 16.0F, pitch);
			case NUCLEAR_BREATH -> this.playSound(ModSounds.BREATH_CHARGE, 16.0F, 0.75F);
			case ATOMIC_BREATH -> this.playSound(ModSounds.BREATH_CHARGE, 14.0F, 1.0F);
			case BITE -> this.playSound(ModSounds.GROWL, 14.0F, 0.8F);
			default -> {
			}
		}
	}

	// ------------------------------------------------------------------
	// Tick
	// ------------------------------------------------------------------
	@Override
	public void tick() {
		super.tick();

		double dx = this.getX() - this.xo;
		double dz = this.getZ() - this.zo;
		double dist = Math.sqrt(dx * dx + dz * dz);
		this.stridePhaseO = this.stridePhase;
		this.walkAmpO = this.walkAmp;
		float stride = 1.8F * this.getScale();
		this.stridePhase += (float) (dist / stride * Math.PI);
		float target = (float) Mth.clamp(dist * 3.0, 0.0, 1.0);
		this.walkAmp += (target - this.walkAmp) * 0.12F;

		if (this.level() instanceof ServerLevel serverLevel) {
			this.serverTick(serverLevel);
		} else {
			this.clientTick();
		}
	}

	private void serverTick(ServerLevel level) {
		if (this.isDeadOrDying()) {
			this.stopBeamFx();
			return;
		}
		if (this.isEmerging()) {
			if (this.tickCount >= EMERGE_TICKS) {
				this.setEmerging(false);
				this.abilityCooldown = 40;
				this.beginAbility(Ability.ROAR);
			}
			return;
		}

		if (this.abilityCooldown > 0) {
			this.abilityCooldown--;
		}
		this.tickAbility(level);
		this.footsteps(level);
		if (GodzillaSettings.destruction && this.tickCount % 4 == 0) {
			this.crushBlocks(level);
		}
	}

	private void tickAbility(ServerLevel level) {
		Ability ability = this.getAbility();
		if (ability == Ability.NONE) {
			return;
		}
		this.abilityTime++;
		int t = this.abilityTime;
		float s = this.getScale();

		switch (ability) {
			case ROAR -> {
				if (t >= 14 && t <= 50 && t % 3 == 0) {
					this.shockwave(level, s * 6.0, 1.5, 0.35, 0.0F);
				}
			}
			case ATOMIC_BREATH -> this.breathTick(level, t, Ability.BREATH_CHARGE_TICKS, Ability.ATOMIC_BREATH.duration, false);
			case NUCLEAR_BREATH -> this.breathTick(level, t, Ability.NUCLEAR_CHARGE_TICKS, Ability.NUCLEAR_BREATH.duration, true);
			case TAIL_WHIP -> {
				if (t == 6) {
					this.playSound(ModSounds.WHOOSH, 12.0F, 0.7F);
				}
				if (t == 18 || t == 26 || t == 34) {
					this.shockwave(level, s * 4.4, 3.2, 0.7, 26.0F);
				}
			}
			case CLAW -> {
				if (t == 8) {
					this.playSound(ModSounds.WHOOSH, 10.0F, 1.0F);
				}
				if (t == 14) {
					this.coneAttack(level, s * 2.9, 0.25, 30.0F, 2.4, 0.6);
				}
			}
			case BITE -> {
				if (t == 18) {
					this.coneAttack(level, s * 3.2, 0.55, 60.0F, 1.2, 0.5);
				}
			}
			case STOMP -> {
				if (t == 20) {
					this.stompImpact(level);
				}
			}
			default -> {
			}
		}

		if (this.abilityTime >= ability.duration) {
			this.stopBeamFx();
			this.setAbility(Ability.NONE);
			this.abilityCooldown = (ability == Ability.NUCLEAR_BREATH ? 400 : 50) + this.random.nextInt(70);
		}
	}

	// ------------------------------------------------------------------
	// Atemstrahl
	// ------------------------------------------------------------------
	/** Position des Mauls (grob, passend zum Modell). */
	public Vec3 mouthPos() {
		float s = this.getScale();
		Vec3 look = this.getViewVector(1.0F);
		Vec3 horizontal = new Vec3(look.x, 0.0, look.z);
		horizontal = horizontal.lengthSqr() < 1.0E-6 ? this.forwardVec() : horizontal.normalize();
		return this.position().add(horizontal.scale(2.6 * s)).add(0.0, 6.0 * s + look.y * 1.5 * s, 0.0);
	}

	public Vec3 beamEnd(Vec3 start, Vec3 dir) {
		Vec3 far = start.add(dir.scale(15.0 * this.getScale()));
		BlockHitResult hit = this.level().clip(
			new ClipContext(start, far, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
		return hit.getType() == HitResult.Type.MISS ? far : hit.getLocation();
	}

	private void breathTick(ServerLevel level, int t, int charge, int total, boolean nuclear) {
		LivingEntity target = this.getTarget();
		if (target != null) {
			double aimY = nuclear ? target.getY() - 2.0 : target.getY() + target.getBbHeight() * 0.5;
			this.getLookControl().setLookAt(target.getX(), aimY, target.getZ(), nuclear ? 14.0F : 8.0F, 40.0F);
			this.turnBodyToward(target.getX(), target.getZ(), 1.5F);
		}
		float s = this.getScale();
		if (this.beamFx == null) {
			this.beamFx = new AtomicBeamFx(nuclear ? 1.35F : 1.0F);
		}
		if (t < charge) {
			if (t % 2 == 0) {
				this.beamFx.charge(level, this.mouthPos(), t / (float) charge, t, s);
			}
			return;
		}
		if ((t - charge) % 38 == 0) {
			this.playSound(ModSounds.BREATH_FIRE, 16.0F, 1.0F);
		}

		Vec3 start = this.mouthPos();
		Vec3 dir = this.getViewVector(1.0F);
		Vec3 end = this.beamEnd(start, dir);
		this.beamFx.fire(level, start, dir, end, s, t - charge, total - charge);
		if (nuclear && t - charge == 30) {
			NukeFx.detonate(level, this, end);
		}

		if (t % 4 == 0) {
			AABB box = new AABB(start, end).inflate(BEAM_RADIUS + 2.0);
			for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, box, this::isValidVictim)) {
				Vec3 c = e.position().add(0.0, e.getBbHeight() * 0.5, 0.0);
				if (distanceToSegment(c, start, end) <= BEAM_RADIUS + e.getBbWidth() * 0.5) {
					e.hurtServer(level, this.damageSources().mobAttack(this), 16.0F);
					e.setRemainingFireTicks(100);
					this.knock(e, dir.x, dir.z, 0.6, 0.15);
				}
			}
		}
		if (t % 5 == 0) {
			level.explode(this, end.x, end.y, end.z, 5.0F, Level.ExplosionInteraction.NONE);
			level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, end.x, end.y, end.z, 1, 0.0, 0.0, 0.0, 0.0);
		}
		if (GodzillaSettings.destruction && t % 3 == 0) {
			this.carveSphere(level, end, nuclear ? 9 : 7, 800);
		}
	}

	/** Setzt Kampfzustand zurück (nach der Wiedergeburt). */
	public void resetCombatState() {
		this.stopBeamFx();
		this.setAbility(Ability.NONE);
		this.abilityCooldown = 60;
		this.setTarget(null);
	}

	private void stopBeamFx() {
		if (this.beamFx != null && this.level() instanceof ServerLevel sl) {
			this.beamFx.stop(sl);
		}
		this.beamFx = null;
	}

	@Override
	public void remove(Entity.RemovalReason reason) {
		this.stopBeamFx();
		super.remove(reason);
	}

	private static double distanceToSegment(Vec3 p, Vec3 a, Vec3 b) {
		Vec3 ab = b.subtract(a);
		double len2 = ab.lengthSqr();
		if (len2 < 1.0E-6) {
			return p.distanceTo(a);
		}
		double u = Mth.clamp(p.subtract(a).dot(ab) / len2, 0.0, 1.0);
		return p.distanceTo(a.add(ab.scale(u)));
	}

	// ------------------------------------------------------------------
	// Nahkampf / Schockwellen
	// ------------------------------------------------------------------
	public Vec3 forwardVec() {
		float yaw = this.yBodyRot * ((float) Math.PI / 180F);
		return new Vec3(-Mth.sin(yaw), 0.0, Mth.cos(yaw));
	}

	private boolean isValidVictim(LivingEntity e) {
		if (e == this || !e.isAlive() || e instanceof Godzilla) {
			return false;
		}
		return !(e instanceof Player p && (p.isCreative() || p.isSpectator()));
	}

	private AABB reachBox(double radius) {
		return new AABB(this.getX() - radius, this.getY() - 10.0, this.getZ() - radius,
			this.getX() + radius, this.getY() + this.getBbHeight(), this.getZ() + radius);
	}

	private void knock(LivingEntity e, double dx, double dz, double strength, double up) {
		double resist = 1.0 - e.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE);
		if (resist <= 0.0) {
			return;
		}
		strength *= resist;
		up *= resist;
		double len = Math.sqrt(dx * dx + dz * dz);
		if (len < 1.0E-4) {
			double a = this.random.nextDouble() * Math.PI * 2.0;
			dx = Math.cos(a);
			dz = Math.sin(a);
			len = 1.0;
		}
		e.setDeltaMovement(e.getDeltaMovement().add(dx / len * strength, up, dz / len * strength));
		e.hurtMarked = true;
	}

	/** Trifft alles im Umkreis (Roar, Schwanz, Stampfer). */
	protected void shockwave(ServerLevel level, double radius, double kb, double up, float damage) {
		for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.reachBox(radius), this::isValidVictim)) {
			double dx = e.getX() - this.getX();
			double dz = e.getZ() - this.getZ();
			if (dx * dx + dz * dz > radius * radius) {
				continue;
			}
			if (damage > 0.0F) {
				e.hurtServer(level, this.damageSources().mobAttack(this), damage);
			}
			this.knock(e, dx, dz, kb, up);
		}
	}

	/** Trifft alles in einem Kegel vor Godzilla. */
	private void coneAttack(ServerLevel level, double radius, double minDot, float damage, double kb, double up) {
		Vec3 fwd = this.forwardVec();
		for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.reachBox(radius), this::isValidVictim)) {
			double dx = e.getX() - this.getX();
			double dz = e.getZ() - this.getZ();
			double d = Math.sqrt(dx * dx + dz * dz);
			if (d > radius) {
				continue;
			}
			double dot = d < 1.0E-4 ? 1.0 : (dx * fwd.x + dz * fwd.z) / d;
			if (dot < minDot && d > 6.0) {
				continue;
			}
			e.hurtServer(level, this.damageSources().mobAttack(this), damage);
			this.knock(e, dx, dz, kb, up);
		}
	}

	private void stompImpact(ServerLevel level) {
		float s = this.getScale();
		this.playSound(ModSounds.STEP, 18.0F, 0.6F);
		this.shockwave(level, s * 3.2, 2.6, 0.9, 22.0F);
		for (int ring = 1; ring <= 3; ring++) {
			double r = ring * s * 0.9;
			for (int i = 0; i < 14; i++) {
				double a = i / 14.0 * Math.PI * 2.0;
				level.sendParticles(ParticleTypes.POOF, this.getX() + Math.cos(a) * r, this.getY() + 0.5,
					this.getZ() + Math.sin(a) * r, 4, 1.0, 0.3, 1.0, 0.1);
			}
		}
	}

	private void footsteps(ServerLevel level) {
		int idx = Mth.floor(this.stridePhase / (float) Math.PI);
		if (idx == this.lastStepIndex) {
			return;
		}
		this.lastStepIndex = idx;
		if (this.walkAmp < 0.2F) {
			return;
		}
		float s = this.getScale();
		this.playSound(ModSounds.STEP, 14.0F, 0.85F + this.random.nextFloat() * 0.3F);
		double side = (idx & 1) == 0 ? 1.0 : -1.0;
		Vec3 fwd = this.forwardVec();
		double fx = this.getX() - fwd.z * side * 0.875 * s;
		double fz = this.getZ() + fwd.x * side * 0.875 * s;
		level.sendParticles(ParticleTypes.POOF, fx, this.getY() + 0.3, fz, 14, 2.5, 0.2, 2.5, 0.03);
		AABB foot = new AABB(fx - 6, this.getY() - 2, fz - 6, fx + 6, this.getY() + 12, fz + 6);
		for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, foot, this::isValidVictim)) {
			e.hurtServer(level, this.damageSources().mobAttack(this), 18.0F);
			this.knock(e, e.getX() - fx, e.getZ() - fz, 1.2, 0.5);
		}
	}

	// ------------------------------------------------------------------
	// Zerstörung
	// ------------------------------------------------------------------
	/** Zerstört alles, was in Godzillas Körper ragt (nicht den Boden, kein Wasser, kein Bedrock). */
	private void crushBlocks(ServerLevel level) {
		int radius = Mth.floor(this.getBbWidth() * 0.5F);
		int height = Mth.floor(this.getBbHeight() * 0.55F);
		BlockPos base = this.blockPosition();
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		int budget = 450;
		for (int dy = 0; dy < height && budget > 0; dy++) {
			for (int dx = -radius; dx <= radius && budget > 0; dx++) {
				for (int dz = -radius; dz <= radius && budget > 0; dz++) {
					if (dx * dx + dz * dz > radius * radius) {
						continue;
					}
					pos.set(base.getX() + dx, base.getY() + dy, base.getZ() + dz);
					budget -= this.breakBlock(level, pos) ? 1 : 0;
				}
			}
		}
	}

	private void carveSphere(ServerLevel level, Vec3 center, int radius, int budget) {
		BlockPos c = BlockPos.containing(center);
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (int dx = -radius; dx <= radius && budget > 0; dx++) {
			for (int dy = -radius; dy <= radius && budget > 0; dy++) {
				for (int dz = -radius; dz <= radius && budget > 0; dz++) {
					if (dx * dx + dy * dy + dz * dz > radius * radius) {
						continue;
					}
					pos.set(c.getX() + dx, c.getY() + dy, c.getZ() + dz);
					budget -= this.breakBlock(level, pos) ? 1 : 0;
				}
			}
		}
	}

	private boolean breakBlock(ServerLevel level, BlockPos.MutableBlockPos pos) {
		BlockState state = level.getBlockState(pos);
		if (state.isAir() || state.getBlock() instanceof LiquidBlock) {
			return false;
		}
		if (state.getDestroySpeed(level, pos) < 0.0F) {
			return false;
		}
		BlockPos fixed = pos.immutable();
		if (((fixed.getX() * 31 + fixed.getZ() * 17 + fixed.getY()) & 7) == 0) {
			level.destroyBlock(fixed, false);
		} else {
			level.removeBlock(fixed, false);
		}
		return true;
	}

	// ------------------------------------------------------------------
	// Bewegung (wird von den Goals benutzt)
	// ------------------------------------------------------------------
	public void turnBodyToward(double tx, double tz, float maxStep) {
		float targetYaw = (float) (Mth.atan2(tz - this.getZ(), tx - this.getX()) * (180.0 / Math.PI)) - 90.0F;
		float yaw = Mth.approachDegrees(this.getYRot(), targetYaw, maxStep);
		this.setYRot(yaw);
		this.yBodyRot = yaw;
	}

	public void walkToward(double tx, double tz, double speed) {
		float targetYaw = (float) (Mth.atan2(tz - this.getZ(), tx - this.getX()) * (180.0 / Math.PI)) - 90.0F;
		float yaw = Mth.approachDegrees(this.getYRot(), targetYaw, 2.0F);
		float rad = yaw * ((float) Math.PI / 180F);
		double wx = this.getX() - Mth.sin(rad) * 10.0;
		double wz = this.getZ() + Mth.cos(rad) * 10.0;
		double diff = Math.abs(Mth.wrapDegrees(yaw - targetYaw));
		this.getMoveControl().setWantedPosition(wx, this.getY(), wz, diff > 40.0 ? speed * 0.35 : speed);
	}

	public void haltMovement() {
		this.getMoveControl().setWantedPosition(this.getX(), this.getY(), this.getZ(), 0.0);
	}

	// ------------------------------------------------------------------
	// Client: Partikel (Atemstrahl, Aufladen, Auftauchen)
	// ------------------------------------------------------------------
	private void clientTick() {
		Ability ability = this.getAbility();
		if (ability != Ability.NONE) {
			this.abilityTime++;
		}
		float s = this.getScale();

		if (this.isEmerging()) {
			float seaY = this.level().getSeaLevel() + 0.3F;
			for (int i = 0; i < 8; i++) {
				double a = this.random.nextDouble() * Math.PI * 2.0;
				double r = this.random.nextDouble() * 1.3 * s;
				this.level().addAlwaysVisibleParticle(ParticleTypes.SPLASH, this.getX() + Math.cos(a) * r, seaY,
					this.getZ() + Math.sin(a) * r, 0.0, 0.4, 0.0);
				if (i % 2 == 0) {
					this.level().addAlwaysVisibleParticle(ParticleTypes.CLOUD, this.getX() + Math.cos(a) * r, seaY + 1.0,
						this.getZ() + Math.sin(a) * r, 0.0, 0.1, 0.0);
				}
			}
		}

		if (ability != Ability.ATOMIC_BREATH && ability != Ability.NUCLEAR_BREATH) {
			return;
		}
		int chargeT = ability == Ability.NUCLEAR_BREATH ? Ability.NUCLEAR_CHARGE_TICKS : Ability.BREATH_CHARGE_TICKS;
		if (this.abilityTime < chargeT) {
			this.chargeParticles(s, chargeT);
		} else {
			this.beamParticles();
		}
	}

	/** Blaue Funken laufen über Rücken und Schwanz, am Maul sammelt sich Energie. */
	private void chargeParticles(float s, int chargeT) {
		// {Abstand nach hinten, Höhe} in Modell-Pixeln (Rücken und Schwanz)
		int[][] spine = {{10, 82}, {12, 70}, {13, 58}, {14, 48}, {26, 46}, {42, 40}, {58, 34}, {74, 28}, {90, 24}, {106, 20}};
		Vec3 back = this.forwardVec().scale(-1.0);
		float power = Mth.clamp(this.abilityTime / (float) chargeT, 0.1F, 1.0F);
		int count = 2 + (int) (power * 5);
		for (int i = 0; i < count; i++) {
			int[] p = spine[this.random.nextInt(spine.length)];
			double bx = this.getX() + back.x * p[0] / 16.0 * s;
			double bz = this.getZ() + back.z * p[0] / 16.0 * s;
			double by = this.getY() + p[1] / 16.0 * s;
			double ox = (this.random.nextDouble() - 0.5) * 4.0;
			double oy = (this.random.nextDouble() - 0.2) * 5.0;
			double oz = (this.random.nextDouble() - 0.5) * 4.0;
			this.level().addAlwaysVisibleParticle(ParticleTypes.ELECTRIC_SPARK, bx + ox, by + oy, bz + oz, 0.0, 0.15, 0.0);
			this.level().addAlwaysVisibleParticle(ParticleTypes.SOUL_FIRE_FLAME, bx + ox, by + oy, bz + oz, 0.0, 0.1, 0.0);
		}
		Vec3 mouth = this.mouthPos();
		for (int i = 0; i < 3; i++) {
			double ox = (this.random.nextDouble() - 0.5) * 12.0 * (1.2 - power);
			double oy = (this.random.nextDouble() - 0.5) * 12.0 * (1.2 - power);
			double oz = (this.random.nextDouble() - 0.5) * 12.0 * (1.2 - power);
			this.level().addAlwaysVisibleParticle(ParticleTypes.END_ROD, mouth.x + ox, mouth.y + oy, mouth.z + oz,
				-ox * 0.08, -oy * 0.08, -oz * 0.08);
		}
	}

	/** Der Strahl selbst besteht aus Block-Displays (siehe AtomicBeamFx); hier nur Funken, Rauch und Staub. */
	private void beamParticles() {
		Vec3 start = this.mouthPos();
		Vec3 dir = this.getViewVector(1.0F);
		Vec3 end = this.beamEnd(start, dir);
		double len = start.distanceTo(end);
		for (int i = 0; i < 8; i++) {
			double d = this.random.nextDouble() * len;
			Vec3 p = start.add(dir.scale(d));
			double sp = 10.0;
			this.level().addAlwaysVisibleParticle(ParticleTypes.ELECTRIC_SPARK, p.x + (this.random.nextDouble() - 0.5) * sp,
				p.y + (this.random.nextDouble() - 0.5) * sp, p.z + (this.random.nextDouble() - 0.5) * sp, 0.0, 0.0, 0.0);
		}
		for (int i = 0; i < 12; i++) {
			this.level().addAlwaysVisibleParticle(ParticleTypes.LARGE_SMOKE, end.x + (this.random.nextDouble() - 0.5) * 16.0,
				end.y + this.random.nextDouble() * 8.0, end.z + (this.random.nextDouble() - 0.5) * 16.0, 0.0, 0.3, 0.0);
			this.level().addAlwaysVisibleParticle(ParticleTypes.SOUL_FIRE_FLAME, end.x + (this.random.nextDouble() - 0.5) * 12.0,
				end.y + this.random.nextDouble() * 6.0, end.z + (this.random.nextDouble() - 0.5) * 12.0, 0.0, 0.4, 0.0);
		}
	}

	// ------------------------------------------------------------------
	// Schaden, Sounds, Eigenheiten
	// ------------------------------------------------------------------
	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		if (this.isEmerging()) {
			return false;
		}
		if (source.getEntity() == this || source.getDirectEntity() == this) {
			return false;
		}
		if (source.is(DamageTypeTags.IS_FALL) || source.is(DamageTypeTags.IS_FIRE)
			|| source.is(DamageTypeTags.IS_DROWNING) || source.is(DamageTypes.IN_WALL)
			|| source.is(DamageTypes.CRAMMING)) {
			return false;
		}
		return super.hurtServer(level, source, amount * 0.5F);
	}

	/** Welche Atemstrahl-Fähigkeit dieser Godzilla einsetzt (Minus One überschreibt das). */
	public Ability breathAbility() {
		return Ability.ATOMIC_BREATH;
	}

	protected SoundEvent roarSound() {
		return ModSounds.ROAR;
	}

	@Override
	public int getMaxHeadXRot() {
		return 80;
	}

	@Override
	public boolean canBreatheUnderwater() {
		return true;
	}

	@Override
	public boolean removeWhenFarAway(double distanceToClosestPlayer) {
		return false;
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return ModSounds.GROWL;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return ModSounds.GROWL;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return ModSounds.DEATH;
	}

	@Override
	protected float getSoundVolume() {
		return 10.0F;
	}

	@Override
	public int getAmbientSoundInterval() {
		return 400;
	}

	@Override
	protected void playStepSound(BlockPos pos, BlockState state) {
		// Eigene Schritt-Sounds: siehe footsteps()
	}
}
