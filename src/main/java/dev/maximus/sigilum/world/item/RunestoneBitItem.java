package dev.maximus.sigilum.world.item;

import dev.maximus.sigilum.world.block.entity.RunestonePlateBlockEntity;
import dev.maximus.sigilum.world.circuit.GridHit;
import dev.maximus.sigilum.world.circuit.pick.EtchedPickMode;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;

import java.util.Optional;

public final class RunestoneBitItem extends Item {
    public RunestoneBitItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (!(context.getLevel().getBlockEntity(context.getClickedPos()) instanceof RunestonePlateBlockEntity plate)) {
            return InteractionResult.PASS;
        }

        if (!context.getLevel().isClientSide() && context.getPlayer() != null) {
            Optional<GridHit> hit = plate.pick(context.getPlayer(), EtchedPickMode.CHISEL);

            if (hit.isEmpty()) {
                return InteractionResult.PASS;
            }

            if (plate.replaceVoxel(hit.get())) {
                if (!context.getPlayer().isCreative()) {
                    context.getItemInHand().shrink(1);
                }

                return InteractionResult.SUCCESS;
            }
        }

        return InteractionResult.sidedSuccess(context.getLevel().isClientSide());
    }
}