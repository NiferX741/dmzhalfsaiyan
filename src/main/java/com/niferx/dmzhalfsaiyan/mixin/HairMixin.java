package com.niferx.dmzhalfsaiyan.mixin;

import com.dragonminez.common.hair.HairManager;
import com.dragonminez.common.stats.character.Character;
import com.niferx.dmzhalfsaiyan.DmzHalfSaiyanMod;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The hair tab and the hair presets are shown only when {@link HairManager#canUseHair}
 * is true. That list is human, saiyan and majin. Half-saiyan uses the same presets.
 */
@Mixin(HairManager.class)
public abstract class HairMixin {
    private HairMixin() {
    }

    @Inject(method = "canUseHair", at = @At("HEAD"), cancellable = true)
    private static void halfSaiyanCanUseHair(Character character, CallbackInfoReturnable<Boolean> cir) {
        if (character == null) {
            return;
        }
        String race = character.getRace();
        if (race != null && DmzHalfSaiyanMod.RACE_ID.equalsIgnoreCase(race)) {
            cir.setReturnValue(true);
        }
    }
}
