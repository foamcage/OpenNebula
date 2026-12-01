package zip.nebula.client.skyblock.npc;

import java.util.Iterator;
import java.util.Objects;
import kotlin.jvm.functions.Function1;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.StringsKt;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.world.entity.Mob;
public interface SkyblockNpcTarget {
   BlockPos getNpcPos();

   String getNpcName();

   static LivingEntity findEntityWithDefaults(SkyblockNpcTarget skyblockNpcTarget, double doubleVal, int idx, Object obj) {
      if (obj != null) {
         throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: findEntity");
      } else {
         if ((idx & 1) != 0) {
            doubleVal = 5.0;
         }

         return skyblockNpcTarget.findNearbyNpcEntity(doubleVal);
      }
   }

   default LivingEntity findNearbyNpcEntity(double doubleVal) {
      AABB bounds = new AABB(
         (double)this.getNpcPos().getX() - doubleVal,
         (double)this.getNpcPos().getY() - doubleVal,
         (double)this.getNpcPos().getZ() - doubleVal,
         (double)this.getNpcPos().getX() + doubleVal,
         (double)this.getNpcPos().getY() + doubleVal,
         (double)this.getNpcPos().getZ() + doubleVal
      );
      Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
      Sequence sequence2 = SequencesKt.filter(SequencesKt.filter(sequence, SkyblockNpcTarget.ArmorStandEntityPredicate.INSTANCE), ((kotlin.jvm.functions.Function1) armorStand -> SkyblockNpcTarget.matchesNpcNametag(this, (ArmorStand) armorStand)));
      Iterator it = sequence2.iterator();
      Object obj;
      if (!it.hasNext()) {
         obj = null;
      } else {
         Object item = it.next();
         if (!it.hasNext()) {
            obj = item;
         } else {
            ArmorStand armorStand2 = (ArmorStand)item;
            double distSq = armorStand2.distanceToSqr(WorldUtils.centerOf(this.getNpcPos()));

            do {
               Object item2 = it.next();
               ArmorStand armorStand3 = (ArmorStand)item2;
               double distSq2 = armorStand3.distanceToSqr(WorldUtils.centerOf(this.getNpcPos()));
               if (Double.compare(distSq, distSq2) > 0) {
                  item = item2;
                  distSq = distSq2;
               }
            } while (it.hasNext());

            obj = item;
         }
      }

      obj = (ArmorStand)obj;
      if ((ArmorStand)obj == null) {
         return null;
      } else {
         ArmorStand armorStand4 = (ArmorStand)obj;
         AABB bounds2 = armorStand4.getBoundingBox().inflate(0.25, 3.0, 0.25);
         sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds2);
         sequence2 = SequencesKt.filter(
            SequencesKt.filter(SequencesKt.filter(sequence, SkyblockNpcTarget.LivingEntityPredicate.INSTANCE), ((kotlin.jvm.functions.Function1) livingEntity -> SkyblockNpcTarget.isNotArmorStand((LivingEntity) livingEntity))),
            ((kotlin.jvm.functions.Function1) livingEntity -> SkyblockNpcTarget.isValidNpcEntity((LivingEntity) livingEntity))
         );
         Iterator it2 = sequence2.iterator();
         if (!it2.hasNext()) {
            obj = null;
         } else {
            Object item3 = it2.next();
            if (!it2.hasNext()) {
               obj = item3;
            } else {
               LivingEntity livingEntity2 = (LivingEntity)item3;
               double distSq3 = livingEntity2.distanceToSqr(armorStand4);

               do {
                  Object item4 = it2.next();
                  LivingEntity livingEntity3 = (LivingEntity)item4;
                  double distSq4 = livingEntity3.distanceToSqr(armorStand4);
                  if (Double.compare(distSq3, distSq4) > 0) {
                     item3 = item4;
                     distSq3 = distSq4;
                  }
               } while (it2.hasNext());

               obj = item3;
            }
         }

         return (LivingEntity)obj;
      }
   }

   static boolean matchesNpcNametag(SkyblockNpcTarget skyblockNpcTarget, ArmorStand armorStand) {
      Component customName = armorStand.getCustomName();
      if (customName != null) {
         String text = customName.getString();
         if (text != null) {
            String str = NebulaRuntime.parseTextSecondary(text);
            if (str != null) {
               return StringsKt.contains(str, skyblockNpcTarget.getNpcName(), true);
            }
         }
      }

      return false;
   }

   static boolean isNotArmorStand(LivingEntity livingEntity) {
      return !(livingEntity instanceof ArmorStand);
   }

   static boolean isValidNpcEntity(LivingEntity livingEntity) {
      return switch ((Object) (livingEntity)) {
         case Player _ -> !MobHeadTextureUtil.matchesPlayerPrimary((Player)livingEntity) && !Objects.equals(livingEntity, MinecraftAccessor.getPlayer());
         case Mob _ -> true;
         case null, default -> false;
      };
   }

   public static final class ArmorStandEntityPredicate implements Function1 {
      public static final SkyblockNpcTarget.ArmorStandEntityPredicate INSTANCE = new SkyblockNpcTarget.ArmorStandEntityPredicate();

      public final Boolean isArmorStand(Object obj) {
         return obj instanceof ArmorStand;
      }

      @Override
      public Object invoke(Object obj) {
         return this.isArmorStand(obj);
      }
   }

   public static final class LivingEntityPredicate implements Function1 {
      public static final SkyblockNpcTarget.LivingEntityPredicate INSTANCE = new SkyblockNpcTarget.LivingEntityPredicate();

      public final Boolean isLivingEntity(Object obj) {
         return obj instanceof LivingEntity;
      }

      @Override
      public Object invoke(Object obj) {
         return this.isLivingEntity(obj);
      }
   }
}
