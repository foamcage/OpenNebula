package zip.nebula.client.ui.screen.dashboard;

import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.draw.ShadowKt;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.Shape;
import androidx.compose.ui.graphics.shadow.Shadow;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

final class DashboardCalendarMixUi {
    private DashboardCalendarMixUi() {
    }

    private static long packFloats(float x, float y) {
        long high = (long) Float.floatToRawIntBits(x);
        long low = (long) Float.floatToRawIntBits(y);
        return (high << 32) | (low & 0xFFFFFFFFL);
    }

    @SuppressWarnings("unchecked")
    private static List sortPositiveMacroEntries(Map byMacro) {
        LinkedHashMap filtered = new LinkedHashMap();
        Iterable<Entry> rawEntries = (Iterable<Entry>) byMacro.entrySet();
        for (Entry entry : rawEntries) {
            if (KotlinReflectBridge.unboxLong(entry.getValue()) > 0L) {
                filtered.put(entry.getKey(), entry.getValue());
            }
        }
        Comparator byDescValue = (a, b) -> ComparisonsKt.compareValues((Long) ((Entry) b).getValue(), (Long) ((Entry) a).getValue());
        return CollectionsKt.sortedWith(filtered.entrySet(), byDescValue);
    }

    static void renderDayTooltipCard(DashboardCalendarPanel.DailyActivity dailyActivity, Function1 callback, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1571051097);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changedInstance(dailyActivity) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(callback) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            boolean activityChanged = composer2.changed(dailyActivity);
            Object cachedSorted = composer2.rememberedValue();
            List sortedEntries;
            if (!activityChanged && cachedSorted != Composer.Companion.getEmpty()) {
                sortedEntries = (List) cachedSorted;
            } else {
                sortedEntries = sortPositiveMacroEntries(dailyActivity.getByMacro());
                composer2.updateRememberedValue(sortedEntries);
            }
            List topFour = CollectionsKt.take(sortedEntries, 4);
            List remainder = CollectionsKt.drop(sortedEntries, 4);

            Shape cardShape = ComposeGraphics.roundedCornerShape(ComposeUnits.dp(8.0F));
            long shadowOffset = ComposeTextUnitReflectBridge.DpOffset_constructor_impl(
                packFloats(ComposeUnits.dp(0.0F), ComposeUnits.dp(2.0F))
            );
            Shadow shadow = KotlinReflectBridge.newSynthetic(
                Shadow.class,
                "(FLandroidx/compose/ui/graphics/Brush;FJFIILkotlin/jvm/internal/DefaultConstructorMarker;)V",
                ComposeUnits.dp(12.0F),
                ThemeColors.INSTANCE.scrim(composer2, 6),
                0.0F,
                shadowOffset,
                0.3F, 0, 36, null
            );
            Modifier cardMod = ComposeLayout.paddingHV(
                ComposeGraphics.border(
                    ComposeGraphics.backgroundDefault(
                        ClipKt.clip(
                            ShadowKt.dropShadow(
                                ComposeUiReflectBridge.SizeKt_widthIn_VpY3zN4(Modifier.Companion, ComposeUnits.dp(170.0F), ComposeUnits.dp(250.0F)),
                                cardShape,
                                shadow
                            ),
                            ComposeGraphics.roundedCornerShape(ComposeUnits.dp(8.0F))
                        ),
                        ThemeColors.INSTANCE.background(composer2, 6),
                        null,
                        2
                    ),
                    ComposeUnits.dp(1.0F),
                    ThemeColors.INSTANCE.divider(composer2, 6),
                    ComposeGraphics.roundedCornerShape(ComposeUnits.dp(8.0F))
                ),
                ComposeUnits.dp(12.0F),
                ComposeUnits.dp(10.0F)
            );

            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                ColumnKt.columnMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(6.0F)), Alignment.Companion.getStart(), composer2, 6),
                cardMod
            );
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                dailyActivity.getDate().format(DashboardCalendarPanel.ALT_DATE_FORMATTER),
                null,
                ThemeColors.INSTANCE.onSurface(composer2, 6),
                null,
                TextUnitKt.getSp(11),
                null, null, null, 0L, null, null,
                TextUnitKt.getSp(14),
                0, false, 0, 0, null,
                NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                composer2, 24576, 48, 129002
            );

            String summaryText = dailyActivity.getTime() > 0L
                ? DashboardCalendarPanel.resolveText(dailyActivity.getTime()) + " macroed"
                : "No macro time";
            long summaryColor;
            if (dailyActivity.getTime() > 0L) {
                composer2.startReplaceGroup(771152606);
                summaryColor = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(771153598);
                summaryColor = ThemeColors.INSTANCE.onSurface(composer2, 6);
                composer2.endReplaceGroup();
            }
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                summaryText,
                null,
                summaryColor,
                null,
                TextUnitKt.getSp(14),
                null, null, null, 0L, null, null,
                TextUnitKt.getSp(18),
                0, false, 0, 0, null,
                NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                composer2, 24576, 48, 129002
            );

            if (topFour.isEmpty()) {
                composer2.startReplaceGroup(-1863394863);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1863908037);
                BoxKt.Box(
                    ComposeGraphics.backgroundDefault(
                        ComposeLayout.height(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(1.0F)),
                        ThemeColors.INSTANCE.divider(composer2, 6),
                        null,
                        2
                    ),
                    composer2,
                    0
                );
                composer2.startReplaceGroup(771160937);
                for (Object item : topFour) {
                    Entry entry = (Entry) item;
                    String macroKey = (String) entry.getKey();
                    long macroDuration = KotlinReflectBridge.unboxLong(entry.getValue());
                    DashboardCalendarPanel.renderPanelRef(
                        (Color) callback.invoke(macroKey),
                        DashboardCalendarPanel.extractText(macroKey),
                        DashboardCalendarPanel.resolveText(macroDuration),
                        composer2,
                        0
                    );
                }
                composer2.endReplaceGroup();
                if (!remainder.isEmpty()) {
                    composer2.startReplaceGroup(-1863621008);
                    long restTotal = 0L;
                    for (Object item2 : remainder) {
                        restTotal += KotlinReflectBridge.unboxLong(((Entry) item2).getValue());
                    }
                    DashboardCalendarPanel.renderPanelRef(
                        null,
                        "+" + remainder.size() + " more",
                        DashboardCalendarPanel.resolveText(restTotal),
                        composer2,
                        6
                    );
                    composer2.endReplaceGroup();
                } else {
                    composer2.startReplaceGroup(-1863404783);
                    composer2.endReplaceGroup();
                }
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> DashboardCalendarPanel.renderPanelAlt(
                    dailyActivity, callback, idx, (Composer) composer, ((Number) number).intValue()
                )
            );
        }
    }

    static Unit renderMacroMixCardBody(List list, long totalTime, MutableState hoveredState, BoxScope boxScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            ComposeLayoutHelpers.beginLayoutNode(
                composer,
                ColumnKt.columnMeasurePolicy(Arrangement.INSTANCE.getTop(), Alignment.Companion.getStart(), composer, 0),
                ComposeLayout.paddingAll(ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(16.0F))
            );
            DashboardCalendarPanel.renderPanelItem("Time by Macro", "Your all-time mix", composer, 54);
            SpacerKt.Spacer(ComposeLayout.height(Modifier.Companion, ComposeUnits.dp(10.0F)), composer, 6);

            if (list.isEmpty()) {
                composer.startReplaceGroup(-1263204622);
                DashboardCalendarPanel.renderPanelAltAlt("No macro data available", composer, 6);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-1263075290);
                ComposeLayoutHelpers.beginLayoutNode(
                    composer,
                    RowKt.rowMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(18.0F)), Alignment.Companion.getCenterVertically(), composer, 54),
                    ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1)
                );
                RowScope rowScope = RowScopeInstance.INSTANCE;

                String hoveredName = DashboardCalendarPanel.resolveTextAlt(hoveredState);
                Object cachedHoverCb = composer.rememberedValue();
                Function1 hoverCb;
                if (cachedHoverCb == Composer.Companion.getEmpty()) {
                    hoverCb = str -> DashboardCalendarPanel.resolveUiState(hoveredState, (String) str);
                    composer.updateRememberedValue(hoverCb);
                } else {
                    hoverCb = (Function1) cachedHoverCb;
                }
                DashboardCalendarPanel.renderPanelAlt(
                    list, totalTime, hoveredName, hoverCb, ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(150.0F)), composer, 27648, 0
                );

                ComposeLayoutHelpers.beginLayoutNode(
                    composer,
                    ColumnKt.columnMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(2.0F)), Alignment.Companion.getStart(), composer, 6),
                    ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2)
                );
                composer.startReplaceGroup(-1002200294);
                for (Object item : list) {
                    DashboardCalendarPanel.MacroSlice macroSlice = (DashboardCalendarPanel.MacroSlice) item;
                    double share = (double) macroSlice.getTimestamp() / (double) totalTime;
                    boolean sliceChanged = composer.changed(macroSlice);
                    Object cachedSliceCb = composer.rememberedValue();
                    Function1 sliceHoverCb;
                    if (!sliceChanged && cachedSliceCb != Composer.Companion.getEmpty()) {
                        sliceHoverCb = (Function1) cachedSliceCb;
                    } else {
                        sliceHoverCb = boolVal -> DashboardCalendarPanel.resolveEntry(
                            macroSlice, hoveredState, ((Boolean) boolVal).booleanValue()
                        );
                        composer.updateRememberedValue(sliceHoverCb);
                    }
                    DashboardCalendarPanel.renderPanelExtra(macroSlice, share, sliceHoverCb, composer, 0);
                }
                composer.endReplaceGroup();
                composer.endNode();
                composer.endNode();
                composer.endReplaceGroup();
            }
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }
}
