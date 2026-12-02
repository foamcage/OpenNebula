package zip.nebula.client.ui.widget.core;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.animation.AnimatedContentKt;
import androidx.compose.animation.AnimatedContentScope;
import androidx.compose.animation.AnimatedContentTransitionScope;
import androidx.compose.animation.AnimatedVisibilityKt;
import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.animation.ContentTransform;
import androidx.compose.animation.EnterTransition;
import androidx.compose.animation.ExitTransition;
import androidx.compose.animation.core.AnimateAsStateKt;
import androidx.compose.foundation.ImageKt;
import androidx.compose.foundation.OverscrollEffect;
import androidx.compose.foundation.gestures.FlingBehavior;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.interaction.PressInteractionKt;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.HorizontalOrVertical;
import androidx.compose.foundation.layout.Arrangement.Vertical;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.FlowLayoutKt;
import androidx.compose.foundation.layout.FlowRowScope;
import androidx.compose.foundation.layout.PaddingValues;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.lazy.LazyDslKt;
import androidx.compose.foundation.lazy.LazyItemScope;
import androidx.compose.foundation.lazy.LazyListScope;
import androidx.compose.foundation.lazy.LazyListState;
import androidx.compose.foundation.lazy.layout.LazyLayoutCacheWindow;
import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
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
import androidx.compose.ui.unit.Dp;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IndexedValue;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.functions.Function4;
import zip.nebula.client.config.setting.PriorityListSettingState;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.widget.input.RouteDropdownMenu;
public final class PriorityListSettingWidget {

    public static final float ROW_HEIGHT_DP;

    public static final float ROW_STEP_DP;

    public static final RoundedCornerShape CARD_CORNER_SHAPE;

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderPrioritySetting(PriorityListSettingState priorityListSettingState, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(2086710145);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(priorityListSettingState) : composer2.changedInstance(priorityListSettingState)) ? 4 : 2);
        }
        if ((defaultFlags & 2) != 0) {
            index |= 48;
        } else if ((idx & 48) == 0) {
            index |= composer2.changed(modifier) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            if ((defaultFlags & 2) != 0) {
                modifier = Modifier.Companion;
            }
            androidx.compose.runtime.State state = priorityListSettingState.observeAsState(composer2, PriorityListSettingState.COMPOSE_STABILITY | 14 & index);
            String[] optionLabels = priorityListSettingState.getOptionLabels();
            List optionIcons = priorityListSettingState.getOptionIcons();
            List list = ArraysKt.toList(readSelectedIds(state));
            boolean flag = false;
            Object remembered = ComposeStateUtils.remember(composer2, () -> ComposeStateUtils.mutableStateOf(false));
            MutableState state3 = (MutableState) remembered;
            flag = (index & 14) == 4 || (index & 8) != 0 && composer2.changed(priorityListSettingState);
            remembered = ComposeStateUtils.remember(composer2, flag, () -> (Function1) (callback -> PriorityListSettingWidget.mutateSelection(priorityListSettingState, (kotlin.jvm.functions.Function1) callback)));
            Function1 callback3 = (Function1) remembered;
            String name = priorityListSettingState.getSetting().getName();
            String description = priorityListSettingState.getSetting().getDescription();
            boolean isExpanded = isExpanded(state3);
            RouteDropdownMenu.renderPanel(name, description, isExpanded, ComposableLambdaKt.rememberComposableLambda(312418914, true, ((kotlin.jvm.functions.Function2) (composer, number) -> PriorityListSettingWidget.renderHeaderTrailing(list, optionLabels, state3, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), ComposableLambdaKt.rememberComposableLambda(548588737, true, ((kotlin.jvm.functions.Function2) (composer, number) -> PriorityListSettingWidget.renderExpandedContent(list, optionLabels, optionIcons, callback3, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), modifier, composer2, 27648 | 458752 & index << 12, 0);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured1 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> PriorityListSettingWidget.recomposePrioritySetting(priorityListSettingState, captured1, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static final void renderActivePriorityList(List list, String[] strs, List list2, Function1 callback, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1771852021);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(list) : composer2.changedInstance(list)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(strs) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= ((idx & 512) == 0 ? composer2.changed(list2) : composer2.changedInstance(list2)) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(callback) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            float amount;
            if (list.isEmpty()) {
                amount = ROW_STEP_DP;
            } else {
                float amount2 = ROW_HEIGHT_DP;
                int count = list.size();
                amount = ComposeUnits.dp(amount2 * (float) count + 0.0F);
            }
            androidx.compose.runtime.State state = ComposeUiReflectBridge.AnimateAsStateKt_animateDpAsState_AjpBEmI(amount, null, null, null, composer2, 0, 14);
            Modifier modifier = ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.height(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), readListHeightDp(state)), NebulaUiPrimitives.getPRIMARY_CORNER_SHAPE()), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.03F), null, 2);
            byte sizeDp = 1;
            Modifier modifier2 = ComposeGraphics.border(modifier, ComposeUnits.dp((float) sizeDp), ThemeColors.INSTANCE.divider(composer2, 6), NebulaUiPrimitives.getPRIMARY_CORNER_SHAPE());
            byte sizeDp2 = 0;
            Alignment topStart = Alignment.Companion.getTopStart();
            boolean flag = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, flag);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            BoxScope boxScope = BoxScopeInstance.INSTANCE;
            boolean isEmpty = list.isEmpty();
            EnterTransition enterTransition = ComposeInteraction.fadeIn(null, 0.0F, 3);
            ExitTransition exitTransition = ComposeInteraction.fadeOut(null, 0.0F, 3);
            Modifier modifier4 = boxScope.align(Modifier.Companion, Alignment.Companion.getCenter());
            AnimatedVisibilityKt.AnimatedVisibility(isEmpty, modifier4, enterTransition, exitTransition, null, PriorityListSettingWidget.EmptySelectionHint.INSTANCE.getEmptyHintContent(), composer2, 200064, 16);
            Modifier modifier5 = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            Object obj = null;
            Object item = null;
            boolean matched = false;
            Object item2 = null;
            Object item3 = null;
            Object item4 = null;
            boolean matched2 = false;
            Object item5 = null;
            Object item6 = null;
            boolean matched3 = ((index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(list)) | composer2.changedInstance(strs) | ((index & 896) == 256 || (index & 512) != 0 && composer2.changedInstance(list2)) | (index & 7168) == 2048;
            Object cachedValue = composer2.rememberedValue();
            Object item7;
            if (!matched3 && cachedValue != Composer.Companion.getEmpty()) {
                item7 = cachedValue;
            } else {
                Object item8 = null;
                Object item9 = null;
                boolean matched4 = false;
                Object item10 = null;
                Object item11 = null;
                Object item12 = null;
                boolean matched5 = false;
                Object item13 = null;
                Object item14 = null;
                Modifier modifier6 = modifier5;
                Function1 callback2 = lazyListScope -> PriorityListSettingWidget.populatePriorityLazyList(list, strs, list2, callback, (androidx.compose.foundation.lazy.LazyListScope) lazyListScope);
                modifier5 = modifier6;
                obj = item14;
                item = item13;
                matched = matched5;
                item2 = item12;
                item3 = item11;
                item4 = item10;
                matched2 = matched4;
                item5 = item9;
                item6 = item8;
                composer2.updateRememberedValue(callback2);
                item7 = callback2;
            }
            LazyDslKt.LazyColumn(modifier5, (LazyListState) obj, (PaddingValues) item, matched, (Vertical) item2, (Horizontal) item3, (FlingBehavior) item4, matched2, (OverscrollEffect) item5, (LazyLayoutCacheWindow) item6, (Function1) item7, composer2, 12582918, 0, 894);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> PriorityListSettingWidget.recomposeActivePriorityList(list, strs, list2, callback, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static final void renderPriorityRow(int idx, String str, String str2, boolean flag, Function1 callback, Function0 action, Composer composer2, int changed) {
        composer2 = composer2.startRestartGroup(849923127);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (composer2.changed(idx) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= composer2.changed(str) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            index |= composer2.changed(str2) ? 256 : 128;
        }
        if ((changed & 3072) == 0) {
            index |= composer2.changed(flag) ? 2048 : 1024;
        }
        if ((changed & 24576) == 0) {
            index |= composer2.changedInstance(callback) ? 16384 : 8192;
        }
        if ((changed & 196608) == 0) {
            index |= composer2.changedInstance(action) ? 131072 : 65536;
        }
        if (composer2.shouldExecute((index & 74899) != 74898, index & 1)) {
            Object remembered = ComposeStateUtils.remember(composer2, () -> InteractionSourceKt.MutableInteractionSource());
            MutableInteractionSource mutableInteractionSource2 = (MutableInteractionSource) remembered;
            androidx.compose.runtime.State state = HoverInteractionKt.collectIsHoveredAsState(mutableInteractionSource2, composer2, 6);
            long color = ThemeColors.INSTANCE.primary(composer2, 6);
            boolean matched = idx == 0;
            long val;
            if (isRowHovered(state)) {
                composer2.startReplaceGroup(732352490);
                long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.05F);
                composer2.endReplaceGroup();
                val = color2;
            } else {
                composer2.startReplaceGroup(732353474);
                composer2.endReplaceGroup();
                val = ComposeGraphics.colorTransparent();
            }
            androidx.compose.runtime.State state2 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val, null, null, null, composer2, 0, 14);
            androidx.compose.runtime.State state3 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(ComposeGraphics.colorWithAlpha(color, matched ? 0.22F : 0.1F), null, null, null, composer2, 0, 14);
            remembered = ComposeInteraction.hoverable(ComposeGraphics.backgroundDefault(ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1), readRowBackgroundColor(state2), null, 2), mutableInteractionSource2, false, 2);
            byte sizeDp = 12;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            sizeDp = 10;
            Modifier modifier = ComposeLayout.paddingLTRB((Modifier) remembered, dpSize, 0.0F, ComposeUnits.dp((float) sizeDp), 0.0F, 10);
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp2 = 10;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
            androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = horizontalOrVertical;
            short mask = 432;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            remembered = Modifier.Companion;
            byte sizeDp3 = 26;
            boolean matched2 = false;
            Modifier modifier3 = ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.size((Modifier) remembered, ComposeUnits.dp((float) sizeDp3)), NebulaUiPrimitives.getCORNER_SHAPE()), readBadgeBackgroundColor(state3), null, 2);
            Alignment center = Alignment.Companion.getCenter();
            byte sizeDp4 = 48;
            boolean matched3 = false;
            MeasurePolicy measurePolicy2 = BoxKt.maybeCachedBoxMeasurePolicy(center, matched3);
            int index2 = 112 & sizeDp4 << 3;
            int index3 = 896 & index2 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier3);
            int index4 = 6 | 112 & sizeDp4 >> 6;
            remembered = idx + 1;
            Object item = null;
            Object cachedValue = composer2.rememberedValue();
            Object item2;
            if (cachedValue == Composer.Companion.getEmpty()) {
                Object item3 = null;
                Integer intVal = (Integer) remembered;
                Function1 callback2 = animatedContentTransitionScope -> PriorityListSettingWidget.buildRankTransition((androidx.compose.animation.AnimatedContentTransitionScope) animatedContentTransitionScope);
                remembered = intVal;
                item = item3;
                composer2.updateRememberedValue(callback2);
                item2 = callback2;
            } else {
                item2 = cachedValue;
            }
            AnimatedContentKt.AnimatedContent(remembered, (Modifier) item, (Function1) item2, null, null, null, ((kotlin.jvm.functions.Function4)(ComposableLambdaKt.rememberComposableLambda(-2098779925, true, ((kotlin.jvm.functions.Function4) (animatedContentScope, number, composer, number2) -> PriorityListSettingWidget.renderRankNumber(color, (androidx.compose.animation.AnimatedContentScope) animatedContentScope, ((java.lang.Number) number).intValue(), (androidx.compose.runtime.Composer) composer, KotlinReflectBridge.unboxInt(number2))), composer2, 54))), composer2, 1573248, 58);
            composer2.endNode();
            if (str2 != null) {
                composer2.startReplaceGroup(-1149952072);
                remembered = ComposeImageResources.rememberImagePainter(str2, ComposeGraphicsReflectBridge.FilterQuality$Companion_getNone_f_v9h1I(FilterQuality.Companion), composer2, 14 & index >> 6, 0);
                item2 = Modifier.Companion;
                sizeDp3 = 20;
                matched2 = false;
                ImageKt.Image((Painter) remembered, null, ComposeLayout.size((Modifier) item2, ComposeUnits.dp((float) sizeDp3)), null, null, 0.0F, null, composer2, 432 | Painter.$stable, 120);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1149753145);
                composer2.endReplaceGroup();
            }
            Modifier modifier5 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            sizeDp4 = 0;
            Vertical top = Arrangement.INSTANCE.getTop();
            Horizontal start = Alignment.Companion.getStart();
            measurePolicy2 = ColumnKt.columnMeasurePolicy(top, start, composer2, 14 & sizeDp4 >> 3 | 112 & sizeDp4 >> 3);
            index2 = 112 & sizeDp4 << 3;
            index3 = 896 & index2 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier5);
            index4 = 6 | 112 & sizeDp4 >> 6;
            ColumnScope columnScope = ColumnScopeInstance.INSTANCE;
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long color3 = ThemeColors.INSTANCE.onBackground(composer2, 6);
            long sp = TextUnitKt.getSp(13);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, color3, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null, body_medium_style, composer2, 24576 | 14 & index >> 3, 24576, 114666);
            AnimatedVisibilityKt.AnimatedVisibility(columnScope, matched, null, null, null, null, ((kotlin.jvm.functions.Function3)(ComposableLambdaKt.rememberComposableLambda(-389796503, true, ((kotlin.jvm.functions.Function3) (animatedVisibilityScope, composer, number) -> PriorityListSettingWidget.renderHighestPriorityBadge(color, (androidx.compose.animation.AnimatedVisibilityScope) animatedVisibilityScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54))), composer2, 1572864 | 14 & index4, 30);
            composer2.endNode();
            remembered = "arrow-up";
            String text = "Move up";
            matched2 = (index & 57344) == 16384;
            matched3 = false;
            Object cachedValue2 = composer2.rememberedValue();
            if (!matched2 && cachedValue2 != Composer.Companion.getEmpty()) {
                item2 = cachedValue2;
            } else {
                String text2 = "Move up";
                String text3 = "arrow-up";
                Function0 action2 = () -> PriorityListSettingWidget.onMoveUpClicked(callback);
                remembered = text3;
                text = text2;
                composer2.updateRememberedValue(action2);
                item2 = action2;
            }
            item2 = (Function0) item2;
            boolean matched4 = !matched;
            sizeDp3 = 26;
            matched2 = false;
            float dpSize2 = ComposeUnits.dp((float) sizeDp3);
            sizeDp3 = 13;
            matched2 = false;
            NebulaUiPrimitives.renderSectionAlt((String) remembered, text, (Function0) item2, null, matched4, false, false, dpSize2, ComposeUnits.dp((float) sizeDp3), composer2, 113246262, 104);
            remembered = "arrow-down";
            String text4 = "Move down";
            matched2 = (index & 57344) == 16384;
            matched3 = false;
            cachedValue2 = composer2.rememberedValue();
            if (!matched2 && cachedValue2 != Composer.Companion.getEmpty()) {
                item2 = cachedValue2;
            } else {
                String text5 = "Move down";
                String text6 = "arrow-down";
                Function0 action3 = () -> PriorityListSettingWidget.onMoveDownClicked(callback);
                remembered = text6;
                text4 = text5;
                composer2.updateRememberedValue(action3);
                item2 = action3;
            }
            item2 = (Function0) item2;
            matched4 = !flag;
            sizeDp3 = 26;
            matched2 = false;
            dpSize2 = ComposeUnits.dp((float) sizeDp3);
            sizeDp3 = 13;
            matched2 = false;
            NebulaUiPrimitives.renderSectionAlt((String) remembered, text4, (Function0) item2, null, matched4, false, false, dpSize2, ComposeUnits.dp((float) sizeDp3), composer2, 113246262, 104);
            sizeDp3 = 26;
            matched2 = false;
            dpSize2 = ComposeUnits.dp((float) sizeDp3);
            sizeDp3 = 13;
            matched2 = false;
            NebulaUiPrimitives.renderSectionAlt("x", "Remove", action, null, false, true, false, dpSize2, ComposeUnits.dp((float) sizeDp3), composer2, 113442870 | 896 & index >> 9, 88);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> PriorityListSettingWidget.recomposePriorityRow(idx, str, str2, flag, callback, action, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static final void renderAvailableChip(String str, String str2, Function0 action, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(2075736937);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(str2) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(action) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            Object remembered = ComposeStateUtils.remember(composer2, () -> InteractionSourceKt.MutableInteractionSource());
            MutableInteractionSource mutableInteractionSource2 = (MutableInteractionSource) remembered;
            androidx.compose.runtime.State state = HoverInteractionKt.collectIsHoveredAsState(mutableInteractionSource2, composer2, 6);
            androidx.compose.runtime.State state2 = PressInteractionKt.collectIsPressedAsState(mutableInteractionSource2, composer2, 6);
            long color = ThemeColors.INSTANCE.primary(composer2, 6);
            long val;
            if (isChipHovered(state)) {
                composer2.startReplaceGroup(1918383131);
                composer2.endReplaceGroup();
                val = ComposeGraphics.colorWithAlpha(color, 0.1F);
            } else {
                composer2.startReplaceGroup(1918384540);
                long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.03F);
                composer2.endReplaceGroup();
                val = color2;
            }
            androidx.compose.runtime.State state3 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val, null, null, null, composer2, 0, 14);
            long val2;
            if (isChipHovered(state)) {
                composer2.startReplaceGroup(1918387292);
                composer2.endReplaceGroup();
                val2 = ComposeGraphics.colorWithAlpha(color, 0.45F);
            } else {
                composer2.startReplaceGroup(1918388464);
                long color3 = ThemeColors.INSTANCE.divider(composer2, 6);
                composer2.endReplaceGroup();
                val2 = color3;
            }
            androidx.compose.runtime.State state4 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val2, null, null, null, composer2, 0, 14);
            long val3;
            if (isChipHovered(state)) {
                composer2.startReplaceGroup(1918390932);
                long color4 = ThemeColors.INSTANCE.onBackground(composer2, 6);
                composer2.endReplaceGroup();
                val3 = color4;
            } else {
                composer2.startReplaceGroup(1918391862);
                long color5 = ThemeColors.INSTANCE.onSurface(composer2, 6);
                composer2.endReplaceGroup();
                val3 = color5;
            }
            androidx.compose.runtime.State state5 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val3, null, null, null, composer2, 0, 14);
            androidx.compose.runtime.State state6 = AnimateAsStateKt.animateFloatAsState(isChipPressed(state2) ? 0.95F : 1.0F, null, 0.0F, null, null, composer2, 0, 30);
            remembered = Modifier.Companion;
            boolean flag = composer2.changed(state6);
            byte sizeDp = 0;
            Object cachedValue = composer2.rememberedValue();
            Object item;
            if (!flag && cachedValue != Composer.Companion.getEmpty()) {
                item = cachedValue;
            } else {
                Modifier modifier = (Modifier) remembered;
                item = ((kotlin.jvm.functions.Function1) graphicsLayerScope -> PriorityListSettingWidget.applyChipPressScale(state6, (androidx.compose.ui.graphics.GraphicsLayerScope) graphicsLayerScope));
                remembered = modifier;
                Function1 callback = (Function1) item;
                composer2.updateRememberedValue(callback);
                item = callback;
            }
            remembered = GraphicsLayerModifierKt.graphicsLayer((Modifier) remembered, (Function1) item);
            byte sizeDp2 = 30;
            flag = false;
            remembered = ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.height((Modifier) remembered, ComposeUnits.dp((float) sizeDp2)), CARD_CORNER_SHAPE), readChipBackgroundColor(state3), null, 2);
            sizeDp2 = 1;
            flag = false;
            remembered = ComposeInteraction.pointerHoverIcon(ComposeInteraction.clickable(ComposeGraphics.border((Modifier) remembered, ComposeUnits.dp((float) sizeDp2), readChipBorderColor(state4), CARD_CORNER_SHAPE), mutableInteractionSource2, null, false, null, null, action, 28), PointerIcon.Companion.getHand(), false, 2);
            sizeDp2 = 10;
            flag = false;
            Modifier modifier2 = ComposeLayout.paddingHVDefault((Modifier) remembered, ComposeUnits.dp((float) sizeDp2), 0.0F, 2);
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            sizeDp = 7;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            cachedValue = horizontalOrVertical;
            short mask = 432;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy((androidx.compose.foundation.layout.Arrangement.Horizontal) cachedValue, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            Painter painter = ComposeImageResources.rememberIconPainter("plus", composer2, 6);
            remembered = Modifier.Companion;
            byte sizeDp3 = 11;
            Modifier modifier4 = ComposeLayout.size((Modifier) remembered, ComposeUnits.dp((float) sizeDp3));
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, null, modifier4, color, composer2, 432 | Painter.$stable, 0);
            if (str2 != null) {
                composer2.startReplaceGroup(1246240198);
                remembered = ComposeImageResources.rememberImagePainter(str2, ComposeGraphicsReflectBridge.FilterQuality$Companion_getNone_f_v9h1I(FilterQuality.Companion), composer2, 14 & index >> 3, 0);
                Modifier Companion = Modifier.Companion;
                byte sizeDp4 = 16;
                ImageKt.Image((Painter) remembered, null, ComposeLayout.size(Companion, ComposeUnits.dp((float) sizeDp4)), null, null, 0.0F, null, composer2, 432 | Painter.$stable, 120);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1246439125);
                composer2.endReplaceGroup();
            }
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long val4 = readChipLabelColor(state5);
            long sp = TextUnitKt.getSp(12);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, val4, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null, body_style, composer2, 24576 | 14 & index, 24576, 114666);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> PriorityListSettingWidget.recomposeAvailableChip(str, str2, action, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    private static final void shiftItemOrder(List list, int idx, int offset) {
        int index = list.indexOf(idx);
        if (index >= 0) {
            int count = list.size();
            int index2 = index + offset;
            if ((0 <= index2) && (index2 < count)) {
                list.add(index + offset, list.remove(index));
            }
        }
    }

    private static final int[] readSelectedIds(androidx.compose.runtime.State state) {
        return (int[]) state.getValue();
    }

    private static final boolean isExpanded(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (Boolean) state2.getValue();
    }

    private static final void setExpanded(MutableState state, boolean flag) {
        Boolean boolVal = flag;
        state.setValue(boolVal);
    }

    private static final float readListHeightDp(androidx.compose.runtime.State state) {
        return ComposeUnits.dpUnbox((Dp) state.getValue());
    }

    private static final boolean isRowHovered(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    private static final long readRowBackgroundColor(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    private static final long readBadgeBackgroundColor(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    private static final boolean isChipHovered(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    private static final boolean isChipPressed(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    private static final long readChipBackgroundColor(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    private static final long readChipBorderColor(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    private static final long readChipLabelColor(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    private static final float readChipPressScale(androidx.compose.runtime.State state) {
        return KotlinReflectBridge.unboxFloat(state.getValue());
    }

    public static final Unit mutateSelection(PriorityListSettingState priorityListSettingState, Function1 callback) {
        List list = ArraysKt.toMutableList((int[]) priorityListSettingState.getSetting().getValue());
        callback.invoke(list);
        priorityListSettingState.updateValue(CollectionsKt.toIntArray(list));
        return Unit.INSTANCE;
    }

    public static final CharSequence formatRankedOption(String[] strs, IndexedValue indexed) {
        int idx = indexed.component1();
        int index = ((Number) indexed.component2()).intValue();
        return idx + 1 + ". " + strs[index];
    }

    public static final Unit toggleExpanded(MutableState state) {
        setExpanded(state, !isExpanded(state));
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderHeaderTrailing(List list, String[] strs, MutableState state, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            String str = list.size() + " / " + strs.length;
            boolean flag = !list.isEmpty();
            Object iterable = CollectionsKt.withIndex(list);
            CharSequence text = ", ";
            Object item = null;
            boolean changed = composer.changedInstance(strs);
            Object cachedValue = composer.rememberedValue();
            Object item2;
            if (!changed && cachedValue != Composer.Companion.getEmpty()) {
                item2 = cachedValue;
            } else {
                Object item3 = null;
                byte sizeDp = 0;
                Object item4 = null;
                Object item5 = null;
                CharSequence text2 = text;
                Iterable iterable2 = ((Iterable) iterable);
                boolean matched = flag;
                String text3 = str;
                Function1 callback = indexed -> PriorityListSettingWidget.formatRankedOption(strs, (kotlin.collections.IndexedValue) indexed);
                str = text3;
                flag = matched;
                iterable = iterable2;
                text = text2;
                item = item4;
                composer.updateRememberedValue(callback);
                item2 = callback;
            }
            Object formatted = KotlinStringUtils.joinToString(((Iterable) iterable), text, (Function1) item2);
            if (((CharSequence) formatted).length() == 0) {
                boolean matched2 = flag;
                String text4 = str;
                changed = false;
                Object text5 = "None selected";
                str = text4;
                flag = matched2;
                iterable = ((text5));
            } else {
                iterable = ((formatted));
            }
            Object text6 = (iterable);
            boolean isEmpty = list.isEmpty();
            boolean isExpanded = isExpanded(state);
            changed = false;
            item = ComposeStateUtils.remember(composer, () -> (Function0) (() -> PriorityListSettingWidget.toggleExpanded(state)));
            RouteDropdownMenu.renderPanelAlt(str, flag, ((String) text6), isEmpty, isExpanded, (Function0) item, 0.0F, composer, 196608, 64);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit clearSelectedList(List list) {
        list.clear();
        return Unit.INSTANCE;
    }

    public static final Unit onClearAllClicked(Function1 callback) {
        callback.invoke(((kotlin.jvm.functions.Function1) list -> PriorityListSettingWidget.clearSelectedList((java.util.List) list)));
        return Unit.INSTANCE;
    }

    public static final Unit appendOptionIfAbsent(int idx, List list) {
        if (!list.contains(idx)) {
            list.add(idx);
        }
        return Unit.INSTANCE;
    }

    public static final Unit onAvailableOptionClicked(Function1 callback, int idx) {
        callback.invoke(((kotlin.jvm.functions.Function1) list -> PriorityListSettingWidget.appendOptionIfAbsent(idx, (java.util.List) list)));
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderAvailableChipsRow(String[] strs, List list, List list2, Function1 callback, FlowRowScope flowRowScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            Iterable indices = ArraysKt.getIndices(strs);
            Collection list3 = new ArrayList();
            int index = 0;
            for (Object item : indices) {
                int index2 = ((Number) item).intValue();
                if (!list.contains(index2)) {
                    list3.add(item);
                }
            }
            indices = (List) list3;
            for (Object item2 : indices) {
                index = ((Number) item2).intValue();
                composer.startMovableGroup(1185440516, index);
                String str = strs[index];
                String orNull = (String) CollectionsKt.getOrNull(list2, index);
                boolean matched = composer.changed(callback) | composer.changed(index);
                Object obj = composer.rememberedValue();
                Object item3;
                if (!matched && obj != Composer.Companion.getEmpty()) {
                    item3 = obj;
                } else {
                    String text = orNull;
                    String text2 = str;
                    final int captured2 = index;
                    Function0 action = () -> PriorityListSettingWidget.onAvailableOptionClicked(callback, captured2);
                    str = text2;
                    orNull = text;
                    composer.updateRememberedValue(action);
                    item3 = action;
                }
                renderAvailableChip(str, orNull, (Function0) item3, composer, 0);
                composer.endMovableGroup();
            }
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderAvailableSection(String[] strs, List list, List list2, Function1 callback, AnimatedVisibilityScope animatedVisibilityScope, Composer composer2, int idx) {
        if (composer2.shouldExecute((idx & 17) != 16, idx & 1)) {
            byte sizeDp = 10;
            Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            byte sizeDp2 = 48;
            Modifier Companion = Modifier.Companion;
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(vertical, start, composer2, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, Companion);
            NebulaUiPrimitives.renderSection("Available", null, composer2, 6, 2);
            Modifier modifier2 = ComposeUiReflectBridge.AnimationModifierKt_animateContentSize$default(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), null, null, 3, null);
            byte sizeDp3 = 6;
            androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp3));
            sizeDp3 = 6;
            FlowLayoutKt.FlowRow(modifier2, horizontal, ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp3)), null, 0, 0, (((kotlin.jvm.functions.Function3) ComposableLambdaKt.rememberComposableLambda(335710952, true, ((kotlin.jvm.functions.Function3) (flowRowScope, composer, number) -> PriorityListSettingWidget.renderAvailableChipsRow(strs, list, list2, callback, (androidx.compose.foundation.layout.FlowRowScope) flowRowScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54))), composer2, 1573296, 56);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderExpandedBody(List list, String[] strs, List list2, Function1 callback, ColumnScope columnScope, Composer composer2, int idx) {
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(columnScope) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            short mask = 384;
            Modifier Companion = Modifier.Companion;
            androidx.compose.foundation.layout.Arrangement.Horizontal start = Arrangement.INSTANCE.getStart();
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(start, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, Companion);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            NebulaUiPrimitives.renderSection("Priority", ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), composer2, 6, 0);
            String str = "Clear";
            String text = "trash-2";
            boolean flag = !list.isEmpty();
            boolean changed = composer2.changed(callback);
            Object obj = composer2.rememberedValue();
            Object item;
            if (!changed && obj != Composer.Companion.getEmpty()) {
                item = obj;
            } else {
                boolean matched = flag;
                String text2 = "trash-2";
                String text3 = "Clear";
                Function0 action = () -> PriorityListSettingWidget.onClearAllClicked(callback);
                str = text3;
                text = text2;
                flag = matched;
                composer2.updateRememberedValue(action);
                item = action;
            }
            RouteDropdownMenu.renderPanel(str, text, flag, (Function0) item, true, composer2, 24630, 0);
            composer2.endNode();
            renderActivePriorityList(list, strs, list2, callback, composer2, 0);
            AnimatedVisibilityKt.AnimatedVisibility(columnScope, list.size() < strs.length, null, ComposeUiReflectBridge.EnterExitTransitionKt_expandVertically$default(null, null, false, null, 15, null).plus(ComposeInteraction.fadeIn(null, 0.0F, 3)), ComposeUiReflectBridge.EnterExitTransitionKt_shrinkVertically$default(null, null, false, null, 15, null).plus(ComposeInteraction.fadeOut(null, 0.0F, 3)), null, ((kotlin.jvm.functions.Function3)(ComposableLambdaKt.rememberComposableLambda(1431547107, true, ((kotlin.jvm.functions.Function3) (animatedVisibilityScope, composer, number) -> PriorityListSettingWidget.renderAvailableSection(strs, list, list2, callback, (androidx.compose.animation.AnimatedVisibilityScope) animatedVisibilityScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54))), composer2, 1600512 | 14 & index, 18);
        } else {
            composer2.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderExpandedContent(List list, String[] strs, List list2, Function1 callback, Composer composer2, int idx) {
        if (composer2.shouldExecute((idx & 3) != 2, idx & 1)) {
            RouteDropdownMenu.renderPanel(null, ComposableLambdaKt.rememberComposableLambda(1272448699, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> PriorityListSettingWidget.renderExpandedBody(list, strs, list2, callback, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 48, 1);
        } else {
            composer2.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit recomposePrioritySetting(PriorityListSettingState priorityListSettingState, Modifier modifier, int idx, int index, Composer composer, int changed) {
        renderPrioritySetting(priorityListSettingState, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Object extractItemKey(int idx, int index) {
        return index;
    }

    public static final Unit populatePriorityLazyList(List list, String[] strs, List list2, Function1 callback, LazyListScope lazyListScope) {
        Function2 block = (number, number2) -> PriorityListSettingWidget.extractItemKey(KotlinReflectBridge.unboxInt(number), KotlinReflectBridge.unboxInt(number2));
        lazyListScope.items(list.size(), block != null ? new PriorityListSettingWidget.IndexedKeyAdapter(block, list) : null, new PriorityListSettingWidget.DefaultContentTypeAdapter(list), (((kotlin.jvm.functions.Function4) ComposableLambdaKt.composableLambdaInstance(2039820996, true, new PriorityListSettingWidget.PriorityItemContent(list, strs, list2, list, callback)))));
        return Unit.INSTANCE;
    }

    public static final Unit recomposeActivePriorityList(List list, String[] strs, List list2, Function1 callback, int idx, Composer composer, int changed) {
        renderActivePriorityList(list, strs, list2, callback, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final int computeSlideInOffset(int idx, int index) {
        return index * idx;
    }

    public static final int computeSlideOutOffset(int idx, int index) {
        return -index * idx;
    }

    public static final ContentTransform buildRankTransition(AnimatedContentTransitionScope animatedContentTransitionScope) {
        int idx = ((Number) animatedContentTransitionScope.getTargetState()).intValue() < ((Number) animatedContentTransitionScope.getInitialState()).intValue() ? -1 : 1;
        return AnimatedContentKt.togetherWith(ComposeUiReflectBridge.EnterExitTransitionKt_slideInVertically$default(null, ((kotlin.jvm.functions.Function1) number -> PriorityListSettingWidget.computeSlideInOffset(idx, KotlinReflectBridge.unboxInt(number))), 1, null).plus(ComposeInteraction.fadeIn(null, 0.0F, 3)), ComposeUiReflectBridge.EnterExitTransitionKt_slideOutVertically$default(null, ((kotlin.jvm.functions.Function1) number -> PriorityListSettingWidget.computeSlideOutOffset(idx, KotlinReflectBridge.unboxInt(number))), 1, null).plus(ComposeInteraction.fadeOut(null, 0.0F, 3)));
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderRankNumber(long longVal, AnimatedContentScope animatedContentScope, int idx, Composer composer, int changed) {
        int index = changed;
        if ((changed & 48) == 0) {
            index = changed | (composer.changed(idx) ? 32 : 16);
        }
        if (composer.shouldExecute((index & 145) != 144, index & 1)) {
            String str = String.valueOf(idx);
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long sp = TextUnitKt.getSp(12);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, longVal, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_medium_style, composer, 24576, 0, 131050);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderHighestPriorityBadge(long longVal, AnimatedVisibilityScope animatedVisibilityScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long color = ComposeGraphics.colorWithAlpha(longVal, 0.8F);
            long sp = TextUnitKt.getSp(11);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk("Highest priority", null, color, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style, composer, 24582, 0, 131050);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit onMoveUpClicked(Function1 callback) {
        callback.invoke(-1);
        return Unit.INSTANCE;
    }

    public static final Unit onMoveDownClicked(Function1 callback) {
        callback.invoke(1);
        return Unit.INSTANCE;
    }

    public static final Unit recomposePriorityRow(int idx, String str, String str2, boolean flag, Function1 callback, Function0 action, int index, Composer composer, int changed) {
        renderPriorityRow(idx, str, str2, flag, callback, action, composer, RecomposeScopeImplKt.updateChangedFlags(index | 1));
        return Unit.INSTANCE;
    }

    public static final Unit applyChipPressScale(androidx.compose.runtime.State state, GraphicsLayerScope graphicsLayerScope) {
        graphicsLayerScope.setScaleX(readChipPressScale(state));
        graphicsLayerScope.setScaleY(readChipPressScale(state));
        return Unit.INSTANCE;
    }

    public static final Unit recomposeAvailableChip(String str, String str2, Function0 action, int idx, Composer composer, int changed) {
        renderAvailableChip(str, str2, action, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final float getROW_HEIGHT_DP() {
        return ROW_HEIGHT_DP;
    }

    public static final void renderPriorityRowBridge(int idx, String str, String str2, boolean flag, Function1 callback, Function0 action, Composer composer, int changed) {
        renderPriorityRow(idx, str, str2, flag, callback, action, composer, changed);
    }

    public static final void shiftItemOrderBridge(List list, int idx, int index) {
        shiftItemOrder(list, idx, index);
    }

    static {
        byte byteVal = 48;
        ROW_HEIGHT_DP = ComposeUnits.dp((float) byteVal);
        byteVal = 56;
        ROW_STEP_DP = ComposeUnits.dp((float) byteVal);
        byteVal = 8;
        CARD_CORNER_SHAPE = ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) byteVal));
    }

    public static final class IndexedKeyAdapter implements Function1 {

        public final Function2 keySelector;

        public final List items;

        public IndexedKeyAdapter(Function2 keySelector2, List items2) {
            this.keySelector = keySelector2;
            this.items = items2;
        }

        public final Object selectKey(int idx) {
            return this.keySelector.invoke(idx, this.items.get(idx));
        }

        @Override
        public Object invoke(Object obj) {
            return this.selectKey(((Number) obj).intValue());
        }
    }

    public static final class PriorityItemContent implements Function4 {

        public final List selectedIds;

        public final String[] optionLabels;

        public final List optionDescriptions;

        public final List visibleSelectedIds;

        public final Function1 onMutateSelection;

        public PriorityItemContent(List selectedIds2, String[] optionLabels2, List optionDescriptions2, List visibleSelectedIds2, Function1 onMutateSelection2) {
            this.selectedIds = selectedIds2;
            this.optionLabels = optionLabels2;
            this.optionDescriptions = optionDescriptions2;
            this.visibleSelectedIds = visibleSelectedIds2;
            this.onMutateSelection = onMutateSelection2;
        }

        @Composable
        public final void renderItem(LazyItemScope lazyItemScope, int idx, Composer composer, int changed) {
            int index = changed;
            if ((changed & 6) == 0) {
                index = changed | (composer.changed(lazyItemScope) ? 4 : 2);
            }
            if ((changed & 48) == 0) {
                index |= composer.changed(idx) ? 32 : 16;
            }
            if (composer.shouldExecute((index & 147) != 146, index & 1)) {
                if (ComposerKt.isTraceInProgress()) {
                    ComposerKt.traceEventStart(2039820996, index, -1, "androidx.compose.foundation.lazy.itemsIndexed.<anonymous> (LazyDsl.kt:215)");
                }
                Object obj = this.selectedIds.get(idx);
                int index2 = 14 & index | 112 & index;
                int index3 = ((Number) obj).intValue();
                composer.startReplaceGroup(885587044);
                Modifier modifier = ComposeLayout.height(ComposeUiReflectBridge.LazyItemScope_animateItem$default(lazyItemScope, Modifier.Companion, null, null, null, 7, null), PriorityListSettingWidget.getROW_HEIGHT_DP());
                byte sizeDp = 0;
                Alignment topStart = Alignment.Companion.getTopStart();
                boolean flag = false;
                MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, flag);
                ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier);
                BoxScope boxScope = BoxScopeInstance.INSTANCE;
                int index4 = idx;
                String str = this.optionLabels[index3];
                obj = (String) CollectionsKt.getOrNull(this.optionDescriptions, index3);
                boolean matched = idx == CollectionsKt.getLastIndex(this.visibleSelectedIds);
                boolean matched2 = composer.changed(this.onMutateSelection) | ((index2 & 896 ^ 384) > 256 && composer.changed(index3) || (index2 & 384) == 256);
                boolean matched3 = false;
                Object cachedValue = composer.rememberedValue();
                byte sizeDp2 = 0;
                Object item;
                if (!matched2 && cachedValue != Composer.Companion.getEmpty()) {
                    item = cachedValue;
                } else {
                    boolean matched4 = matched;
                    String text = (String) obj;
                    String text2 = str;
                    Function1 reorderOptionAction = new PriorityListSettingWidget.ReorderOptionAction(this.onMutateSelection, index3);
                    index4 = idx;
                    str = text2;
                    obj = text;
                    matched = matched4;
                    composer.updateRememberedValue(reorderOptionAction);
                    item = reorderOptionAction;
                }
                item = (Function1) item;
                matched2 = composer.changed(this.onMutateSelection) | ((index2 & 896 ^ 384) > 256 && composer.changed(index3) || (index2 & 384) == 256);
                matched3 = false;
                cachedValue = composer.rememberedValue();
                sizeDp2 = 0;
                Object item2;
                if (!matched2 && cachedValue != Composer.Companion.getEmpty()) {
                    item2 = cachedValue;
                } else {
                    Function1 callback = (Function1) item;
                    boolean matched5 = matched;
                    String text3 = (String) obj;
                    String text4 = str;
                    int index5 = index4;
                    Function0 removeOptionAction = new PriorityListSettingWidget.RemoveOptionAction(this.onMutateSelection, index3);
                    index4 = index5;
                    str = text4;
                    obj = text3;
                    matched = matched5;
                    item = callback;
                    composer.updateRememberedValue(removeOptionAction);
                    item2 = removeOptionAction;
                }
                PriorityListSettingWidget.renderPriorityRowBridge(index4, str, (String) obj, matched, (Function1) item, (Function0) item2, composer, 14 & index2 >> 3);
                if (idx > 0) {
                    composer.startReplaceGroup(939920192);
                    Modifier modifier3 = boxScope.align(Modifier.Companion, Alignment.Companion.getTopCenter());
                    sizeDp2 = 0;
                    Alignment topStart2 = Alignment.Companion.getTopStart();
                    matched3 = false;
                    MeasurePolicy measurePolicy2 = BoxKt.maybeCachedBoxMeasurePolicy(topStart2, matched3);
                    ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy2, modifier3);
                    byte sizeDp3 = 14;
                    float dpSize = ComposeUnits.dp((float) sizeDp3);
                    sizeDp3 = 14;
                    NebulaUiPrimitives.renderSectionAlt(dpSize, ComposeUnits.dp((float) sizeDp3), composer, 54, 0);
                    composer.endNode();
                    composer.endReplaceGroup();
                } else {
                    composer.startReplaceGroup(940117197);
                    composer.endReplaceGroup();
                }
                composer.endNode();
                composer.endReplaceGroup();
                if (ComposerKt.isTraceInProgress()) {
                    ComposerKt.traceEventEnd();
                }
            } else {
                composer.skipToGroupEnd();
            }
        }

        @Override
        public Object invoke(Object obj, Object obj2, Object obj3, Object obj4) {
            this.renderItem((LazyItemScope) obj, ((Number) obj2).intValue(), (Composer) obj3, ((Number) obj4).intValue());
            return Unit.INSTANCE;
        }
    }

    public static final class DefaultContentTypeAdapter implements Function1 {

        public final List items;

        public DefaultContentTypeAdapter(List items2) {
            this.items = items2;
        }

        public final Object resolveContentType(int idx) {
            this.items.get(idx);
            return null;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveContentType(((Number) obj).intValue());
        }
    }

    public static final class RemoveOptionAction implements Function0 {

        public final Function1 onMutateSelection;

        public final int optionId;

        public RemoveOptionAction(Function1 onMutateSelection2, int optionId2) {
            this.onMutateSelection = onMutateSelection2;
            this.optionId = optionId2;
        }

        public final void removeOption() {
            this.onMutateSelection.invoke(new PriorityListSettingWidget.RemoveOptionAction.RemoveOptionMutation(this.optionId));
        }

        @Override
        public Object invoke() {
            this.removeOption();
            return Unit.INSTANCE;
        }

        public static final class RemoveOptionMutation implements Function1 {

            public final int optionId;

            public RemoveOptionMutation(int optionId2) {
                this.optionId = optionId2;
            }

            public final void applyRemoval(List list) {
                list.remove(Integer.valueOf(this.optionId));
            }

            @Override
            public Object invoke(Object obj) {
                this.applyRemoval((List) obj);
                return Unit.INSTANCE;
            }
        }
    }

    public static final class ReorderOptionAction implements Function1 {

        public final Function1 onMutateSelection;

        public final int optionId;

        public ReorderOptionAction(Function1 onMutateSelection2, int optionId2) {
            this.onMutateSelection = onMutateSelection2;
            this.optionId = optionId2;
        }

        public final void reorderByDelta(int idx) {
            this.onMutateSelection.invoke(new PriorityListSettingWidget.ReorderOptionAction.ShiftOptionMutation(this.optionId, idx));
        }

        @Override
        public Object invoke(Object obj) {
            this.reorderByDelta(((Number) obj).intValue());
            return Unit.INSTANCE;
        }

        public static final class ShiftOptionMutation implements Function1 {

            public final int optionId;

            public final int stepDelta;

            public ShiftOptionMutation(int optionId2, int stepDelta2) {
                this.optionId = optionId2;
                this.stepDelta = stepDelta2;
            }

            public final void applyShift(List list) {
                PriorityListSettingWidget.shiftItemOrderBridge(list, this.optionId, this.stepDelta);
            }

            @Override
            public Object invoke(Object obj) {
                this.applyShift((List) obj);
                return Unit.INSTANCE;
            }
        }
    }

   public final static class EmptySelectionHint {
      public static final PriorityListSettingWidget.EmptySelectionHint INSTANCE = new PriorityListSettingWidget.EmptySelectionHint();
      public static Function3 emptyHintContent = ComposableLambdaKt.composableLambdaInstance(729129175, false, ((kotlin.jvm.functions.Function3) (animatedVisibilityScope, composer, number) -> PriorityListSettingWidget.EmptySelectionHint.renderEmptyHint((androidx.compose.animation.AnimatedVisibilityScope) animatedVisibilityScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public final Function3 getEmptyHintContent() {
         return emptyHintContent;
      }

      @Composable
      @ComposableTarget(
         applier = "androidx.compose.ui.UiComposable"
      )
      public static final Unit renderEmptyHint(AnimatedVisibilityScope animatedVisibilityScope, Composer composer, int idx) {
         if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer, 6), 0.6F);
            long sp = TextUnitKt.getSp(12);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
               "Nothing selected yet. Add options below, the first one wins.",
               null,
               color,
               null,
               sp,
               null,
               null,
               null,
               0L,
               null,
               null,
               0L,
               0,
               false,
               0,
               0,
               null,
               body_style,
               composer,
               24582,
               0,
               131050
            );
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }
   }
}
