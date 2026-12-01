package zip.nebula.client.feature.combat.crimson;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Arrays;
import java.util.Objects;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.api.TaskStepResult;
import zip.nebula.client.skyblock.npc.SimpleNpcTarget;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.PlayerLocationFormatter;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.EntityAim;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.text.StateLogger;
import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.combat.core.NpcDialogueWaiter;
public final class CrimsonNpcClickTask {
   public final String text;
   public final SimpleNpcTarget npcTarget;
   public final CooldownTimer cooldownTimer;
   public final CooldownTimer primaryCooldownTimer;
   public final StateLogger actionLog;
   public RotationHandle rotationHandle;
   public boolean enabled;
   public boolean primaryEnabled;
   public static final long TIMEOUT_DURATION = DurationKt.toDuration(4, DurationUnit.SECONDS);
   public static final long PRIMARY_TIMEOUT_DURATION = DurationKt.toDuration(60, DurationUnit.SECONDS);

   public CrimsonNpcClickTask(String text2, BlockPos pos) {
      this.text = text2;
      this.npcTarget = new SimpleNpcTarget(this.text, pos);
      this.cooldownTimer = new CooldownTimer(TIMEOUT_DURATION);
      this.primaryCooldownTimer = new CooldownTimer(PRIMARY_TIMEOUT_DURATION);
      this.actionLog = new StateLogger("Faction Click");
   }

   public CrimsonNpcClickTask(CrimsonFetchNpc crimsonFetchNpc) {
      this(crimsonFetchNpc.getLabel(), crimsonFetchNpc.getBlockPos());
   }

   public final void applyEnabled(boolean primaryEnabled2) {
      this.resetState();
      this.primaryEnabled = primaryEnabled2;
      this.enabled = false;
      this.cooldownTimer.reset();
      this.primaryCooldownTimer.reset();
      this.actionLog.reset();
      String str = primaryEnabled2 ? "right" : "left";
      String text2 = this.text;
      String noPlayer = PlayerLocationFormatter.INSTANCE.getNoPlayer();
      boolean hasDialogueWaiter = NpcDialogueWaiter.INSTANCE.hasDialogueWaiter();
      String text3 = noPlayer;
      String text4 = text2;
      String text5 = str;
      NebulaChatLogger.logText("Faction Click", "A " + text5 + " click on " + text4 + " from " + text3 + ", NPCs talking " + hasDialogueWaiter);
   }

   public static void invokeWithDefaults(CrimsonNpcClickTask crimsonNpcClickTask, boolean flag, int idx, Object obj) {
      if ((idx & 1) != 0) {
         flag = false;
      }

      crimsonNpcClickTask.applyEnabled(flag);
   }

   public final LivingEntity getTargetEntity() {
      return this.npcTarget.findNearbyNpcEntity(6.0);
   }

   public final TaskStepResult getState() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player == null) {
         return TaskStepResult.Running.INSTANCE;
      } else {
         LocalPlayer player2 = player;
         if (NpcDialogueWaiter.INSTANCE.hasDialogueWaiter() && !CooldownTimer.hasElapsedWithDefaults(this.primaryCooldownTimer, false, 1, null)) {
            this.actionLog.log("Waiting for the NPCs to be quiet before clicking " + this.text);
            this.cooldownTimer.reset();
            return TaskStepResult.Running.INSTANCE;
         } else if (!this.enabled && !CooldownTimer.hasElapsedWithDefaults(this.cooldownTimer, false, 1, null)) {
            LivingEntity targetEntity = this.getTargetEntity();
            if (targetEntity == null) {
               this.actionLog.log(this.text + " isn't within 6.0 blocks");
               return TaskStepResult.Running.INSTANCE;
            } else {
               LivingEntity livingEntity = targetEntity;
               RotationHandle rotationHandle2 = this.rotationHandle;
               if (this.rotationHandle == null) {
                  RotationHandle rotationHandle3 = RotationController.invokeWithDefaults(
                     RotationController.INSTANCE,
                     new EntityAim(livingEntity, player2.entityInteractionRange()),
                     new AimSettings(true, ((Runnable) () -> CrimsonNpcClickTask.processCrimsonNpcClickTask(this))),
                     false,
                     4,
                     null
                  );
                  this.rotationHandle = rotationHandle3;
                  rotationHandle2 = rotationHandle3;
               }

               RotationHandle rotationHandle4 = rotationHandle2;
               if (this.primaryEnabled) {
                  if (!(MinecraftAccessor.getInstance().hitResult instanceof EntityHitResult)) {
                     StateLogger actionLog2 = this.actionLog;
                     String text2 = this.text;
                     Vec3 vec = livingEntity.position();
                     HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
                     HitResult.Type type = hitResult != null ? hitResult.getType() : null;
                     Vec3 vec2 = vec;
                     String str = text2;
                     actionLog2.log("Turning to " + str + " at " + vec2 + ", the crosshair is on " + type);
                     return TaskStepResult.Running.INSTANCE;
                  }

                  InputController.INSTANCE.rightClick();
               } else {
                  if (!rotationHandle4.isState() && !this.isTargetEntity(livingEntity)) {
                     this.actionLog.log("Turning to " + this.text + " at " + livingEntity.position());
                     return TaskStepResult.Running.INSTANCE;
                  }

                  InputController.INSTANCE.leftClick();
               }

               String text5;
               Object entityHitResult;
               label119: {
                  text5 = this.primaryEnabled ? "Right" : "Left";
                  HitResult hitResult2 = MinecraftAccessor.getInstance().hitResult;
                  entityHitResult = hitResult2 instanceof EntityHitResult ? hitResult2 : null;
                  if (hitResult2 instanceof EntityHitResult) {
                     Entity entity = ((EntityHitResult) entityHitResult).getEntity();
                     if (entity != null) {
                        Component name = entity.getName();
                        if (name != null) {
                           entityHitResult = ((name.getString()));
                           if (entityHitResult != null) {
                              break label119;
                           }
                        }
                     }
                  }

                  HitResult hitResult3 = MinecraftAccessor.getInstance().hitResult;
                  entityHitResult = hitResult3 != null ? ((hitResult3.getType())) : null;
               }

               String text6 = "%.1f";
               Object[] objs = new Object[]{player2.position().distanceTo(livingEntity.position())};
               String formatted = String.format(text6, objs);
               String text3 = this.text;
               String text7 = KotlinStdlib.durationToString(this.cooldownTimer.getElapsedDuration());
               String text4 = player2.getMainHandItem().getHoverName().getString();
               String text8 = text7;
               String text9 = text3;
               String text10 = formatted;
               Object obj = entityHitResult;
               NebulaChatLogger.logText(
                  "Faction Click",
                  text5 + " clicked with the crosshair on " + obj + ", " + text10 + " from " + text9 + ", " + text8 + " after turning to it, holding " + text4
               );
               this.resetState();
               return TaskStepResult.Done.INSTANCE;
            }
         } else {
            Vec3 vec3;
            Object entityHitResult2;
            String text11;
            String text12;
            boolean flag;
            Boolean boolVal;
            label131: {
               HitResult hitResult4 = MinecraftAccessor.getInstance().hitResult;
               text11 = this.text;
               text12 = KotlinStdlib.durationToString(this.cooldownTimer.getElapsedDuration());
               flag = this.enabled;
               boolVal = this.rotationHandle != null ? this.rotationHandle.isState() : null;
               LivingEntity targetEntity2 = this.getTargetEntity();
               vec3 = targetEntity2 != null ? targetEntity2.position() : null;
               entityHitResult2 = hitResult4 instanceof EntityHitResult ? hitResult4 : null;
               if (hitResult4 instanceof EntityHitResult) {
                  Entity entity2 = ((EntityHitResult) entityHitResult2).getEntity();
                  if (entity2 != null) {
                     Component name2 = entity2.getName();
                     if (name2 != null) {
                        entityHitResult2 = ((name2.getString()));
                        if (entityHitResult2 != null) {
                           break label131;
                        }
                     }
                  }
               }

               entityHitResult2 = hitResult4 != null ? ((hitResult4.getType())) : null;
            }

            String noPlayer = PlayerLocationFormatter.INSTANCE.getNoPlayer();
            Object item = entityHitResult2;
            Vec3 vec4 = vec3;
            Boolean boolVal2 = boolVal;
            boolean matched = flag;
            String text13 = text12;
            String text14 = text11;
            NebulaChatLogger.logText(
               "Faction Click",
               "Couldn't click "
                  + text14
                  + " in "
                  + text13
                  + ": the aim failed "
                  + matched
                  + ", settled "
                  + boolVal2
                  + ", in sight "
                  + vec4
                  + ", crosshair on "
                  + item
                  + ", from "
                  + noPlayer
            );
            return new TaskStepResult.Failed("Couldn't click " + this.text);
         }
      }
   }

   private boolean isTargetEntity(LivingEntity livingEntity) {
      HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
      return Objects.equals(
         hitResult instanceof EntityHitResult
            ? (hitResult instanceof EntityHitResult ? (EntityHitResult)hitResult : null).getEntity()
            : null,
         livingEntity
      );
   }

   public final void resetState() {
      if (this.rotationHandle != null) {
         this.rotationHandle.processTarget();
      }

      this.rotationHandle = null;
   }

   public static final void processCrimsonNpcClickTask(CrimsonNpcClickTask crimsonNpcClickTask) {
      crimsonNpcClickTask.enabled = true;
   }

}
