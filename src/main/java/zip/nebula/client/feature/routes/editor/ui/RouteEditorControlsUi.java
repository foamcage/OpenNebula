package zip.nebula.client.feature.routes.editor.ui;

import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.Horizontal;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.foundation.shape.RoundedCornerShapeKt;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.AlphaKt;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.unit.Density;
import androidx.compose.ui.unit.IntRect;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.ranges.RangesKt;
import zip.nebula.client.feature.routes.editor.RouteEditorFeature;
import zip.nebula.client.feature.routes.editor.RouteEditorOverlayUi;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.hud.core.MacroHudComponents;
import zip.nebula.client.ui.hud.layout.HudLayout;
import zip.nebula.client.ui.hud.layout.HudLayoutRegistry;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

public final class RouteEditorControlsUi {

    private RouteEditorControlsUi() {
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderActionButton(
        String label,
        Modifier modifier,
        String iconName,
        boolean isPrimary,
        boolean isDestructive,
        boolean isEnabled,
        Function0 onClick,
        Composer composer,
        int idx,
        int defaultFlags
    ) {
        Composer composer2 = composer.startRestartGroup(-1855379903);
        int dirty = computeActionButtonDirtyFlags(
            composer2, label, modifier, iconName, isPrimary, isDestructive, isEnabled, onClick, idx, defaultFlags
        );
        if (composer2.shouldExecute((dirty & 599187) != 599186, dirty & 1)) {
            if ((defaultFlags & 2) != 0) {
                modifier = Modifier.Companion;
            }
            if ((defaultFlags & 4) != 0) {
                iconName = null;
            }
            if ((defaultFlags & 8) != 0) {
                isPrimary = false;
            }
            if ((defaultFlags & 16) != 0) {
                isDestructive = false;
            }
            if ((defaultFlags & 32) != 0) {
                isEnabled = true;
            }
            MutableInteractionSource interactionSource = (MutableInteractionSource) ComposeStateUtils.remember(
                composer2,
                InteractionSourceKt::MutableInteractionSource
            );
            State hoverState = HoverInteractionKt.collectIsHoveredAsState(interactionSource, composer2, 6);
            boolean isHovered = Boolean.TRUE.equals(hoverState.getValue()) && isEnabled;

            long contentColor;
            if (isDestructive) {
                composer2.startReplaceGroup(-608644889);
                contentColor = ThemeColors.INSTANCE.error(composer2, 6);
                composer2.endReplaceGroup();
            } else if (isPrimary) {
                composer2.startReplaceGroup(-608643576);
                contentColor = ComposeGraphics.colorUnbox(
                    (Color) composer2.consume(MacroHudComponents.getCOMPOSITION_LOCAL())
                );
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-608642417);
                contentColor = ThemeColors.INSTANCE.hudTextPrimary(composer2, 6);
                composer2.endReplaceGroup();
            }

            RoundedCornerShape shape = ComposeGraphics.roundedCornerShape(ComposeUnits.dp(6.0F));
            long bgColorTarget;
            if (!isPrimary && !isDestructive) {
                composer2.startReplaceGroup(-608634676);
                bgColorTarget = ComposeGraphics.colorWithAlpha(
                    ThemeColors.INSTANCE.overlay(composer2, 6),
                    isHovered ? 0.12F : 0.06F
                );
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-608637302);
                composer2.endReplaceGroup();
                bgColorTarget = ComposeGraphics.colorWithAlpha(contentColor, isHovered ? 0.3F : 0.2F);
            }
            State animatedBg = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                bgColorTarget, null, null, null, composer2, 0, 14
            );

            Horizontal rowArrangement = ComposeUiReflectBridge.Arrangement_spacedBy_D5KLDUw_2(
                Arrangement.INSTANCE,
                ComposeUnits.dp(5.0F),
                Alignment.Companion.getCenterHorizontally()
            );
            Modifier bgModifier = ComposeGraphics.backgroundDefault(
                ClipKt.clip(
                    AlphaKt.alpha(ComposeLayout.height(modifier, RouteEditorOverlayUi.FALLBACK_FACTOR), isEnabled ? 1.0F : 0.4F),
                    shape
                ),
                ComposeGraphics.colorUnbox((Color) animatedBg.getValue()),
                null,
                2
            );
            long borderColor;
            if (!isPrimary && !isDestructive) {
                composer2.startReplaceGroup(-608619245);
                borderColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.1F);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-608620653);
                composer2.endReplaceGroup();
                borderColor = ComposeGraphics.colorWithAlpha(contentColor, 0.6F);
            }

            PointerIcon pointerIcon = isEnabled ? PointerIcon.Companion.getHand() : PointerIcon.Companion.getDefault();
            Modifier clickableModifier = ComposeInteraction.pointerHoverIcon(
                ComposeInteraction.clickable(
                    ComposeGraphics.border(bgModifier, ComposeUnits.dp(1.0F), borderColor, shape),
                    interactionSource,
                    null,
                    isEnabled,
                    null,
                    null,
                    onClick,
                    24
                ),
                pointerIcon,
                false,
                2
            );
            Modifier rowModifier = ComposeLayout.paddingHVDefault(clickableModifier, ComposeUnits.dp(8.0F), 0.0F, 2);
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                rowArrangement, Alignment.Companion.getCenterVertically(), composer2, 54
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, rowPolicy, rowModifier);

            if (iconName != null) {
                composer2.startReplaceGroup(-1697603469);
                Painter painter = ComposeImageResources.rememberIconPainter(iconName, composer2, 14 & (dirty >> 6));
                Modifier iconModifier = ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(12.0F));
                ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(
                    painter, null, iconModifier, contentColor, composer2, 432 | Painter.$stable, 0
                );
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1697524667);
                composer2.endReplaceGroup();
            }

            if (label != null) {
                composer2.startReplaceGroup(1330715759);
                RouteEditorOverlayUi.renderSection(
                    label,
                    TextUnitKt.getSp(11.5),
                    contentColor,
                    NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                    null,
                    composer2,
                    48 | (14 & dirty),
                    16
                );
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1697436379);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            Modifier capturedMod = modifier;
            String capturedIcon = iconName;
            boolean capturedPrimary = isPrimary;
            boolean capturedDestructive = isDestructive;
            boolean capturedEnabled = isEnabled;
            scopeUpdateScope.updateScope(
                (Function2) (recomposer, changed) -> {
                    renderActionButton(
                        label, capturedMod, capturedIcon, capturedPrimary, capturedDestructive, capturedEnabled,
                        onClick, (Composer) recomposer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), defaultFlags
                    );
                    return Unit.INSTANCE;
                }
            );
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderSelectableChip(
        String label,
        boolean isSelected,
        long selectedColor,
        Modifier modifier,
        Function0 onClick,
        Composer composer,
        int idx,
        int defaultFlags
    ) {
        Composer composer2 = composer.startRestartGroup(1541675507);
        int dirty = computeChipDirtyFlags(composer2, label, isSelected, selectedColor, modifier, onClick, idx, defaultFlags);
        if (composer2.shouldExecute((dirty & 9363) != 9362, dirty & 1)) {
            composer2.startDefaults();
            if ((idx & 1) != 0 && !composer2.getDefaultsInvalid()) {
                composer2.skipToGroupEnd();
                if ((defaultFlags & 4) != 0) {
                    dirty &= -897;
                }
            } else {
                if ((defaultFlags & 4) != 0) {
                    selectedColor = ComposeGraphics.colorUnbox(
                        (Color) composer2.consume(MacroHudComponents.getCOMPOSITION_LOCAL())
                    );
                    dirty &= -897;
                }
                if ((defaultFlags & 8) != 0) {
                    modifier = Modifier.Companion;
                }
            }
            composer2.endDefaults();

            Object rememberedSource = composer2.rememberedValue();
            if (rememberedSource == Composer.Companion.getEmpty()) {
                MutableInteractionSource created = InteractionSourceKt.MutableInteractionSource();
                composer2.updateRememberedValue(created);
                rememberedSource = created;
            }
            MutableInteractionSource interactionSource = (MutableInteractionSource) rememberedSource;
            State hoverState = HoverInteractionKt.collectIsHoveredAsState(interactionSource, composer2, 6);
            RoundedCornerShape shape = ComposeGraphics.roundedCornerShape(ComposeUnits.dp(6.0F));
            long bgColorTarget;
            if (isSelected) {
                composer2.startReplaceGroup(-213541434);
                composer2.endReplaceGroup();
                bgColorTarget = ComposeGraphics.colorWithAlpha(selectedColor, 0.22F);
            } else if (Boolean.TRUE.equals(hoverState.getValue())) {
                composer2.startReplaceGroup(-213539355);
                bgColorTarget = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.1F);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-213537466);
                bgColorTarget = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.04F);
                composer2.endReplaceGroup();
            }
            State animatedBg = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                bgColorTarget, null, null, null, composer2, 0, 14
            );

            Modifier baseModifier = ComposeGraphics.backgroundDefault(
                ClipKt.clip(ComposeLayout.height(modifier, RouteEditorOverlayUi.SECONDARY_FACTOR), shape),
                ComposeGraphics.colorUnbox((Color) animatedBg.getValue()),
                null,
                2
            );
            long borderColor = isSelected ? selectedColor : ComposeGraphics.colorTransparent();
            Modifier boxModifier = ComposeLayout.paddingHVDefault(
                ComposeInteraction.pointerHoverIcon(
                    ComposeInteraction.clickable(
                        ComposeGraphics.border(baseModifier, ComposeUnits.dp(1.0F), borderColor, shape),
                        interactionSource,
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
                ),
                ComposeUnits.dp(3.0F),
                0.0F,
                2
            );
            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer2, boxPolicy, boxModifier);

            long textColor;
            if (isSelected) {
                composer2.startReplaceGroup(-1182787726);
                composer2.endReplaceGroup();
                textColor = selectedColor;
            } else {
                composer2.startReplaceGroup(-1182786979);
                textColor = ThemeColors.INSTANCE.hudTextSecondary(composer2, 6);
                composer2.endReplaceGroup();
            }
            RouteEditorOverlayUi.renderSection(
                label,
                TextUnitKt.getSp(10.5),
                textColor,
                NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                null,
                composer2,
                48 | (14 & dirty),
                16
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            long capturedColor = selectedColor;
            Modifier capturedMod = modifier;
            scopeUpdateScope.updateScope(
                (Function2) (recomposer, changed) -> {
                    renderSelectableChip(
                        label, isSelected, capturedColor, capturedMod, onClick,
                        (Composer) recomposer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), defaultFlags
                    );
                    return Unit.INSTANCE;
                }
            );
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderColorDot(long color, float sizeDp, Composer composer, int idx) {
        Composer composer2 = composer.startRestartGroup(1027964408);
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty |= composer2.changed(color) ? 4 : 2;
        }
        if ((idx & 48) == 0) {
            dirty |= composer2.changed(sizeDp) ? 32 : 16;
        }
        if (composer2.shouldExecute((dirty & 19) != 18, dirty & 1)) {
            BoxKt.Box(
                ComposeGraphics.backgroundDefault(
                    ClipKt.clip(ComposeLayout.size(Modifier.Companion, sizeDp), RoundedCornerShapeKt.getCircleShape()),
                    color,
                    null,
                    2
                ),
                composer2,
                0
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (recomposer, changed) -> {
                    renderColorDot(color, sizeDp, (Composer) recomposer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
                    return Unit.INSTANCE;
                }
            );
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit renderTriStateOptionContent(
        Boolean currentVal,
        String label,
        Function1 callback,
        Boolean nextVal,
        Composer composer,
        int idx
    ) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            String display = currentVal == null ? label : label + " " + formatTriStateBoolean(currentVal);
            boolean isSet = currentVal != null;
            long color = Objects.equals(currentVal, false)
                ? RouteEditorOverlayUi.ALTERNATE_TIMESTAMP
                : RouteEditorOverlayUi.SECONDARY_TIMESTAMP;
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            boolean changed = composer.changed(callback) | composer.changed(nextVal);
            Function0 onClick = (Function0) ComposeStateUtils.remember(
                composer,
                changed,
                () -> (Function0) () -> {
                    callback.invoke(nextVal);
                    return Unit.INSTANCE;
                }
            );
            renderSelectableChip(display, isSet, color, modifier, onClick, composer, 3072, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit renderIconButtonContent(
        String iconName,
        String tooltip,
        Function0 action,
        Modifier modifier,
        boolean active,
        boolean destructive,
        boolean highlighted,
        Composer composer,
        int idx
    ) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            NebulaUiPrimitives.renderSectionAlt(
                iconName,
                tooltip,
                action,
                modifier,
                active,
                destructive,
                highlighted,
                ComposeUnits.dp(24.0F),
                ComposeUnits.dp(12.0F),
                composer,
                113246208,
                0
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit renderTooltipBubbleContent(String text, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            RoundedCornerShape shape = ComposeGraphics.roundedCornerShape(ComposeUnits.dp(6.0F));
            Modifier bg = ComposeGraphics.backgroundDefault(
                ClipKt.clip(Modifier.Companion, shape),
                ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.surface(composer, 6), 0.95F),
                null,
                2
            );
            Modifier bordered = ComposeGraphics.border(
                bg, ComposeUnits.dp(1.0F), ThemeColors.INSTANCE.hudBorder(composer, 6), shape
            );
            Modifier padded = ComposeLayout.paddingHV(bordered, ComposeUnits.dp(8.0F), ComposeUnits.dp(4.0F));
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                text, padded, ThemeColors.INSTANCE.hudTextPrimary(composer, 6), null, TextUnitKt.getSp(11),
                null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null,
                NebulaTypography.INSTANCE.getBODY_STYLE(), composer, 24576, 0, 131048
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    public static float rememberFontOffsetDp(long fontSize, Composer composer) {
        CompositionLocal localDensity = CompositionLocalsKt.getLocalDensity();
        Density density = (Density) composer.consume(localDensity);
        ComposeTextUnitReflectBridge.TextUnitKt_checkArithmetic__R2X_6o(fontSize);
        long scaled = TextUnitKt.pack(
            ComposeTextUnitReflectBridge.TextUnit_getRawType_impl(fontSize),
            ComposeTextUnitReflectBridge.TextUnit_getValue_impl(fontSize) * 0.06F
        );
        return ComposeTextUnitReflectBridge.Density_toDp_GaN1DYA(density, scaled);
    }

    public static String formatTriStateBoolean(Boolean value) {
        if (value == null) {
            return "the default";
        }
        if (Objects.equals(value, true)) {
            return "on";
        }
        if (Objects.equals(value, false)) {
            return "off";
        }
        throw new NoWhenBranchMatchedException();
    }

    public static void applyInitialHudAnchor(HudLayout layout) {
        if (layout != null && (layout.getAnchorX() != 0.0F || layout.getAnchorY() != 0.0F)) {
            RouteEditorFeature.INSTANCE.applyTimestamp(
                HudLayoutRegistry.INSTANCE.resolveTimestamp(
                    layout,
                    RouteEditorFeature.INSTANCE.getHudPanel().getTimestamp()
                )
            );
        }
    }

    public static long calculateTooltipPosition(IntRect anchorBounds, long windowSize, long popupSize) {
        int centerX = ComposeTextUnitReflectBridge.IntOffset_getX_impl(
            ComposeTextUnitReflectBridge.IntRect_getCenter_nOcc_ac(anchorBounds)
        );
        int popupW = (int) (popupSize >> 32);
        int windowW = (int) (windowSize >> 32);
        int clampedX = RangesKt.coerceIn(centerX - (popupW / 2), 0, RangesKt.coerceAtLeast(windowW - popupW, 0));
        int posY = anchorBounds.getBottom() + 4;
        return ComposeUnits.intOffset(((long) clampedX << 32) | ((long) posY & 4294967295L));
    }

    private static int computeActionButtonDirtyFlags(
        Composer composer,
        String label,
        Modifier modifier,
        String iconName,
        boolean isPrimary,
        boolean isDestructive,
        boolean isEnabled,
        Function0 onClick,
        int idx,
        int defaultFlags
    ) {
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty |= composer.changed(label) ? 4 : 2;
        }
        if ((defaultFlags & 2) != 0) {
            dirty |= 48;
        } else if ((idx & 48) == 0) {
            dirty |= composer.changed(modifier) ? 32 : 16;
        }
        if ((defaultFlags & 4) != 0) {
            dirty |= 384;
        } else if ((idx & 384) == 0) {
            dirty |= composer.changed(iconName) ? 256 : 128;
        }
        if ((defaultFlags & 8) != 0) {
            dirty |= 3072;
        } else if ((idx & 3072) == 0) {
            dirty |= composer.changed(isPrimary) ? 2048 : 1024;
        }
        if ((defaultFlags & 16) != 0) {
            dirty |= 24576;
        } else if ((idx & 24576) == 0) {
            dirty |= composer.changed(isDestructive) ? 16384 : 8192;
        }
        if ((defaultFlags & 32) != 0) {
            dirty |= 196608;
        } else if ((idx & 196608) == 0) {
            dirty |= composer.changed(isEnabled) ? 131072 : 65536;
        }
        if ((idx & 1572864) == 0) {
            dirty |= composer.changedInstance(onClick) ? 1048576 : 524288;
        }
        return dirty;
    }

    private static int computeChipDirtyFlags(
        Composer composer,
        String label,
        boolean isSelected,
        long selectedColor,
        Modifier modifier,
        Function0 onClick,
        int idx,
        int defaultFlags
    ) {
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty |= composer.changed(label) ? 4 : 2;
        }
        if ((idx & 48) == 0) {
            dirty |= composer.changed(isSelected) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            dirty |= ((defaultFlags & 4) == 0 && composer.changed(selectedColor)) ? 256 : 128;
        }
        if ((defaultFlags & 8) != 0) {
            dirty |= 3072;
        } else if ((idx & 3072) == 0) {
            dirty |= composer.changed(modifier) ? 2048 : 1024;
        }
        if ((idx & 24576) == 0) {
            dirty |= composer.changedInstance(onClick) ? 16384 : 8192;
        }
        return dirty;
    }
}
