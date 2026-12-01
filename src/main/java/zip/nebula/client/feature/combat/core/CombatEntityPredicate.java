package zip.nebula.client.feature.combat.core;

import java.util.function.Predicate;
import kotlin.jvm.functions.Function1;
import net.minecraft.world.entity.LivingEntity;

import zip.nebula.client.feature.combat.weapons.TargetEntitySelector;
public class CombatEntityPredicate extends TargetEntitySelector {
   public final Predicate predicate;
   public final Function1 handler;

   @Override
   public double scoreEntity(LivingEntity livingEntity) {
      return ((Number)this.handler.invoke(livingEntity)).doubleValue();
   }

   public CombatEntityPredicate(Class classVal, double doubleVal, Predicate predicate2, Function1 handler2) {
      super(classVal, doubleVal);
      this.predicate = predicate2;
      this.handler = handler2;
   }

   @Override
   public boolean matchesEntity(LivingEntity livingEntity) {
      return this.predicate.test(livingEntity);
   }
}
