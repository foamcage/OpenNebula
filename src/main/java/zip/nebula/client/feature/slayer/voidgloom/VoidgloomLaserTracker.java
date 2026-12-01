package zip.nebula.client.feature.slayer.voidgloom;

import androidx.compose.runtime.internal.StabilityInferred;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.ranges.RangesKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.ServerTickClock;

import zip.nebula.client.feature.slayer.VoidgloomBossTracker;
import zip.nebula.client.feature.slayer.VoidgloomSlayerMacroFeature;
public final class VoidgloomLaserTracker {
   public static final VoidgloomLaserTracker INSTANCE = new VoidgloomLaserTracker();
   public static VoidgloomLaserTracker.PrimaryStateData nestedState;
   public static VoidgloomLaserTracker.PrimaryStateData primaryNestedState;
   public static VoidgloomLaserTracker.StateData secondaryNestedState;
   public static Long timestamp;
   public static Long primaryTimestamp;
   public static boolean enabled;

   public final VoidgloomLaserTracker.PrimaryStateData getNestedState() {
      return nestedState;
   }

   public final VoidgloomLaserTracker.PrimaryStateData getPrimaryNestedState() {
      return primaryNestedState;
   }

   public final List getItems() {
      VoidgloomLaserTracker.PrimaryStateData[] primaryStateDatas = new VoidgloomLaserTracker.PrimaryStateData[]{nestedState, primaryNestedState};
      return CollectionsKt.listOfNotNull(primaryStateDatas);
   }

   public final Long getTimestamp() {
      return VoidgloomBossTracker.INSTANCE.getCurrentUnknownOption() == VoidgloomBossTracker.UnknownOption.BEAMS
         ? 125L - (ServerTickClock.INSTANCE.getTimestamp() - VoidgloomBossTracker.INSTANCE.getTimestamp())
         : null;
   }

   public final boolean isState() {
      Long timestamp2 = this.getTimestamp();
      return timestamp2 != null && timestamp2 <= 5L;
   }

   public final void processTarget() {
      List items = VoidgloomBossTracker.INSTANCE.getItems();
      if (!items.isEmpty()) {
         this.processItems(items);
      }

      this.processTargetPrimary();
      Long timestamp2 = this.getTimestamp();
      long val;
      if (timestamp2 != null) {
         long val2 = timestamp2.longValue();
         val = ServerTickClock.INSTANCE.getTimestampAlt() + val2 + 3L;
      } else {
         val = Long.MAX_VALUE;
      }

      long val3 = val;
      nestedState = secondaryNestedState != null ? secondaryNestedState.createTimestamp(val3) : null;
      primaryNestedState = this.resolveTarget();
      this.processTargetSecondary();
   }

   public final void applyWorldRenderer(Render3DEvent render3DEvent) {
      double value = (double)ServerTickClock.INSTANCE.getTimestampAlt() + (double)render3DEvent.getTickDelta();

      for (VoidgloomLaserTracker.PrimaryStateData primaryStateData : ((Iterable<VoidgloomLaserTracker.PrimaryStateData>)(this.getItems()))) {
         Color color = primaryStateData == primaryNestedState ? Color.ORANGE : Color.RED;
         Color color2 = ColorUtil.withAlpha(color, 200);
         Iterator it = primaryStateData.resolveItems(value).iterator();

         while (it.hasNext()) {
            double value2 = ((Number)it.next()).doubleValue();
            double value3 = Math.cos(Math.toRadians(value2));
            double value4 = Math.sin(Math.toRadians(value2));

            for (int i = 0; i < 3; i++) {
               double value5 = primaryStateData.getSecondaryDistance() + 0.425 + (double)i * 1.4;
               Vec3[] vecs = new Vec3[]{
                  new Vec3(primaryStateData.getDistance() + value3, value5, primaryStateData.getPrimaryDistance() + value4),
                  new Vec3(primaryStateData.getDistance() + value3 * 25.0, value5, primaryStateData.getPrimaryDistance() + value4 * 25.0)
               };
               WorldRender3D.INSTANCE.handleRenderDEventAlt(render3DEvent, CollectionsKt.listOf(vecs), color2, 2.0, false);
            }
         }
      }
   }

   public final void resetState() {
      nestedState = null;
      primaryNestedState = null;
      secondaryNestedState = null;
      timestamp = null;
      primaryTimestamp = null;
      enabled = false;
   }

   private void processItems(List list) {
      long timestampAlt = ServerTickClock.INSTANCE.getTimestampAlt();
      Iterable iterable = list;
      double value = 0.0;

      for (Object item : iterable) {
         Guardian guardian = (Guardian)item;
         double x = guardian.getX();
         value += x;
      }

      double value2 = value / (double)list.size();
      Iterable iterable2 = list;
      double value3 = 0.0;

      for (Object item2 : iterable2) {
         Guardian guardian2 = (Guardian)item2;
         double z = guardian2.getZ();
         value3 += z;
      }

      double value4 = value3 / (double)list.size();
      Iterator it = list.iterator();
      if (!it.hasNext()) {
         throw new NoSuchElementException();
      } else {
         Guardian guardian3 = (Guardian)it.next();
         double y = guardian3.getY();

         while (it.hasNext()) {
            Guardian guardian4 = (Guardian)it.next();
            double y2 = guardian4.getY();
            y = Math.min(y, y2);
         }

         Iterable iterable3 = list;
         Iterator it2 = iterable3.iterator();
         if (!it2.hasNext()) {
            throw new NoSuchElementException();
         } else {
            Object obj = it2.next();
            Object item3;
            if (!it2.hasNext()) {
               item3 = obj;
            } else {
               Guardian guardian5 = (Guardian)obj;
               int id = guardian5.getId();

               do {
                  Object item4 = it2.next();
                  Guardian guardian6 = (Guardian)item4;
                  int id2 = guardian6.getId();
                  if (id > id2) {
                     obj = item4;
                     id = id2;
                  }
               } while (it2.hasNext());

               item3 = obj;
            }

            LivingEntity activeAttackTarget = ((Guardian)item3).getActiveAttackTarget();
            double value5 = Mth.positiveModulo(Math.toDegrees(Math.atan2(activeAttackTarget.getZ() - value4, activeAttackTarget.getX() - value2)), 90.0);
            item3 = secondaryNestedState;
            if (secondaryNestedState == null) {
               VoidgloomLaserTracker.StateData stateData = new VoidgloomLaserTracker.StateData(timestampAlt, value5, value2, value4, y);
               secondaryNestedState = stateData;
               item3 = VoidgloomSlayerMacroFeature.INSTANCE.getMacroName();
               double value6 = NebulaRuntime.computeDistance(
                  Math.hypot(MinecraftAccessor.getPlayer().getX() - value2, MinecraftAccessor.getPlayer().getZ() - value4), 1
               );
               double value7 = NebulaRuntime.computeDistance(value5, 1);
               double value8 = NebulaRuntime.computeDistance(INSTANCE.resolveDistance(), 1);
               double value9 = value7;
               double value10 = value6;
               NebulaChatLogger.logText((String)item3, "Own laser seen " + value10 + " away at phase " + value9 + ", lag " + value8 + "t");
               item3 = stateData;
            }

            VoidgloomLaserTracker.StateData stateData2 = (VoidgloomLaserTracker.StateData)item3;
            stateData2.processDistance(value5, timestampAlt);
            stateData2.setPrimaryDistance(value2);
            stateData2.setSecondaryDistance(value4);
            stateData2.setAlternateDistance(y);
            timestamp = timestampAlt;
         }
      }
   }

   private double resolveDistance() {
      return ServerTickClock.INSTANCE.getDistance() + 1.6;
   }

   private void processTargetPrimary() {
      if (secondaryNestedState != null) {
         VoidgloomLaserTracker.StateData stateData = secondaryNestedState;
         long val = ServerTickClock.INSTANCE.getTimestampAlt() - stateData.getPrimaryTimestamp();
         boolean flag = val > 0L && stateData.getPrimaryTimestamp() - stateData.getTimestamp() >= 120L;
         if (val > 10L || flag) {
            NebulaChatLogger.logText(
               VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), "Own laser ended after " + (stateData.getPrimaryTimestamp() - stateData.getTimestamp()) + "t"
            );
            secondaryNestedState = null;
         }
      }
   }

   private VoidgloomLaserTracker.PrimaryStateData resolveTarget() {
      EnderMan enderMan = VoidgloomBossTracker.INSTANCE.getEnderMan();
      if (enderMan == null) {
         return null;
      } else {
         EnderMan enderMan2 = enderMan;
         if (nestedState != null) {
            return null;
         } else {
            VoidgloomBossTracker.TimestampHolderPrimary timestampHolderPrimary = VoidgloomBossTracker.INSTANCE.getTimestampHolderPrimary();
            if (timestampHolderPrimary == null) {
               return null;
            } else {
               VoidgloomBossTracker.TimestampHolderPrimary timestampHolderPrimary2 = timestampHolderPrimary;
               Long val = timestamp;
               if (val != null && val >= timestampHolderPrimary2.getTimestamp()) {
                  return null;
               } else {
                  long val2 = timestampHolderPrimary2.getTimestampPrimary() + 39L - ServerTickClock.INSTANCE.getTimestamp();
                  if (val2 < -15L) {
                     return null;
                  } else {
                     long val3 = ServerTickClock.INSTANCE.getTimestampAlt() + val2;
                     Long val4 = primaryTimestamp;
                     long timestamp2 = timestampHolderPrimary2.getTimestamp();
                     if (val4 == null || val4 != timestamp2) {
                        primaryTimestamp = timestampHolderPrimary2.getTimestamp();
                        String macroName = VoidgloomSlayerMacroFeature.INSTANCE.getMacroName();
                        double value = NebulaRuntime.computeDistance(timestampHolderPrimary2.getDistance(), 1);
                        String str = timestampHolderPrimary2.isEnabled() ? ", final window" : "";
                        double value2 = value;
                        NebulaChatLogger.logText(macroName, "Own laser expected in " + val2 + "t (mounted at " + value2 + "%" + str + ")");
                     }

                     return new VoidgloomLaserTracker.PrimaryStateData(enderMan2.getX(), enderMan2.getZ(), enderMan2.getY(), true, val3, 0.0, val3, 1.9, val3 + 125L + 3L);
                  }
               }
            }
         }
      }
   }

   private void processTargetSecondary() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      VoidgloomLaserTracker.PrimaryStateData primaryStateData = nestedState;
      boolean flag = (primaryStateData != null) && (primaryStateData.isDistance(player.getX(), player.getZ(), player.getY(), ServerTickClock.INSTANCE.getTimestampAlt(), 0.0));
      if (flag != enabled) {
         enabled = flag;
         if (primaryStateData != null && flag) {
            NebulaChatLogger.logText(
               VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(),
               "Laser touch predicted on the server (feet +" + NebulaRuntime.computeDistance(player.getY() - primaryStateData.getSecondaryDistance(), 1) + ")"
            );
         }
      }
   }

   public static final double resolveDistance(VoidgloomLaserTracker voidgloomLaserTracker) {
      return voidgloomLaserTracker.resolveDistance();
   }

   public static final class StateData {
      public final long timestamp;
      public double distance;
      public double primaryDistance;
      public double secondaryDistance;
      public double alternateDistance;
      public long primaryTimestamp;
      public double fallbackDistance;

      public StateData(long timestamp2, double distance2, double primaryDistance2, double secondaryDistance2, double alternateDistance2) {
         this.timestamp = timestamp2;
         this.distance = distance2;
         this.primaryDistance = primaryDistance2;
         this.secondaryDistance = secondaryDistance2;
         this.alternateDistance = alternateDistance2;
         this.primaryTimestamp = this.timestamp;
      }

      public final long getTimestamp() {
         return this.timestamp;
      }

      public final void setPrimaryDistance(double primaryDistance2) {
         this.primaryDistance = primaryDistance2;
      }

      public final void setSecondaryDistance(double secondaryDistance2) {
         this.secondaryDistance = secondaryDistance2;
      }

      public final void setAlternateDistance(double alternateDistance2) {
         this.alternateDistance = alternateDistance2;
      }

      public final long getPrimaryTimestamp() {
         return this.primaryTimestamp;
      }

      public final void processDistance(double distance2, long primaryTimestamp2) {
         this.fallbackDistance = this.fallbackDistance + Mth.wrapDegrees((distance2 - this.distance) * 4.0) / 4.0;
         this.distance = distance2;
         this.primaryTimestamp = primaryTimestamp2;
      }

      public final VoidgloomLaserTracker.PrimaryStateData createTimestamp(long longVal) {
         return new VoidgloomLaserTracker.PrimaryStateData(this.primaryDistance, this.secondaryDistance, this.alternateDistance, false, this.timestamp, this.distance, this.primaryTimestamp, this.resolveDistance(), longVal);
      }

      private double resolveDistance() {
         long val = this.primaryTimestamp - this.timestamp;
         return val < 10L ? 1.9 : RangesKt.coerceIn(this.fallbackDistance / (double)val, 1.4, 2.5);
      }
   }

   public static final class PrimaryStateData {
      public final double distance;
      public final double primaryDistance;
      public final double secondaryDistance;
      public final long timestamp;
      public final double alternateDistance;
      public final long primaryTimestamp;
      public final double fallbackDistance;
      public final long secondaryTimestamp;
      public final double extendedDistance;
      public final double internalDistance;
      public final double directDistance;
      public final double cachedDistance;

      public PrimaryStateData(double distance2, double primaryDistance2, double secondaryDistance2, boolean flag, long timestamp2, double alternateDistance2, long primaryTimestamp2, double fallbackDistance2, long secondaryTimestamp2) {
         this.distance = distance2;
         this.primaryDistance = primaryDistance2;
         this.secondaryDistance = secondaryDistance2;
         this.timestamp = timestamp2;
         this.alternateDistance = alternateDistance2;
         this.primaryTimestamp = primaryTimestamp2;
         this.fallbackDistance = fallbackDistance2;
         this.secondaryTimestamp = secondaryTimestamp2;
         this.extendedDistance = VoidgloomLaserTracker.resolveDistance(VoidgloomLaserTracker.INSTANCE);
         this.internalDistance = flag ? 4.0 : 2.0;
         this.directDistance = flag ? 1.7 : 0.7;
         this.cachedDistance = (double)this.timestamp - this.extendedDistance - this.internalDistance;
      }

      public final double getDistance() {
         return this.distance;
      }

      public final double getPrimaryDistance() {
         return this.primaryDistance;
      }

      public final double getSecondaryDistance() {
         return this.secondaryDistance;
      }

      public final double getCachedDistance() {
         return this.cachedDistance;
      }

      public final double computeDistance(double doubleVal, double doubleVal2) {
         return Math.hypot(doubleVal - this.distance, doubleVal2 - this.primaryDistance);
      }

      public final double computeDistancePrimary(double doubleVal, double doubleVal2) {
         return Math.toDegrees(Math.atan2(doubleVal2 - this.primaryDistance, doubleVal - this.distance));
      }

      public final double computeDistance(double doubleVal) {
         return doubleVal <= this.directDistance ? 45.0 : Math.toDegrees(Math.asin(this.directDistance / doubleVal));
      }

      public final boolean isDistance(double doubleVal, double doubleVal2) {
         return doubleVal <= 25.7 && doubleVal2 <= this.secondaryDistance + 3.3 && doubleVal2 + 1.8 >= this.secondaryDistance;
      }

      public final boolean isDistance(double doubleVal, double doubleVal2, long longVal, double doubleVal3) {
         return this.isDistancePrimary((double)longVal, doubleVal3) && this.resolveDistance(doubleVal, (double)longVal, doubleVal3) <= doubleVal2;
      }

      public static boolean invokeWithDefaults(VoidgloomLaserTracker.PrimaryStateData primaryStateData, double doubleVal, double doubleVal2, long longVal, double doubleVal3, int idx, Object obj) {
         if ((idx & 8) != 0) {
            doubleVal3 = primaryStateData.internalDistance;
         }

         return primaryStateData.isDistance(doubleVal, doubleVal2, longVal, doubleVal3);
      }

      public final boolean isDistance(double doubleVal, double doubleVal2, double doubleVal3, long longVal, double doubleVal4) {
         double value = this.computeDistance(doubleVal, doubleVal2);
         return this.isDistance(value, doubleVal3) && this.isDistance(this.computeDistancePrimary(doubleVal, doubleVal2), this.computeDistance(value), longVal, doubleVal4);
      }

      public static boolean invokeWithDefaults(VoidgloomLaserTracker.PrimaryStateData primaryStateData, double doubleVal, double doubleVal2, double doubleVal3, long longVal, double doubleVal4, int idx, Object obj) {
         if ((idx & 16) != 0) {
            doubleVal4 = primaryStateData.internalDistance;
         }

         return primaryStateData.isDistance(doubleVal, doubleVal2, doubleVal3, longVal, doubleVal4);
      }

      public final double resolveDistance(double doubleVal, double doubleVal2, double doubleVal3, long longVal) {
         double value = this.computeDistance(doubleVal, doubleVal2);
         if (!this.isDistance(value, doubleVal3)) {
            return Double.MAX_VALUE;
         } else {
            double value2 = Math.max((double)longVal, this.cachedDistance);
            double value3 = this.computeDistance(value);
            double value4 = this.resolveDistance(this.computeDistancePrimary(doubleVal, doubleVal2), value2, this.internalDistance) <= value3
               ? value2 - (double)longVal
               : value2 - (double)longVal + Mth.positiveModulo(this.computeDistancePrimary(doubleVal, doubleVal2) - value3 - this.resolveDistancePrimary(value2, this.internalDistance), 90.0) / this.fallbackDistance;
            return (double)longVal + value4 <= (double)this.secondaryTimestamp ? value4 : Double.MAX_VALUE;
         }
      }

      public final double resolveDistance(double doubleVal, double doubleVal2) {
         double value = this.resolveDistance((double)this.timestamp - this.extendedDistance) + 90.0 - this.computeDistance(doubleVal) - 6.0;
         return value + (double)Math.round((doubleVal2 - value) / 90.0) * 90.0;
      }

      public final boolean isDistance(double doubleVal, double doubleVal2, long longVal, double doubleVal3, double doubleVal4, long longVal2) {
         double value = this.computeDistancePrimary(doubleVal, doubleVal2);
         double value2 = Math.max((double)longVal, (double)this.timestamp - this.extendedDistance);
         double value3 = Mth.positiveModulo(value - this.resolveDistance(value2), 90.0);
         double value4 = Mth.wrapDegrees(this.computeDistancePrimary(doubleVal3, doubleVal4) - value);
         return value3 + value4 - this.fallbackDistance * ((double)longVal2 - value2) < -this.computeDistance(this.computeDistance(doubleVal3, doubleVal4));
      }

      public final List resolveItems(double doubleVal) {
         Iterable iterable = RangesKt.until(0, 4);
         Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
         Iterator it = iterable.iterator();

         while (it.hasNext()) {
            int idx = ((IntIterator)it).nextInt();
            list.add(this.resolveDistance(doubleVal) + (double)idx * 90.0);
         }

         return (List)list;
      }

      private boolean isDistancePrimary(double doubleVal, double doubleVal2) {
         return doubleVal + doubleVal2 >= (double)this.timestamp - this.extendedDistance && doubleVal <= (double)this.secondaryTimestamp;
      }

      private double resolveDistance(double doubleVal, double doubleVal2, double doubleVal3) {
         double value = this.computeDistanceSecondary(doubleVal2, doubleVal3);
         double value2 = this.resolveDistancePrimary(doubleVal2, doubleVal3) - value;
         double value3 = Mth.positiveModulo(doubleVal - value, 90.0);
         return value3 <= value2 ? 0.0 : Math.min(value3 - value2, 90.0 - value3);
      }

      private double computeDistanceSecondary(double doubleVal, double doubleVal2) {
         return this.resolveDistance(Math.max(doubleVal - doubleVal2, (double)this.timestamp - this.extendedDistance));
      }

      private double resolveDistancePrimary(double doubleVal, double doubleVal2) {
         return this.resolveDistance(doubleVal + doubleVal2);
      }

      private double resolveDistance(double doubleVal) {
         return this.alternateDistance + this.fallbackDistance * (doubleVal - (double)this.primaryTimestamp + this.extendedDistance);
      }
   }
}
