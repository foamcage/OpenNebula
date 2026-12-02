package zip.nebula.client.feature.autonucleus.setup;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import androidx.compose.foundation.ImageKt;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.Horizontal;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Vertical;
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
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.ui.hud.layout.HudLayoutRegistry;
import zip.nebula.client.ui.hud.core.HudStat;
import zip.nebula.client.ui.hud.core.MacroHudComponents;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;

import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.feature.autonucleus.AutoNucleusFeature;
import zip.nebula.client.feature.autonucleus.crystal.CrystalAcquisitionState;
import zip.nebula.client.feature.autonucleus.crystal.CrystalPlacementTracker;
public final class AutoNucleusHudRenderer {

    public static final List items;

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderContent(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1245518249);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            HudLayoutRegistry.INSTANCE.getTimestamp();
            CompositionLocal local_hud_edit_mode = HudComposeLocals.getLOCAL_HUD_EDIT_MODE();
            Object obj = composer2.consume(local_hud_edit_mode);
            boolean flag = (Boolean) obj;
            long distance = (long) AutoNucleusFeature.INSTANCE.getAltEntry().getDistance();
            int index = 0;
            Object cachedValue = composer2.rememberedValue();
            boolean matched = false;
            Object item3;
            if (cachedValue == Composer.Companion.getEmpty()) {
                Function1 callback = number -> AutoNucleusHudRenderer.resolveText(KotlinReflectBridge.unboxLong(number));
                composer2.updateRememberedValue(callback);
                item3 = callback;
            } else {
                item3 = cachedValue;
            }
            Function1 callback2 = (Function1) item3;
            String str = flag ? "2m 10s" : (String) callback2.invoke(AutoNucleusFeature.INSTANCE.getFallbackTimestamp() > 0L ? System.currentTimeMillis() - AutoNucleusFeature.INSTANCE.getFallbackTimestamp() : 0L);
            if (flag) {
                item3 = items;
            } else {
                Iterable items2 = CrystalPlacementTracker.INSTANCE.getItems();
                cachedValue = CrystalPlacementTracker.INSTANCE;
                matched = false;
                Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(items2, 10));
                for (Object item : items2) {
                    String text = (String) item;
                    list.add(((CrystalPlacementTracker) cachedValue).computeSecondaryEntries(text));
                }
                item3 = (List) list;
            }
            obj = item3;
            cachedValue = (Iterable) obj;
            matched = false;
            int index2;
            if (cachedValue instanceof Collection && ((Collection) cachedValue).isEmpty()) {
                index2 = 0;
            } else {
                int index3 = 0;
                for (Object item2 : ((Iterable)(cachedValue))) {
                    CrystalAcquisitionState crystalAcquisitionState = (CrystalAcquisitionState) item2;
                    if (crystalAcquisitionState != CrystalAcquisitionState.NOT_FOUND) {
                        if (++index3 < 0) {
                            CollectionsKt.throwCountOverflow();
                        }
                    }
                }
                index2 = index3;
            }
            index = index2;
            item3 = "Auto Nucleus";
            String text2 = "mining/heads/amethyst.png";
            Object item4 = null;
            String text3 = flag ? "Talking to King Yolkar" : AutoNucleusFeature.INSTANCE.getStarting();
            long val = 0L;
            matched = composer2.changed(index) | composer2.changedInstance(obj);
            Object cachedValue2 = composer2.rememberedValue();
            Object item5;
            if (!matched && cachedValue2 != Composer.Companion.getEmpty()) {
                item5 = cachedValue2;
            } else {
                long val2 = 0L;
                String text4 = text3;
                Object item6 = null;
                String text5 = "mining/heads/amethyst.png";
                String text6 = "Auto Nucleus";
                final int captured1 = index;
                final java.util.List captured2 = (List) obj;
                Function0 action = () -> AutoNucleusHudRenderer.resolveFactor(captured1, captured2);
                item3 = text6;
                text2 = text5;
                item4 = item6;
                text3 = text4;
                val = val2;
                composer2.updateRememberedValue(action);
                item5 = action;
            }
            final int captured3 = index;
            final java.util.List captured4 = (List) obj;
            MacroHudComponents.renderSection((String) item3, text2, (Painter) item4, text3, val, (Function0) item5, null, 0.0F, true, false, ComposableLambdaKt.rememberComposableLambda(2002552648, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> AutoNucleusHudRenderer.renderRun(str, captured3, captured4, flag, callback2, distance, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 100663350, 6, 724);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> AutoNucleusHudRenderer.renderPanelAlt(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static final void renderPanel(List list, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1525568466);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(list) : composer2.changedInstance(list)) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            CompositionLocal composition_local = MacroHudComponents.getCOMPOSITION_LOCAL();
            byte sizeDp = 0;
            Object obj = composer2.consume(composition_local);
            long val = ComposeGraphics.colorUnbox((Color) obj);
            byte sizeDp2 = 6;
            sizeDp = 0;
            RoundedCornerShape roundedCornerShape = ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp2));
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            sizeDp = 6;
            Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            byte sizeDp3 = 54;
            Vertical top = Alignment.Companion.getTop();
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, top, composer2, 14 & sizeDp3 >> 3 | 112 & sizeDp3 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            Composer composer4 = composer2;
            RowScope rowScope = RowScopeInstance.INSTANCE;
            composer2.startReplaceGroup(325616456);
            Iterable items2 = CrystalPlacementTracker.INSTANCE.getItems();
            int index2 = 0;
            for (Object item : items2) {
                int index3 = index2++;
                if (index3 < 0) {
                    CollectionsKt.throwIndexOverflow();
                }
                String str = (String) item;
                CrystalAcquisitionState crystalAcquisitionState = (CrystalAcquisitionState) list.get(index3);
                Alignment center = Alignment.Companion.getCenter();
                Modifier modifier3 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
                byte sizeDp4 = 26;
                modifier3 = ComposeLayout.height(modifier3, ComposeUnits.dp((float) sizeDp4));
                long val2;
                if (crystalAcquisitionState == CrystalAcquisitionState.NOT_FOUND) {
                    composer4.startReplaceGroup(-622088699);
                    long color = ThemeColors.INSTANCE.progressTrack(composer4, 6);
                    composer4.endReplaceGroup();
                    val2 = color;
                } else {
                    composer4.startReplaceGroup(-622087861);
                    composer4.endReplaceGroup();
                    val2 = ComposeGraphics.colorWithAlpha(val, 0.16F);
                }
                modifier3 = ComposeGraphics.background(modifier3, val2, roundedCornerShape);
                sizeDp4 = 1;
                Modifier modifier4 = ComposeGraphics.border(modifier3, ComposeUnits.dp((float) sizeDp4), crystalAcquisitionState == CrystalAcquisitionState.PLACED ? val : ComposeGraphics.colorTransparent(), roundedCornerShape);
                byte sizeDp5 = 48;
                boolean matched = false;
                MeasurePolicy measurePolicy2 = BoxKt.maybeCachedBoxMeasurePolicy(center, matched);
                ComposeLayoutHelpers.beginLayoutNode(composer4, measurePolicy2, modifier4);
                Painter painter = ComposeImageResources.rememberImagePainter("mining/heads/" + str.toLowerCase(Locale.ROOT) + ".png", ComposeGraphicsReflectBridge.FilterQuality$Companion_getMedium_f_v9h1I(FilterQuality.Companion), composer4, 0, 0);
                float amount = crystalAcquisitionState == CrystalAcquisitionState.NOT_FOUND ? 0.3F : 1.0F;
                modifier3 = Modifier.Companion;
                byte sizeDp6 = 18;
                Modifier modifier6 = ComposeLayout.size(modifier3, ComposeUnits.dp((float) sizeDp6));
                ImageKt.Image(painter, null, modifier6, null, null, amount, null, composer4, 432 | Painter.$stable, 88);
                composer4.endNode();
            }
            composer4.endReplaceGroup();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> AutoNucleusHudRenderer.renderPanel(list, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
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
    public static final Unit renderRun(String str, int idx, List list, boolean flag, Function1 callback, long longVal, ColumnScope columnScope2, Composer composer2, int changed) {
        if (composer2.shouldExecute((changed & 17) != 16, changed & 1)) {
            MacroHudComponents.renderSection("This Run", str, 0L, composer2, 6, 4);
            MacroHudComponents.renderSectionSecondary("Crystals " + idx + "/" + list.size(), ComposableLambdaKt.rememberComposableLambda(-2063281974, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> AutoNucleusHudRenderer.renderContent(list, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 48);
            HudStat[] hudStats = new HudStat[] { flag ? new HudStat("Runs", "4 (9/h)") : MacroHudComponents.resolveText("Runs", AutoNucleusFeature.INSTANCE.getAltEntry()), new HudStat("Avg Run", flag ? "6m 40s" : (String) callback.invoke(longVal > 0L ? AutoNucleusFeature.INSTANCE.getTimestamp() / longVal : 0L)), new HudStat("Best Run", flag ? "5m 52s" : (String) callback.invoke(AutoNucleusFeature.INSTANCE.getAltTimestamp())) };
            List list2 = CollectionsKt.listOf(hudStats);
            hudStats = new HudStat[] { MacroHudComponents.createSessionTime(AutoNucleusFeature.INSTANCE.getSessionStats()), new HudStat("Last Run", flag ? "6m 12s" : (String) callback.invoke(AutoNucleusFeature.INSTANCE.getSecondaryTimestamp())), MacroHudComponents.rememberUiValuePrimary(AutoNucleusFeature.INSTANCE.getSessionStats(), composer2, MacroStatsTracker.COUNT) };
            MacroHudComponents.renderSectionExtra(list2, CollectionsKt.listOf(hudStats), composer2, HudStat.COMPOSE_STABILITY | HudStat.COMPOSE_STABILITY << 3);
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

    static {
        CrystalAcquisitionState[] crystalAcquisitionStates = new CrystalAcquisitionState[] { CrystalAcquisitionState.FOUND, CrystalAcquisitionState.FOUND, CrystalAcquisitionState.FOUND, CrystalAcquisitionState.NOT_FOUND, CrystalAcquisitionState.NOT_FOUND };
        items = CollectionsKt.listOf(crystalAcquisitionStates);
    }
}
