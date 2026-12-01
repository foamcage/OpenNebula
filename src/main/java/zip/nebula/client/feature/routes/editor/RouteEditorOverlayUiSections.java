package zip.nebula.client.feature.routes.editor;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.foundation.Indication;
import androidx.compose.foundation.OverscrollEffect;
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
import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.foundation.shape.RoundedCornerShapeKt;
import androidx.compose.foundation.text.BasicTextFieldKt;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableInferredTarget;
import androidx.compose.runtime.ComposableTarget;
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
import androidx.compose.ui.draw.AlphaKt;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.focus.FocusChangedModifierKt;
import androidx.compose.ui.focus.FocusManager;
import androidx.compose.ui.focus.FocusRequester;
import androidx.compose.ui.focus.FocusRequesterModifierKt;
import androidx.compose.ui.focus.FocusState;
import androidx.compose.ui.geometry.Offset;
import androidx.compose.ui.geometry.Rect;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.graphics.SolidColor;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.input.key.Key;
import androidx.compose.ui.input.key.KeyEvent;
import androidx.compose.ui.input.key.KeyEventType;
import androidx.compose.ui.input.key.KeyInputModifierKt;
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
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.semantics.Role;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.style.TextOverflow;
import androidx.compose.ui.unit.Density;
import androidx.compose.ui.unit.IntRect;
import androidx.compose.ui.unit.LayoutDirection;
import androidx.compose.ui.unit.TextUnit;
import androidx.compose.ui.unit.TextUnitKt;
import androidx.compose.ui.window.PopupPositionProvider;
import androidx.compose.ui.window.Popup_skikoKt;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.functions.Function4;
import kotlin.jvm.functions.Function5;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.Ref.LongRef;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KFunction;
import kotlin.text.StringsKt;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CoroutineScope;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.adapter.PopupPositionProviderAdapter;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.ui.hud.layout.HudLayout;
import zip.nebula.client.ui.hud.layout.HudLayoutRegistry;
import zip.nebula.client.ui.hud.layout.HudResizeLayout;
import zip.nebula.client.ui.hud.core.MacroHudComponents;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.KeybindDisplayFormatter;
import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeKeys;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.routes.engine.RouteBuilderCommand;
import zip.nebula.client.feature.routes.engine.RouteExecutor;
import zip.nebula.client.feature.routes.engine.RouteRenderingFeature;
import zip.nebula.client.feature.routes.waypoint.AotvWaypoint;
import zip.nebula.client.feature.routes.waypoint.EtherwarpWaypoint;
import zip.nebula.client.feature.routes.waypoint.ItemPlaceWaypoint;
import zip.nebula.client.feature.routes.waypoint.RouteWaypoint;
import zip.nebula.client.feature.routes.waypoint.RouteWaypointTemplates;
import zip.nebula.client.feature.routes.waypoint.WaitForPositionWaypoint;
import zip.nebula.client.feature.routes.waypoint.WaitTimeWaypoint;
import zip.nebula.client.feature.routes.waypoint.WalkWaypoint;

/** Extracted helper routines for {@link RouteEditorOverlayUi}. */
final class RouteEditorOverlayUiSections {
    private RouteEditorOverlayUiSections() {}

    static void renderSectionAlt(RouteDraft routeDraft, int idx, Map map, Composer composer2, int changed) {
        composer2 = composer2.startRestartGroup(965462096);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (((changed & 8) == 0 ? composer2.changed(routeDraft) : composer2.changedInstance(routeDraft)) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= composer2.changed(idx) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            index |= ((changed & 512) == 0 ? composer2.changed(map) : composer2.changedInstance(map)) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            RouteWaypoint orNull = (RouteWaypoint) CollectionsKt.getOrNull(routeDraft.getWaypoints(), idx);
            if (orNull == null) {
                ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
                if (scopeUpdateScope != null) {
                    scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RouteEditorOverlayUi.renderContentExtra(routeDraft, idx, map, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
                }
                return;
            }
            byte sizeDp = (((index & 112) == 32) ? (byte) 1 : (byte) 0);
            byte sizeDp2 = 0;
            Object obj = composer2.rememberedValue();
            Object item;
            if (((sizeDp) == 0) && obj != Composer.Companion.getEmpty()) {
                item = obj;
            } else {
                MutableState state = ComposeStateUtils.mutableStateOf(false);
                composer2.updateRememberedValue(state);
                item = state;
            }
            MutableState state2 = (MutableState) item;
            sizeDp = 6;
            sizeDp2 = 0;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            item = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            sizeDp2 = 8;
            item = ComposeGraphics.backgroundDefault(ClipKt.clip((Modifier) item, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp2))), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.05F), null, 2);
            sizeDp2 = 8;
            Modifier modifier2 = ComposeLayout.paddingAll((Modifier) item, ComposeUnits.dp((float) sizeDp2));
            obj = horizontalOrVertical;
            byte sizeDp3 = 48;
            androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy((androidx.compose.foundation.layout.Arrangement.Vertical) obj, start, composer2, 14 & sizeDp3 >> 3 | 112 & sizeDp3 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            int index2 = 6;
            boolean flag = false;
            Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) index2));
            short mask = 432;
            Modifier Companion = Modifier.Companion;
            MeasurePolicy measurePolicy2 = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, Companion);
            RowScope rowScope2 = RowScopeInstance.INSTANCE;
            long color = ColorKt.Color(RouteRenderingFeature.INSTANCE.resolveAccentColor(RouteWaypointTemplates.resolveWaypointNode(orNull)).getRGB());
            byte sizeDp4 = 7;
            boolean matched = false;
            RouteEditorOverlayUi.renderSectionItem(color, ComposeUnits.dp((float) sizeDp4), composer2, 48);
            RouteEditorOverlayUi.renderSection("#" + (idx + 1), TextUnitKt.getSp(12), ThemeColors.INSTANCE.hudTextSecondary(composer2, 6), null, null, composer2, 48, 24);
            item = RouteWaypointTemplates.resolveWalk(RouteWaypointTemplates.resolveWaypointNode(orNull));
            boolean isUiStateAlternate = RouteEditorOverlayUi.isUiStateAlternate(state2);
            long sp = TextUnitKt.getSp(12);
            long color2 = ThemeColors.INSTANCE.hudTextPrimary(composer2, 6);
            matched = composer2.changed(state2);
            Object cachedValue = composer2.rememberedValue();
            short mask2 = 0;
            Object item2;
            if (!matched && cachedValue != Composer.Companion.getEmpty()) {
                item2 = cachedValue;
            } else {
                long val = color2;
                long val2 = sp;
                boolean matched2 = isUiStateAlternate;
                String str = (String) item;
                Function0 action = () -> RouteEditorOverlayUi.resolveUiStateFallback(state2);
                item = str;
                isUiStateAlternate = matched2;
                sp = val2;
                color2 = val;
                composer2.updateRememberedValue(action);
                item2 = action;
            }
            RouteEditorOverlayUi.renderSectionAlt((String) item, isUiStateAlternate, sp, color2, (Function0) item2, composer2, 384);
            SpacerKt.Spacer(ComposeLayout.rowWeight(rowScope2, Modifier.Companion, 1.0F, false, 2), composer2, 0);
            Vertical centerVertically2 = Alignment.Companion.getCenterVertically();
            mask2 = 384;
            Modifier Companion2 = Modifier.Companion;
            Horizontal start2 = Arrangement.INSTANCE.getStart();
            MeasurePolicy measurePolicy3 = RowKt.rowMeasurePolicy(start2, centerVertically2, composer2, 14 & mask2 >> 3 | 112 & mask2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy3, Companion2);
            item = "arrow-up";
            String text = "Move up";
            Object item3 = null;
            boolean matched3 = idx > 0;
            boolean matched4 = false;
            boolean matched5 = false;
            boolean matched6 = (index & 112) == 32;
            Object cachedValue2 = composer2.rememberedValue();
            Object item4;
            if (!matched6 && cachedValue2 != Composer.Companion.getEmpty()) {
                item4 = cachedValue2;
            } else {
                boolean matched7 = false;
                boolean matched8 = false;
                boolean matched9 = matched3;
                Object item5 = null;
                String text2 = "Move up";
                String text3 = "arrow-up";
                Function0 action2 = () -> RouteEditorOverlayUi.resolveCount(idx);
                item = text3;
                text = text2;
                item3 = item5;
                matched3 = matched9;
                matched4 = matched8;
                matched5 = matched7;
                composer2.updateRememberedValue(action2);
                item4 = action2;
            }
            RouteEditorOverlayUi.renderSection((String) item, text, (Modifier) item3, matched3, matched4, matched5, (Function0) item4, composer2, 54, 52);
            item = "arrow-down";
            String text4 = "Move down";
            Object item6 = null;
            boolean matched10 = idx < CollectionsKt.getLastIndex(routeDraft.getWaypoints());
            boolean matched11 = false;
            matched5 = false;
            matched6 = (index & 112) == 32;
            cachedValue2 = composer2.rememberedValue();
            if (!matched6 && cachedValue2 != Composer.Companion.getEmpty()) {
                item4 = cachedValue2;
            } else {
                boolean matched12 = false;
                boolean matched13 = false;
                boolean matched14 = matched10;
                Object item7 = null;
                String text5 = "Move down";
                String text6 = "arrow-down";
                Function0 action3 = () -> RouteEditorOverlayUi.resolveCountPrimary(idx);
                item = text6;
                text4 = text5;
                item6 = item7;
                matched10 = matched14;
                matched11 = matched13;
                matched5 = matched12;
                composer2.updateRememberedValue(action3);
                item4 = action3;
            }
            RouteEditorOverlayUi.renderSection((String) item, text4, (Modifier) item6, matched10, matched11, matched5, (Function0) item4, composer2, 54, 52);
            item = "trash-2";
            String text7 = "Remove (Del)";
            Object item8 = null;
            boolean matched15 = false;
            boolean matched16 = true;
            matched5 = false;
            matched6 = (index & 112) == 32;
            cachedValue2 = composer2.rememberedValue();
            if (!matched6 && cachedValue2 != Composer.Companion.getEmpty()) {
                item4 = cachedValue2;
            } else {
                boolean matched17 = false;
                boolean matched18 = true;
                boolean matched19 = false;
                Object item9 = null;
                String text8 = "Remove (Del)";
                String text9 = "trash-2";
                Function0 action4 = () -> RouteEditorOverlayUi.resolveCountSecondary(idx);
                item = text9;
                text7 = text8;
                item8 = item9;
                matched15 = matched19;
                matched16 = matched18;
                matched5 = matched17;
                composer2.updateRememberedValue(action4);
                item4 = action4;
            }
            RouteEditorOverlayUi.renderSection((String) item, text7, (Modifier) item8, matched15, matched16, matched5, (Function0) item4, composer2, 24630, 44);
            composer2.endNode();
            composer2.endNode();
            if (RouteEditorOverlayUi.isUiStateAlternate(state2)) {
                composer2.startReplaceGroup(-389857803);
                RouteEditorOverlayUi.renderSectionSecondary(RouteBuilderCommand.Mode.getEntries(), 3, ComposableLambdaKt.rememberComposableLambda(-489686200, true, ((kotlin.jvm.functions.Function5) (rowScope, mode, modifier, composer, number) -> RouteEditorOverlayUi.renderContent(orNull, idx, state2, (androidx.compose.foundation.layout.RowScope) rowScope, (RouteBuilderCommand.Mode) mode, (androidx.compose.ui.Modifier) modifier, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 432);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(799601180);
                composer2.endReplaceGroup();
            }
            Integer intVal = (Integer) map.get(idx);
            if (intVal == null) {
                composer2.startReplaceGroup(799634225);
                composer2.endReplaceGroup();
                item = null;
            } else {
                composer2.startReplaceGroup(799634226);
                index2 = intVal.intValue();
                flag = false;
                String text10 = "Can't be warped to from #" + (index2 + 1) + ".";
                TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
                long sp2 = TextUnitKt.getSp(11);
                long val3 = RouteEditorOverlayUi.PRIMARY_TIMESTAMP;
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text10, null, val3, null, sp2, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style, composer2, 24960, 0, 131050);
                composer2.endReplaceGroup();
            }
            switch ((Object) (orNull)) {
               case zip.nebula.client.feature.routes.waypoint.WalkWaypoint _ -> {
      composer2.startReplaceGroup(799834641);
      int index3 = idx;
      RouteWaypoint routeWaypoint = orNull;
      Boolean isJumpAtEnd = ((WalkWaypoint) orNull).isJumpAtEnd();
      flag = composer2.changedInstance(orNull);
      Object cachedValue3 = composer2.rememberedValue();
      Object item10;
      if (!flag && cachedValue3 != Composer.Companion.getEmpty()) {
                        item10 = cachedValue3;
                    } else {
                        Boolean boolVal4 = isJumpAtEnd;
                        Function3 content = (boolVal, boolVal2, boolVal3) -> RouteEditorOverlayUi.resolveWaypointNode(orNull, (java.lang.Boolean) boolVal, (java.lang.Boolean) boolVal2, (java.lang.Boolean) boolVal3);
                        index3 = idx;
                        routeWaypoint = orNull;
                        isJumpAtEnd = boolVal4;
                        composer2.updateRememberedValue(content);
                        item10 = content;
                    }
      RouteEditorOverlayUi.renderSection(index3, routeWaypoint, isJumpAtEnd, (Function3) item10, composer2, 14 & index >> 3 | WalkWaypoint.COMPOSE_STABILITY << 3);
      item = "Reach";
      double reachDistance = ((WalkWaypoint) orNull).getReachDistance();
      String text11 = "blocks";
      double value = 0.25;
      double value2 = 1.0;
      double value3 = 0.25;
      flag = (index & 112) == 32 | composer2.changedInstance(orNull);
      cachedValue3 = composer2.rememberedValue();
      if (!flag && cachedValue3 != Composer.Companion.getEmpty()) {
                        item4 = cachedValue3;
                    } else {
                        double value4 = 0.25;
                        double value5 = 1.0;
                        double value6 = 0.25;
                        String text12 = "blocks";
                        double value7 = reachDistance;
                        String text13 = "Reach";
                        Function1 callback = number -> RouteEditorOverlayUi.resolveCount(idx, orNull, ((java.lang.Number) number).doubleValue());
                        item = text13;
                        reachDistance = value7;
                        text11 = text12;
                        value = value6;
                        value2 = value5;
                        value3 = value4;
                        composer2.updateRememberedValue(callback);
                        item4 = callback;
                    }
      RouteEditorOverlayUi.renderSection((String) item, reachDistance, text11, value, value2, value3, (Function1) item4, composer2, 224646);
      composer2.endReplaceGroup();
               }
               case zip.nebula.client.feature.routes.waypoint.AotvWaypoint _ -> {
      composer2.startReplaceGroup(800194737);
      int index4 = idx;
      RouteWaypoint routeWaypoint2 = orNull;
      Boolean isJumpAtEnd2 = ((AotvWaypoint) orNull).isJumpAtEnd();
      flag = composer2.changedInstance(orNull);
      Object cachedValue4 = composer2.rememberedValue();
      Object item11;
      if (!flag && cachedValue4 != Composer.Companion.getEmpty()) {
                        item11 = cachedValue4;
                    } else {
                        Boolean boolVal5 = isJumpAtEnd2;
                        Function3 content2 = (boolVal, boolVal2, boolVal3) -> RouteEditorOverlayUi.resolveWaypointNodePrimary(orNull, (java.lang.Boolean) boolVal, (java.lang.Boolean) boolVal2, (java.lang.Boolean) boolVal3);
                        index4 = idx;
                        routeWaypoint2 = orNull;
                        isJumpAtEnd2 = boolVal5;
                        composer2.updateRememberedValue(content2);
                        item11 = content2;
                    }
      RouteEditorOverlayUi.renderSection(index4, routeWaypoint2, isJumpAtEnd2, (Function3) item11, composer2, 14 & index >> 3 | AotvWaypoint.COMPOSE_STABILITY << 3);
      item = "Reach";
      double reachDistance2 = ((AotvWaypoint) orNull).getReachDistance();
      String text14 = "blocks";
      double value8 = 0.25;
      double value9 = 1.0;
      double value10 = 0.25;
      flag = (index & 112) == 32 | composer2.changedInstance(orNull);
      cachedValue4 = composer2.rememberedValue();
      if (!flag && cachedValue4 != Composer.Companion.getEmpty()) {
                        item4 = cachedValue4;
                    } else {
                        double value11 = 0.25;
                        double value12 = 1.0;
                        double value13 = 0.25;
                        String text15 = "blocks";
                        double value14 = reachDistance2;
                        String text16 = "Reach";
                        Function1 callback2 = number -> RouteEditorOverlayUi.resolveCountPrimary(idx, orNull, ((java.lang.Number) number).doubleValue());
                        item = text16;
                        reachDistance2 = value14;
                        text14 = text15;
                        value8 = value13;
                        value9 = value12;
                        value10 = value11;
                        composer2.updateRememberedValue(callback2);
                        item4 = callback2;
                    }
      RouteEditorOverlayUi.renderSection((String) item, reachDistance2, text14, value8, value9, value10, (Function1) item4, composer2, 224646);
      composer2.endReplaceGroup();
               }
               case zip.nebula.client.feature.routes.waypoint.EtherwarpWaypoint _ -> {
      composer2.startReplaceGroup(-389817670);
      int index5 = idx;
      RouteWaypoint routeWaypoint3 = orNull;
      Boolean isJumpAtEnd3 = ((EtherwarpWaypoint) orNull).isJumpAtEnd();
      flag = composer2.changedInstance(orNull);
      Object cachedValue5 = composer2.rememberedValue();
      Object item12;
      if (!flag && cachedValue5 != Composer.Companion.getEmpty()) {
                        item12 = cachedValue5;
                    } else {
                        Boolean boolVal6 = isJumpAtEnd3;
                        Function3 content3 = (boolVal, boolVal2, boolVal3) -> RouteEditorOverlayUi.resolveWaypointNodeSecondary(orNull, (java.lang.Boolean) boolVal, (java.lang.Boolean) boolVal2, (java.lang.Boolean) boolVal3);
                        index5 = idx;
                        routeWaypoint3 = orNull;
                        isJumpAtEnd3 = boolVal6;
                        composer2.updateRememberedValue(content3);
                        item12 = content3;
                    }
      RouteEditorOverlayUi.renderSection(index5, routeWaypoint3, isJumpAtEnd3, (Function3) item12, composer2, 14 & index >> 3 | EtherwarpWaypoint.COMPOSE_STABILITY << 3);
      composer2.endReplaceGroup();
               }
               case zip.nebula.client.feature.routes.waypoint.WaitTimeWaypoint _ -> {
      composer2.startReplaceGroup(-389811830);
      item = "Delay";
      long delay = ((WaitTimeWaypoint) orNull).getDelay();
      sp = 50L;
      color2 = 500L;
      flag = (index & 112) == 32 | composer2.changedInstance(orNull);
      Object cachedValue6 = composer2.rememberedValue();
      if (!flag && cachedValue6 != Composer.Companion.getEmpty()) {
                        item2 = cachedValue6;
                    } else {
                        long val4 = 500L;
                        long val5 = 50L;
                        long val6 = delay;
                        String text17 = "Delay";
                        Function1 callback3 = duration -> RouteEditorOverlayUi.resolveCountAlt(idx, orNull, (kotlin.time.Duration) duration);
                        item = text17;
                        delay = val6;
                        sp = val5;
                        color2 = val4;
                        composer2.updateRememberedValue(callback3);
                        item2 = callback3;
                    }
      RouteEditorOverlayUi.renderSection((String) item, delay, sp, color2, (Function1) item2, composer2, 3462);
      composer2.endReplaceGroup();
               }
               case zip.nebula.client.feature.routes.waypoint.WaitForPositionWaypoint _ -> {
      composer2.startReplaceGroup(800882658);
      item = "Distance";
      double distance = ((WaitForPositionWaypoint) orNull).getDistance();
      String text18 = "blocks";
      double value15 = 0.5;
      double value16 = 2.0;
      double value17 = 0.5;
      flag = (index & 112) == 32 | composer2.changedInstance(orNull);
      Object cachedValue7 = composer2.rememberedValue();
      if (!flag && cachedValue7 != Composer.Companion.getEmpty()) {
                        item4 = cachedValue7;
                    } else {
                        double value18 = 0.5;
                        double value19 = 2.0;
                        double value20 = 0.5;
                        String text19 = "blocks";
                        double value21 = distance;
                        String text20 = "Distance";
                        Function1 callback4 = number -> RouteEditorOverlayUi.resolveCountSecondary(idx, orNull, ((java.lang.Number) number).doubleValue());
                        item = text20;
                        distance = value21;
                        text18 = text19;
                        value15 = value20;
                        value16 = value19;
                        value17 = value18;
                        composer2.updateRememberedValue(callback4);
                        item4 = callback4;
                    }
      RouteEditorOverlayUi.renderSection((String) item, distance, text18, value15, value16, value17, (Function1) item4, composer2, 224646);
      item = "Timeout";
      long timeout = ((WaitForPositionWaypoint) orNull).getTimeout();
      sp = 500L;
      color2 = 5000L;
      flag = (index & 112) == 32 | composer2.changedInstance(orNull);
      cachedValue7 = composer2.rememberedValue();
      if (!flag && cachedValue7 != Composer.Companion.getEmpty()) {
                        item2 = cachedValue7;
                    } else {
                        long val7 = 5000L;
                        long val8 = 500L;
                        long val9 = timeout;
                        String text21 = "Timeout";
                        Function1 callback5 = duration -> RouteEditorOverlayUi.resolveCountPrimaryAlt(idx, orNull, (kotlin.time.Duration) duration);
                        item = text21;
                        timeout = val9;
                        sp = val8;
                        color2 = val7;
                        composer2.updateRememberedValue(callback5);
                        item2 = callback5;
                    }
      RouteEditorOverlayUi.renderSection((String) item, timeout, sp, color2, (Function1) item2, composer2, 3462);
      composer2.endReplaceGroup();
               }
               case zip.nebula.client.feature.routes.waypoint.ItemPlaceWaypoint _ -> {
      composer2.startReplaceGroup(801216745);
      RouteEditorOverlayUi.renderSectionEntry("Item", ComposableLambdaKt.rememberComposableLambda(114055696, true, ((kotlin.jvm.functions.Function3) (rowScope, composer, number) -> RouteEditorOverlayUi.renderContentEntry(orNull, idx, (androidx.compose.foundation.layout.RowScope) rowScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 54);
      item = "Cooldown";
      long cooldown = ((ItemPlaceWaypoint) orNull).getCooldown();
      sp = 50L;
      color2 = 500L;
      flag = (index & 112) == 32 | composer2.changedInstance(orNull);
      Object cachedValue8 = composer2.rememberedValue();
      if (!flag && cachedValue8 != Composer.Companion.getEmpty()) {
                        item2 = cachedValue8;
                    } else {
                        long val10 = 500L;
                        long val11 = 50L;
                        long val12 = cooldown;
                        String text22 = "Cooldown";
                        Function1 callback6 = duration -> RouteEditorOverlayUi.resolveCountSecondaryAlt(idx, orNull, (kotlin.time.Duration) duration);
                        item = text22;
                        cooldown = val12;
                        sp = val11;
                        color2 = val10;
                        composer2.updateRememberedValue(callback6);
                        item2 = callback6;
                    }
      RouteEditorOverlayUi.renderSection((String) item, cooldown, sp, color2, (Function1) item2, composer2, 3462);
      item = "Aim at the block's center";
      isUiStateAlternate = ((ItemPlaceWaypoint) orNull).isAimAtCenter();
      sp = 0L;
      Modifier modifier6 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
      flag = (index & 112) == 32 | composer2.changedInstance(orNull);
      cachedValue8 = composer2.rememberedValue();
      if (!flag && cachedValue8 != Composer.Companion.getEmpty()) {
                        item2 = cachedValue8;
                    } else {
                        Modifier modifier7 = modifier6;
                        long val13 = 0L;
                        boolean matched20 = isUiStateAlternate;
                        String text23 = "Aim at the block's center";
                        Function0 action5 = () -> RouteEditorOverlayUi.resolveCountPrimary(idx, orNull);
                        item = text23;
                        isUiStateAlternate = matched20;
                        sp = val13;
                        modifier6 = modifier7;
                        composer2.updateRememberedValue(action5);
                        item2 = action5;
                    }
      RouteEditorOverlayUi.renderSectionAlt((String) item, isUiStateAlternate, sp, modifier6, (Function0) item2, composer2, 3078, 4);
      composer2.endReplaceGroup();
               }
               case null, default -> {
      composer2.startReplaceGroup(-389840491);
      composer2.endReplaceGroup();
      throw new NoWhenBranchMatchedException();
               }
            }
            item = (List) routeDraft.getAnchors().get(idx);
            if (item == null) {
                item = CollectionsKt.emptyList();
            }
            List list = (List) item;
            if (routeDraft.getType() == RouteBuilderCommand.PrimaryMode.Mining && !list.isEmpty()) {
                composer2.startReplaceGroup(-389765063);
                RouteEditorOverlayUi.renderSectionEntry("Anchors", ComposableLambdaKt.rememberComposableLambda(1431031694, true, ((kotlin.jvm.functions.Function3) (rowScope, composer, number) -> RouteEditorOverlayUi.renderContentItem(list, idx, (androidx.compose.foundation.layout.RowScope) rowScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 54);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(802418460);
                composer2.endReplaceGroup();
            }
            BlockPos pos = (BlockPos) routeDraft.getTreeCenters().get(idx);
            if (routeDraft.getType() == RouteBuilderCommand.PrimaryMode.Foraging && pos != null) {
                composer2.startReplaceGroup(-389753357);
                RouteEditorOverlayUi.renderSectionEntry("Tree", ComposableLambdaKt.rememberComposableLambda(1603445775, true, ((kotlin.jvm.functions.Function3) (rowScope, composer, number) -> RouteEditorOverlayUi.renderContentData(pos, idx, (androidx.compose.foundation.layout.RowScope) rowScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 54);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(802775580);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope2 = composer2.endRestartGroup();
        if (scopeUpdateScope2 != null) {
            scopeUpdateScope2.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RouteEditorOverlayUi.renderContentPrimary(routeDraft, idx, map, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSection(String str2, Modifier modifier, String str3, boolean flag, String str4, TextStyle textStyle, FocusRequester focusRequester, Function1 callback, Function0 action, Function1 callback2, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(583779925);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str2) ? 4 : 2);
        }
        if ((defaultFlags & 2) != 0) {
            index |= 48;
        } else if ((idx & 48) == 0) {
            index |= composer2.changed(modifier) ? 32 : 16;
        }
        if ((defaultFlags & 4) != 0) {
            index |= 384;
        } else if ((idx & 384) == 0) {
            index |= composer2.changed(str3) ? 256 : 128;
        }
        if ((defaultFlags & 8) != 0) {
            index |= 3072;
        } else if ((idx & 3072) == 0) {
            index |= composer2.changed(flag) ? 2048 : 1024;
        }
        if ((defaultFlags & 16) != 0) {
            index |= 24576;
        } else if ((idx & 24576) == 0) {
            index |= composer2.changed(str4) ? 16384 : 8192;
        }
        if ((idx & 196608) == 0) {
            index |= (defaultFlags & 32) == 0 && composer2.changed(textStyle) ? 131072 : 65536;
        }
        if ((defaultFlags & 64) != 0) {
            index |= 1572864;
        } else if ((idx & 1572864) == 0) {
            index |= composer2.changed(focusRequester) ? 1048576 : 524288;
        }
        if ((defaultFlags & 128) != 0) {
            index |= 12582912;
        } else if ((idx & 12582912) == 0) {
            index |= composer2.changedInstance(callback) ? 8388608 : 4194304;
        }
        if ((defaultFlags & 256) != 0) {
            index |= 100663296;
        } else if ((idx & 100663296) == 0) {
            index |= composer2.changedInstance(action) ? 67108864 : 33554432;
        }
        if ((idx & 805306368) == 0) {
            index |= composer2.changedInstance(callback2) ? 536870912 : 268435456;
        }
        if (composer2.shouldExecute((index & 306783379) != 306783378, index & 1)) {
            composer2.startDefaults();
            if ((idx & 1) != 0 && !composer2.getDefaultsInvalid()) {
                composer2.skipToGroupEnd();
                if ((defaultFlags & 32) != 0) {
                    index &= -458753;
                }
            } else {
                if ((defaultFlags & 2) != 0) {
                    modifier = Modifier.Companion;
                }
                if ((defaultFlags & 4) != 0) {
                    str3 = "";
                }
                if ((defaultFlags & 8) != 0) {
                    flag = false;
                }
                if ((defaultFlags & 16) != 0) {
                    str4 = null;
                }
                if ((defaultFlags & 32) != 0) {
                    textStyle = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(NebulaTypography.INSTANCE.getBODY_STYLE(), 0L, TextUnitKt.getSp(11), null, null, null, null, null, 0L, null, null, null, 0L, null, null, null, 0, 0, 0L, null, null, null, 0, 0, null, 16777213, null);
                    index &= -458753;
                }
                if ((defaultFlags & 64) != 0) {
                    focusRequester = null;
                }
                if ((defaultFlags & 128) != 0) {
                    callback = null;
                }
                if ((defaultFlags & 256) != 0) {
                    Object remembered = ComposeStateUtils.remember(composer2, () -> (Function0) (RouteEditorOverlayUi::resolveTargetFallback));
                    action = (Function0) remembered;
                }
            }
            composer2.endDefaults();
            boolean matched = (index & 14) == 4;
            boolean matched2 = false;
            Object cachedValue = composer2.rememberedValue();
            Object item;
            if (!matched && cachedValue != Composer.Companion.getEmpty()) {
                item = (Modifier) cachedValue;
            } else {
                MutableState state = ComposeStateUtils.mutableStateOf(str2);
                composer2.updateRememberedValue(state);
                item = state;
            }
            MutableState state2 = (MutableState) item;
            matched2 = (index & 14) == 4;
            Object cachedValue2 = composer2.rememberedValue();
            byte sizeDp = 0;
            if (!matched2 && cachedValue2 != Composer.Companion.getEmpty()) {
                item = cachedValue2;
            } else {
                MutableState state3 = ComposeStateUtils.mutableStateOf(str2);
                composer2.updateRememberedValue(state3);
                item = state3;
            }
            MutableState state4 = (MutableState) item;
            item = ComposeStateUtils.remember(composer2, () -> ComposeStateUtils.mutableStateOf(false));
            MutableState state6 = (MutableState) item;
            CompositionLocal composition_local = MacroHudComponents.getCOMPOSITION_LOCAL();
            byte sizeDp2 = 0;
            Object item2 = composer2.consume(composition_local);
            long val = ComposeGraphics.colorUnbox((Color) item2);
            sizeDp = 5;
            RoundedCornerShape roundedCornerShape = ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp));
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            sizeDp2 = 6;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
            item = ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.height(modifier, RouteEditorOverlayUi.ALTERNATE_FACTOR), roundedCornerShape), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), RouteEditorOverlayUi.isUiStateFallback(state6) ? 0.1F : 0.05F), null, 2);
            byte sizeDp3 = 1;
            item = ComposeGraphics.border((Modifier) item, ComposeUnits.dp((float) sizeDp3), RouteEditorOverlayUi.isUiStateFallback(state6) ? val : (flag ? ComposeGraphics.colorWithAlpha(RouteEditorOverlayUi.TIMESTAMP, 0.6F) : ComposeGraphics.colorTransparent()), roundedCornerShape);
            Object modifier2;
            if (callback == null) {
                composer2.startReplaceGroup(-1628168067);
                composer2.endReplaceGroup();
                modifier2 = Modifier.Companion;
            } else {
                composer2.startReplaceGroup(-1628167249);
                modifier2 = Modifier.Companion;
                int index2 = ComposeUiReflectBridge.PointerEventType$Companion_getScroll_7fucELk(PointerEventType.Companion);
                Object item3 = null;
                boolean matched3 = (index & 29360128) == 8388608;
                Object cachedValue3 = composer2.rememberedValue();
                Object item4;
                if (!matched3 && cachedValue3 != Composer.Companion.getEmpty()) {
                    item4 = cachedValue3;
                } else {
                    Object item5 = null;
                    int index3 = index2;
                    Modifier modifier3 = ((Modifier) modifier2);
                    Modifier modifier4 = ((androidx.compose.ui.Modifier)(item));
                    final kotlin.jvm.functions.Function1 captured1 = callback;
                    Function2 block = (awaitPointerEventScope, pointerEvent) -> RouteEditorOverlayUi.resolveTransformCallback(captured1, (androidx.compose.ui.input.pointer.AwaitPointerEventScope) awaitPointerEventScope, (androidx.compose.ui.input.pointer.PointerEvent) pointerEvent);
                    item = modifier4;
                    modifier2 = modifier3;
                    index2 = index3;
                    item3 = item5;
                    composer2.updateRememberedValue(block);
                    item4 = block;
                }
                item2 = ComposeUiReflectBridge.SuspendingPointerInputFilter_skikoKt_onPointerEvent_88W8MhQ$default(((Modifier) modifier2), index2, (PointerEventPass) item3, (Function2) item4, 2, null);
                composer2.endReplaceGroup();
                modifier2 = item2;
            }
            item = ((Modifier) item).then(((Modifier) modifier2));
            byte sizeDp4 = 7;
            item2 = ComposeLayout.paddingHVDefault(((androidx.compose.ui.Modifier)(item)), ComposeUnits.dp((float) sizeDp4), 0.0F, 2);
            Horizontal horizontal = horizontalOrVertical;
            short mask = 432;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, (Modifier) item2);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            Modifier modifier6 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            Alignment centerStart = Alignment.Companion.getCenterStart();
            byte sizeDp5 = 48;
            boolean matched4 = false;
            MeasurePolicy measurePolicy2 = BoxKt.maybeCachedBoxMeasurePolicy(centerStart, matched4);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier6);
            if (RouteEditorOverlayUi.resolveTextAlt(state2).length() == 0) {
                composer2.startReplaceGroup(757102857);
                RouteEditorOverlayUi.renderSection(str3, ComposeTextUnitReflectBridge.TextStyle_getFontSize_XSAIIZE(textStyle), ThemeColors.INSTANCE.hudTextMuted(composer2, 6), textStyle, null, composer2, 14 & index >> 6 | 7168 & index >> 6, 16);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1995423203);
                composer2.endReplaceGroup();
            }
            String text = RouteEditorOverlayUi.resolveTextAlt(state2);
            TextStyle textStyle2 = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(textStyle, ThemeColors.INSTANCE.hudTextPrimary(composer2, 6), 0L, null, null, null, null, null, 0L, null, null, null, 0L, null, null, null, 0, 0, ComposeTextUnitReflectBridge.TextUnit$Companion_getUnspecified_XSAIIZE(TextUnit.Companion), null, null, null, 0, 0, null, 16646142, null);
            SolidColor solidColor = KotlinReflectBridge.newSynthetic(SolidColor.class, "(JLkotlin/jvm/internal/DefaultConstructorMarker;)V", val, null);
            item = ComposeUiReflectBridge.OffsetKt_offset_VpY3zN4$default(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), 0.0F, RouteEditorOverlayUi.rememberUiValue(ComposeTextUnitReflectBridge.TextStyle_getFontSize_XSAIIZE(textStyle), composer2, 0), 1, null).then(focusRequester == null ? Modifier.Companion : FocusRequesterModifierKt.focusRequester(Modifier.Companion, focusRequester));
            boolean matched5 = composer2.changed(state2) | composer2.changed(state4) | (index & 1879048192) == 536870912 | (index & 14) == 4 | (index & 234881024) == 67108864;
            Object cachedValue4 = composer2.rememberedValue();
            if (!matched5 && cachedValue4 != Composer.Companion.getEmpty()) {
                modifier2 = cachedValue4;
            } else {
                Modifier modifier8 = ((androidx.compose.ui.Modifier)(item));
                final kotlin.jvm.functions.Function0 captured2 = action;
                Function1 callback3 = focusState -> RouteEditorOverlayUi.resolveActionCallback(captured2, state6, callback2, str2, state2, state4, (androidx.compose.ui.focus.FocusState) focusState);
                item = modifier8;
                Object callback4 = callback3;
                composer2.updateRememberedValue(callback4);
                modifier2 = ((callback4));
            }
            item = FocusChangedModifierKt.onFocusChanged(((androidx.compose.ui.Modifier)(item)), (Function1) modifier2);
            matched5 = composer2.changed(state2) | composer2.changed(state4) | (index & 1879048192) == 536870912 | (index & 14) == 4;
            cachedValue4 = composer2.rememberedValue();
            if (!matched5 && cachedValue4 != Composer.Companion.getEmpty()) {
                modifier2 = cachedValue4;
            } else {
                Modifier modifier9 = ((androidx.compose.ui.Modifier)(item));
                Function1 actionEntry = new RouteEditorOverlayUi.ActionEntry(callback2, str2, state2, state4);
                item = modifier9;
                Object callback5 = actionEntry;
                composer2.updateRememberedValue(callback5);
                modifier2 = ((callback5));
            }
            Modifier modifier10 = KeyInputModifierKt.onPreviewKeyEvent(((androidx.compose.ui.Modifier)(item)), (Function1) modifier2);
            String text2 = text;
            matched5 = composer2.changed(state2);
            cachedValue4 = composer2.rememberedValue();
            if (!matched5 && cachedValue4 != Composer.Companion.getEmpty()) {
                modifier2 = cachedValue4;
            } else {
                Function1 callback6 = str -> RouteEditorOverlayUi.resolveUiState(state2, (java.lang.String) str);
                text2 = text;
                Object callback7 = callback6;
                composer2.updateRememberedValue(callback7);
                modifier2 = ((callback7));
            }
            BasicTextFieldKt.BasicTextField(text2, (Function1) modifier2, modifier10, false, false, textStyle2, null, null, true, 0, 0, null, null, null, solidColor, null, composer2, 100663296, 0, 48856);
            composer2.endNode();
            if (str4 != null) {
                composer2.startReplaceGroup(1411055880);
                RouteEditorOverlayUi.renderSection(str4, TextUnitKt.getSp(10.5), ThemeColors.INSTANCE.hudTextMuted(composer2, 6), null, null, composer2, 48 | 14 & index >> 12, 24);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(793104489);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured3 = modifier;
            final java.lang.String captured4 = str3;
            final boolean captured5 = flag;
            final java.lang.String captured6 = str4;
            final androidx.compose.ui.text.TextStyle captured7 = textStyle;
            final androidx.compose.ui.focus.FocusRequester captured8 = focusRequester;
            final kotlin.jvm.functions.Function1 captured9 = callback;
            final kotlin.jvm.functions.Function0 captured10 = action;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RouteEditorOverlayUi.renderContent(str2, captured3, captured4, captured5, captured6, captured7, captured8, captured9, captured10, callback2, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSection(RouteDraft routeDraft, boolean flag, Composer composer2, int idx) {
        String str = null;
        composer2 = composer2.startRestartGroup(-1018024201);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(routeDraft) : composer2.changedInstance(routeDraft)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(flag) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            byte sizeDp = 0;
            Object obj = composer2.rememberedValue();
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                MutableState state = ComposeStateUtils.mutableStateOf(false);
                composer2.updateRememberedValue(state);
                item = state;
            } else {
                item = obj;
            }
            MutableState state2 = (MutableState) item;
            sizeDp = 0;
            Object cachedValue = composer2.rememberedValue();
            byte sizeDp2 = 0;
            if (cachedValue == Composer.Companion.getEmpty()) {
                MutableState state3 = ComposeStateUtils.mutableStateOf(false);
                composer2.updateRememberedValue(state3);
                item = state3;
            } else {
                item = cachedValue;
            }
            MutableState state4 = (MutableState) item;
            sizeDp = 6;
            androidx.compose.foundation.layout.Arrangement.Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            sizeDp2 = 48;
            Modifier Companion = Modifier.Companion;
            obj = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(vertical, (androidx.compose.ui.Alignment.Horizontal) obj, composer2, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, Companion);
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp3 = 6;
            Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp3));
            short mask = 432;
            Modifier Companion2 = Modifier.Companion;
            MeasurePolicy measurePolicy2 = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, Companion2);
            RowScope rowScope2 = RowScopeInstance.INSTANCE;
            RouteEditorOverlayUi.renderSectionAlt(routeDraft.getName(), ComposeLayout.rowWeight(rowScope2, Modifier.Companion, 1.0F, false, 2), composer2, 0);
            item = routeDraft.getType().name();
            boolean isUiStatePrimary = RouteEditorOverlayUi.isUiStatePrimary(state4);
            long sp = TextUnitKt.getSp(10.5);
            long color = ThemeColors.INSTANCE.hudTextSecondary(composer2, 6);
            Object cachedValue2 = composer2.rememberedValue();
            short mask2 = 0;
            Object item2;
            if (cachedValue2 == Composer.Companion.getEmpty()) {
                long val = color;
                long val2 = sp;
                boolean matched = isUiStatePrimary;
                String text2 = (String) item;
                Function0 action = () -> RouteEditorOverlayUi.resolveUiState(state4);
                item = text2;
                isUiStatePrimary = matched;
                sp = val2;
                color = val;
                composer2.updateRememberedValue(action);
                item2 = action;
            } else {
                item2 = cachedValue2;
            }
            RouteEditorOverlayUi.renderSectionAlt((String) item, isUiStatePrimary, sp, color, (Function0) item2, composer2, 24960);
            Vertical centerVertically2 = Alignment.Companion.getCenterVertically();
            mask2 = 384;
            Modifier Companion3 = Modifier.Companion;
            Horizontal start = Arrangement.INSTANCE.getStart();
            MeasurePolicy measurePolicy3 = RowKt.rowMeasurePolicy(start, centerVertically2, composer2, 14 & mask2 >> 3 | 112 & mask2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy3, Companion3);
            label133: {
                item = "rotate-ccw";
                String text = RouteEditorFeature.INSTANCE.getText();
                if (text != null) {
                    String text3 = text;
                    String text4 = "rotate-ccw";
                    str = "Undo: " + text3 + " (Ctrl+Z)";
                    item = text4;
                    if (str != null) {
                        break label133;
                    }
                }
                str = "Nothing to undo";
            }
            Object item3 = null;
            boolean matched2 = RouteEditorFeature.INSTANCE.getText() != null;
            boolean matched3 = false;
            boolean matched4 = false;
            Object cachedValue3 = composer2.rememberedValue();
            Object item4;
            if (cachedValue3 == Composer.Companion.getEmpty()) {
                boolean matched5 = false;
                boolean matched6 = false;
                boolean matched7 = matched2;
                Object item5 = null;
                String text5 = str;
                String text6 = (String) item;
                KFunction undoRef = new RouteEditorOverlayUi.UndoRef(RouteEditorFeature.INSTANCE);
                item = text6;
                str = text5;
                item3 = item5;
                matched2 = matched7;
                matched3 = matched6;
                matched4 = matched5;
                composer2.updateRememberedValue(undoRef);
                item4 = undoRef;
            } else {
                item4 = cachedValue3;
            }
            RouteEditorOverlayUi.renderSection((String) item, str, (Modifier) item3, matched2, matched3, matched4, (Function0) item4, composer2, 6, 52);
            item = "keyboard";
            String text7 = RouteEditorFeature.INSTANCE.getShowShortcuts() ? "Hide the shortcuts" : "Show the shortcuts";
            Object item6 = null;
            boolean matched8 = false;
            boolean matched9 = false;
            matched4 = RouteEditorFeature.INSTANCE.getShowShortcuts();
            boolean matched10 = false;
            Object cachedValue4 = composer2.rememberedValue();
            if (cachedValue4 == Composer.Companion.getEmpty()) {
                boolean matched11 = matched4;
                boolean matched12 = false;
                boolean matched13 = false;
                Object item7 = null;
                String text8 = text7;
                String text9 = "keyboard";
                Function0 action2 = RouteEditorOverlayUi::resolveTarget;
                item = text9;
                text7 = text8;
                item6 = item7;
                matched8 = matched13;
                matched9 = matched12;
                matched4 = matched11;
                composer2.updateRememberedValue(action2);
                item4 = action2;
            } else {
                item4 = cachedValue4;
            }
            RouteEditorOverlayUi.renderSection((String) item, text7, (Modifier) item6, matched8, matched9, matched4, (Function0) item4, composer2, 1572870, 28);
            if (RouteEditorOverlayUi.isUiState(state2) && flag) {
                composer2.startReplaceGroup(-1203515964);
                item = "Discard?";
                Modifier Companion4 = Modifier.Companion;
                byte sizeDp4 = 24;
                matched10 = false;
                Modifier modifier5 = ComposeLayout.height(Companion4, ComposeUnits.dp((float) sizeDp4));
                Object item8 = null;
                boolean matched14 = false;
                boolean matched15 = true;
                matched4 = matched10 = false;
                Object cachedValue5 = composer2.rememberedValue();
                if (cachedValue5 == Composer.Companion.getEmpty()) {
                    boolean matched16 = false;
                    boolean matched17 = true;
                    boolean matched18 = false;
                    Object item9 = null;
                    Modifier modifier6 = modifier5;
                    String text10 = "Discard?";
                    Function0 action3 = () -> RouteEditorOverlayUi.resolveUiStatePrimary(state2);
                    item = text10;
                    modifier5 = modifier6;
                    item8 = item9;
                    matched14 = matched18;
                    matched15 = matched17;
                    matched4 = matched16;
                    composer2.updateRememberedValue(action3);
                    item4 = action3;
                } else {
                    item4 = cachedValue5;
                }
                RouteEditorOverlayUi.renderSectionAlt((String) item, modifier5, (String) item8, matched14, matched15, matched4, (Function0) item4, composer2, 1597494, 44);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1203509646);
                item = "x";
                String text11 = flag ? "Close without saving" : "Close the editor";
                Object item10 = null;
                boolean matched19 = false;
                boolean matched20 = false;
                matched4 = false;
                matched10 = (index & 112) == 32;
                Object cachedValue6 = composer2.rememberedValue();
                if (!matched10 && cachedValue6 != Composer.Companion.getEmpty()) {
                    item4 = cachedValue6;
                } else {
                    boolean matched21 = false;
                    boolean matched22 = false;
                    boolean matched23 = false;
                    Object item11 = null;
                    String text12 = text11;
                    String text13 = "x";
                    Function0 action4 = () -> RouteEditorOverlayUi.resolveEnabled(flag, state2);
                    item = text13;
                    text11 = text12;
                    item10 = item11;
                    matched19 = matched23;
                    matched20 = matched22;
                    matched4 = matched21;
                    composer2.updateRememberedValue(action4);
                    item4 = action4;
                }
                RouteEditorOverlayUi.renderSection((String) item, text11, (Modifier) item10, matched19, matched20, matched4, (Function0) item4, composer2, 6, 60);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
            composer2.endNode();
            if (RouteEditorOverlayUi.isUiStatePrimary(state4)) {
                composer2.startReplaceGroup(2135137276);
                RouteEditorOverlayUi.renderSectionSecondary(RouteBuilderCommand.PrimaryMode.getEntries(), 3, ComposableLambdaKt.rememberComposableLambda(908074865, true, ((kotlin.jvm.functions.Function5) (rowScope, primaryMode, modifier, composer, number) -> RouteEditorOverlayUi.renderContent(routeDraft, state4, (androidx.compose.foundation.layout.RowScope) rowScope, (RouteBuilderCommand.PrimaryMode) primaryMode, (androidx.compose.ui.Modifier) modifier, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 432);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1764975797);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RouteEditorOverlayUi.renderContent(routeDraft, flag, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSectionAlt(String str, Modifier modifier, String str2, boolean flag, boolean flag2, boolean flag3, Function0 action, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-1855379903);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((defaultFlags & 2) != 0) {
            index |= 48;
        } else if ((idx & 48) == 0) {
            index |= composer2.changed(modifier) ? 32 : 16;
        }
        if ((defaultFlags & 4) != 0) {
            index |= 384;
        } else if ((idx & 384) == 0) {
            index |= composer2.changed(str2) ? 256 : 128;
        }
        if ((defaultFlags & 8) != 0) {
            index |= 3072;
        } else if ((idx & 3072) == 0) {
            index |= composer2.changed(flag) ? 2048 : 1024;
        }
        if ((defaultFlags & 16) != 0) {
            index |= 24576;
        } else if ((idx & 24576) == 0) {
            index |= composer2.changed(flag2) ? 16384 : 8192;
        }
        if ((defaultFlags & 32) != 0) {
            index |= 196608;
        } else if ((idx & 196608) == 0) {
            index |= composer2.changed(flag3) ? 131072 : 65536;
        }
        if ((idx & 1572864) == 0) {
            index |= composer2.changedInstance(action) ? 1048576 : 524288;
        }
        if (composer2.shouldExecute((index & 599187) != 599186, index & 1)) {
            if ((defaultFlags & 2) != 0) {
                modifier = Modifier.Companion;
            }
            if ((defaultFlags & 4) != 0) {
                str2 = null;
            }
            if ((defaultFlags & 8) != 0) {
                flag = false;
            }
            if ((defaultFlags & 16) != 0) {
                flag2 = false;
            }
            if ((defaultFlags & 32) != 0) {
                flag3 = true;
            }
            boolean matched = false;
            Object remembered = ComposeStateUtils.remember(composer2, () -> InteractionSourceKt.MutableInteractionSource());
            MutableInteractionSource mutableInteractionSource2 = (MutableInteractionSource) remembered;
            androidx.compose.runtime.State state = HoverInteractionKt.collectIsHoveredAsState(mutableInteractionSource2, composer2, 6);
            matched = RouteEditorOverlayUi.isStateHolderSecondary(state) && flag3;
            long val;
            if (flag2) {
                composer2.startReplaceGroup(-608644889);
                long color = ThemeColors.INSTANCE.error(composer2, 6);
                composer2.endReplaceGroup();
                val = color;
            } else if (flag) {
                composer2.startReplaceGroup(-608643576);
                CompositionLocal composition_local = MacroHudComponents.getCOMPOSITION_LOCAL();
                Object item = composer2.consume(composition_local);
                long val2 = ComposeGraphics.colorUnbox((Color) item);
                composer2.endReplaceGroup();
                val = val2;
            } else {
                composer2.startReplaceGroup(-608642417);
                long color2 = ThemeColors.INSTANCE.hudTextPrimary(composer2, 6);
                composer2.endReplaceGroup();
                val = color2;
            }
            long val3 = val;
            byte sizeDp = 6;
            RoundedCornerShape roundedCornerShape = ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp));
            long val4;
            if (!flag && !flag2) {
                composer2.startReplaceGroup(-608634676);
                long color3 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), matched ? 0.12F : 0.06F);
                composer2.endReplaceGroup();
                val4 = color3;
            } else {
                composer2.startReplaceGroup(-608637302);
                composer2.endReplaceGroup();
                val4 = ComposeGraphics.colorWithAlpha(val3, matched ? 0.3F : 0.2F);
            }
            androidx.compose.runtime.State state2 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val4, null, null, null, composer2, 0, 14);
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp2 = 5;
            byte sizeDp3 = 0;
            Horizontal horizontal = ComposeUiReflectBridge.Arrangement_spacedBy_D5KLDUw_2(Arrangement.INSTANCE, ComposeUnits.dp((float) sizeDp2), Alignment.Companion.getCenterHorizontally());
            remembered = ComposeGraphics.backgroundDefault(ClipKt.clip(AlphaKt.alpha(ComposeLayout.height(modifier, RouteEditorOverlayUi.FALLBACK_FACTOR), flag3 ? 1.0F : 0.4F), roundedCornerShape), RouteEditorOverlayUi.resolveTimestampPrimary(state2), null, 2);
            sizeDp3 = 1;
            float dpSize = ComposeUnits.dp((float) sizeDp3);
            long val5;
            if (!flag && !flag2) {
                composer2.startReplaceGroup(-608619245);
                long color4 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.1F);
                composer2.endReplaceGroup();
                val5 = color4;
            } else {
                composer2.startReplaceGroup(-608620653);
                composer2.endReplaceGroup();
                val5 = ComposeGraphics.colorWithAlpha(val3, 0.6F);
            }
            remembered = ComposeInteraction.pointerHoverIcon(ComposeInteraction.clickable(ComposeGraphics.border((Modifier) remembered, dpSize, val5, roundedCornerShape), mutableInteractionSource2, null, flag3, null, null, action, 24), flag3 ? PointerIcon.Companion.getHand() : PointerIcon.Companion.getDefault(), false, 2);
            sizeDp3 = 8;
            Modifier modifier2 = ComposeLayout.paddingHVDefault((Modifier) remembered, ComposeUnits.dp((float) sizeDp3), 0.0F, 2);
            short mask = 432;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            if (str2 != null) {
                composer2.startReplaceGroup(-1697603469);
                Painter painter = ComposeImageResources.rememberIconPainter(str2, composer2, 14 & index >> 6);
                remembered = Modifier.Companion;
                byte sizeDp4 = 12;
                Modifier modifier4 = ComposeLayout.size((Modifier) remembered, ComposeUnits.dp((float) sizeDp4));
                ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, null, modifier4, val3, composer2, 432 | Painter.$stable, 0);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1697524667);
                composer2.endReplaceGroup();
            }
            if (str != null) {
                composer2.startReplaceGroup(1330715759);
                RouteEditorOverlayUi.renderSection(str, TextUnitKt.getSp(11.5), val3, NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), null, composer2, 48 | 14 & index, 16);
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
            final androidx.compose.ui.Modifier captured25 = modifier;
            final java.lang.String captured26 = str2;
            final boolean captured27 = flag;
            final boolean captured28 = flag2;
            final boolean captured29 = flag3;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RouteEditorOverlayUi.renderContentAlt(str, captured25, captured26, captured27, captured28, captured29, action, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSectionAlt(String str, Modifier modifier, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(897925098);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(modifier) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            Object obj = composer2.rememberedValue();
            boolean matched = false;
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                MutableState state = ComposeStateUtils.mutableStateOf(false);
                composer2.updateRememberedValue(state);
                item = state;
            } else {
                item = (ScopeUpdateScope) obj;
            }
            MutableState state2 = (MutableState) item;
            if (RouteEditorOverlayUi.isUiStateSecondary(state2)) {
                composer2.startReplaceGroup(1030403713);
                item = ComposeStateUtils.remember(composer2, () -> new FocusRequester());
                FocusRequester focusRequester2 = (FocusRequester) item;
                item = str;
                Object modifier2 = modifier;
                Object item2 = null;
                boolean matched2 = false;
                Object item3 = null;
                TextStyle textStyle = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), 0L, TextUnitKt.getSp(13), null, null, null, null, null, 0L, null, null, null, 0L, null, null, null, 0, 0, 0L, null, null, null, 0, 0, null, 16777213, null);
                FocusRequester focusRequester3 = focusRequester2;
                Object item4 = null;
                Object cachedValue = composer2.rememberedValue();
                Object item5;
                if (cachedValue == Composer.Companion.getEmpty()) {
                    Object item6 = null;
                    TextStyle textStyle2 = textStyle;
                    Object item7 = null;
                    boolean matched3 = false;
                    Object item8 = null;
                    Function0 action = () -> RouteEditorOverlayUi.resolveUiStateSecondary(state2);
                    item = str;
                    modifier2 = modifier;
                    item2 = item8;
                    matched2 = matched3;
                    item3 = item7;
                    textStyle = textStyle2;
                    focusRequester3 = focusRequester2;
                    item4 = item6;
                    composer2.updateRememberedValue(action);
                    item5 = action;
                } else {
                    item5 = cachedValue;
                }
                item5 = (Function0) item5;
                matched = false;
                Object remembered = ComposeStateUtils.remember(composer2, () -> new RouteEditorOverlayUi.RenameRef(RouteEditorFeature.INSTANCE));
                RouteEditorOverlayUi.renderSection((String) item, ((Modifier) modifier2), (String) item2, matched2, (String) item3, textStyle, focusRequester3, (Function1) item4, (Function0) item5, (Function1) remembered, composer2, 102236160 | 14 & index | 112 & index, 156);
                item = Unit.INSTANCE;
                Object cachedValue2 = composer2.rememberedValue();
                if (cachedValue2 == Composer.Companion.getEmpty()) {
                    Unit unit = (Unit) item;
                    Function2 asyncTask = new RouteEditorOverlayUi.AsyncTask(focusRequester2, null);
                    item = unit;
                    Object block = asyncTask;
                    composer2.updateRememberedValue(block);
                    modifier2 = ((block));
                } else {
                    modifier2 = cachedValue2;
                }
                EffectsKt.LaunchedEffect(item, (Function2) modifier2, composer2, 6);
                composer2.endReplaceGroup();
                item = composer2.endRestartGroup();
                if (item != null) {
                    ((androidx.compose.runtime.ScopeUpdateScope)item).updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RouteEditorOverlayUi.renderContentAlt(str, modifier, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
                }
                return;
            }
            composer2.startReplaceGroup(1030794840);
            composer2.endReplaceGroup();
            Alignment centerStart = Alignment.Companion.getCenterStart();
            Modifier modifier4 = RouteEditorOverlayUi.resolveModifier(ComposeLayout.height(modifier, RouteEditorOverlayUi.ALTERNATE_FACTOR));
            byte sizeDp = 0;
            Object cachedValue3 = composer2.rememberedValue();
            if (cachedValue3 == Composer.Companion.getEmpty()) {
                MutableInteractionSource mutableInteractionSource = InteractionSourceKt.MutableInteractionSource();
                composer2.updateRememberedValue(mutableInteractionSource);
                item = mutableInteractionSource;
            } else {
                item = (ScopeUpdateScope) cachedValue3;
            }
            obj = (MutableInteractionSource) item;
            Modifier modifier5 = modifier4;
            MutableInteractionSource mutableInteractionSource2 = (MutableInteractionSource) obj;
            Object item9 = null;
            boolean matched4 = false;
            Object item10 = null;
            Object item11 = null;
            sizeDp = 0;
            cachedValue3 = composer2.rememberedValue();
            Object item12;
            if (cachedValue3 == Composer.Companion.getEmpty()) {
                Object item13 = null;
                Object item14 = null;
                boolean matched5 = false;
                Object item15 = null;
                Function0 action3 = () -> RouteEditorOverlayUi.resolveUiStateAlternate(state2);
                modifier5 = modifier4;
                mutableInteractionSource2 = (MutableInteractionSource) obj;
                item9 = item15;
                matched4 = matched5;
                item10 = item14;
                item11 = item13;
                composer2.updateRememberedValue(action3);
                item12 = action3;
            } else {
                item12 = cachedValue3;
            }
            Modifier modifier6 = ComposeInteraction.clickable(modifier5, mutableInteractionSource2, (Indication) item9, matched4, (String) item10, (Role) item11, (Function0) item12, 28);
            sizeDp = 48;
            matched = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(centerStart, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier6);
            long sp = TextUnitKt.getSp(13);
            CompositionLocal composition_local = MacroHudComponents.getCOMPOSITION_LOCAL();
            Object item16 = composer2.consume(composition_local);
            RouteEditorOverlayUi.renderSection(str, sp, ComposeGraphics.colorUnbox((Color) item16), NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), null, composer2, 48 | 14 & index, 16);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RouteEditorOverlayUi.renderContentPrimary(str, modifier, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSectionAlt(String str, boolean flag, long longVal, Modifier modifier, Function0 action, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(1541675507);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(flag) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= (defaultFlags & 4) == 0 && composer2.changed(longVal) ? 256 : 128;
        }
        if ((defaultFlags & 8) != 0) {
            index |= 3072;
        } else if ((idx & 3072) == 0) {
            index |= composer2.changed(modifier) ? 2048 : 1024;
        }
        if ((idx & 24576) == 0) {
            index |= composer2.changedInstance(action) ? 16384 : 8192;
        }
        if (composer2.shouldExecute((index & 9363) != 9362, index & 1)) {
            composer2.startDefaults();
            if ((idx & 1) != 0 && !composer2.getDefaultsInvalid()) {
                composer2.skipToGroupEnd();
                if ((defaultFlags & 4) != 0) {
                    index &= -897;
                }
            } else {
                if ((defaultFlags & 4) != 0) {
                    CompositionLocal composition_local = MacroHudComponents.getCOMPOSITION_LOCAL();
                    Object obj = composer2.consume(composition_local);
                    longVal = ComposeGraphics.colorUnbox((Color) obj);
                    index &= -897;
                }
                if ((defaultFlags & 8) != 0) {
                    modifier = Modifier.Companion;
                }
            }
            composer2.endDefaults();
            byte sizeDp = 0;
            Object cachedValue = composer2.rememberedValue();
            Object item;
            if (cachedValue == Composer.Companion.getEmpty()) {
                MutableInteractionSource mutableInteractionSource = InteractionSourceKt.MutableInteractionSource();
                composer2.updateRememberedValue(mutableInteractionSource);
                item = mutableInteractionSource;
            } else {
                item = cachedValue;
            }
            MutableInteractionSource mutableInteractionSource2 = (MutableInteractionSource) item;
            androidx.compose.runtime.State state = HoverInteractionKt.collectIsHoveredAsState(mutableInteractionSource2, composer2, 6);
            sizeDp = 6;
            RoundedCornerShape roundedCornerShape = ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp));
            long val;
            if (flag) {
                composer2.startReplaceGroup(-213541434);
                composer2.endReplaceGroup();
                val = ComposeGraphics.colorWithAlpha(longVal, 0.22F);
            } else if (RouteEditorOverlayUi.isStateHolderPrimary(state)) {
                composer2.startReplaceGroup(-213539355);
                long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.1F);
                composer2.endReplaceGroup();
                val = color;
            } else {
                composer2.startReplaceGroup(-213537466);
                long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.04F);
                composer2.endReplaceGroup();
                val = color2;
            }
            androidx.compose.runtime.State state2 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val, null, null, null, composer2, 0, 14);
            cachedValue = Alignment.Companion.getCenter();
            item = ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.height(modifier, RouteEditorOverlayUi.SECONDARY_FACTOR), roundedCornerShape), RouteEditorOverlayUi.resolveTimestamp(state2), null, 2);
            byte sizeDp2 = 1;
            item = ComposeInteraction.pointerHoverIcon(ComposeInteraction.clickable(ComposeGraphics.border((Modifier) item, ComposeUnits.dp((float) sizeDp2), flag ? longVal : ComposeGraphics.colorTransparent(), roundedCornerShape), mutableInteractionSource2, null, false, null, null, action, 28), PointerIcon.Companion.getHand(), false, 2);
            sizeDp2 = 3;
            Modifier modifier2 = ComposeLayout.paddingHVDefault((Modifier) item, ComposeUnits.dp((float) sizeDp2), 0.0F, 2);
            byte sizeDp3 = 48;
            boolean matched = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy((Alignment) cachedValue, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            long sp = TextUnitKt.getSp(10.5);
            long val2;
            if (flag) {
                composer2.startReplaceGroup(-1182787726);
                composer2.endReplaceGroup();
                val2 = longVal;
            } else {
                composer2.startReplaceGroup(-1182786979);
                long color3 = ThemeColors.INSTANCE.hudTextSecondary(composer2, 6);
                composer2.endReplaceGroup();
                val2 = color3;
            }
            RouteEditorOverlayUi.renderSection(str, sp, val2, NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), null, composer2, 48 | 14 & index, 16);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final long captured23 = longVal;
            final androidx.compose.ui.Modifier captured24 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RouteEditorOverlayUi.renderContentEntry(str, flag, captured23, captured24, action, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static Unit renderContent(RouteDraft routeDraft, RowScope rowScope, Composer composer, int idx) {
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer.changed(rowScope) ? 4 : 2);
        }
        if (composer.shouldExecute((index & 19) != 18, index & 1)) {
            String str;
            label51: {
                SkyBlockProfileTracker.Stage island = routeDraft.getIsland();
                if (island != null) {
                    str = island.getSecondaryText();
                    if (str != null) {
                        break label51;
                    }
                }
                str = "Not set";
            }
            long sp = TextUnitKt.getSp(11);
            long val;
            if (routeDraft.getType() == RouteBuilderCommand.PrimaryMode.Island && routeDraft.getIsland() == null) {
                composer.startReplaceGroup(-350279551);
                composer.endReplaceGroup();
                val = RouteEditorOverlayUi.TIMESTAMP;
            } else {
                composer.startReplaceGroup(-350278744);
                long color = ThemeColors.INSTANCE.hudTextPrimary(composer, 6);
                composer.endReplaceGroup();
                val = color;
            }
            RouteEditorOverlayUi.renderSection(str, sp, val, NebulaTypography.INSTANCE.getBODY_STYLE(), ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), composer, 48, 0);
            str = "earth";
            String text = "Use the island you're on";
            Object obj = null;
            boolean flag = false;
            boolean matched = false;
            boolean matched2;
            boolean matched3 = matched2 = false;
            Object cachedValue = composer.rememberedValue();
            Object item;
            if (cachedValue == Composer.Companion.getEmpty()) {
                boolean matched4 = false;
                boolean matched5 = false;
                boolean matched6 = false;
                Object item2 = null;
                String text2 = "Use the island you're on";
                String text3 = "earth";
                Function0 action = RouteEditorOverlayUi::resolveTargetPrimary;
                str = text3;
                text = text2;
                obj = item2;
                flag = matched6;
                matched = matched5;
                matched3 = matched4;
                composer.updateRememberedValue(action);
                item = action;
            } else {
                item = cachedValue;
            }
            RouteEditorOverlayUi.renderSection(str, text, (Modifier) obj, flag, matched, matched3, (Function0) item, composer, 1572918, 60);
            if (routeDraft.getType() == RouteBuilderCommand.PrimaryMode.Warp && routeDraft.getIsland() != null) {
                composer.startReplaceGroup(-350268907);
                str = "x";
                String text4 = "No island";
                Object item3 = null;
                flag = false;
                matched = false;
                matched3 = matched2 = false;
                cachedValue = composer.rememberedValue();
                if (cachedValue == Composer.Companion.getEmpty()) {
                    boolean matched7 = false;
                    boolean matched8 = false;
                    boolean matched9 = false;
                    Object item4 = null;
                    String text5 = "No island";
                    String text6 = "x";
                    Function0 action2 = RouteEditorOverlayUi::resolveTargetSecondary;
                    str = text6;
                    text4 = text5;
                    item3 = item4;
                    flag = matched9;
                    matched = matched8;
                    matched3 = matched7;
                    composer.updateRememberedValue(action2);
                    item = action2;
                } else {
                    item = cachedValue;
                }
                RouteEditorOverlayUi.renderSection(str, text4, (Modifier) item3, flag, matched, matched3, (Function0) item, composer, 1572918, 60);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(2026622472);
                composer.endReplaceGroup();
            }
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static void renderSectionPrimary(RouteDraft routeDraft, int idx, Map map, Composer composer2, int changed) {
        composer2 = composer2.startRestartGroup(1791987164);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (((changed & 8) == 0 ? composer2.changed(routeDraft) : composer2.changedInstance(routeDraft)) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= composer2.changed(idx) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            index |= ((changed & 512) == 0 ? composer2.changed(map) : composer2.changedInstance(map)) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            LazyListState lazyListState = LazyListStateKt.rememberLazyListState(0, 0, composer2, 0, 3);
            Integer intVal = idx;
            short mask = ((composer2.changed(lazyListState) | (index & 112) == 32) ? (short) 1 : (short) 0);
            boolean flag = false;
            Object obj = composer2.rememberedValue();
            Object item;
            if (((mask) == 0) && obj != Composer.Companion.getEmpty()) {
                item = obj;
            } else {
                Integer intVal2 = intVal;
                item = new RouteEditorOverlayUi.AlternateAsyncTask(lazyListState, idx, null);
                intVal = intVal2;
                Function2 block = (Function2) item;
                composer2.updateRememberedValue(block);
                item = block;
            }
            EffectsKt.LaunchedEffect(intVal, (Function2) item, composer2, 14 & index >> 3);
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            mask = 168;
            flag = false;
            Modifier modifier2 = ComposeLayout.heightIn(modifier, 0.0F, ComposeUnits.dp((float) mask), 1);
            item = lazyListState;
            Object item2 = null;
            boolean matched = false;
            Object item3 = null;
            Object item4 = null;
            Object item5 = null;
            boolean matched2 = false;
            Object item6 = null;
            Object item7 = null;
            flag = ((index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(routeDraft)) | ((index & 896) == 256 || (index & 512) != 0 && composer2.changedInstance(map)) | (index & 112) == 32;
            Object cachedValue = composer2.rememberedValue();
            Object item8;
            if (!flag && cachedValue != Composer.Companion.getEmpty()) {
                item8 = cachedValue;
            } else {
                Object item9 = null;
                Object item10 = null;
                boolean matched3 = false;
                Object item11 = null;
                Object item12 = null;
                Object item13 = null;
                boolean matched4 = false;
                Object item14 = null;
                Modifier modifier3 = modifier2;
                Function1 callback = lazyListScope -> RouteEditorOverlayUi.resolveBuilderSession(routeDraft, map, idx, (androidx.compose.foundation.lazy.LazyListScope) lazyListScope);
                modifier2 = modifier3;
                item = lazyListState;
                item2 = item14;
                matched = matched4;
                item3 = item13;
                item4 = item12;
                item5 = item11;
                matched2 = matched3;
                item6 = item10;
                item7 = item9;
                composer2.updateRememberedValue(callback);
                item8 = callback;
            }
            LazyDslKt.LazyColumn(modifier2, (LazyListState) item, (PaddingValues) item2, matched, (androidx.compose.foundation.layout.Arrangement.Vertical) item3, (androidx.compose.ui.Alignment.Horizontal) item4, (FlingBehavior) item5, matched2, (OverscrollEffect) item6, (LazyLayoutCacheWindow) item7, (Function1) item8, composer2, 6, 0, 1020);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RouteEditorOverlayUi.renderContentSecondary(routeDraft, idx, map, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }
}
