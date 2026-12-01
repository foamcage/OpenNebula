package zip.nebula.client.feature.combat;

import dev.obliqa.ObliqaBootstrapGuard;
import java.awt.Color;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundHurtAnimationPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.ActionLockRegistry;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InputEvents.HandleKeybindsEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.walk.JumpTrajectorySimulator;
import zip.nebula.client.util.pathfinding.grid.KeyNode;
import zip.nebula.client.util.pathfinding.search.PathResult;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.LookPoint;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.rotation.core.RotationSettings;
import zip.nebula.client.util.rotation.core.RotationTarget;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
import zip.nebula.client.feature.combat.core.CombatStrategy;
import zip.nebula.client.feature.combat.weapons.CombatTarget;
public final class FireVeilController extends SubTaskBase {
   public static final FireVeilController INSTANCE;
   public static CombatTarget fB;
   public static int count;
   public static FireVeilController.CombatSettings entry;
   public static final CooldownTimer cooldownTimer;
   public static boolean active;
   public static final CooldownTimer secondaryCooldownTimer;
   public static final CooldownTimer altCooldownTimer;
   public static Float factor;
   public static int secondaryCount;
   public static boolean secondaryActive;
   public static RotationHandle secondaryEntry;
   public static boolean altActive;
   public static final Runnable task;

   public final int getCount() {
      return count;
   }

   public final void updateAltActive() {
      altActive = true;
   }

   public final void setCount(FireVeilController.CombatSettings combatSettings) {
      count = 0;
      this.updateFB(combatSettings);
      Runnable onHitCallback = combatSettings.getOnHitCallback();
      if (onHitCallback != null) {
         onHitCallback.run();
      }

      if (this.isRunning()) {
         this.updateSecondaryActive(combatSettings);
      }
   }

   private boolean computeDistance() {
      if (entry.isFireVeilOnlyNear() && (double)MinecraftAccessor.getPlayer().distanceTo(fB.getTargetEntity()) > 5.0) {
         return false;
      } else if (!CooldownTimer.hasElapsedWithDefaults(secondaryCooldownTimer, false, 1, null)) {
         return false;
      } else {
         String[] strs = new String[]{"FIRE_VEIL_WAND"};
         Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCount(strs);
         if (intVal != null) {
            int idx = intVal;
            secondaryCooldownTimer.reset();
            HotbarSlotStack.INSTANCE.processCount(idx, "combat-fireveil", ((kotlin.jvm.functions.Function0) () -> FireVeilController.resolveCombatFireveil(idx)));
            return true;
         } else {
            return false;
         }
      }
   }

   private void updateEntry() {
      if (entry != null) {
         FireVeilController.CombatSettings combatSettings = entry;
         if (this.isRunning() && combatSettings.isNoWalking() && !PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
            NebulaChatLogger.logText("CombatModule", "Can't aim at the target from here, skipping");
            Runnable failCallback = combatSettings.getFailCallback();
            if (failCallback != null) {
               failCallback.run();
            }

            this.stopTask();
         }
      }
   }

   @Override
   public void stopTask() {
      if (this.isRunning()) {
         this.setRunning(false);
         this.updateSecondaryEntry();
         if (entry != null) {
            CombatStrategy weapon = entry.getWeapon();
            if (weapon != null) {
               weapon.resetStrategy();
            }
         }

         entry = null;
         invokeWithDefaults(this, null, 1, null);
         super.stopTask();
      }
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf883e0} ({@code Java_zip_nebula_client_IIIlIIlIIIlIIllIlIllIIlIIIIlllIIlIlIlIllIIllIIlIlIIlIIIIIIIIllll__00024obliqa})
    * Original Class: {@code zip/nebula/client/IIIlIIlIIIlIIllIlIllIIlIIIIlllIIlIlIlIllIIllIIlIlIIlIIIIIIIIllll}
    * @jniSymbol {@code IllIlIlIllllIIllllllIIllIIIIIlIIIlIlIIlIlllllllllllIIlIIIlIlIlII}
    */
   @Override
   public native void startTask(Object obj, Object obj2);

   public static final void updateFireVeil() {
      INSTANCE.updateEntry();
   }

   @Subscribe
   private void onPre(PacketProcessEvent.Pre pre) {
      if (fB != null) {
         LivingEntity targetEntity = fB.getTargetEntity();
         if (targetEntity != null) {
            LivingEntity livingEntity = targetEntity;
            if (this.isRunning()) {
               Packet packet = pre.getPacket();
               if ((
                     (packet instanceof ClientboundHurtAnimationPacket) && ((packet instanceof ClientboundHurtAnimationPacket ? (ClientboundHurtAnimationPacket)packet : null).id() == livingEntity.getId())
                  )
                  && !MobHeadTextureUtil.matchesEntity(livingEntity)) {
                  double value = MinecraftAccessor.getPlayer().entityInteractionRange();
                  if (livingEntity.getBoundingBox().distanceToSqr(MinecraftAccessor.getPlayer().getEyePosition()) <= value * value) {
                     this.updateFactor(livingEntity.getHealth());
                  }
               }
            }

            return;
         }
      }
   }

   public final RotationHandle resolveAltActive(RotationTarget rotationTarget, AimSettings aimSettings, boolean flag) {
      altActive = true;
      if (ActionLockRegistry.INSTANCE.isRotationBlocked()) {
         return new RotationHandle(rotationTarget, aimSettings);
      } else {
         RotationHandle rotationHandle = RotationController.INSTANCE
            .computeRotationHandle(
               rotationTarget,
               aimSettings.getOnFailed() == null ? AimSettings.copyWithDefaults(aimSettings, 0.0, false, false, null, task, null, 47, null) : aimSettings,
               flag
            );
         if (rotationHandle.isStateSecondary()) {
            secondaryEntry = rotationHandle;
         }

         return rotationHandle;
      }
   }

   public final CombatTarget getFB() {
      return fB;
   }

   private boolean shouldFB() {
      Vec3 vec = null;
      boolean flag = false;
      if (fB != null) {
         LivingEntity targetEntity = fB.getTargetEntity();
         if (targetEntity != null) {
            LivingEntity livingEntity;
            boolean matched;
            float amount;
            label83: {
               livingEntity = targetEntity;
               matched = livingEntity.position().y - (MobHeadTextureUtil.resolveVecForEntity(livingEntity).y + (double)MinecraftAccessor.getPlayer().getEyeHeight()) > 1.8;
               amount = MinecraftAccessor.getPlayer().distanceTo(livingEntity);
               if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                  PathResult walkRoute = PathfindingEngine.INSTANCE.getWalkRoute();
                  boolean matched2;
                  if (walkRoute == null) {
                     matched2 = false;
                  } else {
                     label93: {
                        label91: {
                           PathResult pathResult = walkRoute;
                           LookPoint orNull = (LookPoint)CollectionsKt.getOrNull(pathResult.getLookPoints(), PathfindingEngine.INSTANCE.getPathfindingEngine());
                           if (orNull != null) {
                              vec = orNull.getX();
                              if (vec != null) {
                                 break label91;
                              }
                           }

                           KeyNode orNull2 = (KeyNode)CollectionsKt.getOrNull(pathResult.getKeynodes(), PathfindingEngine.INSTANCE.getPathfindingEngineNow());
                           if (orNull2 == null) {
                              matched2 = false;
                              break label93;
                           }

                           vec = orNull2.createPosition();
                        }

                        Vec3 vec2 = vec;
                        float yaw = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, vec2, null, 2, null).getYaw();
                        float yaw2 = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, livingEntity.position(), null, 2, null).getYaw();
                        matched2 = Math.abs(Rotation.COMPANION.resolveFactorAlt(yaw2 - yaw)) > 60.0F;
                     }
                  }

                  if (matched2) {
                     flag = true;
                     break label83;
                  }
               }

               flag = false;
            }

            boolean matched3 = flag;
            if (!MinecraftAccessor.getPlayer().isShiftKeyDown()
               && !matched
               && !(amount <= 15.0F)
               && !matched3
               && CooldownTimer.hasElapsedWithDefaults(cooldownTimer, false, 1, null)
               && MobHeadTextureUtil.matchesEntity(MinecraftAccessor.getPlayer(), livingEntity, 2.0, 64.0, null, 8, null)) {
               String[] strs = new String[]{"ASPECT_OF_THE_END", "ASPECT_OF_THE_VOID"};
               Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCount(strs);
               if (intVal != null) {
                  int idx = intVal;
                  NebulaChatLogger.logText("Using AOTV right click");
                  cooldownTimer.reset();
                  HotbarSlotStack.INSTANCE.processCount(idx, "combat-aotv", ((kotlin.jvm.functions.Function0) () -> FireVeilController.resolveActive(idx)));
                  return true;
               }

               return false;
            }

            return false;
         }
      }

      return false;
   }

   @Subscribe
   private void onPost(PacketProcessEvent.Post post) {
      boolean flag = false;
      boolean matched = false;
      boolean matched2 = false;
      Packet packet = post.getPacket();
      if (packet instanceof ClientboundSetEntityDataPacket) {
         ClientboundSetEntityDataPacket clientboundSetEntityDataPacket = (packet instanceof ClientboundSetEntityDataPacket ? (ClientboundSetEntityDataPacket)packet : null);
         if (fB != null) {
            LivingEntity targetEntity = fB.getTargetEntity();
            if (targetEntity != null) {
               LivingEntity livingEntity = targetEntity;
               if (this.isRunning()) {
                  Sequence sequence = MobHeadTextureUtil.resolveSequenceForEntity(livingEntity);
                  Iterator it = sequence.iterator();

                  flag = false;
                  while (it.hasNext()) {

                     label58: {
                        Object obj = it.next();
                        ArmorStand armorStand = (ArmorStand)obj;
                        if (armorStand.getId() == clientboundSetEntityDataPacket.id()) {
                           label55: {
                              Component customName = armorStand.getCustomName();
                              if (customName != null) {
                                 String text = customName.getString();
                                 if (text != null) {
                                    matched = text.contains(" Hits");
                                    break label55;
                                 }
                              }

                              matched = false;
                           }

                           if (matched) {
                              matched2 = true;
                              break label58;
                           }
                        }

                        matched2 = false;
                     }

                     if (matched2) {
                        flag = true;
                        break;
                     }
                  }

                  if (flag) {
                     this.updateFactor(livingEntity.getHealth());
                  }
               }

               return;
            }
         }
      }
   }

   public final CooldownTimer getCooldownTimer() {
      return cooldownTimer;
   }

   @Subscribe
   private void onPreAlt(PacketProcessEvent.Pre pre) {
      if (pre.getPacket() instanceof ClientboundPlayerPositionPacket && active && this.isRunning()) {
         NebulaChatLogger.logText("Tp with aotv");
         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
         active = false;
      }
   }

   @Subscribe
   private void onPreExtra(HandleKeybindsEvent.Pre pre) {
      if (this.isRunning() && !ActionLockRegistry.INSTANCE.isAnyLockActive()) {
         if (!entry.getWeapon().tickEngagement(fB, entry)) {
            if (!entry.isUseAotvAbility() || entry.getWeapon().isEngagementActive() || !this.shouldFB()) {
               if (!entry.isUseFireVeil() || !this.computeDistance()) {
                  ;
               }
            }
         }
      }
   }

   private FireVeilController.CombatSettings resolveEntry(FireVeilController.CombatSettings combatSettings) {
      if (combatSettings.getBlacklistedAreas().isEmpty()) {
         return combatSettings;
      } else {
         PathfindingEngine.Settings pathfindingSettings = combatSettings.getPathfindingSettings();
         return FireVeilController.CombatSettings.copyWithDefaults(
            combatSettings,
            null,
            false,
            false,
            false,
            false,
            false,
            false,
            null,
            PathfindingEngine.Settings.copyWithDefaults(
               pathfindingSettings,
               null,
               null,
               null,
               0.0,
               null,
               null,
               0.0,
               false,
               0L,
               null,
               null,
               null,
               null,
               null,
               null,
               CollectionsKt.plus(pathfindingSettings.getBlacklistedAreas(), combatSettings.getBlacklistedAreas()),
               false,
               98303,
               null
            ),
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            130815,
            null
         );
      }
   }


   public final boolean isActive() {
      return active && !CooldownTimer.hasElapsedWithDefaults(cooldownTimer, false, 1, null);
   }

   @Subscribe
   private void onRender3DEvent(Render3DEvent render3DEvent) {
      if (this.isRunning()) {
         if (entry != null) {
            CombatStrategy weapon = entry.getWeapon();
            if (weapon != null) {
               weapon.renderDebugOverlay(render3DEvent);
            }
         }

         Sequence sequence = SequencesKt.filter(MobHeadTextureUtil.getSequence(), ((kotlin.jvm.functions.Function1) entity -> FireVeilController.canHandleEntity((Entity) entity)));

         for (Object item : KotlinResultUtils.iterable(sequence)) {
            Entity entity2 = (Entity)item;
            WorldRender3D.INSTANCE
               .handleRenderDEvent(
                  render3DEvent,
                  WorldUtils.cubeAround(entity2.getEyePosition(render3DEvent.getTickDelta()), 0.25),
                  ColorUtil.withAlpha(Color.YELLOW, 60),
                  ColorUtil.withAlpha(Color.YELLOW, 120),
                  1.0,
                  false,
                  false
               );
         }
      }
   }

   private void updateEntry(FireVeilController.CombatSettings combatSettings) {
      if (combatSettings.getOnHealthUnchangedCallback() != null) {
         this.updateFB();
         this.updateSecondaryActive(combatSettings);
      }
   }

   public final void updateSecondaryEntry() {
      if (secondaryEntry != null) {
         secondaryEntry.processTarget();
      }

      secondaryEntry = null;
   }

   public static void invokeWithDefaults(FireVeilController fireVeilController, Float floatVal, int idx, Object obj) {
      if ((idx & 1) != 0) {
         floatVal = null;
      }

      fireVeilController.updateFactor(floatVal);
   }

   public final FireVeilController.CombatSettings getEntry() {
      return entry;
   }

   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();

      INSTANCE = new FireVeilController();
      count = Integer.MAX_VALUE;
      cooldownTimer = new CooldownTimer(
         DurationKt.toDuration(350, DurationUnit.MILLISECONDS),
         DurationKt.toDuration(100, DurationUnit.MILLISECONDS),
         DurationKt.toDuration(300, DurationUnit.MILLISECONDS),
         null
      );
      secondaryCooldownTimer = new CooldownTimer(DurationKt.toDuration(5, DurationUnit.SECONDS));
      altCooldownTimer = new CooldownTimer(DurationKt.toDuration(4, DurationUnit.SECONDS));
      task = ((Runnable) FireVeilController::updateFireVeil);
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xf883e0}
    * JNI Export: {@code Java_zip_nebula_client_IIIlIIlIIIlIIllIlIllIIlIIIIlllIIlIlIlIllIIllIIlIlIIlIIIIIIIIllll__00024obliqa}
    * Original Class: {@code zip/nebula/client/IIIlIIlIIIlIIllIlIllIIlIIIIlllIIlIlIlIllIIllIIlIlIIlIIIIIIIIllll}
    */
   private static native void $obliqa();

   public static RotationHandle invokeWithDefaults(FireVeilController fireVeilController, RotationTarget rotationTarget, AimSettings aimSettings, boolean flag, int idx, Object obj) {
      if ((idx & 4) != 0) {
         flag = false;
      }

      return fireVeilController.resolveAltActive(rotationTarget, aimSettings, flag);
   }


   private void updateFactor(Float floatVal) {
      factor = floatVal;
      secondaryCount = 0;
      secondaryActive = false;
      altCooldownTimer.reset();
   }

   private void updateFB() {
      if (fB != null) {
         LivingEntity targetEntity = fB.getTargetEntity();
         if (targetEntity != null) {
            LivingEntity livingEntity = targetEntity;
            targetEntity = livingEntity.isAlive() ? livingEntity : null;
            if (targetEntity != null) {
               LivingEntity livingEntity2 = targetEntity;
               float health = livingEntity2.getHealth();
               Float amount = factor;
               if (amount == null || !Intrinsics.areEqual(health, amount)) {
                  this.updateFactor(health);
               }

               return;
            }
         }
      }
   }

   public static final Unit resolveActive(int idx) {
      active = true;
      InputController.INSTANCE.rightClick();
      HotbarSlotStack.INSTANCE.processCount(idx, "combat-aotv");
      cooldownTimer.reset();
      return Unit.INSTANCE;
   }

   public void updateFB(CombatTarget combatTarget, FireVeilController.CombatSettings combatSettings) {
      if (this.isRunning() && Objects.equals(combatTarget, fB)) {
         entry = this.resolveEntry(combatSettings);
      } else {
         this.executeFireVeilCycle(combatTarget, combatSettings);
      }
   }

   private void updateSecondaryActive(FireVeilController.CombatSettings combatSettings) {
      if (!secondaryActive && secondaryCount >= 3) {
         Runnable onHealthUnchangedCallback = combatSettings.getOnHealthUnchangedCallback();
         if (onHealthUnchangedCallback != null) {
            Runnable task2 = onHealthUnchangedCallback;
            if (secondaryCount >= 25 || CooldownTimer.hasElapsedWithDefaults(altCooldownTimer, false, 1, null)) {
               secondaryActive = true;
               task2.run();
            }
         }
      }
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf883e0} ({@code Java_zip_nebula_client_IIIlIIlIIIlIIllIlIllIIlIIIIlllIIlIlIlIllIIllIIlIlIIlIIIIIIIIllll__00024obliqa})
    * Original Class: {@code zip/nebula/client/IIIlIIlIIIlIIllIlIllIIlIIIIlllIIlIlIlIllIIllIIlIlIIlIIIIIIIIllll}
    * @jniSymbol {@code lllIlIlIIIIIllIllllIIIIIIlIllIlllIlIllIIlIlIllIllIlIlIllIlllIIlI}
    */
   public native void executeFireVeilCycle(CombatTarget combatTarget, FireVeilController.CombatSettings combatSettings);

   @Subscribe
   private void onReceive(ChatEvent.Receive receive) {
      if (this.isRunning()) {
         String text = receive.getMessage().getString();
         if (!text.contains(":")
            && text.contains("is currently Hunting this monster")) {
            NebulaChatLogger.logText("CombatModule", "Target is being hunted by another player, skipping");
            if (entry != null) {
               Runnable failCallback = entry.getFailCallback();
               if (failCallback != null) {
                  failCallback.run();
               }
            }

            this.stopTask();
         }
      }
   }

   public static final Unit resolveCombatFireveil(int idx) {
      InputController.INSTANCE.rightClick();
      HotbarSlotStack.INSTANCE.processCount(idx, "combat-fireveil");
      secondaryCooldownTimer.reset();
      return Unit.INSTANCE;
   }

   public static final boolean canHandleEntity(Entity entity) {
      return entity instanceof ArmorStand && JumpTrajectorySimulator.INSTANCE.hasArmorStand((ArmorStand)entity);
   }

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (count < Integer.MAX_VALUE) {
         int idx = count++;
      }

      if (this.isRunning()) {
         if (entry == null) {
            this.stopTask();
         } else {
            FireVeilController.CombatSettings combatSettings = entry;
            if (this.shouldFBSecondary()) {
               Runnable onKillCallback = combatSettings.getOnKillCallback();
               if (onKillCallback != null) {
                  onKillCallback.run();
               }

               this.stopTask();
            } else if (JumpTrajectorySimulator.INSTANCE.isTargetEntity(fB.getTargetEntity())) {
               NebulaChatLogger.logText("CombatModule", "Target is falling into the void, skipping");
               Runnable failCallback = combatSettings.getFailCallback();
               if (failCallback != null) {
                  failCallback.run();
               }

               this.stopTask();
            } else {
               this.updateEntry(combatSettings);
               if (this.isRunning()) {
                  if (!PathfindingEngine.INSTANCE.shouldPathfindingEngineActive() && !RotationController.INSTANCE.isStateSecondary()) {
                     altActive = false;
                     combatSettings.getWeapon().beginEngagement(fB, combatSettings);
                     if (!altActive) {
                        this.updateSecondaryEntry();
                     }
                  }
               }
            }
         }
      }
   }

   private boolean shouldFBSecondary() {
      LivingEntity targetEntity = fB.getTargetEntity();
      return !targetEntity.isAlive();
   }

   private void updateFB(FireVeilController.CombatSettings combatSettings) {
      if (fB != null) {
         LivingEntity targetEntity = fB.getTargetEntity();
         if (targetEntity != null) {
            LivingEntity livingEntity = targetEntity;
            targetEntity = !MobHeadTextureUtil.matchesEntityPrimaryAlt(livingEntity) ? livingEntity : null;
            if (targetEntity != null) {
               LivingEntity livingEntity2 = targetEntity;
               float health = livingEntity2.getHealth();
               Float amount = factor;
               if (amount != null && Intrinsics.areEqual(health, amount)) {
                  if (secondaryCount == 0) {
                     altCooldownTimer.reset();
                  }

                  int idx = secondaryCount++;
                  return;
               }

               this.updateFactor(health);
               return;
            }
         }
      }
   }

   public static final class CombatSettings {
      public final CombatStrategy weapon;
      public final boolean oneTap;
      public final boolean useAotvAbility;
      public final boolean useFireVeil;
      public final boolean fireVeilOnlyNear;
      public final boolean noWalking;
      public final boolean forceSneaking;
      public final RotationSettings rotationSettings;
      public final PathfindingEngine.Settings pathfindingSettings;
      public final List blacklistedAreas;
      public final Runnable onHitCallback;
      public final Runnable onKillCallback;
      public final Runnable failCallback;
      public final Runnable pathFailCallback;
      public final Runnable onHealthUnchangedCallback;
      public final Function0 nextTarget;
      public final Function0 alsoFought;

      public static AimSettings invokeWithDefaults(FireVeilController.CombatSettings combatSettings, double doubleVal, int idx, Object obj) {
         if ((idx & 1) != 0) {
            doubleVal = 1.0;
         }

         return combatSettings.resolveRotationSettings(doubleVal);
      }

      public final Runnable getOnHealthUnchangedCallback() {
         return this.onHealthUnchangedCallback;
      }

      public static FireVeilController.CombatSettings copyWithDefaults(
         FireVeilController.CombatSettings combatSettings,
         CombatStrategy combatStrategy,
         boolean flag,
         boolean flag2,
         boolean flag3,
         boolean flag4,
         boolean flag5,
         boolean flag6,
         RotationSettings rotationSettings2,
         PathfindingEngine.Settings settings,
         List list,
         Runnable task2,
         Runnable task3,
         Runnable task4,
         Runnable task5,
         Runnable task6,
         Function0 action,
         Function0 action2,
         int idx,
         Object obj
      ) {
         if ((idx & 1) != 0) {
            combatStrategy = combatSettings.weapon;
         }

         if ((idx & 2) != 0) {
            flag = combatSettings.oneTap;
         }

         if ((idx & 4) != 0) {
            flag2 = combatSettings.useAotvAbility;
         }

         if ((idx & 8) != 0) {
            flag3 = combatSettings.useFireVeil;
         }

         if ((idx & 16) != 0) {
            flag4 = combatSettings.fireVeilOnlyNear;
         }

         if ((idx & 32) != 0) {
            flag5 = combatSettings.noWalking;
         }

         if ((idx & 64) != 0) {
            flag6 = combatSettings.forceSneaking;
         }

         if ((idx & 128) != 0) {
            rotationSettings2 = combatSettings.rotationSettings;
         }

         if ((idx & 256) != 0) {
            settings = combatSettings.pathfindingSettings;
         }

         if ((idx & 512) != 0) {
            list = combatSettings.blacklistedAreas;
         }

         if ((idx & 1024) != 0) {
            task2 = combatSettings.onHitCallback;
         }

         if ((idx & 2048) != 0) {
            task3 = combatSettings.onKillCallback;
         }

         if ((idx & 4096) != 0) {
            task4 = combatSettings.failCallback;
         }

         if ((idx & 8192) != 0) {
            task5 = combatSettings.pathFailCallback;
         }

         if ((idx & 16384) != 0) {
            task6 = combatSettings.onHealthUnchangedCallback;
         }

         if ((idx & 32768) != 0) {
            action = combatSettings.nextTarget;
         }

         if ((idx & 65536) != 0) {
            action2 = combatSettings.alsoFought;
         }

         return combatSettings.resolveEntry(combatStrategy, flag, flag2, flag3, flag4, flag5, flag6, rotationSettings2, settings, list, task2, task3, task4, task5, task6, action, action2);
      }

      public final boolean isUseAotvAbility() {
         return this.useAotvAbility;
      }

      public final Runnable getOnHitCallback() {
         return this.onHitCallback;
      }

      public final boolean isForceSneaking() {
         return this.forceSneaking;
      }

      public final boolean isOneTap() {
         return this.oneTap;
      }

      public final boolean isNoWalking() {
         return this.noWalking;
      }

      public final Runnable getOnKillCallback() {
         return this.onKillCallback;
      }

      public final FireVeilController.CombatSettings resolveEntry(
         CombatStrategy combatStrategy,
         boolean flag,
         boolean flag2,
         boolean flag3,
         boolean flag4,
         boolean flag5,
         boolean flag6,
         RotationSettings rotationSettings2,
         PathfindingEngine.Settings settings,
         List list,
         Runnable task2,
         Runnable task3,
         Runnable task4,
         Runnable task5,
         Runnable task6,
         Function0 action,
         Function0 action2
      ) {
         return new FireVeilController.CombatSettings(combatStrategy, flag, flag2, flag3, flag4, flag5, flag6, rotationSettings2, settings, list, task2, task3, task4, task5, task6, action, action2);
      }

      public final Runnable getFailCallback() {
         return this.failCallback;
      }

      public final RotationSettings getRotationSettings() {
         return this.rotationSettings;
      }

      public final List getBlacklistedAreas() {
         return this.blacklistedAreas;
      }

      public final boolean isFireVeilOnlyNear() {
         return this.fireVeilOnlyNear;
      }

      public final AimSettings resolveRotationSettings(double doubleVal) {
         return new AimSettings(this.rotationSettings.getDurationModifier() * doubleVal);
      }

      public CombatSettings(
         CombatStrategy weapon2,
         boolean oneTap2,
         boolean useAotvAbility2,
         boolean useFireVeil2,
         boolean fireVeilOnlyNear2,
         boolean noWalking2,
         boolean forceSneaking2,
         RotationSettings rotationSettings2,
         PathfindingEngine.Settings pathfindingSettings2,
         List blacklistedAreas2,
         Runnable onHitCallback2,
         Runnable onKillCallback2,
         Runnable failCallback2,
         Runnable pathFailCallback2,
         Runnable onHealthUnchangedCallback2,
         Function0 nextTarget2,
         Function0 alsoFought2
      ) {
         this.weapon = weapon2;
         this.oneTap = oneTap2;
         this.useAotvAbility = useAotvAbility2;
         this.useFireVeil = useFireVeil2;
         this.fireVeilOnlyNear = fireVeilOnlyNear2;
         this.noWalking = noWalking2;
         this.forceSneaking = forceSneaking2;
         this.rotationSettings = rotationSettings2;
         this.pathfindingSettings = pathfindingSettings2;
         this.blacklistedAreas = blacklistedAreas2;
         this.onHitCallback = onHitCallback2;
         this.onKillCallback = onKillCallback2;
         this.failCallback = failCallback2;
         this.pathFailCallback = pathFailCallback2;
         this.onHealthUnchangedCallback = onHealthUnchangedCallback2;
         this.nextTarget = nextTarget2;
         this.alsoFought = alsoFought2;
      }

      public CombatSettings(
         CombatStrategy combatStrategy,
         boolean flag,
         boolean flag2,
         boolean flag3,
         boolean flag4,
         boolean flag5,
         boolean flag6,
         RotationSettings rotationSettings2,
         PathfindingEngine.Settings settings,
         List list,
         Runnable task2,
         Runnable task3,
         Runnable task4,
         Runnable task5,
         Runnable task6,
         Function0 action,
         Function0 action2,
         int idx,
         DefaultConstructorMarker defaultMarker
      ) {
         if ((idx & 2) != 0) {
            flag = false;
         }

         if ((idx & 4) != 0) {
            flag2 = false;
         }

         if ((idx & 8) != 0) {
            flag3 = false;
         }

         if ((idx & 16) != 0) {
            flag4 = false;
         }

         if ((idx & 32) != 0) {
            flag5 = false;
         }

         if ((idx & 64) != 0) {
            flag6 = false;
         }

         if ((idx & 128) != 0) {
            rotationSettings2 = new RotationSettings(0.0, false, false, null, null, null, null, 127, null);
         }

         if ((idx & 256) != 0) {
            settings = new PathfindingEngine.Settings(null, null, null, 0.0, null, null, 0.0, false, 0L, null, null, null, null, null, null, null, false, 131071, null);
         }

         if ((idx & 512) != 0) {
            list = CollectionsKt.emptyList();
         }

         if ((idx & 1024) != 0) {
            task2 = null;
         }

         if ((idx & 2048) != 0) {
            task3 = null;
         }

         if ((idx & 4096) != 0) {
            task4 = null;
         }

         if ((idx & 8192) != 0) {
            task5 = null;
         }

         if ((idx & 16384) != 0) {
            task6 = null;
         }

         if ((idx & 32768) != 0) {
            action = null;
         }

         if ((idx & 65536) != 0) {
            action2 = null;
         }

         this(combatStrategy, flag, flag2, flag3, flag4, flag5, flag6, rotationSettings2, settings, list, task2, task3, task4, task5, task6, action, action2);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof FireVeilController.CombatSettings)) {
            return false;
         } else {
            FireVeilController.CombatSettings combatSettings = (FireVeilController.CombatSettings)other;
            if (!Objects.equals(this.weapon, combatSettings.weapon)) {
               return false;
            } else if (this.oneTap != combatSettings.oneTap) {
               return false;
            } else if (this.useAotvAbility != combatSettings.useAotvAbility) {
               return false;
            } else if (this.useFireVeil != combatSettings.useFireVeil) {
               return false;
            } else if (this.fireVeilOnlyNear != combatSettings.fireVeilOnlyNear) {
               return false;
            } else if (this.noWalking != combatSettings.noWalking) {
               return false;
            } else if (this.forceSneaking != combatSettings.forceSneaking) {
               return false;
            } else if (!Objects.equals(this.rotationSettings, combatSettings.rotationSettings)) {
               return false;
            } else if (!Objects.equals(this.pathfindingSettings, combatSettings.pathfindingSettings)) {
               return false;
            } else if (!Objects.equals(this.blacklistedAreas, combatSettings.blacklistedAreas)) {
               return false;
            } else if (!Objects.equals(this.onHitCallback, combatSettings.onHitCallback)) {
               return false;
            } else if (!Objects.equals(this.onKillCallback, combatSettings.onKillCallback)) {
               return false;
            } else if (!Objects.equals(this.failCallback, combatSettings.failCallback)) {
               return false;
            } else if (!Objects.equals(this.pathFailCallback, combatSettings.pathFailCallback)) {
               return false;
            } else if (!Objects.equals(this.onHealthUnchangedCallback, combatSettings.onHealthUnchangedCallback)) {
               return false;
            } else {
               return (Objects.equals(this.nextTarget, combatSettings.nextTarget)) && (Objects.equals(this.alsoFought, combatSettings.alsoFought));
            }
         }
      }

      @Override
      public String toString() {
         Function0 alsoFought2 = this.alsoFought;
         Function0 nextTarget2 = this.nextTarget;
         Runnable onHealthUnchangedCallback2 = this.onHealthUnchangedCallback;
         Runnable pathFailCallback2 = this.pathFailCallback;
         Runnable failCallback2 = this.failCallback;
         Runnable onKillCallback2 = this.onKillCallback;
         Runnable onHitCallback2 = this.onHitCallback;
         List blacklistedAreas2 = this.blacklistedAreas;
         PathfindingEngine.Settings pathfindingSettings2 = this.pathfindingSettings;
         RotationSettings rotationSettings2 = this.rotationSettings;
         boolean forceSneaking2 = this.forceSneaking;
         boolean noWalking2 = this.noWalking;
         boolean fireVeilOnlyNear2 = this.fireVeilOnlyNear;
         boolean useFireVeil2 = this.useFireVeil;
         boolean useAotvAbility2 = this.useAotvAbility;
         boolean oneTap2 = this.oneTap;
         CombatStrategy weapon2 = this.weapon;
         return "CombatSettings(weapon="
            + weapon2
            + ", oneTap="
            + oneTap2
            + ", useAotvAbility="
            + useAotvAbility2
            + ", useFireVeil="
            + useFireVeil2
            + ", fireVeilOnlyNearTarget="
            + fireVeilOnlyNear2
            + ", noWalking="
            + noWalking2
            + ", forceSneaking="
            + forceSneaking2
            + ", rotationSettings="
            + rotationSettings2
            + ", pathfindingSettings="
            + pathfindingSettings2
            + ", blacklistedAreas="
            + blacklistedAreas2
            + ", onHitCallback="
            + onHitCallback2
            + ", onKillCallback="
            + onKillCallback2
            + ", failCallback="
            + failCallback2
            + ", pathFailCallback="
            + pathFailCallback2
            + ", onHealthUnchangedCallback="
            + onHealthUnchangedCallback2
            + ", nextTarget="
            + nextTarget2
            + ", alsoFought="
            + alsoFought2
            + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.weapon.hashCode();
         idx = idx * 31 + Boolean.hashCode(this.oneTap);
         idx = idx * 31 + Boolean.hashCode(this.useAotvAbility);
         idx = idx * 31 + Boolean.hashCode(this.useFireVeil);
         idx = idx * 31 + Boolean.hashCode(this.fireVeilOnlyNear);
         idx = idx * 31 + Boolean.hashCode(this.noWalking);
         idx = idx * 31 + Boolean.hashCode(this.forceSneaking);
         idx = idx * 31 + this.rotationSettings.hashCode();
         idx = idx * 31 + this.pathfindingSettings.hashCode();
         idx = idx * 31 + this.blacklistedAreas.hashCode();
         idx = idx * 31 + (this.onHitCallback == null ? 0 : this.onHitCallback.hashCode());
         idx = idx * 31 + (this.onKillCallback == null ? 0 : this.onKillCallback.hashCode());
         idx = idx * 31 + (this.failCallback == null ? 0 : this.failCallback.hashCode());
         idx = idx * 31 + (this.pathFailCallback == null ? 0 : this.pathFailCallback.hashCode());
         idx = idx * 31 + (this.onHealthUnchangedCallback == null ? 0 : this.onHealthUnchangedCallback.hashCode());
         idx = idx * 31 + (this.nextTarget == null ? 0 : this.nextTarget.hashCode());
         return idx * 31 + (this.alsoFought == null ? 0 : this.alsoFought.hashCode());
      }

      public final Function0 getNextTarget() {
         return this.nextTarget;
      }

      public final Runnable getPathFailCallback() {
         return this.pathFailCallback;
      }

      public final Function0 getAlsoFought() {
         return this.alsoFought;
      }

      public final PathfindingEngine.Settings getPathfindingSettings() {
         return this.pathfindingSettings;
      }

      public final boolean isUseFireVeil() {
         return this.useFireVeil;
      }

      public final CombatStrategy getWeapon() {
         return this.weapon;
      }
   
      public CombatSettings(CombatStrategy combatStrategy, boolean flag, RotationSettings rotationSettings2, java.util.List list, Runnable task2) {
         this(combatStrategy, false, false, false, false, flag, false, rotationSettings2, (PathfindingEngine.Settings) null, list, (Runnable) null, (Runnable) null, task2, (Runnable) null, (Runnable) null, (kotlin.jvm.functions.Function0) null, (kotlin.jvm.functions.Function0) null, 126302, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public CombatSettings(CombatStrategy combatStrategy, RotationSettings rotationSettings2, PathfindingEngine.Settings settings, java.util.List list, Runnable task2, Runnable task3, Runnable task4) {
         this(combatStrategy, false, false, false, false, false, false, rotationSettings2, settings, list, task2, (Runnable) null, task3, task4, (Runnable) null, (kotlin.jvm.functions.Function0) null, (kotlin.jvm.functions.Function0) null, 116862, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public CombatSettings(CombatStrategy combatStrategy, boolean flag, RotationSettings rotationSettings2, PathfindingEngine.Settings settings, java.util.List list, Runnable task2, Runnable task3, Runnable task4, Runnable task5) {
         this(combatStrategy, false, false, false, false, flag, false, rotationSettings2, settings, list, task2, task3, task4, task5, (Runnable) null, (kotlin.jvm.functions.Function0) null, (kotlin.jvm.functions.Function0) null, 114782, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public CombatSettings(CombatStrategy combatStrategy, boolean flag, RotationSettings rotationSettings2, java.util.List list, Runnable task2, Runnable task3) {
         this(combatStrategy, false, false, false, false, flag, false, rotationSettings2, (PathfindingEngine.Settings) null, list, (Runnable) null, task2, (Runnable) null, (Runnable) null, task3, (kotlin.jvm.functions.Function0) null, (kotlin.jvm.functions.Function0) null, 111966, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public CombatSettings(CombatStrategy combatStrategy, boolean flag, boolean flag2, RotationSettings rotationSettings2) {
         this(combatStrategy, flag, flag2, false, false, false, false, rotationSettings2, (PathfindingEngine.Settings) null, (java.util.List) null, (Runnable) null, (Runnable) null, (Runnable) null, (Runnable) null, (Runnable) null, (kotlin.jvm.functions.Function0) null, (kotlin.jvm.functions.Function0) null, 130936, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public CombatSettings(CombatStrategy combatStrategy, RotationSettings rotationSettings2, Runnable task2) {
         this(combatStrategy, false, false, false, false, false, false, rotationSettings2, (PathfindingEngine.Settings) null, (java.util.List) null, (Runnable) null, (Runnable) null, task2, (Runnable) null, (Runnable) null, (kotlin.jvm.functions.Function0) null, (kotlin.jvm.functions.Function0) null, 126846, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public CombatSettings(CombatStrategy combatStrategy, boolean flag, RotationSettings rotationSettings2, PathfindingEngine.Settings settings, java.util.List list, Runnable task2, Runnable task3, Runnable task4) {
         this(combatStrategy, false, false, false, false, flag, false, rotationSettings2, settings, list, task2, (Runnable) null, task3, (Runnable) null, task4, (kotlin.jvm.functions.Function0) null, (kotlin.jvm.functions.Function0) null, 108638, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public CombatSettings(CombatStrategy combatStrategy, RotationSettings rotationSettings2, Runnable task2, Runnable task3, Runnable task4) {
         this(combatStrategy, false, false, false, false, false, false, rotationSettings2, (PathfindingEngine.Settings) null, (java.util.List) null, (Runnable) null, task2, task3, task4, (Runnable) null, (kotlin.jvm.functions.Function0) null, (kotlin.jvm.functions.Function0) null, 116606, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public CombatSettings(CombatStrategy combatStrategy, boolean flag, RotationSettings rotationSettings2, Runnable task2, Runnable task3, Runnable task4, Runnable task5) {
         this(combatStrategy, false, false, false, false, false, flag, rotationSettings2, (PathfindingEngine.Settings) null, (java.util.List) null, (Runnable) null, task2, task3, task4, task5, (kotlin.jvm.functions.Function0) null, (kotlin.jvm.functions.Function0) null, 100158, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public CombatSettings(CombatStrategy combatStrategy, RotationSettings rotationSettings2, java.util.List list, Runnable task2, Runnable task3) {
         this(combatStrategy, false, false, false, false, false, false, rotationSettings2, (PathfindingEngine.Settings) null, list, task2, (Runnable) null, (Runnable) null, task3, (Runnable) null, (kotlin.jvm.functions.Function0) null, (kotlin.jvm.functions.Function0) null, 121214, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public CombatSettings(CombatStrategy combatStrategy, RotationSettings rotationSettings2, java.util.List list, Runnable task2) {
         this(combatStrategy, false, false, false, false, false, false, rotationSettings2, (PathfindingEngine.Settings) null, list, (Runnable) null, (Runnable) null, (Runnable) null, task2, (Runnable) null, (kotlin.jvm.functions.Function0) null, (kotlin.jvm.functions.Function0) null, 122238, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public CombatSettings(CombatStrategy combatStrategy, RotationSettings rotationSettings2, PathfindingEngine.Settings settings, Runnable task2, Runnable task3, Runnable task4) {
         this(combatStrategy, false, false, false, false, false, false, rotationSettings2, settings, (java.util.List) null, (Runnable) null, task2, task3, task4, (Runnable) null, (kotlin.jvm.functions.Function0) null, (kotlin.jvm.functions.Function0) null, 116350, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public CombatSettings(CombatStrategy combatStrategy, boolean flag, Runnable task2, Runnable task3) {
         this(combatStrategy, false, false, false, false, flag, false, (RotationSettings) null, (PathfindingEngine.Settings) null, (java.util.List) null, task2, task3, (Runnable) null, (Runnable) null, (Runnable) null, (kotlin.jvm.functions.Function0) null, (kotlin.jvm.functions.Function0) null, 127966, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public CombatSettings(CombatStrategy combatStrategy, boolean flag, boolean flag2, boolean flag3, boolean flag4, RotationSettings rotationSettings2, java.util.List list, Runnable task2, Runnable task3, Runnable task4, Runnable task5) {
         this(combatStrategy, flag, flag2, flag3, flag4, false, false, rotationSettings2, (PathfindingEngine.Settings) null, list, task2, task3, task4, task5, (Runnable) null, (kotlin.jvm.functions.Function0) null, (kotlin.jvm.functions.Function0) null, 115040, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public CombatSettings(CombatStrategy combatStrategy, Runnable task2) {
         this(combatStrategy, false, false, false, false, false, false, (RotationSettings) null, (PathfindingEngine.Settings) null, (java.util.List) null, (Runnable) null, (Runnable) null, (Runnable) null, task2, (Runnable) null, (kotlin.jvm.functions.Function0) null, (kotlin.jvm.functions.Function0) null, 122878, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public CombatSettings(CombatStrategy combatStrategy, Runnable task2, Runnable task3, Runnable task4) {
         this(combatStrategy, false, false, false, false, false, false, (RotationSettings) null, (PathfindingEngine.Settings) null, (java.util.List) null, (Runnable) null, task2, task3, task4, (Runnable) null, (kotlin.jvm.functions.Function0) null, (kotlin.jvm.functions.Function0) null, 116734, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public CombatSettings(CombatStrategy combatStrategy, boolean flag, RotationSettings rotationSettings2, Runnable task2) {
         this(combatStrategy, false, false, false, false, flag, false, rotationSettings2, (PathfindingEngine.Settings) null, (java.util.List) null, (Runnable) null, (Runnable) null, task2, (Runnable) null, (Runnable) null, (kotlin.jvm.functions.Function0) null, (kotlin.jvm.functions.Function0) null, 126814, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public CombatSettings(CombatStrategy combatStrategy, RotationSettings rotationSettings2, Runnable task2, Runnable task3) {
         this(combatStrategy, false, false, false, false, false, false, rotationSettings2, (PathfindingEngine.Settings) null, (java.util.List) null, (Runnable) null, (Runnable) null, task2, task3, (Runnable) null, (kotlin.jvm.functions.Function0) null, (kotlin.jvm.functions.Function0) null, 118654, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public CombatSettings(CombatStrategy combatStrategy, PathfindingEngine.Settings settings, Runnable task2, Runnable task3) {
         this(combatStrategy, false, false, false, false, false, false, (RotationSettings) null, settings, (java.util.List) null, (Runnable) null, (Runnable) null, task2, task3, (Runnable) null, (kotlin.jvm.functions.Function0) null, (kotlin.jvm.functions.Function0) null, 118526, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public CombatSettings(CombatStrategy combatStrategy, boolean flag, boolean flag2, boolean flag3, boolean flag4, boolean flag5, RotationSettings rotationSettings2, PathfindingEngine.Settings settings, java.util.List list, Runnable task2, Runnable task3, Runnable task4, Runnable task5, kotlin.jvm.functions.Function0 action, kotlin.jvm.functions.Function0 action2) {
         this(combatStrategy, flag, flag2, flag3, flag4, false, flag5, rotationSettings2, settings, list, task2, task3, task4, task5, (Runnable) null, action, action2, 16416, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public CombatSettings(CombatStrategy combatStrategy, boolean flag, boolean flag2, RotationSettings rotationSettings2, PathfindingEngine.Settings settings, java.util.List list, Runnable task2, Runnable task3, Runnable task4, Runnable task5) {
         this(combatStrategy, flag, flag2, false, false, false, false, rotationSettings2, settings, list, task2, task3, task4, task5, (Runnable) null, (kotlin.jvm.functions.Function0) null, (kotlin.jvm.functions.Function0) null, 114808, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public CombatSettings(CombatStrategy combatStrategy, PathfindingEngine.Settings settings, Runnable task2) {
         this(combatStrategy, false, false, false, false, false, false, (RotationSettings) null, settings, (java.util.List) null, (Runnable) null, (Runnable) null, task2, (Runnable) null, (Runnable) null, (kotlin.jvm.functions.Function0) null, (kotlin.jvm.functions.Function0) null, 126718, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public CombatSettings(CombatStrategy combatStrategy, boolean flag, boolean flag2, boolean flag3, RotationSettings rotationSettings2, Runnable task2) {
         this(combatStrategy, false, false, flag, flag2, flag3, false, rotationSettings2, (PathfindingEngine.Settings) null, (java.util.List) null, (Runnable) null, (Runnable) null, task2, (Runnable) null, (Runnable) null, (kotlin.jvm.functions.Function0) null, (kotlin.jvm.functions.Function0) null, 126790, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public CombatSettings(CombatStrategy combatStrategy, boolean flag, boolean flag2, boolean flag3, boolean flag4, RotationSettings rotationSettings2, java.util.List list, Runnable task2, Runnable task3) {
         this(combatStrategy, flag, false, flag2, false, flag3, flag4, rotationSettings2, (PathfindingEngine.Settings) null, list, (Runnable) null, task2, task3, (Runnable) null, (Runnable) null, (kotlin.jvm.functions.Function0) null, (kotlin.jvm.functions.Function0) null, 124180, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public CombatSettings(CombatStrategy combatStrategy, boolean flag, boolean flag2, boolean flag3, RotationSettings rotationSettings2, PathfindingEngine.Settings settings, java.util.List list, Runnable task2, Runnable task3) {
         this(combatStrategy, flag, false, flag2, false, false, flag3, rotationSettings2, settings, list, (Runnable) null, task2, task3, (Runnable) null, (Runnable) null, (kotlin.jvm.functions.Function0) null, (kotlin.jvm.functions.Function0) null, 123956, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public CombatSettings(CombatStrategy combatStrategy, boolean flag, RotationSettings rotationSettings2) {
         this(combatStrategy, flag, false, false, false, false, false, rotationSettings2, (PathfindingEngine.Settings) null, (java.util.List) null, (Runnable) null, (Runnable) null, (Runnable) null, (Runnable) null, (Runnable) null, (kotlin.jvm.functions.Function0) null, (kotlin.jvm.functions.Function0) null, 130940, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public CombatSettings(CombatStrategy combatStrategy, RotationSettings rotationSettings2, PathfindingEngine.Settings settings, java.util.List list) {
         this(combatStrategy, false, false, false, false, false, false, rotationSettings2, settings, list, (Runnable) null, (Runnable) null, (Runnable) null, (Runnable) null, (Runnable) null, (kotlin.jvm.functions.Function0) null, (kotlin.jvm.functions.Function0) null, 130174, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public CombatSettings(CombatStrategy combatStrategy, boolean flag, boolean flag2, boolean flag3, boolean flag4, RotationSettings rotationSettings2) {
         this(combatStrategy, flag, false, flag2, flag3, flag4, false, rotationSettings2, (PathfindingEngine.Settings) null, (java.util.List) null, (Runnable) null, (Runnable) null, (Runnable) null, (Runnable) null, (Runnable) null, (kotlin.jvm.functions.Function0) null, (kotlin.jvm.functions.Function0) null, 130884, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public CombatSettings(CombatStrategy combatStrategy, boolean flag, boolean flag2, boolean flag3, boolean flag4, RotationSettings rotationSettings2, PathfindingEngine.Settings settings, Runnable task2) {
         this(combatStrategy, false, false, flag, flag2, flag3, flag4, rotationSettings2, settings, (java.util.List) null, (Runnable) null, (Runnable) null, task2, (Runnable) null, (Runnable) null, (kotlin.jvm.functions.Function0) null, (kotlin.jvm.functions.Function0) null, 126470, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}
}
