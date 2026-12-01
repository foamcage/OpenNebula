package zip.nebula.client.feature.slayer.hud;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.TickScheduler;
import zip.nebula.client.core.TickSchedulerUtils;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InputEvents.PlayerInteractionEvent;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
import zip.nebula.client.feature.slayer.SlayerQuestTracker;
import zip.nebula.client.feature.slayer.core.SlayerBossMatcher;
public final class SlayerMinibossTracker {
   public static final SlayerMinibossTracker INSTANCE = new SlayerMinibossTracker();
   public static final List entriesList = new ArrayList();

   @Subscribe
   public final void onVariant(PlayerInteractionEvent.Variant variant) {
      Vec3 position = variant.getPosition();
      TickSchedulerUtils.waitUntil(
         TickScheduler.COMPANION.getPreTickScheduler(),
         ((kotlin.jvm.functions.Function0) () -> SlayerMinibossTracker.canHandlePosition(position)),
         DurationKt.toDuration(1.5, DurationUnit.SECONDS),
         ((kotlin.jvm.functions.Function0) () -> SlayerMinibossTracker.resolvePosition(position)),
         ((kotlin.jvm.functions.Function0) SlayerMinibossTracker::resolveSlayerMiniboss)
      );
   }

   public static final boolean canHandlePosition(Vec3 vec) {
      Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(WorldUtils.cubeAround(vec, 5.0));
      sequence = SequencesKt.filter(SequencesKt.filter(sequence, SlayerMinibossTracker.ActionCallback.INSTANCE), ((kotlin.jvm.functions.Function1) livingEntity -> SlayerMinibossTracker.canHandleLivingEntitySecondary((LivingEntity) livingEntity)));
      Iterator it = sequence.iterator();
      Object obj;
      if (!it.hasNext()) {
         obj = null;
      } else {
         Object item = it.next();
         if (!it.hasNext()) {
            obj = item;
         } else {
            LivingEntity livingEntity2 = (LivingEntity)item;
            double distance = livingEntity2.position().distanceTo(vec);

            do {
               Object item2 = it.next();
               LivingEntity livingEntity3 = (LivingEntity)item2;
               double distance2 = livingEntity3.position().distanceTo(vec);
               if (Double.compare(distance, distance2) > 0) {
                  item = item2;
                  distance = distance2;
               }
            } while (it.hasNext());

            obj = item;
         }
      }

      LivingEntity livingEntity4 = (LivingEntity)obj;
      if (livingEntity4 == null) {
         return false;
      } else {
         entriesList.add(livingEntity4);
         new PlayerInteractionEvent.PrimaryEntityAttack(vec, livingEntity4).postEvent();
         NebulaChatLogger.logText("Mini boss found: " + livingEntity4.getName().getString() + " at " + livingEntity4.position());
         return true;
      }
   }

   public static final boolean canHandleLivingEntity(LivingEntity livingEntity) {
      return MobHeadTextureUtil.matchesEntityPrimaryAlt(livingEntity);
   }

   public final List getEntriesList() {
      return entriesList;
   }

   public static final boolean canHandleLivingEntitySecondary(LivingEntity livingEntity) {
      if (!Objects.equals(livingEntity, SlayerBossEntityTracker.INSTANCE.getLivingEntity())) {
         SlayerBossMatcher entry = SlayerQuestTracker.INSTANCE.getEntry();
         if (((entry != null) && (entry.isMinibossEntity(livingEntity))) && !MobHeadTextureUtil.matchesEntityPrimaryAlt(livingEntity) && !entriesList.contains(livingEntity)) {
            return true;
         }
      }

      return false;
   }

   @Subscribe
   public final void onStart(ClientTickEvent.Start start) {
      CollectionsKt.removeAll(entriesList, ((kotlin.jvm.functions.Function1) livingEntity -> SlayerMinibossTracker.canHandleLivingEntity((LivingEntity) livingEntity)));
   }

   public static final Unit resolveSlayerMiniboss() {
      return Unit.INSTANCE;
   }

   public final void clearState() {
      entriesList.clear();
   }

   public static final Unit resolvePosition(Vec3 vec) {
      NebulaChatLogger.logText("Failed to find mini boss after spawn sound at " + vec);
      new PlayerInteractionEvent.FallbackVariant().postEvent();
      return Unit.INSTANCE;
   }

   public final void clearStateSecondary() {
      entriesList.clear();
   }

   public static final class ActionCallback implements Function1 {
      public static final SlayerMinibossTracker.ActionCallback INSTANCE = new SlayerMinibossTracker.ActionCallback();

      public final Boolean resolveFlag(Object obj) {
         return obj instanceof LivingEntity;
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveFlag(obj);
      }
   }
}
