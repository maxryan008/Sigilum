package dev.maximus.sigilum.content.action;

import dev.maximus.sigilum.Sigilum;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

public final class SizeSpellEffectTracker {
    private static final ResourceLocation SCALE_MODIFIER_ID = Sigilum.id("size_spell_scale");
    private static final ResourceLocation SPEED_MODIFIER_ID = Sigilum.id("size_spell_speed");
    private static final ResourceLocation JUMP_MODIFIER_ID = Sigilum.id("size_spell_jump");

    private static final Map<UUID, ActiveSizeEffect> ACTIVE = new HashMap<>();

    private SizeSpellEffectTracker() {
    }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            Iterator<Map.Entry<UUID, ActiveSizeEffect>> iterator = ACTIVE.entrySet().iterator();

            while (iterator.hasNext()) {
                Map.Entry<UUID, ActiveSizeEffect> entry = iterator.next();
                ActiveSizeEffect effect = entry.getValue();

                effect.remainingTicks--;

                if (effect.remainingTicks > 0) {
                    continue;
                }

                if (server.getLevel(effect.dimension) instanceof ServerLevel level) {
                    if (level.getEntity(entry.getKey()) instanceof LivingEntity living) {
                        remove(living);
                    }
                }

                iterator.remove();
            }
        });
    }

    public static void apply(LivingEntity living, double scale, int durationTicks) {
        remove(living);

        addModifier(living.getAttribute(Attributes.SCALE), SCALE_MODIFIER_ID, scale - 1.0D);
        addModifier(living.getAttribute(Attributes.MOVEMENT_SPEED), SPEED_MODIFIER_ID, scale - 1.0D);
        addModifier(living.getAttribute(Attributes.JUMP_STRENGTH), JUMP_MODIFIER_ID, scale - 1.0D);

        if (living.level() instanceof ServerLevel serverLevel) {
            ACTIVE.put(
                    living.getUUID(),
                    new ActiveSizeEffect(serverLevel.dimension(), durationTicks)
            );
        }
    }

    private static void remove(LivingEntity living) {
        removeModifier(living.getAttribute(Attributes.SCALE), SCALE_MODIFIER_ID);
        removeModifier(living.getAttribute(Attributes.MOVEMENT_SPEED), SPEED_MODIFIER_ID);
        removeModifier(living.getAttribute(Attributes.JUMP_STRENGTH), JUMP_MODIFIER_ID);
    }

    private static void addModifier(AttributeInstance attribute, ResourceLocation id, double amount) {
        if (attribute == null) {
            return;
        }

        attribute.removeModifier(id);
        attribute.addTransientModifier(new AttributeModifier(id, amount, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
    }

    private static void removeModifier(AttributeInstance attribute, ResourceLocation id) {
        if (attribute != null) {
            attribute.removeModifier(id);
        }
    }

    private static final class ActiveSizeEffect {
        private final net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension;
        private int remainingTicks;

        private ActiveSizeEffect(
                net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension,
                int remainingTicks
        ) {
            this.dimension = dimension;
            this.remainingTicks = remainingTicks;
        }
    }
}