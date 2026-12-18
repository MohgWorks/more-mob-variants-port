package com.mohgworks.moremobvariants;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.animal.wolf.WolfVariant;

/** Dog breeds that only come from breeding two specific wolf variants (50% chance per pup). */
public final class WolfBreeding {
	private record Recipe(Identifier a, Identifier b, Identifier child) {
		boolean matches(Identifier x, Identifier y) {
			return (a.equals(x) && b.equals(y)) || (a.equals(y) && b.equals(x));
		}
	}

	private static Identifier mc(String path) {
		return Identifier.withDefaultNamespace(path);
	}

	private static Identifier mmv(String path) {
		return MoreMobVariants.id(path);
	}

	private static final List<Recipe> RECIPES = List.of(
			new Recipe(mmv("jupiter"), mmv("golden_retriever"), mmv("basenji")),
			new Recipe(mc("rusty"), mc("ashen"), mmv("basenji")),
			new Recipe(mmv("husky"), mmv("golden_retriever"), mmv("french_bulldog")),
			new Recipe(mc("rusty"), mmv("golden_retriever"), mmv("french_bulldog")),
			new Recipe(mmv("jupiter"), mmv("husky"), mmv("german_shepherd")),
			new Recipe(mc("woods"), mc("chestnut"), mmv("german_shepherd")),
			new Recipe(mmv("jupiter"), mc("pale"), mmv("golden_retriever")),
			new Recipe(mc("rusty"), mc("pale"), mmv("golden_retriever")),
			new Recipe(mc("black"), mc("ashen"), mmv("husky")),
			new Recipe(mc("snowy"), mc("ashen"), mmv("husky")),
			new Recipe(mc("rusty"), mc("chestnut"), mmv("jupiter")),
			new Recipe(mc("rusty"), mc("woods"), mmv("jupiter")),
			new Recipe(mc("striped"), mc("woods"), mmv("jupiter")));

	public static Optional<Holder<WolfVariant>> pick(ServerLevel level, Holder<WolfVariant> p1, Holder<WolfVariant> p2) {
		Optional<Identifier> a = p1.unwrapKey().map(ResourceKey::identifier);
		Optional<Identifier> b = p2.unwrapKey().map(ResourceKey::identifier);
		if (a.isEmpty() || b.isEmpty() || level.getRandom().nextFloat() >= 0.5F) {
			return Optional.empty();
		}
		List<Identifier> options = new ArrayList<>();
		for (Recipe r : RECIPES) {
			if (r.matches(a.get(), b.get())) {
				options.add(r.child());
			}
		}
		if (options.isEmpty()) {
			return Optional.empty();
		}
		Identifier child = options.get(level.getRandom().nextInt(options.size()));
		return level.registryAccess().lookupOrThrow(Registries.WOLF_VARIANT)
				.get(ResourceKey.create(Registries.WOLF_VARIANT, child))
				.map(h -> (Holder<WolfVariant>) h);
	}

	private WolfBreeding() {
	}
}
