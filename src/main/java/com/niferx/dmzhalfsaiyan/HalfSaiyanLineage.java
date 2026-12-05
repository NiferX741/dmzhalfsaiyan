package com.niferx.dmzhalfsaiyan;

import com.dragonminez.common.racial.LethalContext;
import com.dragonminez.common.racial.RacialAbility;
import com.dragonminez.common.racial.RacialContext;
import com.dragonminez.common.racial.impl.HumanAdaptation;
import com.dragonminez.common.racial.impl.SaiyanZenkai;
import com.dragonminez.common.stats.StatsData;
import net.minecraft.world.damagesource.DamageSource;

/**
 * Saiyan Zenkai and Human adaptation on the same body, including each one's costs.
 * Zenkai still knocks the fighter out and is limited. Human ki still spends health,
 * and adrenaline still waits for low health and its cooldown.
 */
public final class HalfSaiyanLineage implements RacialAbility {
    private final RacialAbility saiyan = new SaiyanZenkai();
    private final RacialAbility human = new HumanAdaptation();

    @Override
    public String id() {
        return DmzHalfSaiyanMod.RACE_ID;
    }

    @Override
    public boolean hasActiveAction() {
        return saiyan.hasActiveAction() || human.hasActiveAction();
    }

    @Override
    public boolean hasActiveAction(StatsData data) {
        return saiyan.hasActiveAction(data) || human.hasActiveAction(data);
    }

    @Override
    public boolean isSustainedAction(RacialContext context) {
        return saiyan.isSustainedAction(context) || human.isSustainedAction(context);
    }

    @Override
    public boolean canActivate(RacialContext context) {
        return saiyan.canActivate(context) || human.canActivate(context);
    }

    @Override
    public boolean onActivate(RacialContext context) {
        boolean saiyanUsed = saiyan.onActivate(context);
        boolean humanUsed = human.onActivate(context);
        return saiyanUsed || humanUsed;
    }

    @Override
    public double modifyDamageTaken(RacialContext context, double damage, DamageSource source) {
        return human.modifyDamageTaken(context, saiyan.modifyDamageTaken(context, damage, source), source);
    }

    @Override
    public double modifyDamageTaken(RacialContext context, double damage, double original, DamageSource source) {
        double afterSaiyan = saiyan.modifyDamageTaken(context, damage, original, source);
        return human.modifyDamageTaken(context, afterSaiyan, original, source);
    }

    @Override
    public void onDamageTakenPost(RacialContext context, float amount) {
        saiyan.onDamageTakenPost(context, amount);
        human.onDamageTakenPost(context, amount);
    }

    @Override
    public boolean onLethalDamage(RacialContext context, LethalContext lethal) {
        if (saiyan.onLethalDamage(context, lethal)) {
            return true;
        }
        return human.onLethalDamage(context, lethal);
    }

    @Override
    public double modifyTechniqueXpGain(RacialContext context, double amount) {
        return human.modifyTechniqueXpGain(context, saiyan.modifyTechniqueXpGain(context, amount));
    }

    @Override
    public double maxReleaseMultiplier(StatsData data) {
        return saiyan.maxReleaseMultiplier(data) * human.maxReleaseMultiplier(data);
    }

    @Override
    public void onTick(RacialContext context) {
        saiyan.onTick(context);
        human.onTick(context);
    }

    @Override
    public void onSecond(RacialContext context) {
        saiyan.onSecond(context);
        human.onSecond(context);
    }

    @Override
    public void onDeath(RacialContext context) {
        saiyan.onDeath(context);
        human.onDeath(context);
    }

    @Override
    public void onLogin(RacialContext context) {
        saiyan.onLogin(context);
        human.onLogin(context);
    }

    @Override
    public void onLogout(RacialContext context) {
        saiyan.onLogout(context);
        human.onLogout(context);
    }

    @Override
    public void onRespawn(RacialContext context) {
        saiyan.onRespawn(context);
        human.onRespawn(context);
    }

    @Override
    public void onDimensionChange(RacialContext context) {
        saiyan.onDimensionChange(context);
        human.onDimensionChange(context);
    }
}
