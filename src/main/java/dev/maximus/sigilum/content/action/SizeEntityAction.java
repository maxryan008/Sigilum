package dev.maximus.sigilum.content.action;

import dev.maximus.sigilum.Sigilum;
import dev.maximus.sigilum.api.action.ActionContext;
import dev.maximus.sigilum.api.action.ActionResult;
import dev.maximus.sigilum.api.action.PrimitiveAction;
import dev.maximus.sigilum.content.SigilumAspects;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public final class SizeEntityAction implements PrimitiveAction {
    public static final ResourceLocation ID = Sigilum.id("size_entity");

    private static final ResourceLocation SCALE_MODIFIER_ID = Sigilum.id("size_spell_scale");
    private static final ResourceLocation SPEED_MODIFIER_ID = Sigilum.id("size_spell_speed");
    private static final ResourceLocation JUMP_MODIFIER_ID = Sigilum.id("size_spell_jump");

    @Override
    public ResourceLocation id() {
        return ID;
    }

    @Override
    public boolean canApply(ActionContext context) {
        return !context.entityTargets().isEmpty()
                && context.signal().aspect(SigilumAspects.STRUCTURAL_ID) > 0.0D;
    }

    @Override
    public ActionResult apply(ActionContext context) {
        if (!this.canApply(context)) {
            return ActionResult.FAILED;
        }

        double structural = context.signal().aspect(SigilumAspects.STRUCTURAL_ID);
        double pressure = context.signal().pressure();

        double scale = 1.0D - ((structural * pressure) / 400.0D);
        scale = clamp(scale, 0.25D, 4.0D);

        int durationTicks = durationTicks(context);

        for (Entity entity : context.entityTargets()) {
            if (entity instanceof LivingEntity living) {
                SizeSpellEffectTracker.apply(living, scale, durationTicks);
            }
        }

        return context.signal().instability() > 1.0D ? ActionResult.UNSTABLE : ActionResult.SUCCESS;
    }

    private static int durationTicks(ActionContext context) {
        double structural = context.signal().aspect(SigilumAspects.STRUCTURAL_ID);
        double frequency = context.signal().frequency();

        int ticks = (int) ((100.0D + structural * 2.0D) * frequency);
        return (int) clamp(ticks, 60.0D, 20.0D * 180.0D);
    }

    private static void applyTimedSize(LivingEntity living, double scale, int durationTicks) {
        SizeSpellEffectTracker.apply(living, scale, durationTicks);
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}