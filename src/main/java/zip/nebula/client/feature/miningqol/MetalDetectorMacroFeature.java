package zip.nebula.client.feature.miningqol;

import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import java.util.Arrays;
import zip.nebula.client.ui.hud.core.HudStat;
import zip.nebula.client.ui.hud.core.MacroHudComponents;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import com.mojang.blaze3d.platform.InputConstants.Key;
import dev.obliqa.ObliqaBootstrapGuard;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.config.ConfigManager;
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
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.mining.MiningQolModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.util.io.DesktopNotificationService;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.feature.miningqol.metaldetector.DivanScavengedTools;
import zip.nebula.client.feature.miningqol.metaldetector.MetalDetectorMacroTask;
import zip.nebula.client.feature.miningqol.metaldetector.ScavengedToolSpec;
public final class MetalDetectorMacroFeature extends SkyblockMacroBase implements FeatureBase {
   public static final MetalDetectorMacroFeature INSTANCE = new MetalDetectorMacroFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), INSTANCE.getMacroName(), null, 2, null);
   public static final KeybindSetting toggleMetalDetectorMacroSetting = FeatureBase.keybindSettingWithDefaults(
      INSTANCE, InputController.INSTANCE.getKeyFromCode(-1), "Toggle Metal Detector Macro", null, ((kotlin.jvm.functions.Function1) boolVal -> MetalDetectorMacroFeature.handleDetectorMacro(((java.lang.Boolean) boolVal).booleanValue())), null, null, 52, null
   );
   public static final ToggleSetting showHudSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Show Stats HUD", null, null, null, 28, null);
   public static final List ITEMS = CollectionsKt.listOf(
      HudComposeLocals.createFeatureHudElementDefault(
         INSTANCE, "Metal Detector Stats", null, ((kotlin.jvm.functions.Function0) MetalDetectorMacroFeature::shouldDetectorMacroDirect), null, MetalDetectorMacroFeature.MetalDetectorHudSingletons.INSTANCE.getComposableContent(), 10, null
      )
   );
   public static final SliderSetting rotationSpeedSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 0.8, "Rotation Multiplier", "Lower is faster", 0.3, 2.0, 1, null, null, null, 448, null
   );
   public static final MacroTravelSettings travelController = new MacroTravelSettings(INSTANCE);
   public static final ToggleSetting stashToolsSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE,
      false,
      "Stash Scavenged Tools",
      "Once you carry every tool that has backpacks picked, put them all away, so they keep dropping evenly",
      null,
      null,
      24,
      null
   );
   public static final List ACTIVE_ITEMS;
   public static final ToggleSetting solverOverlayDelegate;
   public static final ToggleSetting showTracerDelegate;
   public static final ToggleSetting announceTreasureDelegate;
   public static final ToggleSetting showTimeTakenDelegate;
   public static final MacroStatsTracker.NamedEntry chests;
   public static String label;
   public static double threshold;
   public static int counter;

   public final boolean getSolverOverlay() {
      return (Boolean)solverOverlayDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }

   public final String getLabel() {
      return label;
   }

   @Override
   public void onFullPause() {
      this.onDisable();
   }

   public static ToggleSetting resolveToggleSetting(
      MetalDetectorMacroFeature metalDetectorMacroFeature, boolean flag, String str, String str2, Function0 action, int idx, Object obj
   ) {
      if ((idx & 4) != 0) {
         str2 = null;
      }

      if ((idx & 8) != 0) {
         action = ((kotlin.jvm.functions.Function0) MetalDetectorMacroFeature::shouldDetectorMacro);
      }

      return metalDetectorMacroFeature.resolveToggleSetting(flag, str, str2, action);
   }


   private boolean getShowHud() {
      return (Boolean)showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   public final double getThreshold() {
      return threshold;
   }


   public final boolean getAnnounceTreasure() {
      return (Boolean)announceTreasureDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfc97f0} ({@code Java_zip_nebula_client_llIIlllIllIIIIllllllllIIIlIIllllIIIIlIllIIIlIlIIIllIIlIlIIIIIlll__00024obliqa})
    * Original Class: {@code zip/nebula/client/llIIlllIllIIIIllllllllIIIlIIllllIIIIlIllIIIlIlIIIllIIlIlIIIIIlll}
    * @jniSymbol {@code lIlIIllllllIIIlIlllIllIllIIIIlIlllllIIIlIllllIlIlIIIlIlIlIllllII}
    */
   @Override
   public native void onDisable();



   public final MacroStatsTracker.NamedEntry getChests() {
      return chests;
   }

   public final boolean getShowTracer() {
      return (Boolean)showTracerDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }

   private ToggleSetting resolveToggleSetting(boolean flag, String str, String str2, Function0 action) {
      return SettingCategory.invokeWithDefaults(this.getSettingCategory(), flag, str, str2, ((kotlin.jvm.functions.Function0) () -> MetalDetectorMacroFeature.dispatchActionCallback(action)), null, 16, null);
   }

   public static final Unit handleText(String str) {
      NebulaChatLogger.processTextSecondary(INSTANCE.getMacroName(), str + ", disabling.");
      DesktopNotificationService.INSTANCE.processText(INSTANCE.getMacroName(), str);
      MacroLifecycleManager.INSTANCE.scheduleMacroTransition(INSTANCE, MacroLifecycleManager.Mode.ERROR);
      return Unit.INSTANCE;
   }

   @Override
   public KeybindSetting getToggleKeybind() {
      return toggleMetalDetectorMacroSetting;
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfc97f0} ({@code Java_zip_nebula_client_llIIlllIllIIIIllllllllIIIlIIllllIIIIlIllIIIlIlIIIllIIlIlIIIIIlll__00024obliqa})
    * Original Class: {@code zip/nebula/client/llIIlllIllIIIIllllllllIIIlIIllllIIIIlIllIIIlIlIIIllIIlIlIIIIIlll}
    * @jniSymbol {@code lIIllIIlllIlIlIIlIllIIIllIlIllllllIllIIIlIllIIlIlIIlIIlIlllIlIlI}
    */
   @Override
   public native boolean onEnable();

   public final String getText() {
      return Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), this) ? MetalDetectorMacroTask.INSTANCE.getText() : "Idle";
   }

   public final Number getRotationSpeed() {
      return (Number)rotationSpeedSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }


   public static final boolean shouldDetectorMacro() {
      return false;
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfc97f0} ({@code Java_zip_nebula_client_llIIlllIllIIIIllllllllIIIlIIllllIIIIlIllIIIlIlIIIllIIlIlIIIIIlll__00024obliqa})
    * Original Class: {@code zip/nebula/client/llIIlllIllIIIIllllllllIIIlIIllllIIIIlIllIIIlIlIIIllIIlIlIIIIIlll}
    * @jniSymbol {@code lIIIlIIIIIIIIllIIlIlllIlIlIlIlIlIIIllIlIlIllIIlIIIllIIIllIllIlII}
    */
   @Override
   public native void onSchedulerBreakStart();

   public static final Unit handleDetectorMacro(boolean flag) {
      if (flag) {
         MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
      }

      return Unit.INSTANCE;
   }

   @Override
   public SettingCategory getSettingCategory() {
      return mainCategory;
   }











   @Override
   public List getFeatureSettings() {
      return ITEMS;
   }

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (!MetalDetectorMacroTask.INSTANCE.isRunning()) {
         MetalDetectorMacroTask metalDetectorMacroTask = MetalDetectorMacroTask.INSTANCE;
         Object unit = Unit.INSTANCE;
         MacroTravelSettings travelConfig2 = this.getTravelConfig();
         double value2 = this.getRotationSpeed().doubleValue();
         List list;
         if (this.getStashTools()) {
            Iterable items = DivanScavengedTools.getITEMS();
            Iterable iterable = ACTIVE_ITEMS;
            double value3 = value2;
            MacroTravelSettings macroTravelSettings = travelConfig2;
            Unit unit2 = ((Unit) unit);
            MetalDetectorMacroTask metalDetectorMacroTask2 = metalDetectorMacroTask;
            Iterator it = items.iterator();
            Iterator it2 = iterable.iterator();
            ArrayList list2 = new ArrayList(Math.min(CollectionsKt.collectionSizeOrDefault(items, 10), CollectionsKt.collectionSizeOrDefault(iterable, 10)));

            while (it.hasNext() && it2.hasNext()) {
               unit = it.next();
               OrderableMultiSelectSetting orderableMultiSelectSetting = (OrderableMultiSelectSetting)it2.next();
               Object scavengedToolSpec = (unit);
               int[] value = (int[])orderableMultiSelectSetting.getValue();
               int[] idxs = value;
               Collection list3 = new ArrayList(value.length);
               int idx = 0;

               for (int i = value.length; idx < i; idx++) {
                  int index = idxs[idx];
                  list3.add(index + 1);
               }

               list2.add(TuplesKt.to(((ScavengedToolSpec) scavengedToolSpec), CollectionsKt.sorted((List)list3)));
            }

            List list4 = list2;
            items = list4;
            Collection list5 = new ArrayList();

            for (Object item : items) {
               Pair pair = (Pair)item;
               if (!((Collection)pair.getSecond()).isEmpty()) {
                  list5.add(item);
               }
            }

            list4 = (List)list5;
            metalDetectorMacroTask = metalDetectorMacroTask2;
            unit = unit2;
            travelConfig2 = macroTravelSettings;
            value2 = value3;
            list = list4;
         } else {
            list = CollectionsKt.emptyList();
         }

         Function2 block = (str, number) -> MetalDetectorMacroFeature.handleText((java.lang.String) str, ((java.lang.Number) number).doubleValue());
         Function1 callback = str -> MetalDetectorMacroFeature.handleText((java.lang.String) str);
         Function2 block2 = block;
         List list6 = list;
         double value4 = value2;
         MacroTravelSettings macroTravelSettings2 = travelConfig2;
         metalDetectorMacroTask.handleResult(((Unit) unit), new MetalDetectorMacroTask.Settings(macroTravelSettings2, value4, list6, block2, callback));
      }
   }

   private boolean getStashTools() {
      return (Boolean)stashToolsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }

   public MetalDetectorMacroFeature() {
      super("Metal Detector Macro", MiningQolModule.INSTANCE, null, 0L, 12, null);
   }

   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(MetalDetectorMacroFeature.class, "showHud", "getShowHud()Z", 0),
         new PropertyReference1Impl(MetalDetectorMacroFeature.class, "rotationSpeed", "getRotationSpeed()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(MetalDetectorMacroFeature.class, "stashTools", "getStashTools()Z", 0),
         new PropertyReference1Impl(MetalDetectorMacroFeature.class, "solverOverlay", "getSolverOverlay()Z", 0),
         new PropertyReference1Impl(MetalDetectorMacroFeature.class, "showTracer", "getShowTracer()Z", 0),
         new PropertyReference1Impl(MetalDetectorMacroFeature.class, "announceTreasure", "getAnnounceTreasure()Z", 0),
         new PropertyReference1Impl(MetalDetectorMacroFeature.class, "showTimeTaken", "getShowTimeTaken()Z", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      Iterable items = DivanScavengedTools.getITEMS();
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(items, 10));

      for (Object item : items) {
         ScavengedToolSpec scavengedToolSpec = (ScavengedToolSpec)item;
         FeatureBase featureBase = INSTANCE;
         int[] idxs = new int[0];
         String label2 = scavengedToolSpec.getLabel();
         int idx = 0;
         String[] strs = new String[18];
         String str = "Backpacks to put it in, tried in order. Full or locked ones are skipped.";
         String str2 = label2;
         int[] idxs2 = idxs;

         FeatureBase featureBase2;
         for (featureBase2 = featureBase; idx < 18; idx++) {
            strs[idx] = "Backpack " + (idx + 1);
         }

         list.add(FeatureBase.multiSelectorSettingWithDefaults(featureBase2, idxs2, str2, str, strs, null, ((kotlin.jvm.functions.Function0) MetalDetectorMacroFeature::shouldDetectorMacroSafe), null, 80, null));
      }

      ACTIVE_ITEMS = (List)list;
      solverOverlayDelegate = resolveToggleSetting(INSTANCE, false, "Solver Overlay", "Show the treasure without running the macro", null, 8, null);
      showTracerDelegate = resolveToggleSetting(INSTANCE, true, "Treasure Tracer", null, null, 12, null);
      announceTreasureDelegate = resolveToggleSetting(INSTANCE, true, "Announce Treasure In Chat", null, ((kotlin.jvm.functions.Function0) MetalDetectorMacroFeature::shouldDetectorMacroFast), 4, null);
      showTimeTakenDelegate = resolveToggleSetting(INSTANCE, false, "Show Time Taken", null, ((kotlin.jvm.functions.Function0) MetalDetectorMacroFeature::shouldDetectorMacroNow), 4, null);
      chests = INSTANCE.getSessionStats().getText("Chests");
      label = "-";
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xfc97f0}
    * JNI Export: {@code Java_zip_nebula_client_llIIlllIllIIIIllllllllIIIlIIllllIIIIlIllIIIlIlIIIllIIlIlIIIIIlll__00024obliqa}
    * Original Class: {@code zip/nebula/client/llIIlllIllIIIIllllllllIIIlIIllllIIIIlIllIIIlIlIIIllIIlIlIIIIIlll}
    */
   private static native void $obliqa();

   @Override
   public MacroTravelSettings getTravelConfig() {
      return travelController;
   }

   public static final boolean shouldDetectorMacroNow() {
      return !INSTANCE.getSolverOverlay();
   }

   public final boolean getShowTimeTaken() {
      return (Boolean)showTimeTakenDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
   }

   public static final Unit handleText(String str, double doubleVal) {
      label = str;
      double value = threshold * (double)counter + doubleVal;
      counter++;
      threshold = value / (double)counter;
      chests.applyDistance(1.0);
      return Unit.INSTANCE;
   }

   public static final boolean shouldDetectorMacroSafe() {
      return !INSTANCE.getStashTools();
   }

   public static final boolean shouldDetectorMacroDirect() {
      return INSTANCE.getShowHud();
   }

   public static final boolean dispatchActionCallback(Function0 action) {
      return !NebulaClient.INSTANCE.hasRole(Role.Premium) || (Boolean)action.invoke();
   }


   public static final boolean shouldDetectorMacroFast() {
      return !INSTANCE.getSolverOverlay();
   }

   public final static class MetalDetectorHudSingletons {
      public static final MetalDetectorMacroFeature.MetalDetectorHudSingletons INSTANCE = new MetalDetectorMacroFeature.MetalDetectorHudSingletons();
      public static Function2 composableContent = ComposableLambdaKt.composableLambdaInstance(121743357, false, ((kotlin.jvm.functions.Function2) (composer, number) -> MetalDetectorMacroFeature.MetalDetectorHudSingletons.renderDetectorHud((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public final Function2 getComposableContent() {
         return composableContent;
      }

      public static final Unit renderDetectorHud(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            MetalDetectorHudOverlay.renderMetalDetectorNow(composer, 0);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }
   }

    public static final class MetalDetectorHudOverlay {
       @Composable
       @ComposableTarget(
          applier = "androidx.compose.ui.UiComposable"
       )
       private static final void renderMetalDetector(Composer composer2, int idx) {
          composer2 = composer2.startRestartGroup(1680910422);
          if (composer2.shouldExecute(idx != 0, idx & 1)) {
             MacroStatsTracker.NamedEntry chests = MetalDetectorMacroFeature.INSTANCE.getChests();
             MacroHudComponents.renderSection(
                "Metal Detector",
                "amethyst_shard.png",
                null,
                MetalDetectorMacroFeature.INSTANCE.getText(),
                0L,
                null,
                "BETA",
                0.0F,
                false,
                false,
                ComposableLambdaKt.rememberComposableLambda(1773764981, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> MetalDetectorHudOverlay.renderMetalDetector(chests, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54),
                composer2,
                1572918,
                6,
                948
             );
          } else {
             composer2.skipToGroupEnd();
          }

          ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
          if (scopeUpdateScope != null) {
             scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> MetalDetectorHudOverlay.renderMetalDetector(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
          }
       }

       @Composable
       @ComposableTarget(
          applier = "androidx.compose.ui.UiComposable"
       )
       public static final Unit renderMetalDetector(MacroStatsTracker.NamedEntry namedEntry, ColumnScope columnScope, Composer composer, int idx) {
          if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
             String str = "%,.0f";
             Object[] objs = new Object[]{namedEntry.getDistancePrimary()};
             MacroHudComponents.renderSection("Chests / HR", String.format(str, objs), 0L, composer, 6, 4);
             HudStat[] hudStats = new HudStat[2];
             String text = "%,d";
             Object[] objs2 = new Object[]{(long)namedEntry.getDistance()};
             hudStats[0] = new HudStat("Chests", String.format(text, objs2));
             String text2 = "%.1fs";
             objs2 = new Object[]{MetalDetectorMacroFeature.INSTANCE.getThreshold()};
             hudStats[1] = new HudStat("Avg Time", String.format(text2, objs2));
             List list = CollectionsKt.listOf(hudStats);
             HudStat[] hudStats2 = new HudStat[]{
                MacroHudComponents.createSessionTime(MetalDetectorMacroFeature.INSTANCE.getSessionStats()), MacroHudComponents.resolveTarget()
             };
             MacroHudComponents.renderSectionExtra(list, CollectionsKt.listOf(hudStats2), composer, HudStat.COMPOSE_STABILITY | HudStat.COMPOSE_STABILITY << 3);
             MacroHudComponents.renderSectionPrimary("Last Loot", MetalDetectorMacroFeature.INSTANCE.getLabel(), 0L, composer, 6, 4);
          } else {
             composer.skipToGroupEnd();
          }

          return Unit.INSTANCE;
       }

       public static final Unit renderMetalDetector(int idx, Composer composer, int changed) {
          renderMetalDetector(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
          return Unit.INSTANCE;
       }

       public static final void renderMetalDetectorNow(Composer composer, int idx) {
          renderMetalDetector(composer, idx);
       }
    }
}
