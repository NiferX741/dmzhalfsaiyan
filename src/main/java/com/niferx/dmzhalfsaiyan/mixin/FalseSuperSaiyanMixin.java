package com.niferx.dmzhalfsaiyan.mixin;

import com.dragonminez.common.util.FalseSuperSaiyanHelper;
import com.niferx.dmzhalfsaiyan.DmzHalfSaiyanMod;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(FalseSuperSaiyanHelper.class)
public abstract class FalseSuperSaiyanMixin {
    private FalseSuperSaiyanMixin() {
    }

    @Redirect(
            method = "meetsBaseRequirements",
            at = @At(value = "INVOKE", target = "Ljava/lang/String;equalsIgnoreCase(Ljava/lang/String;)Z")
    )
    private static boolean acceptHalfSaiyan(String expectedRace, String playerRace) {
        return expectedRace.equalsIgnoreCase(playerRace)
                || DmzHalfSaiyanMod.RACE_ID.equalsIgnoreCase(playerRace);
    }
}
