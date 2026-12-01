package zip.nebula.client.feature.slayer.voidgloom;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.RangesKt;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.pathfinding.walk.WalkPathExecutor;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.TerrainClearanceAnalyzer;
import zip.nebula.client.util.world.WorldUtils;

import net.minecraft.core.BlockPos;
public final class VoidgloomLandingPlanner {
   public static final VoidgloomLandingPlanner INSTANCE = new VoidgloomLandingPlanner();
   public static final List items;
   public static final Map entries;
   public static final float factor = 1.0F - (float)Math.exp((double)-0.125F);

   public final List getItems() {
      return items;
   }

   public final VoidgloomLandingPlanner.PositionState resolveEntry(
      VoidgloomLandingPlanner.SecondaryPositionState secondaryPositionState, VoidgloomLandingPlanner.Candidate candidate, int idx, double doubleVal, float floatVal, boolean flag
   ) {
      PlayerPhysicsSimulator positionPrimary = secondaryPositionState.getPosition().getPositionPrimary();
      VoidgloomLandingPlanner.PositionState positionState = new VoidgloomLandingPlanner.PositionState(candidate, idx);
      float amount2 = positionPrimary.getFactorAlt() + floatVal;
      Vec3 secondaryPosition = secondaryPositionState.getSecondaryPosition();
      Vec3 secondaryPosition2 = secondaryPositionState.getSecondaryPosition();
      double altAmount = secondaryPositionState.getAltAmount();

      for (WalkPathExecutor.Controls controls : ((Iterable<WalkPathExecutor.Controls>)(secondaryPositionState.getItems()))) {
         positionPrimary.setFactor(amount2);
         controls.applyPlayerPhysicsSimulator(positionPrimary);
         positionPrimary.processTargetExtended();
         int secondaryCount = positionState.getSecondaryCount();
         positionState.setSecondaryCount(secondaryCount + 1);
         positionState.setText(this.resolveText(positionPrimary, secondaryPositionState.getAltAmount(), doubleVal));
         if (positionState.getText() != null) {
            return positionState;
         }

         if (positionPrimary.isEnabled()) {
            altAmount = positionPrimary.getDistanceAlternate();
         }

         if (!secondaryPositionState.isEnabled()) {
            secondaryPosition = this.resolvePosition(secondaryPosition, positionPrimary.getPosition(), secondaryPositionState.getAmount());
            secondaryPosition2 = this.computeDistance(secondaryPosition2, positionPrimary.getPosition());
         }

         Vec3 altPosition = secondaryPositionState.getAltPosition();
         if (altPosition == null) {
            altPosition = secondaryPosition.add(0.0, 1.45, 0.0);
         }

         amount2 = this.resolveItems(amount2, positionPrimary, altPosition);
      }

      if (candidate.isJump() && !positionPrimary.isEnabled()) {
         positionState.setText("airborne");
         return positionState;
      } else {
         double value = this.resolveAmount(positionPrimary.getPosition(), secondaryPosition);

         for (int i = 0; i < idx; i++) {
            positionPrimary.setFactor(amount2);
            WalkPathExecutor.Controls controls2 = candidate.resolveJump(i);
            controls2.applyPlayerPhysicsSimulator(positionPrimary);
            positionPrimary.processTargetExtended();
            int secondaryCount2 = positionState.getSecondaryCount();
            positionState.setSecondaryCount(secondaryCount2 + 1);
            positionState.setText(this.resolveText(positionPrimary, secondaryPositionState.getAltAmount(), doubleVal));
            if (positionState.getText() == null && candidate.isJump() && positionPrimary.isSecondaryEnabled() && !positionPrimary.isEnabled()) {
               positionState.setText("bonk");
            }

            if (positionState.getText() != null) {
               return positionState;
            }

            if (positionPrimary.isEnabled()) {
               altAmount = positionPrimary.getDistanceAlternate();
            }

            if (positionPrimary.isPrimaryEnabled()) {
               secondaryCount2 = positionState.getAltCount();
               positionState.setAltCount(secondaryCount2 + 1);
            }

            if (controls2.getForward() != 0 || controls2.getStrafe() != 0) {
               secondaryCount2 = positionState.getFallbackCount();
               positionState.setFallbackCount(secondaryCount2 + 1);
            }

            positionState.setSecondaryAmount(Math.min(positionState.getSecondaryAmount(), positionPrimary.getDistanceAlternate()));
            double nearestDropDistance = TerrainClearanceAnalyzer.INSTANCE.getNearestDropDistance(positionPrimary.getDistanceSecondary(), positionPrimary.getDistanceInternal(), altAmount);
            if (nearestDropDistance < 2.0) {
               positionState.setAltAmount(positionState.getAltAmount() + (2.0 - nearestDropDistance));
            }

            if (i % 5 == 4) {
               positionState.setFallbackAmount(positionState.getFallbackAmount() + (1.0 - TerrainClearanceAnalyzer.INSTANCE.getOpennessRatio(positionPrimary.getDistanceSecondary(), positionPrimary.getDistanceInternal(), altAmount)));
            }

            if (!secondaryPositionState.isEnabled() && i + secondaryPositionState.getItems().size() < 10) {
               secondaryPosition = this.resolvePosition(secondaryPosition, positionPrimary.getPosition(), secondaryPositionState.getAmount());
               secondaryPosition2 = this.computeDistance(secondaryPosition2, positionPrimary.getPosition());
            }

            double value2 = this.resolveAmount(positionPrimary.getPosition(), secondaryPosition);
            positionState.setAmount(positionState.getAmount() + Math.min(Math.abs(Mth.wrapDegrees(value2 - value)), 45.0));
            value = value2;
            Vec3 altPosition2 = secondaryPositionState.getAltPosition();
            if (altPosition2 == null) {
               altPosition2 = secondaryPosition.add(0.0, 1.45, 0.0);
            }

            amount2 = this.resolveItems(amount2, positionPrimary, altPosition2);
            double horizDist = WorldUtils.horizontalDistance(positionPrimary.getPosition(), secondaryPosition);
            positionState.getAmountArray()[i] = horizDist;
            positionState.getSecondaryAmountArray()[i] = secondaryPositionState.resolveExtraPosition(positionPrimary.getPosition(), secondaryPosition);
            positionState.getAltAmountArray()[i] = this.computeDistanceAlt(positionPrimary, secondaryPosition);
            positionState.getFallbackAmountArray()[i] = this.computeDistance(horizDist, flag ? positionPrimary.getDistanceAlternate() : altAmount, secondaryPosition.y);
            positionState.getExtraAmountArray()[i] = this.computeDistance(WorldUtils.horizontalDistance(positionPrimary.getPosition(), secondaryPosition2), altAmount, secondaryPosition2.y);
            if ((i == idx / 2 - 1 || i == idx - 1) && !this.canHandleEntryAlt(secondaryPositionState, positionPrimary, secondaryPosition)) {
               int extraCount = positionState.getExtraCount();
               positionState.setExtraCount(extraCount + 1);
            }
         }

         int index = 0;

         while (!positionPrimary.isEnabled() && index < 30) {
            new WalkPathExecutor.Controls(candidate.isSneak()).applyPlayerPhysicsSimulator(positionPrimary);
            positionPrimary.processTargetExtended();
            int secondaryCount3 = positionState.getSecondaryCount();
            positionState.setSecondaryCount(secondaryCount3 + 1);
            index++;
            positionState.setText(this.resolveText(positionPrimary, secondaryPositionState.getAltAmount(), doubleVal));
            if (positionState.getText() != null) {
               return positionState;
            }

            positionState.setSecondaryAmount(Math.min(positionState.getSecondaryAmount(), positionPrimary.getDistanceAlternate()));
         }

         if (!positionPrimary.isEnabled()) {
            positionState.setText("no landing");
            return positionState;
         } else {
            positionState.setPosition(positionPrimary);
            positionState.setSecondaryPosition(secondaryPosition);
            return positionState;
         }
      }
   }

   public final PlayerPhysicsSimulator getPosition() {
      PlayerPhysicsSimulator playerPhysicsSimulator = new PlayerPhysicsSimulator(MinecraftAccessor.getLevel(), MinecraftAccessor.getPlayer());
      playerPhysicsSimulator.applyPlayer(MinecraftAccessor.getPlayer());
      playerPhysicsSimulator.setCachedEnabled(true);
      return playerPhysicsSimulator;
   }

   public final VoidgloomLandingPlanner.StateSnapshot resolveEntry(PlayerPhysicsSimulator playerPhysicsSimulator, Vec3 vec, int idx, Function1 callback, Function1 callback2) {
      PlayerPhysicsSimulator positionPrimary = playerPhysicsSimulator.getPositionPrimary();
      double value = this.resolveAmount(positionPrimary);
      ArrayList list = new ArrayList(idx);
      ArrayList list2 = new ArrayList(idx);
      float factorAlt = positionPrimary.getFactorAlt();

      for (int i = 0; i < idx; i++) {
         positionPrimary.setFactor(factorAlt);
         ((WalkPathExecutor.Controls)callback.invoke(i)).applyPlayerPhysicsSimulator(positionPrimary);
         positionPrimary.processTargetExtended();
         list.add(positionPrimary.getPosition());
         list2.add(positionPrimary.isEnabled());
         String str = this.resolveText(positionPrimary, value, 3.05);
         if (str != null) {
            return new VoidgloomLandingPlanner.StateSnapshot(list, list2, positionPrimary, str);
         }

         factorAlt = this.resolveItems(factorAlt, positionPrimary, vec);
         if ((Boolean)callback2.invoke(positionPrimary)) {
            break;
         }
      }

      return new VoidgloomLandingPlanner.StateSnapshot(list, list2, positionPrimary, null);
   }

   public static VoidgloomLandingPlanner.StateSnapshot invokeWithDefaults(
      VoidgloomLandingPlanner voidgloomLandingPlanner, PlayerPhysicsSimulator playerPhysicsSimulator2, Vec3 vec, int idx, Function1 callback, Function1 callback2, int index, Object obj
   ) {
      if ((index & 16) != 0) {
         callback2 = ((kotlin.jvm.functions.Function1) playerPhysicsSimulator -> VoidgloomLandingPlanner.isDisabled((PlayerPhysicsSimulator) playerPhysicsSimulator));
      }

      return voidgloomLandingPlanner.resolveEntry(playerPhysicsSimulator2, vec, idx, callback, callback2);
   }

   public final double computeDistance(double doubleVal, double doubleVal2, double doubleVal3) {
      double value = doubleVal2 + 0.9 - doubleVal3 - 1.45;
      return Math.sqrt(doubleVal * doubleVal + value * value);
   }

   public final boolean canHandlePosition(Vec3 vec, Vec3 vec2) {
      return RaycastUtil.INSTANCE
         .isMiss(RaycastUtil.raycastBlockDefault(RaycastUtil.INSTANCE, vec, vec2.add(0.0, 1.45, 0.0), false, false, false, false, null, 124, null));
   }

   public final boolean canHandleEntry(VoidgloomLandingPlanner.PositionState positionState, VoidgloomLandingPlanner.SecondaryPositionState secondaryPositionState, double doubleVal) {
      PlayerPhysicsSimulator positionPrimary = positionState.getPosition().getPositionPrimary();
      byte sizeDp = 8;

      for (int i = 0; i < sizeDp; i++) {
         new WalkPathExecutor.Controls(positionState.getEntry().isSneak()).applyPlayerPhysicsSimulator(positionPrimary);
         positionPrimary.processTargetExtended();
         if (INSTANCE.resolveText(positionPrimary, secondaryPositionState.getAltAmount(), doubleVal) != null) {
            return false;
         }
      }

      return positionPrimary.isEnabled();
   }

   private Vec3 resolvePosition(Vec3 vec, Vec3 vec2, double doubleVal) {
      double value = vec2.x - vec.x;
      double value2 = vec2.z - vec.z;
      double value3 = Math.hypot(value, value2);
      if (value3 <= 1.0) {
         return vec;
      } else {
         double value4 = 0.05 + 0.12000000000000001 * RangesKt.coerceIn((value3 - 3.0) / 4.0, 0.0, 1.0);
         double value5 = Math.min(value4, Math.min(doubleVal, value3 - 0.4));
         double value6 = value / value3 * value5;
         double value7 = value2 / value3 * value5;
         Vec3 vec3 = this.resolvePositionAlt(vec, value6, value7);
         if (vec3 == null) {
            vec3 = this.resolvePositionAlt(vec, value6, 0.0);
            if (vec3 == null) {
               vec3 = this.resolvePositionAlt(vec, 0.0, value7);
               if (vec3 == null) {
                  vec3 = vec;
               }
            }
         }

         return vec3;
      }
   }

   private Vec3 resolvePositionAlt(Vec3 vec, double doubleVal, double doubleVal2) {
      Double standableY = TerrainClearanceAnalyzer.INSTANCE.getStandableY(vec.x + doubleVal, vec.z + doubleVal2, vec.y);
      if (standableY != null) {
         double value = standableY;
         return new Vec3(vec.x + doubleVal, value, vec.z + doubleVal2);
      } else {
         return null;
      }
   }

   private Vec3 computeDistance(Vec3 vec, Vec3 vec2) {
      double value = vec2.x - vec.x;
      double value2 = vec2.z - vec.z;
      double value3 = Math.hypot(value, value2);
      return value3 <= 0.8 ? vec : new Vec3(vec.x + value / value3 * 0.35, vec.y, vec.z + value2 / value3 * 0.35);
   }

   private float resolveItems(float floatVal, PlayerPhysicsSimulator playerPhysicsSimulator, Vec3 vec) {
      float yaw = Rotation.COMPANION.resolveRotationSecondary(vec, this.registerPosition(playerPhysicsSimulator)).getYaw();
      return floatVal + RangesKt.coerceIn(Mth.wrapDegrees(yaw - floatVal) * factor, -30.0F, 30.0F);
   }

   private double computeDistanceAlt(PlayerPhysicsSimulator playerPhysicsSimulator, Vec3 vec) {
      return Math.sqrt(this.resolveBounds(vec).distanceToSqr(this.registerPosition(playerPhysicsSimulator)));
   }

   private boolean canHandleEntryAlt(VoidgloomLandingPlanner.SecondaryPositionState secondaryPositionState, PlayerPhysicsSimulator playerPhysicsSimulator, Vec3 vec) {
      Function2 biHandler = secondaryPositionState.getBiHandler();
      if (biHandler == null) {
         return this.canHandlePosition(this.registerPosition(playerPhysicsSimulator), vec);
      } else {
         Function2 block = biHandler;
         return (Boolean)block.invoke(this.registerPosition(playerPhysicsSimulator), this.resolveBounds(vec));
      }
   }

   private AABB resolveBounds(Vec3 vec) {
      return new AABB(vec.x - 0.3, vec.y, vec.z - 0.3, vec.x + 0.3, vec.y + 2.9, vec.z + 0.3);
   }

   private double resolveAmount(Vec3 vec, Vec3 vec2) {
      return Math.toDegrees(Math.atan2(vec.z - vec2.z, vec.x - vec2.x));
   }

   private Vec3 registerPosition(PlayerPhysicsSimulator playerPhysicsSimulator) {
      return playerPhysicsSimulator.getPosition().add(0.0, (double)playerPhysicsSimulator.getFactor(), 0.0);
   }

   private double resolveAmount(PlayerPhysicsSimulator playerPhysicsSimulator) {
      double value;
      if (playerPhysicsSimulator.isEnabled()) {
         value = playerPhysicsSimulator.getDistanceAlternate();
      } else {
         Vec3 positionAlt = playerPhysicsSimulator.getPositionAlt();
         value = positionAlt != null ? positionAlt.y : playerPhysicsSimulator.getDistanceAlternate();
      }

      return value;
   }

   private String resolveText(PlayerPhysicsSimulator playerPhysicsSimulator, double doubleVal, double doubleVal2) {
      return Math.abs(playerPhysicsSimulator.getDistanceSecondary()) <= Double.MAX_VALUE
            && Math.abs(playerPhysicsSimulator.getDistanceAlternate()) <= Double.MAX_VALUE
            && Math.abs(playerPhysicsSimulator.getDistanceInternal()) <= Double.MAX_VALUE
         ? (
            !MinecraftAccessor.getLevel().isLoaded(BlockPos.containing(playerPhysicsSimulator.getPosition()))
               ? "unloaded"
               : (
                  playerPhysicsSimulator.isStatePrimary()
                     ? "fluid"
                     : (
                        playerPhysicsSimulator.getDistanceAlternate() < (double)MinecraftAccessor.getLevel().getMinY()
                           ? "void"
                           : (doubleVal - playerPhysicsSimulator.getDistanceAlternate() > doubleVal2 ? "drop" : null)
                     )
               )
         )
         : "non-finite";
   }

   public static final boolean isDisabled(PlayerPhysicsSimulator playerPhysicsSimulator) {
      return false;
   }

   public static final Map getEntries() {
      return entries;
   }

   public static final double resolveAmountAlt(VoidgloomLandingPlanner voidgloomLandingPlanner, PlayerPhysicsSimulator playerPhysicsSimulator) {
      return voidgloomLandingPlanner.resolveAmount(playerPhysicsSimulator);
   }

   static {
      Pair[] pairs = new Pair[]{
         TuplesKt.to(1, 0),
         TuplesKt.to(1, 1),
         TuplesKt.to(0, 1),
         TuplesKt.to(-1, 1),
         TuplesKt.to(-1, 0),
         TuplesKt.to(-1, -1),
         TuplesKt.to(0, -1),
         TuplesKt.to(1, -1)
      };
      items = CollectionsKt.listOf(pairs);
      Iterable iterable = items;
      String[] strs = new String[]{"W", "WA", "A", "SA", "S", "SD", "D", "WD"};
      entries = MapsKt.toMap(CollectionsKt.zip(iterable, CollectionsKt.listOf(strs)));
   }

   public static final class PositionState {
      public final VoidgloomLandingPlanner.Candidate entry;
      public final int count;
      public final double[] amountArray;
      public final double[] secondaryAmountArray;
      public final double[] altAmountArray;
      public final double[] fallbackAmountArray;
      public final double[] extraAmountArray;
      public int secondaryCount;
      public String text;
      public int altCount;
      public int fallbackCount;
      public double amount;
      public double secondaryAmount;
      public int extraCount;
      public double altAmount;
      public double fallbackAmount;
      public PlayerPhysicsSimulator position;
      public Vec3 secondaryPosition;

      public PositionState(VoidgloomLandingPlanner.Candidate entry2, int count2) {
         this.entry = entry2;
         this.count = count2;
         this.amountArray = new double[this.count];
         this.secondaryAmountArray = new double[this.count];
         this.altAmountArray = new double[this.count];
         this.fallbackAmountArray = new double[this.count];
         this.extraAmountArray = new double[this.count];
         this.secondaryAmount = Double.MAX_VALUE;
      }

      public final VoidgloomLandingPlanner.Candidate getEntry() {
         return this.entry;
      }

      public final int getCount() {
         return this.count;
      }

      public final double[] getAmountArray() {
         return this.amountArray;
      }

      public final double[] getSecondaryAmountArray() {
         return this.secondaryAmountArray;
      }

      public final double[] getAltAmountArray() {
         return this.altAmountArray;
      }

      public final double[] getFallbackAmountArray() {
         return this.fallbackAmountArray;
      }

      public final double[] getExtraAmountArray() {
         return this.extraAmountArray;
      }

      public final int getSecondaryCount() {
         return this.secondaryCount;
      }

      public final void setSecondaryCount(int secondaryCount2) {
         this.secondaryCount = secondaryCount2;
      }

      public final String getText() {
         return this.text;
      }

      public final void setText(String text2) {
         this.text = text2;
      }

      public final int getAltCount() {
         return this.altCount;
      }

      public final void setAltCount(int altCount2) {
         this.altCount = altCount2;
      }

      public final int getFallbackCount() {
         return this.fallbackCount;
      }

      public final void setFallbackCount(int fallbackCount2) {
         this.fallbackCount = fallbackCount2;
      }

      public final double getAmount() {
         return this.amount;
      }

      public final void setAmount(double amount2) {
         this.amount = amount2;
      }

      public final double getSecondaryAmount() {
         return this.secondaryAmount;
      }

      public final void setSecondaryAmount(double secondaryAmount2) {
         this.secondaryAmount = secondaryAmount2;
      }

      public final int getExtraCount() {
         return this.extraCount;
      }

      public final void setExtraCount(int extraCount2) {
         this.extraCount = extraCount2;
      }

      public final double getAltAmount() {
         return this.altAmount;
      }

      public final void setAltAmount(double altAmount2) {
         this.altAmount = altAmount2;
      }

      public final double getFallbackAmount() {
         return this.fallbackAmount;
      }

      public final void setFallbackAmount(double fallbackAmount2) {
         this.fallbackAmount = fallbackAmount2;
      }

      public final PlayerPhysicsSimulator getPosition() {
         return this.position != null ? this.position : null;
      }

      public final void setPosition(PlayerPhysicsSimulator position2) {
         this.position = position2;
      }

      public final Vec3 getSecondaryPosition() {
         return this.secondaryPosition != null ? this.secondaryPosition : null;
      }

      public final void setSecondaryPosition(Vec3 secondaryPosition2) {
         this.secondaryPosition = secondaryPosition2;
      }
   }

   public static final class SecondaryPositionState {
      public final PlayerPhysicsSimulator position;
      public final Vec3 secondaryPosition;
      public final boolean enabled;
      public final Vec3 altPosition;
      public final List items;
      public final long timestamp;
      public final double amount;
      public final Vec3 fallbackPosition;
      public final Vec3 extraPosition;
      public final double secondaryAmount;
      public final Function2 biHandler;
      public final double altAmount;

      public SecondaryPositionState(
         PlayerPhysicsSimulator position2, Vec3 secondaryPosition2, boolean enabled2, Vec3 altPosition2, List items2, long timestamp2, double amount2, Vec3 fallbackPosition2, Vec3 extraPosition2, double secondaryAmount2, Function2 biHandler2
      ) {
         this.position = position2;
         this.secondaryPosition = secondaryPosition2;
         this.enabled = enabled2;
         this.altPosition = altPosition2;
         this.items = items2;
         this.timestamp = timestamp2;
         this.amount = amount2;
         this.fallbackPosition = fallbackPosition2;
         this.extraPosition = extraPosition2;
         this.secondaryAmount = secondaryAmount2;
         this.biHandler = biHandler2;
         this.altAmount = VoidgloomLandingPlanner.resolveAmountAlt(VoidgloomLandingPlanner.INSTANCE, this.position);
      }

      public final PlayerPhysicsSimulator getPosition() {
         return this.position;
      }

      public final Vec3 getSecondaryPosition() {
         return this.secondaryPosition;
      }

      public final boolean isEnabled() {
         return this.enabled;
      }

      public final Vec3 getAltPosition() {
         return this.altPosition;
      }

      public final List getItems() {
         return this.items;
      }

      public final long getTimestamp() {
         return this.timestamp;
      }

      public final double getAmount() {
         return this.amount;
      }

      public final Function2 getBiHandler() {
         return this.biHandler;
      }

      public final double getAltAmount() {
         return this.altAmount;
      }

      public final double resolveExtraPosition(Vec3 vec, Vec3 vec2) {
         if (this.extraPosition != null) {
            Vec3 extraPosition2 = this.extraPosition;
            return WorldUtils.horizontalDistance(vec, extraPosition2);
         } else if (this.fallbackPosition == null) {
            return WorldUtils.horizontalDistance(vec, vec2) - this.secondaryAmount;
         } else {
            Vec3 fallbackPosition2 = this.fallbackPosition;
            Vec3 vec3 = new Vec3(fallbackPosition2.x - vec2.x, 0.0, fallbackPosition2.z - vec2.z);
            return WorldUtils.horizontalDistance(vec, vec2.add(vec3.normalize().scale(Math.max(vec3.length() + 2.0, this.secondaryAmount))));
         }
      }
   }

   public static final class StateSnapshot {
      public final List items;
      public final List secondaryItems;
      public final PlayerPhysicsSimulator position;
      public final String text;
      @JvmField
      public static final int count = PlayerPhysicsSimulator.COUNT;

      public StateSnapshot(List items2, List secondaryItems2, PlayerPhysicsSimulator position2, String text2) {
         this.items = items2;
         this.secondaryItems = secondaryItems2;
         this.position = position2;
         this.text = text2;
      }

      public final List getItems() {
         return this.items;
      }

      public final List getSecondaryItems() {
         return this.secondaryItems;
      }

      public final PlayerPhysicsSimulator getPosition() {
         return this.position;
      }

      public final String getText() {
         return this.text;
      }
   }

   public static final class Candidate {
      public final int forward;
      public final int strafe;
      public final boolean sneak;
      public final int pulse;
      public final boolean jump;
      public final boolean enabled;
      public final boolean secondaryEnabled;
      public final String text;

      public Candidate(int forward2, int strafe2, boolean sneak2, int pulse2, boolean jump2) {
         this.forward = forward2;
         this.strafe = strafe2;
         this.sneak = sneak2;
         this.pulse = pulse2;
         this.jump = jump2;
         this.enabled = this.forward != 0 || this.strafe != 0;
         this.secondaryEnabled = this.forward > 0 && !this.sneak;
         String str = (String)VoidgloomLandingPlanner.getEntries().get(TuplesKt.to(this.forward, this.strafe));
         if (str == null) {
            str = ".";
         }

         this.text = str + (this.pulse > 0 ? "~" + this.pulse : "") + (this.jump ? " hop" : "") + (this.sneak ? " sneak" : "");
      }

      public Candidate(int idx, int index, boolean flag, int offset, boolean flag2, int step, DefaultConstructorMarker defaultMarker) {
         if ((step & 16) != 0) {
            flag2 = false;
         }

         this(idx, index, flag, offset, flag2);
      }

      public final int getStrafe() {
         return this.strafe;
      }

      public final boolean isSneak() {
         return this.sneak;
      }

      public final int getPulse() {
         return this.pulse;
      }

      public final boolean isJump() {
         return this.jump;
      }

      public final boolean isEnabled() {
         return this.enabled;
      }

      public final boolean isSecondaryEnabled() {
         return this.secondaryEnabled;
      }

      public final String getText() {
         return this.text;
      }

      public final WalkPathExecutor.Controls resolveJump(int idx) {
         boolean flag = this.jump && idx == 0;
         if (this.enabled) {
            int pulse2 = this.pulse;
            if (!(1 <= pulse2) || (pulse2 > idx)) {
               return new WalkPathExecutor.Controls(this.forward, this.strafe, flag, this.sneak, this.secondaryEnabled);
            }
         }

         return new WalkPathExecutor.Controls(flag, this.sneak);
      }

      @Override
      public String toString() {
         boolean jump2 = this.jump;
         int pulse2 = this.pulse;
         boolean sneak2 = this.sneak;
         int strafe2 = this.strafe;
         int forward2 = this.forward;
         return "Candidate(forward=" + forward2 + ", strafe=" + strafe2 + ", sneak=" + sneak2 + ", pulse=" + pulse2 + ", jump=" + jump2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = Integer.hashCode(this.forward);
         idx = idx * 31 + Integer.hashCode(this.strafe);
         idx = idx * 31 + Boolean.hashCode(this.sneak);
         idx = idx * 31 + Integer.hashCode(this.pulse);
         return idx * 31 + Boolean.hashCode(this.jump);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VoidgloomLandingPlanner.Candidate)) {
            return false;
         } else {
            VoidgloomLandingPlanner.Candidate candidate = (VoidgloomLandingPlanner.Candidate)other;
            if (this.forward != candidate.forward) {
               return false;
            } else if (this.strafe != candidate.strafe) {
               return false;
            } else if (this.sneak != candidate.sneak) {
               return false;
            } else {
               return !(this.pulse != candidate.pulse) && (this.jump == candidate.jump);
            }
         }
      }
   
      public Candidate(int idx, int index, boolean flag, int offset) {
         this(idx, index, flag, offset, false, 16, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}
}
