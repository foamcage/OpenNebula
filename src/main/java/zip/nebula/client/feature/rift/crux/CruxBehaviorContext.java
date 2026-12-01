package zip.nebula.client.feature.rift.crux;

import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.jvm.JvmField;
import kotlin.time.TimeMark;
import kotlin.time.TimeSource.Monotonic;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.entity.MobHeadTextureUtil;

import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class CruxBehaviorContext {
   public final CruxMobCandidate candidate;
   public final LivingEntity targetEntity;
   public final LivingEntity nametagEntity;
   public final RiftCruxMobType cruxType;
   public int hitCount;
   public TimeMark lastHitMark;
   public Vec3 lastKnownPos;
   public final double initialDistance;

   public CruxBehaviorContext(CruxMobCandidate candidate2) {
      this.candidate = candidate2;
      this.targetEntity = this.candidate.getEntity();
      this.nametagEntity = this.candidate.getNametagStand();
      this.cruxType = this.candidate.getCruxType();
      this.lastKnownPos = this.targetEntity.position();
      this.initialDistance = this.targetEntity.getY();
   }

   public final CruxMobCandidate getCandidate() {
      return this.candidate;
   }

   public final LivingEntity getTargetEntity() {
      return this.targetEntity;
   }

   public final LivingEntity getNametagEntity() {
      return this.nametagEntity;
   }

   public final RiftCruxMobType getCruxType() {
      return this.cruxType;
   }

   public final int getHitCount() {
      return this.hitCount;
   }

   public final TimeMark getLastHitMark() {
      return this.lastHitMark;
   }

   public final Vec3 getLastKnownPos() {
      return this.lastKnownPos;
   }

   public final double getInitialDistance() {
      return this.initialDistance;
   }

   public final void recordHit() {
      int idx = this.hitCount++;
      this.lastHitMark = KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow());
   }

   public final void refreshLastPosition() {
      if (MobHeadTextureUtil.matchesEntityAlt(this.targetEntity)) {
         this.lastKnownPos = this.targetEntity.position();
      }
   }
}
