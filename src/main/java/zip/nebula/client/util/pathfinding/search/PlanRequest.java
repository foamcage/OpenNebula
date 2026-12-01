package zip.nebula.client.util.pathfinding.search;

import java.util.List;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.rotation.human.MouseGcdGrid;
import zip.nebula.client.util.pathfinding.engine.ModeWeights;
import zip.nebula.client.util.pathfinding.engine.PathTimingProfile;
import zip.nebula.client.util.pathfinding.engine.PathTravelModes;
import zip.nebula.client.util.pathfinding.engine.SmoothRules;
import zip.nebula.client.util.pathfinding.walk.WalkCosts;
public final class PlanRequest {
   public final Vec3 start;
   public final Vec3 goal;
   public final PathTravelModes modes;
   public final boolean startFlying;
   public final float radius;
   public final List stages;
   public final PathTimingProfile timing;
   public final ModeWeights weights;
   public final WalkCosts walk;
   public final double etherwarpRange;
   public final double etherwarpEyeHeight;
   public final boolean zpew;
   public final int etherwarpSuccessors;
   public final int aotvDistance;
   public final double aotvEyeHeight;
   public final MouseGcdGrid grid;
   public final boolean smooth;
   public final SmoothRules rules;
   public final double flyMargin;
   public final int maxAnchors;
   public final List avoid;
   public final float takeoffRise;
   public final List noTeleport;
   public final List blacklisted;
   public final SearchBudget budget;

   public final Vec3 getStart() {
      return this.start;
   }

   public static PlanRequest copyWithDefaults(
      PlanRequest planRequest,
      Vec3 vec,
      Vec3 vec2,
      PathTravelModes pathTravelModes,
      boolean flag,
      float floatVal,
      List list,
      PathTimingProfile pathTimingProfile,
      ModeWeights modeWeights,
      WalkCosts walkCosts,
      double doubleVal,
      double doubleVal2,
      boolean flag2,
      int idx,
      int index,
      double doubleVal3,
      MouseGcdGrid mouseGcdGrid,
      boolean flag3,
      SmoothRules smoothRules,
      double doubleVal4,
      int offset,
      List list2,
      float floatVal2,
      List list3,
      List list4,
      SearchBudget searchBudget,
      int step,
      Object obj
   ) {
      if ((step & 1) != 0) {
         vec = planRequest.start;
      }

      if ((step & 2) != 0) {
         vec2 = planRequest.goal;
      }

      if ((step & 4) != 0) {
         pathTravelModes = planRequest.modes;
      }

      if ((step & 8) != 0) {
         flag = planRequest.startFlying;
      }

      if ((step & 16) != 0) {
         floatVal = planRequest.radius;
      }

      if ((step & 32) != 0) {
         list = planRequest.stages;
      }

      if ((step & 64) != 0) {
         pathTimingProfile = planRequest.timing;
      }

      if ((step & 128) != 0) {
         modeWeights = planRequest.weights;
      }

      if ((step & 256) != 0) {
         walkCosts = planRequest.walk;
      }

      if ((step & 512) != 0) {
         doubleVal = planRequest.etherwarpRange;
      }

      if ((step & 1024) != 0) {
         doubleVal2 = planRequest.etherwarpEyeHeight;
      }

      if ((step & 2048) != 0) {
         flag2 = planRequest.zpew;
      }

      if ((step & 4096) != 0) {
         idx = planRequest.etherwarpSuccessors;
      }

      if ((step & 8192) != 0) {
         index = planRequest.aotvDistance;
      }

      if ((step & 16384) != 0) {
         doubleVal3 = planRequest.aotvEyeHeight;
      }

      if ((step & 32768) != 0) {
         mouseGcdGrid = planRequest.grid;
      }

      if ((step & 65536) != 0) {
         flag3 = planRequest.smooth;
      }

      if ((step & 131072) != 0) {
         smoothRules = planRequest.rules;
      }

      if ((step & 262144) != 0) {
         doubleVal4 = planRequest.flyMargin;
      }

      if ((step & 524288) != 0) {
         offset = planRequest.maxAnchors;
      }

      if ((step & 1048576) != 0) {
         list2 = planRequest.avoid;
      }

      if ((step & 2097152) != 0) {
         floatVal2 = planRequest.takeoffRise;
      }

      if ((step & 4194304) != 0) {
         list3 = planRequest.noTeleport;
      }

      if ((step & 8388608) != 0) {
         list4 = planRequest.blacklisted;
      }

      if ((step & 16777216) != 0) {
         searchBudget = planRequest.budget;
      }

      return planRequest.copy(
         vec,
         vec2,
         pathTravelModes,
         flag,
         floatVal,
         list,
         pathTimingProfile,
         modeWeights,
         walkCosts,
         doubleVal,
         doubleVal2,
         flag2,
         idx,
         index,
         doubleVal3,
         mouseGcdGrid,
         flag3,
         smoothRules,
         doubleVal4,
         offset,
         list2,
         floatVal2,
         list3,
         list4,
         searchBudget
      );
   }

   public final PlanRequest copy(
      Vec3 vec,
      Vec3 vec2,
      PathTravelModes pathTravelModes,
      boolean flag,
      float floatVal,
      List list,
      PathTimingProfile pathTimingProfile,
      ModeWeights modeWeights,
      WalkCosts walkCosts,
      double doubleVal,
      double doubleVal2,
      boolean flag2,
      int idx,
      int index,
      double doubleVal3,
      MouseGcdGrid mouseGcdGrid,
      boolean flag3,
      SmoothRules smoothRules,
      double doubleVal4,
      int offset,
      List list2,
      float floatVal2,
      List list3,
      List list4,
      SearchBudget searchBudget
   ) {
      return new PlanRequest(
         vec,
         vec2,
         pathTravelModes,
         flag,
         floatVal,
         list,
         pathTimingProfile,
         modeWeights,
         walkCosts,
         doubleVal,
         doubleVal2,
         flag2,
         idx,
         index,
         doubleVal3,
         mouseGcdGrid,
         flag3,
         smoothRules,
         doubleVal4,
         offset,
         list2,
         floatVal2,
         list3,
         list4,
         searchBudget
      );
   }

   public PlanRequest(
      Vec3 start2,
      Vec3 goal2,
      PathTravelModes modes2,
      boolean startFlying2,
      float radius2,
      List stages2,
      PathTimingProfile timing2,
      ModeWeights weights2,
      WalkCosts walk2,
      double etherwarpRange2,
      double etherwarpEyeHeight2,
      boolean zpew2,
      int etherwarpSuccessors2,
      int aotvDistance2,
      double aotvEyeHeight2,
      MouseGcdGrid grid2,
      boolean smooth2,
      SmoothRules rules2,
      double flyMargin2,
      int maxAnchors2,
      List avoid2,
      float takeoffRise2,
      List noTeleport2,
      List blacklisted2,
      SearchBudget budget2
   ) {
      super();
      this.start = start2;
      this.goal = goal2;
      this.modes = modes2;
      this.startFlying = startFlying2;
      this.radius = radius2;
      this.stages = stages2;
      this.timing = timing2;
      this.weights = weights2;
      this.walk = walk2;
      this.etherwarpRange = etherwarpRange2;
      this.etherwarpEyeHeight = etherwarpEyeHeight2;
      this.zpew = zpew2;
      this.etherwarpSuccessors = etherwarpSuccessors2;
      this.aotvDistance = aotvDistance2;
      this.aotvEyeHeight = aotvEyeHeight2;
      this.grid = grid2;
      this.smooth = smooth2;
      this.rules = rules2;
      this.flyMargin = flyMargin2;
      this.maxAnchors = maxAnchors2;
      this.avoid = avoid2;
      this.takeoffRise = takeoffRise2;
      this.noTeleport = noTeleport2;
      this.blacklisted = blacklisted2;
      this.budget = budget2;
   }

   public PlanRequest(
      Vec3 vec,
      Vec3 vec2,
      PathTravelModes pathTravelModes,
      boolean flag,
      float floatVal,
      List list,
      PathTimingProfile pathTimingProfile,
      ModeWeights modeWeights,
      WalkCosts walkCosts,
      double doubleVal,
      double doubleVal2,
      boolean flag2,
      int idx,
      int index,
      double doubleVal3,
      MouseGcdGrid mouseGcdGrid,
      boolean flag3,
      SmoothRules smoothRules,
      double doubleVal4,
      int offset,
      List list2,
      float floatVal2,
      List list3,
      List list4,
      SearchBudget searchBudget,
      int step,
      DefaultConstructorMarker defaultMarker
   ) {
      if ((step & 8) != 0) {
         flag = false;
      }

      if ((step & 16) != 0) {
         floatVal = 0.0F;
      }

      if ((step & 32) != 0) {
         list = CollectionsKt.emptyList();
      }

      if ((step & 64) != 0) {
         pathTimingProfile = new PathTimingProfile(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1023, null);
      }

      if ((step & 128) != 0) {
         modeWeights = ModeWeights.COMPANION.getDefault();
      }

      if ((step & 256) != 0) {
         walkCosts = new WalkCosts(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, false, 1023, null);
      }

      if ((step & 512) != 0) {
         doubleVal = 61.0;
      }

      if ((step & 1024) != 0) {
         doubleVal2 = 1.27;
      }

      if ((step & 2048) != 0) {
         flag2 = false;
      }

      if ((step & 4096) != 0) {
         idx = 6;
      }

      if ((step & 8192) != 0) {
         index = 12;
      }

      if ((step & 16384) != 0) {
         doubleVal3 = 1.62;
      }

      if ((step & 32768) != 0) {
         mouseGcdGrid = null;
      }

      if ((step & 65536) != 0) {
         flag3 = true;
      }

      if ((step & 131072) != 0) {
         smoothRules = new SmoothRules(false, null, 3, null);
      }

      if ((step & 262144) != 0) {
         doubleVal4 = 24.0;
      }

      if ((step & 524288) != 0) {
         offset = 24;
      }

      if ((step & 1048576) != 0) {
         list2 = CollectionsKt.emptyList();
      }

      if ((step & 2097152) != 0) {
         floatVal2 = 1.75F;
      }

      if ((step & 4194304) != 0) {
         list3 = CollectionsKt.emptyList();
      }

      if ((step & 8388608) != 0) {
         list4 = CollectionsKt.emptyList();
      }

      if ((step & 16777216) != 0) {
         searchBudget = new SearchBudget(0, 0, 0, 7, null);
      }

      this(
         vec,
         vec2,
         pathTravelModes,
         flag,
         floatVal,
         list,
         pathTimingProfile,
         modeWeights,
         walkCosts,
         doubleVal,
         doubleVal2,
         flag2,
         idx,
         index,
         doubleVal3,
         mouseGcdGrid,
         flag3,
         smoothRules,
         doubleVal4,
         offset,
         list2,
         floatVal2,
         list3,
         list4,
         searchBudget
      );
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof PlanRequest)) {
         return false;
      } else {
         PlanRequest planRequest = (PlanRequest)other;
         if (!Objects.equals(this.start, planRequest.start)) {
            return false;
         } else if (!Objects.equals(this.goal, planRequest.goal)) {
            return false;
         } else if (!Objects.equals(this.modes, planRequest.modes)) {
            return false;
         } else if (this.startFlying != planRequest.startFlying) {
            return false;
         } else if (Float.compare(this.radius, planRequest.radius) != 0) {
            return false;
         } else if (!Objects.equals(this.stages, planRequest.stages)) {
            return false;
         } else if (!Objects.equals(this.timing, planRequest.timing)) {
            return false;
         } else if (!Objects.equals(this.weights, planRequest.weights)) {
            return false;
         } else if (!Objects.equals(this.walk, planRequest.walk)) {
            return false;
         } else if (Double.compare(this.etherwarpRange, planRequest.etherwarpRange) != 0) {
            return false;
         } else if (Double.compare(this.etherwarpEyeHeight, planRequest.etherwarpEyeHeight) != 0) {
            return false;
         } else if (this.zpew != planRequest.zpew) {
            return false;
         } else if (this.etherwarpSuccessors != planRequest.etherwarpSuccessors) {
            return false;
         } else if (this.aotvDistance != planRequest.aotvDistance) {
            return false;
         } else if (Double.compare(this.aotvEyeHeight, planRequest.aotvEyeHeight) != 0) {
            return false;
         } else if (!Objects.equals(this.grid, planRequest.grid)) {
            return false;
         } else if (this.smooth != planRequest.smooth) {
            return false;
         } else if (!Objects.equals(this.rules, planRequest.rules)) {
            return false;
         } else if (Double.compare(this.flyMargin, planRequest.flyMargin) != 0) {
            return false;
         } else if (this.maxAnchors != planRequest.maxAnchors) {
            return false;
         } else if (!Objects.equals(this.avoid, planRequest.avoid)) {
            return false;
         } else if (Float.compare(this.takeoffRise, planRequest.takeoffRise) != 0) {
            return false;
         } else if (!Objects.equals(this.noTeleport, planRequest.noTeleport)) {
            return false;
         } else {
            return (Objects.equals(this.blacklisted, planRequest.blacklisted)) && (Objects.equals(this.budget, planRequest.budget));
         }
      }
   }

   @Override
   public String toString() {
      SearchBudget budget2 = this.budget;
      List blacklisted2 = this.blacklisted;
      List noTeleport2 = this.noTeleport;
      float takeoffRise2 = this.takeoffRise;
      List avoid2 = this.avoid;
      int maxAnchors2 = this.maxAnchors;
      double flyMargin2 = this.flyMargin;
      SmoothRules rules2 = this.rules;
      boolean smooth2 = this.smooth;
      MouseGcdGrid grid2 = this.grid;
      double aotvEyeHeight2 = this.aotvEyeHeight;
      int aotvDistance2 = this.aotvDistance;
      int etherwarpSuccessors2 = this.etherwarpSuccessors;
      boolean zpew2 = this.zpew;
      double etherwarpEyeHeight2 = this.etherwarpEyeHeight;
      double etherwarpRange2 = this.etherwarpRange;
      WalkCosts walk2 = this.walk;
      ModeWeights weights2 = this.weights;
      PathTimingProfile timing2 = this.timing;
      List stages2 = this.stages;
      float radius2 = this.radius;
      boolean startFlying2 = this.startFlying;
      PathTravelModes modes2 = this.modes;
      Vec3 goal2 = this.goal;
      Vec3 start2 = this.start;
      return "PlanRequest(start="
         + start2
         + ", goal="
         + goal2
         + ", modes="
         + modes2
         + ", startFlying="
         + startFlying2
         + ", radius="
         + radius2
         + ", stages="
         + stages2
         + ", timing="
         + timing2
         + ", weights="
         + weights2
         + ", walk="
         + walk2
         + ", etherwarpRange="
         + etherwarpRange2
         + ", etherwarpEyeHeight="
         + etherwarpEyeHeight2
         + ", zpew="
         + zpew2
         + ", etherwarpSuccessors="
         + etherwarpSuccessors2
         + ", aotvDistance="
         + aotvDistance2
         + ", aotvEyeHeight="
         + aotvEyeHeight2
         + ", grid="
         + grid2
         + ", smooth="
         + smooth2
         + ", rules="
         + rules2
         + ", flyMargin="
         + flyMargin2
         + ", maxAnchors="
         + maxAnchors2
         + ", avoid="
         + avoid2
         + ", takeoffRise="
         + takeoffRise2
         + ", noTeleport="
         + noTeleport2
         + ", blacklisted="
         + blacklisted2
         + ", budget="
         + budget2
         + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.start.hashCode();
      idx = idx * 31 + this.goal.hashCode();
      idx = idx * 31 + this.modes.hashCode();
      idx = idx * 31 + Boolean.hashCode(this.startFlying);
      idx = idx * 31 + Float.hashCode(this.radius);
      idx = idx * 31 + this.stages.hashCode();
      idx = idx * 31 + this.timing.hashCode();
      idx = idx * 31 + this.weights.hashCode();
      idx = idx * 31 + this.walk.hashCode();
      idx = idx * 31 + Double.hashCode(this.etherwarpRange);
      idx = idx * 31 + Double.hashCode(this.etherwarpEyeHeight);
      idx = idx * 31 + Boolean.hashCode(this.zpew);
      idx = idx * 31 + Integer.hashCode(this.etherwarpSuccessors);
      idx = idx * 31 + Integer.hashCode(this.aotvDistance);
      idx = idx * 31 + Double.hashCode(this.aotvEyeHeight);
      idx = idx * 31 + (this.grid == null ? 0 : this.grid.hashCode());
      idx = idx * 31 + Boolean.hashCode(this.smooth);
      idx = idx * 31 + this.rules.hashCode();
      idx = idx * 31 + Double.hashCode(this.flyMargin);
      idx = idx * 31 + Integer.hashCode(this.maxAnchors);
      idx = idx * 31 + this.avoid.hashCode();
      idx = idx * 31 + Float.hashCode(this.takeoffRise);
      idx = idx * 31 + this.noTeleport.hashCode();
      idx = idx * 31 + this.blacklisted.hashCode();
      return idx * 31 + this.budget.hashCode();
   }

   public final MouseGcdGrid getGrid() {
      return this.grid;
   }

   public final SearchBudget getBudget() {
      return this.budget;
   }

   public final float getTakeoffRise() {
      return this.takeoffRise;
   }

   public final WalkCosts getWalk() {
      return this.walk;
   }

   public final boolean isSmooth() {
      return this.smooth;
   }

   public final List getStages() {
      return this.stages;
   }

   public final double getEtherwarpRange() {
      return this.etherwarpRange;
   }

   public final double getFlyMargin() {
      return this.flyMargin;
   }

   public final int getEtherwarpSuccessors() {
      return this.etherwarpSuccessors;
   }

   public final float getRadius() {
      return this.radius;
   }

   public final List getAvoid() {
      return this.avoid;
   }

   public final List getBlacklisted() {
      return this.blacklisted;
   }

   public final double getEtherwarpEyeHeight() {
      return this.etherwarpEyeHeight;
   }

   public final double getAotvEyeHeight() {
      return this.aotvEyeHeight;
   }

   public final SmoothRules getRules() {
      return this.rules;
   }

   public final Vec3 getGoal() {
      return this.goal;
   }

   public final boolean isZpew() {
      return this.zpew;
   }

   public final PathTimingProfile getTiming() {
      return this.timing;
   }

   public final ModeWeights getWeights() {
      return this.weights;
   }

   public final PathTravelModes getModes() {
      return this.modes;
   }

   public final boolean isStartFlying() {
      return this.startFlying;
   }

   public final int getAotvDistance() {
      return this.aotvDistance;
   }

   public final int getMaxAnchors() {
      return this.maxAnchors;
   }

   public final List getNoTeleport() {
      return this.noTeleport;
   }

   public PlanRequest(Vec3 vec, Vec3 vec2, PathTravelModes pathTravelModes, boolean flag, float floatVal, java.util.List list, PathTimingProfile pathTimingProfile, ModeWeights modeWeights, WalkCosts walkCosts, double doubleVal, double doubleVal2, boolean flag2, int idx, MouseGcdGrid mouseGcdGrid, boolean flag3, SmoothRules smoothRules, float floatVal2, java.util.List list2, java.util.List list3, SearchBudget searchBudget) {
      this(vec, vec2, pathTravelModes, flag, floatVal, list, pathTimingProfile, modeWeights, walkCosts, doubleVal, doubleVal2, flag2, 0, idx, 0.0, mouseGcdGrid, flag3, smoothRules, 0.0, 0, (java.util.List) null, floatVal2, list2, list3, searchBudget, 1855488, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
