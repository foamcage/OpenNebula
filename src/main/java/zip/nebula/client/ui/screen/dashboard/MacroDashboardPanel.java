package zip.nebula.client.ui.screen.dashboard;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.animation.AnimatedVisibilityKt;
import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.animation.core.InfiniteRepeatableSpec;
import androidx.compose.animation.core.InfiniteTransition;
import androidx.compose.animation.core.InfiniteTransitionKt;
import androidx.compose.animation.core.RepeatMode;
import androidx.compose.foundation.Indication;
import androidx.compose.foundation.OverscrollEffect;
import androidx.compose.foundation.gestures.FlingBehavior;
import androidx.compose.foundation.gestures.ScrollableState;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.HorizontalOrVertical;
import androidx.compose.foundation.layout.Arrangement.Vertical;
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
import androidx.compose.foundation.lazy.LazyListItemInfo;
import androidx.compose.foundation.lazy.LazyListLayoutInfo;
import androidx.compose.foundation.lazy.LazyListScope;
import androidx.compose.foundation.lazy.LazyListState;
import androidx.compose.foundation.lazy.LazyListStateKt;
import androidx.compose.foundation.lazy.layout.LazyLayoutCacheWindow;
import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.foundation.shape.RoundedCornerShapeKt;
import androidx.compose.foundation.text.BasicTextFieldKt;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MonotonicFrameClockKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Horizontal;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.draw.ShadowKt;
import androidx.compose.ui.focus.FocusRequester;
import androidx.compose.ui.focus.FocusRequesterModifierKt;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.GraphicsLayerModifierKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.graphics.Shape;
import androidx.compose.ui.graphics.SolidColor;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.graphics.shadow.Shadow;
import androidx.compose.ui.input.key.Key;
import androidx.compose.ui.input.key.KeyEvent;
import androidx.compose.ui.input.key.KeyEventType;
import androidx.compose.ui.input.key.KeyInputModifierKt;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.semantics.Role;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.font.FontWeight;
import androidx.compose.ui.text.style.TextOverflow;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.functions.Function4;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Intrinsics.Kotlin;
import kotlin.reflect.KFunction;
import kotlinx.coroutines.CoroutineScope;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.input.ChipItem;
import zip.nebula.client.ui.widget.core.CustomScrollbarContainer;
import zip.nebula.client.ui.widget.core.ThemedScrollbars;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeKeys;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.screen.core.SpotlightEntry;
import zip.nebula.client.ui.screen.core.SpotlightIndexBuilder;
public final class MacroDashboardPanel {

    public static final RoundedCornerShape roundedCornerShape;

    public static final RoundedCornerShape secondaryRoundedCornerShape;

    public static final RoundedCornerShape altRoundedCornerShape;

    static final void updateEntry(SpotlightEntry spotlightEntry) {
        Function1 onTriggerCallback = spotlightEntry.getKeybind().getOnTriggerCallback();
        if (onTriggerCallback != null) {
            Function1 callback = onTriggerCallback;
            callback.invoke(true);
            callback.invoke(false);
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderPanel(Function0 action, Composer composer2, int idx, int defaultFlags) {
        MacroDashboardPanelSections.renderPanel(action, composer2, idx, defaultFlags);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderPanel(String str, Function1 callback, FocusRequester focusRequester, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1685708648);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(callback) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(focusRequester) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp = 56;
            modifier = ComposeGraphics.backgroundDefault(ComposeLayout.height(modifier, ComposeUnits.dp((float) sizeDp)), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.surface(composer2, 6), 0.88F), null, 2);
            sizeDp = 18;
            Modifier modifier2 = ComposeLayout.paddingHVDefault(modifier, ComposeUnits.dp((float) sizeDp), 0.0F, 2);
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp2 = 12;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
            androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = horizontalOrVertical;
            short mask = 432;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            int index2 = 6 | 112 & mask >> 6;
            RowScope rowScope = RowScopeInstance.INSTANCE;
            Painter painter = ComposeImageResources.rememberIconPainter("search", composer2, 6);
            long val;
            if (str.length() > 0) {
                composer2.startReplaceGroup(442481481);
                long color = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
                val = color;
            } else {
                composer2.startReplaceGroup(442482926);
                long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.6F);
                composer2.endReplaceGroup();
                val = color2;
            }
            long val2 = val;
            modifier = Modifier.Companion;
            byte sizeDp3 = 18;
            Modifier modifier4 = ComposeLayout.size(modifier, ComposeUnits.dp((float) sizeDp3));
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, "Search", modifier4, val2, composer2, 432 | Painter.$stable, 0);
            Modifier modifier5 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            Alignment centerStart = Alignment.Companion.getCenterStart();
            sizeDp3 = 48;
            boolean matched = false;
            MeasurePolicy measurePolicy2 = BoxKt.maybeCachedBoxMeasurePolicy(centerStart, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier5);
            if (str.length() == 0) {
                composer2.startReplaceGroup(-6595095);
                TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
                long color3 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.5F);
                long sp = TextUnitKt.getSp(15);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk("Search keybinds and macros...", null, color3, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style, composer2, 24582, 0, 131050);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-6343840);
                composer2.endReplaceGroup();
            }
            Modifier modifier7 = FocusRequesterModifierKt.focusRequester(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), focusRequester);
            TextStyle textStyle = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(NebulaTypography.INSTANCE.getBODY_STYLE(), ThemeColors.INSTANCE.onBackground(composer2, 6), TextUnitKt.getSp(15), null, null, null, null, null, 0L, null, null, null, 0L, null, null, null, 0, 0, 0L, null, null, null, 0, 0, null, 16777212, null);
            SolidColor solidColor = KotlinReflectBridge.newSynthetic(SolidColor.class, "(JLkotlin/jvm/internal/DefaultConstructorMarker;)V", ThemeColors.INSTANCE.primary(composer2, 6), null);
            BasicTextFieldKt.BasicTextField(str, callback, modifier7, false, false, textStyle, null, null, true, 0, 0, null, null, null, solidColor, null, composer2, 100663296 | 14 & index | 112 & index, 0, 48856);
            composer2.endNode();
            AnimatedVisibilityKt.AnimatedVisibility(rowScope, str.length() > 0, null, ComposeInteraction.fadeIn(null, 0.0F, 3), ComposeInteraction.fadeOut(null, 0.0F, 3), null, ((kotlin.jvm.functions.Function3)(ComposableLambdaKt.rememberComposableLambda(-285777964, true, ((kotlin.jvm.functions.Function3) (animatedVisibilityScope, composer, number) -> MacroDashboardPanel.renderContent(callback, (androidx.compose.animation.AnimatedVisibilityScope) animatedVisibilityScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54))), composer2, 1600512 | 14 & index2, 18);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> MacroDashboardPanel.renderPanelAlt(str, callback, focusRequester, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderPanel(Modifier modifier, List list, int idx, String str, String str2, Integer intVal, Function1 callback, Composer composer2, int changed, int defaultFlags) {
        MacroDashboardPanelSections.renderPanel(modifier, list, idx, str, str2, intVal, callback, composer2, changed, defaultFlags);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderPanelAlt(String str, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-1529458553);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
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
            Modifier modifier2 = ComposeLayout.fillMaxWidth(modifier, 0.0F, 1);
            byte sizeDp = 40;
            Modifier modifier3 = ComposeLayout.paddingHVDefault(modifier2, 0.0F, ComposeUnits.dp((float) sizeDp), 1);
            Horizontal centerHorizontally = Alignment.Companion.getCenterHorizontally();
            byte sizeDp2 = 10;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
            Vertical vertical = horizontalOrVertical;
            short mask = 432;
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(vertical, centerHorizontally, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier3);
            Painter painter = ComposeImageResources.rememberIconPainter(str.length() == 0 ? "keyboard" : "search", composer2, 0);
            long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.4F);
            modifier2 = Modifier.Companion;
            byte sizeDp3 = 32;
            Modifier modifier5 = ComposeLayout.size(modifier2, ComposeUnits.dp((float) sizeDp3));
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, null, modifier5, color, composer2, 432 | Painter.$stable, 0);
            String text = str.length() == 0 ? "Nothing to show" : "No keybinds match \"" + str + "\"";
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long color2 = ThemeColors.INSTANCE.onBackground(composer2, 6);
            long sp = TextUnitKt.getSp(14);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text, null, color2, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_medium_style, composer2, 24576, 0, 131050);
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            color = ThemeColors.INSTANCE.onSurface(composer2, 6);
            long sp2 = TextUnitKt.getSp(12);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk("Try another keyword, or press / to switch views.", null, color, null, sp2, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style, composer2, 24582, 0, 131050);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured4 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> MacroDashboardPanel.renderPanelExtra(str, captured4, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderPanel(String str, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-232791264);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            String text = str.toUpperCase(Locale.ROOT);
            Modifier Companion = Modifier.Companion;
            byte sizeDp = 10;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            sizeDp = 10;
            float dpSize2 = ComposeUnits.dp((float) sizeDp);
            sizeDp = 6;
            Modifier modifier = ComposeLayout.paddingLTRB(Companion, dpSize, dpSize2, 0.0F, ComposeUnits.dp((float) sizeDp), 4);
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.6F);
            long sp = TextUnitKt.getSp(11);
            FontWeight bold = FontWeight.Companion.getBold();
            long sp2 = TextUnitKt.getSp(1);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text, modifier, color, null, sp, null, bold, null, sp2, null, null, 0L, 0, false, 0, 0, null, body_style, composer2, 102260784, 0, 130728);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> MacroDashboardPanel.renderPanelExtra(str, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderPanelExtra(SpotlightEntry spotlightEntry, boolean flag, Function0 action, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-2000005669);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(spotlightEntry) : composer2.changedInstance(spotlightEntry)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(flag) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(action) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            Object obj = composer2.rememberedValue();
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
                composer2.startReplaceGroup(2139912493);
                long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.1F);
                composer2.endReplaceGroup();
                val = color;
            } else if (canHandleSnakeMessageSecondary(state) && spotlightEntry.hasState()) {
                composer2.startReplaceGroup(2139915278);
                long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.05F);
                composer2.endReplaceGroup();
                val = color2;
            } else {
                composer2.startReplaceGroup(2139916742);
                composer2.endReplaceGroup();
                val = ComposeGraphics.colorTransparent();
            }
            androidx.compose.runtime.State state2 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val, ComposeInteraction.tween(150, 0, null, 6), null, null, composer2, 48, 12);
            long val2;
            if (flag) {
                composer2.startReplaceGroup(2139922280);
                long color3 = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
                val2 = color3;
            } else {
                composer2.startReplaceGroup(2139923270);
                long color4 = ThemeColors.INSTANCE.onBackground(composer2, 6);
                composer2.endReplaceGroup();
                val2 = color4;
            }
            androidx.compose.runtime.State state3 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val2, ComposeInteraction.tween(150, 0, null, 6), null, null, composer2, 48, 12);
            obj = spotlightEntry.hasState() ? spotlightEntry.getDescription() : "No action attached";
            item = ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), secondaryRoundedCornerShape), resolveTimestampSecondary(state2), null, 2);
            boolean matched = (index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(spotlightEntry);
            byte sizeDp = 0;
            Object cachedValue = composer2.rememberedValue();
            Object item2;
            if (!matched && cachedValue != Composer.Companion.getEmpty()) {
                item2 = cachedValue;
            } else {
                Modifier modifier = (Modifier) item;
                item2 = ((kotlin.jvm.functions.Function1) graphicsLayerScope -> MacroDashboardPanel.resolveEntry(spotlightEntry, (androidx.compose.ui.graphics.GraphicsLayerScope) graphicsLayerScope));
                item = modifier;
                Function1 callback = (Function1) item2;
                composer2.updateRememberedValue(callback);
                item2 = callback;
            }
            item = ComposeInteraction.pointerHoverIcon(ComposeInteraction.clickable(GraphicsLayerModifierKt.graphicsLayer((Modifier) item, (Function1) item2), mutableInteractionSource2, null, spotlightEntry.hasState(), null, null, action, 24), spotlightEntry.hasState() ? PointerIcon.Companion.getHand() : PointerIcon.Companion.getDefault(), false, 2);
            byte sizeDp2 = 10;
            matched = false;
            float dpSize = ComposeUnits.dp((float) sizeDp2);
            sizeDp2 = 8;
            matched = false;
            Modifier modifier2 = ComposeLayout.paddingHV((Modifier) item, dpSize, ComposeUnits.dp((float) sizeDp2));
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            sizeDp = 12;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            cachedValue = horizontalOrVertical;
            short mask = 432;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy((androidx.compose.foundation.layout.Arrangement.Horizontal) cachedValue, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            String keyText = spotlightEntry.getKeyText();
            byte sizeDp3 = ((spotlightEntry.isUnboundKey()) ? (byte) 1 : (byte) 0);
            item = Modifier.Companion;
            byte sizeDp4 = 36;
            byte sizeDp5 = 0;
            item = ComposeLayout.widthIn((Modifier) item, ComposeUnits.dp((float) sizeDp4), 0.0F, 2);
            sizeDp4 = 30;
            sizeDp5 = 0;
            renderPanel(ComposeLayout.height((Modifier) item, ComposeUnits.dp((float) sizeDp4)), keyText, null, ((sizeDp3) != 0), composer2, 6, 4);
            Modifier modifier4 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            sizeDp3 = 1;
            Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp3));
            sizeDp5 = 48;
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy2 = ColumnKt.columnMeasurePolicy(vertical, start, composer2, 14 & sizeDp5 >> 3 | 112 & sizeDp5 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier4);
            String name = spotlightEntry.getName();
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long val3 = resolveTimestampAlt(state3);
            long sp = TextUnitKt.getSp(13);
            long sp2 = TextUnitKt.getSp(18);
            int index2 = ComposeGraphics.textOverflowEllipsis();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(name, null, val3, null, sp, null, null, null, 0L, null, null, sp2, index2, false, 1, 0, null, body_medium_style, composer2, 24576, 25008, 108522);
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long color5 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.7F);
            long sp3 = TextUnitKt.getSp(12);
            long sp4 = TextUnitKt.getSp(16);
            int index3 = ComposeGraphics.textOverflowEllipsis();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk((String) obj, null, color5, null, sp3, null, null, null, 0L, null, null, sp4, index3, false, 1, 0, null, body_style, composer2, 24576, 25008, 108522);
            composer2.endNode();
            if (spotlightEntry.isCurrentMacro()) {
                composer2.startReplaceGroup(-11599643);
                renderPanelAlt(null, composer2, 0, 1);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-11532342);
                keyText = spotlightEntry.getModuleName();
                TextStyle body_style2 = NebulaTypography.INSTANCE.getBODY_STYLE();
                long color6 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.5F);
                long sp5 = TextUnitKt.getSp(11);
                int index4 = ComposeGraphics.textOverflowEllipsis();
                item = Modifier.Companion;
                short mask2 = 150;
                Modifier modifier6 = ComposeLayout.widthIn((Modifier) item, 0.0F, ComposeUnits.dp((float) mask2), 1);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(keyText, modifier6, color6, null, sp5, null, null, null, 0L, null, null, 0L, index4, false, 1, 0, null, body_style2, composer2, 24624, 24960, 110568);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> MacroDashboardPanel.renderPanelSecondary(spotlightEntry, flag, action, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderPanelAlt(Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-314505095);
        int index = idx;
        if ((defaultFlags & 1) != 0) {
            index = idx | 6;
        } else if ((idx & 6) == 0) {
            index = idx | (composer2.changed(modifier) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            if ((defaultFlags & 1) != 0) {
                modifier = Modifier.Companion;
            }
            InfiniteTransition infiniteTransition = InfiniteTransitionKt.rememberInfiniteTransition("RunningMacroPulse", composer2, 6, 0);
            androidx.compose.runtime.State state = InfiniteTransitionKt.animateFloat(infiniteTransition, 0.45F, 1.0F, ComposeUiReflectBridge.AnimationSpecKt_infiniteRepeatable_9IiC70o$default(ComposeInteraction.tween(900, 0, null, 6), RepeatMode.Reverse, 0L, 4, null), "RunningMacroAlpha", composer2, 25008 | InfiniteTransition.$stable | InfiniteRepeatableSpec.$stable << 9, 0);
            Modifier modifier2 = ComposeGraphics.backgroundDefault(ClipKt.clip(modifier, RoundedCornerShapeKt.getCircleShape()), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.12F), null, 2);
            byte sizeDp = 8;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            sizeDp = 2;
            Modifier modifier3 = ComposeLayout.paddingHV(modifier2, dpSize, ComposeUnits.dp((float) sizeDp));
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp2 = 6;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
            androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = horizontalOrVertical;
            short mask = 432;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier3);
            modifier2 = Modifier.Companion;
            byte sizeDp3 = 6;
            BoxKt.Box(ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.size(modifier2, ComposeUnits.dp((float) sizeDp3)), RoundedCornerShapeKt.getCircleShape()), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), resolveFactor(state)), null, 2), composer2, 0);
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long color = ThemeColors.INSTANCE.primary(composer2, 6);
            long sp = TextUnitKt.getSp(11);
            long sp2 = TextUnitKt.getSp(14);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk("Running", null, color, null, sp, null, null, null, 0L, null, null, sp2, 0, false, 0, 0, null, body_medium_style, composer2, 24582, 48, 129002);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured5 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> MacroDashboardPanel.renderPanelEntry(captured5, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderPanel(Modifier modifier, String str, Painter painter, boolean flag, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-2010505402);
        int index = idx;
        if ((defaultFlags & 1) != 0) {
            index = idx | 6;
        } else if ((idx & 6) == 0) {
            index = idx | (composer2.changed(modifier) ? 4 : 2);
        }
        if ((defaultFlags & 2) != 0) {
            index |= 48;
        } else if ((idx & 48) == 0) {
            index |= composer2.changed(str) ? 32 : 16;
        }
        if ((defaultFlags & 4) != 0) {
            index |= 384;
        } else if ((idx & 384) == 0) {
            index |= ((idx & 512) == 0 ? composer2.changed(painter) : composer2.changedInstance(painter)) ? 256 : 128;
        }
        if ((defaultFlags & 8) != 0) {
            index |= 3072;
        } else if ((idx & 3072) == 0) {
            index |= composer2.changed(flag) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            if ((defaultFlags & 1) != 0) {
                modifier = Modifier.Companion;
            }
            if ((defaultFlags & 2) != 0) {
                str = null;
            }
            if ((defaultFlags & 4) != 0) {
                painter = null;
            }
            if ((defaultFlags & 8) != 0) {
                flag = false;
            }
            Modifier modifier2 = ComposeGraphics.backgroundDefault(ClipKt.clip(modifier, altRoundedCornerShape), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.05F), null, 2);
            byte sizeDp = 1;
            modifier2 = ComposeGraphics.border(modifier2, ComposeUnits.dp((float) sizeDp), ThemeColors.INSTANCE.divider(composer2, 6), altRoundedCornerShape);
            sizeDp = 8;
            Modifier modifier3 = ComposeLayout.paddingHVDefault(modifier2, ComposeUnits.dp((float) sizeDp), 0.0F, 2);
            Alignment center = Alignment.Companion.getCenter();
            byte sizeDp2 = 48;
            boolean matched = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(center, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier3);
            if (flag) {
                composer2.startReplaceGroup(-1628931415);
                Painter painter2 = ComposeImageResources.rememberIconPainter("square-slash", composer2, 6);
                long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.6F);
                modifier2 = Modifier.Companion;
                byte sizeDp3 = 13;
                Modifier modifier5 = ComposeLayout.size(modifier2, ComposeUnits.dp((float) sizeDp3));
                ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter2, "Unbound key", modifier5, color, composer2, 432 | Painter.$stable, 0);
                composer2.endReplaceGroup();
            } else if (painter != null) {
                composer2.startReplaceGroup(-1628656414);
                long color2 = ThemeColors.INSTANCE.onSurface(composer2, 6);
                modifier2 = Modifier.Companion;
                byte sizeDp4 = 11;
                Modifier modifier6 = ComposeLayout.size(modifier2, ComposeUnits.dp((float) sizeDp4));
                ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, null, modifier6, color2, composer2, 432 | Painter.$stable | 14 & index >> 6, 0);
                composer2.endReplaceGroup();
            } else if (str != null) {
                composer2.startReplaceGroup(-1628434578);
                TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
                long color3 = ThemeColors.INSTANCE.onBackground(composer2, 6);
                long sp = TextUnitKt.getSp(12);
                long sp2 = TextUnitKt.getSp(14);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, color3, null, sp, null, null, null, 0L, null, null, sp2, 0, false, 1, 0, null, body_medium_style, composer2, 24576 | 14 & index >> 3, 24624, 112618);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1628190174);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured6 = modifier;
            final java.lang.String captured7 = str;
            final androidx.compose.ui.graphics.painter.Painter captured8 = painter;
            final boolean captured9 = flag;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> MacroDashboardPanel.renderPanel(captured6, captured7, captured8, captured9, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderContent(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1591157428);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            Modifier modifier = ComposeGraphics.backgroundDefault(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.surface(composer2, 6), 0.6F), null, 2);
            byte sizeDp = 16;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            sizeDp = 10;
            Modifier modifier2 = ComposeLayout.paddingHV(modifier, dpSize, ComposeUnits.dp((float) sizeDp));
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp2 = 16;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
            androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = horizontalOrVertical;
            short mask = 432;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            Painter[] painters = new Painter[] { ComposeImageResources.rememberIconPainter("arrow-down", composer2, 6), ComposeImageResources.rememberIconPainter("arrow-up", composer2, 6) };
            List list = CollectionsKt.listOf(painters);
            renderPanel("Navigate", null, list, composer2, 6 | Painter.$stable << 6, 2);
            list = CollectionsKt.listOf(ComposeImageResources.rememberIconPainter("keyboard-return", composer2, 6));
            renderPanel("Run", null, list, composer2, 6 | Painter.$stable << 6, 2);
            SpacerKt.Spacer(ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), composer2, 0);
            list = CollectionsKt.listOf("Esc");
            renderPanel("Close", list, null, composer2, 54, 4);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> MacroDashboardPanel.renderPanelAlt(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderPanel(String str, List list, List list2, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-469174227);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((defaultFlags & 2) != 0) {
            index |= 48;
        } else if ((idx & 48) == 0) {
            index |= ((idx & 64) == 0 ? composer2.changed(list) : composer2.changedInstance(list)) ? 32 : 16;
        }
        if ((defaultFlags & 4) != 0) {
            index |= 384;
        } else if ((idx & 384) == 0) {
            index |= ((idx & 512) == 0 ? composer2.changed(list2) : composer2.changedInstance(list2)) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            if ((defaultFlags & 2) != 0) {
                list = CollectionsKt.emptyList();
            }
            if ((defaultFlags & 4) != 0) {
                list2 = CollectionsKt.emptyList();
            }
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp = 6;
            androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            short mask = 432;
            Modifier Companion = Modifier.Companion;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, Companion);
            byte sizeDp2 = 3;
            androidx.compose.foundation.layout.Arrangement.Horizontal horizontal2 = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
            byte sizeDp3 = 48;
            Modifier Companion2 = Modifier.Companion;
            androidx.compose.ui.Alignment.Vertical top = Alignment.Companion.getTop();
            MeasurePolicy measurePolicy2 = RowKt.rowMeasurePolicy(horizontal2, top, composer2, 14 & sizeDp3 >> 3 | 112 & sizeDp3 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, Companion2);
            Composer composer5 = composer2;
            Modifier Companion3 = Modifier.Companion;
            byte sizeDp4 = 22;
            Companion3 = ComposeLayout.height(Companion3, ComposeUnits.dp((float) sizeDp4));
            sizeDp4 = 22;
            Modifier modifier3 = ComposeLayout.widthIn(Companion3, ComposeUnits.dp((float) sizeDp4), 0.0F, 2);
            composer2.startReplaceGroup(1304551962);
            Iterable iterable = list2;
            for (Object item : iterable) {
                Painter painter = (Painter) item;
                renderPanel(modifier3, null, painter, false, composer5, 6 | Painter.$stable << 6, 10);
            }
            composer5.endReplaceGroup();
            composer5.startReplaceGroup(1304554234);
            Iterable iterable2 = list;
            for (Object item2 : iterable2) {
                String text = (String) item2;
                renderPanel(modifier3, text, null, false, composer5, 6, 12);
            }
            composer5.endReplaceGroup();
            composer2.endNode();
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long color = ThemeColors.INSTANCE.onSurface(composer2, 6);
            long sp = TextUnitKt.getSp(12);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, color, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style, composer2, 24576 | 14 & index, 0, 131050);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final java.util.List captured10 = list;
            final java.util.List captured11 = list2;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> MacroDashboardPanel.renderPanelAlt(str, captured10, captured11, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderContentSecondary(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1280480337);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp = 1;
            BoxKt.Box(ComposeGraphics.backgroundDefault(ComposeLayout.height(modifier, ComposeUnits.dp((float) sizeDp)), ThemeColors.INSTANCE.divider(composer2, 6), null, 2), composer2, 0);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> MacroDashboardPanel.renderPanelSecondary(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static final boolean canHandleUiState(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (Boolean) state2.getValue();
    }

    static final void updateUiState(MutableState state, boolean flag) {
        Boolean boolVal = flag;
        state.setValue(boolVal);
    }

    static final String resolveText(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (String) state2.getValue();
    }

    static final void updateUiStateAlt(MutableState state, String str) {
        state.setValue(str);
    }

    static final Integer resolveCount(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (Integer) state2.getValue();
    }

    static final void updateUiStateExtra(MutableState state, Integer intVal) {
        state.setValue(intVal);
    }

    static final void updateCallback(Function0 action, MutableState state, SpotlightEntry spotlightEntry) {
        if (spotlightEntry.hasState()) {
            updateUiStateExtra(state, null);
            updateEntry(spotlightEntry);
            action.invoke();
        }
    }

    static final boolean canHandleSnakeMessage(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    static final long resolveTimestamp(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    static final int resolveCount(boolean flag, int idx, int index) {
        return !flag ? index : (index < idx ? index + 1 : index + 2);
    }

    static final boolean canHandleSnakeMessageSecondary(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    static final long resolveTimestampSecondary(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    static final long resolveTimestampAlt(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    static final float resolveFactor(androidx.compose.runtime.State state) {
        return KotlinReflectBridge.unboxFloat(state.getValue());
    }

    public static final Unit resolveMacroDashboard() {
        MinecraftAccessor.getInstance().gui.setScreen(null);
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiState(MutableState state, String str) {
        updateUiStateAlt(state, str);
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiStateSecondary(MutableState state, String str) {
        updateUiState(state, Objects.equals(str, "all"));
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelSecondary(Function0 action, int idx, int index, Composer composer, int changed) {
        renderPanel(action, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit resolveHandler(Function1 callback) {
        callback.invoke("");
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContent(Function1 callback, AnimatedVisibilityScope animatedVisibilityScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            byte sizeDp = 0;
            Object obj = composer.rememberedValue();
            boolean flag = false;
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                MutableInteractionSource mutableInteractionSource = InteractionSourceKt.MutableInteractionSource();
                composer.updateRememberedValue(mutableInteractionSource);
                item = mutableInteractionSource;
            } else {
                item = obj;
            }
            MutableInteractionSource mutableInteractionSource2 = (MutableInteractionSource) item;
            androidx.compose.runtime.State state = HoverInteractionKt.collectIsHoveredAsState(mutableInteractionSource2, composer, 6);
            long val;
            if (canHandleSnakeMessage(state)) {
                composer.startReplaceGroup(245291815);
                long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer, 6), 0.08F);
                composer.endReplaceGroup();
                val = color;
            } else {
                composer.startReplaceGroup(245292799);
                composer.endReplaceGroup();
                val = ComposeGraphics.colorTransparent();
            }
            androidx.compose.runtime.State state2 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val, null, null, null, composer, 0, 14);
            item = Modifier.Companion;
            sizeDp = 28;
            item = ComposeLayout.size((Modifier) item, ComposeUnits.dp((float) sizeDp));
            sizeDp = 6;
            item = ComposeGraphics.backgroundDefault(ClipKt.clip((Modifier) item, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp))), resolveTimestamp(state2), null, 2);
            MutableInteractionSource mutableInteractionSource3 = mutableInteractionSource2;
            Object item2 = null;
            boolean matched = false;
            Object item3 = null;
            Object item4 = null;
            boolean changed = composer.changed(callback);
            flag = false;
            Object cachedValue = composer.rememberedValue();
            byte sizeDp2 = 0;
            Object item5;
            if (!changed && cachedValue != Composer.Companion.getEmpty()) {
                item5 = cachedValue;
            } else {
                Object item6 = null;
                Object item7 = null;
                boolean matched2 = false;
                Object item8 = null;
                Modifier modifier = (Modifier) item;
                Function0 action = () -> MacroDashboardPanel.resolveHandler(callback);
                item = modifier;
                mutableInteractionSource3 = mutableInteractionSource2;
                item2 = item8;
                matched = matched2;
                item3 = item7;
                item4 = item6;
                composer.updateRememberedValue(action);
                item5 = action;
            }
            Modifier modifier2 = ComposeInteraction.pointerHoverIcon(ComposeInteraction.clickable((Modifier) item, mutableInteractionSource3, (Indication) item2, matched, (String) item3, (Role) item4, (Function0) item5, 28), PointerIcon.Companion.getHand(), false, 2);
            obj = Alignment.Companion.getCenter();
            sizeDp2 = 48;
            flag = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy((Alignment) obj, flag);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier2);
            Painter painter = ComposeImageResources.rememberIconPainter("x", composer, 6);
            long color2 = ThemeColors.INSTANCE.onSurface(composer, 6);
            item = Modifier.Companion;
            byte sizeDp3 = 14;
            Modifier modifier4 = ComposeLayout.size((Modifier) item, ComposeUnits.dp((float) sizeDp3));
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, "Clear", modifier4, color2, composer, 432 | Painter.$stable, 0);
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelAlt(String str, Function1 callback, FocusRequester focusRequester, int idx, Composer composer, int changed) {
        renderPanel(str, callback, focusRequester, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderPanel(Modifier modifier, List list, int idx, String str, String str2, Integer intVal, Function1 callback, int index, int offset, Composer composer, int changed) {
        renderPanel(modifier, list, idx, str, str2, intVal, callback, composer, RecomposeScopeImplKt.updateChangedFlags(index | 1), offset);
        return Unit.INSTANCE;
    }

    public static final Object resolveCount(int idx, SpotlightEntry spotlightEntry) {
        return spotlightEntry.getUniqueId();
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContentAlt(String str, LazyItemScope lazyItemScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            renderPanel(str, composer, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Object resolveCountSecondary(int idx, SpotlightEntry spotlightEntry) {
        return spotlightEntry.getUniqueId();
    }

    public static final Object resolveCountAlt(int idx, SpotlightEntry spotlightEntry) {
        return spotlightEntry.getUniqueId();
    }

    public static final Unit resolveRecentMacros(boolean flag, List list, int idx, List list2, Integer intVal, Function1 callback, String str, LazyListScope lazyListScope) {
        if (flag) {
            ComposeUiReflectBridge.LazyListScope_item$default(lazyListScope, "recent-macros-header", null, MacroDashboardPanel.RecentMacrosHeader.INSTANCE.getComposableLambda(), 2, null);
            List list3 = CollectionsKt.take(list, idx);
            Function2 block = (number, spotlightEntry) -> MacroDashboardPanel.resolveCount(KotlinReflectBridge.unboxInt(number), (SpotlightEntry) spotlightEntry);
            lazyListScope.items(list3.size(), block != null ? new MacroDashboardPanel.ActionCallback(block, list3) : null, new MacroDashboardPanel.SecondaryActionCallback(list3), (((kotlin.jvm.functions.Function4) ComposableLambdaKt.composableLambdaInstance(2039820996, true, new MacroDashboardPanel.CachedActionCallback(list3, intVal, callback)))));
            if (!list2.isEmpty()) {
                ComposeUiReflectBridge.LazyListScope_item$default(lazyListScope, "remaining-keybinds-header", null, ComposableLambdaKt.composableLambdaInstance(1587864938, true, ((kotlin.jvm.functions.Function3) (lazyItemScope, composer, number) -> MacroDashboardPanel.renderContentAlt(str, (androidx.compose.foundation.lazy.LazyItemScope) lazyItemScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue()))), 2, null);
                block = ((kotlin.jvm.functions.Function2) (number, spotlightEntry) -> MacroDashboardPanel.resolveCountSecondary(KotlinReflectBridge.unboxInt(number), (SpotlightEntry) spotlightEntry));
                lazyListScope.items(list2.size(), block != null ? new MacroDashboardPanel.DeferredActionCallback(block, list2) : null, new MacroDashboardPanel.LatestActionCallback(list2), (((kotlin.jvm.functions.Function4) ComposableLambdaKt.composableLambdaInstance(2039820996, true, new MacroDashboardPanel.PendingActionCallback(list2, idx, intVal, callback)))));
            }
        } else {
            Function2 block2 = (number, spotlightEntry) -> MacroDashboardPanel.resolveCountAlt(KotlinReflectBridge.unboxInt(number), (SpotlightEntry) spotlightEntry);
            lazyListScope.items(list.size(), block2 != null ? new MacroDashboardPanel.ExtraActionCallback(block2, list) : null, new MacroDashboardPanel.NextActionCallback(list), (((kotlin.jvm.functions.Function4) ComposableLambdaKt.composableLambdaInstance(2039820996, true, new MacroDashboardPanel.FallbackActionCallback(list, intVal, callback)))));
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelSecondary(Modifier modifier, List list, int idx, String str, String str2, Integer intVal, Function1 callback, int index, int offset, Composer composer, int changed) {
        renderPanel(modifier, list, idx, str, str2, intVal, callback, composer, RecomposeScopeImplKt.updateChangedFlags(index | 1), offset);
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelExtra(String str, Modifier modifier, int idx, int index, Composer composer, int changed) {
        renderPanelAlt(str, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelExtra(String str, int idx, Composer composer, int changed) {
        renderPanel(str, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolveEntry(SpotlightEntry spotlightEntry, GraphicsLayerScope graphicsLayerScope) {
        graphicsLayerScope.setAlpha(spotlightEntry.hasState() ? 1.0F : 0.5F);
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelSecondary(SpotlightEntry spotlightEntry, boolean flag, Function0 action, int idx, Composer composer, int changed) {
        renderPanelExtra(spotlightEntry, flag, action, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelEntry(Modifier modifier, int idx, int index, Composer composer, int changed) {
        renderPanelAlt(modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit renderPanel(Modifier modifier, String str, Painter painter, boolean flag, int idx, int index, Composer composer, int changed) {
        renderPanel(modifier, str, painter, flag, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelAlt(int idx, Composer composer, int changed) {
        renderContent(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelAlt(String str, List list, List list2, int idx, int index, Composer composer, int changed) {
        renderPanel(str, list, list2, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelSecondary(int idx, Composer composer, int changed) {
        renderContentSecondary(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final void renderPanelSecondaryAlt(String str, Composer composer, int idx) {
        renderPanel(str, composer, idx);
    }

    public static final void updateUiStateSecondary(MutableState state, Integer intVal) {
        updateUiStateExtra(state, intVal);
    }

    public static final Integer resolveCountSecondary(MutableState state) {
        return resolveCount(state);
    }

    public static final void updateCallbackSecondary(Function0 action, MutableState state, SpotlightEntry spotlightEntry) {
        updateCallback(action, state, spotlightEntry);
    }

    public static final void updateUiStateSecondaryAlt(MutableState state, boolean flag) {
        updateUiState(state, flag);
    }

    public static final boolean canHandleUiStateSecondary(MutableState state) {
        return canHandleUiState(state);
    }

    public static final int resolveCountSecondary(boolean flag, int idx, int index) {
        return resolveCount(flag, idx, index);
    }

    public static final void renderPanelSecondaryAlt(SpotlightEntry spotlightEntry, boolean flag, Function0 action, Composer composer, int idx) {
        renderPanelExtra(spotlightEntry, flag, action, composer, idx);
    }

    static {
        byte byteVal = 8;
        roundedCornerShape = ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) byteVal));
        byteVal = 8;
        secondaryRoundedCornerShape = ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) byteVal));
        byteVal = 6;
        altRoundedCornerShape = ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) byteVal));
    }

    public static final class ActionCallback implements Function1 {

        public final Function2 biHandler;

        public final List items;

        public ActionCallback(Function2 biHandler2, List items2) {
            this.biHandler = biHandler2;
            this.items = items2;
        }

        public final Object resolveBiHandler(int idx) {
            return this.biHandler.invoke(idx, this.items.get(idx));
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveBiHandler(((Number) obj).intValue());
        }
    }

    public static final class SecondaryActionCallback implements Function1 {

        public final List items;

        public SecondaryActionCallback(List items2) {
            this.items = items2;
        }

        public final Object resolveItems(int idx) {
            this.items.get(idx);
            return null;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveItems(((Number) obj).intValue());
        }
    }

    public static final class AltActionCallback implements Function1 {

        public final List items;

        public final MutableState uiState;

        public final Function0 callback;

        public final MutableState secondaryUiState;

        public AltActionCallback(List items2, MutableState uiState2, Function0 callback2, MutableState secondaryUiState2) {
            this.items = items2;
            this.uiState = uiState2;
            this.callback = callback2;
            this.secondaryUiState = secondaryUiState2;
        }

        public final Boolean resolveFlag(Object obj) {
            SpotlightEntry spotlightEntry = null;
            if (ComposeInteraction.keyEquals(ComposeInteraction.keyEventKey(obj), ComposeKeys.Unknown) && ComposeUiReflectBridge.KeyEvent_desktopKt_getUtf16CodePoint_ZmokQxo(obj) == 47) {
                return true;
            } else {
                long val = ComposeInteraction.keyEventKey(obj);
                boolean flag = ComposeInteraction.keyEquals(val, ComposeKeys.DirectionDown) || ComposeInteraction.keyEquals(val, ComposeKeys.DirectionUp) || ComposeInteraction.keyEquals(val, ComposeKeys.Enter) || ComposeInteraction.keyEquals(val, ComposeKeys.NumPadEnter) || ComposeInteraction.keyEquals(val, ComposeKeys.NumPadDivide) || ComposeInteraction.keyEquals(val, ComposeKeys.Slash);
                if (!flag) {
                    return false;
                } else if (!ComposeUiReflectBridge.KeyEventType_equals_impl0(ComposeUiReflectBridge.KeyEvent_desktopKt_getType_ZmokQxo(obj), ComposeUiReflectBridge.KeyEventType$Companion_getKeyDown_CS__XNY(KeyEventType.Companion))) {
                    return true;
                } else {
                    val = ComposeInteraction.keyEventKey(obj);
                    boolean matched;
                    if (ComposeInteraction.keyEquals(val, ComposeKeys.DirectionDown)) {
                        if (!this.items.isEmpty()) {
                            MutableState uiState2 = this.uiState;
                            Integer intVal = MacroDashboardPanel.resolveCountSecondary(this.uiState);
                            MacroDashboardPanel.updateUiStateSecondary(uiState2, intVal == null ? 0 : (intVal + 1) % this.items.size());
                        }
                        matched = true;
                    } else if (ComposeInteraction.keyEquals(val, ComposeKeys.DirectionUp)) {
                        if (!this.items.isEmpty()) {
                            MutableState uiState3 = this.uiState;
                            Integer intVal2 = MacroDashboardPanel.resolveCountSecondary(this.uiState);
                            MacroDashboardPanel.updateUiStateSecondary(uiState3, intVal2 == null ? CollectionsKt.getLastIndex(this.items) : (intVal2 - 1 + this.items.size()) % this.items.size());
                        }
                        matched = true;
                    } else if (ComposeInteraction.keyEquals(val, ComposeKeys.Enter) || ComposeInteraction.keyEquals(val, ComposeKeys.NumPadEnter)) {
                        label79: {
                            Integer intVal3 = MacroDashboardPanel.resolveCountSecondary(this.uiState);
                            if (intVal3 != null) {
                                List items2 = this.items;
                                int idx = intVal3.intValue();
                                SpotlightEntry orNull = (SpotlightEntry) CollectionsKt.getOrNull(items2, idx);
                                if (orNull != null) {
                                    spotlightEntry = orNull;
                                    break label79;
                                }
                            }
                            spotlightEntry = (SpotlightEntry) CollectionsKt.firstOrNull(this.items);
                        }
                        SpotlightEntry spotlightEntry2 = spotlightEntry;
                        if (spotlightEntry2 != null) {
                            Function0 callback2 = this.callback;
                            MutableState uiState4 = this.uiState;
                            MacroDashboardPanel.updateCallbackSecondary(callback2, uiState4, spotlightEntry2);
                        }
                        matched = true;
                    } else if (!ComposeInteraction.keyEquals(val, ComposeKeys.Slash) && !ComposeInteraction.keyEquals(val, ComposeKeys.NumPadDivide)) {
                        matched = false;
                    } else {
                        MacroDashboardPanel.updateUiStateSecondaryAlt(this.secondaryUiState, !MacroDashboardPanel.canHandleUiStateSecondary(this.secondaryUiState));
                        matched = true;
                    }
                    return matched;
                }
            }
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveFlag(ComposeUiReflectBridge.KeyEvent_unbox_impl((KeyEvent) obj));
        }
    }

    public static final class FallbackActionCallback implements Function4 {

        public final List items;

        public final Integer count;

        public final Function1 handler;

        public FallbackActionCallback(List items2, Integer count2, Function1 handler2) {
            this.items = items2;
            this.count = count2;
            this.handler = handler2;
        }

        @Composable
        public final void renderPanel(LazyItemScope lazyItemScope, int idx, Composer composer, int changed) {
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
                SpotlightEntry spotlightEntry = (SpotlightEntry) obj;
                composer.startReplaceGroup(-1762458663);
                SpotlightEntry spotlightEntry2 = spotlightEntry;
                boolean flag = this.count != null && idx == this.count;
                boolean matched = composer.changed(this.handler) | ((index2 & 896 ^ 384) > 256 && composer.changedInstance(spotlightEntry) || (index2 & 384) == 256);
                Object cachedValue = composer.rememberedValue();
                if (!matched && cachedValue != Composer.Companion.getEmpty()) {
                    obj = cachedValue;
                } else {
                    boolean matched2 = flag;
                    Function0 previousActionCallback = new MacroDashboardPanel.PreviousActionCallback(this.handler, spotlightEntry);
                    spotlightEntry2 = spotlightEntry;
                    flag = matched2;
                    composer.updateRememberedValue(previousActionCallback);
                    obj = previousActionCallback;
                }
                MacroDashboardPanel.renderPanelSecondaryAlt(spotlightEntry2, flag, (Function0) obj, composer, KeybindSetting.STABILITY_FLAGS | 14 & index2 >> 6);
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
            this.renderPanel((LazyItemScope) obj, ((Number) obj2).intValue(), (Composer) obj3, ((Number) obj4).intValue());
            return Unit.INSTANCE;
        }
    }

    public static final class ExtraActionCallback implements Function1 {

        public final Function2 biHandler;

        public final List items;

        public ExtraActionCallback(Function2 biHandler2, List items2) {
            this.biHandler = biHandler2;
            this.items = items2;
        }

        public final Object resolveBiHandler(int idx) {
            return this.biHandler.invoke(idx, this.items.get(idx));
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveBiHandler(((Number) obj).intValue());
        }
    }

    public static final class AuxiliaryActionCallback implements Function0 {

        public final Function1 handler;

        public final SpotlightEntry entry;

        public AuxiliaryActionCallback(Function1 handler2, SpotlightEntry entry2) {
            this.handler = handler2;
            this.entry = entry2;
        }

        public final void updateHandler() {
            this.handler.invoke(this.entry);
        }

        @Override
        public Object invoke() {
            this.updateHandler();
            return Unit.INSTANCE;
        }
    }


    public static final class ExtendedActionCallback implements Function0 {

        public final Function1 handler;

        public final SpotlightEntry entry;

        public ExtendedActionCallback(Function1 handler2, SpotlightEntry entry2) {
            this.handler = handler2;
            this.entry = entry2;
        }

        public final void updateHandler() {
            this.handler.invoke(this.entry);
        }

        @Override
        public Object invoke() {
            this.updateHandler();
            return Unit.INSTANCE;
        }
    }

    public static final class InvokeAndCloseRef extends FunctionReferenceImpl implements Function1 {

        public final Function0 callback;

        public final MutableState uiState;

        public InvokeAndCloseRef(Function0 callback2, MutableState uiState2) {
            super(1, Kotlin.class, "invokeAndClose", "CommandPalette$invokeAndClose(Lkotlin/jvm/functions/Function0;Landroidx/compose/runtime/MutableState;Lzip/nebula/client/ui/screen/SpotlightEntry;)V", 0);
            this.callback = callback2;
            this.uiState = uiState2;
        }

        public final void setCallback(SpotlightEntry spotlightEntry) {
            MacroDashboardPanel.updateCallbackSecondary(this.callback, this.uiState, spotlightEntry);
        }

        @Override
        public Object invoke(Object obj) {
            this.setCallback((SpotlightEntry) obj);
            return Unit.INSTANCE;
        }
    }

    public static final class DeferredActionCallback implements Function1 {

        public final Function2 biHandler;

        public final List items;

        public DeferredActionCallback(Function2 biHandler2, List items2) {
            this.biHandler = biHandler2;
            this.items = items2;
        }

        public final Object resolveBiHandler(int idx) {
            return this.biHandler.invoke(idx, this.items.get(idx));
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveBiHandler(((Number) obj).intValue());
        }
    }

    public static final class PendingActionCallback implements Function4 {

        public final List items;

        public final int count;

        public final Integer secondaryCount;

        public final Function1 handler;

        public PendingActionCallback(List items2, int count2, Integer secondaryCount2, Function1 handler2) {
            this.items = items2;
            this.count = count2;
            this.secondaryCount = secondaryCount2;
            this.handler = handler2;
        }

        @Composable
        public final void renderPanel(LazyItemScope lazyItemScope, int idx, Composer composer, int changed) {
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
                SpotlightEntry spotlightEntry = (SpotlightEntry) obj;
                composer.startReplaceGroup(2027203332);
                SpotlightEntry spotlightEntry2 = spotlightEntry;
                boolean flag = this.secondaryCount != null && this.count + idx == this.secondaryCount;
                boolean matched = composer.changed(this.handler) | ((index2 & 896 ^ 384) > 256 && composer.changedInstance(spotlightEntry) || (index2 & 384) == 256);
                Object cachedValue = composer.rememberedValue();
                if (!matched && cachedValue != Composer.Companion.getEmpty()) {
                    obj = cachedValue;
                } else {
                    boolean matched2 = flag;
                    Function0 auxiliaryActionCallback = new MacroDashboardPanel.AuxiliaryActionCallback(this.handler, spotlightEntry);
                    spotlightEntry2 = spotlightEntry;
                    flag = matched2;
                    composer.updateRememberedValue(auxiliaryActionCallback);
                    obj = auxiliaryActionCallback;
                }
                MacroDashboardPanel.renderPanelSecondaryAlt(spotlightEntry2, flag, (Function0) obj, composer, KeybindSetting.STABILITY_FLAGS | 14 & index2 >> 6);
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
            this.renderPanel((LazyItemScope) obj, ((Number) obj2).intValue(), (Composer) obj3, ((Number) obj4).intValue());
            return Unit.INSTANCE;
        }
    }

    public static final class SecondaryAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final FocusRequester focusRequester;

        public SecondaryAsyncTask(FocusRequester focusRequester2, Continuation continuation) {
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
            return new MacroDashboardPanel.SecondaryAsyncTask(this.focusRequester, continuation);
        }

        public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((MacroDashboardPanel.SecondaryAsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    public static final class CachedActionCallback implements Function4 {

        public final List items;

        public final Integer count;

        public final Function1 handler;

        public CachedActionCallback(List items2, Integer count2, Function1 handler2) {
            this.items = items2;
            this.count = count2;
            this.handler = handler2;
        }

        @Composable
        public final void renderPanel(LazyItemScope lazyItemScope, int idx, Composer composer, int changed) {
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
                SpotlightEntry spotlightEntry = (SpotlightEntry) obj;
                composer.startReplaceGroup(-492299198);
                SpotlightEntry spotlightEntry2 = spotlightEntry;
                boolean flag = this.count != null && idx == this.count;
                boolean matched = composer.changed(this.handler) | ((index2 & 896 ^ 384) > 256 && composer.changedInstance(spotlightEntry) || (index2 & 384) == 256);
                Object cachedValue = composer.rememberedValue();
                if (!matched && cachedValue != Composer.Companion.getEmpty()) {
                    obj = cachedValue;
                } else {
                    boolean matched2 = flag;
                    Function0 extendedActionCallback = new MacroDashboardPanel.ExtendedActionCallback(this.handler, spotlightEntry);
                    spotlightEntry2 = spotlightEntry;
                    flag = matched2;
                    composer.updateRememberedValue(extendedActionCallback);
                    obj = extendedActionCallback;
                }
                MacroDashboardPanel.renderPanelSecondaryAlt(spotlightEntry2, flag, (Function0) obj, composer, KeybindSetting.STABILITY_FLAGS | 14 & index2 >> 6);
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
            this.renderPanel((LazyItemScope) obj, ((Number) obj2).intValue(), (Composer) obj3, ((Number) obj4).intValue());
            return Unit.INSTANCE;
        }
    }

    public static final class LatestActionCallback implements Function1 {

        public final List items;

        public LatestActionCallback(List items2) {
            this.items = items2;
        }

        public final Object resolveItems(int idx) {
            this.items.get(idx);
            return null;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveItems(((Number) obj).intValue());
        }
    }

    public static final class AltAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final MutableState uiState;

        public final List items;

        public AltAsyncTask(MutableState uiState2, List items2, Continuation continuation) {
            super(2, continuation);
            this.uiState = uiState2;
            this.items = items2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    MutableState uiState2 = this.uiState;
                    Integer intVal = MacroDashboardPanel.resolveCountSecondary(this.uiState);
                    if (intVal != null) {
                        Integer intVal2 = intVal;
                        List items2 = this.items;
                        int idx = intVal2.intValue();
                        MutableState state = uiState2;
                        boolean flag = (0 <= idx) && (idx < items2.size());
                        uiState2 = state;
                        intVal = flag ? intVal2 : null;
                    } else {
                        intVal = null;
                    }
                    MacroDashboardPanel.updateUiStateSecondary(uiState2, intVal);
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new MacroDashboardPanel.AltAsyncTask(this.uiState, this.items, continuation);
        }

        public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((MacroDashboardPanel.AltAsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    public static final class PreviousActionCallback implements Function0 {

        public final Function1 handler;

        public final SpotlightEntry entry;

        public PreviousActionCallback(Function1 handler2, SpotlightEntry entry2) {
            this.handler = handler2;
            this.entry = entry2;
        }

        public final void updateHandler() {
            this.handler.invoke(this.entry);
        }

        @Override
        public Object invoke() {
            this.updateHandler();
            return Unit.INSTANCE;
        }
    }

    public static final class NextActionCallback implements Function1 {

        public final List items;

        public NextActionCallback(List items2) {
            this.items = items2;
        }

        public final Object resolveItems(int idx) {
            this.items.get(idx);
            return null;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveItems(((Number) obj).intValue());
        }
    }


   public final static class RecentMacrosHeader {
      public static final MacroDashboardPanel.RecentMacrosHeader INSTANCE = new MacroDashboardPanel.RecentMacrosHeader();
      public static Function3 composableLambda = ComposableLambdaKt.composableLambdaInstance(-1028856497, false, ((kotlin.jvm.functions.Function3) (lazyItemScope, composer, number) -> MacroDashboardPanel.RecentMacrosHeader.renderRecentMacros((androidx.compose.foundation.lazy.LazyItemScope) lazyItemScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public final Function3 getComposableLambda() {
         return composableLambda;
      }

      @Composable
      @ComposableTarget(
         applier = "androidx.compose.ui.UiComposable"
      )
      public static final Unit renderRecentMacros(LazyItemScope lazyItemScope, Composer composer, int idx) {
         if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            MacroDashboardPanel.renderPanelSecondaryAlt("Recent macros", composer, 6);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }
   }
}
