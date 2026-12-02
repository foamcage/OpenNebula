package zip.nebula.client.ui.screen.mainmenu;

import androidx.compose.animation.AnimatedVisibilityKt;
import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.animation.core.AnimateAsStateKt;
import androidx.compose.animation.core.EasingFunctionsKt;
import androidx.compose.animation.core.TweenSpec;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.SizeKt;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.GraphicsLayerModifierKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.semantics.Role;
import androidx.compose.ui.semantics.SemanticsPropertiesKt;
import androidx.compose.ui.semantics.SemanticsPropertyReceiver;
import androidx.compose.ui.unit.Density;
import androidx.compose.ui.unit.TextUnitKt;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.render.world.NebulaRenderEffect;
import zip.nebula.client.ui.screen.core.MainMenuOverlayUi;
import zip.nebula.client.ui.screen.core.MainMenuOverlayUi.NamedEntry;
import zip.nebula.client.ui.screen.core.MainMenuOverlayUi.TitleScreenMetrics;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.BlurContainers;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;

public final class MainMenuButtonsUi {
    private MainMenuButtonsUi() {
    }

    private static boolean isHovered(State state) {
        return Boolean.TRUE.equals(state.getValue());
    }

    private static long unboxColor(State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    private static boolean probeModMenuInstalled() {
        Object result;
        try {
            result = KotlinResultUtils.of(Class.forName("com.terraformersmc.modmenu.gui.ModsScreen"));
        } catch (Throwable throwable) {
            result = KotlinResultUtils.of(ResultKt.createFailure(throwable));
        }
        return KotlinStdlib.resultIsSuccess(result);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderActionIconRow(
            Function0 onRealms,
            Function0 onSettings,
            Function0 onAccessibility,
            Function0 onLanguage,
            Function0 onMods,
            Function0 onQuit,
            Function0 onProxies,
            Composer composer,
            int changed
    ) {
        composer = composer.startRestartGroup(1242791369);
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty = changed | (composer.changedInstance(onRealms) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            dirty |= composer.changedInstance(onSettings) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            dirty |= composer.changedInstance(onAccessibility) ? 256 : 128;
        }
        if ((changed & 3072) == 0) {
            dirty |= composer.changedInstance(onLanguage) ? 2048 : 1024;
        }
        if ((changed & 24576) == 0) {
            dirty |= composer.changedInstance(onMods) ? 16384 : 8192;
        }
        if ((changed & 196608) == 0) {
            dirty |= composer.changedInstance(onQuit) ? 131072 : 65536;
        }
        if ((changed & 1572864) == 0) {
            dirty |= composer.changedInstance(onProxies) ? 1048576 : 524288;
        }
        if (composer.shouldExecute((dirty & 599187) != 599186, dirty & 1)) {
            Object rememberedHasMods = composer.rememberedValue();
            if (rememberedHasMods == Composer.Companion.getEmpty()) {
                Boolean present = probeModMenuInstalled();
                composer.updateRememberedValue(present);
                rememberedHasMods = present;
            }
            boolean hasModMenu = (Boolean) rememberedHasMods;
            Arrangement.Horizontal centeredSpacing = ComposeUiReflectBridge.Arrangement_spacedBy_D5KLDUw_2(
                    Arrangement.INSTANCE,
                    TitleScreenMetrics.INSTANCE.getACTION_ROW_SPACING(),
                    Alignment.Companion.getCenterHorizontally()
            );
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                    centeredSpacing,
                    Alignment.Companion.getTop(),
                    composer,
                    6
            );
            ComposeLayoutHelpers.beginLayoutNode(
                    composer,
                    rowPolicy,
                    ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1)
            );
            MainMenuOverlayUi.renderSection(
                    "earth",
                    "Minecraft Realms",
                    onRealms,
                    null,
                    "Realms",
                    null,
                    false,
                    0.0F,
                    0.0F,
                    composer,
                    24630 | 896 & dirty << 6,
                    488
            );
            MainMenuOverlayUi.renderSection(
                    "setting",
                    "Game options and settings",
                    onSettings,
                    null,
                    "Settings",
                    null,
                    false,
                    0.0F,
                    0.0F,
                    composer,
                    24630 | 896 & dirty << 3,
                    488
            );
            MainMenuOverlayUi.renderSection(
                    "wifi",
                    "Proxy Manager",
                    onProxies,
                    null,
                    "Proxies",
                    null,
                    false,
                    0.0F,
                    0.0F,
                    composer,
                    24630 | 896 & dirty >> 12,
                    488
            );
            MainMenuOverlayUi.renderSection(
                    "caption",
                    "Accessibility options",
                    onAccessibility,
                    null,
                    "Accessibility",
                    null,
                    false,
                    0.0F,
                    0.0F,
                    composer,
                    24630 | 896 & dirty,
                    488
            );
            MainMenuOverlayUi.renderSection(
                    "language",
                    "Language settings",
                    onLanguage,
                    null,
                    "Language",
                    null,
                    false,
                    0.0F,
                    0.0F,
                    composer,
                    24630 | 896 & dirty >> 3,
                    488
            );
            if (hasModMenu) {
                composer.startReplaceGroup(-2017823706);
                MainMenuOverlayUi.renderSection(
                        "boxes",
                        "Mods",
                        onMods,
                        null,
                        "Mods",
                        null,
                        false,
                        0.0F,
                        0.0F,
                        composer,
                        24630 | 896 & dirty >> 6,
                        488
                );
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-2017617091);
                composer.endReplaceGroup();
            }
            MainMenuOverlayUi.renderSection(
                    "close",
                    "Quit game",
                    onQuit,
                    null,
                    "Quit",
                    null,
                    false,
                    ComposeUnits.dp(32.0F),
                    0.0F,
                    composer,
                    12607542 | 896 & dirty >> 9,
                    360
            );
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            scope.updateScope((Function2) (c, n) -> {
                renderActionIconRow(
                        onRealms,
                        onSettings,
                        onAccessibility,
                        onLanguage,
                        onMods,
                        onQuit,
                        onProxies,
                        (Composer) c,
                        RecomposeScopeImplKt.updateChangedFlags(changed | 1)
                );
                return Unit.INSTANCE;
            });
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderIconButtonWithTooltip(
            String iconName,
            String contentDescription,
            Function0 onClick,
            Modifier modifier,
            String tooltipText,
            Alignment tooltipAlignment,
            boolean enabled,
            float iconSizeDp,
            float buttonSizeDp,
            Composer composer,
            int changed,
            int defaultFlags
    ) {
        composer = composer.startRestartGroup(-389697933);
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty = changed | (composer.changed(iconName) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            dirty |= composer.changed(contentDescription) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            dirty |= composer.changedInstance(onClick) ? 256 : 128;
        }
        if ((defaultFlags & 8) != 0) {
            dirty |= 3072;
        } else if ((changed & 3072) == 0) {
            dirty |= composer.changed(modifier) ? 2048 : 1024;
        }
        if ((defaultFlags & 16) != 0) {
            dirty |= 24576;
        } else if ((changed & 24576) == 0) {
            dirty |= composer.changed(tooltipText) ? 16384 : 8192;
        }
        if ((defaultFlags & 32) != 0) {
            dirty |= 196608;
        } else if ((changed & 196608) == 0) {
            dirty |= composer.changed(tooltipAlignment) ? 131072 : 65536;
        }
        if ((defaultFlags & 64) != 0) {
            dirty |= 1572864;
        } else if ((changed & 1572864) == 0) {
            dirty |= composer.changed(enabled) ? 1048576 : 524288;
        }
        if ((defaultFlags & 128) != 0) {
            dirty |= 12582912;
        } else if ((changed & 12582912) == 0) {
            dirty |= composer.changed(iconSizeDp) ? 8388608 : 4194304;
        }
        if ((defaultFlags & 256) != 0) {
            dirty |= 100663296;
        } else if ((changed & 100663296) == 0) {
            dirty |= composer.changed(buttonSizeDp) ? 67108864 : 33554432;
        }
        if (composer.shouldExecute((dirty & 38347923) != 38347922, dirty & 1)) {
            if ((defaultFlags & 8) != 0) {
                modifier = Modifier.Companion;
            }
            if ((defaultFlags & 16) != 0) {
                tooltipText = null;
            }
            if ((defaultFlags & 32) != 0) {
                tooltipAlignment = Alignment.Companion.getTopCenter();
            }
            if ((defaultFlags & 64) != 0) {
                enabled = true;
            }
            if ((defaultFlags & 128) != 0) {
                iconSizeDp = TitleScreenMetrics.INSTANCE.getICON_SIZE();
            }
            if ((defaultFlags & 256) != 0) {
                buttonSizeDp = TitleScreenMetrics.INSTANCE.getICON_BUTTON_SIZE();
            }
            MutableInteractionSource interactionSource = (MutableInteractionSource) ComposeStateUtils.remember(
                    composer,
                    InteractionSourceKt::MutableInteractionSource
            );
            State hoveredState = HoverInteractionKt.collectIsHoveredAsState(interactionSource, composer, 6);
            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer, boxPolicy, ComposeLayout.size(modifier, buttonSizeDp));
            BoxScope boxScope = BoxScopeInstance.INSTANCE;
            if (tooltipText == null) {
                composer.startReplaceGroup(309648213);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(308468105);
                Modifier tooltipAnchor = SizeKt.wrapContentSize(
                        ComposeUiReflectBridge.OffsetKt_offset_VpY3zN4$default(
                                boxScope.align(Modifier.Companion, tooltipAlignment),
                                0.0F,
                                ComposeUnits.dp(buttonSizeDp + ComposeUnits.dp(6.0F)),
                                1,
                                null
                        ),
                        tooltipAlignment,
                        true
                );
                MeasurePolicy tooltipBoxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(tooltipAlignment, false);
                ComposeLayoutHelpers.beginLayoutNode(composer, tooltipBoxPolicy, tooltipAnchor);
                String capturedTooltip = tooltipText;
                AnimatedVisibilityKt.AnimatedVisibility(
                        isHovered(hoveredState) && enabled,
                        null,
                        ComposeInteraction.fadeIn(ComposeInteraction.tween(150, 0, null, 6), 0.0F, 2),
                        ComposeInteraction.fadeOut(ComposeInteraction.tween(150, 0, null, 6), 0.0F, 2),
                        null,
                        (Function3) ComposableLambdaKt.rememberComposableLambda(
                                -255378732,
                                true,
                                (Function3) (scope, innerComposer, innerChanged) -> renderTooltipPill(
                                        capturedTooltip,
                                        (AnimatedVisibilityScope) scope,
                                        (Composer) innerComposer,
                                        ((Number) innerChanged).intValue()
                                ),
                                composer,
                                54
                        ),
                        composer,
                        200064,
                        18
                );
                composer.endNode();
                composer.endReplaceGroup();
            }
            renderBlurredButtonSurface(
                    onClick,
                    contentDescription,
                    enabled,
                    ComposeLayout.size(Modifier.Companion, buttonSizeDp),
                    interactionSource,
                    ComposableLambdaKt.rememberComposableLambda(
                            726378210,
                            true,
                            new NamedEntry(iconName, iconSizeDp),
                            composer,
                            54
                    ),
                    composer,
                    221184 | 14 & dirty >> 6 | 112 & dirty | 896 & dirty >> 12,
                    0
            );
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            Modifier capturedMod = modifier;
            String capturedTooltip = tooltipText;
            Alignment capturedAlign = tooltipAlignment;
            boolean capturedEnabled = enabled;
            float capturedIconSize = iconSizeDp;
            float capturedButtonSize = buttonSizeDp;
            scope.updateScope((Function2) (c, n) -> {
                renderIconButtonWithTooltip(
                        iconName,
                        contentDescription,
                        onClick,
                        capturedMod,
                        capturedTooltip,
                        capturedAlign,
                        capturedEnabled,
                        capturedIconSize,
                        capturedButtonSize,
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
    public static Unit renderTooltipPill(
            String text,
            AnimatedVisibilityScope visibilityScope,
            Composer composer,
            int changed
    ) {
        if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            long overlayColor = ThemeColors.INSTANCE.overlay(composer, 6);
            Modifier pillMod = ComposeLayout.paddingHV(
                    ComposeGraphics.border(
                            ComposeGraphics.background(
                                    Modifier.Companion,
                                    ComposeGraphics.colorWithAlpha(overlayColor, 0.1F),
                                    NebulaUiPrimitives.getCORNER_SHAPE()
                            ),
                            ComposeUnits.dp(1.0F),
                            ComposeGraphics.colorWithAlpha(overlayColor, 0.2F),
                            NebulaUiPrimitives.getCORNER_SHAPE()
                    ),
                    ComposeUnits.dp(8.0F),
                    ComposeUnits.dp(4.0F)
            );
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    text,
                    pillMod,
                    overlayColor,
                    null,
                    TextUnitKt.getSp(11),
                    null,
                    null,
                    null,
                    0L,
                    null,
                    null,
                    TextUnitKt.getSp(14),
                    0,
                    false,
                    0,
                    0,
                    null,
                    NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                    composer,
                    24576,
                    48,
                    129000
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderBlurredButtonSurface(
            Function0 onClick,
            String contentDescription,
            boolean enabled,
            Modifier modifier,
            MutableInteractionSource interactionSource,
            Function3 content,
            Composer composer,
            int changed,
            int defaultFlags
    ) {
        composer = composer.startRestartGroup(-1796969205);
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty = changed | (composer.changedInstance(onClick) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            dirty |= composer.changed(contentDescription) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            dirty |= composer.changed(enabled) ? 256 : 128;
        }
        if ((defaultFlags & 8) != 0) {
            dirty |= 3072;
        } else if ((changed & 3072) == 0) {
            dirty |= composer.changed(modifier) ? 2048 : 1024;
        }
        if ((defaultFlags & 16) != 0) {
            dirty |= 24576;
        } else if ((changed & 24576) == 0) {
            dirty |= composer.changed(interactionSource) ? 16384 : 8192;
        }
        if ((changed & 196608) == 0) {
            dirty |= composer.changedInstance(content) ? 131072 : 65536;
        }
        if (composer.shouldExecute((dirty & 74899) != 74898, dirty & 1)) {
            if ((defaultFlags & 8) != 0) {
                modifier = Modifier.Companion;
            }
            if ((defaultFlags & 16) != 0) {
                interactionSource = (MutableInteractionSource) ComposeStateUtils.remember(
                        composer,
                        InteractionSourceKt::MutableInteractionSource
                );
            }
            State hoveredState = HoverInteractionKt.collectIsHoveredAsState(interactionSource, composer, 14 & dirty >> 12);
            boolean activeHover = isHovered(hoveredState) && enabled;
            TweenSpec colorSpec = ComposeInteraction.tween(300, 0, EasingFunctionsKt.getEaseInOutCubic(), 2);
            State bgState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                    ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer, 6), activeHover ? 0.15F : 0.1F),
                    colorSpec,
                    "backgroundColor",
                    null,
                    composer,
                    384,
                    8
            );
            State borderState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                    ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer, 6), activeHover ? 0.4F : 0.2F),
                    colorSpec,
                    "borderColor",
                    null,
                    composer,
                    384,
                    8
            );
            long contentTarget;
            if (activeHover) {
                composer.startReplaceGroup(-310524846);
                contentTarget = ThemeColors.INSTANCE.overlay(composer, 6);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-310524042);
                contentTarget = ThemeColors.INSTANCE.onBackground(composer, 6);
                composer.endReplaceGroup();
            }
            State fgState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                    contentTarget,
                    colorSpec,
                    "contentColor",
                    null,
                    composer,
                    384,
                    8
            );
            State scaleState = AnimateAsStateKt.animateFloatAsState(
                    activeHover ? 1.02F : 1.0F,
                    ComposeInteraction.tween(150, 0, EasingFunctionsKt.getEaseInOutCubic(), 2),
                    0.0F,
                    "scale",
                    null,
                    composer,
                    3072,
                    20
            );
            Density density = (Density) composer.consume(CompositionLocalsKt.getLocalDensity());
            float blurRadiusPx = NebulaRenderEffect.COMPANION.resolveCompanion(
                    ComposeUnits.densityToPx(density, MainMenuOverlayUi.FACTOR)
            );
            boolean scaleChanged = composer.changed(scaleState);
            Object scaleBlock = composer.rememberedValue();
            if (scaleChanged || scaleBlock == Composer.Companion.getEmpty()) {
                Function1 cb = scope -> {
                    float s = KotlinReflectBridge.unboxFloat(scaleState.getValue());
                    GraphicsLayerScope layerScope = (GraphicsLayerScope) scope;
                    layerScope.setScaleX(s);
                    layerScope.setScaleY(s);
                    return Unit.INSTANCE;
                };
                composer.updateRememberedValue(cb);
                scaleBlock = cb;
            }
            Modifier blurredMod = ComposeGraphics.background(
                    BlurContainers.backdropBlur(
                            ClipKt.clip(
                                    GraphicsLayerModifierKt.graphicsLayer(modifier, (Function1) scaleBlock),
                                    NebulaUiPrimitives.getCORNER_SHAPE()
                            ),
                            MainMenuOverlayUi.PRIMARY_FACTOR,
                            blurRadiusPx
                    ),
                    unboxColor(bgState),
                    NebulaUiPrimitives.getCORNER_SHAPE()
            );
            PointerIcon icon = enabled ? PointerIcon.Companion.getHand() : PointerIcon.Companion.getDefault();
            Modifier clickableMod = ComposeInteraction.pointerHoverIcon(
                    ComposeInteraction.clickable(
                            ComposeGraphics.border(
                                    blurredMod,
                                    ComposeUnits.dp(1.0F),
                                    unboxColor(borderState),
                                    NebulaUiPrimitives.getCORNER_SHAPE()
                            ),
                            interactionSource,
                            null,
                            enabled,
                            null,
                            ComposeUiReflectBridge.Role_box_impl(
                                    ComposeUiReflectBridge.Role$Companion_getButton_o7Vup1c(Role.Companion)
                            ),
                            onClick,
                            8
                    ),
                    icon,
                    false,
                    2
            );
            boolean descChanged = (dirty & 112) == 32;
            Object semanticsBlock = composer.rememberedValue();
            if (descChanged || semanticsBlock == Composer.Companion.getEmpty()) {
                Function1 cb = receiver -> {
                    SemanticsPropertiesKt.setContentDescription((SemanticsPropertyReceiver) receiver, contentDescription);
                    return Unit.INSTANCE;
                };
                composer.updateRememberedValue(cb);
                semanticsBlock = cb;
            }
            Modifier finalMod = ComposeUiReflectBridge.SemanticsModifierKt_semantics$default(
                    clickableMod,
                    false,
                    (Function1) semanticsBlock,
                    1,
                    null
            );
            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer, boxPolicy, finalMod);
            content.invoke(ComposeGraphics.colorBox(unboxColor(fgState)), composer, 112 & dirty >> 12);
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            Modifier capturedMod = modifier;
            MutableInteractionSource capturedSource = interactionSource;
            scope.updateScope((Function2) (c, n) -> {
                renderBlurredButtonSurface(
                        onClick,
                        contentDescription,
                        enabled,
                        capturedMod,
                        capturedSource,
                        content,
                        (Composer) c,
                        RecomposeScopeImplKt.updateChangedFlags(changed | 1),
                        defaultFlags
                );
                return Unit.INSTANCE;
            });
        }
    }
}
