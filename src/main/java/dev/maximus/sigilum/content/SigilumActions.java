package dev.maximus.sigilum.content;

import dev.maximus.sigilum.api.action.PrimitiveAction;
import dev.maximus.sigilum.api.registry.SigilumRegistries;
import dev.maximus.sigilum.content.action.HeatAction;
import dev.maximus.sigilum.content.action.SizeEntityAction;

public final class SigilumActions {
    public static PrimitiveAction HEAT;
    public static PrimitiveAction SIZE_ENTITY;

    private SigilumActions() {
    }

    public static void register() {
        HEAT = SigilumRegistries.PRIMITIVE_ACTIONS.register(HeatAction.ID, new HeatAction());
        SIZE_ENTITY = SigilumRegistries.PRIMITIVE_ACTIONS.register(SizeEntityAction.ID, new SizeEntityAction());
    }
}