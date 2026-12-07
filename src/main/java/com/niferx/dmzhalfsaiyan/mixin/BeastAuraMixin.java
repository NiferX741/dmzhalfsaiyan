package com.niferx.dmzhalfsaiyan.mixin;

import com.dragonminez.client.render.HelmetFormLook;
import com.dragonminez.common.config.FormConfig;
import com.dragonminez.common.stats.StatsCapability;
import com.dragonminez.common.stats.StatsData;
import com.dragonminez.common.stats.StatsProvider;
import com.dragonminez.common.stats.character.Status;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Super Saiyan Beast keeps a violet aura. While the player is charging ki the
 * same aura is drawn white. Lightning stays on the form color.
 */
@Mixin(HelmetFormLook.class)
public abstract class BeastAuraMixin {
    private static final String BEAST = "supersaiyanbeast";
    private static final String WHITE = "#FFFFFF";

    private BeastAuraMixin() {
    }

    @Inject(method = "auraColor", at = @At("HEAD"), cancellable = true)
    private static void whiteAuraWhileCharging(Player player, FormConfig.FormData form, CallbackInfoReturnable<String> cir) {
        if (isBeastKiCharge(player, form)) {
            cir.setReturnValue(WHITE);
        }
    }

    @Inject(method = "rgbAuraColor", at = @At("HEAD"), cancellable = true)
    private static void whiteAuraRgbWhileCharging(Player player, FormConfig.FormData form, CallbackInfoReturnable<float[]> cir) {
        if (isBeastKiCharge(player, form)) {
            cir.setReturnValue(new float[]{1.0F, 1.0F, 1.0F});
        }
    }

    private static boolean isBeastKiCharge(Player player, FormConfig.FormData form) {
        if (player == null || form == null || form.getName() == null || !BEAST.equalsIgnoreCase(form.getName())) {
            return false;
        }
        StatsData data = StatsProvider.get(StatsCapability.INSTANCE, player).orElse(null);
        if (data == null || data.getStatus() == null) {
            return false;
        }
        Status status = data.getStatus();
        return status.isChargingKi() || status.isKiBurstArmed();
    }
}
