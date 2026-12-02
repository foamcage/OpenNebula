package zip.nebula.client.ui.screen.settings;

import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableInferredTarget;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.State;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.DrawModifierKt;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import androidx.compose.ui.graphics.drawscope.Stroke;
import androidx.compose.ui.layout.Measurable;
import androidx.compose.ui.layout.MeasureResult;
import androidx.compose.ui.layout.MeasureScope;
import androidx.compose.ui.layout.Placeable;
import androidx.compose.ui.layout.Placeable.PlacementScope;
import androidx.compose.ui.unit.Constraints;
import java.util.Locale;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.ranges.RangesKt;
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
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.screen.settings.proxy.ProxyEditorCardsUi;
import zip.nebula.client.ui.screen.settings.proxy.ProxyFormSectionsUi;
import zip.nebula.client.ui.screen.settings.proxy.ProxyManagerWidgetsUi;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class ProxyManagerPanel {
    public static final long timestamp = ColorKt.Color(4280468830L);
    public static final long secondaryTimestamp = ColorKt.Color(4294286859L);
    public static final RoundedCornerShape roundedCornerShape = ComposeGraphics.roundedCornerShape(ComposeUnits.dp(8.0F));
    public static final long TIMEOUT_DURATION = DurationKt.toDuration(600, DurationUnit.MILLISECONDS);

    private static long packFloatPair(float x, float y) {
        long high = (long) Float.floatToRawIntBits(x);
        long low = (long) Float.floatToRawIntBits(y);
        return (high << 32) | (low & 0xFFFFFFFFL);
    }

    public static final String resolveText(String str) {
        String trimmed = StringsKt.substringAfter(str, ": ", str);
        String formatted = trimmed.length() > 0
            ? String.valueOf(trimmed.charAt(0)).toUpperCase(Locale.ROOT) + trimmed.substring(1)
            : trimmed;
        return StringsKt.isBlank(formatted) ? "Unknown error" : formatted;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderPanel(Function0 action, Composer composer2, int idx) {
        ProxyManagerWidgetsUi.renderDialogRoot(action, composer2, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderPanel(ProxyListViewModel proxyListViewModel, Function0 action, Composer composer2, int idx) {
        ProxyManagerWidgetsUi.renderHeaderBar(proxyListViewModel, action, composer2, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderPanel(ProxyListViewModel proxyListViewModel, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        ProxyPanelSections.renderPanel(proxyListViewModel, modifier, composer2, idx, defaultFlags);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderPanel(ProxyEntryState proxyEntryState, ProxyProbeState proxyProbeState, boolean flag, boolean flag2, Function0 action, Composer composer2, int idx) {
        ProxyManagerWidgetsUi.renderProxyListItem(proxyEntryState, proxyProbeState, flag, flag2, action, composer2, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderPanelAlt(String str, long longVal, Composer composer2, int idx) {
        ProxyEditorCardsUi.renderStatusLabel(str, longVal, composer2, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderPanel(ProxyProbeState proxyProbeState, boolean flag, int idx, Composer composer2, int changed, int defaultFlags) {
        ProxyManagerWidgetsUi.renderStatusDot(proxyProbeState, flag, idx, composer2, changed, defaultFlags);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderPanelAlt(ProxyListViewModel proxyListViewModel, ProxyEntryState proxyEntryState, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        ProxyPanelSections.renderPanelAlt(proxyListViewModel, proxyEntryState, modifier, composer2, idx, defaultFlags);
    }

    @Composable
    @ComposableInferredTarget(scheme = "[androidx.compose.ui.UiComposable[androidx.compose.ui.UiComposable]]")
    public static final void renderPanelExtra(String str, String str2, Function2 block, Composer composer2, int idx, int defaultFlags) {
        ProxyFormSectionsUi.renderLabeledSettingRow(str, str2, block, composer2, idx, defaultFlags);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderPanelExtra(ProxyProbeState proxyProbeState, Function0 action, Composer composer2, int idx) {
        ProxyFormSectionsUi.renderHealthCard(proxyProbeState, action, composer2, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderPanelSecondary(Function0 action, float floatVal, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        ProxyPanelSections.renderPanelSecondary(action, floatVal, modifier, composer2, idx, defaultFlags);
    }

    public static final Modifier renderModifier(Modifier modifier, long longVal, long longVal2, float floatVal, float floatVal2) {
        return DrawModifierKt.drawBehind(
            modifier, (Function1) (drawScope -> resolveTimestamp(longVal, floatVal, floatVal2, longVal2, (DrawScope) drawScope))
        );
    }

    public static final boolean canHandleSnakeMessage(State state) {
        return ((Boolean) state.getValue()).booleanValue();
    }

    public static final long resolveTimestamp(State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final long resolveTimestampSecondary(State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final long resolveTimestampAlt(State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final float resolveFactor(State state) {
        return KotlinReflectBridge.unboxFloat(state.getValue());
    }

    public static final boolean canHandleUiState(MutableState state) {
        return ((Boolean) state.getValue()).booleanValue();
    }

    public static final void updateUiState(MutableState state, boolean flag) {
        state.setValue(Boolean.valueOf(flag));
    }

    public static final boolean canHandleUiStateSecondary(MutableState state) {
        return ((Boolean) state.getValue()).booleanValue();
    }

    public static final void updateUiStateSecondary(MutableState state, boolean flag) {
        state.setValue(Boolean.valueOf(flag));
    }

    public static final String resolveTextAlt(MutableState state) {
        return (String) state.getValue();
    }

    public static final void updateUiStateAlt(MutableState state, String str) {
        state.setValue(str);
    }

    public static final long resolveTimestampFallback(State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final ProxyProbeState resolveEntry(MutableState state) {
        return (ProxyProbeState) state.getValue();
    }

    public static final void updateUiStateExtra(MutableState state, ProxyProbeState proxyProbeState) {
        state.setValue(proxyProbeState);
    }

    public static final boolean canHandleSnakeMessageSecondary(State state) {
        return ((Boolean) state.getValue()).booleanValue();
    }

    public static final long resolveTimestampExtra(State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final long resolveTimestampAuxiliary(State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final long resolveTimestampExtended(State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContent(ProxyListViewModel proxyListViewModel, RowScope rowScope, Composer composer, int idx) {
        return ProxyEditorCardsUi.renderEmptyAddButton(proxyListViewModel, rowScope, composer, idx);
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
        return ProxyEditorCardsUi.renderNameInput(proxyEntry, proxyListViewModel, proxyEntryState, composer, idx);
    }

    public static final Unit resolveProxySecondary(ProxyListViewModel proxyListViewModel, ProxyEntryState proxyEntryState, ProxyEntry proxyEntry, String str) {
        proxyListViewModel.processTarget(proxyEntryState, ProxyEntry.copyWithDefaults(proxyEntry, null, null, 0, ProxyProtocol.valueOf(str), null, null, 55, null));
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContentSecondary(ProxyEntry proxyEntry, ProxyListViewModel proxyListViewModel, ProxyEntryState proxyEntryState, Composer composer, int idx) {
        return ProxyEditorCardsUi.renderProtocolChips(proxyEntry, proxyListViewModel, proxyEntryState, composer, idx);
    }

    public static final Unit resolveProxyAlt(ProxyListViewModel proxyListViewModel, ProxyEntryState proxyEntryState, ProxyEntry proxyEntry, String str) {
        proxyListViewModel.processTarget(proxyEntryState, ProxyEntry.copyWithDefaults(proxyEntry, null, StringsKt.trim(str).toString(), 0, null, null, null, 61, null));
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiState(MutableState state, ProxyListViewModel proxyListViewModel, ProxyEntryState proxyEntryState, ProxyEntry proxyEntry, String str) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0, len = str.length(); i < len; i++) {
            char ch = str.charAt(i);
            if (Character.isDigit(ch)) {
                sb.append(ch);
            }
        }
        updateUiStateAlt(state, StringsKt.take(sb.toString(), 5));
        Integer parsedPort = StringsKt.toIntOrNull(resolveTextAlt(state));
        if (parsedPort != null) {
            int port = parsedPort.intValue();
            if (port >= 1 && port < 65536) {
                proxyListViewModel.processTarget(proxyEntryState, ProxyEntry.copyWithDefaults(proxyEntry, null, null, port, null, null, null, 59, null));
            }
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContent(ProxyEntry proxyEntry, ProxyListViewModel proxyListViewModel, ProxyEntryState proxyEntryState, boolean flag, MutableState state, Composer composer, int idx) {
        return ProxyFormSectionsUi.renderAddressInputs(proxyEntry, proxyListViewModel, proxyEntryState, flag, state, composer, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderName(ProxyEntry proxyEntry, ProxyListViewModel proxyListViewModel, ProxyEntryState proxyEntryState, boolean flag, MutableState state, ColumnScope columnScope, Composer composer2, int idx) {
        return ProxyEditorCardsUi.renderConnectionCard(proxyEntry, proxyListViewModel, proxyEntryState, flag, state, columnScope, composer2, idx);
    }

    public static final Unit resolveProxyFallback(ProxyListViewModel proxyListViewModel, ProxyEntryState proxyEntryState, ProxyEntry proxyEntry, String str) {
        proxyListViewModel.processTarget(proxyEntryState, ProxyEntry.copyWithDefaults(proxyEntry, null, null, 0, null, str, null, 47, null));
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContentAlt(ProxyEntry proxyEntry, ProxyListViewModel proxyListViewModel, ProxyEntryState proxyEntryState, Composer composer, int idx) {
        return ProxyEditorCardsUi.renderUsernameInput(proxyEntry, proxyListViewModel, proxyEntryState, composer, idx);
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
        return ProxyFormSectionsUi.renderPasswordInput(proxyEntry, proxyListViewModel, proxyEntryState, state, composer, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderUsername(ProxyEntry proxyEntry, ProxyListViewModel proxyListViewModel, ProxyEntryState proxyEntryState, MutableState state, ColumnScope columnScope, Composer composer2, int idx) {
        return ProxyEditorCardsUi.renderAuthCard(proxyEntry, proxyListViewModel, proxyEntryState, state, columnScope, composer2, idx);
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
        return ProxyEditorCardsUi.renderDeleteDialogActions(proxyListViewModel, proxyEntryState, state, rowScope, composer, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContentExtra(ProxyEntry proxyEntry, boolean flag, ColumnScope columnScope, Composer composer, int idx) {
        return ProxyEditorCardsUi.renderDeleteDialogBody(proxyEntry, flag, columnScope, composer, idx);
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
    public static final Unit renderContent(ProxyProbeState proxyProbeState, Function0 action, String str, String str2, State state, ColumnScope columnScope, Composer composer, int idx) {
        return ProxyFormSectionsUi.renderHealthCardBody(proxyProbeState, action, str, str2, state, columnScope, composer, idx);
    }

    public static final Unit renderPanelSecondary(ProxyProbeState proxyProbeState, Function0 action, int idx, Composer composer, int changed) {
        renderPanelExtra(proxyProbeState, action, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolvePlaceable(Placeable placeable, PlacementScope placementScope) {
        int yOffset = ComposeUiReflectBridge.Placeable$PlacementScope_roundToPx_0680j_4(placementScope, ComposeUnits.dp(23.0F));
        ComposeLayout.place(placementScope, placeable, -placeable.getWidth(), yOffset, 0.0F, 4);
        return Unit.INSTANCE;
    }

    public static final MeasureResult resolveMeasureResult(MeasureScope measureScope, Measurable measurable, Constraints constraints) {
        Placeable placeable = ComposeLayout.measure(measurable, ComposeTextUnitReflectBridge.ConstraintsKt_Constraints$default(0, 0, 0, 0, 15, null));
        return ComposeLayout.layout(measureScope, 0, 0, null, (Function1) (placementScope -> resolvePlaceable(placeable, (PlacementScope) placementScope)), 4);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContentAlt(ProxyEntry proxyEntry, float floatVal, float floatVal2, MutableState state, AnimatedVisibilityScope animatedVisibilityScope, Composer composer, int idx) {
        return ProxyFormSectionsUi.renderMultiplayerTooltip(proxyEntry, floatVal, floatVal2, state, animatedVisibilityScope, composer, idx);
    }

    public static final Unit renderPanelEntry(Function0 action, float floatVal, Modifier modifier, int idx, int index, Composer composer, int changed) {
        renderPanelSecondary(action, floatVal, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit resolveTimestamp(long fillColor, float strokePx, float radiusPx, long borderColor, DrawScope drawScope) {
        long canvasSize = ComposeGraphics.drawScopeSize(drawScope);
        float canvasW = Float.intBitsToFloat((int) (canvasSize >> 32));
        float canvasH = Float.intBitsToFloat((int) (canvasSize & 0xFFFFFFFFL));

        long innerOffset = ComposeUnits.offset(packFloatPair(strokePx, strokePx));
        long innerSize = ComposeUnits.sizeRaw(packFloatPair(canvasW - 2.0F * strokePx, canvasH - 2.0F * strokePx));
        float innerRadius = RangesKt.coerceAtLeast(radiusPx - strokePx, 0.0F);
        ComposeGraphics.drawRoundRect(drawScope, fillColor, innerOffset, innerSize, ComposeUnits.cornerRadius(packFloatPair(innerRadius, innerRadius)), null, 0.0F, null, 0, 240);

        float halfStroke = strokePx / 2.0F;
        long borderOffset = ComposeUnits.offset(packFloatPair(halfStroke, halfStroke));
        long borderSize = ComposeUnits.sizeRaw(packFloatPair(canvasW - strokePx, canvasH - strokePx));
        float borderRadius = RangesKt.coerceAtLeast(radiusPx - halfStroke, 0.0F);
        Stroke strokeStyle = KotlinReflectBridge.newSynthetic(Stroke.class, "(FFIILandroidx/compose/ui/graphics/PathEffect;ILkotlin/jvm/internal/DefaultConstructorMarker;)V", strokePx, 0.0F, 0, 0, null, 30, null);
        ComposeGraphics.drawRoundRect(drawScope, borderColor, borderOffset, borderSize, ComposeUnits.cornerRadius(packFloatPair(borderRadius, borderRadius)), strokeStyle, 0.0F, null, 0, 224);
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
            switch (this.label) {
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
            return new AsyncTask(this.proxy, continuation);
        }

        public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((AsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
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
            Object probeRaw;
            switch (this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    if (this.proxyEntry == null) {
                        return Unit.INSTANCE;
                    }
                    updateUiStateSecondaryAlt(this.uiState, ProxyProbeState.Testing.INSTANCE);
                    this.label = 1;
                    probeRaw = ProxyStore.INSTANCE.executeAsync(this.proxyEntry, this);
                    if (probeRaw == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    break;
                case 1:
                    ResultKt.throwOnFailure(obj);
                    probeRaw = obj;
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            ProxyStore.ProxyTestResult testResult = (ProxyStore.ProxyTestResult) probeRaw;
            ProxyProbeState resolvedState = testResult.isSuccess()
                ? new ProxyProbeState.Reachable(testResult.getPing())
                : new ProxyProbeState.Unreachable(resolveTextSecondary(testResult.getMessage()));
            updateUiStateSecondaryAlt(this.uiState, resolvedState);
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new SecondaryAsyncTask(this.proxyEntry, this.uiState, continuation);
        }

        public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((SecondaryAsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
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
