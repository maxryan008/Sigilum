package dev.maximus.sigilum.world.item;

import dev.maximus.sigilum.world.block.entity.RunestonePlateBlockEntity;
import dev.maximus.sigilum.world.circuit.GridHit;
import dev.maximus.sigilum.world.circuit.pick.EtchedPickMode;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;

import java.util.Optional;

public final class RunicBrushItem extends Item {
    private final ResourceLocation compound;
    private final int color;

    public RunicBrushItem(ResourceLocation compound, int color, Properties properties) {
        super(properties);

        this.compound = compound;
        this.color = color;
    }

    public ResourceLocation compound() {
        return this.compound;
    }

    public int color() {
        return this.color;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (!(context.getLevel().getBlockEntity(context.getClickedPos()) instanceof RunestonePlateBlockEntity plate)) {
            return InteractionResult.PASS;
        }

        if (!context.getLevel().isClientSide() && context.getPlayer() != null) {
            Optional<GridHit> hit = plate.pick(context.getPlayer(), EtchedPickMode.BRUSH);

            if (hit.isEmpty()) {
                return InteractionResult.PASS;
            }

            boolean changed;

            changed = plate.paint(hit.get(), this.compound);

            return changed ? InteractionResult.SUCCESS : InteractionResult.PASS;
        }

        return InteractionResult.sidedSuccess(context.getLevel().isClientSide());
    }
}