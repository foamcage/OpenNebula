package zip.nebula.client.feature.farming.route;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.foundation.ImageKt;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.Horizontal;
import androidx.compose.foundation.layout.Arrangement.HorizontalOrVertical;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.FlowLayoutKt;
import androidx.compose.foundation.layout.FlowRowScope;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableInferredTarget;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Vertical;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.Modifier.Companion;
import androidx.compose.ui.draw.AlphaKt;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.graphics.FilterQuality;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.font.FontWeight;
import androidx.compose.ui.text.style.LineHeightStyle;
import androidx.compose.ui.text.style.LineHeightStyle.Trim;
import androidx.compose.ui.unit.IntRect;
import androidx.compose.ui.unit.LayoutDirection;
import androidx.compose.ui.unit.TextUnitKt;
import androidx.compose.ui.window.Popup_skikoKt;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import kotlinx.coroutines.CoroutineScope;
import zip.nebula.client.ui.compose.adapter.PopupPositionProviderAdapter;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.ui.hud.layout.HudLayoutRegistry;
import zip.nebula.client.ui.hud.layout.HudResizeLayout;
import zip.nebula.client.ui.hud.core.MacroHudComponents;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.ButtonStyleVariant;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.feature.farming.FarmingRouteStore;
import zip.nebula.client.feature.farming.macro.FarmingInput;
import zip.nebula.client.feature.farming.macro.SkyblockCropType;
public final class FarmRouteEditorView {

    public static final float RATIO;

    public static final FarmSetup farmSetup;

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSection(Composer primaryComposer, int changed) {
        primaryComposer = primaryComposer.startRestartGroup(710765409);
        if (primaryComposer.shouldExecute(changed != 0, changed & 1)) {
            HudLayoutRegistry.INSTANCE.getTimestamp();
            CompositionLocal local_hud_edit_mode = HudComposeLocals.getLOCAL_HUD_EDIT_MODE();
            boolean enabled = false;
            Object entry = primaryComposer.consume(local_hud_edit_mode);
            boolean matched = (Boolean) entry;
            FarmSetup primaryFarmSetup;
            if (matched) {
                primaryFarmSetup = farmSetup;
            } else {
                primaryFarmSetup = FarmEditorFeature.INSTANCE.getFarmSetup();
                if (primaryFarmSetup == null) {
                    ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
                    if (scopeUpdateScope != null) {
                        scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> FarmRouteEditorView.composeContent(changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
                    }
                    return;
                }
            }
            FarmSetup secondaryFarmSetup = primaryFarmSetup;
            FarmEditorFeature.Node node = matched ? FarmEditorFeature.Node.AppendEntry.INSTANCE : FarmEditorFeature.INSTANCE.getUiStateFallback();
            FarmEditorFeature.Guide guide = FarmEditorFeature.INSTANCE.resolveGuideForFarmSetup(secondaryFarmSetup);
            enabled = !matched && FarmEditorFeature.INSTANCE.isReadyPrimary();
            final boolean primaryEnabled = enabled;
            HudResizeLayout.hudResizeContainer(null, null, ComposableLambdaKt.rememberComposableLambda(-438088503, true, ((kotlin.jvm.functions.Function3) (boxScope, composer, number) -> FarmRouteEditorView.composeContentPrimary(matched, secondaryFarmSetup, primaryEnabled, guide, node, (androidx.compose.foundation.layout.BoxScope) boxScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), primaryComposer, 54), primaryComposer, 384, 3);
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope recomposeScope = primaryComposer.endRestartGroup();
        if (recomposeScope != null) {
            recomposeScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> FarmRouteEditorView.composeContentPrimary(changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSection(FarmSetup primaryFarmSetup, String label, boolean enabled, Function0 action, Composer primaryComposer, int changed) {
        primaryComposer = primaryComposer.startRestartGroup(1929061688);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (((changed & 8) == 0 ? primaryComposer.changed(primaryFarmSetup) : primaryComposer.changedInstance(primaryFarmSetup)) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= primaryComposer.changed(label) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            index |= primaryComposer.changed(enabled) ? 256 : 128;
        }
        if ((changed & 3072) == 0) {
            index |= primaryComposer.changedInstance(action) ? 2048 : 1024;
        }
        if (primaryComposer.shouldExecute((index & 1171) != 1170, index & 1)) {
            CompositionLocal composition_local = MacroHudComponents.getCOMPOSITION_LOCAL();
            byte sizeDp = 0;
            Object entry = primaryComposer.consume(composition_local);
            long color = ComposeGraphics.colorUnbox((Color) entry);
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            sizeDp = 4;
            Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            short mask = 432;
            Modifier Companion = Modifier.Companion;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, primaryComposer, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(primaryComposer, measurePolicy, Companion);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            renderSectionSecondary(enabled ? "Back to the editor" : "Switch farm, create or delete one", ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), ComposableLambdaKt.rememberComposableLambda(486606054, true, ((kotlin.jvm.functions.Function2) (composer, number) -> FarmRouteEditorView.composeContentAlt(enabled, action, primaryFarmSetup, label, color, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), primaryComposer, 54), primaryComposer, 384, 0);
            renderSectionSecondary("Undo the last change", null, FarmEditorToolbarView.INSTANCE.getFunction(), primaryComposer, 390, 2);
            renderSectionSecondary("Close the editor", null, FarmEditorToolbarView.INSTANCE.getFunctionPrimary(), primaryComposer, 390, 2);
            primaryComposer.endNode();
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> FarmRouteEditorView.composeContentExtra(primaryFarmSetup, label, enabled, action, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionAlt(FarmSetup primaryFarmSetup, List list, String label, Function0 action, Composer primaryComposer, int changed) {
        primaryComposer = primaryComposer.startRestartGroup(-59038013);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (((changed & 8) == 0 ? primaryComposer.changed(primaryFarmSetup) : primaryComposer.changedInstance(primaryFarmSetup)) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= ((changed & 64) == 0 ? primaryComposer.changed(list) : primaryComposer.changedInstance(list)) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            index |= primaryComposer.changed(label) ? 256 : 128;
        }
        if ((changed & 3072) == 0) {
            index |= primaryComposer.changedInstance(action) ? 2048 : 1024;
        }
        if (primaryComposer.shouldExecute((index & 1171) != 1170, index & 1)) {
            MutableState state = ComposeStateUtils.rememberMutableState(primaryComposer, null);
            androidx.compose.foundation.layout.Arrangement.Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp(2.0F));
            Modifier Companion = Modifier.Companion;
            androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(vertical, start, primaryComposer, 6);
            ComposeLayoutHelpers.beginLayoutNode(primaryComposer, measurePolicy, Companion);
            Composer secondaryComposer = primaryComposer;
            MacroHudComponents.renderSectionAlt("Farms", ComposeLayout.paddingLTRB(Modifier.Companion, 0.0F, 0.0F, 0.0F, ComposeUnits.dp(4.0F), 7), primaryComposer, 54, 0);
            primaryComposer.startReplaceGroup(565352800);
            for (Object item : list) {
                FarmSetup secondaryFarmSetup = (FarmSetup) item;
                boolean matched = Objects.equals(secondaryFarmSetup.getName(), primaryFarmSetup.getName());
                boolean hasChanged = primaryComposer.changedInstance(secondaryFarmSetup) | (index & 7168) == 2048;
                Function0 onSelectFarm = ComposeStateUtils.remember(secondaryComposer, hasChanged,
                        () -> (Function0) () -> FarmRouteEditorView.onFarmSetup(secondaryFarmSetup, action));
                renderSectionAlt(matched, onSelectFarm, ComposableLambdaKt.rememberComposableLambda(1755343870, true, ((kotlin.jvm.functions.Function3) (rowScope, composer, number) -> FarmRouteEditorView.composeContentAlt(secondaryFarmSetup, matched, label, action, state, (androidx.compose.foundation.layout.RowScope) rowScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), secondaryComposer, 54), secondaryComposer, 384);
            }
            secondaryComposer.endReplaceGroup();
            boolean newFarmChanged = (index & 7168) == 2048;
            Function0 primaryAction = ComposeStateUtils.remember(secondaryComposer, newFarmChanged,
                    () -> (Function0) () -> FarmRouteEditorView.onFunction(action));
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            NebulaUiPrimitives.renderSection("New farm", primaryAction, ComposeLayout.paddingLTRB(modifier, 0.0F, ComposeUnits.dp(4.0F), 0.0F, 0.0F, 13), "plus", ButtonStyleVariant.Ghost, false, secondaryComposer, 28038, 32);
            primaryComposer.endNode();
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> FarmRouteEditorView.composeContentSecondary(primaryFarmSetup, list, label, action, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionPrimary(Composer primaryComposer, int changed) {
        primaryComposer = primaryComposer.startRestartGroup(1628849885);
        if (primaryComposer.shouldExecute(changed != 0, changed & 1)) {
            int count = FarmEditorFeature.INSTANCE.getUiStateActive().size();
            androidx.compose.foundation.layout.Arrangement.Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp(8.0F));
            byte sizeDp = 48;
            Modifier Companion = Modifier.Companion;
            androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(vertical, start, primaryComposer, 14 & sizeDp >> 3 | 112 & sizeDp >> 3);
            ComposeLayoutHelpers.beginLayoutNode(primaryComposer, measurePolicy, Companion);
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long sp = TextUnitKt.getSp(12);
            long fontSizeSp = TextUnitKt.getSp(16);
            long color = ThemeColors.INSTANCE.hudTextSecondary(primaryComposer, 6);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk("Walk to where the copy should start. The ghost follows you, with node 1 under your feet.", null, color, null, sp, null, null, null, 0L, null, null, fontSizeSp, 0, false, 0, 0, null, body_style, primaryComposer, 24582, 48, 129002);
            if (count > 0) {
                primaryComposer.startReplaceGroup(278105497);
                Vertical centerVertically = Alignment.Companion.getCenterVertically();
                Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp(6.0F));
                short mask = 432;
                Modifier modifier = Modifier.Companion;
                MeasurePolicy rowMeasurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, primaryComposer, 14 & mask >> 3 | 112 & mask >> 3);
                ComposeLayoutHelpers.beginLayoutNode(primaryComposer, rowMeasurePolicy, modifier);
                Painter painter = ComposeImageResources.rememberIconPainter("alert-triangle", primaryComposer, 6);
                long primaryColor = ColorKt.Color(4293240139L);
                Modifier primaryModifier = Modifier.Companion;
                Modifier primarySizeDp = ComposeLayout.size(primaryModifier, ComposeUnits.dp(13.0F));
                ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, null, primarySizeDp, primaryColor, primaryComposer, 3504 | Painter.$stable, 0);
                String label = count + " " + (count == 1 ? "node lands" : "nodes land") + " where you can't stand.";
                TextStyle primaryBody_style = NebulaTypography.INSTANCE.getBODY_STYLE();
                long primaryFontSizeSp = TextUnitKt.getSp(11);
                long secondaryColor = ColorKt.Color(4293240139L);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(label, null, secondaryColor, null, primaryFontSizeSp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, primaryBody_style, primaryComposer, 24960, 0, 131050);
                primaryComposer.endNode();
                primaryComposer.endReplaceGroup();
            } else {
                primaryComposer.startReplaceGroup(278618671);
                primaryComposer.endReplaceGroup();
            }
            byte secondarySizeDp = 6;
            Horizontal activeSizeDp = ComposeLayout.spacedBy(ComposeUnits.dp((float) secondarySizeDp));
            byte currentSizeDp = 48;
            Modifier secondaryModifier = Modifier.Companion;
            Vertical top = Alignment.Companion.getTop();
            MeasurePolicy primaryRowMeasurePolicy = RowKt.rowMeasurePolicy(activeSizeDp, top, primaryComposer, 14 & currentSizeDp >> 3 | 112 & currentSizeDp >> 3);
            int index = 112 & currentSizeDp << 3;
            int primaryCount = 896 & index << 6;
            ComposeLayoutHelpers.beginLayoutNode(primaryComposer, primaryRowMeasurePolicy, secondaryModifier);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            renderSectionSecondary("Mirror the copy left to right as you look at it. Yaw and A/D follow.", ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), FarmEditorToolbarView.INSTANCE.getFunctionSecondary(), primaryComposer, 390, 0);
            renderSectionSecondary("Mirror the copy front to back as you look at it. Yaw and A/D follow.", ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), FarmEditorToolbarView.INSTANCE.getFunctionFallback(), primaryComposer, 390, 0);
            primaryComposer.endNode();
            secondarySizeDp = 6;
            Horizontal targetSizeDp = ComposeLayout.spacedBy(ComposeUnits.dp((float) secondarySizeDp));
            currentSizeDp = 48;
            Modifier activeModifier = Modifier.Companion;
            Vertical primaryTop = Alignment.Companion.getTop();
            primaryRowMeasurePolicy = RowKt.rowMeasurePolicy(targetSizeDp, primaryTop, primaryComposer, 14 & currentSizeDp >> 3 | 112 & currentSizeDp >> 3);
            index = 112 & currentSizeDp << 3;
            primaryCount = 896 & index << 6;
            ComposeLayoutHelpers.beginLayoutNode(primaryComposer, primaryRowMeasurePolicy, activeModifier);
            rowScope = RowScopeInstance.INSTANCE;
            String text = "Place copy here";
            Object remembered = ComposeStateUtils.remember(primaryComposer, () -> (Function0) (() -> { FarmEditorFeature.INSTANCE.updateStateFallback(); return kotlin.Unit.INSTANCE; }));
            NebulaUiPrimitives.renderSection(text, (Function0) remembered, ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), "check", ButtonStyleVariant.Primary, false, primaryComposer, 27654, 32);
            text = "Cancel";
            remembered = ComposeStateUtils.remember(primaryComposer, () -> (Function0) (() -> { FarmEditorFeature.INSTANCE.updateStateNext(); return kotlin.Unit.INSTANCE; }));
            NebulaUiPrimitives.renderSection(text, (Function0) remembered, null, "x", ButtonStyleVariant.Ghost, false, primaryComposer, 27654, 36);
            primaryComposer.endNode();
            primaryComposer.endNode();
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> FarmRouteEditorView.composeContentSecondary(changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSection(List list, Composer composer, int changed) {
        FarmRouteEditorViewSections.renderSection(list, composer, changed);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionAlt(FarmSetup primaryFarmSetup, Composer primaryComposer, int changed) {
        primaryComposer = primaryComposer.startRestartGroup(-182716835);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (((changed & 8) == 0 ? primaryComposer.changed(primaryFarmSetup) : primaryComposer.changedInstance(primaryFarmSetup)) ? 4 : 2);
        }
        if (primaryComposer.shouldExecute((index & 3) != 2, index & 1)) {
            MutableState state = ComposeStateUtils.rememberMutableState(primaryComposer, null);
            androidx.compose.foundation.layout.Arrangement.Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp(6.0F));
            Modifier Companion = Modifier.Companion;
            androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(vertical, start, primaryComposer, 6);
            ComposeLayoutHelpers.beginLayoutNode(primaryComposer, measurePolicy, Companion);
            Modifier sizeDp = ComposeLayout.height(Modifier.Companion, ComposeUnits.dp(18.0F));
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp(6.0F));
            Horizontal horizontal = horizontalOrVertical;
            MeasurePolicy rowMeasurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, primaryComposer, 54);
            ComposeLayoutHelpers.beginLayoutNode(primaryComposer, rowMeasurePolicy, sizeDp);
            MacroHudComponents.renderSectionAlt("Crop", null, primaryComposer, 6, 2);
            SkyblockCropType activeCrop = computeSkyblockCropType(state);
            if (activeCrop == null) {
                activeCrop = primaryFarmSetup.getFarmType();
            }
            String text = activeCrop != null && activeCrop.getLabel() != null ? activeCrop.getLabel() : "Not set";
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long sp = TextUnitKt.getSp(11);
            long colorValue;
            if (computeSkyblockCropType(state) == null && primaryFarmSetup.getFarmType() == null) {
                primaryComposer.startReplaceGroup(-1414534508);
                primaryComposer.endReplaceGroup();
                colorValue = ColorKt.Color(4293240139L);
            } else {
                primaryComposer.startReplaceGroup(-1414535151);
                long color = ThemeColors.INSTANCE.hudTextPrimary(primaryComposer, 6);
                primaryComposer.endReplaceGroup();
                colorValue = color;
            }
            long primaryColorValue = colorValue;
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text, null, primaryColorValue, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_medium_style, primaryComposer, 24576, 0, 131050);
            if (FarmEditorFeature.INSTANCE.isUiStateExtra() && computeSkyblockCropType(state) == null && primaryFarmSetup.getFarmType() != null) {
                primaryComposer.startReplaceGroup(-1414530669);
                CompositionLocal composition_local = MacroHudComponents.getCOMPOSITION_LOCAL();
                Object entry = primaryComposer.consume(composition_local);
                NebulaUiPrimitives.renderSection("From tool", ComposeGraphics.colorUnbox((Color) entry), null, primaryComposer, 6, 4);
                primaryComposer.endReplaceGroup();
            } else {
                primaryComposer.startReplaceGroup(-900731649);
                primaryComposer.endReplaceGroup();
            }
            primaryComposer.endNode();
            Horizontal primarySizeDp = ComposeLayout.spacedBy(ComposeUnits.dp(4.0F));
            FlowLayoutKt.FlowRow(null, primarySizeDp, ComposeLayout.spacedBy(ComposeUnits.dp(4.0F)), null, 0, 0, (((kotlin.jvm.functions.Function3) ComposableLambdaKt.rememberComposableLambda(1593258402, true, ((kotlin.jvm.functions.Function3) (flowRowScope, composer, number) -> FarmRouteEditorView.composeContent(primaryFarmSetup, state, (androidx.compose.foundation.layout.FlowRowScope) flowRowScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), primaryComposer, 54))), primaryComposer, 1573296, 57);
            primaryComposer.endNode();
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> FarmRouteEditorView.composeContentExtra(primaryFarmSetup, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionExtra(SkyblockCropType skyblockCropType, boolean enabled, Function1 callback, Function0 action, Composer primaryComposer, int changed) {
        primaryComposer = primaryComposer.startRestartGroup(1357810724);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (primaryComposer.changed(skyblockCropType.ordinal()) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= primaryComposer.changed(enabled) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            index |= primaryComposer.changedInstance(callback) ? 256 : 128;
        }
        if ((changed & 3072) == 0) {
            index |= primaryComposer.changedInstance(action) ? 2048 : 1024;
        }
        if (primaryComposer.shouldExecute((index & 1171) != 1170, index & 1)) {
            MutableInteractionSource interactionSource = ComposeStateUtils.remember(primaryComposer, InteractionSourceKt::MutableInteractionSource);
            androidx.compose.runtime.State state = HoverInteractionKt.collectIsHoveredAsState(interactionSource, primaryComposer, 6);
            boolean matched = (index & 896) == 256 | primaryComposer.changed(state);
            Function2 hoverEffect = ComposeStateUtils.remember(primaryComposer, matched, () -> new FarmRouteEditorView.FunctionTask(callback, state, null));
            EffectsKt.LaunchedEffect(matchesSnakeMessage(state), hoverEffect, primaryComposer, 0);
            long primaryColor = ComposeGraphics.colorUnbox((Color) primaryComposer.consume(MacroHudComponents.getCOMPOSITION_LOCAL()));
            RoundedCornerShape tileShape = ComposeGraphics.roundedCornerShape(ComposeUnits.dp(6.0F));
            long colorValue;
            if (enabled) {
                primaryComposer.startReplaceGroup(-813937545);
                primaryComposer.endReplaceGroup();
                colorValue = ComposeGraphics.colorWithAlpha(primaryColor, 0.22F);
            } else if (matchesSnakeMessage(state)) {
                primaryComposer.startReplaceGroup(-813935466);
                long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(primaryComposer, 6), 0.1F);
                primaryComposer.endReplaceGroup();
                colorValue = color;
            } else {
                primaryComposer.startReplaceGroup(-813933577);
                long secondaryColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(primaryComposer, 6), 0.04F);
                primaryComposer.endReplaceGroup();
                colorValue = secondaryColor;
            }
            androidx.compose.runtime.State animatedColorState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(colorValue, null, null, null, primaryComposer, 0, 14);
            Modifier tileBase = ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(26.0F)), tileShape), computeTimestamp(animatedColorState), null, 2);
            Modifier tileModifier = ComposeInteraction.pointerHoverIcon(ComposeInteraction.clickable(ComposeGraphics.border(tileBase, ComposeUnits.dp(1.0F), enabled ? primaryColor : ComposeGraphics.colorTransparent(), tileShape), interactionSource, null, false, null, null, action, 28), PointerIcon.Companion.getHand(), false, 2);
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false);
            ComposeLayoutHelpers.beginLayoutNode(primaryComposer, measurePolicy, tileModifier);
            renderSectionAlt(skyblockCropType, ComposeUnits.dp(18.0F), primaryComposer, 48 | 14 & index);
            primaryComposer.endNode();
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> FarmRouteEditorView.composeContentEntry(skyblockCropType, enabled, callback, action, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSection(FarmSetup primaryFarmSetup, Rotation rotation, Composer composer, int changed) {
        FarmRouteEditorViewSections.renderSection(primaryFarmSetup, rotation, composer, changed);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSection(String label, float dimension, Function1 callback, boolean enabled, Modifier modifier, Composer primaryComposer, int changed, int defaultFlags) {
        primaryComposer = primaryComposer.startRestartGroup(-1640966938);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (primaryComposer.changed(label) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= primaryComposer.changed(dimension) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            index |= primaryComposer.changedInstance(callback) ? 256 : 128;
        }
        if ((changed & 3072) == 0) {
            index |= primaryComposer.changed(enabled) ? 2048 : 1024;
        }
        if ((defaultFlags & 16) != 0) {
            index |= 24576;
        } else if ((changed & 24576) == 0) {
            index |= primaryComposer.changed(modifier) ? 16384 : 8192;
        }
        if (primaryComposer.shouldExecute((index & 9363) != 9362, index & 1)) {
            if ((defaultFlags & 16) != 0) {
                modifier = Modifier.Companion;
            }
            RoundedCornerShape roundedCornerShape = ComposeGraphics.roundedCornerShape(ComposeUnits.dp(6.0F));
            LineHeightStyle lineHeightStyle = KotlinReflectBridge.newSynthetic(LineHeightStyle.class, "(FILkotlin/jvm/internal/DefaultConstructorMarker;)V", ComposeTextUnitReflectBridge.LineHeightStyle$Alignment$Companion_getCenter_PIaL0Z0(androidx.compose.ui.text.style.LineHeightStyle.Alignment.Companion), ComposeTextUnitReflectBridge.LineHeightStyle$Trim$Companion_getBoth_EVpEnUU(Trim.Companion), ((Number)(null)).intValue());
            String text = "Locked to node 1's rotation";
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp = 36;
            Modifier primaryColor = ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.height(modifier, ComposeUnits.dp((float) sizeDp)), roundedCornerShape), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(primaryComposer, 6), 0.04F), null, 2);
            sizeDp = 1;
            primaryColor = ComposeGraphics.border(primaryColor, ComposeUnits.dp((float) sizeDp), ThemeColors.INSTANCE.divider(primaryComposer, 6), roundedCornerShape);
            sizeDp = 2;
            Modifier primarySizeDp = ComposeLayout.paddingHVDefault(primaryColor, ComposeUnits.dp((float) sizeDp), 0.0F, 2);
            short mask = 384;
            Horizontal start = Arrangement.INSTANCE.getStart();
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(start, centerVertically, primaryComposer, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(primaryComposer, measurePolicy, primarySizeDp);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            renderSectionSecondary(enabled ? "Turn to the previous " + label.toLowerCase(Locale.ROOT) + " preset" : text, null, ComposableLambdaKt.rememberComposableLambda(-388498312, true, ((kotlin.jvm.functions.Function2) (composer, number) -> FarmRouteEditorView.composeContentExtra(label, callback, enabled, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), primaryComposer, 54), primaryComposer, 384, 2);
            androidx.compose.ui.Alignment.Horizontal centerHorizontally = Alignment.Companion.getCenterHorizontally();
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp(3.0F));
            Modifier primaryModifier = AlphaKt.alpha(ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), enabled ? 1.0F : 0.45F);
            androidx.compose.foundation.layout.Arrangement.Vertical vertical = horizontalOrVertical;
            short primaryMask = 432;
            MeasurePolicy columnMeasurePolicy = ColumnKt.columnMeasurePolicy(vertical, centerHorizontally, primaryComposer, 14 & primaryMask >> 3 | 112 & primaryMask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(primaryComposer, columnMeasurePolicy, primaryModifier);
            String primaryText = label.toUpperCase(Locale.ROOT);
            TextStyle textStyle = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(NebulaTypography.INSTANCE.getBODY_STYLE(), 0L, 0L, null, null, null, null, null, 0L, null, null, null, 0L, null, null, null, 0, 0, 0L, null, null, lineHeightStyle, 0, 0, null, 15728639, null);
            long sp = TextUnitKt.getSp(9);
            long fontSizeSp = TextUnitKt.getSp(9);
            FontWeight bold = FontWeight.Companion.getBold();
            long primaryFontSizeSp = TextUnitKt.getSp(0.5);
            long color = ThemeColors.INSTANCE.hudTextMuted(primaryComposer, 6);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(primaryText, null, color, null, sp, null, bold, null, primaryFontSizeSp, null, null, fontSizeSp, 0, false, 1, 0, null, textStyle, primaryComposer, 102260736, 24624, 112298);
            String secondaryText = "%.1f";
            Object[] objs = new Object[] { (float) MathKt.roundToInt(dimension * (float) 10) / 10.0F };
            primaryText = String.format(secondaryText, objs);
            textStyle = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(NebulaTypography.INSTANCE.getMONO_STYLE(), 0L, 0L, null, null, null, null, null, 0L, null, null, null, 0L, null, null, null, 0, 0, 0L, null, null, lineHeightStyle, 0, 0, null, 15728639, null);
            sp = TextUnitKt.getSp(12);
            fontSizeSp = TextUnitKt.getSp(12);
            long secondaryColor = ThemeColors.INSTANCE.hudTextPrimary(primaryComposer, 6);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(primaryText, null, secondaryColor, null, sp, null, null, null, 0L, null, null, fontSizeSp, 0, false, 1, 0, null, textStyle, primaryComposer, 24576, 24624, 112618);
            primaryComposer.endNode();
            renderSectionSecondary(enabled ? "Turn to the next " + label.toLowerCase(Locale.ROOT) + " preset" : text, null, ComposableLambdaKt.rememberComposableLambda(-372526161, true, ((kotlin.jvm.functions.Function2) (composer, number) -> FarmRouteEditorView.composeContentPrimary(label, callback, enabled, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), primaryComposer, 54), primaryComposer, 384, 2);
            primaryComposer.endNode();
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier secondaryModifier = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> FarmRouteEditorView.composeContent(label, dimension, callback, enabled, secondaryModifier, changed, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static final String resolveLabelForRatio(float dimension) {
        String label;
        if (dimension % 1.0F == 0.0F) {
            label = String.valueOf((int) dimension);
        } else {
            String text = "%.1f";
            Object[] objs = new Object[] { dimension };
            label = String.format(text, objs);
        }
        return label;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionExtra(FarmEditorFeature.Node node, Composer composer, int changed) {
        FarmRouteEditorViewSections.renderSectionExtra(node, composer, changed);
    }

    static final void processFarmingInput(FarmingInput farmingInput) {
        FarmEditorFeature.INSTANCE.applyFarmingInput(farmingInput);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSection(String label, boolean enabled, float dimension, Function0 action, Composer composer, int changed, int defaultFlags) {
        FarmRouteEditorViewSections.renderSection(label, enabled, dimension, action, composer, changed, defaultFlags);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionPrimary(FarmEditorFeature.Node node, Composer primaryComposer, int changed) {
        primaryComposer = primaryComposer.startRestartGroup(-1209445193);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (((changed & 8) == 0 ? primaryComposer.changed(node) : primaryComposer.changedInstance(node)) ? 4 : 2);
        }
        if (primaryComposer.shouldExecute((index & 3) != 2, index & 1)) {
            String label = node instanceof FarmEditorFeature.Node.NodePrimary ? "You're on node " + (((FarmEditorFeature.Node.NodePrimary) node).getIndex() + 1) + ". You can change its keys and press Update, or delete it." : (node instanceof FarmEditorFeature.Node.Lane ? "You're between nodes " + (((FarmEditorFeature.Node.Lane) node).getAfter() + 1) + " and " + (((FarmEditorFeature.Node.Lane) node).getAfter() + 2) + ". Add a corner here if a turn is missing." : (Objects.equals(node, FarmEditorFeature.Node.CloseLoopEntry.INSTANCE) ? "You're on the start. Close the loop if the farm ends here without warping." : null));
            if (label == null) {
                ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
                if (scopeUpdateScope != null) {
                    scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> FarmRouteEditorView.composeContentPrimary(node, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
                }
                return;
            }
            String text = label;
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp = 0;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp(8.0F));
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            sizeDp = 8;
            Modifier primaryColor = ComposeGraphics.backgroundDefault(ClipKt.clip(modifier, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp))), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(primaryComposer, 6), 0.05F), null, 2);
            sizeDp = 10;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            sizeDp = 8;
            Modifier primarySizeDp = ComposeLayout.paddingHV(primaryColor, dpSize, ComposeUnits.dp((float) sizeDp));
            Horizontal horizontal = horizontalOrVertical;
            short mask = 432;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, primaryComposer, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(primaryComposer, measurePolicy, primarySizeDp);
            Painter painter = ComposeImageResources.rememberIconPainter("crosshair", primaryComposer, 6);
            CompositionLocal composition_local = MacroHudComponents.getCOMPOSITION_LOCAL();
            Object entry = primaryComposer.consume(composition_local);
            long secondaryColor = ComposeGraphics.colorUnbox((Color) entry);
            Modifier Companion = Modifier.Companion;
            Modifier secondarySizeDp = ComposeLayout.size(Companion, ComposeUnits.dp(13.0F));
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, null, secondarySizeDp, secondaryColor, primaryComposer, 432 | Painter.$stable, 0);
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            secondaryColor = TextUnitKt.getSp(11);
            long sp = TextUnitKt.getSp(14);
            long color = ThemeColors.INSTANCE.hudTextSecondary(primaryComposer, 6);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text, null, color, null, secondaryColor, null, null, null, 0L, null, null, sp, 0, false, 0, 0, null, body_style, primaryComposer, 24576, 48, 129002);
            primaryComposer.endNode();
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope recomposeScope = primaryComposer.endRestartGroup();
        if (recomposeScope != null) {
            recomposeScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> FarmRouteEditorView.composeContentSecondaryAlt(node, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSection(FarmSetup primaryFarmSetup, FarmEditorFeature.Node node, boolean enabled, Composer composer, int changed) {
        FarmRouteEditorViewSections.renderSection(primaryFarmSetup, node, enabled, composer, changed);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionSecondary(Composer primaryComposer, int changed) {
        primaryComposer = primaryComposer.startRestartGroup(-2126198328);
        if (primaryComposer.shouldExecute(changed != 0, changed & 1)) {
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp(6.0F));
            short mask = 432;
            Modifier Companion = Modifier.Companion;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, primaryComposer, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(primaryComposer, measurePolicy, Companion);
            Painter painter = ComposeImageResources.rememberIconPainter("keyboard", primaryComposer, 6);
            long color = ThemeColors.INSTANCE.hudTextMuted(primaryComposer, 6);
            Modifier modifier = Modifier.Companion;
            Modifier sizeDp = ComposeLayout.size(modifier, ComposeUnits.dp(13.0F));
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, null, sizeDp, color, primaryComposer, 432 | Painter.$stable, 0);
            String label = "Press " + FarmEditorFeature.INSTANCE.getLabel() + " to open the chat and use this panel.";
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long sp = TextUnitKt.getSp(11);
            long primaryColor = ThemeColors.INSTANCE.hudTextMuted(primaryComposer, 6);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(label, null, primaryColor, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style, primaryComposer, 24576, 0, 131050);
            primaryComposer.endNode();
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> FarmRouteEditorView.composeContentFallback(changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableInferredTarget(scheme = "[androidx.compose.ui.UiComposable[androidx.compose.ui.UiComposable]]")
    static final void renderSectionAlt(boolean enabled, Function0 action, Function3 content, Composer primaryComposer, int changed) {
        primaryComposer = primaryComposer.startRestartGroup(-89523541);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (primaryComposer.changed(enabled) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= primaryComposer.changedInstance(action) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            index |= primaryComposer.changedInstance(content) ? 256 : 128;
        }
        if (primaryComposer.shouldExecute((index & 147) != 146, index & 1)) {
            MutableInteractionSource interactionSource = ComposeStateUtils.remember(primaryComposer, InteractionSourceKt::MutableInteractionSource);
            androidx.compose.runtime.State state = HoverInteractionKt.collectIsHoveredAsState(interactionSource, primaryComposer, 6);
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp(8.0F));
            Modifier rowBase = ClipKt.clip(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeGraphics.roundedCornerShape(ComposeUnits.dp(7.0F)));
            long colorValue;
            if (enabled) {
                primaryComposer.startReplaceGroup(-132759106);
                long color = ComposeGraphics.colorWithAlpha(ComposeGraphics.colorUnbox((Color) primaryComposer.consume(MacroHudComponents.getCOMPOSITION_LOCAL())), 0.14F);
                primaryComposer.endReplaceGroup();
                colorValue = color;
            } else if (matchesSnakeMessageSecondary(state)) {
                primaryComposer.startReplaceGroup(-132756770);
                long primaryColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(primaryComposer, 6), 0.08F);
                primaryComposer.endReplaceGroup();
                colorValue = primaryColor;
            } else {
                primaryComposer.startReplaceGroup(-132755050);
                primaryComposer.endReplaceGroup();
                colorValue = ComposeGraphics.colorTransparent();
            }
            Modifier rowClickable = ComposeInteraction.pointerHoverIcon(ComposeInteraction.clickable(ComposeGraphics.backgroundDefault(rowBase, colorValue, null, 2), interactionSource, null, false, null, null, action, 28), PointerIcon.Companion.getHand(), false, 2);
            Modifier modifier = ComposeLayout.paddingHV(rowClickable, ComposeUnits.dp(8.0F), ComposeUnits.dp(4.0F));
            Horizontal horizontal = horizontalOrVertical;
            int count = 432 | 7168 & index << 3;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, primaryComposer, 14 & count >> 3 | 112 & count >> 3);
            ComposeLayoutHelpers.beginLayoutNode(primaryComposer, measurePolicy, modifier);
            content.invoke(RowScopeInstance.INSTANCE, primaryComposer, 6 | 112 & count >> 6);
            primaryComposer.endNode();
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> FarmRouteEditorView.composeContentAlt(enabled, action, content, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionAlt(SkyblockCropType skyblockCropType, float dimension, Composer primaryComposer, int changed) {
        primaryComposer = primaryComposer.startRestartGroup(2013928422);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (primaryComposer.changed(skyblockCropType == null ? -1 : skyblockCropType.ordinal()) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= primaryComposer.changed(dimension) ? 32 : 16;
        }
        if (primaryComposer.shouldExecute((index & 19) != 18, index & 1)) {
            String iconPath = skyblockCropType != null && skyblockCropType.getLabelPrimary() != null
                    ? skyblockCropType.getLabelPrimary()
                    : "golden_hoe.png";
            Painter painter = ComposeImageResources.rememberImagePainter(iconPath, ComposeGraphicsReflectBridge.FilterQuality$Companion_getNone_f_v9h1I(FilterQuality.Companion), primaryComposer, 0, 0);
            String text = skyblockCropType != null ? skyblockCropType.getLabel() : null;
            Modifier modifier = ComposeLayout.size(Modifier.Companion, dimension);
            ImageKt.Image(painter, text, ClipKt.clip(modifier, ComposeGraphics.roundedCornerShape(ComposeUnits.dp(3.0F))), null, null, 0.0F, null, primaryComposer, Painter.$stable, 120);
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> FarmRouteEditorView.composeContentSecondary(skyblockCropType, dimension, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableInferredTarget(scheme = "[androidx.compose.ui.UiComposable[androidx.compose.ui.UiComposable]]")
    static final void renderSectionSecondary(String label, Modifier modifier, Function2 block, Composer primaryComposer, int changed, int defaultFlags) {
        primaryComposer = primaryComposer.startRestartGroup(839997805);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (primaryComposer.changed(label) ? 4 : 2);
        }
        if ((defaultFlags & 2) != 0) {
            index |= 48;
        } else if ((changed & 48) == 0) {
            index |= primaryComposer.changed(modifier) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            index |= primaryComposer.changedInstance(block) ? 256 : 128;
        }
        if (primaryComposer.shouldExecute((index & 147) != 146, index & 1)) {
            if ((defaultFlags & 2) != 0) {
                modifier = Modifier.Companion;
            }
            Object remembered = ComposeStateUtils.remember(primaryComposer, () -> InteractionSourceKt.MutableInteractionSource());
            MutableInteractionSource interactionSource = (MutableInteractionSource) remembered;
            androidx.compose.runtime.State state = HoverInteractionKt.collectIsHoveredAsState(interactionSource, primaryComposer, 6);
            Modifier primaryModifier = ComposeInteraction.hoverable(modifier, interactionSource, false, 2);
            Alignment topStart = Alignment.Companion.getTopStart();
            boolean enabled = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, enabled);
            ComposeLayoutHelpers.beginLayoutNode(primaryComposer, measurePolicy, primaryModifier);
            block.invoke(primaryComposer, 14 & index >> 6);
            if (matchesSnakeMessageFallback(state) && FarmEditorFeature.INSTANCE.isReadyPrimary()) {
                primaryComposer.startReplaceGroup(30341774);
                Popup_skikoKt.Popup(FarmRouteEditorView.FarmPopupPositioner.INSTANCE, null, null, (((kotlin.jvm.functions.Function2) ComposableLambdaKt.rememberComposableLambda(1915879182, true, ((kotlin.jvm.functions.Function2) (composer, number) -> FarmRouteEditorView.composeContentExtra(label, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), primaryComposer, 54))), primaryComposer, 3078, 6);
                primaryComposer.endReplaceGroup();
            } else {
                primaryComposer.startReplaceGroup(941186011);
                primaryComposer.endReplaceGroup();
            }
            primaryComposer.endNode();
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier secondaryModifier = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> FarmRouteEditorView.composeContentItem(label, secondaryModifier, block, changed, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static final boolean matchesUiState(MutableState state) {
        androidx.compose.runtime.State primaryState = state;
        return (Boolean) primaryState.getValue();
    }

    static final void processUiState(MutableState state, boolean enabled) {
        Boolean primaryEnabled = enabled;
        state.setValue(primaryEnabled);
    }

    static final String resolveLabelForUiState(MutableState state) {
        androidx.compose.runtime.State primaryState = state;
        return (String) primaryState.getValue();
    }

    static final void processUiStateAlt(MutableState state, String label) {
        state.setValue(label);
    }

    static final SkyblockCropType computeSkyblockCropType(MutableState state) {
        androidx.compose.runtime.State primaryState = state;
        return (SkyblockCropType) primaryState.getValue();
    }

    static final void processUiStateExtra(MutableState state, SkyblockCropType skyblockCropType) {
        state.setValue(skyblockCropType);
    }

    static final boolean matchesSnakeMessage(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    static final long computeTimestamp(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    static final boolean matchesSnakeMessagePrimary(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    static final long computeTimestampPrimary(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    static final boolean matchesSnakeMessageSecondary(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    static final boolean matchesSnakeMessageFallback(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    public static final Unit composeContent(int changed, Composer composer, int primaryChanged) {
        renderSection(composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit onUiState(MutableState state) {
        processUiState(state, !matchesUiState(state));
        return Unit.INSTANCE;
    }

    public static final Unit onUiStatePrimary(MutableState state) {
        processUiState(state, false);
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContent(boolean enabled, FarmSetup primaryFarmSetup, boolean primaryEnabled, FarmEditorFeature.Guide guide, FarmEditorFeature.Node node, BoxScope boxScope, Composer composer, int changed) {
        return FarmRouteEditorViewSections.composeContent(enabled, primaryFarmSetup, primaryEnabled, guide, node, boxScope, composer, changed);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContentPrimary(boolean enabled, FarmSetup primaryFarmSetup, boolean primaryEnabled, FarmEditorFeature.Guide guide, FarmEditorFeature.Node node, BoxScope primaryBoxScope, Composer primaryComposer, int changed) {
        if (primaryComposer.shouldExecute((changed & 17) != 16, changed & 1)) {
            MacroHudComponents.renderSection(ComposeLayout.width(Modifier.Companion, RATIO), 0.0F, 0.0F, ComposableLambdaKt.rememberComposableLambda(-346845803, true, ((kotlin.jvm.functions.Function3) (boxScope, composer, number) -> FarmRouteEditorView.composeContent(enabled, primaryFarmSetup, primaryEnabled, guide, node, (androidx.compose.foundation.layout.BoxScope) boxScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), primaryComposer, 54), primaryComposer, 3078, 6);
        } else {
            primaryComposer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit composeContentPrimary(int changed, Composer composer, int primaryChanged) {
        renderSection(composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContent(FarmSetup primaryFarmSetup, boolean enabled, String label, long colorValue, RowScope rowScope, Composer composer, int changed) {
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (composer.changed(rowScope) ? 4 : 2);
        }
        if (composer.shouldExecute((index & 19) != 18, index & 1)) {
            SkyblockCropType farmType = primaryFarmSetup.getFarmType();
            renderSectionAlt(farmType, ComposeUnits.dp(22.0F), composer, 48);
            Modifier modifier = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            byte sizeDp = 0;
            androidx.compose.foundation.layout.Arrangement.Vertical top = Arrangement.INSTANCE.getTop();
            androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(top, start, composer, 14 & sizeDp >> 3 | 112 & sizeDp >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier);
            MacroHudComponents.renderSectionAlt("Farm Editor", null, composer, 6, 2);
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long sp = TextUnitKt.getSp(14);
            long fontSizeSp = TextUnitKt.getSp(16);
            int count = ComposeGraphics.textOverflowEllipsis();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(label, null, colorValue, null, sp, null, null, null, 0L, null, null, fontSizeSp, count, false, 1, 0, null, body_medium_style, composer, 24576, 25008, 108522);
            composer.endNode();
            Painter painter = ComposeImageResources.rememberIconPainter(enabled ? "chevron-up" : "chevron-down", composer, 0);
            long color = ThemeColors.INSTANCE.hudTextSecondary(composer, 6);
            Modifier Companion = Modifier.Companion;
            sizeDp = 14;
            Modifier primarySizeDp = ComposeLayout.size(Companion, ComposeUnits.dp((float) sizeDp));
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, null, primarySizeDp, color, composer, 432 | Painter.$stable, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContentAlt(boolean enabled, Function0 action, FarmSetup primaryFarmSetup, String label, long colorValue, Composer primaryComposer, int changed) {
        if (primaryComposer.shouldExecute((changed & 3) != 2, changed & 1)) {
            renderSectionAlt(enabled, action, ComposableLambdaKt.rememberComposableLambda(1476579099, true, ((kotlin.jvm.functions.Function3) (rowScope, composer, number) -> FarmRouteEditorView.composeContent(primaryFarmSetup, enabled, label, colorValue, (androidx.compose.foundation.layout.RowScope) rowScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), primaryComposer, 54), primaryComposer, 384);
        } else {
            primaryComposer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit composeContentExtra(FarmSetup primaryFarmSetup, String label, boolean enabled, Function0 action, int changed, Composer composer, int primaryChanged) {
        renderSection(primaryFarmSetup, label, enabled, action, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit onFarmSetup(FarmSetup primaryFarmSetup, Function0 action) {
        FarmEditorFeature.INSTANCE.applyLabel(primaryFarmSetup.getName());
        action.invoke();
        return Unit.INSTANCE;
    }

    public static final Unit onFarmSetupPrimary(FarmSetup primaryFarmSetup, Function0 action) {
        FarmEditorFeature.INSTANCE.handleFarmEditor(primaryFarmSetup);
        action.invoke();
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContent(FarmSetup primaryFarmSetup, Function0 action, Composer composer, int changed) {
        if (composer.shouldExecute((changed & 3) != 2, changed & 1)) {
            String copyTooltip = "Copy " + primaryFarmSetup.getName();
            boolean copyChanged = composer.changedInstance(primaryFarmSetup) | composer.changed(action);
            Function0 onCopy = ComposeStateUtils.remember(composer, copyChanged,
                    () -> (Function0) () -> FarmRouteEditorView.onFarmSetupPrimary(primaryFarmSetup, action));
            Object item = onCopy;
            String copyText = "copy";
            String text = copyTooltip;
            byte sizeDp = 24;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            sizeDp = 13;
            NebulaUiPrimitives.renderSectionAlt(copyText, text, (Function0) item, null, false, false, false, dpSize, ComposeUnits.dp((float) sizeDp), composer, 113246214, 120);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit onFarmSetupAlt(FarmSetup primaryFarmSetup, MutableState state) {
        processUiStateAlt(state, null);
        FarmEditorFeature.INSTANCE.applyLabelPrimary(primaryFarmSetup.getName());
        return Unit.INSTANCE;
    }

    public static final Unit onFarmSetupPrimaryAlt(FarmSetup primaryFarmSetup, MutableState state) {
        processUiStateAlt(state, primaryFarmSetup.getName());
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContentAlt(FarmSetup primaryFarmSetup, boolean enabled, String label, Function0 action, MutableState state, RowScope rowScope, Composer primaryComposer, int primaryChanged) {
        int index = primaryChanged;
        if ((primaryChanged & 6) == 0) {
            index = primaryChanged | (primaryComposer.changed(rowScope) ? 4 : 2);
        }
        if (primaryComposer.shouldExecute((index & 19) != 18, index & 1)) {
            SkyblockCropType farmType = primaryFarmSetup.getFarmType();
            byte sizeDp = 16;
            boolean matched = false;
            renderSectionAlt(farmType, ComposeUnits.dp((float) sizeDp), primaryComposer, 48);
            String name = primaryFarmSetup.getName();
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long sp = TextUnitKt.getSp(12);
            long colorValue;
            if (enabled) {
                primaryComposer.startReplaceGroup(-1036680027);
                CompositionLocal composition_local = MacroHudComponents.getCOMPOSITION_LOCAL();
                Object entry = primaryComposer.consume(composition_local);
                long primaryColor = ComposeGraphics.colorUnbox((Color) entry);
                primaryComposer.endReplaceGroup();
                colorValue = primaryColor;
            } else {
                primaryComposer.startReplaceGroup(-1036679220);
                long color = ThemeColors.INSTANCE.hudTextPrimary(primaryComposer, 6);
                primaryComposer.endReplaceGroup();
                colorValue = color;
            }
            long primaryColorValue = colorValue;
            int count = ComposeGraphics.textOverflowEllipsis();
            Modifier modifier = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(name, modifier, primaryColorValue, null, sp, null, null, null, 0L, null, null, 0L, count, false, 1, 0, null, body_medium_style, primaryComposer, 24576, 24960, 110568);
            if (Objects.equals(primaryFarmSetup.getName(), label)) {
                primaryComposer.startReplaceGroup(-1036672208);
                NebulaUiPrimitives.renderSection("Spawn", ThemeColors.INSTANCE.hudTextSecondary(primaryComposer, 6), null, primaryComposer, 6, 4);
                primaryComposer.endReplaceGroup();
            } else {
                primaryComposer.startReplaceGroup(-2072019324);
                primaryComposer.endReplaceGroup();
            }
            if (!FarmingRouteStore.INSTANCE.computeFarmingRouteSnapshot(primaryFarmSetup).isState()) {
                primaryComposer.startReplaceGroup(-1036668662);
                NebulaUiPrimitives.renderSection("Unfinished", ColorKt.Color(4293240139L), null, primaryComposer, 54, 4);
                primaryComposer.endReplaceGroup();
            } else {
                primaryComposer.startReplaceGroup(-2071915164);
                primaryComposer.endReplaceGroup();
            }
            renderSectionSecondary("Copy this farm's route somewhere else", null, ComposableLambdaKt.rememberComposableLambda(805772816, true, ((kotlin.jvm.functions.Function2) (composer, number) -> FarmRouteEditorView.composeContent(primaryFarmSetup, action, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), primaryComposer, 54), primaryComposer, 390, 2);
            if (Objects.equals(resolveLabelForUiState(state), primaryFarmSetup.getName())) {
                primaryComposer.startReplaceGroup(-1036655602);
                String text = "Delete?";
                matched = primaryComposer.changedInstance(primaryFarmSetup);
                Object item = ComposeStateUtils.remember(primaryComposer, matched,
                        () -> (Function0) () -> FarmRouteEditorView.onFarmSetupAlt(primaryFarmSetup, state));
                Modifier Companion = Modifier.Companion;
                sizeDp = 24;
                matched = false;
                NebulaUiPrimitives.renderSection(text, (Function0) item, ComposeLayout.height(Companion, ComposeUnits.dp((float) sizeDp)), null, ButtonStyleVariant.Danger, false, primaryComposer, 24966, 40);
                primaryComposer.endReplaceGroup();
            } else {
                primaryComposer.startReplaceGroup(-2071326908);
                String primaryText = "Delete " + primaryFarmSetup.getName();
                byte primarySizeDp = 0;
                float dpSize = ComposeUnits.dp(24.0F);
                primarySizeDp = 13;
                float secondarySizeDp = ComposeUnits.dp((float) primarySizeDp);
                boolean changed = primaryComposer.changedInstance(primaryFarmSetup);
                Function0 onDeleteConfirm = ComposeStateUtils.remember(primaryComposer, changed,
                        () -> (Function0) () -> FarmRouteEditorView.onFarmSetupPrimaryAlt(primaryFarmSetup, state));
                NebulaUiPrimitives.renderSectionAlt("trash-2", primaryText, onDeleteConfirm, null, false, true, false, dpSize, secondarySizeDp, primaryComposer, 113442822, 88);
                primaryComposer.endReplaceGroup();
            }
        } else {
            primaryComposer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit onFunction(Function0 action) {
        FarmEditorFeature.INSTANCE.updateStateAlt();
        action.invoke();
        return Unit.INSTANCE;
    }

    public static final Unit composeContentSecondary(FarmSetup primaryFarmSetup, List list, String label, Function0 action, int changed, Composer composer, int primaryChanged) {
        renderSectionAlt(primaryFarmSetup, list, label, action, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit composeContentSecondary(int changed, Composer composer, int primaryChanged) {
        renderSectionPrimary(composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit composeContentAlt(List list, int changed, Composer composer, int primaryChanged) {
        renderSection(list, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit onSkyblockCropType(SkyblockCropType skyblockCropType, MutableState state, boolean enabled) {
        MutableState primaryState = state;
        SkyblockCropType primarySkyblockCropType;
        if (enabled) {
            primarySkyblockCropType = skyblockCropType;
        } else {
            primarySkyblockCropType = computeSkyblockCropType(state);
            if (primarySkyblockCropType != null) {
                SkyblockCropType secondarySkyblockCropType = primarySkyblockCropType;
                boolean matched = secondarySkyblockCropType == skyblockCropType;
                primaryState = state;
                primarySkyblockCropType = !matched ? secondarySkyblockCropType : null;
            } else {
                primarySkyblockCropType = null;
            }
        }
        processUiStateExtra(primaryState, primarySkyblockCropType);
        return Unit.INSTANCE;
    }

    public static final Unit onSkyblockCropType(SkyblockCropType skyblockCropType) {
        FarmEditorFeature.INSTANCE.applySkyblockCropType(skyblockCropType);
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContent(FarmSetup primaryFarmSetup, MutableState state, FlowRowScope flowRowScope, Composer composer, int primaryChanged) {
        if (composer.shouldExecute((primaryChanged & 17) != 16, primaryChanged & 1)) {
            Iterable entries = SkyblockCropType.getEntries();
            for (Object item : entries) {
                SkyblockCropType skyblockCropType = (SkyblockCropType) item;
                boolean enabled = skyblockCropType == primaryFarmSetup.getFarmType();
                boolean changed = composer.changed(skyblockCropType.ordinal());
                Function1 onHoverCrop = ComposeStateUtils.remember(composer, changed,
                        () -> (Function1) entry -> FarmRouteEditorView.onSkyblockCropType(skyblockCropType, state, ((Boolean) entry).booleanValue()));
                Function0 onSelectCrop = ComposeStateUtils.remember(composer, composer.changed(skyblockCropType.ordinal()),
                        () -> (Function0) () -> FarmRouteEditorView.onSkyblockCropType(skyblockCropType));
                renderSectionExtra(skyblockCropType, enabled, onHoverCrop, onSelectCrop, composer, 0);
            }
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit composeContentExtra(FarmSetup primaryFarmSetup, int changed, Composer composer, int primaryChanged) {
        renderSectionAlt(primaryFarmSetup, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit composeContentEntry(SkyblockCropType skyblockCropType, boolean enabled, Function1 callback, Function0 action, int changed, Composer composer, int primaryChanged) {
        renderSectionExtra(skyblockCropType, enabled, callback, action, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit onFarmSetup(FarmSetup primaryFarmSetup) {
        FarmEditorFeature.INSTANCE.applyEnabledSecondary(!primaryFarmSetup.isSameRotation());
        return Unit.INSTANCE;
    }

    public static final Unit onSkyblockCropTypePrimary(SkyblockCropType skyblockCropType) {
        FarmEditorFeature.INSTANCE.applyRatio(skyblockCropType.getRatio());
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContentAlt(SkyblockCropType skyblockCropType, Composer composer, int changed) {
        if (composer.shouldExecute((changed & 3) != 2, changed & 1)) {
            String label = skyblockCropType.getLabel() + " pitch: " + resolveLabelForRatio(skyblockCropType.getRatio());
            boolean hasChanged = composer.changed(skyblockCropType == null ? -1 : skyblockCropType.ordinal());
            Object remembered = ComposeStateUtils.remember(composer, hasChanged, () -> ((kotlin.jvm.functions.Function0) () -> FarmRouteEditorView.onSkyblockCropTypePrimary(skyblockCropType)));
            NebulaUiPrimitives.renderSection(label, (Function0) remembered, ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), "crosshair", ButtonStyleVariant.Ghost, false, composer, 28032, 32);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit composeContentAlt(FarmSetup primaryFarmSetup, Rotation rotation, int changed, Composer composer, int primaryChanged) {
        renderSection(primaryFarmSetup, rotation, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit onFunctionAlt(Function1 callback) {
        callback.invoke(false);
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContentExtra(String label, Function1 callback, boolean enabled, Composer composer, int changed) {
        if (composer.shouldExecute((changed & 3) != 2, changed & 1)) {
            String text = "Previous " + label;
            byte sizeDp = 0;
            float dpSize = ComposeUnits.dp(28.0F);
            sizeDp = 13;
            float primarySizeDp = ComposeUnits.dp((float) sizeDp);
            Function0 onPrev = ComposeStateUtils.remember(composer, composer.changed(callback),
                    () -> (Function0) () -> FarmRouteEditorView.onFunctionAlt(callback));
            NebulaUiPrimitives.renderSectionAlt("chevron-left", text, onPrev, null, enabled, false, false, dpSize, primarySizeDp, composer, 113246214, 104);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit onFunctionPrimary(Function1 callback) {
        callback.invoke(true);
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContentPrimary(String label, Function1 callback, boolean enabled, Composer composer, int changed) {
        if (composer.shouldExecute((changed & 3) != 2, changed & 1)) {
            String text = "Next " + label;
            byte sizeDp = 0;
            float dpSize = ComposeUnits.dp(28.0F);
            sizeDp = 13;
            float primarySizeDp = ComposeUnits.dp((float) sizeDp);
            Function0 onNext = ComposeStateUtils.remember(composer, composer.changed(callback),
                    () -> (Function0) () -> FarmRouteEditorView.onFunctionPrimary(callback));
            NebulaUiPrimitives.renderSectionAlt("chevron-right", text, onNext, null, enabled, false, false, dpSize, primarySizeDp, composer, 113246214, 104);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit composeContent(String label, float dimension, Function1 callback, boolean enabled, Modifier modifier, int changed, int primaryChanged, Composer composer, int secondaryChanged) {
        renderSection(label, dimension, callback, enabled, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1), primaryChanged);
        return Unit.INSTANCE;
    }

    public static final Unit onFarmingInput(FarmingInput farmingInput) {
        processFarmingInput(FarmingInput.copyWithDefaults(farmingInput, !farmingInput.isForward(), false, false, false, false, false, false, 124, null));
        return Unit.INSTANCE;
    }

    public static final Unit onFarmingInputPrimary(FarmingInput farmingInput) {
        processFarmingInput(FarmingInput.copyWithDefaults(farmingInput, false, false, !farmingInput.isLeft(), false, false, false, false, 115, null));
        return Unit.INSTANCE;
    }

    public static final Unit onFarmingInputSecondary(FarmingInput farmingInput) {
        boolean enabled = !farmingInput.isBackward();
        processFarmingInput(FarmingInput.copyWithDefaults(farmingInput, false, enabled, false, false, false, false, false, 124, null));
        return Unit.INSTANCE;
    }

    public static final Unit onFarmingInputFallback(FarmingInput farmingInput) {
        boolean enabled = !farmingInput.isRight();
        processFarmingInput(FarmingInput.copyWithDefaults(farmingInput, false, false, false, enabled, false, false, false, 115, null));
        return Unit.INSTANCE;
    }

    public static final Unit onFarmingInputExtra(FarmingInput farmingInput) {
        processFarmingInput(FarmingInput.copyWithDefaults(farmingInput, false, false, false, false, false, false, !farmingInput.isSprint(), 63, null));
        return Unit.INSTANCE;
    }

    public static final Unit onFarmingInputAux(FarmingInput farmingInput) {
        processFarmingInput(FarmingInput.copyWithDefaults(farmingInput, false, false, false, false, false, !farmingInput.isSneak(), false, 95, null));
        return Unit.INSTANCE;
    }

    public static final Unit onFarmingInputNext(FarmingInput farmingInput) {
        processFarmingInput(FarmingInput.copyWithDefaults(farmingInput, false, false, false, false, !farmingInput.isJump(), false, false, 111, null));
        return Unit.INSTANCE;
    }

    public static final Unit composeContentSecondary(FarmEditorFeature.Node node, int changed, Composer composer, int primaryChanged) {
        renderSectionExtra(node, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit composeContentExtra(String label, boolean enabled, float dimension, Function0 action, int changed, int primaryChanged, Composer composer, int secondaryChanged) {
        renderSection(label, enabled, dimension, action, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1), primaryChanged);
        return Unit.INSTANCE;
    }

    public static final Unit composeContentPrimary(FarmEditorFeature.Node node, int changed, Composer composer, int primaryChanged) {
        renderSectionPrimary(node, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit composeContentSecondaryAlt(FarmEditorFeature.Node node, int changed, Composer composer, int primaryChanged) {
        renderSectionPrimary(node, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit onFunctionTask(FarmEditorFeature.Node node) {
        FarmEditorFeature.INSTANCE.resolveNode(((FarmEditorFeature.Node.NodePrimary) node).getIndex());
        return Unit.INSTANCE;
    }

    public static final Unit composeContent(FarmSetup primaryFarmSetup, FarmEditorFeature.Node node, boolean enabled, int changed, Composer composer, int primaryChanged) {
        renderSection(primaryFarmSetup, node, enabled, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit composeContentFallback(int changed, Composer composer, int primaryChanged) {
        renderSectionSecondary(composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit composeContentAlt(boolean enabled, Function0 action, Function3 content, int changed, Composer composer, int primaryChanged) {
        renderSectionAlt(enabled, action, content, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit composeContentSecondary(SkyblockCropType skyblockCropType, float dimension, int changed, Composer composer, int primaryChanged) {
        renderSectionAlt(skyblockCropType, dimension, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContentExtra(String label, Composer composer, int changed) {
        if (composer.shouldExecute((changed & 3) != 2, changed & 1)) {
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long sp = TextUnitKt.getSp(11);
            long color = ThemeColors.INSTANCE.hudTextPrimary(composer, 6);
            Modifier Companion = Modifier.Companion;
            byte sizeDp = 6;
            Companion = ComposeGraphics.backgroundDefault(ClipKt.clip(Companion, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp))), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.surface(composer, 6), 0.95F), null, 2);
            sizeDp = 1;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            long primaryColor = ThemeColors.INSTANCE.hudBorder(composer, 6);
            sizeDp = 6;
            Companion = ComposeGraphics.border(Companion, dpSize, primaryColor, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp)));
            sizeDp = 8;
            dpSize = ComposeUnits.dp((float) sizeDp);
            sizeDp = 4;
            Modifier modifier = ComposeLayout.paddingHV(Companion, dpSize, ComposeUnits.dp((float) sizeDp));
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(label, modifier, color, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style, composer, 24576, 0, 131048);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit composeContentItem(String label, Modifier modifier, Function2 block, int changed, int primaryChanged, Composer composer, int secondaryChanged) {
        renderSectionSecondary(label, modifier, block, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1), primaryChanged);
        return Unit.INSTANCE;
    }

    public static final boolean matchesSnakeMessageExtra(androidx.compose.runtime.State state) {
        return matchesSnakeMessage(state);
    }

    static {
        short shortVal = 312;
        RATIO = ComposeUnits.dp((float) shortVal);
        SkyblockCropType MELON = SkyblockCropType.MELON;
        FarmingNode[] farmingNodes = new FarmingNode[] { new FarmingNode(new FarmingPosition(0, 70, 0), new FarmingRotation(90.0F, 0.0F), new FarmingInput(true)), new FarmingNode(new FarmingPosition(0, 70, 90), new FarmingRotation(90.0F, 0.0F), new FarmingInput(false, false, true, false, false, false, false, 123, null)) };
        farmSetup = new FarmSetup("melon", MELON, CollectionsKt.listOf(farmingNodes));
    }




    public static final class StartMacroRef extends FunctionReferenceImpl implements Function0 {

        public StartMacroRef(Object entry) {
            super(0, entry, FarmEditorFeature.class, "startMacro", "startMacro()V", 0);
        }

        public final void dispatchTarget() {
            ((FarmEditorFeature) this.receiver).updateStateActive();
        }

        @Override
        public Object invoke() {
            this.dispatchTarget();
            return Unit.INSTANCE;
        }
    }

    public static final class FunctionTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final Function1 function;

        public final androidx.compose.runtime.State snakeMessage;

        public FunctionTask(Function1 primaryFunction, androidx.compose.runtime.State primarySnakeMessage, Continuation continuation) {
            super(2, continuation);
            this.function = primaryFunction;
            this.snakeMessage = primarySnakeMessage;
        }

        @Override
        public final Object invokeSuspend(Object entry) {
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(entry);
                    this.function.invoke(Boolean.valueOf(FarmRouteEditorView.matchesSnakeMessageExtra(this.snakeMessage)));
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        @Override
        public final Continuation create(Object entry, Continuation continuation) {
            return new FarmRouteEditorView.FunctionTask(this.function, this.snakeMessage, continuation);
        }

        public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((FarmRouteEditorView.FunctionTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object entry, Object primaryEntry) {
            return this.launchCoroutine((CoroutineScope) entry, (Continuation) primaryEntry);
        }
    }





   public final static class FarmPopupPositioner extends PopupPositionProviderAdapter {
      public static final FarmRouteEditorView.FarmPopupPositioner INSTANCE = new FarmRouteEditorView.FarmPopupPositioner();

      public long calculatePosition_llwVHH4(IntRect intRect, long colorValue, LayoutDirection layoutDirection, long primaryColorValue) {
         int changed = ComposeTextUnitReflectBridge.IntOffset_getX_impl(ComposeTextUnitReflectBridge.IntRect_getCenter_nOcc_ac(intRect));
         changed -= (int)(primaryColorValue >> 32) / 2;
         int index = (int)(colorValue >> 32);
         int count = RangesKt.coerceIn(changed, 0, RangesKt.coerceAtLeast(index - (int)(primaryColorValue >> 32), 0));
         int primaryCount = intRect.getBottom() + 4;
         return ComposeUnits.intOffset((long)count << 32 | (long)primaryCount & 4294967295L);
      }
   }
}
