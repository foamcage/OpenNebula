package zip.nebula.client.feature.rift.crux;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import kotlin.NoWhenBranchMatchedException;
import kotlin.collections.CollectionsKt;
import net.minecraft.network.protocol.Packet;
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;

public interface CruxMobBehavior {
   CruxMobBehavior.Registry REGISTRY = CruxMobBehavior.Registry.INSTANCE;

   String getStatusLabel();

   boolean tickBehavior(CruxBehaviorContext cruxBehaviorContext);

   default CruxCombat getCombatOverride(CruxBehaviorContext cruxBehaviorContext) {
      return new CruxCombat(null, null, false, null, 15, null);
   }

   default void onRenderOverlay(CruxBehaviorContext cruxBehaviorContext) {
   }

   default void onPostTick() {
   }

   default void onUpdateContext(CruxBehaviorContext cruxBehaviorContext) {
   }

   default boolean shouldSuppressAttack() {
      return false;
   }

   default boolean isValidTarget(CruxMobCandidate cruxMobCandidate) {
      return false;
   }

   default boolean shouldPrioritizeTarget(CruxMobCandidate cruxMobCandidate) {
      return false;
   }

   default double scoreTarget(CruxMobCandidate cruxMobCandidate) {
      return 0.0;
   }

   default List getAvoidanceZones() {
      return CollectionsKt.emptyList();
   }

   default void onBlockChanged(BlockUpdateEvent.Changed changed) {
   }

   default void onPacketReceived(Packet packet) {
   }

   default void onMobKilled() {
   }

   void resetBehavior();

   public static final class Registry {
      public static final CruxMobBehavior.Registry INSTANCE = new CruxMobBehavior.Registry();
      public static final List ALL_BEHAVIORS;

      public final CruxMobBehavior forCruxType(RiftCruxMobType riftCruxMobType) {
         return switch (riftCruxMobType) {
            case SHY -> (CruxMobBehavior)CruxShyLookAwayPhase.INSTANCE;
            case SHADOW -> (CruxMobBehavior)CruxShadowDodgePhase.INSTANCE;
            case VOLT -> (CruxMobBehavior)VoltCruxBehavior.INSTANCE;
            case SCRIBE -> (CruxMobBehavior)ScribeCruxHandler.INSTANCE;
            case FROZILLE -> (CruxMobBehavior)FrozilleCruxBehavior.INSTANCE;
            case SPLATTER -> (CruxMobBehavior)CruxHeartCollectorPhase.INSTANCE;
            case PUFF -> (CruxMobBehavior)CruxPuffCleanupPhase.INSTANCE;
            default -> throw new NoWhenBranchMatchedException();
         };
      }

      public final List getALL_BEHAVIORS() {
         return ALL_BEHAVIORS;
      }

      static {
         Iterable entries = RiftCruxMobType.getEntries();
         Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(entries, 10));

         for (Object item : entries) {
            RiftCruxMobType riftCruxMobType = (RiftCruxMobType)item;
            list.add(INSTANCE.forCruxType(riftCruxMobType));
         }

         ALL_BEHAVIORS = (List)list;
      }

      
   }
}
