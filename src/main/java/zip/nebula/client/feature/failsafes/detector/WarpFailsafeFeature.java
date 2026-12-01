package zip.nebula.client.feature.failsafes.detector;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.List;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.Clock.System;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundChatCommandPacket;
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
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.FailsafeEvents.WarpOutFailsafeEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.misc.FailsafesModule;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;

import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.failsafes.FailsafeGeneralFeature;
import zip.nebula.client.feature.failsafes.RotationFailsafeFeature;
import zip.nebula.client.feature.failsafes.TeleportFailsafeFeature;
public final class WarpFailsafeFeature implements FailsafeDetector, FeatureBase {
   public static final WarpFailsafeFeature INSTANCE = new WarpFailsafeFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final String WARP_LABEL = "Warp";
   public static final SettingCategory failsafeSetting = ConfigManager.getOrCreateCategoryWithDefaults(
      FailsafesModule.INSTANCE.getConfigManager(), INSTANCE.getFailsafeName() + " Failsafe", null, 2, null
   );
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Enabled", null, null, null, 28, null);
   public static final Set entries;
   public static final long TIMEOUT_DURATION = DurationKt.toDuration(15, DurationUnit.SECONDS);
   public static final long ALT_TIMEOUT_DURATION = DurationKt.toDuration(1, DurationUnit.SECONDS);
   public static Instant instant = Instant.Companion.getDISTANT_PAST();
   public static ClientLevel clientLevel;

   @Subscribe
   private void onReceive(ChatEvent.Receive receive) {
      String text = receive.getMessage().getString();
      if (text.startsWith("Warping...")
         || text.startsWith("Sending to server")) {
         this.updateWarpFailsafe();
         if (System.INSTANCE.now().compareTo(instant) < 0) {
            instant = KotlinStdlib.instantPlus(System.INSTANCE.now(), TIMEOUT_DURATION);
         }
      }

      if (text.startsWith("Couldn't warp you!")) {
         instant = Instant.Companion.getDISTANT_PAST();
      }
   }

   @Subscribe
   private void onSend(PacketEvent.Send send) {
      Packet packet = send.getPacket();
      if (packet instanceof ServerboundChatCommandPacket) {
         String str = (packet instanceof ServerboundChatCommandPacket ? (ServerboundChatCommandPacket)packet : null).command();
         if (str != null) {
            String text = KotlinReflectBridge.StringsKt_substringBefore$default_2(str, ' ', null, 2, null);
            if (text != null) {
               String text2 = text;
               if (entries.contains(text2)) {
                  instant = KotlinStdlib.instantPlus(System.INSTANCE.now(), TIMEOUT_DURATION);
                  this.updateWarpFailsafe();
               }

               return;
            }
         }
      }
   }

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
      if (!(activeMacro != null) || (!activeMacro.isPausedOrTravelling())) {
         if (MinecraftAccessor.getPlayer().isHandsBusy()
            && WorldUtils.getBlockStateOrCached(MinecraftAccessor.getPlayer().blockPosition().below()).isAir()) {
            this.updateWarpFailsafe();
         }
      }
   }

   @Override
   public String getFailsafeName() {
      return WARP_LABEL;
   }

   private void updateWarpFailsafe() {
      FailsafeWarpDetector.applyWithDefaults(FailsafeWarpDetector.INSTANCE, 0L, 1, null);
      RotationFailsafeFeature.INSTANCE.resetDetector();
      TeleportFailsafeFeature.INSTANCE.resetDetector();
   }




   @Override
   public void triggerFailsafe(Object obj) {
      NebulaChatLogger.logText(this.getFailsafeName(), "Warp out triggered");
      this.updateWarpFailsafe();
      if (!new WarpOutFailsafeEvent().postEvent()) {
         FailsafeGeneralFeature.applyWithDefaults(FailsafeGeneralFeature.INSTANCE, this, 0, null, 4, null);
         MacroLifecycleManager.INSTANCE.scheduleMacroTransition(MacroLifecycleManager.INSTANCE.getActiveMacro(), MacroLifecycleManager.Mode.ERROR);
      }
   }



   @Override
   public void resetDetector() {
      instant = Instant.Companion.getDISTANT_PAST();
      clientLevel = null;
   }

   @Override
   public boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   @Subscribe(
      priority = 100
   )
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      if (worldChangeEvent.getWorld() != null) {
         if (worldChangeEvent.getWorld() != clientLevel) {
            clientLevel = worldChangeEvent.getWorld();
            Instant instant2 = System.INSTANCE.now();
            boolean flag = instant2.compareTo(instant) < 0;
            instant = flag ? KotlinStdlib.instantPlus(instant2, ALT_TIMEOUT_DURATION) : Instant.Companion.getDISTANT_PAST();
            MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
            if ((!(activeMacro != null) || (!activeMacro.isPausedOrTravelling())) && !flag) {
               this.triggerFailsafe(null);
            }
         }
      }
   }


   @Override
   public SettingCategory getSettingCategory() {
      return failsafeSetting;
   }












   static {
      KProperty[] kPropertys = new KProperty[]{new PropertyReference1Impl(WarpFailsafeFeature.class, "enabled", "getEnabled()Z", 0)};
      DELEGATED_PROPERTIES = kPropertys;
      String[] strs = new String[]{"warp", "spawn", "is", "play", "hub", "lobby"};
      entries = SetsKt.setOf(strs);
   }

}
