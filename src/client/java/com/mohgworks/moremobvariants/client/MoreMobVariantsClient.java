package com.mohgworks.moremobvariants.client;

import com.mohgworks.moremobvariants.MobVariants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.resources.Identifier;

public class MoreMobVariantsClient implements ClientModInitializer {
	/** Variant name copied from the entity onto its render state each frame (null = vanilla look). */
	public static final RenderStateDataKey<String> VARIANT = RenderStateDataKey.create(() -> "moremobvariants:variant");

	@Override
	public void onInitializeClient() {
	}

	/** The variant texture for an adult mob, or null to keep the vanilla texture. */
	public static Identifier adultTexture(EntityRenderState state, boolean baby, String mob) {
		String variant = state.getData(VARIANT);
		if (baby || variant == null || variant.equals(MobVariants.DEFAULT)) {
			return null;
		}
		return MobVariants.texture(mob, variant);
	}
}
