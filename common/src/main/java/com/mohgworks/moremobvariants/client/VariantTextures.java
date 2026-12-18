package com.mohgworks.moremobvariants.client;

import com.mohgworks.moremobvariants.MobVariants;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.resources.Identifier;

public final class VariantTextures {
	public static String variant(EntityRenderState state) {
		return state instanceof RenderVariantHolder holder ? holder.moremobvariants$getVariant() : null;
	}

	/** The variant texture for an adult mob, or null to keep the vanilla texture. */
	public static Identifier adult(EntityRenderState state, boolean baby, String mob) {
		String variant = variant(state);
		if (baby || variant == null || variant.isEmpty() || variant.equals(MobVariants.DEFAULT)) {
			return null;
		}
		return MobVariants.texture(mob, variant);
	}

	private VariantTextures() {
	}
}
