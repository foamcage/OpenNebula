package zip.nebula.client.ui.screen.mainmenu;

import androidx.compose.animation.core.AnimateAsStateKt;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.shape.RoundedCornerShapeKt;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.DisposableEffectScope;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.GraphicsLayerModifierKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.graphics.Shape;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.LayoutCoordinates;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.layout.OnGloballyPositionedModifierKt;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.TextUnitKt;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import zip.nebula.client.config.setting.KeybindConflictSummary;
import zip.nebula.client.feature.mining.hotm.HotmValidationSeverity;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.screen.core.KeyboardLayoutVisualizer;
import zip.nebula.client.ui.screen.core.KeyboardLayoutVisualizer.StateData;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.input.KeybindConflictBanner;
import zip.nebula.client.ui.widget.input.KeyboardInteractionState;
import zip.nebula.client.ui.widget.input.KeycapNotchedShape;
import zip.nebula.client.ui.widget.input.KeycapRoundedShape;
import zip.nebula.client.ui.widget.input.VirtualKeyCap;
import zip.nebula.client.ui.widget.input.VirtualKeyShape;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class KeyboardKeyCapRenderer {
    private KeyboardKeyCapRenderer() {
    }

    public static int dirtyObjectBit(
            Composer composer,
            Object value,
            int changed,
            int instanceMask,
            int changedBit,
            int unchangedBit
    ) {
        boolean isChanged = (changed & instanceMask) == 0
                ? composer.changed(value)
                : composer.changedInstance(value);
        return isChanged ? changedBit : unchangedBit;
    }

    private static boolean isTrue(State state) {
        return Boolean.TRUE.equals(state.getValue());
    }

    private static long unboxColor(State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    private static Shape resolveKeyShape(VirtualKeyCap keyCap, float unitDp, float cornerRadiusDp) {
        float mouseOuterRadius = ComposeUnits.dp(unitDp * 0.7F);
        float mouseInnerRadius = ComposeUnits.dp(cornerRadiusDp * 0.3F);
        float mouseBottomRadius = ComposeUnits.dp(cornerRadiusDp * 0.75F);
        return switch (keyCap.getKeyShape()) {
            case IsoEnter -> new KeycapNotchedShape(unitDp, cornerRadiusDp, null);
            case MouseLeft -> new KeycapRoundedShape(
                    mouseOuterRadius,
                    mouseInnerRadius,
                    mouseBottomRadius,
                    mouseBottomRadius,
                    null
            );
            case MouseRight -> new KeycapRoundedShape(
                    mouseInnerRadius,
                    mouseOuterRadius,
                    mouseBottomRadius,
                    mouseBottomRadius,
                    null
            );
            case Key -> ComposeGraphics.roundedCornerShape(cornerRadiusDp);
            case Pill -> RoundedCornerShapeKt.RoundedCornerShape(50);
            default -> throw new NoWhenBranchMatchedException();
        };
    }

    private static String resolveKeyDisplayLabel(VirtualKeyCap keyCap) {
        if (!keyCap.isModifierKey()) {
            return keyCap.getPrimaryLabel();
        }
        String raw = keyCap.getKey().getDisplayName().getString();
        if (raw.length() <= 2) {
            return raw.toUpperCase(Locale.ROOT);
        }
        return keyCap.getPrimaryLabel();
    }

    private static float resolveFontSizeScale(VirtualKeyCap keyCap, String labelText) {
        if (keyCap.getWidthUnits() < 0.9F) {
            return 0.22F;
        }
        return labelText.length() == 1 ? 0.33F : 0.27F;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderKeyCap(
            VirtualKeyCap keyCap,
            float unitDp,
            KeybindConflictSummary conflictSummary,
            KeyboardInteractionState interactionState,
            Map boundsMap,
            Function0 onClick,
            Modifier modifier,
            float horizontalPaddingDp,
            Composer composer,
            int changed,
            int defaultFlags
    ) {
        composer = composer.startRestartGroup(-1084554586);
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty = changed | dirtyObjectBit(composer, keyCap, changed, 8, 4, 2);
        }
        if ((changed & 48) == 0) {
            dirty |= composer.changed(unitDp) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            dirty |= dirtyObjectBit(composer, conflictSummary, changed, 512, 256, 128);
        }
        if ((changed & 3072) == 0) {
            dirty |= composer.changedInstance(interactionState) ? 2048 : 1024;
        }
        if ((changed & 24576) == 0) {
            dirty |= dirtyObjectBit(composer, boundsMap, changed, 32768, 16384, 8192);
        }
        if ((changed & 196608) == 0) {
            dirty |= composer.changedInstance(onClick) ? 131072 : 65536;
        }
        if ((defaultFlags & 64) != 0) {
            dirty |= 1572864;
        } else if ((changed & 1572864) == 0) {
            dirty |= composer.changed(modifier) ? 1048576 : 524288;
        }
        if ((defaultFlags & 128) != 0) {
            dirty |= 12582912;
        } else if ((changed & 12582912) == 0) {
            dirty |= composer.changed(horizontalPaddingDp) ? 8388608 : 4194304;
        }
        if (composer.shouldExecute((dirty & 4793491) != 4793490, dirty & 1)) {
            if ((defaultFlags & 64) != 0) {
                modifier = Modifier.Companion;
            }
            if ((defaultFlags & 128) != 0) {
                horizontalPaddingDp = ComposeUnits.dp(2.0F);
            }
            Object rememberedSource = composer.rememberedValue();
            if (rememberedSource == Composer.Companion.getEmpty()) {
                rememberedSource = InteractionSourceKt.MutableInteractionSource();
                composer.updateRememberedValue(rememberedSource);
            }
            MutableInteractionSource hoverSource = (MutableInteractionSource) rememberedSource;
            State hoveredState = HoverInteractionKt.collectIsHoveredAsState(hoverSource, composer, 6);
            boolean hovered = isTrue(hoveredState);
            long primaryColor = ThemeColors.INSTANCE.primary(composer, 6);
            long errorColor = ThemeColors.INSTANCE.error(composer, 6);
            Color bindAccent = resolveBindAccentColor(conflictSummary, primaryColor, composer);
            boolean isSelected = Objects.equals(interactionState.getSelectedKey(), keyCap.getKey());
            boolean isHighlightedHover = Objects.equals(interactionState.getHoveredKey(), keyCap.getKey());
            boolean isSecondaryMod = Objects.equals(interactionState.getSecondaryModifierKey(), keyCap.getKey());
            boolean isPrimaryMod = Objects.equals(interactionState.getPrimaryModifierKey(), keyCap.getKey())
                    || (interactionState.isRecordingBind() && hovered);
            Color conflictColor = resolveConflictLevelColor(conflictSummary, composer);
            boolean isDimmed = interactionState.getPressedKeys() != null
                    && !interactionState.getPressedKeys().contains(keyCap.getKey());
            long bgTarget = resolveKeyBackgroundTarget(
                    isSecondaryMod,
                    isPrimaryMod,
                    bindAccent,
                    hovered,
                    isSelected,
                    primaryColor,
                    errorColor,
                    composer
            );
            State animatedBg = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                    bgTarget,
                    null,
                    null,
                    null,
                    composer,
                    0,
                    14
            );
            long borderTarget = resolveKeyBorderTarget(
                    isSecondaryMod,
                    isSelected,
                    isHighlightedHover,
                    isPrimaryMod,
                    conflictColor,
                    bindAccent,
                    hovered,
                    primaryColor,
                    errorColor,
                    composer
            );
            State animatedBorder = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                    borderTarget,
                    null,
                    null,
                    null,
                    composer,
                    0,
                    14
            );
            long fgTarget = resolveKeyForegroundTarget(bindAccent, hovered, isSelected, composer);
            State animatedFg = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                    fgTarget,
                    null,
                    null,
                    null,
                    composer,
                    0,
                    14
            );
            State animatedAlpha = AnimateAsStateKt.animateFloatAsState(
                    isDimmed ? 0.3F : 1.0F,
                    null,
                    0.0F,
                    null,
                    null,
                    composer,
                    0,
                    30
            );
            boolean emphasizedBorder = isSelected || isHighlightedHover || isPrimaryMod || isSecondaryMod || conflictColor != null;
            float borderWidth = ComposeUnits.dp(emphasizedBorder ? 1.5F : 1.0F);
            float cornerRadiusDp = ComposeUnits.dp(unitDp * 0.16F);
            boolean shapeInvalid = ((dirty & 14) == 4 || (dirty & 8) != 0 && composer.changed(keyCap)) | (dirty & 112) == 32;
            Shape keyShape = (Shape) ComposeStateUtils.remember(
                    composer,
                    shapeInvalid,
                    () -> resolveKeyShape(keyCap, unitDp, cornerRadiusDp)
            );
            boolean labelInvalid = (dirty & 14) == 4 || (dirty & 8) != 0 && composer.changed(keyCap);
            Object rememberedLabel = composer.rememberedValue();
            if (labelInvalid || rememberedLabel == Composer.Companion.getEmpty()) {
                rememberedLabel = resolveKeyDisplayLabel(keyCap);
                composer.updateRememberedValue(rememberedLabel);
            }
            String labelText = (String) rememberedLabel;
            registerKeyBoundsEffects(keyCap, boundsMap, animatedAlpha, modifier, hoverSource, keyShape, borderWidth, animatedBg, animatedBorder, onClick, dirty, composer, unitDp, horizontalPaddingDp, labelText, animatedFg, conflictSummary);
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            Modifier capturedMod = modifier;
            float capturedPad = horizontalPaddingDp;
            scope.updateScope((Function2) (c, n) -> {
                renderKeyCap(
                        keyCap,
                        unitDp,
                        conflictSummary,
                        interactionState,
                        boundsMap,
                        onClick,
                        capturedMod,
                        capturedPad,
                        (Composer) c,
                        RecomposeScopeImplKt.updateChangedFlags(changed | 1),
                        defaultFlags
                );
                return Unit.INSTANCE;
            });
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static void registerKeyBoundsEffects(
            VirtualKeyCap keyCap,
            Map boundsMap,
            State animatedAlpha,
            Modifier modifier,
            MutableInteractionSource hoverSource,
            Shape keyShape,
            float borderWidth,
            State animatedBg,
            State animatedBorder,
            Function0 onClick,
            int dirty,
            Composer composer,
            float unitDp,
            float horizontalPaddingDp,
            String labelText,
            State animatedFg,
            KeybindConflictSummary conflictSummary
    ) {
        Key key = keyCap.getKey();
        boolean mapOrKeyInvalid = ((dirty & 57344) == 16384 || (dirty & 32768) != 0 && composer.changedInstance(boundsMap))
                | ((dirty & 14) == 4 || (dirty & 8) != 0 && composer.changedInstance(keyCap));
        Object onDisposeEffect = composer.rememberedValue();
        if (mapOrKeyInvalid || onDisposeEffect == Composer.Companion.getEmpty()) {
            Function1 cb = scope -> new StateData(boundsMap, keyCap);
            composer.updateRememberedValue(cb);
            onDisposeEffect = cb;
        }
        EffectsKt.DisposableEffect(key, (Function1) onDisposeEffect, composer, 0);
        boolean alphaChanged = composer.changed(animatedAlpha);
        Object alphaLayer = composer.rememberedValue();
        if (alphaChanged || alphaLayer == Composer.Companion.getEmpty()) {
            Function1 cb = scope -> {
                ((GraphicsLayerScope) scope).setAlpha(KotlinReflectBridge.unboxFloat(animatedAlpha.getValue()));
                return Unit.INSTANCE;
            };
            composer.updateRememberedValue(cb);
            alphaLayer = cb;
        }
        Modifier layeredMod = GraphicsLayerModifierKt.graphicsLayer(modifier, (Function1) alphaLayer);
        Object onPositioned = composer.rememberedValue();
        if (mapOrKeyInvalid || onPositioned == Composer.Companion.getEmpty()) {
            Function1 cb = coords -> {
                boundsMap.put(
                        keyCap.getKey(),
                        ComposeUiReflectBridge.LayoutCoordinatesKt_boundsInWindow$default((LayoutCoordinates) coords, false, 1, null)
                );
                return Unit.INSTANCE;
            };
            composer.updateRememberedValue(cb);
            onPositioned = cb;
        }
        Modifier interactiveMod = ComposeInteraction.pointerHoverIcon(
                ComposeInteraction.clickable(
                        ComposeGraphics.border(
                                ComposeGraphics.backgroundDefault(
                                        ClipKt.clip(
                                                OnGloballyPositionedModifierKt.onGloballyPositioned(layeredMod, (Function1) onPositioned),
                                                keyShape
                                        ),
                                        unboxColor(animatedBg),
                                        null,
                                        2
                                ),
                                borderWidth,
                                unboxColor(animatedBorder),
                                keyShape
                        ),
                        hoverSource,
                        null,
                        false,
                        null,
                        null,
                        onClick,
                        28
                ),
                PointerIcon.Companion.getHand(),
                false,
                2
        );
        MeasurePolicy outerBoxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
        ComposeLayoutHelpers.beginLayoutNode(composer, outerBoxPolicy, interactiveMod);
        BoxScope boxScope = BoxScopeInstance.INSTANCE;
        Modifier contentAreaMod = switch (keyCap.getKeyShape()) {
            case IsoEnter -> ComposeLayout.height(
                    ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                    ComposeUnits.dp(unitDp * 0.89F)
            );
            case MouseLeft, MouseRight -> ComposeLayout.paddingLTRB(
                    ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                    0.0F,
                    ComposeUnits.dp(unitDp * 0.3F),
                    0.0F,
                    0.0F,
                    13
            );
            default -> boxScope.matchParentSize(Modifier.Companion);
        };
        float fontSizeScale = resolveFontSizeScale(keyCap, labelText);
        MeasurePolicy innerBoxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false);
        ComposeLayoutHelpers.beginLayoutNode(
                composer,
                innerBoxPolicy,
                ComposeLayout.paddingHVDefault(contentAreaMod, horizontalPaddingDp, 0.0F, 2)
        );
        if (keyCap.getSecondaryLabel() != null) {
            composer.startReplaceGroup(369499849);
            Painter icon = ComposeImageResources.rememberIconPainter(keyCap.getSecondaryLabel(), composer, 0);
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(
                    icon,
                    keyCap.getPrimaryLabel(),
                    ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(unitDp * 0.32F)),
                    unboxColor(animatedFg),
                    composer,
                    Painter.$stable,
                    0
            );
            composer.endReplaceGroup();
        } else if (!labelText.isEmpty()) {
            composer.startReplaceGroup(369795372);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    labelText,
                    null,
                    unboxColor(animatedFg),
                    null,
                    TextUnitKt.getSp(unitDp * fontSizeScale),
                    null,
                    null,
                    null,
                    0L,
                    null,
                    null,
                    TextUnitKt.getSp(unitDp * 0.36F),
                    ComposeGraphics.textOverflowClip(),
                    false,
                    1,
                    0,
                    null,
                    NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                    composer,
                    0,
                    28032,
                    100330
            );
            composer.endReplaceGroup();
        } else {
            composer.startReplaceGroup(370182128);
            composer.endReplaceGroup();
        }
        composer.endNode();
        boolean showConflictBadges = conflictSummary != null
                && ComposeUnits.dpCompare(unitDp, ComposeUnits.dp(26.0F)) >= 0
                && keyCap.getWidthUnits() >= 0.8F;
        if (showConflictBadges) {
            composer.startReplaceGroup(-272802503);
            renderConflictBadges(
                    boxScope,
                    conflictSummary,
                    unitDp,
                    keyCap.getKeyShape(),
                    composer,
                    6 | 112 & dirty >> 3 | 896 & dirty << 3
            );
            composer.endReplaceGroup();
        } else {
            composer.startReplaceGroup(-272743882);
            composer.endReplaceGroup();
        }
        composer.endNode();
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderConflictBadges(
            BoxScope boxScope,
            KeybindConflictSummary summary,
            float unitDp,
            VirtualKeyShape keyShape,
            Composer composer,
            int changed
    ) {
        composer = composer.startRestartGroup(1392005895);
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty = changed | (composer.changed(boxScope) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            dirty |= dirtyObjectBit(composer, summary, changed, 64, 32, 16);
        }
        if ((changed & 384) == 0) {
            dirty |= composer.changed(unitDp) ? 256 : 128;
        }
        if ((changed & 3072) == 0) {
            dirty |= composer.changed(keyShape.ordinal()) ? 2048 : 1024;
        }
        if (composer.shouldExecute((dirty & 1171) != 1170, dirty & 1)) {
            long badgeFontSp = TextUnitKt.getSp(unitDp * 0.21F);
            float padDp = ComposeUnits.dp(unitDp * 0.08F);
            boolean isMouseShape = keyShape == VirtualKeyShape.MouseLeft || keyShape == VirtualKeyShape.MouseRight;
            Alignment startAlign = isMouseShape ? Alignment.Companion.getBottomStart() : Alignment.Companion.getTopStart();
            Alignment endAlign = isMouseShape ? Alignment.Companion.getBottomEnd() : Alignment.Companion.getTopEnd();
            String modBadges = buildModifierBadgeString(summary.getCombinedModifierMask());
            if (!modBadges.isEmpty()) {
                composer.startReplaceGroup(1339277260);
                Modifier mod = ComposeLayout.paddingHV(
                        boxScope.align(Modifier.Companion, startAlign),
                        ComposeUnits.dp(padDp + ComposeUnits.dp(1.0F)),
                        padDp
                );
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                        modBadges,
                        mod,
                        KeyboardLayoutVisualizer.rememberUiValue(composer, 0),
                        null,
                        badgeFontSp,
                        null,
                        null,
                        null,
                        TextUnitKt.getSp(0.5),
                        null,
                        null,
                        badgeFontSp,
                        0,
                        false,
                        1,
                        0,
                        null,
                        NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                        composer,
                        100663296,
                        24576,
                        112360
                );
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(1339666651);
                composer.endReplaceGroup();
            }
            if (summary.getEntries().size() > 1) {
                composer.startReplaceGroup(1339721428);
                Modifier countMod = ComposeLayout.paddingHV(
                        boxScope.align(Modifier.Companion, endAlign),
                        ComposeUnits.dp(padDp + ComposeUnits.dp(1.0F)),
                        padDp
                );
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                        String.valueOf(summary.getEntries().size()),
                        countMod,
                        ThemeColors.INSTANCE.onSurface(composer, 6),
                        null,
                        badgeFontSp,
                        null,
                        null,
                        null,
                        0L,
                        null,
                        null,
                        badgeFontSp,
                        0,
                        false,
                        1,
                        0,
                        null,
                        NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                        composer,
                        0,
                        24576,
                        112616
                );
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(1340103131);
                composer.endReplaceGroup();
            }
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            scope.updateScope((Function2) (c, n) -> {
                renderConflictBadges(
                        boxScope,
                        summary,
                        unitDp,
                        keyShape,
                        (Composer) c,
                        RecomposeScopeImplKt.updateChangedFlags(changed | 1)
                );
                return Unit.INSTANCE;
            });
        }
    }

    private static String buildModifierBadgeString(int mask) {
        StringBuilder sb = new StringBuilder();
        if ((mask & 2) != 0) {
            sb.append('C');
        }
        if ((mask & 4) != 0) {
            sb.append('A');
        }
        if ((mask & 1) != 0) {
            sb.append('S');
        }
        if ((mask & 8) != 0) {
            sb.append(KeyboardLayoutVisualizer.TEXT);
        }
        return sb.toString();
    }

    @Composable
    private static Color resolveBindAccentColor(KeybindConflictSummary summary, long primaryColor, Composer composer) {
        if (summary == null) {
            composer.startReplaceGroup(1073792407);
            composer.endReplaceGroup();
            return null;
        }
        if (summary.hasUnmodifiedBind()) {
            composer.startReplaceGroup(1420112780);
            composer.endReplaceGroup();
            return ComposeGraphics.colorBox(primaryColor);
        }
        composer.startReplaceGroup(1420113527);
        long modColor = KeyboardLayoutVisualizer.rememberUiValue(composer, 0);
        composer.endReplaceGroup();
        return ComposeGraphics.colorBox(modColor);
    }

    @Composable
    private static Color resolveConflictLevelColor(KeybindConflictSummary summary, Composer composer) {
        HotmValidationSeverity severity = summary != null ? summary.getConflictLevel() : null;
        if (severity == null) {
            composer.startReplaceGroup(1074122402);
            composer.endReplaceGroup();
            return null;
        }
        composer.startReplaceGroup(1074122403);
        long color = KeybindConflictBanner.resolveConflictColor(severity, composer, 0);
        composer.endReplaceGroup();
        return ComposeGraphics.colorBox(color);
    }

    @Composable
    private static long resolveKeyBackgroundTarget(
            boolean isSecondaryMod,
            boolean isPrimaryMod,
            Color bindAccent,
            boolean hovered,
            boolean isSelected,
            long primaryColor,
            long errorColor,
            Composer composer
    ) {
        if (isSecondaryMod) {
            composer.startReplaceGroup(1420128792);
            composer.endReplaceGroup();
            return ComposeGraphics.colorWithAlpha(errorColor, 0.3F);
        }
        if (isPrimaryMod) {
            composer.startReplaceGroup(1420130392);
            composer.endReplaceGroup();
            return ComposeGraphics.colorWithAlpha(primaryColor, 0.3F);
        }
        if (bindAccent == null) {
            if (!hovered && !isSelected) {
                composer.startReplaceGroup(1420137625);
                long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer, 6), 0.05F);
                composer.endReplaceGroup();
                return color;
            }
            composer.startReplaceGroup(1420135736);
            long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer, 6), 0.1F);
            composer.endReplaceGroup();
            return color;
        }
        composer.startReplaceGroup(1420132095);
        composer.endReplaceGroup();
        float alpha = !hovered && !isSelected ? 0.16F : 0.26F;
        return ComposeGraphics.colorWithAlpha(ComposeGraphics.colorUnbox(bindAccent), alpha);
    }

    @Composable
    private static long resolveKeyBorderTarget(
            boolean isSecondaryMod,
            boolean isSelected,
            boolean isHighlightedHover,
            boolean isPrimaryMod,
            Color conflictColor,
            Color bindAccent,
            boolean hovered,
            long primaryColor,
            long errorColor,
            Composer composer
    ) {
        if (isSecondaryMod) {
            composer.startReplaceGroup(1420141420);
            composer.endReplaceGroup();
            return errorColor;
        }
        if (isSelected || isHighlightedHover || isPrimaryMod) {
            composer.startReplaceGroup(1420143116);
            composer.endReplaceGroup();
            return primaryColor;
        }
        if (conflictColor != null) {
            composer.startReplaceGroup(1420144366);
            composer.endReplaceGroup();
            return ComposeGraphics.colorUnbox(conflictColor);
        }
        if (bindAccent != null) {
            composer.startReplaceGroup(1420145720);
            composer.endReplaceGroup();
            return ComposeGraphics.colorWithAlpha(ComposeGraphics.colorUnbox(bindAccent), 0.5F);
        }
        if (hovered) {
            composer.startReplaceGroup(1420147352);
            composer.endReplaceGroup();
            return ComposeGraphics.colorWithAlpha(primaryColor, 0.4F);
        }
        composer.startReplaceGroup(1420148973);
        long divider = ThemeColors.INSTANCE.divider(composer, 6);
        composer.endReplaceGroup();
        return divider;
    }

    @Composable
    private static long resolveKeyForegroundTarget(
            Color bindAccent,
            boolean hovered,
            boolean isSelected,
            Composer composer
    ) {
        if (bindAccent == null && !hovered && !isSelected) {
            composer.startReplaceGroup(1420153747);
            long color = ThemeColors.INSTANCE.onSurface(composer, 6);
            composer.endReplaceGroup();
            return color;
        }
        composer.startReplaceGroup(1420152817);
        long color = ThemeColors.INSTANCE.onBackground(composer, 6);
        composer.endReplaceGroup();
        return color;
    }
}
