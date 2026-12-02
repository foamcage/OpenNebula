package zip.nebula.client.ui.widget.input;

import androidx.compose.animation.AnimatedVisibilityKt;
import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.animation.core.AnimateAsStateKt;
import androidx.compose.foundation.ScrollState;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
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
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection;
import androidx.compose.ui.input.pointer.AwaitPointerEventScope;
import androidx.compose.ui.input.pointer.PointerEvent;
import androidx.compose.ui.input.pointer.PointerEventPass;
import androidx.compose.ui.input.pointer.PointerEventType;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.input.pointer.PointerInputChange;
import androidx.compose.ui.input.pointer.PointerInputEventHandler;
import androidx.compose.ui.input.pointer.PointerInputScope;
import androidx.compose.ui.input.pointer.SuspendingPointerInputFilterKt;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.TextUnitKt;
import androidx.compose.ui.unit.Velocity;
import androidx.compose.ui.unit.VelocityKt;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.RestrictedSuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.surface.SettingRowContainer;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class RouteDropdownMenu {

    private RouteDropdownMenu() {
    }

    public static void renderPanel(
        String label,
        String iconName,
        boolean enabled,
        Function0 onClick,
        boolean destructive,
        Composer composer2,
        int idx,
        int defaultFlags
    ) {
        composer2 = composer2.startRestartGroup(-977076876);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(label) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(iconName) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(enabled) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(onClick) ? 2048 : 1024;
        }
        if ((defaultFlags & 16) != 0) {
            index |= 24576;
        } else if ((idx & 24576) == 0) {
            index |= composer2.changed(destructive) ? 16384 : 8192;
        }
        if (composer2.shouldExecute((index & 9363) != 9362, index & 1)) {
            if ((defaultFlags & 16) != 0) {
                destructive = false;
            }
            Object cachedInteraction = composer2.rememberedValue();
            if (cachedInteraction == Composer.Companion.getEmpty()) {
                cachedInteraction = InteractionSourceKt.MutableInteractionSource();
                composer2.updateRememberedValue(cachedInteraction);
            }
            MutableInteractionSource interactionSource = (MutableInteractionSource) cachedInteraction;
            State hoveredState = HoverInteractionKt.collectIsHoveredAsState(interactionSource, composer2, 6);
            boolean isHovered = (Boolean) hoveredState.getValue();

            long accentColor;
            if (destructive) {
                composer2.startReplaceGroup(1626969914);
                accentColor = ThemeColors.INSTANCE.error(composer2, 6);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1626970689);
                accentColor = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
            }
            long bgTarget = isHovered && enabled
                ? ComposeGraphics.colorWithAlpha(accentColor, 0.1F)
                : ComposeGraphics.colorTransparent();
            State bgColorState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                bgTarget, null, null, null, composer2, 0, 14
            );

            long contentTarget;
            if (!enabled) {
                composer2.startReplaceGroup(1626979078);
                contentTarget = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.4F);
                composer2.endReplaceGroup();
            } else if (!isHovered && !destructive) {
                composer2.startReplaceGroup(1626982049);
                contentTarget = ThemeColors.INSTANCE.onSurface(composer2, 6);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1626980794);
                composer2.endReplaceGroup();
                contentTarget = accentColor;
            }
            State contentColorState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                contentTarget, null, null, null, composer2, 0, 14
            );

            PointerIcon cursor = enabled ? PointerIcon.Companion.getHand() : PointerIcon.Companion.getDefault();
            Modifier buttonMod = ComposeLayout.paddingHVDefault(
                ComposeInteraction.pointerHoverIcon(
                    ComposeInteraction.clickable(
                        ComposeGraphics.backgroundDefault(
                            ClipKt.clip(
                                ComposeLayout.height(Modifier.Companion, ComposeUnits.dp(30.0F)),
                                ComposeGraphics.roundedCornerShape(ComposeUnits.dp(6.0F))
                            ),
                            ComposeGraphics.colorUnbox((Color) bgColorState.getValue()),
                            null, 2
                        ),
                        interactionSource, null, enabled, null, null, onClick, 24
                    ),
                    cursor, false, 2
                ),
                ComposeUnits.dp(10.0F), 0.0F, 2
            );
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(6.0F)),
                Alignment.Companion.getCenterVertically(),
                composer2,
                54
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, rowPolicy, buttonMod);

            Painter iconPainter = ComposeImageResources.rememberIconPainter(iconName, composer2, 14 & index >> 3);
            long fgColor = ComposeGraphics.colorUnbox((Color) contentColorState.getValue());
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(
                iconPainter, null, ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(12.0F)),
                fgColor, composer2, 432 | Painter.$stable, 0
            );
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                label, null, fgColor, null, TextUnitKt.getSp(12), null, null, null,
                0L, null, null, 0L, 0, false, 0, 0, null,
                NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), composer2, 24576 | 14 & index, 0, 131050
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final boolean capDestructive = destructive;
            scopeUpdateScope.updateScope((Function2) (composer, number) -> {
                renderPanel(
                    label, iconName, enabled, onClick, capDestructive,
                    (Composer) composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), defaultFlags
                );
                return Unit.INSTANCE;
            });
        }
    }

    public static void renderPanel(
        Modifier modifier,
        Function3 content,
        Composer composer2,
        int idx,
        int defaultFlags
    ) {
        composer2 = composer2.startRestartGroup(2096800776);
        int index = idx;
        if ((defaultFlags & 1) != 0) {
            index = idx | 6;
        } else if ((idx & 6) == 0) {
            index = idx | (composer2.changed(modifier) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(content) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            if ((defaultFlags & 1) != 0) {
                modifier = Modifier.Companion;
            }
            Modifier cardMod = ComposeLayout.paddingAll(
                ComposeGraphics.border(
                    ComposeGraphics.backgroundDefault(
                        ClipKt.clip(
                            ComposeLayout.fillMaxWidth(modifier, 0.0F, 1),
                            ComposeGraphics.roundedCornerShape(ComposeUnits.dp(10.0F))
                        ),
                        ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.02F),
                        null, 2
                    ),
                    ComposeUnits.dp(1.0F),
                    ThemeColors.INSTANCE.divider(composer2, 6),
                    ComposeGraphics.roundedCornerShape(ComposeUnits.dp(10.0F))
                ),
                ComposeUnits.dp(10.0F)
            );
            int colFlags = 48 | 7168 & index << 6;
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(10.0F)),
                Alignment.Companion.getStart(),
                composer2,
                14 & colFlags >> 3 | 112 & colFlags >> 3
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, colPolicy, cardMod);
            content.invoke(ColumnScopeInstance.INSTANCE, composer2, 6 | 112 & colFlags >> 6);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier capMod = modifier;
            scopeUpdateScope.updateScope((Function2) (composer, number) -> {
                renderPanel(
                    capMod, content, (Composer) composer,
                    RecomposeScopeImplKt.updateChangedFlags(idx | 1), defaultFlags
                );
                return Unit.INSTANCE;
            });
        }
    }

    public static void renderPanel(
        String title,
        String description,
        boolean expanded,
        Function2 trailingHeaderSlot,
        Function2 expandedBodySlot,
        Modifier modifier,
        Composer composer2,
        int idx,
        int defaultFlags
    ) {
        composer2 = composer2.startRestartGroup(1451336813);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(title) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(description) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(expanded) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(trailingHeaderSlot) ? 2048 : 1024;
        }
        if ((idx & 24576) == 0) {
            index |= composer2.changedInstance(expandedBodySlot) ? 16384 : 8192;
        }
        if ((defaultFlags & 32) != 0) {
            index |= 196608;
        } else if ((idx & 196608) == 0) {
            index |= composer2.changed(modifier) ? 131072 : 65536;
        }
        if (composer2.shouldExecute((index & 74899) != 74898, index & 1)) {
            if ((defaultFlags & 32) != 0) {
                modifier = Modifier.Companion;
            }
            Modifier colMod = ComposeLayout.fillMaxWidth(modifier, 0.0F, 1);
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(
                Arrangement.INSTANCE.getTop(), Alignment.Companion.getStart(), composer2, 0
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, colPolicy, colMod);
            ColumnScope columnScope = ColumnScopeInstance.INSTANCE;

            SettingRowContainer.renderSection(
                title,
                description,
                null,
                null,
                ComposableLambdaKt.rememberComposableLambda(
                    -1281655625,
                    true,
                    (Function2) (composer, number) -> renderHeaderTrailingContent(
                        trailingHeaderSlot, (Composer) composer, ((Number) number).intValue()
                    ),
                    composer2,
                    54
                ),
                composer2,
                24576 | 14 & index | 112 & index,
                12
            );

            AnimatedVisibilityKt.AnimatedVisibility(
                columnScope,
                expanded,
                null,
                ComposeUiReflectBridge.EnterExitTransitionKt_expandVertically$default(null, null, false, null, 15, null)
                    .plus(ComposeInteraction.fadeIn(null, 0.0F, 3)),
                ComposeUiReflectBridge.EnterExitTransitionKt_shrinkVertically$default(null, null, false, null, 15, null)
                    .plus(ComposeInteraction.fadeOut(null, 0.0F, 3)),
                null,
                (Function3) ComposableLambdaKt.rememberComposableLambda(
                    -1170824773,
                    true,
                    (Function3) (scope, composer, number) -> renderAnimatedBodyBox(
                        expandedBodySlot, (AnimatedVisibilityScope) scope,
                        (Composer) composer, ((Number) number).intValue()
                    ),
                    composer2,
                    54
                ),
                composer2,
                1600518 | 112 & index >> 3,
                18
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier capMod = modifier;
            scopeUpdateScope.updateScope((Function2) (composer, number) -> {
                renderPanel(
                    title, description, expanded, trailingHeaderSlot, expandedBodySlot, capMod,
                    (Composer) composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), defaultFlags
                );
                return Unit.INSTANCE;
            });
        }
    }

    private static Unit renderHeaderTrailingContent(Function2 slot, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            slot.invoke(composer, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    private static Unit renderAnimatedBodyBox(
        Function2 expandedBodySlot,
        AnimatedVisibilityScope scope,
        Composer composer,
        int idx
    ) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            Modifier paddedMod = ComposeLayout.paddingLTRB(
                Modifier.Companion, ComposeUnits.dp(20.0F), 0.0F, ComposeUnits.dp(20.0F), ComposeUnits.dp(14.0F), 2
            );
            ComposeLayoutHelpers.beginLayoutNode(
                composer, BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false), paddedMod
            );
            expandedBodySlot.invoke(composer, 0);
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static void renderPanelAlt(
        String badgeText,
        boolean hasSelection,
        String summaryText,
        boolean isPlaceholder,
        boolean expanded,
        Function0 onClick,
        float widthDp,
        Composer composer2,
        int idx,
        int defaultFlags
    ) {
        composer2 = composer2.startRestartGroup(118355549);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(badgeText) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(hasSelection) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(summaryText) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changed(isPlaceholder) ? 2048 : 1024;
        }
        if ((idx & 24576) == 0) {
            index |= composer2.changed(expanded) ? 16384 : 8192;
        }
        if ((idx & 196608) == 0) {
            index |= composer2.changedInstance(onClick) ? 131072 : 65536;
        }
        if ((defaultFlags & 64) != 0) {
            index |= 1572864;
        } else if ((idx & 1572864) == 0) {
            index |= composer2.changed(widthDp) ? 1048576 : 524288;
        }
        if (composer2.shouldExecute((index & 599187) != 599186, index & 1)) {
            if ((defaultFlags & 64) != 0) {
                widthDp = ComposeUnits.dp(300.0F);
            }
            Object cachedInteraction = composer2.rememberedValue();
            if (cachedInteraction == Composer.Companion.getEmpty()) {
                cachedInteraction = InteractionSourceKt.MutableInteractionSource();
                composer2.updateRememberedValue(cachedInteraction);
            }
            MutableInteractionSource interactionSource = (MutableInteractionSource) cachedInteraction;
            State hoveredState = HoverInteractionKt.collectIsHoveredAsState(interactionSource, composer2, 6);

            long bgTarget;
            if (!expanded && !(Boolean) hoveredState.getValue()) {
                composer2.startReplaceGroup(2070548656);
                bgTarget = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.05F);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(2070547247);
                bgTarget = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.1F);
                composer2.endReplaceGroup();
            }
            State bgColorState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                bgTarget, null, null, null, composer2, 0, 14
            );

            long badgeTarget;
            if (hasSelection) {
                composer2.startReplaceGroup(2070552202);
                badgeTarget = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(2070553194);
                badgeTarget = ThemeColors.INSTANCE.onSurface(composer2, 6);
                composer2.endReplaceGroup();
            }
            State badgeColorState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                badgeTarget, null, null, null, composer2, 0, 14
            );
            State chevronRotationState = AnimateAsStateKt.animateFloatAsState(
                expanded ? 180.0F : 0.0F, null, 0.0F, null, null, composer2, 0, 30
            );

            Modifier triggerMod = ComposeLayout.paddingLTRB(
                ComposeInteraction.pointerHoverIcon(
                    ComposeInteraction.clickable(
                        ComposeGraphics.backgroundDefault(
                            ClipKt.clip(
                                ComposeLayout.height(
                                    ComposeLayout.width(Modifier.Companion, widthDp), ComposeUnits.dp(32.0F)
                                ),
                                ComposeGraphics.roundedCornerShape(ComposeUnits.dp(6.0F))
                            ),
                            ComposeGraphics.colorUnbox((Color) bgColorState.getValue()),
                            null, 2
                        ),
                        interactionSource, null, false, null, null, onClick, 28
                    ),
                    PointerIcon.Companion.getHand(), false, 2
                ),
                ComposeUnits.dp(6.0F), 0.0F, ComposeUnits.dp(12.0F), 0.0F, 10
            );
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(8.0F)),
                Alignment.Companion.getCenterVertically(),
                composer2,
                54
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, rowPolicy, triggerMod);
            RowScope rowScope = RowScopeInstance.INSTANCE;

            long badgeFg = ComposeGraphics.colorUnbox((Color) badgeColorState.getValue());
            Modifier badgeBoxMod = ComposeLayout.paddingHV(
                ComposeGraphics.backgroundDefault(
                    ClipKt.clip(Modifier.Companion, ComposeGraphics.roundedCornerShape(ComposeUnits.dp(4.0F))),
                    ComposeGraphics.colorWithAlpha(badgeFg, 0.12F),
                    null, 2
                ),
                ComposeUnits.dp(6.0F), ComposeUnits.dp(2.0F)
            );
            ComposeLayoutHelpers.beginLayoutNode(
                composer2, BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false), badgeBoxMod
            );
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                badgeText, null, badgeFg, null, TextUnitKt.getSp(11), null, null, null,
                0L, null, null, TextUnitKt.getSp(14), 0, false, 0, 0, null,
                NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                composer2, 24576 | 14 & index, 48, 129002
            );
            composer2.endNode();

            TextStyle bodyStyle = NebulaTypography.INSTANCE.getBODY_STYLE();
            long summaryColor;
            if (isPlaceholder) {
                composer2.startReplaceGroup(-1425980981);
                summaryColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.6F);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1425979836);
                summaryColor = ThemeColors.INSTANCE.onBackground(composer2, 6);
                composer2.endReplaceGroup();
            }
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                summaryText,
                ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2),
                summaryColor, null, TextUnitKt.getSp(13), null, null, null, 0L, null, null, 0L,
                ComposeGraphics.textOverflowEllipsis(), false, 1, 0, null,
                bodyStyle, composer2, 24576 | 14 & index >> 6, 24960, 110568
            );

            Painter chevronPainter = ComposeImageResources.rememberIconPainter("chevron-down", composer2, 6);
            String chevronDesc = expanded ? "Collapse" : "Expand";
            Modifier chevronSizeMod = ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(10.0F));
            boolean rotChanged = composer2.changed(chevronRotationState);
            Object cachedRotLayer = composer2.rememberedValue();
            if (rotChanged || cachedRotLayer == Composer.Companion.getEmpty()) {
                Function1 rotLayerFn = layerScope -> {
                    ((GraphicsLayerScope) layerScope).setRotationZ(
                        KotlinReflectBridge.unboxFloat(chevronRotationState.getValue())
                    );
                    return Unit.INSTANCE;
                };
                composer2.updateRememberedValue(rotLayerFn);
                cachedRotLayer = rotLayerFn;
            }
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(
                chevronPainter, chevronDesc,
                GraphicsLayerModifierKt.graphicsLayer(chevronSizeMod, (Function1) cachedRotLayer),
                ThemeColors.INSTANCE.onSurface(composer2, 6), composer2, Painter.$stable, 0
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final float capWidth = widthDp;
            scopeUpdateScope.updateScope((Function2) (composer, number) -> {
                renderPanelAlt(
                    badgeText, hasSelection, summaryText, isPlaceholder, expanded, onClick, capWidth,
                    (Composer) composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), defaultFlags
                );
                return Unit.INSTANCE;
            });
        }
    }

    public static Modifier renderPanel(Modifier modifier, ScrollState scrollState, Composer composer, int idx) {
        boolean stateChanged = ((idx & 112 ^ 48) > 32 && composer.changed(scrollState)) || (idx & 48) == 32;
        ScrollCaptureConnection connection = (ScrollCaptureConnection) ComposeStateUtils.remember(
            composer, stateChanged, () -> new ScrollCaptureConnection(scrollState)
        );
        Object cachedHandler = composer.rememberedValue();
        if (stateChanged || cachedHandler == Composer.Companion.getEmpty()) {
            cachedHandler = new ScrollConsumePointerHandler(scrollState);
            composer.updateRememberedValue(cachedHandler);
        }
        return ComposeUiReflectBridge.NestedScrollModifierKt_nestedScroll$default(
            SuspendingPointerInputFilterKt.pointerInput(
                modifier, scrollState, (PointerInputEventHandler) cachedHandler
            ),
            connection, null, 2, null
        );
    }

    public static final class ScrollConsumePointerHandler implements PointerInputEventHandler {

        private final ScrollState scrollState;

        public ScrollConsumePointerHandler(ScrollState scrollState) {
            this.scrollState = scrollState;
        }

        @Override
        public Object invoke(PointerInputScope pointerInputScope, Continuation continuation) {
            Object obj = pointerInputScope.awaitPointerEventScope(
                new ScrollEventAwaitLoop(this.scrollState, null), continuation
            );
            return obj == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? obj : Unit.INSTANCE;
        }

        public static final class ScrollEventAwaitLoop extends RestrictedSuspendLambda
            implements Function2<Object, Object, Object> {

            public int label;
            public Object receiver;
            public final ScrollState scrollState;

            public ScrollEventAwaitLoop(ScrollState scrollState, Continuation continuation) {
                super(2, continuation);
                this.scrollState = scrollState;
            }

            @Override
            public Object invokeSuspend(Object obj) {
                AwaitPointerEventScope scope = (AwaitPointerEventScope) this.receiver;
                Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                Object awaited;
                switch (this.label) {
                    case 0:
                        ResultKt.throwOnFailure(obj);
                        this.receiver = scope;
                        this.label = 1;
                        awaited = scope.awaitPointerEvent(PointerEventPass.Main, this);
                        if (awaited == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                        break;
                    case 1:
                        ResultKt.throwOnFailure(obj);
                        awaited = obj;
                        break;
                    default:
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                int scrollEventType = ComposeUiReflectBridge.PointerEventType$Companion_getScroll_7fucELk(
                    PointerEventType.Companion
                );
                do {
                    PointerEvent event = (PointerEvent) awaited;
                    if (ComposeInteraction.pointerEventTypeEquals(
                        ComposeInteraction.pointerEventType(event), scrollEventType
                    ) && this.scrollState.getMaxValue() != 0) {
                        consumeVerticalScrollChanges(event);
                    }
                    this.receiver = scope;
                    this.label = 1;
                    awaited = scope.awaitPointerEvent(PointerEventPass.Main, this);
                } while (awaited != coroutineSuspended);
                return coroutineSuspended;
            }

            private static void consumeVerticalScrollChanges(PointerEvent event) {
                for (Object item : event.getChanges()) {
                    PointerInputChange change = (PointerInputChange) item;
                    long delta = ComposeUiReflectBridge.PointerInputChange_getScrollDelta_F1C5BW0(change);
                    if (Float.intBitsToFloat((int) (delta & 0xFFFFFFFFL)) != 0.0F) {
                        change.consume();
                    }
                }
            }

            @Override
            public Continuation create(Object obj, Continuation continuation) {
                ScrollEventAwaitLoop loop = new ScrollEventAwaitLoop(this.scrollState, continuation);
                loop.receiver = obj;
                return loop;
            }

            @Override
            public Object invoke(Object obj, Object obj2) {
                return ((ScrollEventAwaitLoop) this.create((AwaitPointerEventScope) obj, (Continuation) obj2))
                    .invokeSuspend(Unit.INSTANCE);
            }
        }
    }

    public static final class ScrollCaptureConnection implements NestedScrollConnection {

        private final ScrollState scrollState;

        public ScrollCaptureConnection(ScrollState scrollState) {
            this.scrollState = scrollState;
        }

        public long onPostScroll_DzOQY0M(long consumed, long available, int source) {
            if (this.scrollState.getMaxValue() > 0) {
                float remY = Float.intBitsToFloat((int) (available & 0xFFFFFFFFL));
                long xBits = (long) Float.floatToRawIntBits(0.0F);
                long yBits = (long) Float.floatToRawIntBits(remY);
                return ComposeUnits.offset(xBits << 32 | yBits & 0xFFFFFFFFL);
            }
            return ComposeUnits.offsetZero();
        }

        public Object onPostFling_RZ2iAVY(long consumed, long available, Continuation continuation) {
            long resultVelocity = this.scrollState.getMaxValue() > 0
                ? VelocityKt.Velocity(0.0F, ComposeTextUnitReflectBridge.Velocity_getY_impl(available))
                : ComposeTextUnitReflectBridge.Velocity$Companion_getZero_9UxMQ8M(Velocity.Companion);
            return ComposeTextUnitReflectBridge.Velocity_box_impl(resultVelocity);
        }

        public long onPreScroll_OzD1aCk(long available, int source) {
            return KotlinReflectBridge.super_NestedScrollConnection_onPreScroll_OzD1aCk(this, available, source);
        }

        public Object onPreFling_QWom1Mo(long available, Continuation continuation) {
            return KotlinReflectBridge.super_NestedScrollConnection_onPreFling_QWom1Mo(this, available, continuation);
        }
    }
}
