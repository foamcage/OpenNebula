package zip.nebula.client.util.world;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import java.util.function.Predicate;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function2;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.mixins.world.MixinEntity;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpStop;
import zip.nebula.client.util.pathfinding.grid.LoadedChunkBlockGetter;
import zip.nebula.client.util.pathfinding.NativePathfinderBridge;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
public final class RaycastUtil {
   public static final RaycastUtil INSTANCE = new RaycastUtil();
   public static boolean guardFlag;

   public final BlockHitResult raycastBlock(Vec3 vec, Vec3 vec2, boolean flag, boolean flag2, boolean flag3, boolean flag4, Function2 block) {
      BlockGetter blockGetter = flag4 ? new LoadedChunkBlockGetter(MinecraftAccessor.getLevel()) : MinecraftAccessor.getLevel();
      return blockGetter.clip(
         new RaycastUtil.FilteredClipContext(
            vec,
            vec2,
            flag ? Block.COLLIDER : Block.OUTLINE,
            flag2 ? Fluid.ANY : Fluid.NONE,
            CollisionContext.of(MinecraftAccessor.getPlayer()),
            block,
            flag3
         )
      );
   }

   public static BlockHitResult raycastBlockDefault(
      RaycastUtil raycastUtil, Vec3 vec, Vec3 vec2, boolean flag, boolean flag2, boolean flag3, boolean flag4, Function2 block, int idx, Object obj
   ) {
      if ((idx & 4) != 0) {
         flag = false;
      }

      if ((idx & 8) != 0) {
         flag2 = false;
      }

      if ((idx & 16) != 0) {
         flag3 = false;
      }

      if ((idx & 32) != 0) {
         flag4 = false;
      }

      if ((idx & 64) != 0) {
         block = null;
      }

      return raycastUtil.raycastBlock(vec, vec2, flag, flag2, flag3, flag4, block);
   }

   public final EntityHitResult raycastEntity(Vec3 vec, Vec3 vec2, Predicate predicate) {
      Vec3 vec3 = vec2.subtract(vec);
      AABB bounds = ((MixinEntity)MinecraftAccessor.getPlayer())
         .nebulaClient$getDimensions()
         .makeBoundingBox(vec)
         .expandTowards(vec3)
         .inflate(1.0, 1.0, 1.0);
      return ProjectileUtil.getEntityHitResult(MinecraftAccessor.getPlayer(), vec, vec2, bounds, predicate, vec.distanceToSqr(vec2));
   }

   public static EntityHitResult raycastEntityDefault(RaycastUtil raycastUtil, Vec3 vec, Vec3 vec2, Predicate predicate, int idx, Object obj) {
      if ((idx & 4) != 0) {
         predicate = EntitySelector.CAN_BE_PICKED;
      }

      return raycastUtil.raycastEntity(vec, vec2, predicate);
   }

   public final BlockHitResult raycastBlockByRotation(
      Vec3 vec, Rotation rotation, double doubleVal, boolean flag, boolean flag2, boolean flag3, boolean flag4, Function2 block
   ) {
      Vec3 vec2 = rotation.getPosition().scale(doubleVal);
      Vec3 vec3 = vec.add(vec2);
      BlockGetter blockGetter = flag4 ? new LoadedChunkBlockGetter(MinecraftAccessor.getLevel()) : MinecraftAccessor.getLevel();
      return blockGetter.clip(
         new RaycastUtil.FilteredClipContext(
            vec,
            vec3,
            flag ? Block.COLLIDER : Block.OUTLINE,
            flag2 ? Fluid.ANY : Fluid.NONE,
            CollisionContext.of(MinecraftAccessor.getPlayer()),
            block,
            flag3
         )
      );
   }

   public static BlockHitResult raycastBlockByRotationDefault(
      RaycastUtil raycastUtil,
      Vec3 vec,
      Rotation rotation,
      double doubleVal,
      boolean flag,
      boolean flag2,
      boolean flag3,
      boolean flag4,
      Function2 block,
      int idx,
      Object obj
   ) {
      if ((idx & 8) != 0) {
         flag = false;
      }

      if ((idx & 16) != 0) {
         flag2 = false;
      }

      if ((idx & 32) != 0) {
         flag3 = false;
      }

      if ((idx & 64) != 0) {
         flag4 = false;
      }

      if ((idx & 128) != 0) {
         block = null;
      }

      return raycastUtil.raycastBlockByRotation(vec, rotation, doubleVal, flag, flag2, flag3, flag4, block);
   }

   public final EntityHitResult raycastEntityByRotation(Vec3 vec, Rotation rotation, double doubleVal, Predicate predicate) {
      Vec3 vec2 = rotation.getPosition().scale(doubleVal);
      Vec3 vec3 = vec.add(vec2);
      AABB bounds = ((MixinEntity)MinecraftAccessor.getPlayer())
         .nebulaClient$getDimensions()
         .makeBoundingBox(vec)
         .expandTowards(vec2)
         .inflate(1.0, 1.0, 1.0);
      return ProjectileUtil.getEntityHitResult(MinecraftAccessor.getPlayer(), vec, vec3, bounds, predicate, doubleVal * doubleVal);
   }

   public static EntityHitResult raycastEntityByRotationDefault(RaycastUtil raycastUtil, Vec3 vec, Rotation rotation, double doubleVal, Predicate predicate, int idx, Object obj) {
      if ((idx & 8) != 0) {
         predicate = EntitySelector.CAN_BE_PICKED;
      }

      return raycastUtil.raycastEntityByRotation(vec, rotation, doubleVal, predicate);
   }

   public final HitResult raycastCombinedByRotation(Vec3 vec, Rotation rotation, double doubleVal, double doubleVal2, Predicate predicate, boolean flag, boolean flag2, Function2 block) {
      double value = Math.max(doubleVal, doubleVal2);
      BlockHitResult blockHitResult = raycastBlockByRotationDefault(this, vec, rotation, value, false, false, flag, flag2, block, 24, null);
      double distance = blockHitResult.getLocation().distanceTo(vec);
      if (blockHitResult.getType() != HitResult.Type.MISS) {
         value = distance;
      }

      EntityHitResult entityHitResult = this.raycastEntityByRotation(vec, rotation, value, predicate);
      return entityHitResult != null && entityHitResult.getLocation().distanceTo(vec) < value ? this.clampHitResultRange(entityHitResult, vec, doubleVal2) : this.clampHitResultRange(blockHitResult, vec, doubleVal);
   }

   public static HitResult raycastCombinedByRotationDefault(
      RaycastUtil raycastUtil,
      Vec3 vec,
      Rotation rotation,
      double doubleVal,
      double doubleVal2,
      Predicate predicate,
      boolean flag,
      boolean flag2,
      Function2 block,
      int idx,
      Object obj
   ) {
      if ((idx & 4) != 0) {
         doubleVal = MinecraftAccessor.getPlayer().blockInteractionRange();
      }

      if ((idx & 8) != 0) {
         doubleVal2 = MinecraftAccessor.getPlayer().entityInteractionRange();
      }

      if ((idx & 16) != 0) {
         predicate = EntitySelector.CAN_BE_PICKED;
      }

      if ((idx & 32) != 0) {
         flag = false;
      }

      if ((idx & 64) != 0) {
         flag2 = false;
      }

      if ((idx & 128) != 0) {
         block = null;
      }

      return raycastUtil.raycastCombinedByRotation(vec, rotation, doubleVal, doubleVal2, predicate, flag, flag2, block);
   }

   public final HitResult raycastCombined(Vec3 vec, Vec3 vec2, double doubleVal, double doubleVal2, Predicate predicate, boolean flag, boolean flag2, Function2 block) {
      double value = Math.max(doubleVal, doubleVal2);
      Rotation rotation = Rotation.COMPANION.resolveRotationSecondary(vec2, vec);
      BlockHitResult blockHitResult = raycastBlockByRotationDefault(this, vec, rotation, value, false, false, flag, flag2, block, 24, null);
      double distance = blockHitResult.getLocation().distanceTo(vec);
      if (blockHitResult.getType() != HitResult.Type.MISS) {
         value = distance;
      }

      EntityHitResult entityHitResult = this.raycastEntityByRotation(vec, rotation, value, predicate);
      return entityHitResult != null && entityHitResult.getLocation().distanceTo(vec) < value ? this.clampHitResultRange(entityHitResult, vec, doubleVal2) : this.clampHitResultRange(blockHitResult, vec, doubleVal);
   }

   public static HitResult raycastCombinedDefault(
      RaycastUtil raycastUtil,
      Vec3 vec,
      Vec3 vec2,
      double doubleVal,
      double doubleVal2,
      Predicate predicate,
      boolean flag,
      boolean flag2,
      Function2 block,
      int idx,
      Object obj
   ) {
      if ((idx & 4) != 0) {
         doubleVal = MinecraftAccessor.getPlayer().blockInteractionRange();
      }

      if ((idx & 8) != 0) {
         doubleVal2 = MinecraftAccessor.getPlayer().entityInteractionRange();
      }

      if ((idx & 16) != 0) {
         predicate = EntitySelector.CAN_BE_PICKED;
      }

      if ((idx & 32) != 0) {
         flag = false;
      }

      if ((idx & 64) != 0) {
         flag2 = false;
      }

      if ((idx & 128) != 0) {
         block = null;
      }

      return raycastUtil.raycastCombined(vec, vec2, doubleVal, doubleVal2, predicate, flag, flag2, block);
   }

   private HitResult clampHitResultRange(HitResult hitResult, Vec3 vec, double doubleVal) {
      Vec3 location = hitResult.getLocation();
      if (location.closerThan(vec, doubleVal)) {
         return hitResult;
      } else {
         Direction approximateNearest = Direction.getApproximateNearest(location.x - vec.x, location.y - vec.y, location.z - vec.z);
         return BlockHitResult.miss(location, approximateNearest, BlockPos.containing(location));
      }
   }

   public final boolean didHitBlock(BlockHitResult blockHitResult, BlockPos pos) {
      return blockHitResult.getType() == HitResult.Type.BLOCK && Objects.equals(blockHitResult.getBlockPos(), pos);
   }

   public final BlockPos getEtherwarpTarget(Rotation rotation, double doubleVal, Vec3 vec, float floatVal) {
      if (!(floatVal > 0.0F)) {
         Pair pair = traceEtherwarpTargetDefault(this, rotation, doubleVal, false, vec, 4, null);
         return pair != null ? (BlockPos)pair.getFirst() : null;
      } else {
         Rotation rotation2 = rotation;
         if (rotation == null) {
            rotation2 = Rotation.COMPANION.getRotationSecondary();
         }

         EtherwarpStop etherwarpStop = NativePathfinderBridge.INSTANCE.raycastEtherwarp(vec, rotation2, doubleVal, floatVal);
         if (etherwarpStop == null) {
            return null;
         } else {
            EtherwarpStop etherwarpStop2 = etherwarpStop;
            BlockPos target = etherwarpStop2.getTarget();
            return etherwarpStop2.isLandable() && etherwarpStop2.isSteady() ? target : null;
         }
      }
   }

   public static BlockPos getEtherwarpTargetDefault(
      RaycastUtil raycastUtil, Rotation rotation, double doubleVal, Vec3 vec, float floatVal, int idx, Object obj
   ) {
      if ((idx & 1) != 0) {
         rotation = null;
      }

      if ((idx & 2) != 0) {
         Double etherwarpRange = raycastUtil.getEtherwarpRange();
         doubleVal = etherwarpRange != null ? etherwarpRange : 60.0;
      }

      if ((idx & 4) != 0) {
         vec = MobHeadTextureUtil.resolveVecForPlayerAlt(MinecraftAccessor.getPlayer());
      }

      if ((idx & 8) != 0) {
         floatVal = 0.0F;
      }

      return raycastUtil.getEtherwarpTarget(rotation, doubleVal, vec, floatVal);
   }

   public final boolean canEtherwarpToBlock(Rotation rotation, BlockPos pos, Vec3 vec, float floatVal) {
      Double etherwarpRange = this.getEtherwarpRange();
      EtherwarpStop etherwarpStop = NativePathfinderBridge.INSTANCE.raycastEtherwarp(vec, rotation, etherwarpRange != null ? etherwarpRange : 60.0, floatVal);
      if (etherwarpStop == null) {
         return false;
      } else {
         EtherwarpStop etherwarpStop2 = etherwarpStop;
         return etherwarpStop2.isLandable() && etherwarpStop2.isSteady() && Objects.equals(etherwarpStop2.getTarget(), pos);
      }
   }

   public static boolean canEtherwarpToBlockDefault(
      RaycastUtil raycastUtil, Rotation rotation, BlockPos pos, Vec3 vec, float floatVal, int idx, Object obj
   ) {
      if ((idx & 4) != 0) {
         vec = MobHeadTextureUtil.resolveVecForPlayerAlt(MinecraftAccessor.getPlayer());
      }

      if ((idx & 8) != 0) {
         floatVal = 0.04F;
      }

      return raycastUtil.canEtherwarpToBlock(rotation, pos, vec, floatVal);
   }

   public final Pair traceEtherwarpTarget(Rotation rotation, double doubleVal, boolean flag, Vec3 vec) {
      Rotation rotation2 = rotation;
      if (rotation == null) {
         rotation2 = Rotation.COMPANION.getRotationSecondary();
      }

      Rotation rotation3 = rotation2;
      EtherwarpStop etherwarpStop = NativePathfinderBridge.raycastEtherwarpDefault(NativePathfinderBridge.INSTANCE, vec, rotation3, doubleVal, 0.0F, 8, null);
      if (etherwarpStop == null) {
         return !flag ? null : TuplesKt.to(BlockPos.containing(rotation3.getPosition().normalize().scale(doubleVal).add(vec)), false);
      } else {
         return !etherwarpStop.isLandable() && !flag ? null : TuplesKt.to(etherwarpStop.getTarget(), etherwarpStop.isLandable());
      }
   }

   public static Pair traceEtherwarpTargetDefault(RaycastUtil raycastUtil, Rotation rotation, double doubleVal, boolean flag, Vec3 vec, int idx, Object obj) {
      if ((idx & 1) != 0) {
         rotation = null;
      }

      if ((idx & 2) != 0) {
         Double etherwarpRange = raycastUtil.getEtherwarpRange();
         doubleVal = etherwarpRange != null ? etherwarpRange : 60.0;
      }

      if ((idx & 4) != 0) {
         flag = false;
      }

      if ((idx & 8) != 0) {
         vec = MobHeadTextureUtil.resolveVecForPlayerAlt(MinecraftAccessor.getPlayer());
      }

      return raycastUtil.traceEtherwarpTarget(rotation, doubleVal, flag, vec);
   }

   public final boolean isValidEtherwarpTarget(BlockPos pos) {
      return NativePathfinderBridge.INSTANCE.isEtherwarpLandingValid(pos);
   }

   public final Double getEtherwarpRange() {
      ItemStack stack;
      label37: {
         stack = MinecraftAccessor.getPlayer().getInventory().getSelectedItem();
         if (!stack.isEmpty()) {
            CharSequence str = SkyBlockItemUtils.resolveText(stack);
            String[] strs = new String[]{"ASPECT_OF_THE_VOID", "ASPECT_OF_THE_END"};
            if (NebulaRuntime.valueWithDefaults(str, strs, false, 2, null)) {
               break label37;
            }
         }

         String[] strs2 = new String[]{"ASPECT_OF_THE_VOID", "ASPECT_OF_THE_END"};
         Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCount(strs2);
         if (intVal == null) {
            return null;
         }

         int idx = intVal;
         stack = MinecraftAccessor.getPlayer().getInventory().getItem(idx);
      }

      CompoundTag compoundTag = SkyBlockItemUtils.resolveCompoundTag(stack);
      boolean flag = (compoundTag != null) && (compoundTag.getIntOr("ethermerge", 0) == 1);
      if (!flag) {
         return null;
      } else {
         int intOr = compoundTag.getIntOr("tuned_transmission", 0);
         return 57.0 + (double)intOr;
      }
   }

   public final boolean isMiss(BlockHitResult blockHitResult) {
      return blockHitResult.getType() == HitResult.Type.MISS;
   }

   static {
      setGuardFlag(true);
   }

   public static void setGuardFlag(boolean flag) {
      guardFlag = flag;
   }

   public static boolean isGuardFlag() {
      return guardFlag;
   }


   public static final class FilteredClipContext extends ClipContext {
      public final Function2 blockFilter;
      public final boolean treatAsFullBlock;

      public FilteredClipContext(Vec3 vec, Vec3 vec2, Block block2, Fluid fluid2, CollisionContext collisionContext2, Function2 blockFilter2, boolean treatAsFullBlock2) {
         super(vec, vec2, block2, fluid2, collisionContext2);
         this.blockFilter = blockFilter2;
         this.treatAsFullBlock = treatAsFullBlock2;
      }

      @Override
      public VoxelShape getBlockShape(BlockState blockState, BlockGetter blockGetter, BlockPos pos) {
         if (this.blockFilter != null && !(Boolean)this.blockFilter.invoke(pos, blockState)) {
            return Shapes.empty();
         } else {
            VoxelShape blockShape = super.getBlockShape(blockState, blockGetter, pos);
            if (blockShape.isEmpty()) {
               return blockShape;
            } else {
               return this.treatAsFullBlock ? Shapes.block() : blockShape;
            }
         }
      }
   }
}
