package zip.nebula.client.feature.failsafes;

import com.mojang.blaze3d.platform.InputConstants.Key;
import dev.obliqa.ObliqaBootstrapGuard;
import java.awt.Color;
import java.util.List;
import java.util.Map;
import java.util.Set;
import kotlin.Pair;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.random.Random;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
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
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.misc.FailsafesModule;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;

import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.failsafes.detector.FailsafeDetector;
public final class RotationFailsafeFeature implements FailsafeDetector, FeatureBase {
   public static final RotationFailsafeFeature INSTANCE = new RotationFailsafeFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final String FAILSAFE_NAME = "Rotation";
   public static final SettingCategory SETTING_CATEGORY = ConfigManager.getOrCreateCategoryWithDefaults(
      FailsafesModule.INSTANCE.getConfigManager(), INSTANCE.getFailsafeName() + " Failsafe", null, 2, null
   );
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Enabled", null, null, null, 28, null);
   public static final FailsafeTriggerDelay DETECTION_TRACKER = new FailsafeTriggerDelay(((kotlin.jvm.functions.Function0) RotationFailsafeFeature::cancelActiveRotations));
   public static Pair pendingRotationCheck;
   public static Rotation lastExpectedRotation;

   @Override
   public String getFailsafeName() {
      return FAILSAFE_NAME;
   }




   @Override
   public void triggerFailsafe(Object obj) {
   }



   @Override
   public void resetDetector() {
      DETECTION_TRACKER.cancel();
   }

   @Override
   public boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfb6110} ({@code Java_zip_nebula_client_lIIIlllIllIIIIlIIlIIIIllIIllllIlIIIIllIIlIIIllIllIIIIIIlllIIIIII__00024obliqa})
    * Original Class: {@code zip/nebula/client/lIIIlllIllIIIIlIIlIIIIllIIllllIlIIIIllIIlIIIllIllIIIIIIlllIIIIII}
    * @jniSymbol {@code IIIlIlIIIIlIIlIlllIlIIlIIIIIIIlIllIlIlIlIIlIIllIlIIlllIlIIllllII}
    */
   public final native void evaluateRotationPacket(Rotation rotation, String str, Set set);


   @Override
   public SettingCategory getSettingCategory() {
      return SETTING_CATEGORY;
   }












   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
      KProperty[] kPropertys = new KProperty[]{new PropertyReference1Impl(RotationFailsafeFeature.class, "enabled", "getEnabled()Z", 0)};
      DELEGATED_PROPERTIES = kPropertys;
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xfb6110}
    * JNI Export: {@code Java_zip_nebula_client_lIIIlllIllIIIIlIIlIIIIllIIllllIlIIIIllIIlIIIllIllIIIIIIlllIIIIII__00024obliqa}
    * Original Class: {@code zip/nebula/client/lIIIlllIllIIIIlIIlIIIIllIIllllIlIIIIllIIlIIIllIllIIIIIIlllIIIIII}
    */
   private static native void $obliqa();

   public static final Unit cancelActiveRotations() {
      RotationController.INSTANCE.processTargetExtended();
      PathfindingEngine.INSTANCE.setPathfindingEngine(KotlinStdlib.durationZero());
      return Unit.INSTANCE;
   }

   // $VF: Could not create synchronized statement, marking monitor enters and exits
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public final void markExpectedRotation(Rotation rotation) {
      synchronized (MacroLifecycleManager.INSTANCE){} // $VF: monitorenter 

      try {
         boolean flag;
         if (lastExpectedRotation != null) {
            Rotation rotation2 = lastExpectedRotation;
            flag = (double)rotation2.computeDistance(rotation) < 7.0;
         } else {
            flag = false;
         }

         if (flag) {
            DETECTION_TRACKER.cancelIfWithinGraceWindow();
         }

      } finally {
         // $VF: monitorexit
      }
   }

   private static final Unit triggerRotationFailsafe(boolean flag, int idx, Map map) {
      if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
         PathfindingEngine.INSTANCE
            .setPathfindingEngineNow(
               DurationKt.toDuration(RangesKt.random(flag ? new IntRange(500, 1000) : new IntRange(1000, 2000), Random.Default), DurationUnit.MILLISECONDS)
            );
      }

      FailsafeGeneralFeature.INSTANCE.triggerFailsafeAction(INSTANCE, idx, map);
      return Unit.INSTANCE;
   }

}
