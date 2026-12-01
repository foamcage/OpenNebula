package zip.nebula.client.feature.slayer.hud;

import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.graphics.painter.Painter;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.ranges.RangesKt;
import kotlin.time.Duration;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.scoreboard.SkillXpTracker;
import zip.nebula.client.ui.hud.core.HudStat;
import zip.nebula.client.ui.hud.core.MacroHudComponents;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.slayer.AbstractSlayerMacro;
import zip.nebula.client.feature.slayer.SlayerQuestTracker;
import zip.nebula.client.feature.slayer.core.SlayerBossType;
import zip.nebula.client.feature.slayer.core.SlayerTierFormatter;
public final class SlayerHudRenderer {

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderPanel(Composer composer2, int idx) {
        MacroStatsTracker.NamedEntry namedEntry = null;
        composer2 = composer2.startRestartGroup(-128299711);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            AbstractSlayerMacro abstractSlayerMacro;
            MacroStatsTracker macroStatsTracker;
            String str;
            label183: {
                MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
                abstractSlayerMacro = activeMacro instanceof AbstractSlayerMacro ? (AbstractSlayerMacro) activeMacro : null;
                macroStatsTracker = abstractSlayerMacro != null ? abstractSlayerMacro.getSessionStats() : null;
                if (macroStatsTracker != null) {
                    str = macroStatsTracker.getText();
                    if (str != null) {
                        break label183;
                    }
                }
                str = "N/A";
            }
            String text;
            label178: {
                text = str;
                if (abstractSlayerMacro != null) {
                    Long lastBossKillTime = abstractSlayerMacro.getLastBossKillTime();
                    long val = lastBossKillTime.longValue();
                    Long val2 = val > 0L ? lastBossKillTime : null;
                    if ((val > 0L ? lastBossKillTime : null) != null) {
                        str = NebulaRuntime.resolveTextPrimary(val2);
                        if (str != null) {
                            break label178;
                        }
                    }
                }
                str = "N/A";
            }
            String text2;
            label171: {
                text2 = str;
                if (abstractSlayerMacro != null) {
                    Long lastQuestStartTime = abstractSlayerMacro.getLastQuestStartTime();
                    long val3 = lastQuestStartTime.longValue();
                    Long val4 = val3 > 0L ? lastQuestStartTime : null;
                    if ((val3 > 0L ? lastQuestStartTime : null) != null) {
                        str = NebulaRuntime.resolveTextPrimary(val4);
                        if (str != null) {
                            break label171;
                        }
                    }
                }
                str = "N/A";
            }
            String text3;
            MacroStatsTracker.NamedEntry namedEntry2;
            label163: {
                text3 = str;
                namedEntry2 = macroStatsTracker != null ? macroStatsTracker.getText("Bosses") : null;
                if (macroStatsTracker != null) {
                    Map observableMap = macroStatsTracker.getObservableMap();
                    if (observableMap != null) {
                        namedEntry = (MacroStatsTracker.NamedEntry) observableMap.get("Profit");
                        break label163;
                    }
                }
                namedEntry = null;
            }
            MacroStatsTracker.NamedEntry namedEntry3 = namedEntry;
            MacroStatsTracker.NamedEntry namedEntry4 = macroStatsTracker != null ? macroStatsTracker.getText("Slayer XP") : null;
            MacroStatsTracker.NamedEntry namedEntry5 = macroStatsTracker != null ? macroStatsTracker.getText("XP Left") : null;
            MacroStatsTracker.NamedEntry namedEntry6 = macroStatsTracker != null ? macroStatsTracker.getText("Deaths") : null;
            double value;
            if (namedEntry4 != null) {
                double value2 = namedEntry2 != null ? namedEntry2.getDistance() : 0.0;
                value = value2 > 0.0 ? namedEntry4.getDistance() / value2 : 0.0;
            } else {
                value = 0.0;
            }
            int index;
            label152: {
                double value3 = value;
                double value4 = namedEntry5 != null ? namedEntry5.getDistance() : 0.0;
                index = value3 > 0.0 && value4 > 0.0 ? (int) Math.ceil(value4 / value3) : 0;
                if (namedEntry2 != null) {
                    MacroStatsTracker.NamedEntry namedEntry7 = index > 0 ? namedEntry2 : null;
                    if ((index > 0 ? namedEntry2 : null) != null) {
                        Duration duration = namedEntry7.resolveCooldownDuration((double) index);
                        if (duration != null) {
                            str = NebulaRuntime.resolveTextExtra(KotlinStdlib.durationUnbox(duration));
                            if (str != null) {
                                break label152;
                            }
                        }
                    }
                }
                str = "N/A";
            }
            String text4 = str;
            SlayerBossType revenantHorror = SlayerQuestTracker.INSTANCE.getRevenantHorror();
            int count = SlayerQuestTracker.INSTANCE.getCount();
            long altUi = SlayerQuestTracker.INSTANCE.getAltUi();
            float amount = altUi > 0L ? RangesKt.coerceIn((float) SlayerQuestTracker.INSTANCE.getSecondaryUi() / (float) altUi, 0.0F, 1.0F) : 0.0F;
            String text5 = switch(SlayerQuestTracker.INSTANCE.getUiState()) {
                case None ->
                    "Idle";
                case Started ->
                    "Grinding mobs";
                case BossSpawning ->
                    "Boss spawning";
                case BossSpawned ->
                    "Fighting boss";
                case BossSlain ->
                    "Boss slain";
                default ->
                    throw new NoWhenBranchMatchedException();
            };
            String text6 = revenantHorror != null && count > 0 ? KotlinReflectBridge.StringsKt_substringBefore$default_2(revenantHorror.getLabel(), ' ', null, 2, null) + " " + SlayerTierFormatter.resolveCaseYield(count) + " \u00b7 " + text5 : text5;
            str = "Slayer Macro";
            String text7 = "diamond_sword.png";
            Object obj = null;
            String text8 = text6;
            long val5 = 0L;
            boolean flag = composer2.changed(amount);
            Object cachedValue = composer2.rememberedValue();
            Object item;
            if (!flag && cachedValue != Composer.Companion.getEmpty()) {
                item = cachedValue;
            } else {
                long val6 = 0L;
                Object item2 = null;
                String text9 = "diamond_sword.png";
                String text10 = "Slayer Macro";
                Function0 action = () -> SlayerHudRenderer.resolveFactor(amount);
                str = text10;
                text7 = text9;
                obj = item2;
                text8 = text6;
                val5 = val6;
                composer2.updateRememberedValue(action);
                item = action;
            }
            final MacroStatsTracker.NamedEntry captured1 = namedEntry2;
            final int captured2 = index;
            final java.lang.String captured3 = text2;
            final java.lang.String captured4 = text;
            final java.lang.String captured5 = text3;
            MacroHudComponents.renderSection(str, text7, (Painter) obj, text8, val5, (Function0) item, "BETA", 0.0F, true, false, ComposableLambdaKt.rememberComposableLambda(-1218013536, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> SlayerHudRenderer.renderContent(captured1, captured2, captured3, captured4, namedEntry4, namedEntry3, namedEntry6, text4, captured5, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 102236214, 6, 660);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> SlayerHudRenderer.renderPanel(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final float resolveFactor(float floatVal) {
        return floatVal;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContent(MacroStatsTracker.NamedEntry namedEntry, int idx, String str, String str2, MacroStatsTracker.NamedEntry namedEntry2, MacroStatsTracker.NamedEntry namedEntry3, MacroStatsTracker.NamedEntry namedEntry4, String str3, String str4, ColumnScope columnScope, Composer composer, int changed) {
        if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            String text = "%,.0f";
            Object[] objs = new Object[] { namedEntry != null ? namedEntry.getDistancePrimary() : 0.0 };
            MacroHudComponents.renderSection("Bosses / HR", String.format(text, objs), 0L, composer, 6, 4);
            HudStat[] hudStats = new HudStat[7];
            String text2 = "%,d";
            Object[] objs2 = new Object[] { namedEntry != null ? (int) namedEntry.getDistance() : 0 };
            hudStats[0] = new HudStat("Bosses", String.format(text2, objs2));
            HudStat hudStat = null;
            String text3;
            if (idx > 0) {
                String text4 = "%,d";
                objs2 = new Object[] { idx };
                text3 = String.format(text4, objs2);
            } else {
                text3 = "N/A";
            }
            hudStat = new HudStat("Bosses To Next Lvl", text3);
            hudStats[1] = hudStat;
            hudStats[2] = new HudStat("Avg Spawn Time", str);
            hudStats[3] = new HudStat("Session Time", str2);
            String text5 = "%,.0f";
            objs2 = new Object[] { namedEntry2 != null ? namedEntry2.getDistance() : 0.0 };
            hudStats[4] = new HudStat("Slayer XP", String.format(text5, objs2));
            hudStats[5] = new HudStat("Total Profit", NebulaRuntime.computeText(Math.rint(namedEntry3 != null ? namedEntry3.getDistance() : 0.0)));
            hudStats[6] = MacroHudComponents.resolveLevel(SkillXpTracker.CombatOption.Combat);
            List list = CollectionsKt.listOf(hudStats);
            HudStat[] hudStats2 = new HudStat[7];
            String text6 = "%,d";
            objs2 = new Object[] { namedEntry4 != null ? (int) namedEntry4.getDistance() : 0 };
            hudStats2[0] = new HudStat("Deaths", String.format(text6, objs2));
            hudStats2[1] = new HudStat("Time To Next Lvl", str3);
            hudStats2[2] = new HudStat("Avg Kill Time", str4);
            hudStats2[3] = MacroHudComponents.resolveTarget();
            String text7 = "%,.0f";
            objs2 = new Object[] { namedEntry2 != null ? namedEntry2.getDistancePrimary() : 0.0 };
            hudStats2[4] = new HudStat("XP / HR", String.format(text7, objs2));
            String text8 = "%,.0f";
            objs2 = new Object[] { namedEntry3 != null ? namedEntry3.getDistancePrimary() : 0.0 };
            hudStats2[5] = new HudStat("Profit / HR", String.format(text8, objs2));
            hudStats2[6] = MacroHudComponents.getState(SkillXpTracker.CombatOption.Combat);
            MacroHudComponents.renderSectionExtra(list, CollectionsKt.listOf(hudStats2), composer, HudStat.COMPOSE_STABILITY | HudStat.COMPOSE_STABILITY << 3);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderPanel(int idx, Composer composer, int changed) {
        renderPanel(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    
}
