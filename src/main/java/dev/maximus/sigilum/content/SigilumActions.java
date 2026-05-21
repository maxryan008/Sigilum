package dev.maximus.sigilum.content;

import dev.maximus.sigilum.api.action.PrimitiveAction;
import dev.maximus.sigilum.api.registry.SigilumRegistries;
import dev.maximus.sigilum.content.action.HeatAction;

public final class SigilumActions {
    public static PrimitiveAction HEAT;

    private SigilumActions() {
    }

    public static void register() {
        HEAT = SigilumRegistries.PRIMITIVE_ACTIONS.register(HeatAction.ID, new HeatAction());
    }
}