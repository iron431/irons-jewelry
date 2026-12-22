package io.redspace.ironsjewelry.compat;

import io.redspace.ironsjewelry.core.CooldownHandler;
import net.neoforged.fml.ModList;

public class CompatHandler {
    public static void init() {
        if (ModList.get().isLoaded("skillcasting")) {
            CooldownHandler.INSTANCE = new SkillcastingCooldownHandler();
        }
    }
}
