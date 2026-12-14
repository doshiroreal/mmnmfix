package com.example.examplemod;

import net.neoforged.fml.common.Mod;

/**
 * MMNM Compat Fix
 * Patches Mine Mine no Mi's throwing weapons so a weapon that lost its item
 * no longer crashes the world when it loads.
 * All the actual work happens in mixin/ThrowingWeaponEntityMixin.java.
 */
@Mod(ExampleMod.MODID)
public class ExampleMod {
    public static final String MODID = "mmnmfix";

    public ExampleMod() {
    }
}
