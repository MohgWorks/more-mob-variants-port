package com.mohgworks.moremobvariants;

import java.util.List;

import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Biome;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class MoreMobVariants {
	public static final String MOD_ID = "moremobvariants";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	/** Called by each loader's entrypoint. */
	public static void init() {
		LOGGER.info("More Mob Variants loaded");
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

	private MoreMobVariants() {
	}
}
