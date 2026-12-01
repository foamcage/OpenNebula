package zip.nebula.client.feature.failsafes;

import com.mojang.blaze3d.platform.InputConstants.Key;
import dev.obliqa.ObliqaBootstrapGuard;
import java.awt.Color;
import java.util.List;
import java.util.Objects;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.MapsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.jvm.internal.Ref.BooleanRef;
import kotlin.random.Random;
import kotlin.ranges.LongRange;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Job;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundContainerClosePacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.network.protocol.game.ClientboundLoginPacket;
import net.minecraft.network.protocol.game.ClientboundSetHeldSlotPacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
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
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.feature.mining.HeatManagementTask;
import zip.nebula.client.model.MacroInterruptType;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.misc.FailsafesModule;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.failsafes.detector.FailsafeDetector;
public final class ItemChangeFailsafeFeature implements FailsafeDetector, FeatureBase {
   public static final ItemChangeFailsafeFeature INSTANCE = new ItemChangeFailsafeFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final String ITEM_CHANGE_LABEL = "Item Change";
   public static final SettingCategory failsafeSetting = ConfigManager.getOrCreateCategoryWithDefaults(
      FailsafesModule.INSTANCE.getConfigManager(), INSTANCE.getFailsafeName() + " Failsafe", null, 2, null
   );
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Enabled", null, null, null, 28, null);
   public static volatile int count;
   public static Job activeJob;
   public static boolean active;
   public static final CooldownTimer TIMEOUT_DURATION = new CooldownTimer(DurationKt.toDuration(3, DurationUnit.SECONDS));

   @Override
   public String getFailsafeName() {
      return ITEM_CHANGE_LABEL;
   }

   @Subscribe
   private void onReceive(PacketEvent.Receive receive) {
      if (receive.getPacket() instanceof ClientboundLoginPacket) {
         TIMEOUT_DURATION.reset();
         this.resetDetector();
      }
   }



   // $VF: Could not create synchronized statement, marking monitor enters and exits
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   @Subscribe
   private void onSend(PacketEvent.Send send) {
      synchronized (MacroLifecycleManager.INSTANCE){} // $VF: monitorenter 

      try {
         if (send.getPacket() instanceof ServerboundContainerClosePacket) {
            TIMEOUT_DURATION.reset();
         }

         if (send.getPacket() instanceof ServerboundSetCarriedItemPacket) {
            count = ((ServerboundSetCarriedItemPacket)send.getPacket()).getSlot();
            return;
         }
      } finally {
         // $VF: monitorexit
      }
   }


   @Override
   public void triggerFailsafe(Object obj) {
      FailsafeGeneralFeature.INSTANCE.triggerFailsafeAction(this, 100, obj);
   }



   @Override
   public void resetDetector() {
      if (activeJob != null) {
         KotlinStdlib.cancelJob(activeJob, null, 1);
      }

      int idx;
      label20: {
         activeJob = null;
         active = false;
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            Inventory inventory = player.getInventory();
            if (inventory != null) {
               idx = inventory.getSelectedSlot();
               break label20;
            }
         }

         idx = 0;
      }

      count = idx;
      HotbarSlotStack.INSTANCE.setENABLED(false);
   }

   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      TIMEOUT_DURATION.reset();
      this.resetDetector();
   }

   @Override
   public boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfbe720} ({@code Java_zip_nebula_client_lIlIllIIIIIllIIlIIIIIlIlIIllIIIIlllIIIllIIlIlIIIIIIlIlllIIlIlllI__00024obliqa})
    * Original Class: {@code zip/nebula/client/lIlIllIIIIIllIIlIIIIIlIlIIllIIIIlllIIIllIIlIlIIIIIIlIlllIIlIlllI}
    * @jniSymbol {@code IIlIlllIIlIlIllIIllIIIIlIlllIllIIIlllIIlllIIIIlIlIIIIIIlIlIllIlI}
    */
   private final native void onServerHeldSlotPacket(ClientboundSetHeldSlotPacket clientboundSetHeldSlotPacket);

   public static final void setActiveJob(Job job) {
      activeJob = job;
   }


   @Override
   public SettingCategory getSettingCategory() {
      return failsafeSetting;
   }












   public static final void setActive(boolean flag) {
      active = flag;
   }

   private void updateActiveJob() {
      if (activeJob != null) {
         KotlinStdlib.cancelJob(activeJob, null, 1);
      }

      activeJob = null;
      if (active) {
         active = false;
         HotbarSlotStack.INSTANCE.setENABLED(false);
      }
   }

   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
      KProperty[] kPropertys = new KProperty[]{new PropertyReference1Impl(ItemChangeFailsafeFeature.class, "enabled", "getEnabled()Z", 0)};
      DELEGATED_PROPERTIES = kPropertys;
   }

   private void onClientboundContainerSetSlotPacket(ClientboundContainerSetSlotPacket clientboundContainerSetSlotPacket) {
      if (clientboundContainerSetSlotPacket.getContainerId() == 0) {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            LocalPlayer player2 = player;
            int selectedSlot = player2.getInventory().getSelectedSlot();
            if (selectedSlot != 8) {
               int idx = clientboundContainerSetSlotPacket.getSlot() - 36;
               if (idx == selectedSlot) {
                  String str = SkyBlockItemUtils.resolveText(player2.getMainHandItem());
                  String text2 = SkyBlockItemUtils.resolveText(clientboundContainerSetSlotPacket.getItem());
                  if (!Objects.equals(str, text2)) {
                     if (str.length() != 0 && text2.length() != 0) {
                        if (!HeatManagementTask.INSTANCE.isRunning()) {
                           if (str.startsWith("PICKONIMBUS")
                              || str.startsWith("BINGONIMBUS")) {
                              CompoundTag compoundTag = SkyBlockItemUtils.resolveCompoundTag(player2.getMainHandItem());
                              int index = compoundTag != null ? compoundTag.getIntOr("pickonimbus_durability", 0) : 0;
                              if (index < 10) {
                                 return;
                              }
                           }

                           NebulaChatLogger.processTextPrimary(this.getFailsafeName(), "Server replaced held item: " + str + " -> " + text2);
                           this.updateActiveJob();
                           MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
                           if (activeMacro != null) {
                              MacroBase macroBase = activeMacro;
                              HotbarSlotStack.INSTANCE.setENABLED(true);
                              active = true;
                              macroBase.pause(MacroInterruptType.ITEM_CHECK);
                              activeJob = CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new ItemChangeFailsafeFeature.SecondaryTypeTask(str, text2, selectedSlot, null));
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xfbe720}
    * JNI Export: {@code Java_zip_nebula_client_lIlIllIIIIIllIIlIIIIIlIlIIllIIIIlllIIIllIIlIlIIIIIIlIlllIIlIlllI__00024obliqa}
    * Original Class: {@code zip/nebula/client/lIlIllIIIIIllIIlIIIIIlIlIIllIIIIlllIIIllIIlIlIIIIIIlIlllIIlIlllI}
    */
   private static native void $obliqa();

   // $VF: Could not create synchronized statement, marking monitor enters and exits
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   @Subscribe
   private void onReceiveAlt(PacketEvent.Receive receive) {
      synchronized (MacroLifecycleManager.INSTANCE){} // $VF: monitorenter 

      try {
         if (receive.getPacket() instanceof ClientboundContainerClosePacket) {
            TIMEOUT_DURATION.reset();
         }

         if (receive.getPacket() instanceof ClientboundSystemChatPacket
            && (((ClientboundSystemChatPacket)receive.getPacket()).content().getString()).startsWith("Oh no! Your Pickonimbus")) {
            TIMEOUT_DURATION.reset();
         }

         MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
         if (((activeMacro != null) && (!activeMacro.isPausedOrTravelling()))
            && INSTANCE.getEnabled()
            && CooldownTimer.hasElapsedWithDefaults(TIMEOUT_DURATION, false, 1, null)) {
            switch ((Object) (receive.getPacket())) {
               case ClientboundSetHeldSlotPacket _ -> {
      INSTANCE.onServerHeldSlotPacket((ClientboundSetHeldSlotPacket)receive.getPacket());
               }
               case ClientboundContainerSetSlotPacket _ -> {
      INSTANCE.onClientboundContainerSetSlotPacket((ClientboundContainerSetSlotPacket)receive.getPacket());
               }
               case null, default -> {}
            }

            return;
         }
      } finally {
         // $VF: monitorexit
      }
   }


   public static final class TypeTask extends SuspendLambda implements Function2<Object, Object, Object> {
      public int label;
      public final int count;
      public final int secondaryCount;

      public TypeTask(int count2, int secondaryCount2, Continuation continuation) {
         super(2, continuation);
         this.count = count2;
         this.secondaryCount = secondaryCount2;
      }

      // $VF: Could not create synchronized statement, marking monitor enters and exits
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      @Override
      public final Object invokeSuspend(Object obj) {
         Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               long val = DurationKt.toDuration(RangesKt.random(new LongRange(700L, 1300L), Random.Default), DurationUnit.MILLISECONDS);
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

         int count2 = this.count;
         int secondaryCount2 = this.secondaryCount;
         synchronized (MacroLifecycleManager.INSTANCE){} // $VF: monitorenter 

         try {

            label119: {
               Unit unit;
               try {
                  LocalPlayer player = MinecraftAccessor.getPlayer();
                  if (player != null) {
                     LocalPlayer player2 = player;
                     if (player2.getInventory().getSelectedSlot() != count2) {
                        Pair[] pairs = new Pair[]{
                           TuplesKt.to("type", "slot_change"),
                           TuplesKt.to("originalSlot", Integer.valueOf(count2)),
                           TuplesKt.to("serverSlot", Integer.valueOf(secondaryCount2)),
                           TuplesKt.to("currentSlot", Integer.valueOf(player2.getInventory().getSelectedSlot()))
                        };
                        ItemChangeFailsafeFeature.INSTANCE.triggerFailsafe(MapsKt.mapOf(pairs));
                     }
                     break label119;
                  }

                  unit = Unit.INSTANCE;
               } finally {
                  ItemChangeFailsafeFeature.setActive(false);
                  HotbarSlotStack.INSTANCE.setENABLED(false);
                  ItemChangeFailsafeFeature.setActiveJob(null);
               }

               return unit;
            }

         } finally {
            // $VF: monitorexit
         }

         return Unit.INSTANCE;
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         return new ItemChangeFailsafeFeature.TypeTask(this.count, this.secondaryCount, continuation);
      }

      public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
         return ((ItemChangeFailsafeFeature.TypeTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeCoroutine((CoroutineScope)obj, (Continuation)obj2);
      }
   }

   public static final class SecondaryTypeTask extends SuspendLambda implements Function2<Object, Object, Object> {
      public Object state;
      public int count;
      public int label;
      public final String text;
      public final String secondaryText;
      public final int secondaryCount;

      public SecondaryTypeTask(String text2, String secondaryText2, int secondaryCount2, Continuation continuation) {
         super(2, continuation);
         this.text = text2;
         this.secondaryText = secondaryText2;
         this.secondaryCount = secondaryCount2;
      }

      // $VF: Extended synchronized range to monitorexit
      // $VF: Handled exception range with multiple entry points by splitting it
      // $VF: Inserted dummy exception handlers to handle obfuscated exceptions
      // $VF: Irreducible bytecode was duplicated to produce valid code
      // $VF: Could not inline inconsistent finally blocks
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      @Override
      public final Object invokeSuspend(Object obj) {
         Throwable ex;
         label407: {
            BooleanRef booleanRef;
            label402: {
               Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
               int idx;
               switch (this.label) {
                  case 0:
                     ResultKt.throwOnFailure(obj);

                     try {
                        booleanRef = new BooleanRef();
                        idx = 0;
                        break;
                     } catch (Throwable throwable) {
                        ex = throwable;
                        break label407;
                     }
                  case 1:
                     idx = this.count;
                     booleanRef = (BooleanRef)this.state;

                     try {
                        ResultKt.throwOnFailure(obj);
                     } catch (Throwable throwable2) {
                        ex = throwable2;
                        break label407;
                     }

                     try {
                        LocalPlayer player = MinecraftAccessor.getPlayer();
                        if (player == null) {
                           break label402;
                        }

                        LocalPlayer player2 = player;
                        if (Objects.equals(SkyBlockItemUtils.resolveText(player2.getMainHandItem()), this.text)) {
                           booleanRef.element = true;
                           break label402;
                        }

                        idx++;
                        break;
                     } catch (Throwable throwable3) {
                        ex = throwable3;
                        break label407;
                     }
                  default:
                     throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
               }

               while (true) {
                  try {
                     if (idx >= 10) {
                        break;
                     }

                     long val = DurationKt.toDuration(50, DurationUnit.MILLISECONDS);
                     Continuation continuation = this;
                     this.state = booleanRef;
                     this.count = idx;
                     this.label = 1;
                     ex = (Throwable)KotlinStdlib.delayDuration(val, continuation);
                  } catch (Throwable throwable4) {
                     ex = throwable4;
                     break label407;
                  }

                  if (ex == coroutineSuspended) {
                     return coroutineSuspended;
                  }

                  try {
                     LocalPlayer player3 = MinecraftAccessor.getPlayer();
                     if (player3 == null) {
                        break;
                     }

                     LocalPlayer player4 = player3;
                     if (Objects.equals(SkyBlockItemUtils.resolveText(player4.getMainHandItem()), this.text)) {
                        booleanRef.element = true;
                        break;
                     }

                     idx++;
                  } catch (Throwable throwable5) {
                     ex = throwable5;
                     break label407;
                  }
               }
            }

            try {
               String text2 = this.text;
               String secondaryText2 = this.secondaryText;
               int secondaryCount2 = this.secondaryCount;
               synchronized (MacroLifecycleManager.INSTANCE) {
                  if (!booleanRef.element) {
                     Pair[] pairs = new Pair[]{
                        TuplesKt.to("type", "item_replace"),
                        TuplesKt.to("originalItem", text2),
                        TuplesKt.to("newItem", secondaryText2),
                        TuplesKt.to("slot", Integer.valueOf(secondaryCount2))
                     };
                     ItemChangeFailsafeFeature.INSTANCE.triggerFailsafe(MapsKt.mapOf(pairs));
                  }

               }
            } catch (Throwable throwable6) {
               ex = throwable6;
               break label407;
            }

            ItemChangeFailsafeFeature.setActive(false);
            HotbarSlotStack.INSTANCE.setENABLED(false);
            MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
            if (activeMacro != null) {
               activeMacro.unpause(MacroInterruptType.ITEM_CHECK);
            }

            ItemChangeFailsafeFeature.setActiveJob(null);
            return Unit.INSTANCE;
         }

         Throwable ex2 = ex;
         ItemChangeFailsafeFeature.setActive(false);
         HotbarSlotStack.INSTANCE.setENABLED(false);
         MacroBase activeMacro2 = MacroLifecycleManager.INSTANCE.getActiveMacro();
         if (activeMacro2 != null) {
            activeMacro2.unpause(MacroInterruptType.ITEM_CHECK);
         }

         ItemChangeFailsafeFeature.setActiveJob(null);
         throw KotlinResultUtils.sneakyThrow(ex2);
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         return new ItemChangeFailsafeFeature.SecondaryTypeTask(this.text, this.secondaryText, this.secondaryCount, continuation);
      }

      public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
         return ((ItemChangeFailsafeFeature.SecondaryTypeTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeCoroutine((CoroutineScope)obj, (Continuation)obj2);
      }
   }
}
