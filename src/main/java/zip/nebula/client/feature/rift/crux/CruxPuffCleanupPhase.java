package zip.nebula.client.feature.rift.crux;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import kotlin.collections.CollectionsKt;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.entity.LivingEntity;
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.feature.combat.weapons.BowWeaponHandler;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.text.NebulaChatLogger;

import zip.nebula.client.feature.rift.CruxMacroFeature;
public final class CruxPuffCleanupPhase implements CruxMobBehavior {
   public static final CruxPuffCleanupPhase INSTANCE = new CruxPuffCleanupPhase();
   public static final BowWeaponHandler combatBehavior = new BowWeaponHandler(
      new BowWeaponHandler.BowWeaponSettings(20.0, 0.0, true)
   );
   public static final List items = new ArrayList();
   public static int count;
   public static final String TEXT = null;

   @Override
   public String getStatusLabel() {
      return TEXT;
   }

   @Override
   public boolean tickBehavior(CruxBehaviorContext cruxBehaviorContext) {
      return false;
   }

   @Override
   public CruxCombat getCombatOverride(CruxBehaviorContext cruxBehaviorContext) {
      return new CruxCombat(CruxMacroFeature.INSTANCE.getCount(), combatBehavior);
   }

   @Override
   public void onUpdateContext(CruxBehaviorContext cruxBehaviorContext) {
      items.clear();
      Collection collection = items;
      Iterable iterable = CruxMobScanner.INSTANCE.findCandidatesOfType(RiftCruxMobType.PUFF, 44.0);
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item : iterable) {
         CruxMobCandidate cruxMobCandidate = (CruxMobCandidate)item;
         list.add(cruxMobCandidate.getEntity());
      }

      iterable = (List)list;
      list = new ArrayList();

      for (Object item2 : iterable) {
         LivingEntity livingEntity = (LivingEntity)item2;
         if (livingEntity != cruxBehaviorContext.getTargetEntity() && livingEntity.position().distanceTo(cruxBehaviorContext.getLastKnownPos()) <= 12.0) {
            list.add(item2);
         }
      }

      iterable = (List)list;
      CollectionsKt.addAll(collection, iterable);
      count = 30;
   }

   @Override
   public void onPostTick() {
      if (!items.isEmpty()) {
         Iterable iterable = items;
         Collection list = new ArrayList();

         for (Object item : iterable) {
            LivingEntity livingEntity = (LivingEntity)item;
            if (!MobHeadTextureUtil.matchesEntityAlt(livingEntity) || !livingEntity.isAlive()) {
               list.add(item);
            }
         }

         List list2 = (List)list;
         if (!list2.isEmpty()) {
            items.removeAll(list2);
            NebulaChatLogger.logText(CruxMacroFeature.INSTANCE.getMacroName(), list2.size() + " linked Puffs died with it");
            CruxMacroFeature.INSTANCE.setCruxMacroNow(list2.size());
         }

         count += -1;
         if (count <= 0) {
            items.clear();
         }
      }
   }

   @Override
   public void resetBehavior() {
      combatBehavior.resetStrategy();
      items.clear();
      count = 0;
   }









}
