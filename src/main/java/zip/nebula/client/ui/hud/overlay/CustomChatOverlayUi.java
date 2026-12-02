package zip.nebula.client.ui.hud.overlay;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.animation.core.EasingKt;
import androidx.compose.animation.core.FiniteAnimationSpec;
import androidx.compose.animation.core.MutableTransitionState;
import androidx.compose.animation.core.Transition;
import androidx.compose.animation.core.Transition.Segment;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.Vertical;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.PaddingValues;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.foundation.lazy.LazyDslKt;
import androidx.compose.foundation.lazy.LazyItemScope;
import androidx.compose.foundation.lazy.LazyListScope;
import androidx.compose.foundation.lazy.LazyListState;
import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.DisposableEffectResult;
import androidx.compose.runtime.DisposableEffectScope;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.runtime.snapshots.Snapshot.Companion;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Horizontal;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.draw.DrawModifierKt;
import androidx.compose.ui.geometry.Rect;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.graphics.GraphicsLayerModifierKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.graphics.TransformOriginKt;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.AlignmentLineKt;
import androidx.compose.ui.layout.LayoutCoordinates;
import androidx.compose.ui.layout.LayoutCoordinatesKt;
import androidx.compose.ui.layout.LayoutModifierKt;
import androidx.compose.ui.layout.Measurable;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.layout.MeasureResult;
import androidx.compose.ui.layout.MeasureScope;
import androidx.compose.ui.layout.OnGloballyPositionedModifierKt;
import androidx.compose.ui.layout.OnPlacedModifierKt;
import androidx.compose.ui.layout.OnRemeasuredModifierKt;
import androidx.compose.ui.layout.Placeable;
import androidx.compose.ui.layout.Placeable.PlacementScope;
import androidx.compose.ui.text.TextLayoutResult;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.font.FontWeight;
import androidx.compose.ui.unit.Constraints;
import androidx.compose.ui.unit.IntSize;
import androidx.compose.ui.unit.TextUnitKt;
import androidx.compose.ui.util.MathHelpersKt;
import java.util.Iterator;
import java.util.List;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.functions.Function4;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.ARGB;
import net.minecraft.util.FormattedCharSequence;
import org.joml.Matrix3x2fStack;
import zip.nebula.client.feature.visuals.hud.ChatBoundsMetrics;
import zip.nebula.client.feature.visuals.hud.ChatChannelTab;
import zip.nebula.client.feature.visuals.hud.ChatLook;
import zip.nebula.client.feature.visuals.hud.ChatMessageEntry;
import zip.nebula.client.feature.visuals.hud.ChatTextLayoutCache;
import zip.nebula.client.feature.visuals.hud.CustomChatFeature;
import zip.nebula.client.ui.compose.bridge.ComposeGuiBridge;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.text.DynamicTextContext;
import zip.nebula.client.ui.text.DynamicTextEffect;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.BlurContainers;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.TextRun;

import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
public final class CustomChatOverlayUi {

    public static final RoundedCornerShape CORNER_SHAPE;

    public static final RoundedCornerShape PRIMARY_CORNER_SHAPE;

    public static final TextStyle labelTextStyle = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(NebulaTypography.INSTANCE.getBODY_STYLE(), 0L, TextUnitKt.getSp(8), FontWeight.Companion.getMedium(), null, null, null, null, 0L, null, null, null, 0L, null, null, null, 0, 0, 0L, null, null, null, 0, 0, null, 16777209, null);

    public static final RoundedCornerShape getCORNER_SHAPE() {
        return CORNER_SHAPE;
    }

    public static final RoundedCornerShape getPRIMARY_CORNER_SHAPE() {
        return PRIMARY_CORNER_SHAPE;
    }

    @Composable
    public static final Modifier rememberUiValue(Modifier modifier, ChatLook chatLook, Composer composer, int changed) {
        Modifier primaryModifier;
        if (chatLook.isBlur()) {
            primaryModifier = Modifier.Companion;
            primaryModifier = BlurContainers.backdropBlur(primaryModifier, ComposeUnits.dp(3.0F), 20.0F);
        } else {
            primaryModifier = Modifier.Companion;
        }
        Modifier color = ComposeGraphics.background(modifier.then(primaryModifier), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.background(composer, 6), chatLook.getBackground()), CORNER_SHAPE);
        double value = 0.5;
        return ComposeGraphics.border(color, ComposeUnits.dp((float) value + 0.0F), ThemeColors.INSTANCE.divider(composer, 6), CORNER_SHAPE);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSection(Composer primaryComposer, int changed) {
        primaryComposer = primaryComposer.startRestartGroup(-115410782);
        if (primaryComposer.shouldExecute(changed != 0, changed & 1)) {
            ChatLook uiState = CustomChatFeature.INSTANCE.getUiState();
            List uiStatePrimary = CustomChatFeature.INSTANCE.getUiStatePrimary();
            List list = uiStatePrimary.subList(0, RangesKt.coerceAtMost(CustomChatFeature.INSTANCE.getCountState(), uiStatePrimary.size()));
            List uiStateAux = CustomChatFeature.INSTANCE.getUiStateAux();
            float progressState = CustomChatFeature.INSTANCE.getProgressState();
            float amount = (float) 2 * progressState;
            float dpSize = ComposeUnits.dp(amount + 0.0F);
            Modifier modifier = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            Alignment bottomStart = Alignment.Companion.getBottomStart();
            boolean enabled = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(bottomStart, enabled);
            ComposeLayoutHelpers.beginLayoutNode(primaryComposer, measurePolicy, modifier);
            Modifier Companion = ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(CustomChatFeature.INSTANCE.getProgressStateExtra()));
            Function1 onGraphicsLayer = ComposeStateUtils.remember(primaryComposer,
                    () -> (Function1) graphicsLayerScope -> CustomChatOverlayUi.resolveCustomChatFeature(CustomChatFeature.INSTANCE, (GraphicsLayerScope) graphicsLayerScope));
            Modifier primaryModifier = ClipKt.clip(rememberUiValue(GraphicsLayerModifierKt.graphicsLayer(Companion, onGraphicsLayer), uiState, primaryComposer, ChatLook.COUNT << 3), CORNER_SHAPE);
            byte sizeDp = 0;
            Vertical top = Arrangement.INSTANCE.getTop();
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy columnMeasurePolicy = ColumnKt.columnMeasurePolicy(top, start, primaryComposer, 14 & sizeDp >> 3 | 112 & sizeDp >> 3);
            ComposeLayoutHelpers.beginLayoutNode(primaryComposer, columnMeasurePolicy, primaryModifier);
            if (list.isEmpty() && uiStateAux.isEmpty() && !CustomChatFeature.INSTANCE.isUiStateExtra()) {
                primaryComposer.startReplaceGroup(-720963268);
                primaryComposer.endReplaceGroup();
            } else {
                primaryComposer.startReplaceGroup(-721337097);
                Modifier secondaryModifier = ClipKt.clip(rememberUiValueAlt(ComposeLayout.paddingLTRB(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), dpSize, dpSize, dpSize, 0.0F, 8), progressState, primaryComposer, 0), PRIMARY_CORNER_SHAPE);
                byte primarySizeDp = 0;
                Vertical primaryTop = Arrangement.INSTANCE.getTop();
                Horizontal primaryStart = Alignment.Companion.getStart();
                MeasurePolicy primaryColumnMeasurePolicy = ColumnKt.columnMeasurePolicy(primaryTop, primaryStart, primaryComposer, 14 & primarySizeDp >> 3 | 112 & primarySizeDp >> 3);
                ComposeLayoutHelpers.beginLayoutNode(primaryComposer, primaryColumnMeasurePolicy, secondaryModifier);
                Composer secondaryComposer = primaryComposer;
                if (!list.isEmpty()) {
                    primaryComposer.startReplaceGroup(830657857);
                    renderSection(uiState, list, progressState, dpSize, primaryComposer, ChatLook.COUNT);
                    primaryComposer.endReplaceGroup();
                } else if (CustomChatFeature.INSTANCE.isUiStateExtra()) {
                    primaryComposer.startReplaceGroup(830660678);
                    renderSection(dpSize, primaryComposer, 0);
                    primaryComposer.endReplaceGroup();
                } else {
                    primaryComposer.startReplaceGroup(-19306419);
                    primaryComposer.endReplaceGroup();
                }
                primaryComposer.startReplaceGroup(830661928);
                for (ChatMessageEntry chatMessageEntry : ((Iterable<ChatMessageEntry>)(uiStateAux))) {
                    renderSection(chatMessageEntry, uiState, dpSize, secondaryComposer, ChatMessageEntry.COUNT | ChatLook.COUNT << 3);
                }
                secondaryComposer.endReplaceGroup();
                primaryComposer.endNode();
                primaryComposer.endReplaceGroup();
            }
            if (CustomChatFeature.INSTANCE.isUiStateExtra()) {
                primaryComposer.startReplaceGroup(1777859494);
                renderSectionAlt(uiState, progressState, dpSize, primaryComposer, ChatLook.COUNT);
                primaryComposer.endReplaceGroup();
            } else {
                primaryComposer.startReplaceGroup(-720899780);
                primaryComposer.endReplaceGroup();
            }
            primaryComposer.endNode();
            if (CustomChatFeature.INSTANCE.isUiStateFallback()) {
                primaryComposer.startReplaceGroup(-145374547);
                ChatCommandSuggestionsOverlay.renderSuggestionsOverlay(uiState, primaryComposer, ChatLook.COUNT);
                primaryComposer.endReplaceGroup();
            } else {
                primaryComposer.startReplaceGroup(-211627322);
                primaryComposer.endReplaceGroup();
            }
            if (CustomChatFeature.INSTANCE.isUiStateExtra()) {
                primaryComposer.startReplaceGroup(-145373108);
                renderSectionAlt(uiState, primaryComposer, ChatLook.COUNT);
                primaryComposer.endReplaceGroup();
            } else {
                primaryComposer.startReplaceGroup(-211583674);
                primaryComposer.endReplaceGroup();
            }
            primaryComposer.endNode();
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> CustomChatOverlayUi.renderContent(changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSection(ChatLook chatLook, List list, float dimension, float primaryDimension, Composer primaryComposer, int changed) {
        primaryComposer = primaryComposer.startRestartGroup(1402885726);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (((changed & 8) == 0 ? primaryComposer.changed(chatLook) : primaryComposer.changedInstance(chatLook)) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= ((changed & 64) == 0 ? primaryComposer.changed(list) : primaryComposer.changedInstance(list)) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            index |= primaryComposer.changed(dimension) ? 256 : 128;
        }
        if ((changed & 3072) == 0) {
            index |= primaryComposer.changed(primaryDimension) ? 2048 : 1024;
        }
        if (primaryComposer.shouldExecute((index & 1171) != 1170, index & 1)) {
            Function1 onPlaced = ComposeStateUtils.remember(primaryComposer,
                    () -> (Function1) layoutCoordinates -> CustomChatOverlayUi.resolveCustomChatFeatureAlt(CustomChatFeature.INSTANCE, (LayoutCoordinates) layoutCoordinates));
            Modifier Companion = OnPlacedModifierKt.onPlaced(Modifier.Companion, onPlaced);
            Function1 onGraphicsLayer = ComposeStateUtils.remember(primaryComposer,
                    () -> (Function1) graphicsLayerScope -> CustomChatOverlayUi.resolveCustomChatFeaturePrimary(CustomChatFeature.INSTANCE, (GraphicsLayerScope) graphicsLayerScope));
            Companion = resolveModifier(GraphicsLayerModifierKt.graphicsLayer(Companion, onGraphicsLayer));
            float progressStateAux = CustomChatFeature.INSTANCE.getProgressStateAux();
            Modifier sizeDp = ComposeLayout.heightIn(Companion, 0.0F, ComposeUnits.dp(progressStateAux + 0.0F), 1);
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
            ComposeLayoutHelpers.beginLayoutNode(primaryComposer, measurePolicy, sizeDp);
            BoxScope boxScope = BoxScopeInstance.INSTANCE;
            Companion = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            LazyListState chatListState = CustomChatFeature.INSTANCE.getLazyListState();
            float startPad = ComposeUnits.dp(ComposeUnits.dp(5.0F) - primaryDimension);
            float topPad = ComposeUnits.dp(CustomChatFeature.INSTANCE.getProgressStateNext());
            float endPad = ComposeUnits.dp(ComposeUnits.dp(9.0F) - primaryDimension);
            float bottomPad = ComposeUnits.dp(CustomChatFeature.INSTANCE.getProgressStateNext());
            PaddingValues paddingValues = ComposeUiReflectBridge.PaddingKt_PaddingValues_a9UjIt4(startPad, topPad, endPad, bottomPad);
            boolean hasChanged = ((index & 112) == 32 || (index & 64) != 0 && primaryComposer.changedInstance(list)) | ((index & 14) == 4 || (index & 8) != 0 && primaryComposer.changedInstance(chatLook));
            Function1 listContent = ComposeStateUtils.remember(primaryComposer, hasChanged,
                    () -> (Function1) lazyListScope -> CustomChatOverlayUi.resolveItems(list, chatLook, (LazyListScope) lazyListScope));
            LazyDslKt.LazyColumn(Companion, chatListState, paddingValues, true, null, null, null, false, null, null, listContent, primaryComposer, 12585990, 0, 880);
            if (CustomChatFeature.INSTANCE.isUiStateExtra()) {
                primaryComposer.startReplaceGroup(127257952);
                Companion = boxScope.matchParentSize(Modifier.Companion);
                Function1 scrollbarLayer = ComposeStateUtils.remember(primaryComposer, (index & 896) == 256,
                        () -> (Function1) graphicsLayerScope -> CustomChatOverlayUi.resolveFactor(dimension, (GraphicsLayerScope) graphicsLayerScope));
                renderSectionExtra(GraphicsLayerModifierKt.graphicsLayer(Companion, scrollbarLayer), primaryComposer, 0);
                primaryComposer.endReplaceGroup();
            } else {
                primaryComposer.startReplaceGroup(-349901590);
                primaryComposer.endReplaceGroup();
            }
            primaryComposer.endNode();
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> CustomChatOverlayUi.renderContent(chatLook, list, dimension, primaryDimension, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSection(float dimension, Composer primaryComposer, int changed) {
        primaryComposer = primaryComposer.startRestartGroup(166911729);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (primaryComposer.changed(dimension) ? 4 : 2);
        }
        if (primaryComposer.shouldExecute((index & 3) != 2, index & 1)) {
            ChatChannelTab uiStateSecondary = CustomChatFeature.INSTANCE.getUiStateSecondary();
            Object remembered = ComposeStateUtils.remember(primaryComposer, () -> SnapshotStateKt.derivedStateOf(((kotlin.jvm.functions.Function0) CustomChatOverlayUi::resolveFactor)));
            androidx.compose.runtime.State state = (androidx.compose.runtime.State) remembered;
            remembered = uiStateSecondary == ChatChannelTab.All ? "No messages" : "Nothing in " + uiStateSecondary.getLabel();
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            Object primaryRemembered = ComposeStateUtils.remember(primaryComposer, () -> (Function1) (graphicsLayerScope -> CustomChatOverlayUi.resolveGraphicsLayerScope((androidx.compose.ui.graphics.GraphicsLayerScope) graphicsLayerScope)));
            modifier = resolveModifierExtra(GraphicsLayerModifierKt.graphicsLayer(modifier, (Function1) primaryRemembered), state);
            byte sizeDp = 5;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            float primarySizeDp = ComposeUnits.dp(dpSize - dimension + 0.0F);
            sizeDp = 2;
            float secondarySizeDp = ComposeUnits.dp((float) sizeDp);
            sizeDp = 9;
            float activeSizeDp = ComposeUnits.dp((float) sizeDp);
            float currentSizeDp = ComposeUnits.dp(activeSizeDp - dimension + 0.0F);
            sizeDp = 2;
            modifier = ComposeUiReflectBridge.PaddingKt_padding_qDBjuR0(modifier, primarySizeDp, secondarySizeDp, currentSizeDp, ComposeUnits.dp((float) sizeDp));
            sizeDp = 12;
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk((String) remembered, valueWithDefaults(ComposeLayout.height(modifier, ComposeUnits.dp((float) sizeDp)), 0L, 1, null), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(primaryComposer, 6), 0.6F), null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, labelTextStyle, primaryComposer, 0, 12582912, 131064);
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> CustomChatOverlayUi.renderContent(dimension, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSection(ChatLook chatLook, Modifier modifier, Composer primaryComposer, int changed) {
        primaryComposer = primaryComposer.startRestartGroup(648997748);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (((changed & 8) == 0 ? primaryComposer.changed(chatLook) : primaryComposer.changedInstance(chatLook)) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= primaryComposer.changed(modifier) ? 32 : 16;
        }
        if (primaryComposer.shouldExecute((index & 19) != 18, index & 1)) {
            MutableInteractionSource interactionSource = ComposeStateUtils.remember(primaryComposer, InteractionSourceKt::MutableInteractionSource);
            androidx.compose.runtime.State state = HoverInteractionKt.collectIsHoveredAsState(interactionSource, primaryComposer, 6);
            long colorValue;
            if (!isStateHolder(state) && !CustomChatFeature.INSTANCE.isUiStateActive()) {
                primaryComposer.startReplaceGroup(916587526);
                long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(primaryComposer, 6), 0.6F);
                primaryComposer.endReplaceGroup();
                colorValue = color;
            } else {
                primaryComposer.startReplaceGroup(916586143);
                long primaryColor = ThemeColors.INSTANCE.onBackground(primaryComposer, 6);
                primaryComposer.endReplaceGroup();
                colorValue = primaryColor;
            }
            long primaryColorValue = colorValue;
            Function1 onPositioned = ComposeStateUtils.remember(primaryComposer,
                    () -> (Function1) layoutCoordinates -> CustomChatOverlayUi.resolveCustomChatFeaturePrimaryAlt(CustomChatFeature.INSTANCE, (LayoutCoordinates) layoutCoordinates));
            Modifier positionedModifier = ComposeUiReflectBridge.SizeKt_requiredHeight_3ABfNKs(
                    OnGloballyPositionedModifierKt.onGloballyPositioned(modifier, onPositioned), ComposeUnits.dp(10.0F));
            Modifier hoverableModifier = ComposeInteraction.pointerHoverIcon(
                    ComposeInteraction.hoverable(
                            ClipKt.clip(
                                    rememberUiValue(
                                            ComposeUiReflectBridge.AnimationModifierKt_animateContentSize$default(
                                                    ComposeLayout.widthIn(positionedModifier, ComposeUnits.dp(10.0F), 0.0F, 2),
                                                    ComposeInteraction.tween(160, 0, null, 6), null, 2, null),
                                            chatLook, primaryComposer, ChatLook.COUNT << 3 | 112 & index << 3),
                                    CORNER_SHAPE),
                            interactionSource, false, 2),
                    PointerIcon.Companion.getHand(), false, 2);
            Function0 onToggleMenu = ComposeStateUtils.remember(primaryComposer,
                    () -> (Function0) () -> { CustomChatFeature.INSTANCE.updateStateFallback(); return Unit.INSTANCE; });
            Modifier rowModifier = ComposeLayout.paddingHVDefault(
                    ComposeInteraction.clickable(hoverableModifier, interactionSource, null, false, null, null, onToggleMenu, 28),
                    ComposeUnits.dp(2.0F), 0.0F, 2);
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(Arrangement.INSTANCE.getCenter(), Alignment.Companion.getCenterVertically(), primaryComposer, 54);
            ComposeLayoutHelpers.beginLayoutNode(primaryComposer, measurePolicy, rowModifier);
            if (CustomChatFeature.INSTANCE.getUiStateSecondary() != ChatChannelTab.All) {
                primaryComposer.startReplaceGroup(-1997947485);
                String tabLabel = CustomChatFeature.INSTANCE.getUiStateSecondary().getLabel();
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(tabLabel, valueWithDefaults(ComposeLayout.paddingLTRB(Modifier.Companion, ComposeUnits.dp(2.0F), 0.0F, 0.0F, 0.0F, 14), 0L, 1, null), primaryColorValue, null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, labelTextStyle, primaryComposer, 0, 12582912, 131064);
                primaryComposer.endReplaceGroup();
            } else {
                primaryComposer.startReplaceGroup(-1806719374);
                primaryComposer.endReplaceGroup();
            }
            Painter filterIcon = ComposeImageResources.rememberIconPainter("ellipsis-vertical", primaryComposer, 6);
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(filterIcon, "Chat filter", ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(7.0F)), primaryColorValue, primaryComposer, 432 | Painter.$stable, 0);
            primaryComposer.endNode();
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> CustomChatOverlayUi.renderContent(chatLook, modifier, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionAlt(ChatLook chatLook, Composer composer, int changed) {
        CustomChatOverlayUiSections.renderSectionAlt(chatLook, composer, changed);
    }

    static final Modifier resolveModifier(Modifier modifier, CustomChatOverlayUi.PopupPlacementState popupPlacementState) {
        return LayoutModifierKt.layout(modifier, ((kotlin.jvm.functions.Function3) (measureScope, measurable, constraints) -> CustomChatOverlayUi.resolveMeasureResult(popupPlacementState, (androidx.compose.ui.layout.MeasureScope) measureScope, (androidx.compose.ui.layout.Measurable) measurable, (androidx.compose.ui.unit.Constraints) constraints)));
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionAlt(ChatChannelTab chatChannelTab, boolean enabled, Composer primaryComposer, int changed) {
        primaryComposer = primaryComposer.startRestartGroup(-2104893837);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (primaryComposer.changed(chatChannelTab.ordinal()) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= primaryComposer.changed(enabled) ? 32 : 16;
        }
        if (primaryComposer.shouldExecute((index & 19) != 18, index & 1)) {
            Object remembered = ComposeStateUtils.remember(primaryComposer, () -> InteractionSourceKt.MutableInteractionSource());
            MutableInteractionSource interactionSource = (MutableInteractionSource) remembered;
            androidx.compose.runtime.State state = HoverInteractionKt.collectIsHoveredAsState(interactionSource, primaryComposer, 6);
            long colorValue;
            if (enabled) {
                primaryComposer.startReplaceGroup(126627046);
                long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(primaryComposer, 6), 0.14F);
                primaryComposer.endReplaceGroup();
                colorValue = color;
            } else if (isStateHolderPrimary(state)) {
                primaryComposer.startReplaceGroup(126628934);
                long primaryColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(primaryComposer, 6), 0.06F);
                primaryComposer.endReplaceGroup();
                colorValue = primaryColor;
            } else {
                primaryComposer.startReplaceGroup(126630270);
                primaryComposer.endReplaceGroup();
                colorValue = ComposeGraphics.colorTransparent();
            }
            long primaryColorValue = colorValue;
            long secondaryColorValue;
            if (enabled) {
                primaryComposer.startReplaceGroup(126632608);
                long secondaryColor = ThemeColors.INSTANCE.primary(primaryComposer, 6);
                primaryComposer.endReplaceGroup();
                secondaryColorValue = secondaryColor;
            } else if (isStateHolderPrimary(state)) {
                primaryComposer.startReplaceGroup(126634046);
                long activeColor = ThemeColors.INSTANCE.onBackground(primaryComposer, 6);
                primaryComposer.endReplaceGroup();
                secondaryColorValue = activeColor;
            } else {
                primaryComposer.startReplaceGroup(126635328);
                long currentColor = ThemeColors.INSTANCE.onSurface(primaryComposer, 6);
                primaryComposer.endReplaceGroup();
                secondaryColorValue = currentColor;
            }
            long activeColorValue = secondaryColorValue;
            remembered = chatChannelTab.getLabel();
            Modifier modifier = ComposeInteraction.pointerHoverIcon(ComposeInteraction.hoverable(ComposeGraphics.background(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), primaryColorValue, PRIMARY_CORNER_SHAPE), interactionSource, false, 2), PointerIcon.Companion.getHand(), false, 2);
            Function0 onSelectTab = ComposeStateUtils.remember(primaryComposer, (index & 14) == 4,
                    () -> (Function0) () -> CustomChatOverlayUi.resolveAllEnum(chatChannelTab));
            modifier = ComposeInteraction.clickable(modifier, interactionSource, null, false, null, null, onSelectTab, 28);
            modifier = ComposeLayout.height(modifier, ComposeUnits.dp(12.0F));
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk((String) remembered, valueWithDefaults(ComposeLayout.paddingLTRB(modifier, ComposeUnits.dp(4.0F), 0.0F, ComposeUnits.dp(12.0F), 0.0F, 10), 0L, 1, null), activeColorValue, null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, labelTextStyle, primaryComposer, 0, 12582912, 131064);
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> CustomChatOverlayUi.renderContentAlt(chatChannelTab, enabled, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Modifier resolveModifierAlt(Modifier modifier, long colorValue) {
        return LayoutModifierKt.layout(modifier, ((kotlin.jvm.functions.Function3) (measureScope, measurable, constraints) -> CustomChatOverlayUi.resolveMeasureResultAlt(colorValue, (androidx.compose.ui.layout.MeasureScope) measureScope, (androidx.compose.ui.layout.Measurable) measurable, (androidx.compose.ui.unit.Constraints) constraints)));
    }

    public static Modifier valueWithDefaults(Modifier modifier, long colorValue, int changed, Object entry) {
        if ((changed & 1) != 0) {
            colorValue = TextUnitKt.getSp(8);
        }
        return resolveModifierAlt(modifier, colorValue);
    }

    @Composable
    static final Modifier rememberUiValueAlt(Modifier modifier, float dimension, Composer composer, int changed) {
        long color = ThemeColors.INSTANCE.divider(composer, 6);
        Modifier primaryColor = ComposeGraphics.background(modifier, ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer, 6), 0.04F * dimension), PRIMARY_CORNER_SHAPE);
        double value = 0.5;
        return ComposeGraphics.border(primaryColor, ComposeUnits.dp((float) value + 0.0F), ComposeGraphics.colorWithAlpha(color, ComposeGraphics.colorAlpha(color) * dimension), PRIMARY_CORNER_SHAPE);
    }

    static final Modifier resolveModifier(Modifier modifier) {
        return LayoutModifierKt.layout(modifier, ((kotlin.jvm.functions.Function3) (measureScope, measurable, constraints) -> CustomChatOverlayUi.resolveMeasureResult((androidx.compose.ui.layout.MeasureScope) measureScope, (androidx.compose.ui.layout.Measurable) measurable, (androidx.compose.ui.unit.Constraints) constraints)));
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionExtra(ChatMessageEntry chatMessageEntry, ChatLook chatLook, Composer primaryComposer, int changed) {
        primaryComposer = primaryComposer.startRestartGroup(1124446992);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (((changed & 8) == 0 ? primaryComposer.changed(chatMessageEntry) : primaryComposer.changedInstance(chatMessageEntry)) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= ((changed & 64) == 0 ? primaryComposer.changed(chatLook) : primaryComposer.changedInstance(chatLook)) ? 32 : 16;
        }
        if (primaryComposer.shouldExecute((index & 19) != 18, index & 1)) {
            boolean hasChanged = (index & 14) == 4 || (index & 8) != 0 && primaryComposer.changed(chatMessageEntry);
            boolean matched = false;
            Object remembered = ComposeStateUtils.remember(primaryComposer, hasChanged, () -> SnapshotStateKt.derivedStateOf(((kotlin.jvm.functions.Function0) () -> CustomChatOverlayUi.resolveFactorAlt(chatMessageEntry, CustomChatFeature.INSTANCE))));
            androidx.compose.runtime.State state = (androidx.compose.runtime.State) remembered;
            matched = (index & 14) == 4 || (index & 8) != 0 && primaryComposer.changed(chatMessageEntry);
            remembered = ComposeStateUtils.remember(primaryComposer, matched, () -> SnapshotStateKt.derivedStateOf(((kotlin.jvm.functions.Function0) () -> CustomChatOverlayUi.resolveFactorPrimary(chatMessageEntry, CustomChatFeature.INSTANCE))));
            androidx.compose.runtime.State primaryState = (androidx.compose.runtime.State) remembered;
            remembered = resolveModifierExtra(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), state);
            boolean primaryHasChanged = (index & 14) == 4 || (index & 8) != 0 && primaryComposer.changedInstance(chatMessageEntry);
            Object primaryRemembered = ComposeStateUtils.remember(primaryComposer, primaryHasChanged, () -> ((kotlin.jvm.functions.Function1) intSize -> CustomChatOverlayUi.resolveTarget(chatMessageEntry, (androidx.compose.ui.unit.IntSize) intSize)));
            Modifier modifier = OnRemeasuredModifierKt.onSizeChanged((Modifier) remembered, (Function1) primaryRemembered);
            renderSectionAlt(chatMessageEntry, chatLook, primaryState, modifier, primaryComposer, ChatMessageEntry.COUNT | 14 & index | ChatLook.COUNT << 3 | 112 & index);
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> CustomChatOverlayUi.renderContentExtra(chatMessageEntry, chatLook, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSection(ChatMessageEntry chatMessageEntry, ChatLook chatLook, float dimension, Composer primaryComposer, int changed) {
        primaryComposer = primaryComposer.startRestartGroup(-2100912603);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (((changed & 8) == 0 ? primaryComposer.changed(chatMessageEntry) : primaryComposer.changedInstance(chatMessageEntry)) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= ((changed & 64) == 0 ? primaryComposer.changed(chatLook) : primaryComposer.changedInstance(chatLook)) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            index |= primaryComposer.changed(dimension) ? 256 : 128;
        }
        if (primaryComposer.shouldExecute((index & 147) != 146, index & 1)) {
            Object remembered = ComposeStateUtils.remember(primaryComposer, () -> SnapshotStateKt.derivedStateOf(((kotlin.jvm.functions.Function0) CustomChatOverlayUi::resolveFactorPrimary)));
            androidx.compose.runtime.State state = (androidx.compose.runtime.State) remembered;
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp = 5;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            float primarySizeDp = ComposeUnits.dp(dpSize - dimension + 0.0F);
            sizeDp = 2;
            float secondarySizeDp = ComposeUnits.dp((float) sizeDp);
            sizeDp = 9;
            float activeSizeDp = ComposeUnits.dp((float) sizeDp);
            float currentSizeDp = ComposeUnits.dp(activeSizeDp - dimension + 0.0F);
            sizeDp = 2;
            renderSectionAlt(chatMessageEntry, chatLook, state, ComposeUiReflectBridge.PaddingKt_padding_qDBjuR0(modifier, primarySizeDp, secondarySizeDp, currentSizeDp, ComposeUnits.dp((float) sizeDp)), primaryComposer, 384 | ChatMessageEntry.COUNT | 14 & index | ChatLook.COUNT << 3 | 112 & index);
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> CustomChatOverlayUi.renderContent(chatMessageEntry, chatLook, dimension, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionAlt(ChatMessageEntry chatMessageEntry, ChatLook chatLook, androidx.compose.runtime.State state, Modifier modifier, Composer primaryComposer, int changed) {
        primaryComposer = primaryComposer.startRestartGroup(-1930557141);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (((changed & 8) == 0 ? primaryComposer.changed(chatMessageEntry) : primaryComposer.changedInstance(chatMessageEntry)) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= ((changed & 64) == 0 ? primaryComposer.changed(chatLook) : primaryComposer.changedInstance(chatLook)) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            index |= primaryComposer.changed(state) ? 256 : 128;
        }
        if ((changed & 3072) == 0) {
            index |= primaryComposer.changed(modifier) ? 2048 : 1024;
        }
        if (primaryComposer.shouldExecute((index & 1171) != 1170, index & 1)) {
            switch(chatLook.getFont()) {
                case Nebula:
                    primaryComposer.startReplaceGroup(160463990);
                    renderSectionPrimary(chatMessageEntry, chatLook, state, modifier, primaryComposer, ChatMessageEntry.COUNT | 14 & index | ChatLook.COUNT << 3 | 112 & index | 896 & index | 7168 & index);
                    primaryComposer.endReplaceGroup();
                    break;
                case Minecraft:
                    primaryComposer.startReplaceGroup(160466361);
                    renderSectionSecondary(chatMessageEntry, chatLook, state, modifier, primaryComposer, ChatMessageEntry.COUNT | 14 & index | ChatLook.COUNT << 3 | 112 & index | 896 & index | 7168 & index);
                    primaryComposer.endReplaceGroup();
                    break;
                default:
                    primaryComposer.startReplaceGroup(160462647);
                    primaryComposer.endReplaceGroup();
                    throw new NoWhenBranchMatchedException();
            }
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> CustomChatOverlayUi.renderContentAlt(chatMessageEntry, chatLook, state, modifier, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionAlt(ChatLook chatLook, float dimension, float primaryDimension, Composer primaryComposer, int changed) {
        primaryComposer = primaryComposer.startRestartGroup(-1556510675);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (((changed & 8) == 0 ? primaryComposer.changed(chatLook) : primaryComposer.changedInstance(chatLook)) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= primaryComposer.changed(dimension) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            index |= primaryComposer.changed(primaryDimension) ? 256 : 128;
        }
        if (primaryComposer.shouldExecute((index & 147) != 146, index & 1)) {
            Modifier modifier = ComposeLayout.fillMaxWidth(ComposeLayout.paddingAll(Modifier.Companion, primaryDimension), 0.0F, 1);
            float amount = CustomChatFeature.INSTANCE.getProgressStateAlt() * dimension;
            Modifier sizeDp = ClipKt.clip(rememberUiValueAlt(ComposeLayout.height(modifier, ComposeUnits.dp(amount + 0.0F)), dimension, primaryComposer, 112 & index), PRIMARY_CORNER_SHAPE);
            Alignment centerEnd = Alignment.Companion.getCenterEnd();
            boolean enabled = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(centerEnd, enabled);
            ComposeLayoutHelpers.beginLayoutNode(primaryComposer, measurePolicy, sizeDp);
            ChatLook primaryChatLook = chatLook;
            Modifier Companion = ComposeLayout.paddingLTRB(Modifier.Companion, 0.0F, 0.0F, ComposeUnits.dp(1.0F), 0.0F, 11);
            Function1 onGraphicsLayer = ComposeStateUtils.remember(primaryComposer,
                    () -> (Function1) graphicsLayerScope -> CustomChatOverlayUi.resolveGraphicsLayerScopePrimary((GraphicsLayerScope) graphicsLayerScope));
            renderSection(primaryChatLook, GraphicsLayerModifierKt.graphicsLayer(Companion, onGraphicsLayer), primaryComposer, 48 | ChatLook.COUNT | 14 & index);
            primaryComposer.endNode();
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> CustomChatOverlayUi.renderContentAlt(chatLook, dimension, primaryDimension, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static final Modifier resolveModifierExtra(Modifier modifier, androidx.compose.runtime.State state) {
        return LayoutModifierKt.layout(ClipKt.clipToBounds(modifier), ((kotlin.jvm.functions.Function3) (measureScope, measurable, constraints) -> CustomChatOverlayUi.resolveMeasureResultExtra(state, (androidx.compose.ui.layout.MeasureScope) measureScope, (androidx.compose.ui.layout.Measurable) measurable, (androidx.compose.ui.unit.Constraints) constraints)));
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionPrimary(ChatMessageEntry chatMessageEntry, ChatLook chatLook, androidx.compose.runtime.State state, Modifier modifier, Composer primaryComposer, int changed) {
        primaryComposer = primaryComposer.startRestartGroup(-1226178145);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (((changed & 8) == 0 ? primaryComposer.changed(chatMessageEntry) : primaryComposer.changedInstance(chatMessageEntry)) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= ((changed & 64) == 0 ? primaryComposer.changed(chatLook) : primaryComposer.changedInstance(chatLook)) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            index |= primaryComposer.changed(state) ? 256 : 128;
        }
        if ((changed & 3072) == 0) {
            index |= primaryComposer.changed(modifier) ? 2048 : 1024;
        }
        if (primaryComposer.shouldExecute((index & 1171) != 1170, index & 1)) {
            int lineHeight = chatLook.getLineHeight();
            boolean hasChanged = primaryComposer.changed(lineHeight);
            Object remembered = ComposeStateUtils.remember(primaryComposer, hasChanged, () -> ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(NebulaTypography.INSTANCE.getBODY_STYLE(), 0L, TextUnitKt.getSp(9), null, null, null, null, null, 0L, null, null, null, 0L, null, null, null, 0, 0, TextUnitKt.getSp(chatLook.getLineHeight()), null, null, null, 0, 0, null, 16646141, null));
            TextStyle textStyle = (TextStyle) remembered;
            Function1 onGraphicsLayer = ComposeStateUtils.remember(primaryComposer, (index & 896) == 256,
                    () -> (Function1) graphicsLayerScope -> CustomChatOverlayUi.getStateHolder(state, (GraphicsLayerScope) graphicsLayerScope));
            Modifier primaryModifier = GraphicsLayerModifierKt.graphicsLayer(modifier, onGraphicsLayer);
            byte sizeDp = 0;
            Vertical top = Arrangement.INSTANCE.getTop();
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(top, start, primaryComposer, 14 & sizeDp >> 3 | 112 & sizeDp >> 3);
            ComposeLayoutHelpers.beginLayoutNode(primaryComposer, measurePolicy, primaryModifier);
            Composer secondaryComposer = primaryComposer;
            primaryComposer.startReplaceGroup(1242420472);
            for (ChatTextLayoutCache chatTextLayoutCache : ((Iterable<ChatTextLayoutCache>)(chatMessageEntry.getItemsAlt()))) {
                secondaryComposer.startMovableGroup(1242421278, chatTextLayoutCache);
                renderSectionSecondary(chatTextLayoutCache, textStyle, secondaryComposer, ChatTextLayoutCache.COMPOSE_STABILITY);
                secondaryComposer.endMovableGroup();
            }
            secondaryComposer.endReplaceGroup();
            primaryComposer.endNode();
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> CustomChatOverlayUi.renderContentPrimary(chatMessageEntry, chatLook, state, modifier, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionSecondary(ChatTextLayoutCache chatTextLayoutCache, TextStyle textStyle, Composer composer, int changed) {
        CustomChatOverlayUiSections.renderSectionSecondary(chatTextLayoutCache, textStyle, composer, changed);
    }

    static final Modifier resolveModifierSecondary(Modifier modifier, ChatTextLayoutCache chatTextLayoutCache) {
        return LayoutModifierKt.layout(modifier, ((kotlin.jvm.functions.Function3) (measureScope, measurable, constraints) -> CustomChatOverlayUi.resolveMeasureResultSecondary(chatTextLayoutCache, (androidx.compose.ui.layout.MeasureScope) measureScope, (androidx.compose.ui.layout.Measurable) measurable, (androidx.compose.ui.unit.Constraints) constraints)));
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionSecondary(ChatMessageEntry chatMessageEntry, ChatLook chatLook, androidx.compose.runtime.State state, Modifier modifier, Composer primaryComposer, int changed) {
        primaryComposer = primaryComposer.startRestartGroup(147454605);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (((changed & 8) == 0 ? primaryComposer.changed(chatMessageEntry) : primaryComposer.changedInstance(chatMessageEntry)) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= ((changed & 64) == 0 ? primaryComposer.changed(chatLook) : primaryComposer.changedInstance(chatLook)) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            index |= primaryComposer.changed(state) ? 256 : 128;
        }
        if ((changed & 3072) == 0) {
            index |= primaryComposer.changed(modifier) ? 2048 : 1024;
        }
        if (primaryComposer.shouldExecute((index & 1171) != 1170, index & 1)) {
            boolean hasChanged = (index & 14) == 4 || (index & 8) != 0 && primaryComposer.changedInstance(chatMessageEntry);
            Function1 disposeEffect = ComposeStateUtils.remember(primaryComposer, hasChanged,
                    () -> (Function1) disposableEffectScope -> CustomChatOverlayUi.createDisposableEffectResultAlt(chatMessageEntry, (DisposableEffectScope) disposableEffectScope));
            EffectsKt.DisposableEffect(chatMessageEntry, disposeEffect, primaryComposer, ChatMessageEntry.COUNT | 14 & index);
            hasChanged = ((index & 14) == 4 || (index & 8) != 0 && primaryComposer.changedInstance(chatMessageEntry)) | ((index & 112) == 32 || (index & 64) != 0 && primaryComposer.changedInstance(chatLook));
            Function3 layoutMeasure = ComposeStateUtils.remember(primaryComposer, hasChanged,
                    () -> (Function3) (measureScope, measurable, constraints) -> CustomChatOverlayUi.resolveMeasureResult(chatMessageEntry, chatLook, (MeasureScope) measureScope, (Measurable) measurable, (Constraints) constraints));
            Modifier primaryModifier = LayoutModifierKt.layout(modifier, layoutMeasure);
            hasChanged = (index & 14) == 4 || (index & 8) != 0 && primaryComposer.changedInstance(chatMessageEntry);
            Object item = ComposeStateUtils.remember(primaryComposer, hasChanged, () -> ((kotlin.jvm.functions.Function1) layoutCoordinates -> CustomChatOverlayUi.resolveTargetSecondary(chatMessageEntry, (androidx.compose.ui.layout.LayoutCoordinates) layoutCoordinates)));
            Modifier secondaryModifier = OnPlacedModifierKt.onPlaced(primaryModifier, (Function1) item);
            hasChanged = (index & 896) == 256 | ((index & 112) == 32 || (index & 64) != 0 && primaryComposer.changedInstance(chatLook)) | ((index & 14) == 4 || (index & 8) != 0 && primaryComposer.changedInstance(chatMessageEntry));
            item = ComposeStateUtils.remember(primaryComposer, hasChanged, () -> ((kotlin.jvm.functions.Function3) (graphics, number, primaryNumber) -> CustomChatOverlayUi.getStateHolder(state, chatLook, chatMessageEntry, (GuiGraphicsExtractor) graphics, KotlinReflectBridge.unboxFloat(number), KotlinReflectBridge.unboxFloat(primaryNumber))));
            SpacerKt.Spacer(ComposeGuiBridge.resolveModifierAlt(secondaryModifier, (Function3) item), primaryComposer, 0);
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> CustomChatOverlayUi.renderContentSecondary(chatMessageEntry, chatLook, state, modifier, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionExtra(Modifier modifier, Composer primaryComposer, int changed) {
        primaryComposer = primaryComposer.startRestartGroup(410064959);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (primaryComposer.changed(modifier) ? 4 : 2);
        }
        if (primaryComposer.shouldExecute((index & 3) != 2, index & 1)) {
            long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(primaryComposer, 6), 0.08F);
            long colorValue;
            if (CustomChatFeature.INSTANCE.isUiStateNext()) {
                primaryComposer.startReplaceGroup(-1064559796);
                long primaryColor = ThemeColors.INSTANCE.primary(primaryComposer, 6);
                primaryComposer.endReplaceGroup();
                colorValue = primaryColor;
            } else if (CustomChatFeature.INSTANCE.isUiStateAlt()) {
                primaryComposer.startReplaceGroup(-1064557583);
                long secondaryColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(primaryComposer, 6), 0.7F);
                primaryComposer.endReplaceGroup();
                colorValue = secondaryColor;
            } else {
                primaryComposer.startReplaceGroup(-1064555630);
                long activeColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(primaryComposer, 6), 0.35F);
                primaryComposer.endReplaceGroup();
                colorValue = activeColor;
            }
            long primaryColorValue = colorValue;
            Function1 drawBehind = ComposeStateUtils.remember(primaryComposer, primaryComposer.changed(color) | primaryComposer.changed(primaryColorValue),
                    () -> (Function1) drawScope -> CustomChatOverlayUi.resolveCustomChatFeature(CustomChatFeature.INSTANCE, color, primaryColorValue, (DrawScope) drawScope));
            SpacerKt.Spacer(DrawModifierKt.drawBehind(modifier, drawBehind), primaryComposer, 0);
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> CustomChatOverlayUi.renderContentExtra(modifier, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static final long resolveTimestamp(TextRun textRun, DynamicTextContext dynamicTextContext, long colorValue) {
        DynamicTextEffect effect = textRun.getEffect();
        int changed;
        if (effect != null) {
            DynamicTextEffect dynamicTextEffect = effect;
            changed = dynamicTextContext != null ? dynamicTextEffect.computeColorArgb(dynamicTextContext) : dynamicTextEffect.getFallbackColor();
        } else {
            Integer color = textRun.getColor();
            if (color == null) {
                return colorValue;
            }
            changed = color;
        }
        int index = changed;
        return ColorKt.Color(4278190080L | (long) index);
    }

    public static final Rect resolveBoundsRect(LayoutCoordinates layoutCoordinates) {
        return layoutCoordinates != null && layoutCoordinates.isAttached() ? ComposeTextUnitReflectBridge.RectKt_Rect_tz77jQw(LayoutCoordinatesKt.positionInRoot(layoutCoordinates), ComposeTextUnitReflectBridge.IntSizeKt_toSize_ozmzZPI(ComposeUiReflectBridge.LayoutCoordinates_getSize_YbymL2g(layoutCoordinates))) : Rect.Companion.getZero();
    }

    static final boolean isStateHolder(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    static final float getFactor(androidx.compose.runtime.State state) {
        return KotlinReflectBridge.unboxFloat(state.getValue());
    }

    static final boolean isStateHolderPrimary(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    public static final Unit resolveCustomChatFeature(CustomChatFeature customChatFeature, GraphicsLayerScope graphicsLayerScope) {
        graphicsLayerScope.setAlpha(customChatFeature.getProgressStateFallback());
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(int changed, Composer composer, int primaryChanged) {
        renderSection(composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolveCustomChatFeatureAlt(CustomChatFeature customChatFeature, LayoutCoordinates layoutCoordinates) {
        customChatFeature.setLayoutCoords(layoutCoordinates);
        return Unit.INSTANCE;
    }

    public static final Unit resolveCustomChatFeaturePrimary(CustomChatFeature customChatFeature, GraphicsLayerScope graphicsLayerScope) {
        graphicsLayerScope.setAlpha(customChatFeature.getProgressStateActive());
        return Unit.INSTANCE;
    }

    public static final Object resolveTarget(ChatMessageEntry chatMessageEntry) {
        return chatMessageEntry.getTimestamp();
    }

    public static final Unit resolveItems(List list, ChatLook chatLook, LazyListScope lazyListScope) {
        Function1 callback = chatMessageEntry -> CustomChatOverlayUi.resolveTarget((ChatMessageEntry) chatMessageEntry);
        Function1 primaryCallback = CustomChatOverlayUi.FallbackHolder.INSTANCE;
        lazyListScope.items(list.size(), callback != null ? new CustomChatOverlayUi.PrimaryActionEntry(callback, list) : null, new CustomChatOverlayUi.ActionEntry(primaryCallback, list), (((kotlin.jvm.functions.Function4) ComposableLambdaKt.composableLambdaInstance(802480018, true, new CustomChatOverlayUi.AndroidxCompose(list, chatLook)))));
        return Unit.INSTANCE;
    }

    public static final Unit resolveFactor(float dimension, GraphicsLayerScope graphicsLayerScope) {
        graphicsLayerScope.setAlpha(dimension);
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(ChatLook chatLook, List list, float dimension, float primaryDimension, int changed, Composer composer, int primaryChanged) {
        renderSection(chatLook, list, dimension, primaryDimension, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final float resolveFactor() {
        return CustomChatFeature.INSTANCE.getProgressState();
    }

    public static final Unit resolveGraphicsLayerScope(GraphicsLayerScope graphicsLayerScope) {
        graphicsLayerScope.setAlpha(CustomChatFeature.INSTANCE.getProgressStateActive());
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(float dimension, int changed, Composer composer, int primaryChanged) {
        renderSection(dimension, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolveCustomChatFeaturePrimaryAlt(CustomChatFeature customChatFeature, LayoutCoordinates layoutCoordinates) {
        customChatFeature.setUiStateCached(resolveBoundsRect(layoutCoordinates));
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(ChatLook chatLook, Modifier modifier, int changed, Composer composer, int primaryChanged) {
        renderSection(chatLook, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolveMutableTransitionState(MutableTransitionState mutableTransitionState, CustomChatFeature customChatFeature) {
        mutableTransitionState.setTargetState(customChatFeature.isUiStateActive());
        return Unit.INSTANCE;
    }

    public static final Unit renderContentAlt(ChatLook chatLook, int changed, Composer composer, int primaryChanged) {
        renderSectionAlt(chatLook, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final FiniteAnimationSpec rememberUiValue(Segment segment, Composer composer, int changed) {
        composer.startReplaceGroup(-1129174842);
        FiniteAnimationSpec finiteAnimationSpec = ((Boolean)(segment.getTargetState())).booleanValue() ? ComposeInteraction.tween(110, 0, EasingKt.getFastOutSlowInEasing(), 2) : ComposeInteraction.tween(70, 0, EasingKt.getFastOutLinearInEasing(), 2);
        composer.endReplaceGroup();
        return finiteAnimationSpec;
    }

    public static final Unit resolveTarget(CustomChatOverlayUi.PopupPlacementState popupPlacementState, androidx.compose.runtime.State state, GraphicsLayerScope graphicsLayerScope) {
        float amount = MathHelpersKt.lerp(0.95F, 1.0F, getFactor(state));
        graphicsLayerScope.setAlpha(getFactor(state));
        graphicsLayerScope.setScaleX(amount);
        graphicsLayerScope.setScaleY(amount);
        ComposeGraphicsReflectBridge.GraphicsLayerScope_setTransformOrigin___ExYCQ(graphicsLayerScope, TransformOriginKt.TransformOrigin(1.0F, popupPlacementState.isPlaceAbove() ? 1.0F : 0.0F));
        return Unit.INSTANCE;
    }

    public static final Unit resolveCustomChatFeatureSecondary(CustomChatFeature customChatFeature, LayoutCoordinates layoutCoordinates) {
        customChatFeature.setLayoutCoordsPrimary(layoutCoordinates);
        return Unit.INSTANCE;
    }

    public static final Unit renderContentPrimary(ChatLook chatLook, int changed, Composer composer, int primaryChanged) {
        renderSectionAlt(chatLook, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolvePlaceable(Placeable placeable, int changed, int primaryChanged, PlacementScope placementScope) {
        ComposeLayout.place(placementScope, placeable, changed, primaryChanged, 0.0F, 4);
        return Unit.INSTANCE;
    }

    public static final MeasureResult resolveMeasureResult(CustomChatOverlayUi.PopupPlacementState popupPlacementState, MeasureScope measureScope, Measurable measurable, Constraints constraints) {
        Placeable placeable = ComposeLayout.measure(measurable, ComposeTextUnitReflectBridge.Constraints_copy_Zbe2FdA$default(ComposeUnits.constraintsUnbox(constraints), 0, 0, 0, 0, 10, null));
        Rect uiStateCached = CustomChatFeature.INSTANCE.getUiStateCached();
        int changed = 2;
        int index = 0;
        int sizeDp = ComposeUiReflectBridge.MeasureScope_roundToPx_0680j_4(measureScope, ComposeUnits.dp((float) changed));
        changed = MathKt.roundToInt(uiStateCached.getTop()) - sizeDp - placeable.getHeight();
        index = MathKt.roundToInt(uiStateCached.getBottom()) + sizeDp;
        popupPlacementState.setPlaceAbove(changed >= 0 || index + placeable.getHeight() > ComposeUnits.constraintsMaxHeight(ComposeUnits.constraintsUnbox(constraints)));
        int count = RangesKt.coerceAtLeast(MathKt.roundToInt(uiStateCached.getRight()) - placeable.getWidth(), 0);
        int primaryCount = popupPlacementState.isPlaceAbove() ? RangesKt.coerceAtLeast(changed, 0) : index;
        return ComposeLayout.layout(measureScope, ComposeUnits.constraintsMaxWidth(ComposeUnits.constraintsUnbox(constraints)), ComposeUnits.constraintsMaxHeight(ComposeUnits.constraintsUnbox(constraints)), null, ((kotlin.jvm.functions.Function1) placementScope -> CustomChatOverlayUi.resolvePlaceable(placeable, count, primaryCount, (androidx.compose.ui.layout.Placeable.PlacementScope) placementScope)), 4);
    }

    public static final Unit resolveAllEnum(ChatChannelTab chatChannelTab) {
        CustomChatFeature.INSTANCE.applyChatChannelTab(chatChannelTab);
        return Unit.INSTANCE;
    }

    public static final Unit renderContentAlt(ChatChannelTab chatChannelTab, boolean enabled, int changed, Composer composer, int primaryChanged) {
        renderSectionAlt(chatChannelTab, enabled, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolvePlaceable(Placeable placeable, int changed, PlacementScope placementScope) {
        ComposeLayout.place(placementScope, placeable, 0, changed, 0.0F, 4);
        return Unit.INSTANCE;
    }

    public static final MeasureResult resolveMeasureResultAlt(long colorValue, MeasureScope measureScope, Measurable measurable, Constraints constraints) {
        Placeable placeable = ComposeLayout.measure(measurable, ComposeTextUnitReflectBridge.Constraints_copy_Zbe2FdA$default(ComposeUnits.constraintsUnbox(constraints), 0, 0, 0, Integer.MAX_VALUE, 3, null));
        int changed = ComposeTextUnitReflectBridge.Constraints_getHasBoundedHeight_impl(ComposeUnits.constraintsUnbox(constraints)) ? ComposeUnits.constraintsMaxHeight(ComposeUnits.constraintsUnbox(constraints)) : placeable.getHeight();
        int index = placeable.get(AlignmentLineKt.getFirstBaseline());
        float amount = 0.3115F * ComposeUiReflectBridge.MeasureScope_toPx__R2X_6o(measureScope, colorValue);
        int count = index == Integer.MIN_VALUE ? (changed - placeable.getHeight()) / 2 : MathKt.roundToInt((float) changed / 2.0F - (float) index + amount);
        return ComposeLayout.layout(measureScope, placeable.getWidth(), changed, null, ((kotlin.jvm.functions.Function1) placementScope -> CustomChatOverlayUi.resolvePlaceable(placeable, count, (androidx.compose.ui.layout.Placeable.PlacementScope) placementScope)), 4);
    }

    public static final Unit resolvePlaceablePrimary(Placeable placeable, int changed, PlacementScope placementScope) {
        ComposeLayout.place(placementScope, placeable, 0, changed - placeable.getHeight(), 0.0F, 4);
        return Unit.INSTANCE;
    }

    public static final MeasureResult resolveMeasureResult(MeasureScope measureScope, Measurable measurable, Constraints constraints) {
        Placeable placeable = ComposeLayout.measure(measurable, ComposeUnits.constraintsUnbox(constraints));
        float amount = CustomChatFeature.INSTANCE.isUiStateExtra() ? CustomChatFeature.INSTANCE.getProgressState() : 1.0F;
        float height = (float) placeable.getHeight();
        float primaryAmount = amount >= 1.0F ? height : MathHelpersKt.lerp(CustomChatFeature.INSTANCE.getProgressStatePrimary(), height, amount);
        float progressStateActive = CustomChatFeature.INSTANCE.getProgressStateActive();
        int changed = MathKt.roundToInt(progressStateActive >= 1.0F ? primaryAmount : MathHelpersKt.lerp(CustomChatFeature.INSTANCE.getRatio(), primaryAmount, EasingKt.getFastOutSlowInEasing().transform(progressStateActive)));
        return ComposeLayout.layout(measureScope, placeable.getWidth(), changed, null, ((kotlin.jvm.functions.Function1) placementScope -> CustomChatOverlayUi.resolvePlaceablePrimary(placeable, changed, (androidx.compose.ui.layout.Placeable.PlacementScope) placementScope)), 4);
    }

    public static final float resolveFactorAlt(ChatMessageEntry chatMessageEntry, CustomChatFeature customChatFeature) {
        return chatMessageEntry.transformRatio(customChatFeature.getProgressStateSecondary(), customChatFeature.isUiStateExtra());
    }

    public static final float resolveFactorPrimary(ChatMessageEntry chatMessageEntry, CustomChatFeature customChatFeature) {
        return chatMessageEntry.transformRatioPrimary(customChatFeature.getProgressStateSecondary(), customChatFeature.isUiStateExtra()) * customChatFeature.getUiState().getTextOpacity();
    }

    public static final Unit resolveTarget(ChatMessageEntry chatMessageEntry, IntSize intSize) {
        long colorValue = ComposeUnits.intSizeUnbox(intSize);
        chatMessageEntry.setCountPrimary((int) (colorValue & 4294967295L));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentExtra(ChatMessageEntry chatMessageEntry, ChatLook chatLook, int changed, Composer composer, int primaryChanged) {
        renderSectionExtra(chatMessageEntry, chatLook, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final float resolveFactorPrimary() {
        return CustomChatFeature.INSTANCE.getUiState().getTextOpacity();
    }

    public static final Unit renderContent(ChatMessageEntry chatMessageEntry, ChatLook chatLook, float dimension, int changed, Composer composer, int primaryChanged) {
        renderSection(chatMessageEntry, chatLook, dimension, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentAlt(ChatMessageEntry chatMessageEntry, ChatLook chatLook, androidx.compose.runtime.State state, Modifier modifier, int changed, Composer composer, int primaryChanged) {
        renderSectionAlt(chatMessageEntry, chatLook, state, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolveGraphicsLayerScopePrimary(GraphicsLayerScope graphicsLayerScope) {
        graphicsLayerScope.setAlpha(CustomChatFeature.INSTANCE.getProgressState());
        return Unit.INSTANCE;
    }

    public static final Unit renderContentAlt(ChatLook chatLook, float dimension, float primaryDimension, int changed, Composer composer, int primaryChanged) {
        renderSectionAlt(chatLook, dimension, primaryDimension, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolvePlaceableSecondary(Placeable placeable, int changed, PlacementScope placementScope) {
        ComposeLayout.place(placementScope, placeable, 0, changed - placeable.getHeight(), 0.0F, 4);
        return Unit.INSTANCE;
    }

    public static final MeasureResult resolveMeasureResultExtra(androidx.compose.runtime.State state, MeasureScope measureScope, Measurable measurable, Constraints constraints) {
        Placeable placeable = ComposeLayout.measure(measurable, ComposeUnits.constraintsUnbox(constraints));
        int currentValue = MathKt.roundToInt((float) placeable.getHeight() * KotlinReflectBridge.unboxFloat(state.getValue()));
        return ComposeLayout.layout(measureScope, placeable.getWidth(), currentValue, null, ((kotlin.jvm.functions.Function1) placementScope -> CustomChatOverlayUi.resolvePlaceableSecondary(placeable, currentValue, (androidx.compose.ui.layout.Placeable.PlacementScope) placementScope)), 4);
    }

    public static final Unit getStateHolder(androidx.compose.runtime.State state, GraphicsLayerScope graphicsLayerScope) {
        graphicsLayerScope.setAlpha(KotlinReflectBridge.unboxFloat(state.getValue()));
        ComposeGraphicsReflectBridge.GraphicsLayerScope_setCompositingStrategy_aDBOjCE(graphicsLayerScope, ComposeGraphicsReflectBridge.CompositingStrategy$Companion_getModulateAlpha__NrFUSI(androidx.compose.ui.graphics.CompositingStrategy.Companion));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentPrimary(ChatMessageEntry chatMessageEntry, ChatLook chatLook, androidx.compose.runtime.State state, Modifier modifier, int changed, Composer composer, int primaryChanged) {
        renderSectionPrimary(chatMessageEntry, chatLook, state, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final int resolveCount(TextRun textRun) {
        Integer color = textRun.getColor();
        int changed;
        if (color != null) {
            changed = color;
        } else {
            DynamicTextEffect effect = textRun.getEffect();
            Integer count = effect != null ? effect.getFallbackColor() : null;
            changed = count != null ? count : 16777215;
        }
        return changed;
    }

    public static final DisposableEffectResult createDisposableEffectResult(ChatTextLayoutCache chatTextLayoutCache, DisposableEffectScope disposableEffectScope) {
        return new CustomChatOverlayUi.PrimaryHolder(chatTextLayoutCache);
    }

    public static final Unit resolveTargetAlt(ChatTextLayoutCache chatTextLayoutCache, LayoutCoordinates layoutCoordinates) {
        chatTextLayoutCache.setLayoutCoords(layoutCoordinates);
        return Unit.INSTANCE;
    }

    public static final Unit resolveTargetExtra(ChatTextLayoutCache chatTextLayoutCache, TextLayoutResult textLayoutResult) {
        chatTextLayoutCache.setTextLayout(textLayoutResult);
        return Unit.INSTANCE;
    }

    public static final Unit renderContentSecondary(ChatTextLayoutCache chatTextLayoutCache, TextStyle textStyle, int changed, Composer composer, int primaryChanged) {
        renderSectionSecondary(chatTextLayoutCache, textStyle, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolvePlaceableAlternate(Placeable placeable, int changed, PlacementScope placementScope) {
        ComposeLayout.place(placementScope, placeable, changed, 0, 0.0F, 4);
        return Unit.INSTANCE;
    }

    public static final MeasureResult resolveMeasureResultSecondary(ChatTextLayoutCache chatTextLayoutCache, MeasureScope measureScope, Measurable measurable, Constraints constraints) {
        int changed = RangesKt.coerceAtMost(MathKt.roundToInt(chatTextLayoutCache.getRatio() * measureScope.getDensity()), ComposeUnits.constraintsMaxWidth(ComposeUnits.constraintsUnbox(constraints)));
        Placeable placeable = ComposeLayout.measure(measurable, ComposeTextUnitReflectBridge.Constraints_copy_Zbe2FdA$default(ComposeUnits.constraintsUnbox(constraints), 0, ComposeUnits.constraintsMaxWidth(ComposeUnits.constraintsUnbox(constraints)) - changed, 0, 0, 12, null));
        Float factor = chatTextLayoutCache.getFactor();
        int index = factor == null ? changed : RangesKt.coerceIn(MathKt.roundToInt(factor * measureScope.getDensity() - (float) placeable.getWidth() / 2.0F), 0, Math.max(0, ComposeUnits.constraintsMaxWidth(ComposeUnits.constraintsUnbox(constraints)) - placeable.getWidth()));
        return ComposeLayout.layout(measureScope, ComposeUnits.constraintsMaxWidth(ComposeUnits.constraintsUnbox(constraints)), placeable.getHeight(), null, ((kotlin.jvm.functions.Function1) placementScope -> CustomChatOverlayUi.resolvePlaceableAlternate(placeable, index, (androidx.compose.ui.layout.Placeable.PlacementScope) placementScope)), 4);
    }

    public static final DisposableEffectResult createDisposableEffectResultAlt(ChatMessageEntry chatMessageEntry, DisposableEffectScope disposableEffectScope) {
        return new CustomChatOverlayUi.SecondaryHolder(chatMessageEntry);
    }

    public static final Unit resolvePlaceable(Placeable placeable, PlacementScope placementScope) {
        ComposeLayout.place(placementScope, placeable, 0, 0, 0.0F, 4);
        return Unit.INSTANCE;
    }

    public static final MeasureResult resolveMeasureResult(ChatMessageEntry chatMessageEntry, ChatLook chatLook, MeasureScope measureScope, Measurable measurable, Constraints constraints) {
        chatMessageEntry.applyCount((int) ((float) ComposeUnits.constraintsMaxWidth(ComposeUnits.constraintsUnbox(constraints)) / measureScope.getDensity()));
        int changed = MathKt.roundToInt((float) (chatMessageEntry.getItems().size() * chatLook.getLineHeight()) * measureScope.getDensity());
        Placeable placeable = ComposeLayout.measure(measurable, ComposeTextUnitReflectBridge.Constraints$Companion_fixed_JhjzzOo(Constraints.Companion, ComposeUnits.constraintsMaxWidth(ComposeUnits.constraintsUnbox(constraints)), changed));
        return ComposeLayout.layout(measureScope, placeable.getWidth(), changed, null, ((kotlin.jvm.functions.Function1) placementScope -> CustomChatOverlayUi.resolvePlaceable(placeable, (androidx.compose.ui.layout.Placeable.PlacementScope) placementScope)), 4);
    }

    public static final Unit resolveTargetSecondary(ChatMessageEntry chatMessageEntry, LayoutCoordinates layoutCoordinates) {
        chatMessageEntry.setLayoutCoords(layoutCoordinates);
        return Unit.INSTANCE;
    }

    public static final Unit getStateHolder(androidx.compose.runtime.State state, ChatLook chatLook, ChatMessageEntry chatMessageEntry, GuiGraphicsExtractor graphics, float dimension, float primaryDimension) {
        int currentValue = ARGB.white(KotlinReflectBridge.unboxFloat(state.getValue()));
        if (ARGB.alpha(currentValue) < 4) {
            return Unit.INSTANCE;
        } else {
            Matrix3x2fStack matrix3x2fStack = graphics.pose();
            matrix3x2fStack.pushMatrix();
            matrix3x2fStack.scale(chatLook.getScale());
            Iterator it = chatMessageEntry.getItems().iterator();
            int index = 0;
            while (it.hasNext()) {
                int count = index++;
                FormattedCharSequence formattedCharSequence = (FormattedCharSequence) it.next();
                graphics.text(MinecraftAccessor.getInstance().font, formattedCharSequence, 0, count * chatLook.getLineHeight() + chatLook.getTextTop(), currentValue, true);
            }
            matrix3x2fStack.popMatrix();
            return Unit.INSTANCE;
        }
    }

    public static final Unit renderContentSecondary(ChatMessageEntry chatMessageEntry, ChatLook chatLook, androidx.compose.runtime.State state, Modifier modifier, int changed, Composer composer, int primaryChanged) {
        renderSectionSecondary(chatMessageEntry, chatLook, state, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolveCustomChatFeature(CustomChatFeature customChatFeature, long colorValue, long primaryColorValue, DrawScope drawScope) {
        long secondaryColorValue = ComposeGraphics.drawScopeSize(drawScope);
        int changed = (int) (secondaryColorValue & 4294967295L);
        ChatBoundsMetrics chatBoundsMetrics = customChatFeature.computeChatBoundsMetrics(Float.intBitsToFloat(changed));
        if (chatBoundsMetrics == null) {
            return Unit.INSTANCE;
        } else {
            ChatBoundsMetrics primaryChatBoundsMetrics = chatBoundsMetrics;
            byte sizeDp = 0;
            float pxValue = ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp(2.0F));
            sizeDp = 3;
            float primarySizeDp = ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp((float) sizeDp));
            long activeColorValue = ComposeGraphics.drawScopeSize(drawScope);
            int index = (int) (activeColorValue >> 32);
            float amount = Float.intBitsToFloat(index) - primarySizeDp - pxValue;
            float primaryAmount = pxValue / (float) 2;
            long currentColorValue = (long) Float.floatToRawIntBits(primaryAmount);
            long targetColorValue = (long) Float.floatToRawIntBits(primaryAmount);
            long innerColorValue = ComposeUnits.cornerRadius(currentColorValue << 32 | targetColorValue & 4294967295L);
            currentColorValue = (long) Float.floatToRawIntBits(amount);
            targetColorValue = (long) Float.floatToRawIntBits(primarySizeDp);
            long outerColorValue = ComposeUnits.offset(currentColorValue << 32 | targetColorValue & 4294967295L);
            long nextColorValue = ComposeGraphics.drawScopeSize(drawScope);
            int count = (int) (nextColorValue & 4294967295L);
            float secondaryAmount = Float.intBitsToFloat(count) - (float) 2 * primarySizeDp;
            currentColorValue = (long) Float.floatToRawIntBits(pxValue);
            targetColorValue = (long) Float.floatToRawIntBits(secondaryAmount);
            ComposeGraphics.drawRoundRect(drawScope, colorValue, outerColorValue, ComposeUnits.sizeRaw(currentColorValue << 32 | targetColorValue & 4294967295L), innerColorValue, null, 0.0F, null, 0, 240);
            float ratio = primaryChatBoundsMetrics.getRatio();
            currentColorValue = (long) Float.floatToRawIntBits(amount);
            targetColorValue = (long) Float.floatToRawIntBits(ratio);
            outerColorValue = ComposeUnits.offset(currentColorValue << 32 | targetColorValue & 4294967295L);
            float ratioPrimary = primaryChatBoundsMetrics.getRatioPrimary();
            currentColorValue = (long) Float.floatToRawIntBits(pxValue);
            targetColorValue = (long) Float.floatToRawIntBits(ratioPrimary);
            ComposeGraphics.drawRoundRect(drawScope, primaryColorValue, outerColorValue, ComposeUnits.sizeRaw(currentColorValue << 32 | targetColorValue & 4294967295L), innerColorValue, null, 0.0F, null, 0, 240);
            return Unit.INSTANCE;
        }
    }

    public static final Unit renderContentExtra(Modifier modifier, int changed, Composer composer, int primaryChanged) {
        renderSectionExtra(modifier, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final long resolveTimestampPrimary(TextRun textRun, DynamicTextContext dynamicTextContext, long colorValue) {
        return resolveTimestamp(textRun, dynamicTextContext, colorValue);
    }

    public static final void renderSectionPrimary(ChatMessageEntry chatMessageEntry, ChatLook chatLook, Composer composer, int changed) {
        renderSectionExtra(chatMessageEntry, chatLook, composer, changed);
    }

    static {
        byte dpAmount = 3;
        CORNER_SHAPE = ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) dpAmount));
        dpAmount = 2;
        PRIMARY_CORNER_SHAPE = ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) dpAmount));
    }

    public static final class ActionEntry implements Function1 {

        public final Function1 transformCallback;

        public final List items;

        public ActionEntry(Function1 primaryTransformCallback, List primaryItems) {
            this.transformCallback = primaryTransformCallback;
            this.items = primaryItems;
        }

        public final Object getCount(int changed) {
            return this.transformCallback.invoke(this.items.get(changed));
        }

        @Override
        public Object invoke(Object entry) {
            return this.getCount(((Number) entry).intValue());
        }
    }

    public static final class Holder implements Function0 {

        public final Transition transition;

        public Holder(Transition primaryTransition) {
            this.transition = primaryTransition;
        }

        public final Segment getSegment() {
            return this.transition.getSegment();
        }

        @Override
        public Object invoke() {
            return this.getSegment();
        }
    }

    

    public static final class StateData implements Function1 {

        public final DynamicTextContext clientClass;

        public final long timestamp;

        public StateData(DynamicTextContext dynamicTextContext, long primaryTimestamp) {
            this.clientClass = dynamicTextContext;
            this.timestamp = primaryTimestamp;
        }

        public final long resolveTimestamp(TextRun textRun) {
            return CustomChatOverlayUi.resolveTimestampPrimary(textRun, this.clientClass, this.timestamp);
        }

        @Override
        public Object invoke(Object entry) {
            return ComposeGraphics.colorBox(this.resolveTimestamp((TextRun) entry));
        }
    }

    public static final class PrimaryHolder implements DisposableEffectResult {

        public final ChatTextLayoutCache clientClass;

        public PrimaryHolder(ChatTextLayoutCache chatTextLayoutCache) {
            this.clientClass = chatTextLayoutCache;
        }

        @Override
        public void dispose() {
            this.clientClass.resetState();
        }
    }

    public static final class PrimaryActionEntry implements Function1 {

        public final Function1 transformCallback;

        public final List items;

        public PrimaryActionEntry(Function1 primaryTransformCallback, List primaryItems) {
            this.transformCallback = primaryTransformCallback;
            this.items = primaryItems;
        }

        public final Object getCount(int changed) {
            return this.transformCallback.invoke(this.items.get(changed));
        }

        @Override
        public Object invoke(Object entry) {
            return this.getCount(((Number) entry).intValue());
        }
    }

    public static final class SecondaryHolder implements DisposableEffectResult {

        public final ChatMessageEntry clientClass;

        public SecondaryHolder(ChatMessageEntry chatEntry) {
            this.clientClass = chatEntry;
        }

        @Override
        public void dispose() {
            this.clientClass.setLayoutCoords(null);
        }
    }

    public static final class AlternateHolder implements Function0 {

        public final Transition transition;

        public AlternateHolder(Transition primaryTransition) {
            this.transition = primaryTransition;
        }

        @Override
        public final Object invoke() {
            return this.transition.getTargetState();
        }
    }


    public static final class FallbackHolder implements Function1 {

        public static final CustomChatOverlayUi.FallbackHolder INSTANCE = new CustomChatOverlayUi.FallbackHolder();

        public final Void resolveVoid(Object entry) {
            return null;
        }

        @Override
        public Object invoke(Object entry) {
            return this.resolveVoid(entry);
        }
    }

    public static final class AndroidxCompose implements Function4 {

        public final List items;

        public final ChatLook clientClass;

        public AndroidxCompose(List primaryItems, ChatLook chatLook) {
            this.items = primaryItems;
            this.clientClass = chatLook;
        }

        @Composable
        public final void renderSection(LazyItemScope lazyItemScope, int itemIndex, Composer composer, int changed) {
            int index = changed;
            if ((changed & 6) == 0) {
                index = changed | (composer.changed(lazyItemScope) ? 4 : 2);
            }
            if ((changed & 48) == 0) {
                index |= composer.changed(itemIndex) ? 32 : 16;
            }
            if (composer.shouldExecute((index & 147) != 146, index & 1)) {
                if (ComposerKt.isTraceInProgress()) {
                    ComposerKt.traceEventStart(802480018, index, -1, "androidx.compose.foundation.lazy.items.<anonymous> (LazyDsl.kt:179)");
                }
                Object entry = this.items.get(itemIndex);
                int count = 14 & index;
                ChatMessageEntry chatMessageEntry = (ChatMessageEntry) entry;
                composer.startReplaceGroup(-469692545);
                CustomChatOverlayUi.renderSectionPrimary(chatMessageEntry, this.clientClass, composer, ChatMessageEntry.COUNT | 14 & count >> 3 | ChatLook.COUNT << 3);
                composer.endReplaceGroup();
                if (ComposerKt.isTraceInProgress()) {
                    ComposerKt.traceEventEnd();
                }
            } else {
                composer.skipToGroupEnd();
            }
        }

        @Override
        public Object invoke(Object entry, Object primaryEntry, Object secondaryEntry, Object activeEntry) {
            this.renderSection((LazyItemScope) entry, ((Number) primaryEntry).intValue(), (Composer) secondaryEntry, ((Number) activeEntry).intValue());
            return Unit.INSTANCE;
        }
    }

   public final static class PopupPlacementState {
      public boolean placeAbove = true;

      public final boolean isPlaceAbove() {
         return this.placeAbove;
      }

      public final void setPlaceAbove(boolean primaryPlaceAbove) {
         this.placeAbove = primaryPlaceAbove;
      }
   }
}
