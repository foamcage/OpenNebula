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
public final class RouteEditorOverlayUi {

    public static final float FACTOR;

    public static final float PRIMARY_FACTOR;

    public static final long TIMESTAMP = ColorKt.Color(4293240139L);

    public static final long PRIMARY_TIMESTAMP = ColorKt.Color(4294923605L);

    public static final long SECONDARY_TIMESTAMP = ColorKt.Color(4283215696L);

    public static final long ALTERNATE_TIMESTAMP = ColorKt.Color(4293870660L);

    public static final float SECONDARY_FACTOR;

    public static final float ALTERNATE_FACTOR;

    public static final float FALLBACK_FACTOR;

    public static final float EXTENDED_FACTOR;

    public static final RouteDraft builderSession;

    public static final List items;

    public static final List primaryItems;

    public static final List secondaryItems;

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSection(Composer composer2, int idx) {
        RouteEditorOverlayUiComponents.renderSection(composer2, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSection(RouteDraft routeDraft, Map map, boolean flag, Composer composer2, int idx) {
        RouteEditorOverlayUiComponents.renderSection(routeDraft, map, flag, composer2, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSection(RouteDraft routeDraft, boolean flag, Composer composer2, int idx) {
        RouteEditorOverlayUiSections.renderSection(routeDraft, flag, composer2, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionAlt(String str, Modifier modifier, Composer composer2, int idx) {
        RouteEditorOverlayUiSections.renderSectionAlt(str, modifier, composer2, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSection(RouteDraft routeDraft, Composer composer2, int idx) {
        RouteEditorOverlayUiComponents.renderSection(routeDraft, composer2, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionExtra(RouteDraft routeDraft, RouteEditorFeature.Mode mode2, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-582822201);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(routeDraft) : composer2.changedInstance(routeDraft)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(mode2.ordinal()) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            renderSectionSecondary(RouteEditorFeature.INSTANCE.resolveItems(routeDraft.getType()), 4, ComposableLambdaKt.rememberComposableLambda(731450219, true, ((kotlin.jvm.functions.Function5) (rowScope, mode, modifier, composer, number) -> RouteEditorOverlayUi.renderContentAlt(mode2, (androidx.compose.foundation.layout.RowScope) rowScope, (RouteEditorFeature.Mode) mode, (androidx.compose.ui.Modifier) modifier, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 432);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RouteEditorOverlayUi.renderContentSecondary(routeDraft, mode2, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionAlt(RouteDraft routeDraft, int idx, Map map, Composer composer2, int changed) {
        RouteEditorOverlayUiSections.renderSectionAlt(routeDraft, idx, map, composer2, changed);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionPrimary(RouteDraft routeDraft, int idx, Map map, Composer composer2, int changed) {
        RouteEditorOverlayUiSections.renderSectionPrimary(routeDraft, idx, map, composer2, changed);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionExtra(RouteDraft routeDraft, boolean flag, int idx, Composer composer2, int changed) {
        RouteEditorOverlayUiComponents.renderSectionExtra(routeDraft, flag, idx, composer2, changed);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionPrimary(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1379670497);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            byte sizeDp = 8;
            androidx.compose.foundation.layout.Arrangement.Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            byte sizeDp2 = 48;
            Modifier Companion = Modifier.Companion;
            androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(vertical, start, composer2, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, Companion);
            renderSectionSecondary("In the world", items, composer2, 6);
            renderSectionSecondary("Anywhere", primaryItems, composer2, 6);
            renderSectionSecondary("Panel open", CollectionsKt.plus(CollectionsKt.plus(CollectionsKt.listOf(TuplesKt.to(CollectionsKt.listOf("1-" + RouteEditorFeature.INSTANCE.getItems().size()), "Pick a tool")), secondaryItems), TuplesKt.to(CollectionsKt.listOf(RouteEditorFeature.INSTANCE.getTextPrimary()), "Tap: keep open")), composer2, 6);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RouteEditorOverlayUi.renderContentSecondary(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionSecondary(String str, List list, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-48732110);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= ((idx & 64) == 0 ? composer2.changed(list) : composer2.changedInstance(list)) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            byte sizeDp = 4;
            androidx.compose.foundation.layout.Arrangement.Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            byte sizeDp2 = 48;
            Modifier Companion = Modifier.Companion;
            androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(vertical, start, composer2, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, Companion);
            renderSection(str, TextUnitKt.getSp(10), ThemeColors.INSTANCE.hudTextMuted(composer2, 6), NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), null, composer2, 48 | 14 & index, 16);
            renderSectionSecondary(list, 2, RouteEditorOverlayUi.ShortcutHintRow.INSTANCE.getComposableLambda(), composer2, 432 | 14 & index >> 3);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RouteEditorOverlayUi.renderContentHelper(str, list, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableInferredTarget(scheme = "[androidx.compose.ui.UiComposable[androidx.compose.ui.UiComposable]]")
    static final void renderSectionSecondary(List list, int idx, Function5 function5, Composer composer2, int changed) {
        RouteEditorOverlayUiComponents.renderSectionSecondary(list, idx, function5, composer2, changed);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSection(int idx, RouteWaypoint routeWaypoint, Boolean boolVal2, Function3 content, Composer composer2, int changed) {
        RouteEditorOverlayUiComponents.renderSection(idx, routeWaypoint, boolVal2, content, composer2, changed);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionAlt(String str, Boolean boolVal, Modifier modifier, Function1 callback, Composer composer2, int idx) {
        RouteEditorOverlayUiComponents.renderSectionAlt(str, boolVal, modifier, callback, composer2, idx);
    }

    @Composable
    @ComposableInferredTarget(scheme = "[androidx.compose.ui.UiComposable[androidx.compose.ui.UiComposable]]")
    static final void renderSectionEntry(String str, Function3 content, Composer composer2, int idx) {
        RouteEditorOverlayUiComponents.renderSectionEntry(str, content, composer2, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSection(String str, double doubleVal, String str2, double doubleVal2, double doubleVal3, double doubleVal4, Function1 callback, Composer composer2, int idx) {
        RouteEditorOverlayUiComponents.renderSection(str, doubleVal, str2, doubleVal2, doubleVal3, doubleVal4, callback, composer2, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSection(String str, long longVal, long longVal2, long longVal3, Function1 callback, Composer composer2, int idx) {
        RouteEditorOverlayUiComponents.renderSection(str, longVal, longVal2, longVal3, callback, composer2, idx);
    }

    static final Object resolvePayload(Object obj, Object obj2) {
        return (KeybindDisplayFormatter.INSTANCE.getCount() & 1) != 0 ? obj2 : obj;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSection(String str2, Modifier modifier, String str3, boolean flag, String str4, TextStyle textStyle, FocusRequester focusRequester, Function1 callback, Function0 action, Function1 callback2, Composer composer2, int idx, int defaultFlags) {
        RouteEditorOverlayUiSections.renderSection(str2, modifier, str3, flag, str4, textStyle, focusRequester, callback, action, callback2, composer2, idx, defaultFlags);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSection(String str, long longVal, long longVal2, TextStyle textStyle, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        RouteEditorOverlayUiComponents.renderSection(str, longVal, longVal2, textStyle, modifier, composer2, idx, defaultFlags);
    }

    @Composable
    static final float rememberUiValue(long longVal, Composer composer, int idx) {
        CompositionLocal localDensity = CompositionLocalsKt.getLocalDensity();
        Object obj = composer.consume(localDensity);
        Density density = (Density) obj;
        float amount = 0.06F;
        ComposeTextUnitReflectBridge.TextUnitKt_checkArithmetic__R2X_6o(longVal);
        return ComposeTextUnitReflectBridge.Density_toDp_GaN1DYA(density, TextUnitKt.pack(ComposeTextUnitReflectBridge.TextUnit_getRawType_impl(longVal), ComposeTextUnitReflectBridge.TextUnit_getValue_impl(longVal) * amount));
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionItem(long longVal, float floatVal, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1027964408);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(longVal) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(floatVal) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            BoxKt.Box(ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.size(Modifier.Companion, floatVal), RoundedCornerShapeKt.getCircleShape()), longVal, null, 2), composer2, 0);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RouteEditorOverlayUi.renderContentVariant(longVal, floatVal, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionAlt(String str, boolean flag, long longVal, long longVal2, Function0 action, Composer composer2, int idx) {
        RouteEditorOverlayUiComponents.renderSectionAlt(str, flag, longVal, longVal2, action, composer2, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionAlt(String str, Composer composer2, int idx) {
        RouteEditorOverlayUiComponents.renderSectionAlt(str, composer2, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSection(String str, String str2, Modifier modifier, boolean flag, boolean flag2, boolean flag3, Function0 action, Composer composer2, int idx, int defaultFlags) {
        RouteEditorOverlayUiComponents.renderSection(str, str2, modifier, flag, flag2, flag3, action, composer2, idx, defaultFlags);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionAlt(String str, boolean flag, long longVal, Modifier modifier, Function0 action, Composer composer2, int idx, int defaultFlags) {
        RouteEditorOverlayUiSections.renderSectionAlt(str, flag, longVal, modifier, action, composer2, idx, defaultFlags);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSectionAlt(String str, Modifier modifier, String str2, boolean flag, boolean flag2, boolean flag3, Function0 action, Composer composer2, int idx, int defaultFlags) {
        RouteEditorOverlayUiSections.renderSectionAlt(str, modifier, str2, flag, flag2, flag3, action, composer2, idx, defaultFlags);
    }

    @Composable
    @ComposableInferredTarget(scheme = "[androidx.compose.ui.UiComposable[androidx.compose.ui.UiComposable]]")
    static final void renderSectionEntry(boolean flag, Function0 action, Function3 content, Composer composer2, int idx) {
        RouteEditorOverlayUiComponents.renderSectionEntry(flag, action, content, composer2, idx);
    }

    @Composable
    @ComposableInferredTarget(scheme = "[androidx.compose.ui.UiComposable[androidx.compose.ui.UiComposable]]")
    static final void renderSectionExtra(String str, Modifier modifier, Function2 block, Composer composer2, int idx, int defaultFlags) {
        RouteEditorOverlayUiComponents.renderSectionExtra(str, modifier, block, composer2, idx, defaultFlags);
    }

    static final Modifier resolveModifier(Modifier modifier) {
        return SuspendingPointerInputFilterKt.pointerInput(ComposeInteraction.pointerHoverIcon(modifier, PointerIcon.Companion.getHand(), false, 2), Unit.INSTANCE, RouteEditorOverlayUi.PointerInputHandler.INSTANCE);
    }

    static final String resolveText(BlockPos pos) {
        return pos.getX() + ", " + pos.getY() + ", " + pos.getZ();
    }

    static final String formatWarpTo(Map map) {
        return "Can't warp to " + KotlinStringUtils.joinToString(CollectionsKt.sorted(map.keySet()), ", ", ((kotlin.jvm.functions.Function1) number -> RouteEditorOverlayUi.resolveCharSequence(((java.lang.Number) number).intValue()))) + " from the waypoint before.";
    }

    static final boolean isUiState(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (Boolean) state2.getValue();
    }

    static final void resetUiState(MutableState state, boolean flag) {
        Boolean boolVal = flag;
        state.setValue(boolVal);
    }

    static final boolean isUiStatePrimary(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (Boolean) state2.getValue();
    }

    static final void resetUiStatePrimary(MutableState state, boolean flag) {
        Boolean boolVal = flag;
        state.setValue(boolVal);
    }

    static final boolean isUiStateSecondary(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (Boolean) state2.getValue();
    }

    static final void resetUiStateSecondary(MutableState state, boolean flag) {
        Boolean boolVal = flag;
        state.setValue(boolVal);
    }

    static final boolean isUiStateAlternate(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (Boolean) state2.getValue();
    }

    static final void resetUiStateAlternate(MutableState state, boolean flag) {
        Boolean boolVal = flag;
        state.setValue(boolVal);
    }

    static final String resolveDefault(Boolean boolVal) {
        String str;
        if (boolVal == null) {
            str = "the default";
        } else if (Objects.equals(boolVal, true)) {
            str = "on";
        } else {
            if (!Objects.equals(boolVal, false)) {
                throw new NoWhenBranchMatchedException();
            }
            str = "off";
        }
        return str;
    }

    static final void processTransformCallback(Function1 callback, double doubleVal, double doubleVal2) {
        callback.invoke((double) MathKt.roundToLong(RangesKt.coerceAtLeast(doubleVal2, doubleVal) * (double) 100) / 100.0);
    }

    static final void processTransformCallback(Function1 callback, long longVal) {
        callback.invoke(KotlinStdlib.durationBox(DurationKt.toDuration(RangesKt.coerceAtLeast(longVal, 0L), DurationUnit.MILLISECONDS)));
    }

    static final String resolveTextAlt(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (String) state2.getValue();
    }

    static final void resetUiStateAlt(MutableState state, String str) {
        state.setValue(str);
    }

    static final String resolveTextPrimary(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (String) state2.getValue();
    }

    static final void resetUiStatePrimaryAlt(MutableState state, String str) {
        state.setValue(str);
    }

    static final boolean isUiStateFallback(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (Boolean) state2.getValue();
    }

    static final void resetUiStateFallback(MutableState state, boolean flag) {
        Boolean boolVal = flag;
        state.setValue(boolVal);
    }

    static final void processTransformCallback(Function1 callback, String str, MutableState state, MutableState state2) {
        if (!Objects.equals(resolveTextAlt(state), resolveTextPrimary(state2))) {
            if ((Boolean) callback.invoke(resolveTextAlt(state))) {
                resetUiStatePrimaryAlt(state2, resolveTextAlt(state));
            } else {
                resetUiStateAlt(state, str);
            }
        }
    }

    static final boolean isStateHolder(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    static final boolean isStateHolderPrimary(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    static final long resolveTimestamp(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    static final boolean isStateHolderSecondary(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    static final long resolveTimestampPrimary(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    static final boolean isStateHolderAlternate(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    static final boolean isStateHolderFallback(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    public static final Unit renderContent(int idx, Composer composer, int changed) {
        renderSection(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContent(boolean flag, RouteDraft routeDraft, Map map, boolean flag2, RouteEditorFeature.Mode mode, int idx, BoxScope boxScope, Composer composer, int changed) {
        return RouteEditorOverlayUiComponents.renderContent(flag, routeDraft, map, flag2, mode, idx, boxScope, composer, changed);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContentPrimary(boolean flag, RouteDraft routeDraft, Map map, boolean flag2, RouteEditorFeature.Mode mode, int idx, BoxScope boxScope2, Composer composer2, int changed) {
        if (composer2.shouldExecute((changed & 17) != 16, changed & 1)) {
            MacroHudComponents.renderSection(flag ? ComposeLayout.widthIn(Modifier.Companion, 0.0F, PRIMARY_FACTOR, 1) : ComposeLayout.width(Modifier.Companion, FACTOR), 0.0F, 0.0F, ComposableLambdaKt.rememberComposableLambda(-366060253, true, ((kotlin.jvm.functions.Function3) (boxScope, composer, number) -> RouteEditorOverlayUi.renderContent(flag, routeDraft, map, flag2, mode, idx, (androidx.compose.foundation.layout.BoxScope) boxScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 3072, 6);
        } else {
            composer2.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderContentPrimary(int idx, Composer composer, int changed) {
        renderSection(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(RouteDraft routeDraft, Map map, boolean flag, int idx, Composer composer, int changed) {
        renderSection(routeDraft, map, flag, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiState(MutableState state) {
        resetUiStatePrimary(state, !isUiStatePrimary(state));
        return Unit.INSTANCE;
    }

    public static final Unit resolveTarget() {
        RouteEditorFeature.INSTANCE.setShowShortcuts(!RouteEditorFeature.INSTANCE.getShowShortcuts());
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiStatePrimary(MutableState state) {
        resetUiState(state, false);
        RouteEditorFeature.INSTANCE.openTarget();
        return Unit.INSTANCE;
    }

    public static final Unit resolveEnabled(boolean flag, MutableState state) {
        if (flag) {
            resetUiState(state, true);
        } else {
            RouteEditorFeature.INSTANCE.openTarget();
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveTarget(RouteBuilderCommand.PrimaryMode primaryMode, MutableState state) {
        RouteEditorFeature.INSTANCE.applyTargetExtra(primaryMode);
        resetUiStatePrimary(state, false);
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContent(RouteDraft routeDraft, MutableState state, RowScope rowScope, RouteBuilderCommand.PrimaryMode primaryMode, Modifier modifier, Composer composer, int idx) {
        return RouteEditorOverlayUiComponents.renderContent(routeDraft, state, rowScope, primaryMode, modifier, composer, idx);
    }

    public static final Unit renderContent(RouteDraft routeDraft, boolean flag, int idx, Composer composer, int changed) {
        renderSection(routeDraft, flag, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiStateSecondary(MutableState state) {
        resetUiStateSecondary(state, false);
        return Unit.INSTANCE;
    }

    public static final Unit renderContentAlt(String str, Modifier modifier, int idx, Composer composer, int changed) {
        renderSectionAlt(str, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiStateAlternate(MutableState state) {
        resetUiStateSecondary(state, true);
        return Unit.INSTANCE;
    }

    public static final Unit renderContentPrimary(String str, Modifier modifier, int idx, Composer composer, int changed) {
        renderSectionAlt(str, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final boolean isText(String str) {
        RouteEditorFeature.INSTANCE.applyText(StringsKt.trim(str).toString());
        return true;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContentExtra(RouteDraft routeDraft, boolean flag, RowScope rowScope, Composer composer, int idx) {
        return RouteEditorOverlayUiComponents.renderContentExtra(routeDraft, flag, rowScope, composer, idx);
    }

    public static final Unit resolveTargetPrimary() {
        RouteEditorFeature.INSTANCE.applyTargetAlt(SkyBlockProfileTracker.INSTANCE.getEntry());
        return Unit.INSTANCE;
    }

    public static final Unit resolveTargetSecondary() {
        RouteEditorFeature.INSTANCE.applyTargetAlt(null);
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContent(RouteDraft routeDraft, RowScope rowScope, Composer composer, int idx) {
        return RouteEditorOverlayUiSections.renderContent(routeDraft, rowScope, composer, idx);
    }

    public static final Unit renderContentAlt(RouteDraft routeDraft, int idx, Composer composer, int changed) {
        renderSection(routeDraft, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolveMode(RouteEditorFeature.Mode mode) {
        RouteEditorFeature.INSTANCE.applyTarget(mode);
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContentAlt(RouteEditorFeature.Mode mode, RowScope rowScope, RouteEditorFeature.Mode mode2, Modifier modifier, Composer composer, int idx) {
        return RouteEditorOverlayUiComponents.renderContentAlt(mode, rowScope, mode2, modifier, composer, idx);
    }

    public static final Unit renderContentSecondary(RouteDraft routeDraft, RouteEditorFeature.Mode mode, int idx, Composer composer, int changed) {
        renderSectionExtra(routeDraft, mode, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentExtra(RouteDraft routeDraft, int idx, Map map, int index, Composer composer, int changed) {
        renderSectionAlt(routeDraft, idx, map, composer, RecomposeScopeImplKt.updateChangedFlags(index | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiStateFallback(MutableState state) {
        resetUiStateAlternate(state, !isUiStateAlternate(state));
        return Unit.INSTANCE;
    }

    public static final Unit resolveCount(int idx) {
        RouteEditorFeature.INSTANCE.applyCount(idx);
        return Unit.INSTANCE;
    }

    public static final Unit resolveCountPrimary(int idx) {
        RouteEditorFeature.INSTANCE.applyCountAlternate(idx);
        return Unit.INSTANCE;
    }

    public static final Unit resolveCountSecondary(int idx) {
        RouteEditorFeature.INSTANCE.applyCountExtended(idx);
        return Unit.INSTANCE;
    }

    public static final Unit resolveCount(int idx, RouteWaypoint routeWaypoint, RouteBuilderCommand.Mode mode, MutableState state) {
        RouteEditorFeature.INSTANCE.processCountPrimaryAlt(idx, RouteWaypointTemplates.resolveWaypointNodeAlt(routeWaypoint, mode));
        resetUiStateAlternate(state, false);
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContent(RouteWaypoint routeWaypoint, int idx, MutableState state, RowScope rowScope, RouteBuilderCommand.Mode mode, Modifier modifier, Composer composer, int changed) {
        return RouteEditorOverlayUiComponents.renderContent(routeWaypoint, idx, state, rowScope, mode, modifier, composer, changed);
    }

    public static final RouteWaypoint resolveWaypointNode(RouteWaypoint routeWaypoint, Boolean boolVal, Boolean boolVal2, Boolean boolVal3) {
        return WalkWaypoint.copyWithDefaults((WalkWaypoint) routeWaypoint, null, boolVal, boolVal2, boolVal3, 0.0, 17, null);
    }

    public static final Unit resolveCount(int idx, RouteWaypoint routeWaypoint, double doubleVal) {
        RouteEditorFeature.INSTANCE.processCountPrimaryAlt(idx, WalkWaypoint.copyWithDefaults((WalkWaypoint) routeWaypoint, null, null, null, null, doubleVal, 15, null));
        return Unit.INSTANCE;
    }

    public static final RouteWaypoint resolveWaypointNodePrimary(RouteWaypoint routeWaypoint, Boolean boolVal, Boolean boolVal2, Boolean boolVal3) {
        return AotvWaypoint.copyWithDefaults((AotvWaypoint) routeWaypoint, null, boolVal, boolVal2, boolVal3, 0.0, 17, null);
    }

    public static final Unit resolveCountPrimary(int idx, RouteWaypoint routeWaypoint, double doubleVal) {
        RouteEditorFeature.INSTANCE.processCountPrimaryAlt(idx, AotvWaypoint.copyWithDefaults((AotvWaypoint) routeWaypoint, null, null, null, null, doubleVal, 15, null));
        return Unit.INSTANCE;
    }

    public static final RouteWaypoint resolveWaypointNodeSecondary(RouteWaypoint routeWaypoint, Boolean boolVal, Boolean boolVal2, Boolean boolVal3) {
        return EtherwarpWaypoint.copyWithDefaults((EtherwarpWaypoint) routeWaypoint, null, boolVal, boolVal2, boolVal3, 1, null);
    }

    public static final Unit resolveCountAlt(int idx, RouteWaypoint routeWaypoint, Duration duration) {
        RouteEditorFeature.INSTANCE.processCountPrimaryAlt(idx, WaitTimeWaypoint.copyWithDefaults((WaitTimeWaypoint) routeWaypoint, null, KotlinStdlib.durationUnbox(duration), 1, null));
        return Unit.INSTANCE;
    }

    public static final Unit resolveCountSecondary(int idx, RouteWaypoint routeWaypoint, double doubleVal) {
        RouteEditorFeature.INSTANCE.processCountPrimaryAlt(idx, WaitForPositionWaypoint.copyWithDefaults((WaitForPositionWaypoint) routeWaypoint, null, doubleVal, 0L, null, false, 29, null));
        return Unit.INSTANCE;
    }

    public static final Unit resolveCountPrimaryAlt(int idx, RouteWaypoint routeWaypoint, Duration duration) {
        RouteEditorFeature.INSTANCE.processCountPrimaryAlt(idx, WaitForPositionWaypoint.copyWithDefaults((WaitForPositionWaypoint) routeWaypoint, null, 0.0, KotlinStdlib.durationUnbox(duration), null, false, 27, null));
        return Unit.INSTANCE;
    }

    public static final boolean isCount(int idx, RouteWaypoint routeWaypoint, String str) {
        RouteEditorFeature.INSTANCE.processCountPrimaryAlt(idx, ItemPlaceWaypoint.copyWithDefaults((ItemPlaceWaypoint) routeWaypoint, null, StringsKt.trim(str).toString(), 0L, false, 13, null));
        return true;
    }

    public static final Unit resolveCount(int idx, RouteWaypoint routeWaypoint) {
        RouteEditorFeature.INSTANCE.processCountPrimaryAlt(idx, ItemPlaceWaypoint.copyWithDefaults((ItemPlaceWaypoint) routeWaypoint, null, SkyBlockItemUtils.resolveText(MinecraftAccessor.getPlayer().getMainHandItem()), 0L, false, 13, null));
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContentEntry(RouteWaypoint routeWaypoint, int idx, RowScope rowScope, Composer composer, int changed) {
        return RouteEditorOverlayUiComponents.renderContentEntry(routeWaypoint, idx, rowScope, composer, changed);
    }

    public static final Unit resolveCountSecondaryAlt(int idx, RouteWaypoint routeWaypoint, Duration duration) {
        RouteEditorFeature.INSTANCE.processCountPrimaryAlt(idx, ItemPlaceWaypoint.copyWithDefaults((ItemPlaceWaypoint) routeWaypoint, null, null, KotlinStdlib.durationUnbox(duration), false, 11, null));
        return Unit.INSTANCE;
    }

    public static final Unit resolveCountPrimary(int idx, RouteWaypoint routeWaypoint) {
        RouteEditorFeature.INSTANCE.processCountPrimaryAlt(idx, ItemPlaceWaypoint.copyWithDefaults((ItemPlaceWaypoint) routeWaypoint, null, null, 0L, !((ItemPlaceWaypoint) routeWaypoint).isAimAtCenter(), 7, null));
        return Unit.INSTANCE;
    }

    public static final Unit resolveCountAlternate(int idx) {
        RouteEditorFeature.INSTANCE.applyCountInternal(idx);
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContentItem(List list, int idx, RowScope rowScope, Composer composer, int changed) {
        return RouteEditorOverlayUiComponents.renderContentItem(list, idx, rowScope, composer, changed);
    }

    public static final Unit resolveCountFallback(int idx) {
        RouteEditorFeature.INSTANCE.processCountSecondary(idx, null);
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContentData(BlockPos pos, int idx, RowScope rowScope, Composer composer, int changed) {
        return RouteEditorOverlayUiComponents.renderContentData(pos, idx, rowScope, composer, changed);
    }

    public static final Unit renderContentPrimary(RouteDraft routeDraft, int idx, Map map, int index, Composer composer, int changed) {
        renderSectionAlt(routeDraft, idx, map, composer, RecomposeScopeImplKt.updateChangedFlags(index | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolveBuilderSession(RouteDraft routeDraft, Map map, int idx, LazyListScope lazyListScope) {
        List waypoints = routeDraft.getWaypoints();
        lazyListScope.items(waypoints.size(), null, new RouteEditorOverlayUi.PrimaryHolder(waypoints), (((kotlin.jvm.functions.Function4) ComposableLambdaKt.composableLambdaInstance(2039820996, true, new RouteEditorOverlayUi.AndroidxCompose(waypoints, map, idx)))));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentSecondary(RouteDraft routeDraft, int idx, Map map, int index, Composer composer, int changed) {
        renderSectionPrimary(routeDraft, idx, map, composer, RecomposeScopeImplKt.updateChangedFlags(index | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolveTargetAlternate() {
        RouteEditorFeature.invokeWithDefaults(RouteEditorFeature.INSTANCE, 0, 1, null);
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderStop(boolean flag, RouteDraft routeDraft, Composer composer, int idx) {
        return RouteEditorOverlayUiComponents.renderStop(flag, routeDraft, composer, idx);
    }

    public static final Unit resolveCountExtended(int idx) {
        RouteEditorFeature.INSTANCE.applyCountFallback(RangesKt.coerceAtLeast(idx, 0));
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContentState(boolean flag, RouteDraft routeDraft, int idx, Composer composer, int changed) {
        return RouteEditorOverlayUiComponents.renderContentState(flag, routeDraft, idx, composer, changed);
    }

    public static final Unit renderContentEntry(RouteDraft routeDraft, boolean flag, int idx, int index, Composer composer, int changed) {
        renderSectionExtra(routeDraft, flag, idx, composer, RecomposeScopeImplKt.updateChangedFlags(index | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentSecondary(int idx, Composer composer, int changed) {
        renderSectionPrimary(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentHelper(String str, List list, int idx, Composer composer, int changed) {
        renderSectionSecondary(str, list, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentItem(List list, int idx, Function5 function5, int index, Composer composer, int changed) {
        renderSectionSecondary(list, idx, function5, composer, RecomposeScopeImplKt.updateChangedFlags(index | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolveCount(int idx, Function3 content, RouteWaypoint routeWaypoint, Boolean boolVal, Boolean boolVal2) {
        RouteEditorFeature.INSTANCE.processCountPrimaryAlt(idx, (RouteWaypoint) content.invoke(boolVal2, routeWaypoint.getAllowMovement(), boolVal));
        return Unit.INSTANCE;
    }

    public static final Unit resolveCountPrimary(int idx, Function3 content, RouteWaypoint routeWaypoint, Boolean boolVal, Boolean boolVal2) {
        RouteEditorFeature.INSTANCE.processCountPrimaryAlt(idx, (RouteWaypoint) content.invoke(routeWaypoint.getSneak(), boolVal2, boolVal));
        return Unit.INSTANCE;
    }

    public static final Unit resolveCountAlt(int idx, Function3 content, RouteWaypoint routeWaypoint, Boolean boolVal) {
        RouteEditorFeature.INSTANCE.processCountPrimaryAlt(idx, (RouteWaypoint) content.invoke(routeWaypoint.getSneak(), routeWaypoint.getAllowMovement(), boolVal));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentAlt(int idx, RouteWaypoint routeWaypoint, Boolean boolVal, Function3 content, int index, Composer composer, int changed) {
        renderSection(idx, routeWaypoint, boolVal, content, composer, RecomposeScopeImplKt.updateChangedFlags(index | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolveTransformCallback(Function1 callback, Boolean boolVal) {
        callback.invoke(boolVal);
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContentData(Boolean boolVal, String str, Function1 callback, Boolean boolVal2, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            String text2 = boolVal == null ? str : str + " " + resolveDefault(boolVal);
            boolean flag = boolVal != null;
            long val = Objects.equals(boolVal, false) ? ALTERNATE_TIMESTAMP : SECONDARY_TIMESTAMP;
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            boolean matched = composer.changed(callback) | composer.changed(boolVal2);
            Object remembered = ComposeStateUtils.remember(composer, matched, () -> (Function0) (() -> RouteEditorOverlayUi.resolveTransformCallback(callback, boolVal2)));
            renderSectionAlt(text2, flag, val, modifier, (Function0) remembered, composer, 3072, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderContentExtra(String str, Boolean boolVal, Modifier modifier, Function1 callback, int idx, Composer composer, int changed) {
        renderSectionAlt(str, boolVal, modifier, callback, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentImpl(String str, Function3 content, int idx, Composer composer, int changed) {
        renderSectionEntry(str, content, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolveDistance(double doubleVal, double doubleVal2, double doubleVal3, Function1 callback, double doubleVal4, boolean flag) {
        processTransformCallback(callback, doubleVal4, doubleVal + (flag ? ((Number) resolvePayload(doubleVal2, doubleVal3)).doubleValue() : -((Number) resolvePayload(doubleVal2, doubleVal3)).doubleValue()));
        return Unit.INSTANCE;
    }

    public static final boolean hasTransformCallback(Function1 callback, double doubleVal, String str) {
        Double parsedDouble = StringsKt.toDoubleOrNull(str);
        if (parsedDouble != null) {
            Double value = parsedDouble;
            double value2 = value.doubleValue();
            parsedDouble = Math.abs(value2) <= Double.MAX_VALUE ? value : null;
            if (parsedDouble != null) {
                value2 = parsedDouble.doubleValue();
                processTransformCallback(callback, doubleVal, value2);
                return Unit.INSTANCE != null;
            }
        }
        return null != null;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContentAlt(double doubleVal, String str2, Function1 callback, double doubleVal2, double doubleVal3, double doubleVal4, RowScope rowScope, Composer composer, int idx) {
        return RouteEditorOverlayUiComponents.renderContentAlt(doubleVal, str2, callback, doubleVal2, doubleVal3, doubleVal4, rowScope, composer, idx);
    }

    public static final Unit renderContent(String str, double doubleVal, String str2, double doubleVal2, double doubleVal3, double doubleVal4, Function1 callback, int idx, Composer composer, int changed) {
        renderSection(str, doubleVal, str2, doubleVal2, doubleVal3, doubleVal4, callback, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolveTimestamp(long longVal, long longVal2, long longVal3, Function1 callback, boolean flag) {
        processTransformCallback(callback, longVal + (flag ? ((Number) resolvePayload(longVal2, longVal3)).longValue() : -((Number) resolvePayload(longVal2, longVal3)).longValue()));
        return Unit.INSTANCE;
    }

    public static final boolean hasTransformCallback(Function1 callback, String str) {
        Long parsedLong = StringsKt.toLongOrNull(str);
        Unit unit;
        if (parsedLong != null) {
            long val = parsedLong.longValue();
            processTransformCallback(callback, val);
            unit = Unit.INSTANCE;
        } else {
            unit = null;
        }
        return unit != null;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContentSecondary(long longVal, Function1 callback, long longVal2, long longVal3, RowScope rowScope, Composer composer, int idx) {
        return RouteEditorOverlayUiComponents.renderContentSecondary(longVal, callback, longVal2, longVal3, rowScope, composer, idx);
    }

    public static final Unit renderContentAlt(String str, long longVal, long longVal2, long longVal3, Function1 callback, int idx, Composer composer, int changed) {
        renderSection(str, longVal, longVal2, longVal3, callback, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolveTargetFallback() {
        return Unit.INSTANCE;
    }

    public static final Unit resolveTransformCallback(Function1 callback, AwaitPointerEventScope awaitPointerEventScope, PointerEvent pointerEvent) {
        long val = ComposeUiReflectBridge.PointerInputChange_getScrollDelta_F1C5BW0((PointerInputChange) CollectionsKt.first(pointerEvent.getChanges()));
        int idx = (int) (val & 4294967295L);
        callback.invoke(Float.intBitsToFloat(idx) < 0.0F);
        return Unit.INSTANCE;
    }

    public static final Unit resolveActionCallback(Function0 action, MutableState state, Function1 callback, String str, MutableState state2, MutableState state3, FocusState focusState) {
        if (isUiStateFallback(state) && !focusState.isFocused()) {
            processTransformCallback(callback, str, state2, state3);
            RouteEditorFeature.INSTANCE.setEnabled(false);
            action.invoke();
        }
        if (focusState.isFocused()) {
            RouteEditorFeature.INSTANCE.setEnabled(true);
        }
        resetUiStateFallback(state, focusState.isFocused());
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiState(MutableState state, String str) {
        resetUiStateAlt(state, str);
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(String str, Modifier modifier, String str2, boolean flag, String str3, TextStyle textStyle, FocusRequester focusRequester, Function1 callback, Function0 action, Function1 callback2, int idx, int index, Composer composer, int changed) {
        renderSection(str, modifier, str2, flag, str3, textStyle, focusRequester, callback, action, callback2, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit renderContentExtra(String str, long longVal, long longVal2, TextStyle textStyle, Modifier modifier, int idx, int index, Composer composer, int changed) {
        renderSection(str, longVal, longVal2, textStyle, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit renderContentVariant(long longVal, float floatVal, int idx, Composer composer, int changed) {
        renderSectionItem(longVal, floatVal, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentExtra(String str, boolean flag, long longVal, long longVal2, Function0 action, int idx, Composer composer, int changed) {
        renderSectionAlt(str, flag, longVal, longVal2, action, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentExtra(String str, int idx, Composer composer, int changed) {
        renderSectionAlt(str, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContentSecondary(String str, String str2, Function0 action, Modifier modifier, boolean flag, boolean flag2, boolean flag3, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            byte sizeDp = 24;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            sizeDp = 12;
            NebulaUiPrimitives.renderSectionAlt(str, str2, action, modifier, flag, flag2, flag3, dpSize, ComposeUnits.dp((float) sizeDp), composer, 113246208, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(String str, String str2, Modifier modifier, boolean flag, boolean flag2, boolean flag3, Function0 action, int idx, int index, Composer composer, int changed) {
        renderSection(str, str2, modifier, flag, flag2, flag3, action, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit renderContentEntry(String str, boolean flag, long longVal, Modifier modifier, Function0 action, int idx, int index, Composer composer, int changed) {
        renderSectionAlt(str, flag, longVal, modifier, action, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit renderContentAlt(String str, Modifier modifier, String str2, boolean flag, boolean flag2, boolean flag3, Function0 action, int idx, int index, Composer composer, int changed) {
        renderSectionAlt(str, modifier, str2, flag, flag2, flag3, action, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit renderContentState(boolean flag, Function0 action, Function3 content, int idx, Composer composer, int changed) {
        renderSectionEntry(flag, action, content, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContentAlt(String str, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long sp = TextUnitKt.getSp(11);
            long color = ThemeColors.INSTANCE.hudTextPrimary(composer, 6);
            Modifier Companion = Modifier.Companion;
            byte sizeDp = 6;
            Companion = ComposeGraphics.backgroundDefault(ClipKt.clip(Companion, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp))), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.surface(composer, 6), 0.95F), null, 2);
            sizeDp = 1;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            long color2 = ThemeColors.INSTANCE.hudBorder(composer, 6);
            sizeDp = 6;
            Companion = ComposeGraphics.border(Companion, dpSize, color2, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp)));
            sizeDp = 8;
            dpSize = ComposeUnits.dp((float) sizeDp);
            sizeDp = 4;
            Modifier modifier = ComposeLayout.paddingHV(Companion, dpSize, ComposeUnits.dp((float) sizeDp));
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, modifier, color, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style, composer, 24576, 0, 131048);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderContentEntry(String str, Modifier modifier, Function2 block, int idx, int index, Composer composer, int changed) {
        renderSectionExtra(str, modifier, block, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final CharSequence resolveCharSequence(int idx) {
        return "#" + (idx + 1);
    }

    public static final void renderSectionPrimary(String str, Composer composer, int idx) {
        renderSectionAlt(str, composer, idx);
    }

    public static final void processTransformCallbackPrimary(Function1 callback, String str, MutableState state, MutableState state2) {
        processTransformCallback(callback, str, state, state2);
    }

    public static final void renderSectionPrimaryAlt(boolean flag, Function0 action, Function3 content, Composer composer, int idx) {
        renderSectionEntry(flag, action, content, composer, idx);
    }

    public static final long getPRIMARY_TIMESTAMP() {
        return PRIMARY_TIMESTAMP;
    }

    public static final void renderSectionPrimary(long longVal, float floatVal, Composer composer, int idx) {
        renderSectionItem(longVal, floatVal, composer, idx);
    }

    public static final String resolveTextPrimaryAlt(BlockPos pos) {
        return resolveText(pos);
    }

    static {
        short shortVal = 300;
        FACTOR = ComposeUnits.dp((float) shortVal);
        shortVal = 220;
        PRIMARY_FACTOR = ComposeUnits.dp((float) shortVal);
        byte byteVal = 22;
        SECONDARY_FACTOR = ComposeUnits.dp((float) byteVal);
        byteVal = 24;
        ALTERNATE_FACTOR = ComposeUnits.dp((float) byteVal);
        byteVal = 26;
        FALLBACK_FACTOR = ComposeUnits.dp((float) byteVal);
        byteVal = 64;
        EXTENDED_FACTOR = ComposeUnits.dp((float) byteVal);
        RouteBuilderCommand.PrimaryMode Mining = RouteBuilderCommand.PrimaryMode.Mining;
        RouteWaypoint[] routeWaypoints = new RouteWaypoint[] { new EtherwarpWaypoint(new BlockPos(12, 120, -40)), new EtherwarpWaypoint(new BlockPos(30, 124, -52)), new WalkWaypoint(new BlockPos(34, 124, -55)) };
        builderSession = new RouteDraft("mining/Upper Mines", Mining, CollectionsKt.listOf(routeWaypoints), "forge", MapsKt.mapOf(TuplesKt.to(1, CollectionsKt.listOf(new BlockPos(31, 126, -54)))));
        Pair[] pairs = new Pair[] { TuplesKt.to(CollectionsKt.listOf("LMB"), "Add or select"), TuplesKt.to(CollectionsKt.listOf("RMB"), "Remove"), null, null, null };
        String[] strs = new String[] { "Shift", "LMB" };
        pairs[2] = TuplesKt.to(CollectionsKt.listOf(strs), "Add on top");
        pairs[3] = TuplesKt.to(CollectionsKt.listOf("MMB"), "Next tool");
        pairs[4] = TuplesKt.to(CollectionsKt.listOf("Esc"), "Close editor");
        items = CollectionsKt.listOf(pairs);
        Pair[] pairs2 = new Pair[5];
        pairs2[0] = TuplesKt.to(CollectionsKt.listOf("Del"), "Remove selected");
        String[] strs2 = new String[] { "[", "]" };
        pairs2[1] = TuplesKt.to(CollectionsKt.listOf(strs2), "Select");
        String[] strs3 = new String[] { "Ctrl", "Z" };
        pairs2[2] = TuplesKt.to(CollectionsKt.listOf(strs3), "Undo");
        String[] strs4 = new String[] { "Ctrl", "Y" };
        pairs2[3] = TuplesKt.to(CollectionsKt.listOf(strs4), "Redo");
        String[] strs5 = new String[] { "Ctrl", "S" };
        pairs2[4] = TuplesKt.to(CollectionsKt.listOf(strs5), "Save");
        primaryItems = CollectionsKt.listOf(pairs2);
        Pair[] pairs3 = new Pair[] { TuplesKt.to(CollectionsKt.listOf("Scroll"), "Change tool"), TuplesKt.to(CollectionsKt.listOf("Esc"), "Close panel") };
        secondaryItems = CollectionsKt.listOf(pairs3);
    }

    public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final FocusRequester focusRequester;

        public AsyncTask(FocusRequester focusRequester2, Continuation continuation) {
            super(2, continuation);
            this.focusRequester = focusRequester2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    ComposeUiReflectBridge.FocusRequester_requestFocus_3ESFkO8$default(this.focusRequester, 0, 1, null);
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new RouteEditorOverlayUi.AsyncTask(this.focusRequester, continuation);
        }

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((RouteEditorOverlayUi.AsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    public static final class SaveRef extends FunctionReferenceImpl implements Function0 {

        public SaveRef(Object obj) {
            super(0, obj, RouteEditorFeature.class, "save", "save()V", 0);
        }

        public final void processTarget() {
            ((RouteEditorFeature) this.receiver).processTargetAlternate();
        }

        @Override
        public Object invoke() {
            this.processTarget();
            return Unit.INSTANCE;
        }
    }

    public static final class StateData implements Function3 {

        public final int count;

        public final boolean enabled;

        public final RouteWaypoint waypointNode;

        public StateData(int count2, boolean enabled2, RouteWaypoint waypointNode2) {
            this.count = count2;
            this.enabled = enabled2;
            this.waypointNode = waypointNode2;
        }

        @Composable
        @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
        public final void renderSection(RowScope rowScope, Composer composer, int idx) {
            int index = idx;
            if ((idx & 6) == 0) {
                index = idx | (composer.changed(rowScope) ? 4 : 2);
            }
            if (composer.shouldExecute((index & 19) != 18, index & 1)) {
                String str = String.valueOf(this.count + 1);
                long sp = TextUnitKt.getSp(11);
                long val;
                if (this.enabled) {
                    composer.startReplaceGroup(-1310336685);
                    composer.endReplaceGroup();
                    val = RouteEditorOverlayUi.getPRIMARY_TIMESTAMP();
                } else {
                    composer.startReplaceGroup(-1310335911);
                    long color = ThemeColors.INSTANCE.hudTextMuted(composer, 6);
                    composer.endReplaceGroup();
                    val = color;
                }
                Modifier Companion = Modifier.Companion;
                byte sizeDp = 22;
                RouteEditorOverlayUi.renderSection(str, sp, val, null, ComposeLayout.width(Companion, ComposeUnits.dp((float) sizeDp)), composer, 24624, 8);
                long color2 = ColorKt.Color(RouteRenderingFeature.INSTANCE.resolveAccentColor(RouteWaypointTemplates.resolveWaypointNode(this.waypointNode)).getRGB());
                sizeDp = 7;
                RouteEditorOverlayUi.renderSectionPrimary(color2, ComposeUnits.dp((float) sizeDp), composer, 48);
                str = RouteWaypointTemplates.resolveWalk(RouteWaypointTemplates.resolveWaypointNode(this.waypointNode));
                sp = TextUnitKt.getSp(12);
                if (this.enabled) {
                    composer.startReplaceGroup(-1310330029);
                    composer.endReplaceGroup();
                    val = RouteEditorOverlayUi.getPRIMARY_TIMESTAMP();
                } else {
                    composer.startReplaceGroup(-1310329253);
                    long color3 = ThemeColors.INSTANCE.hudTextPrimary(composer, 6);
                    composer.endReplaceGroup();
                    val = color3;
                }
                RouteEditorOverlayUi.renderSection(str, sp, val, NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), composer, 48, 0);
                RouteEditorOverlayUi.renderSection(RouteEditorOverlayUi.resolveTextPrimaryAlt(this.waypointNode.getPos()), TextUnitKt.getSp(10), ThemeColors.INSTANCE.hudTextMuted(composer, 6), null, null, composer, 48, 24);
            } else {
                composer.skipToGroupEnd();
            }
        }

        @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
        @Override
        public Object invoke(Object obj, Object obj2, Object obj3) {
            this.renderSection((RowScope) obj, (Composer) obj2, ((Number) obj3).intValue());
            return Unit.INSTANCE;
        }
    }

    public static final class RenameRef extends FunctionReferenceImpl implements Function1 {

        public RenameRef(Object obj) {
            super(1, obj, RouteEditorFeature.class, "rename", "rename(Ljava/lang/String;)Z", 0);
        }

        public final Boolean resolveActive(String str) {
            return ((RouteEditorFeature) this.receiver).isText(str);
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveActive((String) obj);
        }
    }

    public static final class Holder implements Function0 {

        public final int count;

        public Holder(int count2) {
            this.count = count2;
        }

        public final void processTarget() {
            RouteEditorFeature.INSTANCE.applyCountSecondary(this.count);
        }

        @Override
        public Object invoke() {
            this.processTarget();
            return Unit.INSTANCE;
        }
    }

    public static final class PointerInputHandler implements PointerInputEventHandler {

        public static final RouteEditorOverlayUi.PointerInputHandler INSTANCE = new RouteEditorOverlayUi.PointerInputHandler();

        @Override
        public final Object invoke(PointerInputScope pointerInputScope, Continuation continuation) {
            LongRef longRef = new LongRef();
            longRef.element = ComposeUnits.offsetZero();
            LongRef longRef2 = new LongRef();
            longRef2.element = ComposeUnits.offsetZero();
            Object obj = ComposeUiReflectBridge.DragGestureDetectorKt_detectDragGestures$default(pointerInputScope, ((kotlin.jvm.functions.Function1) offset -> RouteEditorOverlayUi.PointerInputHandler.resolveLongRef(longRef, longRef2, (androidx.compose.ui.geometry.Offset) offset)), ((kotlin.jvm.functions.Function0) RouteEditorOverlayUi.PointerInputHandler::resolveTarget), null, ((kotlin.jvm.functions.Function2) (pointerInputChange, offset) -> RouteEditorOverlayUi.PointerInputHandler.resolveLongRef(longRef2, longRef, (androidx.compose.ui.input.pointer.PointerInputChange) pointerInputChange, (androidx.compose.ui.geometry.Offset) offset)), continuation, 4, null);
            return obj == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? obj : Unit.INSTANCE;
        }

        public static final Unit resolveLongRef(LongRef longRef, LongRef longRef2, Offset offset) {
            Rect rect = HudLayoutRegistry.INSTANCE.resolveBoundsRect(RouteEditorFeature.INSTANCE.getHudPanel());
            longRef.element = rect != null ? ComposeTextUnitReflectBridge.Rect_getTopLeft_F1C5BW0(rect) : ComposeUnits.offsetZero();
            longRef2.element = ComposeUnits.offsetZero();
            return Unit.INSTANCE;
        }

        public static final Unit resolveTarget() {
            HudLayoutRegistry.INSTANCE.processTarget();
            return Unit.INSTANCE;
        }

        public static final Unit resolveLongRef(LongRef longRef, LongRef longRef2, PointerInputChange pointerInputChange, Offset offset) {
            pointerInputChange.consume();
            longRef.element = ComposeUnits.offsetPlus(longRef.element, ComposeUnits.offsetUnbox(offset));
            RouteEditorFeature.INSTANCE.applyTimestamp(ComposeUnits.offsetPlus(longRef2.element, longRef.element));
            return Unit.INSTANCE;
        }
    }

    public static final class UndoRef extends FunctionReferenceImpl implements Function0 {

        public UndoRef(Object obj) {
            super(0, obj, RouteEditorFeature.class, "undo", "undo()V", 0);
        }

        public final void processTarget() {
            ((RouteEditorFeature) this.receiver).processUndo();
        }

        @Override
        public Object invoke() {
            this.processTarget();
            return Unit.INSTANCE;
        }
    }

    public static final class PrimaryHolder implements Function1 {

        public final List items;

        public PrimaryHolder(List items2) {
            this.items = items2;
        }

        public final Object getCount(int idx) {
            this.items.get(idx);
            return null;
        }

        @Override
        public Object invoke(Object obj) {
            return this.getCount(((Number) obj).intValue());
        }
    }

    public static final class PrimaryAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final HudLayout clientClass;

        public PrimaryAsyncTask(HudLayout clientClass2, Continuation continuation) {
            super(2, continuation);
            this.clientClass = clientClass2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    if (this.clientClass != null && (this.clientClass.getAnchorX() != 0.0F || this.clientClass.getAnchorY() != 0.0F)) {
                        RouteEditorFeature.INSTANCE.applyTimestamp(HudLayoutRegistry.INSTANCE.resolveTimestamp(this.clientClass, RouteEditorFeature.INSTANCE.getHudPanel().getTimestamp()));
                    }
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new RouteEditorOverlayUi.PrimaryAsyncTask(this.clientClass, continuation);
        }

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((RouteEditorOverlayUi.PrimaryAsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    public static final class SecondaryAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final FocusManager focusManager;

        public SecondaryAsyncTask(FocusManager focusManager2, Continuation continuation) {
            super(2, continuation);
            this.focusManager = focusManager2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    ComposeUiReflectBridge.FocusManager_clearFocus$default(this.focusManager, false, 1, null);
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new RouteEditorOverlayUi.SecondaryAsyncTask(this.focusManager, continuation);
        }

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((RouteEditorOverlayUi.SecondaryAsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    public static final class ActionEntry implements Function1 {

        public final Function1 transformCallback;

        public final String text;

        public final MutableState uiState;

        public final MutableState primaryUiState;

        public ActionEntry(Function1 transformCallback2, String text2, MutableState uiState2, MutableState primaryUiState2) {
            this.transformCallback = transformCallback2;
            this.text = text2;
            this.uiState = uiState2;
            this.primaryUiState = primaryUiState2;
        }

        public final Boolean resolveActive(Object obj) {
            if (ComposeUiReflectBridge.KeyEventType_equals_impl0(ComposeUiReflectBridge.KeyEvent_desktopKt_getType_ZmokQxo(obj), ComposeUiReflectBridge.KeyEventType$Companion_getKeyDown_CS__XNY(KeyEventType.Companion)) && ComposeInteraction.keyEquals(ComposeInteraction.keyEventKey(obj), ComposeKeys.Enter)) {
                RouteEditorOverlayUi.processTransformCallbackPrimary(this.transformCallback, this.text, this.uiState, this.primaryUiState);
                RouteEditorFeature.INSTANCE.processTargetFallback();
                return true;
            } else {
                return false;
            }
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveActive(ComposeUiReflectBridge.KeyEvent_unbox_impl((KeyEvent) obj));
        }
    }

    public static final class AndroidxCompose implements Function4 {

        public final List items;

        public final Map lookupMap;

        public final int count;

        public AndroidxCompose(List items2, Map lookupMap2, int count2) {
            this.items = items2;
            this.lookupMap = lookupMap2;
            this.count = count2;
        }

        @Composable
        public final void renderSection(LazyItemScope lazyItemScope, int idx, Composer composer, int changed) {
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
                Object obj = this.items.get(idx);
                int index2 = 14 & index | 112 & index;
                RouteWaypoint routeWaypoint = (RouteWaypoint) obj;
                composer.startReplaceGroup(1177490724);
                boolean flag = this.lookupMap.containsKey(idx);
                boolean matched = this.count == idx;
                boolean matched2 = (index2 & 112 ^ 48) > 32 && composer.changed(idx) || (index2 & 48) == 32;
                Object remembered = ComposeStateUtils.remember(composer, matched2, () -> new RouteEditorOverlayUi.Holder(idx));
                RouteEditorOverlayUi.renderSectionPrimaryAlt(matched, (Function0) remembered, ComposableLambdaKt.rememberComposableLambda(-1789071027, true, new RouteEditorOverlayUi.StateData(idx, flag, routeWaypoint), composer, 54), composer, 384);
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
            this.renderSection((LazyItemScope) obj, ((Number) obj2).intValue(), (Composer) obj3, ((Number) obj4).intValue());
            return Unit.INSTANCE;
        }
    }

    public static final class AlternateAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final LazyListState lazyListState;

        public final int count;

        public AlternateAsyncTask(LazyListState lazyListState2, int count2, Continuation continuation) {
            super(2, continuation);
            this.lazyListState = lazyListState2;
            this.count = count2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    LazyListState lazyListState2 = this.lazyListState;
                    int idx = RangesKt.coerceAtLeast(this.count, 0);
                    Continuation continuation = this;
                    this.label = 1;
                    if (ComposeUiReflectBridge.LazyListState_animateScrollToItem$default(lazyListState2, idx, 0, continuation, 2, null) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    break;
                case 1:
                    ResultKt.throwOnFailure(obj);
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new RouteEditorOverlayUi.AlternateAsyncTask(this.lazyListState, this.count, continuation);
        }

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((RouteEditorOverlayUi.AlternateAsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
        }
    }

   public final static class ShortcutHintRow {
      public static final RouteEditorOverlayUi.ShortcutHintRow INSTANCE = new RouteEditorOverlayUi.ShortcutHintRow();
      public static Function5 composableLambda = ComposableLambdaKt.composableLambdaInstance(543899534, false, ((kotlin.jvm.functions.Function5) (rowScope, pair, modifier, composer, number) -> RouteEditorOverlayUi.ShortcutHintRow.renderContent((androidx.compose.foundation.layout.RowScope) rowScope, (kotlin.Pair) pair, (androidx.compose.ui.Modifier) modifier, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public final Function5 getComposableLambda() {
         return composableLambda;
      }

      @Composable
      @ComposableTarget(
         applier = "androidx.compose.ui.UiComposable"
      )
      public static final Unit renderContent(RowScope rowScope, Pair pair, Modifier modifier, Composer composer, int idx) {
         int index = idx;
         if ((idx & 48) == 0) {
            index = idx | (((idx & 64) == 0 ? composer.changed(pair) : composer.changedInstance(pair)) ? 32 : 16);
         }

         if ((idx & 384) == 0) {
            index |= composer.changed(modifier) ? 256 : 128;
         }

         if (composer.shouldExecute((index & 1169) != 1168, index & 1)) {
            List list = (List)pair.component1();
            String str = (String)pair.component2();
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp = 3;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float)sizeDp));
            Horizontal horizontal = horizontalOrVertical;
            int index2 = 432 | 14 & index >> 6;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer, 14 & index2 >> 3 | 112 & index2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier);
            Composer composer3 = composer;
            composer.startReplaceGroup(-110614424);
            Iterable iterable = list;

            for (Object item : iterable) {
               String text2 = (String)item;
               RouteEditorOverlayUi.renderSectionPrimary(text2, composer3, 0);
            }

            composer3.endReplaceGroup();
            long sp = TextUnitKt.getSp(10);
            long color = ThemeColors.INSTANCE.hudTextSecondary(composer3, 6);
            Modifier Companion = Modifier.Companion;
            byte sizeDp2 = 2;
            RouteEditorOverlayUi.renderSection(
               str,
               sp,
               color,
               null,
               ComposeLayout.paddingLTRB(Companion, ComposeUnits.dp((float)sizeDp2), 0.0F, 0.0F, 0.0F, 14),
               composer3,
               24624,
               8
            );
            composer.endNode();
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }
   }

   public final static class ToolbarTooltipPositioner extends PopupPositionProviderAdapter {
      public static final RouteEditorOverlayUi.ToolbarTooltipPositioner INSTANCE = new RouteEditorOverlayUi.ToolbarTooltipPositioner();

      public long calculatePosition_llwVHH4(IntRect intRect, long longVal, LayoutDirection layoutDirection, long longVal2) {
         int idx = ComposeTextUnitReflectBridge.IntOffset_getX_impl(ComposeTextUnitReflectBridge.IntRect_getCenter_nOcc_ac(intRect));
         idx -= (int)(longVal2 >> 32) / 2;
         int index = (int)(longVal >> 32);
         int index2 = RangesKt.coerceIn(idx, 0, RangesKt.coerceAtLeast(index - (int)(longVal2 >> 32), 0));
         int index3 = intRect.getBottom() + 4;
         return ComposeUnits.intOffset((long)index2 << 32 | (long)index3 & 4294967295L);
      }
   }
}
