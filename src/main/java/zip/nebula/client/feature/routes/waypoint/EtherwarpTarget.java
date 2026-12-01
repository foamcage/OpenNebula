package zip.nebula.client.feature.routes.waypoint;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.io.LittleEndianByteWriter;
import zip.nebula.client.util.pathfinding.engine.PathSegment;
import net.minecraft.core.BlockPos;
public final class EtherwarpTarget {
   public final List blocks;
   public final List regions;
   public final float preferLow;
   public final Vec3 center;
   public final float preferCenter;

   public EtherwarpTarget(List blocks2, List regions2, float preferLow2, Vec3 center2, float preferCenter2) {
      this.blocks = blocks2;
      this.regions = regions2;
      this.preferLow = preferLow2;
      this.center = center2;
      this.preferCenter = preferCenter2;
   }

   public EtherwarpTarget(List list, List list2, float floatVal, Vec3 vec, float floatVal2, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 1) != 0) {
         list = CollectionsKt.emptyList();
      }

      if ((idx & 2) != 0) {
         list2 = CollectionsKt.emptyList();
      }

      if ((idx & 4) != 0) {
         floatVal = 0.0F;
      }

      if ((idx & 8) != 0) {
         vec = null;
      }

      if ((idx & 16) != 0) {
         floatVal2 = 0.0F;
      }

      this(list, list2, floatVal, vec, floatVal2);
   }

   public final List getBlocks() {
      return this.blocks;
   }

   public final List getRegions() {
      return this.regions;
   }

   public final void writeToBuffer(LittleEndianByteWriter littleEndianByteWriter2) {
      littleEndianByteWriter2.resolveCollection(this.blocks, ((kotlin.jvm.functions.Function2) (littleEndianByteWriter, pos) -> EtherwarpTarget.writeBlockPos((LittleEndianByteWriter) littleEndianByteWriter, (BlockPos) pos)));
      littleEndianByteWriter2.resolveCollection(this.regions, ((kotlin.jvm.functions.Function2) (littleEndianByteWriter, bounds) -> EtherwarpTarget.writeRegionBox((LittleEndianByteWriter) littleEndianByteWriter, (AABB) bounds)));
      littleEndianByteWriter2.resolveFactor(this.preferLow);
      littleEndianByteWriter2.resolveEnabled(this.center != null);
      if (this.center != null) {
         Vec3 center2 = this.center;
         littleEndianByteWriter2.resolvePosition(center2);
      }

      littleEndianByteWriter2.resolveFactor(this.preferCenter);
   }

   @Override
   public String toString() {
      float preferCenter2 = this.preferCenter;
      Vec3 center2 = this.center;
      float preferLow2 = this.preferLow;
      List regions2 = this.regions;
      List blocks2 = this.blocks;
      return "EtherwarpTarget(blocks=" + blocks2 + ", regions=" + regions2 + ", preferLow=" + preferLow2 + ", center=" + center2 + ", preferCenter=" + preferCenter2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.blocks.hashCode();
      idx = idx * 31 + this.regions.hashCode();
      idx = idx * 31 + Float.hashCode(this.preferLow);
      idx = idx * 31 + (this.center == null ? 0 : this.center.hashCode());
      return idx * 31 + Float.hashCode(this.preferCenter);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof EtherwarpTarget)) {
         return false;
      } else {
         EtherwarpTarget etherwarpTarget = (EtherwarpTarget)other;
         if (!Objects.equals(this.blocks, etherwarpTarget.blocks)) {
            return false;
         } else if (!Objects.equals(this.regions, etherwarpTarget.regions)) {
            return false;
         } else if (Float.compare(this.preferLow, etherwarpTarget.preferLow) != 0) {
            return false;
         } else {
            return (Objects.equals(this.center, etherwarpTarget.center)) && (Float.compare(this.preferCenter, etherwarpTarget.preferCenter) == 0);
         }
      }
   }

   public EtherwarpTarget() {
      this(null, null, 0.0F, null, 0.0F, 31, null);
   }

   public static final Unit writeBlockPos(LittleEndianByteWriter littleEndianByteWriter, BlockPos pos) {
      littleEndianByteWriter.resolveBlockPos(pos);
      return Unit.INSTANCE;
   }

   public static final Unit writeRegionBox(LittleEndianByteWriter littleEndianByteWriter, AABB bounds) {
      littleEndianByteWriter.resolveBoundingBox(bounds);
      return Unit.INSTANCE;
   }

   public EtherwarpTarget(java.util.List list, java.util.List list2) {
      this(list, list2, 0.0F, (Vec3) null, 0.0F, 28, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public EtherwarpTarget(java.util.List list) {
      this(list, (java.util.List) null, 0.0F, (Vec3) null, 0.0F, 30, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public EtherwarpTarget(java.util.List list, float floatVal, Vec3 vec, float floatVal2) {
      this((java.util.List) null, list, floatVal, vec, floatVal2, 1, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
