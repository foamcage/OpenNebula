package zip.nebula.client.util.pathfinding.walk;

import java.util.Collection;
import java.util.Iterator;
import java.util.Objects;
import java.util.Set;
import java.util.function.Predicate;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.StringsKt;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.animal.allay.Allay;
import net.minecraft.world.entity.animal.bee.Bee;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementInputTracker;
import zip.nebula.client.util.rotation.human.AimPointSampler;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.world.RaycastUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import zip.nebula.client.util.pathfinding.grid.BlockStateTableSerializer;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
public final class JumpTrajectorySimulator {
   public static final JumpTrajectorySimulator INSTANCE = new JumpTrajectorySimulator();
   public static double distance;
   public static long timestamp;
   public static final Set itemSet;
   public static final Predicate MATCH_PREDICATE = entity -> JumpTrajectorySimulator.canEntity((Entity) entity);

   public final boolean isState() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player == null) {
         return false;
      } else {
         LocalPlayer player2 = player;
         ClientLevel level = MinecraftAccessor.getLevel();
         if (level == null) {
            return false;
         } else {
            ClientLevel level2 = level;
            final kotlin.jvm.functions.Function1 captured1 = blockState -> JumpTrajectorySimulator.isBlockState((BlockState) blockState);
            if (level2.getBlockStatesIfLoaded(player2.getBoundingBox()).anyMatch(((java.util.function.Predicate) arg -> JumpTrajectorySimulator.isTransformCallback(captured1, arg)))) {
               return true;
            } else {
               double distance2 = MovementInputTracker.INSTANCE.getDistance();
               long nowNanos = System.nanoTime();
               if (distance2 >= distance || nowNanos - timestamp > 30000000000L) {
                  distance = distance2;
                  timestamp = nowNanos;
               }

               return distance2 < distance * 0.75;
            }
         }
      }
   }

   public final boolean hasArmorStand(ArmorStand armorStand) {
      Component customName = armorStand.getCustomName();
      if (customName != null) {
         String text = customName.getString();
         if (text != null) {
            return StringsKt.contains(text, "Flux", true);
         }
      }

      return false;
   }

   public final boolean isStatePrimary() {
      return this.isPosition(MinecraftAccessor.getPlayer().getEyePosition(), Rotation.COMPANION.getRotationSecondary());
   }

   public final boolean isPosition(Vec3 vec, Rotation rotation) {
      Vec3 vec2 = rotation.getPosition().scale(4.5);
      Vec3 vec3 = vec.add(vec2);
      AABB bounds = MinecraftAccessor.getPlayer().getBoundingBox().inflate(4.5);
      Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
      Sequence sequence2 = SequencesKt.filter(SequencesKt.filter(sequence, JumpTrajectorySimulator.Holder.INSTANCE), ((kotlin.jvm.functions.Function1) armorStand -> JumpTrajectorySimulator.isArmorStand((ArmorStand) armorStand)));
      Iterator it = sequence2.iterator();

      boolean matched = false;
      while (it.hasNext()) {
         ArmorStand armorStand2 = (ArmorStand)it.next();
         if (armorStand2.getBoundingBox().inflate(0.8).clip(vec, vec3).isPresent()) {
            matched = true;
            break;
         }
      }

      return matched;
   }

   public final boolean isFactor(float floatVal, double doubleVal, boolean flag, int idx, double metric, int index, Double nextMetric) {
      return (Boolean)this.resolvePair(floatVal, doubleVal, flag, idx, metric, index, nextMetric).getFirst();
   }

   public static boolean invokeWithDefaults(
      JumpTrajectorySimulator jumpTrajectorySimulator, float floatVal, double doubleVal, boolean flag, int idx, double metric, int index, Double nextMetric, int defaultMask, Object obj
   ) {
      if ((defaultMask & 2) != 0) {
         doubleVal = 0.65;
      }

      if ((defaultMask & 4) != 0) {
         flag = true;
      }

      if ((defaultMask & 8) != 0) {
         idx = 20;
      }

      if ((defaultMask & 16) != 0) {
         metric = 1.5;
      }

      if ((defaultMask & 32) != 0) {
         index = 0;
      }

      if ((defaultMask & 64) != 0) {
         nextMetric = null;
      }

      return jumpTrajectorySimulator.isFactor(floatVal, doubleVal, flag, idx, metric, index, nextMetric);
   }

   public final Pair resolvePair(float floatVal, double doubleVal, boolean flag, int idx, double metric, int nextIndex, Double nextMetric) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player == null) {
         return TuplesKt.to(false, Vec3.ZERO);
      } else {
         LocalPlayer player2 = player;
         ClientLevel level = MinecraftAccessor.getLevel();
         if (level == null) {
            return TuplesKt.to(false, Vec3.ZERO);
         } else {
            ClientLevel level2 = level;
            PlayerPhysicsSimulator playerPhysicsSimulator = new PlayerPhysicsSimulator(level2, player2);
            playerPhysicsSimulator.applyPlayer(player2);
            playerPhysicsSimulator.setFactor(floatVal);
            playerPhysicsSimulator.setSecondaryFactor(1.0F);
            playerPhysicsSimulator.setAlternateFactor(0.0F);
            playerPhysicsSimulator.setInternalEnabled(flag);
            playerPhysicsSimulator.setExtendedEnabled(false);
            playerPhysicsSimulator.setDirectEnabled(player2.isShiftKeyDown());
            double x = playerPhysicsSimulator.getPosition().x;
            double z = playerPhysicsSimulator.getPosition().z;
            double y = playerPhysicsSimulator.getPosition().y;
            boolean matched = !this.isWorldLevel(level2, playerPhysicsSimulator.getBoundingBox());
            double value = nextMetric != null ? RangesKt.coerceAtLeast(nextMetric.doubleValue(), doubleVal) : doubleVal;
            double value2 = value * value;
            boolean matched2 = false;
            int index = 0;

            for (int i = 0; i < idx; i++) {
               double x2 = playerPhysicsSimulator.getPosition().x;
               double z2 = playerPhysicsSimulator.getPosition().z;
               playerPhysicsSimulator.processTargetExtended();
               if (playerPhysicsSimulator.getPosition().y < y - metric) {
                  return TuplesKt.to(false, playerPhysicsSimulator.getPosition());
               }

               if (matched && this.isWorldLevel(level2, playerPhysicsSimulator.getBoundingBox())) {
                  return TuplesKt.to(false, playerPhysicsSimulator.getPosition());
               }

               double value3 = playerPhysicsSimulator.getPosition().x - x;
               double value4 = playerPhysicsSimulator.getPosition().z - z;
               if (value3 * value3 + value4 * value4 >= value2) {
                  if (nextIndex <= 0) {
                     return this.resolvePair(playerPhysicsSimulator, level2, matched, idx);
                  }

                  matched2 = true;
               }

               if (matched2) {
                  if (playerPhysicsSimulator.isEnabled()) {
                     if (++index >= nextIndex) {
                        return this.resolvePair(playerPhysicsSimulator, level2, matched, idx);
                     }
                  } else {
                     index = 0;
                  }
               }

               if (playerPhysicsSimulator.isPrimaryEnabled()) {
                  return TuplesKt.to(false, playerPhysicsSimulator.getPosition());
               }

               double value5 = playerPhysicsSimulator.getPosition().x - x2;
               double value6 = playerPhysicsSimulator.getPosition().z - z2;
               if (value5 * value5 + value6 * value6 < 1.0E-6 && playerPhysicsSimulator.isEnabled()) {
                  return TuplesKt.to(false, playerPhysicsSimulator.getPosition());
               }
            }

            return TuplesKt.to(false, playerPhysicsSimulator.getPosition());
         }
      }
   }

   public static Pair invokeWithDefaultsPrimary(JumpTrajectorySimulator jumpTrajectorySimulator, float floatVal, double doubleVal, boolean flag, int idx, double metric, int index, Double nextMetric, int defaultMask, Object obj) {
      if ((defaultMask & 2) != 0) {
         doubleVal = 0.65;
      }

      if ((defaultMask & 4) != 0) {
         flag = true;
      }

      if ((defaultMask & 8) != 0) {
         idx = 20;
      }

      if ((defaultMask & 16) != 0) {
         metric = 1.5;
      }

      if ((defaultMask & 32) != 0) {
         index = 0;
      }

      if ((defaultMask & 64) != 0) {
         nextMetric = null;
      }

      return jumpTrajectorySimulator.resolvePair(floatVal, doubleVal, flag, idx, metric, index, nextMetric);
   }

   private Pair resolvePair(PlayerPhysicsSimulator playerPhysicsSimulator, Level level, boolean flag, int idx) {
      Vec3 position = playerPhysicsSimulator.getPosition();
      if (!flag) {
         return TuplesKt.to(true, position);
      } else {
         playerPhysicsSimulator.setSecondaryFactor(0.0F);
         playerPhysicsSimulator.setInternalEnabled(false);

         for (int i = 0; i < idx; i++) {
            Vec3 position2 = playerPhysicsSimulator.getPosition();
            playerPhysicsSimulator.processTargetExtended();
            if (INSTANCE.isWorldLevel(level, playerPhysicsSimulator.getBoundingBox())) {
               return TuplesKt.to(false, position);
            }

            if (playerPhysicsSimulator.isEnabled() && playerPhysicsSimulator.getPosition().distanceToSqr(position2) < 1.0E-6) {
               return TuplesKt.to(true, position);
            }
         }

         return TuplesKt.to(true, position);
      }
   }

   public final boolean isWorldLevel(Level level, AABB bounds) {
      AABB bounds2 = bounds.inflate(0.001, 0.0, 0.001).setMinY(bounds.minY - 0.01);
      Iterable iterable = BlockPos.betweenClosed(
         BlockPos.containing(bounds2.minX, bounds2.minY, bounds2.minZ), BlockPos.containing(bounds2.maxX, bounds2.maxY, bounds2.maxZ)
      );
      boolean flag;
      if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
         flag = false;
      } else {
         Iterator it = iterable.iterator();

         flag = false;
         while (it.hasNext()) {
            BlockPos pos = (BlockPos)it.next();
            BlockState blockState = level.getBlockState(pos);
            FluidState fluidState = blockState.getFluidState();
            if (fluidState.is(FluidTags.LAVA) && (double)((float)pos.getY() + fluidState.getHeight(level, pos)) > bounds.minY
               || BlockStateTableSerializer.INSTANCE.isDamageHazardBlock(blockState)) {
               flag = true;
               break;
            }
         }
      }

      return flag;
   }

   public final boolean isTargetEntity(LivingEntity livingEntity) {
      Entity rootVehicle = livingEntity.getRootVehicle();
      if (!rootVehicle.onGround() && !rootVehicle.isInLiquid() && !rootVehicle.isNoGravity() && !(rootVehicle.getY() >= rootVehicle.yo)) {
         Iterable iterable = itemSet;
         boolean flag;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            flag = false;
         } else {
            Iterator it = iterable.iterator();

            flag = false;
            while (it.hasNext()) {
               Class classVal = (Class)it.next();
               if (classVal.isInstance(rootVehicle)) {
                  flag = true;
                  break;
               }
            }
         }

         if (!flag) {
            return this.isEntity(rootVehicle);
         }
      }

      return false;
   }

   public final boolean isEntity(Entity entity) {
      return this.isWorldLevelPrimary(entity.level(), entity.getBoundingBox());
   }

   public final boolean isWorldLevelPrimary(Level level, AABB bounds) {
      MutableBlockPos mutableBlockPos = new MutableBlockPos();
      int idx = (int)Math.floor(bounds.minY - 0.01);
      int minY = level.getMinY();
      for (; idx >= minY; idx--) {
            int index = (int)Math.floor(bounds.minX);
            int index2 = (int)Math.floor(bounds.maxX - 1.0E-7);
            for (; index <= index2; index++) {
                  int index3 = (int)Math.floor(bounds.minZ);
                  int index4 = (int)Math.floor(bounds.maxZ - 1.0E-7);
                  for (; index3 <= index4; index3++) {
                        mutableBlockPos.set(index, idx, index3);
                        BlockState blockState = level.getBlockState(mutableBlockPos);
                        if (!blockState.getFluidState().isEmpty()) {
                           return false;
                        }

                        VoxelShape collisionShape = blockState.getCollisionShape(level, mutableBlockPos);
                        if (!collisionShape.isEmpty()
                           && (double)index + collisionShape.max(Axis.X) > bounds.minX
                           && (double)index + collisionShape.min(Axis.X) < bounds.maxX
                           && (double)index3 + collisionShape.max(Axis.Z) > bounds.minZ
                           && (double)index3 + collisionShape.min(Axis.Z) < bounds.maxZ) {
                           return false;
                        }

                  }

            }

                  }

      return true;
   }

   public final boolean isTargetEntity(LivingEntity livingEntity, boolean flag, boolean enabled, boolean nextEnabled, Function2 block) {
      Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
      AABB boundingBox = livingEntity.getBoundingBox();
      Vec3 vec = new Vec3((boundingBox.minX + boundingBox.maxX) / 2.0, (boundingBox.minY + boundingBox.maxY) / 2.0, (boundingBox.minZ + boundingBox.maxZ) / 2.0);
      Vec3[] vecs = new Vec3[]{vec, new Vec3(vec.x, boundingBox.maxY - 0.1, vec.z), new Vec3(vec.x, boundingBox.minY + 0.1, vec.z)};
      Vec3[] vecs2 = vecs;
      int idx = 0;
      int length = vecs.length;

      boolean matched = false;
      for (; idx < length; idx++) {
         Vec3 vec2 = vecs2[idx];
         if (RaycastUtil.raycastBlockDefault(RaycastUtil.INSTANCE, eyePosition, vec2, flag, enabled, nextEnabled, false, block, 32, null).getType()
            == HitResult.Type.MISS) {
            matched = true;
            break;
         }
      }

      return matched;
   }

   public static boolean invokeWithDefaults(JumpTrajectorySimulator jumpTrajectorySimulator, LivingEntity livingEntity, boolean flag, boolean enabled, boolean nextEnabled, Function2 block, int idx, Object obj) {
      if ((idx & 2) != 0) {
         flag = false;
      }

      if ((idx & 4) != 0) {
         enabled = false;
      }

      if ((idx & 8) != 0) {
         nextEnabled = false;
      }

      if ((idx & 16) != 0) {
         block = null;
      }

      return jumpTrajectorySimulator.isTargetEntity(livingEntity, flag, enabled, nextEnabled, block);
   }

   public final Vec3 resolvePosition(LivingEntity livingEntity, Vec3 vec, double doubleVal, Function1 callback) {
      Vec3 position = Rotation.COMPANION.getRotationSecondary().getPosition();
      AABB boundingBox = livingEntity.getBoundingBox();
      boolean flag = callback != null;
      Vec3 vec2 = AimPointSampler.findBestVisiblePoint(boundingBox, vec, doubleVal, position, flag ? livingEntity : null, callback);
      if (vec2 == null) {
         vec2 = AimPointSampler.closestPointAlongRay(livingEntity.getBoundingBox(), vec, position);
      }

      return vec2;
   }

   public static Vec3 invokeWithDefaults(JumpTrajectorySimulator jumpTrajectorySimulator, LivingEntity livingEntity, Vec3 vec, double doubleVal, Function1 callback, int idx, Object obj) {
      if ((idx & 4) != 0) {
         callback = null;
      }

      return jumpTrajectorySimulator.resolvePosition(livingEntity, vec, doubleVal, callback);
   }

   public static final boolean isBlockState(BlockState blockState) {
      return blockState.is(Blocks.COBWEB);
   }

   public static final boolean isTransformCallback(Function1 callback, Object obj) {
      return (Boolean)callback.invoke(obj);
   }

   public static final boolean canEntity(Entity entity) {
      return EntitySelector.CAN_BE_PICKED.test(entity)
         || entity instanceof ArmorStand
            && Objects.equals(((ArmorStand)entity).getItemBySlot(EquipmentSlot.HEAD).getItem(), Items.PLAYER_HEAD);
   }

   public static final boolean isArmorStand(ArmorStand armorStand) {
      return INSTANCE.hasArmorStand(armorStand);
   }

   static {
      Class[] classVals = new Class[]{Bat.class, Bee.class, Blaze.class, Ghast.class, Phantom.class, Vex.class, Allay.class, WitherBoss.class};
      itemSet = SetsKt.setOf(classVals);
   }

   public static final class Holder implements Function1 {
      public static final JumpTrajectorySimulator.Holder INSTANCE = new JumpTrajectorySimulator.Holder();

      public final Boolean resolveActive(Object obj) {
         return obj instanceof ArmorStand;
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveActive(obj);
      }
   }
}
