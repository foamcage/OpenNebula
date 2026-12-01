package zip.nebula.client.feature.qol.automation;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.MutablePropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.text.StringsKt;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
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
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.ScreenOpenEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.general.QolModule;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class AutoHarpFeature implements FeatureBase {
   public static final AutoHarpFeature INSTANCE = new AutoHarpFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory autoHarpCategory = ConfigManager.getOrCreateCategoryWithDefaults(QolModule.INSTANCE.getConfigManager(), "Auto Harp", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Enable Auto Harp", null, null, null, 28, null);
   public static final SliderSetting delaySingleSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 10, "Click Delay", null, 0, 300, 0, null, ((kotlin.jvm.functions.Function0) AutoHarpFeature::shouldHarpReady), null, 356, null
   );
   public static final SliderSetting delayOnDoubleSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 150, "Click Delay On Double", null, 0, 500, 0, null, ((kotlin.jvm.functions.Function0) AutoHarpFeature::shouldHarpReadySecondary), null, 356, null
   );
   public static int count = -1;
   public static final LinkedList pendingQueue = new LinkedList();
   public static final CooldownTimer cooldownTimer = new CooldownTimer(KotlinStdlib.durationZero());
   public static final CooldownTimer secondaryCooldownTimer = new CooldownTimer(KotlinStdlib.durationZero());

   public static final boolean shouldHarpReady() {
      return !INSTANCE.getEnabled();
   }

   private boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (this.getEnabled() && this.shouldHarpReadyAlt()) {
         pendingQueue.removeIf(((java.util.function.Predicate) arg -> AutoHarpFeature.canHandleHandler(((kotlin.jvm.functions.Function1) obj -> ((AutoHarpFeature.ScheduledClick)obj).isClickReady()), arg)));
      }
   }





   public static final boolean shouldHarpReadySecondary() {
      return !INSTANCE.getEnabled();
   }

   @Subscribe
   private void onScreenOpenEvent(ScreenOpenEvent screenOpenEvent) {
      if (this.getEnabled() && !pendingQueue.isEmpty()) {
         NebulaChatLogger.processText("Song forcefully closed");
         pendingQueue.clear();
      }
   }

   public static final boolean canHandleHandler(Function1 callback, Object obj) {
      return (Boolean)callback.invoke(obj);
   }

   private boolean shouldHarpReadyAlt() {
      Screen screen = MinecraftAccessor.getInstance().gui.screen();
      if (screen != null) {
         Component title = screen.getTitle();
         if (title != null) {
            String text = title.getString();
            if (text != null) {
               String str = NebulaRuntime.parseTextSecondary(text);
               if (str != null) {
                  String text2 = StringsKt.trim(str).toString();
                  if (text2 != null) {
                     return text2.startsWith("Harp");
                  }
               }
            }
         }
      }

      return false;
   }

   @Subscribe
   private void onPre(PacketProcessEvent.Pre pre) {
      if (this.getEnabled() && this.shouldHarpReadyAlt()) {
         Packet packet = pre.getPacket();
         if (packet instanceof ClientboundContainerSetSlotPacket
            && ((ClientboundContainerSetSlotPacket)packet).getContainerId() == MinecraftAccessor.getPlayer().containerMenu.containerId) {
            int slot = ((ClientboundContainerSetSlotPacket)packet).getSlot();
            boolean flag = ((28 <= slot) && (slot < 35)) && slot == count + 9;
            if (slot <= count || flag) {
               if (!CooldownTimer.hasElapsedWithDefaults(cooldownTimer, false, 1, null)) {
                  return;
               }

               long val = NebulaRuntime.resolveTimestamp(cooldownTimer.getElapsedDuration());
               if (!(200L <= val) || (val >= 401L)) {
                  secondaryCooldownTimer.rewindByDuration(DurationKt.toDuration(1000, DurationUnit.MILLISECONDS));
               }

               cooldownTimer.rewindByDuration(DurationKt.toDuration(10, DurationUnit.MILLISECONDS));

               for (int i = 28; i < 35; i++) {
                  if (MinecraftAccessor.getPlayer().containerMenu.slots.size() <= i) {
                     return;
                  }

                  ItemStack itemStack = MinecraftAccessor.getPlayer().containerMenu.getSlot(i).getItem();
                  if (itemStack.getItem().getDescriptionId().contains("wool")) {
                     int idx = i + 9;
                     if (flag) {
                        CooldownTimer cooldownTimer2 = new CooldownTimer(KotlinStdlib.durationZero());
                        pendingQueue.add(new AutoHarpFeature.ScheduledClick(cooldownTimer2, idx));
                     }

                     CooldownTimer cooldownTimer3 = new CooldownTimer(flag
                           ? DurationKt.toDuration(this.getDelayOnDouble().longValue(), DurationUnit.MILLISECONDS)
                           : DurationKt.toDuration(this.getDelaySingle().longValue(), DurationUnit.MILLISECONDS));
                     pendingQueue.add(new AutoHarpFeature.ScheduledClick(cooldownTimer3, idx));
                  }
               }
            }

            if (slot < 35) {
               count = slot;
            }
         }
      }
   }

   private Number getDelayOnDouble() {
      return (Number)delayOnDoubleSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }


   @Override
   public SettingCategory getSettingCategory() {
      return autoHarpCategory;
   }











   static {
      KProperty[] kPropertys = new KProperty[]{
         new MutablePropertyReference1Impl(AutoHarpFeature.class, "enabled", "getEnabled()Z", 0),
         new MutablePropertyReference1Impl(AutoHarpFeature.class, "delaySingle", "getDelaySingle()Ljava/lang/Number;", 0),
         new MutablePropertyReference1Impl(AutoHarpFeature.class, "delayOnDouble", "getDelayOnDouble()Ljava/lang/Number;", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
   }

   private Number getDelaySingle() {
      return (Number)delaySingleSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }



   public static final class ScheduledClick {
      public final CooldownTimer timer;
      public final int slot;

      public ScheduledClick(CooldownTimer timer2, int slot2) {
         this.timer = timer2;
         this.slot = slot2;
      }

      public final boolean isClickReady() {
         if (CooldownTimer.hasElapsedWithDefaults(this.timer, false, 1, null)) {
            MinecraftAccessor.getInstance()
               .gameMode
               .handleContainerInput(
                  MinecraftAccessor.getPlayer().containerMenu.containerId, this.slot, 0, ContainerInput.THROW, MinecraftAccessor.getPlayer()
               );
            return true;
         } else {
            return false;
         }
      }

      @Override
      public String toString() {
         return "ScheduledClick(timer=" + this.timer + ", slot=" + this.slot + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.timer.hashCode();
         return idx * 31 + Integer.hashCode(this.slot);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AutoHarpFeature.ScheduledClick)) {
            return false;
         } else {
            AutoHarpFeature.ScheduledClick scheduledClick = (AutoHarpFeature.ScheduledClick)other;
            return (Objects.equals(this.timer, scheduledClick.timer)) && (this.slot == scheduledClick.slot);
         }
      }
   }
}
