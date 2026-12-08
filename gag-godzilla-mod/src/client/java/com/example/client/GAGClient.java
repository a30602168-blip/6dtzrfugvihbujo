package com.example.client;

import com.example.client.model.GodzillaModel;
import com.example.client.model.GhidorahModel;
import com.example.client.render.GhidorahRenderer;
import com.example.client.render.GodzillaMinusOneRenderer;
import com.example.client.render.GodzillaRenderer;
import com.example.entity.ModEntities;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

public class GAGClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		EntityModelLayerRegistry.registerModelLayer(GodzillaModel.LAYER, GodzillaModel::createBodyLayer);
		EntityRendererRegistry.register(ModEntities.GODZILLA, GodzillaRenderer::new);
		EntityModelLayerRegistry.registerModelLayer(GodzillaModel.LAYER_MINUS_ONE, GodzillaModel::createMinusOneLayer);
		EntityRendererRegistry.register(ModEntities.GODZILLA_MINUS_ONE, GodzillaMinusOneRenderer::new);
		EntityModelLayerRegistry.registerModelLayer(GhidorahModel.LAYER, GhidorahModel::createBodyLayer);
		EntityRendererRegistry.register(ModEntities.KING_GHIDORAH, GhidorahRenderer::new);
	}
}
