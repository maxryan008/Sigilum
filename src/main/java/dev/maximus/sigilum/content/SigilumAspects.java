package dev.maximus.sigilum.content;

import dev.maximus.sigilum.Sigilum;
import dev.maximus.sigilum.api.mana.ManaAspect;
import dev.maximus.sigilum.api.registry.SigilumRegistries;
import net.minecraft.resources.ResourceLocation;

public final class SigilumAspects {
    public static final ResourceLocation RAW_ID = Sigilum.id("raw");
    public static final ResourceLocation THERMAL_ID = Sigilum.id("thermal");
    public static final ResourceLocation KINETIC_ID = Sigilum.id("kinetic");
    public static final ResourceLocation VITAL_ID = Sigilum.id("vital");
    public static final ResourceLocation SPATIAL_ID = Sigilum.id("spatial");
    public static final ResourceLocation ENTROPIC_ID = Sigilum.id("entropic");

    public static final ResourceLocation STRUCTURAL_ID = Sigilum.id("structural");

    public static ManaAspect RAW;
    public static ManaAspect THERMAL;
    public static ManaAspect KINETIC;
    public static ManaAspect VITAL;
    public static ManaAspect SPATIAL;
    public static ManaAspect ENTROPIC;

    public static ManaAspect STRUCTURAL;

    private SigilumAspects() {
    }

    public static void register() {
        RAW = register(RAW_ID, 1.0D);
        THERMAL = register(THERMAL_ID, 1.15D);
        KINETIC = register(KINETIC_ID, 1.1D);
        VITAL = register(VITAL_ID, 1.25D);
        SPATIAL = register(SPATIAL_ID, 1.8D);
        ENTROPIC = register(ENTROPIC_ID, 1.6D);
        STRUCTURAL = register(STRUCTURAL_ID, 1.2D);
    }

    private static ManaAspect register(ResourceLocation id, double instabilityModifier) {
        return SigilumRegistries.MANA_ASPECTS.register(id, new ManaAspect(id, instabilityModifier));
    }
}