package dev.maximus.sigilum.content;

import dev.maximus.sigilum.world.item.RunicBrushItem;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

public final class SigilumCompounds {
    private SigilumCompounds() {
    }

    public static int color(ResourceLocation compound) {
        for (RunicBrushItem brush : SigilumItems.BRUSHES) {
            if (brush.compound().equals(compound)) {
                return brush.color();
            }
        }

        return 0xFFFFFFFF;
    }
}