package zip.nebula.client.ui.widget.primitive;

import androidx.compose.animation.AnimatedContentKt;
import androidx.compose.animation.AnimatedContentScope;
import androidx.compose.animation.AnimatedContentTransitionScope;
import androidx.compose.animation.AnimatedVisibilityKt;
import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.animation.ContentTransform;
import androidx.compose.animation.core.AnimateAsStateKt;
import androidx.compose.foundation.ImageKt;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.interaction.PressInteractionKt;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.HorizontalOrVertical;
import androidx.compose.foundation.layout.Arrangement.Vertical;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.FlowLayoutKt;
import androidx.compose.foundation.layout.FlowRowScope;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Horizontal;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.FilterQuality;
import androidx.compose.ui.graphics.GraphicsLayerModifierKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.ArrayList;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.functions.Function4;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.ui.widget.core.PriorityListSettingWidget;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class PriorityListRowUi {

    private PriorityListRowUi() {
    }

    private static boolean readBool(State state) {
        return (Boolean) state.getValue();
    }

    private static long readColor(State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    private static float readFloat(State state) {
        return KotlinReflectBridge.unboxFloat(state.getValue());
    }

    public static int computeSlideInOffset(int direction, int fullHeight) {
        return fullHeight * direction;
    }

    public static int computeSlideOutOffset(int direction, int fullHeight) {
        return -fullHeight * direction;
    }

    public static ContentTransform buildRankTransition(AnimatedContentTransitionScope transitionScope) {
        int targetVal = ((Number) transitionScope.getTargetState()).intValue();
        int initialVal = ((Number) transitionScope.getInitialState()).intValue();
        int direction = targetVal < initialVal ? -1 : 1;
        return AnimatedContentKt.togetherWith(
            ComposeUiReflectBridge.EnterExitTransitionKt_slideInVertically$default(
                null,
                (Function1) number -> computeSlideInOffset(direction, KotlinReflectBridge.unboxInt(number)),
                1,
                null
            ).plus(ComposeInteraction.fadeIn(null, 0.0F, 3)),
            ComposeUiReflectBridge.EnterExitTransitionKt_slideOutVertically$default(
                null,
                (Function1) number -> computeSlideOutOffset(direction, KotlinReflectBridge.unboxInt(number)),
                1,
                null
            ).plus(ComposeInteraction.fadeOut(null, 0.0F, 3))
        );
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit renderRankNumber(long color, AnimatedContentScope scope, int rank, Composer composer, int changed) {
        int index = changed;
        if ((changed & 48) == 0) {
            index = changed | (composer.changed(rank) ? 32 : 16);
        }
        if (composer.shouldExecute((index & 145) != 144, index & 1)) {
            String rankText = String.valueOf(rank);
            TextStyle style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                rankText, null, color, null, TextUnitKt.getSp(12), null, null, null, 0L, null, null,
                0L, 0, false, 0, 0, null, style, composer, 24576, 0, 131050
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit renderHighestPriorityBadge(long accentColor, AnimatedVisibilityScope scope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            TextStyle bodyStyle = NebulaTypography.INSTANCE.getBODY_STYLE();
            long badgeColor = ComposeGraphics.colorWithAlpha(accentColor, 0.8F);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                "Highest priority", null, badgeColor, null, TextUnitKt.getSp(11), null, null, null, 0L,
                null, null, 0L, 0, false, 0, 0, null, bodyStyle, composer, 24582, 0, 131050
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static Unit onMoveUpClicked(Function1 callback) {
        callback.invoke(-1);
        return Unit.INSTANCE;
    }

    public static Unit onMoveDownClicked(Function1 callback) {
        callback.invoke(1);
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderPriorityRow(
        int idx,
        String label,
        String iconPath,
        boolean isLast,
        Function1 onMoveDelta,
        Function0 onRemove,
        Composer composer,
        int changed
    ) {
        Composer composer2 = composer.startRestartGroup(849923127);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (composer2.changed(idx) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= composer2.changed(label) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            index |= composer2.changed(iconPath) ? 256 : 128;
        }
        if ((changed & 3072) == 0) {
            index |= composer2.changed(isLast) ? 2048 : 1024;
        }
        if ((changed & 24576) == 0) {
            index |= composer2.changedInstance(onMoveDelta) ? 16384 : 8192;
        }
        if ((changed & 196608) == 0) {
            index |= composer2.changedInstance(onRemove) ? 131072 : 65536;
        }
        if (composer2.shouldExecute((index & 74899) != 74898, index & 1)) {
            MutableInteractionSource interactionSource = (MutableInteractionSource) ComposeStateUtils.remember(
                composer2, InteractionSourceKt::MutableInteractionSource
            );
            State hoveredState = HoverInteractionKt.collectIsHoveredAsState(interactionSource, composer2, 6);
            long primaryColor = ThemeColors.INSTANCE.primary(composer2, 6);
            boolean isFirst = idx == 0;
            long rowTargetBg;
            if (readBool(hoveredState)) {
                composer2.startReplaceGroup(732352490);
                rowTargetBg = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.05F);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(732353474);
                composer2.endReplaceGroup();
                rowTargetBg = ComposeGraphics.colorTransparent();
            }
            State rowBgState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                rowTargetBg, null, null, null, composer2, 0, 14
            );
            State badgeBgState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                ComposeGraphics.colorWithAlpha(primaryColor, isFirst ? 0.22F : 0.1F),
                null, null, null, composer2, 0, 14
            );
            Modifier rowMod = ComposeLayout.paddingLTRB(
                ComposeInteraction.hoverable(
                    ComposeGraphics.backgroundDefault(
                        ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1),
                        readColor(rowBgState),
                        null,
                        2
                    ),
                    interactionSource,
                    false,
                    2
                ),
                ComposeUnits.dp(12.0F), 0.0F, ComposeUnits.dp(10.0F), 0.0F, 10
            );
            HorizontalOrVertical spaced = ComposeLayout.spacedBy(ComposeUnits.dp(10.0F));
            short mask = 432;
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                spaced, Alignment.Companion.getCenterVertically(), composer2, 14 & mask >> 3 | 112 & mask >> 3
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, rowPolicy, rowMod);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            Modifier badgeMod = ComposeGraphics.backgroundDefault(
                ClipKt.clip(ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(26.0F)), NebulaUiPrimitives.getCORNER_SHAPE()),
                readColor(badgeBgState),
                null,
                2
            );
            MeasurePolicy badgePolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer2, badgePolicy, badgeMod);
            Integer rankValue = idx + 1;
            Object cachedTransition = composer2.rememberedValue();
            Function1 transitionSpec;
            if (cachedTransition == Composer.Companion.getEmpty()) {
                transitionSpec = scope -> buildRankTransition((AnimatedContentTransitionScope) scope);
                composer2.updateRememberedValue(transitionSpec);
            } else {
                transitionSpec = (Function1) cachedTransition;
            }
            AnimatedContentKt.AnimatedContent(
                rankValue,
                null,
                transitionSpec,
                null,
                null,
                null,
                (Function4) ComposableLambdaKt.rememberComposableLambda(
                    -2098779925,
                    true,
                    (Function4) (scope, num, innerComposer, innerChanged) -> renderRankNumber(
                        primaryColor,
                        (AnimatedContentScope) scope,
                        ((Number) num).intValue(),
                        (Composer) innerComposer,
                        KotlinReflectBridge.unboxInt(innerChanged)
                    ),
                    composer2,
                    54
                ),
                composer2,
                1573248,
                58
            );
            composer2.endNode();
            if (iconPath != null) {
                composer2.startReplaceGroup(-1149952072);
                Painter iconPainter = ComposeImageResources.rememberImagePainter(
                    iconPath,
                    ComposeGraphicsReflectBridge.FilterQuality$Companion_getNone_f_v9h1I(FilterQuality.Companion),
                    composer2,
                    14 & index >> 6,
                    0
                );
                ImageKt.Image(
                    iconPainter, null, ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(20.0F)),
                    null, null, 0.0F, null, composer2, 432 | Painter.$stable, 120
                );
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1149753145);
                composer2.endReplaceGroup();
            }
            Modifier labelColMod = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            MeasurePolicy labelColPolicy = ColumnKt.columnMeasurePolicy(
                Arrangement.INSTANCE.getTop(), Alignment.Companion.getStart(), composer2, 0
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, labelColPolicy, labelColMod);
            ColumnScope columnScope = ColumnScopeInstance.INSTANCE;
            TextStyle labelStyle = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long labelColor = ThemeColors.INSTANCE.onBackground(composer2, 6);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                label, null, labelColor, null, TextUnitKt.getSp(13), null, null, null, 0L, null, null,
                0L, 0, false, 1, 0, null, labelStyle, composer2, 24576 | 14 & index >> 3, 24576, 114666
            );
            AnimatedVisibilityKt.AnimatedVisibility(
                columnScope,
                isFirst,
                null,
                null,
                null,
                null,
                (Function3) ComposableLambdaKt.rememberComposableLambda(
                    -389796503,
                    true,
                    (Function3) (visScope, innerComposer, innerChanged) -> renderHighestPriorityBadge(
                        primaryColor,
                        (AnimatedVisibilityScope) visScope,
                        (Composer) innerComposer,
                        ((Number) innerChanged).intValue()
                    ),
                    composer2,
                    54
                ),
                composer2,
                1572870,
                30
            );
            composer2.endNode();
            boolean moveCallbackChanged = (index & 57344) == 16384;
            Object cachedUp = composer2.rememberedValue();
            Function0 moveUpAction;
            if (!moveCallbackChanged && cachedUp != Composer.Companion.getEmpty()) {
                moveUpAction = (Function0) cachedUp;
            } else {
                moveUpAction = () -> onMoveUpClicked(onMoveDelta);
                composer2.updateRememberedValue(moveUpAction);
            }
            NebulaUiPrimitives.renderSectionAlt(
                "arrow-up", "Move up", moveUpAction, null, !isFirst, false, false,
                ComposeUnits.dp(26.0F), ComposeUnits.dp(13.0F), composer2, 113246262, 104
            );
            Object cachedDown = composer2.rememberedValue();
            Function0 moveDownAction;
            if (!moveCallbackChanged && cachedDown != Composer.Companion.getEmpty()) {
                moveDownAction = (Function0) cachedDown;
            } else {
                moveDownAction = () -> onMoveDownClicked(onMoveDelta);
                composer2.updateRememberedValue(moveDownAction);
            }
            NebulaUiPrimitives.renderSectionAlt(
                "arrow-down", "Move down", moveDownAction, null, !isLast, false, false,
                ComposeUnits.dp(26.0F), ComposeUnits.dp(13.0F), composer2, 113246262, 104
            );
            NebulaUiPrimitives.renderSectionAlt(
                "x", "Remove", onRemove, null, false, true, false,
                ComposeUnits.dp(26.0F), ComposeUnits.dp(13.0F), composer2, 113442870 | 896 & index >> 9, 88
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (recomposer, rechanged) -> recomposePriorityRow(
                idx, label, iconPath, isLast, onMoveDelta, onRemove, changed,
                (Composer) recomposer, ((Number) rechanged).intValue()
            ));
        }
    }

    public static Unit recomposePriorityRow(
        int idx, String label, String iconPath, boolean isLast,
        Function1 onMoveDelta, Function0 onRemove, int index, Composer composer, int changed
    ) {
        renderPriorityRow(idx, label, iconPath, isLast, onMoveDelta, onRemove, composer, RecomposeScopeImplKt.updateChangedFlags(index | 1));
        return Unit.INSTANCE;
    }

    public static Unit applyChipPressScale(State scaleState, GraphicsLayerScope layerScope) {
        float scale = readFloat(scaleState);
        layerScope.setScaleX(scale);
        layerScope.setScaleY(scale);
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderAvailableChip(String label, String iconPath, Function0 action, Composer composer, int idx) {
        Composer composer2 = composer.startRestartGroup(2075736937);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(label) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(iconPath) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(action) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            MutableInteractionSource interactionSource = (MutableInteractionSource) ComposeStateUtils.remember(
                composer2, InteractionSourceKt::MutableInteractionSource
            );
            State hoveredState = HoverInteractionKt.collectIsHoveredAsState(interactionSource, composer2, 6);
            State pressedState = PressInteractionKt.collectIsPressedAsState(interactionSource, composer2, 6);
            long primaryColor = ThemeColors.INSTANCE.primary(composer2, 6);
            long bgTarget;
            if (readBool(hoveredState)) {
                composer2.startReplaceGroup(1918383131);
                composer2.endReplaceGroup();
                bgTarget = ComposeGraphics.colorWithAlpha(primaryColor, 0.1F);
            } else {
                composer2.startReplaceGroup(1918384540);
                bgTarget = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.03F);
                composer2.endReplaceGroup();
            }
            State bgState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                bgTarget, null, null, null, composer2, 0, 14
            );
            long borderTarget;
            if (readBool(hoveredState)) {
                composer2.startReplaceGroup(1918387292);
                composer2.endReplaceGroup();
                borderTarget = ComposeGraphics.colorWithAlpha(primaryColor, 0.45F);
            } else {
                composer2.startReplaceGroup(1918388464);
                borderTarget = ThemeColors.INSTANCE.divider(composer2, 6);
                composer2.endReplaceGroup();
            }
            State borderState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                borderTarget, null, null, null, composer2, 0, 14
            );
            long textTarget;
            if (readBool(hoveredState)) {
                composer2.startReplaceGroup(1918390932);
                textTarget = ThemeColors.INSTANCE.onBackground(composer2, 6);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1918391862);
                textTarget = ThemeColors.INSTANCE.onSurface(composer2, 6);
                composer2.endReplaceGroup();
            }
            State textState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                textTarget, null, null, null, composer2, 0, 14
            );
            State scaleState = AnimateAsStateKt.animateFloatAsState(
                readBool(pressedState) ? 0.95F : 1.0F, null, 0.0F, null, null, composer2, 0, 30
            );
            boolean scaleChanged = composer2.changed(scaleState);
            Object cachedScaleLayer = composer2.rememberedValue();
            Function1 scaleLayer;
            if (!scaleChanged && cachedScaleLayer != Composer.Companion.getEmpty()) {
                scaleLayer = (Function1) cachedScaleLayer;
            } else {
                scaleLayer = scope -> applyChipPressScale(scaleState, (GraphicsLayerScope) scope);
                composer2.updateRememberedValue(scaleLayer);
            }
            Modifier chipMod = ComposeLayout.paddingHVDefault(
                ComposeInteraction.pointerHoverIcon(
                    ComposeInteraction.clickable(
                        ComposeGraphics.border(
                            ComposeGraphics.backgroundDefault(
                                ClipKt.clip(
                                    ComposeLayout.height(
                                        GraphicsLayerModifierKt.graphicsLayer(Modifier.Companion, scaleLayer),
                                        ComposeUnits.dp(30.0F)
                                    ),
                                    PriorityListSettingWidget.CARD_CORNER_SHAPE
                                ),
                                readColor(bgState),
                                null,
                                2
                            ),
                            ComposeUnits.dp(1.0F),
                            readColor(borderState),
                            PriorityListSettingWidget.CARD_CORNER_SHAPE
                        ),
                        interactionSource,
                        null,
                        false,
                        null,
                        null,
                        action,
                        28
                    ),
                    PointerIcon.Companion.getHand(),
                    false,
                    2
                ),
                ComposeUnits.dp(10.0F),
                0.0F,
                2
            );
            HorizontalOrVertical spaced = ComposeLayout.spacedBy(ComposeUnits.dp(7.0F));
            short mask = 432;
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                spaced, Alignment.Companion.getCenterVertically(), composer2, 14 & mask >> 3 | 112 & mask >> 3
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, rowPolicy, chipMod);
            Painter plusPainter = ComposeImageResources.rememberIconPainter("plus", composer2, 6);
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(
                plusPainter, null, ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(11.0F)),
                primaryColor, composer2, 432 | Painter.$stable, 0
            );
            if (iconPath != null) {
                composer2.startReplaceGroup(1246240198);
                Painter itemPainter = ComposeImageResources.rememberImagePainter(
                    iconPath,
                    ComposeGraphicsReflectBridge.FilterQuality$Companion_getNone_f_v9h1I(FilterQuality.Companion),
                    composer2,
                    14 & index >> 3,
                    0
                );
                ImageKt.Image(
                    itemPainter, null, ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(16.0F)),
                    null, null, 0.0F, null, composer2, 432 | Painter.$stable, 120
                );
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1246439125);
                composer2.endReplaceGroup();
            }
            TextStyle bodyStyle = NebulaTypography.INSTANCE.getBODY_STYLE();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                label, null, readColor(textState), null, TextUnitKt.getSp(12), null, null, null, 0L,
                null, null, 0L, 0, false, 1, 0, null, bodyStyle, composer2, 24576 | 14 & index, 24576, 114666
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (recomposer, rechanged) -> recomposeAvailableChip(
                label, iconPath, action, idx, (Composer) recomposer, ((Number) rechanged).intValue()
            ));
        }
    }

    public static Unit recomposeAvailableChip(String label, String iconPath, Function0 action, int idx, Composer composer, int changed) {
        renderAvailableChip(label, iconPath, action, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static Unit appendOptionIfAbsent(int optionId, List list) {
        if (!list.contains(optionId)) {
            list.add(optionId);
        }
        return Unit.INSTANCE;
    }

    public static Unit onAvailableOptionClicked(Function1 callback, int optionId) {
        callback.invoke((Function1) list -> appendOptionIfAbsent(optionId, (List) list));
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit renderAvailableChipsRow(
        String[] labels, List selectedIds, List icons, Function1 callback, FlowRowScope flowRowScope, Composer composer, int idx
    ) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            List<Integer> unselected = new ArrayList<>();
            for (Object item : ArraysKt.getIndices(labels)) {
                int candidate = ((Number) item).intValue();
                if (!selectedIds.contains(candidate)) {
                    unselected.add(candidate);
                }
            }
            for (int optionIndex : unselected) {
                composer.startMovableGroup(1185440516, optionIndex);
                String optionLabel = labels[optionIndex];
                String optionIcon = (String) CollectionsKt.getOrNull(icons, optionIndex);
                boolean actionChanged = composer.changed(callback) | composer.changed(optionIndex);
                Object cachedAction = composer.rememberedValue();
                Function0 clickAction;
                if (!actionChanged && cachedAction != Composer.Companion.getEmpty()) {
                    clickAction = (Function0) cachedAction;
                } else {
                    final int capturedIdx = optionIndex;
                    clickAction = () -> onAvailableOptionClicked(callback, capturedIdx);
                    composer.updateRememberedValue(clickAction);
                }
                renderAvailableChip(optionLabel, optionIcon, clickAction, composer, 0);
                composer.endMovableGroup();
            }
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit renderAvailableSection(
        String[] labels, List selectedIds, List icons, Function1 callback, AnimatedVisibilityScope scope, Composer composer, int idx
    ) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            Vertical spaced = ComposeLayout.spacedBy(ComposeUnits.dp(10.0F));
            byte mask = 48;
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(
                spaced, start, composer, 14 & mask >> 3 | 112 & mask >> 3
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, colPolicy, Modifier.Companion);
            NebulaUiPrimitives.renderSection("Available", null, composer, 6, 2);
            Modifier flowMod = ComposeUiReflectBridge.AnimationModifierKt_animateContentSize$default(
                ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), null, null, 3, null
            );
            FlowLayoutKt.FlowRow(
                flowMod,
                ComposeLayout.spacedBy(ComposeUnits.dp(6.0F)),
                ComposeLayout.spacedBy(ComposeUnits.dp(6.0F)),
                null,
                0,
                0,
                (Function3) ComposableLambdaKt.rememberComposableLambda(
                    335710952,
                    true,
                    (Function3) (flowScope, innerComposer, innerChanged) -> renderAvailableChipsRow(
                        labels, selectedIds, icons, callback,
                        (FlowRowScope) flowScope, (Composer) innerComposer, ((Number) innerChanged).intValue()
                    ),
                    composer,
                    54
                ),
                composer,
                1573296,
                56
            );
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }
}
