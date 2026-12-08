package com.example.entity;

import com.example.GAG;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public final class ModEntities {
	public static final EntityType<Godzilla> GODZILLA = register("godzilla",
		EntityType.Builder.of(Godzilla::new, MobCategory.MONSTER)
			.sized(Godzilla.BASE_WIDTH, Godzilla.BASE_HEIGHT)
			.eyeHeight(Godzilla.BASE_EYE_HEIGHT)
			.fireImmune()
			.clientTrackingRange(32)
			.updateInterval(2));

	public static final EntityType<KingGhidorah> KING_GHIDORAH = register("king_ghidorah",
		EntityType.Builder.of(KingGhidorah::new, MobCategory.MONSTER)
			.sized(KingGhidorah.BASE_WIDTH, KingGhidorah.BASE_HEIGHT)
			.eyeHeight(KingGhidorah.BASE_EYE_HEIGHT)
			.fireImmune()
			.clientTrackingRange(32)
			.updateInterval(2));

	public static final EntityType<GodzillaMinusOne> GODZILLA_MINUS_ONE = register("godzilla_minus_one",
		EntityType.Builder.of(GodzillaMinusOne::new, MobCategory.MONSTER)
			.sized(Godzilla.BASE_WIDTH + 0.4F, Godzilla.BASE_HEIGHT)
			.eyeHeight(Godzilla.BASE_EYE_HEIGHT)
			.fireImmune()
			.clientTrackingRange(32)
			.updateInterval(2));

	private ModEntities() {
	}

	private static <T extends Entity> EntityType<T> register(String name, EntityType.Builder<T> builder) {
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, GAG.id(name));
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
	}

	public static void init() {
		FabricDefaultAttributeRegistry.register(GODZILLA, Godzilla.createAttributes());
		FabricDefaultAttributeRegistry.register(GODZILLA_MINUS_ONE, GodzillaMinusOne.createMinusOneAttributes());
		FabricDefaultAttributeRegistry.register(KING_GHIDORAH, KingGhidorah.createAttributes());
	}
}
