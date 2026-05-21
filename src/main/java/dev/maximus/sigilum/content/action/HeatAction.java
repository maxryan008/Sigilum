package dev.maximus.sigilum.content.action;

import dev.maximus.sigilum.Sigilum;
import dev.maximus.sigilum.api.action.ActionContext;
import dev.maximus.sigilum.api.action.ActionResult;
import dev.maximus.sigilum.api.action.PrimitiveAction;
import dev.maximus.sigilum.content.SigilumAspects;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public final class HeatAction implements PrimitiveAction {
    public static final ResourceLocation ID = Sigilum.id("heat");

    @Override
    public ResourceLocation id() {
        return ID;
    }

    @Override
    public boolean canApply(ActionContext context) {
        return context.signal().aspect(SigilumAspects.THERMAL_ID) > 0.0D;
    }

    @Override
    public ActionResult apply(ActionContext context) {
        ServerLevel level = context.level();
        double thermal = context.signal().aspect(SigilumAspects.THERMAL_ID);
        double strength = Math.min(thermal, context.signal().amount());

        for (Entity entity : context.entityTargets()) {
            if (entity instanceof LivingEntity living) {
                living.setRemainingFireTicks((int) Math.min(200, 20 + strength * 10.0D));
            }
        }

        for (BlockPos pos : context.blockTargets()) {
            if (strength >= 10.0D && level.isEmptyBlock(pos.above())) {
                level.setBlockAndUpdate(pos.above(), net.minecraft.world.level.block.Blocks.FIRE.defaultBlockState());
            }
        }

        return context.signal().instability() > 1.0D ? ActionResult.UNSTABLE : ActionResult.SUCCESS;
    }
}