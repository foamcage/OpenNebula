package zip.nebula.client.ui.widget.primitive;

import androidx.compose.animation.core.AnimateAsStateKt;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.foundation.shape.RoundedCornerShapeKt;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.graphics.GraphicsLayerModifierKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.MeasurePolicy;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

public final class NebulaButtonPrimitives {

    private NebulaButtonPrimitives() {
    }

    public static void renderToggleSwitch(
        boolean checked,
        Function1 callback,
        Modifier modifier,
        boolean enabled,
        Composer composer,
        int idx,
        int defaultFlags
    ) {
        Composer composer2 = composer.startRestartGroup(162761320);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(checked) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(callback) ? 32 : 16;
        }
        if ((defaultFlags & 4) != 0) {
            index |= 384;
        } else if ((idx & 384) == 0) {
            index |= composer2.changed(modifier) ? 256 : 128;
        }
        if ((defaultFlags & 8) != 0) {
            index |= 3072;
        } else if ((idx & 3072) == 0) {
            index |= composer2.changed(enabled) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            if ((defaultFlags & 4) != 0) {
                modifier = Modifier.Companion;
            }
            if ((defaultFlags & 8) != 0) {
                enabled = true;
            }
            Object rememberedSource = composer2.rememberedValue();
            if (rememberedSource == Composer.Companion.getEmpty()) {
                rememberedSource = InteractionSourceKt.MutableInteractionSource();
                composer2.updateRememberedValue(rememberedSource);
            }
            MutableInteractionSource interactionSource = (MutableInteractionSource) rememberedSource;
            State hoveredState = HoverInteractionKt.collectIsHoveredAsState(interactionSource, composer2, 6);
            long trackTargetColor;
            if (checked) {
                composer2.startReplaceGroup(1794817909);
                trackTargetColor = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1794819162);
                trackTargetColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.1F);
                composer2.endReplaceGroup();
            }
            State trackColorState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                trackTargetColor, ComposeInteraction.tween(200, 0, null, 6), null, null, composer2, 48, 12
            );
            State thumbOffsetState = AnimateAsStateKt.animateFloatAsState(
                checked ? 1.0F : -1.0F, ComposeInteraction.tween(200, 0, null, 6), 0.0F, null, null, composer2, 48, 28
            );
            Modifier sizedMod = ComposeLayout.height(
                ComposeLayout.width(modifier, ComposeUnits.dp(42.0F)),
                ComposeUnits.dp(22.0F)
            );
            boolean enabledChanged = (index & 7168) == 2048;
            Object cachedLayer = composer2.rememberedValue();
            Function1 layerBlock;
            if (!enabledChanged && cachedLayer != Composer.Companion.getEmpty()) {
                layerBlock = (Function1) cachedLayer;
            } else {
                final boolean capturedEnabled = enabled;
                layerBlock = graphicsLayerScope ->
                    NebulaUiPrimitives.resolveEnabled(capturedEnabled, (GraphicsLayerScope) graphicsLayerScope);
                composer2.updateRememberedValue(layerBlock);
            }
            Modifier trackMod = ComposeInteraction.pointerHoverIcon(
                ComposeInteraction.hoverable(
                    ComposeGraphics.backgroundDefault(
                        ClipKt.clip(
                            GraphicsLayerModifierKt.graphicsLayer(sizedMod, layerBlock),
                            ComposeGraphics.roundedCornerShape(ComposeUnits.dp(11.0F))
                        ),
                        NebulaUiPrimitives.resolveTimestamp(trackColorState),
                        null,
                        2
                    ),
                    interactionSource,
                    false,
                    2
                ),
                enabled ? PointerIcon.Companion.getHand() : PointerIcon.Companion.getDefault(),
                false,
                2
            );
            boolean clickChanged = ((index & 112) == 32) | ((index & 14) == 4);
            Object cachedAction = composer2.rememberedValue();
            Function0 clickAction;
            if (!clickChanged && cachedAction != Composer.Companion.getEmpty()) {
                clickAction = (Function0) cachedAction;
            } else {
                clickAction = () -> NebulaUiPrimitives.resolveTransformCallbackPrimary(callback, checked);
                composer2.updateRememberedValue(clickAction);
            }
            Modifier clickableMod = ComposeLayout.paddingAll(
                ComposeInteraction.clickable(trackMod, interactionSource, null, enabled, null, null, clickAction, 24),
                ComposeUnits.dp(3.0F)
            );
            MeasurePolicy outerPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer2, outerPolicy, clickableMod);
            Modifier innerWrap = ComposeUiReflectBridge.SizeKt_wrapContentWidth$default(
                ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                Alignment.Companion.getCenterHorizontally(),
                false,
                2,
                null
            );
            MeasurePolicy innerPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer2, innerPolicy, innerWrap);
            BoxScope boxScope = BoxScopeInstance.INSTANCE;
            float offsetRange = ComposeUnits.dp(10.0F);
            float factor = NebulaUiPrimitives.getFactor(thumbOffsetState);
            Modifier thumbMod = ComposeLayout.size(
                ComposeUiReflectBridge.OffsetKt_offset_VpY3zN4$default(
                    boxScope.align(Modifier.Companion, Alignment.Companion.getCenter()),
                    ComposeUnits.dp(offsetRange * factor),
                    0.0F,
                    2,
                    null
                ),
                ComposeUnits.dp(16.0F)
            );
            long thumbColor;
            if (checked) {
                composer2.startReplaceGroup(-656420888);
                thumbColor = ThemeColors.INSTANCE.onPrimary(composer2, 6);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-656419926);
                thumbColor = ThemeColors.INSTANCE.surface(composer2, 6);
                composer2.endReplaceGroup();
            }
            Modifier thumbBgMod = ComposeGraphics.background(thumbMod, thumbColor, RoundedCornerShapeKt.getCircleShape());
            long hoverRingColor;
            if (NebulaUiPrimitives.isStateHolderSecondary(hoveredState) && enabled) {
                composer2.startReplaceGroup(-656415506);
                hoverRingColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.2F);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-656414553);
                composer2.endReplaceGroup();
                hoverRingColor = ComposeGraphics.colorTransparent();
            }
            BoxKt.Box(
                ComposeGraphics.background(thumbBgMod, hoverRingColor, RoundedCornerShapeKt.getCircleShape()),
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
            final Modifier capMod = modifier;
            final boolean capEnabled = enabled;
            scopeUpdateScope.updateScope((Function2) (recomposer, rechanged) -> NebulaUiPrimitives.renderContent(
                checked, callback, capMod, capEnabled, idx, defaultFlags,
                (Composer) recomposer, ((Number) rechanged).intValue()
            ));
        }
    }

    public static void renderCheckbox(
        boolean checked,
        Function1 callback,
        Modifier modifier,
        boolean enabled,
        boolean indeterminate,
        Composer composer,
        int idx,
        int defaultFlags
    ) {
        Composer composer2 = composer.startRestartGroup(2001668635);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(checked) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(callback) ? 32 : 16;
        }
        if ((defaultFlags & 4) != 0) {
            index |= 384;
        } else if ((idx & 384) == 0) {
            index |= composer2.changed(modifier) ? 256 : 128;
        }
        if ((defaultFlags & 8) != 0) {
            index |= 3072;
        } else if ((idx & 3072) == 0) {
            index |= composer2.changed(enabled) ? 2048 : 1024;
        }
        if ((defaultFlags & 16) != 0) {
            index |= 24576;
        } else if ((idx & 24576) == 0) {
            index |= composer2.changed(indeterminate) ? 16384 : 8192;
        }
        if (composer2.shouldExecute((index & 9363) != 9362, index & 1)) {
            if ((defaultFlags & 4) != 0) {
                modifier = Modifier.Companion;
            }
            if ((defaultFlags & 8) != 0) {
                enabled = true;
            }
            if ((defaultFlags & 16) != 0) {
                indeterminate = false;
            }
            Object rememberedSource = composer2.rememberedValue();
            if (rememberedSource == Composer.Companion.getEmpty()) {
                rememberedSource = InteractionSourceKt.MutableInteractionSource();
                composer2.updateRememberedValue(rememberedSource);
            }
            MutableInteractionSource interactionSource = (MutableInteractionSource) rememberedSource;
            State hoveredState = HoverInteractionKt.collectIsHoveredAsState(interactionSource, composer2, 6);
            boolean active = checked || indeterminate;
            RoundedCornerShape boxShape = ComposeGraphics.roundedCornerShape(ComposeUnits.dp(5.0F));
            long fillTargetColor;
            if (active) {
                composer2.startReplaceGroup(-541774392);
                fillTargetColor = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-541773138);
                fillTargetColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.05F);
                composer2.endReplaceGroup();
            }
            State fillColorState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                fillTargetColor, ComposeInteraction.tween(150, 0, null, 6), null, null, composer2, 48, 12
            );
            long borderTargetColor;
            if (active) {
                composer2.startReplaceGroup(-541767736);
                borderTargetColor = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
            } else if (NebulaUiPrimitives.isStateHolderAlternate(hoveredState) && enabled) {
                composer2.startReplaceGroup(-541765299);
                borderTargetColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.5F);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-541763218);
                borderTargetColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.35F);
                composer2.endReplaceGroup();
            }
            State borderColorState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                borderTargetColor, ComposeInteraction.tween(150, 0, null, 6), null, null, composer2, 48, 12
            );
            Modifier sizedMod = ComposeLayout.size(modifier, ComposeUnits.dp(18.0F));
            boolean enabledChanged = (index & 7168) == 2048;
            Object cachedLayer = composer2.rememberedValue();
            Function1 layerBlock;
            if (!enabledChanged && cachedLayer != Composer.Companion.getEmpty()) {
                layerBlock = (Function1) cachedLayer;
            } else {
                final boolean capturedEnabled = enabled;
                layerBlock = graphicsLayerScope ->
                    NebulaUiPrimitives.resolveEnabledSecondary(capturedEnabled, (GraphicsLayerScope) graphicsLayerScope);
                composer2.updateRememberedValue(layerBlock);
            }
            Modifier baseBoxMod = ComposeGraphics.border(
                ComposeGraphics.backgroundDefault(
                    ClipKt.clip(GraphicsLayerModifierKt.graphicsLayer(sizedMod, layerBlock), boxShape),
                    NebulaUiPrimitives.resolveTimestampSecondary(fillColorState),
                    null,
                    2
                ),
                ComposeUnits.dp(1.0F),
                NebulaUiPrimitives.resolveTimestampDirect(borderColorState),
                boxShape
            );
            Modifier clickExtension;
            if (callback != null) {
                composer2.startReplaceGroup(385595378);
                boolean clickChanged = ((index & 112) == 32) | ((index & 14) == 4);
                Object cachedAction = composer2.rememberedValue();
                Function0 clickAction;
                if (!clickChanged && cachedAction != Composer.Companion.getEmpty()) {
                    clickAction = (Function0) cachedAction;
                } else {
                    clickAction = () -> NebulaUiPrimitives.resolveTransformCallback(callback, checked);
                    composer2.updateRememberedValue(clickAction);
                }
                clickExtension = ComposeInteraction.pointerHoverIcon(
                    ComposeInteraction.clickable(Modifier.Companion, interactionSource, null, enabled, null, null, clickAction, 24),
                    enabled ? PointerIcon.Companion.getHand() : PointerIcon.Companion.getDefault(),
                    false,
                    2
                );
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(386022775);
                composer2.endReplaceGroup();
                clickExtension = Modifier.Companion;
            }
            Modifier fullMod = baseBoxMod.then(clickExtension);
            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer2, boxPolicy, fullMod);
            if (active) {
                composer2.startReplaceGroup(-597532232);
                Painter painter = ComposeImageResources.rememberIconPainter(indeterminate ? "minus" : "check", composer2, 0);
                long checkColor = ThemeColors.INSTANCE.onPrimary(composer2, 6);
                Modifier iconMod = ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(13.0F));
                ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(
                    painter, null, iconMod, checkColor, composer2, 432 | Painter.$stable, 0
                );
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-597286867);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier capMod = modifier;
            final boolean capEnabled = enabled;
            final boolean capIndeterminate = indeterminate;
            scopeUpdateScope.updateScope((Function2) (recomposer, rechanged) -> NebulaUiPrimitives.renderContent(
                checked, callback, capMod, capEnabled, capIndeterminate, idx, defaultFlags,
                (Composer) recomposer, ((Number) rechanged).intValue()
            ));
        }
    }

    public static void renderIconButton(
        String iconName,
        String contentDescription,
        Function0 action,
        Modifier modifier,
        boolean enabled,
        boolean isDanger,
        boolean isActive,
        float buttonSize,
        float iconSize,
        Composer composer,
        int idx,
        int defaultFlags
    ) {
        Composer composer2 = composer.startRestartGroup(-265661558);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(iconName) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(contentDescription) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(action) ? 256 : 128;
        }
        if ((defaultFlags & 8) != 0) {
            index |= 3072;
        } else if ((idx & 3072) == 0) {
            index |= composer2.changed(modifier) ? 2048 : 1024;
        }
        if ((defaultFlags & 16) != 0) {
            index |= 24576;
        } else if ((idx & 24576) == 0) {
            index |= composer2.changed(enabled) ? 16384 : 8192;
        }
        if ((defaultFlags & 32) != 0) {
            index |= 196608;
        } else if ((idx & 196608) == 0) {
            index |= composer2.changed(isDanger) ? 131072 : 65536;
        }
        if ((defaultFlags & 64) != 0) {
            index |= 1572864;
        } else if ((idx & 1572864) == 0) {
            index |= composer2.changed(isActive) ? 1048576 : 524288;
        }
        if ((defaultFlags & 128) != 0) {
            index |= 12582912;
        } else if ((idx & 12582912) == 0) {
            index |= composer2.changed(buttonSize) ? 8388608 : 4194304;
        }
        if ((defaultFlags & 256) != 0) {
            index |= 100663296;
        } else if ((idx & 100663296) == 0) {
            index |= composer2.changed(iconSize) ? 67108864 : 33554432;
        }
        if (composer2.shouldExecute((index & 38347923) != 38347922, index & 1)) {
            if ((defaultFlags & 8) != 0) {
                modifier = Modifier.Companion;
            }
            if ((defaultFlags & 16) != 0) {
                enabled = true;
            }
            if ((defaultFlags & 32) != 0) {
                isDanger = false;
            }
            if ((defaultFlags & 64) != 0) {
                isActive = false;
            }
            if ((defaultFlags & 128) != 0) {
                buttonSize = NebulaUiPrimitives.FACTOR;
            }
            if ((defaultFlags & 256) != 0) {
                iconSize = ComposeUnits.dp(15.0F);
            }
            MutableInteractionSource interactionSource = (MutableInteractionSource) ComposeStateUtils.remember(
                composer2, InteractionSourceKt::MutableInteractionSource
            );
            State hoveredState = HoverInteractionKt.collectIsHoveredAsState(interactionSource, composer2, 6);
            boolean hovered = NebulaUiPrimitives.isStateHolderExtended(hoveredState) && enabled;
            long accentColor;
            if (isDanger) {
                composer2.startReplaceGroup(-1897670864);
                accentColor = ThemeColors.INSTANCE.error(composer2, 6);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1897670089);
                accentColor = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
            }
            long bgTargetColor;
            if (isActive) {
                composer2.startReplaceGroup(-1897666659);
                composer2.endReplaceGroup();
                bgTargetColor = ComposeGraphics.colorWithAlpha(accentColor, 0.14F);
            } else if (hovered && isDanger) {
                composer2.startReplaceGroup(-1897664739);
                composer2.endReplaceGroup();
                bgTargetColor = ComposeGraphics.colorWithAlpha(accentColor, 0.12F);
            } else if (hovered) {
                composer2.startReplaceGroup(-1897662723);
                bgTargetColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.08F);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1897661259);
                composer2.endReplaceGroup();
                bgTargetColor = ComposeGraphics.colorTransparent();
            }
            State bgColorState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                bgTargetColor, null, null, null, composer2, 0, 14
            );
            long tintTargetColor;
            if (!enabled) {
                composer2.startReplaceGroup(-1897657092);
                tintTargetColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.3F);
                composer2.endReplaceGroup();
            } else if (isActive) {
                composer2.startReplaceGroup(-1897655792);
                composer2.endReplaceGroup();
                tintTargetColor = accentColor;
            } else if (hovered && isDanger) {
                composer2.startReplaceGroup(-1897654512);
                composer2.endReplaceGroup();
                tintTargetColor = accentColor;
            } else if (hovered) {
                composer2.startReplaceGroup(-1897653163);
                tintTargetColor = ThemeColors.INSTANCE.onBackground(composer2, 6);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1897651753);
                tintTargetColor = ThemeColors.INSTANCE.onSurface(composer2, 6);
                composer2.endReplaceGroup();
            }
            State tintColorState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                tintTargetColor, null, null, null, composer2, 0, 14
            );
            Modifier btnMod = ComposeInteraction.pointerHoverIcon(
                ComposeInteraction.clickable(
                    ComposeGraphics.backgroundDefault(
                        ClipKt.clip(ComposeLayout.size(modifier, buttonSize), NebulaUiPrimitives.CORNER_SHAPE),
                        NebulaUiPrimitives.resolveTimestampCached(bgColorState),
                        null,
                        2
                    ),
                    interactionSource,
                    null,
                    enabled,
                    null,
                    null,
                    action,
                    24
                ),
                enabled ? PointerIcon.Companion.getHand() : PointerIcon.Companion.getDefault(),
                false,
                2
            );
            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer2, boxPolicy, btnMod);
            Painter painter = ComposeImageResources.rememberIconPainter(iconName, composer2, 14 & index);
            long resolvedTint = NebulaUiPrimitives.resolveTimestampInternal(tintColorState);
            Modifier iconMod = ComposeLayout.size(Modifier.Companion, iconSize);
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(
                painter, contentDescription, iconMod, resolvedTint, composer2, Painter.$stable | 112 & index, 0
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier capMod = modifier;
            final boolean capEnabled = enabled;
            final boolean capDanger = isDanger;
            final boolean capActive = isActive;
            final float capBtnSize = buttonSize;
            final float capIconSize = iconSize;
            scopeUpdateScope.updateScope((Function2) (recomposer, rechanged) -> NebulaUiPrimitives.renderContentExtra(
                iconName, contentDescription, action, capMod, capEnabled, capDanger, capActive, capBtnSize, capIconSize,
                idx, defaultFlags, (Composer) recomposer, ((Number) rechanged).intValue()
            ));
        }
    }
}
