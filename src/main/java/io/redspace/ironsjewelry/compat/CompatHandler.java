package io.redspace.ironsjewelry.compat;

import io.redspace.ironsjewelry.core.CooldownHandler;
import net.neoforged.fml.ModList;

public class CompatHandler {
    public static void init() {
        // Iron's Spells 4.x loads both mods, and its cooldown attribute belongs to skillcasting
        if (ModList.get().isLoaded("skillcasting")) {
            CooldownHandler.INSTANCE = new SkillcastingCooldownHandler();
        } else if (ModList.get().isLoaded("irons_spellbooks")) {
            CooldownHandler.INSTANCE = new ISSCooldownHandler();
        }
    }
}
