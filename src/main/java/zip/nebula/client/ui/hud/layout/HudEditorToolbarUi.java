package zip.nebula.client.ui.hud.layout;

import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.Vertical;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.shape.RoundedCornerShapeKt;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Horizontal;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.hud.core.HudPanelEntry;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

final class HudEditorToolbarUi {

    private HudEditorToolbarUi() {
    }

    private static boolean readBool(State state) {
        return (Boolean) state.getValue();
    }

    private static int dirtyFlag(Composer composer, int flags, int stabilityMask, Object value, int trueBit, int falseBit) {
        boolean changed = (flags & stabilityMask) == 0 ? composer.changed(value) : composer.changedInstance(value);
        return changed ? trueBit : falseBit;
    }

    static void renderInspectorFooter(Composer composer, int idx) {
        Composer composer2 = composer.startRestartGroup(1437845100);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            HudPanelEntry selectedElement = HudEditorState.INSTANCE.getSelectedElement();
            Modifier footerMod = ComposeLayout.paddingAll(
                ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(12.0F)
            );
            Vertical spaced = ComposeLayout.spacedBy(ComposeUnits.dp(8.0F));
            byte mask = 54;
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(
                spaced, Alignment.Companion.getStart(), composer2, 14 & mask >> 3 | 112 & mask >> 3
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, colPolicy, footerMod);
            if (selectedElement != null) {
                composer2.startReplaceGroup(-585077218);
                short titleMask = 432;
                MeasurePolicy titleRowPolicy = RowKt.rowMeasurePolicy(
                    ComposeLayout.spacedBy(ComposeUnits.dp(6.0F)),
                    Alignment.Companion.getCenterVertically(),
                    composer2,
                    14 & titleMask >> 3 | 112 & titleMask >> 3
                );
                ComposeLayoutHelpers.beginLayoutNode(composer2, titleRowPolicy, Modifier.Companion);
                RowScope rowScope = RowScopeInstance.INSTANCE;
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    selectedElement.getPrimaryText(),
                    ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2),
                    ThemeColors.INSTANCE.onBackground(composer2, 6), null, TextUnitKt.getSp(12),
                    null, null, null, 0L, null, null, 0L, ComposeGraphics.textOverflowEllipsis(),
                    false, 1, 0, null, NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                    composer2, 24576, 24960, 110568
                );
                HudLayout layoutState = selectedElement.getState();
                float scaleVal = layoutState != null ? layoutState.getScale() : 1.0F;
                String scaleLabel = String.format("%.2f", scaleVal) + "\u00d7";
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    scaleLabel, null, ThemeColors.INSTANCE.onSurface(composer2, 6), null,
                    TextUnitKt.getSp(12), null, null, null, 0L, null, null, 0L,
                    0, false, 0, 0, null, NebulaTypography.INSTANCE.getBODY_STYLE(),
                    composer2, 24576, 0, 131050
                );
                composer2.endNode();
                byte btnMask = 48;
                MeasurePolicy btnRowPolicy = RowKt.rowMeasurePolicy(
                    ComposeLayout.spacedBy(ComposeUnits.dp(6.0F)),
                    Alignment.Companion.getTop(),
                    composer2,
                    14 & btnMask >> 3 | 112 & btnMask >> 3
                );
                ComposeLayoutHelpers.beginLayoutNode(composer2, btnRowPolicy, Modifier.Companion);
                RowScope btnRowScope = RowScopeInstance.INSTANCE;
                Object cachedReset = composer2.rememberedValue();
                if (cachedReset == Composer.Companion.getEmpty()) {
                    cachedReset = (Function0) () -> {
                        HudEditorState.INSTANCE.resetSelectedPosition();
                        return Unit.INSTANCE;
                    };
                    composer2.updateRememberedValue(cachedReset);
                }
                NebulaUiPrimitives.renderSection(
                    "Reset", (Function0) cachedReset,
                    ComposeLayout.rowWeight(btnRowScope, Modifier.Companion, 1.0F, false, 2),
                    "refresh-cw", null, false, composer2, 3078, 48
                );
                Object cachedHide = composer2.rememberedValue();
                if (cachedHide == Composer.Companion.getEmpty()) {
                    cachedHide = (Function0) () -> {
                        HudEditorState.INSTANCE.hideSelectedElement();
                        return Unit.INSTANCE;
                    };
                    composer2.updateRememberedValue(cachedHide);
                }
                NebulaUiPrimitives.renderSection(
                    "Hide", (Function0) cachedHide,
                    ComposeLayout.rowWeight(btnRowScope, Modifier.Companion, 1.0F, false, 2),
                    "eye-off", null, false, composer2, 3078, 48
                );
                composer2.endNode();
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-584018196);
                composer2.endReplaceGroup();
            }
            TextStyle hintStyle = NebulaTypography.INSTANCE.getBODY_STYLE();
            long hintColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.7F);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                "Drag to move \u00b7 Corner or scroll to scale \u00b7 Alt: no snapping \u00b7 Alt+Click: pick HUD below \u00b7 Tab: next \u00b7 Arrows: nudge (Shift \u00d710) \u00b7 R: reset \u00b7 H: hide \u00b7 Ctrl+Z: undo",
                null, hintColor, null, TextUnitKt.getSp(10), null, null, null, 0L, null, null,
                TextUnitKt.getSp(13), 0, false, 0, 0, null, hintStyle, composer2, 24576, 48, 129002
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (recomposer, rechanged) -> HudEditorOverlayUi.renderContentPrimary(
                idx, (Composer) recomposer, ((Number) rechanged).intValue()
            ));
        }
    }

    static void renderVisibilityButton(
        HudEditorOverlayUi.VisibilityState visibilityState,
        String contentDesc,
        Function0 action,
        Composer composer,
        int idx
    ) {
        Composer composer2 = composer.startRestartGroup(-1088232365);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(visibilityState.ordinal()) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(contentDesc) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(action) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            Object remembered = composer2.rememberedValue();
            if (remembered == Composer.Companion.getEmpty()) {
                remembered = InteractionSourceKt.MutableInteractionSource();
                composer2.updateRememberedValue(remembered);
            }
            MutableInteractionSource interactionSource = (MutableInteractionSource) remembered;
            State hoveredState = HoverInteractionKt.collectIsHoveredAsState(interactionSource, composer2, 6);
            long iconTint;
            if (readBool(hoveredState)) {
                composer2.startReplaceGroup(-2114240896);
                iconTint = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
            } else if (visibilityState == HudEditorOverlayUi.VisibilityState.Shown) {
                composer2.startReplaceGroup(-2114238139);
                iconTint = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onBackground(composer2, 6), 0.8F);
                composer2.endReplaceGroup();
            } else if (visibilityState == HudEditorOverlayUi.VisibilityState.Mixed) {
                composer2.startReplaceGroup(-2114235163);
                iconTint = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.7F);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-2114233211);
                iconTint = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.4F);
                composer2.endReplaceGroup();
            }
            Modifier sizedMod = ClipKt.clip(
                ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(22.0F)),
                ComposeGraphics.roundedCornerShape(ComposeUnits.dp(5.0F))
            );
            long hoverBg;
            if (readBool(hoveredState)) {
                composer2.startReplaceGroup(-2114227194);
                hoverBg = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.08F);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-2114226210);
                composer2.endReplaceGroup();
                hoverBg = ComposeGraphics.colorTransparent();
            }
            Modifier btnMod = ComposeInteraction.clickable(
                ComposeInteraction.pointerHoverIcon(
                    ComposeInteraction.hoverable(
                        ComposeGraphics.backgroundDefault(sizedMod, hoverBg, null, 2),
                        interactionSource,
                        false,
                        2
                    ),
                    PointerIcon.Companion.getHand(),
                    false,
                    2
                ),
                interactionSource, null, false, null, null, action, 28
            );
            MeasurePolicy centerPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer2, centerPolicy, btnMod);
            String iconName = visibilityState == HudEditorOverlayUi.VisibilityState.Hidden ? "eye-off" : "eye";
            Painter painter = ComposeImageResources.rememberIconPainter(iconName, composer2, 0);
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(
                painter, contentDesc, ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(13.0F)),
                iconTint, composer2, 384 | Painter.$stable | 112 & index, 0
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (recomposer, rechanged) -> HudEditorOverlayUi.renderContent(
                visibilityState, contentDesc, action, idx, (Composer) recomposer, ((Number) rechanged).intValue()
            ));
        }
    }

    static void renderInspectorRowFrame(
        Modifier modifier,
        HudEditorOverlayUi.VisibilityState visibilityState,
        String visibilityDesc,
        Function0 onToggleVisibility,
        boolean isSelected,
        Function0 onSelectRow,
        Function3 leadingContent,
        Composer composer,
        int idx,
        int defaultFlags
    ) {
        Composer composer2 = composer.startRestartGroup(1213721342);
        int index = idx;
        if ((defaultFlags & 1) != 0) {
            index = idx | 6;
        } else if ((idx & 6) == 0) {
            index = idx | (composer2.changed(modifier) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(visibilityState.ordinal()) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(visibilityDesc) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(onToggleVisibility) ? 2048 : 1024;
        }
        if ((defaultFlags & 16) != 0) {
            index |= 24576;
        } else if ((idx & 24576) == 0) {
            index |= composer2.changed(isSelected) ? 16384 : 8192;
        }
        if ((defaultFlags & 32) != 0) {
            index |= 196608;
        } else if ((idx & 196608) == 0) {
            index |= composer2.changedInstance(onSelectRow) ? 131072 : 65536;
        }
        if ((idx & 1572864) == 0) {
            index |= composer2.changedInstance(leadingContent) ? 1048576 : 524288;
        }
        if (composer2.shouldExecute((index & 599187) != 599186, index & 1)) {
            if ((defaultFlags & 1) != 0) {
                modifier = Modifier.Companion;
            }
            if ((defaultFlags & 16) != 0) {
                isSelected = false;
            }
            if ((defaultFlags & 32) != 0) {
                onSelectRow = null;
            }
            Object remembered = composer2.rememberedValue();
            if (remembered == Composer.Companion.getEmpty()) {
                remembered = InteractionSourceKt.MutableInteractionSource();
                composer2.updateRememberedValue(remembered);
            }
            MutableInteractionSource interactionSource = (MutableInteractionSource) remembered;
            State hoveredState = HoverInteractionKt.collectIsHoveredAsState(interactionSource, composer2, 6);
            Modifier widthMod = ComposeLayout.paddingHVDefault(
                ComposeLayout.fillMaxWidth(modifier, 0.0F, 1), ComposeUnits.dp(6.0F), 0.0F, 2
            );
            long rowBg;
            if (isSelected) {
                composer2.startReplaceGroup(-1844875695);
                rowBg = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.14F);
                composer2.endReplaceGroup();
            } else if (readBool(hoveredState) && onSelectRow != null) {
                composer2.startReplaceGroup(-1844872815);
                rowBg = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.06F);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1844871095);
                composer2.endReplaceGroup();
                rowBg = ComposeGraphics.colorTransparent();
            }
            Modifier clickExt = onSelectRow == null
                ? Modifier.Companion
                : ComposeInteraction.clickable(
                    ComposeInteraction.pointerHoverIcon(
                        ComposeInteraction.hoverable(Modifier.Companion, interactionSource, false, 2),
                        PointerIcon.Companion.getHand(),
                        false,
                        2
                    ),
                    interactionSource, null, false, null, null, onSelectRow, 28
                );
            Modifier rowMod = ComposeUiReflectBridge.PaddingKt_padding_qDBjuR0(
                ComposeGraphics.background(
                    widthMod, rowBg, ComposeGraphics.roundedCornerShape(ComposeUnits.dp(6.0F))
                ).then(clickExt),
                ComposeUnits.dp(8.0F), ComposeUnits.dp(2.0F), ComposeUnits.dp(2.0F), ComposeUnits.dp(2.0F)
            );
            short mask = 432;
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(8.0F)),
                Alignment.Companion.getCenterVertically(),
                composer2,
                14 & mask >> 3 | 112 & mask >> 3
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, rowPolicy, rowMod);
            int rowScopeFlags = 6 | 112 & mask >> 6;
            RowScope rowScope = RowScopeInstance.INSTANCE;
            leadingContent.invoke(rowScope, composer2, 14 & rowScopeFlags | 112 & index >> 15);
            renderVisibilityButton(
                visibilityState,
                visibilityDesc,
                onToggleVisibility,
                composer2,
                14 & index >> 3 | 112 & index >> 3 | 896 & index >> 3
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier capMod = modifier;
            final boolean capSel = isSelected;
            final Function0 capSelect = onSelectRow;
            scopeUpdateScope.updateScope((Function2) (recomposer, rechanged) -> HudEditorOverlayUi.renderContent(
                capMod, visibilityState, visibilityDesc, onToggleVisibility, capSel, capSelect,
                leadingContent, idx, defaultFlags, (Composer) recomposer, ((Number) rechanged).intValue()
            ));
        }
    }

    static Unit renderPanelEntryContent(HudPanelEntry entry, RowScope rowScope, Composer composer, int idx) {
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer.changed(rowScope) ? 4 : 2);
        }
        if (composer.shouldExecute((index & 19) != 18, index & 1)) {
            Modifier dotMod = ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(6.0F));
            long dotColor;
            if (entry.isStateAlternate()) {
                composer.startReplaceGroup(147918746);
                composer.endReplaceGroup();
                dotColor = HudEditorOverlayUi.TIMESTAMP;
            } else {
                composer.startReplaceGroup(147920130);
                dotColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer, 6), 0.35F);
                composer.endReplaceGroup();
            }
            BoxKt.Box(ComposeGraphics.background(dotMod, dotColor, RoundedCornerShapeKt.getCircleShape()), composer, 0);
            long textColor;
            if (entry.isStatePrimary()) {
                composer.startReplaceGroup(147927809);
                textColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer, 6), 0.6F);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(147928954);
                textColor = ThemeColors.INSTANCE.onBackground(composer, 6);
                composer.endReplaceGroup();
            }
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                entry.getPrimaryText(),
                ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2),
                textColor, null, TextUnitKt.getSp(12), null, null, null, 0L, null, null, 0L,
                ComposeGraphics.textOverflowEllipsis(), false, 1, 0, null,
                NebulaTypography.INSTANCE.getBODY_STYLE(), composer, 24576, 24960, 110568
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static void renderPanelEntryRow(HudPanelEntry entry, Composer composer, int idx) {
        Composer composer2 = composer.startRestartGroup(-1531296290);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | dirtyFlag(composer2, idx, 8, entry, 4, 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            boolean selected = Objects.equals(HudEditorState.INSTANCE.getSelectedElement(), entry);
            HudEditorOverlayUi.VisibilityState visState = entry.isStatePrimary()
                ? HudEditorOverlayUi.VisibilityState.Hidden
                : HudEditorOverlayUi.VisibilityState.Shown;
            String visDesc = entry.isStatePrimary() ? "Show in editor" : "Hide from editor";
            boolean entryDirty = (index & 14) == 4 || ((index & 8) != 0 && composer2.changedInstance(entry));
            boolean toggleDirty = entryDirty | composer2.changed(selected);
            Object cachedToggle = composer2.rememberedValue();
            Function0 toggleAction;
            if (!toggleDirty && cachedToggle != Composer.Companion.getEmpty()) {
                toggleAction = (Function0) cachedToggle;
            } else {
                toggleAction = () -> HudEditorOverlayUi.resolveHudPanel(entry, selected);
                composer2.updateRememberedValue(toggleAction);
            }
            Object cachedSelect = composer2.rememberedValue();
            Function0 selectAction;
            if (!entryDirty && cachedSelect != Composer.Companion.getEmpty()) {
                selectAction = (Function0) cachedSelect;
            } else {
                selectAction = () -> HudEditorOverlayUi.resolveHudPanel(entry);
                composer2.updateRememberedValue(selectAction);
            }
            renderInspectorRowFrame(
                null,
                visState,
                visDesc,
                toggleAction,
                selected,
                selectAction,
                ComposableLambdaKt.rememberComposableLambda(
                    362164687,
                    true,
                    (Function3) (rowScope, innerComposer, innerChanged) -> HudEditorOverlayUi.renderContentAlt(
                        entry, (RowScope) rowScope, (Composer) innerComposer, ((Number) innerChanged).intValue()
                    ),
                    composer2,
                    54
                ),
                composer2,
                1572864,
                1
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (recomposer, rechanged) -> HudEditorOverlayUi.renderContentSecondary(
                entry, idx, (Composer) recomposer, ((Number) rechanged).intValue()
            ));
        }
    }

    static Unit renderGroupHeaderLabel(String groupName, RowScope rowScope, Composer composer, int idx) {
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer.changed(rowScope) ? 4 : 2);
        }
        if (composer.shouldExecute((index & 19) != 18, index & 1)) {
            NebulaUiPrimitives.renderSection(
                groupName, ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), composer, 0, 0
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static void renderGroupHeaderRow(String groupName, List entries, Composer composer, int idx) {
        Composer composer2 = composer.startRestartGroup(1145756407);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(groupName) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= dirtyFlag(composer2, idx, 64, entries, 32, 16);
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            int visibleCount = 0;
            if (!(entries instanceof Collection && ((Collection) entries).isEmpty())) {
                for (Object item : entries) {
                    HudPanelEntry entry = (HudPanelEntry) item;
                    if (!entry.isStatePrimary() && ++visibleCount < 0) {
                        CollectionsKt.throwCountOverflow();
                    }
                }
            }
            final int finalVisibleCount = visibleCount;
            boolean actionDirty = composer2.changed(finalVisibleCount)
                | ((index & 112) == 32 || ((index & 64) != 0 && composer2.changedInstance(entries)));
            Function0 toggleAllAction = (Function0) ComposeStateUtils.remember(
                composer2, actionDirty, () -> (Function0) (() -> HudEditorOverlayUi.resolveCount(finalVisibleCount, entries))
            );
            HudEditorOverlayUi.VisibilityState groupVisibility;
            if (finalVisibleCount == entries.size()) {
                groupVisibility = HudEditorOverlayUi.VisibilityState.Shown;
            } else if (finalVisibleCount == 0) {
                groupVisibility = HudEditorOverlayUi.VisibilityState.Hidden;
            } else {
                groupVisibility = HudEditorOverlayUi.VisibilityState.Mixed;
            }
            String actionLabel = finalVisibleCount == entries.size()
                ? "Hide all " + groupName + " HUDs"
                : "Show all " + groupName + " HUDs";
            renderInspectorRowFrame(
                ComposeLayout.paddingLTRB(Modifier.Companion, 0.0F, ComposeUnits.dp(8.0F), 0.0F, 0.0F, 13),
                groupVisibility,
                actionLabel,
                toggleAllAction,
                false,
                null,
                ComposableLambdaKt.rememberComposableLambda(
                    1899572454,
                    true,
                    (Function3) (rowScope, innerComposer, innerChanged) -> HudEditorOverlayUi.renderContentExtra(
                        groupName, (RowScope) rowScope, (Composer) innerComposer, ((Number) innerChanged).intValue()
                    ),
                    composer2,
                    54
                ),
                composer2,
                1572870,
                48
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (recomposer, rechanged) -> HudEditorOverlayUi.renderContentAlt(
                groupName, entries, idx, (Composer) recomposer, ((Number) rechanged).intValue()
            ));
        }
    }
}
