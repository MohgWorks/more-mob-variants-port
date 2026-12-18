package com.mohgworks.moremobvariants.neoforge;

import java.util.function.Supplier;

import com.mohgworks.moremobvariants.MoreMobVariants;
import com.mohgworks.moremobvariants.platform.VariantStorage;
import com.mojang.serialization.Codec;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.entity.Mob;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** Stores the variant in a NeoForge data attachment that is saved with the entity and synced to every client. */
public class NeoForgeVariantStorage implements VariantStorage {
	private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
			DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, MoreMobVariants.MOD_ID);

	public static final Supplier<AttachmentType<String>> VARIANT = ATTACHMENTS.register("variant",
			() -> AttachmentType.builder(() -> "")
					.serialize(Codec.STRING.fieldOf("variant"), variant -> !variant.isEmpty())
					.sync(ByteBufCodecs.STRING_UTF8)
					.build());

	static void register(IEventBus modBus) {
		ATTACHMENTS.register(modBus);
	}

	@Override
	public String get(Mob mob) {
		String variant = mob.getExistingDataOrNull(VARIANT.get());
		return variant == null ? "" : variant;
	}

	@Override
	public void set(Mob mob, String variant) {
		if (variant.isEmpty()) {
			mob.removeData(VARIANT.get());
		} else {
			mob.setData(VARIANT.get(), variant);
		}
	}
}
