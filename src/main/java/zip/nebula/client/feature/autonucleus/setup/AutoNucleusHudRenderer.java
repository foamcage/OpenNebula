package zip.nebula.client.feature.autonucleus.setup;

import androidx.compose.foundation.ImageKt;
import androidx.compose.foundation.layout.Arrangement.Horizontal;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment.Vertical;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.FilterQuality;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.layout.MeasurePolicy;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.autonucleus.AutoNucleusFeature;
import zip.nebula.client.feature.autonucleus.crystal.CrystalAcquisitionState;
import zip.nebula.client.feature.autonucleus.crystal.CrystalPlacementTracker;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.ui.hud.core.HudStat;
import zip.nebula.client.ui.hud.core.MacroHudComponents;
import zip.nebula.client.ui.hud.layout.HudLayoutRegistry;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class AutoNucleusHudRenderer {

    public static final List items;

    static {
        CrystalAcquisitionState[] previewStates = new CrystalAcquisitionState[] {
            CrystalAcquisitionState.FOUND,
            CrystalAcquisitionState.FOUND,
            CrystalAcquisitionState.FOUND,
            CrystalAcquisitionState.NOT_FOUND,
            CrystalAcquisitionState.NOT_FOUND
        };
        items = CollectionsKt.listOf(previewStates);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderContent(Composer composer, int idx) {
        composer = composer.startRestartGroup(1245518249);
        if (composer.shouldExecute(idx != 0, idx & 1)) {
            HudLayoutRegistry.INSTANCE.getTimestamp();
            CompositionLocal editModeLocal = HudComposeLocals.getLOCAL_HUD_EDIT_MODE();
            boolean editMode = (Boolean) composer.consume(editModeLocal);
            long completedRuns = (long) AutoNucleusFeature.INSTANCE.getAltEntry().getDistance();

            Object cachedFormatter = composer.rememberedValue();
            if (cachedFormatter == Composer.Companion.getEmpty()) {
                Function1 formatter = number -> AutoNucleusHudRenderer.resolveText(KotlinReflectBridge.unboxLong(number));
                composer.updateRememberedValue(formatter);
                cachedFormatter = formatter;
            }
            Function1 durationFormatter = (Function1) cachedFormatter;

            String currentRunText = formatCurrentRunDuration(editMode, durationFormatter);
            List crystalStates = editMode ? items : loadLiveCrystalStates();
            int foundCount = countFoundCrystals(crystalStates);
            String statusText = editMode ? "Talking to King Yolkar" : AutoNucleusFeature.INSTANCE.getStarting();

            boolean progressChanged = composer.changed(foundCount) | composer.changedInstance(crystalStates);
            Object cachedProgress = composer.rememberedValue();
            if (progressChanged || cachedProgress == Composer.Companion.getEmpty()) {
                Function0 progressAction = () -> AutoNucleusHudRenderer.resolveFactor(foundCount, crystalStates);
                composer.updateRememberedValue(progressAction);
                cachedProgress = progressAction;
            }

            Composer activeComposer = composer;
            Function3 runContent = (columnScope, innerComposer, number) -> AutoNucleusHudRenderer.renderRun(
                currentRunText,
                foundCount,
                crystalStates,
                editMode,
                durationFormatter,
                completedRuns,
                (ColumnScope) columnScope,
                (Composer) innerComposer,
                ((Number) number).intValue()
            );
            MacroHudComponents.renderSection(
                "Auto Nucleus",
                "mining/heads/amethyst.png",
                null,
                statusText,
                0L,
                (Function0) cachedProgress,
                null,
                0.0F,
                true,
                false,
                ComposableLambdaKt.rememberComposableLambda(2002552648, true, runContent, activeComposer, 54),
                activeComposer,
                100663350,
                6,
                724
            );
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (recomposeComposer, number) ->
                AutoNucleusHudRenderer.renderPanelAlt(idx, (Composer) recomposeComposer, ((Number) number).intValue())
            );
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static final void renderPanel(List list, Composer composer, int idx) {
        composer = composer.startRestartGroup(-1525568466);
        int dirty = resolveListDirtyFlags(composer, list, idx);
        if (composer.shouldExecute((dirty & 3) != 2, dirty & 1)) {
            CompositionLocal accentLocal = MacroHudComponents.getCOMPOSITION_LOCAL();
            long accentColor = ComposeGraphics.colorUnbox((Color) composer.consume(accentLocal));
            RoundedCornerShape slotShape = ComposeGraphics.roundedCornerShape(ComposeUnits.dp(6.0F));
            Modifier rowModifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            Horizontal spacing = ComposeLayout.spacedBy(ComposeUnits.dp(6.0F));
            Vertical topAlignment = Alignment.Companion.getTop();
            int rowMeasureFlags = (14 & (54 >> 3)) | (112 & (54 >> 3));
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(spacing, topAlignment, composer, rowMeasureFlags);
            ComposeLayoutHelpers.beginLayoutNode(composer, rowPolicy, rowModifier);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            composer.startReplaceGroup(325616456);
            int crystalIndex = 0;
            for (Object item : CrystalPlacementTracker.INSTANCE.getItems()) {
                int currentIndex = crystalIndex++;
                if (currentIndex < 0) {
                    CollectionsKt.throwIndexOverflow();
                }
                String crystalName = (String) item;
                CrystalAcquisitionState state = (CrystalAcquisitionState) list.get(currentIndex);
                Modifier slotModifier = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
                slotModifier = ComposeLayout.height(slotModifier, ComposeUnits.dp(26.0F));
                long slotBackground;
                if (state == CrystalAcquisitionState.NOT_FOUND) {
                    composer.startReplaceGroup(-622088699);
                    slotBackground = ThemeColors.INSTANCE.progressTrack(composer, 6);
                    composer.endReplaceGroup();
                } else {
                    composer.startReplaceGroup(-622087861);
                    composer.endReplaceGroup();
                    slotBackground = ComposeGraphics.colorWithAlpha(accentColor, 0.16F);
                }
                slotModifier = ComposeGraphics.background(slotModifier, slotBackground, slotShape);
                long borderColor = state == CrystalAcquisitionState.PLACED ? accentColor : ComposeGraphics.colorTransparent();
                Modifier borderedModifier = ComposeGraphics.border(slotModifier, ComposeUnits.dp(1.0F), borderColor, slotShape);
                MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false);
                ComposeLayoutHelpers.beginLayoutNode(composer, boxPolicy, borderedModifier);
                Painter painter = ComposeImageResources.rememberImagePainter(
                    "mining/heads/" + crystalName.toLowerCase(Locale.ROOT) + ".png",
                    ComposeGraphicsReflectBridge.FilterQuality$Companion_getMedium_f_v9h1I(FilterQuality.Companion),
                    composer,
                    0,
                    0
                );
                float iconAlpha = state == CrystalAcquisitionState.NOT_FOUND ? 0.3F : 1.0F;
                Modifier iconModifier = ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(18.0F));
                ImageKt.Image(painter, null, iconModifier, null, null, iconAlpha, null, composer, 432 | Painter.$stable, 88);
                composer.endNode();
            }
            composer.endReplaceGroup();
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (recomposeComposer, number) ->
                AutoNucleusHudRenderer.renderPanel(list, idx, (Composer) recomposeComposer, ((Number) number).intValue())
            );
        }
    }

    public static final String resolveText(long longVal) {
        return longVal > 0L ? NebulaRuntime.resolveTextExtra(DurationKt.toDuration(longVal, DurationUnit.MILLISECONDS)) : "-";
    }

    public static final float resolveFactor(int idx, List list) {
        return (float) idx / (float) list.size();
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContent(List list, ColumnScope columnScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            renderPanel(list, composer, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderRun(
        String str,
        int idx,
        List list,
        boolean flag,
        Function1 callback,
        long longVal,
        ColumnScope columnScope2,
        Composer composer2,
        int changed
    ) {
        if (composer2.shouldExecute((changed & 17) != 16, changed & 1)) {
            MacroHudComponents.renderSection("This Run", str, 0L, composer2, 6, 4);
            Function3 crystalsRow = (columnScope, composer, number) -> AutoNucleusHudRenderer.renderContent(
                list,
                (ColumnScope) columnScope,
                (Composer) composer,
                ((Number) number).intValue()
            );
            MacroHudComponents.renderSectionSecondary(
                "Crystals " + idx + "/" + list.size(),
                ComposableLambdaKt.rememberComposableLambda(-2063281974, true, crystalsRow, composer2, 54),
                composer2,
                48
            );
            long avgRunMillis = longVal > 0L ? AutoNucleusFeature.INSTANCE.getTimestamp() / longVal : 0L;
            HudStat runsStat = flag
                ? new HudStat("Runs", "4 (9/h)")
                : MacroHudComponents.resolveText("Runs", AutoNucleusFeature.INSTANCE.getAltEntry());
            HudStat avgRunStat = new HudStat("Avg Run", flag ? "6m 40s" : (String) callback.invoke(avgRunMillis));
            HudStat bestRunStat = new HudStat(
                "Best Run",
                flag ? "5m 52s" : (String) callback.invoke(AutoNucleusFeature.INSTANCE.getAltTimestamp())
            );
            List primaryStats = CollectionsKt.listOf(new HudStat[] { runsStat, avgRunStat, bestRunStat });

            HudStat sessionTimeStat = MacroHudComponents.createSessionTime(AutoNucleusFeature.INSTANCE.getSessionStats());
            HudStat lastRunStat = new HudStat(
                "Last Run",
                flag ? "6m 12s" : (String) callback.invoke(AutoNucleusFeature.INSTANCE.getSecondaryTimestamp())
            );
            HudStat sessionCountStat = MacroHudComponents.rememberUiValuePrimary(
                AutoNucleusFeature.INSTANCE.getSessionStats(),
                composer2,
                MacroStatsTracker.COUNT
            );
            List secondaryStats = CollectionsKt.listOf(new HudStat[] { sessionTimeStat, lastRunStat, sessionCountStat });
            MacroHudComponents.renderSectionExtra(
                primaryStats,
                secondaryStats,
                composer2,
                HudStat.COMPOSE_STABILITY | (HudStat.COMPOSE_STABILITY << 3)
            );
        } else {
            composer2.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelAlt(int idx, Composer composer, int changed) {
        renderContent(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderPanel(List list, int idx, Composer composer, int changed) {
        renderPanel(list, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    private static String formatCurrentRunDuration(boolean editMode, Function1 durationFormatter) {
        if (editMode) {
            return "2m 10s";
        }
        long startTimestamp = AutoNucleusFeature.INSTANCE.getFallbackTimestamp();
        long elapsedMillis = startTimestamp > 0L ? System.currentTimeMillis() - startTimestamp : 0L;
        return (String) durationFormatter.invoke(elapsedMillis);
    }

    private static List loadLiveCrystalStates() {
        Iterable crystalNames = CrystalPlacementTracker.INSTANCE.getItems();
        List result = new ArrayList(CollectionsKt.collectionSizeOrDefault(crystalNames, 10));
        for (Object item : crystalNames) {
            result.add(CrystalPlacementTracker.INSTANCE.computeSecondaryEntries((String) item));
        }
        return result;
    }

    private static int countFoundCrystals(List states) {
        if (states instanceof Collection && ((Collection) states).isEmpty()) {
            return 0;
        }
        int found = 0;
        for (Object item : states) {
            if ((CrystalAcquisitionState) item != CrystalAcquisitionState.NOT_FOUND && ++found < 0) {
                CollectionsKt.throwCountOverflow();
            }
        }
        return found;
    }

    private static int resolveListDirtyFlags(Composer composer, List list, int changed) {
        if ((changed & 6) != 0) {
            return changed;
        }
        boolean listChanged;
        if ((changed & 8) == 0) {
            listChanged = composer.changed(list);
        } else {
            listChanged = composer.changedInstance(list);
        }
        return changed | (listChanged ? 4 : 2);
    }
}
