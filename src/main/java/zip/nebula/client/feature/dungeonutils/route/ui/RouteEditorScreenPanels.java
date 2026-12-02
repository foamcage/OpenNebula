package zip.nebula.client.feature.dungeonutils.route.ui;

import androidx.compose.animation.AnimatedContentScope;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.List;
import kotlin.Pair;
import kotlin.Unit;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SettingUiState;
import zip.nebula.client.feature.dungeonutils.route.DungeonNode;
import zip.nebula.client.feature.dungeonutils.route.DungeonNodeDraft;
import zip.nebula.client.feature.dungeonutils.route.DungeonNodeType;
import zip.nebula.client.feature.dungeonutils.route.DungeonRouteEditorScreen;
import zip.nebula.client.feature.dungeonutils.route.RouteEditorFieldWidgets;
import zip.nebula.client.feature.dungeonutils.route.RouteEditorItemPicker;
import zip.nebula.client.feature.dungeonutils.route.RouteEditorNodeRow;
import zip.nebula.client.feature.dungeonutils.route.RouteEditorNodeTypeSelector;
import zip.nebula.client.feature.dungeonutils.route.RouteEditorToggleRow;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.BooleanSettingState;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.runtime.SelectorSettingState;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.DurationSettingDescriptor;
import zip.nebula.client.ui.widget.core.StringListSettingState;
import zip.nebula.client.ui.widget.core.StringSettingState;
import zip.nebula.client.ui.widget.input.NumberInputWidget;
import zip.nebula.client.ui.widget.surface.SettingPanelRenderer;
import zip.nebula.client.ui.widget.surface.SettingSectionModel;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

public final class RouteEditorScreenPanels {
    private RouteEditorScreenPanels() {
    }

    private static int computeObjDirtyBit(Composer composer, Object value, int flags, int unstableMask, int changedBit, int unchangedBit) {
        boolean isChanged = (flags & unstableMask) == 0 ? composer.changed(value) : composer.changedInstance(value);
        return isChanged ? changedBit : unchangedBit;
    }

    public static Unit renderAnimatedPage(
        DungeonRouteEditorScreen screen,
        AnimatedContentScope contentScope,
        Pair<?, ?> pageState,
        Composer composer,
        int changedFlags
    ) {
        int dirty = changedFlags;
        if ((changedFlags & 48) == 0) {
            dirty |= computeObjDirtyBit(composer, pageState, changedFlags, 64, 32, 16);
        }
        if (composer.shouldExecute((dirty & 145) != 144, dirty & 1)) {
            DungeonNodeType nodeType = (DungeonNodeType) pageState.component1();
            DungeonNodeDraft nodeDraft = (DungeonNodeDraft) pageState.component2();
            if (nodeType == null) {
                composer.startReplaceGroup(-1834649481);
                renderNodeListPanel(screen, composer, 0);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-1039538725);
                if (nodeDraft != null) {
                    composer.startReplaceGroup(-1044031338);
                    composer.startMovableGroup(-1834647212, composer.joinKey(nodeDraft, nodeType));
                    renderDraftEditorPanel(screen, nodeDraft, nodeType, composer, DungeonNodeDraft.COMPOSE_STABILITY);
                    composer.endMovableGroup();
                    composer.endReplaceGroup();
                } else {
                    composer.startReplaceGroup(-1039450282);
                    composer.endReplaceGroup();
                }
                composer.endReplaceGroup();
            }
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static void renderNodeListPanel(DungeonRouteEditorScreen screen, Composer composer, int changedFlags) {
        composer = composer.startRestartGroup(5584105);
        int dirty = changedFlags;
        if ((changedFlags & 6) == 0) {
            dirty |= composer.changedInstance(screen) ? 4 : 2;
        }
        if (composer.shouldExecute((dirty & 3) != 2, dirty & 1)) {
            RouteEditorNodeRow.renderPanelSecondary(
                ComposableLambdaKt.rememberComposableLambda(
                    895908242,
                    true,
                    (Function3) (colScope, innerComposer, flags) -> renderNodeListContent(
                        screen, (ColumnScope) colScope, (Composer) innerComposer, ((Number) flags).intValue()
                    ),
                    composer,
                    54
                ),
                composer,
                6
            );
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (recomposeComposer, flags) -> recomposeNodeListPanel(
                    screen, changedFlags, (Composer) recomposeComposer, ((Number) flags).intValue()
                )
            );
        }
    }

    private static Unit recomposeNodeListPanel(DungeonRouteEditorScreen screen, int changedFlags, Composer composer, int flags) {
        renderNodeListPanel(screen, composer, RecomposeScopeImplKt.updateChangedFlags(changedFlags | 1));
        return Unit.INSTANCE;
    }

    public static Unit renderNodeListContent(
        DungeonRouteEditorScreen screen,
        ColumnScope columnScope,
        Composer composer,
        int changedFlags
    ) {
        if (!composer.shouldExecute((changedFlags & 17) != 16, changedFlags & 1)) {
            composer.skipToGroupEnd();
            return Unit.INSTANCE;
        }
        if (screen.getDungeonNodeValidator().isEnabled()) {
            composer.startReplaceGroup(1075703542);
            for (DungeonNodeType nodeType : DungeonNodeType.values()) {
                boolean invalid = composer.changedInstance(screen) | composer.changed(nodeType.ordinal());
                Object rememberedAction = composer.rememberedValue();
                if (invalid || rememberedAction == Composer.Companion.getEmpty()) {
                    Function0 selectType = () -> {
                        screen.getDungeonNodeValidator().setUiState(nodeType);
                        screen.getDungeonNodeValidator().setFallbackUi(null);
                        return Unit.INSTANCE;
                    };
                    composer.updateRememberedValue(selectType);
                    rememberedAction = selectType;
                }
                RouteEditorNodeRow.renderPanelSecondaryAlt(
                    nodeType,
                    nodeType.getLabel(),
                    nodeType.getLabelPrimary(),
                    (Function0) rememberedAction,
                    null,
                    composer,
                    0,
                    16
                );
            }
            composer.endReplaceGroup();
        } else {
            composer.startReplaceGroup(1076004893);
            List<?> blockNodes = screen.getDungeonNodeValidator().getEntryAlt();
            if (blockNodes.isEmpty()) {
                composer.startReplaceGroup(1076067637);
                TextStyle bodyStyle = NebulaTypography.INSTANCE.getBODY_STYLE();
                long color = ThemeColors.INSTANCE.onSurface(composer, 6);
                Modifier padded = ComposeLayout.paddingAll(Modifier.Companion, ComposeUnits.dp(12.0F));
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    "No nodes at this block.", padded, color, null, 0L, null, null, null, 0L,
                    null, null, 0L, 0, false, 0, 0, null, bodyStyle, composer, 54, 0, 131064
                );
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(1076216592);
                composer.endReplaceGroup();
            }
            for (int i = 0; i < blockNodes.size(); i++) {
                DungeonNode node = (DungeonNode) blockNodes.get(i);
                DungeonNodeType nodeType = DungeonNodeType.Companion.resolveVtjsybEnumForContext(node);
                String title = (i + 1) + ". " + nodeType.getLabel();
                String startTag = node.isStart() ? " \u00b7 Start" : "";
                String endTag = node.isEnd() ? " \u00b7 End" : "";
                String subtitle = node.getSecretCounter() + " secrets \u00b7 " + node.getNextDelay() + " ticks" + startTag + endTag;

                boolean invalid = composer.changedInstance(screen) | composer.changedInstance(node);
                Object rememberedClick = composer.rememberedValue();
                if (invalid || rememberedClick == Composer.Companion.getEmpty()) {
                    Function0 editNode = () -> {
                        screen.getDungeonNodeValidator().setEntry(node);
                        return Unit.INSTANCE;
                    };
                    composer.updateRememberedValue(editNode);
                    rememberedClick = editNode;
                }
                RouteEditorNodeRow.renderPanelSecondaryAlt(
                    nodeType,
                    title,
                    subtitle,
                    (Function0) rememberedClick,
                    ComposableLambdaKt.rememberComposableLambda(
                        -1385240734,
                        true,
                        (Function2) (innerComposer, flags) -> renderDeleteNodeButton(
                            screen, node, (Composer) innerComposer, ((Number) flags).intValue()
                        ),
                        composer,
                        54
                    ),
                    composer,
                    24576,
                    0
                );
            }
            composer.endReplaceGroup();
        }
        return Unit.INSTANCE;
    }

    public static Unit renderDeleteNodeButton(
        DungeonRouteEditorScreen screen,
        DungeonNode node,
        Composer composer,
        int changedFlags
    ) {
        if (composer.shouldExecute((changedFlags & 3) != 2, changedFlags & 1)) {
            long errorColor = ThemeColors.INSTANCE.error(composer, 6);
            boolean invalid = composer.changedInstance(screen) | composer.changedInstance(node);
            Object rememberedDelete = composer.rememberedValue();
            if (invalid || rememberedDelete == Composer.Companion.getEmpty()) {
                Function0 deleteAction = () -> {
                    screen.getDungeonNodeValidator().canHandleDungeonNode(node);
                    return Unit.INSTANCE;
                };
                composer.updateRememberedValue(deleteAction);
                rememberedDelete = deleteAction;
            }
            RouteEditorNodeRow.renderPanelSecondary(
                "Delete", "trash-2", errorColor, false, (Function0) rememberedDelete, composer, 54, 8
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static void renderDraftEditorPanel(
        DungeonRouteEditorScreen screen,
        DungeonNodeDraft nodeDraft,
        DungeonNodeType nodeType,
        Composer composer,
        int changedFlags
    ) {
        composer = composer.startRestartGroup(1366270139);
        int dirty = changedFlags;
        if ((changedFlags & 6) == 0) {
            dirty |= computeObjDirtyBit(composer, nodeDraft, changedFlags, 8, 4, 2);
        }
        if ((changedFlags & 48) == 0) {
            dirty |= composer.changed(nodeType.ordinal()) ? 32 : 16;
        }
        if ((changedFlags & 384) == 0) {
            dirty |= composer.changedInstance(screen) ? 256 : 128;
        }
        if (composer.shouldExecute((dirty & 147) != 146, dirty & 1)) {
            RouteEditorNodeRow.renderPanelSecondary(
                ComposableLambdaKt.rememberComposableLambda(
                    -242079566,
                    true,
                    (Function3) (colScope, innerComposer, flags) -> renderDraftEditorContent(
                        nodeType, screen, nodeDraft, (ColumnScope) colScope, (Composer) innerComposer, ((Number) flags).intValue()
                    ),
                    composer,
                    54
                ),
                composer,
                6
            );
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (recomposeComposer, flags) -> recomposeDraftEditorPanel(
                    screen, nodeDraft, nodeType, changedFlags, (Composer) recomposeComposer, ((Number) flags).intValue()
                )
            );
        }
    }

    private static Unit recomposeDraftEditorPanel(
        DungeonRouteEditorScreen screen,
        DungeonNodeDraft nodeDraft,
        DungeonNodeType nodeType,
        int changedFlags,
        Composer composer,
        int flags
    ) {
        renderDraftEditorPanel(screen, nodeDraft, nodeType, composer, RecomposeScopeImplKt.updateChangedFlags(changedFlags | 1));
        return Unit.INSTANCE;
    }

    public static Unit renderDraftEditorContent(
        DungeonNodeType nodeType,
        DungeonRouteEditorScreen screen,
        DungeonNodeDraft nodeDraft,
        ColumnScope columnScope,
        Composer composer,
        int changedFlags
    ) {
        if (!composer.shouldExecute((changedFlags & 17) != 16, changedFlags & 1)) {
            composer.skipToGroupEnd();
            return Unit.INSTANCE;
        }
        if (nodeType != DungeonNodeType.ETHERWARP
            && nodeType != DungeonNodeType.DUNGEON_BREAKER
            && nodeType != DungeonNodeType.MOVEMENT_RECORDER) {
            composer.startReplaceGroup(-540942352);
            composer.endReplaceGroup();
        } else {
            composer.startReplaceGroup(-542084020);
            long accentColor = RouteEditorNodeRow.resolveTimestampSecondaryAlt(nodeType);
            Modifier bannerMod = ComposeLayout.paddingAll(
                ComposeGraphics.background(
                    ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                    ComposeGraphics.colorWithAlpha(accentColor, 0.08F),
                    ComposeGraphics.roundedCornerShape(ComposeUnits.dp(7.0F))
                ),
                ComposeUnits.dp(8.0F)
            );
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(8.0F)),
                Alignment.Companion.getCenterVertically(),
                composer,
                54
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, rowPolicy, bannerMod);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            Modifier colMod = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(2.0F)),
                Alignment.Companion.getStart(),
                composer,
                6
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, colPolicy, colMod);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                "Record from the World",
                null,
                ThemeColors.INSTANCE.onBackground(composer, 6),
                null,
                TextUnitKt.getSp(13),
                null,
                null,
                null,
                0L,
                null,
                null,
                0L,
                0,
                false,
                0,
                0,
                null,
                NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                composer,
                24582,
                0,
                131050
            );
            String hintText = switch (nodeType) {
                case ETHERWARP -> "Sneak and select an etherwarp target";
                case MOVEMENT_RECORDER -> nodeDraft.getCount() + " ticks saved \u00b7 TAB to finish \u00b7 10 seconds maximum";
                default -> "Select blocks, then /ndr db to finish";
            };
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                hintText,
                null,
                ThemeColors.INSTANCE.onSurface(composer, 6),
                null,
                TextUnitKt.getSp(11),
                null,
                null,
                null,
                0L,
                null,
                null,
                0L,
                0,
                false,
                0,
                0,
                null,
                NebulaTypography.INSTANCE.getBODY_STYLE(),
                composer,
                24576,
                0,
                131050
            );
            composer.endNode();

            boolean invalid = composer.changedInstance(screen);
            Object rememberedRecord = composer.rememberedValue();
            if (invalid || rememberedRecord == Composer.Companion.getEmpty()) {
                Function0 onRecord = () -> {
                    DungeonRouteEditorScreen.updateDungeonRoute(screen);
                    return Unit.INSTANCE;
                };
                composer.updateRememberedValue(onRecord);
                rememberedRecord = onRecord;
            }
            RouteEditorNodeRow.renderPanelSecondary(
                "Record", "crosshair", accentColor, false, (Function0) rememberedRecord, composer, 54, 8
            );
            composer.endNode();
            composer.endReplaceGroup();
        }
        int categoryFlags = SettingCategory.STABILITY_FLAGS | (DungeonNodeDraft.COMPOSE_STABILITY << 3);
        renderSettingCategoryCard(
            screen,
            (SettingCategory) MapsKt.getValue(nodeDraft.getEntries(), nodeType),
            nodeDraft,
            RouteEditorNodeRow.resolveTimestampSecondaryAlt(nodeType),
            composer,
            categoryFlags
        );
        renderSettingCategoryCard(
            screen,
            nodeDraft.getSettingGroup(),
            nodeDraft,
            ThemeColors.INSTANCE.secondary(composer, 6),
            composer,
            categoryFlags
        );
        return Unit.INSTANCE;
    }

    public static void renderSettingCategoryCard(
        DungeonRouteEditorScreen screen,
        SettingCategory category,
        DungeonNodeDraft nodeDraft,
        long accentColor,
        Composer composer,
        int changedFlags
    ) {
        composer = composer.startRestartGroup(-1444807694);
        int dirty = changedFlags;
        if ((changedFlags & 6) == 0) {
            dirty |= computeObjDirtyBit(composer, category, changedFlags, 8, 4, 2);
        }
        if ((changedFlags & 48) == 0) {
            dirty |= computeObjDirtyBit(composer, nodeDraft, changedFlags, 64, 32, 16);
        }
        if ((changedFlags & 384) == 0) {
            dirty |= composer.changed(accentColor) ? 256 : 128;
        }
        if ((changedFlags & 3072) == 0) {
            dirty |= composer.changedInstance(screen) ? 2048 : 1024;
        }
        if (composer.shouldExecute((dirty & 1171) != 1170, dirty & 1)) {
            boolean catChanged = (dirty & 14) == 4 || ((dirty & 8) != 0 && composer.changed(category));
            Object rememberedModel = composer.rememberedValue();
            if (catChanged || rememberedModel == Composer.Companion.getEmpty()) {
                rememberedModel = new SettingSectionModel(category);
                composer.updateRememberedValue(rememberedModel);
            }
            SettingSectionModel sectionModel = (SettingSectionModel) rememberedModel;
            sectionModel.rememberUiValue(composer, SettingSectionModel.STABILITY_FLAGS);

            Modifier cardMod = ClipKt.clip(
                ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                ComposeGraphics.roundedCornerShape(ComposeUnits.dp(7.0F))
            );
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(
                Arrangement.INSTANCE.getTop(), Alignment.Companion.getStart(), composer, 0
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, colPolicy, cardMod);

            Modifier headerMod = ComposeLayout.paddingHV(
                ComposeGraphics.backgroundDefault(
                    ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                    ComposeGraphics.colorWithAlpha(accentColor, 0.1F),
                    null,
                    2
                ),
                ComposeUnits.dp(10.0F),
                ComposeUnits.dp(7.0F)
            );
            MeasurePolicy headerPolicy = RowKt.rowMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(7.0F)),
                Alignment.Companion.getCenterVertically(),
                composer,
                54
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, headerPolicy, headerMod);
            BoxKt.Box(
                ComposeGraphics.background(
                    ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(6.0F)),
                    accentColor,
                    ComposeGraphics.roundedCornerShape(ComposeUnits.dp(2.0F))
                ),
                composer,
                0
            );
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                category.getCategoryName(),
                null,
                ThemeColors.INSTANCE.onBackground(composer, 6),
                null,
                TextUnitKt.getSp(12),
                null,
                null,
                null,
                0L,
                null,
                null,
                0L,
                0,
                false,
                0,
                0,
                null,
                NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                composer,
                24576,
                0,
                131050
            );
            composer.endNode();

            composer.startReplaceGroup(1706682367);
            for (Object item : sectionModel.getItems()) {
                SettingUiState settingState = (SettingUiState) item;
                composer.startMovableGroup(-1114564404, settingState);
                boolean isLockedPos = !screen.getDungeonNodeValidator().isEnabled()
                    && settingState.getSetting() == nodeDraft.getText();
                if (!isLockedPos && settingState instanceof StringListSettingState listSettingState) {
                    composer.startReplaceGroup(-191544781);
                    RouteEditorItemPicker.renderPanelAlt(
                        listSettingState,
                        ComposeGraphics.backgroundDefault(
                            Modifier.Companion,
                            ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer, 6), 0.025F),
                            null,
                            2
                        ),
                        composer,
                        StringListSettingState.STABILITY_FLAGS,
                        0
                    );
                    composer.endReplaceGroup();
                } else {
                    composer.startReplaceGroup(-191357975);
                    renderSingleSettingRow(screen, settingState, isLockedPos, composer);
                    composer.endReplaceGroup();
                }
                composer.endMovableGroup();
            }
            composer.endReplaceGroup();
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (recomposeComposer, flags) -> recomposeSettingCategoryCard(
                    screen, category, nodeDraft, accentColor, changedFlags, (Composer) recomposeComposer, ((Number) flags).intValue()
                )
            );
        }
    }

    private static void renderSingleSettingRow(
        DungeonRouteEditorScreen screen,
        SettingUiState settingState,
        boolean isLockedPos,
        Composer composer
    ) {
        Modifier rowMod = ComposeLayout.paddingAll(
            ComposeGraphics.backgroundDefault(
                ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer, 6), 0.025F),
                null,
                2
            ),
            ComposeUnits.dp(10.0F)
        );
        MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
            ComposeLayout.spacedBy(ComposeUnits.dp(10.0F)),
            Alignment.Companion.getCenterVertically(),
            composer,
            54
        );
        ComposeLayoutHelpers.beginLayoutNode(composer, rowPolicy, rowMod);
        RowScope rowScope = RowScopeInstance.INSTANCE;

        Modifier labelColMod = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
        MeasurePolicy labelColPolicy = ColumnKt.columnMeasurePolicy(
            ComposeLayout.spacedBy(ComposeUnits.dp(2.0F)),
            Alignment.Companion.getStart(),
            composer,
            6
        );
        ComposeLayoutHelpers.beginLayoutNode(composer, labelColPolicy, labelColMod);
        ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
            settingState.getSetting().getName(),
            null,
            ThemeColors.INSTANCE.onBackground(composer, 6),
            null,
            TextUnitKt.getSp(13),
            null,
            null,
            null,
            0L,
            null,
            null,
            0L,
            0,
            false,
            0,
            0,
            null,
            NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
            composer,
            24576,
            0,
            131050
        );
        String description = isLockedPos ? "Locked for existing nodes" : settingState.getSetting().getDescription();
        if (description == null) {
            composer.startReplaceGroup(557176840);
            composer.endReplaceGroup();
        } else {
            composer.startReplaceGroup(557176841);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                description,
                null,
                ThemeColors.INSTANCE.onSurface(composer, 6),
                null,
                TextUnitKt.getSp(11),
                null,
                null,
                null,
                0L,
                null,
                null,
                0L,
                0,
                false,
                0,
                0,
                null,
                NebulaTypography.INSTANCE.getBODY_STYLE(),
                composer,
                24576,
                0,
                131050
            );
            composer.endReplaceGroup();
        }
        composer.endNode();

        if (isLockedPos) {
            composer.startReplaceGroup(-1269052964);
            String posText = DungeonNodeDraft.COMPANION.resolveVarGet(screen.getDungeonNodeValidator().getBlockPos());
            Modifier lockedBadgeMod = ComposeLayout.paddingAll(
                ComposeGraphics.background(
                    ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(180.0F)),
                    ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer, 6), 0.03F),
                    ComposeGraphics.roundedCornerShape(ComposeUnits.dp(6.0F))
                ),
                ComposeUnits.dp(8.0F)
            );
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                posText,
                lockedBadgeMod,
                ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer, 6), 0.45F),
                null,
                0L,
                null,
                null,
                null,
                0L,
                null,
                null,
                0L,
                0,
                false,
                0,
                0,
                null,
                NebulaTypography.INSTANCE.getBODY_STYLE(),
                composer,
                0,
                0,
                131064
            );
            composer.endReplaceGroup();
        } else {
            composer.startReplaceGroup(-1268691256);
            switch (settingState) {
                case BooleanSettingState boolState -> {
                    composer.startReplaceGroup(-1703491651);
                    RouteEditorToggleRow.renderPanel(boolState, null, composer, BooleanSettingState.COMPOSE_STABILITY, 2);
                    composer.endReplaceGroup();
                }
                case DurationSettingDescriptor durationState -> {
                    composer.startReplaceGroup(-1703488900);
                    NumberInputWidget.renderSection(durationState, null, composer, DurationSettingDescriptor.STABILITY_FLAGS, 2);
                    composer.endReplaceGroup();
                }
                case StringSettingState stringState -> {
                    composer.startReplaceGroup(-1703486246);
                    RouteEditorFieldWidgets.renderPanel(stringState, null, composer, StringSettingState.COMPOSE_STABILITY, 2);
                    composer.endReplaceGroup();
                }
                case SelectorSettingState selectorState -> {
                    composer.startReplaceGroup(-1703483522);
                    RouteEditorNodeTypeSelector.renderPanel(selectorState, null, composer, SelectorSettingState.COMPOSE_STABILITY, 2);
                    composer.endReplaceGroup();
                }
                case null, default -> {
                    composer.startReplaceGroup(-1703481291);
                    SettingPanelRenderer.renderSettingWidget(settingState, null, composer, 0, 2);
                    composer.endReplaceGroup();
                }
            }
            composer.endReplaceGroup();
        }
        composer.endNode();
    }

    private static Unit recomposeSettingCategoryCard(
        DungeonRouteEditorScreen screen,
        SettingCategory category,
        DungeonNodeDraft nodeDraft,
        long accentColor,
        int changedFlags,
        Composer composer,
        int flags
    ) {
        renderSettingCategoryCard(
            screen, category, nodeDraft, accentColor, composer, RecomposeScopeImplKt.updateChangedFlags(changedFlags | 1)
        );
        return Unit.INSTANCE;
    }
}
