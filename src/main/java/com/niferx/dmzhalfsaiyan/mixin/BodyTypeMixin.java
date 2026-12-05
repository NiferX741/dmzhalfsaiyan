package com.niferx.dmzhalfsaiyan.mixin;

import com.dragonminez.common.stats.character.Character;
import com.niferx.dmzhalfsaiyan.DmzHalfSaiyanMod;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Body type 0 is the Minecraft account skin. Human and Saiyan cannot stay there.
 * A half-saiyan saved before that rule still has 0, so the getter follows the same floor.
 */
@Mixin(Character.class)
public abstract class BodyTypeMixin {
    private BodyTypeMixin() {
    }

    @Inject(method = "getBodyType", at = @At("RETURN"), cancellable = true)
    private void halfSaiyanFloor(CallbackInfoReturnable<Integer> cir) {
        Character self = (Character) (Object) this;
        String race = self.getRace();
        if (race == null || !DmzHalfSaiyanMod.RACE_ID.equalsIgnoreCase(race)) {
            return;
        }
        int min = self.getMinBodyType();
        Integer current = cir.getReturnValue();
        if (current != null && current < min) {
            cir.setReturnValue(min);
        }
    }
}
