package dev.maximus.sigilum.world.circuit.runtime;

import dev.maximus.sigilum.world.circuit.sigil.SigilMatch;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;

import java.util.List;

public final class EntityTargeting {
    private EntityTargeting() {
    }

    public static List<Entity> entitiesAbove(ServerLevel level, SigilMatch sigil) {
        double minX = sigil.originBlock().getX() + sigil.topLeftX() / 16.0D;
        double minZ = sigil.originBlock().getZ() + sigil.topLeftY() / 16.0D;

        double width = sigil.width() / 16.0D;
        double length = sigil.height() / 16.0D;
        double height = Math.max(width, length) + 2.0D;

        AABB box = new AABB(
                minX,
                sigil.originBlock().getY() + 0.01D,
                minZ,
                minX + width,
                sigil.originBlock().getY() + height,
                minZ + length
        );

        return level.getEntities((Entity) null, box, entity -> entity.isAlive() && !entity.isSpectator());
    }
}