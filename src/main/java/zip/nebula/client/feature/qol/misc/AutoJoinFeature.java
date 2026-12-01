package zip.nebula.client.feature.qol.misc;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerData.ServerPackStatus;
import net.minecraft.client.multiplayer.ServerData.Type;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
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
import zip.nebula.client.event.PacketEvents.LocationPacketEvent;
import zip.nebula.client.event.ScreenOpenEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.general.QolModule;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.screen.AltMainMenuScreen;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
public final class AutoJoinFeature implements FeatureBase {
   public static final AutoJoinFeature INSTANCE = new AutoJoinFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory autoJoinCategory = ConfigManager.getOrCreateCategoryWithDefaults(QolModule.INSTANCE.getConfigManager(), "Auto Join", null, 2, null);
   public static final ToggleSetting hypixelEnabledSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Hypixel", "Automatically joins Hypixel when you open Minecraft.", null, null, 24, null
   );
   public static final ToggleSetting skyblockEnabledSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Skyblock", "Automatically joins Skyblock when on hypixel.", null, null, 24, null
   );
   public static boolean active;
   public static boolean secondaryActive;
   public static final CooldownTimer TIMEOUT_DURATION = new CooldownTimer(DurationKt.toDuration(4, DurationUnit.SECONDS));

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (MinecraftAccessor.getPlayer() != null) {
         active = true;
      }

      if (this.getSkyblockEnabled() && SkyBlockProfileTracker.INSTANCE.isActive() && secondaryActive && CooldownTimer.hasElapsedWithDefaults(TIMEOUT_DURATION, false, 1, null)) {
         if (MinecraftAccessor.getInstance().gui.screen() == null) {
            NebulaChatLogger.valueWithDefaults("/play skyblock", false, 2, null);
            TIMEOUT_DURATION.reset();
         }
      }
   }





   @Subscribe
   private void onLocationPacketEvent(LocationPacketEvent locationPacketEvent) {
      if (this.getSkyblockEnabled()) {
         if (locationPacketEvent.getPacket().serverType().isPresent()) {
            String str = (String)locationPacketEvent.getPacket().serverType().get();
            secondaryActive = !Objects.equals(str, "SKYBLOCK");
            if (secondaryActive) {
               NebulaChatLogger.processText("QoL", "Auto joining Skyblock...");
            }
         } else {
            secondaryActive = false;
         }
      }
   }

   public final boolean getSkyblockEnabled() {
      return (Boolean)skyblockEnabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }


   public final boolean getHypixelEnabled() {
      return (Boolean)hypixelEnabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   @Subscribe
   private void onScreenOpenEvent(ScreenOpenEvent screenOpenEvent) {
      if (this.getHypixelEnabled() && !active) {
         if (screenOpenEvent.getScreen() instanceof TitleScreen || screenOpenEvent.getScreen() instanceof AltMainMenuScreen) {
            ServerData serverData = new ServerData("Hypixel", "mc.hypixel.net", Type.OTHER);
            serverData.setResourcePackStatus(ServerPackStatus.ENABLED);
            NebulaRuntime.processCompletionCallbackSecondary(((Runnable) () -> AutoJoinFeature.parseEntry(screenOpenEvent, serverData)));
         }
      }
   }

   public static final void parseEntry(ScreenOpenEvent screenOpenEvent, ServerData serverData) {
      ConnectScreen.startConnecting(screenOpenEvent.getScreen(), MinecraftAccessor.getInstance(), ServerAddress.parseString(serverData.ip), serverData, false, null);
   }

   @Override
   public SettingCategory getSettingCategory() {
      return autoJoinCategory;
   }


   @Subscribe
   private void onReceive(ChatEvent.Receive receive) {
      if (this.getSkyblockEnabled() && secondaryActive) {
         String str = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
         if (str.startsWith("Sending to server")
            || str.startsWith("SkyBlock is currently undergoing maintenance")) {
            secondaryActive = false;
         }
      }
   }










   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(AutoJoinFeature.class, "hypixelEnabled", "getHypixelEnabled()Z", 0),
         new PropertyReference1Impl(AutoJoinFeature.class, "skyblockEnabled", "getSkyblockEnabled()Z", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
   }

}
