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

/** Extracted helper routines for {@link ProxyManagerPanel}. */
final class ProxyPanelSections {
    private ProxyPanelSections() {}

    static void renderPanelAlt(ProxyListViewModel proxyListViewModel, ProxyEntryState proxyEntryState, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-1882455947);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changedInstance(proxyListViewModel) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(proxyEntryState) ? 32 : 16;
        }
        if ((defaultFlags & 4) != 0) {
            index |= 384;
        } else if ((idx & 384) == 0) {
            index |= composer2.changed(modifier) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            if ((defaultFlags & 4) != 0) {
                modifier = Modifier.Companion;
            }
            ProxyEntry status = proxyEntryState.getStatus();
            ProxyProbeState state = proxyListViewModel.getState(proxyEntryState);
            boolean flag = proxyListViewModel.getStatePrimary() == proxyEntryState;
            ScrollState scrollState = ScrollKt.rememberScrollState(0, composer2, 0, 1);
            boolean matched = false;
            Object obj = composer2.rememberedValue();
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                MutableState state2 = ComposeStateUtils.mutableStateOf(false);
                composer2.updateRememberedValue(state2);
                item = state2;
            } else {
                item = obj;
            }
            MutableState state3 = (MutableState) item;
            matched = false;
            Object cachedValue = composer2.rememberedValue();
            int index2 = 0;
            if (cachedValue == Composer.Companion.getEmpty()) {
                MutableState state4 = ComposeStateUtils.mutableStateOf(false);
                composer2.updateRememberedValue(state4);
                item = state4;
            } else {
                item = cachedValue;
            }
            MutableState state5 = (MutableState) item;
            item = ComposeStateUtils.remember(composer2, () -> ComposeStateUtils.mutableStateOf(String.valueOf(status.getPort())));
            MutableState state7 = (MutableState) item;
            obj = StringsKt.toIntOrNull(ProxyManagerPanel.resolveTextAlt(state7));
            boolean matched2;
            if (obj != null) {
                index2 = ((Number) obj).intValue();
                matched2 = ((1 <= index2) && (index2 < 65536));
            } else {
                matched2 = false;
            }
            matched = matched2;
            int index3 = 14 & index >> 6;
            Alignment topStart = Alignment.Companion.getTopStart();
            boolean matched3 = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            Modifier modifier3 = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            byte sizeDp = 6;
            Vertical top = Arrangement.INSTANCE.getTop();
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy2 = ColumnKt.columnMeasurePolicy(top, start, composer2, 14 & sizeDp >> 3 | 112 & sizeDp >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier3);
            ColumnScope columnScope2 = ColumnScopeInstance.INSTANCE;
            Modifier modifier5 = ComposeLayout.fillMaxWidth(ComposeLayout.columnWeight(columnScope2, Modifier.Companion, 1.0F, false, 2), 0.0F, 1);
            byte sizeDp2 = 0;
            Alignment topStart2 = Alignment.Companion.getTopStart();
            boolean matched4 = false;
            MeasurePolicy measurePolicy3 = BoxKt.maybeCachedBoxMeasurePolicy(topStart2, matched4);
            int index4 = 0;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy3, modifier5);
            int index5 = 6 | 112 & sizeDp2 >> 6;
            BoxScope boxScope = BoxScopeInstance.INSTANCE;
            item = ComposeLayout.verticalScroll(ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1), scrollState, false, null, false, 14);
            byte sizeDp3 = 28;
            byte sizeDp4 = 0;
            float dpSize = ComposeUnits.dp((float) sizeDp3);
            sizeDp3 = 24;
            sizeDp4 = 0;
            Modifier modifier7 = ComposeLayout.paddingHV((Modifier) item, dpSize, ComposeUnits.dp((float) sizeDp3));
            sizeDp4 = 10;
            Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp4));
            byte sizeDp5 = 48;
            Horizontal start2 = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy4 = ColumnKt.columnMeasurePolicy(vertical, start2, composer2, 14 & sizeDp5 >> 3 | 112 & sizeDp5 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy4, modifier7);
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp6 = 10;
            androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp6));
            short mask = 432;
            Modifier Companion = Modifier.Companion;
            MeasurePolicy measurePolicy5 = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy5, Companion);
            RowScope rowScope2 = RowScopeInstance.INSTANCE;
            CharSequence name = status.getName();
            if (StringsKt.isBlank(name)) {
                item = "Unnamed proxy";
            } else {
                item = name;
            }
            String str = (String) item;
            TextStyle title_style = NebulaTypography.INSTANCE.getTITLE_STYLE();
            long color = ThemeColors.INSTANCE.onBackground(composer2, 6);
            long sp = TextUnitKt.getSp(20);
            long sp2 = TextUnitKt.getSp(26);
            int index6 = ComposeGraphics.textOverflowEllipsis();
            Modifier modifier10 = rowScope2.weight(Modifier.Companion, 1.0F, false);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, modifier10, color, null, sp, null, null, null, 0L, null, null, sp2, index6, false, 1, 0, null, title_style, composer2, 24576, 25008, 108520);
            NebulaUiPrimitives.renderSection(status.getType().name(), ThemeColors.INSTANCE.onSurface(composer2, 6), null, composer2, 0, 4);
            if (flag) {
                composer2.startReplaceGroup(-537688855);
                NebulaUiPrimitives.renderSection("IN USE", ThemeColors.INSTANCE.primary(composer2, 6), null, composer2, 6, 4);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(511560809);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
            String text = status.getHost() + ":" + status.getPort();
            TextStyle mono_style = NebulaTypography.INSTANCE.getMONO_STYLE();
            long color2 = ThemeColors.INSTANCE.onSurface(composer2, 6);
            long sp3 = TextUnitKt.getSp(12);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text, null, color2, null, sp3, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, mono_style, composer2, 24576, 0, 131050);
            item = Modifier.Companion;
            byte sizeDp7 = 8;
            SpacerKt.Spacer(ComposeLayout.height((Modifier) item, ComposeUnits.dp((float) sizeDp7)), composer2, 6);
            Modifier Companion2 = Modifier.Companion;
            byte sizeDp8 = 4;
            NebulaUiPrimitives.renderSection("Connection", ComposeLayout.paddingLTRB(Companion2, ComposeUnits.dp((float) sizeDp8), 0.0F, 0.0F, 0.0F, 14), composer2, 54, 0);
            final boolean captured4 = matched;
            NebulaUiPrimitives.renderSectionExtra(null, ComposableLambdaKt.rememberComposableLambda(-1712219082, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> ProxyManagerPanel.renderName(status, proxyListViewModel, proxyEntryState, captured4, state7, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 48, 1);
            item = Modifier.Companion;
            byte sizeDp9 = 8;
            SpacerKt.Spacer(ComposeLayout.height((Modifier) item, ComposeUnits.dp((float) sizeDp9)), composer2, 6);
            Modifier Companion3 = Modifier.Companion;
            byte sizeDp10 = 4;
            NebulaUiPrimitives.renderSection("Authentication", ComposeLayout.paddingLTRB(Companion3, ComposeUnits.dp((float) sizeDp10), 0.0F, 0.0F, 0.0F, 14), composer2, 54, 0);
            NebulaUiPrimitives.renderSectionExtra(null, ComposableLambdaKt.rememberComposableLambda(-748789665, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> ProxyManagerPanel.renderUsername(status, proxyListViewModel, proxyEntryState, state5, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 48, 1);
            item = Modifier.Companion;
            byte sizeDp11 = 8;
            SpacerKt.Spacer(ComposeLayout.height((Modifier) item, ComposeUnits.dp((float) sizeDp11)), composer2, 6);
            Modifier Companion4 = Modifier.Companion;
            byte sizeDp12 = 4;
            NebulaUiPrimitives.renderSection("Health", ComposeLayout.paddingLTRB(Companion4, ComposeUnits.dp((float) sizeDp12), 0.0F, 0.0F, 0.0F, 14), composer2, 54, 0);
            item = state;
            boolean matched5 = composer2.changedInstance(proxyListViewModel) | (index & 112) == 32;
            Object cachedValue2 = composer2.rememberedValue();
            Object item2;
            if (!matched5 && cachedValue2 != Composer.Companion.getEmpty()) {
                item2 = cachedValue2;
            } else {
                Function0 action = () -> ProxyManagerPanel.resolveProxySecondary(proxyListViewModel, proxyEntryState);
                item = state;
                Function0 action2 = action;
                composer2.updateRememberedValue(action2);
                item2 = action2;
            }
            ProxyManagerPanel.renderPanelExtra((ProxyProbeState) item, (Function0) item2, composer2, 0);
            composer2.endNode();
            ThemedScrollbars.renderVerticalScrollStateBar(boxScope, scrollState, null, null, 0.0F, 0.0F, composer2, 14 & index5, 30);
            composer2.endNode();
            NebulaUiPrimitives.renderSection(null, composer2, 0, 1);
            item = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp13 = 28;
            matched4 = false;
            dpSize = ComposeUnits.dp((float) sizeDp13);
            byte sizeDp14 = 14;
            matched4 = false;
            modifier5 = ComposeLayout.paddingHV((Modifier) item, dpSize, ComposeUnits.dp((float) sizeDp14));
            androidx.compose.ui.Alignment.Vertical centerVertically2 = Alignment.Companion.getCenterVertically();
            byte sizeDp15 = 8;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp15));
            androidx.compose.foundation.layout.Arrangement.Horizontal horizontal2 = horizontalOrVertical;
            short mask2 = 438;
            MeasurePolicy measurePolicy6 = RowKt.rowMeasurePolicy(horizontal2, centerVertically2, composer2, 14 & mask2 >> 3 | 112 & mask2 >> 3);
            int index7 = 112 & mask2 << 3;
            index4 = 896 & index7 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy6, modifier5);
            index5 = 14 & index4 >> 6;
            RowScope rowScope3 = RowScopeInstance.INSTANCE;
            ButtonStyleVariant Danger = ButtonStyleVariant.Danger;
            item = "Delete";
            Object cachedValue3 = composer2.rememberedValue();
            Object item3;
            if (cachedValue3 == Composer.Companion.getEmpty()) {
                String text2 = "Delete";
                Function0 action3 = () -> ProxyManagerPanel.resolveUiStateSecondary(state3);
                item = text2;
                Function0 action4 = action3;
                composer2.updateRememberedValue(action4);
                item3 = action4;
            } else {
                item3 = cachedValue3;
            }
            NebulaUiPrimitives.renderSection((String) item, (Function0) item3, null, "trash-2", Danger, false, composer2, 27702, 36);
            SpacerKt.Spacer(ComposeLayout.rowWeight(rowScope3, Modifier.Companion, 1.0F, false, 2), composer2, 0);
            if (flag) {
                composer2.startReplaceGroup(1383742694);
                item = "Stop using";
                boolean changed = composer2.changedInstance(proxyListViewModel);
                measurePolicy4 = (MeasurePolicy) composer2.rememberedValue();
                Object item4;
                if (!changed && measurePolicy4 != Composer.Companion.getEmpty()) {
                    item4 = measurePolicy4;
                } else {
                    String text3 = "Stop using";
                    Function0 action5 = () -> ProxyManagerPanel.resolveProxy(proxyListViewModel);
                    item = text3;
                    Function0 action6 = action5;
                    composer2.updateRememberedValue(action6);
                    item4 = action6;
                }
                NebulaUiPrimitives.renderSection((String) item, (Function0) item4, null, "power", null, false, composer2, 3078, 52);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1383909784);
                Danger = ButtonStyleVariant.Primary;
                boolean matched6 = matched && !StringsKt.isBlank(status.getHost());
                item = "Use this proxy";
                boolean matched7 = composer2.changedInstance(proxyListViewModel) | (index & 112) == 32;
                Object cachedValue4 = composer2.rememberedValue();
                Object item5;
                if (!matched7 && cachedValue4 != Composer.Companion.getEmpty()) {
                    item5 = cachedValue4;
                } else {
                    String text4 = "Use this proxy";
                    Function0 action7 = () -> ProxyManagerPanel.resolveProxyAlt(proxyListViewModel, proxyEntryState);
                    item = text4;
                    Function0 action8 = action7;
                    composer2.updateRememberedValue(action8);
                    item5 = action8;
                }
                NebulaUiPrimitives.renderSection((String) item, (Function0) item5, null, "check", Danger, matched6, composer2, 27654, 4);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
            composer2.endNode();
            if (ProxyManagerPanel.canHandleUiState(state3)) {
                composer2.startReplaceGroup(-1866495765);
                item = "Delete proxy?";
                Object cachedValue5 = composer2.rememberedValue();
                Object item6;
                if (cachedValue5 == Composer.Companion.getEmpty()) {
                    String text5 = "Delete proxy?";
                    Function0 action9 = () -> ProxyManagerPanel.resolveUiStateAlt(state3);
                    item = text5;
                    Function0 action10 = action9;
                    composer2.updateRememberedValue(action10);
                    item6 = action10;
                } else {
                    item6 = cachedValue5;
                }
                Function0 action11 = (Function0) item6;
                short mask3 = 380;
                NebulaUiPrimitives.renderSection((String) item, action11, null, null, ComposeUnits.dp((float) mask3), false, ComposableLambdaKt.rememberComposableLambda(-1695737518, true, ((kotlin.jvm.functions.Function3) (rowScope, composer, number) -> ProxyManagerPanel.renderContentAlt(proxyListViewModel, proxyEntryState, state3, (androidx.compose.foundation.layout.RowScope) rowScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), ComposableLambdaKt.rememberComposableLambda(-350757303, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> ProxyManagerPanel.renderContentExtra(status, flag, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 14180406, 44);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1865442509);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured5 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ProxyManagerPanel.renderPanelExtra(proxyListViewModel, proxyEntryState, captured5, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderPanelSecondary(Function0 action, float floatVal, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(318640901);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changedInstance(action) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(floatVal) ? 32 : 16;
        }
        if ((defaultFlags & 4) != 0) {
            index |= 384;
        } else if ((idx & 384) == 0) {
            index |= composer2.changed(modifier) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            if ((defaultFlags & 4) != 0) {
                modifier = Modifier.Companion;
            }
            boolean flag = false;
            Object obj = composer2.rememberedValue();
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                ProxyEntry proxyEntry = ProxyStore.INSTANCE.getProxyEntry();
                composer2.updateRememberedValue(proxyEntry);
                item = proxyEntry;
            } else {
                item = obj;
            }
            ProxyEntry proxyEntry2 = (ProxyEntry) item;
            flag = false;
            item = ComposeStateUtils.remember(composer2, () -> ComposeStateUtils.mutableStateOf(ProxyProbeState.Unknown.INSTANCE));
            MutableState state2 = (MutableState) item;
            item = proxyEntry2;
            flag = composer2.changedInstance(proxyEntry2);
            Object cachedValue = composer2.rememberedValue();
            Object item2;
            if (!flag && cachedValue != Composer.Companion.getEmpty()) {
                item2 = cachedValue;
            } else {
                item2 = new ProxyManagerPanel.SecondaryAsyncTask(proxyEntry2, state2, null);
                item = proxyEntry2;
                Function2 block = (Function2) item2;
                composer2.updateRememberedValue(block);
                item2 = block;
            }
            EffectsKt.LaunchedEffect(item, (Function2) item2, composer2, ProxyEntry.COMPOSE_STABILITY);
            item = ComposeStateUtils.remember(composer2, () -> InteractionSourceKt.MutableInteractionSource());
            MutableInteractionSource mutableInteractionSource2 = (MutableInteractionSource) item;
            androidx.compose.runtime.State state3 = HoverInteractionKt.collectIsHoveredAsState(mutableInteractionSource2, composer2, 6);
            obj = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.background(composer2, 6), ProxyManagerPanel.canHandleSnakeMessageSecondary(state3) ? 0.92F : 0.8F), null, null, null, composer2, 0, 14);
            long val;
            if (ProxyManagerPanel.canHandleSnakeMessageSecondary(state3)) {
                composer2.startReplaceGroup(1271256247);
                long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.6F);
                composer2.endReplaceGroup();
                val = color;
            } else {
                composer2.startReplaceGroup(1271257656);
                long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.22F);
                composer2.endReplaceGroup();
                val = color2;
            }
            androidx.compose.runtime.State state4 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val, null, null, null, composer2, 0, 14);
            long val2;
            if (proxyEntry2 == null) {
                composer2.startReplaceGroup(1271262135);
                long color3 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.7F);
                composer2.endReplaceGroup();
                val2 = color3;
            } else if (ProxyManagerPanel.resolveEntry(state2) instanceof ProxyProbeState.Reachable) {
                composer2.startReplaceGroup(1271264241);
                composer2.endReplaceGroup();
                val2 = ProxyManagerPanel.timestamp;
            } else if (ProxyManagerPanel.resolveEntry(state2) instanceof ProxyProbeState.Unreachable) {
                composer2.startReplaceGroup(1271266603);
                long color4 = ThemeColors.INSTANCE.error(composer2, 6);
                composer2.endReplaceGroup();
                val2 = color4;
            } else {
                composer2.startReplaceGroup(1271267473);
                composer2.endReplaceGroup();
                val2 = ProxyManagerPanel.secondaryTimestamp;
            }
            androidx.compose.runtime.State state5 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val2, ComposeInteraction.tween(250, 0, null, 6), null, null, composer2, 48, 12);
            float amount = (float) RangesKt.coerceAtLeast(MathKt.roundToInt(floatVal), 1);
            float amount2 = (float) MathKt.roundToInt((float) 6 * floatVal);
            int index2 = 14 & index >> 6;
            Alignment topStart = Alignment.Companion.getTopStart();
            boolean matched = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            BoxScope boxScope = BoxScopeInstance.INSTANCE;
            item = Modifier.Companion;
            byte sizeDp = 20;
            boolean matched2 = false;
            item = ComposeLayout.height((Modifier) item, ComposeUnits.dp((float) sizeDp));
            sizeDp = 110;
            matched2 = false;
            item = ComposeInteraction.pointerHoverIcon(ComposeInteraction.clickable(ProxyManagerPanel.renderModifier(ComposeLayout.widthIn((Modifier) item, 0.0F, ComposeUnits.dp((float) sizeDp), 1), ProxyManagerPanel.resolveTimestampExtra((androidx.compose.runtime.State) obj), ProxyManagerPanel.resolveTimestampAuxiliary(state4), amount, amount2), mutableInteractionSource2, null, false, null, null, action, 28), PointerIcon.Companion.getHand(), false, 2);
            sizeDp = 7;
            matched2 = false;
            Modifier modifier3 = ComposeLayout.paddingHVDefault((Modifier) item, ComposeUnits.dp((float) sizeDp), 0.0F, 2);
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp2 = 4;
            byte sizeDp3 = 0;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
            androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = horizontalOrVertical;
            short mask = 432;
            MeasurePolicy measurePolicy2 = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier3);
            label123: {
                TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
                long color5 = ThemeColors.INSTANCE.onSurface(composer2, 6);
                long sp = TextUnitKt.getSp(7);
                long sp2 = TextUnitKt.getSp(9);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk("Proxy", null, color5, null, sp, null, null, null, 0L, null, null, sp2, 0, false, 0, 0, null, body_medium_style, composer2, 24582, 48, 129002);
                if (proxyEntry2 != null) {
                    item = proxyEntry2.getName();
                    if (item != null) {
                        CharSequence str = (CharSequence) item;
                        if (StringsKt.isBlank(str)) {
                            item = "Unnamed proxy";
                        } else {
                            item = str;
                        }
                        item = (String) item;
                        if ((String) item != null) {
                            break label123;
                        }
                    }
                }
                item = "Off";
            }
            String text = (String) item;
            TextStyle body_medium_style2 = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long val3 = ProxyManagerPanel.resolveTimestampExtended(state5);
            long sp3 = TextUnitKt.getSp(7);
            long sp4 = TextUnitKt.getSp(9);
            int index3 = ComposeGraphics.textOverflowEllipsis();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text, null, val3, null, sp3, null, null, null, 0L, null, null, sp4, index3, false, 1, 0, null, body_medium_style2, composer2, 24576, 25008, 108522);
            composer2.endNode();
            item = boxScope.align(Modifier.Companion, Alignment.Companion.getTopEnd());
            matched2 = false;
            Object cachedValue2 = composer2.rememberedValue();
            sizeDp3 = 0;
            if (cachedValue2 == Composer.Companion.getEmpty()) {
                Modifier modifier5 = (Modifier) item;
                item2 = ((kotlin.jvm.functions.Function3) (measureScope, measurable, constraints) -> ProxyManagerPanel.resolveMeasureResult((androidx.compose.ui.layout.MeasureScope) measureScope, (androidx.compose.ui.layout.Measurable) measurable, (androidx.compose.ui.unit.Constraints) constraints));
                item = modifier5;
                Function3 content = (Function3) item2;
                composer2.updateRememberedValue(content);
                item2 = content;
            } else {
                item2 = cachedValue2;
            }
            modifier3 = LayoutModifierKt.layout((Modifier) item, (Function3) item2);
            sizeDp3 = 0;
            Alignment topStart2 = Alignment.Companion.getTopStart();
            matched2 = false;
            MeasurePolicy measurePolicy3 = BoxKt.maybeCachedBoxMeasurePolicy(topStart2, matched2);
            int index4 = 112 & sizeDp3 << 3;
            int index5 = 896 & index4 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy3, modifier3);
            AnimatedVisibilityKt.AnimatedVisibility(ProxyManagerPanel.canHandleSnakeMessageSecondary(state3), null, ComposeInteraction.fadeIn(ComposeInteraction.tween(150, 0, null, 6), 0.0F, 2), ComposeInteraction.fadeOut(ComposeInteraction.tween(150, 0, null, 6), 0.0F, 2), null, ((kotlin.jvm.functions.Function3)(ComposableLambdaKt.rememberComposableLambda(1902349161, true, ((kotlin.jvm.functions.Function3) (animatedVisibilityScope, composer, number) -> ProxyManagerPanel.renderContentAlt(proxyEntry2, amount, amount2, state2, (androidx.compose.animation.AnimatedVisibilityScope) animatedVisibilityScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54))), composer2, 200064, 18);
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured7 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ProxyManagerPanel.renderPanelEntry(action, floatVal, captured7, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderPanel(ProxyListViewModel proxyListViewModel, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(592548723);
        int index3 = idx;
        if ((idx & 6) == 0) {
            index3 = idx | (composer2.changedInstance(proxyListViewModel) ? 4 : 2);
        }
        if ((defaultFlags & 2) != 0) {
            index3 |= 48;
        } else if ((idx & 48) == 0) {
            index3 |= composer2.changed(modifier) ? 32 : 16;
        }
        if (composer2.shouldExecute((index3 & 19) != 18, index3 & 1)) {
            if ((defaultFlags & 2) != 0) {
                modifier = Modifier.Companion;
            }
            ScrollState scrollState = ScrollKt.rememberScrollState(0, composer2, 0, 1);
            Iterable observableList = proxyListViewModel.getObservableList();
            boolean flag;
            if (observableList instanceof Collection && ((Collection) observableList).isEmpty()) {
                flag = false;
            } else {
                Iterator it = observableList.iterator();
                flag = false;
                while (it.hasNext()) {
                    Object obj = it.next();
                    ProxyEntryState proxyEntryState = (ProxyEntryState) obj;
                    if (Objects.equals(proxyListViewModel.getState(proxyEntryState), ProxyProbeState.Testing.INSTANCE)) {
                        flag = true;
                        break;
                    }
                }
            }
            boolean matched = flag;
            Modifier modifier2 = ComposeGraphics.backgroundDefault(modifier, ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.surface(composer2, 6), 0.35F), null, 2);
            byte sizeDp = 0;
            Vertical top = Arrangement.INSTANCE.getTop();
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(top, start, composer2, 14 & sizeDp >> 3 | 112 & sizeDp >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            ColumnScope columnScope = ColumnScopeInstance.INSTANCE;
            Modifier modifier4 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp2 = 56;
            boolean matched2 = false;
            Modifier modifier5 = ComposeLayout.height(modifier4, ComposeUnits.dp((float) sizeDp2));
            sizeDp2 = 20;
            matched2 = false;
            float dpSize = ComposeUnits.dp((float) sizeDp2);
            sizeDp2 = 12;
            matched2 = false;
            Modifier modifier6 = ComposeLayout.paddingLTRB(modifier5, dpSize, 0.0F, ComposeUnits.dp((float) sizeDp2), 0.0F, 10);
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp3 = 4;
            byte sizeDp4 = 0;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp3));
            androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = horizontalOrVertical;
            short mask = 438;
            MeasurePolicy measurePolicy2 = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            int index4 = 112 & mask << 3;
            int index5 = 896 & index4 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier6);
            int index6 = 14 & index5 >> 6;
            RowScope rowScope = RowScopeInstance.INSTANCE;
            NebulaUiPrimitives.renderSectionAlt(proxyListViewModel.getObservableList().size(), "proxy", "proxies", composer2, 432, 0);
            SpacerKt.Spacer(ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), composer2, 0);
            boolean matched3 = !matched;
            boolean changed = composer2.changedInstance(proxyListViewModel);
            Object remembered = ComposeStateUtils.remember(composer2, changed, () -> new ProxyManagerPanel.TestAllRef(proxyListViewModel));
            KFunction kFunction = (KFunction) remembered;
            NebulaUiPrimitives.renderSectionAlt("refresh-cw", "Test all proxies", (Function0) kFunction, null, matched3, false, false, 0.0F, 0.0F, composer2, 54, 488);
            ButtonStyleVariant Primary = ButtonStyleVariant.Primary;
            changed = composer2.changedInstance(proxyListViewModel);
            Object remembered2 = ComposeStateUtils.remember(composer2, changed, () -> new ProxyManagerPanel.AddRef(proxyListViewModel));
            kFunction = (KFunction) remembered2;
            NebulaUiPrimitives.renderSection("Add", (Function0) kFunction, null, "plus", Primary, false, composer2, 27654, 36);
            composer2.endNode();
            NebulaUiPrimitives.renderSection(null, composer2, 0, 1);
            modifier6 = ComposeLayout.fillMaxWidth(ComposeLayout.columnWeight(columnScope, Modifier.Companion, 1.0F, false, 2), 0.0F, 1);
            sizeDp4 = 0;
            Alignment topStart = Alignment.Companion.getTopStart();
            matched2 = false;
            MeasurePolicy measurePolicy3 = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched2);
            int index7 = 112 & sizeDp4 << 3;
            int index8 = 896 & index7 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy3, modifier6);
            index6 = 6 | 112 & sizeDp4 >> 6;
            BoxScope boxScope = BoxScopeInstance.INSTANCE;
            Modifier modifier9 = ComposeLayout.verticalScroll(ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1), scrollState, false, null, false, 14);
            byte sizeDp5 = 10;
            dpSize = ComposeUnits.dp((float) sizeDp5);
            sizeDp5 = 10;
            Modifier modifier10 = ComposeLayout.paddingHV(modifier9, dpSize, ComposeUnits.dp((float) sizeDp5));
            byte sizeDp6 = 2;
            Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp6));
            byte sizeDp7 = 48;
            changed = false;
            Horizontal start2 = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy4 = ColumnKt.columnMeasurePolicy(vertical, start2, composer2, 14 & sizeDp7 >> 3 | 112 & sizeDp7 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy4, modifier10);
            Composer composer7 = composer2;
            composer2.startReplaceGroup(-944729342);
            Iterable observableList2 = proxyListViewModel.getObservableList();
            for (Object item : observableList2) {
                ProxyEntryState proxyEntryState2 = (ProxyEntryState) item;
                composer7.startMovableGroup(-637891072, proxyEntryState2.getIndex());
                ProxyEntryState proxyEntryState3 = proxyEntryState2;
                ProxyProbeState state = proxyListViewModel.getState(proxyEntryState2);
                int index = proxyEntryState2.getIndex();
                Integer index2 = proxyListViewModel.getIndex();
                boolean matched4 = index2 != null && index == index2;
                boolean matched5 = proxyListViewModel.getStatePrimary() == proxyEntryState2;
                boolean matched6 = composer2.changedInstance(proxyListViewModel) | composer2.changed(proxyEntryState2);
                Object cachedValue = composer7.rememberedValue();
                Object item2;
                if (!matched6 && cachedValue != Composer.Companion.getEmpty()) {
                    item2 = cachedValue;
                } else {
                    boolean matched7 = matched5;
                    boolean matched8 = matched4;
                    ProxyProbeState proxyProbeState = state;
                    Function0 action = () -> ProxyManagerPanel.resolveProxy(proxyListViewModel, proxyEntryState2);
                    proxyEntryState3 = proxyEntryState2;
                    state = proxyProbeState;
                    matched4 = matched8;
                    matched5 = matched7;
                    composer7.updateRememberedValue(action);
                    item2 = action;
                }
                ProxyManagerPanel.renderPanel(proxyEntryState3, state, matched4, matched5, (Function0) item2, composer7, 0);
                composer7.endMovableGroup();
            }
            composer7.endReplaceGroup();
            composer2.endNode();
            sizeDp5 = 2;
            ThemedScrollbars.renderVerticalScrollStateBar(boxScope, scrollState, null, null, 0.0F, ComposeUnits.dp((float) sizeDp5), composer2, 196608 | 14 & index6, 14);
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured1 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ProxyManagerPanel.renderPanelEntry(proxyListViewModel, captured1, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }
}
