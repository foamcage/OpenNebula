package zip.nebula.client.feature.rift.crux;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.List;
import kotlin.ranges.RangesKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.TimeMark;
import kotlin.time.TimeSource.Monotonic;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.PositionAim;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;

import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.rift.CruxMacroFeature;
public final class CruxShadowDodgePhase implements CruxMobBehavior {
   public static final CruxShadowDodgePhase INSTANCE = new CruxShadowDodgePhase();
   public static final long TIMEOUT_DURATION = DurationKt.toDuration(30, DurationUnit.SECONDS);
   public static final CruxStrafeController cruxPhaseTimer = new CruxStrafeController();
   public static int count;
   public static int primaryCount;
   public static boolean enabled;
   public static TimeMark startTimeMark;
   public static RotationHandle rotationHandle;

   @Override
   public String getStatusLabel() {
      return enabled ? "Dodging Shadow Bumps" : null;
   }

   @Override
   public boolean tickBehavior(CruxBehaviorContext cruxBehaviorContext) {
      boolean isState = this.isState(cruxBehaviorContext);
      if (isState) {
         int idx = count++;
         primaryCount = 0;
      } else {
         count = 0;
         if (enabled) {
            int index = primaryCount++;
         }
      }

      if (!enabled && count >= 3) {
         NebulaChatLogger.logText(CruxMacroFeature.INSTANCE.getMacroName(), "Shadow went underground");
         enabled = true;
         startTimeMark = KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow());
      }

      if (!enabled) {
         return false;
      } else {
         boolean flag;
         if (startTimeMark != null) {
            TimeMark timeMark = startTimeMark;
            flag = KotlinStdlib.durationCompare(KotlinStdlib.timeMarkElapsedNow(timeMark), TIMEOUT_DURATION) > 0;
         } else {
            flag = false;
         }

         boolean matched = flag;
         if (primaryCount < 10 && !matched) {
            Vec3 lastKnownPos = cruxBehaviorContext.getLastKnownPos();
            cruxPhaseTimer.handlePosition(lastKnownPos, RangesKt.rangeTo(3.0, 6.0));
            rotationHandle = RotationController.invokeWithDefaults(
               RotationController.INSTANCE,
               new PositionAim(lastKnownPos.add(0.0, 1.0, 0.0), 0.5),
               CruxMacroFeature.resolveRotationOptions(CruxMacroFeature.INSTANCE, 0.0, 1, null),
               false,
               4,
               null
            );
            return true;
         } else {
            NebulaChatLogger.logText(CruxMacroFeature.INSTANCE.getMacroName(), matched ? "Shadow phase timed out" : "Shadow surfaced");
            this.processTarget();
            return false;
         }
      }
   }

   private boolean isState(CruxBehaviorContext cruxBehaviorContext) {
      LivingEntity targetEntity = cruxBehaviorContext.getTargetEntity();
      if (!MobHeadTextureUtil.matchesEntityAlt(targetEntity)) {
         return false;
      } else {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player == null) {
            return false;
         } else {
            LocalPlayer player2 = player;
            BlockPos pos = BlockPos.containing(targetEntity.getEyePosition());
            ClientLevel level = MinecraftAccessor.getLevel();
            if (level == null) {
               return false;
            } else {
               ClientLevel level2 = level;
               boolean flag = !level2.getBlockState(pos).getCollisionShape(level2, pos).isEmpty();
               boolean matched = MobHeadTextureUtil.matchesEntityAlt(cruxBehaviorContext.getNametagEntity()) && cruxBehaviorContext.getNametagEntity().getY() < targetEntity.getY() - 1.0;
               return flag || matched || targetEntity.getEyePosition().y < player2.getY() - 0.5;
            }
         }
      }
   }

   private void processTarget() {
      cruxPhaseTimer.updateCruxStrafe();
      if (rotationHandle != null) {
         rotationHandle.processTarget();
      }

      rotationHandle = null;
      enabled = false;
      count = 0;
      primaryCount = 0;
      startTimeMark = null;
   }

   @Override
   public void resetBehavior() {
      this.processTarget();
   }












}
