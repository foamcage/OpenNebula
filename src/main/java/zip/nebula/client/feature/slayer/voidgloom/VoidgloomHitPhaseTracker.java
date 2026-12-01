package zip.nebula.client.feature.slayer.voidgloom;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
public final class VoidgloomHitPhaseTracker {
   public static final VoidgloomHitPhaseTracker INSTANCE = new VoidgloomHitPhaseTracker();
   public static final List items;

   public final Boolean resolveActive(LivingEntity livingEntity, String str) {
      Vec3 vec = livingEntity.position().add(0.0, (double)livingEntity.getBbHeight(), 0.0);
      AABB bounds = livingEntity.getBoundingBox().inflate(0.6, 0.0, 0.6).expandTowards(0.0, 1.5, 0.0);
      Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
      Sequence sequence2 = SequencesKt.mapNotNull(SequencesKt.filter(sequence, VoidgloomHitPhaseTracker.Holder.INSTANCE), ((kotlin.jvm.functions.Function1) armorStand -> VoidgloomHitPhaseTracker.resolvePair((ArmorStand) armorStand)));
      Iterator it = sequence2.iterator();
      Object obj;
      if (!it.hasNext()) {
         obj = null;
      } else {
         Object item = it.next();
         if (!it.hasNext()) {
            obj = item;
         } else {
            Pair pair = (Pair)item;
            ArmorStand armorStand2 = (ArmorStand)pair.component1();
            double distSq = armorStand2.position().distanceToSqr(vec);

            do {
               Object item2 = it.next();
               Pair pair2 = (Pair)item2;
               ArmorStand armorStand3 = (ArmorStand)pair2.component1();
               double distSq2 = armorStand3.position().distanceToSqr(vec);
               if (Double.compare(distSq, distSq2) > 0) {
                  item = item2;
                  distSq = distSq2;
               }
            } while (it.hasNext());

            obj = item;
         }
      }

      obj = (Pair)obj;
      if ((Pair)obj == null) {
         return null;
      } else {
         Pair pair3 = (Pair)obj;
         return KotlinStringUtils.contains((CharSequence)pair3.getSecond(), str, false);
      }
   }

   public static final Pair resolvePair(ArmorStand armorStand) {
      Component customName = armorStand.getCustomName();
      if (customName != null) {
         String text = customName.getString();
         if (text != null) {
            String str = text;
            String text2 = str;
            Iterable iterable = items;
            boolean matched;
            if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
               matched = false;
            } else {
               Iterator it = iterable.iterator();

               matched = false;
               while (it.hasNext()) {
                     Object obj = it.next();
                     String text3 = (String)obj;
                     if (!text2.contains(text3)) {
                        continue;
                     }

                     matched = true;
                     break;
                  }
            }

            String text4 = matched ? str : null;
            if ((matched ? str : null) != null) {
               text2 = text4;
               return TuplesKt.to(armorStand, text2);
            }
         }
      }

      return null;
   }

   static {
      String[] strs = new String[]{"\u2764", " Hits"};
      items = CollectionsKt.listOf(strs);
   }

   public static final class Holder implements Function1 {
      public static final VoidgloomHitPhaseTracker.Holder INSTANCE = new VoidgloomHitPhaseTracker.Holder();

      public final Boolean resolveActive(Object obj) {
         return obj instanceof ArmorStand;
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveActive(obj);
      }
   }
}
