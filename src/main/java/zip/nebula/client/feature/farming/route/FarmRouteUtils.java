package zip.nebula.client.feature.farming.route;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import kotlin.Pair;
import kotlin.collections.CollectionsKt;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.rotation.core.Rotation;

import net.minecraft.core.BlockPos;
import zip.nebula.client.feature.farming.macro.FarmSegmentType;
import zip.nebula.client.feature.farming.macro.FarmingInput;
import zip.nebula.client.feature.farming.macro.SkyblockCropType;
public final class FarmRouteUtils {
   public static final String slugifyName(String str) {
      CharSequence text = StringsKt.trim(str).toString().toLowerCase(Locale.ROOT);
      Regex regex = new Regex("[^a-z0-9_-]+");
      String text2 = "-";
      String text3 = regex.replace(text, text2);
      char[] chs = new char[]{'-'};
      return StringsKt.take(StringsKt.trim(text3, chs), 32);
   }

   public static final FarmingPosition toRoutePos(BlockPos pos) {
      return new FarmingPosition(pos.getX(), pos.getY(), pos.getZ());
   }

   public static final FarmingRotation toRoundedRouteRotation(Rotation rotation) {
      return new FarmingRotation(normalizeRoundedYaw(rotation.getYaw()), roundToTenth(RangesKt.coerceIn(rotation.getPitch(), -90.0F, 90.0F)));
   }

   private static final float roundToTenth(float floatVal) {
      return (float)MathKt.roundToInt(floatVal * (float)10) / 10.0F;
   }

   public static final float normalizeRoundedYaw(float floatVal) {
      return Rotation.COMPANION.resolveFactorAlt(roundToTenth(Rotation.COMPANION.resolveFactorAlt(floatVal)));
   }

   public static final FarmSetup transformRoute(FarmSetup farmSetup, FarmingPosition farmingPosition, boolean flag, boolean flag2) {
      FarmingNode farmingNode = (FarmingNode)CollectionsKt.firstOrNull(farmSetup.getNodes());
      if (farmingNode != null) {
         FarmingPosition pos = farmingNode.getPos();
         if (pos != null) {
            FarmingPosition farmingPosition2 = pos;
            Iterable nodes = farmSetup.getNodes();
            Object obj = null;
            Object item2 = null;
            Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(nodes, 10));

            for (Object item : nodes) {
               FarmingNode farmingNode2 = (FarmingNode)item;
               list.add(transformWaypoint(farmingNode2, flag, flag2, farmingPosition, farmingPosition2));
            }

            List list2 = (List)list;
            FarmingPosition rewarp = farmSetup.getRewarp();
            return FarmSetup.copyWithDefaults(
               farmSetup, (String)item2, (SkyblockCropType)obj, list2, rewarp != null ? transformCoord(rewarp, farmingPosition, farmingPosition2, flag, flag2) : null, false, 19, null
            );
         }
      }

      return farmSetup;
   }

   public static final List findDropdownTransitions(FarmSetup farmSetup) {
      Iterable iterable = CollectionsKt.zipWithNext(farmSetup.getNodes());
      Collection list = new ArrayList();

      for (Object item : iterable) {
         Pair pair = (Pair)item;
         FarmingNode farmingNode = (FarmingNode)pair.component1();
         FarmingNode farmingNode2 = (FarmingNode)pair.component2();
         if (isDropdownSegment(farmingNode, farmingNode2)) {
            list.add(item);
         }
      }

      return (List)list;
   }

   public static final FarmSegmentType classifySegment(FarmingNode farmingNode, FarmingNode farmingNode2) {
      return isDropdownSegment(farmingNode, farmingNode2) ? FarmSegmentType.DROPDOWN : FarmSegmentType.LANE;
   }

   private static final boolean isDropdownSegment(FarmingNode farmingNode, FarmingNode farmingNode2) {
      return farmingNode.getPos().getY() > farmingNode2.getPos().getY()
         && (farmingNode.getPos().getX() == farmingNode2.getPos().getX() || farmingNode.getPos().getZ() == farmingNode2.getPos().getZ())
         && Math.abs(farmingNode.getPos().getX() - farmingNode2.getPos().getX())
               + Math.abs(farmingNode.getPos().getZ() - farmingNode2.getPos().getZ())
            <= 4;
   }

   public static final Set sampleFootprintBlocks(Vec3 vec, Vec3 vec2, double doubleVal) {
      LinkedHashSet set = new LinkedHashSet();
      Iterable iterable = CollectionsKt.zipWithNext(expandStepPolyline(vec, vec2));

      for (Object item : iterable) {
         Pair pair = (Pair)item;
         Vec3 vec3 = (Vec3)pair.component1();
         Vec3 vec4 = (Vec3)pair.component2();
         double distance = vec3.distanceTo(vec4);
         int idx = Math.max(1, MathKt.roundToInt(distance * 4.0));
         int index = 0;
         for (; index <= idx; index++) {
               Vec3 vec5 = vec3.lerp(vec4, (double)index / (double)idx);

               for (int i = -1; i < 2; i++) {
                  for (int j = -1; j < 2; j++) {
                     set.add(BlockPos.containing(vec5.x + (double)i * doubleVal, vec5.y - 0.05, vec5.z + (double)j * doubleVal));
                  }
               }

                        }
      }

      return set;
   }

   public static final List expandStepPolyline(Vec3 vec, Vec3 vec2) {
      if (vec.y != vec2.y && (vec.x == vec2.x || vec.z == vec2.z)) {
         Vec3 vec3 = new Vec3(vec2.x, vec.y, vec2.z);
         List list;
         if (!(vec3.distanceTo(vec) <= 1.0E-6) && !(vec3.distanceTo(vec2) <= 1.0E-6)) {
            Vec3[] vecs = new Vec3[]{vec, vec3, vec2};
            list = CollectionsKt.listOf(vecs);
         } else {
            Vec3[] vecs2 = new Vec3[]{vec, vec2};
            list = CollectionsKt.listOf(vecs2);
         }

         return list;
      } else {
         Vec3[] vecs3 = new Vec3[]{vec, vec2};
         return CollectionsKt.listOf(vecs3);
      }
   }

   private static final FarmingPosition transformCoord(FarmingPosition farmingPosition, FarmingPosition farmingPosition2, FarmingPosition farmingPosition3, boolean flag, boolean flag2) {
      return new FarmingPosition(
         farmingPosition2.getX() + (farmingPosition.getX() - farmingPosition3.getX()) * (flag ? -1 : 1),
         farmingPosition2.getY() + farmingPosition.getY() - farmingPosition3.getY(),
         farmingPosition2.getZ() + (farmingPosition.getZ() - farmingPosition3.getZ()) * (flag2 ? -1 : 1)
      );
   }

   private static final FarmingNode transformWaypoint(FarmingNode farmingNode, boolean flag, boolean flag2, FarmingPosition farmingPosition, FarmingPosition farmingPosition2) {
      float yaw = farmingNode.getRotation().getYaw();
      if (flag) {
         yaw = -yaw;
      }

      if (flag2) {
         yaw = 180.0F - yaw;
      }

      return new FarmingNode(
         transformCoord(farmingNode.getPos(), farmingPosition, farmingPosition2, flag, flag2),
         FarmingRotation.copyWithDefaults(farmingNode.getRotation(), normalizeRoundedYaw(yaw), 0.0F, 2, null),
         flag != flag2
            ? FarmingInput.copyWithDefaults(
               farmingNode.getInput(), false, false, farmingNode.getInput().isRight(), farmingNode.getInput().isLeft(), false, false, false, 115, null
            )
            : farmingNode.getInput()
      );
   }
}
