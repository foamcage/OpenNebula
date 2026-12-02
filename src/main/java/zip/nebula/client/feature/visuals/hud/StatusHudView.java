package zip.nebula.client.feature.visuals.hud;

import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.graphics.Shadow;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.font.FontWeight;
import androidx.compose.ui.unit.TextUnitKt;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.ranges.RangesKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CoroutineScope;
import net.minecraft.client.Minecraft;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.core.ServerTickTracker;
import zip.nebula.client.feature.failsafes.reaction.BanwaveHandlerFeature;
import zip.nebula.client.network.telemetry.ServerPingTracker;
import zip.nebula.client.skyblock.area.HypixelServerDetector;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.hud.core.MacroHudComponents;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class StatusHudView {
    public static final StatusHudView INSTANCE = new StatusHudView();
    public static Function3 function = ComposableLambdaKt.composableLambdaInstance(
        430940721,
        false,
        (Function3) (boxScope, composer, number) -> StatusHudView.composeContent(
            (BoxScope) boxScope, (Composer) composer, ((Number) number).intValue()
        )
    );

    public final Function3 getFunction() {
        return function;
    }

    public static final void processUiState(MutableState state, String str) {
        processUiStatePrimary(state, str);
    }

    private static final void processUiStatePrimary(MutableState state, String str) {
        state.setValue(str);
    }

    private static final void processUiStateAlt(MutableState state, int idx) {
        state.setValue(Integer.valueOf(idx));
    }

    private static final boolean matchesUiState(MutableState state) {
        State readable = state;
        return (Boolean) readable.getValue();
    }

    public static final void processUiStateExtra(MutableState state, boolean flag) {
        processUiStatePrimarySecondary(state, flag);
    }

    private static final void processUiStateSecondary(MutableState state, String str) {
        state.setValue(str);
    }

    private static final String resolveLabelForUiState(MutableState state) {
        State readable = state;
        return (String) readable.getValue();
    }

    private static final void processUiStatePrimaryAlt(MutableState state, int idx) {
        state.setValue(Integer.valueOf(idx));
    }

    private static final void processUiStateEntry(MutableState state, Long longVal) {
        state.setValue(longVal);
    }

    public static final void processUiStatePrimaryExtra(MutableState state, Long longVal) {
        processUiStateEntry(state, longVal);
    }

    private static final int resolveCountForUiState(MutableState state) {
        State readable = state;
        return ((Number) readable.getValue()).intValue();
    }

    public static final void processUiStateFallback(MutableState state, String str) {
        processUiStateSecondary(state, str);
    }

    public static final void processUiStateSecondaryAlt(MutableState state, int idx) {
        processUiStateAlt(state, idx);
    }

    private static final Long resolveElapsedMsForUiState(MutableState state) {
        State readable = state;
        return (Long) readable.getValue();
    }

    private static final String resolveLabelForUiStatePrimary(MutableState state) {
        State readable = state;
        return (String) readable.getValue();
    }

    public static final void processUiStateFallbackAlt(MutableState state, int idx) {
        processUiStatePrimaryAlt(state, idx);
    }

    private static final int resolveCountForUiStatePrimary(MutableState state) {
        State readable = state;
        return ((Number) readable.getValue()).intValue();
    }

    private static final void processUiStatePrimarySecondary(MutableState state, boolean flag) {
        state.setValue(Boolean.valueOf(flag));
    }

    public static final Unit composeContent(
        MutableState fpsState,
        MutableState tpsState,
        MutableState dayState,
        MutableState hollowsState,
        MutableState serverState,
        MutableState pingState,
        BoxScope boxScope,
        Composer composer,
        int idx
    ) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            Modifier rowModifier = ComposeLayout.paddingHV(Modifier.Companion, ComposeUnits.dp(18.0F), ComposeUnits.dp(11.0F));
            Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            Arrangement.Horizontal start = Arrangement.INSTANCE.getStart();
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(start, centerVertically, composer, 48);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, rowModifier);

            Color[] gradientColors = new Color[]{
                ComposeGraphics.colorBox(ThemeColors.INSTANCE.primary(composer, 6)),
                ComposeGraphics.colorBox(ThemeColors.INSTANCE.secondary(composer, 6))
            };
            Shadow brandShadow = KotlinReflectBridge.newSynthetic(
                Shadow.class,
                "(JJFLkotlin/jvm/internal/DefaultConstructorMarker;)V",
                ThemeColors.INSTANCE.primary(composer, 6),
                ComposeUnits.offsetZero(),
                18.0F,
                null
            );
            TextStyle brandStyle = ComposeTextUnitReflectBridge.TextStyle_copy_Ns73l9s$default(
                NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                ComposeGraphics.linearGradient(CollectionsKt.listOf(gradientColors), 0L, 0L, 0, 14),
                0.0F, 0L, null, null, null, null, null, 0L, null, null, null, 0L, null,
                brandShadow, null, 0, 0, 0L, null, null, null, 0, 0, null, 33538046, null
            );
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                "nebula", null, 0L, null, TextUnitKt.getSp(20), null, FontWeight.Companion.getSemiBold(),
                null, 0L, null, null, 0L, 0, false, 0, 0, null, brandStyle, composer, 1597446, 0, 130990
            );

            if (!StatusHudFeature.INSTANCE.isUiState() && !StatusHudFeature.INSTANCE.isUiStatePrimary()) {
                composer.startReplaceGroup(-1060343327);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-1061230330);
                StatusHudHost.renderSectionPrimary(composer, 0);
                if (StatusHudFeature.INSTANCE.isUiState()) {
                    composer.startReplaceGroup(-1061138942);
                    ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                        NebulaClient.INSTANCE.getBRANCH(), null, ThemeColors.INSTANCE.primary(composer, 6),
                        null, TextUnitKt.getSp(14), null, null, null, 0L, null, null, 0L, 0, false, 0, 0,
                        null, NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), composer, 24576, 0, 131050
                    );
                    composer.endReplaceGroup();
                } else {
                    composer.startReplaceGroup(-1060872063);
                    composer.endReplaceGroup();
                }

                if (StatusHudFeature.INSTANCE.isUiState() && StatusHudFeature.INSTANCE.isUiStatePrimary()) {
                    composer.startReplaceGroup(-1060792331);
                    SpacerKt.Spacer(ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(6.0F)), composer, 6);
                    composer.endReplaceGroup();
                } else {
                    composer.startReplaceGroup(-1060719295);
                    composer.endReplaceGroup();
                }

                if (StatusHudFeature.INSTANCE.isUiStatePrimary()) {
                    composer.startReplaceGroup(-1060634789);
                    ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                        "v" + NebulaClient.INSTANCE.getVERSION(), null, ThemeColors.INSTANCE.hudTextMuted(composer, 6),
                        null, TextUnitKt.getSp(14), null, null, null, 0L, null, null, 0L, 0, false, 0, 0,
                        null, NebulaTypography.INSTANCE.getBODY_STYLE(), composer, 24576, 0, 131050
                    );
                    composer.endReplaceGroup();
                } else {
                    composer.startReplaceGroup(-1060361183);
                    composer.endReplaceGroup();
                }
                composer.endReplaceGroup();
            }

            if (StatusHudFeature.INSTANCE.isUiStateSecondary()) {
                composer.startReplaceGroup(-1060258573);
                StatusHudHost.renderSectionPrimary(composer, 0);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    String.valueOf(resolveCountForUiStatePrimary(fpsState)), null, ThemeColors.INSTANCE.hudTextPrimary(composer, 6),
                    null, TextUnitKt.getSp(14), null, null, null, 0L, null, null, 0L, 0, false, 0, 0,
                    null, NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), composer, 24576, 0, 131050
                );
                SpacerKt.Spacer(ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(4.0F)), composer, 6);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    "FPS", null, ThemeColors.INSTANCE.hudTextMuted(composer, 6),
                    null, TextUnitKt.getSp(12), null, null, null, 0L, null, null, 0L, 0, false, 0, 0,
                    null, NebulaTypography.INSTANCE.getBODY_STYLE(), composer, 24582, 0, 131050
                );
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-1059691583);
                composer.endReplaceGroup();
            }

            if (StatusHudFeature.INSTANCE.isUiStateFallback()) {
                composer.startReplaceGroup(-1059606922);
                StatusHudHost.renderSectionPrimary(composer, 0);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    resolveLabelForUiStatePrimary(tpsState), null, ThemeColors.INSTANCE.hudTextPrimary(composer, 6),
                    null, TextUnitKt.getSp(14), null, null, null, 0L, null, null, 0L, 0, false, 0, 0,
                    null, NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), composer, 24576, 0, 131050
                );
                SpacerKt.Spacer(ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(4.0F)), composer, 6);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    "TPS", null, ThemeColors.INSTANCE.hudTextMuted(composer, 6),
                    null, TextUnitKt.getSp(12), null, null, null, 0L, null, null, 0L, 0, false, 0, 0,
                    null, NebulaTypography.INSTANCE.getBODY_STYLE(), composer, 24582, 0, 131050
                );
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-1059042815);
                composer.endReplaceGroup();
            }

            if (!StatusHudFeature.INSTANCE.isUiStateExtra()
                || resolveElapsedMsForUiState(dayState) == null
                || (StatusHudFeature.INSTANCE.isUiStateAux() && !matchesUiState(hollowsState))) {
                composer.startReplaceGroup(-1058309727);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-1058876717);
                StatusHudHost.renderSectionPrimary(composer, 0);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    String.valueOf(resolveElapsedMsForUiState(dayState)), null, ThemeColors.INSTANCE.hudTextPrimary(composer, 6),
                    null, TextUnitKt.getSp(14), null, null, null, 0L, null, null, 0L, 0, false, 0, 0,
                    null, NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), composer, 24576, 0, 131050
                );
                SpacerKt.Spacer(ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(4.0F)), composer, 6);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    "DAY", null, ThemeColors.INSTANCE.hudTextMuted(composer, 6),
                    null, TextUnitKt.getSp(12), null, null, null, 0L, null, null, 0L, 0, false, 0, 0,
                    null, NebulaTypography.INSTANCE.getBODY_STYLE(), composer, 24582, 0, 131050
                );
                composer.endReplaceGroup();
            }

            if (!StatusHudFeature.INSTANCE.isUiStateNext() && !StatusHudFeature.INSTANCE.isUiStateAlt()) {
                composer.startReplaceGroup(-1057380223);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-1058179775);
                StatusHudHost.renderSectionPrimary(composer, 0);
                if (StatusHudFeature.INSTANCE.isUiStateNext()) {
                    composer.startReplaceGroup(-1058085938);
                    ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                        resolveLabelForUiState(serverState), null, ThemeColors.INSTANCE.hudTextPrimary(composer, 6),
                        null, TextUnitKt.getSp(14), null, null, null, 0L, null, null, 0L, 0, false, 0, 0,
                        null, NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), composer, 24576, 0, 131050
                    );
                    composer.endReplaceGroup();
                } else {
                    composer.startReplaceGroup(-1057830591);
                    composer.endReplaceGroup();
                }

                if (StatusHudFeature.INSTANCE.isUiStateAlt() && resolveCountForUiState(pingState) > 0) {
                    composer.startReplaceGroup(-1057759415);
                    if (StatusHudFeature.INSTANCE.isUiStateNext()) {
                        composer.startReplaceGroup(520069469);
                        SpacerKt.Spacer(ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(6.0F)), composer, 6);
                        composer.endReplaceGroup();
                    } else {
                        composer.startReplaceGroup(-1057688735);
                        composer.endReplaceGroup();
                    }
                    ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                        resolveCountForUiState(pingState) + " ms", null, ThemeColors.INSTANCE.hudTextMuted(composer, 6),
                        null, TextUnitKt.getSp(12), null, null, null, 0L, null, null, 0L, 0, false, 0, 0,
                        null, NebulaTypography.INSTANCE.getBODY_STYLE(), composer, 24576, 0, 131050
                    );
                    composer.endReplaceGroup();
                } else {
                    composer.startReplaceGroup(-1057398079);
                    composer.endReplaceGroup();
                }
                composer.endReplaceGroup();
            }

            if (StatusHudFeature.INSTANCE.isUiStateActive()
                && KotlinStdlib.durationCompare(
                    BanwaveHandlerFeature.INSTANCE.getCooldownTimer().getRemainingDuration(),
                    KotlinStdlib.durationZero()
                ) > 0) {
                composer.startReplaceGroup(-1057257060);
                StatusHudHost.renderSectionPrimary(composer, 0);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    "BANWAVE", null, ColorKt.Color(4294953047L),
                    null, TextUnitKt.getSp(14), null, null, null, 0L, null, null, 0L, 0, false, 0, 0,
                    null, NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), composer, 24966, 0, 131050
                );
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-1056975487);
                composer.endReplaceGroup();
            }

            if (StatusHudFeature.INSTANCE.isUiStateCached()) {
                composer.startReplaceGroup(-1056917517);
                StatusHudHost.renderSectionPrimary(composer, 0);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    "UPDATE AVAILABLE", null, ColorKt.Color(4289986304L),
                    null, TextUnitKt.getSp(14), null, null, null, 0L, null, null, 0L, 0, false, 0, 0,
                    null, NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), composer, 24966, 0, 131050
                );
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-1056627295);
                composer.endReplaceGroup();
            }

            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit composeContent(BoxScope boxScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            Object cachedFps = composer.rememberedValue();
            MutableState fpsState;
            if (cachedFps == Composer.Companion.getEmpty()) {
                fpsState = ComposeStateUtils.mutableStateOf(0);
                composer.updateRememberedValue(fpsState);
            } else {
                fpsState = (MutableState) cachedFps;
            }

            MutableState tpsState = (MutableState) ComposeStateUtils.remember(composer, () -> ComposeStateUtils.mutableStateOf("20.0"));
            MutableState dayState = (MutableState) ComposeStateUtils.remember(composer, () -> ComposeStateUtils.mutableStateOf(null));
            MutableState hollowsState = (MutableState) ComposeStateUtils.remember(composer, () -> ComposeStateUtils.mutableStateOf(false));
            MutableState serverState = (MutableState) ComposeStateUtils.remember(composer, () -> ComposeStateUtils.mutableStateOf("N/A"));
            MutableState pingState = (MutableState) ComposeStateUtils.remember(composer, () -> ComposeStateUtils.mutableStateOf(0));

            Object cachedTask = composer.rememberedValue();
            Function2 pollTask;
            if (cachedTask == Composer.Companion.getEmpty()) {
                pollTask = new StatusHudView.SingleplayerTask(fpsState, tpsState, dayState, hollowsState, serverState, pingState, null);
                composer.updateRememberedValue(pollTask);
            } else {
                pollTask = (Function2) cachedTask;
            }

            EffectsKt.LaunchedEffect(Unit.INSTANCE, pollTask, composer, 6);
            MacroHudComponents.renderSection(
                null,
                0.0F,
                0.0F,
                ComposableLambdaKt.rememberComposableLambda(
                    23534077,
                    true,
                    (Function3) (scope, c, n) -> StatusHudView.composeContent(
                        fpsState, tpsState, dayState, hollowsState, serverState, pingState,
                        (BoxScope) scope, (Composer) c, KotlinReflectBridge.unboxInt(n)
                    ),
                    composer,
                    54
                ),
                composer,
                3072,
                7
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final class SingleplayerTask extends SuspendLambda implements Function2<Object, Object, Object> {
        public Object coroutineSlot;
        public int label;
        public final MutableState uiState;
        public final MutableState uiStatePrimary;
        public final MutableState uiStateSecondary;
        public final MutableState uiStateFallback;
        public final MutableState uiStateExtra;
        public final MutableState uiStateAux;

        public SingleplayerTask(
            MutableState uiState,
            MutableState uiStatePrimary,
            MutableState uiStateSecondary,
            MutableState uiStateFallback,
            MutableState uiStateExtra,
            MutableState uiStateAux,
            Continuation continuation
        ) {
            super(2, continuation);
            this.uiState = uiState;
            this.uiStatePrimary = uiStatePrimary;
            this.uiStateSecondary = uiStateSecondary;
            this.uiStateFallback = uiStateFallback;
            this.uiStateExtra = uiStateExtra;
            this.uiStateAux = uiStateAux;
        }

        public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((StatusHudView.SingleplayerTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch (this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    break;
                case 1:
                    Minecraft ignoredSlot = (Minecraft) this.coroutineSlot;
                    ResultKt.throwOnFailure(obj);
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }

            long delayMs = DurationKt.toDuration(500, DurationUnit.MILLISECONDS);
            do {
                Minecraft mc = Minecraft.getInstance();
                StatusHudView.processUiStateSecondaryAlt(this.uiState, mc.getFps());
                StatusHudView.processUiState(this.uiStatePrimary, String.format("%.1f", Float.valueOf(ServerTickTracker.INSTANCE.getAverageTps())));
                Long dayCount = mc.level != null ? Long.valueOf(RangesKt.coerceAtLeast(mc.level.getOverworldClockTime(), 0L) / 24000L) : null;
                StatusHudView.processUiStatePrimaryExtra(this.uiStateSecondary, dayCount);
                StatusHudView.processUiStateExtra(
                    this.uiStateFallback,
                    SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.CRYSTAL_HOLLOWS
                );
                String serverName = HypixelServerDetector.INSTANCE.getText();
                StatusHudView.processUiStateFallback(this.uiStateExtra, serverName != null ? serverName : "Singleplayer");
                StatusHudView.processUiStateFallbackAlt(this.uiStateAux, (int) ServerPingTracker.INSTANCE.getDistancePrimary());
                this.coroutineSlot = SpillingKt.nullOutSpilledVariable(mc);
                this.label = 1;
            } while (KotlinStdlib.delayDuration(delayMs, this) != coroutineSuspended);

            return coroutineSuspended;
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.launchCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new StatusHudView.SingleplayerTask(
                this.uiState, this.uiStatePrimary, this.uiStateSecondary,
                this.uiStateFallback, this.uiStateExtra, this.uiStateAux, continuation
            );
        }
    }
}
