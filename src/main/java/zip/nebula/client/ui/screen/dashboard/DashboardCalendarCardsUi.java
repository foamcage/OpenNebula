package zip.nebula.client.ui.screen.dashboard;

import androidx.compose.foundation.ScrollKt;
import androidx.compose.foundation.ScrollState;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.layout.SizeKt;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.foundation.shape.RoundedCornerShapeKt;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.font.FontWeight;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map.Entry;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import zip.nebula.client.network.dto.feature.ProfileChangelog;
import zip.nebula.client.network.dto.telemetry.ProfileLeaderboardSummary;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.CustomScrollbarContainer;
import zip.nebula.client.ui.widget.core.MarkdownRenderer;
import zip.nebula.client.ui.widget.core.ThemedScrollbars;
import zip.nebula.client.ui.widget.input.ChipItem;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

final class DashboardCalendarCardsUi {
    private DashboardCalendarCardsUi() {
    }

    private static int dirtyBit(Composer composer, int idx, int unstableMask, Object value, int trueBit, int falseBit) {
        boolean changed = (idx & unstableMask) == 0 ? composer.changed(value) : composer.changedInstance(value);
        return changed ? trueBit : falseBit;
    }

    static void renderMacroLegendRow(DashboardCalendarPanel.MacroSlice macroSlice, double share, Function1 callback, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(2146332895);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(macroSlice) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(share) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(callback) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            Object cachedSource = composer2.rememberedValue();
            MutableInteractionSource interactionSource;
            if (cachedSource == Composer.Companion.getEmpty()) {
                interactionSource = InteractionSourceKt.MutableInteractionSource();
                composer2.updateRememberedValue(interactionSource);
            } else {
                interactionSource = (MutableInteractionSource) cachedSource;
            }
            State hoveredState = HoverInteractionKt.collectIsHoveredAsState(interactionSource, composer2, 6);
            State callbackState = SnapshotStateKt.rememberUpdatedState(callback, composer2, 14 & (index >> 6));
            Boolean isHoveredBox = Boolean.valueOf(DashboardCalendarPanel.canHandleSnakeMessageSecondary(hoveredState));
            boolean notifyChanged = composer2.changed(callbackState) | composer2.changed(hoveredState);
            Object cachedNotify = composer2.rememberedValue();
            Function2 notifyTask;
            if (!notifyChanged && cachedNotify != Composer.Companion.getEmpty()) {
                notifyTask = (Function2) cachedNotify;
            } else {
                notifyTask = new DashboardCalendarTasks.SliceHoverNotifyTask(callbackState, hoveredState, null);
                composer2.updateRememberedValue(notifyTask);
            }
            EffectsKt.LaunchedEffect(isHoveredBox, notifyTask, composer2, 0);

            long rowBgTarget;
            if (DashboardCalendarPanel.canHandleSnakeMessageSecondary(hoveredState)) {
                composer2.startReplaceGroup(1041624210);
                rowBgTarget = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.05F);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1041625194);
                composer2.endReplaceGroup();
                rowBgTarget = ComposeGraphics.colorTransparent();
            }
            State bgColorState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                rowBgTarget, null, null, null, composer2, 0, 14
            );

            Modifier rowMod = ComposeLayout.paddingHV(
                ComposeInteraction.hoverable(
                    ComposeGraphics.backgroundDefault(
                        ClipKt.clip(
                            ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                            ComposeGraphics.roundedCornerShape(ComposeUnits.dp(6.0F))
                        ),
                        DashboardCalendarPanel.resolveTimestampAlt(bgColorState),
                        null,
                        2
                    ),
                    interactionSource,
                    false,
                    2
                ),
                ComposeUnits.dp(6.0F),
                ComposeUnits.dp(3.0F)
            );
            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                RowKt.rowMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(6.0F)), Alignment.Companion.getCenterVertically(), composer2, 54),
                rowMod
            );
            RowScope rowScope = RowScopeInstance.INSTANCE;

            BoxKt.Box(
                ComposeGraphics.backgroundDefault(
                    ClipKt.clip(ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(9.0F)), RoundedCornerShapeKt.getCircleShape()),
                    macroSlice.getColor(),
                    null,
                    2
                ),
                composer2,
                0
            );

            long nameColor;
            if (DashboardCalendarPanel.canHandleSnakeMessageSecondary(hoveredState)) {
                composer2.startReplaceGroup(499895526);
                nameColor = ThemeColors.INSTANCE.onBackground(composer2, 6);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(499896456);
                nameColor = ThemeColors.INSTANCE.onSurface(composer2, 6);
                composer2.endReplaceGroup();
            }
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                DashboardCalendarPanel.extractText(macroSlice.getText()),
                ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2),
                nameColor,
                null,
                TextUnitKt.getSp(12),
                null, null, null, 0L, null, null,
                TextUnitKt.getSp(15),
                ComposeGraphics.textOverflowEllipsis(),
                false, 1, 0, null,
                NebulaTypography.INSTANCE.getBODY_STYLE(),
                composer2, 24576, 25008, 108520
            );
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                MathKt.roundToInt(share * 100.0) + "%",
                null,
                ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.6F),
                null,
                TextUnitKt.getSp(11),
                null, null, null, 0L, null, null,
                TextUnitKt.getSp(15),
                0, false, 0, 0, null,
                NebulaTypography.INSTANCE.getBODY_STYLE(),
                composer2, 24576, 48, 129002
            );
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                DashboardCalendarPanel.resolveText(macroSlice.getTimestamp()),
                ComposeLayout.widthIn(Modifier.Companion, ComposeUnits.dp(52.0F), 0.0F, 2),
                ThemeColors.INSTANCE.onBackground(composer2, 6),
                null,
                TextUnitKt.getSp(12),
                null, null, null, 0L, null, null,
                TextUnitKt.getSp(15),
                0, false, 0, 0, null,
                NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                composer2, 24624, 48, 129000
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> DashboardCalendarPanel.renderPanelState(
                    macroSlice, share, callback, idx, (Composer) composer, ((Number) number).intValue()
                )
            );
        }
    }

    static Unit renderChangelogsCardBody(ProfileChangelog selectedLog, List list, MutableState selectedIdState, BoxScope boxScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            ComposeLayoutHelpers.beginLayoutNode(
                composer,
                ColumnKt.columnMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(10.0F)), Alignment.Companion.getStart(), composer, 54),
                ComposeLayout.paddingAll(ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(16.0F))
            );
            ColumnScope columnScope = ColumnScopeInstance.INSTANCE;
            composer.startReplaceGroup(-464959346);
            DashboardCalendarPanel.renderPanelItem("Changelogs", "Latest client releases", composer, 54);

            if (selectedLog == null) {
                composer.startReplaceGroup(-464931447);
                DashboardCalendarPanel.renderPanelAltAlt("No published changelogs yet", composer, 6);
                composer.endReplaceGroup();
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-464830542);
                composer.endReplaceGroup();
                List chipItems = new ArrayList(CollectionsKt.collectionSizeOrDefault(list, 10));
                for (Object item : list) {
                    ProfileChangelog log = (ProfileChangelog) item;
                    chipItems.add(new ChipItem(log.getId().toString(), "v" + log.getVersion()));
                }
                String selectedIdStr = selectedLog.getId().toString();
                boolean selectChanged = composer.changed(selectedIdState) | composer.changedInstance(list);
                Object cachedCb = composer.rememberedValue();
                Function1 selectCb;
                if (!selectChanged && cachedCb != Composer.Companion.getEmpty()) {
                    selectCb = (Function1) cachedCb;
                } else {
                    selectCb = str -> DashboardCalendarPanel.findItems(list, selectedIdState, (String) str);
                    composer.updateRememberedValue(selectCb);
                }
                CustomScrollbarContainer.renderSection(
                    chipItems, selectedIdStr, selectCb, ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), composer, 3072, 0
                );

                ComposeLayoutHelpers.beginLayoutNode(
                    composer,
                    ColumnKt.columnMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(2.0F)), Alignment.Companion.getStart(), composer, 6),
                    Modifier.Companion
                );
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    selectedLog.getTitle(),
                    null,
                    ThemeColors.INSTANCE.onBackground(composer, 6),
                    null,
                    TextUnitKt.getSp(16),
                    null, null, null, 0L, null, null,
                    TextUnitKt.getSp(21),
                    ComposeGraphics.textOverflowEllipsis(),
                    false, 1, 0, null,
                    NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                    composer, 24576, 25008, 108522
                );
                String description = selectedLog.getDescription();
                if (description == null) {
                    composer.startReplaceGroup(-2085725605);
                    composer.endReplaceGroup();
                } else {
                    composer.startReplaceGroup(-2085725604);
                    ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                        description,
                        null,
                        ThemeColors.INSTANCE.onSurface(composer, 6),
                        null,
                        TextUnitKt.getSp(11),
                        null, null, null, 0L, null, null,
                        TextUnitKt.getSp(15),
                        ComposeGraphics.textOverflowEllipsis(),
                        false, 2, 0, null,
                        NebulaTypography.INSTANCE.getBODY_STYLE(),
                        composer, 24576, 25008, 108522
                    );
                    composer.endReplaceGroup();
                }
                composer.endNode();

                composer.startMovableGroup(1786160370, selectedLog.getId());
                ScrollState scrollState = ScrollKt.rememberScrollState(0, composer, 0, 1);
                Modifier scrollBoxMod = ComposeLayout.columnWeight(
                    columnScope, ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), 1.0F, false, 2
                );
                ComposeLayoutHelpers.beginLayoutNode(
                    composer,
                    BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false),
                    scrollBoxMod
                );
                BoxScope boxScope2 = BoxScopeInstance.INSTANCE;
                MarkdownRenderer.renderScrollableMarkdown(
                    selectedLog.getContent(),
                    ComposeLayout.paddingLTRB(ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1), 0.0F, 0.0F, ComposeUnits.dp(8.0F), 0.0F, 11),
                    scrollState,
                    composer,
                    48,
                    0
                );
                ThemedScrollbars.renderVerticalScrollStateBar(
                    boxScope2, scrollState, null, null, ComposeUnits.dp(0.0F), ComposeUnits.dp(0.0F), composer, 221190, 6
                );
                composer.endNode();
                composer.endMovableGroup();
                composer.endReplaceGroup();
            }
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static void renderLeaderboardFooterBar(long totalTime, String topMacroLabel, int percentile, Composer composer2, int changed) {
        composer2 = composer2.startRestartGroup(1832501971);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (composer2.changed(totalTime) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= composer2.changed(topMacroLabel) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            index |= composer2.changed(percentile) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            Modifier boxMod = ComposeLayout.paddingHV(
                ComposeGraphics.border(
                    ComposeGraphics.backgroundDefault(
                        ClipKt.clip(
                            ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                            ComposeGraphics.roundedCornerShape(ComposeUnits.dp(8.0F))
                        ),
                        ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.03F),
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
                ColumnKt.columnMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(8.0F)), Alignment.Companion.getStart(), composer2, 6),
                boxMod
            );

            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                RowKt.rowMeasurePolicy(Arrangement.INSTANCE.getSpaceBetween(), Alignment.Companion.getTop(), composer2, 6),
                ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1)
            );
            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                ColumnKt.columnMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(1.0F)), Alignment.Companion.getStart(), composer2, 6),
                Modifier.Companion
            );
            DashboardCalendarPanel.renderPanelSecondaryAlt("Leaderboard time", composer2, 6);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                DashboardCalendarPanel.resolveText(totalTime),
                null,
                ThemeColors.INSTANCE.onBackground(composer2, 6),
                null,
                TextUnitKt.getSp(12),
                null, null, null, 0L, null, null,
                TextUnitKt.getSp(15),
                0, false, 0, 0, null,
                NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                composer2, 24576, 48, 129002
            );
            composer2.endNode();

            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                ColumnKt.columnMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(1.0F)), Alignment.Companion.getEnd(), composer2, 54),
                Modifier.Companion
            );
            DashboardCalendarPanel.renderPanelSecondaryAlt("Leading macro", composer2, 6);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                topMacroLabel,
                ComposeLayout.widthIn(Modifier.Companion, 0.0F, ComposeUnits.dp(165.0F), 1),
                ThemeColors.INSTANCE.onBackground(composer2, 6),
                null,
                TextUnitKt.getSp(12),
                null, null, null, 0L, null, null,
                TextUnitKt.getSp(15),
                ComposeGraphics.textOverflowEllipsis(),
                false, 1, 0, null,
                NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                composer2,
                24624 | (14 & (index >> 3)),
                25008,
                108520
            );
            composer2.endNode();
            composer2.endNode();

            Modifier trackMod = ComposeGraphics.backgroundDefault(
                ClipKt.clip(
                    ComposeLayout.height(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(4.0F)),
                    RoundedCornerShapeKt.getCircleShape()
                ),
                ThemeColors.INSTANCE.progressTrack(composer2, 6),
                null,
                2
            );
            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false),
                trackMod
            );
            BoxKt.Box(
                ComposeGraphics.backgroundDefault(
                    ClipKt.clip(
                        ComposeLayout.fillMaxHeight(
                            SizeKt.fillMaxWidth(Modifier.Companion, RangesKt.coerceIn((float) percentile / 100.0F, 0.0F, 1.0F)),
                            0.0F,
                            1
                        ),
                        RoundedCornerShapeKt.getCircleShape()
                    ),
                    ThemeColors.INSTANCE.primary(composer2, 6),
                    null,
                    2
                ),
                composer2,
                0
            );
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> DashboardCalendarPanel.renderPanelData(
                    totalTime, topMacroLabel, percentile, changed, (Composer) composer, ((Number) number).intValue()
                )
            );
        }
    }

    private static String resolveTopMacroDisplayName(ProfileLeaderboardSummary summary) {
        Iterator it = summary.getTopMacros().entrySet().iterator();
        if (!it.hasNext()) {
            return "\u2014";
        }
        Entry bestEntry = (Entry) it.next();
        long bestTime = KotlinReflectBridge.unboxLong(bestEntry.getValue());
        while (it.hasNext()) {
            Entry candidate = (Entry) it.next();
            long candidateTime = KotlinReflectBridge.unboxLong(candidate.getValue());
            if (bestTime < candidateTime) {
                bestEntry = candidate;
                bestTime = candidateTime;
            }
        }
        String key = (String) bestEntry.getKey();
        if (key == null) {
            return "\u2014";
        }
        String formatted = DashboardCalendarPanel.extractText(key);
        return formatted != null ? formatted : "\u2014";
    }

    static Unit renderLeaderboardCardBody(ProfileLeaderboardSummary summary, BoxScope boxScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            ComposeLayoutHelpers.beginLayoutNode(
                composer,
                ColumnKt.columnMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(12.0F)), Alignment.Companion.getStart(), composer, 54),
                ComposeLayout.paddingAll(ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(16.0F))
            );
            ColumnScope columnScope = ColumnScopeInstance.INSTANCE;
            composer.startReplaceGroup(-2039350967);
            DashboardCalendarPanel.renderPanelItem("Leaderboard", "Your current position", composer, 54);

            if (summary == null) {
                composer.startReplaceGroup(-2039329020);
                DashboardCalendarPanel.renderPanelAltAlt("Leaderboard position unavailable", composer, 6);
                composer.endReplaceGroup();
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-2039223310);
                composer.endReplaceGroup();
                boolean isRanked = summary.getRank() > 0 && summary.getTotalUsers() > 0;
                int percentile = isRanked
                    ? RangesKt.coerceIn(
                        MathKt.roundToInt((double) (summary.getTotalUsers() - summary.getRank()) * 100.0 / (double) summary.getTotalUsers()),
                        0,
                        100
                    )
                    : 0;
                String rankText = isRanked ? "#" + DashboardCalendarPanel.resolveTextEntry(Integer.valueOf(summary.getRank())) : "Unranked";
                TextStyle rankStyle = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(
                    NebulaTypography.INSTANCE.getTITLE_STYLE(),
                    0L,
                    TextUnitKt.getSp(36),
                    null, null, null, null, null, 0L, null, null, null, 0L, null, null, null, 0, 0,
                    TextUnitKt.getSp(42),
                    null, null, null, 0, 0, null, 16646141, null
                );
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    rankText, null, ThemeColors.INSTANCE.primary(composer, 6), null, 0L,
                    null, FontWeight.Companion.getSemiBold(), null, 0L, null, null, 0L, 0, false, 0, 0, null,
                    rankStyle, composer, 1572864, 0, 131002
                );

                TextStyle subStyle = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(
                    NebulaTypography.INSTANCE.getBODY_STYLE(),
                    0L, TextUnitKt.getSp(13), null, null, null, null, null, 0L, null, null, null, 0L,
                    null, null, null, 0, 0, 0L, null, null, null, 0, 0, null, 16777213, null
                );
                if (isRanked) {
                    composer.startReplaceGroup(-2038540814);
                    String aheadText = "Ahead of " + percentile + "% \u00b7 "
                        + DashboardCalendarPanel.resolveTextEntry(Integer.valueOf(summary.getTotalUsers())) + " ranked users";
                    ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                        aheadText, null, ThemeColors.INSTANCE.onSurface(composer, 6), null, 0L,
                        null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, subStyle, composer, 0, 0, 131066
                    );
                    composer.endReplaceGroup();
                } else {
                    composer.startReplaceGroup(-2038250034);
                    ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                        "Build more public macro time to enter the rankings.",
                        null,
                        ThemeColors.INSTANCE.onSurface(composer, 6),
                        null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, subStyle, composer, 6, 0, 131066
                    );
                    composer.endReplaceGroup();
                }

                int outranked = isRanked ? RangesKt.coerceAtLeast(summary.getTotalUsers() - summary.getRank(), 0) : 0;
                DashboardCalendarPanel.renderPanelData(
                    "Users outranked",
                    DashboardCalendarPanel.resolveTextEntry(Integer.valueOf(outranked)),
                    ThemeColors.INSTANCE.primary(composer, 6),
                    composer,
                    6
                );
                String visLabel = summary.isPublic() ? "Public" : "Private \u00b7 visible to you";
                long visColor = summary.isPublic() ? ColorKt.Color(4280468830L) : ColorKt.Color(4294286859L);
                DashboardCalendarPanel.renderPanelData("Visibility", visLabel, visColor, composer, 6);
                SpacerKt.Spacer(ComposeLayout.columnWeight(columnScope, Modifier.Companion, 1.0F, false, 2), composer, 0);

                DashboardCalendarPanel.renderPanelVariant(
                    summary.getTotalTimeMacroed(),
                    resolveTopMacroDisplayName(summary),
                    percentile,
                    composer,
                    0
                );
                composer.endReplaceGroup();
            }
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static void renderLeaderboardCard(ProfileLeaderboardSummary summary, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(991433881);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | dirtyBit(composer2, idx, 8, summary, 4, 2);
        }
        if ((defaultFlags & 2) != 0) {
            index |= 48;
        } else if ((idx & 48) == 0) {
            index |= composer2.changed(modifier) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            if ((defaultFlags & 2) != 0) {
                modifier = Modifier.Companion;
            }
            DashboardCalendarPanel.renderPanelEntry(
                modifier,
                ComposableLambdaKt.rememberComposableLambda(
                    1106675994,
                    true,
                    (Function3) (boxScope, composer, number) -> DashboardCalendarPanel.renderContentExtra(
                        summary, (BoxScope) boxScope, (Composer) composer, ((Number) number).intValue()
                    ),
                    composer2,
                    54
                ),
                composer2,
                48 | (14 & (index >> 3)),
                0
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier capturedMod = modifier;
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> DashboardCalendarPanel.renderPanelItem(
                    summary, capturedMod, idx, defaultFlags, (Composer) composer, ((Number) number).intValue()
                )
            );
        }
    }
}
