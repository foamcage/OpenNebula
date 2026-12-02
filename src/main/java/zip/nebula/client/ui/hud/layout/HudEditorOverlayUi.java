package zip.nebula.client.ui.hud.layout;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import androidx.compose.foundation.CanvasKt;
import androidx.compose.foundation.OverscrollEffect;
import androidx.compose.foundation.gestures.FlingBehavior;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.Vertical;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.PaddingValues;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.lazy.LazyDslKt;
import androidx.compose.foundation.lazy.LazyItemScope;
import androidx.compose.foundation.lazy.LazyListScope;
import androidx.compose.foundation.lazy.LazyListState;
import androidx.compose.foundation.lazy.LazyListStateKt;
import androidx.compose.foundation.lazy.layout.LazyLayoutCacheWindow;
import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.foundation.shape.RoundedCornerShapeKt;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.DisposableEffectResult;
import androidx.compose.runtime.DisposableEffectScope;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Horizontal;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.focus.FocusChangedModifierKt;
import androidx.compose.ui.focus.FocusManager;
import androidx.compose.ui.focus.FocusState;
import androidx.compose.ui.geometry.Offset;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.input.pointer.PointerInputEventHandler;
import androidx.compose.ui.input.pointer.PointerInputScope;
import androidx.compose.ui.input.pointer.SuspendingPointerInputFilterKt;
import androidx.compose.ui.layout.LayoutCoordinates;
import androidx.compose.ui.layout.LayoutCoordinatesKt;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.layout.OnGloballyPositionedModifierKt;
import androidx.compose.ui.layout.OnRemeasuredModifierKt;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.style.TextOverflow;
import androidx.compose.ui.unit.Density;
import androidx.compose.ui.unit.IntSize;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.functions.Function4;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.reflect.KFunction;
import kotlin.text.StringsKt;
import kotlinx.coroutines.CoroutineScope;
import zip.nebula.client.ui.compose.runtime.CleanupDisposableEffect;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.BlurContainers;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.ui.widget.input.SearchInputField;
import zip.nebula.client.ui.widget.core.ThemedScrollbars;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.hud.core.HudPanelEntry;
public final class HudEditorOverlayUi {

    public static final long TIMESTAMP = ColorKt.Color(4283096704L);

    public static final float FACTOR;

    public static final RoundedCornerShape CORNER_SHAPE;

    private static final boolean isStateHolder(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    public static final Unit renderContent(BoxScope boxScope, int idx, Composer composer, int changed) {
        renderSectionAlt(boxScope, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(VisibilityState visibilityState, String str, Function0 action, int idx, Composer composer, int changed) {
        renderSection(visibilityState, str, action, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolveItems(List list, List list2, long longVal, DrawScope drawScope) {
        Iterable iterable = list;
        for (Object item : iterable) {
            float amount = KotlinReflectBridge.unboxFloat(item);
            float amount2 = 0.0F;
            long val = (long) Float.floatToRawIntBits(amount);
            long val2 = (long) Float.floatToRawIntBits(amount2);
            long val3 = ComposeUnits.offset(val << 32 | val2 & 4294967295L);
            long val4 = ComposeGraphics.drawScopeSize(drawScope);
            int idx = (int) (val4 & 4294967295L);
            amount2 = Float.intBitsToFloat(idx);
            val = (long) Float.floatToRawIntBits(amount);
            val2 = (long) Float.floatToRawIntBits(amount2);
            ComposeGraphics.drawLine(drawScope, longVal, val3, ComposeUnits.offset(val << 32 | val2 & 4294967295L), 1.0F, 0, null, 0.0F, null, 0, 496);
        }
        iterable = list2;
        for (Object item2 : iterable) {
            float amount3 = KotlinReflectBridge.unboxFloat(item2);
            float amount4 = 0.0F;
            long val5 = (long) Float.floatToRawIntBits(amount4);
            long val6 = (long) Float.floatToRawIntBits(amount3);
            long val7 = ComposeUnits.offset(val5 << 32 | val6 & 4294967295L);
            long val8 = ComposeGraphics.drawScopeSize(drawScope);
            int index = (int) (val8 >> 32);
            amount4 = Float.intBitsToFloat(index);
            val5 = (long) Float.floatToRawIntBits(amount4);
            val6 = (long) Float.floatToRawIntBits(amount3);
            ComposeGraphics.drawLine(drawScope, longVal, val7, ComposeUnits.offset(val5 << 32 | val6 & 4294967295L), 1.0F, 0, null, 0.0F, null, 0, 496);
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(boolean flag, Function2 block, int idx, Composer composer, int changed) {
        renderSection(flag, block, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolveHudPanel(HudPanelEntry hudPanelEntry) {
        HudEditorState.INSTANCE.selectElement(hudPanelEntry);
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(int idx, Composer composer, int changed) {
        renderSectionPrimary(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolveDensity(Density density) {
        byte sizeDp = 6;
        float pxValue = ComposeUnits.densityToPx(density, ComposeUnits.dp((float) sizeDp));
        HudEditorState.INSTANCE.setSnapThresholdPx(pxValue);
        HudEditorState.INSTANCE.setSnapSpacingPx(2.0F * HudLayoutRegistry.INSTANCE.getFactor());
        return Unit.INSTANCE;
    }

    public static final DisposableEffectResult createDisposableEffectResult(DisposableEffectScope disposableEffectScope) {
        return new CleanupDisposableEffect();
    }

    public static final Unit resolveFocusState(FocusState focusState) {
        HudEditorState.INSTANCE.setInspectorVisible(focusState.getHasFocus());
        return Unit.INSTANCE;
    }

    private static final void resetUiState(MutableState state, String str) {
        state.setValue(str);
    }

    private static final void renderSection(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1437845100);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            HudPanelEntry selectedElement = HudEditorState.INSTANCE.getSelectedElement();
            Object modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp = 12;
            byte sizeDp2 = 0;
            Modifier modifier2 = ComposeLayout.paddingAll(((Modifier) modifier), ComposeUnits.dp((float) sizeDp));
            sizeDp2 = 8;
            Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
            byte sizeDp3 = 54;
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(vertical, start, composer2, 14 & sizeDp3 >> 3 | 112 & sizeDp3 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            if (selectedElement != null) {
                composer2.startReplaceGroup(-585077218);
                androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
                byte sizeDp4 = 6;
                androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp4));
                short mask = 432;
                Modifier Companion = Modifier.Companion;
                MeasurePolicy measurePolicy2 = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
                ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, Companion);
                RowScope rowScope = RowScopeInstance.INSTANCE;
                String primaryText = selectedElement.getPrimaryText();
                TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
                long sp = TextUnitKt.getSp(12);
                long color = ThemeColors.INSTANCE.onBackground(composer2, 6);
                int index = ComposeGraphics.textOverflowEllipsis();
                Modifier modifier5 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(primaryText, modifier5, color, null, sp, null, null, null, 0L, null, null, 0L, index, false, 1, 0, null, body_medium_style, composer2, 24576, 24960, 110568);
                String str = "%.2f";
                Object[] objs = new Object[1];
                HudLayout state = selectedElement.getState();
                objs[0] = state != null ? state.getScale() : 1.0F;
                primaryText = String.format(str, objs) + "\u00d7";
                body_medium_style = NebulaTypography.INSTANCE.getBODY_STYLE();
                sp = TextUnitKt.getSp(12);
                color = ThemeColors.INSTANCE.onSurface(composer2, 6);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(primaryText, null, color, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_medium_style, composer2, 24576, 0, 131050);
                composer2.endNode();
                byte sizeDp5 = 6;
                androidx.compose.foundation.layout.Arrangement.Horizontal horizontal2 = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp5));
                byte sizeDp6 = 48;
                Modifier Companion2 = Modifier.Companion;
                androidx.compose.ui.Alignment.Vertical top = Alignment.Companion.getTop();
                MeasurePolicy measurePolicy3 = RowKt.rowMeasurePolicy(horizontal2, top, composer2, 14 & sizeDp6 >> 3 | 112 & sizeDp6 >> 3);
                ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy3, Companion2);
                RowScope rowScope2 = RowScopeInstance.INSTANCE;
                Object obj = composer2.rememberedValue();
                if (obj == Composer.Companion.getEmpty()) {
                    Object resetSelectedRef = ((kotlin.jvm.functions.Function0) () -> { ((HudEditorState) (HudEditorState.INSTANCE)).resetSelectedPosition(); return kotlin.Unit.INSTANCE; });
                    composer2.updateRememberedValue(resetSelectedRef);
                    modifier = ((resetSelectedRef));
                } else {
                    modifier = obj;
                }
                Function0 resetAction = (Function0) modifier;
                Modifier modifier7 = ComposeLayout.rowWeight(rowScope2, Modifier.Companion, 1.0F, false, 2);
                NebulaUiPrimitives.renderSection("Reset", resetAction, modifier7, "refresh-cw", null, false, composer2, 3078, 48);
                obj = composer2.rememberedValue();
                if (obj == Composer.Companion.getEmpty()) {
                    Object hideSelectedRef = ((kotlin.jvm.functions.Function0) () -> { ((HudEditorState) (HudEditorState.INSTANCE)).hideSelectedElement(); return kotlin.Unit.INSTANCE; });
                    composer2.updateRememberedValue(hideSelectedRef);
                    modifier = ((hideSelectedRef));
                } else {
                    modifier = obj;
                }
                Function0 hideAction = (Function0) modifier;
                Modifier modifier8 = ComposeLayout.rowWeight(rowScope2, Modifier.Companion, 1.0F, false, 2);
                NebulaUiPrimitives.renderSection("Hide", hideAction, modifier8, "eye-off", null, false, composer2, 3078, 48);
                composer2.endNode();
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-584018196);
                composer2.endReplaceGroup();
            }
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long sp2 = TextUnitKt.getSp(10);
            long sp3 = TextUnitKt.getSp(13);
            long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.7F);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk("Drag to move \u00b7 Corner or scroll to scale \u00b7 Alt: no snapping \u00b7 Alt+Click: pick HUD below \u00b7 Tab: next \u00b7 Arrows: nudge (Shift \u00d710) \u00b7 R: reset \u00b7 H: hide \u00b7 Ctrl+Z: undo", null, color2, null, sp2, null, null, null, 0L, null, null, sp3, 0, false, 0, 0, null, body_style, composer2, 24576, 48, 129002);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> HudEditorOverlayUi.renderContentPrimary(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit resolveLayoutCoordinates(LayoutCoordinates layoutCoordinates) {
        HudEditorState.INSTANCE.setInspectorPanelBounds(LayoutCoordinatesKt.boundsInRoot(layoutCoordinates));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentAlt(HudPanelEntry hudPanelEntry, RowScope rowScope, Composer composer, int idx) {
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer.changed(rowScope) ? 4 : 2);
        }
        if (composer.shouldExecute((index & 19) != 18, index & 1)) {
            Modifier Companion = Modifier.Companion;
            byte sizeDp = 6;
            Companion = ComposeLayout.size(Companion, ComposeUnits.dp((float) sizeDp));
            long val;
            if (hudPanelEntry.isStateAlternate()) {
                composer.startReplaceGroup(147918746);
                composer.endReplaceGroup();
                val = TIMESTAMP;
            } else {
                composer.startReplaceGroup(147920130);
                long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer, 6), 0.35F);
                composer.endReplaceGroup();
                val = color;
            }
            BoxKt.Box(ComposeGraphics.background(Companion, val, RoundedCornerShapeKt.getCircleShape()), composer, 0);
            String primaryText = hudPanelEntry.getPrimaryText();
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long sp = TextUnitKt.getSp(12);
            long val2;
            if (hudPanelEntry.isStatePrimary()) {
                composer.startReplaceGroup(147927809);
                long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer, 6), 0.6F);
                composer.endReplaceGroup();
                val2 = color2;
            } else {
                composer.startReplaceGroup(147928954);
                long color3 = ThemeColors.INSTANCE.onBackground(composer, 6);
                composer.endReplaceGroup();
                val2 = color3;
            }
            long val3 = val2;
            int index2 = ComposeGraphics.textOverflowEllipsis();
            Modifier modifier = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(primaryText, modifier, val3, null, sp, null, null, null, 0L, null, null, 0L, index2, false, 1, 0, null, body_style, composer, 24576, 24960, 110568);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveLayoutCoordinatesPrimary(LayoutCoordinates layoutCoordinates) {
        HudEditorState.INSTANCE.setInspectorPanelBounds(LayoutCoordinatesKt.boundsInRoot(layoutCoordinates));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentPrimary(int idx, Composer composer, int changed) {
        renderSection(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentSecondary(int idx, Composer composer, int changed) {
        renderSectionSecondary(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentAlt(String str, List list, int idx, Composer composer, int changed) {
        renderSectionAlt(str, list, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiState(MutableState state, String str) {
        resetUiState(state, str);
        return Unit.INSTANCE;
    }

    private static final void renderSection(VisibilityState visibilityState, String str, Function0 action, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1088232365);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(visibilityState.ordinal()) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(str) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(action) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            Object obj = composer2.rememberedValue();
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                MutableInteractionSource mutableInteractionSource = InteractionSourceKt.MutableInteractionSource();
                composer2.updateRememberedValue(mutableInteractionSource);
                item = mutableInteractionSource;
            } else {
                item = obj;
            }
            MutableInteractionSource mutableInteractionSource2 = (MutableInteractionSource) item;
            androidx.compose.runtime.State state = HoverInteractionKt.collectIsHoveredAsState(mutableInteractionSource2, composer2, 6);
            long val;
            if (isStateHolderPrimary(state)) {
                composer2.startReplaceGroup(-2114240896);
                long color = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
                val = color;
            } else if (visibilityState == VisibilityState.Shown) {
                composer2.startReplaceGroup(-2114238139);
                long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onBackground(composer2, 6), 0.8F);
                composer2.endReplaceGroup();
                val = color2;
            } else if (visibilityState == VisibilityState.Mixed) {
                composer2.startReplaceGroup(-2114235163);
                long color3 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.7F);
                composer2.endReplaceGroup();
                val = color3;
            } else {
                composer2.startReplaceGroup(-2114233211);
                long color4 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.4F);
                composer2.endReplaceGroup();
                val = color4;
            }
            long val2 = val;
            item = Modifier.Companion;
            byte sizeDp = 22;
            item = ComposeLayout.size((Modifier) item, ComposeUnits.dp((float) sizeDp));
            byte sizeDp2 = 5;
            item = ClipKt.clip((Modifier) item, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp2)));
            long val3;
            if (isStateHolderPrimary(state)) {
                composer2.startReplaceGroup(-2114227194);
                long color5 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.08F);
                composer2.endReplaceGroup();
                val3 = color5;
            } else {
                composer2.startReplaceGroup(-2114226210);
                composer2.endReplaceGroup();
                val3 = ComposeGraphics.colorTransparent();
            }
            obj = ComposeInteraction.clickable(ComposeInteraction.pointerHoverIcon(ComposeInteraction.hoverable(ComposeGraphics.backgroundDefault((Modifier) item, val3, null, 2), mutableInteractionSource2, false, 2), PointerIcon.Companion.getHand(), false, 2), mutableInteractionSource2, null, false, null, null, action, 28);
            Alignment center = Alignment.Companion.getCenter();
            byte sizeDp3 = 48;
            boolean matched = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(center, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, (Modifier) obj);
            Painter painter = ComposeImageResources.rememberIconPainter(visibilityState == VisibilityState.Hidden ? "eye-off" : "eye", composer2, 0);
            item = Modifier.Companion;
            byte sizeDp4 = 13;
            Modifier modifier2 = ComposeLayout.size((Modifier) item, ComposeUnits.dp((float) sizeDp4));
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, str, modifier2, val2, composer2, 384 | Painter.$stable | 112 & index, 0);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> HudEditorOverlayUi.renderContent(visibilityState, str, action, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit resolveIntSize(IntSize intSize) {
        HudLayoutRegistry.INSTANCE.applyTimestamp(ComposeUnits.intSizeUnbox(intSize));
        return Unit.INSTANCE;
    }

    public static final Unit resolveTarget() {
        HudEditorState.INSTANCE.setGuidesVisible(!HudEditorState.INSTANCE.isGuidesVisible());
        return Unit.INSTANCE;
    }

    private static final void renderSectionPrimary(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-147007242);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            List verticalSnapGuides = HudEditorState.INSTANCE.getVerticalSnapGuides();
            List horizontalSnapGuides = HudEditorState.INSTANCE.getHorizontalSnapGuides();
            if (verticalSnapGuides.isEmpty() && horizontalSnapGuides.isEmpty()) {
                ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
                if (scopeUpdateScope != null) {
                    scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> HudEditorOverlayUi.renderContentAlternate(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
                }
                return;
            }
            long color = ThemeColors.INSTANCE.primary(composer2, 6);
            Modifier modifier = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            boolean flag = composer2.changedInstance(verticalSnapGuides) | composer2.changed(color) | composer2.changedInstance(horizontalSnapGuides);
            Object remembered = ComposeStateUtils.remember(composer2, flag, () -> ((kotlin.jvm.functions.Function1) drawScope -> HudEditorOverlayUi.resolveItems(verticalSnapGuides, horizontalSnapGuides, color, (androidx.compose.ui.graphics.drawscope.DrawScope) drawScope)));
            CanvasKt.Canvas(modifier, (Function1) remembered, composer2, 6);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope2 = composer2.endRestartGroup();
        if (scopeUpdateScope2 != null) {
            scopeUpdateScope2.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> HudEditorOverlayUi.renderContent(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit renderContentExtra(MutableState state, Map map, BoxScope boxScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            Modifier modifier = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            byte sizeDp = 6;
            Vertical top = Arrangement.INSTANCE.getTop();
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(top, start, composer, 14 & sizeDp >> 3 | 112 & sizeDp >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier);
            ColumnScope columnScope = ColumnScopeInstance.INSTANCE;
            Modifier modifier3 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp2 = 14;
            byte sizeDp3 = 0;
            float dpSize = ComposeUnits.dp((float) sizeDp2);
            sizeDp3 = 6;
            short mask = 0;
            float dpSize2 = ComposeUnits.dp((float) sizeDp3);
            mask = (byte) 8;
            byte sizeDp4 = 0;
            float dpSize3 = ComposeUnits.dp((float) mask);
            sizeDp4 = 4;
            float dpSize4 = ComposeUnits.dp((float) sizeDp4);
            modifier3 = ComposeUiReflectBridge.PaddingKt_padding_qDBjuR0(modifier3, dpSize, dpSize3, dpSize2, dpSize4);
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            mask = 384;
            androidx.compose.foundation.layout.Arrangement.Horizontal start2 = Arrangement.INSTANCE.getStart();
            MeasurePolicy measurePolicy2 = RowKt.rowMeasurePolicy(start2, centerVertically, composer, 14 & mask >> 3 | 112 & mask >> 3);
            int index = 112 & mask << 3;
            int index2 = 896 & index << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy2, modifier3);
            int index3 = 6 | 112 & mask >> 6;
            RowScope rowScope = RowScopeInstance.INSTANCE;
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long sp = TextUnitKt.getSp(14);
            long color = ThemeColors.INSTANCE.onBackground(composer, 6);
            Modifier modifier5 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk("HUD Editor", modifier5, color, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_medium_style, composer, 24582, 0, 131048);
            String text = HudEditorState.INSTANCE.isGuidesVisible() ? "chevron-left" : "chevron-right";
            Object text2 = "Move panel to the other side";
            byte sizeDp5 = 0;
            Object obj = composer.rememberedValue();
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                String text3 = "Move panel to the other side";
                String text4 = text;
                Function0 action = HudEditorOverlayUi::resolveTarget;
                text = text4;
                text2 = text3;
                composer.updateRememberedValue(action);
                item = action;
            } else {
                item = obj;
            }
            item = (Function0) item;
            byte sizeDp6 = 26;
            float dpSize5 = ComposeUnits.dp((float) sizeDp6);
            byte sizeDp7 = 13;
            NebulaUiPrimitives.renderSectionAlt(text, ((String) text2), (Function0) item, null, false, false, false, dpSize5, ComposeUnits.dp((float) sizeDp7), composer, 113246640, 120);
            text = "x";
            text2 = "Collapse panel";
            sizeDp5 = 0;
            obj = composer.rememberedValue();
            if (obj == Composer.Companion.getEmpty()) {
                String text5 = "Collapse panel";
                String text6 = "x";
                Function0 action2 = HudEditorOverlayUi::resolveTargetSecondary;
                text = text6;
                text2 = text5;
                composer.updateRememberedValue(action2);
                item = action2;
            } else {
                item = obj;
            }
            item = (Function0) item;
            byte sizeDp8 = 26;
            dpSize5 = ComposeUnits.dp((float) sizeDp8);
            byte sizeDp9 = 13;
            NebulaUiPrimitives.renderSectionAlt(text, ((String) text2), (Function0) item, null, false, false, false, dpSize5, ComposeUnits.dp((float) sizeDp9), composer, 113246646, 120);
            composer.endNode();
            text = resolveText(state);
            boolean matched = false;
            Object cachedValue = composer.rememberedValue();
            byte sizeDp10 = 0;
            if (cachedValue == Composer.Companion.getEmpty()) {
                String text7 = text;
                Function1 callback = str -> HudEditorOverlayUi.resolveUiState(state, (java.lang.String) str);
                text = text7;
                Object callback2 = callback;
                composer.updateRememberedValue(callback2);
                text2 = ((callback2));
            } else {
                text2 = cachedValue;
            }
            Object callback3 = (text2);
            item = "Search HUDs...";
            Modifier modifier6 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp11 = 10;
            modifier6 = ComposeLayout.paddingHVDefault(modifier6, ComposeUnits.dp((float) sizeDp11), 0.0F, 2);
            matched = false;
            Object cachedValue2 = composer.rememberedValue();
            sizeDp10 = 0;
            Object item2;
            if (cachedValue2 == Composer.Companion.getEmpty()) {
                Modifier modifier7 = modifier6;
                String text8 = "Search HUDs...";
                Function1 callback4 = ((Function1) callback3);
                String text9 = text;
                Function1 callback5 = focusState -> HudEditorOverlayUi.resolveFocusState((androidx.compose.ui.focus.FocusState) focusState);
                text = text9;
                callback3 = callback4;
                item = text8;
                modifier6 = modifier7;
                composer.updateRememberedValue(callback5);
                item2 = callback5;
            } else {
                item2 = cachedValue2;
            }
            SearchInputField.renderSection(text, ((Function1) callback3), (String) item, FocusChangedModifierKt.onFocusChanged(modifier6, (Function1) item2), composer, 432, 0);
            Modifier modifier8 = ComposeLayout.fillMaxWidth(ComposeLayout.columnWeight(columnScope, Modifier.Companion, 1.0F, false, 2), 0.0F, 1);
            byte sizeDp12 = 6;
            modifier3 = ComposeLayout.paddingLTRB(modifier8, 0.0F, ComposeUnits.dp((float) sizeDp12), 0.0F, 0.0F, 13);
            sizeDp10 = 0;
            Alignment topStart = Alignment.Companion.getTopStart();
            matched = false;
            MeasurePolicy measurePolicy3 = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched);
            index = 112 & sizeDp10 << 3;
            index2 = 896 & index << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy3, modifier3);
            index3 = 6 | 112 & sizeDp10 >> 6;
            BoxScope boxScope2 = BoxScopeInstance.INSTANCE;
            LazyListState lazyListState = LazyListStateKt.rememberLazyListState(0, 0, composer, 0, 3);
            if (map.isEmpty()) {
                composer.startReplaceGroup(-1262501808);
                String text10 = StringsKt.isBlank(resolveText(state)) ? "No HUDs are enabled. Turn a HUD on in its module's settings to place it here." : "No HUDs match \"" + resolveText(state) + "\".";
                TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
                color = TextUnitKt.getSp(12);
                long color2 = ThemeColors.INSTANCE.onSurface(composer, 6);
                Modifier Companion = Modifier.Companion;
                sizeDp5 = 14;
                Modifier modifier9 = ComposeLayout.paddingAll(Companion, ComposeUnits.dp((float) sizeDp5));
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text10, modifier9, color2, null, color, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style, composer, 24624, 0, 131048);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-1262064956);
                composer.endReplaceGroup();
            }
            Modifier modifier10 = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            byte sizeDp13 = 8;
            boolean matched2 = false;
            float dpSize6 = ComposeUnits.dp((float) sizeDp13);
            sizeDp13 = 6;
            matched2 = false;
            PaddingValues paddingValues = ComposeUiReflectBridge.PaddingKt_PaddingValues_a9UjIt4$default(0.0F, 0.0F, dpSize6, ComposeUnits.dp((float) sizeDp13), 3, null);
            Modifier modifier11 = modifier10;
            LazyListState lazyListState2 = lazyListState;
            item = paddingValues;
            boolean matched3 = false;
            item2 = null;
            Object item3 = null;
            Object item4 = null;
            boolean matched4 = false;
            Object item5 = null;
            Object item6 = null;
            matched2 = composer.changedInstance(map);
            Object cachedValue3 = composer.rememberedValue();
            Object item7;
            if (!matched2 && cachedValue3 != Composer.Companion.getEmpty()) {
                item7 = cachedValue3;
            } else {
                Object item8 = null;
                Object item9 = null;
                boolean matched5 = false;
                Object item10 = null;
                Object item11 = null;
                Object item12 = null;
                boolean matched6 = false;
                Function1 callback6 = lazyListScope -> HudEditorOverlayUi.resolveLookupMap(map, (androidx.compose.foundation.lazy.LazyListScope) lazyListScope);
                modifier11 = modifier10;
                lazyListState2 = lazyListState;
                item = paddingValues;
                matched3 = matched6;
                item2 = item12;
                item3 = item11;
                item4 = item10;
                matched4 = matched5;
                item5 = item9;
                item6 = item8;
                composer.updateRememberedValue(callback6);
                item7 = callback6;
            }
            LazyDslKt.LazyColumn(modifier11, lazyListState2, (PaddingValues) item, matched3, (Vertical) item2, (Horizontal) item3, (FlingBehavior) item4, matched4, (OverscrollEffect) item5, (LazyLayoutCacheWindow) item6, (Function1) item7, composer, 390, 0, 1016);
            byte sizeDp14 = 2;
            ThemedScrollbars.renderVerticalLazyListScrollbar(boxScope2, lazyListState, null, null, 0.0F, ComposeUnits.dp((float) sizeDp14), null, composer, 196608 | 14 & index3, 46);
            composer.endNode();
            NebulaUiPrimitives.renderSection(null, composer, 0, 1);
            renderSection(composer, 0);
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(Modifier modifier, VisibilityState visibilityState, String str, Function0 action, boolean flag, Function0 action2, Function3 content, int idx, int index, Composer composer, int changed) {
        renderSection(modifier, visibilityState, str, action, flag, action2, content, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    private static final void renderSection(HudPanelEntry hudPanelEntry, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1531296290);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(hudPanelEntry) : composer2.changedInstance(hudPanelEntry)) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            boolean flag = Objects.equals(HudEditorState.INSTANCE.getSelectedElement(), hudPanelEntry);
            Object obj = null;
            VisibilityState visibilityState = hudPanelEntry.isStatePrimary() ? VisibilityState.Hidden : VisibilityState.Shown;
            String str = hudPanelEntry.isStatePrimary() ? "Show in editor" : "Hide from editor";
            boolean matched = ((index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(hudPanelEntry)) | composer2.changed(flag);
            Object cachedValue = composer2.rememberedValue();
            Object item;
            if (!matched && cachedValue != Composer.Companion.getEmpty()) {
                item = cachedValue;
            } else {
                String text = str;
                VisibilityState visibilityState2 = visibilityState;
                Object item2 = null;
                Function0 action = () -> HudEditorOverlayUi.resolveHudPanel(hudPanelEntry, flag);
                obj = item2;
                visibilityState = visibilityState2;
                str = text;
                composer2.updateRememberedValue(action);
                item = action;
            }
            item = (Function0) item;
            boolean matched2 = flag;
            matched = (index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(hudPanelEntry);
            cachedValue = composer2.rememberedValue();
            Object item3;
            if (!matched && cachedValue != Composer.Companion.getEmpty()) {
                item3 = cachedValue;
            } else {
                Function0 action2 = (Function0) item;
                String text2 = str;
                VisibilityState visibilityState3 = visibilityState;
                Object item4 = obj;
                Function0 action3 = () -> HudEditorOverlayUi.resolveHudPanel(hudPanelEntry);
                obj = item4;
                visibilityState = visibilityState3;
                str = text2;
                item = action2;
                matched2 = flag;
                composer2.updateRememberedValue(action3);
                item3 = action3;
            }
            renderSection((Modifier) obj, visibilityState, str, (Function0) item, matched2, (Function0) item3, ComposableLambdaKt.rememberComposableLambda(362164687, true, ((kotlin.jvm.functions.Function3) (rowScope, composer, number) -> HudEditorOverlayUi.renderContentAlt(hudPanelEntry, (androidx.compose.foundation.layout.RowScope) rowScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 1572864, 1);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> HudEditorOverlayUi.renderContentSecondary(hudPanelEntry, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final void renderSectionPrimary(HudPanelEntry hudPanelEntry, Composer composer, int idx) {
        renderSection(hudPanelEntry, composer, idx);
    }

    public static final Object resolveHudPanelPrimary(HudPanelEntry hudPanelEntry) {
        return hudPanelEntry.getText();
    }

    static {
        short shortVal = 260;
        FACTOR = ComposeUnits.dp((float) shortVal);
        byte byteVal = 10;
        CORNER_SHAPE = ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) byteVal));
    }

    public static final void renderSectionSecondary(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-249393141);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            Modifier modifier = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            byte sizeDp = 6;
            Alignment topStart = Alignment.Companion.getTopStart();
            boolean matched = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            int index = 6 | 112 & sizeDp >> 6;
            BoxScope boxScope = BoxScopeInstance.INSTANCE;
            renderSectionPrimary(composer2, 0);
            renderSectionAlt(boxScope, composer2, 14 & index);
            composer2.endNode();
            Unit unit = Unit.INSTANCE;
            matched = false;
            Object remembered = ComposeStateUtils.remember(composer2, () -> ((kotlin.jvm.functions.Function1) disposableEffectScope -> HudEditorOverlayUi.createDisposableEffectResult((androidx.compose.runtime.DisposableEffectScope) disposableEffectScope)));
            EffectsKt.DisposableEffect(unit, (Function1) remembered, composer2, 54);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> HudEditorOverlayUi.renderContentSecondary(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit resolveTargetPrimary() {
        HudEditorState.INSTANCE.setSnapEnabled(true);
        return Unit.INSTANCE;
    }

    private static final boolean isStateHolderPrimary(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    public static final Unit renderContentExtra(String str, RowScope rowScope, Composer composer, int idx) {
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer.changed(rowScope) ? 4 : 2);
        }
        if (composer.shouldExecute((index & 19) != 18, index & 1)) {
            NebulaUiPrimitives.renderSection(str, ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), composer, 0, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final void renderSection(boolean flag, Function2 block, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1247280823);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(flag) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(block) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            CompositionLocal localDensity = CompositionLocalsKt.getLocalDensity();
            boolean matched = false;
            Object obj = composer2.consume(localDensity);
            Density density = (Density) obj;
            Object modifier = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            matched = false;
            Object remembered = ComposeStateUtils.remember(composer2, () -> ((kotlin.jvm.functions.Function1) intSize -> HudEditorOverlayUi.resolveIntSize((androidx.compose.ui.unit.IntSize) intSize)));
            Modifier modifier3 = OnRemeasuredModifierKt.onSizeChanged(((Modifier) modifier), (Function1) remembered);
            byte sizeDp = 6;
            Alignment topStart = Alignment.Companion.getTopStart();
            matched = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier3);
            if (!flag) {
                composer2.startReplaceGroup(2000029905);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1999470603);
                boolean changed = composer2.changed(density);
                Object cachedValue = composer2.rememberedValue();
                if (!changed && cachedValue != Composer.Companion.getEmpty()) {
                    modifier = cachedValue;
                } else {
                    Object action = (kotlin.jvm.functions.Function0) (() -> HudEditorOverlayUi.resolveDensity(density));
                    composer2.updateRememberedValue(action);
                    modifier = ((action));
                }
                EffectsKt.SideEffect((Function0) modifier, composer2, 0);
                modifier = ComposeGraphics.backgroundDefault(ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.scrim(composer2, 6), 0.25F), null, 2);
                remembered = Unit.INSTANCE;
                changed = false;
                Object remembered2 = ComposeStateUtils.remember(composer2, () -> HudEditorOverlayUi.PointerInputHandler.INSTANCE);
                BoxKt.Box(SuspendingPointerInputFilterKt.pointerInput(((Modifier) modifier), remembered, (PointerInputEventHandler) remembered2), composer2, 0);
                composer2.endReplaceGroup();
            }
            Modifier modifier6 = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            byte sizeDp2 = 6;
            Alignment topStart2 = Alignment.Companion.getTopStart();
            boolean matched2 = false;
            MeasurePolicy measurePolicy2 = BoxKt.maybeCachedBoxMeasurePolicy(topStart2, matched2);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier6);
            block.invoke(composer2, 14 & index >> 3);
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> HudEditorOverlayUi.renderContent(flag, block, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit renderContentSecondary(HudPanelEntry hudPanelEntry, int idx, Composer composer, int changed) {
        renderSection(hudPanelEntry, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    private static final String resolveText(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (String) state2.getValue();
    }

    public static final Unit renderContentPrimary(BoxScope boxScope, int idx, Composer composer, int changed) {
        renderSectionAlt(boxScope, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolveTargetSecondary() {
        HudEditorState.INSTANCE.setSnapEnabled(false);
        return Unit.INSTANCE;
    }

    public static final Unit renderContentAlternate(int idx, Composer composer, int changed) {
        renderSectionPrimary(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolveLookupMap(Map map, LazyListScope lazyListScope) {
        for (Entry entry : ((Iterable<java.util.Map.Entry>)(map.entrySet()))) {
            String key = (String) entry.getKey();
            List value = (List) entry.getValue();
            ComposeUiReflectBridge.LazyListScope_item$default(lazyListScope, "group:" + key, null, ComposableLambdaKt.composableLambdaInstance(1522789980, true, ((kotlin.jvm.functions.Function3) (lazyItemScope, composer, number) -> HudEditorOverlayUi.renderContentSecondary(key, value, (androidx.compose.foundation.lazy.LazyItemScope) lazyItemScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue()))), 2, null);
            Function1 callback = hudPanelEntry -> HudEditorOverlayUi.resolveHudPanelPrimary((HudPanelEntry) hudPanelEntry);
            Function1 callback2 = HudEditorOverlayUi.Holder.INSTANCE;
            lazyListScope.items(value.size(), callback != null ? new HudEditorOverlayUi.PrimaryActionEntry(callback, value) : null, new HudEditorOverlayUi.ActionEntry(callback2, value), (((kotlin.jvm.functions.Function4) ComposableLambdaKt.composableLambdaInstance(802480018, true, new HudEditorOverlayUi.AndroidxCompose(value)))));
        }
        return Unit.INSTANCE;
    }

    private static final void renderSection(Modifier modifier, VisibilityState visibilityState, String str, Function0 action, boolean flag, Function0 action2, Function3 content, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(1213721342);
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
            index |= composer2.changed(str) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(action) ? 2048 : 1024;
        }
        if ((defaultFlags & 16) != 0) {
            index |= 24576;
        } else if ((idx & 24576) == 0) {
            index |= composer2.changed(flag) ? 16384 : 8192;
        }
        if ((defaultFlags & 32) != 0) {
            index |= 196608;
        } else if ((idx & 196608) == 0) {
            index |= composer2.changedInstance(action2) ? 131072 : 65536;
        }
        if ((idx & 1572864) == 0) {
            index |= composer2.changedInstance(content) ? 1048576 : 524288;
        }
        if (composer2.shouldExecute((index & 599187) != 599186, index & 1)) {
            if ((defaultFlags & 1) != 0) {
                modifier = Modifier.Companion;
            }
            if ((defaultFlags & 16) != 0) {
                flag = false;
            }
            if ((defaultFlags & 32) != 0) {
                action2 = null;
            }
            Object obj = composer2.rememberedValue();
            byte sizeDp = 0;
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                MutableInteractionSource mutableInteractionSource = InteractionSourceKt.MutableInteractionSource();
                composer2.updateRememberedValue(mutableInteractionSource);
                item = mutableInteractionSource;
            } else {
                item = obj;
            }
            MutableInteractionSource mutableInteractionSource2 = (MutableInteractionSource) item;
            androidx.compose.runtime.State state = HoverInteractionKt.collectIsHoveredAsState(mutableInteractionSource2, composer2, 6);
            item = ComposeLayout.fillMaxWidth(modifier, 0.0F, 1);
            byte sizeDp2 = 6;
            sizeDp = 0;
            item = ComposeLayout.paddingHVDefault((Modifier) item, ComposeUnits.dp((float) sizeDp2), 0.0F, 2);
            long val;
            if (flag) {
                composer2.startReplaceGroup(-1844875695);
                long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.14F);
                composer2.endReplaceGroup();
                val = color;
            } else if (isStateHolder(state) && action2 != null) {
                composer2.startReplaceGroup(-1844872815);
                long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.06F);
                composer2.endReplaceGroup();
                val = color2;
            } else {
                composer2.startReplaceGroup(-1844871095);
                composer2.endReplaceGroup();
                val = ComposeGraphics.colorTransparent();
            }
            byte sizeDp3 = 6;
            sizeDp = 0;
            Modifier modifier2 = ComposeGraphics.background((Modifier) item, val, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp3))).then(action2 == null ? Modifier.Companion : ComposeInteraction.clickable(ComposeInteraction.pointerHoverIcon(ComposeInteraction.hoverable(Modifier.Companion, mutableInteractionSource2, false, 2), PointerIcon.Companion.getHand(), false, 2), mutableInteractionSource2, null, false, null, null, action2, 28));
            sizeDp = 8;
            byte sizeDp4 = 0;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            sizeDp4 = 2;
            byte sizeDp5 = 0;
            float dpSize2 = ComposeUnits.dp((float) sizeDp4);
            sizeDp5 = 2;
            byte sizeDp6 = 0;
            float dpSize3 = ComposeUnits.dp((float) sizeDp5);
            sizeDp6 = 2;
            short mask = 0;
            float dpSize4 = ComposeUnits.dp((float) sizeDp6);
            Modifier modifier3 = ComposeUiReflectBridge.PaddingKt_padding_qDBjuR0(modifier2, dpSize, dpSize3, dpSize2, dpSize4);
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            sizeDp = 8;
            obj = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = (androidx.compose.foundation.layout.Arrangement.Horizontal) obj;
            mask = 432;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier3);
            int index2 = 6 | 112 & mask >> 6;
            RowScope rowScope = RowScopeInstance.INSTANCE;
            content.invoke(rowScope, composer2, 14 & index2 | 112 & index >> 15);
            renderSection(visibilityState, str, action, composer2, 14 & index >> 3 | 112 & index >> 3 | 896 & index >> 3);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured1 = modifier;
            final boolean captured2 = flag;
            final kotlin.jvm.functions.Function0 captured3 = action2;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> HudEditorOverlayUi.renderContent(captured1, visibilityState, str, action, captured2, captured3, content, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit renderContentSecondary(String str, List list, LazyItemScope lazyItemScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            renderSectionAlt(str, list, composer, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    private static final void renderSectionAlt(String str, List list, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1145756407);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= ((idx & 64) == 0 ? composer2.changed(list) : composer2.changedInstance(list)) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            Iterable iterable = list;
            byte sizeDp = 0;
            int index2;
            if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                index2 = 0;
            } else {
                int index3 = 0;
                for (Object item : iterable) {
                    HudPanelEntry hudPanelEntry = (HudPanelEntry) item;
                    if (!hudPanelEntry.isStatePrimary()) {
                        if (++index3 < 0) {
                            CollectionsKt.throwCountOverflow();
                        }
                    }
                }
                index2 = index3;
            }
            int index4 = index2;
            boolean flag = composer2.changed(index4) | ((index & 112) == 32 || (index & 64) != 0 && composer2.changedInstance(list));
            Object remembered = ComposeStateUtils.remember(composer2, flag, () -> (Function0) (() -> HudEditorOverlayUi.resolveCount(index4, list)));
            Function0 action2 = (Function0) remembered;
            Modifier Companion = Modifier.Companion;
            sizeDp = 8;
            flag = false;
            renderSection(ComposeLayout.paddingLTRB(Companion, 0.0F, ComposeUnits.dp((float) sizeDp), 0.0F, 0.0F, 13), index4 == list.size() ? VisibilityState.Shown : (index4 == 0 ? VisibilityState.Hidden : VisibilityState.Mixed), index4 == list.size() ? "Hide all " + str + " HUDs" : "Show all " + str + " HUDs", action2, false, null, ComposableLambdaKt.rememberComposableLambda(1899572454, true, ((kotlin.jvm.functions.Function3) (rowScope, composer, number) -> HudEditorOverlayUi.renderContentExtra(str, (androidx.compose.foundation.layout.RowScope) rowScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 1572870, 48);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> HudEditorOverlayUi.renderContentAlt(str, list, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit resolveHudPanel(HudPanelEntry hudPanelEntry, boolean flag) {
        hudPanelEntry.applyEnabled(!hudPanelEntry.isStatePrimary());
        if (hudPanelEntry.isStatePrimary() && flag) {
            HudEditorState.INSTANCE.selectElement(null);
        }
        return Unit.INSTANCE;
    }

    private static final void renderSectionAlt(BoxScope boxScope2, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(972355694);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(boxScope2) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            Alignment alignment = HudEditorState.INSTANCE.isGuidesVisible() ? Alignment.Companion.getTopEnd() : Alignment.Companion.getTopStart();
            if (!HudEditorState.INSTANCE.isSnapEnabled()) {
                composer2.startReplaceGroup(-2105769310);
                String str = HudEditorState.INSTANCE.isGuidesVisible() ? "chevron-left" : "chevron-right";
                Modifier modifier = boxScope2.align(Modifier.Companion, alignment);
                byte sizeDp = 12;
                modifier = ComposeLayout.paddingAll(modifier, ComposeUnits.dp((float) sizeDp));
                Object obj = composer2.rememberedValue();
                Object item3;
                if (obj == Composer.Companion.getEmpty()) {
                    Modifier modifier2 = modifier;
                    item3 = ((kotlin.jvm.functions.Function1) layoutCoordinates -> HudEditorOverlayUi.resolveLayoutCoordinates((androidx.compose.ui.layout.LayoutCoordinates) layoutCoordinates));
                    modifier = modifier2;
                    Function1 callback = (Function1) item3;
                    composer2.updateRememberedValue(callback);
                    item3 = callback;
                } else {
                    item3 = obj;
                }
                Modifier modifier3 = OnGloballyPositionedModifierKt.onGloballyPositioned(modifier, (Function1) item3);
                String text = "HUDs";
                obj = composer2.rememberedValue();
                if (obj == Composer.Companion.getEmpty()) {
                    String text2 = "HUDs";
                    item3 = ((kotlin.jvm.functions.Function0) HudEditorOverlayUi::resolveTargetPrimary);
                    text = text2;
                    Function0 action = (Function0) item3;
                    composer2.updateRememberedValue(action);
                    item3 = action;
                } else {
                    item3 = obj;
                }
                NebulaUiPrimitives.renderSection(text, (Function0) item3, modifier3, str, null, false, composer2, 54, 48);
                composer2.endReplaceGroup();
                ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
                if (scopeUpdateScope != null) {
                    scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> HudEditorOverlayUi.renderContent(boxScope2, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
                }
                return;
            }
            composer2.startReplaceGroup(-2105382988);
            composer2.endReplaceGroup();
            byte sizeDp2 = 0;
            Object remembered = ComposeStateUtils.remember(composer2, () -> ComposeStateUtils.mutableStateOf(""));
            MutableState state2 = (MutableState) remembered;
            CompositionLocal localFocusManager = CompositionLocalsKt.getLocalFocusManager();
            FocusManager focusManager = (FocusManager) composer2.consume(localFocusManager);
            remembered = HudEditorState.INSTANCE.getLayoutRevision();
            sizeDp2 = ((composer2.changedInstance(focusManager)) ? (byte) 1 : (byte) 0);
            Object cachedValue = composer2.rememberedValue();
            Object item4;
            if (((sizeDp2) == 0) && cachedValue != Composer.Companion.getEmpty()) {
                item4 = cachedValue;
            } else {
                Integer intVal = (Integer) remembered;
                item4 = new HudEditorOverlayUi.AsyncTask(focusManager, null);
                remembered = intVal;
                Function2 block = (Function2) item4;
                composer2.updateRememberedValue(block);
                item4 = block;
            }
            EffectsKt.LaunchedEffect(remembered, (Function2) item4, composer2, 0);
            Iterable observableList = HudLayoutRegistry.INSTANCE.getObservableList();
            Collection collection = new ArrayList();
            for (Object item : observableList) {
                HudPanelEntry hudPanelEntry = (HudPanelEntry) item;
                if (hudPanelEntry.isState() && (StringsKt.isBlank(resolveText(state2)) || StringsKt.contains(hudPanelEntry.getPrimaryText(), resolveText(state2), true) || StringsKt.contains(hudPanelEntry.getSecondaryText(), resolveText(state2), true))) {
                    collection.add(item);
                }
            }
            Iterable iterable = CollectionsKt.sortedWith((List) collection, HudLayoutRegistry.INSTANCE.getENTRY_COMPARATOR());
            Map map = new LinkedHashMap();
            for (Object item2 : iterable) {
                HudPanelEntry hudPanelEntry2 = (HudPanelEntry) item2;
                String secondaryText = hudPanelEntry2.getSecondaryText();
                Object item5 = map.get(secondaryText);
                if (item5 == null) {
                    List list = new ArrayList();
                    map.put(secondaryText, list);
                    remembered = list;
                } else {
                    remembered = item5;
                }
                List list2 = (List) remembered;
                list2.add(item2);
            }
            remembered = boxScope2.align(Modifier.Companion, alignment);
            sizeDp2 = 12;
            remembered = ComposeLayout.fillMaxHeight(ComposeLayout.width(ComposeLayout.paddingAll((Modifier) remembered, ComposeUnits.dp((float) sizeDp2)), FACTOR), 0.0F, 1);
            Object cachedPositioned = composer2.rememberedValue();
            if (cachedPositioned == Composer.Companion.getEmpty()) {
                Modifier modifier4 = (Modifier) remembered;
                item4 = ((kotlin.jvm.functions.Function1) layoutCoordinates -> HudEditorOverlayUi.resolveLayoutCoordinatesPrimary((androidx.compose.ui.layout.LayoutCoordinates) layoutCoordinates));
                remembered = modifier4;
                Function1 callback2 = (Function1) item4;
                composer2.updateRememberedValue(callback2);
                item4 = callback2;
            } else {
                item4 = cachedPositioned;
            }
            remembered = OnGloballyPositionedModifierKt.onGloballyPositioned((Modifier) remembered, (Function1) item4);
            sizeDp2 = 1;
            remembered = ComposeGraphics.border((Modifier) remembered, ComposeUnits.dp((float) sizeDp2), ThemeColors.INSTANCE.hudBorder(composer2, 6), CORNER_SHAPE);
            sizeDp2 = 10;
            BlurContainers.frostedPanel((Modifier) remembered, ComposeUnits.dp((float) sizeDp2), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.surface(composer2, 6), 0.85F), 0.0F, CORNER_SHAPE, ComposableLambdaKt.rememberComposableLambda(2060539010, true, ((kotlin.jvm.functions.Function3) (boxScope, composer, number) -> HudEditorOverlayUi.renderContentExtra(state2, map, (androidx.compose.foundation.layout.BoxScope) boxScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 221232, 8);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope2 = composer2.endRestartGroup();
        if (scopeUpdateScope2 != null) {
            scopeUpdateScope2.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> HudEditorOverlayUi.renderContentPrimary(boxScope2, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit resolveCount(int idx, List list) {
        boolean flag = idx == list.size();
        Iterable iterable = list;
        for (Object item : iterable) {
            HudPanelEntry hudPanelEntry = (HudPanelEntry) item;
            hudPanelEntry.applyEnabled(flag);
        }
        if (flag && CollectionsKt.contains(list, HudEditorState.INSTANCE.getSelectedElement())) {
            HudEditorState.INSTANCE.selectElement(null);
        }
        return Unit.INSTANCE;
    }

    public static final class ActionEntry implements Function1 {

        public final Function1 transformCallback;

        public final List items;

        public ActionEntry(Function1 transformCallback2, List items2) {
            this.transformCallback = transformCallback2;
            this.items = items2;
        }

        public final Object getCount(int idx) {
            return this.transformCallback.invoke(this.items.get(idx));
        }

        @Override
        public Object invoke(Object obj) {
            return this.getCount(((Number) obj).intValue());
        }
    }

    public static final class PointerInputHandler implements PointerInputEventHandler {

        public static final HudEditorOverlayUi.PointerInputHandler INSTANCE = new HudEditorOverlayUi.PointerInputHandler();

        @Override
        public final Object invoke(PointerInputScope pointerInputScope, Continuation continuation) {
            Object obj = ComposeInteraction.detectTapGestures(pointerInputScope, null, null, null, ((kotlin.jvm.functions.Function1) offset -> HudEditorOverlayUi.PointerInputHandler.resolveOffset((androidx.compose.ui.geometry.Offset) offset)), 7, continuation);
            return obj == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? obj : Unit.INSTANCE;
        }

        public static final Unit resolveOffset(Offset offset) {
            HudEditorState.INSTANCE.selectElement(null);
            HudEditorState.INSTANCE.bumpLayoutRevision();
            return Unit.INSTANCE;
        }
    }


    public static final class AndroidxCompose implements Function4 {

        public final List items;

        public AndroidxCompose(List items2) {
            this.items = items2;
        }

        @Composable
        public final void renderSection(LazyItemScope lazyItemScope, int idx, Composer composer, int changed) {
            int index = changed;
            if ((changed & 6) == 0) {
                index = changed | (composer.changed(lazyItemScope) ? 4 : 2);
            }
            if ((changed & 48) == 0) {
                index |= composer.changed(idx) ? 32 : 16;
            }
            if (composer.shouldExecute((index & 147) != 146, index & 1)) {
                if (ComposerKt.isTraceInProgress()) {
                    ComposerKt.traceEventStart(802480018, index, -1, "androidx.compose.foundation.lazy.items.<anonymous> (LazyDsl.kt:179)");
                }
                Object obj = this.items.get(idx);
                int index2 = 14 & index;
                HudPanelEntry hudPanelEntry = (HudPanelEntry) obj;
                composer.startReplaceGroup(-1206902608);
                HudEditorOverlayUi.renderSectionPrimary(hudPanelEntry, composer, HudPanelEntry.STABILITY_FLAGS | 14 & index2 >> 3);
                composer.endReplaceGroup();
                if (ComposerKt.isTraceInProgress()) {
                    ComposerKt.traceEventEnd();
                }
            } else {
                composer.skipToGroupEnd();
            }
        }

        @Override
        public Object invoke(Object obj, Object obj2, Object obj3, Object obj4) {
            this.renderSection((LazyItemScope) obj, ((Number) obj2).intValue(), (Composer) obj3, ((Number) obj4).intValue());
            return Unit.INSTANCE;
        }
    }

    public static final class PrimaryActionEntry implements Function1 {

        public final Function1 transformCallback;

        public final List items;

        public PrimaryActionEntry(Function1 transformCallback2, List items2) {
            this.transformCallback = transformCallback2;
            this.items = items2;
        }

        public final Object getCount(int idx) {
            return this.transformCallback.invoke(this.items.get(idx));
        }

        @Override
        public Object invoke(Object obj) {
            return this.getCount(((Number) obj).intValue());
        }
    }

    public static final class Holder implements Function1 {

        public static final HudEditorOverlayUi.Holder INSTANCE = new HudEditorOverlayUi.Holder();

        public final Void resolveVoid(Object obj) {
            return null;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveVoid(obj);
        }
    }


    public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final FocusManager focusManager;

        public AsyncTask(FocusManager focusManager2, Continuation continuation) {
            super(2, continuation);
            this.focusManager = focusManager2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    ComposeUiReflectBridge.FocusManager_clearFocus$default(this.focusManager, false, 1, null);
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new HudEditorOverlayUi.AsyncTask(this.focusManager, continuation);
        }

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((HudEditorOverlayUi.AsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    public static enum VisibilityState {
       Shown,
       Mixed,
       Hidden;

       public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

    }
}
