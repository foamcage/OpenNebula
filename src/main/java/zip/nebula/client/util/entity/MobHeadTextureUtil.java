package zip.nebula.client.util.entity;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Ref.DoubleRef;
import kotlin.jvm.internal.Ref.ObjectRef;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.StringsKt;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.entity.LevelEntityGetter;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.scores.PlayerTeam;
import zip.nebula.client.event.ClientEvent;
import zip.nebula.client.mixins.accessor.LevelAccessor;
import zip.nebula.client.network.http.HypixelElectionService;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.ServerPositionTracker;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.level.block.state.BlockState;
public final class MobHeadTextureUtil {

   public static boolean matchesEntity(Entity entity, Entity entity2, double doubleVal, double doubleVal2, Rotation rotation, int idx, Object obj) {
      if ((idx & 2) != 0) {
         doubleVal = 0.1;
      }

      if ((idx & 4) != 0) {
         doubleVal2 = 4.5;
      }

      if ((idx & 8) != 0) {
         rotation = Rotation.COMPANION.getRotationSecondary();
      }

      return matchesEntity(entity, entity2, doubleVal, doubleVal2, rotation);
   }

   public static final BlockPos resolveBlockPosForEntity(Entity entity) {
      BlockPos pos = (BlockPos)CollectionsKt.firstOrNull(resolveItemsForEntity(entity));
      if (pos == null) {
         pos = resolveBlockPosForEntityPrimary(entity);
      }

      return pos;
   }

   private static final void processEntity(Entity entity, ObjectRef objectRef, DoubleRef doubleRef, ObjectRef objectRef2, BlockPos pos, AABB bounds) {
      boolean flag = bounds.maxX > entity.getBoundingBox().minX
         && bounds.minX < entity.getBoundingBox().maxX
         && bounds.maxZ > entity.getBoundingBox().minZ
         && bounds.minZ < entity.getBoundingBox().maxZ;
      if (flag && entity.getBoundingBox().minY >= bounds.maxY - 0.5) {
         double value = Math.max(bounds.minX, entity.getBoundingBox().minX);
         double value2 = Math.min(bounds.maxX, entity.getBoundingBox().maxX);
         double value3 = Math.max(bounds.minZ, entity.getBoundingBox().minZ);
         double value4 = Math.min(bounds.maxZ, entity.getBoundingBox().maxZ);
         double value5 = (value2 - value) * (value4 - value3);
         AABB element = (AABB)objectRef.element;
         if (element == null || bounds.maxY > element.maxY || bounds.maxY == element.maxY && value5 > doubleRef.element) {
            objectRef.element = bounds;
            objectRef2.element = pos;
            doubleRef.element = value5;
         }
      }
   }

   public static final boolean matchesPlayer(LocalPlayer player, String str) {
      Iterable iterable = resolveItemsForPlayer(player);
      boolean flag;
      if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
         flag = false;
      } else {
         Iterator it = iterable.iterator();

         flag = false;
         while (it.hasNext()) {

            Object obj = it.next();
            String text = (String)obj;
            if (StringsKt.contains(str, text, true)) {
               flag = true;
               break;
            }
         }
      }

      return flag;
   }

   public static final boolean matchesEntity(Entity entity, ArmorStand armorStand) {
      return !Objects.equals(armorStand, entity);
   }

   public static String resolveLabelForEntity(LivingEntity livingEntity, EquipmentSlot equipmentSlot, int idx, Object obj) {
      if ((idx & 1) != 0) {
         equipmentSlot = EquipmentSlot.HEAD;
      }

      return resolveLabelForEntity(livingEntity, equipmentSlot);
   }

   public static final boolean matchesPlayer(Player player) {
      return player.getUUID().version() == 1;
   }

   public static final BlockPos resolveBlockPosForEntityPrimary(Entity entity) {
      BlockPos pos = resolveBlockPosForEntitySecondary(entity);
      VoxelShape collisionShape = entity.level().getBlockState(pos).getCollisionShape(entity.level(), pos);
      return !collisionShape.isEmpty() && entity.getY() - (double)pos.getY() >= collisionShape.max(Axis.Y) - 0.001 ? pos : pos.below();
   }

   public static final LevelEntityGetter computeLevelEntityGetter(Level level) {
      return ((LevelAccessor)level).invokeGetEntities();
   }

   public static final String resolveLabelForEntity(LivingEntity livingEntity, EquipmentSlot equipmentSlot) {
      ResolvableProfile resolvableProfile = computeResolvableProfile(livingEntity, equipmentSlot);
      if (resolvableProfile != null) {
         GameProfile gameProfile = resolvableProfile.partialProfile();
         if (gameProfile != null) {
            PropertyMap propertyMap = gameProfile.properties();
            if (propertyMap != null) {
               Collection collection = propertyMap.get("textures");
               if (collection != null) {
                  Property property = (Property)CollectionsKt.firstOrNull(collection);
                  if (property != null) {
                     return property.value();
                  }
               }
            }
         }
      }

      return null;
   }

   public static final Vec3 resolveVecForPlayer(LocalPlayer player) {
      return ServerPositionTracker.INSTANCE.getEffectivePosition(player);
   }

   public static final boolean matchesEntity(LivingEntity livingEntity) {
      final kotlin.jvm.functions.Function1 captured1 = entity -> MobHeadTextureUtil.matchesEntityPrimary((Entity) entity);
      return livingEntity.getRootVehicle().getSelfAndPassengers().anyMatch(((java.util.function.Predicate) arg -> MobHeadTextureUtil.matchesFunction(captured1, arg)));
   }

   public static final Vec3 resolveVecForEntity(Entity entity) {
      if (!entity.onGround() && !entity.isInLiquid()) {
         double value = (double)entity.getBbWidth() / 2.0;
         float bbHeight = entity.getBbHeight();
         MutableBlockPos mutableBlockPos = new MutableBlockPos(entity.getX(), entity.getY(), entity.getZ());

         while (mutableBlockPos.getY() > entity.level().getMinY()) {
            BlockState blockState = entity.level().getBlockState(mutableBlockPos);
            VoxelShape collisionShape = blockState.getCollisionShape(entity.level(), mutableBlockPos);
            if (!collisionShape.isEmpty() || !blockState.getFluidState().isEmpty()) {
               double value2 = (double)mutableBlockPos.getY() + (collisionShape.isEmpty() ? (double)blockState.getFluidState().getHeight(entity.level(), mutableBlockPos) : collisionShape.max(Axis.Y));
               AABB bounds = new AABB(entity.getX() - value, value2, entity.getZ() - value, entity.getX() + value, value2 + (double)bbHeight, entity.getZ() + value);
               return matchesBounds(bounds, entity.level()) ? new Vec3(entity.getX(), value2, entity.getZ()) : entity.position();
            }

            mutableBlockPos.move(Direction.DOWN);
         }

         return entity.position();
      } else {
         return entity.position();
      }
   }

   public static double resolveDistanceForPlayer(Player player, Vec3 vec, int idx, Object obj) {
      if ((idx & 1) != 0) {
         vec = player.position();
      }

      return resolveDistanceForPlayer(player, vec);
   }

   public static final Sequence getSequence() {
      ClientLevel level = MinecraftAccessor.getLevel();
      if (level != null) {
         LevelEntityGetter levelEntityGetter = computeLevelEntityGetter(level);
         if (levelEntityGetter != null) {
            Iterable all = levelEntityGetter.getAll();
            if (all != null) {
               Sequence sequence = CollectionsKt.asSequence(all);
               if (sequence != null) {
                  return sequence;
               }
            }
         }
      }

      return SequencesKt.emptySequence();
   }

   public static final boolean matchesEntityAlt(Entity entity) {
      return entity.level().getEntity(entity.getId()) == entity;
   }

   public static final Sequence resolveSequenceForEntity(Entity entity) {
      AABB bounds = entity.getBoundingBox().inflate(0.25, 2.0, 0.25);
      Sequence sequence = resolveSequenceForBounds(bounds);
      return SequencesKt.filter(SequencesKt.filter(sequence, MobHeadTextureUtil.ConsumerCallback.INSTANCE), ((kotlin.jvm.functions.Function1) armorStand -> MobHeadTextureUtil.matchesEntity(entity, (ArmorStand) armorStand)));
   }

   public static final void processLinkedList(LinkedList linkedList, Entity entity) {
      linkedList.add(entity);
   }

   public static final boolean matchesEntityAlt(LivingEntity livingEntity, Entity entity) {
      return entity instanceof LivingEntity
         && (
            Objects.equals(entity, livingEntity)
               || Objects.equals(((LivingEntity)entity).getVehicle(), livingEntity)
               || Objects.equals(((LivingEntity)entity).getFirstPassenger(), livingEntity)
               || ((LivingEntity)entity).isInvisible()
                  && resolveDistanceForEntityPrimary((LivingEntity)entity) >= Float.MAX_VALUE
                  && ((LivingEntity)entity).getBoundingBox().intersects(livingEntity.getBoundingBox())
         );
   }

   // $VF: Could not properly define all variable types!
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public static final double resolveDistanceForPlayer(Player player) {
      MobEffectInstance effect = player.getEffect(MobEffects.JUMP_BOOST);
      int idx = effect != null ? effect.getAmplifier() : -1;
      return switch (idx + 1) {
         case 0 -> 1.2522;
         default -> {
            double value = 0.42 + (double)MinecraftAccessor.getPlayer().getJumpBoostPower();
            yield value * value / 0.16 * 0.95;
         }
         case 2 -> 2.6;
         case 3 -> 3.4;
         case 4 -> 4.3;
         case 5 -> 5.3;
         case 6 -> 6.01;
      };
   }

   public static final double resolveDistanceForPlayerPrimary(Player player) {
      return player.getPose() == Pose.CROUCHING ? 1.27 : 1.62;
   }

   public static final double resolveDistanceForPlayer(Player player, Vec3 vec) {
      return player.getAbilities().flying
         ? 1.62
         : (!player.level().noCollision(player, player.getDimensions(Pose.SWIMMING).makeBoundingBox(vec).deflate(1.0E-7)) ? resolveDistanceForPlayerPrimary(player) : 1.27);
   }

   public static final boolean matchesFunction(Function1 callback, Object obj) {
      return (Boolean)callback.invoke(obj);
   }

   public static final boolean matchesPlayerPrimary(Player player) {
      return player.getUUID().version() == 4 || matchesPlayer(player);
   }

   public static final Vec3 transformVec(Vec3 vec) {
      ClientLevel level = MinecraftAccessor.getLevel();
      MutableBlockPos mutableBlockPos = new MutableBlockPos(vec.x, vec.y, vec.z);
      int y = mutableBlockPos.getY();

      while (mutableBlockPos.getY() > level.getMinY()) {
         VoxelShape collisionShape = level.getBlockState(mutableBlockPos).getCollisionShape(level, mutableBlockPos);
         if (collisionShape.isEmpty()) {
            mutableBlockPos.move(Direction.DOWN);
         } else {
            double value = (double)mutableBlockPos.getY() + collisionShape.max(Axis.Y);
            AABB bounds = new AABB(vec.x - 0.3, value, vec.z - 0.3, vec.x + 0.3, value + 1.5, vec.z + 0.3);
            if (matchesBounds(bounds, level)) {
               return new Vec3(vec.x, value, vec.z);
            }

            if (mutableBlockPos.getY() < y) {
               return vec;
            }

            mutableBlockPos.move(Direction.DOWN);
         }
      }

      return vec;
   }

   public static final boolean matchesBounds(AABB bounds, Level level) {
      int idx = (int)Math.floor(bounds.minX);
      int index = (int)Math.floor(bounds.maxX);
      int index2 = (int)Math.floor(bounds.minY) + 1;
      int index3 = (int)Math.floor(bounds.maxY);
      int index4 = (int)Math.floor(bounds.minZ);
      int index5 = (int)Math.floor(bounds.maxZ);
      for (int index6 = idx; index6 <= index; index6++) {
            for (int index7 = index2; index7 <= index3; index7++) {
                  for (int index8 = index4; index8 <= index5; index8++) {
                        BlockPos pos = new BlockPos(index6, index7, index8);
                        VoxelShape collisionShape = level.getBlockState(pos).getCollisionShape(level, pos);
                        if (!collisionShape.isEmpty() && collisionShape.bounds().move(pos).intersects(bounds)) {
                           return false;
                        }

                  }

            }

      }

      return true;
   }

   public static final AABB resolveBoundsForEntity(Entity entity, float floatVal) {
      Vec3 vec = resolveVecForEntity(entity, floatVal);
      Vec3 vec2 = vec.subtract(entity.position());
      return entity.getBoundingBox().move(vec2);
   }

   public static final Vec3 resolveVecForPlayerAlt(Player player) {
      return player.position().add(0.0, resolveDistanceForPlayerPrimary(player), 0.0);
   }

   public static final Vec3 resolveVecForEntity(Entity entity, float floatVal) {
      return !entity.isAlive()
         ? entity.position()
         : new Vec3(
            entity.xOld + (entity.getX() - entity.xOld) * (double)floatVal,
            entity.yOld + (entity.getY() - entity.yOld) * (double)floatVal,
            entity.zOld + (entity.getZ() - entity.zOld) * (double)floatVal
         );
   }

   public static final Sequence resolveSequenceForBounds(AABB bounds) {
      LinkedList list = new LinkedList();
      computeLevelEntityGetter(MinecraftAccessor.getLevel()).get(bounds, ((java.util.function.Consumer) entity -> MobHeadTextureUtil.processLinkedList(list, (Entity) entity)));
      return CollectionsKt.asSequence(list);
   }

   public static final ResolvableProfile computeResolvableProfile(LivingEntity livingEntity, EquipmentSlot equipmentSlot) {
      return (ResolvableProfile)livingEntity.getItemBySlot(equipmentSlot).getComponents().get(DataComponents.PROFILE);
   }

   public static final List resolveItemsForEntity(Entity entity) {
      BlockPos pos = resolveBlockPosForEntityPrimary(entity);
      if (entity.onGround() && WorldUtils.getBlockStateOrCached(pos).getCollisionShape(entity.level(), pos).isEmpty()) {
         BlockPos[] posArr = new BlockPos[]{
            BlockPos.containing(entity.getBoundingBox().minX, entity.getY() - 0.5, entity.getBoundingBox().minZ),
            BlockPos.containing(entity.getBoundingBox().maxX, entity.getY() - 0.5, entity.getBoundingBox().minZ),
            BlockPos.containing(entity.getBoundingBox().minX, entity.getY() - 0.5, entity.getBoundingBox().maxZ),
            BlockPos.containing(entity.getBoundingBox().maxX, entity.getY() - 0.5, entity.getBoundingBox().maxZ)
         };
         Iterable iterable = CollectionsKt.listOf(posArr);
         Collection list = new ArrayList();

         for (Object item : iterable) {
            BlockPos pos2 = (BlockPos)item;
            if (!WorldUtils.getBlockStateOrCached(pos2).getCollisionShape(entity.level(), pos2).isEmpty()) {
               list.add(item);
            }
         }

         return (List)list;
      } else {
         return CollectionsKt.listOf(pos);
      }
   }

   public static final boolean matchesEntity(Entity entity, Entity entity2, double doubleVal, double doubleVal2, Rotation rotation) {
      AABB bounds = entity2.getBoundingBox().inflate(doubleVal, doubleVal, doubleVal);
      Vec3 position = rotation.getPosition();
      if (bounds.contains(entity.getEyePosition())) {
         return true;
      } else {
         double value = 1.0 / position.x;
         double value2 = 1.0 / position.y;
         double value3 = 1.0 / position.z;
         double value4 = (bounds.minX - entity.getEyePosition().x) * value;
         double value5 = (bounds.maxX - entity.getEyePosition().x) * value;
         double value6 = (bounds.minY - entity.getEyePosition().y) * value2;
         double value7 = (bounds.maxY - entity.getEyePosition().y) * value2;
         double value8 = (bounds.minZ - entity.getEyePosition().z) * value3;
         double value9 = (bounds.maxZ - entity.getEyePosition().z) * value3;
         double value10 = Math.max(Math.max(Math.min(value4, value5), Math.min(value6, value7)), Math.min(value8, value9));
         double value11 = Math.min(Math.min(Math.max(value4, value5), Math.max(value6, value7)), Math.max(value8, value9));
         return value11 >= 0.0 && value10 <= value11 && value10 <= doubleVal2;
      }
   }

   public static final List resolveItemsForPlayer(LocalPlayer player) {
      String[] strs = new String[]{player.getGameProfile().name(), resolveLabelForPlayer(player)};
      return CollectionsKt.listOfNotNull(strs);
   }

   static {
   }

   public static final boolean matchesEntityPrimary(Entity entity) {
      return entity instanceof LivingEntity && ((LivingEntity)entity).getHealth() == 1.0F && resolveDistanceForEntityPrimary((LivingEntity)entity) > 1.0;
   }

   public static final String resolveLabelForPlayer(LocalPlayer player) {
      PlayerTeam team = player.getTeam();
      if (team != null) {
         Collection players = team.getPlayers();
         if (players != null) {
            for (Object item : players) {
               String str = (String)item;
               if (!Objects.equals(str, player.getName().tryCollapseToString())) {
                  return (String)item;
               }
            }

            return (String)null;
         }
      }

      return null;
   }


   public static final BlockPos resolveBlockPosForEntitySecondary(Entity entity) {
      return BlockPos.containing(entity.getX(), entity.getY(), entity.getZ());
   }

   public static final boolean matchesPlayerPrimary(LocalPlayer player, String str) {
      if (str != null) {
         Iterable iterable = resolveItemsForPlayer(player);
         boolean flag;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            flag = false;
         } else {
            Iterator it = iterable.iterator();

            flag = false;
            while (it.hasNext()) {

               Object obj = it.next();
               String text = (String)obj;
               if (StringsKt.equals(text, str, true)) {
                  flag = true;
                  break;
               }
            }
         }

         if (flag) {
            return true;
         }
      }

      return false;
   }

   public static final double resolveDistanceForEntity(LivingEntity livingEntity) {
      double value = resolveDistanceForEntityPrimary(livingEntity);
      return HypixelElectionService.INSTANCE.matchesEntriesList("DOUBLE MOBS HP!!!")
         ? value / (double)2
         : (HypixelElectionService.INSTANCE.matchesEntriesList("Work Harder") ? value / 1.1 : value);
   }

   public static final boolean matchesPlayerSecondary(Player player) {
      return player.getUUID().version() == 2;
   }

   public static final Vec3 resolveVecForEntityPrimary(Entity entity) {
      int idx = Mth.floor(entity.getBoundingBox().minX);
      int index = Mth.floor(entity.getBoundingBox().maxX);
      int index2 = Mth.floor(entity.getBoundingBox().minZ);
      int index3 = Mth.floor(entity.getBoundingBox().maxZ);
      int index4 = Mth.floor(entity.getBoundingBox().minY - 0.01);
      Iterable entitiesOfClass = entity.level().getEntitiesOfClass(Shulker.class, entity.getBoundingBox().expandTowards(0.0, -11.0, 0.0));
      int index5 = 0;
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(entitiesOfClass, 10));

      for (Object item : entitiesOfClass) {
         Shulker shulker = (Shulker)item;
         list.add(shulker.blockPosition());
      }

      List list2 = (List)list;

      for (int i = 0; i < 11; i++) {
         index5 = index4 - i;
         ObjectRef objectRef = new ObjectRef();
         ObjectRef objectRef2 = new ObjectRef();
         DoubleRef doubleRef = new DoubleRef();
         doubleRef.element = -1.0;
         for (int index6 = idx; index6 <= index; index6++) {
               for (int index7 = index2; index7 <= index3; index7++) {
                     BlockPos pos = new BlockPos(index6, index5, index7);
                     BlockState blockState = entity.level().getBlockState(pos);
                     FluidState fluidState = entity.level().getFluidState(pos);
                     VoxelShape voxelShape = !fluidState.isEmpty() ? Shapes.block() : blockState.getCollisionShape(entity.level(), pos);

                     for (AABB toAabb : voxelShape.toAabbs()) {
                        processEntity(entity, objectRef, doubleRef, objectRef2, pos, toAabb.move(pos));
                     }

               }

         }

         for (BlockPos pos2 : ((Iterable<BlockPos>)(list2))) {
            if (pos2.getY() == index5) {
               processEntity(entity, objectRef, doubleRef, objectRef2, pos2, new AABB(pos2));
            }
         }

         AABB element = (AABB)objectRef.element;
         BlockPos element2 = (BlockPos)objectRef2.element;
         if (element != null && element2 != null) {
            double value = RangesKt.coerceIn(entity.getX(), (double)element2.getX() + 0.001, (double)element2.getX() + 0.999);
            double value2 = RangesKt.coerceIn(entity.getZ(), (double)element2.getZ() + 0.001, (double)element2.getZ() + 0.999);
            return new Vec3(value, element.maxY, value2);
         }
      }

      return null;
   }

   public static final double resolveDistanceForEntityPrimary(LivingEntity livingEntity) {
      double value;
      try {
         value = livingEntity.getAttributeBaseValue(Attributes.MAX_HEALTH);
      } catch (Exception ex) {
         value = (double)livingEntity.getMaxHealth();
      }

      return value;
   }

   public static final ArmorStand resolveArmorStandForEntity(Entity entity) {
      Sequence sequence = resolveSequenceForEntity(entity);
      Iterator it = sequence.iterator();
      Object obj;
      if (!it.hasNext()) {
         obj = null;
      } else {
         Object item = it.next();
         if (!it.hasNext()) {
            obj = item;
         } else {
            ArmorStand armorStand = (ArmorStand)item;
            float distance = armorStand.distanceTo(entity);

            do {
               Object item2 = it.next();
               ArmorStand armorStand2 = (ArmorStand)item2;
               float distance2 = armorStand2.distanceTo(entity);
               if (Float.compare(distance, distance2) > 0) {
                  item = item2;
                  distance = distance2;
               }
            } while (it.hasNext());

            obj = item;
         }
      }

      return (ArmorStand)obj;
   }


   public static final boolean matchesEntityPrimaryAlt(LivingEntity livingEntity) {
      return livingEntity == null || !matchesEntityAlt(livingEntity) || (double)livingEntity.getHealth() <= 0.0;
   }

   public static final boolean matchesEntitySecondary(Entity entity) {
      int idx = Mth.floor(entity.getBoundingBox().minX);
      int index = Mth.floor(entity.getBoundingBox().maxX);
      int index2 = Mth.floor(entity.getBoundingBox().minY);
      int index3 = Mth.floor(entity.getBoundingBox().maxY);
      int index4 = Mth.floor(entity.getBoundingBox().minZ);
      int index5 = Mth.floor(entity.getBoundingBox().maxZ);
      for (int index6 = idx; index6 <= index; index6++) {
            for (int index7 = index2; index7 <= index3; index7++) {
                  for (int index8 = index4; index8 <= index5; index8++) {
                        if (entity.level().getBlockState(new BlockPos(index6, index7, index8)).is(Blocks.NETHER_PORTAL)) {
                           return true;
                        }

                  }

            }

      }

      return false;
   }

   public static final class ConsumerCallback implements Function1 {
      public static final MobHeadTextureUtil.ConsumerCallback INSTANCE = new MobHeadTextureUtil.ConsumerCallback();

      public final Boolean resolveFlagForPayload(Object obj) {
         return obj instanceof ArmorStand;
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveFlagForPayload(obj);
      }
   }
}
