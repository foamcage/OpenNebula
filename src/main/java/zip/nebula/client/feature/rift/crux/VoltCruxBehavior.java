package zip.nebula.client.feature.rift.crux;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map.Entry;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.Packet;
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.world.WorldUtils;

public final class VoltCruxBehavior implements CruxMobBehavior {
   public static final VoltCruxBehavior INSTANCE = new VoltCruxBehavior();
   public static final HashMap LIGHTNING_ENTITY_TICKS = new HashMap();
   public static int cachedScanTick = -1;
   public static List cachedHazardEntities = CollectionsKt.emptyList();
   public static final String STATUS_LABEL = null;

   @Override
   public String getStatusLabel() {
      return STATUS_LABEL;
   }

   @Override
   public boolean tickBehavior(CruxBehaviorContext cruxBehaviorContext) {
      return false;
   }

   @Override
   public boolean isValidTarget(CruxMobCandidate cruxMobCandidate) {
      List activeHazardEntities = this.getActiveHazardEntities();
      Iterable iterable = activeHazardEntities;
      boolean matched;
      if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
         matched = false;
      } else {
         label75: {
            for (Object item : iterable) {
               CruxMobCandidate cruxMobCandidate2 = (CruxMobCandidate)item;
               if (cruxMobCandidate2.getEntity() == cruxMobCandidate.getEntity()) {
                  matched = true;
                  break label75;
               }
            }

            matched = false;
         }
      }

      if (matched) {
         return true;
      } else {
         iterable = activeHazardEntities;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            matched = false;
         } else {
            for (Object item2 : iterable) {
               CruxMobCandidate cruxMobCandidate3 = (CruxMobCandidate)item2;
               if (WorldUtils.horizontalDistance(cruxMobCandidate3.getEntity().position(), cruxMobCandidate.getEntity().position()) < 5.5) {
                  return true;
               }
            }

            matched = false;
         }

         return matched;
      }
   }

   @Override
   public double scoreTarget(CruxMobCandidate cruxMobCandidate) {
      float maxHealth = cruxMobCandidate.getEntity().getMaxHealth();
      return maxHealth <= 0.0F ? 0.0 : -20.0 * (1.0 - (double)(cruxMobCandidate.getEntity().getHealth() / maxHealth));
   }

   @Override
   public List getAvoidanceZones() {
      Iterable activeHazardEntities = this.getActiveHazardEntities();
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(activeHazardEntities, 10));

      for (Object item : activeHazardEntities) {
         CruxMobCandidate cruxMobCandidate = (CruxMobCandidate)item;
         list.add(new SpatialRegion.Sphere(cruxMobCandidate.getEntity().position(), 8.5));
      }

      return (List)list;
   }

   private List getActiveHazardEntities() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null) {
         int tickCount = player.tickCount;
         if (tickCount == cachedScanTick) {
            return cachedHazardEntities;
         } else {
            cachedScanTick = tickCount;
            List list = CruxMobScanner.INSTANCE.findCandidatesOfType(RiftCruxMobType.VOLT, 48.0);

            for (CruxMobCandidate cruxMobCandidate : ((Iterable<CruxMobCandidate>)(list))) {
               if (CruxMobScanner.INSTANCE.classifyDisposition(cruxMobCandidate.getNametagStand()) == CruxMobScanner.MobDisposition.LIGHTNING) {
                  LIGHTNING_ENTITY_TICKS.put(cruxMobCandidate.getEntity().getId(), tickCount);
               }
            }

            final kotlin.jvm.functions.Function1 captured1 = entry -> VoltCruxBehavior.isLightningTickExpired(tickCount, (java.util.Map.Entry) entry);
            LIGHTNING_ENTITY_TICKS.entrySet().removeIf(((java.util.function.Predicate) arg -> VoltCruxBehavior.testEntryPredicate(captured1, arg)));
            Iterable iterable = list;
            Collection list2 = new ArrayList();

            for (Object item : iterable) {
               CruxMobCandidate cruxMobCandidate2 = (CruxMobCandidate)item;
               if (LIGHTNING_ENTITY_TICKS.containsKey(cruxMobCandidate2.getEntity().getId())) {
                  list2.add(item);
               }
            }

            cachedHazardEntities = (List)list2;
            return cachedHazardEntities;
         }
      } else {
         return CollectionsKt.emptyList();
      }
   }

   @Override
   public void resetBehavior() {
      LIGHTNING_ENTITY_TICKS.clear();
      cachedScanTick = -1;
      cachedHazardEntities = CollectionsKt.emptyList();
   }










   public static final boolean isLightningTickExpired(int idx, Entry entry) {
      return idx - ((Number)entry.getValue()).intValue() > 20 || ((Number)entry.getValue()).intValue() > idx;
   }

   public static final boolean testEntryPredicate(Function1 callback, Object obj) {
      return (Boolean)callback.invoke(obj);
   }
}
