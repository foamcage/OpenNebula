package zip.nebula.client.feature.misc.duel;

import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.animation.AnimatedContentKt;
import androidx.compose.animation.AnimatedContentScope;
import androidx.compose.animation.AnimatedContentTransitionScope;
import androidx.compose.animation.ContentTransform;
import androidx.compose.animation.core.Animatable;
import androidx.compose.animation.core.AnimateAsStateKt;
import androidx.compose.animation.core.AnimationSpec;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.Horizontal;
import androidx.compose.foundation.layout.Arrangement.HorizontalOrVertical;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.BoxWithConstraintsKt;
import androidx.compose.foundation.layout.BoxWithConstraintsScope;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Vertical;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.GraphicsLayerModifierKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.LayoutCoordinates;
import androidx.compose.ui.layout.LayoutCoordinatesKt;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.layout.OnGloballyPositionedModifierKt;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.style.TextOverflow;
import androidx.compose.ui.unit.Dp;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.List;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.comparisons.ComparisonsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.ranges.RangesKt;
import kotlinx.coroutines.CoroutineScope;
import zip.nebula.client.network.irc.IrcMinigameType;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.BoardGameCanvas;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
public final class DuelBoardUi {

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSection(DuelSessionManager.View view, Function0 action, Function1 callback, Function1 callback2, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-412679857);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(view) : composer2.changedInstance(view)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(action) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(callback) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(callback2) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            IrcMinigameType game = view.getGame();
            List moves = view.getMoves();
            boolean flag = composer2.changed(game.ordinal()) | composer2.changed(moves);
            Object remembered = ComposeStateUtils.remember(composer2, flag, () -> new DuelMatchState(view.getGame(), view.getMoves()));
            DuelMatchState duelMatchState2 = (DuelMatchState) remembered;
            remembered = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            byte sizeDp = 16;
            BoxWithConstraintsKt.BoxWithConstraints(ComposeLayout.paddingAll((Modifier) remembered, ComposeUnits.dp((float) sizeDp)), null, false, (((kotlin.jvm.functions.Function3) ComposableLambdaKt.rememberComposableLambda(-2076271323, true, ((kotlin.jvm.functions.Function3) (boxWithConstraintsScope, composer, number) -> DuelBoardUi.renderContent(callback2, view, duelMatchState2, callback, action, (androidx.compose.foundation.layout.BoxWithConstraintsScope) boxWithConstraintsScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54))), composer2, 3078, 6);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> DuelBoardUi.renderContent(view, action, callback, callback2, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static final void renderSection(DuelSessionManager.View view, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-143938705);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(view) : composer2.changedInstance(view)) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            long val;
            if (!view.canMove() && !view.isFinished()) {
                composer2.startReplaceGroup(-886137060);
                long color = ThemeColors.INSTANCE.onSurface(composer2, 6);
                composer2.endReplaceGroup();
                val = color;
            } else {
                composer2.startReplaceGroup(-886138052);
                long color2 = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
                val = color2;
            }
            androidx.compose.runtime.State state = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val, ComposeInteraction.tween(180, 0, null, 6), null, null, composer2, 48, 12);
            String id = view.getId();
            boolean flag = composer2.changed(id);
            boolean matched = false;
            Object remembered = ComposeStateUtils.remember(composer2, flag, () -> ComposeInteraction.animatable(1.0F, 0.0F, 2));
            Animatable animatable2 = (Animatable) remembered;
            String id2 = view.getId();
            matched = composer2.changed(id2);
            Object remembered2 = ComposeStateUtils.remember(composer2, matched, () -> ComposeStateUtils.mutableStateOf(view.isFinished()));
            MutableState state3 = (MutableState) remembered2;
            Boolean isFinished = view.isFinished();
            flag = ((index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(view)) | composer2.changed(state3) | composer2.changedInstance(animatable2);
            matched = false;
            Object remembered3 = ComposeStateUtils.remember(composer2, flag, () -> new DuelBoardUi.PrimaryAsyncTask(view, animatable2, state3, null));
            EffectsKt.LaunchedEffect(isFinished, (Function2) remembered3, composer2, 0);
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            matched = composer2.changedInstance(animatable2);
            remembered3 = ComposeStateUtils.remember(composer2, matched, () -> ((kotlin.jvm.functions.Function1) graphicsLayerScope -> DuelBoardUi.getAnimatable(animatable2, (androidx.compose.ui.graphics.GraphicsLayerScope) graphicsLayerScope)));
            Modifier modifier3 = GraphicsLayerModifierKt.graphicsLayer(modifier, (Function1) remembered3);
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp = 8;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            Horizontal horizontal = horizontalOrVertical;
            short mask = 432;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier3);
            Modifier Companion = Modifier.Companion;
            byte sizeDp2 = 6;
            Modifier modifier5 = ComposeLayout.size(Companion, ComposeUnits.dp((float) sizeDp2));
            long val2 = resolveTimestamp(state);
            sizeDp2 = 3;
            BoxKt.Box(ComposeGraphics.background(modifier5, val2, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp2))), composer2, 0);
            String status = view.getStatus();
            remembered3 = null;
            Object cachedValue = composer2.rememberedValue();
            Object item;
            if (cachedValue == Composer.Companion.getEmpty()) {
                Object item2 = null;
                String text = status;
                Function1 callback2 = animatedContentTransitionScope -> DuelBoardUi.resolveContentTransform((androidx.compose.animation.AnimatedContentTransitionScope) animatedContentTransitionScope);
                status = text;
                remembered3 = item2;
                composer2.updateRememberedValue(callback2);
                item = callback2;
            } else {
                item = cachedValue;
            }
            AnimatedContentKt.AnimatedContent(status, (Modifier) remembered3, (Function1) item, null, null, null, ((kotlin.jvm.functions.Function4)(ComposableLambdaKt.rememberComposableLambda(868441633, true, ((kotlin.jvm.functions.Function4) (animatedContentScope, str, composer, number) -> DuelBoardUi.renderContent(state, (androidx.compose.animation.AnimatedContentScope) animatedContentScope, (java.lang.String) str, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54))), composer2, 1573248, 58);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> DuelBoardUi.renderContent(view, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static final void renderSectionAlt(DuelSessionManager.View view, String str, int idx, long longVal, Composer composer2, int primaryChanged) {
        composer2 = composer2.startRestartGroup(1835456174);
        int index = primaryChanged;
        if ((primaryChanged & 6) == 0) {
            index = primaryChanged | (((primaryChanged & 8) == 0 ? composer2.changed(view) : composer2.changedInstance(view)) ? 4 : 2);
        }
        if ((primaryChanged & 48) == 0) {
            index |= composer2.changed(str) ? 32 : 16;
        }
        if ((primaryChanged & 384) == 0) {
            index |= composer2.changed(idx) ? 256 : 128;
        }
        if ((primaryChanged & 3072) == 0) {
            index |= composer2.changed(longVal) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            String id = view.getId();
            boolean flag = composer2.changed(id);
            boolean matched = false;
            Object remembered = ComposeStateUtils.remember(composer2, flag, () -> ComposeInteraction.animatable(1.0F, 0.0F, 2));
            Animatable animatable2 = (Animatable) remembered;
            String id2 = view.getId();
            matched = composer2.changed(id2);
            remembered = ComposeStateUtils.remember(composer2, matched, () -> ComposeStateUtils.mutableStateOf(idx));
            MutableState state2 = (MutableState) remembered;
            remembered = idx;
            flag = (index & 896) == 256 | composer2.changed(state2) | ((index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(view)) | composer2.changedInstance(animatable2);
            matched = false;
            Object remembered2 = ComposeStateUtils.remember(composer2, flag, () -> new DuelBoardUi.AsyncTask(idx, view, animatable2, state2, null));
            EffectsKt.LaunchedEffect(remembered, (Function2) remembered2, composer2, 14 & index >> 6);
            id2 = str + ": " + idx;
            remembered = Modifier.Companion;
            boolean changed = composer2.changedInstance(animatable2);
            remembered2 = ComposeStateUtils.remember(composer2, changed, () -> ((kotlin.jvm.functions.Function1) graphicsLayerScope -> DuelBoardUi.getAnimatablePrimary(animatable2, (androidx.compose.ui.graphics.GraphicsLayerScope) graphicsLayerScope)));
            Modifier modifier2 = GraphicsLayerModifierKt.graphicsLayer((Modifier) remembered, (Function1) remembered2);
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long sp = TextUnitKt.getSp(13);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(id2, modifier2, longVal, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_medium_style, composer2, 24576 | 896 & index >> 3, 0, 131048);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> DuelBoardUi.renderContentAlt(view, str, idx, longVal, primaryChanged, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static final void renderSection(boolean flag, Function0 action, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1893634564);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(flag) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(action) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            Object obj = composer2.rememberedValue();
            byte sizeDp = 0;
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                MutableInteractionSource mutableInteractionSource = InteractionSourceKt.MutableInteractionSource();
                composer2.updateRememberedValue(mutableInteractionSource);
                item = mutableInteractionSource;
            } else {
                item = obj;
            }
            MutableInteractionSource mutableInteractionSource2 = (MutableInteractionSource) item;
            androidx.compose.runtime.State state = HoverInteractionKt.collectIsHoveredAsState(mutableInteractionSource2, composer2, 6);
            androidx.compose.runtime.State state2 = AnimateAsStateKt.animateFloatAsState(isStateHolder(state) ? 0.2F : 0.12F, ComposeInteraction.tween(150, 0, null, 6), 0.0F, null, null, composer2, 48, 28);
            long val;
            if (flag) {
                composer2.startReplaceGroup(1283327017);
                long color = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
                val = color;
            } else {
                composer2.startReplaceGroup(1283328002);
                long color2 = ThemeColors.INSTANCE.error(composer2, 6);
                composer2.endReplaceGroup();
                val = color2;
            }
            long val2 = val;
            item = Modifier.Companion;
            sizeDp = 32;
            item = ComposeLayout.height((Modifier) item, ComposeUnits.dp((float) sizeDp));
            sizeDp = 8;
            item = ComposeInteraction.pointerHoverIcon(ComposeInteraction.clickable(ComposeGraphics.backgroundDefault(ClipKt.clip((Modifier) item, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp))), ComposeGraphics.colorWithAlpha(val2, getFactor(state2)), null, 2), mutableInteractionSource2, null, false, null, null, action, 28), PointerIcon.Companion.getHand(), false, 2);
            sizeDp = 12;
            Modifier modifier = ComposeLayout.paddingHVDefault((Modifier) item, ComposeUnits.dp((float) sizeDp), 0.0F, 2);
            Alignment center = Alignment.Companion.getCenter();
            byte sizeDp2 = 48;
            boolean matched = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(center, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            String str = flag ? "Close" : "Resign";
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long sp = TextUnitKt.getSp(13);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, val2, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_medium_style, composer2, 24576, 0, 131050);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> DuelBoardUi.renderContentAlt(flag, action, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    private static final long resolveTimestamp(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    private static final boolean isUiState(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (Boolean) state2.getValue();
    }

    private static final void resetUiState(MutableState state, boolean flag) {
        Boolean boolVal = flag;
        state.setValue(boolVal);
    }

    private static final int resolveCount(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return ((Number) state2.getValue()).intValue();
    }

    private static final void resetUiStateAlt(MutableState state, int idx) {
        Integer intVal = idx;
        state.setValue(intVal);
    }

    private static final boolean isStateHolder(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    private static final float getFactor(androidx.compose.runtime.State state) {
        return ((Number) state.getValue()).floatValue();
    }

    public static final Unit resolveTransformCallback(Function1 callback, LayoutCoordinates layoutCoordinates) {
        callback.invoke(LayoutCoordinatesKt.boundsInRoot(layoutCoordinates));
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContent(Function1 callback, DuelSessionManager.View view, DuelMatchState duelMatchState, Function1 callback2, Function0 action, BoxWithConstraintsScope boxWithConstraintsScope, Composer composer, int idx) {
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer.changed(boxWithConstraintsScope) ? 4 : 2);
        }
        if (composer.shouldExecute((index & 19) != 18, index & 1)) {
            short mask = 420;
            byte sizeDp = 0;
            Dp dp = ComposeUnits.dpBox(ComposeUnits.dp((float) mask));
            float amount = ComposeUiReflectBridge.BoxWithConstraintsScope_getMaxWidth_D9Ej5fM(boxWithConstraintsScope);
            float amount2 = 0.48F;
            float amount3 = ComposeUnits.dpUnbox((Dp) ComparisonsKt.minOf(dp, ComposeUnits.dpBox(ComposeUnits.dp(amount * amount2 + 0.0F))));
            Modifier modifier = ComposeLayout.width(boxWithConstraintsScope.align(Modifier.Companion, Alignment.Companion.getTopEnd()), amount3);
            float amount4 = ComposeUiReflectBridge.BoxWithConstraintsScope_getMaxHeight_D9Ej5fM(boxWithConstraintsScope);
            sizeDp = 32;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            Dp dp2 = ComposeUnits.dpBox(ComposeUnits.dp(amount4 - dpSize + 0.0F));
            byte sizeDp2 = 0;
            byte sizeDp3 = 0;
            Modifier modifier2 = ComposeLayout.heightIn(modifier, 0.0F, ComposeUnits.dpUnbox((Dp) RangesKt.coerceAtLeast(dp2, ComposeUnits.dpBox(ComposeUnits.dp((float) sizeDp2)))), 1);
            sizeDp3 = ((composer.changed(callback)) ? (byte) 1 : (byte) 0);
            Object obj = composer.rememberedValue();
            byte sizeDp4 = 0;
            Object item;
            if (((sizeDp3) == 0) && obj != Composer.Companion.getEmpty()) {
                item = obj;
            } else {
                Modifier modifier3 = modifier2;
                item = ((kotlin.jvm.functions.Function1) layoutCoordinates -> DuelBoardUi.resolveTransformCallback(callback, (androidx.compose.ui.layout.LayoutCoordinates) layoutCoordinates));
                modifier2 = modifier3;
                Function1 callback3 = (Function1) item;
                composer.updateRememberedValue(callback3);
                item = callback3;
            }
            Modifier modifier4 = OnGloballyPositionedModifierKt.onGloballyPositioned(modifier2, (Function1) item);
            sizeDp2 = 12;
            sizeDp3 = 0;
            Modifier modifier5 = ComposeGraphics.backgroundDefault(ClipKt.clip(modifier4, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp2))), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.surface(composer, 6), 0.97F), null, 2);
            sizeDp2 = 1;
            sizeDp3 = 0;
            float dpSize2 = ComposeUnits.dp((float) sizeDp2);
            long color = ThemeColors.INSTANCE.divider(composer, 6);
            sizeDp2 = 12;
            sizeDp3 = 0;
            Modifier modifier6 = ComposeGraphics.border(modifier5, dpSize2, color, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp2)));
            sizeDp2 = 16;
            sizeDp3 = 0;
            Modifier modifier7 = ComposeLayout.paddingAll(modifier6, ComposeUnits.dp((float) sizeDp2));
            sizeDp3 = 10;
            androidx.compose.foundation.layout.Arrangement.Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp3));
            sizeDp4 = 48;
            androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(vertical, start, composer, 14 & sizeDp4 >> 3 | 112 & sizeDp4 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier7);
            ColumnScope columnScope = ColumnScopeInstance.INSTANCE;
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp5 = 8;
            Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp5));
            short mask2 = 432;
            Modifier Companion = Modifier.Companion;
            MeasurePolicy measurePolicy2 = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer, 14 & mask2 >> 3 | 112 & mask2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy2, Companion);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            Modifier modifier10 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            byte sizeDp6 = 0;
            androidx.compose.foundation.layout.Arrangement.Vertical top = Arrangement.INSTANCE.getTop();
            androidx.compose.ui.Alignment.Horizontal start2 = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy3 = ColumnKt.columnMeasurePolicy(top, start2, composer, 14 & sizeDp6 >> 3 | 112 & sizeDp6 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy3, modifier10);
            String labelPrimary = view.getGame().getLabelPrimary();
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long color2 = ThemeColors.INSTANCE.onBackground(composer, 6);
            long sp = TextUnitKt.getSp(18);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(labelPrimary, null, color2, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_medium_style, composer, 24576, 0, 131050);
            labelPrimary = "vs " + view.getOpponent();
            body_medium_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            color2 = ThemeColors.INSTANCE.onSurface(composer, 6);
            sp = TextUnitKt.getSp(12);
            int index2 = ComposeGraphics.textOverflowEllipsis();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(labelPrimary, null, color2, null, sp, null, null, null, 0L, null, null, 0L, index2, false, 1, 0, null, body_medium_style, composer, 24576, 24960, 110570);
            composer.endNode();
            renderSection(view.isFinished(), action, composer, 0);
            composer.endNode();
            renderSection(view, composer, DuelSessionManager.View.STABILITY_FLAGS);
            BoardGameCanvas.renderBoardCanvas(view, duelMatchState, callback2, columnScope.align(columnScope.weight(Modifier.Companion, 1.0F, false), Alignment.Companion.getCenterHorizontally()), composer, DuelSessionManager.View.STABILITY_FLAGS | DuelMatchState.COUNT << 3, 0);
            if (view.getGame() != IrcMinigameType.REVERSI && view.getGame() != IrcMinigameType.DOTS_AND_BOXES) {
                composer.startReplaceGroup(1987904775);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(1987628968);
                Modifier modifier12 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
                Horizontal spaceBetween = Arrangement.INSTANCE.getSpaceBetween();
                byte sizeDp7 = 54;
                Vertical top2 = Alignment.Companion.getTop();
                MeasurePolicy measurePolicy4 = RowKt.rowMeasurePolicy(spaceBetween, top2, composer, 14 & sizeDp7 >> 3 | 112 & sizeDp7 >> 3);
                ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy4, modifier12);
                renderSectionAlt(view, "Purple", duelMatchState.resolveCount(1), BoardGameCanvas.getPLAYER_ONE_COLOR(), composer, 48 | DuelSessionManager.View.STABILITY_FLAGS);
                renderSectionAlt(view, "Gold", duelMatchState.resolveCount(2), BoardGameCanvas.getPLAYER_TWO_COLOR(), composer, 48 | DuelSessionManager.View.STABILITY_FLAGS);
                composer.endNode();
                composer.endReplaceGroup();
            }
            String label = view.getGame().getLabel();
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long color3 = ThemeColors.INSTANCE.onSurface(composer, 6);
            long sp2 = TextUnitKt.getSp(12);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(label, null, color3, null, sp2, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style, composer, 24576, 0, 131050);
            String str = view.getGame() == IrcMinigameType.TIC_TAC_TOE ? (view.getSide() == 1 ? "X" : "O") : (view.getSide() == 1 ? "purple" : "gold");
            String text = "You: " + str + "  \u00b7  Chat works normally\nEsc closes chat first, then the duel";
            TextStyle body_style2 = NebulaTypography.INSTANCE.getBODY_STYLE();
            long color4 = ThemeColors.INSTANCE.onSurface(composer, 6);
            long sp3 = TextUnitKt.getSp(11);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text, null, color4, null, sp3, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style2, composer, 24576, 0, 131050);
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(DuelSessionManager.View view, Function0 action, Function1 callback, Function1 callback2, int idx, Composer composer, int changed) {
        renderSection(view, action, callback, callback2, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit getAnimatable(Animatable animatable, GraphicsLayerScope graphicsLayerScope) {
        graphicsLayerScope.setAlpha(0.4F + ((Number) animatable.getValue()).floatValue() * 0.6F);
        graphicsLayerScope.setScaleX(0.96F + ((Number) animatable.getValue()).floatValue() * 0.04F);
        graphicsLayerScope.setScaleY(graphicsLayerScope.getScaleX());
        return Unit.INSTANCE;
    }

    public static final ContentTransform resolveContentTransform(AnimatedContentTransitionScope animatedContentTransitionScope) {
        return AnimatedContentKt.togetherWith(ComposeInteraction.fadeIn(ComposeInteraction.tween(180, 0, null, 6), 0.0F, 2), ComposeInteraction.fadeOut(ComposeInteraction.tween(100, 0, null, 6), 0.0F, 2));
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContent(androidx.compose.runtime.State state, AnimatedContentScope animatedContentScope, String str, Composer composer, int idx) {
        int index = idx;
        if ((idx & 48) == 0) {
            index = idx | (composer.changed(str) ? 32 : 16);
        }
        if (composer.shouldExecute((index & 145) != 144, index & 1)) {
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long val = resolveTimestamp(state);
            long sp = TextUnitKt.getSp(14);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, val, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_medium_style, composer, 24576 | 14 & index >> 3, 0, 131050);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(DuelSessionManager.View view, int idx, Composer composer, int changed) {
        renderSection(view, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit getAnimatablePrimary(Animatable animatable, GraphicsLayerScope graphicsLayerScope) {
        graphicsLayerScope.setScaleX(((Number) animatable.getValue()).floatValue());
        graphicsLayerScope.setScaleY(((Number) animatable.getValue()).floatValue());
        return Unit.INSTANCE;
    }

    public static final Unit renderContentAlt(DuelSessionManager.View view, String str, int idx, long longVal, int index, Composer composer, int changed) {
        renderSectionAlt(view, str, idx, longVal, composer, RecomposeScopeImplKt.updateChangedFlags(index | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentAlt(boolean flag, Function0 action, int idx, Composer composer, int changed) {
        renderSection(flag, action, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final boolean isUiStatePrimary(MutableState state) {
        return isUiState(state);
    }

    public static final void processUiState(MutableState state, boolean flag) {
        resetUiState(state, flag);
    }

    public static final int resolveCountPrimary(MutableState state) {
        return resolveCount(state);
    }

    public static final void processUiStateAlt(MutableState state, int idx) {
        resetUiStateAlt(state, idx);
    }

    public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int count;

        public int label;

        public final int primaryCount;

        public final DuelSessionManager.View nestedState;

        public final Animatable animatable;

        public final MutableState uiState;

        public AsyncTask(int primaryCount2, DuelSessionManager.View nestedState2, Animatable animatable2, MutableState uiState2, Continuation continuation) {
            super(2, continuation);
            this.primaryCount = primaryCount2;
            this.nestedState = nestedState2;
            this.animatable = animatable2;
            this.uiState = uiState2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            int idx;
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    idx = this.primaryCount != DuelBoardUi.resolveCountPrimary(this.uiState) ? 1 : 0;
                    DuelBoardUi.processUiStateAlt(this.uiState, this.primaryCount);
                    if (idx == 0 || this.nestedState.getAnimatedPly() != this.nestedState.getMoves().size()) {
                        Animatable animatable2 = this.animatable;
                        Float amount = Float.valueOf(1.0F);
                        Continuation continuation = this;
                        this.count = idx;
                        this.label = 3;
                        if (animatable2.snapTo(amount, continuation) == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                        return Unit.INSTANCE;
                    }
                    Animatable animatable3 = this.animatable;
                    Float amount2 = Float.valueOf(1.15F);
                    Continuation continuation2 = this;
                    this.count = idx;
                    this.label = 1;
                    if (animatable3.snapTo(amount2, continuation2) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    break;
                case 1:
                    idx = this.count;
                    ResultKt.throwOnFailure(obj);
                    break;
                case 2:
                    idx = this.count;
                    ResultKt.throwOnFailure(obj);
                    return Unit.INSTANCE;
                case 3:
                    idx = this.count;
                    ResultKt.throwOnFailure(obj);
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            Animatable animatable4 = this.animatable;
            Float amount3 = Float.valueOf(1.0F);
            AnimationSpec animationSpec = ComposeInteraction.tween(250, 0, null, 6);
            Continuation continuation3 = this;
            this.count = idx;
            this.label = 2;
            return ComposeInteraction.animateTo(animatable4, amount3, animationSpec, null, null, 12, continuation3) == coroutineSuspended ? coroutineSuspended : Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new DuelBoardUi.AsyncTask(this.primaryCount, this.nestedState, this.animatable, this.uiState, continuation);
        }

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((DuelBoardUi.AsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    public static final class PrimaryAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final DuelSessionManager.View nestedState;

        public final Animatable animatable;

        public final MutableState uiState;

        public PrimaryAsyncTask(DuelSessionManager.View nestedState2, Animatable animatable2, MutableState uiState2, Continuation continuation) {
            super(2, continuation);
            this.nestedState = nestedState2;
            this.animatable = animatable2;
            this.uiState = uiState2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    if (!this.nestedState.isFinished() || DuelBoardUi.isUiStatePrimary(this.uiState)) {
                        return Unit.INSTANCE;
                    }
                    DuelBoardUi.processUiState(this.uiState, true);
                    Animatable animatable2 = this.animatable;
                    Float amount = Float.valueOf(0.0F);
                    Continuation continuation = this;
                    this.label = 1;
                    if (animatable2.snapTo(amount, continuation) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    break;
                case 1:
                    ResultKt.throwOnFailure(obj);
                    break;
                case 2:
                    ResultKt.throwOnFailure(obj);
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            Animatable animatable3 = this.animatable;
            Float amount2 = Float.valueOf(1.0F);
            AnimationSpec animationSpec = ComposeInteraction.tween(280, 0, null, 6);
            Continuation continuation2 = this;
            this.label = 2;
            return ComposeInteraction.animateTo(animatable3, amount2, animationSpec, null, null, 12, continuation2) == coroutineSuspended ? coroutineSuspended : Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new DuelBoardUi.PrimaryAsyncTask(this.nestedState, this.animatable, this.uiState, continuation);
        }

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((DuelBoardUi.PrimaryAsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
        }
    }
}
