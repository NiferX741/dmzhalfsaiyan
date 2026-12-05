package com.niferx.dmzhalfsaiyan.mixin;

import com.dragonminez.client.util.TextureCounter;
import com.niferx.dmzhalfsaiyan.DmzHalfSaiyanMod;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Body forms are counted from the race id. Human and Saiyan share the humansaiyan
 * set. Half-saiyan has no textures of its own, so the selector was empty and the
 * Minecraft account body stayed on.
 */
@Mixin(TextureCounter.class)
public abstract class BodyFormsMixin {
    private BodyFormsMixin() {
    }

    @Inject(method = "getMaxBodyTypes", at = @At("HEAD"), cancellable = true)
    private static void halfSaiyanUsesSharedBodyForms(String race, String gender, CallbackInfoReturnable<Integer> cir) {
        if (race != null && DmzHalfSaiyanMod.RACE_ID.equalsIgnoreCase(race)) {
            cir.setReturnValue(TextureCounter.getMaxBodyTypes("saiyan", gender));
        }
    }
}
