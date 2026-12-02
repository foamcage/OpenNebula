package zip.nebula.client.ui.hud.overlay;

import androidx.compose.animation.core.EasingKt;
import androidx.compose.animation.core.FiniteAnimationSpec;
import androidx.compose.animation.core.MutableTransitionState;
import androidx.compose.animation.core.Transition;
import androidx.compose.animation.core.Transition.Segment;
import androidx.compose.foundation.lazy.LazyListScope;
import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.DisposableEffectResult;
import androidx.compose.runtime.DisposableEffectScope;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.State;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.geometry.Rect;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.graphics.CompositingStrategy;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.graphics.TransformOriginKt;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import androidx.compose.ui.layout.LayoutCoordinates;
import androidx.compose.ui.layout.LayoutCoordinatesKt;
import androidx.compose.ui.layout.LayoutModifierKt;
import androidx.compose.ui.layout.Measurable;
import androidx.compose.ui.layout.MeasureResult;
import androidx.compose.ui.layout.MeasureScope;
import androidx.compose.ui.layout.Placeable;
import androidx.compose.ui.layout.Placeable.PlacementScope;
import androidx.compose.ui.text.TextLayoutResult;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.font.FontWeight;
import androidx.compose.ui.unit.Constraints;
import androidx.compose.ui.unit.IntSize;
import androidx.compose.ui.unit.TextUnitKt;
import androidx.compose.ui.util.MathHelpersKt;
import java.util.List;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function3;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import zip.nebula.client.feature.visuals.hud.ChatChannelTab;
import zip.nebula.client.feature.visuals.hud.ChatLook;
import zip.nebula.client.feature.visuals.hud.ChatMessageEntry;
import zip.nebula.client.feature.visuals.hud.ChatTextLayoutCache;
import zip.nebula.client.feature.visuals.hud.CustomChatFeature;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.text.DynamicTextContext;
import zip.nebula.client.ui.text.DynamicTextEffect;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.BlurContainers;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.text.TextRun;

public final class CustomChatOverlayUi {

    public static final RoundedCornerShape CORNER_SHAPE;

    public static final RoundedCornerShape PRIMARY_CORNER_SHAPE;

    public static final TextStyle labelTextStyle = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(
        NebulaTypography.INSTANCE.getBODY_STYLE(), 0L, TextUnitKt.getSp(8), FontWeight.Companion.getMedium(),
        null, null, null, null, 0L, null, null, null, 0L, null, null, null, 0, 0, 0L,
        null, null, null, 0, 0, null, 16777209, null
    );

    static {
        CORNER_SHAPE = ComposeGraphics.roundedCornerShape(ComposeUnits.dp(3.0F));
        PRIMARY_CORNER_SHAPE = ComposeGraphics.roundedCornerShape(ComposeUnits.dp(2.0F));
    }

    public static final RoundedCornerShape getCORNER_SHAPE() {
        return CORNER_SHAPE;
    }

    public static final RoundedCornerShape getPRIMARY_CORNER_SHAPE() {
        return PRIMARY_CORNER_SHAPE;
    }

    @Composable
    public static final Modifier rememberUiValue(Modifier modifier, ChatLook chatLook, Composer composer, int changed) {
        Modifier blurMod = chatLook.isBlur()
            ? BlurContainers.backdropBlur(Modifier.Companion, ComposeUnits.dp(3.0F), 20.0F)
            : Modifier.Companion;
        Modifier bgMod = ComposeGraphics.background(
            modifier.then(blurMod),
            ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.background(composer, 6), chatLook.getBackground()),
            CORNER_SHAPE
        );
        return ComposeGraphics.border(
            bgMod, ComposeUnits.dp(0.5F), ThemeColors.INSTANCE.divider(composer, 6), CORNER_SHAPE
        );
    }

    @Composable
    static final Modifier rememberUiValueAlt(Modifier modifier, float dimension, Composer composer, int changed) {
        long dividerColor = ThemeColors.INSTANCE.divider(composer, 6);
        Modifier bgMod = ComposeGraphics.background(
            modifier,
            ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer, 6), 0.04F * dimension),
            PRIMARY_CORNER_SHAPE
        );
        return ComposeGraphics.border(
            bgMod,
            ComposeUnits.dp(0.5F),
            ComposeGraphics.colorWithAlpha(dividerColor, ComposeGraphics.colorAlpha(dividerColor) * dimension),
            PRIMARY_CORNER_SHAPE
        );
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final FiniteAnimationSpec rememberUiValue(Segment segment, Composer composer, int changed) {
        composer.startReplaceGroup(-1129174842);
        FiniteAnimationSpec spec = ((Boolean) segment.getTargetState())
            ? ComposeInteraction.tween(110, 0, EasingKt.getFastOutSlowInEasing(), 2)
            : ComposeInteraction.tween(70, 0, EasingKt.getFastOutLinearInEasing(), 2);
        composer.endReplaceGroup();
        return spec;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSection(Composer primaryComposer, int changed) {
        CustomChatOverlayRootUi.renderChatOverlayRoot(primaryComposer, changed);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSection(
        ChatLook chatLook, List list, float dimension, float primaryDimension, Composer composer, int changed
    ) {
        CustomChatMessageUi.renderMessageListSection(chatLook, list, dimension, primaryDimension, composer, changed);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSection(float dimension, Composer composer, int changed) {
        CustomChatMessageUi.renderEmptyChannelHint(dimension, composer, changed);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSection(ChatLook chatLook, Modifier modifier, Composer composer, int changed) {
        CustomChatPopupUi.renderFilterButton(chatLook, modifier, composer, changed);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSection(ChatMessageEntry entry, ChatLook chatLook, float dimension, Composer composer, int changed) {
        CustomChatMessageUi.renderPinnedMessageRow(entry, chatLook, dimension, composer, changed);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionAlt(ChatLook chatLook, Composer composer, int changed) {
        CustomChatOverlayUiSections.renderSectionAlt(chatLook, composer, changed);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionAlt(ChatChannelTab tab, boolean enabled, Composer composer, int changed) {
        CustomChatPopupUi.renderChannelTabItem(tab, enabled, composer, changed);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionAlt(
        ChatMessageEntry entry, ChatLook chatLook, State state, Modifier modifier, Composer composer, int changed
    ) {
        CustomChatMessageUi.renderMessageByFont(entry, chatLook, state, modifier, composer, changed);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionAlt(
        ChatLook chatLook, float dimension, float primaryDimension, Composer composer, int changed
    ) {
        CustomChatPopupUi.renderInputFooterBar(chatLook, dimension, primaryDimension, composer, changed);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionPrimary(
        ChatMessageEntry entry, ChatLook chatLook, State state, Modifier modifier, Composer composer, int changed
    ) {
        CustomChatMessageUi.renderNebulaMessage(entry, chatLook, state, modifier, composer, changed);
    }

    public static final void renderSectionPrimary(
        ChatMessageEntry entry, ChatLook chatLook, Composer composer, int changed
    ) {
        renderSectionExtra(entry, chatLook, composer, changed);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionSecondary(ChatTextLayoutCache cache, TextStyle textStyle, Composer composer, int changed) {
        CustomChatOverlayUiSections.renderSectionSecondary(cache, textStyle, composer, changed);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionSecondary(
        ChatMessageEntry entry, ChatLook chatLook, State state, Modifier modifier, Composer composer, int changed
    ) {
        CustomChatMessageUi.renderMinecraftMessage(entry, chatLook, state, modifier, composer, changed);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionExtra(ChatMessageEntry entry, ChatLook chatLook, Composer composer, int changed) {
        CustomChatMessageUi.renderLazyMessageRow(entry, chatLook, composer, changed);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionExtra(Modifier modifier, Composer composer, int changed) {
        CustomChatPopupUi.renderChatScrollbar(modifier, composer, changed);
    }

    static final Modifier resolveModifier(Modifier modifier, PopupPlacementState popupPlacementState) {
        return LayoutModifierKt.layout(
            modifier,
            (Function3) (s, m, c) -> resolveMeasureResult(popupPlacementState, (MeasureScope) s, (Measurable) m, (Constraints) c)
        );
    }

    public static final Modifier resolveModifierAlt(Modifier modifier, long colorValue) {
        return LayoutModifierKt.layout(
            modifier,
            (Function3) (s, m, c) -> resolveMeasureResultAlt(colorValue, (MeasureScope) s, (Measurable) m, (Constraints) c)
        );
    }

    static final Modifier resolveModifier(Modifier modifier) {
        return LayoutModifierKt.layout(
            modifier,
            (Function3) (s, m, c) -> resolveMeasureResult((MeasureScope) s, (Measurable) m, (Constraints) c)
        );
    }

    static final Modifier resolveModifierExtra(Modifier modifier, State state) {
        return LayoutModifierKt.layout(
            ClipKt.clipToBounds(modifier),
            (Function3) (s, m, c) -> resolveMeasureResultExtra(state, (MeasureScope) s, (Measurable) m, (Constraints) c)
        );
    }

    static final Modifier resolveModifierSecondary(Modifier modifier, ChatTextLayoutCache cache) {
        return LayoutModifierKt.layout(
            modifier,
            (Function3) (s, m, c) -> resolveMeasureResultSecondary(cache, (MeasureScope) s, (Measurable) m, (Constraints) c)
        );
    }

    public static Modifier valueWithDefaults(Modifier modifier, long colorValue, int changed, Object entry) {
        if ((changed & 1) != 0) {
            colorValue = TextUnitKt.getSp(8);
        }
        return resolveModifierAlt(modifier, colorValue);
    }

    static final long resolveTimestamp(TextRun textRun, DynamicTextContext dynamicTextContext, long colorValue) {
        DynamicTextEffect effect = textRun.getEffect();
        int rgb;
        if (effect != null) {
            rgb = dynamicTextContext != null
                ? effect.computeColorArgb(dynamicTextContext)
                : effect.getFallbackColor();
        } else {
            Integer color = textRun.getColor();
            if (color == null) {
                return colorValue;
            }
            rgb = color;
        }
        return ColorKt.Color(4278190080L | (long) rgb);
    }

    public static final long resolveTimestampPrimary(
        TextRun textRun, DynamicTextContext dynamicTextContext, long colorValue
    ) {
        return resolveTimestamp(textRun, dynamicTextContext, colorValue);
    }

    public static final Rect resolveBoundsRect(LayoutCoordinates layoutCoordinates) {
        if (layoutCoordinates == null || !layoutCoordinates.isAttached()) {
            return Rect.Companion.getZero();
        }
        return ComposeTextUnitReflectBridge.RectKt_Rect_tz77jQw(
            LayoutCoordinatesKt.positionInRoot(layoutCoordinates),
            ComposeTextUnitReflectBridge.IntSizeKt_toSize_ozmzZPI(
                ComposeUiReflectBridge.LayoutCoordinates_getSize_YbymL2g(layoutCoordinates)
            )
        );
    }

    static final boolean isStateHolder(State state) {
        return (Boolean) state.getValue();
    }

    static final float getFactor(State state) {
        return KotlinReflectBridge.unboxFloat(state.getValue());
    }

    static final boolean isStateHolderPrimary(State state) {
        return (Boolean) state.getValue();
    }

    public static final Unit resolveCustomChatFeature(
        CustomChatFeature customChatFeature, GraphicsLayerScope graphicsLayerScope
    ) {
        graphicsLayerScope.setAlpha(customChatFeature.getProgressStateFallback());
        return Unit.INSTANCE;
    }

    public static final Unit resolveCustomChatFeatureAlt(
        CustomChatFeature customChatFeature, LayoutCoordinates layoutCoordinates
    ) {
        customChatFeature.setLayoutCoords(layoutCoordinates);
        return Unit.INSTANCE;
    }

    public static final Unit resolveCustomChatFeaturePrimary(
        CustomChatFeature customChatFeature, GraphicsLayerScope graphicsLayerScope
    ) {
        graphicsLayerScope.setAlpha(customChatFeature.getProgressStateActive());
        return Unit.INSTANCE;
    }

    public static final Unit resolveCustomChatFeaturePrimaryAlt(
        CustomChatFeature customChatFeature, LayoutCoordinates layoutCoordinates
    ) {
        customChatFeature.setUiStateCached(resolveBoundsRect(layoutCoordinates));
        return Unit.INSTANCE;
    }

    public static final Unit resolveCustomChatFeatureSecondary(
        CustomChatFeature customChatFeature, LayoutCoordinates layoutCoordinates
    ) {
        customChatFeature.setLayoutCoordsPrimary(layoutCoordinates);
        return Unit.INSTANCE;
    }

    public static final Unit resolveCustomChatFeature(
        CustomChatFeature customChatFeature, long trackColor, long thumbColor, DrawScope drawScope
    ) {
        return CustomChatPopupUi.drawChatScrollbar(customChatFeature, trackColor, thumbColor, drawScope);
    }

    public static final Object resolveTarget(ChatMessageEntry chatMessageEntry) {
        return chatMessageEntry.getTimestamp();
    }

    public static final Unit resolveItems(List list, ChatLook chatLook, LazyListScope lazyListScope) {
        return CustomChatOverlayRootUi.populateChatItems(list, chatLook, lazyListScope);
    }

    public static final Unit resolveFactor(float dimension, GraphicsLayerScope graphicsLayerScope) {
        graphicsLayerScope.setAlpha(dimension);
        return Unit.INSTANCE;
    }

    public static final float resolveFactor() {
        return CustomChatFeature.INSTANCE.getProgressState();
    }

    public static final float resolveFactorAlt(ChatMessageEntry entry, CustomChatFeature feature) {
        return entry.transformRatio(feature.getProgressStateSecondary(), feature.isUiStateExtra());
    }

    public static final float resolveFactorPrimary(ChatMessageEntry entry, CustomChatFeature feature) {
        return entry.transformRatioPrimary(feature.getProgressStateSecondary(), feature.isUiStateExtra())
            * feature.getUiState().getTextOpacity();
    }

    public static final float resolveFactorPrimary() {
        return CustomChatFeature.INSTANCE.getUiState().getTextOpacity();
    }

    public static final Unit resolveGraphicsLayerScope(GraphicsLayerScope graphicsLayerScope) {
        graphicsLayerScope.setAlpha(CustomChatFeature.INSTANCE.getProgressStateActive());
        return Unit.INSTANCE;
    }

    public static final Unit resolveGraphicsLayerScopePrimary(GraphicsLayerScope graphicsLayerScope) {
        graphicsLayerScope.setAlpha(CustomChatFeature.INSTANCE.getProgressState());
        return Unit.INSTANCE;
    }

    public static final Unit resolveMutableTransitionState(
        MutableTransitionState mutableTransitionState, CustomChatFeature customChatFeature
    ) {
        mutableTransitionState.setTargetState(customChatFeature.isUiStateActive());
        return Unit.INSTANCE;
    }

    public static final Unit resolveTarget(
        PopupPlacementState popupPlacementState, State state, GraphicsLayerScope graphicsLayerScope
    ) {
        float scale = MathHelpersKt.lerp(0.95F, 1.0F, getFactor(state));
        graphicsLayerScope.setAlpha(getFactor(state));
        graphicsLayerScope.setScaleX(scale);
        graphicsLayerScope.setScaleY(scale);
        ComposeGraphicsReflectBridge.GraphicsLayerScope_setTransformOrigin___ExYCQ(
            graphicsLayerScope, TransformOriginKt.TransformOrigin(1.0F, popupPlacementState.isPlaceAbove() ? 1.0F : 0.0F)
        );
        return Unit.INSTANCE;
    }

    public static final Unit resolveTarget(ChatMessageEntry entry, IntSize intSize) {
        long rawSize = ComposeUnits.intSizeUnbox(intSize);
        entry.setCountPrimary((int) (rawSize & 0xFFFFFFFFL));
        return Unit.INSTANCE;
    }

    public static final Unit resolveTargetAlt(ChatTextLayoutCache cache, LayoutCoordinates layoutCoordinates) {
        cache.setLayoutCoords(layoutCoordinates);
        return Unit.INSTANCE;
    }

    public static final Unit resolveTargetExtra(ChatTextLayoutCache cache, TextLayoutResult textLayoutResult) {
        cache.setTextLayout(textLayoutResult);
        return Unit.INSTANCE;
    }

    public static final Unit resolveTargetSecondary(ChatMessageEntry entry, LayoutCoordinates layoutCoordinates) {
        entry.setLayoutCoords(layoutCoordinates);
        return Unit.INSTANCE;
    }

    public static final Unit resolveAllEnum(ChatChannelTab chatChannelTab) {
        CustomChatFeature.INSTANCE.applyChatChannelTab(chatChannelTab);
        return Unit.INSTANCE;
    }

    public static final int resolveCount(TextRun textRun) {
        Integer explicitColor = textRun.getColor();
        if (explicitColor != null) {
            return explicitColor;
        }
        DynamicTextEffect effect = textRun.getEffect();
        Integer fallback = effect != null ? effect.getFallbackColor() : null;
        return fallback != null ? fallback : 16777215;
    }

    public static final DisposableEffectResult createDisposableEffectResult(
        ChatTextLayoutCache cache, DisposableEffectScope scope
    ) {
        return new CustomChatOverlayRootUi.PrimaryHolder(cache);
    }

    public static final DisposableEffectResult createDisposableEffectResultAlt(
        ChatMessageEntry entry, DisposableEffectScope scope
    ) {
        return new CustomChatOverlayRootUi.SecondaryHolder(entry);
    }

    public static final Unit getStateHolder(State state, GraphicsLayerScope graphicsLayerScope) {
        graphicsLayerScope.setAlpha(KotlinReflectBridge.unboxFloat(state.getValue()));
        ComposeGraphicsReflectBridge.GraphicsLayerScope_setCompositingStrategy_aDBOjCE(
            graphicsLayerScope,
            ComposeGraphicsReflectBridge.CompositingStrategy$Companion_getModulateAlpha__NrFUSI(
                CompositingStrategy.Companion
            )
        );
        return Unit.INSTANCE;
    }

    public static final Unit getStateHolder(
        State state, ChatLook chatLook, ChatMessageEntry entry,
        GuiGraphicsExtractor graphics, float w, float h
    ) {
        return CustomChatMessageUi.drawMinecraftMessageLines(state, chatLook, entry, graphics);
    }

    public static final Unit resolvePlaceable(Placeable placeable, int x, int y, PlacementScope scope) {
        ComposeLayout.place(scope, placeable, x, y, 0.0F, 4);
        return Unit.INSTANCE;
    }

    public static final Unit resolvePlaceable(Placeable placeable, int y, PlacementScope scope) {
        ComposeLayout.place(scope, placeable, 0, y, 0.0F, 4);
        return Unit.INSTANCE;
    }

    public static final Unit resolvePlaceable(Placeable placeable, PlacementScope scope) {
        ComposeLayout.place(scope, placeable, 0, 0, 0.0F, 4);
        return Unit.INSTANCE;
    }

    public static final Unit resolvePlaceablePrimary(Placeable placeable, int h, PlacementScope scope) {
        ComposeLayout.place(scope, placeable, 0, h - placeable.getHeight(), 0.0F, 4);
        return Unit.INSTANCE;
    }

    public static final Unit resolvePlaceableSecondary(Placeable placeable, int h, PlacementScope scope) {
        ComposeLayout.place(scope, placeable, 0, h - placeable.getHeight(), 0.0F, 4);
        return Unit.INSTANCE;
    }

    public static final Unit resolvePlaceableAlternate(Placeable placeable, int x, PlacementScope scope) {
        ComposeLayout.place(scope, placeable, x, 0, 0.0F, 4);
        return Unit.INSTANCE;
    }

    public static final MeasureResult resolveMeasureResult(
        PopupPlacementState state, MeasureScope scope, Measurable measurable, Constraints constraints
    ) {
        return CustomChatPopupUi.resolvePopupMeasureResult(state, scope, measurable, constraints);
    }

    public static final MeasureResult resolveMeasureResultAlt(
        long colorValue, MeasureScope scope, Measurable measurable, Constraints constraints
    ) {
        return CustomChatPopupUi.resolveBaselineMeasureResult(colorValue, scope, measurable, constraints);
    }

    public static final MeasureResult resolveMeasureResult(
        MeasureScope scope, Measurable measurable, Constraints constraints
    ) {
        return CustomChatPopupUi.resolveChatListMeasureResult(scope, measurable, constraints);
    }

    public static final MeasureResult resolveMeasureResultExtra(
        State state, MeasureScope scope, Measurable measurable, Constraints constraints
    ) {
        return CustomChatPopupUi.resolveClipProgressMeasureResult(state, scope, measurable, constraints);
    }

    public static final MeasureResult resolveMeasureResultSecondary(
        ChatTextLayoutCache cache, MeasureScope scope, Measurable measurable, Constraints constraints
    ) {
        return CustomChatPopupUi.resolveTextLineMeasureResult(cache, scope, measurable, constraints);
    }

    public static final MeasureResult resolveMeasureResult(
        ChatMessageEntry entry, ChatLook chatLook, MeasureScope scope, Measurable measurable, Constraints constraints
    ) {
        return CustomChatPopupUi.resolveMinecraftMessageMeasureResult(entry, chatLook, scope, measurable, constraints);
    }

    public static final Unit renderContent(int changed, Composer composer, int primaryChanged) {
        renderSection(composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(
        ChatLook chatLook, List list, float dimension, float primaryDimension,
        int changed, Composer composer, int primaryChanged
    ) {
        renderSection(chatLook, list, dimension, primaryDimension, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(float dimension, int changed, Composer composer, int primaryChanged) {
        renderSection(dimension, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(ChatLook chatLook, Modifier modifier, int changed, Composer composer, int primaryChanged) {
        renderSection(chatLook, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(
        ChatMessageEntry entry, ChatLook chatLook, float dimension, int changed, Composer composer, int primaryChanged
    ) {
        renderSection(entry, chatLook, dimension, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentAlt(ChatLook chatLook, int changed, Composer composer, int primaryChanged) {
        renderSectionAlt(chatLook, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentAlt(
        ChatChannelTab tab, boolean enabled, int changed, Composer composer, int primaryChanged
    ) {
        renderSectionAlt(tab, enabled, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentAlt(
        ChatMessageEntry entry, ChatLook chatLook, State state, Modifier modifier,
        int changed, Composer composer, int primaryChanged
    ) {
        renderSectionAlt(entry, chatLook, state, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentAlt(
        ChatLook chatLook, float dimension, float primaryDimension, int changed, Composer composer, int primaryChanged
    ) {
        renderSectionAlt(chatLook, dimension, primaryDimension, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentPrimary(ChatLook chatLook, int changed, Composer composer, int primaryChanged) {
        renderSectionAlt(chatLook, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentPrimary(
        ChatMessageEntry entry, ChatLook chatLook, State state, Modifier modifier,
        int changed, Composer composer, int primaryChanged
    ) {
        renderSectionPrimary(entry, chatLook, state, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentSecondary(
        ChatTextLayoutCache cache, TextStyle textStyle, int changed, Composer composer, int primaryChanged
    ) {
        renderSectionSecondary(cache, textStyle, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentSecondary(
        ChatMessageEntry entry, ChatLook chatLook, State state, Modifier modifier,
        int changed, Composer composer, int primaryChanged
    ) {
        renderSectionSecondary(entry, chatLook, state, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentExtra(
        ChatMessageEntry entry, ChatLook chatLook, int changed, Composer composer, int primaryChanged
    ) {
        renderSectionExtra(entry, chatLook, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentExtra(Modifier modifier, int changed, Composer composer, int primaryChanged) {
        renderSectionExtra(modifier, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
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

    public static final class PopupPlacementState {

        public boolean placeAbove = true;

        public final boolean isPlaceAbove() {
            return this.placeAbove;
        }

        public final void setPlaceAbove(boolean primaryPlaceAbove) {
            this.placeAbove = primaryPlaceAbove;
        }
    }
}
