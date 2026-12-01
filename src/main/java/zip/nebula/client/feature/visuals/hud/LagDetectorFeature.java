package zip.nebula.client.feature.visuals.hud;

import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.foundation.layout.Arrangement.Horizontal;
import androidx.compose.foundation.layout.Arrangement.HorizontalOrVertical;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.ui.Alignment.Vertical;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.style.TextOverflow;
import androidx.compose.ui.unit.TextUnitKt;
import kotlin.ResultKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function3;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.DelayKt;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.hud.core.MacroHudComponents;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.Arrays;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.Clock.System;
import kotlin.time.Duration;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import me.kbrewster.eventbus.Subscribe;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.SettingsOwner;
import zip.nebula.client.config.setting.ActionSetting;
import zip.nebula.client.config.setting.BannerSetting;
import zip.nebula.client.config.setting.ColorSetting;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.ItemFilterSetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.MultiSelectSetting;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.config.setting.OrderableMultiSelectSetting;
import zip.nebula.client.config.setting.RangeSliderSetting;
import zip.nebula.client.config.setting.RouteOptionSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.StringListSetting;
import zip.nebula.client.config.setting.TextSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.ServerTickTracker;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.general.VisualsModule;
import zip.nebula.client.ui.hud.core.HudPanelEntry;
import zip.nebula.client.ui.hud.layout.HudResizeLayout;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class LagDetectorFeature implements FeatureBase, SettingsOwner {
   public static final LagDetectorFeature INSTANCE = new LagDetectorFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory lagDetectorCategory = ConfigManager.getOrCreateCategoryWithDefaults(VisualsModule.INSTANCE.getConfigManager(), "Lag Detector", null, 2, null);
   public static final List lagIndicator = CollectionsKt.listOf(
      new HudPanelEntry("Lag Indicator", ((kotlin.jvm.functions.Function0) LagDetectorFeature::isReadyPrimary), ((kotlin.jvm.functions.Function0) LagDetectorFeature::isReady), LagDetectorFeature.LagHudComposables.INSTANCE.getFunction())
   );
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Show Lag Indicator", null, null, null, 28, null);
   public static final MutableState uiState = ComposeStateUtils.mutableStateOf(false);
   public static Instant startedAt = Instant.Companion.getDISTANT_PAST();


   private void updateState() {
      this.setUiState(false);
      startedAt = Instant.Companion.getDISTANT_PAST();
   }

   private void setUiState(boolean flag) {
      MutableState state = uiState;
      Boolean boolVal = flag;
      state.setValue(boolVal);
   }


   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (MinecraftAccessor.getPlayer() != null
         && MinecraftAccessor.getLevel() != null
         && !MinecraftAccessor.getInstance().isLocalServer()
         && ServerTickTracker.INSTANCE.hasReceivedPing()
         && ServerTickTracker.INSTANCE.isLaggingOverMs(300L)) {
         if (!this.isUiState()) {
            startedAt = System.INSTANCE.now();
         }

         this.setUiState(true);
      } else {
         this.updateState();
      }
   }



   public static final boolean isReady() {
      return INSTANCE.isUiState();
   }


   public final long getTimestamp() {
      return startedAt.compareTo(Instant.Companion.getDISTANT_PAST()) <= 0
         ? KotlinStdlib.durationZero()
         : KotlinStdlib.durationUnbox((Duration)RangesKt.coerceAtLeast(
               KotlinStdlib.durationBox(KotlinStdlib.instantMinus(System.INSTANCE.now(), startedAt)),
               KotlinStdlib.durationBox(KotlinStdlib.durationZero())
            ));
   }

   public final boolean isUiState() {
      State state = uiState;
      return (Boolean)state.getValue();
   }

   public static final boolean isReadyPrimary() {
      return INSTANCE.getEnabled();
   }

   @Override
   public SettingCategory getSettingCategory() {
      return lagDetectorCategory;
   }










   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      this.updateState();
   }


   public final boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   @Override
   public List getFeatureSettings() {
      return lagIndicator;
   }

   static {
      KProperty[] kPropertys = new KProperty[]{new PropertyReference1Impl(LagDetectorFeature.class, "enabled", "getEnabled()Z", 0)};
      DELEGATED_PROPERTIES = kPropertys;
   }

   public final String getLabel() {
      String str = "%.1fs";
      Object[] objs = new Object[]{
         startedAt.compareTo(Instant.Companion.getDISTANT_PAST()) <= 0
            ? 0.0
            : (double)KotlinStdlib.durationInWholeMillis(KotlinStdlib.durationUnbox((Duration)RangesKt.coerceAtLeast(
                        KotlinStdlib.durationBox(KotlinStdlib.instantMinus(System.INSTANCE.now(), startedAt)),
                        KotlinStdlib.durationBox(KotlinStdlib.durationZero())
                     )))
               / 1000.0
      };
      return String.format(str, objs);
   }


   public final static class LagHudComposables {
      public static final LagDetectorFeature.LagHudComposables INSTANCE = new LagDetectorFeature.LagHudComposables();
      public static Function2 function = ComposableLambdaKt.composableLambdaInstance(-1785475449, false, ((kotlin.jvm.functions.Function2) (composer, number) -> LagDetectorFeature.LagHudComposables.composeContent((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public final Function2 getFunction() {
         return function;
      }

      public static final Unit composeContent(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            LagDetectorFeature.LagHudComposables.LagHudEntrypoint.renderSection(composer, 0);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }

      public final static class LagHudEntrypoint {
         public static final Unit composeContent(int idx, Composer composer, int changed) {
            renderSection(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
            return Unit.INSTANCE;
         }

         public static final void renderSection(Composer composer2, int idx) {
            composer2 = composer2.startRestartGroup(365556001);
            if (composer2.shouldExecute(idx != 0, idx & 1)) {
               HudResizeLayout.hudResizeContainer(null, Alignment.Companion.getCenter(), ServerLagHudView.INSTANCE.getFunction(), composer2, 432, 1);
            } else {
               composer2.skipToGroupEnd();
            }

            ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
            if (scopeUpdateScope != null) {
               scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> LagDetectorFeature.LagHudComposables.LagHudEntrypoint.composeContent(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
            }
         }
      }
   }

    public static final class ServerLagHudView {
       public static final ServerLagHudView INSTANCE = new ServerLagHudView();
       public static Function3 function = ComposableLambdaKt.composableLambdaInstance(-282009975, false, ((kotlin.jvm.functions.Function3) (boxScope, composer, number) -> ServerLagHudView.composeContent((androidx.compose.foundation.layout.BoxScope) boxScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

       public final Function3 getFunction() {
          return function;
       }

       public static final Unit composeContent(BoxScope boxScope2, Composer composer2, int idx) {
          if (composer2.shouldExecute((idx & 17) != 16, idx & 1)) {
             Object remembered = ComposeStateUtils.remember(composer2, () -> ComposeStateUtils.mutableStateOf(LagDetectorFeature.INSTANCE.getLabel()));

             MutableState state2 = (MutableState)remembered;
             remembered = LagDetectorFeature.INSTANCE.isUiState();
             Object remembered2 = ComposeStateUtils.remember(composer2, () -> new ServerLagHudView.UiStateTask(state2, null));

             EffectsKt.LaunchedEffect(remembered, (Function2)remembered2, composer2, 0);
             remembered = Modifier.Companion;
             byte sizeDp = 34;
             MacroHudComponents.renderSection(
                ComposeLayout.widthIn((Modifier)remembered, ComposeUnits.dp((float)sizeDp), 0.0F, 2),
                0.0F,
                0.0F,
                ComposableLambdaKt.rememberComposableLambda(1304156501, true, ((kotlin.jvm.functions.Function3) (boxScope, composer, number) -> ServerLagHudView.composeContent(state2, (androidx.compose.foundation.layout.BoxScope) boxScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54),
                composer2,
                3078,
                6
             );
          } else {
             composer2.skipToGroupEnd();
          }

          return Unit.INSTANCE;
       }

       private static final String resolveLabelForUiState(MutableState state) {
          androidx.compose.runtime.State state2 = state;
          return (String)state2.getValue();
       }

       public static final void processUiState(MutableState state, String str) {
          processUiStatePrimary(state, str);
       }

       public static final Unit composeContent(MutableState state, BoxScope boxScope, Composer composer, int idx) {
          if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
             Modifier Companion = Modifier.Companion;
             byte sizeDp = 8;
             float dpSize = ComposeUnits.dp((float)sizeDp);
             sizeDp = 7;
             Modifier modifier = ComposeLayout.paddingHV(Companion, dpSize, ComposeUnits.dp((float)sizeDp));
             Vertical centerVertically = Alignment.Companion.getCenterVertically();
             byte sizeDp2 = 8;
             HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float)sizeDp2));
             Horizontal horizontal = horizontalOrVertical;
             short mask = 438;
             MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer, 14 & mask >> 3 | 112 & mask >> 3);
             int index = 112 & mask << 3;
             ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier);
             Companion = Modifier.Companion;
             byte sizeDp3 = 20;
             Modifier modifier3 = ComposeLayout.size(Companion, ComposeUnits.dp((float)sizeDp3));
             Alignment center = Alignment.Companion.getCenter();
             byte sizeDp4 = 54;
             boolean matched = false;
             MeasurePolicy measurePolicy2 = BoxKt.maybeCachedBoxMeasurePolicy(center, matched);
             int index2 = 112 & sizeDp4 << 3;
             ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy2, modifier3);
             Painter painter = ComposeImageResources.rememberIconPainter("wifi", composer, 6);
             Modifier Companion2 = Modifier.Companion;
             byte sizeDp5 = 20;
             Companion2 = ComposeLayout.size(Companion2, ComposeUnits.dp((float)sizeDp5));
             long val;
             if (LagDetectorFeature.INSTANCE.isUiState()) {
                composer.startReplaceGroup(-1830809435);
                long color = ThemeColors.INSTANCE.error(composer, 6);
                composer.endReplaceGroup();
                val = color;
             } else {
                composer.startReplaceGroup(-1830808175);
                long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.hudTextPrimary(composer, 6), 0.4F);
                composer.endReplaceGroup();
                val = color2;
             }

             ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, "Server Lag", Companion2, val, composer, 432 | Painter.$stable, 0);
             composer.endNode();
             String str = "Lagging for " + resolveLabelForUiState(state);
             TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
             long sp = TextUnitKt.getSp(12);
             long color3 = ThemeColors.INSTANCE.hudTextPrimary(composer, 6);
             int index3 = ComposeGraphics.textOverflowEllipsis();
             ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                str, null, color3, null, sp, null, null, null, 0L, null, null, 0L, index3, false, 1, 0, null, body_medium_style, composer, 24576, 24960, 110570
             );
             composer.endNode();
          } else {
             composer.skipToGroupEnd();
          }

          return Unit.INSTANCE;
       }

       private static final void processUiStatePrimary(MutableState state, String str) {
          state.setValue(str);
       }

       public static final class UiStateTask extends SuspendLambda implements Function2<Object, Object, Object> {
          public int label;
          public final MutableState uiState;

          // $VF: Irreducible bytecode was duplicated to produce valid code
          @Override
          public final Object invokeSuspend(Object obj) {
             Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
             switch (this.label) {
                case 0:
                   ResultKt.throwOnFailure(obj);
                   break;
                case 1:
                   ResultKt.throwOnFailure(obj);
                   break;
                default:
                   throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
             }

             while (LagDetectorFeature.INSTANCE.isUiState()) {
                ServerLagHudView.processUiState(this.uiState, LagDetectorFeature.INSTANCE.getLabel());
                Continuation continuation = this;
                this.label = 1;
                if (DelayKt.delay(100L, continuation) == coroutineSuspended) {
                   return coroutineSuspended;
                }
             }

             ServerLagHudView.processUiState(this.uiState, LagDetectorFeature.INSTANCE.getLabel());
             return Unit.INSTANCE;
          }

          @Override
          public Object invoke(Object obj, Object obj2) {
             return this.launchCoroutine((CoroutineScope)obj, (Continuation)obj2);
          }

          public UiStateTask(MutableState uiState2, Continuation continuation) {
             super(2, continuation);
             this.uiState = uiState2;
          }

          @Override
          public final Continuation create(Object obj, Continuation continuation) {
             return new ServerLagHudView.UiStateTask(this.uiState, continuation);
          }

          public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
             return ((ServerLagHudView.UiStateTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
          }
       }
    }
}
