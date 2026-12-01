package zip.nebula.client.feature.failsafes.detector;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.random.Random;
import kotlin.ranges.LongRange;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.ExecutorsKt;
import kotlinx.coroutines.Job;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundOpenScreenPacket;
import net.minecraft.network.protocol.game.ServerboundChatCommandPacket;
import net.minecraft.world.entity.player.Inventory;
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
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.misc.FailsafesModule;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.failsafes.FailsafeGeneralFeature;
public final class SkyBlockMenuFailsafeFeature implements FailsafeDetector, FeatureBase {
   public static final SkyBlockMenuFailsafeFeature INSTANCE = new SkyBlockMenuFailsafeFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final String SKY_BLOCK_MENU_LABEL = "SkyBlock Menu";
   public static final SettingCategory failsafeSetting = ConfigManager.getOrCreateCategoryWithDefaults(
      FailsafesModule.INSTANCE.getConfigManager(), INSTANCE.getFailsafeName() + " Failsafe", null, 2, null
   );
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Enabled", null, null, null, 28, null);
   public static final Set entries;
   public static final CooldownTimer cooldownTimer;
   public static Job activeJob;

   @Override
   public String getFailsafeName() {
      return SKY_BLOCK_MENU_LABEL;
   }




   @Override
   public void triggerFailsafe(Object obj) {
      FailsafeGeneralFeature.INSTANCE.triggerFailsafeAction(this, 30, obj);
   }



   @Override
   public void resetDetector() {
      if (activeJob != null) {
         KotlinStdlib.cancelJob(activeJob, null, 1);
      }

      activeJob = null;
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
      KProperty[] kPropertys = new KProperty[]{new PropertyReference1Impl(SkyBlockMenuFailsafeFeature.class, "enabled", "getEnabled()Z", 0)};
      DELEGATED_PROPERTIES = kPropertys;
      String[] strs = new String[]{"sbmenu", "skyblockmenu"};
      entries = SetsKt.setOf(strs);
      CooldownTimer cooldownTimer2 = new CooldownTimer(DurationKt.toDuration(10, DurationUnit.SECONDS));
      cooldownTimer2.rewindByDuration(KotlinStdlib.durationZero());
      cooldownTimer = cooldownTimer2;
   }

   public static final void setActiveJob(Job job) {
      activeJob = job;
   }

   @Subscribe
   private void onSend(PacketEvent.Send send) {
      Packet packet = send.getPacket();

      boolean flag = switch ((Object) (packet)) {
         case ServerboundChatCommandPacket _ -> entries.contains(
         KotlinReflectBridge.StringsKt_substringBefore$default_2(((ServerboundChatCommandPacket)packet).command(), ' ', null, 2, null).toLowerCase(Locale.ROOT)
      );
         case ServerboundUseItemPacket _ -> {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
               Inventory inventory = player.getInventory();
               if (inventory != null) {
                  yield inventory.getSelectedSlot() == 8;
               }
            }

            yield false;
         }
         case ServerboundUseItemOnPacket _ -> {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
               Inventory inventory = player.getInventory();
               if (inventory != null) {
                  yield inventory.getSelectedSlot() == 8;
               }
            }

            yield false;
         }
         case null, default -> false;
      };
      if (flag) {
         cooldownTimer.reset();
      }
   }

   // $VF: Could not create synchronized statement, marking monitor enters and exits
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   @Subscribe
   private void onReceive(PacketEvent.Receive receive) {
      synchronized (MacroLifecycleManager.INSTANCE){} // $VF: monitorenter 

      try {
         Packet packet = receive.getPacket();
         ClientboundOpenScreenPacket clientboundOpenScreenPacket = packet instanceof ClientboundOpenScreenPacket ? (ClientboundOpenScreenPacket)packet : null;
         if (!(packet instanceof ClientboundOpenScreenPacket)) {
            return;
         }

         ClientboundOpenScreenPacket clientboundOpenScreenPacket2 = clientboundOpenScreenPacket;
         MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
         if (INSTANCE.getEnabled()
            && activeMacro != null
            && !activeMacro.isPausedOrTravelling()
            && Objects.equals(clientboundOpenScreenPacket2.getTitle().getString(), "SkyBlock Menu")
            && CooldownTimer.hasElapsedWithDefaults(cooldownTimer, false, 1, null)) {
            NebulaChatLogger.processText(INSTANCE.getFailsafeName() + " opened by the server! Closing it soon.");
            if (activeJob != null) {
               KotlinStdlib.cancelJob(activeJob, null, 1);
            }

            activeJob = CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), ExecutorsKt.from(MinecraftAccessor.getInstance()), new SkyBlockMenuFailsafeFeature.SkyBlockTask(clientboundOpenScreenPacket2, null));
            return;
         }
      } finally {
         // $VF: monitorexit
      }
   }


   public static final class SkyBlockTask extends SuspendLambda implements Function2<Object, Object, Object> {
      public int label;
      public final ClientboundOpenScreenPacket clientboundOpenScreen;

      public SkyBlockTask(ClientboundOpenScreenPacket clientboundOpenScreen2, Continuation continuation) {
         super(2, continuation);
         this.clientboundOpenScreen = clientboundOpenScreen2;
      }

      @Override
      public final Object invokeSuspend(Object obj) {
         Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               long val = DurationKt.toDuration(RangesKt.random(new LongRange(700L, 1200L), Random.Default), DurationUnit.MILLISECONDS);
               Continuation continuation = this;
               this.label = 1;
               if (KotlinStdlib.delayDuration(val, continuation) == coroutineSuspended) {
                  return coroutineSuspended;
               }
               break;
            case 1:
               ResultKt.throwOnFailure(obj);
               break;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }

         AbstractContainerScreen abstractContainerScreen;
         String str;
         label43: {
            Screen screen = MinecraftAccessor.getInstance().gui.screen();
            abstractContainerScreen = screen instanceof AbstractContainerScreen ? (AbstractContainerScreen)screen : null;
            if (abstractContainerScreen != null) {
               Component title = abstractContainerScreen.getTitle();
               if (title != null) {
                  str = title.getString();
                  break label43;
               }
            }

            str = null;
         }

         if (Objects.equals(str, "SkyBlock Menu") && abstractContainerScreen.getMenu().containerId == this.clientboundOpenScreen.getContainerId()) {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
               player.closeContainer();
            }
         }

         SkyBlockMenuFailsafeFeature.INSTANCE.triggerFailsafe(MapsKt.mapOf(TuplesKt.to("menu", "SkyBlock Menu")));
         SkyBlockMenuFailsafeFeature.setActiveJob(null);
         return Unit.INSTANCE;
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         return new SkyBlockMenuFailsafeFeature.SkyBlockTask(this.clientboundOpenScreen, continuation);
      }

      public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
         return ((SkyBlockMenuFailsafeFeature.SkyBlockTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeCoroutine((CoroutineScope)obj, (Continuation)obj2);
      }
   }
}
