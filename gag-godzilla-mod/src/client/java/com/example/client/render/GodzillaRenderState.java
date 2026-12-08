package com.example.client.render;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class GodzillaRenderState extends LivingEntityRenderState {
	public int ability;
	public float abilityTime;
	public float stridePhase;
	public float walkAmp;
	/** 0 = ganz unter dem Meeresboden, 1 = voll aufgetaucht. */
	public float emerge = 1.0F;
	/** Rückenplatten leuchten (Atemstrahl). */
	public boolean charging;
	/** Wiedergeborene Form (Minus One 2026). */
	public boolean reborn;
}
