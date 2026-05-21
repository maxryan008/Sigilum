package dev.maximus.sigilum.api.action;

import net.minecraft.resources.ResourceLocation;

public interface PrimitiveAction {
    ResourceLocation id();

    boolean canApply(ActionContext context);

    ActionResult apply(ActionContext context);
}