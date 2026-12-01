package zip.nebula.client.feature.rift.snake;

import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.graphics.painter.Painter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.scoreboard.SkillXpTracker;
import zip.nebula.client.ui.hud.core.HudStat;
import zip.nebula.client.ui.hud.core.MacroHudComponents;

import zip.nebula.client.feature.rift.TimiteMacroFeature;
public final class TimiteHudOverlay {

    public static final long LAST_TIMESTAMP = ColorKt.Color(4283811839L);

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderTimite(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1634505665);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            MacroStatsTracker.NamedEntry macroState = TimiteMacroFeature.INSTANCE.getMacroState();
            SkillXpTracker.DataHolder dataHolder = (SkillXpTracker.DataHolder) SkillXpTracker.INSTANCE.getSnapshotStateMap().get(SkillXpTracker.CombatOption.Mining);
            String macroName = TimiteMacroFeature.INSTANCE.getMacroName();
            String str = "diamond_horse_armor.png";
            Object obj = null;
            String text = TimiteMacroFeature.INSTANCE.getText();
            long val = LAST_TIMESTAMP;
            Object cachedValue = composer2.rememberedValue();
            Object item;
            if (cachedValue == Composer.Companion.getEmpty()) {
                long val2 = val;
                String text2 = text;
                Object item2 = null;
                String text3 = "diamond_horse_armor.png";
                String text4 = macroName;
                Function0 action = TimiteHudOverlay::resolveTimiteHud;
                macroName = text4;
                str = text3;
                obj = item2;
                text = text2;
                val = val2;
                composer2.updateRememberedValue(action);
                item = action;
            } else {
                item = cachedValue;
            }
            MacroHudComponents.renderSection(macroName, str, (Painter) obj, text, val, (Function0) item, null, 0.0F, false, false, ComposableLambdaKt.rememberComposableLambda(544791840, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> TimiteHudOverlay.renderTimite(macroState, dataHolder, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 221232, 6, 964);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> TimiteHudOverlay.renderTimite(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final float resolveTimiteHud() {
        return TimiteMacroFeature.INSTANCE.getTimiteMacro();
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderTimite(MacroStatsTracker.NamedEntry namedEntry, SkillXpTracker.DataHolder dataHolder, ColumnScope columnScope, Composer composer, int idx) {
        HudStat[] hudStats = null;
        HudStat[] hudStats2 = null;
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            String str = namedEntry.getText() + " / HR";
            String text3 = "%,.0f";
            Object[] objs = new Object[] { namedEntry.getDistancePrimary() };
            MacroHudComponents.renderSection(str, String.format(text3, objs), 0L, composer, 0, 4);
            if (!TimiteMacroFeature.INSTANCE.shouldTimiteMacroDirect()) {
                composer.startReplaceGroup(-787231966);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-787570238);
                MacroStatsTracker.NamedEntry[] namedEntrys = new MacroStatsTracker.NamedEntry[] { TimiteMacroFeature.INSTANCE.getYoungiteStat(), TimiteMacroFeature.INSTANCE.getTimiteStat(), TimiteMacroFeature.INSTANCE.getObsoliteStat() };
                List list = CollectionsKt.listOf(namedEntrys);
                Iterable iterable = list;
                Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
                for (Object item : iterable) {
                    MacroStatsTracker.NamedEntry namedEntry2 = (MacroStatsTracker.NamedEntry) item;
                    String text4 = namedEntry2.getText() + " / HR";
                    String text5 = "%,.0f";
                    Object[] objs2 = new Object[] { namedEntry2.getDistancePrimary() };
                    list2.add(new HudStat(text4, String.format(text5, objs2)));
                }
                List list3 = (List) list2;
                Iterable iterable2 = list;
                List list4 = list3;
                list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10));
                for (Object item2 : iterable2) {
                    MacroStatsTracker.NamedEntry namedEntry3 = (MacroStatsTracker.NamedEntry) item2;
                    String text = namedEntry3.getText();
                    String text6 = "%,d";
                    Object[] objs3 = new Object[] { (int) namedEntry3.getDistance() };
                    list2.add(new HudStat(text, String.format(text6, objs3)));
                }
                MacroHudComponents.renderSectionExtra(list4, (List) list2, composer, 0);
                composer.endReplaceGroup();
            }
            String text7;
            byte sizeDp;
            String text8;
            label27: {
                hudStats = new HudStat[3];
                String text2 = namedEntry.getText();
                String text9 = "%,d";
                Object[] objs4 = new Object[] { (int) namedEntry.getDistance() };
                hudStats[0] = new HudStat(text2, String.format(text9, objs4));
                hudStats2 = hudStats;
                sizeDp = 1;
                text7 = "XP / HR";
                if (dataHolder != null) {
                    String text10 = "XP / HR";
                    byte sizeDp2 = 1;
                    String text11 = "%,d";
                    Object[] objs5 = new Object[] { dataHolder.getCount() };
                    String formatted = String.format(text11, objs5);
                    hudStats2 = hudStats;
                    sizeDp = sizeDp2;
                    text7 = text10;
                    text8 = formatted;
                    if (formatted != null) {
                        break label27;
                    }
                }
                text8 = "N/A";
            }
            Object obj = null;
            byte sizeDp3 = 28;
            Object item3 = null;
            boolean matched = false;
            Object item4 = null;
            String text12 = text8;
            String text13 = text7;
            hudStats2[sizeDp] = new HudStat(text13, text12, (Color) item4, matched, (String) item3, sizeDp3, (DefaultConstructorMarker) obj);
            hudStats[2] = MacroHudComponents.resolveLevel(SkillXpTracker.CombatOption.Mining);
            List list5 = CollectionsKt.listOf(hudStats);
            HudStat[] hudStats3 = new HudStat[] { MacroHudComponents.createSessionTime(TimiteMacroFeature.INSTANCE.getSessionStats()), MacroHudComponents.resolveTarget(), MacroHudComponents.getState(SkillXpTracker.CombatOption.Mining) };
            MacroHudComponents.renderSectionExtra(list5, CollectionsKt.listOfNotNull(hudStats3), composer, HudStat.COMPOSE_STABILITY | HudStat.COMPOSE_STABILITY << 3);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderTimite(int idx, Composer composer, int changed) {
        renderTimite(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }
}
