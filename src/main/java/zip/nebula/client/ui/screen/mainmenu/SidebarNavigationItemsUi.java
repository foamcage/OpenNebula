package zip.nebula.client.ui.screen.mainmenu;

import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.foundation.shape.RoundedCornerShapeKt;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.font.FontWeight;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.screen.core.SidebarNavigation;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.MarqueeTextWidget;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

public final class SidebarNavigationItemsUi {
    private SidebarNavigationItemsUi() {
    }

    private static boolean isHovered(State state) {
        return Boolean.TRUE.equals(state.getValue());
    }

    private static long unboxColor(State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit renderSubcategoryList(
            List subcategories,
            String selectedSubcategory,
            Function1 onSubcategorySelect,
            AnimatedVisibilityScope visibilityScope,
            Composer composer,
            int changed
    ) {
        if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            Modifier listMod = ComposeLayout.fillMaxWidth(
                    ComposeLayout.paddingLTRB(
                            Modifier.Companion,
                            ComposeUnits.dp(12.0F),
                            ComposeUnits.dp(4.0F),
                            0.0F,
                            ComposeUnits.dp(4.0F),
                            4
                    ),
                    0.0F,
                    1
            );
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(
                    ComposeLayout.spacedBy(ComposeUnits.dp(2.0F)),
                    Alignment.Companion.getStart(),
                    composer,
                    6
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, colPolicy, listMod);
            composer.startReplaceGroup(1435657373);
            for (Object item : subcategories) {
                String category = (String) item;
                boolean selected = Objects.equals(category, selectedSubcategory);
                boolean invalid = composer.changed(onSubcategorySelect) | composer.changed(category);
                Object onClick = composer.rememberedValue();
                if (invalid || onClick == Composer.Companion.getEmpty()) {
                    Function0 action = () -> SidebarNavigation.dispatchCategorySelect(onSubcategorySelect, category);
                    composer.updateRememberedValue(action);
                    onClick = action;
                }
                renderSubcategoryItem(category, selected, (Function0) onClick, composer, 0);
            }
            composer.endReplaceGroup();
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderSubcategoryItem(
            String label,
            boolean selected,
            Function0 onClick,
            Composer composer,
            int changed
    ) {
        composer = composer.startRestartGroup(-1642732055);
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty = changed | (composer.changed(label) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            dirty |= composer.changed(selected) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            dirty |= composer.changedInstance(onClick) ? 256 : 128;
        }
        if (composer.shouldExecute((dirty & 147) != 146, dirty & 1)) {
            Object rememberedSource = composer.rememberedValue();
            if (rememberedSource == Composer.Companion.getEmpty()) {
                rememberedSource = InteractionSourceKt.MutableInteractionSource();
                composer.updateRememberedValue(rememberedSource);
            }
            MutableInteractionSource interactionSource = (MutableInteractionSource) rememberedSource;
            State hoveredState = HoverInteractionKt.collectIsHoveredAsState(interactionSource, composer, 6);
            boolean hovered = isHovered(hoveredState);
            long textTarget = resolveSubcategoryTextColor(selected, hovered, composer);
            State animatedText = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                    textTarget,
                    null,
                    null,
                    null,
                    composer,
                    0,
                    14
            );
            Modifier rowMod = ComposeLayout.paddingHVDefault(
                    ComposeInteraction.pointerHoverIcon(
                            ComposeInteraction.clickable(
                                    ClipKt.clip(
                                            ComposeLayout.height(
                                                    ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                                                    ComposeUnits.dp(32.0F)
                                            ),
                                            ComposeGraphics.roundedCornerShape(ComposeUnits.dp(6.0F))
                                    ),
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
                    ComposeUnits.dp(12.0F),
                    0.0F,
                    2
            );
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                    Arrangement.INSTANCE.getStart(),
                    Alignment.Companion.getCenterVertically(),
                    composer,
                    48
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, rowPolicy, rowMod);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            Modifier dotBase = ClipKt.clip(
                    ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(4.0F)),
                    RoundedCornerShapeKt.getCircleShape()
            );
            long dotColor;
            if (selected) {
                composer.startReplaceGroup(-96187822);
                dotColor = ThemeColors.INSTANCE.primary(composer, 6);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-96187024);
                composer.endReplaceGroup();
                dotColor = ComposeGraphics.colorTransparent();
            }
            BoxKt.Box(ComposeGraphics.backgroundDefault(dotBase, dotColor, null, 2), composer, 0);
            SpacerKt.Spacer(ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(8.0F)), composer, 6);
            FontWeight weight = selected ? FontWeight.Companion.getMedium() : FontWeight.Companion.getNormal();
            MarqueeTextWidget.renderSection(
                    label,
                    hovered,
                    ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2),
                    NebulaTypography.INSTANCE.getBODY_STYLE(),
                    unboxColor(animatedText),
                    TextUnitKt.getSp(13),
                    weight,
                    0.0F,
                    0.0F,
                    composer,
                    196608 | 14 & dirty,
                    384
            );
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            scope.updateScope(
                    (Function2) (c, n) -> SidebarNavigation.recomposeSubcategoryItem(
                            label,
                            selected,
                            onClick,
                            changed,
                            (Composer) c,
                            ((Number) n).intValue()
                    )
            );
        }
    }

    @Composable
    private static long resolveSubcategoryTextColor(boolean selected, boolean hovered, Composer composer) {
        if (selected) {
            composer.startReplaceGroup(1882470294);
            long color = ThemeColors.INSTANCE.primary(composer, 6);
            composer.endReplaceGroup();
            return color;
        }
        if (hovered) {
            composer.startReplaceGroup(1882471924);
            long color = ThemeColors.INSTANCE.onBackground(composer, 6);
            composer.endReplaceGroup();
            return color;
        }
        composer.startReplaceGroup(1882473787);
        long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer, 6), 0.8F);
        composer.endReplaceGroup();
        return color;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderNavItem(
            String iconName,
            String title,
            boolean selected,
            Function0 onClick,
            Composer composer,
            int changed
    ) {
        composer = composer.startRestartGroup(1056357122);
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty = changed | (composer.changed(iconName) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            dirty |= composer.changed(title) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            dirty |= composer.changed(selected) ? 256 : 128;
        }
        if ((changed & 3072) == 0) {
            dirty |= composer.changedInstance(onClick) ? 2048 : 1024;
        }
        if (composer.shouldExecute((dirty & 1171) != 1170, dirty & 1)) {
            Object rememberedSource = composer.rememberedValue();
            if (rememberedSource == Composer.Companion.getEmpty()) {
                rememberedSource = InteractionSourceKt.MutableInteractionSource();
                composer.updateRememberedValue(rememberedSource);
            }
            MutableInteractionSource interactionSource = (MutableInteractionSource) rememberedSource;
            State hoveredState = HoverInteractionKt.collectIsHoveredAsState(interactionSource, composer, 6);
            boolean hovered = isHovered(hoveredState);
            long fgTarget = resolveNavForegroundColor(selected, hovered, composer);
            State animatedFg = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                    fgTarget,
                    null,
                    null,
                    null,
                    composer,
                    0,
                    14
            );
            long bgTarget = resolveNavBackgroundColor(selected, hovered, composer);
            State animatedBg = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                    bgTarget,
                    null,
                    null,
                    null,
                    composer,
                    0,
                    14
            );
            Modifier rowMod = ComposeLayout.paddingHVDefault(
                    ComposeInteraction.clickable(
                            ComposeInteraction.pointerHoverIcon(
                                    ComposeGraphics.backgroundDefault(
                                            ClipKt.clip(
                                                    ComposeLayout.defaultMinSize(
                                                            ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                                                            0.0F,
                                                            ComposeUnits.dp(40.0F),
                                                            1
                                                    ),
                                                    NebulaUiPrimitives.getCORNER_SHAPE()
                                            ),
                                            unboxColor(animatedBg),
                                            null,
                                            2
                                    ),
                                    PointerIcon.Companion.getHand(),
                                    false,
                                    2
                            ),
                            interactionSource,
                            null,
                            false,
                            null,
                            null,
                            onClick,
                            28
                    ),
                    ComposeUnits.dp(12.0F),
                    0.0F,
                    2
            );
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                    ComposeLayout.spacedBy(ComposeUnits.dp(12.0F)),
                    Alignment.Companion.getCenterVertically(),
                    composer,
                    54
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, rowPolicy, rowMod);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            Painter iconPainter = ComposeImageResources.rememberIconPainter(iconName, composer, 14 & dirty);
            long fgColor = unboxColor(animatedFg);
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(
                    iconPainter,
                    null,
                    ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(20.0F)),
                    fgColor,
                    composer,
                    432 | Painter.$stable,
                    0
            );
            TextStyle textStyle = selected
                    ? NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE()
                    : NebulaTypography.INSTANCE.getBODY_STYLE();
            MarqueeTextWidget.renderSection(
                    title,
                    hovered,
                    ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2),
                    textStyle,
                    fgColor,
                    TextUnitKt.getSp(14),
                    null,
                    0.0F,
                    0.0F,
                    composer,
                    196608 | 14 & dirty >> 3,
                    448
            );
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            scope.updateScope(
                    (Function2) (c, n) -> SidebarNavigation.recomposeNavItem(
                            iconName,
                            title,
                            selected,
                            onClick,
                            changed,
                            (Composer) c,
                            ((Number) n).intValue()
                    )
            );
        }
    }

    @Composable
    private static long resolveNavForegroundColor(boolean selected, boolean hovered, Composer composer) {
        if (selected) {
            composer.startReplaceGroup(1546923279);
            long color = ThemeColors.INSTANCE.primary(composer, 6);
            composer.endReplaceGroup();
            return color;
        }
        if (hovered) {
            composer.startReplaceGroup(1546924909);
            long color = ThemeColors.INSTANCE.onBackground(composer, 6);
            composer.endReplaceGroup();
            return color;
        }
        composer.startReplaceGroup(1546926319);
        long color = ThemeColors.INSTANCE.onSurface(composer, 6);
        composer.endReplaceGroup();
        return color;
    }

    @Composable
    private static long resolveNavBackgroundColor(boolean selected, boolean hovered, Composer composer) {
        if (selected) {
            composer.startReplaceGroup(1546930932);
            long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer, 6), 0.1F);
            composer.endReplaceGroup();
            return color;
        }
        if (hovered) {
            composer.startReplaceGroup(1546932981);
            long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer, 6), 0.06F);
            composer.endReplaceGroup();
            return color;
        }
        composer.startReplaceGroup(1546934445);
        composer.endReplaceGroup();
        return ComposeGraphics.colorTransparent();
    }
}
