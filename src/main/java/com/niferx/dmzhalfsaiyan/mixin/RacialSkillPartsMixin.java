package com.niferx.dmzhalfsaiyan.mixin;

import com.dragonminez.client.gui.character.util.RacialSkillParts;
import com.niferx.dmzhalfsaiyan.DmzHalfSaiyanMod;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

@Mixin(RacialSkillParts.class)
public abstract class RacialSkillPartsMixin {
    private RacialSkillPartsMixin() {
    }

    @Inject(method = "forRace", at = @At("HEAD"), cancellable = true)
    private static void showBothLineages(String skill, CallbackInfoReturnable<List<RacialSkillParts.Part>> callback) {
        if (skill == null || !DmzHalfSaiyanMod.RACE_ID.equalsIgnoreCase(skill)) {
            return;
        }
        List<RacialSkillParts.Part> parts = new ArrayList<>();
        parts.addAll(RacialSkillParts.forRace("saiyan"));
        parts.addAll(RacialSkillParts.forRace("human"));
        callback.setReturnValue(parts);
    }
}
