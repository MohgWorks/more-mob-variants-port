package com.mohgworks.moremobvariants;

/** Implemented on every Mob (via mixin). Only zombies, skeletons, spiders and sheep ever get a non-empty value. */
public interface VariantHolder {
	String moremobvariants$getVariant();

	void moremobvariants$setVariant(String variant);
}
