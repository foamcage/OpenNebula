package zip.nebula.client.feature.rift.crux;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function1;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.world.WorldUtils;

public final class CruxMobScanner {
   public static final CruxMobScanner INSTANCE = new CruxMobScanner();

   public static final Pair matchFilteredMob(Set set, LivingEntity livingEntity) {
      RiftCruxMobType riftCruxMobType = INSTANCE.identifyCruxType(livingEntity);
      if (riftCruxMobType != null) {
         RiftCruxMobType riftCruxMobType2 = riftCruxMobType;
         riftCruxMobType = set.contains(riftCruxMobType2) ? riftCruxMobType2 : null;
         if (riftCruxMobType != null) {
            RiftCruxMobType riftCruxMobType3 = riftCruxMobType;
            return TuplesKt.to(livingEntity, riftCruxMobType3);
         }
      }

      return null;
   }

   public final CruxMobScanner.MobDisposition classifyDisposition(LivingEntity livingEntity) {
      String str = MobHeadTextureUtil.resolveLabelForEntity(livingEntity, null, 1, null);
      if (str != null) {
         switch (str.hashCode()) {
            case 418205029:
               if (str.equals(
                  "ewogICJ0aW1lc3RhbXAiIDogMTY3Mzg4MzU3MjAzNSwKICAicHJvZmlsZUlkIiA6ICI0MDU4NDhjMmJjNTE0ZDhkOThkOTJkMGIwYzhiZDQ0YiIsCiAgInByb2ZpbGVOYW1lIiA6ICJMb3ZlT3dPIiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlL2UxYjFiZmI1MzZiNjQxNmIyNmEyODNkMmQ4YWQ0YjE3NzFiYmU1Yjc2ODk2ZTI3MjdkNWU4MzNiYzg5NDk4MmQiLAogICAgICAibWV0YWRhdGEiIDogewogICAgICAgICJtb2RlbCIgOiAic2xpbSIKICAgICAgfQogICAgfQogIH0KfQ=="
               )) {
                  return CruxMobScanner.MobDisposition.LIGHTNING;
               }
               break;
            case 1554853212:
               if (str.equals(
                  "ewogICJ0aW1lc3RhbXAiIDogMTY3Mzg4MzEwNjAwMywKICAicHJvZmlsZUlkIiA6ICI5NTE3OTkxNjljYzE0MGY1OGM2MmRjOGZmZTU3NjBiZCIsCiAgInByb2ZpbGVOYW1lIiA6ICJZdWFyaWciLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvOGY5ZWRlOTcwZDQwYzViMjQ1Y2JkNjUxMzQ5ZWUxNjZmNjk1ZDI1MDM0NWY4ZjBlNjNmY2IxMGNmYjVhMmI3OCIsCiAgICAgICJtZXRhZGF0YSIgOiB7CiAgICAgICAgIm1vZGVsIiA6ICJzbGltIgogICAgICB9CiAgICB9CiAgfQp9"
               )) {
                  return CruxMobScanner.MobDisposition.HOSTILE;
               }
               break;
            case 2133865003:
               if (str.equals(
                  "ewogICJ0aW1lc3RhbXAiIDogMTY3MzYzNzQ1OTAwOCwKICAicHJvZmlsZUlkIiA6ICJmMTA0NzMxZjljYTU0NmI0OTkzNjM4NTlkZWY5N2NjNiIsCiAgInByb2ZpbGVOYW1lIiA6ICJ6aWFkODciLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvN2FlYTYyNTFlNThlM2QyMDU1MmEwMzVkNDI0NTYxZWFlZTA4M2ZlYWNkMWU2Y2IzYzJhNWNmOTQ1Y2U2ZDc2ZSIsCiAgICAgICJtZXRhZGF0YSIgOiB7CiAgICAgICAgIm1vZGVsIiA6ICJzbGltIgogICAgICB9CiAgICB9CiAgfQp9"
               )) {
                  return CruxMobScanner.MobDisposition.FRIENDLY;
               }
         }
      }

      return null;
   }

   public final List findCandidatesInRange(double doubleVal, Set set) {
      Iterable iterable = this.scanNearbyCruxMobs(doubleVal, set);
      Collection list = new ArrayList();

      for (Object item : iterable) {
         Pair pair = (Pair)item;
         LivingEntity livingEntity = (LivingEntity)pair.component1();
         RiftCruxMobType riftCruxMobType = (RiftCruxMobType)pair.component2();
         LivingEntity livingEntity2 = INSTANCE.resolveBodyEntity(livingEntity);
         if (livingEntity2 == null) {
            livingEntity2 = livingEntity instanceof ArmorStand && !((ArmorStand)livingEntity).isMarker() ? livingEntity : null;
         }

         LivingEntity livingEntity3 = livingEntity2;
         CruxMobCandidate cruxMobCandidate;
         if (livingEntity3 != null) {
            cruxMobCandidate = new CruxMobCandidate(livingEntity3, livingEntity, riftCruxMobType);
         } else {
            cruxMobCandidate = null;
         }

         if (cruxMobCandidate != null) {
            CruxMobCandidate cruxMobCandidate2 = cruxMobCandidate;
            list.add(cruxMobCandidate2);
         }
      }

      iterable = (List)list;
      HashSet set2 = new HashSet();
      ArrayList list2 = new ArrayList();

      for (Object item2 : iterable) {
         CruxMobCandidate cruxMobCandidate3 = (CruxMobCandidate)item2;
         Integer id = cruxMobCandidate3.getEntity().getId();
         if (set2.add(id)) {
            list2.add(item2);
         }
      }

      return list2;
   }

   public final double scoreCandidate(CruxMobCandidate cruxMobCandidate) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      LivingEntity entity = cruxMobCandidate.getEntity();
      double value = Math.abs(entity.getY() - player.getY());
      double value2 = WorldUtils.horizontalDistance(entity.position(), player.position()) + value * value * 0.5;
      value2 += (double)Math.abs(
            Rotation.COMPANION
               .getRotationSecondary()
               .resolveRotationSecondary(Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, entity.position(), null, 2, null))
               .getYaw()
         )
         / 10.0;
      if (this.hasNearbyPlayer(entity)) {
         value2 += 40.0;
      }

      return value2;
   }

   public final RiftCruxMobType identifyCruxType(LivingEntity livingEntity) {
      if (livingEntity instanceof Player || !livingEntity.isAlive() || !MobHeadTextureUtil.matchesEntityAlt(livingEntity)) {
         return null;
      } else if (livingEntity.getItemBySlot(EquipmentSlot.HEAD).isEmpty()) {
         return null;
      } else {
         Object str = MobHeadTextureUtil.resolveLabelForEntity(livingEntity, null, 1, null);
         if (str == null) {
            return null;
         } else {
            String text = ((String) str);
            Iterable entries = RiftCruxMobType.getEntries();
            Iterator it = entries.iterator();

            str = null;
            while (it.hasNext()) {
                  Object obj = it.next();
                  RiftCruxMobType riftCruxMobType = (RiftCruxMobType)obj;
                  if (!riftCruxMobType.getItemSetPrimary().contains(text)) {
                     continue;
                  }

                  str = obj;
                  break;
               }

            return (RiftCruxMobType)(str);
         }
      }
   }


   public static final boolean isNonPlayerMatureEntity(LivingEntity livingEntity) {
      return !(livingEntity instanceof Player) && livingEntity.tickCount >= 5;
   }

   public final List findCandidatesOfType(RiftCruxMobType riftCruxMobType, double doubleVal) {
      return this.findCandidatesInRange(doubleVal, SetsKt.setOf(riftCruxMobType));
   }

   public static final boolean isTargetableMob(LivingEntity livingEntity) {
      return !(livingEntity instanceof ArmorStand) && !(livingEntity instanceof Player) && !(livingEntity instanceof Guardian) && livingEntity.isAlive() && MobHeadTextureUtil.matchesEntityAlt(livingEntity);
   }

   public final List scanNearbyCruxMobs(double doubleVal, Set set) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player == null) {
         return CollectionsKt.emptyList();
      } else {
         LocalPlayer player2 = player;
         Vec3 vec = player2.position();
         AABB bounds = new AABB(
            vec.x - doubleVal - (double)1,
            vec.y - doubleVal - (double)1,
            vec.z - doubleVal - (double)1,
            vec.x + doubleVal + (double)1,
            vec.y + doubleVal + (double)1,
            vec.z + doubleVal + (double)1
         );
         Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
         return SequencesKt.toList(
            SequencesKt.mapNotNull(
               SequencesKt.filter(
                  SequencesKt.filter(SequencesKt.filter(sequence, CruxMobScanner.ArmorStandEntityPredicate.INSTANCE), new CruxMobScanner.NearbyEntityRadiusPredicate(vec, doubleVal)),
                  ((kotlin.jvm.functions.Function1) livingEntity -> CruxMobScanner.isNonPlayerMatureEntity((LivingEntity) livingEntity))
               ),
               ((kotlin.jvm.functions.Function1) livingEntity -> CruxMobScanner.matchFilteredMob(set, (LivingEntity) livingEntity))
            )
         );
      }
   }

   static {
   }

   public final LivingEntity resolveBodyEntity(LivingEntity livingEntity2) {
      if (!(livingEntity2 instanceof ArmorStand)) {
         return livingEntity2;
      } else {
         Vec3 vec = livingEntity2.position();
         AABB bounds = new AABB(vec, vec).inflate(1.0, 2.5, 1.0);
         Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
         List list = SequencesKt.toList(SequencesKt.filter(SequencesKt.filter(sequence, CruxMobScanner.LivingEntityPredicate.INSTANCE), ((kotlin.jvm.functions.Function1) livingEntity -> CruxMobScanner.isTargetableMob((LivingEntity) livingEntity))));
         Iterable iterable = list;
         Collection list2 = new ArrayList();

         for (Object item : iterable) {
            LivingEntity livingEntity3 = (LivingEntity)item;
            if (livingEntity3 instanceof Zombie && ((Zombie)livingEntity3).isInvisible()) {
               list2.add(item);
            }
         }

         Iterable iterable2 = (List)list2;
         Iterator it = iterable2.iterator();
         Object obj;
         if (!it.hasNext()) {
            obj = null;
         } else {
            Object item2 = it.next();
            if (!it.hasNext()) {
               obj = (LivingEntity)item2;
            } else {
               LivingEntity livingEntity4 = (LivingEntity)item2;
               double distSq = livingEntity4.position().distanceToSqr(vec);

               do {
                  Object item3 = it.next();
                  LivingEntity livingEntity5 = (LivingEntity)item3;
                  double distSq2 = livingEntity5.position().distanceToSqr(vec);
                  if (Double.compare(distSq, distSq2) > 0) {
                     item2 = item3;
                     distSq = distSq2;
                  }
               } while (it.hasNext());

               obj = (LivingEntity)item2;
            }
         }

         if (obj == null) {
            Iterable iterable3 = list;
            Iterator it2 = iterable3.iterator();
            if (!it2.hasNext()) {
               obj = null;
            } else {
               Object item4 = it2.next();
               if (!it2.hasNext()) {
                  obj = (LivingEntity)item4;
               } else {
                  LivingEntity livingEntity6 = (LivingEntity)item4;
                  double distSq3 = livingEntity6.position().distanceToSqr(vec);

                  do {
                     Object item5 = it2.next();
                     LivingEntity livingEntity7 = (LivingEntity)item5;
                     double distSq4 = livingEntity7.position().distanceToSqr(vec);
                     if (Double.compare(distSq3, distSq4) > 0) {
                        item4 = item5;
                        distSq3 = distSq4;
                     }
                  } while (it2.hasNext());

                  obj = (LivingEntity)item4;
               }
            }

         }

         return ((LivingEntity)(obj));
      }
   }


   private boolean hasNearbyPlayer(LivingEntity livingEntity) {
      ClientLevel level = MinecraftAccessor.getLevel();
      if (level != null) {
         List list = level.players();
         if (list != null) {
            Iterable iterable = list;
            boolean flag;
            if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
               flag = false;
            } else {
               Iterator it = iterable.iterator();

               flag = false;
               while (it.hasNext()) {

                  Object obj = it.next();
                  AbstractClientPlayer abstractClientPlayer = (AbstractClientPlayer)obj;
                  if (abstractClientPlayer != MinecraftAccessor.getPlayer() && WorldUtils.horizontalDistance(abstractClientPlayer.position(), livingEntity.position()) < 3.0) {
                     flag = true;
                     break;
                  }
               }
            }

            return flag;
         }
      }

      return false;
   }

   public static enum MobDisposition {
      FRIENDLY,
      HOSTILE,
      LIGHTNING;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   public static final class LivingEntityPredicate implements Function1 {
      public static final CruxMobScanner.LivingEntityPredicate INSTANCE = new CruxMobScanner.LivingEntityPredicate();

      public final Boolean isLivingEntity(Object obj) {
         return obj instanceof LivingEntity;
      }

      @Override
      public Object invoke(Object obj) {
         return this.isLivingEntity(obj);
      }
   }

   public static final class ArmorStandEntityPredicate implements Function1 {
      public static final CruxMobScanner.ArmorStandEntityPredicate INSTANCE = new CruxMobScanner.ArmorStandEntityPredicate();

      public final Boolean isLivingEntity(Object obj) {
         return obj instanceof LivingEntity;
      }

      @Override
      public Object invoke(Object obj) {
         return this.isLivingEntity(obj);
      }
   }

   public static final class NearbyEntityRadiusPredicate implements Function1 {
      public final Vec3 center;
      public final double maxDistance;

      public NearbyEntityRadiusPredicate(Vec3 center2, double maxDistance2) {
         this.center = center2;
         this.maxDistance = maxDistance2;
      }

      public final Boolean isWithinRadius(Entity entity) {
         return entity.position().distanceTo(this.center) < this.maxDistance;
      }

      @Override
      public Object invoke(Object obj) {
         return this.isWithinRadius((Entity)obj);
      }
   }
}
