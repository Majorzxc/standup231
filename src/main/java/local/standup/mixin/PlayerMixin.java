package local.standup.mixin;

import local.standup.StandState;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public class PlayerMixin {
    @Inject(method = "updatePlayerPose", at = @At("HEAD"), cancellable = true)
    private void standup$keepStanding(CallbackInfo ci) {
        Player self = (Player) (Object) this;
        if (StandState.isForced(self)) {
            self.setPose(Pose.STANDING);
            ci.cancel();
        }
    }
}
