package zip.nebula.client.util.pathfinding.physics;

import it.unimi.dsi.fastutil.doubles.DoubleList;
import it.unimi.dsi.fastutil.floats.FloatArrayList;
import it.unimi.dsi.fastutil.floats.FloatArrays;
import it.unimi.dsi.fastutil.objects.Object2DoubleArrayMap;
import it.unimi.dsi.fastutil.objects.Object2DoubleMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.RangesKt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Holder;
import net.minecraft.core.SectionPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.component.UseEffects;
import net.minecraft.world.level.BlockCollisions;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BubbleColumnBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.PowderSnowBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import zip.nebula.client.mixins.accessor.LivingEntityHealthAccessor;
import zip.nebula.client.mixins.world.MixinEntity;
import zip.nebula.client.mixins.world.MixinLocalPlayer;
import zip.nebula.client.mixins.world.MixinPlayer;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class PlayerPhysicsSimulator {
   public final Level worldLevel;
   public final Player player;
   public Vec3 position;
   public Vec3 primaryPosition;
   public Vec3 secondaryPosition;
   public AABB boundingBox;
   public float factor;
   public float primaryFactor;
   public boolean enabled;
   public boolean primaryEnabled;
   public Vec3 alternatePosition;
   public boolean secondaryEnabled;
   public double distance;
   public int count;
   public boolean alternateEnabled;
   public float secondaryFactor;
   public boolean fallbackEnabled;
   public float alternateFactor;
   public boolean extendedEnabled;
   public boolean internalEnabled;
   public boolean directEnabled;
   public boolean cachedEnabled;
   public boolean resolvedEnabled;
   public boolean checkedEnabled;
   public boolean filteredEnabled;
   public int primaryCount;
   public int secondaryCount;
   public boolean normalizedEnabled;
   public boolean boundedEnabled;
   public boolean compactEnabled;
   public int alternateCount;
   public boolean detailedEnabled;
   public int fallbackCount;
   public double primaryDistance;
   public boolean activeEnabled;
   public boolean pendingEnabled;
   public boolean currentEnabled;
   public final Object2DoubleMap objectDoubleMap;
   public final HashSet seenSet;
   public final byte[] flagByteArray;
   public Vec3 fallbackPosition;
   public final FloatArrayList floatArrayList;
   public float fallbackFactor;
   public float extendedFactor;
   public float internalFactor;
   public float directFactor;
   public double secondaryDistance;
   public double alternateDistance;
   public float cachedFactor;
   public float resolvedFactor;
   public float checkedFactor;
   public float filteredFactor;
   public float normalizedFactor;
   public float boundedFactor;
   public boolean nextEnabled;
   public boolean previousEnabled;
   public boolean initialEnabled;
   public float compactFactor;
   public Pose pose;
   public boolean finalEnabled;
   public boolean targetEnabled;
   public boolean sourceEnabled;
   public BlockPos blockPos;
   public boolean localEnabled;
   public BlockState blockState;
   public Vec3 extendedPosition;
   public boolean remoteEnabled;
   public boolean sharedEnabled;
   public int extendedCount;
   public boolean customEnabled;
   public float detailedFactor;
   public boolean dynamicEnabled;
   public Vec2 vec;
   public boolean staticEnabled;
   public static final int COUNT;
   public static final PlayerPhysicsSimulator.ClientState nestedState;

   boolean isDistance(double doubleVal, double doubleVal2, double doubleVal3) {
      return this.matchesBoundingBox(this.boundingBox.move(doubleVal, doubleVal2, doubleVal3));
   }

   public final void applyPlayer(LocalPlayer player2) {
        PlayerPhysicsSimulatorTasks.applyPlayer(this, player2);
    }

   public final void processTarget() {
      float amount = this.resolveFactorAlternate();
      if (!(amount <= 1.0E-5F)) {
         this.secondaryPosition = new Vec3(this.secondaryPosition.x, Math.max((double)amount, this.secondaryPosition.y), this.secondaryPosition.z);
         if (this.internalEnabled) {
            float amount2 = this.factor * PlayerPhysicsSimulator.SprintSnapshot.getRATIO();
            this.secondaryPosition = this.secondaryPosition.add(-((double)Mth.sin((double)amount2)) * 0.2, 0.0, (double)Mth.cos((double)amount2) * 0.2);
         }
      }
   }

   public final int getPrimaryCount() {
      return this.primaryCount;
   }

   public final double getDistance() {
      return (double)this.extendedFactor;
   }

   public final String resolvePosition(PlayerPhysicsSimulator playerPhysicsSimulator) {
        return PlayerPhysicsSimulatorTasks.resolvePosition(this, playerPhysicsSimulator);
    }


   public final float getFactor() {
      return this.player.getDimensions(this.pose).eyeHeight();
   }

   float resolveFactor(float floatVal, float floatVal2) {
      return RangesKt.coerceIn(1.0F - (1.0F - floatVal) * floatVal2, 0.0F, 1.0F);
   }

   public final boolean isFilteredEnabled() {
      return this.filteredEnabled;
   }

   public final double getDistancePrimary() {
      return (double)this.filteredFactor;
   }

   Vec2 resolveVec(Vec2 vec2) {
      if (vec2.lengthSquared() == 0.0F) {
         return vec2;
      } else {
         Vec2 vec22 = vec2.scale(0.98F);
         vec22 = vec22.scale(this.boundedFactor);
         if (this.finalEnabled || this.pose == Pose.SWIMMING && !this.activeEnabled) {
            vec22 = vec22.scale(this.filteredFactor);
         }

         float count2 = vec22.length();
         if (count2 <= 0.0F) {
            return vec22;
         } else {
            Vec2 vec23 = vec22.scale(1.0F / count2);
            float amount = Math.abs(vec23.x);
            float amount2 = Math.abs(vec23.y);
            float amount3 = amount2 > amount ? amount / amount2 : amount2 / amount;
            float amount4 = Mth.sqrt(1.0F + Mth.square(amount3));
            return vec23.scale(Math.min(count2 * amount4, 1.0F));
         }
      }
   }

   public final float getSecondaryFactor() {
      return this.secondaryFactor;
   }

   void processEnabled(boolean flag, Vec3 vec2) {
      if (!flag) {
         this.blockPos = null;
         this.localEnabled = false;
      } else {
         AABB bounds = new AABB(this.boundingBox.minX, this.boundingBox.minY - 1.0E-6, this.boundingBox.minZ, this.boundingBox.maxX, this.boundingBox.minY, this.boundingBox.maxZ);
         BlockPos pos = this.resolveBlockPosAlt(bounds);
         if (pos == null && !this.localEnabled) {
            pos = this.resolveBlockPosAlt(bounds.move(-vec2.x, 0.0, -vec2.z));
         }

         this.blockPos = pos;
         this.localEnabled = pos == null;
      }
   }

   Vec3 resolvePositionAlt(Vec3 vec2) {
      AABB bounds = this.resolveBoundingBox();
      List entityCollisions = this.worldLevel.getEntityCollisions(this.player, bounds.expandTowards(vec2));
      Vec3 vec3 = vec2.lengthSqr() == 0.0 ? vec2 : Entity.collideBoundingBox(this.player, vec2, bounds, this.worldLevel, entityCollisions);
      boolean flag = vec2.x != vec3.x;
      boolean matched = vec2.y != vec3.y;
      boolean matched2 = vec2.z != vec3.z;
      boolean matched3 = matched && vec2.y < 0.0;
      if (this.directFactor > 0.0F && (matched3 || this.enabled) && (flag || matched2)) {
         AABB bounds2 = matched3 ? bounds.move(0.0, vec3.y, 0.0) : bounds;
         AABB bounds3 = bounds2;
         bounds2 = bounds2.expandTowards(vec2.x, (double)this.directFactor, vec2.z);
         if (!matched3) {
            bounds2 = bounds2.expandTowards(0.0, -1.0E-5F, 0.0);
         }

         List list = this.resolveItems(entityCollisions, bounds2);
         float y = (float)vec3.y;
         FloatArrayList floatArrayList2 = this.floatArrayList;
         floatArrayList2.clear();

         for (VoxelShape voxelShape : ((Iterable<VoxelShape>)(list))) {
            DoubleList coords = voxelShape.getCoords(Axis.Y);
            int idx = 0;

            for (int i = coords.size(); idx < i; idx++) {
               float amount = (float)(coords.getDouble(idx) - bounds3.minY);
               if (amount >= 0.0F && amount != y && amount <= this.directFactor) {
                  floatArrayList2.add(amount);
               }
            }
         }

         FloatArrays.unstableSort(floatArrayList2.elements(), 0, floatArrayList2.size());
         float NaN = Float.NaN;
         int index = 0;

         for (int j = floatArrayList2.size(); index < j; index++) {
            float amount2 = floatArrayList2.getFloat(index);
            if (amount2 != NaN) {
               NaN = amount2;
               Vec3 vec4 = this.resolvePosition(new Vec3(vec2.x, (double)amount2, vec2.z), bounds3, list);
               if (vec4.horizontalDistanceSqr() > vec3.horizontalDistanceSqr()) {
                  return vec4.subtract(0.0, bounds.minY - bounds3.minY, 0.0);
               }
            }
         }
      }

      return vec3;
   }

   public final double getDistanceSecondary() {
      return this.position.x;
   }

   boolean isDistancePrimary(double doubleVal, double doubleVal2, double doubleVal3) {
      return this.worldLevel
         .noCollision(
            this.player,
            new AABB(
               this.boundingBox.minX + 1.0E-7 + doubleVal,
               this.boundingBox.minY - doubleVal3 - 1.0E-7,
               this.boundingBox.minZ + 1.0E-7 + doubleVal2,
               this.boundingBox.maxX - 1.0E-7 + doubleVal,
               this.boundingBox.minY,
               this.boundingBox.maxZ - 1.0E-7 + doubleVal2
            )
         );
   }

   boolean isActiveEnabled() {
      return this.activeEnabled;
   }

   double resolveDistance() {
      return this.position.y + (double)this.getFactor();
   }

   public final Vec3 getPrimaryPosition() {
      return this.primaryPosition;
   }

   float resolveFactorAlt(AttributeInstance attributeInstance2, boolean flag) {
      AttributeInstance attributeInstance3 = new AttributeInstance(Attributes.MOVEMENT_SPEED, ((java.util.function.Consumer) attributeInstance -> PlayerPhysicsSimulator.processAttributeInstance((AttributeInstance) attributeInstance)));
      attributeInstance3.setBaseValue(attributeInstance2.getBaseValue());
      Iterable modifiers = attributeInstance2.getModifiers();
      Collection list = new ArrayList();

      for (Object item : modifiers) {
         AttributeModifier attributeModifier = (AttributeModifier)item;
         if (!Objects.equals(attributeModifier.id(), PlayerPhysicsSimulator.SprintSnapshot.getSPRINTING())) {
            list.add(item);
         }
      }

      modifiers = (List)list;

      for (Object item2 : modifiers) {
         AttributeModifier attributeModifier2 = (AttributeModifier)item2;
         attributeInstance3.addTransientModifier(attributeModifier2);
      }

      if (flag) {
         attributeInstance3.addTransientModifier(PlayerPhysicsSimulator.SprintSnapshot.getAttributeModifier());
      }

      return (float)attributeInstance3.getValue();
   }

   BlockState resolveBlockState() {
      BlockState blockState2 = this.blockState;
      if (this.blockState == null) {
         BlockState blockState3 = this.worldLevel.getBlockState(WorldUtils.toBlockPos(this.position));
         this.blockState = blockState3;
         blockState2 = blockState3;
      }

      return blockState2;
   }

   void processPosition(Vec3 vec2) {
      double x = this.position.x;
      double z = this.position.z;
      if (this.dynamicEnabled) {
         this.applyPosition(this.position.add(vec2));
         this.primaryEnabled = false;
         this.secondaryEnabled = false;
         this.staticEnabled = false;
      } else {
         Vec3 vec3 = vec2;
         if (this.extendedPosition.lengthSqr() > 1.0E-7) {
            vec3 = vec2.multiply(this.extendedPosition);
            this.extendedPosition = Vec3.ZERO;
            this.secondaryPosition = Vec3.ZERO;
         }

         vec3 = this.resolvePositionSecondary(vec3);
         Vec3 vec4 = this.resolvePositionAlt(vec3);
         double value = vec4.lengthSqr();
         if (value > 1.0E-7 || vec3.lengthSqr() - value < 1.0E-7) {
            if (this.distance != 0.0 && value >= 1.0) {
               double value2 = Math.min(vec4.length(), 8.0);
               Vec3 vec5 = this.position.add(vec4.normalize().scale(value2));
               BlockHitResult blockHitResult = this.worldLevel.clip(new ClipContext(this.position, vec5, Block.FALLDAMAGE_RESETTING, Fluid.WATER, this.player));
               if (blockHitResult.getType() != HitResult.Type.MISS) {
                  this.processTargetSecondary();
               }
            }

            this.applyPosition(this.position.add(vec4));
         }

         boolean flag = !Mth.equal(vec3.x, vec4.x);
         boolean matched = !Mth.equal(vec3.z, vec4.z);
         this.primaryEnabled = flag || matched;
         this.alternatePosition = this.primaryEnabled ? new Vec3(flag ? vec3.x - vec4.x : 0.0, 0.0, matched ? vec3.z - vec4.z : 0.0) : Vec3.ZERO;
         double value3 = (double)(this.factor * PlayerPhysicsSimulator.SprintSnapshot.getRATIO());
         double value4 = (double)Mth.sin(value3);
         double value5 = (double)Mth.cos(value3);
         double value6 = (double)this.vec.x * value5 - (double)this.vec.y * value4;
         double value7 = (double)this.vec.y * value5 + (double)this.vec.x * value4;
         double value8 = value6 * value6 + value7 * value7;
         double distSq = vec4.horizontalDistanceSqr();
         this.staticEnabled = this.primaryEnabled
            && value8 >= 1.0E-5F
            && distSq >= 1.0E-5F
            && Math.acos((value6 * vec4.x + value7 * vec4.z) / Math.sqrt(value8 * distSq)) < 0.13962634F;
         this.secondaryEnabled = vec3.y != vec4.y;
         this.enabled = this.secondaryEnabled && vec3.y < 0.0;
         this.processEnabled(this.enabled, vec4);
         if (!this.isActiveEnabled()) {
            this.resetState();
         }

         if (this.enabled) {
            this.processTargetSecondary();
         } else if (!this.isActiveEnabled() && vec4.y < 0.0) {
            this.distance = this.distance - (double)((float)vec4.y);
         }

         if (this.primaryEnabled || this.secondaryEnabled && vec3.y != 0.0) {
            double value9 = this.directEnabled ? 0.0 : this.alternateDistance;
            double value10 = flag ? -this.secondaryPosition.x * value9 : this.secondaryPosition.x;
            double value11 = matched ? -this.secondaryPosition.z * value9 : this.secondaryPosition.z;
            double y = this.secondaryPosition.y;
            if (this.secondaryEnabled) {
               double value12 = this.computeDistance();
               if (this.enabled) {
                  BlockState blockState2 = this.worldLevel.getBlockState(this.resolveBlockPosPrimary());
                  value9 = !(-this.secondaryPosition.y < value12) && !this.directEnabled && !blockState2.is(BlockTags.SUPPRESSES_BOUNCE)
                     ? Math.max(value9, (double)blockState2.getBlock().getBounceRestitution())
                     : 0.0;
               }

               double value13 = value9 > 0.0 ? vec4.y / this.secondaryPosition.y : 0.0;
               double value14 = value13 * value12;
               double value15 = Mth.lerp(value13, 1.0, (double)this.resolveFactor(0.98F, this.cachedFactor));
               y = (value14 - this.secondaryPosition.y) * value15 * value9;
            }

            this.secondaryPosition = new Vec3(value10, y, value11);
         }

         float amount = this.resolveFactorPrimary();
         this.secondaryPosition = this.secondaryPosition.multiply((double)amount, 1.0, (double)amount);
         if (this.cachedEnabled) {
            this.processFactor((float)(this.position.x - x), (float)(this.position.z - z));
         }
      }
   }

   BlockPos resolveBlockPos(float floatVal) {
      BlockPos blockPos2 = this.blockPos;
      if (blockPos2 != null) {
         if (floatVal <= 1.0E-5F) {
            return blockPos2;
         } else {
            BlockState blockState2 = this.worldLevel.getBlockState(blockPos2);
            return (!(floatVal <= 0.5F) || !blockState2.is(BlockTags.FENCES)) && !blockState2.is(BlockTags.WALLS) && !(blockState2.getBlock() instanceof FenceGateBlock)
               ? blockPos2.atY(Mth.floor(this.position.y - (double)floatVal))
               : blockPos2;
         }
      } else {
         return new BlockPos(Mth.floor(this.position.x), Mth.floor(this.position.y - (double)floatVal), Mth.floor(this.position.z));
      }
   }

   Vec3 resolvePosition() {
      return this.player.calculateViewVector(this.primaryFactor, this.factor);
   }

   boolean isCount(int idx, int offset, int step, int cursor, int limit, int bound) {
      boolean flag = false;
      int index = SectionPos.blockToSectionCoord(step);
      int index2 = SectionPos.blockToSectionCoord(bound);
      for (; index <= index2; index++) {
            int index3 = SectionPos.blockToSectionCoord(idx);
            int index4 = SectionPos.blockToSectionCoord(cursor);
            for (; index3 <= index4; index3++) {
                  ChunkAccess chunk = this.worldLevel.getChunk(index3, index, ChunkStatus.FULL, false);
                  if (chunk == null) {
                     return false;
                  }

                  ChunkAccess chunkAccess = chunk;
                  int index5 = SectionPos.blockToSectionCoord(offset);
                  int index6 = SectionPos.blockToSectionCoord(limit);
                  for (; index5 <= index6; index5++) {
                        int sectionIndexFromSectionY = chunkAccess.getSectionIndexFromSectionY(index5);
                        if ((0 <= sectionIndexFromSectionY) && (sectionIndexFromSectionY < chunkAccess.getSections().length)) {
                           flag = flag || chunkAccess.getSections()[sectionIndexFromSectionY].hasFluid();
                        }

                  }

            }

      }

      return flag;
   }

   float resolveFactor() {
      float jumpFactor = this.worldLevel.getBlockState(WorldUtils.toBlockPos(this.position)).getBlock().getJumpFactor();
      float jumpFactor2 = this.worldLevel.getBlockState(this.resolveBlockPos()).getBlock().getJumpFactor();
      return (double)jumpFactor == 1.0 ? jumpFactor2 : jumpFactor;
   }

   float resolveFactor(float floatVal) {
      return this.enabled ? ((double)floatVal > 0.6 ? this.fallbackFactor * (0.21600002F / (floatVal * floatVal * floatVal)) : this.fallbackFactor) : this.resolveFactorFallback();
   }

   public final boolean isState() {
      double value = this.resolveDistance(FluidTags.WATER);
      double value2 = this.resolveDistance(FluidTags.LAVA);
      return this.isStateSecondary() ? !this.enabled || value2 > this.resolveDistancePrimary() : this.isActiveEnabled() && value > 0.0 && (!this.enabled || value > this.resolveDistancePrimary());
   }

   public final double getDistanceAlternate() {
      return this.position.y;
   }

   public final boolean isAlternateEnabled() {
      return this.alternateEnabled;
   }

   double resolveDistance(TagKey tagKey) {
      return this.objectDoubleMap.getDouble(tagKey);
   }

   void processTargetPrimary() {
      this.finalEnabled = !this.initialEnabled
         && !this.pendingEnabled
         && !this.player.isPassenger()
         && (this.targetEnabled || !this.isPose(Pose.STANDING))
         && this.isPose(Pose.CROUCHING);
   }

   public final void applyPosition(Vec3 position2) {
      this.boundingBox = this.boundingBox.move(position2.subtract(this.position));
      if (Mth.floor(position2.x) != Mth.floor(this.position.x) || Mth.floor(position2.y) != Mth.floor(this.position.y) || Mth.floor(position2.z) != Mth.floor(this.position.z)) {
         this.blockState = null;
      }

      this.position = position2;
   }

   public final void setPrimaryPosition(Vec3 primaryPosition2) {
      this.primaryPosition = primaryPosition2;
   }

   public final double getDistanceAlt() {
      return this.distance;
   }

   float resolveFactorPrimary() {
      if (!this.initialEnabled && !this.customEnabled) {
         BlockState blockState2 = this.worldLevel.getBlockState(WorldUtils.toBlockPos(this.position));
         float amount;
         if (!blockState2.is(Blocks.WATER) && !blockState2.is(Blocks.BUBBLE_COLUMN)) {
            float speedFactor = blockState2.getBlock().getSpeedFactor();
            amount = speedFactor == 1.0F ? this.worldLevel.getBlockState(this.resolveBlockPos()).getBlock().getSpeedFactor() : speedFactor;
         } else {
            amount = blockState2.getBlock().getSpeedFactor();
         }

         float amount2 = amount;
         return Mth.lerp(this.normalizedFactor, amount2, 1.0F);
      } else {
         return 1.0F;
      }
   }

   public final void setResolvedEnabled(boolean resolvedEnabled2) {
      this.resolvedEnabled = resolvedEnabled2;
   }

   void processTargetSecondary() {
      this.distance = 0.0;
   }

   Vec2 resolveVec() {
      Vec2 vec2 = new Vec2(this.alternateFactor, this.secondaryFactor);
      return this.isVec(vec2) ? vec2.normalized() : vec2;
   }

   public final boolean isDirectEnabled() {
      return this.directEnabled;
   }

   public final float getFactorAlt() {
      return this.factor;
   }

   public final Pose getPose() {
      return this.pose;
   }

   boolean isBlockPos(BlockPos pos, BlockState blockState2) {
      if (!(Boolean)blockState2.getValue(TrapDoorBlock.OPEN)) {
         return false;
      } else {
         BlockState blockState3 = this.worldLevel.getBlockState(pos.below());
         return blockState3.is(Blocks.LADDER) && blockState3.getValue(LadderBlock.FACING) == blockState2.getValue(TrapDoorBlock.FACING);
      }
   }

   public final boolean isInternalEnabled() {
      return this.internalEnabled;
   }

   boolean matchesBoundingBox(AABB bounds) {
      return this.worldLevel.noCollision(this.player, bounds) && !this.worldLevel.containsAnyLiquid(bounds);
   }

   void processTargetAlternate() {
      if (this.enabled) {
         BlockState blockState2 = this.worldLevel.getBlockState(this.resolveBlockPosPrimary());
         if (blockState2.is(Blocks.SLIME_BLOCK) && !this.directEnabled) {
            double value = Math.abs(this.secondaryPosition.y);
            if (value < 0.1) {
               double value2 = 0.4 + value * 0.2;
               this.secondaryPosition = this.secondaryPosition.multiply(value2, 1.0, value2);
            }
         }
      }

      AABB bounds = this.boundingBox.deflate(1.0E-5F);
      MutableBlockPos mutableBlockPos = new MutableBlockPos();
      int idx = Mth.floor(bounds.minX);
      int index = Mth.floor(bounds.maxX);
      for (; idx <= index; idx++) {
            int index2 = Mth.floor(bounds.minY);
            int index3 = Mth.floor(bounds.maxY);
            for (; index2 <= index3; index2++) {
                  int index4 = Mth.floor(bounds.minZ);
                  int index5 = Mth.floor(bounds.maxZ);
                  for (; index4 <= index5; index4++) {
                        mutableBlockPos.set(idx, index2, index4);
                        BlockState blockState3 = this.worldLevel.getBlockState(mutableBlockPos);
                        if ((
                              blockState3.is(Blocks.COBWEB)
                                 || blockState3.is(Blocks.SWEET_BERRY_BUSH)
                                 || blockState3.is(Blocks.POWDER_SNOW)
                                 || blockState3.is(Blocks.HONEY_BLOCK)
                                 || blockState3.is(Blocks.BUBBLE_COLUMN)
                           )
                           && this.isBlockState(blockState3, mutableBlockPos, bounds)) {
                           if (blockState3.is(Blocks.COBWEB) && !this.initialEnabled) {
                              this.extendedPosition = this.hasHolder(MobEffects.WEAVING) ? new Vec3(0.5, 0.25, 0.5) : new Vec3(0.25, 0.05F, 0.25);
                           } else if (blockState3.is(Blocks.SWEET_BERRY_BUSH) && !this.initialEnabled) {
                              this.extendedPosition = new Vec3(0.8F, 0.75, 0.8F);
                           } else if (blockState3.is(Blocks.POWDER_SNOW)) {
                              if (!this.initialEnabled && this.resolveBlockState().is(Blocks.POWDER_SNOW)) {
                                 this.extendedPosition = new Vec3(0.9F, 1.5, 0.9F);
                              }

                              this.remoteEnabled = true;
                           } else if (blockState3.is(Blocks.HONEY_BLOCK)) {
                              this.processBlockPos(mutableBlockPos);
                           } else if (blockState3.is(Blocks.BUBBLE_COLUMN)) {
                              this.processBlockState(blockState3, mutableBlockPos);
                           }
                        }

                  }

            }

      }
   }

   Vec3 computePosition(double doubleVal, boolean flag, Vec3 vec2) {
      if (doubleVal != 0.0 && !this.internalEnabled) {
         double value = flag && Math.abs(vec2.y - 0.005) >= 0.003 && Math.abs(vec2.y - doubleVal / 16.0) < 0.003 ? -0.003 : vec2.y - doubleVal / 16.0;
         return new Vec3(vec2.x, value, vec2.z);
      } else {
         return vec2;
      }
   }

   public final void setDirectEnabled(boolean directEnabled2) {
      this.directEnabled = directEnabled2;
   }

   void processFactor(float floatVal, float floatVal2) {
        PlayerPhysicsSimulatorTasks.processFactor(this, floatVal, floatVal2);
    }

   boolean isDistance(double doubleVal) {
      return this.enabled || this.distance < doubleVal && !this.isDistancePrimary(0.0, 0.0, doubleVal - this.distance);
   }

   public final boolean isEnabled(boolean flag) {
      if (!this.cachedEnabled) {
         return flag;
      } else {
         int idx = !this.targetEnabled && (!this.boundedEnabled || this.player.isPassenger()) ? Math.max(this.primaryCount - 1, 0) : 0;
         return (Boolean)this.resolvePair(true, flag, idx).getFirst();
      }
   }

   public final boolean isStatePrimary() {
      return this.isActiveEnabled() || this.isStateSecondary();
   }


   BlockPos resolveBlockPos() {
      return this.resolveBlockPos(0.500001F);
   }

   public final void setEnabled(boolean enabled2) {
      this.enabled = enabled2;
   }

   public final void setPrimaryFactor(float primaryFactor2) {
      this.primaryFactor = primaryFactor2;
   }

   public final double getDistanceFallback() {
      return (double)this.resolveFactorAlternate();
   }

   void processEnabled(boolean flag) {
      if (this.initialEnabled) {
         this.pendingEnabled = false;
      } else {
         this.pendingEnabled = this.pendingEnabled
            ? flag && this.isActiveEnabled() && !this.player.isPassenger()
            : flag
               && this.isStateInternal()
               && !this.player.isPassenger()
               && this.worldLevel.getFluidState(WorldUtils.toBlockPos(this.position)).is(FluidTags.WATER);
      }
   }

   public final Vec3 getSecondaryPosition() {
      return this.secondaryPosition;
   }

   public final boolean isCachedEnabled() {
      return this.cachedEnabled;
   }

   public final boolean isStateSecondary() {
      return this.objectDoubleMap.getDouble(FluidTags.LAVA) > 0.0;
   }

   double resolveDistancePrimary() {
      return (double)this.player.getDimensions(this.pose).eyeHeight() < 0.4 ? 0.0 : 0.4;
   }

   Vec3 resolvePositionPrimary(Vec3 vec2) {
      if (!this.isStateAlternate()) {
         return vec2;
      } else {
         this.processTargetSecondary();
         double value = Mth.clamp(vec2.x, -0.15F, 0.15F);
         double value2 = Mth.clamp(vec2.z, -0.15F, 0.15F);
         double value3 = Math.max(vec2.y, -0.15F);
         if (value3 < 0.0 && !this.resolveBlockState().is(Blocks.SCAFFOLDING) && this.directEnabled) {
            value3 = 0.0;
         }

         return new Vec3(value, value3, value2);
      }
   }

   public final boolean isStateAlternate() {
      BlockPos pos = WorldUtils.toBlockPos(this.position);
      BlockState blockState2 = this.resolveBlockState();
      return !(this.initialEnabled || this.player.isSpectator()) && ((
            !(this.customEnabled && blockState2.is(BlockTags.CAN_GLIDE_THROUGH)) && ((blockState2.is(BlockTags.CLIMBABLE) ? true : blockState2.getBlock() instanceof TrapDoorBlock && this.isBlockPos(pos, blockState2)))
         ));
   }

   boolean isVec(Vec2 vec2) {
      return (vec2.x == 0.0F || Math.abs(vec2.x) == 1.0F) && (vec2.y == 0.0F || Math.abs(vec2.y) == 1.0F);
   }

   public final boolean isEnabled() {
      return this.enabled;
   }

   AABB resolveBoundingBox() {
      return this.primaryDistance == 0.0 ? this.boundingBox : this.boundingBox.inflate(this.primaryDistance / 2.0, 0.0, this.primaryDistance / 2.0);
   }

   public final boolean isPrimaryEnabled() {
      return this.primaryEnabled;
   }

   float resolveFactorSecondary() {
      return this.hasHolder(MobEffects.JUMP_BOOST) ? 0.1F * ((float)this.resolveMobEffectInstance(MobEffects.JUMP_BOOST).getAmplifier() + 1.0F) : 0.0F;
   }

   public final void setFallbackEnabled(boolean fallbackEnabled2) {
      this.fallbackEnabled = fallbackEnabled2;
   }

   public final Vec3 getPosition() {
      return this.position;
   }

   void registerTarget() {
      this.secondaryPosition = this.secondaryPosition.add(0.0, 0.04F, 0.0);
   }

   float resolveFactorAlternate() {
      return this.checkedFactor * this.resolveFactor() + this.resolveFactorSecondary();
   }

   public final boolean isCurrentEnabled() {
      return this.currentEnabled;
   }

   public final void setCachedEnabled(boolean cachedEnabled2) {
      this.cachedEnabled = cachedEnabled2;
   }

   float resolveFactorFallback() {
      return this.initialEnabled && !this.player.isPassenger() ? (this.internalEnabled ? this.compactFactor * 2.0F : this.compactFactor) : (this.internalEnabled ? 0.025999999F : 0.02F);
   }

   public final PlayerPhysicsSimulator.ClientState createTarget() {
      return new PlayerPhysicsSimulator.ClientState(this.checkedEnabled, this.filteredEnabled, this.primaryCount, this.fallbackCount, this.alternateCount, this.extendedCount);
   }

   void processTargetFallback() {
      Pose pose2 = this.pendingEnabled ? Pose.SWIMMING : (this.customEnabled ? Pose.FALL_FLYING : (this.directEnabled && !this.initialEnabled ? Pose.CROUCHING : Pose.STANDING));
      boolean flag = pose2 != Pose.SWIMMING && this.isPose(pose2);
      if (this.isPose(Pose.SWIMMING)) {
         this.pose = !this.player.isSpectator() && !this.player.isPassenger() && pose2 != Pose.SWIMMING && !flag
            ? (pose2 != Pose.CROUCHING && this.isPose(Pose.CROUCHING) ? Pose.CROUCHING : Pose.SWIMMING)
            : pose2;
         this.boundingBox = this.player.getDimensions(this.pose).makeBoundingBox(this.position);
      }
   }

   public final BlockPos getBlockPos() {
      return this.blockPos;
   }

   public final boolean isInitialEnabled() {
      return this.initialEnabled;
   }

   boolean isPose(Pose pose2) {
      if (this.fallbackPosition != this.position) {
         KotlinStdlib.fillBytes(this.flagByteArray, (byte)0, 0, 0, 6);
         this.fallbackPosition = this.position;
      }

      byte sizeDp = this.flagByteArray[pose2.ordinal()];
      if (sizeDp != 0) {
         return sizeDp == 1;
      } else {
         boolean flag = this.worldLevel.noCollision(this.player, this.player.getDimensions(pose2).makeBoundingBox(this.position).deflate(1.0E-7));
         int idx = ArraysKt.indexOf(PlayerPhysicsSimulator.SprintSnapshot.getPoseArray(), pose2);
         if (idx < 0) {
            this.flagByteArray[pose2.ordinal()] = (byte)(flag ? 1 : 2);
         } else if (flag) {
            int index = idx;

            for (int i = PlayerPhysicsSimulator.SprintSnapshot.getPoseArray().length; index < i; index++) {
               this.flagByteArray[PlayerPhysicsSimulator.SprintSnapshot.getPoseArray()[index].ordinal()] = 1;
            }
         } else {
            int index2 = 0;
            for (; index2 <= idx; index2++) {
                  this.flagByteArray[PlayerPhysicsSimulator.SprintSnapshot.getPoseArray()[index2].ordinal()] = 2;
                              }
         }

         return flag;
      }
   }

   public PlayerPhysicsSimulator(Level worldLevel2, Player player2) {
      this.worldLevel = worldLevel2;
      this.player = player2;
      this.position = Vec3.ZERO;
      this.primaryPosition = Vec3.ZERO;
      this.secondaryPosition = Vec3.ZERO;
      this.boundingBox = new AABB(0.0, 0.0, 0.0, 0.0, 0.0, 0.0);
      this.alternatePosition = Vec3.ZERO;
      this.count = -2;
      this.secondaryCount = 7;
      this.normalizedEnabled = true;
      this.objectDoubleMap = new Object2DoubleArrayMap();
      this.seenSet = new HashSet();
      this.flagByteArray = new byte[PlayerPhysicsSimulator.HolderAlt.ENTRIES.size()];
      this.floatArrayList = new FloatArrayList();
      this.fallbackFactor = 0.1F;
      this.extendedFactor = 0.1F;
      this.internalFactor = 0.13F;
      this.directFactor = 0.6F;
      this.secondaryDistance = 0.08;
      this.cachedFactor = 1.0F;
      this.resolvedFactor = 1.0F;
      this.checkedFactor = 0.42F;
      this.filteredFactor = 0.3F;
      this.boundedFactor = 1.0F;
      this.compactFactor = 0.05F;
      this.pose = Pose.STANDING;
      this.extendedPosition = Vec3.ZERO;
      this.vec = Vec2.ZERO;
   }

   static {

      COUNT = 8;
      nestedState = new PlayerPhysicsSimulator.ClientState(false, false, 0, 0, 0, 0);
   }

   public final boolean isStateFallback() {
      return this.cachedEnabled && this.detailedEnabled && !this.filteredEnabled && this.fallbackCount > 0 && !this.player.isPassenger();
   }

   public final float getFallbackFactor() {
      return this.fallbackFactor;
   }

   public final Vec3 getPositionAlt() {
      int idx = Mth.floor(this.boundingBox.minX);
      int index = Mth.floor(this.boundingBox.maxX);
      int index2 = Mth.floor(this.boundingBox.minZ);
      int index3 = Mth.floor(this.boundingBox.maxZ);
      int index4 = Mth.floor(this.boundingBox.minY - 0.01);

      for (int i = 0; i < 11; i++) {
         int index5 = index4 - i;
         AABB bounds = null;
         BlockPos pos = null;
         double value = -1.0;
         for (int index6 = idx; index6 <= index; index6++) {
               for (int index7 = index2; index7 <= index3; index7++) {
                     BlockPos pos2 = new BlockPos(index6, index5, index7);
                     BlockState blockState2 = this.worldLevel.getBlockState(pos2);
                     FluidState fluidState = this.worldLevel.getFluidState(pos2);
                     VoxelShape voxelShape = !fluidState.isEmpty() ? Shapes.block() : blockState2.getCollisionShape(this.worldLevel, pos2);

                     for (AABB toAabb : voxelShape.toAabbs()) {
                        AABB bounds2 = toAabb.move(pos2);
                        boolean flag = bounds2.maxX > this.boundingBox.minX
                           && bounds2.minX < this.boundingBox.maxX
                           && bounds2.maxZ > this.boundingBox.minZ
                           && bounds2.minZ < this.boundingBox.maxZ;
                        if (flag && this.boundingBox.minY >= bounds2.maxY - 0.5) {
                           double value2 = Math.max(bounds2.minX, this.boundingBox.minX);
                           double value3 = Math.min(bounds2.maxX, this.boundingBox.maxX);
                           double value4 = Math.max(bounds2.minZ, this.boundingBox.minZ);
                           double value5 = Math.min(bounds2.maxZ, this.boundingBox.maxZ);
                           double value6 = (value3 - value2) * (value5 - value4);
                           if (bounds == null || bounds2.maxY > bounds.maxY) {
                              bounds = bounds2;
                              pos = pos2;
                              value = value6;
                           } else if (bounds2.maxY == bounds.maxY && value6 > value) {
                              bounds = bounds2;
                              pos = pos2;
                              value = value6;
                           }
                        }
                     }

               }

         }

         if (bounds != null && pos != null) {
            double value7 = RangesKt.coerceIn(this.getDistanceSecondary(), (double)pos.getX() + 0.001, (double)pos.getX() + 0.999);
            double value8 = RangesKt.coerceIn(this.getDistanceInternal(), (double)pos.getZ() + 0.001, (double)pos.getZ() + 0.999);
            return new Vec3(value7, bounds.maxY, value8);
         }
      }

      return null;
   }

   void resetState() {
      this.objectDoubleMap.clear();
      this.seenSet.clear();
      this.activeEnabled = this.isTagKey(FluidTags.WATER, 0.014, !this.initialEnabled);
      double value = this.worldLevel.environmentAttributes().getDimensionValue(EnvironmentAttributes.FAST_LAVA) ? 0.007 : 0.0023333333333333335;
      this.isTagKey(FluidTags.LAVA, value, !this.initialEnabled);
      if (this.activeEnabled) {
         this.processTargetSecondary();
      }
   }

   public final void setExtendedEnabled(boolean extendedEnabled2) {
      this.extendedEnabled = extendedEnabled2;
   }

   BlockPos resolveBlockPosPrimary() {
      return this.resolveBlockPos(0.2F);
   }

   void processBlockPos(BlockPos pos) {
      if (!this.enabled && !(this.position.y > (double)pos.getY() + 0.9375 - 1.0E-7)) {
         double value = this.secondaryPosition.y / (double)0.98F + 0.08;
         if (!(value >= -0.08)) {
            double value2 = 0.4375 + (double)(this.player.getDimensions(this.pose).width() / 2.0F);
            if (!(Math.abs((double)pos.getX() + 0.5 - this.position.x) + 1.0E-7 <= value2)
               || !(Math.abs((double)pos.getZ() + 0.5 - this.position.z) + 1.0E-7 <= value2)) {
               double value3 = -0.12740000247955321;
               Vec3 vec2;
               if (value < -0.13) {
                  double value4 = -0.05 / value;
                  vec2 = new Vec3(this.secondaryPosition.x * value4, value3, this.secondaryPosition.z * value4);
               } else {
                  vec2 = new Vec3(this.secondaryPosition.x, value3, this.secondaryPosition.z);
               }

               this.secondaryPosition = vec2;
               this.processTargetSecondary();
            }
         }
      }
   }

   void processFactorAlt(float floatVal, Vec3 vec2) {
      Vec3 vec3 = MixinEntity.nebulaClient$getInputVector(vec2, floatVal, this.factor);
      this.secondaryPosition = this.secondaryPosition.add(vec3);
   }

   boolean isTagKey(TagKey tagKey, double doubleVal, boolean flag) {
      AABB bounds = this.boundingBox.deflate(0.001);
      int idx = Mth.floor(bounds.minX);
      int index = Mth.ceil(bounds.maxX);
      int index2 = Mth.floor(bounds.minY);
      int index3 = Mth.ceil(bounds.maxY);
      int index4 = Mth.floor(bounds.minZ);
      int index5 = Mth.ceil(bounds.maxZ);
      if (!this.isCount(idx - 1, index2, index4 - 1, index, index3 - 1, index5)) {
         return false;
      } else {
         double value = 0.0;
         Vec3 ZERO = Vec3.ZERO;
         int index6 = 0;
         int index7 = Mth.floor(this.position.x);
         double value2 = this.resolveDistance();
         int index8 = Mth.floor(this.position.z);
         MutableBlockPos mutableBlockPos = new MutableBlockPos();

         for (int i = idx; i < index; i++) {
            for (int j = index2; j < index3; j++) {
               for (int k = index4; k < index5; k++) {
                  mutableBlockPos.set(i, j, k);
                  FluidState fluidState = this.worldLevel.getFluidState(mutableBlockPos);
                  if (fluidState.is(tagKey)) {
                     double value3 = (double)j;
                     double value4 = value3 + (double)fluidState.getHeight(this.worldLevel, mutableBlockPos);
                     if (value4 >= bounds.minY) {
                        if (i == index7 && k == index8 && value2 >= value3 && value2 <= value4) {
                           this.seenSet.add(tagKey);
                        }

                        value = Math.max(value4 - this.boundingBox.minY, value);
                        if (flag) {
                           Vec3 flow = fluidState.getFlow(this.worldLevel, mutableBlockPos);
                           if (value < 0.4) {
                              flow = flow.scale(value);
                           }

                           ZERO = ZERO.add(flow);
                           index6++;
                        }
                     }
                  }
               }
            }
         }

         if (index6 != 0 && ZERO.lengthSqr() >= 1.0E-5F) {
            Vec3 vec2 = ZERO.scale(1.0 / (double)index6).scale(doubleVal);
            if (Math.abs(this.secondaryPosition.x) < 0.003 && Math.abs(this.secondaryPosition.z) < 0.003 && vec2.length() < 0.0045000000000000005) {
               vec2 = vec2.normalize().scale(0.0045000000000000005);
            }

            this.secondaryPosition = this.secondaryPosition.add(vec2);
         }

         this.objectDoubleMap.put(tagKey, value);
         return value > 0.0;
      }
   }

   Vec3 resolvePosition(Vec3 vec2, AABB bounds, List list) {
      if (list.isEmpty()) {
         return vec2;
      } else {
         Vec3 ZERO = Vec3.ZERO;

         for (Axis axis : Direction.axisStepOrder(vec2)) {
            double value = vec2.get(axis);
            if (value != 0.0) {
               ZERO = ZERO.with(axis, Shapes.collide(axis, bounds.move(ZERO), list, value));
            }
         }

         return ZERO;
      }
   }

   public final float getCompactFactor() {
      return this.compactFactor;
   }

   public static final void processAttributeInstance(AttributeInstance attributeInstance) {
   }

   public final PlayerPhysicsSimulator getPositionPrimary() {
      PlayerPhysicsSimulator playerPhysicsSimulator = new PlayerPhysicsSimulator(this.worldLevel, this.player);
      playerPhysicsSimulator.applyPosition(this.position);
      playerPhysicsSimulator.primaryPosition = this.primaryPosition;
      playerPhysicsSimulator.secondaryPosition = this.secondaryPosition;
      playerPhysicsSimulator.boundingBox = this.boundingBox;
      playerPhysicsSimulator.factor = this.factor;
      playerPhysicsSimulator.primaryFactor = this.primaryFactor;
      playerPhysicsSimulator.enabled = this.enabled;
      playerPhysicsSimulator.primaryEnabled = this.primaryEnabled;
      playerPhysicsSimulator.alternatePosition = this.alternatePosition;
      playerPhysicsSimulator.secondaryEnabled = this.secondaryEnabled;
      playerPhysicsSimulator.distance = this.distance;
      playerPhysicsSimulator.count = this.count;
      playerPhysicsSimulator.alternateEnabled = this.alternateEnabled;
      playerPhysicsSimulator.secondaryFactor = this.secondaryFactor;
      playerPhysicsSimulator.fallbackEnabled = this.fallbackEnabled;
      playerPhysicsSimulator.alternateFactor = this.alternateFactor;
      playerPhysicsSimulator.extendedEnabled = this.extendedEnabled;
      playerPhysicsSimulator.internalEnabled = this.internalEnabled;
      playerPhysicsSimulator.directEnabled = this.directEnabled;
      playerPhysicsSimulator.cachedEnabled = this.cachedEnabled;
      playerPhysicsSimulator.resolvedEnabled = this.resolvedEnabled;
      playerPhysicsSimulator.checkedEnabled = this.checkedEnabled;
      playerPhysicsSimulator.filteredEnabled = this.filteredEnabled;
      playerPhysicsSimulator.primaryCount = this.primaryCount;
      playerPhysicsSimulator.secondaryCount = this.secondaryCount;
      playerPhysicsSimulator.normalizedEnabled = this.normalizedEnabled;
      playerPhysicsSimulator.boundedEnabled = this.boundedEnabled;
      playerPhysicsSimulator.compactEnabled = this.compactEnabled;
      playerPhysicsSimulator.alternateCount = this.alternateCount;
      playerPhysicsSimulator.detailedEnabled = this.detailedEnabled;
      playerPhysicsSimulator.fallbackCount = this.fallbackCount;
      playerPhysicsSimulator.primaryDistance = this.primaryDistance;
      playerPhysicsSimulator.activeEnabled = this.activeEnabled;
      playerPhysicsSimulator.pendingEnabled = this.pendingEnabled;
      playerPhysicsSimulator.currentEnabled = this.currentEnabled;
      playerPhysicsSimulator.objectDoubleMap.putAll(this.objectDoubleMap);
      playerPhysicsSimulator.seenSet.addAll(this.seenSet);
      playerPhysicsSimulator.fallbackFactor = this.fallbackFactor;
      playerPhysicsSimulator.extendedFactor = this.extendedFactor;
      playerPhysicsSimulator.internalFactor = this.internalFactor;
      playerPhysicsSimulator.directFactor = this.directFactor;
      playerPhysicsSimulator.secondaryDistance = this.secondaryDistance;
      playerPhysicsSimulator.alternateDistance = this.alternateDistance;
      playerPhysicsSimulator.cachedFactor = this.cachedFactor;
      playerPhysicsSimulator.resolvedFactor = this.resolvedFactor;
      playerPhysicsSimulator.checkedFactor = this.checkedFactor;
      playerPhysicsSimulator.filteredFactor = this.filteredFactor;
      playerPhysicsSimulator.normalizedFactor = this.normalizedFactor;
      playerPhysicsSimulator.boundedFactor = this.boundedFactor;
      playerPhysicsSimulator.nextEnabled = this.nextEnabled;
      playerPhysicsSimulator.previousEnabled = this.previousEnabled;
      playerPhysicsSimulator.initialEnabled = this.initialEnabled;
      playerPhysicsSimulator.compactFactor = this.compactFactor;
      playerPhysicsSimulator.pose = this.pose;
      playerPhysicsSimulator.finalEnabled = this.finalEnabled;
      playerPhysicsSimulator.targetEnabled = this.targetEnabled;
      playerPhysicsSimulator.sourceEnabled = this.sourceEnabled;
      playerPhysicsSimulator.blockPos = this.blockPos;
      playerPhysicsSimulator.localEnabled = this.localEnabled;
      playerPhysicsSimulator.blockState = this.blockState;
      playerPhysicsSimulator.extendedPosition = this.extendedPosition;
      playerPhysicsSimulator.remoteEnabled = this.remoteEnabled;
      playerPhysicsSimulator.sharedEnabled = this.sharedEnabled;
      playerPhysicsSimulator.extendedCount = this.extendedCount;
      playerPhysicsSimulator.customEnabled = this.customEnabled;
      playerPhysicsSimulator.detailedFactor = this.detailedFactor;
      playerPhysicsSimulator.dynamicEnabled = this.dynamicEnabled;
      playerPhysicsSimulator.vec = this.vec;
      playerPhysicsSimulator.staticEnabled = this.staticEnabled;
      return playerPhysicsSimulator;
   }

   boolean isBlockState(BlockState blockState2, BlockPos pos, AABB bounds) {
      Iterable iterable = blockState2.getEntityInsideCollisionShape(this.worldLevel, pos, this.player).toAabbs();
      boolean flag;
      if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
         flag = false;
      } else {
         Iterator it = iterable.iterator();

         flag = false;
         while (it.hasNext()) {

            Object obj = it.next();
            AABB bounds2 = (AABB)obj;
            if (bounds2.move(pos).intersects(bounds)) {
               flag = true;
               break;
            }
         }
      }

      return flag;
   }

   void processBlockState(BlockState blockState2, BlockPos pos) {
      if (!this.initialEnabled) {
         boolean value = (Boolean)blockState2.getValue(BubbleColumnBlock.DRAG_DOWN);
         BlockState blockState3 = this.worldLevel.getBlockState(pos.above());
         boolean flag = blockState3.getCollisionShape(this.worldLevel, pos).isEmpty() && blockState3.getFluidState().isEmpty();
         double value2;
         if (flag) {
            value2 = value ? Math.max(-0.9, this.secondaryPosition.y - 0.03) : Math.min(1.8, this.secondaryPosition.y + 0.1);
         } else {
            this.processTargetSecondary();
            value2 = value ? Math.max(-0.3, this.secondaryPosition.y - 0.03) : Math.min(0.7, this.secondaryPosition.y + 0.06);
         }

         double value3 = value2;
         this.secondaryPosition = new Vec3(this.secondaryPosition.x, value3, this.secondaryPosition.z);
      }
   }

   MobEffectInstance resolveMobEffectInstance(Holder holder) {
      return this.player.getEffect(holder);
   }

   public final double getDistanceExtended() {
      return (double)this.internalFactor;
   }

   public final double getDistanceInternal() {
      return this.position.z;
   }

   public final boolean getActiveEnabledComponent() {
      return this.activeEnabled;
   }

   public final void setFactor(float factor2) {
      this.factor = factor2;
   }

   public final void setSecondaryPosition(Vec3 secondaryPosition2) {
      this.secondaryPosition = secondaryPosition2;
   }

   public final void setInternalEnabled(boolean internalEnabled2) {
      this.internalEnabled = internalEnabled2;
   }

   static final boolean isPlayerPhysicsSimulator(PlayerPhysicsSimulator playerPhysicsSimulator, CollisionContext collisionContext, BlockPos pos) {
      return !playerPhysicsSimulator.worldLevel.getBlockState(pos).getCollisionShape(playerPhysicsSimulator.worldLevel, pos, collisionContext).isEmpty();
   }

   public final boolean isStaticEnabled() {
      return this.staticEnabled;
   }

   Vec3 resolvePosition(Vec3 vec2, float floatVal) {
      this.processFactorAlt(this.resolveFactor(floatVal), vec2);
      this.secondaryPosition = this.resolvePositionPrimary(this.secondaryPosition);
      this.processPosition(this.secondaryPosition);
      Vec3 secondaryPosition2 = this.secondaryPosition;
      if ((this.primaryEnabled || this.extendedEnabled) && (this.isStateAlternate() || this.sharedEnabled && PowderSnowBlock.canEntityWalkOnPowderSnow(this.player))) {
         secondaryPosition2 = new Vec3(secondaryPosition2.x, 0.2, secondaryPosition2.z);
      }

      return secondaryPosition2;
   }

   boolean hasHolder(Holder holder) {
      return this.player.hasEffect(holder);
   }

   double computeDistance() {
      return this.previousEnabled ? 0.0 : (this.secondaryPosition.y <= 0.0 && this.hasHolder(MobEffects.SLOW_FALLING) ? Math.min(this.secondaryDistance, 0.01) : this.secondaryDistance);
   }

   public final Vec3 getAlternatePosition() {
      return this.alternatePosition;
   }

   public final boolean isSecondaryEnabled() {
      return this.secondaryEnabled;
   }

   public final void setSecondaryFactor(float secondaryFactor2) {
      this.secondaryFactor = secondaryFactor2;
   }

   boolean isStateExtended() {
      return this.count == -2 ? this.hasHolder(MobEffects.LEVITATION) : this.count != 0;
   }

   public final void processTargetExtended() {
        PlayerPhysicsSimulatorTasks.processTargetExtended(this);
    }

   public final float getFactorPrimary() {
      return this.checkedFactor + this.resolveFactorSecondary();
   }

   public final float getPrimaryFactor() {
      return this.primaryFactor;
   }

   static final boolean isPlayerPhysicsSimulatorAlt(PlayerPhysicsSimulator playerPhysicsSimulator, boolean flag, boolean flag2) {
      return playerPhysicsSimulator.normalizedEnabled && (flag2 || !flag);
   }

   public final boolean isStateInternal() {
      return this.currentEnabled && this.isActiveEnabled();
   }

   public final boolean isStateDirect() {
      return Objects.equals(this.createTarget(), nestedState);
   }

   public final void setAlternateFactor(float alternateFactor2) {
      this.alternateFactor = alternateFactor2;
   }

   void processTargetInternal() {
      if (this.primaryCount > 0) {
         int primaryCount2 = this.primaryCount;
         this.primaryCount = primaryCount2 + -1;
      }

      boolean filteredEnabled2 = this.filteredEnabled;
      boolean flag = false;
      if (this.alternateCount > 0) {
         int alternateCount2 = this.alternateCount;
         this.alternateCount = alternateCount2 + -1;
         flag = true;
         this.extendedEnabled = true;
      }

      boolean matched = this.resolveVec().y > 1.0E-5F;
      if (this.targetEnabled || this.boundedEnabled && !this.player.isPassenger() || this.secondaryFactor < 0.0F || this.fallbackEnabled) {
         this.primaryCount = 0;
      }

      Pair pair = this.resolvePair(matched, this.resolvedEnabled, this.primaryCount);
      boolean matched2 = (Boolean)pair.component1();
      int idx = ((Number)pair.component2()).intValue();
      this.internalEnabled = matched2;
      this.primaryCount = idx;
      if (this.detailedEnabled && !filteredEnabled2 && this.extendedEnabled && !flag) {
         if (this.fallbackCount == 0) {
            this.fallbackCount = 7;
         } else if (!this.pendingEnabled && !this.player.isPassenger()) {
            this.initialEnabled = !this.initialEnabled;
            if (this.initialEnabled && this.enabled) {
               this.processTarget();
            }

            this.fallbackCount = 0;
         }
      }

      this.checkedEnabled = matched;
      this.filteredEnabled = this.extendedEnabled;
   }

   Vec3 resolvePositionSecondary(Vec3 vec2) {
      Vec3 vec3 = vec2;
      double directFactor2 = (double)this.directFactor;
      if (!this.initialEnabled && vec2.y <= 0.0 && this.directEnabled && this.isDistance(directFactor2)) {
         double x = vec2.x;
         double z = vec2.z;
         double value = Math.signum(x) * 0.05;

         double value2;
         for (value2 = Math.signum(z) * 0.05; x != 0.0 && this.isDistancePrimary(x, 0.0, directFactor2); x -= value) {
            if (Math.abs(x) <= 0.05) {
               x = 0.0;
               break;
            }
         }

         while (z != 0.0 && this.isDistancePrimary(0.0, z, directFactor2)) {
            if (Math.abs(z) <= 0.05) {
               z = 0.0;
               break;
            }

            z -= value2;
         }

         while (x != 0.0 && z != 0.0 && this.isDistancePrimary(x, z, directFactor2)) {
            x = Math.abs(x) <= 0.05 ? 0.0 : x - value;
            z = Math.abs(z) <= 0.05 ? 0.0 : z - value2;
         }

         if (vec2.x != x || vec2.z != z) {
            this.alternateEnabled = true;
         }

         vec3 = new Vec3(x, vec2.y, z);
      }

      return vec3;
   }

   public final boolean isPendingEnabled() {
      return this.pendingEnabled;
   }

   void processPositionPrimary(Vec3 vec2) {
        PlayerPhysicsSimulatorTasks.processPositionPrimary(this, vec2);
    }

   List resolveItems(List list, AABB bounds) {
      List listBuilder = CollectionsKt.createListBuilder();
      listBuilder.addAll(list);
      WorldBorder worldBorder = this.worldLevel.getWorldBorder();
      double value = Math.max(Mth.absMax(bounds.getXsize(), bounds.getZsize()), 1.0);
      if (worldBorder.getDistanceToBorder(this.position.x, this.position.z) < value * 2.0 && worldBorder.isWithinBounds(this.position.x, this.position.z, value)) {
         listBuilder.add(worldBorder.getCollisionShape());
      }

      CollectionsKt.addAll(listBuilder, this.worldLevel.getBlockCollisions(this.player, bounds));
      return CollectionsKt.build(listBuilder);
   }

   Pair resolvePair(boolean flag, boolean flag2, int idx) {
      boolean internalEnabled2 = this.internalEnabled;
      int index = idx;
      boolean currentEnabled2 = this.currentEnabled;
      boolean matched = this.activeEnabled && !currentEnabled2;
      boolean matched2 = this.finalEnabled || this.pose == Pose.SWIMMING && !this.activeEnabled;
      boolean matched3 = !internalEnabled2 && flag && isPlayerPhysicsSimulatorAlt(this, matched, this.initialEnabled) && !this.boundedEnabled && (!this.customEnabled || currentEnabled2) && (!matched2 || currentEnabled2);
      if (matched3) {
         if (!this.checkedEnabled) {
            if (idx > 0) {
               internalEnabled2 = true;
            } else {
               index = this.secondaryCount;
            }
         }

         if (flag2) {
            internalEnabled2 = true;
         }
      }

      if (internalEnabled2) {
         boolean matched4 = this.pendingEnabled
            ? !isPlayerPhysicsSimulatorAlt(this, matched, true) || !this.activeEnabled || !flag && !this.enabled && !this.directEnabled
            : !isPlayerPhysicsSimulatorAlt(this, matched, this.initialEnabled) || !flag || this.primaryEnabled && !this.staticEnabled;
         if (matched4) {
            internalEnabled2 = false;
         }
      }

      return TuplesKt.to(internalEnabled2, index);
   }

   public final boolean isFinalEnabled() {
      return this.finalEnabled;
   }

   public final Vec3 resolvePositionExtra(float floatVal) {
      double value = this.position.x - this.primaryPosition.x;
      double value2 = this.position.y - this.primaryPosition.y;
      double value3 = this.position.z - this.primaryPosition.z;
      return new Vec3(this.primaryPosition.x + value * (double)floatVal, this.primaryPosition.y + value2 * (double)floatVal, this.primaryPosition.z + value3 * (double)floatVal);
   }

   public final AABB getBoundingBox() {
      return this.boundingBox;
   }

   BlockPos resolveBlockPosAlt(AABB bounds) {
      BlockCollisions blockCollisions = new BlockCollisions(this.worldLevel, this.player, bounds, false, ((java.util.function.BiFunction) (mutableBlockPos, voxelShape) -> PlayerPhysicsSimulator.resolveBlockPos((BlockPos.MutableBlockPos) mutableBlockPos, (VoxelShape) voxelShape)));
      BlockPos pos = null;
      double MAX_VALUE = Double.MAX_VALUE;

      while (blockCollisions.hasNext()) {
         BlockPos pos2 = (BlockPos)blockCollisions.next();
         double value = pos2.distToCenterSqr(this.position);
         if (value < MAX_VALUE || value == MAX_VALUE && (pos == null || pos.compareTo(pos2) < 0)) {
            pos = pos2.immutable();
            MAX_VALUE = value;
         }
      }

      return pos;
   }

   public static final BlockPos resolveBlockPos(MutableBlockPos mutableBlockPos, VoxelShape voxelShape) {
      return mutableBlockPos;
   }

   public static final class ClientState {
      public final boolean previousForwardImpulse;
      public final boolean previousJumpKey;
      public final int sprintTriggerTime;
      public final int jumpTriggerTime;
      public final int autoJumpTime;
      public final int jumpingCooldown;

      public final int getJumpingCooldown() {
         return this.jumpingCooldown;
      }

      public ClientState(boolean previousForwardImpulse2, boolean previousJumpKey2, int sprintTriggerTime2, int jumpTriggerTime2, int autoJumpTime2, int jumpingCooldown2) {
         this.previousForwardImpulse = previousForwardImpulse2;
         this.previousJumpKey = previousJumpKey2;
         this.sprintTriggerTime = sprintTriggerTime2;
         this.jumpTriggerTime = jumpTriggerTime2;
         this.autoJumpTime = autoJumpTime2;
         this.jumpingCooldown = jumpingCooldown2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof PlayerPhysicsSimulator.ClientState)) {
            return false;
         } else {
            PlayerPhysicsSimulator.ClientState clientState = (PlayerPhysicsSimulator.ClientState)other;
            if (this.previousForwardImpulse != clientState.previousForwardImpulse) {
               return false;
            } else if (this.previousJumpKey != clientState.previousJumpKey) {
               return false;
            } else if (this.sprintTriggerTime != clientState.sprintTriggerTime) {
               return false;
            } else if (this.jumpTriggerTime != clientState.jumpTriggerTime) {
               return false;
            } else {
               return !(this.autoJumpTime != clientState.autoJumpTime) && (this.jumpingCooldown == clientState.jumpingCooldown);
            }
         }
      }

      @Override
      public String toString() {
         int jumpingCooldown2 = this.jumpingCooldown;
         int autoJumpTime2 = this.autoJumpTime;
         int jumpTriggerTime2 = this.jumpTriggerTime;
         int sprintTriggerTime2 = this.sprintTriggerTime;
         boolean previousJumpKey2 = this.previousJumpKey;
         boolean previousForwardImpulse2 = this.previousForwardImpulse;
         return "ClientState(previousForwardImpulse="
            + previousForwardImpulse2
            + ", previousJumpKey="
            + previousJumpKey2
            + ", sprintTriggerTime="
            + sprintTriggerTime2
            + ", jumpTriggerTime="
            + jumpTriggerTime2
            + ", autoJumpTime="
            + autoJumpTime2
            + ", jumpingCooldown="
            + jumpingCooldown2
            + ")";
      }

      @Override
      public int hashCode() {
         int idx = Boolean.hashCode(this.previousForwardImpulse);
         idx = idx * 31 + Boolean.hashCode(this.previousJumpKey);
         idx = idx * 31 + Integer.hashCode(this.sprintTriggerTime);
         idx = idx * 31 + Integer.hashCode(this.jumpTriggerTime);
         idx = idx * 31 + Integer.hashCode(this.autoJumpTime);
         return idx * 31 + Integer.hashCode(this.jumpingCooldown);
      }
   }

   public static final class HolderAlt {
      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(Pose.values());
   }


   public final static class SprintSnapshot {
      public static final Pose[] poseArray;
      public static final float RATIO = (float) (Math.PI / 180.0);
      public static final Identifier SPRINTING = Identifier.withDefaultNamespace("sprinting");
      public static final AttributeModifier attributeModifier = new AttributeModifier(SPRINTING, 0.3F, Operation.ADD_MULTIPLIED_TOTAL);

      public static final Identifier getSPRINTING() {
         return SPRINTING;
      }

      public static final AttributeModifier getAttributeModifier() {
         return attributeModifier;
      }

      public static final float getRATIO() {
         return RATIO;
      }

      public static final Pose[] getPoseArray() {
         return poseArray;
      }

      static {
         Pose[] poses = new Pose[]{Pose.STANDING, Pose.CROUCHING, Pose.SWIMMING};
         poseArray = poses;
      }
   }
}
