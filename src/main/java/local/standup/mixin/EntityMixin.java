package local.standup.mixin;

import local.standup.StandState;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public class EntityMixin {
    // Без урона от удушья
    @Inject(method = "isInWall", at = @At("HEAD"), cancellable = true)
    private void standup$noSuffocation(CallbackInfoReturnable<Boolean> cir) {
        if (StandState.isForced(this)) cir.setReturnValue(false);
    }
}
