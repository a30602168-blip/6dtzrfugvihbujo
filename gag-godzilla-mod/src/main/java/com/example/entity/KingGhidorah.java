package com.example.entity;

import com.example.fx.GravityBoltFx;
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
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * King Ghidorah (Monster Zero, 2019): fliegt, drei Köpfe mit Gravitationsstrahlen (goldene Blitze),
 * Flügelstoß, Bisse, zwei Schwänze und Kreischen. Kämpft gegen Godzilla.
 */
public class KingGhidorah extends PathfinderMob {
	public static final float SCALE = 10.0F;
	public static final float BASE_WIDTH = 4.0F;
	public static final float BASE_HEIGHT = 8.0F;
	public static final float BASE_EYE_HEIGHT = 7.4F;
	private static final float BEAM_RADIUS = 6.0F;

	private static final EntityDataAccessor<Integer> DATA_ABILITY =
		SynchedEntityData.defineId(KingGhidorah.class, EntityDataSerializers.INT);

	public int abilityTime;
	private int abilityCooldown = 80;
	private GravityBoltFx boltFx;

	/** Für das Modell: Neigung im Flug und Fluggeschwindigkeit (Client + Server). */
	public float bodyPitch, bodyPitchO, speedAmp, speedAmpO;

	public KingGhidorah(EntityType<? extends KingGhidorah> type, Level level) {
		super(type, level);
		this.setNoGravity(true);
		this.setPersistenceRequired();
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Mob.createMobAttributes()
			.add(Attributes.MAX_HEALTH, 1000.0)
			.add(Attributes.MOVEMENT_SPEED, 0.3)
			.add(Attributes.FOLLOW_RANGE, 300.0)
			.add(Attributes.ARMOR, 15.0)
			.add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
			.add(Attributes.ATTACK_DAMAGE, 30.0)
			.add(Attributes.SCALE, SCALE);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(DATA_ABILITY, 0);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(1, new GhidorahCombatGoal(this));
		this.goalSelector.addGoal(5, new GhidorahWanderGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Godzilla.class, false));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
	}

	// ------------------------------------------------------------------
	// Zustand
	// ------------------------------------------------------------------
	public GhidorahAbility getAbility() {
		return GhidorahAbility.byId(this.entityData.get(DATA_ABILITY));
	}

	private void setAbility(GhidorahAbility a) {
		this.entityData.set(DATA_ABILITY, a.ordinal());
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

	public boolean tryStartAbility(GhidorahAbility a) {
		if (this.getAbility() != GhidorahAbility.NONE || a == GhidorahAbility.NONE) {
			return false;
		}
		this.beginAbility(a);
		return true;
	}

	public boolean forceAbility(GhidorahAbility a) {
		if (a == GhidorahAbility.NONE) {
			return false;
		}
		this.beginAbility(a);
		return true;
	}

	private void beginAbility(GhidorahAbility a) {
		this.stopBoltFx();
		this.setAbility(a);
		this.abilityTime = 0;
		switch (a) {
			case SCREECH -> this.playSound(ModSounds.GHIDORAH_ROAR, 16.0F, 0.95F + this.random.nextFloat() * 0.1F);
			case GRAVITY_BEAM -> this.playSound(ModSounds.GHIDORAH_BEAM, 14.0F, 1.2F);
			case BITE -> this.playSound(ModSounds.GHIDORAH_HURT, 14.0F, 0.8F);
			default -> {
			}
		}
	}

	// ------------------------------------------------------------------
	// Flug
	// ------------------------------------------------------------------
	/** Beschleunigt sanft Richtung Zielpunkt (maxSpeed in Blöcken pro Tick). */
	public void flyToward(double tx, double ty, double tz, double maxSpeed) {
		Vec3 to = new Vec3(tx - this.getX(), ty - this.getY(), tz - this.getZ());
		double d = to.length();
		Vec3 want = d < 1.0E-3 ? Vec3.ZERO : to.scale(Math.min(maxSpeed, d * 0.06) / d);
		Vec3 v = this.getDeltaMovement();
		this.setDeltaMovement(v.add(want.subtract(v).scale(0.07)));
	}

	public void hover() {
		this.setDeltaMovement(this.getDeltaMovement().scale(0.9));
	}

	@Override
	public void travel(Vec3 input) {
		if (this.isDeadOrDying()) {
			this.setDeltaMovement(this.getDeltaMovement().add(0.0, -0.08, 0.0));
		} else {
			this.setDeltaMovement(this.getDeltaMovement().scale(0.97));
		}
		this.move(MoverType.SELF, this.getDeltaMovement());
	}

	public void turnBodyToward(double tx, double tz, float maxStep) {
		float targetYaw = (float) (Mth.atan2(tz - this.getZ(), tx - this.getX()) * (180.0 / Math.PI)) - 90.0F;
		float yaw = Mth.approachDegrees(this.getYRot(), targetYaw, maxStep);
		this.setYRot(yaw);
		this.yBodyRot = yaw;
	}

	@Override
	public int getMaxHeadXRot() {
		return 85;
	}

	// ------------------------------------------------------------------
	// Tick
	// ------------------------------------------------------------------
	@Override
	public void tick() {
		super.tick();
		double dx = this.getX() - this.xo;
		double dy = this.getY() - this.yo;
		double dz = this.getZ() - this.zo;
		double flat = Math.sqrt(dx * dx + dz * dz);
		this.bodyPitchO = this.bodyPitch;
		this.speedAmpO = this.speedAmp;
		float targetPitch = (float) Mth.clamp(-dy * 0.4 + flat * 0.2, -0.5, 0.5);
		this.bodyPitch += (targetPitch - this.bodyPitch) * 0.1F;
		this.speedAmp += ((float) Mth.clamp(flat / 1.5, 0.0, 1.0) - this.speedAmp) * 0.1F;

		if (this.level() instanceof ServerLevel serverLevel) {
			this.serverTick(serverLevel);
		} else {
			this.clientTick();
		}
	}

	private void serverTick(ServerLevel level) {
		if (this.isDeadOrDying()) {
			this.stopBoltFx();
			return;
		}
		if (this.tickCount % 28 == 0) {
			this.playSound(ModSounds.GHIDORAH_FLAP, 9.0F, 0.9F + this.random.nextFloat() * 0.2F);
		}
		if (this.abilityCooldown > 0) {
			this.abilityCooldown--;
		}
		this.tickAbility(level);
	}

	private void tickAbility(ServerLevel level) {
		GhidorahAbility a = this.getAbility();
		if (a == GhidorahAbility.NONE) {
			return;
		}
		this.abilityTime++;
		int t = this.abilityTime;
		float s = this.getScale();
		switch (a) {
			case SCREECH -> {
				if (t >= 10 && t <= 40 && t % 3 == 0) {
					this.shockwave(level, s * 6.0, 1.5, 0.35, 0.0F);
				}
			}
			case GRAVITY_BEAM -> this.gravityTick(level, t);
			case WING_BLAST -> {
				if (t == 14) {
					this.playSound(ModSounds.GHIDORAH_FLAP, 16.0F, 0.6F);
				}
				if (t == 18) {
					this.shockwave(level, s * 5.5, 4.0, 1.0, 12.0F);
					for (int ring = 1; ring <= 3; ring++) {
						for (int i = 0; i < 14; i++) {
							double ang = i / 14.0 * Math.PI * 2.0;
							double r = ring * s * 1.5;
							level.sendParticles(ParticleTypes.CLOUD, this.getX() + Math.cos(ang) * r, this.getY() - 4.0,
								this.getZ() + Math.sin(ang) * r, 3, 1.0, 0.5, 1.0, 0.2);
						}
					}
				}
			}
			case BITE -> {
				if (t == 14) {
					this.coneAttack(level, s * 4.2, 0.4, 55.0F, 1.5, 0.4);
				}
				if (t == 20 || t == 26) {
					this.coneAttack(level, s * 4.2, 0.2, 35.0F, 1.5, 0.4);
				}
			}
			case TAIL_WHIP -> {
				if (t == 10) {
					this.playSound(ModSounds.GHIDORAH_FLAP, 12.0F, 0.7F);
				}
				if (t == 18 || t == 26 || t == 34) {
					this.shockwave(level, s * 5.0, 3.0, 0.6, 22.0F);
				}
			}
			default -> {
			}
		}
		if (this.abilityTime >= a.duration) {
			this.stopBoltFx();
			this.setAbility(GhidorahAbility.NONE);
			this.abilityCooldown = 40 + this.random.nextInt(60);
		}
	}

	// ------------------------------------------------------------------
	// Gravitationsstrahlen (drei Köpfe)
	// ------------------------------------------------------------------
	public Vec3 forwardVec() {
		float yaw = this.yBodyRot * ((float) Math.PI / 180F);
		return new Vec3(-Mth.sin(yaw), 0.0, Mth.cos(yaw));
	}

	/** Maulposition: Kopf 0 = Mitte, 1 und 2 = außen (passend zum Modell). */
	public Vec3 mouthPos(int head) {
		float s = this.getScale();
		Vec3 f = this.forwardVec();
		Vec3 right = new Vec3(-f.z, 0.0, f.x);
		double fwd = head == 0 ? 2.45 : 2.63;
		double side = head == 0 ? 0.0 : (head == 1 ? 1.5 : -1.5);
		double up = head == 0 ? 7.8 : 7.28;
		Vec3 look = this.getViewVector(1.0F);
		return this.position().add(f.scale(fwd * s)).add(right.scale(side * s)).add(0.0, up * s + look.y * 1.5 * s, 0.0);
	}

	public Vec3 beamDir(int head, int t) {
		Vec3 v = this.getViewVector(1.0F);
		if (head == 1) {
			v = v.yRot(0.22F);
		} else if (head == 2) {
			v = v.yRot(-0.22F);
		}
		Vec3 wob = new Vec3(Math.sin(t * 0.8 + head * 2.0), Math.cos(t * 0.6 + head), Math.sin(t * 0.5 + head * 3.0)).scale(0.03);
		return v.add(wob).normalize();
	}

	public Vec3 beamEnd(Vec3 start, Vec3 dir) {
		Vec3 far = start.add(dir.scale(15.0 * this.getScale()));
		BlockHitResult hit = this.level().clip(
			new ClipContext(start, far, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
		return hit.getType() == HitResult.Type.MISS ? far : hit.getLocation();
	}

	private void gravityTick(ServerLevel level, int t) {
		LivingEntity target = this.getTarget();
		if (target != null) {
			this.getLookControl().setLookAt(target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ(), 10.0F, 40.0F);
			this.turnBodyToward(target.getX(), target.getZ(), 2.0F);
		}
		this.hover();
		if (this.boltFx == null) {
			this.boltFx = new GravityBoltFx();
		}
		int charge = GhidorahAbility.BEAM_CHARGE_TICKS;
		float s = this.getScale();
		Vec3[] starts = new Vec3[3];
		Vec3[] ends = new Vec3[3];
		for (int k = 0; k < 3; k++) {
			starts[k] = this.mouthPos(k);
			ends[k] = this.beamEnd(starts[k], this.beamDir(k, t));
		}
		if (t < charge) {
			if (t % 2 == 0) {
				this.boltFx.charge(level, starts, t / (float) charge, t, s);
			}
			return;
		}
		if ((t - charge) % 40 == 0 && t > charge) {
			this.playSound(ModSounds.GHIDORAH_BEAM, 16.0F, 1.2F);
		}
		this.boltFx.fire(level, starts, ends, t - charge, s, GhidorahAbility.GRAVITY_BEAM.duration - charge);

		for (int k = 0; k < 3; k++) {
			Vec3 start = starts[k];
			Vec3 end = ends[k];
			if (t % 4 == k % 4) {
				AABB box = new AABB(start, end).inflate(BEAM_RADIUS + 2.0);
				for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, box, this::isValidVictim)) {
					Vec3 c = e.position().add(0.0, e.getBbHeight() * 0.5, 0.0);
					if (distanceToSegment(c, start, end) <= BEAM_RADIUS + e.getBbWidth() * 0.5) {
						e.hurtServer(level, this.damageSources().mobAttack(this), 9.0F);
						e.setRemainingFireTicks(60);
					}
				}
			}
			if ((t + k * 2) % 8 == 0) {
				LightningBolt bolt = new LightningBolt(EntityType.LIGHTNING_BOLT, level);
				bolt.setPos(end.x, end.y, end.z);
				bolt.setVisualOnly(true);
				level.addFreshEntity(bolt);
				level.explode(this, end.x, end.y, end.z, 3.0F, Level.ExplosionInteraction.NONE);
			}
			if (GodzillaSettings.destruction && (t + k) % 4 == 0) {
				this.carveSphere(level, end, 5, 300);
			}
		}
	}

	private void stopBoltFx() {
		if (this.boltFx != null && this.level() instanceof ServerLevel sl) {
			this.boltFx.stop(sl);
		}
		this.boltFx = null;
	}

	@Override
	public void remove(Entity.RemovalReason reason) {
		this.stopBoltFx();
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
	// Nahkampf
	// ------------------------------------------------------------------
	private boolean isValidVictim(LivingEntity e) {
		if (e == this || !e.isAlive() || e instanceof KingGhidorah) {
			return false;
		}
		return !(e instanceof Player p && (p.isCreative() || p.isSpectator()));
	}

	private AABB reachBox(double radius) {
		return new AABB(this.getX() - radius, this.getY() - 60.0, this.getZ() - radius,
			this.getX() + radius, this.getY() + this.getBbHeight(), this.getZ() + radius);
	}

	private void knock(LivingEntity e, double dx, double dz, double strength, double up) {
		double resist = 1.0 - e.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE);
		if (resist <= 0.0) {
			return;
		}
		double len = Math.sqrt(dx * dx + dz * dz);
		if (len < 1.0E-4) {
			double a = this.random.nextDouble() * Math.PI * 2.0;
			dx = Math.cos(a);
			dz = Math.sin(a);
			len = 1.0;
		}
		e.setDeltaMovement(e.getDeltaMovement().add(dx / len * strength * resist, up * resist, dz / len * strength * resist));
		e.hurtMarked = true;
	}

	private void shockwave(ServerLevel level, double radius, double kb, double up, float damage) {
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
					BlockState state = level.getBlockState(pos);
					if (state.isAir() || state.getBlock() instanceof LiquidBlock || state.getDestroySpeed(level, pos) < 0.0F) {
						continue;
					}
					budget--;
					BlockPos fixed = pos.immutable();
					if (((fixed.getX() * 31 + fixed.getZ() * 17 + fixed.getY()) & 7) == 0) {
						level.destroyBlock(fixed, false);
					} else {
						level.removeBlock(fixed, false);
					}
				}
			}
		}
	}

	// ------------------------------------------------------------------
	// Client: Partikel
	// ------------------------------------------------------------------
	private void clientTick() {
		GhidorahAbility a = this.getAbility();
		if (a != GhidorahAbility.NONE) {
			this.abilityTime++;
		}
		if (a != GhidorahAbility.GRAVITY_BEAM) {
			return;
		}
		if (this.abilityTime < GhidorahAbility.BEAM_CHARGE_TICKS) {
			this.chargeParticles();
		} else {
			this.beamParticles();
		}
	}

	private void chargeParticles() {
		float power = Mth.clamp(this.abilityTime / (float) GhidorahAbility.BEAM_CHARGE_TICKS, 0.1F, 1.0F);
		for (int k = 0; k < 3; k++) {
			Vec3 m = this.mouthPos(k);
			for (int i = 0; i < 3; i++) {
				double ox = (this.random.nextDouble() - 0.5) * 14.0 * (1.2 - power);
				double oy = (this.random.nextDouble() - 0.5) * 14.0 * (1.2 - power);
				double oz = (this.random.nextDouble() - 0.5) * 14.0 * (1.2 - power);
				this.level().addAlwaysVisibleParticle(ParticleTypes.ELECTRIC_SPARK, m.x + ox, m.y + oy, m.z + oz,
					-ox * 0.1, -oy * 0.1, -oz * 0.1);
				if (i == 0) {
					this.level().addAlwaysVisibleParticle(ParticleTypes.FLAME, m.x + ox, m.y + oy, m.z + oz,
						-ox * 0.08, -oy * 0.08, -oz * 0.08);
				}
			}
		}
	}

	/** Die Blitze selbst sind Block-Displays (siehe GravityBoltFx); hier nur Funken und Rauch an den Einschlägen. */
	private void beamParticles() {
		for (int k = 0; k < 3; k++) {
			Vec3 start = this.mouthPos(k);
			Vec3 dir = this.beamDir(k, this.abilityTime);
			Vec3 end = this.beamEnd(start, dir);
			for (int i = 0; i < 6; i++) {
				this.level().addAlwaysVisibleParticle(ParticleTypes.ELECTRIC_SPARK, end.x + (this.random.nextDouble() - 0.5) * 12.0,
					end.y + this.random.nextDouble() * 6.0, end.z + (this.random.nextDouble() - 0.5) * 12.0, 0.0, 0.3, 0.0);
			}
			for (int i = 0; i < 3; i++) {
				this.level().addAlwaysVisibleParticle(ParticleTypes.LARGE_SMOKE, end.x + (this.random.nextDouble() - 0.5) * 8.0,
					end.y + this.random.nextDouble() * 3.0, end.z + (this.random.nextDouble() - 0.5) * 8.0, 0.0, 0.2, 0.0);
			}
		}
	}

	// ------------------------------------------------------------------
	// Schaden, Sounds
	// ------------------------------------------------------------------
	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		if (source.getEntity() == this || source.getDirectEntity() == this) {
			return false;
		}
		if (source.is(DamageTypeTags.IS_FALL) || source.is(DamageTypeTags.IS_FIRE)
			|| source.is(DamageTypeTags.IS_DROWNING) || source.is(DamageTypes.IN_WALL)
			|| source.is(DamageTypes.CRAMMING) || source.is(DamageTypeTags.IS_LIGHTNING)) {
			return false;
		}
		return super.hurtServer(level, source, amount * 0.5F);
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
		return ModSounds.GHIDORAH_ROAR;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return ModSounds.GHIDORAH_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return ModSounds.GHIDORAH_DEATH;
	}

	@Override
	protected float getSoundVolume() {
		return 10.0F;
	}

	@Override
	public int getAmbientSoundInterval() {
		return 500;
	}

	@Override
	protected void playStepSound(BlockPos pos, BlockState state) {
	}
}
