package zip.nebula.client.feature.failsafes.detector;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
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
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.ServerTickTracker;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.feature.slayer.AbstractSlayerMacro;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.misc.FailsafesModule;
import zip.nebula.client.network.telemetry.ServerPingTracker;
import zip.nebula.client.skyblock.scoreboard.ActionBarStatsParser;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.etherwarp.ZeroPingEtherwarpExecutor;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationTimingCalculator;

import zip.nebula.client.feature.failsafes.FailsafeGeneralFeature;
public final class FailedEtherwarpFailsafeFeature implements FailsafeDetector, FeatureBase {
   public static final FailedEtherwarpFailsafeFeature INSTANCE = new FailedEtherwarpFailsafeFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final String FAILED_ETHERWARP_LABEL = "Failed Etherwarp";
   public static final SettingCategory failsafeSetting = ConfigManager.getOrCreateCategoryWithDefaults(
      FailsafesModule.INSTANCE.getConfigManager(), INSTANCE.getFailsafeName() + " Failsafe", null, 2, null
   );
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Enabled", null, null, null, 28, null);
   public static final CopyOnWriteArrayList copyOnWrite = new CopyOnWriteArrayList();
   public static CooldownTimer TIMEOUT_DURATION = new CooldownTimer(DurationKt.toDuration(200, DurationUnit.MILLISECONDS));

   public static final boolean canHandleHandler(Function1 callback, Object obj) {
      return (Boolean)callback.invoke(obj);
   }

   @Subscribe
   private void onEnd(ClientTickEvent.End end) {
      if (MinecraftAccessor.getPlayer() != null && MinecraftAccessor.getLevel() != null && !ZeroPingEtherwarpExecutor.INSTANCE.isRunning()) {
         float averageTps = ServerTickTracker.INSTANCE.getAverageTps();
         if ((!(2.0F <= averageTps) || (!(averageTps <= 16.0F))) && !ServerTickTracker.INSTANCE.isLaggingOverMs(300L) && !(ServerPingTracker.INSTANCE.getDistancePrimary() > 500.0)) {
            MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
            if (CooldownTimer.hasElapsedWithDefaults(TIMEOUT_DURATION, false, 1, null) && activeMacro != null && !activeMacro.isPaused() && this.getEnabled()) {
               if (!copyOnWrite.isEmpty()) {
                  long nowMs = System.currentTimeMillis();
                  final kotlin.jvm.functions.Function1 captured1 = longVal -> FailedEtherwarpFailsafeFeature.canHandleTimestamp(nowMs, (java.lang.Long) longVal);
                  copyOnWrite.removeIf(((java.util.function.Predicate) arg -> FailedEtherwarpFailsafeFeature.canHandleHandler(captured1, arg)));
                  long val = (long)RotationTimingCalculator.INSTANCE.getDistance() + 100L;
                  Iterable iterable = copyOnWrite;
                  int idx;
                  if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
                     idx = 0;
                  } else {
                     int index = 0;

                     for (Object item : iterable) {
                        Long val2 = (Long)item;
                        if (nowMs - val2 > val) {
                           if (++index < 0) {
                              CollectionsKt.throwCountOverflow();
                           }
                        }
                     }

                     idx = index;
                  }

                  int index2 = idx;
                  if (index2 >= 5) {
                     copyOnWrite.clear();
                     this.triggerFailsafe(MapsKt.mapOf(TuplesKt.to("failedClicks", index2)));
                  }
               }
            }
         } else {
            this.resetDetector();
         }
      } else {
         copyOnWrite.clear();
      }
   }

   public final void clearState(double doubleVal, Rotation rotation) {
      if (!(doubleVal < 0.01) || rotation.getYaw() != 0.0F || rotation.getPitch() != 0.0F) {
         copyOnWrite.clear();
         TIMEOUT_DURATION.reset();
      }
   }

   public final void updateEtherwarpFailsafe() {
      MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
      if (activeMacro != null) {
         MacroBase macroBase = activeMacro;
         if (CooldownTimer.hasElapsedWithDefaults(TIMEOUT_DURATION, false, 1, null)
            && !macroBase.isPaused()
            && this.getEnabled()
            && ActionBarStatsParser.INSTANCE.getFallbackCount() > 0
            && MinecraftAccessor.getPlayer().isShiftKeyDown()
            && !(macroBase instanceof AbstractSlayerMacro)) {
            copyOnWrite.add(System.currentTimeMillis());
         }
      }
   }

   @Override
   public String getFailsafeName() {
      return FAILED_ETHERWARP_LABEL;
   }




   @Override
   public void triggerFailsafe(Object obj) {
      FailsafeGeneralFeature.INSTANCE.triggerFailsafeAction(this, 50, obj);
   }



   @Override
   public void resetDetector() {
      copyOnWrite.clear();
      TIMEOUT_DURATION.reset();
   }

   @Override
   public boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }


   @Override
   public SettingCategory getSettingCategory() {
      return failsafeSetting;
   }












   static {
      KProperty[] kPropertys = new KProperty[]{new PropertyReference1Impl(FailedEtherwarpFailsafeFeature.class, "enabled", "getEnabled()Z", 0)};
      DELEGATED_PROPERTIES = kPropertys;
   }

   // $VF: Could not create synchronized statement, marking monitor enters and exits
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   @Subscribe
   private void onReceive(PacketEvent.Receive receive) {
      synchronized (MacroLifecycleManager.INSTANCE){} // $VF: monitorenter 

      try {
         Packet packet = receive.getPacket();
         if (!(packet instanceof ClientboundSystemChatPacket)) {
            return;
         }

         String text = ((ClientboundSystemChatPacket)packet).content().getString();
         if (text.contains("There are blocks in the way!")
            || text.contains("NOT ENOUGH MANA")) {
            copyOnWrite.clear();
            TIMEOUT_DURATION.reset();
            return;
         }
      } finally {
         // $VF: monitorexit
      }
   }

   public static final boolean canHandleTimestamp(long longVal, Long longVal2) {
      return longVal - longVal2 > 10000L;
   }

}
