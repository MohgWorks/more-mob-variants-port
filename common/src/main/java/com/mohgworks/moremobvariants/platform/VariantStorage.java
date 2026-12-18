package com.mohgworks.moremobvariants.platform;

import net.minecraft.world.entity.Mob;

/**
 * Loader-specific storage for a mob's variant name. Each loader saves it with the entity and syncs it to clients
 * using its own data attachment system (NeoForge does not allow mods to add synched data to vanilla entities).
 */
public interface VariantStorage {
	/** The stored variant, or an empty string if none has been set. */
	String get(Mob mob);

	void set(Mob mob, String variant);
}
