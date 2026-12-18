package com.mohgworks.moremobvariants.neoforge;

import com.mohgworks.moremobvariants.MoreMobVariants;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(MoreMobVariants.MOD_ID)
public class MoreMobVariantsNeoForge {
    public MoreMobVariantsNeoForge(IEventBus modBus) {
        NeoForgeVariantStorage.register(modBus);
        MoreMobVariants.init();
    }
}
