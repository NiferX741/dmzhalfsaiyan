package com.niferx.dmzhalfsaiyan.mixin;

import com.dragonminez.common.util.FusionTraits;
import com.niferx.dmzhalfsaiyan.DmzHalfSaiyanMod;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Human and Saiyan share the humansaiyan body. A race whose model family is
 * "human" cannot stay on body type 0, so the Minecraft account skin is replaced
 * by that base body. "halfsaiyan" would otherwise stay "custom" and keep the account skin.
 */
@Mixin(FusionTraits.class)
public abstract class ModelFamilyMixin {
    private ModelFamilyMixin() {
    }

    @Inject(method = "modelFamily", at = @At("HEAD"), cancellable = true)
    private static void halfSaiyanUsesHumanFamily(String key, CallbackInfoReturnable<String> cir) {
        if (key != null && DmzHalfSaiyanMod.RACE_ID.equalsIgnoreCase(key)) {
            cir.setReturnValue("human");
        }
    }
}
