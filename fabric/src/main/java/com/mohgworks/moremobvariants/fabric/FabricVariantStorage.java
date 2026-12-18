package com.mohgworks.moremobvariants.fabric;

import com.mohgworks.moremobvariants.MoreMobVariants;
import com.mohgworks.moremobvariants.platform.VariantStorage;
import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.entity.Mob;

/** Stores the variant in a Fabric data attachment that is saved with the entity and synced to every client. */
public class FabricVariantStorage implements VariantStorage {
	public static final AttachmentType<String> VARIANT = AttachmentRegistry.<String>builder()
			.persistent(Codec.STRING)
			.syncWith(ByteBufCodecs.STRING_UTF8, AttachmentSyncPredicate.all())
			.buildAndRegister(MoreMobVariants.id("variant"));

	/** Loads this class so the attachment type is registered during mod init. */
	static void register() {
	}

	@Override
	public String get(Mob mob) {
		String variant = mob.getAttached(VARIANT);
		return variant == null ? "" : variant;
	}

	@Override
	public void set(Mob mob, String variant) {
		if (variant.isEmpty()) {
			mob.removeAttached(VARIANT);
		} else {
			mob.setAttached(VARIANT, variant);
		}
	}
}
