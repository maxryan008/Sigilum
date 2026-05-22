package dev.maximus.sigilum.world.item;

import dev.maximus.sigilum.world.block.entity.RunestonePlateBlockEntity;
import dev.maximus.sigilum.world.circuit.GridHit;
import dev.maximus.sigilum.world.circuit.pick.EtchedPickMode;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;

import java.util.Optional;

public final class WashingBrushItem extends Item {
    public WashingBrushItem(Properties properties) {
        super(properties);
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

            return plate.wash(hit.get()) ? InteractionResult.SUCCESS : InteractionResult.PASS;
        }

        return InteractionResult.sidedSuccess(context.getLevel().isClientSide());
    }
}