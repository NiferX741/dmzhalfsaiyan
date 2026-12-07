package com.niferx.dmzhalfsaiyan.mixin;

import com.dragonminez.client.render.shader.TransformationPostShaderManager;
import com.dragonminez.common.stats.StatsCapability;
import com.dragonminez.common.stats.StatsData;
import com.dragonminez.common.stats.StatsProvider;
import com.dragonminez.common.stats.character.Character;
import com.dragonminez.common.stats.character.Status;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.reflect.Constructor;

/**
 * The silhouette glow is the form outline, not the ki aura color. Beast draws it
 * violet, and white while ki is charging.
 */
@Mixin(TransformationPostShaderManager.class)
public abstract class BeastOutlineMixin {
    private static final String BEAST = "supersaiyanbeast";
    private static Constructor<?> stateCtor;
    private static Constructor<?> configCtor;

    private BeastOutlineMixin() {
    }

    @Inject(method = "resolveActiveShaderConfig", at = @At("RETURN"), cancellable = true)
    private static void whiteOutlineWhileCharging(Player player, CallbackInfoReturnable<Object> cir) {
        Object config = cir.getReturnValue();
        if (config == null || !isBeastKiCharge(player) || !constructorsReady()) {
            return;
        }
        try {
            Object state = config.getClass().getMethod("uniformState").invoke(config);
            String signature = (String) config.getClass().getMethod("signature").invoke(config);
            float thickness = (float) state.getClass().getMethod("outlineThickness").invoke(state);
            float fire = (float) state.getClass().getMethod("fireIntensity").invoke(state);
            float mode = (float) state.getClass().getMethod("colorMode").invoke(state);
            float glow = (float) state.getClass().getMethod("bodyGlow").invoke(state);
            Object white = stateCtor.newInstance(1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, thickness, fire, mode, glow);
            cir.setReturnValue(configCtor.newInstance(signature, white));
        } catch (Throwable ignored) {
            // Keep the violet outline if the shader state cannot be rebuilt.
        }
    }

    private static boolean isBeastKiCharge(Player player) {
        if (player == null) {
            return false;
        }
        StatsData data = StatsProvider.get(StatsCapability.INSTANCE, player).orElse(null);
        if (data == null || data.getCharacter() == null || data.getStatus() == null) {
            return false;
        }
        Character character = data.getCharacter();
        boolean beast = BEAST.equalsIgnoreCase(character.getActiveForm())
                || BEAST.equalsIgnoreCase(character.getActiveStackForm());
        if (!beast) {
            return false;
        }
        Status status = data.getStatus();
        return status.isChargingKi() || status.isKiBurstArmed();
    }

    private static boolean constructorsReady() {
        if (stateCtor != null && configCtor != null) {
            return true;
        }
        try {
            Class<?> stateType = Class.forName("com.dragonminez.client.render.shader.TransformationPostShaderManager$ShaderUniformState");
            stateCtor = constructor(
                    "com.dragonminez.client.render.shader.TransformationPostShaderManager$ShaderUniformState",
                    float.class, float.class, float.class, float.class, float.class, float.class,
                    float.class, float.class, float.class, float.class);
            configCtor = constructor(
                    "com.dragonminez.client.render.shader.TransformationPostShaderManager$ResolvedShaderConfig",
                    String.class, stateType);
            return stateCtor != null && configCtor != null;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    private static Constructor<?> constructor(String className, Class<?>... parameters) {
        try {
            Class<?> type = Class.forName(className);
            Constructor<?> constructor = type.getDeclaredConstructor(parameters);
            constructor.setAccessible(true);
            return constructor;
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }
}
