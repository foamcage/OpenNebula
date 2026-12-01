package zip.nebula.client.feature.slayer.hud;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.TimeMark;
import kotlin.time.TimeSource.Monotonic;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.pathfinding.walk.JumpTrajectorySimulator;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class PowerOrbAreaTracker {
   public static final PowerOrbAreaTracker INSTANCE = new PowerOrbAreaTracker();
   public static final Map lookupMap;
   public static final Map primaryLookupMap = new LinkedHashMap();
   public static String text = "";
   public static Set itemSet = SetsKt.emptySet();
   public static int count;

   public final void applyText(String str) {
      PowerOrbAreaTracker.NamedEntry namedEntry = (PowerOrbAreaTracker.NamedEntry)lookupMap.get(str);
      if (namedEntry != null) {
         PowerOrbAreaTracker.NamedEntry namedEntry2 = namedEntry;
         Vec3 vec = MinecraftAccessor.getPlayer().position();
         primaryLookupMap.put(
            namedEntry2.getText(),
            new PowerOrbAreaTracker.PrimaryPositionEntry(
               namedEntry2,
               vec,
               KotlinStdlib.valueTimeMarkBox(KotlinReflectBridge.TimeSource$Monotonic$ValueTimeMark_plus_LRDsOJo(
                     KotlinStdlib.monotonicMarkNow(), namedEntry2.getTimestamp()
                  ))
            )
         );
         String text2 = namedEntry2.getText();
         double value = NebulaRuntime.computeDistance(vec.x, 1);
         double value2 = NebulaRuntime.computeDistance(vec.y, 1);
         double value3 = NebulaRuntime.computeDistance(vec.z, 1);
         int distance = (int)namedEntry2.getDistance();
         double value4 = value3;
         double value5 = value2;
         double value6 = value;
         String text3 = text2;
         NebulaChatLogger.logText("Buff Area", "Area of the " + text3 + " at " + value6 + ", " + value5 + ", " + value4 + ", radius " + distance);
         if (Objects.equals(namedEntry2.getText(), "orb")) {
            text = str;
            itemSet = SequencesKt.toSet(SequencesKt.map(this.resolveSequence(vec), ((kotlin.jvm.functions.Function1) armorStand -> PowerOrbAreaTracker.resolveCount((ArmorStand) armorStand))));
            count = 40;
         }
      }
   }

   public final void processTarget() {
      final kotlin.jvm.functions.Function1 captured1 = primaryPositionEntry -> PowerOrbAreaTracker.hasState((PowerOrbAreaTracker.PrimaryPositionEntry) primaryPositionEntry);
      primaryLookupMap.values().removeIf(((java.util.function.Predicate) arg -> PowerOrbAreaTracker.isTransformCallback(captured1, arg)));
      if (count > 0) {
         int idx = count;
         count = idx + -1;
         Object primaryPositionEntry2 = primaryLookupMap.get("orb");
         if (primaryPositionEntry2 != null) {
            PowerOrbAreaTracker.PrimaryPositionEntry primaryPositionEntry3 = ((PowerOrbAreaTracker.PrimaryPositionEntry) primaryPositionEntry2);
            Sequence sequence = SequencesKt.filter(this.resolveSequence(primaryPositionEntry3.getPosition()), ((kotlin.jvm.functions.Function1) armorStand -> PowerOrbAreaTracker.matchesArmorStand((ArmorStand) armorStand)));
            Iterator it = sequence.iterator();
            if (!it.hasNext()) {
               primaryPositionEntry2 = null;
            } else {
               Object obj = it.next();
               if (!it.hasNext()) {
                  primaryPositionEntry2 = obj;
               } else {
                  ArmorStand armorStand2 = (ArmorStand)obj;
                  double distSq = armorStand2.distanceToSqr(primaryPositionEntry3.getPosition());

                  do {
                     Object item = it.next();
                     ArmorStand armorStand3 = (ArmorStand)item;
                     double distSq2 = armorStand3.distanceToSqr(primaryPositionEntry3.getPosition());
                     if (Double.compare(distSq, distSq2) > 0) {
                        obj = item;
                        distSq = distSq2;
                     }
                  } while (it.hasNext());

                  primaryPositionEntry2 = obj;
               }
            }

            Object armorStand4 = (primaryPositionEntry2);
            if (armorStand4 == null) {
               if (count == 0) {
                  NebulaChatLogger.logText("Buff Area", "The orb's stand didn't show up, its area stays where the orb was used");
               }
            } else {
               count = 0;
               primaryPositionEntry3.setArmorStand(((ArmorStand) armorStand4));
               double value = NebulaRuntime.computeDistance(((ArmorStand) armorStand4).getX(), 1);
               double value2 = NebulaRuntime.computeDistance(((ArmorStand) armorStand4).getY(), 1);
               double value3 = NebulaRuntime.computeDistance(((ArmorStand) armorStand4).getZ(), 1);
               double value4 = NebulaRuntime.computeDistance(((ArmorStand) armorStand4).position().distanceTo(primaryPositionEntry3.getPosition()), 1);
               double value5 = value3;
               double value6 = value2;
               double value7 = value;
               NebulaChatLogger.logText(
                  "Buff Area", "Stand of the orb at " + value7 + ", " + value6 + ", " + value5 + ", " + value4 + " from where it was used"
               );
            }
         }
      }
   }

   public final void resetState() {
      primaryLookupMap.clear();
      count = 0;
   }

   public final double resolveDistance(Vec3 vec) {
      Iterator it = primaryLookupMap.values().iterator();
      Double value;
      if (!it.hasNext()) {
         value = null;
      } else {
         PowerOrbAreaTracker.PrimaryPositionEntry primaryPositionEntry = (PowerOrbAreaTracker.PrimaryPositionEntry)it.next();
         double value2 = primaryPositionEntry.getPositionAlt().distanceTo(vec) - primaryPositionEntry.getNestedState().getPrimaryDistance();

         while (it.hasNext()) {
            PowerOrbAreaTracker.PrimaryPositionEntry primaryPositionEntry2 = (PowerOrbAreaTracker.PrimaryPositionEntry)it.next();
            double value3 = primaryPositionEntry2.getPositionAlt().distanceTo(vec) - primaryPositionEntry2.getNestedState().getPrimaryDistance();
            value2 = Math.max(value2, value3);
         }

         value = value2;
      }

      return value != null ? RangesKt.coerceAtLeast(value.doubleValue(), 0.0) : 0.0;
   }

   public final String formatText(Vec3 vec) {
      return KotlinStringUtils.joinToString(primaryLookupMap.values(), "", ((kotlin.jvm.functions.Function1) primaryPositionEntry -> PowerOrbAreaTracker.resolveCharSequence(vec, (PowerOrbAreaTracker.PrimaryPositionEntry) primaryPositionEntry)));
   }

   private Sequence resolveSequence(Vec3 vec) {
      double value = 8.0;
      AABB bounds = new AABB(
         vec.x - value - (double)1,
         vec.y - value - (double)1,
         vec.z - value - (double)1,
         vec.x + value + (double)1,
         vec.y + value + (double)1,
         vec.z + value + (double)1
      );
      Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
      return SequencesKt.filter(
         SequencesKt.filter(SequencesKt.filter(sequence, PowerOrbAreaTracker.Holder.INSTANCE), new PowerOrbAreaTracker.PositionEntry(vec, value)),
         ((kotlin.jvm.functions.Function1) armorStand -> PowerOrbAreaTracker.isArmorStand((ArmorStand) armorStand))
      );
   }

   public static final int resolveCount(ArmorStand armorStand) {
      return armorStand.getId();
   }

   public static final boolean hasState(PowerOrbAreaTracker.PrimaryPositionEntry primaryPositionEntry) {
      return primaryPositionEntry.getStartTimeMark().hasPassedNow();
   }

   public static final boolean isTransformCallback(Function1 callback, Object obj) {
      return (Boolean)callback.invoke(obj);
   }

   public static final boolean matchesArmorStand(ArmorStand armorStand) {
      return !itemSet.contains(armorStand.getId());
   }

   public static final CharSequence resolveCharSequence(Vec3 vec, PowerOrbAreaTracker.PrimaryPositionEntry primaryPositionEntry) {
      String text2 = primaryPositionEntry.getNestedState().getText();
      double value = NebulaRuntime.computeDistance(primaryPositionEntry.getPositionAlt().distanceTo(vec), 1);
      int distance = (int)primaryPositionEntry.getNestedState().getDistance();
      double value2 = value;
      String str = text2;
      return ", " + str + " " + value2 + " of " + distance;
   }

   public static final boolean isArmorStand(ArmorStand armorStand) {
      return Objects.equals(SkyBlockItemUtils.resolveText(armorStand.getItemBySlot(EquipmentSlot.HEAD)), text) || JumpTrajectorySimulator.INSTANCE.hasArmorStand(armorStand);
   }

   static {
      Pair[] pairs = new Pair[]{
         TuplesKt.to("RADIANT_POWER_ORB", new PowerOrbAreaTracker.NamedEntry("orb", 18.0, 12.0, DurationKt.toDuration(30, DurationUnit.SECONDS), null)),
         TuplesKt.to("MANA_FLUX_POWER_ORB", new PowerOrbAreaTracker.NamedEntry("orb", 18.0, 12.0, DurationKt.toDuration(30, DurationUnit.SECONDS), null)),
         TuplesKt.to("OVERFLUX_POWER_ORB", new PowerOrbAreaTracker.NamedEntry("orb", 18.0, 12.0, DurationKt.toDuration(60, DurationUnit.SECONDS), null)),
         TuplesKt.to("PLASMAFLUX_POWER_ORB", new PowerOrbAreaTracker.NamedEntry("orb", 20.0, 14.0, DurationKt.toDuration(60, DurationUnit.SECONDS), null)),
         TuplesKt.to("WARNING_FLARE", new PowerOrbAreaTracker.NamedEntry("flare", 40.0, 30.0, DurationKt.toDuration(180, DurationUnit.SECONDS), null)),
         TuplesKt.to("ALERT_FLARE", new PowerOrbAreaTracker.NamedEntry("flare", 40.0, 30.0, DurationKt.toDuration(180, DurationUnit.SECONDS), null)),
         TuplesKt.to("SOS_FLARE", new PowerOrbAreaTracker.NamedEntry("flare", 40.0, 30.0, DurationKt.toDuration(180, DurationUnit.SECONDS), null))
      };
      lookupMap = MapsKt.mapOf(pairs);
   }

   public static final class NamedEntry {
      public final String text;
      public final double distance;
      public final double primaryDistance;
      public final long timestamp;

      public NamedEntry(String text2, double distance2, double primaryDistance2, long timestamp2) {
         this.text = text2;
         this.distance = distance2;
         this.primaryDistance = primaryDistance2;
         this.timestamp = timestamp2;
      }

      public final String getText() {
         return this.text;
      }

      public final double getDistance() {
         return this.distance;
      }

      public final double getPrimaryDistance() {
         return this.primaryDistance;
      }

      public final long getTimestamp() {
         return this.timestamp;
      }

      public NamedEntry(String str, double doubleVal, double doubleVal2, long longVal, DefaultConstructorMarker defaultMarker) {
         this(str, doubleVal, doubleVal2, longVal);
      }
   }

   public static final class PositionEntry implements Function1 {
      public final Vec3 position;
      public final double distance;

      public PositionEntry(Vec3 position2, double distance2) {
         this.position = position2;
         this.distance = distance2;
      }

      public final Boolean resolveActive(Entity entity) {
         return entity.position().distanceTo(this.position) < this.distance;
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveActive((Entity)obj);
      }
   }

   public static final class PrimaryPositionEntry {
      public final PowerOrbAreaTracker.NamedEntry nestedState;
      public final Vec3 position;
      public final TimeMark startTimeMark;
      public ArmorStand armorStand;

      public PrimaryPositionEntry(PowerOrbAreaTracker.NamedEntry nestedState2, Vec3 position2, TimeMark startTimeMark2) {
         this.nestedState = nestedState2;
         this.position = position2;
         this.startTimeMark = startTimeMark2;
      }

      public final PowerOrbAreaTracker.NamedEntry getNestedState() {
         return this.nestedState;
      }

      public final Vec3 getPosition() {
         return this.position;
      }

      public final TimeMark getStartTimeMark() {
         return this.startTimeMark;
      }

      public final void setArmorStand(ArmorStand armorStand2) {
         this.armorStand = armorStand2;
      }

      public final Vec3 getPositionAlt() {
         if (this.armorStand != null) {
            Vec3 vec = this.armorStand.position();
            if (vec != null) {
               return vec;
            }
         }

         return this.position;
      }
   }

   public static final class Holder implements Function1 {
      public static final PowerOrbAreaTracker.Holder INSTANCE = new PowerOrbAreaTracker.Holder();

      public final Boolean resolveActive(Object obj) {
         return obj instanceof ArmorStand;
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveActive(obj);
      }
   }
}
