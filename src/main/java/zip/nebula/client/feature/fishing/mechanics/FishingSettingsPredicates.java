package zip.nebula.client.feature.fishing.mechanics;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import kotlin.Unit;
import kotlin.jvm.functions.Function2;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.feature.economy.tracker.LootValueTracker;
import zip.nebula.client.feature.fishing.FishingMacroFeature;
import zip.nebula.client.feature.fishing.FishingMacroFeature.FishingMode;
import zip.nebula.client.feature.fishing.FishingTargetScanner;
import zip.nebula.client.feature.fishing.tasks.FishingCatchParser;
import zip.nebula.client.feature.fishing.tasks.FishingMacroHudOverlay;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class FishingSettingsPredicates {

    public static final Function2 HUD_COMPOSABLE_CONTENT = ComposableLambdaKt.composableLambdaInstance(
        -348468390,
        false,
        (Function2) (composer, number) -> renderFishingHud((Composer) composer, ((Number) number).intValue())
    );

    private FishingSettingsPredicates() {}

    public static Unit renderFishingHud(Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            FishingMacroHudOverlay.renderFishingMacro(composer, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static Unit onToggleKeybindPressed(boolean pressed) {
        if (pressed) {
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, FishingMacroFeature.INSTANCE, null, 2, null);
        }
        return Unit.INSTANCE;
    }

    public static Unit recordBarnLandingPosition() {
        FishingTargetScanner.INSTANCE.processTarget();
        return Unit.INSTANCE;
    }

    public static Unit updateProfit() {
        FishingMacroFeature.INSTANCE.getSessionStats().getText("Profit").processTarget();
        LootValueTracker.INSTANCE.resetState();
        FishingCatchParser.INSTANCE.updateCatchParser();
        NebulaChatLogger.processText(FishingMacroFeature.INSTANCE.getMacroName(), "Profit calculator reset!");
        return Unit.INSTANCE;
    }

    public static boolean alwaysTrue() {
        return true;
    }

    public static boolean alwaysFalse() {
        return false;
    }

    public static boolean isShowHudEnabled() {
        return FishingMacroFeature.INSTANCE.getShowHud();
    }

    public static boolean hasRequiredHealingRole() {
        return FishingMacroFeature.INSTANCE.hasRequiredRole();
    }

    public static boolean hideUseBlackHole() {
        return !FishingMacroFeature.INSTANCE.isFishingMode(FishingMode.NORMAL);
    }

    public static boolean hideBlackHoleSubSettings() {
        FishingMacroFeature macro = FishingMacroFeature.INSTANCE;
        return !macro.isFishingMode(FishingMode.NORMAL) || !macro.getUseBlackHole();
    }

    public static boolean hideHotspotChanger() {
        return !FishingMacroFeature.INSTANCE.isFishingMode(FishingMode.HOTSPOT_WORMHOLE);
    }

    public static boolean hideGoldenFish() {
        FishingMacroFeature macro = FishingMacroFeature.INSTANCE;
        int ft = macro.getFishingType();
        boolean validMode = (ft >= 0 && ft < 3) || macro.isFishingMode(FishingMode.HOTSPOT_WORMHOLE);
        return !validMode || SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.CRIMSON_ISLE;
    }

    public static boolean hideGoldenFishDistance() {
        FishingMacroFeature macro = FishingMacroFeature.INSTANCE;
        if (!macro.getCatchGoldenFish()) {
            return true;
        }
        int ft = macro.getFishingType();
        boolean validMode = (ft >= 0 && ft < 3) || macro.isFishingMode(FishingMode.HOTSPOT_WORMHOLE);
        return !validMode || SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.CRIMSON_ISLE;
    }

    public static boolean hideNormalFishingOnly() {
        return FishingMacroFeature.INSTANCE.getFishingType() != 0;
    }

    public static boolean hideTrashSubSettings() {
        FishingMacroFeature macro = FishingMacroFeature.INSTANCE;
        return macro.getFishingType() != 0 || !macro.getTrashRemoval();
    }

    public static boolean hideBarnSubSettings() {
        return FishingMacroFeature.INSTANCE.getFishingType() != 1;
    }

    public static boolean hideTrophySubSettings() {
        return FishingMacroFeature.INSTANCE.getFishingType() != 2;
    }

    public static boolean hideWormSubSettings() {
        return FishingMacroFeature.INSTANCE.getFishingType() != 3;
    }

    public static boolean hideWormAttackConditions() {
        FishingMacroFeature macro = FishingMacroFeature.INSTANCE;
        return macro.getFishingType() != 3 || macro.getLootShareMode() != 0;
    }

    public static boolean hideStridersurferSubSettings() {
        return FishingMacroFeature.INSTANCE.getFishingType() != 4;
    }

    public static boolean hideForceFlay() {
        FishingMacroFeature macro = FishingMacroFeature.INSTANCE;
        return macro.getWeaponType() == 4 || macro.getFishingType() == 4;
    }

    public static boolean hideSwitchFromFlay() {
        FishingMacroFeature macro = FishingMacroFeature.INSTANCE;
        return macro.getWeaponType() == 4
            || macro.getFishingType() == 4
            || macro.getForceFlayOnMobsHPAbove().doubleValue() == 0.0;
    }

    public static boolean hideWeaponSlot() {
        FishingMacroFeature macro = FishingMacroFeature.INSTANCE;
        return macro.getWeaponType() == 1 || macro.isFishingMode(FishingMode.STRIDERSURFER);
    }

    public static boolean hideNormalBarnHotspotCombatSetting() {
        FishingMacroFeature macro = FishingMacroFeature.INSTANCE;
        int ft = macro.getFishingType();
        return (ft < 0 || ft >= 2) && !macro.isFishingMode(FishingMode.HOTSPOT_WORMHOLE);
    }

    public static boolean hidePullBlazes() {
        FishingMacroFeature macro = FishingMacroFeature.INSTANCE;
        int wt = macro.getWeaponType();
        return wt < 0 || wt >= 2 || macro.isFishingMode(FishingMode.STRIDERSURFER);
    }

    public static boolean hideEtherwarpDodge() {
        FishingMacroFeature macro = FishingMacroFeature.INSTANCE;
        int ft = macro.getFishingType();
        return (ft < 0 || ft >= 3) && !macro.isFishingMode(FishingMode.HOTSPOT_WORMHOLE);
    }

    public static boolean hideMovementConditions() {
        FishingMacroFeature macro = FishingMacroFeature.INSTANCE;
        return !macro.isFishingMode(FishingMode.NORMAL) && !macro.isFishingMode(FishingMode.HOTSPOT_WORMHOLE);
    }

    public static boolean hideAvoidMovement() {
        return FishingMacroFeature.INSTANCE.isFishingMode(FishingMode.WORM);
    }

    public static boolean hideWardrobeFishing() {
        FishingMacroFeature macro = FishingMacroFeature.INSTANCE;
        int ft = macro.getFishingType();
        return (ft < 0 || ft >= 4) && !macro.isFishingMode(FishingMode.HOTSPOT_WORMHOLE);
    }

    public static boolean hideWardrobeBossSlot() {
        FishingMacroFeature macro = FishingMacroFeature.INSTANCE;
        if (macro.getWardrobeSlotFishing().intValue() != 0) {
            int ft = macro.getFishingType();
            if ((ft >= 0 && ft < 3) || macro.isFishingMode(FishingMode.HOTSPOT_WORMHOLE)) {
                return false;
            }
        }
        return true;
    }

    public static boolean hideWormAttackSlot() {
        FishingMacroFeature macro = FishingMacroFeature.INSTANCE;
        return macro.getWardrobeSlotFishing().intValue() == 0 || !macro.isFishingMode(FishingMode.WORM);
    }

    public static boolean hideNotifyOnSpawn() {
        int ft = FishingMacroFeature.INSTANCE.getFishingType();
        return ft >= 3 && ft < 5;
    }

    public static boolean hideAutoBaitBanner() {
        return !FishingMacroFeature.INSTANCE.getAutoBait();
    }

    public static boolean hideRainAmount() {
        FishingMacroFeature macro = FishingMacroFeature.INSTANCE;
        return !macro.getAutoRain() || macro.getFishingType() != 0;
    }

    public static boolean hideHeatSubSettings() {
        return !FishingMacroFeature.INSTANCE.getHeatManagement();
    }

    public static boolean hidePondSubSettings() {
        return FishingMacroFeature.INSTANCE.getPondSelection() != 0;
    }

    public static boolean hideRodPredictionColors() {
        return !FishingMacroFeature.INSTANCE.getFishingRodPrediction();
    }

    public static boolean hidePowerOrbHpThreshold() {
        FishingMacroFeature macro = FishingMacroFeature.INSTANCE;
        return macro.getDisablePowerOrbAfterReelingIn() || macro.getFishingType() != 0;
    }
}
