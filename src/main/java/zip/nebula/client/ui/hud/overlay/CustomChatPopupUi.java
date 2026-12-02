package zip.nebula.client.ui.hud.overlay;

import androidx.compose.animation.core.EasingKt;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.draw.DrawModifierKt;
import androidx.compose.ui.geometry.Rect;
import androidx.compose.ui.graphics.GraphicsLayerModifierKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.AlignmentLineKt;
import androidx.compose.ui.layout.LayoutCoordinates;
import androidx.compose.ui.layout.Measurable;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.layout.MeasureResult;
import androidx.compose.ui.layout.MeasureScope;
import androidx.compose.ui.layout.OnGloballyPositionedModifierKt;
import androidx.compose.ui.layout.Placeable;
import androidx.compose.ui.layout.Placeable.PlacementScope;
import androidx.compose.ui.unit.Constraints;
import androidx.compose.ui.util.MathHelpersKt;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import zip.nebula.client.feature.visuals.hud.ChatBoundsMetrics;
import zip.nebula.client.feature.visuals.hud.ChatChannelTab;
import zip.nebula.client.feature.visuals.hud.ChatLook;
import zip.nebula.client.feature.visuals.hud.ChatMessageEntry;
import zip.nebula.client.feature.visuals.hud.ChatTextLayoutCache;
import zip.nebula.client.feature.visuals.hud.CustomChatFeature;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

final class CustomChatPopupUi {

    private CustomChatPopupUi() {
    }

    private static int dirtyFlag(Composer composer, int flags, int stabilityMask, Object value, int trueBit, int falseBit) {
        boolean changed = (flags & stabilityMask) == 0 ? composer.changed(value) : composer.changedInstance(value);
        return changed ? trueBit : falseBit;
    }

    private static long packOffset(float x, float y) {
        long rawX = (long) Float.floatToRawIntBits(x);
        long rawY = (long) Float.floatToRawIntBits(y);
        return ComposeUnits.offset(rawX << 32 | rawY & 0xFFFFFFFFL);
    }

    private static long packSize(float w, float h) {
        long rawW = (long) Float.floatToRawIntBits(w);
        long rawH = (long) Float.floatToRawIntBits(h);
        return ComposeUnits.sizeRaw(rawW << 32 | rawH & 0xFFFFFFFFL);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static void renderFilterButton(ChatLook chatLook, Modifier modifier, Composer composer, int changed) {
        Composer primaryComposer = composer.startRestartGroup(648997748);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | dirtyFlag(primaryComposer, changed, 8, chatLook, 4, 2);
        }
        if ((changed & 48) == 0) {
            index |= primaryComposer.changed(modifier) ? 32 : 16;
        }
        if (primaryComposer.shouldExecute((index & 19) != 18, index & 1)) {
            MutableInteractionSource interactionSource = ComposeStateUtils.remember(
                primaryComposer, InteractionSourceKt::MutableInteractionSource
            );
            State hoverState = HoverInteractionKt.collectIsHoveredAsState(interactionSource, primaryComposer, 6);
            long contentColor;
            if (!CustomChatOverlayUi.isStateHolder(hoverState) && !CustomChatFeature.INSTANCE.isUiStateActive()) {
                primaryComposer.startReplaceGroup(916587526);
                contentColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(primaryComposer, 6), 0.6F);
                primaryComposer.endReplaceGroup();
            } else {
                primaryComposer.startReplaceGroup(916586143);
                contentColor = ThemeColors.INSTANCE.onBackground(primaryComposer, 6);
                primaryComposer.endReplaceGroup();
            }
            Function1 onPositioned = ComposeStateUtils.remember(
                primaryComposer,
                () -> (Function1) coords ->
                    CustomChatOverlayUi.resolveCustomChatFeaturePrimaryAlt(CustomChatFeature.INSTANCE, (LayoutCoordinates) coords)
            );
            Modifier positionedMod = ComposeUiReflectBridge.SizeKt_requiredHeight_3ABfNKs(
                OnGloballyPositionedModifierKt.onGloballyPositioned(modifier, onPositioned), ComposeUnits.dp(10.0F)
            );
            Modifier hoverableMod = ComposeInteraction.pointerHoverIcon(
                ComposeInteraction.hoverable(
                    ClipKt.clip(
                        CustomChatOverlayUi.rememberUiValue(
                            ComposeUiReflectBridge.AnimationModifierKt_animateContentSize$default(
                                ComposeLayout.widthIn(positionedMod, ComposeUnits.dp(10.0F), 0.0F, 2),
                                ComposeInteraction.tween(160, 0, null, 6), null, 2, null
                            ),
                            chatLook,
                            primaryComposer,
                            ChatLook.COUNT << 3 | 112 & index << 3
                        ),
                        CustomChatOverlayUi.CORNER_SHAPE
                    ),
                    interactionSource,
                    false,
                    2
                ),
                PointerIcon.Companion.getHand(),
                false,
                2
            );
            Function0 onToggleMenu = ComposeStateUtils.remember(
                primaryComposer,
                () -> (Function0) () -> {
                    CustomChatFeature.INSTANCE.updateStateFallback();
                    return Unit.INSTANCE;
                }
            );
            Modifier rowMod = ComposeLayout.paddingHVDefault(
                ComposeInteraction.clickable(hoverableMod, interactionSource, null, false, null, null, onToggleMenu, 28),
                ComposeUnits.dp(2.0F),
                0.0F,
                2
            );
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                Arrangement.INSTANCE.getCenter(), Alignment.Companion.getCenterVertically(), primaryComposer, 54
            );
            ComposeLayoutHelpers.beginLayoutNode(primaryComposer, rowPolicy, rowMod);
            if (CustomChatFeature.INSTANCE.getUiStateSecondary() != ChatChannelTab.All) {
                primaryComposer.startReplaceGroup(-1997947485);
                String tabLabel = CustomChatFeature.INSTANCE.getUiStateSecondary().getLabel();
                Modifier labelMod = CustomChatOverlayUi.valueWithDefaults(
                    ComposeLayout.paddingLTRB(Modifier.Companion, ComposeUnits.dp(2.0F), 0.0F, 0.0F, 0.0F, 14),
                    0L, 1, null
                );
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    tabLabel, labelMod, contentColor, null, 0L, null, null, null, 0L, null, null, 0L,
                    0, false, 0, 0, null, CustomChatOverlayUi.labelTextStyle,
                    primaryComposer, 0, 12582912, 131064
                );
                primaryComposer.endReplaceGroup();
            } else {
                primaryComposer.startReplaceGroup(-1806719374);
                primaryComposer.endReplaceGroup();
            }
            Painter filterIcon = ComposeImageResources.rememberIconPainter("ellipsis-vertical", primaryComposer, 6);
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(
                filterIcon, "Chat filter", ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(7.0F)),
                contentColor, primaryComposer, 432 | Painter.$stable, 0
            );
            primaryComposer.endNode();
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (recomposer, rechanged) -> CustomChatOverlayUi.renderContent(
                chatLook, modifier, changed, (Composer) recomposer, ((Number) rechanged).intValue()
            ));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static void renderChannelTabItem(ChatChannelTab chatChannelTab, boolean selected, Composer composer, int changed) {
        Composer primaryComposer = composer.startRestartGroup(-2104893837);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (primaryComposer.changed(chatChannelTab.ordinal()) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= primaryComposer.changed(selected) ? 32 : 16;
        }
        if (primaryComposer.shouldExecute((index & 19) != 18, index & 1)) {
            MutableInteractionSource interactionSource = (MutableInteractionSource) ComposeStateUtils.remember(
                primaryComposer, InteractionSourceKt::MutableInteractionSource
            );
            State hoverState = HoverInteractionKt.collectIsHoveredAsState(interactionSource, primaryComposer, 6);
            long rowBgColor;
            if (selected) {
                primaryComposer.startReplaceGroup(126627046);
                rowBgColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(primaryComposer, 6), 0.14F);
                primaryComposer.endReplaceGroup();
            } else if (CustomChatOverlayUi.isStateHolderPrimary(hoverState)) {
                primaryComposer.startReplaceGroup(126628934);
                rowBgColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(primaryComposer, 6), 0.06F);
                primaryComposer.endReplaceGroup();
            } else {
                primaryComposer.startReplaceGroup(126630270);
                primaryComposer.endReplaceGroup();
                rowBgColor = ComposeGraphics.colorTransparent();
            }
            long textColor;
            if (selected) {
                primaryComposer.startReplaceGroup(126632608);
                textColor = ThemeColors.INSTANCE.primary(primaryComposer, 6);
                primaryComposer.endReplaceGroup();
            } else if (CustomChatOverlayUi.isStateHolderPrimary(hoverState)) {
                primaryComposer.startReplaceGroup(126634046);
                textColor = ThemeColors.INSTANCE.onBackground(primaryComposer, 6);
                primaryComposer.endReplaceGroup();
            } else {
                primaryComposer.startReplaceGroup(126635328);
                textColor = ThemeColors.INSTANCE.onSurface(primaryComposer, 6);
                primaryComposer.endReplaceGroup();
            }
            Modifier hoverMod = ComposeInteraction.pointerHoverIcon(
                ComposeInteraction.hoverable(
                    ComposeGraphics.background(
                        ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                        rowBgColor,
                        CustomChatOverlayUi.PRIMARY_CORNER_SHAPE
                    ),
                    interactionSource,
                    false,
                    2
                ),
                PointerIcon.Companion.getHand(),
                false,
                2
            );
            Function0 onSelectTab = ComposeStateUtils.remember(
                primaryComposer, (index & 14) == 4,
                () -> (Function0) () -> CustomChatOverlayUi.resolveAllEnum(chatChannelTab)
            );
            Modifier itemMod = ComposeLayout.paddingLTRB(
                ComposeLayout.height(
                    ComposeInteraction.clickable(hoverMod, interactionSource, null, false, null, null, onSelectTab, 28),
                    ComposeUnits.dp(12.0F)
                ),
                ComposeUnits.dp(4.0F), 0.0F, ComposeUnits.dp(12.0F), 0.0F, 10
            );
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                chatChannelTab.getLabel(),
                CustomChatOverlayUi.valueWithDefaults(itemMod, 0L, 1, null),
                textColor, null, 0L, null, null, null, 0L, null, null, 0L,
                0, false, 0, 0, null, CustomChatOverlayUi.labelTextStyle,
                primaryComposer, 0, 12582912, 131064
            );
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (recomposer, rechanged) -> CustomChatOverlayUi.renderContentAlt(
                chatChannelTab, selected, changed, (Composer) recomposer, ((Number) rechanged).intValue()
            ));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static void renderInputFooterBar(ChatLook chatLook, float progress, float outerPad, Composer composer, int changed) {
        Composer primaryComposer = composer.startRestartGroup(-1556510675);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | dirtyFlag(primaryComposer, changed, 8, chatLook, 4, 2);
        }
        if ((changed & 48) == 0) {
            index |= primaryComposer.changed(progress) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            index |= primaryComposer.changed(outerPad) ? 256 : 128;
        }
        if (primaryComposer.shouldExecute((index & 147) != 146, index & 1)) {
            Modifier paddedWidth = ComposeLayout.fillMaxWidth(
                ComposeLayout.paddingAll(Modifier.Companion, outerPad), 0.0F, 1
            );
            float barHeight = ComposeUnits.dp(CustomChatFeature.INSTANCE.getProgressStateAlt() * progress);
            Modifier boxMod = ClipKt.clip(
                CustomChatOverlayUi.rememberUiValueAlt(
                    ComposeLayout.height(paddedWidth, barHeight), progress, primaryComposer, 112 & index
                ),
                CustomChatOverlayUi.PRIMARY_CORNER_SHAPE
            );
            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenterEnd(), false);
            ComposeLayoutHelpers.beginLayoutNode(primaryComposer, boxPolicy, boxMod);
            Modifier filterPad = ComposeLayout.paddingLTRB(
                Modifier.Companion, 0.0F, 0.0F, ComposeUnits.dp(1.0F), 0.0F, 11
            );
            Function1 alphaLayer = ComposeStateUtils.remember(
                primaryComposer,
                () -> (Function1) scope ->
                    CustomChatOverlayUi.resolveGraphicsLayerScopePrimary((GraphicsLayerScope) scope)
            );
            renderFilterButton(
                chatLook, GraphicsLayerModifierKt.graphicsLayer(filterPad, alphaLayer),
                primaryComposer, 48 | ChatLook.COUNT | 14 & index
            );
            primaryComposer.endNode();
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (recomposer, rechanged) -> CustomChatOverlayUi.renderContentAlt(
                chatLook, progress, outerPad, changed, (Composer) recomposer, ((Number) rechanged).intValue()
            ));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static void renderChatScrollbar(Modifier modifier, Composer composer, int changed) {
        Composer primaryComposer = composer.startRestartGroup(410064959);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (primaryComposer.changed(modifier) ? 4 : 2);
        }
        if (primaryComposer.shouldExecute((index & 3) != 2, index & 1)) {
            long trackColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(primaryComposer, 6), 0.08F);
            long thumbColor;
            if (CustomChatFeature.INSTANCE.isUiStateNext()) {
                primaryComposer.startReplaceGroup(-1064559796);
                thumbColor = ThemeColors.INSTANCE.primary(primaryComposer, 6);
                primaryComposer.endReplaceGroup();
            } else if (CustomChatFeature.INSTANCE.isUiStateAlt()) {
                primaryComposer.startReplaceGroup(-1064557583);
                thumbColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(primaryComposer, 6), 0.7F);
                primaryComposer.endReplaceGroup();
            } else {
                primaryComposer.startReplaceGroup(-1064555630);
                thumbColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(primaryComposer, 6), 0.35F);
                primaryComposer.endReplaceGroup();
            }
            boolean drawDirty = primaryComposer.changed(trackColor) | primaryComposer.changed(thumbColor);
            Function1 drawBehind = ComposeStateUtils.remember(
                primaryComposer, drawDirty,
                () -> (Function1) drawScope ->
                    CustomChatOverlayUi.resolveCustomChatFeature(CustomChatFeature.INSTANCE, trackColor, thumbColor, (DrawScope) drawScope)
            );
            SpacerKt.Spacer(DrawModifierKt.drawBehind(modifier, drawBehind), primaryComposer, 0);
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (recomposer, rechanged) -> CustomChatOverlayUi.renderContentExtra(
                modifier, changed, (Composer) recomposer, ((Number) rechanged).intValue()
            ));
        }
    }

    static Unit drawChatScrollbar(
        CustomChatFeature chatFeature, long trackColor, long thumbColor, DrawScope drawScope
    ) {
        long scopeSize = ComposeGraphics.drawScopeSize(drawScope);
        float scopeW = Float.intBitsToFloat((int) (scopeSize >> 32));
        float scopeH = Float.intBitsToFloat((int) (scopeSize & 0xFFFFFFFFL));
        ChatBoundsMetrics metrics = chatFeature.computeChatBoundsMetrics(scopeH);
        if (metrics == null) {
            return Unit.INSTANCE;
        }
        float barWidth = ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp(2.0F));
        float margin = ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp(3.0F));
        float barX = scopeW - margin - barWidth;
        float halfBar = barWidth / 2.0F;
        long rawRadius = (long) Float.floatToRawIntBits(halfBar);
        long cornerRadius = ComposeUnits.cornerRadius(rawRadius << 32 | rawRadius & 0xFFFFFFFFL);
        long trackOffset = packOffset(barX, margin);
        long trackSize = packSize(barWidth, scopeH - 2.0F * margin);
        ComposeGraphics.drawRoundRect(
            drawScope, trackColor, trackOffset, trackSize, cornerRadius, null, 0.0F, null, 0, 240
        );
        long thumbOffset = packOffset(barX, metrics.getRatio());
        long thumbSize = packSize(barWidth, metrics.getRatioPrimary());
        ComposeGraphics.drawRoundRect(
            drawScope, thumbColor, thumbOffset, thumbSize, cornerRadius, null, 0.0F, null, 0, 240
        );
        return Unit.INSTANCE;
    }

    static MeasureResult resolvePopupMeasureResult(
        CustomChatOverlayUi.PopupPlacementState placementState,
        MeasureScope measureScope,
        Measurable measurable,
        Constraints constraints
    ) {
        long rawConstraints = ComposeUnits.constraintsUnbox(constraints);
        Placeable placeable = ComposeLayout.measure(
            measurable,
            ComposeTextUnitReflectBridge.Constraints_copy_Zbe2FdA$default(rawConstraints, 0, 0, 0, 0, 10, null)
        );
        Rect anchorBounds = CustomChatFeature.INSTANCE.getUiStateCached();
        int gapPx = ComposeUiReflectBridge.MeasureScope_roundToPx_0680j_4(measureScope, ComposeUnits.dp(2.0F));
        int aboveY = MathKt.roundToInt(anchorBounds.getTop()) - gapPx - placeable.getHeight();
        int belowY = MathKt.roundToInt(anchorBounds.getBottom()) + gapPx;
        int maxH = ComposeUnits.constraintsMaxHeight(rawConstraints);
        placementState.setPlaceAbove(aboveY >= 0 || belowY + placeable.getHeight() > maxH);
        int posX = RangesKt.coerceAtLeast(MathKt.roundToInt(anchorBounds.getRight()) - placeable.getWidth(), 0);
        int posY = placementState.isPlaceAbove() ? RangesKt.coerceAtLeast(aboveY, 0) : belowY;
        return ComposeLayout.layout(
            measureScope,
            ComposeUnits.constraintsMaxWidth(rawConstraints),
            maxH,
            null,
            (Function1) scope -> CustomChatOverlayUi.resolvePlaceable(placeable, posX, posY, (PlacementScope) scope),
            4
        );
    }

    static MeasureResult resolveBaselineMeasureResult(
        long fontSizeSp, MeasureScope measureScope, Measurable measurable, Constraints constraints
    ) {
        long rawConstraints = ComposeUnits.constraintsUnbox(constraints);
        Placeable placeable = ComposeLayout.measure(
            measurable,
            ComposeTextUnitReflectBridge.Constraints_copy_Zbe2FdA$default(
                rawConstraints, 0, 0, 0, Integer.MAX_VALUE, 3, null
            )
        );
        int boxHeight = ComposeTextUnitReflectBridge.Constraints_getHasBoundedHeight_impl(rawConstraints)
            ? ComposeUnits.constraintsMaxHeight(rawConstraints)
            : placeable.getHeight();
        int firstBaseline = placeable.get(AlignmentLineKt.getFirstBaseline());
        float capOffset = 0.3115F * ComposeUiReflectBridge.MeasureScope_toPx__R2X_6o(measureScope, fontSizeSp);
        int offsetY = firstBaseline == Integer.MIN_VALUE
            ? (boxHeight - placeable.getHeight()) / 2
            : MathKt.roundToInt((float) boxHeight / 2.0F - (float) firstBaseline + capOffset);
        return ComposeLayout.layout(
            measureScope,
            placeable.getWidth(),
            boxHeight,
            null,
            (Function1) scope -> CustomChatOverlayUi.resolvePlaceable(placeable, offsetY, (PlacementScope) scope),
            4
        );
    }

    static MeasureResult resolveChatListMeasureResult(
        MeasureScope measureScope, Measurable measurable, Constraints constraints
    ) {
        Placeable placeable = ComposeLayout.measure(measurable, ComposeUnits.constraintsUnbox(constraints));
        float expandProgress = CustomChatFeature.INSTANCE.isUiStateExtra()
            ? CustomChatFeature.INSTANCE.getProgressState()
            : 1.0F;
        float fullHeight = (float) placeable.getHeight();
        float expandedHeight = expandProgress >= 1.0F
            ? fullHeight
            : MathHelpersKt.lerp(CustomChatFeature.INSTANCE.getProgressStatePrimary(), fullHeight, expandProgress);
        float activeProgress = CustomChatFeature.INSTANCE.getProgressStateActive();
        float finalHeightF = activeProgress >= 1.0F
            ? expandedHeight
            : MathHelpersKt.lerp(
                CustomChatFeature.INSTANCE.getRatio(),
                expandedHeight,
                EasingKt.getFastOutSlowInEasing().transform(activeProgress)
            );
        int layoutHeight = MathKt.roundToInt(finalHeightF);
        return ComposeLayout.layout(
            measureScope,
            placeable.getWidth(),
            layoutHeight,
            null,
            (Function1) scope ->
                CustomChatOverlayUi.resolvePlaceablePrimary(placeable, layoutHeight, (PlacementScope) scope),
            4
        );
    }

    static MeasureResult resolveClipProgressMeasureResult(
        State state, MeasureScope measureScope, Measurable measurable, Constraints constraints
    ) {
        Placeable placeable = ComposeLayout.measure(measurable, ComposeUnits.constraintsUnbox(constraints));
        int currentHeight = MathKt.roundToInt(
            (float) placeable.getHeight() * KotlinReflectBridge.unboxFloat(state.getValue())
        );
        return ComposeLayout.layout(
            measureScope,
            placeable.getWidth(),
            currentHeight,
            null,
            (Function1) scope ->
                CustomChatOverlayUi.resolvePlaceableSecondary(placeable, currentHeight, (PlacementScope) scope),
            4
        );
    }

    static MeasureResult resolveTextLineMeasureResult(
        ChatTextLayoutCache cache, MeasureScope measureScope, Measurable measurable, Constraints constraints
    ) {
        long rawConstraints = ComposeUnits.constraintsUnbox(constraints);
        int maxW = ComposeUnits.constraintsMaxWidth(rawConstraints);
        int indentPx = RangesKt.coerceAtMost(MathKt.roundToInt(cache.getRatio() * measureScope.getDensity()), maxW);
        Placeable placeable = ComposeLayout.measure(
            measurable,
            ComposeTextUnitReflectBridge.Constraints_copy_Zbe2FdA$default(
                rawConstraints, 0, maxW - indentPx, 0, 0, 12, null
            )
        );
        Float centerFactor = cache.getFactor();
        int offsetX = centerFactor == null
            ? indentPx
            : RangesKt.coerceIn(
                MathKt.roundToInt(centerFactor * measureScope.getDensity() - (float) placeable.getWidth() / 2.0F),
                0,
                Math.max(0, maxW - placeable.getWidth())
            );
        return ComposeLayout.layout(
            measureScope,
            maxW,
            placeable.getHeight(),
            null,
            (Function1) scope ->
                CustomChatOverlayUi.resolvePlaceableAlternate(placeable, offsetX, (PlacementScope) scope),
            4
        );
    }

    static MeasureResult resolveMinecraftMessageMeasureResult(
        ChatMessageEntry entry, ChatLook chatLook, MeasureScope measureScope, Measurable measurable, Constraints constraints
    ) {
        int maxW = ComposeUnits.constraintsMaxWidth(ComposeUnits.constraintsUnbox(constraints));
        entry.applyCount((int) ((float) maxW / measureScope.getDensity()));
        int totalHeight = MathKt.roundToInt(
            (float) (entry.getItems().size() * chatLook.getLineHeight()) * measureScope.getDensity()
        );
        Placeable placeable = ComposeLayout.measure(
            measurable,
            ComposeTextUnitReflectBridge.Constraints$Companion_fixed_JhjzzOo(Constraints.Companion, maxW, totalHeight)
        );
        return ComposeLayout.layout(
            measureScope,
            placeable.getWidth(),
            totalHeight,
            null,
            (Function1) scope -> CustomChatOverlayUi.resolvePlaceable(placeable, (PlacementScope) scope),
            4
        );
    }
}
