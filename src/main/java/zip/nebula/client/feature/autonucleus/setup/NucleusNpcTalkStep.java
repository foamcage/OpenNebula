package zip.nebula.client.feature.autonucleus.setup;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import kotlin.Unit;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.mining.powder.PowderMacroLogger;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.npc.SimpleNpcTarget;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.PlayerInteractionUtil;
import zip.nebula.client.util.rotation.core.EntityAim;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;
import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class NucleusNpcTalkStep extends NucleusTaskStep {
   public final String text;
   public final Function0 callback;
   public final Function0 secondaryCallback;
   public final String secondaryText;
   public final NucleusItemHelper.EggKind entry;
   public final Function1 handler;
   public final CooldownTimer cooldownTimer;
   public final CooldownTimer secondaryCooldownTimer;
   public int count;
   public boolean enabled;
   public RotationHandle secondaryEntry;
   public Entity entity;
   public static final long TIMEOUT_DURATION = DurationKt.toDuration(30, DurationUnit.SECONDS);

   public NucleusNpcTalkStep(String text2, Function0 callback2, Function0 secondaryCallback2, String secondaryText2, NucleusItemHelper.EggKind entry2, Function1 handler2) {
      super("Talking to " + text2);
      this.text = text2;
      this.callback = callback2;
      this.secondaryCallback = secondaryCallback2;
      this.secondaryText = secondaryText2;
      this.entry = entry2;
      this.handler = handler2;
      this.cooldownTimer = new CooldownTimer(DurationKt.toDuration(10, DurationUnit.SECONDS));
      this.secondaryCooldownTimer = NucleusInteractionHelper.createCooldownTimerDefault(DurationKt.toDuration(1500, DurationUnit.MILLISECONDS), 0L, 2, null);
   }

   public NucleusNpcTalkStep(
      String str2, Function0 action, Function0 action2, String str3, NucleusItemHelper.EggKind eggKind, Function1 callback2, int idx, DefaultConstructorMarker defaultMarker
   ) {
      if ((idx & 8) != 0) {
         str3 = str2 + " isn't there.";
      }

      if ((idx & 16) != 0) {
         eggKind = null;
      }

      if ((idx & 32) != 0) {
         callback2 = ((kotlin.jvm.functions.Function1) str -> NucleusNpcTalkStep.resolveText((java.lang.String) str));
      }

      this(str2, action, action2, str3, eggKind, callback2);
   }

   @Override
   public void onStepStart() {
      this.cooldownTimer.reset();
      if (this.entry != null) {
         String[] strs = new String[]{this.entry.getText()};
         Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCount(strs);
         if (intVal != null) {
            int idx = intVal;
            HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, idx, "Auto Nucleus Hand", null, 4, null);
         } else {
            this.abortStepWithReset("The " + this.entry.getSecondaryText() + " isn't in your hotbar.");
         }
      }
   }

   @Override
   public void tickStep() {
      EntityHitResult entityHitResult = null;
      if ((Boolean)this.secondaryCallback.invoke()) {
         this.completeStep();
      } else if (KotlinStdlib.durationCompare(this.getElapsedDuration(), TIMEOUT_DURATION) > 0) {
         this.failStep(this.text + " didn't answer.");
      } else {
         BlockPos pos = (BlockPos)this.callback.invoke();
         if (pos == null) {
            this.failStep("Where " + this.text + " stands isn't known.");
         } else {
            BlockPos pos2 = pos;
            LivingEntity livingEntity = new SimpleNpcTarget(this.text, pos2).findNearbyNpcEntity(8.0);
            this.entity = livingEntity;
            if (livingEntity == null) {
               if (NucleusInteractionHelper.distanceToPlayerBridge(Vec3.atBottomCenterOf(pos2)) >= 8.0) {
                  this.cooldownTimer.reset();
               } else if (CooldownTimer.hasElapsedWithDefaults(this.cooldownTimer, false, 1, null)) {
                  this.failStep(this.secondaryText);
                  return;
               }

               this.updateEnabled(SpatialTargetFactory.fromBlockPos(pos2));
            } else {
               this.cooldownTimer.reset();
               LocalPlayer player = MinecraftAccessor.getPlayer();
               if (player != null) {
                  LocalPlayer player2 = player;
                  double value = player2.entityInteractionRange();
                  if (player2.getEyePosition().distanceTo(livingEntity.getBoundingBox().getCenter()) > value - 0.3) {
                     this.updateEnabled(SpatialTargetFactory.fromEntity(livingEntity));
                  } else {
                     if (this.enabled) {
                        if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                           PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                        }

                        this.enabled = false;
                     }

                     this.secondaryEntry = RotationController.invokeWithDefaults(
                        RotationController.INSTANCE, new EntityAim(livingEntity, 0.85, value), null, false, 6, null
                     );
                     Entity crosshairPickEntity = MinecraftAccessor.getInstance().crosshairPickEntity;
                     boolean flag = crosshairPickEntity != null && !Objects.equals(crosshairPickEntity, livingEntity) && ((this.secondaryEntry != null) && (this.secondaryEntry.isState()));
                     if ((Objects.equals(MinecraftAccessor.getInstance().crosshairPickEntity, livingEntity) || flag)
                        && HotbarSlotStack.INSTANCE.isState()
                        && this.secondaryCooldownTimer.hasElapsed(true)) {
                        int idx = this.count++;
                        String stepName2 = this.getStepName();
                        int count2 = this.count;
                        String str = NucleusSlotQueue.INSTANCE.resolveTextExtra(livingEntity);
                        String text2 = PowderMacroLogger.invokeWithDefaults(
                           PowderMacroLogger.INSTANCE, player2.getEyePosition().distanceTo(livingEntity.getBoundingBox().getCenter()), 0, 1, null
                        );
                        String text3 = NucleusSlotQueue.INSTANCE.resolveEmpty(player2.getMainHandItem());
                        String text4;
                        if (flag) {
                           Entity crosshairPickEntity2 = MinecraftAccessor.getInstance().crosshairPickEntity;
                           if (crosshairPickEntity2 != null) {
                              crosshairPickEntity = crosshairPickEntity2;
                              String text5 = text3;
                              String text6 = text2;
                              String text7 = str;
                              int index = count2;
                              String text8 = stepName2;
                              String text9 = NucleusSlotQueue.INSTANCE.resolveTextExtra(crosshairPickEntity);
                              stepName2 = text8;
                              count2 = index;
                              str = text7;
                              text2 = text6;
                              text3 = text5;
                              text4 = text9;
                           } else {
                              text4 = null;
                           }

                           text4 = ", past " + text4;
                        } else {
                           text4 = "";
                        }

                        String text10 = text4;
                        String text11 = text3;
                        String text12 = text2;
                        String text13 = str;
                        int index2 = count2;
                        NebulaChatLogger.logText(stepName2, "Click " + index2 + " on " + text13 + ", eye " + text12 + " from it, holding " + text11 + text10);
                        if (this.entry != null && !flag) {
                           InputController.INSTANCE.rightClick();
                        } else {
                           label116: {
                              HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
                              EntityHitResult entityHitResult2 = hitResult instanceof EntityHitResult ? (EntityHitResult)hitResult : null;
                              if (hitResult instanceof EntityHitResult) {
                                 EntityHitResult entityHitResult3 = entityHitResult2;
                                 entityHitResult = Objects.equals(entityHitResult3.getEntity(), livingEntity) ? entityHitResult3 : null;
                                 if (entityHitResult != null) {
                                    break label116;
                                 }
                              }

                              entityHitResult = new EntityHitResult(livingEntity);
                           }

                           PlayerInteractionUtil.interactEntityDefault(entityHitResult, null, 2, null);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @Override
   public String describeProgress() {
      String str = null;
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player == null) {
         return "";
      } else {
         label25: {
            LocalPlayer player2 = player;
            if (this.entity != null) {
               Entity entity2 = this.entity;
               str = NucleusSlotQueue.INSTANCE.resolveTextExtra(entity2)
                  + ", eye "
                  + PowderMacroLogger.invokeWithDefaults(PowderMacroLogger.INSTANCE, player2.getEyePosition().distanceTo(entity2.getBoundingBox().getCenter()), 0, 1, null)
                  + " from it of "
                  + PowderMacroLogger.invokeWithDefaults(PowderMacroLogger.INSTANCE, player2.entityInteractionRange(), 0, 1, null);
               if (str != null) {
                  break label25;
               }
            }

            str = "not found";
         }

         String text2 = str;
         BlockPos pos = (BlockPos)this.callback.invoke();
         String text3 = pos != null ? PowderMacroLogger.INSTANCE.resolveVarGetY(pos) : null;
         boolean enabled2 = this.enabled;
         int count2 = this.count;
         String text4 = text3;
         return "npc " + text2 + ", near " + text4 + ", clicks " + count2 + ", pathing " + enabled2;
      }
   }

   private void updateEnabled(SpatialTarget spatialTarget) {
      this.enabled = true;
      PathfindingEngine.handlePathfindingEngineAlt(
         PathfindingEngine.INSTANCE,
         spatialTarget,
         null,
         new PathfindingEngine.Settings(((kotlin.jvm.functions.Function1) str -> NucleusNpcTalkStep.resolveCouldnReach(this, (java.lang.String) str)), 2.5),
         null,
         10,
         null
      );
   }

   @Override
   public void onChatMessage(String str) {
      String text2 = (String)this.handler.invoke(str);
      if (text2 != null) {
         String text3 = text2;
         this.abortStepWithReset(text3);
      }
   }

   @Override
   public void onStepStop() {
      if (this.secondaryEntry != null) {
         this.secondaryEntry.processTarget();
      }

      this.secondaryEntry = null;
      if (this.enabled && PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      }

      this.enabled = false;
      NucleusInteractionHelper.popNucleusHandSlotBridge();
   }

   public static final String resolveText(String str) {
      return null;
   }

   public static final Unit resolveCouldnReach(NucleusNpcTalkStep nucleusNpcTalkStep, String str) {
      nucleusNpcTalkStep.failStep("Couldn't reach " + nucleusNpcTalkStep.text + ": " + str);
      return Unit.INSTANCE;
   }


   public NucleusNpcTalkStep(String str, kotlin.jvm.functions.Function0 action, kotlin.jvm.functions.Function0 action2, NucleusItemHelper.EggKind eggKind) {
      this(str, action, action2, (String) null, eggKind, (kotlin.jvm.functions.Function1) null, 40, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public NucleusNpcTalkStep(String str, kotlin.jvm.functions.Function0 action, kotlin.jvm.functions.Function0 action2, String str2) {
      this(str, action, action2, str2, (NucleusItemHelper.EggKind) null, (kotlin.jvm.functions.Function1) null, 48, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public NucleusNpcTalkStep(String str, kotlin.jvm.functions.Function0 action, kotlin.jvm.functions.Function0 action2, NucleusItemHelper.EggKind eggKind, kotlin.jvm.functions.Function1 callback2) {
      this(str, action, action2, (String) null, eggKind, callback2, 8, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public NucleusNpcTalkStep(String str, kotlin.jvm.functions.Function0 action, kotlin.jvm.functions.Function0 action2) {
      this(str, action, action2, (String) null, (NucleusItemHelper.EggKind) null, (kotlin.jvm.functions.Function1) null, 56, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
