package com.mohgworks.moremobvariants.fabric;

import com.mohgworks.moremobvariants.MoreMobVariants;
import net.fabricmc.api.ModInitializer;

public class MoreMobVariantsFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        FabricVariantStorage.register();
        MoreMobVariants.init();
    }
}
