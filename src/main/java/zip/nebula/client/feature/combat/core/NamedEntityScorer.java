package zip.nebula.client.feature.combat.core;

import androidx.compose.runtime.internal.StabilityInferred;
import com.google.common.base.Predicates;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Predicate;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import net.minecraft.world.entity.LivingEntity;
import zip.nebula.client.core.NebulaRuntime;

import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class NamedEntityScorer extends CombatEntityPredicate {
   public final List targetNames;

   public NamedEntityScorer(Class classVal, List targetNames2, double doubleVal, Predicate predicate2, Function1 callback) {
      super(classVal, doubleVal, ((java.util.function.Predicate) livingEntity -> NamedEntityScorer.matchesAnyTargetName(targetNames2, (LivingEntity) livingEntity)).and(predicate2), callback);
      this.targetNames = targetNames2;
   }

   public NamedEntityScorer(Class classVal, List list, double doubleVal, Predicate predicate2, Function1 callback, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 8) != 0) {
         predicate2 = Predicates.alwaysTrue();
      }

      if ((idx & 16) != 0) {
         callback = ((kotlin.jvm.functions.Function1) livingEntity -> NamedEntityScorer.defaultZeroScore((LivingEntity) livingEntity));
      }

      this(classVal, list, doubleVal, predicate2, callback);
   }

   public static final boolean matchesAnyTargetName(List list, LivingEntity livingEntity) {
      Iterable iterable = list;
      Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item : iterable) {
         String str = (String)item;
         list2.add(KotlinStdlib.replaceChar(str, '_', ' ', false, 4));
      }

      List list3 = (List)list2;
      return NebulaRuntime.isCharSequenceAlt(livingEntity.getName().getString(), list3, true);
   }

   public static final double defaultZeroScore(LivingEntity livingEntity) {
      return 0.0;
   }
}
