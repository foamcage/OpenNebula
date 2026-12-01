package zip.nebula.client.feature.visuals.hud;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.Horizontal;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Vertical;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.geometry.Offset;
import androidx.compose.ui.graphics.Brush.Companion;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.graphics.Shadow;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.font.FontWeight;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.Arrays;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.ranges.RangesKt;
import kotlin.time.Duration;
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
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.hud.core.MacroHudComponents;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class StatusHudView {
   public static final StatusHudView INSTANCE = new StatusHudView();
   public static Function3 function = ComposableLambdaKt.composableLambdaInstance(430940721, false, ((kotlin.jvm.functions.Function3) (boxScope, composer, number) -> StatusHudView.composeContent((androidx.compose.foundation.layout.BoxScope) boxScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

   public static final void processUiState(MutableState state, String str) {
      processUiStatePrimary(state, str);
   }

   private static final void processUiStatePrimary(MutableState state, String str) {
      state.setValue(str);
   }

   public final Function3 getFunction() {
      return function;
   }

   private static final void processUiStateAlt(MutableState state, int idx) {
      Integer intVal = idx;
      state.setValue(intVal);
   }

   private static final boolean matchesUiState(MutableState state) {
      androidx.compose.runtime.State state2 = state;
      return (Boolean)state2.getValue();
   }

   public static final void processUiStateExtra(MutableState state, boolean flag) {
      processUiStatePrimarySecondary(state, flag);
   }

   private static final void processUiStateSecondary(MutableState state, String str) {
      state.setValue(str);
   }

   private static final String resolveLabelForUiState(MutableState state) {
      androidx.compose.runtime.State state2 = state;
      return (String)state2.getValue();
   }

   public static final Unit composeContent(
      MutableState state, MutableState state2, MutableState state3, MutableState state4, MutableState state5, MutableState state6, BoxScope boxScope, Composer composer, int idx
   ) {
      if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
         Modifier Companion = Modifier.Companion;
         byte sizeDp = 18;
         float dpSize = ComposeUnits.dp((float)sizeDp);
         sizeDp = 11;
         Modifier modifier = ComposeLayout.paddingHV(Companion, dpSize, ComposeUnits.dp((float)sizeDp));
         Vertical centerVertically = Alignment.Companion.getCenterVertically();
         short mask = 390;
         Horizontal start = Arrangement.INSTANCE.getStart();
         MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(start, centerVertically, composer, 14 & mask >> 3 | 112 & mask >> 3);
         ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier);
         TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
         Companion Companion2 = androidx.compose.ui.graphics.Brush.Companion;
         Color[] colors = new Color[]{
            ComposeGraphics.colorBox(ThemeColors.INSTANCE.primary(composer, 6)),
            ComposeGraphics.colorBox(ThemeColors.INSTANCE.secondary(composer, 6))
         };
         TextStyle textStyle = ComposeTextUnitReflectBridge.TextStyle_copy_Ns73l9s$default(
            body_medium_style,
            ComposeGraphics.linearGradient(CollectionsKt.listOf(colors), 0L, 0L, 0, 14),
            0.0F,
            0L,
            null,
            null,
            null,
            null,
            null,
            0L,
            null,
            null,
            null,
            0L,
            null,
            KotlinReflectBridge.newSynthetic(Shadow.class, "(JJFLkotlin/jvm/internal/DefaultConstructorMarker;)V", ThemeColors.INSTANCE.primary(composer, 6), ComposeUnits.offsetZero(), 18.0F, null),
            null,
            0,
            0,
            0L,
            null,
            null,
            null,
            0,
            0,
            null,
            33538046,
            null
         );
         long sp = TextUnitKt.getSp(20);
         FontWeight semiBold = FontWeight.Companion.getSemiBold();
         ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
            "nebula", null, 0L, null, sp, null, semiBold, null, 0L, null, null, 0L, 0, false, 0, 0, null, textStyle, composer, 1597446, 0, 130990
         );
         if (!StatusHudFeature.INSTANCE.isUiState() && !StatusHudFeature.INSTANCE.isUiStatePrimary()) {
            composer.startReplaceGroup(-1060343327);
            composer.endReplaceGroup();
         } else {
            composer.startReplaceGroup(-1061230330);
            StatusHudHost.renderSectionPrimary(composer, 0);
            if (StatusHudFeature.INSTANCE.isUiState()) {
               composer.startReplaceGroup(-1061138942);
               String branch = NebulaClient.INSTANCE.getBRANCH();
               TextStyle body_medium_style2 = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
               long sp2 = TextUnitKt.getSp(14);
               long color = ThemeColors.INSTANCE.primary(composer, 6);
               ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                  branch, null, color, null, sp2, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_medium_style2, composer, 24576, 0, 131050
               );
               composer.endReplaceGroup();
            } else {
               composer.startReplaceGroup(-1060872063);
               composer.endReplaceGroup();
            }

            if (StatusHudFeature.INSTANCE.isUiState() && StatusHudFeature.INSTANCE.isUiStatePrimary()) {
               composer.startReplaceGroup(-1060792331);
               Companion = Modifier.Companion;
               byte sizeDp2 = 6;
               SpacerKt.Spacer(ComposeLayout.width(Companion, ComposeUnits.dp((float)sizeDp2)), composer, 6);
               composer.endReplaceGroup();
            } else {
               composer.startReplaceGroup(-1060719295);
               composer.endReplaceGroup();
            }

            if (StatusHudFeature.INSTANCE.isUiStatePrimary()) {
               composer.startReplaceGroup(-1060634789);
               String str = "v" + NebulaClient.INSTANCE.getVERSION();
               TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
               long sp3 = TextUnitKt.getSp(14);
               long color2 = ThemeColors.INSTANCE.hudTextMuted(composer, 6);
               ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                  str, null, color2, null, sp3, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style, composer, 24576, 0, 131050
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
            String text = String.valueOf(resolveCountForUiStatePrimary(state));
            TextStyle body_medium_style3 = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long sp4 = TextUnitKt.getSp(14);
            long color3 = ThemeColors.INSTANCE.hudTextPrimary(composer, 6);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
               text, null, color3, null, sp4, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_medium_style3, composer, 24576, 0, 131050
            );
            Companion = Modifier.Companion;
            byte sizeDp3 = 4;
            SpacerKt.Spacer(ComposeLayout.width(Companion, ComposeUnits.dp((float)sizeDp3)), composer, 6);
            textStyle = NebulaTypography.INSTANCE.getBODY_STYLE();
            sp = TextUnitKt.getSp(12);
            long color4 = ThemeColors.INSTANCE.hudTextMuted(composer, 6);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
               "FPS", null, color4, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, textStyle, composer, 24582, 0, 131050
            );
            composer.endReplaceGroup();
         } else {
            composer.startReplaceGroup(-1059691583);
            composer.endReplaceGroup();
         }

         if (StatusHudFeature.INSTANCE.isUiStateFallback()) {
            composer.startReplaceGroup(-1059606922);
            StatusHudHost.renderSectionPrimary(composer, 0);
            String text2 = resolveLabelForUiStatePrimary(state2);
            TextStyle body_medium_style4 = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long sp5 = TextUnitKt.getSp(14);
            long color5 = ThemeColors.INSTANCE.hudTextPrimary(composer, 6);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
               text2, null, color5, null, sp5, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_medium_style4, composer, 24576, 0, 131050
            );
            Companion = Modifier.Companion;
            byte sizeDp4 = 4;
            SpacerKt.Spacer(ComposeLayout.width(Companion, ComposeUnits.dp((float)sizeDp4)), composer, 6);
            textStyle = NebulaTypography.INSTANCE.getBODY_STYLE();
            sp = TextUnitKt.getSp(12);
            long color6 = ThemeColors.INSTANCE.hudTextMuted(composer, 6);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
               "TPS", null, color6, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, textStyle, composer, 24582, 0, 131050
            );
            composer.endReplaceGroup();
         } else {
            composer.startReplaceGroup(-1059042815);
            composer.endReplaceGroup();
         }

         if (!StatusHudFeature.INSTANCE.isUiStateExtra()
            || resolveElapsedMsForUiState(state3) == null
            || StatusHudFeature.INSTANCE.isUiStateAux() && !matchesUiState(state4)) {
            composer.startReplaceGroup(-1058309727);
            composer.endReplaceGroup();
         } else {
            composer.startReplaceGroup(-1058876717);
            StatusHudHost.renderSectionPrimary(composer, 0);
            String text3 = String.valueOf(resolveElapsedMsForUiState(state3));
            TextStyle body_medium_style5 = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long sp6 = TextUnitKt.getSp(14);
            long color7 = ThemeColors.INSTANCE.hudTextPrimary(composer, 6);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
               text3, null, color7, null, sp6, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_medium_style5, composer, 24576, 0, 131050
            );
            Companion = Modifier.Companion;
            byte sizeDp5 = 4;
            SpacerKt.Spacer(ComposeLayout.width(Companion, ComposeUnits.dp((float)sizeDp5)), composer, 6);
            textStyle = NebulaTypography.INSTANCE.getBODY_STYLE();
            sp = TextUnitKt.getSp(12);
            long color8 = ThemeColors.INSTANCE.hudTextMuted(composer, 6);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
               "DAY", null, color8, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, textStyle, composer, 24582, 0, 131050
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
               String text4 = resolveLabelForUiState(state5);
               TextStyle body_medium_style6 = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
               long sp7 = TextUnitKt.getSp(14);
               long color9 = ThemeColors.INSTANCE.hudTextPrimary(composer, 6);
               ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                  text4, null, color9, null, sp7, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_medium_style6, composer, 24576, 0, 131050
               );
               composer.endReplaceGroup();
            } else {
               composer.startReplaceGroup(-1057830591);
               composer.endReplaceGroup();
            }

            if (StatusHudFeature.INSTANCE.isUiStateAlt() && resolveCountForUiState(state6) > 0) {
               composer.startReplaceGroup(-1057759415);
               if (StatusHudFeature.INSTANCE.isUiStateNext()) {
                  composer.startReplaceGroup(520069469);
                  Companion = Modifier.Companion;
                  byte sizeDp6 = 6;
                  SpacerKt.Spacer(ComposeLayout.width(Companion, ComposeUnits.dp((float)sizeDp6)), composer, 6);
                  composer.endReplaceGroup();
               } else {
                  composer.startReplaceGroup(-1057688735);
                  composer.endReplaceGroup();
               }

               String text5 = resolveCountForUiState(state6) + " ms";
               TextStyle body_style2 = NebulaTypography.INSTANCE.getBODY_STYLE();
               long sp8 = TextUnitKt.getSp(12);
               long color10 = ThemeColors.INSTANCE.hudTextMuted(composer, 6);
               ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                  text5, null, color10, null, sp8, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style2, composer, 24576, 0, 131050
               );
               composer.endReplaceGroup();
            } else {
               composer.startReplaceGroup(-1057398079);
               composer.endReplaceGroup();
            }

            composer.endReplaceGroup();
         }

         if (StatusHudFeature.INSTANCE.isUiStateActive()
            && KotlinStdlib.durationCompare(BanwaveHandlerFeature.INSTANCE.getCooldownTimer().getRemainingDuration(), KotlinStdlib.durationZero())
               > 0) {
            composer.startReplaceGroup(-1057257060);
            StatusHudHost.renderSectionPrimary(composer, 0);
            textStyle = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            sp = TextUnitKt.getSp(14);
            long color11 = ColorKt.Color(4294953047L);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
               "BANWAVE", null, color11, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, textStyle, composer, 24966, 0, 131050
            );
            composer.endReplaceGroup();
         } else {
            composer.startReplaceGroup(-1056975487);
            composer.endReplaceGroup();
         }

         if (StatusHudFeature.INSTANCE.isUiStateCached()) {
            composer.startReplaceGroup(-1056917517);
            StatusHudHost.renderSectionPrimary(composer, 0);
            textStyle = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            sp = TextUnitKt.getSp(14);
            long color12 = ColorKt.Color(4289986304L);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
               "UPDATE AVAILABLE", null, color12, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, textStyle, composer, 24966, 0, 131050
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

   private static final void processUiStatePrimaryAlt(MutableState state, int idx) {
      Integer intVal = idx;
      state.setValue(intVal);
   }

   private static final void processUiStateEntry(MutableState state, Long longVal) {
      state.setValue(longVal);
   }

   public static final void processUiStatePrimaryExtra(MutableState state, Long longVal) {
      processUiStateEntry(state, longVal);
   }

   private static final int resolveCountForUiState(MutableState state) {
      androidx.compose.runtime.State state2 = state;
      return ((Number)state2.getValue()).intValue();
   }

   public static final void processUiStateFallback(MutableState state, String str) {
      processUiStateSecondary(state, str);
   }

   public static final void processUiStateSecondaryAlt(MutableState state, int idx) {
      processUiStateAlt(state, idx);
   }

   private static final Long resolveElapsedMsForUiState(MutableState state) {
      androidx.compose.runtime.State state2 = state;
      return (Long)state2.getValue();
   }

   private static final String resolveLabelForUiStatePrimary(MutableState state) {
      androidx.compose.runtime.State state2 = state;
      return (String)state2.getValue();
   }

   public static final void processUiStateFallbackAlt(MutableState state, int idx) {
      processUiStatePrimaryAlt(state, idx);
   }

   public static final Unit composeContent(BoxScope boxScope2, Composer composer2, int idx) {
      if (composer2.shouldExecute((idx & 17) != 16, idx & 1)) {
         Object obj = composer2.rememberedValue();
         Object item;
         if (obj == Composer.Companion.getEmpty()) {
            MutableState state = ComposeStateUtils.mutableStateOf(0);
            composer2.updateRememberedValue(state);
            item = state;
         } else {
            item = obj;
         }

         MutableState state2 = (MutableState)item;
         item = ComposeStateUtils.remember(composer2, () -> ComposeStateUtils.mutableStateOf("20.0"));

         MutableState state4 = (MutableState)item;
         item = ComposeStateUtils.remember(composer2, () -> ComposeStateUtils.mutableStateOf(null));

         MutableState state6 = (MutableState)item;
         item = ComposeStateUtils.remember(composer2, () -> ComposeStateUtils.mutableStateOf(false));

         MutableState state8 = (MutableState)item;
         item = ComposeStateUtils.remember(composer2, () -> ComposeStateUtils.mutableStateOf("N/A"));

         obj = (MutableState)item;
         item = ComposeStateUtils.remember(composer2, () -> ComposeStateUtils.mutableStateOf(0));

         MutableState state11 = (MutableState)item;
         item = Unit.INSTANCE;
         Object cachedValue = composer2.rememberedValue();
         Object item2;
         if (cachedValue == Composer.Companion.getEmpty()) {
            Unit unit = (Unit)item;
            item2 = new StatusHudView.SingleplayerTask(state2, state4, state6, state8, (MutableState)obj, state11, null);
            item = unit;
            Function2 block = (Function2)item2;
            composer2.updateRememberedValue(block);
            item2 = block;
         } else {
            item2 = cachedValue;
         }

         EffectsKt.LaunchedEffect(item, (Function2)item2, composer2, 6);
         final androidx.compose.runtime.MutableState captured1 = (MutableState)obj;
         MacroHudComponents.renderSection(
            null,
            0.0F,
            0.0F,
            ComposableLambdaKt.rememberComposableLambda(
               23534077, true, ((kotlin.jvm.functions.Function3) (boxScope, composer, number) -> StatusHudView.composeContent(state2, state4, state6, state8, captured1, state11, (androidx.compose.foundation.layout.BoxScope) boxScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54
            ),
            composer2,
            3072,
            7
         );
      } else {
         composer2.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   private static final int resolveCountForUiStatePrimary(MutableState state) {
      androidx.compose.runtime.State state2 = state;
      return ((Number)state2.getValue()).intValue();
   }

   private static final void processUiStatePrimarySecondary(MutableState state, boolean flag) {
      Boolean boolVal = flag;
      state.setValue(boolVal);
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

      public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
         return ((StatusHudView.SingleplayerTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      // $VF: Irreducible bytecode was duplicated to produce valid code
      @Override
      public final Object invokeSuspend(Object obj) {
         Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               break;
            case 1:
               Minecraft coroutineSlot2 = (Minecraft)this.coroutineSlot;
               ResultKt.throwOnFailure(obj);
               break;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }

         long val;
         Continuation continuation;
         do {
            Minecraft instance = Minecraft.getInstance();
            StatusHudView.processUiStateSecondaryAlt(this.uiState, instance.getFps());
            MutableState uiStatePrimary2 = this.uiStatePrimary;
            String str = "%.1f";
            Object[] objs = new Object[]{Float.valueOf(ServerTickTracker.INSTANCE.getAverageTps())};
            StatusHudView.processUiState(uiStatePrimary2, String.format(str, objs));
            StatusHudView.processUiStatePrimaryExtra(
               this.uiStateSecondary, instance.level != null ? Long.valueOf(RangesKt.coerceAtLeast(instance.level.getOverworldClockTime(), 0L) / 24000L) : null
            );
            StatusHudView.processUiStateExtra(this.uiStateFallback, SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.CRYSTAL_HOLLOWS);
            MutableState uiStateExtra2 = this.uiStateExtra;
            String text = HypixelServerDetector.INSTANCE.getText();
            if (text == null) {
               text = "Singleplayer";
            }

            StatusHudView.processUiStateFallback(uiStateExtra2, text);
            StatusHudView.processUiStateFallbackAlt(this.uiStateAux, (int)ServerPingTracker.INSTANCE.getDistancePrimary());
            val = DurationKt.toDuration(500, DurationUnit.MILLISECONDS);
            continuation = this;
            this.coroutineSlot = SpillingKt.nullOutSpilledVariable(instance);
            this.label = 1;
         } while (KotlinStdlib.delayDuration(val, continuation) != coroutineSuspended);

         return coroutineSuspended;
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.launchCoroutine((CoroutineScope)obj, (Continuation)obj2);
      }

      public SingleplayerTask(MutableState uiState2, MutableState uiStatePrimary2, MutableState uiStateSecondary2, MutableState uiStateFallback2, MutableState uiStateExtra2, MutableState uiStateAux2, Continuation continuation) {
         super(2, continuation);
         this.uiState = uiState2;
         this.uiStatePrimary = uiStatePrimary2;
         this.uiStateSecondary = uiStateSecondary2;
         this.uiStateFallback = uiStateFallback2;
         this.uiStateExtra = uiStateExtra2;
         this.uiStateAux = uiStateAux2;
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         return new StatusHudView.SingleplayerTask(this.uiState, this.uiStatePrimary, this.uiStateSecondary, this.uiStateFallback, this.uiStateExtra, this.uiStateAux, continuation);
      }
   }
}
