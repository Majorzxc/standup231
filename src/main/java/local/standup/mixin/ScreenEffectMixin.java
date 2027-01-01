package local.standup.mixin;

import local.standup.StandState;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ScreenEffectRenderer.class)
public class ScreenEffectMixin {
    // Убирает текстуру блока на весь экран; require = 0, чтобы не крашить игру, если метода нет
    @Inject(method = "getViewBlockingState", at = @At("HEAD"), cancellable = true, require = 0)
    private static void standup$noOverlay(Player player, CallbackInfoReturnable<BlockState> cir) {
        if (StandState.isForced(player)) cir.setReturnValue(null);
    }
}
