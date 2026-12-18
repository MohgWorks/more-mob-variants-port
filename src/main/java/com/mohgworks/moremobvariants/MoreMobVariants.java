package com.mohgworks.moremobvariants;

import java.util.List;

import com.mojang.serialization.Codec;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.minecraft.core.Holder;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.biome.Biome;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MoreMobVariants implements ModInitializer {
	public static final String MOD_ID = "moremobvariants";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	/** The variant name of a zombie, skeleton, spider or sheep. Saved with the entity and synced to clients. */
	public static final AttachmentType<String> VARIANT = AttachmentRegistry.<String>builder()
			.persistent(Codec.STRING)
			.syncWith(ByteBufCodecs.STRING_UTF8, AttachmentSyncPredicate.all())
			.buildAndRegister(id("variant"));

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		ServerEntityEvents.ENTITY_LOAD.register(MoreMobVariants::assignIfMissing);
		LOGGER.info("More Mob Variants loaded");
	}

	private static void assignIfMissing(Entity entity, ServerLevel level) {
		List<MobVariants.Variant> table = MobVariants.TABLES.get(entity.getType());
		if (table == null || entity.hasAttached(VARIANT)) {
			return;
		}
		entity.setAttached(VARIANT, pick(table, level.getBiome(entity.blockPosition()), level.getRandom()));
	}

	public static String pick(List<MobVariants.Variant> table, Holder<Biome> biome, RandomSource random) {
		double total = 0;
		for (MobVariants.Variant v : table) {
			if (v.biome() == null || biome.is(v.biome())) {
				total += v.weight();
			}
		}
		double roll = random.nextDouble() * total;
		for (MobVariants.Variant v : table) {
			if (v.biome() == null || biome.is(v.biome())) {
				roll -= v.weight();
				if (roll < 0) {
					return v.name();
				}
			}
		}
		return MobVariants.DEFAULT;
	}
}
