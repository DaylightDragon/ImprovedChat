package org.daylight.neoforge;

import net.neoforged.fml.common.Mod;

import org.daylight.ExampleMod;

@Mod(ExampleMod.MOD_ID)
public final class ExampleModNeoForge {
    public ExampleModNeoForge() {
        // Run our common setup.
        ExampleMod.init();
    }
}
