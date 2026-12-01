package zip.nebula.client.util.pathfinding.physics;
import java.util.Objects;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.Attributes;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementInputTracker;
import zip.nebula.client.util.pathfinding.engine.PathfindingMapCache;
import zip.nebula.client.util.pathfinding.walk.WalkCosts;
public final class PlayerPhysicsProfileTracker {
   public static final PlayerPhysicsProfileTracker INSTANCE = new PlayerPhysicsProfileTracker();
   public static int counter;
   public static PlayerPhysicsProfileTracker.Reading reading;
   public static MovementInputTracker.Measured component = MovementInputTracker.INSTANCE.getMeasured();
   public static volatile WalkCosts physicsProfile = INSTANCE.resolvePhysicsProfile(null, component);
   public static volatile boolean active;
   public static WalkCosts activePhysicsProfile;

   public final WalkCosts resolvePhysicsProfile(boolean flag) {
      if (MinecraftAccessor.getInstance().isSameThread()) {
         this.updatePhysicsProfile();
      }

      return WalkCosts.copyWithDefaults(physicsProfile, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, flag, 511, null);
   }

   public final WalkCosts getPhysicsProfile() {
      return active ? physicsProfile : null;
   }

   @Subscribe
   public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      counter = 20;
   }

   @Subscribe(
      priority = 100
   )
   public final void onStart(ClientTickEvent.Start start) {
      if (counter > 0) {
         int idx = counter;
         counter = idx + -1;
      }

      this.updatePhysicsProfile();
      WalkCosts physicsProfile2 = this.getPhysicsProfile();
      if (physicsProfile2 != null) {
         WalkCosts walkCosts = physicsProfile2;
         if (!Objects.equals(walkCosts, activePhysicsProfile)) {
            activePhysicsProfile = walkCosts;
            PathfindingMapCache.INSTANCE.setWalkCosts(walkCosts);
         }
      }
   }

   private WalkCosts resolvePhysicsProfile(LocalPlayer player, MovementInputTracker.Measured measured) {
      float leap = (float)measured.getLeap();
      float step = (float)measured.getWater().getStep();
      float boundary = (float)measured.getWater().getBoundary();
      float amount = (float)(player != null ? MobHeadTextureUtil.resolveDistanceForPlayer(player) : 1.25);
      float amount2;
      if (player != null) {
         float amount3 = amount;
         float amount4 = boundary;
         float amount5 = step;
         float amount6 = leap;
         float amount7 = (float)(player.getAttributeValue(Attributes.JUMP_STRENGTH) + (double)player.getJumpBoostPower());
         leap = amount6;
         step = amount5;
         boundary = amount4;
         amount = amount3;
         amount2 = amount7;
      } else {
         amount2 = 0.42F;
      }

      float distance = (float)MovementInputTracker.INSTANCE.getDistance();
      float amount8 = player != null ? (float)player.getAttributeValue(Attributes.JUMP_STRENGTH) : 0.42F;
      float amount9 = player != null ? (float)player.getAttributeValue(Attributes.GRAVITY) : 0.08F;
      float amount10 = player != null ? player.maxUpStep() : 0.6F;
      boolean flag = false;
      float amount11 = amount10;
      float amount12 = amount9;
      float amount13 = amount8;
      float amount14 = distance;
      float amount15 = amount2;
      float amount16 = amount;
      float amount17 = boundary;
      float amount18 = step;
      float amount19 = leap;
      return new WalkCosts(amount19, amount18, amount17, amount16, amount15, amount14, amount13, amount12, amount11, flag);
   }

   private PlayerPhysicsProfileTracker.Reading resolveReading(LocalPlayer player) {
      double distancePrimary = MovementInputTracker.INSTANCE.getDistancePrimary();
      double attributeValue = player.getAttributeValue(Attributes.JUMP_STRENGTH);
      MobEffectInstance effect = player.getEffect(MobEffects.JUMP_BOOST);
      return new PlayerPhysicsProfileTracker.Reading(
         distancePrimary,
         attributeValue,
         effect != null ? effect.getAmplifier() : -1,
         player.getJumpBoostPower(),
         player.getAttributeValue(Attributes.WATER_MOVEMENT_EFFICIENCY),
         player.hasEffect(MobEffects.DOLPHINS_GRACE),
         player.getAttributeValue(Attributes.GRAVITY),
         player.maxUpStep()
      );
   }

   private void updatePhysicsProfile() {
      if (counter <= 0) {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            LocalPlayer player2 = player;
            PlayerPhysicsProfileTracker.Reading reading2 = this.resolveReading(player2);
            if (!Objects.equals(reading2, reading)) {
               reading = reading2;
               MovementInputTracker.Measured measuredAlt = MovementInputTracker.INSTANCE.getMeasuredAlt();
               if (measuredAlt != null) {
                  MovementInputTracker.Measured measured = measuredAlt;
                  component = measured;
               }

               physicsProfile = this.resolvePhysicsProfile(player2, component);
               active = true;
            }
         }
      }
   }

   public static final class Reading {
      public final double walkSpeed;
      public final double jumpStrength;
      public final int jumpBoost;
      public final float jumpBoostPower;
      public final double waterEfficiency;
      public final boolean dolphinsGrace;
      public final double gravity;
      public final float stepHeight;

      public Reading(double walkSpeed2, double jumpStrength2, int jumpBoost2, float jumpBoostPower2, double waterEfficiency2, boolean dolphinsGrace2, double gravity2, float stepHeight2) {
         this.walkSpeed = walkSpeed2;
         this.jumpStrength = jumpStrength2;
         this.jumpBoost = jumpBoost2;
         this.jumpBoostPower = jumpBoostPower2;
         this.waterEfficiency = waterEfficiency2;
         this.dolphinsGrace = dolphinsGrace2;
         this.gravity = gravity2;
         this.stepHeight = stepHeight2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof PlayerPhysicsProfileTracker.Reading)) {
            return false;
         } else {
            PlayerPhysicsProfileTracker.Reading reading2 = (PlayerPhysicsProfileTracker.Reading)other;
            if (Double.compare(this.walkSpeed, reading2.walkSpeed) != 0) {
               return false;
            } else if (Double.compare(this.jumpStrength, reading2.jumpStrength) != 0) {
               return false;
            } else if (this.jumpBoost != reading2.jumpBoost) {
               return false;
            } else if (Float.compare(this.jumpBoostPower, reading2.jumpBoostPower) != 0) {
               return false;
            } else if (Double.compare(this.waterEfficiency, reading2.waterEfficiency) != 0) {
               return false;
            } else if (this.dolphinsGrace != reading2.dolphinsGrace) {
               return false;
            } else {
               return !(Double.compare(this.gravity, reading2.gravity) != 0) && (Float.compare(this.stepHeight, reading2.stepHeight) == 0);
            }
         }
      }

      @Override
      public String toString() {
         float stepHeight2 = this.stepHeight;
         double gravity2 = this.gravity;
         boolean dolphinsGrace2 = this.dolphinsGrace;
         double waterEfficiency2 = this.waterEfficiency;
         float jumpBoostPower2 = this.jumpBoostPower;
         int jumpBoost2 = this.jumpBoost;
         double jumpStrength2 = this.jumpStrength;
         double walkSpeed2 = this.walkSpeed;
         return "Reading(walkSpeed="
            + walkSpeed2
            + ", jumpStrength="
            + jumpStrength2
            + ", jumpBoost="
            + jumpBoost2
            + ", jumpBoostPower="
            + jumpBoostPower2
            + ", waterEfficiency="
            + waterEfficiency2
            + ", dolphinsGrace="
            + dolphinsGrace2
            + ", gravity="
            + gravity2
            + ", stepHeight="
            + stepHeight2
            + ")";
      }

      @Override
      public int hashCode() {
         int idx = Double.hashCode(this.walkSpeed);
         idx = idx * 31 + Double.hashCode(this.jumpStrength);
         idx = idx * 31 + Integer.hashCode(this.jumpBoost);
         idx = idx * 31 + Float.hashCode(this.jumpBoostPower);
         idx = idx * 31 + Double.hashCode(this.waterEfficiency);
         idx = idx * 31 + Boolean.hashCode(this.dolphinsGrace);
         idx = idx * 31 + Double.hashCode(this.gravity);
         return idx * 31 + Float.hashCode(this.stepHeight);
      }
   }
}
