package zip.nebula.client.ui.screen.settings;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.animation.AnimatedVisibilityKt;
import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.animation.core.EasingKt;
import androidx.compose.animation.core.InfiniteRepeatableSpec;
import androidx.compose.animation.core.InfiniteTransition;
import androidx.compose.animation.core.InfiniteTransitionKt;
import androidx.compose.animation.core.RepeatMode;
import androidx.compose.foundation.ScrollKt;
import androidx.compose.foundation.ScrollState;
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
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.layout.SizeKt;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.foundation.shape.RoundedCornerShapeKt;
import androidx.compose.foundation.text.KeyboardOptions;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableInferredTarget;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.ComposablesKt;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Horizontal;
import androidx.compose.ui.ComposedModifierKt;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.draw.DrawModifierKt;
import androidx.compose.ui.draw.ShadowKt;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.graphics.GraphicsLayerModifierKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.graphics.Shape;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import androidx.compose.ui.graphics.drawscope.Stroke;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.graphics.shadow.Shadow;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.LayoutModifierKt;
import androidx.compose.ui.layout.Measurable;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.layout.MeasureResult;
import androidx.compose.ui.layout.MeasureScope;
import androidx.compose.ui.layout.Placeable;
import androidx.compose.ui.layout.Placeable.PlacementScope;
import androidx.compose.ui.node.ComposeUiNode;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.input.KeyboardType;
import androidx.compose.ui.text.input.PasswordVisualTransformation;
import androidx.compose.ui.text.input.VisualTransformation;
import androidx.compose.ui.text.style.TextOverflow;
import androidx.compose.ui.unit.Constraints;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.EmptyCoroutineContext;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KFunction;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CoroutineScope;
import zip.nebula.client.network.proxy.ProxyEntry;
import zip.nebula.client.network.proxy.ProxyEntryState;
import zip.nebula.client.network.proxy.ProxyListViewModel;
import zip.nebula.client.network.proxy.ProxyProbeState;
import zip.nebula.client.network.proxy.ProxyProtocol;
import zip.nebula.client.network.proxy.ProxyStore;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.ButtonStyleVariant;
import zip.nebula.client.ui.widget.input.ChipItem;
import zip.nebula.client.ui.widget.core.CustomScrollbarContainer;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.ui.widget.core.ThemedScrollbars;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
public final class ProxyManagerPanel {

    public static final long timestamp = ColorKt.Color(4280468830L);

    public static final long secondaryTimestamp = ColorKt.Color(4294286859L);

    public static final RoundedCornerShape roundedCornerShape;

    public static final long TIMEOUT_DURATION = DurationKt.toDuration(600, DurationUnit.MILLISECONDS);

    static final String resolveText(String str) {
        String trimmed = StringsKt.substringAfter(str, ": ", str);
        Object text;
        if (trimmed.length() > 0) {
            StringBuilder sb = new StringBuilder();
            char ch = trimmed.charAt(0);
            StringBuilder stringBuilder = sb;
            byte sizeDp = 0;
            StringBuilder stringBuilder2 = stringBuilder.append(String.valueOf(ch).toUpperCase(Locale.ROOT));
            sizeDp = 1;
            text = stringBuilder2.append(trimmed.substring(sizeDp)).toString();
        } else {
            text = trimmed;
        }
        Object text2 = ((String) text);
        if (StringsKt.isBlank(((CharSequence) text2))) {
            text = "Unknown error";
        } else {
            text = ((text2));
        }
        return ((String) text);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderPanel(Function0 action, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(442365633);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changedInstance(action) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            byte sizeDp = 0;
            byte sizeDp2 = 0;
            byte sizeDp3 = 0;
            final Composer _scopeComposer = composer2;
            Object remembered = ComposeStateUtils.remember(composer2, () -> EffectsKt.createCompositionCoroutineScope(EmptyCoroutineContext.INSTANCE, _scopeComposer));
            CoroutineScope scope2 = (CoroutineScope) remembered;
            sizeDp = 0;
            sizeDp2 = 0;
            Object cachedValue = composer2.rememberedValue();
            byte sizeDp4 = 0;
            if (cachedValue == Composer.Companion.getEmpty()) {
                ProxyListViewModel proxyListViewModel = new ProxyListViewModel(scope2);
                composer2.updateRememberedValue(proxyListViewModel);
                remembered = proxyListViewModel;
            } else {
                remembered = cachedValue;
            }
            ProxyListViewModel proxyListViewModel2 = (ProxyListViewModel) remembered;
            remembered = Unit.INSTANCE;
            sizeDp = ((composer2.changedInstance(proxyListViewModel2)) ? (byte) 1 : (byte) 0);
            sizeDp2 = 0;
            cachedValue = composer2.rememberedValue();
            sizeDp4 = 0;
            Object item;
            if (((sizeDp) == 0) && cachedValue != Composer.Companion.getEmpty()) {
                item = cachedValue;
            } else {
                Unit unit = (Unit) remembered;
                item = new ProxyManagerPanel.AsyncTask(proxyListViewModel2, null);
                remembered = unit;
                Function2 block = (Function2) item;
                composer2.updateRememberedValue(block);
                item = block;
            }
            EffectsKt.LaunchedEffect(remembered, (Function2) item, composer2, 6);
            remembered = Modifier.Companion;
            short mask = 24;
            sizeDp = 0;
            remembered = ComposeLayout.paddingAll((Modifier) remembered, ComposeUnits.dp((float) mask));
            mask = 1100;
            sizeDp = 0;
            remembered = ComposeLayout.widthIn((Modifier) remembered, 0.0F, ComposeUnits.dp((float) mask), 1);
            mask = 700;
            sizeDp = 0;
            remembered = SizeKt.fillMaxHeight(SizeKt.fillMaxWidth(ComposeLayout.heightIn((Modifier) remembered, 0.0F, ComposeUnits.dp((float) mask), 1), 0.9F), 0.88F);
            item = roundedCornerShape;
            sizeDp = 23;
            sizeDp2 = 0;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            sizeDp2 = 14;
            float dpSize2 = ComposeUnits.dp((float) sizeDp2);
            long color = ThemeColors.INSTANCE.scrim(composer2, 6);
            sizeDp3 = 0;
            float dpSize3 = ComposeUnits.dp((float) sizeDp3);
            byte sizeDp5 = 0;
            float dpSize4 = ComposeUnits.dp((float) sizeDp5);
            long val = (long) Float.floatToRawIntBits(dpSize3);
            long val2 = (long) Float.floatToRawIntBits(dpSize4);
            long val3 = ComposeTextUnitReflectBridge.DpOffset_constructor_impl(val << 32 | val2 & 4294967295L);
            remembered = ComposeGraphics.backgroundDefault(ClipKt.clip(ShadowKt.dropShadow((Modifier) remembered, (Shape) item, KotlinReflectBridge.newSynthetic(Shadow.class, "(FLandroidx/compose/ui/graphics/Brush;FJFIILkotlin/jvm/internal/DefaultConstructorMarker;)V", dpSize, color, dpSize2, val3, 0.387F, 0, 32, null)), roundedCornerShape), ThemeColors.INSTANCE.background(composer2, 6), null, 2);
            byte sizeDp6 = 1;
            Modifier modifier = ComposeGraphics.border((Modifier) remembered, ComposeUnits.dp((float) sizeDp6), ThemeColors.INSTANCE.divider(composer2, 6), roundedCornerShape);
            sizeDp4 = 0;
            Vertical top = Arrangement.INSTANCE.getTop();
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(top, start, composer2, 14 & sizeDp4 >> 3 | 112 & sizeDp4 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            ColumnScope columnScope = ColumnScopeInstance.INSTANCE;
            composer2.startReplaceGroup(-1273704837);
            renderPanel(proxyListViewModel2, action, composer2, 112 & index << 3);
            NebulaUiPrimitives.renderSection(null, composer2, 0, 1);
            if (proxyListViewModel2.getObservableList().isEmpty()) {
                composer2.startReplaceGroup(-1273626408);
                NebulaUiPrimitives.renderSectionAlt("wifi", "No proxies yet", "Add a SOCKS or HTTP proxy to route your connection through it.", null, ComposableLambdaKt.rememberComposableLambda(-1726446041, true, ((kotlin.jvm.functions.Function3) (rowScope, composer, number) -> ProxyManagerPanel.renderContent(proxyListViewModel2, (androidx.compose.foundation.layout.RowScope) rowScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 25014, 8);
                composer2.endReplaceGroup();
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1273258345);
                composer2.endReplaceGroup();
                Modifier modifier3 = ComposeLayout.fillMaxWidth(ComposeLayout.columnWeight(columnScope, Modifier.Companion, 1.0F, false, 2), 0.0F, 1);
                byte sizeDp7 = 0;
                androidx.compose.foundation.layout.Arrangement.Horizontal start2 = Arrangement.INSTANCE.getStart();
                androidx.compose.ui.Alignment.Vertical top2 = Alignment.Companion.getTop();
                MeasurePolicy measurePolicy2 = RowKt.rowMeasurePolicy(start2, top2, composer2, 14 & sizeDp7 >> 3 | 112 & sizeDp7 >> 3);
                ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier3);
                RowScope rowScope2 = RowScopeInstance.INSTANCE;
                item = Modifier.Companion;
                short mask2 = 320;
                renderPanel(proxyListViewModel2, ComposeLayout.fillMaxHeight(ComposeLayout.width((Modifier) item, ComposeUnits.dp((float) mask2)), 0.0F, 1), composer2, 48, 0);
                remembered = Modifier.Companion;
                byte sizeDp8 = 1;
                BoxKt.Box(ComposeGraphics.backgroundDefault(ComposeLayout.fillMaxHeight(ComposeLayout.width((Modifier) remembered, ComposeUnits.dp((float) sizeDp8)), 0.0F, 1), ThemeColors.INSTANCE.divider(composer2, 6), null, 2), composer2, 0);
                ProxyEntryState state = proxyListViewModel2.getState();
                if (state != null) {
                    composer2.startReplaceGroup(-250645053);
                    composer2.startMovableGroup(-700821441, state.getIndex());
                    renderPanelAlt(proxyListViewModel2, state, ComposeLayout.fillMaxHeight(ComposeLayout.rowWeight(rowScope2, Modifier.Companion, 1.0F, false, 2), 0.0F, 1), composer2, 0, 0);
                    composer2.endMovableGroup();
                    composer2.endReplaceGroup();
                } else {
                    composer2.startReplaceGroup(-250453566);
                    NebulaUiPrimitives.renderSectionAlt("wifi", "No proxy selected", "Pick a proxy on the left to edit or test it.", ComposeLayout.rowWeight(rowScope2, Modifier.Companion, 1.0F, false, 2), null, composer2, 438, 16);
                    composer2.endReplaceGroup();
                }
                composer2.endNode();
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ProxyManagerPanel.renderPanelSecondary(action, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderPanel(ProxyListViewModel proxyListViewModel, Function0 action, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(567152831);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changedInstance(proxyListViewModel) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(action) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            ProxyEntryState statePrimary = proxyListViewModel.getStatePrimary();
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp = 58;
            modifier = ComposeGraphics.backgroundDefault(ComposeLayout.height(modifier, ComposeUnits.dp((float) sizeDp)), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.surface(composer2, 6), 0.88F), null, 2);
            sizeDp = 20;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            sizeDp = 12;
            Modifier modifier2 = ComposeLayout.paddingLTRB(modifier, dpSize, 0.0F, ComposeUnits.dp((float) sizeDp), 0.0F, 10);
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp2 = 12;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
            androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = horizontalOrVertical;
            short mask = 432;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            Painter painter = ComposeImageResources.rememberIconPainter("wifi", composer2, 6);
            long color = ThemeColors.INSTANCE.primary(composer2, 6);
            modifier = Modifier.Companion;
            byte sizeDp3 = 18;
            Modifier modifier4 = ComposeLayout.size(modifier, ComposeUnits.dp((float) sizeDp3));
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, null, modifier4, color, composer2, 432 | Painter.$stable, 0);
            TextStyle title_style = NebulaTypography.INSTANCE.getTITLE_STYLE();
            color = ThemeColors.INSTANCE.onBackground(composer2, 6);
            long sp = TextUnitKt.getSp(20);
            long sp2 = TextUnitKt.getSp(24);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk("Proxies", null, color, null, sp, null, null, null, 0L, null, null, sp2, 0, false, 0, 0, null, title_style, composer2, 24582, 48, 129002);
            modifier = Modifier.Companion;
            byte sizeDp4 = 16;
            boolean matched = false;
            modifier = ComposeLayout.height(modifier, ComposeUnits.dp((float) sizeDp4));
            byte sizeDp5 = 1;
            matched = false;
            BoxKt.Box(ComposeGraphics.backgroundDefault(ComposeLayout.width(modifier, ComposeUnits.dp((float) sizeDp5)), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.4F), null, 2), composer2, 0);
            renderPanel(statePrimary != null ? proxyListViewModel.getState(statePrimary) : null, statePrimary != null, 0, composer2, 0, 4);
            String str = statePrimary != null ? "On \u00b7 via " + statePrimary.getStatus().getName() : "Off \u00b7 connecting directly";
            TextStyle subtitle_style = NebulaTypography.INSTANCE.getSUBTITLE_STYLE();
            long color2 = ThemeColors.INSTANCE.onSurface(composer2, 6);
            long sp3 = TextUnitKt.getSp(13);
            long sp4 = TextUnitKt.getSp(16);
            int index2 = ComposeGraphics.textOverflowEllipsis();
            Modifier modifier5 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, modifier5, color2, null, sp3, null, null, null, 0L, null, null, sp4, index2, false, 1, 0, null, subtitle_style, composer2, 24576, 25008, 108520);
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            color = ThemeColors.INSTANCE.onSurface(composer2, 6);
            sp = TextUnitKt.getSp(13);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk("Use proxy", null, color, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style, composer2, 24582, 0, 131050);
            boolean isState = proxyListViewModel.isState();
            matched = composer2.changedInstance(proxyListViewModel);
            modifier4 = (Modifier) composer2.rememberedValue();
            Object obj;
            if (!matched && modifier4 != Composer.Companion.getEmpty()) {
                obj = modifier4;
            } else {
                boolean matched2 = isState;
                kotlin.jvm.functions.Function1 setProxiesEnabledRef = ((kotlin.jvm.functions.Function1) objVal -> { ((ProxyListViewModel) proxyListViewModel).applyEnabled(((Boolean) objVal)); return kotlin.Unit.INSTANCE; });
                isState = matched2;
                composer2.updateRememberedValue(setProxiesEnabledRef);
                obj = setProxiesEnabledRef;
            }
            NebulaUiPrimitives.renderSection(isState, (Function1) obj, null, !proxyListViewModel.getObservableList().isEmpty(), composer2, 0, 4);
            modifier = Modifier.Companion;
            byte sizeDp6 = 4;
            matched = false;
            SpacerKt.Spacer(ComposeLayout.width(modifier, ComposeUnits.dp((float) sizeDp6)), composer2, 6);
            NebulaUiPrimitives.renderSectionAlt("x", "Close", action, null, false, false, false, 0.0F, 0.0F, composer2, 54 | 896 & index << 3, 504);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ProxyManagerPanel.renderPanelAlt(proxyListViewModel, action, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderPanel(ProxyListViewModel proxyListViewModel, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        ProxyPanelSections.renderPanel(proxyListViewModel, modifier, composer2, idx, defaultFlags);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderPanel(ProxyEntryState proxyEntryState, ProxyProbeState proxyProbeState, boolean flag, boolean flag2, Function0 action, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(485664488);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(proxyEntryState) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= ((idx & 64) == 0 ? composer2.changed(proxyProbeState) : composer2.changedInstance(proxyProbeState)) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(flag) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changed(flag2) ? 2048 : 1024;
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
            long val;
            if (flag) {
                composer2.startReplaceGroup(-1427850182);
                long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.1F);
                composer2.endReplaceGroup();
                val = color;
            } else if (canHandleSnakeMessage(state)) {
                composer2.startReplaceGroup(-1427848133);
                long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.05F);
                composer2.endReplaceGroup();
                val = color2;
            } else {
                composer2.startReplaceGroup(-1427846669);
                composer2.endReplaceGroup();
                val = ComposeGraphics.colorTransparent();
            }
            androidx.compose.runtime.State state2 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val, null, null, null, composer2, 0, 14);
            long val2;
            if (flag) {
                composer2.startReplaceGroup(-1427843627);
                long color3 = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
                val2 = color3;
            } else {
                composer2.startReplaceGroup(-1427842637);
                long color4 = ThemeColors.INSTANCE.onBackground(composer2, 6);
                composer2.endReplaceGroup();
                val2 = color4;
            }
            androidx.compose.runtime.State state3 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val2, null, null, null, composer2, 0, 14);
            item = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            sizeDp = 8;
            item = ComposeInteraction.pointerHoverIcon(ComposeInteraction.clickable(ComposeGraphics.backgroundDefault(ClipKt.clip((Modifier) item, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp))), resolveTimestamp(state2), null, 2), mutableInteractionSource2, null, false, null, null, action, 28), PointerIcon.Companion.getHand(), false, 2);
            sizeDp = 12;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            sizeDp = 10;
            obj = ComposeLayout.paddingHV((Modifier) item, dpSize, ComposeUnits.dp((float) sizeDp));
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp2 = 10;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
            androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = horizontalOrVertical;
            short mask = 432;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, (Modifier) obj);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            renderPanel(proxyProbeState, false, 0, composer2, 14 & index >> 3, 6);
            Modifier modifier2 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            byte sizeDp3 = 1;
            Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp3));
            byte sizeDp4 = 48;
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy2 = ColumnKt.columnMeasurePolicy(vertical, start, composer2, 14 & sizeDp4 >> 3 | 112 & sizeDp4 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier2);
            CharSequence name = proxyEntryState.getStatus().getName();
            if (StringsKt.isBlank(name)) {
                item = "Unnamed proxy";
            } else {
                item = name;
            }
            String str = (String) item;
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long val3 = resolveTimestampSecondary(state3);
            long sp = TextUnitKt.getSp(13);
            long sp2 = TextUnitKt.getSp(17);
            int index2 = ComposeGraphics.textOverflowEllipsis();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, val3, null, sp, null, null, null, 0L, null, null, sp2, index2, false, 1, 0, null, body_medium_style, composer2, 24576, 25008, 108522);
            str = proxyEntryState.getStatus().getHost() + ":" + proxyEntryState.getStatus().getPort() + " \u00b7 " + proxyEntryState.getStatus().getType().name();
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            val3 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.7F);
            sp = TextUnitKt.getSp(11);
            sp2 = TextUnitKt.getSp(14);
            index2 = ComposeGraphics.textOverflowEllipsis();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, val3, null, sp, null, null, null, 0L, null, null, sp2, index2, false, 1, 0, null, body_style, composer2, 24576, 25008, 108522);
            composer2.endNode();
            if (flag2) {
                composer2.startReplaceGroup(-1694195364);
                NebulaUiPrimitives.renderSection("IN USE", ThemeColors.INSTANCE.primary(composer2, 6), null, composer2, 6, 4);
                composer2.endReplaceGroup();
            } else if (proxyProbeState instanceof ProxyProbeState.Reachable) {
                composer2.startReplaceGroup(-1694192294);
                renderPanelAlt(((ProxyProbeState.Reachable) proxyProbeState).getPing() + " ms", timestamp, composer2, 48);
                composer2.endReplaceGroup();
            } else if (proxyProbeState instanceof ProxyProbeState.Unreachable) {
                composer2.startReplaceGroup(-1694189227);
                renderPanelAlt("Failed", ThemeColors.INSTANCE.error(composer2, 6), composer2, 6);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-980209162);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ProxyManagerPanel.renderPanel(proxyEntryState, proxyProbeState, flag, flag2, action, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderPanelAlt(String str, long longVal, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1907304233);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(longVal) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long sp = TextUnitKt.getSp(11);
            long sp2 = TextUnitKt.getSp(14);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, longVal, null, sp, null, null, null, 0L, null, null, sp2, 0, false, 0, 0, null, body_medium_style, composer2, 24576 | 14 & index | 896 & index << 3, 48, 129002);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ProxyManagerPanel.renderPanelExtra(str, longVal, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderPanel(ProxyProbeState proxyProbeState, boolean flag, int idx, Composer composer2, int changed, int defaultFlags) {
        composer2 = composer2.startRestartGroup(1644386963);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (((changed & 8) == 0 ? composer2.changed(proxyProbeState) : composer2.changedInstance(proxyProbeState)) ? 4 : 2);
        }
        if ((defaultFlags & 2) != 0) {
            index |= 48;
        } else if ((changed & 48) == 0) {
            index |= composer2.changed(flag) ? 32 : 16;
        }
        if ((defaultFlags & 4) != 0) {
            index |= 384;
        } else if ((changed & 384) == 0) {
            index |= composer2.changed(idx) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            if ((defaultFlags & 2) != 0) {
                flag = true;
            }
            if ((defaultFlags & 4) != 0) {
                idx = 8;
            }
            long val;
            if (!flag || proxyProbeState == null || Objects.equals(proxyProbeState, ProxyProbeState.Unknown.INSTANCE)) {
                composer2.startReplaceGroup(-292087098);
                long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.35F);
                composer2.endReplaceGroup();
                val = color;
            } else if (Objects.equals(proxyProbeState, ProxyProbeState.Testing.INSTANCE)) {
                composer2.startReplaceGroup(-292085153);
                composer2.endReplaceGroup();
                val = secondaryTimestamp;
            } else if (proxyProbeState instanceof ProxyProbeState.Reachable) {
                composer2.startReplaceGroup(-292083361);
                composer2.endReplaceGroup();
                val = timestamp;
            } else {
                composer2.startReplaceGroup(-292082055);
                long color2 = ThemeColors.INSTANCE.error(composer2, 6);
                composer2.endReplaceGroup();
                val = color2;
            }
            long val2 = val;
            androidx.compose.runtime.State state = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val2, ComposeInteraction.tween(250, 0, null, 6), null, null, composer2, 48, 12);
            float amount;
            if (Objects.equals(proxyProbeState, ProxyProbeState.Testing.INSTANCE) && flag) {
                composer2.startReplaceGroup(-464468929);
                InfiniteTransition infiniteTransition = InfiniteTransitionKt.rememberInfiniteTransition(null, composer2, 0, 1);
                androidx.compose.runtime.State state2 = InfiniteTransitionKt.animateFloat(infiniteTransition, 1.0F, 0.35F, ComposeUiReflectBridge.AnimationSpecKt_infiniteRepeatable_9IiC70o$default(ComposeInteraction.tween(550, 0, EasingKt.getFastOutSlowInEasing(), 2), RepeatMode.Reverse, 0L, 4, null), null, composer2, 432 | InfiniteTransition.$stable | InfiniteRepeatableSpec.$stable << 9, 8);
                float amount2 = resolveFactor(state2);
                composer2.endReplaceGroup();
                amount = amount2;
            } else {
                composer2.startReplaceGroup(601182443);
                composer2.endReplaceGroup();
                amount = 1.0F;
            }
            float amount3 = amount;
            Modifier Companion = Modifier.Companion;
            boolean matched = false;
            Modifier modifier = ComposeLayout.size(Companion, ComposeUnits.dp((float) idx));
            matched = composer2.changed(amount3);
            Object remembered = ComposeStateUtils.remember(composer2, matched, () -> ((kotlin.jvm.functions.Function1) graphicsLayerScope -> ProxyManagerPanel.resolveFactor(amount3, (androidx.compose.ui.graphics.GraphicsLayerScope) graphicsLayerScope)));
            BoxKt.Box(ComposeGraphics.backgroundDefault(ClipKt.clip(GraphicsLayerModifierKt.graphicsLayer(modifier, (Function1) remembered), RoundedCornerShapeKt.getCircleShape()), resolveTimestampAlt(state), null, 2), composer2, 0);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final boolean captured2 = flag;
            final int captured3 = idx;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ProxyManagerPanel.renderPanelAlt(proxyProbeState, captured2, captured3, changed, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderPanelAlt(ProxyListViewModel proxyListViewModel, ProxyEntryState proxyEntryState, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        ProxyPanelSections.renderPanelAlt(proxyListViewModel, proxyEntryState, modifier, composer2, idx, defaultFlags);
    }

    @Composable
    @ComposableInferredTarget(scheme = "[androidx.compose.ui.UiComposable[androidx.compose.ui.UiComposable]]")
    static final void renderPanelExtra(String str, String str2, Function2 block, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(440581388);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((defaultFlags & 2) != 0) {
            index |= 48;
        } else if ((idx & 48) == 0) {
            index |= composer2.changed(str2) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(block) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            if ((defaultFlags & 2) != 0) {
                str2 = null;
            }
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp = 20;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            sizeDp = 12;
            Modifier modifier2 = ComposeLayout.paddingHV(modifier, dpSize, ComposeUnits.dp((float) sizeDp));
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp2 = 16;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
            androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = horizontalOrVertical;
            short mask = 438;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            Modifier modifier4 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            byte sizeDp3 = 2;
            Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp3));
            byte sizeDp4 = 48;
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy2 = ColumnKt.columnMeasurePolicy(vertical, start, composer2, 14 & sizeDp4 >> 3 | 112 & sizeDp4 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier4);
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long color = ThemeColors.INSTANCE.onBackground(composer2, 6);
            long sp = TextUnitKt.getSp(13);
            long sp2 = TextUnitKt.getSp(17);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, color, null, sp, null, null, null, 0L, null, null, sp2, 0, false, 0, 0, null, body_medium_style, composer2, 24576 | 14 & index, 48, 129002);
            if (str2 != null) {
                composer2.startReplaceGroup(-1213596456);
                TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
                long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.7F);
                long sp3 = TextUnitKt.getSp(12);
                long sp4 = TextUnitKt.getSp(15);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str2, null, color2, null, sp3, null, null, null, 0L, null, null, sp4, 0, false, 0, 0, null, body_style, composer2, 24576 | 14 & index >> 3, 48, 129002);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1213332708);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
            block.invoke(composer2, 14 & index >> 6);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final java.lang.String captured6 = str2;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ProxyManagerPanel.renderPanelSecondary(str, captured6, block, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderPanelExtra(ProxyProbeState proxyProbeState, Function0 action, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1383689323);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(proxyProbeState) : composer2.changedInstance(proxyProbeState)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(action) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            Pair pair;
            if (Objects.equals(proxyProbeState, ProxyProbeState.Unknown.INSTANCE)) {
                pair = TuplesKt.to("Not tested", "Run a test to check the proxy is reachable.");
            } else if (Objects.equals(proxyProbeState, ProxyProbeState.Testing.INSTANCE)) {
                pair = TuplesKt.to("Testing...", "Connecting to 1.1.1.1:80 through the proxy.");
            } else if (proxyProbeState instanceof ProxyProbeState.Reachable) {
                pair = TuplesKt.to("Reachable \u00b7 " + ((ProxyProbeState.Reachable) proxyProbeState).getPing() + " ms", "Connected to 1.1.1.1:80 through the proxy.");
            } else {
                if (!(proxyProbeState instanceof ProxyProbeState.Unreachable)) {
                    throw new NoWhenBranchMatchedException();
                }
                pair = TuplesKt.to("Unreachable", ((ProxyProbeState.Unreachable) proxyProbeState).getReason());
            }
            Pair pair2 = pair;
            String str = (String) pair2.component1();
            String text = (String) pair2.component2();
            long val;
            if (proxyProbeState instanceof ProxyProbeState.Reachable) {
                composer2.startReplaceGroup(1714441057);
                composer2.endReplaceGroup();
                val = timestamp;
            } else if (proxyProbeState instanceof ProxyProbeState.Unreachable) {
                composer2.startReplaceGroup(1714443195);
                long color = ThemeColors.INSTANCE.error(composer2, 6);
                composer2.endReplaceGroup();
                val = color;
            } else if (Objects.equals(proxyProbeState, ProxyProbeState.Testing.INSTANCE)) {
                composer2.startReplaceGroup(1714444545);
                composer2.endReplaceGroup();
                val = secondaryTimestamp;
            } else {
                if (!Objects.equals(proxyProbeState, ProxyProbeState.Unknown.INSTANCE)) {
                    composer2.startReplaceGroup(1714439499);
                    composer2.endReplaceGroup();
                    throw new NoWhenBranchMatchedException();
                }
                composer2.startReplaceGroup(1714446464);
                long color2 = ThemeColors.INSTANCE.onBackground(composer2, 6);
                composer2.endReplaceGroup();
                val = color2;
            }
            androidx.compose.runtime.State state = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val, null, null, null, composer2, 0, 14);
            NebulaUiPrimitives.renderSectionExtra(null, ComposableLambdaKt.rememberComposableLambda(1621114876, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> ProxyManagerPanel.renderContent(proxyProbeState, action, str, text, state, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 48, 1);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ProxyManagerPanel.renderPanelSecondary(proxyProbeState, action, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderPanelSecondary(Function0 action, float floatVal, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        ProxyPanelSections.renderPanelSecondary(action, floatVal, modifier, composer2, idx, defaultFlags);
    }

    static final Modifier renderModifier(Modifier modifier, long longVal, long longVal2, float floatVal, float floatVal2) {
        return DrawModifierKt.drawBehind(modifier, ((kotlin.jvm.functions.Function1) drawScope -> ProxyManagerPanel.resolveTimestamp(longVal, floatVal, floatVal2, longVal2, (androidx.compose.ui.graphics.drawscope.DrawScope) drawScope)));
    }

    static final boolean canHandleSnakeMessage(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    static final long resolveTimestamp(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    static final long resolveTimestampSecondary(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    static final long resolveTimestampAlt(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    static final float resolveFactor(androidx.compose.runtime.State state) {
        return ((Number) state.getValue()).floatValue();
    }

    static final boolean canHandleUiState(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (Boolean) state2.getValue();
    }

    static final void updateUiState(MutableState state, boolean flag) {
        Boolean boolVal = flag;
        state.setValue(boolVal);
    }

    static final boolean canHandleUiStateSecondary(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (Boolean) state2.getValue();
    }

    static final void updateUiStateSecondary(MutableState state, boolean flag) {
        Boolean boolVal = flag;
        state.setValue(boolVal);
    }

    static final String resolveTextAlt(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (String) state2.getValue();
    }

    static final void updateUiStateAlt(MutableState state, String str) {
        state.setValue(str);
    }

    static final long resolveTimestampFallback(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    static final ProxyProbeState resolveEntry(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (ProxyProbeState) state2.getValue();
    }

    static final void updateUiStateExtra(MutableState state, ProxyProbeState proxyProbeState) {
        state.setValue(proxyProbeState);
    }

    static final boolean canHandleSnakeMessageSecondary(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    static final long resolveTimestampExtra(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    static final long resolveTimestampAuxiliary(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    static final long resolveTimestampExtended(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContent(ProxyListViewModel proxyListViewModel, RowScope rowScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            ButtonStyleVariant Primary = ButtonStyleVariant.Primary;
            boolean flag = composer.changedInstance(proxyListViewModel);
            Object remembered = ComposeStateUtils.remember(composer, flag, () -> ((kotlin.jvm.functions.Function0) () -> { ((ProxyListViewModel) proxyListViewModel).processProxy(); return kotlin.Unit.INSTANCE; }));
            KFunction kFunction = (KFunction) remembered;
            NebulaUiPrimitives.renderSection("Add proxy", (Function0) kFunction, null, "plus", Primary, false, composer, 27654, 36);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelSecondary(Function0 action, int idx, Composer composer, int changed) {
        renderPanel(action, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelAlt(ProxyListViewModel proxyListViewModel, Function0 action, int idx, Composer composer, int changed) {
        renderPanel(proxyListViewModel, action, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolveProxy(ProxyListViewModel proxyListViewModel, ProxyEntryState proxyEntryState) {
        proxyListViewModel.updateIndex(proxyEntryState.getIndex());
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelEntry(ProxyListViewModel proxyListViewModel, Modifier modifier, int idx, int index, Composer composer, int changed) {
        renderPanel(proxyListViewModel, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit renderPanel(ProxyEntryState proxyEntryState, ProxyProbeState proxyProbeState, boolean flag, boolean flag2, Function0 action, int idx, Composer composer, int changed) {
        renderPanel(proxyEntryState, proxyProbeState, flag, flag2, action, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelExtra(String str, long longVal, int idx, Composer composer, int changed) {
        renderPanelAlt(str, longVal, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolveFactor(float floatVal, GraphicsLayerScope graphicsLayerScope) {
        graphicsLayerScope.setAlpha(floatVal);
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelAlt(ProxyProbeState proxyProbeState, boolean flag, int idx, int index, int offset, Composer composer, int changed) {
        renderPanel(proxyProbeState, flag, idx, composer, RecomposeScopeImplKt.updateChangedFlags(index | 1), offset);
        return Unit.INSTANCE;
    }

    public static final Unit resolveProxy(ProxyListViewModel proxyListViewModel, ProxyEntryState proxyEntryState, ProxyEntry proxyEntry, String str) {
        proxyListViewModel.processTarget(proxyEntryState, ProxyEntry.copyWithDefaults(proxyEntry, StringsKt.take(str, 48), null, 0, null, null, null, 62, null));
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContent(ProxyEntry proxyEntry, ProxyListViewModel proxyListViewModel, ProxyEntryState proxyEntryState, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            String name = proxyEntry.getName();
            Modifier Companion = Modifier.Companion;
            short mask = 280;
            boolean flag = false;
            Modifier modifier = ComposeLayout.width(Companion, ComposeUnits.dp((float) mask));
            String text = name;
            flag = composer.changedInstance(proxyListViewModel) | composer.changed(proxyEntryState) | composer.changedInstance(proxyEntry);
            Object obj = composer.rememberedValue();
            Object item;
            if (!flag && obj != Composer.Companion.getEmpty()) {
                item = obj;
            } else {
                item = ((kotlin.jvm.functions.Function1) str -> ProxyManagerPanel.resolveProxy(proxyListViewModel, proxyEntryState, proxyEntry, (java.lang.String) str));
                text = name;
                Function1 callback = (Function1) item;
                composer.updateRememberedValue(callback);
                item = callback;
            }
            NebulaUiPrimitives.renderSection(text, (Function1) item, modifier, "Proxy name", null, false, false, null, 0, null, null, null, null, null, composer, 3456, 0, 16368);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveProxySecondary(ProxyListViewModel proxyListViewModel, ProxyEntryState proxyEntryState, ProxyEntry proxyEntry, String str) {
        proxyListViewModel.processTarget(proxyEntryState, ProxyEntry.copyWithDefaults(proxyEntry, null, null, 0, ProxyProtocol.valueOf(str), null, null, 55, null));
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContentSecondary(ProxyEntry proxyEntry, ProxyListViewModel proxyListViewModel, ProxyEntryState proxyEntryState, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            Iterable entries = ProxyProtocol.getEntries();
            boolean flag = false;
            Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(entries, 10));
            for (Object item : entries) {
                ProxyProtocol proxyProtocol = (ProxyProtocol) item;
                list.add(new ChipItem(proxyProtocol.name(), proxyProtocol.name()));
            }
            List list2 = (List) list;
            String text = proxyEntry.getType().name();
            flag = composer.changedInstance(proxyListViewModel) | composer.changed(proxyEntryState) | composer.changedInstance(proxyEntry);
            Object remembered = ComposeStateUtils.remember(composer, flag, () -> (Function1) (str -> ProxyManagerPanel.resolveProxySecondary(proxyListViewModel, proxyEntryState, proxyEntry, (java.lang.String) str)));
            CustomScrollbarContainer.renderSection(list2, text, (Function1) remembered, null, composer, 0, 8);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveProxyAlt(ProxyListViewModel proxyListViewModel, ProxyEntryState proxyEntryState, ProxyEntry proxyEntry, String str) {
        proxyListViewModel.processTarget(proxyEntryState, ProxyEntry.copyWithDefaults(proxyEntry, null, StringsKt.trim(str).toString(), 0, null, null, null, 61, null));
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiState(MutableState state, ProxyListViewModel proxyListViewModel, ProxyEntryState proxyEntryState, ProxyEntry proxyEntry, String str) {
      try {
        CharSequence text = str;
        Appendable sb = new StringBuilder();
        int idx = 0;
        for (int i = text.length(); idx < i; idx++) {
            char ch = text.charAt(idx);
            if (Character.isDigit(ch)) {
                sb.append(ch);
            }
        }
        updateUiStateAlt(state, StringsKt.take(((StringBuilder) sb).toString(), 5));
        Integer parsedInt = StringsKt.toIntOrNull(resolveTextAlt(state));
        if (parsedInt != null) {
            Integer intVal = parsedInt;
            int index = intVal.intValue();
            parsedInt = ((1 <= index) && (index < 65536)) ? intVal : null;
            if ((((1 <= index) && (index < 65536)) ? intVal : null) != null) {
                int index2 = parsedInt.intValue();
                proxyListViewModel.processTarget(proxyEntryState, ProxyEntry.copyWithDefaults(proxyEntry, null, null, index2, null, null, null, 59, null));
            }
        }
        return Unit.INSTANCE;
    
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContent(ProxyEntry proxyEntry, ProxyListViewModel proxyListViewModel, ProxyEntryState proxyEntryState, boolean flag, MutableState state, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            byte sizeDp = 8;
            androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            byte sizeDp2 = 48;
            Modifier Companion = Modifier.Companion;
            androidx.compose.ui.Alignment.Vertical top = Alignment.Companion.getTop();
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, top, composer, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, Companion);
            String host = proxyEntry.getHost();
            Modifier Companion2 = Modifier.Companion;
            short mask = 196;
            boolean matched = false;
            Modifier modifier2 = ComposeLayout.width(Companion2, ComposeUnits.dp((float) mask));
            String text = host;
            matched = composer.changedInstance(proxyListViewModel) | composer.changed(proxyEntryState) | composer.changedInstance(proxyEntry);
            byte sizeDp3 = 0;
            Object obj = composer.rememberedValue();
            Object item;
            if (!matched && obj != Composer.Companion.getEmpty()) {
                item = obj;
            } else {
                item = ((kotlin.jvm.functions.Function1) str -> ProxyManagerPanel.resolveProxyAlt(proxyListViewModel, proxyEntryState, proxyEntry, (java.lang.String) str));
                text = host;
                Function1 callback = (Function1) item;
                composer.updateRememberedValue(callback);
                item = callback;
            }
            NebulaUiPrimitives.renderSection(text, (Function1) item, modifier2, "127.0.0.1", null, false, false, null, 0, null, null, null, null, null, composer, 3456, 0, 16368);
            host = resolveTextAlt(state);
            boolean matched2 = !flag;
            KeyboardOptions keyboardOptions = KotlinReflectBridge.newSynthetic(KeyboardOptions.class, "(ILjava/lang/Boolean;IILandroidx/compose/ui/text/input/PlatformImeOptions;Ljava/lang/Boolean;Landroidx/compose/ui/text/intl/LocaleList;ILkotlin/jvm/internal/DefaultConstructorMarker;)V", 0, null, ComposeTextUnitReflectBridge.KeyboardType$Companion_getNumber_PjHm6EE(KeyboardType.Companion), 0, null, null, null, 123, null);
            Companion2 = Modifier.Companion;
            sizeDp3 = 76;
            Modifier modifier3 = ComposeLayout.width(Companion2, ComposeUnits.dp((float) sizeDp3));
            String text2 = host;
            boolean matched3 = composer.changedInstance(proxyListViewModel) | composer.changed(proxyEntryState) | composer.changedInstance(proxyEntry);
            Object cachedValue = composer.rememberedValue();
            if (!matched3 && cachedValue != Composer.Companion.getEmpty()) {
                item = cachedValue;
            } else {
                item = ((kotlin.jvm.functions.Function1) str -> ProxyManagerPanel.resolveUiState(state, proxyListViewModel, proxyEntryState, proxyEntry, (java.lang.String) str));
                text2 = host;
                Function1 callback2 = (Function1) item;
                composer.updateRememberedValue(callback2);
                item = callback2;
            }
            NebulaUiPrimitives.renderSection(text2, (Function1) item, modifier3, "Port", null, false, matched2, null, 0, keyboardOptions, null, null, null, null, composer, 805309824, 0, 15792);
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderName(ProxyEntry proxyEntry, ProxyListViewModel proxyListViewModel, ProxyEntryState proxyEntryState, boolean flag, MutableState state, ColumnScope columnScope, Composer composer2, int idx) {
        if (composer2.shouldExecute((idx & 17) != 16, idx & 1)) {
            renderPanelExtra("Name", null, ComposableLambdaKt.rememberComposableLambda(-1271987387, true, ((kotlin.jvm.functions.Function2) (composer, number) -> ProxyManagerPanel.renderContent(proxyEntry, proxyListViewModel, proxyEntryState, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 390, 2);
            NebulaUiPrimitives.renderSectionAlt(0.0F, 0.0F, composer2, 0, 3);
            renderPanelExtra("Type", null, ComposableLambdaKt.rememberComposableLambda(-1281665156, true, ((kotlin.jvm.functions.Function2) (composer, number) -> ProxyManagerPanel.renderContentSecondary(proxyEntry, proxyListViewModel, proxyEntryState, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 390, 2);
            NebulaUiPrimitives.renderSectionAlt(0.0F, 0.0F, composer2, 0, 3);
            renderPanelExtra("Address", "Host name or IP, and port", ComposableLambdaKt.rememberComposableLambda(-1224851715, true, ((kotlin.jvm.functions.Function2) (composer, number) -> ProxyManagerPanel.renderContent(proxyEntry, proxyListViewModel, proxyEntryState, flag, state, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 438, 0);
        } else {
            composer2.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveProxyFallback(ProxyListViewModel proxyListViewModel, ProxyEntryState proxyEntryState, ProxyEntry proxyEntry, String str) {
        proxyListViewModel.processTarget(proxyEntryState, ProxyEntry.copyWithDefaults(proxyEntry, null, null, 0, null, str, null, 47, null));
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContentAlt(ProxyEntry proxyEntry, ProxyListViewModel proxyListViewModel, ProxyEntryState proxyEntryState, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            String username = proxyEntry.getUsername();
            Modifier Companion = Modifier.Companion;
            short mask = 280;
            boolean flag = false;
            Modifier modifier = ComposeLayout.width(Companion, ComposeUnits.dp((float) mask));
            String text = username;
            flag = composer.changedInstance(proxyListViewModel) | composer.changed(proxyEntryState) | composer.changedInstance(proxyEntry);
            Object obj = composer.rememberedValue();
            Object item;
            if (!flag && obj != Composer.Companion.getEmpty()) {
                item = obj;
            } else {
                item = ((kotlin.jvm.functions.Function1) str -> ProxyManagerPanel.resolveProxyFallback(proxyListViewModel, proxyEntryState, proxyEntry, (java.lang.String) str));
                text = username;
                Function1 callback = (Function1) item;
                composer.updateRememberedValue(callback);
                item = callback;
            }
            NebulaUiPrimitives.renderSection(text, (Function1) item, modifier, "None", null, false, false, null, 0, null, null, null, null, null, composer, 3456, 0, 16368);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveProxyExtra(ProxyListViewModel proxyListViewModel, ProxyEntryState proxyEntryState, ProxyEntry proxyEntry, String str) {
        proxyListViewModel.processTarget(proxyEntryState, ProxyEntry.copyWithDefaults(proxyEntry, null, null, 0, null, null, str, 31, null));
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiState(MutableState state) {
        updateUiStateSecondary(state, !canHandleUiStateSecondary(state));
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContent(ProxyEntry proxyEntry, ProxyListViewModel proxyListViewModel, ProxyEntryState proxyEntryState, MutableState state, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp = 4;
            androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            short mask = 432;
            Modifier Companion = Modifier.Companion;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, Companion);
            String password = proxyEntry.getPassword();
            VisualTransformation visualTransformation = canHandleUiStateSecondary(state) ? VisualTransformation.Companion.getNone() : KotlinReflectBridge.newSynthetic(PasswordVisualTransformation.class, "(CILkotlin/jvm/internal/DefaultConstructorMarker;)V", '\u0000', 1, null);
            Modifier Companion2 = Modifier.Companion;
            short mask2 = 244;
            boolean flag = false;
            Modifier modifier2 = ComposeLayout.width(Companion2, ComposeUnits.dp((float) mask2));
            String text = password;
            flag = composer.changedInstance(proxyListViewModel) | composer.changed(proxyEntryState) | composer.changedInstance(proxyEntry);
            Object obj = composer.rememberedValue();
            Object item;
            if (!flag && obj != Composer.Companion.getEmpty()) {
                item = obj;
            } else {
                item = ((kotlin.jvm.functions.Function1) str -> ProxyManagerPanel.resolveProxyExtra(proxyListViewModel, proxyEntryState, proxyEntry, (java.lang.String) str));
                text = password;
                Function1 callback = (Function1) item;
                composer.updateRememberedValue(callback);
                item = callback;
            }
            NebulaUiPrimitives.renderSection(text, (Function1) item, modifier2, "None", null, false, false, null, 0, null, visualTransformation, null, null, null, composer, 3456, 0, 15344);
            String text2 = canHandleUiStateSecondary(state) ? "eye-off" : "eye";
            item = canHandleUiStateSecondary(state) ? "Hide password" : "Show password";
            Object cachedValue = composer.rememberedValue();
            flag = false;
            Object item2;
            if (cachedValue == Composer.Companion.getEmpty()) {
                String text3 = (String) item;
                String text4 = text2;
                Function0 action = () -> ProxyManagerPanel.resolveUiState(state);
                text2 = text4;
                item = text3;
                composer.updateRememberedValue(action);
                item2 = action;
            } else {
                item2 = cachedValue;
            }
            NebulaUiPrimitives.renderSectionAlt(text2, (String) item, (Function0) item2, null, false, false, false, 0.0F, 0.0F, composer, 384, 504);
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderUsername(ProxyEntry proxyEntry, ProxyListViewModel proxyListViewModel, ProxyEntryState proxyEntryState, MutableState state, ColumnScope columnScope, Composer composer2, int idx) {
        if (composer2.shouldExecute((idx & 17) != 16, idx & 1)) {
            renderPanelExtra("Username", "Leave empty if the proxy doesn't need a login", ComposableLambdaKt.rememberComposableLambda(1407074222, true, ((kotlin.jvm.functions.Function2) (composer, number) -> ProxyManagerPanel.renderContentAlt(proxyEntry, proxyListViewModel, proxyEntryState, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 438, 0);
            NebulaUiPrimitives.renderSectionAlt(0.0F, 0.0F, composer2, 0, 3);
            renderPanelExtra("Password", null, ComposableLambdaKt.rememberComposableLambda(696672805, true, ((kotlin.jvm.functions.Function2) (composer, number) -> ProxyManagerPanel.renderContent(proxyEntry, proxyListViewModel, proxyEntryState, state, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 390, 2);
        } else {
            composer2.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveProxySecondary(ProxyListViewModel proxyListViewModel, ProxyEntryState proxyEntryState) {
        proxyListViewModel.removeTarget(proxyEntryState);
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiStateSecondary(MutableState state) {
        updateUiState(state, true);
        return Unit.INSTANCE;
    }

    public static final Unit resolveProxy(ProxyListViewModel proxyListViewModel) {
        proxyListViewModel.applyEnabled(false);
        return Unit.INSTANCE;
    }

    public static final Unit resolveProxyAlt(ProxyListViewModel proxyListViewModel, ProxyEntryState proxyEntryState) {
        proxyListViewModel.applyTargetPrimary(proxyEntryState);
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiStateAlt(MutableState state) {
        updateUiState(state, false);
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiStateFallback(MutableState state) {
        updateUiState(state, false);
        return Unit.INSTANCE;
    }

    public static final Unit resolveProxy(ProxyListViewModel proxyListViewModel, ProxyEntryState proxyEntryState, MutableState state) {
        updateUiState(state, false);
        proxyListViewModel.applyTarget(proxyEntryState);
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContentAlt(ProxyListViewModel proxyListViewModel, ProxyEntryState proxyEntryState, MutableState state, RowScope rowScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            ButtonStyleVariant Ghost = ButtonStyleVariant.Ghost;
            String str = "Cancel";
            boolean flag = false;
            Object obj = composer.rememberedValue();
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                String text = "Cancel";
                item = ((kotlin.jvm.functions.Function0) () -> ProxyManagerPanel.resolveUiStateFallback(state));
                str = text;
                Function0 action = (Function0) item;
                composer.updateRememberedValue(action);
                item = action;
            } else {
                item = obj;
            }
            NebulaUiPrimitives.renderSection(str, (Function0) item, null, null, Ghost, false, composer, 24630, 44);
            Ghost = ButtonStyleVariant.Danger;
            str = "Delete";
            flag = composer.changedInstance(proxyListViewModel) | composer.changed(proxyEntryState);
            obj = composer.rememberedValue();
            if (!flag && obj != Composer.Companion.getEmpty()) {
                item = obj;
            } else {
                String text2 = "Delete";
                item = ((kotlin.jvm.functions.Function0) () -> ProxyManagerPanel.resolveProxy(proxyListViewModel, proxyEntryState, state));
                str = text2;
                Function0 action2 = (Function0) item;
                composer.updateRememberedValue(action2);
                item = action2;
            }
            NebulaUiPrimitives.renderSection(str, (Function0) item, null, "trash-2", Ghost, false, composer, 27654, 36);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContentExtra(ProxyEntry proxyEntry, boolean flag, ColumnScope columnScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            CharSequence name = proxyEntry.getName();
            Object obj;
            if (StringsKt.isBlank(name)) {
                obj = "Unnamed proxy";
            } else {
                obj = name;
            }
            String str = "\"" + obj + "\" will be removed." + (flag ? " Connections will go direct until you pick another proxy." : "");
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long color = ThemeColors.INSTANCE.onSurface(composer, 6);
            long sp = TextUnitKt.getSp(13);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, color, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style, composer, 24576, 0, 131050);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelExtra(ProxyListViewModel proxyListViewModel, ProxyEntryState proxyEntryState, Modifier modifier, int idx, int index, Composer composer, int changed) {
        renderPanelAlt(proxyListViewModel, proxyEntryState, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelSecondary(String str, String str2, Function2 block, int idx, int index, Composer composer, int changed) {
        renderPanelExtra(str, str2, block, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContent(ProxyProbeState proxyProbeState, Function0 action, String str, String str2, androidx.compose.runtime.State state, ColumnScope columnScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp = 20;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            sizeDp = 14;
            Modifier modifier2 = ComposeLayout.paddingHV(modifier, dpSize, ComposeUnits.dp((float) sizeDp));
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp2 = 12;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
            androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = horizontalOrVertical;
            short mask = 438;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier2);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            renderPanel(proxyProbeState, false, 10, composer, 384, 2);
            Modifier modifier4 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            byte sizeDp3 = 2;
            Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp3));
            byte sizeDp4 = 48;
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy2 = ColumnKt.columnMeasurePolicy(vertical, start, composer, 14 & sizeDp4 >> 3 | 112 & sizeDp4 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy2, modifier4);
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long val = resolveTimestampFallback(state);
            long sp = TextUnitKt.getSp(13);
            long sp2 = TextUnitKt.getSp(17);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, val, null, sp, null, null, null, 0L, null, null, sp2, 0, false, 0, 0, null, body_medium_style, composer, 24576, 48, 129002);
            body_medium_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            val = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer, 6), 0.8F);
            sp = TextUnitKt.getSp(12);
            sp2 = TextUnitKt.getSp(15);
            int index = ComposeGraphics.textOverflowEllipsis();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str2, null, val, null, sp, null, null, null, 0L, null, null, sp2, index, false, 2, 0, null, body_medium_style, composer, 24576, 25008, 108522);
            composer.endNode();
            boolean matched = !Objects.equals(proxyProbeState, ProxyProbeState.Testing.INSTANCE);
            NebulaUiPrimitives.renderSection("Test", action, null, "refresh-cw", null, matched, composer, 3078, 20);
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelSecondary(ProxyProbeState proxyProbeState, Function0 action, int idx, Composer composer, int changed) {
        renderPanelExtra(proxyProbeState, action, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolvePlaceable(Placeable placeable, PlacementScope placementScope) {
        int idx = -placeable.getWidth();
        byte sizeDp = 23;
        ComposeLayout.place(placementScope, placeable, idx, ComposeUiReflectBridge.Placeable$PlacementScope_roundToPx_0680j_4(placementScope, ComposeUnits.dp((float) sizeDp)), 0.0F, 4);
        return Unit.INSTANCE;
    }

    public static final MeasureResult resolveMeasureResult(MeasureScope measureScope, Measurable measurable, Constraints constraints) {
        Placeable placeable = ComposeLayout.measure(measurable, ComposeTextUnitReflectBridge.ConstraintsKt_Constraints$default(0, 0, 0, 0, 15, null));
        return ComposeLayout.layout(measureScope, 0, 0, null, ((kotlin.jvm.functions.Function1) placementScope -> ProxyManagerPanel.resolvePlaceable(placeable, (androidx.compose.ui.layout.Placeable.PlacementScope) placementScope)), 4);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContentAlt(ProxyEntry proxyEntry, float floatVal, float floatVal2, MutableState state, AnimatedVisibilityScope animatedVisibilityScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            ProxyProbeState proxyProbeState = resolveEntry(state);
            String str;
            if (Objects.equals(proxyProbeState, ProxyProbeState.Unknown.INSTANCE) || Objects.equals(proxyProbeState, ProxyProbeState.Testing.INSTANCE)) {
                str = "Testing...";
            } else if (proxyProbeState instanceof ProxyProbeState.Reachable) {
                str = ((ProxyProbeState.Reachable) proxyProbeState).getPing() + " ms";
            } else {
                if (!(proxyProbeState instanceof ProxyProbeState.Unreachable)) {
                    throw new NoWhenBranchMatchedException();
                }
                str = ((ProxyProbeState.Unreachable) proxyProbeState).getReason();
            }
            String text = str;
            if (proxyEntry != null) {
                str = proxyEntry.getHost();
                String text2 = proxyEntry.getType().name();
                int port = proxyEntry.getPort();
                str = str + ":" + port + " \u00b7 " + text2 + " \u00b7 " + text;
            } else {
                str = "Connecting directly";
            }
            String text3 = str;
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long color = ThemeColors.INSTANCE.onSurface(composer, 6);
            long sp = TextUnitKt.getSp(6);
            long sp2 = TextUnitKt.getSp(8);
            Modifier modifier = renderModifier(Modifier.Companion, ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.background(composer, 6), 0.95F), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer, 6), 0.22F), floatVal, floatVal2);
            byte sizeDp = 5;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            sizeDp = 2;
            Modifier modifier2 = ComposeLayout.paddingHV(modifier, dpSize, ComposeUnits.dp((float) sizeDp));
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text3, modifier2, color, null, sp, null, null, null, 0L, null, null, sp2, 0, false, 1, 0, null, body_style, composer, 24576, 24624, 112616);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelEntry(Function0 action, float floatVal, Modifier modifier, int idx, int index, Composer composer, int changed) {
        renderPanelSecondary(action, floatVal, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit resolveTimestamp(long longVal, float floatVal, float floatVal2, long longVal2, DrawScope drawScope) {
        long val = (long) Float.floatToRawIntBits(floatVal);
        long val2 = (long) Float.floatToRawIntBits(floatVal);
        long val3 = ComposeUnits.offset(val << 32 | val2 & 4294967295L);
        long val4 = ComposeGraphics.drawScopeSize(drawScope);
        int idx = (int) (val4 >> 32);
        int index = 0;
        float amount = Float.intBitsToFloat(idx) - (float) 2 * floatVal;
        long val5 = ComposeGraphics.drawScopeSize(drawScope);
        index = (int) (val5 & 4294967295L);
        float amount2 = Float.intBitsToFloat(index) - (float) 2 * floatVal;
        val = (long) Float.floatToRawIntBits(amount);
        val2 = (long) Float.floatToRawIntBits(amount2);
        long val6 = ComposeUnits.sizeRaw(val << 32 | val2 & 4294967295L);
        float amount3 = RangesKt.coerceAtLeast(floatVal2 - floatVal, 0.0F);
        val = (long) Float.floatToRawIntBits(amount3);
        val2 = (long) Float.floatToRawIntBits(amount3);
        ComposeGraphics.drawRoundRect(drawScope, longVal, val3, val6, ComposeUnits.cornerRadius(val << 32 | val2 & 4294967295L), null, 0.0F, null, 0, 240);
        float amount4 = floatVal / (float) 2;
        float amount5 = floatVal / (float) 2;
        val = (long) Float.floatToRawIntBits(amount4);
        val2 = (long) Float.floatToRawIntBits(amount5);
        val3 = ComposeUnits.offset(val << 32 | val2 & 4294967295L);
        val4 = ComposeGraphics.drawScopeSize(drawScope);
        int index2 = (int) (val4 >> 32);
        int index3 = 0;
        float amount6 = Float.intBitsToFloat(index2) - floatVal;
        val5 = ComposeGraphics.drawScopeSize(drawScope);
        index3 = (int) (val5 & 4294967295L);
        float amount7 = Float.intBitsToFloat(index3) - floatVal;
        val = (long) Float.floatToRawIntBits(amount6);
        val2 = (long) Float.floatToRawIntBits(amount7);
        val6 = ComposeUnits.sizeRaw(val << 32 | val2 & 4294967295L);
        float amount8 = RangesKt.coerceAtLeast(floatVal2 - floatVal / (float) 2, 0.0F);
        val = (long) Float.floatToRawIntBits(amount8);
        val2 = (long) Float.floatToRawIntBits(amount8);
        ComposeGraphics.drawRoundRect(drawScope, longVal2, val3, val6, ComposeUnits.cornerRadius(val << 32 | val2 & 4294967295L), KotlinReflectBridge.newSynthetic(Stroke.class, "(FFIILandroidx/compose/ui/graphics/PathEffect;ILkotlin/jvm/internal/DefaultConstructorMarker;)V", floatVal, 0.0F, 0, 0, null, 30, null), 0.0F, null, 0, 224);
        return Unit.INSTANCE;
    }

    public static final String resolveTextSecondary(String str) {
        return resolveText(str);
    }

    public static final long getTIMEOUT_DURATION() {
        return TIMEOUT_DURATION;
    }

    public static final void renderPanelSecondary(Function0 action, Composer composer, int idx) {
        renderPanel(action, composer, idx);
    }

    public static final void updateUiStateSecondaryAlt(MutableState state, ProxyProbeState proxyProbeState) {
        updateUiStateExtra(state, proxyProbeState);
    }

    static {
        byte byteVal = 8;
        roundedCornerShape = ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) byteVal));
    }

    public static final class AddRef extends FunctionReferenceImpl implements Function0 {

        public AddRef(Object obj) {
            super(0, obj, ProxyListViewModel.class, "add", "add()V", 0);
        }

        public final void updateAddRef() {
            ((ProxyListViewModel) this.receiver).processProxy();
        }

        @Override
        public Object invoke() {
            this.updateAddRef();
            return Unit.INSTANCE;
        }
    }


    public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final ProxyListViewModel proxy;

        public AsyncTask(ProxyListViewModel proxy2, Continuation continuation) {
            super(2, continuation);
            this.proxy = proxy2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    this.proxy.processTarget();
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new ProxyManagerPanel.AsyncTask(this.proxy, continuation);
        }

        public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((ProxyManagerPanel.AsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }


    public static final class SecondaryAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final ProxyEntry proxyEntry;

        public final MutableState uiState;

        public SecondaryAsyncTask(ProxyEntry proxyEntry2, MutableState uiState2, Continuation continuation) {
            super(2, continuation);
            this.proxyEntry = proxyEntry2;
            this.uiState = uiState2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            Object item;
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    if (this.proxyEntry == null) {
                        return Unit.INSTANCE;
                    }
                    ProxyManagerPanel.updateUiStateSecondaryAlt(this.uiState, ProxyProbeState.Testing.INSTANCE);
                    item = ProxyStore.INSTANCE;
                    ProxyEntry proxyEntry2 = this.proxyEntry;
                    Continuation continuation = this;
                    this.label = 1;
                    item = (ProxyStore) ((ProxyStore)(item)).executeAsync(proxyEntry2, continuation);
                    if (item == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    break;
                case 1:
                    ResultKt.throwOnFailure(obj);
                    item = (ProxyStore) obj;
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            ProxyStore.ProxyTestResult proxyTestResult = (ProxyStore.ProxyTestResult) item;
            ProxyManagerPanel.updateUiStateSecondaryAlt(this.uiState, proxyTestResult.isSuccess() ? new ProxyProbeState.Reachable(proxyTestResult.getPing()) : new ProxyProbeState.Unreachable(ProxyManagerPanel.resolveTextSecondary(proxyTestResult.getMessage())));
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new ProxyManagerPanel.SecondaryAsyncTask(this.proxyEntry, this.uiState, continuation);
        }

        public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((ProxyManagerPanel.SecondaryAsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    public static final class TestAllRef extends FunctionReferenceImpl implements Function0 {

        public TestAllRef(Object obj) {
            super(0, obj, ProxyListViewModel.class, "testAll", "testAll()V", 0);
        }

        public final void updateAllRef() {
            ((ProxyListViewModel) this.receiver).processTarget();
        }

        @Override
        public Object invoke() {
            this.updateAllRef();
            return Unit.INSTANCE;
        }
    }
}
