package com.mohgworks.moremobvariants.platform;

import java.util.ServiceLoader;

/** Finds the loader-specific implementations that the fabric and neoforge modules provide. */
public final class Services {
	public static final VariantStorage VARIANTS = load(VariantStorage.class);

	private Services() {
	}

	private static <T> T load(Class<T> type) {
		return ServiceLoader.load(type, Services.class.getClassLoader())
				.findFirst()
				.orElseThrow(() -> new IllegalStateException("No implementation of " + type.getName() + " found"));
	}
}
