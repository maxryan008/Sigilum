package dev.maximus.sigilum.world.item;

import dev.maximus.sigilum.world.block.entity.RunestonePlateBlockEntity;
import dev.maximus.sigilum.world.circuit.GridHit;
import dev.maximus.sigilum.world.circuit.pick.EtchedPickMode;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;

import java.util.Optional;

public final class EtchingChiselItem extends Item {
    private final int maxDepth;

    public EtchingChiselItem(int maxDepth, Properties properties) {
        super(properties);
        this.maxDepth = maxDepth;
    }

    public int maxDepth() {
        return this.maxDepth;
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

            boolean changed;

            if (context.getPlayer().isShiftKeyDown()) {
                changed = plate.shallow(hit.get());
            } else {
                changed = plate.deepen(hit.get(), this.maxDepth);
            }

            return changed ? InteractionResult.SUCCESS : InteractionResult.PASS;
        }

        return InteractionResult.sidedSuccess(context.getLevel().isClientSide());
    }
}