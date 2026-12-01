package zip.nebula.client.feature.dungeonutils.m7;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.TimeMark;
import kotlin.time.TimeSource.Monotonic;
import me.kbrewster.eventbus.Subscribe;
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
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.RenderEvents.Render2DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.dungeons.DungeonUtilsModule;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.ui.hud.overlay.ScreenTitleManager;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.player.InputController;

import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.dungeonutils.qol.DungeonSwapQueue;
import zip.nebula.client.feature.dungeonutils.room.DungeonBossPhaseTracker;
public final class FireFreezeTimerFeature implements FeatureBase {
   public static final FireFreezeTimerFeature INSTANCE = new FireFreezeTimerFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory fireFreezeTimerCategory = ConfigManager.getOrCreateCategoryWithDefaults(DungeonUtilsModule.INSTANCE.getConfigManager(), "Fire Freeze Timer", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Enable Fire Freeze Timer", "Shows when Fire Freeze should be used during the F3 and M3 boss fight.", null, null, 24, null
   );
   public static final ToggleSetting autoUseSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Auto Use Fire Freeze", null, ((kotlin.jvm.functions.Function0) FireFreezeTimerFeature::shouldTimerReadyAlt), null, 20, null
   );
   public static final SliderSetting textSizeSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 1.0, "Title Text Size", null, 0.5, 5.0, 1, null, ((kotlin.jvm.functions.Function0) FireFreezeTimerFeature::shouldTimerReady), null, 324, null
   );
   public static TimeMark timeMark;
   public static int count;
   public static boolean active;
   public static int secondaryCount;
   public static int altCount;

   public static final boolean shouldTimerReady() {
      return !INSTANCE.getEnabled();
   }

   private boolean shouldSecondaryCount(int idx) {
      return secondaryCount == idx && this.shouldTimerReadySecondary();
   }

   private boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   private Number getTextSize() {
      return (Number)textSizeSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }





   private boolean shouldTimerReadySecondary() {
      if (DungeonBossPhaseTracker.INSTANCE.isActive()) {
         String[] strs = new String[]{"F3", "M3"};
         if (CollectionsKt.contains(SetsKt.setOf(strs), DungeonBossPhaseTracker.INSTANCE.getText())) {
            return true;
         }
      }

      return false;
   }


   private void updateTimeMark() {
      ScreenTitleManager.INSTANCE.removeTitle(this);
      timeMark = null;
      count = 0;
      active = false;
   }

   @Override
   public SettingCategory getSettingCategory() {
      return fireFreezeTimerCategory;
   }


   public static final boolean shouldTimerReadyAlt() {
      return !INSTANCE.getEnabled();
   }










   private boolean getAutoUse() {
      return (Boolean)autoUseSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(FireFreezeTimerFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(FireFreezeTimerFeature.class, "autoUse", "getAutoUse()Z", 0),
         new PropertyReference1Impl(FireFreezeTimerFeature.class, "textSize", "getTextSize()Ljava/lang/Number;", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
   }

   @Subscribe
   private void onRender2DEvent(Render2DEvent render2DEvent) {
      if (!this.getEnabled() || count <= 0) {
         ScreenTitleManager.INSTANCE.removeTitle(this);
      } else if (timeMark == null) {
         ScreenTitleManager.INSTANCE.removeTitle(this);
      } else {
         TimeMark timeMark2 = timeMark;
         long val = KotlinStdlib.durationUnbox((Duration)RangesKt.coerceAtLeast(
               KotlinStdlib.durationBox(KotlinStdlib.durationMinus(DurationKt.toDuration(5, DurationUnit.SECONDS), KotlinStdlib.timeMarkElapsedNow(timeMark2))),
               KotlinStdlib.durationBox(KotlinStdlib.durationZero())
            ));
         int idx = KotlinReflectBridge.Duration_toInt_impl(val, DurationUnit.SECONDS);
         ScreenTitleManager.showTitleDefault(
            ScreenTitleManager.INSTANCE,
            this,
            "\u00a7cUse \u00a74\u00a7lFire Freeze \u00a7cin: " + idx + "s",
            ScreenTitleManager.TitlePosition.ABOVE,
            null,
            this.getTextSize().floatValue(),
            0,
            false,
            null,
            232,
            null
         );
      }
   }

   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      int idx = secondaryCount++;
      this.updateTimeMark();
   }

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (count > 0) {
         int idx = count;
         count = idx + -1;
      }

      if (active) {
         if (timeMark == null) {
            this.updateTimeMark();
         } else {
            TimeMark timeMark2 = timeMark;
            if (KotlinStdlib.durationCompare(KotlinStdlib.timeMarkElapsedNow(timeMark2), DurationKt.toDuration(5, DurationUnit.SECONDS))
               >= 0) {
               active = false;
               int index = altCount;
               if (this.shouldSecondaryCount(index)) {
                  String[] strs = new String[]{"FIRE_FREEZE_STAFF"};
                  Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCount(strs);
                  if (intVal != null) {
                     int index2 = intVal;
                     DungeonSwapQueue.INSTANCE.updatePendingQueue(index2, ((kotlin.jvm.functions.Function0) () -> FireFreezeTimerFeature.resolveCount(index)));
                  }
               }
            }
         }
      }
   }

   public static final Unit resolveCount(int idx) {
      if (!INSTANCE.shouldSecondaryCount(idx)) {
         return Unit.INSTANCE;
      } else {
         InputController.INSTANCE.rightClick();
         return Unit.INSTANCE;
      }
   }

   @Subscribe
   private void onReceive(ChatEvent.Receive receive) {
      if (this.getEnabled() && this.shouldTimerReadySecondary()) {
         if (NebulaRuntime.parseTextSecondary(receive.getMessage().getString()).startsWith("[BOSS] The Professor: Oh? You found my Guardians' one weakness?")) {
            timeMark = KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow());
            count = 110;
            active = this.getAutoUse();
            altCount = secondaryCount;
         }
      }
   }

}
