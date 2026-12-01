package zip.nebula.client.feature.combat.weapons;

import java.util.Collection;
import java.util.Iterator;
import java.util.Objects;
import kotlin.jvm.functions.Function1;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.feature.combat.core.CombatStrategy;
public abstract class TargetEntitySelector implements CombatTargetFinder {
   public final Class entityType;
   public final double maxRange;

   public static final boolean isWithinMaxRange(Vec3 vec, TargetEntitySelector targetEntitySelector, LivingEntity livingEntity) {
      return livingEntity.position().distanceTo(vec) <= targetEntitySelector.maxRange;
   }

   public abstract double scoreEntity(LivingEntity livingEntity);

   @Override
   public LivingEntity findBestEntity(CombatStrategy combatStrategy) {
      Vec3 vec = MinecraftAccessor.getPlayer().position();
      AABB bounds = new AABB(
         vec.x - this.maxRange - (double)1,
         vec.y - this.maxRange - (double)1,
         vec.z - this.maxRange - (double)1,
         vec.x + this.maxRange + (double)1,
         vec.y + this.maxRange + (double)1,
         vec.z + this.maxRange + (double)1
      );
      Sequence sequence = SequencesKt.filter(
         SequencesKt.filter(
            SequencesKt.filter(SequencesKt.filterIsInstance(MobHeadTextureUtil.resolveSequenceForBounds(bounds), this.entityType), ((kotlin.jvm.functions.Function1) objVal -> TargetEntitySelector.CombatTargetFilter.isTargetEligible(((LivingEntity)objVal)))),
            ((kotlin.jvm.functions.Function1) livingEntity -> TargetEntitySelector.isWithinMaxRange(vec, this, (LivingEntity) livingEntity))
         ),
         ((kotlin.jvm.functions.Function1) (_a0) -> ((TargetEntitySelector)(this)).matchesEntity(((LivingEntity) _a0)))
      );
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
            double value = livingEntity2.position().distanceTo(vec) + combatStrategy.computeTargetYawDelta(livingEntity2) + this.scoreEntity(livingEntity2);

            do {
               livingEntity2 = (LivingEntity)it.next();
               LivingEntity livingEntity3 = livingEntity2;
               double value2 = livingEntity3.position().distanceTo(vec) + combatStrategy.computeTargetYawDelta(livingEntity3) + this.scoreEntity(livingEntity3);
               if (Double.compare(value, value2) > 0) {
                  item = livingEntity2;
                  value = value2;
               }
            } while (it.hasNext());

            obj = item;
         }
      }

      return (LivingEntity)obj;
   }

   public TargetEntitySelector(Class entityType2, double maxRange2) {
      this.entityType = entityType2;
      this.maxRange = maxRange2;
   }

   public abstract boolean matchesEntity(LivingEntity livingEntity);

   @Override
   public LivingEntity resolveAttackEntity(LivingEntity livingEntity, CombatStrategy combatStrategy) {
      HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
      if ((hitResult != null ? hitResult.getType() : null) == HitResult.Type.ENTITY) {
         Entity entity = ((EntityHitResult)MinecraftAccessor.getInstance().hitResult).getEntity();
         if (this.entityType.isInstance(entity)
            && !Objects.equals(entity, livingEntity)
            && TargetEntitySelector.CombatTargetFilter.isTargetEligible((LivingEntity)entity)
            && this.matchesEntity((LivingEntity)entity)) {
            return (LivingEntity)entity;
         }
      }

      LivingEntity livingEntity2 = this.findBestEntity(combatStrategy);
      if (livingEntity2 == null) {
         return null;
      } else {
         LivingEntity livingEntity3 = livingEntity2;
         return TargetEntitySelector.CombatTargetFilter.findCloserTarget(livingEntity, livingEntity3);
      }
   }



   public final static class CombatTargetFilter {

       private static final boolean isNearForeignBlackHole(Entity entity) {
           ArmorStand armorStand = null;
           Vec3 eyePosition = entity.getEyePosition();
           double value = 6.0;
           AABB bounds = new AABB(eyePosition.x - value - (double) 1, eyePosition.y - value - (double) 1, eyePosition.z - value - (double) 1, eyePosition.x + value + (double) 1, eyePosition.y + value + (double) 1, eyePosition.z + value + (double) 1);
           Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
           Sequence sequence2 = SequencesKt.filter(SequencesKt.filter(sequence, TargetEntitySelector.CombatTargetFilter.ArmorStandPredicate.INSTANCE), new TargetEntitySelector.CombatTargetFilter.WithinRadiusPredicate(eyePosition, value));
           Iterator it = sequence2.iterator();
           boolean matched;
           while (true) {
               if (!it.hasNext()) {
                   matched = false;
                   break;
               }
               label90: {
                   Object obj = it.next();
                   armorStand = (ArmorStand) obj;
                   Component customName = armorStand.getCustomName();
                   if (customName != null) {
                       String text = customName.getString();
                       if (text != null) {
                           String str = NebulaRuntime.parseTextSecondary(text);
                           if (str != null) {
                               matched = str.contains("Black Hole");
                               break label90;
                           }
                       }
                   }
                   matched = false;
               }
               label84: {
                   if (matched) {
                       sequence = MobHeadTextureUtil.resolveSequenceForEntity(armorStand);
                       Iterator it2 = sequence.iterator();
                       while (true) {
                           if (!it2.hasNext()) {
                               matched = false;
                               break;
                           }
                           label77: {
                               Object item2 = it2.next();
                               ArmorStand armorStand2 = (ArmorStand) item2;
                               Component customName2 = armorStand2.getCustomName();
                               if (customName2 != null) {
                                   String text2 = customName2.getString();
                                   if (text2 != null) {
                                       String text3 = NebulaRuntime.parseTextSecondary(text2);
                                       if (text3 != null) {
                                           String text4 = text3;
                                           if (!text4.contains("Spawned by:")) {
                                               matched = false;
                                               break label77;
                                           }
                                           Iterable iterable = MobHeadTextureUtil.resolveItemsForPlayer(MinecraftAccessor.getPlayer());
                                           if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                                               matched = true;
                                               break label77;
                                           }
                                           for (Object item : iterable) {
                                               String text5 = (String) item;
                                               if (text4.endsWith(text5)) {
                                                   matched = false;
                                                   break label77;
                                               }
                                           }
                                           matched = true;
                                           break label77;
                                       }
                                   }
                               }
                               matched = false;
                           }
                           if (matched) {
                               matched = true;
                               break;
                           }
                       }
                       if (matched) {
                           matched = true;
                           break label84;
                       }
                   }
                   matched = false;
               }
               if (matched) {
                   matched = true;
                   break;
               }
           }
           return matched;
       }

       private static final boolean isValidCombatTarget(LivingEntity livingEntity) {
           return livingEntity.isAlive() && MobHeadTextureUtil.matchesEntityAlt(livingEntity) && !(livingEntity instanceof ArmorStand) && (!(livingEntity instanceof Player) || (!MobHeadTextureUtil.matchesPlayerPrimary(livingEntity instanceof Player ? (Player) livingEntity : null))) && (livingEntity.onGround() || livingEntity.isInLiquid() || livingEntity.isPassenger() || livingEntity.tickCount > 10) && !isNearForeignBlackHole(livingEntity);
       }

       private static final LivingEntity selectCloserTarget(LivingEntity livingEntity, LivingEntity livingEntity2) {
           if (Objects.equals(livingEntity2, livingEntity)) {
               return null;
           } else {
               float distance = livingEntity.distanceTo(MinecraftAccessor.getPlayer());
               float distance2 = livingEntity2.distanceTo(MinecraftAccessor.getPlayer());
               return !(distance2 < distance) || !(distance2 < 3.0F) && !(distance - distance2 >= 7.0F) ? null : livingEntity2;
           }
       }

       public static final boolean isTargetEligible(LivingEntity livingEntity) {
           return isValidCombatTarget(livingEntity);
       }

       public static final LivingEntity findCloserTarget(LivingEntity livingEntity, LivingEntity livingEntity2) {
           return selectCloserTarget(livingEntity, livingEntity2);
       }

       public static final class ArmorStandPredicate implements Function1 {

           public static final TargetEntitySelector.CombatTargetFilter.ArmorStandPredicate INSTANCE = new TargetEntitySelector.CombatTargetFilter.ArmorStandPredicate();

           public final Boolean isArmorStand(Object obj) {
               return obj instanceof ArmorStand;
           }

           @Override
           public Object invoke(Object obj) {
               return this.isArmorStand(obj);
           }
       }

       public static final class WithinRadiusPredicate implements Function1 {

           public final Vec3 originPos;

           public final double maxRadius;

           public WithinRadiusPredicate(Vec3 originPos2, double maxRadius2) {
               this.originPos = originPos2;
               this.maxRadius = maxRadius2;
           }

           public final Boolean isWithinRadius(Entity entity) {
               return entity.position().distanceTo(this.originPos) < this.maxRadius;
           }

           @Override
           public Object invoke(Object obj) {
               return this.isWithinRadius((Entity) obj);
           }
       }
   }
}
