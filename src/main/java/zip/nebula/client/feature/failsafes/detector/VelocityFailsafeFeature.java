package zip.nebula.client.feature.failsafes.detector;

import com.mojang.blaze3d.platform.InputConstants.Key;
import it.unimi.dsi.fastutil.ints.IntListIterator;
import java.awt.Color;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.text.StringsKt;
import kotlin.time.Clock.System;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Job;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundHurtAnimationPacket;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.projectile.hurtingprojectile.Fireball;
import net.minecraft.world.level.block.MushroomBlock;
import net.minecraft.world.phys.AABB;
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
import zip.nebula.client.event.WorldEvents.BlockBreakEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.mixins.accessor.LivingEntityHealthAccessor;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.misc.FailsafesModule;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.failsafes.FailsafeGeneralFeature;
import zip.nebula.client.feature.failsafes.TeleportFailsafeFeature;
public final class VelocityFailsafeFeature implements FailsafeDetector, FeatureBase {
   public static final VelocityFailsafeFeature INSTANCE = new VelocityFailsafeFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final String FAILSAFE_NAME = "Velocity";
   public static final SettingCategory SETTING_CATEGORY = ConfigManager.getOrCreateCategoryWithDefaults(
      FailsafesModule.INSTANCE.getConfigManager(), INSTANCE.getFailsafeName() + " Failsafe", null, 2, null
   );
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Enabled", null, null, null, 28, null);
   public static final SliderSetting velocityThresholdSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 1.5, "Velocity Threshold", "The amount of knockback that will be considered as noticeable", 0.0, 2.5, 1, null, null, null, 448, null
   );
   public static Instant lastDamageTime = Instant.Companion.getDISTANT_PAST();
   public static Instant lastExplosionTime = Instant.Companion.getDISTANT_PAST();
   public static CooldownTimer checkCooldown = new CooldownTimer(DurationKt.toDuration(500, DurationUnit.MILLISECONDS));
   public static Instant lastTeleportTime = Instant.Companion.getDISTANT_PAST();
   public static Instant lastAbilityUseTime = Instant.Companion.getDISTANT_PAST();
   public static Job verificationJob;
   public static final AABB EXCLUDED_ZONE_BOX = new AABB(11.0, 46.0, -201.0, 18.0, 78.0, -194.0);

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null) {
         LocalPlayer player2 = player;
         if (!player2.isShiftKeyDown() || (!this.isInKnockbackExemptArea() || !player2.isInWater()) && !this.isHoldingGrapplingItem() && !this.isHoldingKnockbackWeapon()) {
            if (((LivingEntityHealthAccessor)player2).nebulaClient$getNoJumpDelay() != 0 && !player2.onGround()) {
               lastDamageTime = System.INSTANCE.now();
            }
         } else {
            lastAbilityUseTime = System.INSTANCE.now();
         }
      }
   }

   // $VF: Could not create synchronized statement, marking monitor enters and exits
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   @Subscribe
   private void onReceive(PacketEvent.Receive receive) {
      synchronized (MacroLifecycleManager.INSTANCE){} // $VF: monitorenter 

      try {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            LocalPlayer player2 = player;
            if (MinecraftAccessor.getLevel() != null) {
               MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
               if (activeMacro != null) {
                  MacroBase macroBase = activeMacro;
                  Instant instant = System.INSTANCE.now();
                  Packet packet = receive.getPacket();
                  switch ((Object) (packet)) {
                     case ClientboundHurtAnimationPacket _ -> {
      if (((ClientboundHurtAnimationPacket)packet).id() == player2.getId()) {
                           NebulaChatLogger.logText("Received DamageTiltS2CPacket");
                           lastExplosionTime = instant;
                        }
                     }
                     case ClientboundSoundPacket _ -> {
      if (Objects.equals(
                           ((SoundEvent)((ClientboundSoundPacket)packet).getSound().value()).location().toString(), "minecraft:block.slime_block.step"
                        )) {
                           checkCooldown.reset();
                        }
                     }
                     case ClientboundSetEntityMotionPacket _ -> {
      if (((ClientboundSetEntityMotionPacket)packet).id() != player2.getId() || macroBase.isPausedOrTravelling() || !INSTANCE.getEnabled()) {
                           return;
                        }
      Double[] doubleVals = new Double[]{
                           Math.abs(((ClientboundSetEntityMotionPacket)packet).movement().x),
                           ((ClientboundSetEntityMotionPacket)packet).movement().y,
                           Math.abs(((ClientboundSetEntityMotionPacket)packet).movement().z)
                        };
      List list = CollectionsKt.listOf(doubleVals);
      NebulaChatLogger.logText(
                           "EntityVelocityUpdateS2CPacket received: "
                              + NebulaRuntime.resolveTextEntry(((ClientboundSetEntityMotionPacket)packet).movement())
                              + " Velocities: "
                              + list
                        );
      if (!CooldownTimer.hasElapsedWithDefaults(checkCooldown, false, 1, null)) {
                           return;
                        }
      if (KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(instant, lastExplosionTime), DurationKt.toDuration(200, DurationUnit.MILLISECONDS))
                           < 0) {
                           Iterable iterable = list;
                           boolean flag;
                           if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
                              flag = true;
                           } else {
                              label603: {
                                 for (Object item : iterable) {
                                    double value = ((Number)item).doubleValue();
                                    if (!(value < 4.0)) {
                                       flag = false;
                                       break label603;
                                    }
                                 }

                                 flag = true;
                              }
                           }

                           if (flag) {
                              return;
                           }
                        }
      if (KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(instant, lastTeleportTime), DurationKt.toDuration(3, DurationUnit.SECONDS))
                              < 0
                           && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.THE_RIFT
                           && Math.abs(((ClientboundSetEntityMotionPacket)packet).movement().y - 0.25) < 0.001) {
                           return;
                        }
      if (KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(instant, lastAbilityUseTime), DurationKt.toDuration(1, DurationUnit.SECONDS))
                              < 0
                           && ((ClientboundSetEntityMotionPacket)packet).movement().y < 0.0) {
                           Iterable iterable2 = list;
                           boolean matched;
                           if (iterable2 instanceof Collection && ((Collection)iterable2).isEmpty()) {
                              matched = true;
                           } else {
                              label604: {
                                 for (Object item2 : iterable2) {
                                    double value2 = ((Number)item2).doubleValue();
                                    if (!(value2 < 2.0)) {
                                       matched = false;
                                       break label604;
                                    }
                                 }

                                 matched = true;
                              }
                           }

                           if (matched) {
                              return;
                           }
                        }
      if (SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.THE_RIFT && player2.isInWater()) {
                           return;
                        }
      if (SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.CRIMSON_ISLE
                           && SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT().contains("Blazing Volcano")
                           && ((ClientboundSetEntityMotionPacket)packet).movement().x == 0.0
                           && ((ClientboundSetEntityMotionPacket)packet).movement().y == 2.0
                           && ((ClientboundSetEntityMotionPacket)packet).movement().z == 0.0) {
                           return;
                        }
      if (SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.THE_RIFT
                           && ((ClientboundSetEntityMotionPacket)packet).movement().y > 0.0
                           && EXCLUDED_ZONE_BOX.contains(player2.position())) {
                           return;
                        }
      Iterable iterable3 = list;
      boolean matched2 = false;
      boolean matched3;
      if (iterable3 instanceof Collection && ((Collection)iterable3).isEmpty()) {
                           matched3 = false;
                        } else {
                           label605: {
                              for (Object item3 : iterable3) {
                                 double value3 = ((Number)item3).doubleValue();
                                 if (value3 > INSTANCE.getVelocityThreshold().doubleValue()) {
                                    matched3 = true;
                                    break label605;
                                 }
                              }

                              matched3 = false;
                           }
                        }
      if (matched3) {
                           NebulaChatLogger.processTextSecondary("Received velocity packet");
                           NebulaChatLogger.processTextExtended(
                              "  "
                                 + NebulaRuntime.resolveTextEntry(((ClientboundSetEntityMotionPacket)packet).movement())
                                 + "  Threshold: "
                                 + INSTANCE.getVelocityThreshold()
                           );
                           if ((verificationJob != null) && (verificationJob.isActive())) {
                              return;
                           }

                           if (KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(instant, lastDamageTime), DurationKt.toDuration(2, DurationUnit.SECONDS))
                                 < 0
                              && ((ClientboundSetEntityMotionPacket)packet).movement().y < 0.0) {
                              Iterable iterable4 = list;
                              matched2 = false;
                              boolean matched4;
                              if (iterable4 instanceof Collection && ((Collection)iterable4).isEmpty()) {
                                 matched4 = true;
                              } else {
                                 Iterator it = iterable4.iterator();

                                 matched4 = true;
                                 while (it.hasNext()) {
                                       Object obj = it.next();
                                       double value4 = ((Number)obj).doubleValue();
                                       if (value4 < 2.5) {
                                          continue;
                                       }

                                       matched4 = false;
                                       break;
                                    }
                              }

                              if (matched4 && !CooldownTimer.hasElapsedWithDefaults(FailsafeWarpDetector.INSTANCE.getSECONDARY_TIMEOUT_DURATION(), false, 1, null)) {
                                 NebulaChatLogger.processTextSecondary("Lagbacked by prediction anticheat after jump, ignoring...");
                                 TeleportFailsafeFeature.INSTANCE.resetDetector();
                                 INSTANCE.resetDetector();
                                 return;
                              }
                           }

                           verificationJob = CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new VelocityFailsafeFeature.VelocityCheckCoroutine(packet, list, null));
                        }
                     }
                     case ClientboundSystemChatPacket _ -> {
      String str = StringsKt.trim(((ClientboundSystemChatPacket)packet).content().getString()).toString();
      if (((ClientboundSystemChatPacket)packet).overlay()
                           && str.contains("Water Burst")) {
                           lastAbilityUseTime = instant;
                           INSTANCE.resetDetector();
                           return;
                        }
      if (str.startsWith("The animal sent you flying")
                           || SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.THE_END
                              && str.contains("Dragon has spawned!")
                              && !str.contains(":")
                           || SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.THE_RIFT
                              && str.startsWith("Sun Gecko used Perfect Volley!")) {
                           INSTANCE.resetDetector();
                           checkCooldown.reset();
                        }
                     }
                     case null, default -> {}
                  }

               }
            }
         }
      } finally {
         // $VF: monitorexit
      }
   }

   @Override
   public String getFailsafeName() {
      return FAILSAFE_NAME;
   }

   private Number getVelocityThreshold() {
      return (Number)velocityThresholdSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }


   public final Instant getLastExplosionTime() {
      return lastExplosionTime;
   }

   private boolean isHoldingGrapplingItem() {
      return SkyBlockItemUtils.resolveText(MinecraftAccessor.getPlayer().getItemBySlot(EquipmentSlot.FEET)).contains("PRIMORDIAL_BOOTS");
   }


   public static final Number getVelocityThreshold(VelocityFailsafeFeature velocityFailsafeFeature) {
      return velocityFailsafeFeature.getVelocityThreshold();
   }


   @Override
   public void triggerFailsafe(Object obj) {
      FailsafeGeneralFeature.INSTANCE.triggerFailsafeAction(this, 100, obj);
   }



   @Override
   public void resetDetector() {
      if (verificationJob != null) {
         KotlinStdlib.cancelJob(verificationJob, null, 1);
      }

      verificationJob = null;
   }

   @Subscribe
   private void onBlockBreakEvent(BlockBreakEvent blockBreakEvent) {
      if (SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.THE_RIFT) {
         if (blockBreakEvent.getBlockState().getBlock() instanceof MushroomBlock
            && WorldUtils.distanceToBlockCorner(MinecraftAccessor.getPlayer().position(), blockBreakEvent.getBlockPos()) < 5.0) {
            lastTeleportTime = System.INSTANCE.now();
         }
      }
   }

   @Override
   public boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   // $VF: Could not create synchronized statement, marking monitor enters and exits
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   @Subscribe
   private void onPre(PacketProcessEvent.Pre pre) {
      synchronized (MacroLifecycleManager.INSTANCE){} // $VF: monitorenter 

      try {
         Packet packet = pre.getPacket();
         ClientboundRemoveEntitiesPacket clientboundRemoveEntitiesPacket = packet instanceof ClientboundRemoveEntitiesPacket ? (ClientboundRemoveEntitiesPacket)packet : null;
         if (!(packet instanceof ClientboundRemoveEntitiesPacket)) {
            return;
         }

         ClientboundRemoveEntitiesPacket clientboundRemoveEntitiesPacket2 = clientboundRemoveEntitiesPacket;
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player == null) {
            return;
         }

         LocalPlayer player2 = player;
         ClientLevel level = MinecraftAccessor.getLevel();
         if (level == null) {
            return;
         }

         ClientLevel level2 = level;
         if (MacroLifecycleManager.INSTANCE.getActiveMacro() != null) {
            IntListIterator it = clientboundRemoveEntitiesPacket2.getEntityIds().iterator();

            while (it.hasNext()) {
               Integer intVal = it.next();
               Entity entity = level2.getEntity(intVal);
               if (entity != null) {
                  Entity entity2 = entity;
                  if (entity2 instanceof Fireball && entity2.position().distanceTo(player2.getEyePosition().add(0.0, 1.0, 0.0)) < 3.0) {
                     INSTANCE.resetDetector();
                     lastExplosionTime = System.INSTANCE.now();
                  }
               }
            }

            return;
         }
      } finally {
         // $VF: monitorexit
      }
   }

   private boolean isHoldingKnockbackWeapon() {
      return SkyBlockItemUtils.resolveText(MinecraftAccessor.getPlayer().getItemBySlot(EquipmentSlot.FEET)).contains("THORNS_BOOTS");
   }


   @Override
   public SettingCategory getSettingCategory() {
      return SETTING_CATEGORY;
   }












   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(VelocityFailsafeFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(VelocityFailsafeFeature.class, "velocityThreshold", "getVelocityThreshold()Ljava/lang/Number;", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
   }

   private boolean isInKnockbackExemptArea() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      return SkyBlockItemUtils.resolveText(player.getItemBySlot(EquipmentSlot.FEET)).contains("SALMON_BOOTS")
         && SkyBlockItemUtils.resolveText(player.getItemBySlot(EquipmentSlot.LEGS)).contains("SALMON_LEGGINGS")
         && SkyBlockItemUtils.resolveText(player.getItemBySlot(EquipmentSlot.CHEST)).contains("SALMON_CHESTPLATE")
         && SkyBlockItemUtils.resolveText(player.getItemBySlot(EquipmentSlot.HEAD)).contains("SALMON_HELMET");
   }


   public final Instant getLastDamageTime() {
      return lastDamageTime;
   }

   public static final class VelocityCheckCoroutine extends SuspendLambda implements Function2<Object, Object, Object> {
      public int label;
      public final Packet packet;
      public final List nearbyEntities;

      public VelocityCheckCoroutine(Packet packet2, List nearbyEntities2, Continuation continuation) {
         super(2, continuation);
         this.packet = packet2;
         this.nearbyEntities = nearbyEntities2;
      }

      @Override
      public final Object invokeSuspend(Object obj) {
         Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               if (SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.THE_END) {
                  long val = DurationKt.toDuration(2, DurationUnit.SECONDS);
                  Continuation continuation = this;
                  this.label = 1;
                  if (KotlinStdlib.delayDuration(val, continuation) == coroutineSuspended) {
                     return coroutineSuspended;
                  }
               } else {
                  long val2 = DurationKt.toDuration(500, DurationUnit.MILLISECONDS);
                  Continuation continuation2 = this;
                  this.label = 2;
                  if (KotlinStdlib.delayDuration(val2, continuation2) == coroutineSuspended) {
                     return coroutineSuspended;
                  }
               }
               break;
            case 1:
               ResultKt.throwOnFailure(obj);
               break;
            case 2:
               ResultKt.throwOnFailure(obj);
               break;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }

         Pair[] pairs = new Pair[]{
            TuplesKt.to("velocityX", Double.valueOf(((ClientboundSetEntityMotionPacket)this.packet).movement().x)),
            TuplesKt.to("velocityY", Double.valueOf(((ClientboundSetEntityMotionPacket)this.packet).movement().y)),
            TuplesKt.to("velocityZ", Double.valueOf(((ClientboundSetEntityMotionPacket)this.packet).movement().z)),
            TuplesKt.to("threshold", VelocityFailsafeFeature.getVelocityThreshold(VelocityFailsafeFeature.INSTANCE))
         };
         Map map = MapsKt.mapOf(pairs);
         Iterable nearbyEntities2 = this.nearbyEntities;
         boolean matched;
         if (nearbyEntities2 instanceof Collection && ((Collection)nearbyEntities2).isEmpty()) {
            matched = ((0) != 0);
         } else {
            label110: {
               for (Object item : nearbyEntities2) {
                  double value = ((Number)item).doubleValue();
                  if (value >= 2.5) {
                     matched = ((1) != 0);
                     break label110;
                  }
               }

               matched = ((0) != 0);
            }
         }

         if (matched) {
            matched = ((100) != 0);
         } else {
            nearbyEntities2 = this.nearbyEntities;
            boolean matched2;
            if (nearbyEntities2 instanceof Collection && ((Collection)nearbyEntities2).isEmpty()) {
               matched2 = false;
            } else {
               label111: {
                  for (Object item2 : nearbyEntities2) {
                     double value2 = ((Number)item2).doubleValue();
                     if (value2 >= 1.5) {
                        matched2 = true;
                        break label111;
                     }
                  }

                  matched2 = false;
               }
            }

            matched = ((matched2 ? 50 : 20) != 0);
         }

         int idx = ((matched) ? 1 : 0);
         FailsafeGeneralFeature.INSTANCE.triggerFailsafeAction(VelocityFailsafeFeature.INSTANCE, idx, map);
         VelocityFailsafeFeature.INSTANCE.resetDetector();
         return Unit.INSTANCE;
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         return new VelocityFailsafeFeature.VelocityCheckCoroutine(this.packet, this.nearbyEntities, continuation);
      }

      public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
         return ((VelocityFailsafeFeature.VelocityCheckCoroutine)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeCoroutine((CoroutineScope)obj, (Continuation)obj2);
      }
   }
}
