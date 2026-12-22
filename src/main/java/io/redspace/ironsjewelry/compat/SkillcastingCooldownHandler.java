package io.redspace.ironsjewelry.compat;

import io.redspace.ironsjewelry.IronsJewelry;
import io.redspace.ironsjewelry.core.ICooldownHandler;
import io.redspace.ironsjewelry.core.data.QualityScalar;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Method;

/**
 * Iron's Spells 4.x
 */
public class SkillcastingCooldownHandler implements ICooldownHandler {
    private static final ResourceKey<Attribute> COOLDOWN_REDUCTION = ResourceKey.create(Registries.ATTRIBUTE, ResourceLocation.fromNamespaceAndPath("skillcasting", "cooldown_reduction"));

    private @Nullable Holder<Attribute> cooldownReduction;
    private @Nullable Method softCapFormula;

    public SkillcastingCooldownHandler() {
        try {
            cooldownReduction = BuiltInRegistries.ATTRIBUTE.getHolderOrThrow(COOLDOWN_REDUCTION);
            softCapFormula = Class.forName("io.redspace.skillcasting.util.SkillcastingUtils").getMethod("softCapFormula", double.class);
        } catch (Exception | LinkageError e) {
            IronsJewelry.LOGGER.warn("Skillcasting is loaded but its cooldown API could not be found, jewelry ignores cooldown reduction", e);
        }
    }

    @Override
    public int getCooldown(LivingEntity wearer, QualityScalar baseCooldown, double quality) {
        double cooldown = baseCooldown.sample(quality);
        if (wearer == null || softCapFormula == null) {
            return (int) cooldown;
        }
        try {
            double reduction = (double) softCapFormula.invoke(null, wearer.getAttributeValue(cooldownReduction));
            return (int) (cooldown * (2 - reduction));
        } catch (Exception e) {
            softCapFormula = null;
            IronsJewelry.LOGGER.warn("Skillcasting cooldown reduction failed, turning it off", e);
            return (int) cooldown;
        }
    }
}
