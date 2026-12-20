package com.tpahere.betterzoom.mixin;

import com.tpahere.betterzoom.ZoomState;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * NIEZWERYFIKOWANE: nazwa metody i jej dokladna sygnatura (typy/kolejnosc
 * parametrow) to miejsce najbardziej wrazliwe na wersje mappingow. Ponizej
 * zakladam typowy ksztalt GameRenderer#getFov(Camera, float, boolean) z Yarn
 * dla linii 1.20-1.21, ale dla 1.21.11 zweryfikuj to w swoim projekcie przez
 * Linkie (https://linkie.cloud/mappings) albo "Find Usages" w IDE na klasie
 * GameRenderer po dekompilacji - to jedyny pewny sposob, nie zgaduj dalej niz ja.
 */
@Mixin(GameRenderer.class)
public abstract class GameRendererZoomMixin {

    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void tpahere$applyZoom(Camera camera, float tickDelta, boolean changingFov,
                                    CallbackInfoReturnable<Double> cir) {
        double divisor = ZoomState.get_fov_divisor();
        if (divisor != 1.0) {
            cir.setReturnValue(cir.getReturnValue() / divisor);
        }
    }
}
