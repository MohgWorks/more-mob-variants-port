package com.mohgworks.moremobvariants;

import java.util.List;
import java.util.Map;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.biome.Biome;

/**
 * Variant tables for the mobs that vanilla has no variant registry for.
 * Pigs, cows, chickens, cats and wolves use vanilla's data-driven variants instead
 * (see data/moremobvariants/*_variant).
 */
public final class MobVariants {
	public static final String DEFAULT = "default";

	/** One weighted variant. {@code biome} limits where it can be picked; null means anywhere. */
	public record Variant(String name, double weight, TagKey<Biome> biome, boolean customWool, boolean customEyes) {
		static Variant of(String name, double weight) {
			return new Variant(name, weight, null, false, false);
		}
	}

	private static TagKey<Biome> biomeTag(String path) {
		return TagKey.create(Registries.BIOME, MoreMobVariants.id(path));
	}

	private static Variant wool(String name, double weight) {
		return new Variant(name, weight, null, true, false);
	}

	private static Variant eyes(String name, double weight) {
		return new Variant(name, weight, null, false, true);
	}

	public static final Map<EntityType<?>, List<Variant>> TABLES = Map.of(
			EntityTypes.ZOMBIE, List.of(
					Variant.of(DEFAULT, 3), Variant.of("alex", 2), Variant.of("ari", 1), Variant.of("efe", 1),
					Variant.of("kai", 1), Variant.of("makena", 1), Variant.of("noor", 1), Variant.of("sunny", 1),
					Variant.of("zuri", 1)),
			// Frostbites: the zombie skins above, frozen, plus three cold-weather originals.
			// Names match the zombie table so a zombie keeps its look when it freezes.
			EntityTypes.FROSTBITE, List.of(
					Variant.of(DEFAULT, 3), Variant.of("alex", 2), Variant.of("ari", 1), Variant.of("efe", 1),
					Variant.of("kai", 1), Variant.of("makena", 1), Variant.of("noor", 1), Variant.of("sunny", 1),
					Variant.of("zuri", 1), Variant.of("trapper", 2), Variant.of("mountaineer", 1),
					Variant.of("ice_fisher", 2)),
			EntityTypes.SKELETON, List.of(
					Variant.of(DEFAULT, 4), Variant.of("dungeons", 3), Variant.of("weathered", 2), Variant.of("sandy", 1),
					new Variant("mossy", 2, biomeTag("spawn_mossy_skeletons"), false, false),
					new Variant("sandy", 4, biomeTag("increased_sandy_skeletons"), false, false)),
			EntityTypes.SPIDER, List.of(
					Variant.of(DEFAULT, 5), eyes("brown", 3), Variant.of("tarantula", 2), Variant.of("black_widow", 1),
					// "bone" was weight 1 with an 80% discard chance in the original
					eyes("bone", 0.2)),
			EntityTypes.SHEEP, List.of(
					Variant.of(DEFAULT, 4), wool("fuzzy", 2), wool("patched", 2), wool("rocky", 2), wool("inky", 1),
					wool("long_nosed", 1)));

	/** Variants that only appear when the mob is given a matching name tag. */
	public static final Map<EntityType<?>, Map<String, String>> NAME_TAGS = Map.of(
			EntityTypes.SHEEP, Map.of("rainbow", "rainbow"));

	public static final java.util.Set<String> CUSTOM_WOOL = java.util.Set.of(
			"fuzzy", "patched", "rocky", "inky", "long_nosed", "rainbow");
	public static final java.util.Set<String> CUSTOM_SPIDER_EYES = java.util.Set.of("brown", "bone");

	/** True if {@code type} has {@code variant} in its table, so a converted mob can keep it. */
	public static boolean has(EntityType<?> type, String variant) {
		List<Variant> table = TABLES.get(type);
		return table != null && table.stream().anyMatch(v -> v.name().equals(variant));
	}

	public static Identifier texture(String mob, String variant) {
		return MoreMobVariants.id("textures/entity/" + mob + "/" + variant + ".png");
	}

	private MobVariants() {
	}
}
