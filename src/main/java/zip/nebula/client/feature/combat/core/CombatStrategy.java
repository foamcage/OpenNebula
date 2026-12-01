package zip.nebula.client.feature.combat.core;

import com.github.benmanes.caffeine.cache.Caffeine;
import java.util.concurrent.TimeUnit;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.mixins.world.MixinEntity;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.pathfinding.search.EntityFollowGoal;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.weapons.CombatTarget;
public abstract class CombatStrategy {
   public final com.github.benmanes.caffeine.cache.Cache blacklistedPositions = Caffeine.newBuilder().expireAfterWrite(5L, TimeUnit.SECONDS).build();
   public boolean engagementActive;
   public static final int COUNT;

   public boolean isEngagementActive() {
      return this.engagementActive;
   }

   public final boolean isPositionBlacklisted(Vec3 vec) {
      return this.blacklistedPositions.getIfPresent(vec) != null;
   }

   public void renderDebugOverlay(Render3DEvent render3DEvent) {
   }

   public abstract void beginEngagement(CombatTarget combatTarget, FireVeilController.CombatSettings combatSettings);

   public abstract boolean tickEngagement(CombatTarget combatTarget, FireVeilController.CombatSettings combatSettings);

   public static final Vec3 resolvePosition(Function1 callback, LivingEntity livingEntity) {
      Vec3 vec = (Vec3)callback.invoke(livingEntity);
      if (vec == null) {
         BlockPos pos = (BlockPos)livingEntity.mainSupportingBlockPos.orElse(null);
         if (pos != null) {
            BlockPos pos2 = pos;
            VoxelShape collisionShape = livingEntity.level().getBlockState(pos2).getCollisionShape(livingEntity.level(), pos2, CollisionContext.of(livingEntity));
            vec = collisionShape.isEmpty() ? null : new Vec3((double)pos2.getX() + 0.5, (double)pos2.getY() + collisionShape.max(Axis.Y), (double)pos2.getZ() + 0.5);
         } else {
            vec = null;
         }

         if (vec == null) {
            vec = MobHeadTextureUtil.resolveVecForEntity(livingEntity);
         }
      }

      return vec;
   }

   public final void clearPositionBlacklist() {
      this.blacklistedPositions.invalidateAll();
   }

   public final Vec3 resolveStandPosition(Vec3 vec) {
      BlockPos pos = WorldUtils.toBlockPos(vec);
      BlockState loadedBlockState = WorldUtils.getLoadedBlockState(pos);
      VoxelShape collisionShape = loadedBlockState.getCollisionShape(MinecraftAccessor.getLevel(), pos);
      if (!collisionShape.isEmpty()) {
         if (!loadedBlockState.getFluidState().isEmpty()) {
            return null;
         } else {
            BlockPos pos2 = pos.above();
            BlockState loadedBlockState2 = WorldUtils.getLoadedBlockState(pos2);
            if (!loadedBlockState2.getCollisionShape(MinecraftAccessor.getLevel(), pos2).isEmpty()) {
               return null;
            } else if (!loadedBlockState2.getFluidState().isEmpty()) {
               return null;
            } else {
               pos2 = pos2.above();
               loadedBlockState2 = WorldUtils.getLoadedBlockState(pos2);
               if (!loadedBlockState2.getCollisionShape(MinecraftAccessor.getLevel(), pos2).isEmpty()) {
                  return null;
               } else if (!loadedBlockState2.getFluidState().isEmpty()) {
                  return null;
               } else {
                  double value = collisionShape.max(Axis.Y);
                  Vec3 vec2 = new Vec3(vec.x, (double)pos.getY() + value, vec.z);
                  return MinecraftAccessor.getLevel()
                        .noBlockCollision(
                           MinecraftAccessor.getPlayer(),
                           ((MixinEntity)MinecraftAccessor.getPlayer()).nebulaClient$getDimensions().makeBoundingBox(vec2)
                        )
                     ? vec2
                     : null;
               }
            }
         }
      } else if (!loadedBlockState.getFluidState().isEmpty()) {
         return null;
      } else {
         BlockPos pos3 = pos.below();
         BlockState loadedBlockState3 = WorldUtils.getLoadedBlockState(pos3);
         VoxelShape collisionShape2 = loadedBlockState3.getCollisionShape(MinecraftAccessor.getLevel(), pos3);
         if (collisionShape2.isEmpty()) {
            pos3 = pos3.below();
            loadedBlockState3 = WorldUtils.getLoadedBlockState(pos3);
            collisionShape2 = loadedBlockState3.getCollisionShape(MinecraftAccessor.getLevel(), pos3);
            if (collisionShape2.isEmpty()) {
               return null;
            } else if (!loadedBlockState3.getFluidState().isEmpty()) {
               return null;
            } else {
               double value2 = collisionShape2.max(Axis.Y);
               Vec3 vec3 = new Vec3(vec.x, (double)pos3.getY() + value2, vec.z);
               return MinecraftAccessor.getLevel()
                     .noBlockCollision(
                        MinecraftAccessor.getPlayer(),
                        ((MixinEntity)MinecraftAccessor.getPlayer()).nebulaClient$getDimensions().makeBoundingBox(vec3)
                     )
                  ? vec3
                  : null;
            }
         } else if (!loadedBlockState3.getFluidState().isEmpty()) {
            return null;
         } else {
            double value3 = collisionShape2.max(Axis.Y);
            Vec3 vec4 = new Vec3(vec.x, (double)pos3.getY() + value3, vec.z);
            return MinecraftAccessor.getLevel()
                  .noBlockCollision(
                     MinecraftAccessor.getPlayer(),
                     ((MixinEntity)MinecraftAccessor.getPlayer()).nebulaClient$getDimensions().makeBoundingBox(vec4)
                  )
               ? vec4
               : null;
         }
      }
   }

   public final void blacklistPosition(Vec3 vec) {
      this.blacklistedPositions.put(vec, Unit.INSTANCE);
   }

   static {

      COUNT = 8;
   }

   public abstract void resetStrategy();

   public final EntityFollowGoal createEntityFollowGoal(LivingEntity livingEntity2, Function1 callback) {
      return new EntityFollowGoal(livingEntity2, ((kotlin.jvm.functions.Function1) livingEntity -> CombatStrategy.resolvePosition(callback, (LivingEntity) livingEntity)));
   }



   public double computeTargetYawDelta(LivingEntity livingEntity) {
      float amount = Math.abs(
         Rotation.COMPANION
            .getRotationSecondary()
            .resolveRotationSecondary(Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, livingEntity.getEyePosition(), null, 2, null))
            .getYaw()
      );
      boolean flag = RaycastUtil.raycastBlockDefault(
               RaycastUtil.INSTANCE,
               MinecraftAccessor.getPlayer().getEyePosition(),
               livingEntity.getEyePosition(),
               false,
               false,
               false,
               false,
               null,
               124,
               null
            )
            .getType()
         != HitResult.Type.MISS;
      return (double)amount / 4.0 + (flag ? 50.0 : 0.0);
   }
}
