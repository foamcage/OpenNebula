package zip.nebula.client.feature.routes.editor.ui;

import androidx.compose.foundation.layout.Arrangement.HorizontalOrVertical;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.lazy.LazyDslKt;
import androidx.compose.foundation.lazy.LazyItemScope;
import androidx.compose.foundation.lazy.LazyListScope;
import androidx.compose.foundation.lazy.LazyListState;
import androidx.compose.foundation.lazy.LazyListStateKt;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.List;
import java.util.Map;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.functions.Function4;
import kotlin.jvm.functions.Function5;
import net.minecraft.core.BlockPos;
import zip.nebula.client.feature.routes.editor.RouteDraft;
import zip.nebula.client.feature.routes.editor.RouteEditorFeature;
import zip.nebula.client.feature.routes.editor.RouteEditorOverlayUi;
import zip.nebula.client.feature.routes.engine.RouteBuilderCommand;
import zip.nebula.client.feature.routes.engine.RouteRenderingFeature;
import zip.nebula.client.feature.routes.waypoint.RouteWaypoint;
import zip.nebula.client.feature.routes.waypoint.RouteWaypointTemplates;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinStringUtils;

public final class RouteEditorWaypointListUi {

    private RouteEditorWaypointListUi() {
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderWaypointList(
        RouteDraft routeDraft,
        int selectedIdx,
        Map unreachableMap,
        Composer composer,
        int changed
    ) {
        Composer composer2 = composer.startRestartGroup(1791987164);
        int dirty = computeWaypointListDirtyFlags(composer2, routeDraft, selectedIdx, unreachableMap, changed);
        if (composer2.shouldExecute((dirty & 147) != 146, dirty & 1)) {
            LazyListState lazyListState = LazyListStateKt.rememberLazyListState(0, 0, composer2, 0, 3);
            boolean scrollChanged = composer2.changed(lazyListState) | ((dirty & 112) == 32);
            Object rememberedScrollEffect = composer2.rememberedValue();
            if (scrollChanged || rememberedScrollEffect == Composer.Companion.getEmpty()) {
                Function2 scrollEffect = new RouteEditorOverlayUi.AlternateAsyncTask(lazyListState, selectedIdx, null);
                composer2.updateRememberedValue(scrollEffect);
                rememberedScrollEffect = scrollEffect;
            }
            EffectsKt.LaunchedEffect(selectedIdx, (Function2) rememberedScrollEffect, composer2, 14 & (dirty >> 3));

            Modifier listModifier = ComposeLayout.heightIn(
                ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                0.0F,
                ComposeUnits.dp(168.0F),
                1
            );
            boolean contentChanged = ((dirty & 14) == 4 || ((dirty & 8) != 0 && composer2.changedInstance(routeDraft)))
                | ((dirty & 896) == 256 || ((dirty & 512) != 0 && composer2.changedInstance(unreachableMap)))
                | ((dirty & 112) == 32);
            Object rememberedContent = composer2.rememberedValue();
            if (contentChanged || rememberedContent == Composer.Companion.getEmpty()) {
                Function1 content = scope -> populateWaypointLazyList(
                    routeDraft,
                    unreachableMap,
                    selectedIdx,
                    (LazyListScope) scope
                );
                composer2.updateRememberedValue(content);
                rememberedContent = content;
            }
            LazyDslKt.LazyColumn(
                listModifier,
                lazyListState,
                null,
                false,
                null,
                null,
                null,
                false,
                null,
                null,
                (Function1) rememberedContent,
                composer2,
                6,
                0,
                1020
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (recomposer, recomposedChanged) -> {
                    renderWaypointList(
                        routeDraft,
                        selectedIdx,
                        unreachableMap,
                        (Composer) recomposer,
                        RecomposeScopeImplKt.updateChangedFlags(changed | 1)
                    );
                    return Unit.INSTANCE;
                }
            );
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderShortcutsHelpSection(Composer composer, int idx) {
        Composer composer2 = composer.startRestartGroup(-1379670497);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            MeasurePolicy columnPolicy = ColumnKt.columnMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(8.0F)),
                Alignment.Companion.getStart(),
                composer2,
                6
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, columnPolicy, Modifier.Companion);
            renderShortcutCategory("In the world", RouteEditorOverlayUi.items, composer2, 6);
            renderShortcutCategory("Anywhere", RouteEditorOverlayUi.primaryItems, composer2, 6);
            List panelShortcuts = CollectionsKt.plus(
                CollectionsKt.plus(
                    CollectionsKt.listOf(
                        TuplesKt.to(
                            CollectionsKt.listOf("1-" + RouteEditorFeature.INSTANCE.getItems().size()),
                            "Pick a tool"
                        )
                    ),
                    RouteEditorOverlayUi.secondaryItems
                ),
                TuplesKt.to(CollectionsKt.listOf(RouteEditorFeature.INSTANCE.getTextPrimary()), "Tap: keep open")
            );
            renderShortcutCategory("Panel open", panelShortcuts, composer2, 6);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (recomposer, changed) -> {
                    renderShortcutsHelpSection((Composer) recomposer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
                    return Unit.INSTANCE;
                }
            );
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderShortcutCategory(String title, List entries, Composer composer, int idx) {
        Composer composer2 = composer.startRestartGroup(-48732110);
        int dirty = computeShortcutCategoryDirtyFlags(composer2, title, entries, idx);
        if (composer2.shouldExecute((dirty & 19) != 18, dirty & 1)) {
            MeasurePolicy columnPolicy = ColumnKt.columnMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(4.0F)),
                Alignment.Companion.getStart(),
                composer2,
                6
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, columnPolicy, Modifier.Companion);
            RouteEditorOverlayUi.renderSection(
                title,
                TextUnitKt.getSp(10),
                ThemeColors.INSTANCE.hudTextMuted(composer2, 6),
                NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                null,
                composer2,
                48 | (14 & dirty),
                16
            );
            RouteEditorOverlayUi.renderSectionSecondary(
                entries,
                2,
                ShortcutHintRow.INSTANCE.getComposableLambda(),
                composer2,
                432 | (14 & (dirty >> 3))
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (recomposer, changed) -> {
                    renderShortcutCategory(
                        title,
                        entries,
                        (Composer) recomposer,
                        RecomposeScopeImplKt.updateChangedFlags(idx | 1)
                    );
                    return Unit.INSTANCE;
                }
            );
        }
    }

    public static String formatBlockPos(BlockPos pos) {
        return pos.getX() + ", " + pos.getY() + ", " + pos.getZ();
    }

    public static String formatUnreachableWarning(Map unreachableMap) {
        String indices = KotlinStringUtils.joinToString(
            CollectionsKt.sorted(unreachableMap.keySet()),
            ", ",
            (Function1) number -> "#" + (KotlinReflectBridge.unboxInt(number) + 1)
        );
        return "Can't warp to " + indices + " from the waypoint before.";
    }

    private static Unit populateWaypointLazyList(
        RouteDraft routeDraft,
        Map unreachableMap,
        int selectedIdx,
        LazyListScope scope
    ) {
        List waypoints = routeDraft.getWaypoints();
        scope.items(
            waypoints.size(),
            null,
            (Function1) indexObj -> {
                waypoints.get(((Number) indexObj).intValue());
                return null;
            },
            (Function4) ComposableLambdaKt.composableLambdaInstance(
                2039820996,
                true,
                new WaypointLazyItemRenderer(waypoints, unreachableMap, selectedIdx)
            )
        );
        return Unit.INSTANCE;
    }

    private static int computeWaypointListDirtyFlags(
        Composer composer,
        RouteDraft routeDraft,
        int selectedIdx,
        Map unreachableMap,
        int changed
    ) {
        int dirty = changed;
        if ((changed & 6) == 0) {
            boolean draftChanged;
            if ((changed & 8) == 0) {
                draftChanged = composer.changed(routeDraft);
            } else {
                draftChanged = composer.changedInstance(routeDraft);
            }
            dirty |= draftChanged ? 4 : 2;
        }
        if ((changed & 48) == 0) {
            dirty |= composer.changed(selectedIdx) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            boolean mapChanged;
            if ((changed & 512) == 0) {
                mapChanged = composer.changed(unreachableMap);
            } else {
                mapChanged = composer.changedInstance(unreachableMap);
            }
            dirty |= mapChanged ? 256 : 128;
        }
        return dirty;
    }

    private static int computeShortcutCategoryDirtyFlags(Composer composer, String title, List entries, int idx) {
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty |= composer.changed(title) ? 4 : 2;
        }
        if ((idx & 48) == 0) {
            boolean changedEntries;
            if ((idx & 64) == 0) {
                changedEntries = composer.changed(entries);
            } else {
                changedEntries = composer.changedInstance(entries);
            }
            dirty |= changedEntries ? 32 : 16;
        }
        return dirty;
    }

    private static final class WaypointRowRenderer implements Function3 {
        private final int waypointIndex;
        private final boolean hasWarning;
        private final RouteWaypoint waypoint;

        WaypointRowRenderer(int waypointIndex, boolean hasWarning, RouteWaypoint waypoint) {
            this.waypointIndex = waypointIndex;
            this.hasWarning = hasWarning;
            this.waypoint = waypoint;
        }

        @Composable
        @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
        public void renderRow(RowScope rowScope, Composer composer, int idx) {
            int dirty = idx;
            if ((idx & 6) == 0) {
                dirty |= composer.changed(rowScope) ? 4 : 2;
            }
            if (composer.shouldExecute((dirty & 19) != 18, dirty & 1)) {
                String numberText = String.valueOf(this.waypointIndex + 1);
                long numberColor;
                if (this.hasWarning) {
                    composer.startReplaceGroup(-1310336685);
                    composer.endReplaceGroup();
                    numberColor = RouteEditorOverlayUi.PRIMARY_TIMESTAMP;
                } else {
                    composer.startReplaceGroup(-1310335911);
                    numberColor = ThemeColors.INSTANCE.hudTextMuted(composer, 6);
                    composer.endReplaceGroup();
                }
                RouteEditorOverlayUi.renderSection(
                    numberText,
                    TextUnitKt.getSp(11),
                    numberColor,
                    null,
                    ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(22.0F)),
                    composer,
                    24624,
                    8
                );

                RouteBuilderCommand.Mode mode = RouteWaypointTemplates.resolveWaypointNode(this.waypoint);
                long dotColor = ColorKt.Color(RouteRenderingFeature.INSTANCE.resolveAccentColor(mode).getRGB());
                RouteEditorControlsUi.renderColorDot(dotColor, ComposeUnits.dp(7.0F), composer, 48);

                String modeLabel = RouteWaypointTemplates.resolveWalk(mode);
                long labelColor;
                if (this.hasWarning) {
                    composer.startReplaceGroup(-1310330029);
                    composer.endReplaceGroup();
                    labelColor = RouteEditorOverlayUi.PRIMARY_TIMESTAMP;
                } else {
                    composer.startReplaceGroup(-1310329253);
                    labelColor = ThemeColors.INSTANCE.hudTextPrimary(composer, 6);
                    composer.endReplaceGroup();
                }
                RouteEditorOverlayUi.renderSection(
                    modeLabel,
                    TextUnitKt.getSp(12),
                    labelColor,
                    NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                    ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2),
                    composer,
                    48,
                    0
                );
                RouteEditorOverlayUi.renderSection(
                    formatBlockPos(this.waypoint.getPos()),
                    TextUnitKt.getSp(10),
                    ThemeColors.INSTANCE.hudTextMuted(composer, 6),
                    null,
                    null,
                    composer,
                    48,
                    24
                );
            } else {
                composer.skipToGroupEnd();
            }
        }

        @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
        @Override
        public Object invoke(Object scopeObj, Object composerObj, Object changedObj) {
            this.renderRow((RowScope) scopeObj, (Composer) composerObj, ((Number) changedObj).intValue());
            return Unit.INSTANCE;
        }
    }

    private static final class WaypointLazyItemRenderer implements Function4 {
        private final List waypoints;
        private final Map unreachableMap;
        private final int selectedIdx;

        WaypointLazyItemRenderer(List waypoints, Map unreachableMap, int selectedIdx) {
            this.waypoints = waypoints;
            this.unreachableMap = unreachableMap;
            this.selectedIdx = selectedIdx;
        }

        @Composable
        public void renderItem(LazyItemScope itemScope, int idx, Composer composer, int changed) {
            int dirty = changed;
            if ((changed & 6) == 0) {
                dirty |= composer.changed(itemScope) ? 4 : 2;
            }
            if ((changed & 48) == 0) {
                dirty |= composer.changed(idx) ? 32 : 16;
            }
            if (composer.shouldExecute((dirty & 147) != 146, dirty & 1)) {
                if (ComposerKt.isTraceInProgress()) {
                    ComposerKt.traceEventStart(
                        2039820996,
                        dirty,
                        -1,
                        "androidx.compose.foundation.lazy.itemsIndexed.<anonymous> (LazyDsl.kt:215)"
                    );
                }
                RouteWaypoint waypoint = (RouteWaypoint) this.waypoints.get(idx);
                int idxMask = (14 & dirty) | (112 & dirty);
                composer.startReplaceGroup(1177490724);
                boolean hasWarning = this.unreachableMap.containsKey(idx);
                boolean isSelected = this.selectedIdx == idx;
                boolean keyChanged = (((idxMask & 112) ^ 48) > 32 && composer.changed(idx)) || (idxMask & 48) == 32;
                Function0 selectAction = (Function0) ComposeStateUtils.remember(
                    composer,
                    keyChanged,
                    () -> (Function0) () -> {
                        RouteEditorFeature.INSTANCE.applyCountSecondary(idx);
                        return Unit.INSTANCE;
                    }
                );
                RouteEditorOverlayUi.renderSectionPrimaryAlt(
                    isSelected,
                    selectAction,
                    ComposableLambdaKt.rememberComposableLambda(
                        -1789071027,
                        true,
                        new WaypointRowRenderer(idx, hasWarning, waypoint),
                        composer,
                        54
                    ),
                    composer,
                    384
                );
                composer.endReplaceGroup();
                if (ComposerKt.isTraceInProgress()) {
                    ComposerKt.traceEventEnd();
                }
            } else {
                composer.skipToGroupEnd();
            }
        }

        @Override
        public Object invoke(Object scopeObj, Object indexObj, Object composerObj, Object changedObj) {
            this.renderItem(
                (LazyItemScope) scopeObj,
                ((Number) indexObj).intValue(),
                (Composer) composerObj,
                ((Number) changedObj).intValue()
            );
            return Unit.INSTANCE;
        }
    }

    public static final class ShortcutHintRow {
        public static final ShortcutHintRow INSTANCE = new ShortcutHintRow();
        public static Function5 composableLambda = ComposableLambdaKt.composableLambdaInstance(
            543899534,
            false,
            (Function5) (rowScope, pair, modifier, composer, number) -> renderContent(
                (RowScope) rowScope,
                (Pair) pair,
                (Modifier) modifier,
                (Composer) composer,
                ((Number) number).intValue()
            )
        );

        public final Function5 getComposableLambda() {
            return composableLambda;
        }

        @Composable
        @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
        public static Unit renderContent(RowScope rowScope, Pair pair, Modifier modifier, Composer composer, int idx) {
            int dirty = computeShortcutRowDirtyFlags(composer, pair, modifier, idx);
            if (composer.shouldExecute((dirty & 1169) != 1168, dirty & 1)) {
                List keys = (List) pair.component1();
                String description = (String) pair.component2();
                HorizontalOrVertical spacing = ComposeLayout.spacedBy(ComposeUnits.dp(3.0F));
                int policyFlags = 432 | (14 & (dirty >> 6));
                MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                    spacing,
                    Alignment.Companion.getCenterVertically(),
                    composer,
                    (14 & (policyFlags >> 3)) | (112 & (policyFlags >> 3))
                );
                ComposeLayoutHelpers.beginLayoutNode(composer, rowPolicy, modifier);
                composer.startReplaceGroup(-110614424);
                for (Object keyObj : keys) {
                    RouteEditorOverlayUi.renderSectionPrimary((String) keyObj, composer, 0);
                }
                composer.endReplaceGroup();
                RouteEditorOverlayUi.renderSection(
                    description,
                    TextUnitKt.getSp(10),
                    ThemeColors.INSTANCE.hudTextSecondary(composer, 6),
                    null,
                    ComposeLayout.paddingLTRB(Modifier.Companion, ComposeUnits.dp(2.0F), 0.0F, 0.0F, 0.0F, 14),
                    composer,
                    24624,
                    8
                );
                composer.endNode();
            } else {
                composer.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }

        private static int computeShortcutRowDirtyFlags(Composer composer, Pair pair, Modifier modifier, int idx) {
            int dirty = idx;
            if ((idx & 48) == 0) {
                boolean pairChanged;
                if ((idx & 64) == 0) {
                    pairChanged = composer.changed(pair);
                } else {
                    pairChanged = composer.changedInstance(pair);
                }
                dirty |= pairChanged ? 32 : 16;
            }
            if ((idx & 384) == 0) {
                dirty |= composer.changed(modifier) ? 256 : 128;
            }
            return dirty;
        }
    }
}
