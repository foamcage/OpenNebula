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
final class RouteEditorOverlayUiComponents {
    private RouteEditorOverlayUiComponents() {}

    static void renderSection(int idx, RouteWaypoint routeWaypoint, Boolean boolVal2, Function3 content, Composer composer2, int changed) {
        composer2 = composer2.startRestartGroup(1522019886);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (composer2.changed(idx) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= ((changed & 64) == 0 ? composer2.changed(routeWaypoint) : composer2.changedInstance(routeWaypoint)) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            index |= composer2.changed(boolVal2) ? 256 : 128;
        }
        if ((changed & 3072) == 0) {
            index |= composer2.changedInstance(content) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            byte sizeDp = 4;
            Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            byte sizeDp2 = 48;
            Modifier Companion = Modifier.Companion;
            Vertical top = Alignment.Companion.getTop();
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, top, composer2, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, Companion);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            String str = "Sneak";
            Boolean sneak = routeWaypoint.getSneak();
            Modifier modifier2 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            boolean flag = (index & 14) == 4 | (index & 7168) == 2048 | ((index & 112) == 32 || (index & 64) != 0 && composer2.changedInstance(routeWaypoint)) | (index & 896) == 256;
            Object obj = composer2.rememberedValue();
            Object item;
            if (!flag && obj != Composer.Companion.getEmpty()) {
                item = obj;
            } else {
                Modifier modifier3 = modifier2;
                Boolean boolVal3 = sneak;
                String text = "Sneak";
                Function1 callback = boolVal -> RouteEditorOverlayUi.resolveCount(idx, content, routeWaypoint, boolVal2, (java.lang.Boolean) boolVal);
                str = text;
                sneak = boolVal3;
                modifier2 = modifier3;
                composer2.updateRememberedValue(callback);
                item = callback;
            }
            RouteEditorOverlayUi.renderSectionAlt(str, sneak, modifier2, (Function1) item, composer2, 6);
            str = "Movement";
            sneak = routeWaypoint.getAllowMovement();
            modifier2 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            flag = (index & 14) == 4 | (index & 7168) == 2048 | ((index & 112) == 32 || (index & 64) != 0 && composer2.changedInstance(routeWaypoint)) | (index & 896) == 256;
            obj = composer2.rememberedValue();
            if (!flag && obj != Composer.Companion.getEmpty()) {
                item = obj;
            } else {
                Modifier modifier4 = modifier2;
                Boolean boolVal4 = sneak;
                String text2 = "Movement";
                Function1 callback2 = boolVal -> RouteEditorOverlayUi.resolveCountPrimary(idx, content, routeWaypoint, boolVal2, (java.lang.Boolean) boolVal);
                str = text2;
                sneak = boolVal4;
                modifier2 = modifier4;
                composer2.updateRememberedValue(callback2);
                item = callback2;
            }
            RouteEditorOverlayUi.renderSectionAlt(str, sneak, modifier2, (Function1) item, composer2, 6);
            str = "Jump";
            sneak = boolVal2;
            modifier2 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            flag = (index & 14) == 4 | (index & 7168) == 2048 | ((index & 112) == 32 || (index & 64) != 0 && composer2.changedInstance(routeWaypoint));
            obj = composer2.rememberedValue();
            if (!flag && obj != Composer.Companion.getEmpty()) {
                item = obj;
            } else {
                Modifier modifier5 = modifier2;
                String text3 = "Jump";
                Function1 callback3 = boolVal -> RouteEditorOverlayUi.resolveCountAlt(idx, content, routeWaypoint, (java.lang.Boolean) boolVal);
                str = text3;
                sneak = boolVal2;
                modifier2 = modifier5;
                composer2.updateRememberedValue(callback3);
                item = callback3;
            }
            RouteEditorOverlayUi.renderSectionAlt(str, sneak, modifier2, (Function1) item, composer2, 6 | 112 & index >> 3);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RouteEditorOverlayUi.renderContentAlt(idx, routeWaypoint, boolVal2, content, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static Unit renderContentEntry(RouteWaypoint routeWaypoint, int idx, RowScope rowScope, Composer composer, int changed) {
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (composer.changed(rowScope) ? 4 : 2);
        }
        if (composer.shouldExecute((index & 19) != 18, index & 1)) {
            String itemId = ((ItemPlaceWaypoint) routeWaypoint).getItemId();
            Modifier modifier = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            Object text = "Hold it, press the arrow";
            boolean isBlank = StringsKt.isBlank(((ItemPlaceWaypoint) routeWaypoint).getItemId());
            Object obj = null;
            Object item = null;
            Object item2 = null;
            Object item3 = null;
            Object item4 = null;
            boolean flag = composer.changed(idx) | composer.changedInstance(routeWaypoint);
            Object cachedValue = composer.rememberedValue();
            Object item5;
            if (!flag && cachedValue != Composer.Companion.getEmpty()) {
                item5 = cachedValue;
            } else {
                Object item6 = null;
                Object item7 = null;
                Object item8 = null;
                Object item9 = null;
                Object item10 = null;
                boolean matched = isBlank;
                String text2 = "Hold it, press the arrow";
                Modifier modifier2 = modifier;
                String text3 = itemId;
                Function1 callback = str -> RouteEditorOverlayUi.isCount(idx, routeWaypoint, (java.lang.String) str);
                itemId = text3;
                modifier = modifier2;
                text = text2;
                isBlank = matched;
                obj = item10;
                item = item9;
                item2 = item8;
                item3 = item7;
                item4 = item6;
                composer.updateRememberedValue(callback);
                item5 = callback;
            }
            RouteEditorOverlayUi.renderSection(itemId, modifier, ((String) text), isBlank, (String) obj, (TextStyle) item, (FocusRequester) item2, (Function1) item3, (Function0) item4, (Function1) item5, composer, 384, 496);
            itemId = "download";
            String text4 = "Use the held item";
            text = null;
            isBlank = false;
            boolean matched2 = false;
            boolean matched3 = false;
            flag = composer.changed(idx) | composer.changedInstance(routeWaypoint);
            cachedValue = composer.rememberedValue();
            if (!flag && cachedValue != Composer.Companion.getEmpty()) {
                item2 = cachedValue;
            } else {
                boolean matched4 = false;
                boolean matched5 = false;
                boolean matched6 = false;
                Object item11 = null;
                String text5 = "Use the held item";
                String text6 = "download";
                Function0 action = () -> RouteEditorOverlayUi.resolveCount(idx, routeWaypoint);
                itemId = text6;
                text4 = text5;
                text = item11;
                isBlank = matched6;
                matched2 = matched5;
                matched3 = matched4;
                composer.updateRememberedValue(action);
                item2 = action;
            }
            RouteEditorOverlayUi.renderSection(itemId, text4, ((androidx.compose.ui.Modifier)(text)), isBlank, matched2, matched3, (Function0) item2, composer, 54, 60);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static void renderSectionExtra(RouteDraft routeDraft, boolean flag, int idx, Composer composer2, int changed) {
        composer2 = composer2.startRestartGroup(1741551948);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (((changed & 8) == 0 ? composer2.changed(routeDraft) : composer2.changedInstance(routeDraft)) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= composer2.changed(flag) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            index |= composer2.changed(idx) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            String str = routeDraft.validate();
            boolean isRunning = RouteExecutor.INSTANCE.isRunning();
            if (str != null) {
                composer2.startReplaceGroup(-630681659);
                TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
                long sp = TextUnitKt.getSp(11);
                long val = RouteEditorOverlayUi.TIMESTAMP;
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, val, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style, composer2, 24960, 0, 131050);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-630603818);
                composer2.endReplaceGroup();
            }
            byte sizeDp = 6;
            Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            short mask = 432;
            Modifier Companion = Modifier.Companion;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, Companion);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            String text = flag ? "Save" : "Saved";
            Modifier modifier2 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.6F, false, 2);
            String text2 = "check";
            boolean matched = true;
            boolean matched2 = false;
            boolean matched3 = str == null && flag;
            Object obj = composer2.rememberedValue();
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                boolean matched4 = matched3;
                boolean matched5 = false;
                boolean matched6 = true;
                String text3 = "check";
                Modifier modifier3 = modifier2;
                String text4 = text;
                KFunction saveRef = new RouteEditorOverlayUi.SaveRef(RouteEditorFeature.INSTANCE);
                text = text4;
                modifier2 = modifier3;
                text2 = text3;
                matched = matched6;
                matched2 = matched5;
                matched3 = matched4;
                composer2.updateRememberedValue(saveRef);
                item = saveRef;
            } else {
                item = obj;
            }
            RouteEditorOverlayUi.renderSectionAlt(text, modifier2, text2, matched, matched2, matched3, (Function0) item, composer2, 3456, 16);
            RouteEditorOverlayUi.renderSectionExtra(isRunning ? "Stop the test" : "Run it from the waypoint you stand on", ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), ComposableLambdaKt.rememberComposableLambda(-889775522, true, ((kotlin.jvm.functions.Function2) (composer, number) -> RouteEditorOverlayUi.renderStop(isRunning, routeDraft, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 384, 0);
            RouteEditorOverlayUi.renderSectionExtra("Run it from #" + (RangesKt.coerceAtLeast(idx, 0) + 1), null, ComposableLambdaKt.rememberComposableLambda(-1271655211, true, ((kotlin.jvm.functions.Function2) (composer, number) -> RouteEditorOverlayUi.renderContentState(isRunning, routeDraft, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 384, 2);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RouteEditorOverlayUi.renderContentEntry(routeDraft, flag, idx, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static Unit renderContentSecondary(long longVal, Function1 callback, long longVal2, long longVal3, RowScope rowScope, Composer composer, int idx) {
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer.changed(rowScope) ? 4 : 2);
        }
        if (composer.shouldExecute((index & 19) != 18, index & 1)) {
            String text = String.valueOf(longVal);
            Modifier modifier = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            Object obj = null;
            boolean flag = false;
            String text2 = "ms";
            Object item = null;
            Object item2 = null;
            boolean matched = composer.changed(callback) | composer.changed(longVal) | composer.changed(longVal2) | composer.changed(longVal3);
            Object cachedValue = composer.rememberedValue();
            Object item3;
            if (!matched && cachedValue != Composer.Companion.getEmpty()) {
                item3 = cachedValue;
            } else {
                Object item4 = null;
                Object item5 = null;
                String text3 = "ms";
                boolean matched2 = false;
                Object item6 = null;
                Modifier modifier2 = modifier;
                String text4 = text;
                Function1 callback2 = boolVal -> RouteEditorOverlayUi.resolveTimestamp(longVal, longVal2, longVal3, callback, ((java.lang.Boolean) boolVal).booleanValue());
                text = text4;
                modifier = modifier2;
                obj = item6;
                flag = matched2;
                text2 = text3;
                item = item5;
                item2 = item4;
                composer.updateRememberedValue(callback2);
                item3 = callback2;
            }
            item3 = (Function1) item3;
            Object item7 = null;
            matched = false;
            cachedValue = composer.rememberedValue();
            Object item8;
            if (cachedValue == Composer.Companion.getEmpty()) {
                Object item9 = null;
                Function1 callback3 = (Function1) item3;
                Object item10 = item2;
                Object item11 = item;
                String text5 = text2;
                boolean matched3 = flag;
                Object item12 = obj;
                Modifier modifier3 = modifier;
                String text6 = text;
                Function1 callback4 = str -> RouteEditorOverlayUi.hasTransformCallback(callback, (java.lang.String) str);
                text = text6;
                modifier = modifier3;
                obj = item12;
                flag = matched3;
                text2 = text5;
                item = item11;
                item2 = item10;
                item3 = callback3;
                item7 = item9;
                composer.updateRememberedValue(callback4);
                item8 = callback4;
            } else {
                item8 = cachedValue;
            }
            RouteEditorOverlayUi.renderSection(text, modifier, (String) obj, flag, text2, (TextStyle) item, (FocusRequester) item2, (Function1) item3, (Function0) item7, (Function1) item8, composer, 805330944, 364);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static void renderSectionAlt(String str, boolean flag, long longVal, long longVal2, Function0 action, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1380648125);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(flag) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(longVal) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changed(longVal2) ? 2048 : 1024;
        }
        if ((idx & 24576) == 0) {
            index |= composer2.changedInstance(action) ? 16384 : 8192;
        }
        if (composer2.shouldExecute((index & 9363) != 9362, index & 1)) {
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
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp2 = 4;
            sizeDp = 0;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
            item = ComposeLayout.height(Modifier.Companion, RouteEditorOverlayUi.SECONDARY_FACTOR);
            sizeDp = 5;
            item = ClipKt.clip((Modifier) item, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp)));
            long val;
            if (!flag && !RouteEditorOverlayUi.isStateHolder(state)) {
                composer2.startReplaceGroup(-342028536);
                composer2.endReplaceGroup();
                val = ComposeGraphics.colorTransparent();
            } else {
                composer2.startReplaceGroup(-342029489);
                long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.1F);
                composer2.endReplaceGroup();
                val = color;
            }
            item = ComposeInteraction.pointerHoverIcon(ComposeInteraction.clickable(ComposeGraphics.backgroundDefault((Modifier) item, val, null, 2), mutableInteractionSource2, null, false, null, null, action, 28), PointerIcon.Companion.getHand(), false, 2);
            sizeDp = 5;
            Modifier modifier = ComposeLayout.paddingHVDefault((Modifier) item, ComposeUnits.dp((float) sizeDp), 0.0F, 2);
            Horizontal horizontal = horizontalOrVertical;
            short mask = 432;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            RouteEditorOverlayUi.renderSection(str, longVal, longVal2, NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), null, composer2, 14 & index | 112 & index >> 3 | 896 & index >> 3, 16);
            Painter painter = ComposeImageResources.rememberIconPainter(flag ? "chevron-up" : "chevron-down", composer2, 0);
            long color2 = ThemeColors.INSTANCE.hudTextMuted(composer2, 6);
            item = Modifier.Companion;
            byte sizeDp3 = 9;
            Modifier modifier3 = ComposeLayout.size((Modifier) item, ComposeUnits.dp((float) sizeDp3));
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, null, modifier3, color2, composer2, 432 | Painter.$stable, 0);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RouteEditorOverlayUi.renderContentExtra(str, flag, longVal, longVal2, action, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static Unit renderContentAlt(double doubleVal, String str2, Function1 callback, double doubleVal2, double doubleVal3, double doubleVal4, RowScope rowScope, Composer composer, int idx) {
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer.changed(rowScope) ? 4 : 2);
        }
        if (composer.shouldExecute((index & 19) != 18, index & 1)) {
            String text = String.valueOf(doubleVal);
            Modifier modifier = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            Object obj = null;
            boolean flag = false;
            String text2 = str2;
            Object item = null;
            Object item2 = null;
            boolean matched = composer.changed(callback) | composer.changed(doubleVal2) | composer.changed(doubleVal) | composer.changed(doubleVal3) | composer.changed(doubleVal4);
            Object cachedValue = composer.rememberedValue();
            Object item3;
            if (!matched && cachedValue != Composer.Companion.getEmpty()) {
                item3 = cachedValue;
            } else {
                Object item4 = null;
                Object item5 = null;
                boolean matched2 = false;
                Object item6 = null;
                Modifier modifier2 = modifier;
                String text3 = text;
                Function1 callback2 = boolVal -> RouteEditorOverlayUi.resolveDistance(doubleVal, doubleVal3, doubleVal4, callback, doubleVal2, ((java.lang.Boolean) boolVal).booleanValue());
                text = text3;
                modifier = modifier2;
                obj = item6;
                flag = matched2;
                text2 = str2;
                item = item5;
                item2 = item4;
                composer.updateRememberedValue(callback2);
                item3 = callback2;
            }
            item3 = (Function1) item3;
            Object item7 = null;
            matched = false;
            cachedValue = composer.rememberedValue();
            Object item8;
            if (cachedValue == Composer.Companion.getEmpty()) {
                Object item9 = null;
                Function1 callback3 = (Function1) item3;
                Object item10 = item2;
                Object item11 = item;
                String text4 = text2;
                boolean matched3 = flag;
                Object item12 = obj;
                Modifier modifier3 = modifier;
                String text5 = text;
                Function1 callback4 = str -> RouteEditorOverlayUi.hasTransformCallback(callback, doubleVal2, (java.lang.String) str);
                text = text5;
                modifier = modifier3;
                obj = item12;
                flag = matched3;
                text2 = text4;
                item = item11;
                item2 = item10;
                item3 = callback3;
                item7 = item9;
                composer.updateRememberedValue(callback4);
                item8 = callback4;
            } else {
                item8 = cachedValue;
            }
            RouteEditorOverlayUi.renderSection(text, modifier, (String) obj, flag, text2, (TextStyle) item, (FocusRequester) item2, (Function1) item3, (Function0) item7, (Function1) item8, composer, 805306368, 364);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static void renderSectionEntry(boolean flag, Function0 action, Function3 content, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1181361808);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(flag) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(action) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(content) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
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
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp2 = 6;
            sizeDp = 0;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
            item = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            sizeDp = 22;
            item = ComposeLayout.height((Modifier) item, ComposeUnits.dp((float) sizeDp));
            sizeDp = 6;
            item = ClipKt.clip((Modifier) item, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp)));
            long val;
            if (flag) {
                composer2.startReplaceGroup(-1417312637);
                CompositionLocal composition_local = MacroHudComponents.getCOMPOSITION_LOCAL();
                Object item2 = composer2.consume(composition_local);
                long color = ComposeGraphics.colorWithAlpha(ComposeGraphics.colorUnbox((Color) item2), 0.14F);
                composer2.endReplaceGroup();
                val = color;
            } else if (RouteEditorOverlayUi.isStateHolderAlternate(state)) {
                composer2.startReplaceGroup(-1417310301);
                long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.08F);
                composer2.endReplaceGroup();
                val = color2;
            } else {
                composer2.startReplaceGroup(-1417308581);
                composer2.endReplaceGroup();
                val = ComposeGraphics.colorTransparent();
            }
            item = ComposeInteraction.pointerHoverIcon(ComposeInteraction.clickable(ComposeGraphics.backgroundDefault((Modifier) item, val, null, 2), mutableInteractionSource2, null, false, null, null, action, 28), PointerIcon.Companion.getHand(), false, 2);
            sizeDp = 6;
            Modifier modifier = ComposeLayout.paddingHVDefault((Modifier) item, ComposeUnits.dp((float) sizeDp), 0.0F, 2);
            Horizontal horizontal = horizontalOrVertical;
            int index2 = 432 | 7168 & index << 3;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & index2 >> 3 | 112 & index2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            content.invoke(RowScopeInstance.INSTANCE, composer2, 6 | 112 & index2 >> 6);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RouteEditorOverlayUi.renderContentState(flag, action, content, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSection(String str, long longVal, long longVal2, TextStyle textStyle, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-1309362492);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((defaultFlags & 2) != 0) {
            index |= 48;
        } else if ((idx & 48) == 0) {
            index |= composer2.changed(longVal) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= (defaultFlags & 4) == 0 && composer2.changed(longVal2) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= (defaultFlags & 8) == 0 && composer2.changed(textStyle) ? 2048 : 1024;
        }
        if ((defaultFlags & 16) != 0) {
            index |= 24576;
        } else if ((idx & 24576) == 0) {
            index |= composer2.changed(modifier) ? 16384 : 8192;
        }
        if (composer2.shouldExecute((index & 9363) != 9362, index & 1)) {
            composer2.startDefaults();
            if ((idx & 1) != 0 && !composer2.getDefaultsInvalid()) {
                composer2.skipToGroupEnd();
                if ((defaultFlags & 4) != 0) {
                    index &= -897;
                }
                if ((defaultFlags & 8) != 0) {
                    index &= -7169;
                }
            } else {
                if ((defaultFlags & 2) != 0) {
                    longVal = TextUnitKt.getSp(11);
                }
                if ((defaultFlags & 4) != 0) {
                    longVal2 = ThemeColors.INSTANCE.hudTextPrimary(composer2, 6);
                    index &= -897;
                }
                if ((defaultFlags & 8) != 0) {
                    textStyle = NebulaTypography.INSTANCE.getBODY_STYLE();
                    index &= -7169;
                }
                if ((defaultFlags & 16) != 0) {
                    modifier = Modifier.Companion;
                }
            }
            composer2.endDefaults();
            TextStyle textStyle2 = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(textStyle, 0L, 0L, null, null, null, null, null, 0L, null, null, null, 0L, null, null, null, 0, 0, ComposeTextUnitReflectBridge.TextUnit$Companion_getUnspecified_XSAIIZE(TextUnit.Companion), null, null, null, 0, 0, null, 16646143, null);
            int index2 = ComposeGraphics.textOverflowEllipsis();
            Modifier modifier2 = ComposeUiReflectBridge.OffsetKt_offset_VpY3zN4$default(modifier, 0.0F, RouteEditorOverlayUi.rememberUiValue(longVal, composer2, 14 & index >> 3), 1, null);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, modifier2, longVal2, null, longVal, null, null, null, 0L, null, null, 0L, index2, false, 1, 0, null, textStyle2, composer2, 14 & index | 896 & index | 57344 & index << 9, 24960, 110568);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final long captured11 = longVal;
            final long captured12 = longVal2;
            final androidx.compose.ui.text.TextStyle captured13 = textStyle;
            final androidx.compose.ui.Modifier captured14 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RouteEditorOverlayUi.renderContentExtra(str, captured11, captured12, captured13, captured14, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSection(String str, String str2, Modifier modifier, boolean flag, boolean flag2, boolean flag3, Function0 action, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(422193859);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(str2) ? 32 : 16;
        }
        if ((defaultFlags & 4) != 0) {
            index |= 384;
        } else if ((idx & 384) == 0) {
            index |= composer2.changed(modifier) ? 256 : 128;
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
            if ((defaultFlags & 4) != 0) {
                modifier = Modifier.Companion;
            }
            if ((defaultFlags & 8) != 0) {
                flag = true;
            }
            if ((defaultFlags & 16) != 0) {
                flag2 = false;
            }
            if ((defaultFlags & 32) != 0) {
                flag3 = false;
            }
            final androidx.compose.ui.Modifier captured15 = modifier;
            final boolean captured16 = flag;
            final boolean captured17 = flag2;
            final boolean captured18 = flag3;
            RouteEditorOverlayUi.renderSectionExtra(str2, null, ComposableLambdaKt.rememberComposableLambda(1830273109, true, ((kotlin.jvm.functions.Function2) (composer, number) -> RouteEditorOverlayUi.renderContentSecondary(str, str2, action, captured15, captured16, captured17, captured18, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 384 | 14 & index >> 3, 2);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured19 = modifier;
            final boolean captured20 = flag;
            final boolean captured21 = flag2;
            final boolean captured22 = flag3;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RouteEditorOverlayUi.renderContent(str, str2, captured19, captured20, captured21, captured22, action, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSectionSecondary(List list, int idx, Function5 function5, Composer composer2, int changed) {
        composer2 = composer2.startRestartGroup(-689819327);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (((changed & 8) == 0 ? composer2.changed(list) : composer2.changedInstance(list)) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= composer2.changed(idx) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            index |= composer2.changedInstance(function5) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            byte sizeDp = 4;
            androidx.compose.foundation.layout.Arrangement.Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            byte sizeDp2 = 48;
            Modifier Companion = Modifier.Companion;
            androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(vertical, start, composer2, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, Companion);
            Composer composer4 = composer2;
            composer2.startReplaceGroup(203970366);
            Iterable iterable = CollectionsKt.chunked(list, idx);
            for (Object item : iterable) {
                List list2 = (List) item;
                byte sizeDp3 = 4;
                Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp3));
                Vertical centerVertically = Alignment.Companion.getCenterVertically();
                short mask = 432;
                Modifier Companion2 = Modifier.Companion;
                MeasurePolicy measurePolicy2 = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer4, 14 & mask >> 3 | 112 & mask >> 3);
                ComposeLayoutHelpers.beginLayoutNode(composer4, measurePolicy2, Companion2);
                int index2 = 6 | 112 & mask >> 6;
                Composer composer6 = composer4;
                RowScope rowScope = RowScopeInstance.INSTANCE;
                composer4.startReplaceGroup(236212761);
                Iterable iterable2 = list2;
                for (Object item2 : iterable2) {
                    function5.invoke(rowScope, item2, ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), composer6, 14 & index2 | 7168 & index << 3);
                }
                composer6.endReplaceGroup();
                composer6.startReplaceGroup(236214634);
                int index3 = idx - list2.size();
                for (int i = 0; i < index3; i++) {
                    SpacerKt.Spacer(ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), composer6, 0);
                }
                composer6.endReplaceGroup();
                composer4.endNode();
            }
            composer4.endReplaceGroup();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RouteEditorOverlayUi.renderContentItem(list, idx, function5, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSection(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1908934673);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            HudLayoutRegistry.INSTANCE.getTimestamp();
            CompositionLocal local_hud_edit_mode = HudComposeLocals.getLOCAL_HUD_EDIT_MODE();
            Object obj = composer2.consume(local_hud_edit_mode);
            boolean flag = (Boolean) obj;
            RouteDraft routeDraft;
            if (flag) {
                routeDraft = RouteEditorOverlayUi.builderSession;
            } else {
                routeDraft = RouteEditorFeature.INSTANCE.getBuilderSession();
                if (routeDraft == null) {
                    ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
                    if (scopeUpdateScope != null) {
                        scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RouteEditorOverlayUi.renderContent(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
                    }
                    return;
                }
            }
            RouteDraft routeDraft2 = routeDraft;
            int index = flag ? 1 : RouteEditorFeature.INSTANCE.getCount();
            RouteEditorFeature.Mode mode = flag ? RouteEditorFeature.Mode.Etherwarp : RouteEditorFeature.INSTANCE.getState();
            Map map = flag ? MapsKt.emptyMap() : RouteEditorFeature.INSTANCE.getLookupMap();
            boolean matched = !flag && RouteEditorFeature.INSTANCE.isState();
            boolean matched2 = !flag && !RouteEditorFeature.INSTANCE.isStateSecondary();
            CompositionLocal localFocusManager = CompositionLocalsKt.getLocalFocusManager();
            boolean matched3 = false;
            Object item = composer2.consume(localFocusManager);
            FocusManager focusManager = (FocusManager) item;
            Integer countPrimary = RouteEditorFeature.INSTANCE.getCountPrimary();
            boolean changed = composer2.changedInstance(focusManager);
            matched3 = false;
            Object remembered = ComposeStateUtils.remember(composer2, changed, () -> new RouteEditorOverlayUi.SecondaryAsyncTask(focusManager, null));
            EffectsKt.LaunchedEffect(countPrimary, (Function2) remembered, composer2, 0);
            HudLayout state = RouteEditorFeature.INSTANCE.getHudPanel().getState();
            HudLayout hudLayout = state;
            matched3 = composer2.changedInstance(state);
            item = composer2.rememberedValue();
            if (!matched3 && item != Composer.Companion.getEmpty()) {
                remembered = item;
            } else {
                remembered = new RouteEditorOverlayUi.PrimaryAsyncTask(state, null);
                hudLayout = state;
                Function2 block2 = (Function2) remembered;
                composer2.updateRememberedValue(block2);
                remembered = block2;
            }
            EffectsKt.LaunchedEffect(hudLayout, (Function2) remembered, composer2, HudLayout.COMPOSE_STABILITY);
            HudResizeLayout.hudResizeContainer(null, null, ComposableLambdaKt.rememberComposableLambda(2144018263, true, ((kotlin.jvm.functions.Function3) (boxScope, composer, number) -> RouteEditorOverlayUi.renderContentPrimary(matched2, routeDraft2, map, matched, mode, index, (androidx.compose.foundation.layout.BoxScope) boxScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 384, 3);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope2 = composer2.endRestartGroup();
        if (scopeUpdateScope2 != null) {
            scopeUpdateScope2.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RouteEditorOverlayUi.renderContentPrimary(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSection(RouteDraft routeDraft, Map map, boolean flag, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(24664013);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(routeDraft) : composer2.changedInstance(routeDraft)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= ((idx & 64) == 0 ? composer2.changed(map) : composer2.changedInstance(map)) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(flag) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp = 6;
            Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            short mask = 432;
            Modifier Companion = Modifier.Companion;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, Companion);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            String name = routeDraft.getName();
            long sp = TextUnitKt.getSp(13);
            CompositionLocal composition_local = MacroHudComponents.getCOMPOSITION_LOCAL();
            Object obj = composer2.consume(composition_local);
            RouteEditorOverlayUi.renderSection(name, sp, ComposeGraphics.colorUnbox((Color) obj), NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), rowScope.weight(Modifier.Companion, 1.0F, false), composer2, 48, 0);
            if (flag) {
                composer2.startReplaceGroup(-770618181);
                byte sizeDp2 = 6;
                RouteEditorOverlayUi.renderSectionItem(RouteEditorOverlayUi.TIMESTAMP, ComposeUnits.dp((float) sizeDp2), composer2, 54);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1880657465);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
            if (!map.isEmpty()) {
                composer2.startReplaceGroup(326591696);
                String str = RouteEditorOverlayUi.formatWarpTo(map);
                TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
                long sp2 = TextUnitKt.getSp(11);
                long val = RouteEditorOverlayUi.PRIMARY_TIMESTAMP;
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, val, null, sp2, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style, composer2, 24960, 0, 131050);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(326688757);
                composer2.endReplaceGroup();
            }
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RouteEditorOverlayUi.renderContent(routeDraft, map, flag, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static Unit renderContent(boolean flag, RouteDraft routeDraft, Map map, boolean flag2, RouteEditorFeature.Mode mode, int idx, BoxScope boxScope, Composer composer, int changed) {
        if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            Modifier Companion = Modifier.Companion;
            float amount;
            if (flag) {
                byte sizeDp = 10;
                amount = ComposeUnits.dp((float) sizeDp);
            } else {
                byte sizeDp2 = 12;
                amount = ComposeUnits.dp((float) sizeDp2);
            }
            Modifier modifier = ComposeLayout.paddingAll(Companion, amount);
            if (flag) {
                byte sizeDp3 = 4;
                amount = ComposeUnits.dp((float) sizeDp3);
            } else {
                byte sizeDp4 = 10;
                amount = ComposeUnits.dp((float) sizeDp4);
            }
            androidx.compose.foundation.layout.Arrangement.Vertical vertical = ComposeLayout.spacedBy(amount);
            byte sizeDp5 = 0;
            androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(vertical, start, composer, 14 & sizeDp5 >> 3 | 112 & sizeDp5 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier);
            if (flag) {
                composer.startReplaceGroup(2092519387);
                RouteEditorOverlayUi.renderSection(routeDraft, map, flag2, composer, RouteDraft.COMPOSE_STABILITY);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(443657775);
                RouteEditorOverlayUi.renderSection(routeDraft, flag2, composer, RouteDraft.COMPOSE_STABILITY);
                RouteEditorOverlayUi.renderSection(routeDraft, composer, RouteDraft.COMPOSE_STABILITY);
                RouteEditorOverlayUi.renderSectionExtra(routeDraft, mode, composer, RouteDraft.COMPOSE_STABILITY);
                RouteEditorOverlayUi.renderSectionAlt(routeDraft, idx, map, composer, RouteDraft.COMPOSE_STABILITY);
                RouteEditorOverlayUi.renderSectionPrimary(routeDraft, idx, map, composer, RouteDraft.COMPOSE_STABILITY);
                RouteEditorOverlayUi.renderSectionExtra(routeDraft, flag2, idx, composer, RouteDraft.COMPOSE_STABILITY);
                if (RouteEditorFeature.INSTANCE.getShowShortcuts()) {
                    composer.startReplaceGroup(2092532324);
                    RouteEditorOverlayUi.renderSectionPrimary(composer, 0);
                    composer.endReplaceGroup();
                } else {
                    composer.startReplaceGroup(444003177);
                    composer.endReplaceGroup();
                }
                composer.endReplaceGroup();
            }
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static Unit renderContentExtra(RouteDraft routeDraft, boolean flag, RowScope rowScope, Composer composer, int idx) {
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer.changed(rowScope) ? 4 : 2);
        }
        if (composer.shouldExecute((index & 19) != 18, index & 1)) {
            String warpCommand = routeDraft.getWarpCommand();
            Modifier modifier = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            String text = flag ? "Required, like forge" : "None";
            boolean matched = flag && StringsKt.isBlank(routeDraft.getWarpCommand());
            Object obj = null;
            Object item = null;
            Object item2 = null;
            Object item3 = null;
            Object item4 = null;
            Object cachedValue = composer.rememberedValue();
            Object item5;
            if (cachedValue == Composer.Companion.getEmpty()) {
                Object item6 = null;
                Object item7 = null;
                Object item8 = null;
                Object item9 = null;
                Object item10 = null;
                boolean matched2 = matched;
                String text2 = text;
                Modifier modifier2 = modifier;
                String text3 = warpCommand;
                Function1 callback = str -> RouteEditorOverlayUi.isText((java.lang.String) str);
                warpCommand = text3;
                modifier = modifier2;
                text = text2;
                matched = matched2;
                obj = item10;
                item = item9;
                item2 = item8;
                item3 = item7;
                item4 = item6;
                composer.updateRememberedValue(callback);
                item5 = callback;
            } else {
                item5 = cachedValue;
            }
            RouteEditorOverlayUi.renderSection(warpCommand, modifier, text, matched, (String) obj, (TextStyle) item, (FocusRequester) item2, (Function1) item3, (Function0) item4, (Function1) item5, composer, 805306368, 496);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static void renderSectionExtra(String str, Modifier modifier, Function2 block, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-224325844);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((defaultFlags & 2) != 0) {
            index |= 48;
        } else if ((idx & 48) == 0) {
            index |= composer2.changed(modifier) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(block) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            if ((defaultFlags & 2) != 0) {
                modifier = Modifier.Companion;
            }
            Object remembered = ComposeStateUtils.remember(composer2, () -> InteractionSourceKt.MutableInteractionSource());
            MutableInteractionSource mutableInteractionSource2 = (MutableInteractionSource) remembered;
            androidx.compose.runtime.State state = HoverInteractionKt.collectIsHoveredAsState(mutableInteractionSource2, composer2, 6);
            Modifier modifier2 = ComposeInteraction.hoverable(modifier, mutableInteractionSource2, false, 2);
            byte sizeDp = 0;
            Alignment topStart = Alignment.Companion.getTopStart();
            boolean flag = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, flag);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            block.invoke(composer2, 14 & index >> 6);
            if (RouteEditorOverlayUi.isStateHolderFallback(state)) {
                composer2.startReplaceGroup(-1783412615);
                Popup_skikoKt.Popup(RouteEditorOverlayUi.ToolbarTooltipPositioner.INSTANCE, null, null, (((kotlin.jvm.functions.Function2) ComposableLambdaKt.rememberComposableLambda(-1231741525, true, ((kotlin.jvm.functions.Function2) (composer, number) -> RouteEditorOverlayUi.renderContentAlt(str, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54))), composer2, 3078, 6);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(549374800);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured30 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RouteEditorOverlayUi.renderContentEntry(str, captured30, block, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static Unit renderContentItem(List list, int idx, RowScope rowScope, Composer composer, int primaryChanged) {
        int index = primaryChanged;
        if ((primaryChanged & 6) == 0) {
            index = primaryChanged | (composer.changed(rowScope) ? 4 : 2);
        }
        if (composer.shouldExecute((index & 19) != 18, index & 1)) {
            RouteEditorOverlayUi.renderSection(String.valueOf(list.size()), TextUnitKt.getSp(11), ThemeColors.INSTANCE.hudTextPrimary(composer, 6), null, ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), composer, 48, 8);
            String str = "x";
            String text = "Remove this waypoint's anchors";
            Object obj = null;
            boolean flag = false;
            boolean matched = false;
            boolean matched2 = false;
            boolean changed = composer.changed(idx);
            Object cachedValue = composer.rememberedValue();
            Object item;
            if (!changed && cachedValue != Composer.Companion.getEmpty()) {
                item = cachedValue;
            } else {
                boolean matched3 = false;
                boolean matched4 = false;
                boolean matched5 = false;
                Object item2 = null;
                String text2 = "Remove this waypoint's anchors";
                String text3 = "x";
                Function0 action = () -> RouteEditorOverlayUi.resolveCountAlternate(idx);
                str = text3;
                text = text2;
                obj = item2;
                flag = matched5;
                matched = matched4;
                matched2 = matched3;
                composer.updateRememberedValue(action);
                item = action;
            }
            RouteEditorOverlayUi.renderSection(str, text, (Modifier) obj, flag, matched, matched2, (Function0) item, composer, 54, 60);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static Unit renderContentData(BlockPos pos, int idx, RowScope rowScope, Composer composer, int primaryChanged) {
        int index = primaryChanged;
        if ((primaryChanged & 6) == 0) {
            index = primaryChanged | (composer.changed(rowScope) ? 4 : 2);
        }
        if (composer.shouldExecute((index & 19) != 18, index & 1)) {
            RouteEditorOverlayUi.renderSection(RouteEditorOverlayUi.resolveText(pos), TextUnitKt.getSp(11), ThemeColors.INSTANCE.hudTextPrimary(composer, 6), null, ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), composer, 48, 8);
            String str = "x";
            String text = "Remove the tree center";
            Object obj = null;
            boolean flag = false;
            boolean matched = false;
            boolean matched2 = false;
            boolean changed = composer.changed(idx);
            Object cachedValue = composer.rememberedValue();
            Object item;
            if (!changed && cachedValue != Composer.Companion.getEmpty()) {
                item = cachedValue;
            } else {
                boolean matched3 = false;
                boolean matched4 = false;
                boolean matched5 = false;
                Object item2 = null;
                String text2 = "Remove the tree center";
                String text3 = "x";
                Function0 action = () -> RouteEditorOverlayUi.resolveCountFallback(idx);
                str = text3;
                text = text2;
                obj = item2;
                flag = matched5;
                matched = matched4;
                matched2 = matched3;
                composer.updateRememberedValue(action);
                item = action;
            }
            RouteEditorOverlayUi.renderSection(str, text, (Modifier) obj, flag, matched, matched2, (Function0) item, composer, 54, 60);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static Unit renderContentState(boolean flag, RouteDraft routeDraft, int idx, Composer composer, int primaryChanged) {
        if (composer.shouldExecute((primaryChanged & 3) != 2, primaryChanged & 1)) {
            Object obj = null;
            Modifier Companion = Modifier.Companion;
            float amount = RouteEditorOverlayUi.FALLBACK_FACTOR;
            byte sizeDp = 8;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            Companion = ComposeLayout.width(Companion, ComposeUnits.dp(amount + dpSize + 0.0F));
            String str = "milestone";
            boolean matched = false;
            boolean matched2 = false;
            boolean matched3 = !flag && !routeDraft.getWaypoints().isEmpty();
            boolean changed = composer.changed(idx);
            Object cachedValue = composer.rememberedValue();
            Object item;
            if (!changed && cachedValue != Composer.Companion.getEmpty()) {
                item = cachedValue;
            } else {
                boolean matched4 = matched3;
                boolean matched5 = false;
                boolean matched6 = false;
                String text = "milestone";
                Modifier modifier = Companion;
                Object item2 = null;
                Function0 action = () -> RouteEditorOverlayUi.resolveCountExtended(idx);
                obj = item2;
                Companion = modifier;
                str = text;
                matched = matched6;
                matched2 = matched5;
                matched3 = matched4;
                composer.updateRememberedValue(action);
                item = action;
            }
            RouteEditorOverlayUi.renderSectionAlt((String) obj, Companion, str, matched, matched2, matched3, (Function0) item, composer, 438, 24);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static void renderSectionAlt(String str, Boolean boolVal, Modifier modifier, Function1 callback, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-16009685);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(boolVal) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(modifier) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(callback) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            Boolean boolVal2;
            if (boolVal == null) {
                boolVal2 = true;
            } else if (Objects.equals(boolVal, true)) {
                boolVal2 = false;
            } else {
                if (!Objects.equals(boolVal, false)) {
                    throw new NoWhenBranchMatchedException();
                }
                boolVal2 = null;
            }
            Boolean boolVal3 = boolVal2;
            RouteEditorOverlayUi.renderSectionExtra(str + ": " + RouteEditorOverlayUi.resolveDefault(boolVal) + ". Click for " + RouteEditorOverlayUi.resolveDefault(boolVal3) + ".", modifier, ComposableLambdaKt.rememberComposableLambda(-503422531, true, ((kotlin.jvm.functions.Function2) (composer, number) -> RouteEditorOverlayUi.renderContentData(boolVal, str, callback, boolVal3, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 384 | 112 & index >> 3, 0);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RouteEditorOverlayUi.renderContentExtra(str, boolVal, modifier, callback, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static Unit renderContent(RouteDraft routeDraft, MutableState state, RowScope rowScope, RouteBuilderCommand.PrimaryMode primaryMode, Modifier modifier, Composer composer, int idx) {
        int index = idx;
        if ((idx & 48) == 0) {
            index = idx | (composer.changed(primaryMode.ordinal()) ? 32 : 16);
        }
        if ((idx & 384) == 0) {
            index |= composer.changed(modifier) ? 256 : 128;
        }
        if (composer.shouldExecute((index & 1169) != 1168, index & 1)) {
            String str = primaryMode.name();
            boolean flag = routeDraft.getType() == primaryMode;
            long val = 0L;
            Modifier modifier2 = modifier;
            boolean matched = (index & 112) == 32;
            Object obj = composer.rememberedValue();
            Object item;
            if (!matched && obj != Composer.Companion.getEmpty()) {
                item = obj;
            } else {
                long val2 = 0L;
                boolean matched2 = flag;
                String text = str;
                Function0 action = () -> RouteEditorOverlayUi.resolveTarget(primaryMode, state);
                str = text;
                flag = matched2;
                val = val2;
                modifier2 = modifier;
                composer.updateRememberedValue(action);
                item = action;
            }
            RouteEditorOverlayUi.renderSectionAlt(str, flag, val, modifier2, (Function0) item, composer, 7168 & index << 3, 4);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static Unit renderContentAlt(RouteEditorFeature.Mode mode, RowScope rowScope, RouteEditorFeature.Mode mode2, Modifier modifier, Composer composer, int idx) {
        int index = idx;
        if ((idx & 48) == 0) {
            index = idx | (composer.changed(mode2.ordinal()) ? 32 : 16);
        }
        if ((idx & 384) == 0) {
            index |= composer.changed(modifier) ? 256 : 128;
        }
        if (composer.shouldExecute((index & 1169) != 1168, index & 1)) {
            String text = mode2.getText();
            boolean flag = mode2 == mode;
            long color = ColorKt.Color(RouteEditorFeature.INSTANCE.resolveAccentColor(mode2).getRGB());
            Modifier modifier2 = modifier;
            boolean matched = (index & 112) == 32;
            Object obj = composer.rememberedValue();
            Object item;
            if (!matched && obj != Composer.Companion.getEmpty()) {
                item = obj;
            } else {
                long val = color;
                boolean matched2 = flag;
                String str = text;
                Function0 action = () -> RouteEditorOverlayUi.resolveMode(mode2);
                text = str;
                flag = matched2;
                color = val;
                modifier2 = modifier;
                composer.updateRememberedValue(action);
                item = action;
            }
            RouteEditorOverlayUi.renderSectionAlt(text, flag, color, modifier2, (Function0) item, composer, 7168 & index << 3, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static Unit renderContent(RouteWaypoint routeWaypoint, int idx, MutableState state, RowScope rowScope, RouteBuilderCommand.Mode mode, Modifier modifier, Composer composer, int changed) {
        int index = changed;
        if ((changed & 48) == 0) {
            index = changed | (composer.changed(mode.ordinal()) ? 32 : 16);
        }
        if ((changed & 384) == 0) {
            index |= composer.changed(modifier) ? 256 : 128;
        }
        if (composer.shouldExecute((index & 1169) != 1168, index & 1)) {
            String str = RouteWaypointTemplates.resolveWalk(mode);
            boolean flag = RouteWaypointTemplates.resolveWaypointNode(routeWaypoint) == mode;
            long color = ColorKt.Color(RouteRenderingFeature.INSTANCE.resolveAccentColor(mode).getRGB());
            Modifier modifier2 = modifier;
            boolean matched = composer.changed(idx) | composer.changedInstance(routeWaypoint) | (index & 112) == 32 | composer.changed(state);
            Object obj = composer.rememberedValue();
            Object item;
            if (!matched && obj != Composer.Companion.getEmpty()) {
                item = obj;
            } else {
                long val = color;
                boolean matched2 = flag;
                String text = str;
                Function0 action = () -> RouteEditorOverlayUi.resolveCount(idx, routeWaypoint, mode, state);
                str = text;
                flag = matched2;
                color = val;
                modifier2 = modifier;
                composer.updateRememberedValue(action);
                item = action;
            }
            RouteEditorOverlayUi.renderSectionAlt(str, flag, color, modifier2, (Function0) item, composer, 7168 & index << 3, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static Unit renderStop(boolean flag, RouteDraft routeDraft, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            String str = flag ? "Stop" : "Test";
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            String text = "power";
            boolean matched = false;
            boolean matched2 = false;
            boolean matched3 = !routeDraft.getWaypoints().isEmpty();
            Object obj = composer.rememberedValue();
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                boolean matched4 = matched3;
                boolean matched5 = false;
                boolean matched6 = false;
                String text2 = "power";
                Modifier modifier2 = modifier;
                String text3 = str;
                Function0 action = RouteEditorOverlayUi::resolveTargetAlternate;
                str = text3;
                modifier = modifier2;
                text = text2;
                matched = matched6;
                matched2 = matched5;
                matched3 = matched4;
                composer.updateRememberedValue(action);
                item = action;
            } else {
                item = obj;
            }
            RouteEditorOverlayUi.renderSectionAlt(str, modifier, text, matched, matched2, matched3, (Function0) item, composer, 1573296, 24);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static void renderSection(String str, double doubleVal, String str2, double doubleVal2, double doubleVal3, double doubleVal4, Function1 callback, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1874618198);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(doubleVal) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(str2) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changed(doubleVal2) ? 2048 : 1024;
        }
        if ((idx & 24576) == 0) {
            index |= composer2.changed(doubleVal3) ? 16384 : 8192;
        }
        if ((idx & 196608) == 0) {
            index |= composer2.changed(doubleVal4) ? 131072 : 65536;
        }
        if ((idx & 1572864) == 0) {
            index |= composer2.changedInstance(callback) ? 1048576 : 524288;
        }
        if (composer2.shouldExecute((index & 599187) != 599186, index & 1)) {
            RouteEditorOverlayUi.renderSectionEntry(str, ComposableLambdaKt.rememberComposableLambda(2118044192, true, ((kotlin.jvm.functions.Function3) (rowScope, composer, number) -> RouteEditorOverlayUi.renderContentAlt(doubleVal, str2, callback, doubleVal4, doubleVal2, doubleVal3, (androidx.compose.foundation.layout.RowScope) rowScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 48 | 14 & index);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RouteEditorOverlayUi.renderContent(str, doubleVal, str2, doubleVal2, doubleVal3, doubleVal4, callback, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSectionAlt(String str, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1771479410);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            byte sizeDp = 4;
            RoundedCornerShape roundedCornerShape = ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp));
            Alignment center = Alignment.Companion.getCenter();
            Modifier Companion = Modifier.Companion;
            byte sizeDp2 = 16;
            Companion = ComposeLayout.height(Companion, ComposeUnits.dp((float) sizeDp2));
            sizeDp2 = 16;
            Companion = ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.widthIn(Companion, ComposeUnits.dp((float) sizeDp2), 0.0F, 2), roundedCornerShape), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.08F), null, 2);
            sizeDp2 = 1;
            Companion = ComposeGraphics.border(Companion, ComposeUnits.dp((float) sizeDp2), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.14F), roundedCornerShape);
            sizeDp2 = 4;
            Modifier modifier = ComposeLayout.paddingHVDefault(Companion, ComposeUnits.dp((float) sizeDp2), 0.0F, 2);
            byte sizeDp3 = 48;
            boolean matched = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(center, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            RouteEditorOverlayUi.renderSection(str, TextUnitKt.getSp(9), ThemeColors.INSTANCE.hudTextPrimary(composer2, 6), NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), null, composer2, 48 | 14 & index, 16);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RouteEditorOverlayUi.renderContentExtra(str, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSection(RouteDraft routeDraft, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(976007746);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(routeDraft) : composer2.changedInstance(routeDraft)) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            if (routeDraft.getType() != RouteBuilderCommand.PrimaryMode.Warp && routeDraft.getType() != RouteBuilderCommand.PrimaryMode.Mining && routeDraft.getType() != RouteBuilderCommand.PrimaryMode.Foraging) {
                composer2.startReplaceGroup(-681250528);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-681675290);
                boolean flag = routeDraft.getType() == RouteBuilderCommand.PrimaryMode.Warp;
                RouteEditorOverlayUi.renderSectionEntry("Warp", ComposableLambdaKt.rememberComposableLambda(-616622319, true, ((kotlin.jvm.functions.Function3) (rowScope, composer, number) -> RouteEditorOverlayUi.renderContentExtra(routeDraft, flag, (androidx.compose.foundation.layout.RowScope) rowScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 54);
                composer2.endReplaceGroup();
            }
            if (routeDraft.getType() != RouteBuilderCommand.PrimaryMode.Warp && routeDraft.getType() != RouteBuilderCommand.PrimaryMode.Island) {
                composer2.startReplaceGroup(-680572000);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-681159171);
                RouteEditorOverlayUi.renderSectionEntry("Island", ComposableLambdaKt.rememberComposableLambda(1255500026, true, ((kotlin.jvm.functions.Function3) (rowScope, composer, number) -> RouteEditorOverlayUi.renderContent(routeDraft, (androidx.compose.foundation.layout.RowScope) rowScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 54);
                composer2.endReplaceGroup();
            }
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RouteEditorOverlayUi.renderContentAlt(routeDraft, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSectionEntry(String str, Function3 content, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1064052737);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(content) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp = 4;
            Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            short mask = 432;
            Modifier Companion = Modifier.Companion;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, Companion);
            int index2 = 6 | 112 & mask >> 6;
            RowScope rowScope = RowScopeInstance.INSTANCE;
            RouteEditorOverlayUi.renderSection(str, TextUnitKt.getSp(12), ThemeColors.INSTANCE.hudTextSecondary(composer2, 6), null, ComposeLayout.width(Modifier.Companion, RouteEditorOverlayUi.EXTENDED_FACTOR), composer2, 24624 | 14 & index, 8);
            content.invoke(rowScope, composer2, 14 & index2 | 112 & index);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RouteEditorOverlayUi.renderContentImpl(str, content, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSection(String str, long longVal, long longVal2, long longVal3, Function1 callback, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-244712688);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(longVal) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(longVal2) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changed(longVal3) ? 2048 : 1024;
        }
        if ((idx & 24576) == 0) {
            index |= composer2.changedInstance(callback) ? 16384 : 8192;
        }
        if (composer2.shouldExecute((index & 9363) != 9362, index & 1)) {
            long val = KotlinStdlib.durationInWholeMillis(longVal);
            RouteEditorOverlayUi.renderSectionEntry(str, ComposableLambdaKt.rememberComposableLambda(477288582, true, ((kotlin.jvm.functions.Function3) (rowScope, composer, number) -> RouteEditorOverlayUi.renderContentSecondary(val, callback, longVal2, longVal3, (androidx.compose.foundation.layout.RowScope) rowScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 48 | 14 & index);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RouteEditorOverlayUi.renderContentAlt(str, longVal, longVal2, longVal3, callback, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }
}
