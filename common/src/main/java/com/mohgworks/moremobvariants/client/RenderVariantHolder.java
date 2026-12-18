package com.mohgworks.moremobvariants.client;

/** Implemented on LivingEntityRenderState (via mixin): the variant copied from the entity for this frame. */
public interface RenderVariantHolder {
	String moremobvariants$getVariant();

	void moremobvariants$setVariant(String variant);
}
