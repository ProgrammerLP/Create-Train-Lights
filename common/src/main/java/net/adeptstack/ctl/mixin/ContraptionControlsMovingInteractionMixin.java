package net.adeptstack.ctl.mixin;

import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import com.simibubi.create.content.contraptions.Contraption;
import com.simibubi.create.content.contraptions.actors.contraptionControls.ContraptionControlsMovement;
import com.simibubi.create.content.contraptions.actors.contraptionControls.ContraptionControlsMovingInteraction;
import com.simibubi.create.content.trains.entity.Carriage;
import com.simibubi.create.content.trains.entity.CarriageContraptionEntity;
import net.adeptstack.ctl.registry.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.List;

@Mixin(value = ContraptionControlsMovingInteraction.class, remap = false)
public class ContraptionControlsMovingInteractionMixin {

    @Shadow
    private void send(AbstractContraptionEntity contraptionEntity, ItemStack filter, boolean disable) { throw new AssertionError(); }

    // Create only toggles doors on every carriage of a train, any other filter just affects the
    // carriage it is used on. This does the same for lights, without adding them to the vanilla
    // doors tag (which breaks super glue).
    //
    // Ordinal 0 is the call for the player's own carriage. The target has no descriptor on purpose:
    // the common refmap only contains Forge names, so Minecraft classes in it would fail on Fabric.
    @Redirect(
            method = "handlePlayerInteraction",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/simibubi/create/content/contraptions/Contraption;setActorsActive",
                    ordinal = 0
            )
    )
    private void ctl$toggleLightsOnWholeTrain(Contraption contraption, ItemStack filter, boolean enable,
                                              Player player, InteractionHand activeHand, BlockPos localPos,
                                              AbstractContraptionEntity contraptionEntity) {
        contraption.setActorsActive(filter, enable);

        if (!(contraptionEntity instanceof CarriageContraptionEntity cce) || !filter.is(ModTags.LIGHTBLOCK_ITEMS))
            return;

        for (Carriage carriage : cce.getCarriage().train.carriages) {
            CarriageContraptionEntity other = carriage.anyAvailableEntity();
            // null while the carriage is not loaded
            if (other == null || other.getContraption() == contraption)
                continue;

            // Keep the list in sync as well, so controls on the other carriages know the current
            // state and it survives a reload. Same rules as Create's ContraptionDisableActorPacket.
            List<ItemStack> disabledActors = other.getContraption().getDisabledActors();
            disabledActors.removeIf(stack -> ContraptionControlsMovement.isSameFilter(stack, filter)
                    || enable && stack.isEmpty());
            if (!enable)
                disabledActors.add(filter);

            other.getContraption().setActorsActive(filter, enable);
            send(other, filter, !enable);
        }
    }
}
