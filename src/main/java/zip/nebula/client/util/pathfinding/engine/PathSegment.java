package zip.nebula.client.util.pathfinding.engine;

import java.util.List;
import java.util.Objects;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.util.pathfinding.search.PathSearchStatus;
import zip.nebula.client.util.pathfinding.walk.WalkPath;
public abstract class PathSegment {
   public static final int STABILITY_FLAGS;
   public static int segmentGuardToken;

   public static void setSegmentGuardToken(int idx) {
      segmentGuardToken = idx;
   }

   public PathSegment() {
   }

   public PathSegment(DefaultConstructorMarker defaultMarker) {
      this();
   }

   static {
      if (getSegmentGuardToken() == 0) {
         setSegmentGuardToken(50);
      }

      STABILITY_FLAGS = 8;
   }

   public static int getSegmentGuardToken() {
      return segmentGuardToken;
   }


   public static final class Fly extends PathSegment {
      public final List points;
      public final boolean takeoff;
      public final boolean land;

      public final boolean isLand() {
         return this.land;
      }

      public static PathSegment.Fly copyWithDefaults(PathSegment.Fly fly, List list, boolean flag, boolean flag2, int idx, Object obj) {
         if ((idx & 1) != 0) {
            list = fly.points;
         }

         if ((idx & 2) != 0) {
            flag = fly.takeoff;
         }

         if ((idx & 4) != 0) {
            flag2 = fly.land;
         }

         return fly.copy(list, flag, flag2);
      }

      public final boolean isTakeoff() {
         return this.takeoff;
      }

      public final PathSegment.Fly copy(List list, boolean flag, boolean flag2) {
         return new PathSegment.Fly(list, flag, flag2);
      }

      public Fly(List points2, boolean takeoff2, boolean land2) {
         super(null);
         this.points = points2;
         this.takeoff = takeoff2;
         this.land = land2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof PathSegment.Fly)) {
            return false;
         } else {
            PathSegment.Fly fly = (PathSegment.Fly)other;
            if (!Objects.equals(this.points, fly.points)) {
               return false;
            } else {
               return !(this.takeoff != fly.takeoff) && (this.land == fly.land);
            }
         }
      }

      @Override
      public String toString() {
         boolean land2 = this.land;
         boolean takeoff2 = this.takeoff;
         List points2 = this.points;
         return "Fly(points=" + points2 + ", takeoff=" + takeoff2 + ", land=" + land2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.points.hashCode();
         idx = idx * 31 + Boolean.hashCode(this.takeoff);
         return idx * 31 + Boolean.hashCode(this.land);
      }

      public final List getPoints() {
         return this.points;
      }
   }

   public static final class Etherwarp extends PathSegment {
      public final List teleports;

      public final List getTeleports() {
         return this.teleports;
      }

      public Etherwarp(List teleports2) {
         super(null);
         this.teleports = teleports2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof PathSegment.Etherwarp)) {
            return false;
         } else {
            PathSegment.Etherwarp etherwarp = (PathSegment.Etherwarp)other;
            return Objects.equals(this.teleports, etherwarp.teleports);
         }
      }

      @Override
      public String toString() {
         return "Etherwarp(teleports=" + this.teleports + ")";
      }

      @Override
      public int hashCode() {
         return this.teleports.hashCode();
      }
   }

   public static final class Aotv extends PathSegment {
      public final List teleports;

      public final List getTeleports() {
         return this.teleports;
      }

      public Aotv(List teleports2) {
         super(null);
         this.teleports = teleports2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof PathSegment.Aotv)) {
            return false;
         } else {
            PathSegment.Aotv aotv = (PathSegment.Aotv)other;
            return Objects.equals(this.teleports, aotv.teleports);
         }
      }

      @Override
      public String toString() {
         return "Aotv(teleports=" + this.teleports + ")";
      }

      @Override
      public int hashCode() {
         return this.teleports.hashCode();
      }
   }

   public static final class Walk extends PathSegment {
      public final List points;
      public final List raw;
      public final List jumps;
      public final List times;
      public final WalkPath pathResult;

      public final List getRaw() {
         return this.raw;
      }

      public final WalkPath getPathResult() {
         return this.pathResult;
      }

      public final List getPoints() {
         return this.points;
      }

      public final List getJumps() {
         return this.jumps;
      }

      public Walk(List points2, List raw2, List jumps2, List times2) {
         super(null);
         this.points = points2;
         this.raw = raw2;
         this.jumps = jumps2;
         this.times = times2;
         this.pathResult = new WalkPath(PathSearchStatus.FOUND, 0.0F, 0, this.points, this.raw, this.jumps, this.times);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof PathSegment.Walk)) {
            return false;
         } else {
            PathSegment.Walk walk = (PathSegment.Walk)other;
            if (!Objects.equals(this.points, walk.points)) {
               return false;
            } else if (!Objects.equals(this.raw, walk.raw)) {
               return false;
            } else {
               return (Objects.equals(this.jumps, walk.jumps)) && (Objects.equals(this.times, walk.times));
            }
         }
      }

      @Override
      public String toString() {
         List times2 = this.times;
         List jumps2 = this.jumps;
         List raw2 = this.raw;
         List points2 = this.points;
         return "Walk(points=" + points2 + ", raw=" + raw2 + ", jumps=" + jumps2 + ", times=" + times2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.points.hashCode();
         idx = idx * 31 + this.raw.hashCode();
         idx = idx * 31 + this.jumps.hashCode();
         return idx * 31 + this.times.hashCode();
      }
   }
}
