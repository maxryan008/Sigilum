package dev.maximus.sigilum.api.registry;

import dev.maximus.sigilum.api.action.PrimitiveAction;
import dev.maximus.sigilum.api.mana.ManaAspect;
import dev.maximus.sigilum.api.sigil.SigilBehaviour;

public final class SigilumRegistries {
    public static final SigilumRegistry<ManaAspect> MANA_ASPECTS =
            new SigilumRegistry<>("mana_aspects");

    public static final SigilumRegistry<PrimitiveAction> PRIMITIVE_ACTIONS =
            new SigilumRegistry<>("primitive_actions");

    public static final SigilumRegistry<SigilBehaviour> SIGIL_BEHAVIOURS =
            new SigilumRegistry<>("sigil_behaviours");

    private SigilumRegistries() {
    }
}