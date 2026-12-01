package zip.nebula.client.feature.dungeonutils.m7;

import java.util.ArrayList;
import java.util.List;
import kotlin.ranges.RangesKt;

public final class M7DragonAttempt {
   public final M7DragonType color;
   public final int attemptNumber;
   public final long warningTick;
   public final boolean highSpawn;
   public M7DragonLifecycleState state;
   public Integer entityId;
   public Long spawnTick;
   public Long deathTick;
   public Long missingSinceTick;
   public Float lastHealth;
   public float maxHealth;
   public Long iceSprayTick;
   public boolean reported;
   public final List hitTickOffsets;
   public static final int STABILITY = 8;

   public final void setMaxHealth(float maxHealth2) {
      this.maxHealth = maxHealth2;
   }

   public final void setLastHealth(Float lastHealth2) {
      this.lastHealth = lastHealth2;
   }

   public final Long getSpawnTick() {
      return this.spawnTick;
   }

   public final M7DragonType getColor() {
      return this.color;
   }

   public final boolean recordHit(long longVal) {
      if (this.spawnTick != null) {
         long spawnTick2 = this.spawnTick;
         if (this.state == M7DragonLifecycleState.ALIVE && longVal >= spawnTick2 && longVal < spawnTick2 + (long)90) {
            this.hitTickOffsets.add(longVal - spawnTick2);
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public final void setMissingSinceTick(Long missingSinceTick2) {
      this.missingSinceTick = missingSinceTick2;
   }

   public final Long getMissingSinceTick() {
      return this.missingSinceTick;
   }

   public final Long getDeathTick() {
      return this.deathTick;
   }

   public final float getMaxHealth() {
      return this.maxHealth;
   }

   public final M7DragonLifecycleState getState() {
      return this.state;
   }

   public final boolean isHighSpawn() {
      return this.highSpawn;
   }

   public final long getTicksUntilSpawn(long longVal) {
      return RangesKt.coerceAtLeast(this.warningTick + (long)100 - longVal, 0L);
   }

   public final void setState(M7DragonLifecycleState state2) {
      this.state = state2;
   }

   public final void setEntityId(Integer entityId2) {
      this.entityId = entityId2;
   }

   public final void setReported(boolean reported2) {
      this.reported = reported2;
   }

   public final void setDeathTick(Long deathTick2) {
      this.deathTick = deathTick2;
   }

   public final long getWarningTick() {
      return this.warningTick;
   }

   public final void setIceSprayTick(Long iceSprayTick2) {
      this.iceSprayTick = iceSprayTick2;
   }

   public M7DragonAttempt(M7DragonType color2, int attemptNumber2, long warningTick2, boolean highSpawn2) {
      this.color = color2;
      this.attemptNumber = attemptNumber2;
      this.warningTick = warningTick2;
      this.highSpawn = highSpawn2;
      this.state = M7DragonLifecycleState.SPAWNING;
      this.hitTickOffsets = new ArrayList();
   }

   public final List getHitTickOffsets() {
      return this.hitTickOffsets;
   }

   public final int getAttemptNumber() {
      return this.attemptNumber;
   }

   public final Long getIceSprayTick() {
      return this.iceSprayTick;
   }

   public final Float getLastHealth() {
      return this.lastHealth;
   }

   public final void setSpawnTick(Long spawnTick2) {
      this.spawnTick = spawnTick2;
   }

   public final boolean isReported() {
      return this.reported;
   }

   public final Integer getEntityId() {
      return this.entityId;
   }
}
