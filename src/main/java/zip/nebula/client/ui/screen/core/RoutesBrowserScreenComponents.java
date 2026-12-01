package zip.nebula.client.ui.screen.core;

import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.animation.AnimatedVisibilityKt;
import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.animation.EnterTransition;
import androidx.compose.animation.core.AnimateAsStateKt;
import androidx.compose.animation.core.EasingFunctionsKt;
import androidx.compose.animation.core.FiniteAnimationSpec;
import androidx.compose.animation.core.InfiniteRepeatableSpec;
import androidx.compose.animation.core.InfiniteTransition;
import androidx.compose.animation.core.InfiniteTransitionKt;
import androidx.compose.animation.core.RepeatMode;
import androidx.compose.foundation.Indication;
import androidx.compose.foundation.OverscrollEffect;
import androidx.compose.foundation.ScrollKt;
import androidx.compose.foundation.ScrollState;
import androidx.compose.foundation.gestures.FlingBehavior;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.Horizontal;
import androidx.compose.foundation.layout.Arrangement.HorizontalOrVertical;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.FlowLayoutKt;
import androidx.compose.foundation.layout.FlowRowScope;
import androidx.compose.foundation.layout.IntrinsicKt;
import androidx.compose.foundation.layout.IntrinsicSize;
import androidx.compose.foundation.layout.PaddingValues;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.foundation.lazy.LazyDslKt;
import androidx.compose.foundation.lazy.LazyItemScope;
import androidx.compose.foundation.lazy.LazyListScope;
import androidx.compose.foundation.lazy.LazyListState;
import androidx.compose.foundation.lazy.LazyListStateKt;
import androidx.compose.foundation.lazy.layout.LazyLayoutCacheWindow;
import androidx.compose.foundation.shape.RoundedCornerShapeKt;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocal;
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
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.graphics.GraphicsLayerModifierKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.semantics.Role;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.style.TextOverflow;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function4;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import kotlin.time.Duration;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.DelayKt;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.routes.waypoint.AotvWaypoint;
import zip.nebula.client.feature.routes.waypoint.EtherwarpWaypoint;
import zip.nebula.client.feature.routes.engine.ForagingRoute;
import zip.nebula.client.feature.routes.engine.IslandRoute;
import zip.nebula.client.feature.routes.waypoint.ItemPlaceWaypoint;
import zip.nebula.client.feature.routes.engine.MiningRoute;
import zip.nebula.client.feature.routes.engine.MultiRoute;
import zip.nebula.client.feature.routes.engine.RouteBase;
import zip.nebula.client.feature.routes.engine.RouteBuilderCommand;
import zip.nebula.client.feature.routes.editor.RouteEditorFeature;
import zip.nebula.client.feature.routes.engine.RouteExecutor;
import zip.nebula.client.feature.routes.RouteRegistry;
import zip.nebula.client.feature.routes.engine.RouteRenderingFeature;
import zip.nebula.client.feature.routes.RouteSharingCodec;
import zip.nebula.client.feature.routes.editor.RouteSharingScreen;
import zip.nebula.client.feature.routes.waypoint.RouteWaypoint;
import zip.nebula.client.feature.routes.engine.SimpleRoute;
import zip.nebula.client.feature.routes.waypoint.WaitForPositionWaypoint;
import zip.nebula.client.feature.routes.waypoint.WaitTimeWaypoint;
import zip.nebula.client.feature.routes.waypoint.WalkWaypoint;
import zip.nebula.client.feature.routes.engine.WarpRoute;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.runtime.GuiNavigationLocals;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.ButtonStyleVariant;
import zip.nebula.client.ui.widget.input.ChipItem;
import zip.nebula.client.ui.widget.core.CustomScrollbarContainer;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.ui.widget.core.ThemedScrollbars;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;

/** Extracted helper routines for {@link RoutesBrowserScreen}. */
final class RoutesBrowserScreenComponents {
    private RoutesBrowserScreenComponents() {}

    static void renderSection(String str, long longVal, boolean flag, Function0 action, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(2082979876);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(longVal) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(flag) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(action) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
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
            long val;
            if (flag) {
                composer2.startReplaceGroup(288911511);
                composer2.endReplaceGroup();
                val = ComposeGraphics.colorWithAlpha(longVal, 0.15F);
            } else if (RoutesBrowserScreen.isStateHolderSecondary(state)) {
                composer2.startReplaceGroup(288913591);
                long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.08F);
                composer2.endReplaceGroup();
                val = color;
            } else {
                composer2.startReplaceGroup(288915511);
                long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.03F);
                composer2.endReplaceGroup();
                val = color2;
            }
            androidx.compose.runtime.State state2 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val, null, null, null, composer2, 0, 14);
            androidx.compose.runtime.State state3 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(flag ? ComposeGraphics.colorWithAlpha(longVal, 0.5F) : ComposeGraphics.colorTransparent(), null, null, null, composer2, 0, 14);
            long val2;
            if (flag) {
                composer2.startReplaceGroup(288922633);
                composer2.endReplaceGroup();
                val2 = longVal;
            } else if (RoutesBrowserScreen.isStateHolderSecondary(state)) {
                composer2.startReplaceGroup(288924015);
                long color3 = ThemeColors.INSTANCE.onBackground(composer2, 6);
                composer2.endReplaceGroup();
                val2 = color3;
            } else {
                composer2.startReplaceGroup(288925425);
                long color4 = ThemeColors.INSTANCE.onSurface(composer2, 6);
                composer2.endReplaceGroup();
                val2 = color4;
            }
            obj = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val2, null, null, null, composer2, 0, 14);
            item = ComposeGraphics.backgroundDefault(ClipKt.clip(Modifier.Companion, NebulaUiPrimitives.getCORNER_SHAPE()), RoutesBrowserScreen.resolveTimestampSecondary(state2), null, 2);
            sizeDp = 1;
            item = ComposeInteraction.pointerHoverIcon(ComposeInteraction.clickable(ComposeGraphics.border((Modifier) item, ComposeUnits.dp((float) sizeDp), RoutesBrowserScreen.resolveTimestampFallback(state3), NebulaUiPrimitives.getCORNER_SHAPE()), mutableInteractionSource2, null, false, null, null, action, 28), PointerIcon.Companion.getHand(), false, 2);
            sizeDp = 10;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            sizeDp = 5;
            Modifier modifier = ComposeLayout.paddingHV((Modifier) item, dpSize, ComposeUnits.dp((float) sizeDp));
            byte sizeDp2 = 0;
            Alignment topStart = Alignment.Companion.getTopStart();
            boolean matched = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long val3 = RoutesBrowserScreen.resolveTimestampPrimary((androidx.compose.runtime.State) obj);
            long sp = TextUnitKt.getSp(12);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, val3, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_medium_style, composer2, 24576 | 14 & index, 0, 131050);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RoutesBrowserScreen.renderContentAlt(str, longVal, flag, action, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSectionRef(int idx, RouteWaypoint routeWaypoint, boolean flag, Composer composer2, int changed) {
        composer2 = composer2.startRestartGroup(-590006208);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (composer2.changed(idx) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= ((changed & 64) == 0 ? composer2.changed(routeWaypoint) : composer2.changedInstance(routeWaypoint)) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            index |= composer2.changed(flag) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            long val = RoutesBrowserScreen.resolveTimestampExtra(routeWaypoint);
            float amount;
            if (flag) {
                composer2.startReplaceGroup(-1868542916);
                InfiniteTransition infiniteTransition = InfiniteTransitionKt.rememberInfiniteTransition(null, composer2, 0, 1);
                androidx.compose.runtime.State state = InfiniteTransitionKt.animateFloat(infiniteTransition, 0.05F, 0.14F, ComposeUiReflectBridge.AnimationSpecKt_infiniteRepeatable_9IiC70o$default(ComposeInteraction.tween(600, 0, EasingFunctionsKt.getEaseInOut(), 2), RepeatMode.Reverse, 0L, 4, null), null, composer2, 432 | InfiniteTransition.$stable | InfiniteRepeatableSpec.$stable << 9, 8);
                float factor = RoutesBrowserScreen.getFactor(state);
                composer2.endReplaceGroup();
                amount = factor;
            } else {
                composer2.startReplaceGroup(-1868162114);
                composer2.endReplaceGroup();
                amount = 0.0F;
            }
            float amount2 = amount;
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp = 44;
            Modifier modifier2 = ComposeGraphics.backgroundDefault(ComposeLayout.height(modifier, ComposeUnits.dp((float) sizeDp)), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), amount2), null, 2);
            sizeDp = 16;
            Modifier modifier3 = ComposeLayout.paddingHVDefault(modifier2, ComposeUnits.dp((float) sizeDp), 0.0F, 2);
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp2 = 8;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
            Horizontal horizontal = horizontalOrVertical;
            short mask = 432;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier3);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            RoutesBrowserScreen.renderSectionEntry(idx, composer2, 14 & index);
            Modifier Companion = Modifier.Companion;
            byte sizeDp3 = 8;
            byte sizeDp4 = 0;
            BoxKt.Box(ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.size(Companion, ComposeUnits.dp((float) sizeDp3)), RoundedCornerShapeKt.getCircleShape()), val, null, 2), composer2, 0);
            Modifier modifier5 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            byte sizeDp5 = 0;
            androidx.compose.foundation.layout.Arrangement.Vertical top = Arrangement.INSTANCE.getTop();
            androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy2 = ColumnKt.columnMeasurePolicy(top, start, composer2, 14 & sizeDp5 >> 3 | 112 & sizeDp5 >> 3);
            int index2 = 112 & sizeDp5 << 3;
            int index3 = 896 & index2 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier5);
            String typeName = routeWaypoint.getTypeName();
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long color = ThemeColors.INSTANCE.onBackground(composer2, 6);
            long sp = TextUnitKt.getSp(13);
            long sp2 = TextUnitKt.getSp(17);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(typeName, null, color, null, sp, null, null, null, 0L, null, null, sp2, 0, false, 0, 0, null, body_medium_style, composer2, 24576, 48, 129002);
            RoutesBrowserScreen.renderSectionAlt(routeWaypoint.getPos(), composer2, 0);
            composer2.endNode();
            sizeDp4 = 6;
            Horizontal horizontal2 = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp4));
            sizeDp5 = 48;
            Modifier Companion2 = Modifier.Companion;
            Vertical top2 = Alignment.Companion.getTop();
            measurePolicy2 = RowKt.rowMeasurePolicy(horizontal2, top2, composer2, 14 & sizeDp5 >> 3 | 112 & sizeDp5 >> 3);
            index2 = 112 & sizeDp5 << 3;
            index3 = 896 & index2 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, Companion2);
            RoutesBrowserScreen.renderSectionAlt(routeWaypoint, false, composer2, RouteWaypoint.count | 14 & index >> 3, 2);
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RoutesBrowserScreen.renderContentExtraD(idx, routeWaypoint, flag, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSectionAlt(String str, String str2, long longVal, Function0 action, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1047384740);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(str2) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(longVal) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(action) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp = 64;
            byte sizeDp2 = 0;
            modifier = ComposeLayout.height(modifier, ComposeUnits.dp((float) sizeDp));
            sizeDp = 20;
            sizeDp2 = 0;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            sizeDp = 14;
            sizeDp2 = 0;
            Modifier modifier2 = ComposeLayout.paddingLTRB(modifier, dpSize, 0.0F, ComposeUnits.dp((float) sizeDp), 0.0F, 10);
            sizeDp2 = 12;
            Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            short mask = 438;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            Modifier modifier4 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            byte sizeDp3 = 4;
            androidx.compose.foundation.layout.Arrangement.Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp3));
            byte sizeDp4 = 48;
            androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy2 = ColumnKt.columnMeasurePolicy(vertical, start, composer2, 14 & sizeDp4 >> 3 | 112 & sizeDp4 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier4);
            TextStyle title_style = NebulaTypography.INSTANCE.getTITLE_STYLE();
            long color = ThemeColors.INSTANCE.onBackground(composer2, 6);
            long sp = TextUnitKt.getSp(18);
            long sp2 = TextUnitKt.getSp(22);
            int index2 = ComposeGraphics.textOverflowEllipsis();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, color, null, sp, null, null, null, 0L, null, null, sp2, index2, false, 1, 0, null, title_style, composer2, 24576 | 14 & index, 25008, 108522);
            NebulaUiPrimitives.renderSection(str2, longVal, null, composer2, 14 & index >> 3 | 112 & index >> 3, 4);
            composer2.endNode();
            NebulaUiPrimitives.renderSectionAlt("x", "Close", action, null, false, false, false, 0.0F, 0.0F, composer2, 54 | 896 & index >> 3, 504);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RoutesBrowserScreen.renderContentExtra(str, str2, longVal, action, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSection(String str, long longVal, boolean flag, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1972249914);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(longVal) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(flag) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            float amount;
            if (flag) {
                composer2.startReplaceGroup(-144469200);
                InfiniteTransition infiniteTransition = InfiniteTransitionKt.rememberInfiniteTransition(null, composer2, 0, 1);
                androidx.compose.runtime.State state = InfiniteTransitionKt.animateFloat(infiniteTransition, 0.4F, 1.0F, ComposeUiReflectBridge.AnimationSpecKt_infiniteRepeatable_9IiC70o$default(ComposeInteraction.tween(800, 0, EasingFunctionsKt.getEaseInOut(), 2), RepeatMode.Reverse, 0L, 4, null), null, composer2, 432 | InfiniteTransition.$stable | InfiniteRepeatableSpec.$stable << 9, 8);
                float factorSecondary = RoutesBrowserScreen.getFactorSecondary(state);
                composer2.endReplaceGroup();
                amount = factorSecondary;
            } else {
                composer2.startReplaceGroup(921270584);
                composer2.endReplaceGroup();
                amount = 1.0F;
            }
            float amount2 = amount;
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp = 5;
            Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            short mask = 432;
            Modifier Companion = Modifier.Companion;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, Companion);
            Modifier Companion2 = Modifier.Companion;
            byte sizeDp2 = 6;
            BoxKt.Box(ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.size(Companion2, ComposeUnits.dp((float) sizeDp2)), RoundedCornerShapeKt.getCircleShape()), ComposeGraphics.colorWithAlpha(longVal, amount2), null, 2), composer2, 0);
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long color = ComposeGraphics.colorWithAlpha(longVal, 0.85F);
            long sp = TextUnitKt.getSp(11);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, color, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_medium_style, composer2, 24576 | 14 & index, 0, 131050);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RoutesBrowserScreen.renderContentExtraC(str, longVal, flag, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSectionSecondary(String str, Function2 block, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1735347875);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(block) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp = 44;
            byte sizeDp2 = 0;
            modifier = ComposeLayout.heightIn(modifier, ComposeUnits.dp((float) sizeDp), 0.0F, 2);
            sizeDp = 16;
            sizeDp2 = 0;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            sizeDp = 6;
            sizeDp2 = 0;
            Modifier modifier2 = ComposeLayout.paddingHV(modifier, dpSize, ComposeUnits.dp((float) sizeDp));
            sizeDp2 = 12;
            Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            short mask = 438;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long color = ThemeColors.INSTANCE.onSurface(composer2, 6);
            long sp = TextUnitKt.getSp(13);
            Modifier modifier4 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, modifier4, color, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style, composer2, 24576 | 14 & index, 0, 131048);
            block.invoke(composer2, 14 & index >> 3);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RoutesBrowserScreen.renderContentSecondary(str, block, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static Unit renderContentExtra(RoutesScreenState routesScreenState, AnimatedVisibilityScope animatedVisibilityScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            byte sizeDp = 0;
            Modifier Companion = Modifier.Companion;
            Horizontal start = Arrangement.INSTANCE.getStart();
            Vertical top = Alignment.Companion.getTop();
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(start, top, composer, 14 & sizeDp >> 3 | 112 & sizeDp >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, Companion);
            Modifier modifier2 = ComposeLayout.fillMaxHeight(Modifier.Companion, 0.0F, 1);
            byte sizeDp2 = 1;
            BoxKt.Box(ComposeGraphics.backgroundDefault(ComposeLayout.width(modifier2, ComposeUnits.dp((float) sizeDp2)), ThemeColors.INSTANCE.divider(composer, 6), null, 2), composer, 0);
            NamedSettingOption selectedRoute = routesScreenState.getSelectedRoute();
            if (selectedRoute == null) {
                composer.startReplaceGroup(-765707025);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-765707024);
                NamedSettingOption namedSettingOption = selectedRoute;
                RoutesScreenState routesScreenState2 = routesScreenState;
                boolean flag = composer.changed(routesScreenState);
                Object obj = composer.rememberedValue();
                Object item;
                if (!flag && obj != Composer.Companion.getEmpty()) {
                    item = obj;
                } else {
                    Function0 action = () -> RoutesBrowserScreen.resolveTargetPrimary(routesScreenState);
                    namedSettingOption = selectedRoute;
                    routesScreenState2 = routesScreenState;
                    composer.updateRememberedValue(action);
                    item = action;
                }
                RoutesBrowserScreen.renderSectionItem(namedSettingOption, routesScreenState2, (Function0) item, composer, 0);
                composer.endReplaceGroup();
            }
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static boolean hasIsland(NamedSettingOption namedSettingOption, String str) {
        switch(str.hashCode()) {
            case -1179387371:
                if (str.equals("island")) {
                    return namedSettingOption instanceof IslandRoute;
                }
                break;
            case -1074038704:
                if (str.equals("mining")) {
                    return namedSettingOption instanceof MiningRoute;
                }
                break;
            case -902286926:
                if (str.equals("simple")) {
                    return namedSettingOption instanceof SimpleRoute;
                }
                break;
            case 96673:
                if (str.equals("all")) {
                    return true;
                }
                break;
            case 3641992:
                if (str.equals("warp")) {
                    return namedSettingOption instanceof WarpRoute;
                }
                break;
            case 104256825:
                if (str.equals("multi")) {
                    return namedSettingOption instanceof MultiRoute;
                }
                break;
            case 463166163:
                if (str.equals("foraging")) {
                    return namedSettingOption instanceof ForagingRoute;
                }
        }
        return true;
    }

    static void renderSectionState(List list, boolean flag, int idx, Composer composer2, int changed) {
        composer2 = composer2.startRestartGroup(566677965);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (((changed & 8) == 0 ? composer2.changed(list) : composer2.changedInstance(list)) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= composer2.changed(flag) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            index |= composer2.changed(idx) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            byte sizeDp = 8;
            androidx.compose.foundation.layout.Arrangement.Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            byte sizeDp2 = 48;
            Modifier Companion = Modifier.Companion;
            androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(vertical, start, composer2, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, Companion);
            RoutesBrowserScreen.renderSectionValue("Waypoints (" + list.size() + ")", null, composer2, 0, 2);
            if (list.isEmpty()) {
                composer2.startReplaceGroup(892669352);
                RoutesBrowserScreen.renderSectionExtra("No waypoints", composer2, 6);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(892741985);
                NebulaUiPrimitives.renderSectionExtra(null, ComposableLambdaKt.rememberComposableLambda(1748353550, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> RoutesBrowserScreen.renderContentExtraB(list, flag, idx, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 48, 1);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RoutesBrowserScreen.renderContent(list, flag, idx, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSectionExtra(String str, String str2, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(620049328);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(str2) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp = 4;
            Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            short mask = 432;
            Modifier Companion = Modifier.Companion;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, Companion);
            Painter painter = ComposeImageResources.rememberIconPainter(str, composer2, 14 & index);
            long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.5F);
            Modifier Companion2 = Modifier.Companion;
            byte sizeDp2 = 12;
            int index2 = 0;
            Modifier modifier2 = ComposeLayout.size(Companion2, ComposeUnits.dp((float) sizeDp2));
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, null, modifier2, color, composer2, 432 | Painter.$stable, 0);
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.7F);
            long sp = TextUnitKt.getSp(12);
            index2 = ComposeGraphics.textOverflowEllipsis();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str2, null, color, null, sp, null, null, null, 0L, null, null, 0L, index2, false, 1, 0, null, body_style, composer2, 24576 | 14 & index >> 3, 24960, 110570);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RoutesBrowserScreen.renderContentEntry(str, str2, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSection(int idx, String str, Function1 callback, Function0 action, Function0 action2, Function0 action3, Function0 action4, Composer composer2, int changed) {
        composer2 = composer2.startRestartGroup(-499878919);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (composer2.changed(idx) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= composer2.changed(str) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            index |= composer2.changedInstance(callback) ? 256 : 128;
        }
        if ((changed & 3072) == 0) {
            index |= composer2.changedInstance(action) ? 2048 : 1024;
        }
        if ((changed & 24576) == 0) {
            index |= composer2.changedInstance(action2) ? 16384 : 8192;
        }
        if ((changed & 196608) == 0) {
            index |= composer2.changedInstance(action3) ? 131072 : 65536;
        }
        if ((changed & 1572864) == 0) {
            index |= composer2.changedInstance(action4) ? 1048576 : 524288;
        }
        if (composer2.shouldExecute((index & 599187) != 599186, index & 1)) {
            NebulaUiPrimitives.renderSectionExtra(null, ComposableLambdaKt.rememberComposableLambda(1986643806, true, ((kotlin.jvm.functions.Function3) (rowScope, composer, number) -> RoutesBrowserScreen.renderContentData(idx, str, callback, (androidx.compose.foundation.layout.RowScope) rowScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), ComposableLambdaKt.rememberComposableLambda(-2044626465, true, ((kotlin.jvm.functions.Function3) (rowScope, composer, number) -> RoutesBrowserScreen.renderArrowUp(action3, action4, action, action2, (androidx.compose.foundation.layout.RowScope) rowScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 432, 1);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RoutesBrowserScreen.renderContent(idx, str, callback, action, action2, action3, action4, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSectionSecondary(String str, long longVal, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(1284560414);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= (defaultFlags & 2) == 0 && composer2.changed(longVal) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            composer2.startDefaults();
            if ((idx & 1) != 0 && !composer2.getDefaultsInvalid()) {
                composer2.skipToGroupEnd();
                if ((defaultFlags & 2) != 0) {
                    index &= -113;
                }
            } else if ((defaultFlags & 2) != 0) {
                longVal = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.6F);
                index &= -113;
            }
            composer2.endDefaults();
            TextStyle mono_style = NebulaTypography.INSTANCE.getMONO_STYLE();
            long sp = TextUnitKt.getSp(11);
            int index2 = ComposeGraphics.textOverflowEllipsis();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, longVal, null, sp, null, null, null, 0L, null, null, 0L, index2, false, 1, 0, null, mono_style, composer2, 24576 | 14 & index | 896 & index << 3, 24960, 110570);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final long captured3 = longVal;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RoutesBrowserScreen.renderContentRef(str, captured3, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static Unit renderContentAlt(RouteBase routeBase, boolean flag, int idx, AnimatedVisibilityScope animatedVisibilityScope, Composer composer, int changed) {
        if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp = 6;
            androidx.compose.foundation.layout.Arrangement.Vertical top = Arrangement.INSTANCE.getTop();
            androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(top, start, composer, 14 & sizeDp >> 3 | 112 & sizeDp >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier);
            Composer composer3 = composer;
            composer.startReplaceGroup(1949549509);
            Iterable waypoints = routeBase.getWaypoints();
            int index = 0;
            for (Object item : waypoints) {
                int index2 = index++;
                if (index2 < 0) {
                    CollectionsKt.throwIndexOverflow();
                }
                RouteWaypoint routeWaypoint = (RouteWaypoint) item;
                byte sizeDp2 = 16;
                float dpSize = ComposeUnits.dp((float) sizeDp2);
                sizeDp2 = 16;
                NebulaUiPrimitives.renderSectionAlt(dpSize, ComposeUnits.dp((float) sizeDp2), composer3, 54, 0);
                RoutesBrowserScreen.renderSectionRef(index2, routeWaypoint, flag && index2 == idx, composer3, RouteWaypoint.count << 3);
            }
            composer3.endReplaceGroup();
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }
}
