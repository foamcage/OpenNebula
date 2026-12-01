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

/** Extracted helper routines for {@link PlayerPhysicsSimulator}. */
final class PlayerPhysicsSimulatorTasks {
    private PlayerPhysicsSimulatorTasks() {}

    static void processPositionPrimary(PlayerPhysicsSimulator self, Vec3 vec2) {
      if (self.pendingEnabled && !self.player.isPassenger()) {
         double y = self.resolvePosition().y;
         double value = y < -0.2 ? 0.085 : 0.06;
         if (y <= 0.0
            || self.extendedEnabled
            || !self.worldLevel
               .getBlockState(BlockPos.containing(self.position.x, self.position.y + 1.0 - 0.1, self.position.z))
               .getFluidState()
               .isEmpty()) {
            self.secondaryPosition = self.secondaryPosition.add(0.0, (y - self.secondaryPosition.y) * value, 0.0);
         }
      }

      double y2 = self.secondaryPosition.y;
      double value2 = self.previousEnabled ? 0.0 : self.secondaryDistance;
      boolean flag = self.secondaryPosition.y <= 0.0;
      if (flag && self.hasHolder(MobEffects.SLOW_FALLING)) {
         value2 = Math.min(value2, 0.01);
         self.processTargetSecondary();
      }

      if (self.isActiveEnabled() && !self.initialEnabled) {
         double y3 = self.position.y;
         float amount = self.internalEnabled ? 0.9F : 0.8F;
         float amount2 = 0.02F;
         float detailedFactor2 = self.detailedFactor;
         if (!self.enabled) {
            detailedFactor2 *= 0.5F;
         }

         if (detailedFactor2 > 0.0F) {
            amount += (0.54600006F - amount) * detailedFactor2;
            amount2 += (self.fallbackFactor - amount2) * detailedFactor2;
         }

         if (self.hasHolder(MobEffects.DOLPHINS_GRACE)) {
            amount = 0.96F;
         }

         self.processFactorAlt(amount2, vec2);
         self.processPosition(self.secondaryPosition);
         Vec3 secondaryPosition2 = self.secondaryPosition;
         if (self.primaryEnabled && self.isStateAlternate()) {
            secondaryPosition2 = new Vec3(secondaryPosition2.x, 0.2, secondaryPosition2.z);
         }

         self.secondaryPosition = secondaryPosition2.multiply((double)amount, 0.8F, (double)amount);
         Vec3 vec3 = self.computePosition(value2, flag, self.secondaryPosition);
         self.secondaryPosition = vec3;
         if (self.primaryEnabled && self.isDistance(vec3.x, vec3.y + 0.6F - self.position.y + y3, vec3.z)) {
            self.secondaryPosition = new Vec3(vec3.x, 0.3F, vec3.z);
         }
      } else if (self.isStateSecondary() && !self.initialEnabled) {
         double y4 = self.position.y;
         self.processFactorAlt(0.02F, vec2);
         self.processPosition(self.secondaryPosition);
         if (self.resolveDistance(FluidTags.LAVA) <= self.resolveDistancePrimary()) {
            self.secondaryPosition = self.secondaryPosition.multiply(0.5, 0.8F, 0.5);
            self.secondaryPosition = self.computePosition(value2, flag, self.secondaryPosition);
         } else {
            self.secondaryPosition = self.secondaryPosition.scale(0.5);
         }

         if (value2 != 0.0) {
            self.secondaryPosition = self.secondaryPosition.add(0.0, -value2 / 4.0, 0.0);
         }

         if (self.primaryEnabled && self.isDistance(self.secondaryPosition.x, self.secondaryPosition.y + 0.6F - self.position.y + y4, self.secondaryPosition.z)) {
            self.secondaryPosition = new Vec3(self.secondaryPosition.x, 0.3F, self.secondaryPosition.z);
         }
      } else if (self.customEnabled && !self.isStateAlternate()) {
         Vec3 secondaryPosition3 = self.secondaryPosition;
         if (secondaryPosition3.y > -0.5 && self.distance > 1.0) {
            self.distance = 1.0;
         }

         Vec3 vec4 = self.resolvePosition();
         float amount3 = self.primaryFactor * PlayerPhysicsSimulator.SprintSnapshot.getRATIO();
         double value3 = Math.sqrt(vec4.x * vec4.x + vec4.z * vec4.z);
         double horizDist = secondaryPosition3.horizontalDistance();
         double value4 = Mth.square(Math.cos((double)amount3));
         secondaryPosition3 = self.secondaryPosition.add(0.0, value2 * (-1.0 + value4 * 0.75), 0.0);
         if (secondaryPosition3.y < 0.0 && value3 > 0.0) {
            double value5 = secondaryPosition3.y * -0.1 * value4;
            secondaryPosition3 = secondaryPosition3.add(vec4.x * value5 / value3, value5, vec4.z * value5 / value3);
         }

         if (amount3 < 0.0F && value3 > 0.0) {
            double value6 = horizDist * (double)(-Mth.sin((double)amount3)) * 0.04;
            secondaryPosition3 = secondaryPosition3.add(-vec4.x * value6 / value3, value6 * 3.2, -vec4.z * value6 / value3);
         }

         if (value3 > 0.0) {
            secondaryPosition3 = secondaryPosition3.add((vec4.x / value3 * horizDist - secondaryPosition3.x) * 0.1, 0.0, (vec4.z / value3 * horizDist - secondaryPosition3.z) * 0.1);
         }

         self.secondaryPosition = secondaryPosition3.multiply(0.99F, 0.98F, 0.99F);
         self.processPosition(self.secondaryPosition);
      } else {
         if (self.customEnabled) {
            self.customEnabled = false;
         }

         BlockPos pos = self.resolveBlockPos();
         float amount4 = self.enabled ? self.resolveFactor(self.worldLevel.getBlockState(pos).getBlock().getFriction(), self.resolvedFactor) : 1.0F;
         float amount5 = amount4 * self.resolveFactor(0.91F, self.cachedFactor);
         Vec3 vec5 = self.resolvePosition(vec2, amount4);
         double y5 = vec5.y;
         if (self.isStateExtended()) {
            MobEffectInstance mobEffectInstance = self.resolveMobEffectInstance(MobEffects.LEVITATION);
            y5 += (0.05 * (double)((mobEffectInstance != null ? mobEffectInstance.getAmplifier() : 0) + 1) - vec5.y) * 0.2;
         } else if (self.worldLevel.isClientSide() && !self.worldLevel.hasChunkAt(pos)) {
            y5 = self.position.y > (double)self.worldLevel.getMinY() ? -0.1 : 0.0;
         } else {
            y5 -= self.computeDistance();
         }

         self.secondaryPosition = self.nextEnabled
            ? new Vec3(vec5.x, y5, vec5.z)
            : new Vec3(vec5.x * (double)amount5, y5 * (double)self.resolveFactor(0.98F, self.cachedFactor), vec5.z * (double)amount5);
      }

      if (self.initialEnabled && !self.player.isPassenger()) {
         self.secondaryPosition = new Vec3(self.secondaryPosition.x, y2 * 0.6, self.secondaryPosition.z);
      }
   }

    static String resolvePosition(PlayerPhysicsSimulator self, PlayerPhysicsSimulator playerPhysicsSimulator) {
      return !Objects.equals(self.position, playerPhysicsSimulator.position)
         ? "position"
         : (
            !Objects.equals(self.secondaryPosition, playerPhysicsSimulator.secondaryPosition)
               ? "velocity"
               : (
                  self.factor != playerPhysicsSimulator.factor || self.primaryFactor != playerPhysicsSimulator.primaryFactor
                     ? "view"
                     : (
                        self.enabled != playerPhysicsSimulator.enabled || self.localEnabled != playerPhysicsSimulator.localEnabled || !Objects.equals(self.blockPos, playerPhysicsSimulator.blockPos)
                           ? "ground"
                           : (
                              self.primaryEnabled != playerPhysicsSimulator.primaryEnabled || self.staticEnabled != playerPhysicsSimulator.staticEnabled || self.secondaryEnabled != playerPhysicsSimulator.secondaryEnabled
                                 ? "collision"
                                 : (
                                    self.distance != playerPhysicsSimulator.distance
                                       ? "fall distance"
                                       : (
                                          self.count != playerPhysicsSimulator.count
                                             ? "levitation"
                                             : (
                                                self.internalEnabled != playerPhysicsSimulator.internalEnabled || self.sourceEnabled != playerPhysicsSimulator.sourceEnabled
                                                   ? "sprint"
                                                   : (
                                                      self.directEnabled != playerPhysicsSimulator.directEnabled || self.targetEnabled != playerPhysicsSimulator.targetEnabled || self.finalEnabled != playerPhysicsSimulator.finalEnabled
                                                         ? "sneak"
                                                         : (
                                                            self.pose != playerPhysicsSimulator.pose
                                                               ? "pose"
                                                               : (
                                                                  self.activeEnabled != playerPhysicsSimulator.activeEnabled
                                                                        || self.pendingEnabled != playerPhysicsSimulator.pendingEnabled
                                                                        || self.currentEnabled != playerPhysicsSimulator.currentEnabled
                                                                        || self.resolveDistance(FluidTags.WATER) != playerPhysicsSimulator.resolveDistance(FluidTags.WATER)
                                                                        || self.resolveDistance(FluidTags.LAVA) != playerPhysicsSimulator.resolveDistance(FluidTags.LAVA)
                                                                        || !Objects.equals(self.seenSet, playerPhysicsSimulator.seenSet)
                                                                     ? "fluid"
                                                                     : (
                                                                        self.fallbackFactor != playerPhysicsSimulator.fallbackFactor
                                                                              || self.extendedFactor != playerPhysicsSimulator.extendedFactor
                                                                              || self.internalFactor != playerPhysicsSimulator.internalFactor
                                                                              || self.directFactor != playerPhysicsSimulator.directFactor
                                                                              || self.secondaryDistance != playerPhysicsSimulator.secondaryDistance
                                                                              || self.alternateDistance != playerPhysicsSimulator.alternateDistance
                                                                              || self.cachedFactor != playerPhysicsSimulator.cachedFactor
                                                                              || self.resolvedFactor != playerPhysicsSimulator.resolvedFactor
                                                                              || self.checkedFactor != playerPhysicsSimulator.checkedFactor
                                                                              || self.filteredFactor != playerPhysicsSimulator.filteredFactor
                                                                              || self.normalizedFactor != playerPhysicsSimulator.normalizedFactor
                                                                              || self.detailedFactor != playerPhysicsSimulator.detailedFactor
                                                                              || self.boundedFactor != playerPhysicsSimulator.boundedFactor
                                                                           ? "attributes"
                                                                           : (
                                                                              self.nextEnabled != playerPhysicsSimulator.nextEnabled
                                                                                    || self.previousEnabled != playerPhysicsSimulator.previousEnabled
                                                                                    || self.dynamicEnabled != playerPhysicsSimulator.dynamicEnabled
                                                                                    || self.initialEnabled != playerPhysicsSimulator.initialEnabled
                                                                                    || self.compactFactor != playerPhysicsSimulator.compactFactor
                                                                                    || self.customEnabled != playerPhysicsSimulator.customEnabled
                                                                                 ? "movement mode"
                                                                                 : (
                                                                                    self.remoteEnabled != playerPhysicsSimulator.remoteEnabled
                                                                                          || self.sharedEnabled != playerPhysicsSimulator.sharedEnabled
                                                                                          || !Objects.equals(self.extendedPosition, playerPhysicsSimulator.extendedPosition)
                                                                                       ? "block effects"
                                                                                       : (
                                                                                          self.primaryDistance != playerPhysicsSimulator.primaryDistance
                                                                                             ? "width"
                                                                                             : (
                                                                                                self.resolvedEnabled != playerPhysicsSimulator.resolvedEnabled
                                                                                                   ? "sprint key " + self.resolvedEnabled + " for " + playerPhysicsSimulator.resolvedEnabled
                                                                                                   : (
                                                                                                      !Objects.equals(
                                                                                                            self.createTarget(), playerPhysicsSimulator.createTarget()
                                                                                                         )
                                                                                                         ? "client state "
                                                                                                            + self.createTarget()
                                                                                                            + " for "
                                                                                                            + playerPhysicsSimulator.createTarget()
                                                                                                         : (
                                                                                                            self.secondaryCount == playerPhysicsSimulator.secondaryCount
                                                                                                                  && self.normalizedEnabled == playerPhysicsSimulator.normalizedEnabled
                                                                                                                  && self.boundedEnabled == playerPhysicsSimulator.boundedEnabled
                                                                                                                  && self.compactEnabled == playerPhysicsSimulator.compactEnabled
                                                                                                                  && self.detailedEnabled == playerPhysicsSimulator.detailedEnabled
                                                                                                               ? null
                                                                                                               : "client keys"
                                                                                                         )
                                                                                                   )
                                                                                             )
                                                                                       )
                                                                                 )
                                                                           )
                                                                     )
                                                               )
                                                         )
                                                   )
                                             )
                                       )
                                 )
                           )
                     )
               )
         );
   }

    static void processTargetExtended(PlayerPhysicsSimulator self) {
      self.fallbackPosition = null;
      if (self.count > 0) {
         int count2 = self.count;
         self.count = count2 + -1;
      }

      self.primaryPosition = self.position;
      self.alternatePosition = Vec3.ZERO;
      self.alternateEnabled = false;
      self.blockState = null;
      self.sharedEnabled = self.remoteEnabled;
      self.remoteEnabled = false;
      boolean flag = self.seenSet.contains(FluidTags.WATER);
      self.resetState();
      self.currentEnabled = flag;
      self.processEnabled(self.sourceEnabled);
      self.processTargetPrimary();
      if (self.cachedEnabled) {
         self.processTargetInternal();
      }

      if (self.activeEnabled && self.directEnabled && !self.initialEnabled) {
         self.secondaryPosition = self.secondaryPosition.add(0.0, -0.04F, 0.0);
      }

      if (self.initialEnabled) {
         int idx = (self.extendedEnabled ? 1 : 0) - (self.directEnabled ? 1 : 0);
         if (idx != 0) {
            self.secondaryPosition = self.secondaryPosition.add(0.0, (double)((float)idx * self.compactFactor * 3.0F), 0.0);
         }

         self.processTargetSecondary();
      }

      if (self.cachedEnabled && self.fallbackCount > 0) {
         int fallbackCount2 = self.fallbackCount;
         self.fallbackCount = fallbackCount2 + -1;
      }

      if (self.extendedCount > 0) {
         int extendedCount2 = self.extendedCount;
         self.extendedCount = extendedCount2 + -1;
      }

      double x = self.secondaryPosition.x;
      double y = self.secondaryPosition.y;
      double z = self.secondaryPosition.z;
      if (self.secondaryPosition.horizontalDistanceSqr() < 9.0E-6) {
         x = 0.0;
         z = 0.0;
      }

      if (Math.abs(self.secondaryPosition.y) < 0.003) {
         y = 0.0;
      }

      self.secondaryPosition = new Vec3(x, y, z);
      Vec2 vec2 = new Vec2(self.alternateFactor, self.secondaryFactor);
      Vec2 vec22 = self.isVec(vec2) ? vec2.normalized() : vec2;
      vec22 = self.resolveVec(vec22);
      self.vec = vec22;
      self.fallbackFactor = self.internalEnabled ? self.internalFactor : self.extendedFactor;
      if (self.extendedEnabled && !self.initialEnabled) {
         double value = self.isStateSecondary() ? self.resolveDistance(FluidTags.LAVA) : self.resolveDistance(FluidTags.WATER);
         boolean matched = self.isActiveEnabled() && value > 0.0;
         double value2 = self.resolveDistancePrimary();
         if (!matched || self.enabled && !(value > value2)) {
            if (!self.isStateSecondary() || self.enabled && !(self.resolveDistance(FluidTags.LAVA) > value2)) {
               if ((self.enabled || matched && value <= value2) && self.extendedCount == 0) {
                  self.processTarget();
                  self.extendedCount = 10;
               }
            } else {
               self.registerTarget();
            }
         } else {
            self.registerTarget();
         }
      } else {
         self.extendedCount = 0;
      }

      if (self.hasHolder(MobEffects.SLOW_FALLING) || self.isStateExtended()) {
         self.processTargetSecondary();
      }

      self.processPositionPrimary(new Vec3((double)vec22.x, 0.0, (double)vec22.y));
      self.processTargetAlternate();
      if (self.enabled && self.initialEnabled && !self.player.isSpectator()) {
         self.initialEnabled = false;
      }

      self.processTargetFallback();
      self.targetEnabled = self.directEnabled;
      self.sourceEnabled = self.internalEnabled;
   }

    static void applyPlayer(PlayerPhysicsSimulator self, LocalPlayer player2) {
      self.applyPosition(player2.position());
      self.primaryPosition = player2.oldPosition();
      self.secondaryPosition = player2.getDeltaMovement();
      self.boundingBox = player2.getBoundingBox();
      self.factor = player2.getYRot();
      self.primaryFactor = player2.getXRot();
      self.enabled = player2.onGround();
      self.primaryEnabled = player2.horizontalCollision;
      self.alternatePosition = Vec3.ZERO;
      self.staticEnabled = player2.minorHorizontalCollision;
      self.secondaryEnabled = player2.verticalCollision;
      self.distance = player2.fallDistance;
      PlayerPhysicsSimulator playerPhysicsSimulator = self;
      MobEffectInstance effect = player2.getEffect(MobEffects.LEVITATION);
      int idx;
      if (effect != null) {
         MobEffectInstance mobEffectInstance = effect;
         int index = mobEffectInstance.isInfiniteDuration() ? -1 : RangesKt.coerceAtLeast(mobEffectInstance.getDuration(), 1);
         playerPhysicsSimulator = self;
         idx = index;
      } else {
         idx = 0;
      }

      playerPhysicsSimulator.count = idx;
      self.internalEnabled = player2.isSprinting();
      self.directEnabled = player2.isShiftKeyDown();
      self.extendedEnabled = player2.input.keyPresses.jump();
      self.sourceEnabled = self.internalEnabled;
      self.targetEnabled = self.directEnabled;
      self.finalEnabled = player2.isCrouching();
      self.pose = player2.getPose();
      self.activeEnabled = player2.isInWater();
      self.pendingEnabled = player2.isSwimming();
      self.currentEnabled = player2.isUnderWater();
      self.objectDoubleMap.clear();
      self.objectDoubleMap.put(FluidTags.WATER, player2.getFluidHeight(FluidTags.WATER));
      self.objectDoubleMap.put(FluidTags.LAVA, player2.getFluidHeight(FluidTags.LAVA));
      self.seenSet.clear();
      if (player2.isEyeInFluid(FluidTags.WATER)) {
         self.seenSet.add(FluidTags.WATER);
      }

      if (player2.isEyeInFluid(FluidTags.LAVA)) {
         self.seenSet.add(FluidTags.LAVA);
      }

      self.fallbackFactor = player2.getSpeed();
      AttributeInstance attribute = player2.getAttribute(Attributes.MOVEMENT_SPEED);
      self.extendedFactor = self.resolveFactorAlt(attribute, false);
      self.internalFactor = self.resolveFactorAlt(attribute, true);
      self.directFactor = player2.maxUpStep();
      self.secondaryDistance = player2.getAttributeValue(Attributes.GRAVITY);
      self.alternateDistance = player2.getAttributeValue(Attributes.BOUNCINESS);
      self.cachedFactor = (float)player2.getAttributeValue(Attributes.AIR_DRAG_MODIFIER);
      self.resolvedFactor = (float)player2.getAttributeValue(Attributes.FRICTION_MODIFIER);
      self.checkedFactor = (float)player2.getAttributeValue(Attributes.JUMP_STRENGTH);
      self.filteredFactor = (float)player2.getAttributeValue(Attributes.SNEAKING_SPEED);
      self.normalizedFactor = (float)player2.getAttributeValue(Attributes.MOVEMENT_EFFICIENCY);
      self.boundedFactor = player2.isUsingItem() && !player2.isPassenger()
         ? ((UseEffects)player2.getUseItem().getOrDefault(DataComponents.USE_EFFECTS, UseEffects.DEFAULT)).speedMultiplier()
         : 1.0F;
      self.nextEnabled = player2.shouldDiscardFriction();
      self.previousEnabled = player2.isNoGravity();
      self.initialEnabled = player2.getAbilities().flying;
      self.compactFactor = player2.getAbilities().getFlyingSpeed();
      self.remoteEnabled = player2.isInPowderSnow;
      self.sharedEnabled = player2.wasInPowderSnow;
      MixinEntity mixinEntity = (MixinEntity)player2;
      self.extendedPosition = mixinEntity.nebulaClient$getStuckSpeedMultiplier();
      self.extendedCount = ((LivingEntityHealthAccessor)player2).nebulaClient$getNoJumpDelay();
      self.customEnabled = player2.isFallFlying();
      self.detailedFactor = (float)player2.getAttributeValue(Attributes.WATER_MOVEMENT_EFFICIENCY);
      self.dynamicEnabled = player2.noPhysics;
      self.blockPos = (BlockPos)mixinEntity.nebulaClient$getMainSupportingBlockPos().orElse(null);
      self.localEnabled = mixinEntity.nebulaClient$getOnGroundNoBlocks();
      ClientInput input = player2.input;
      self.secondaryFactor = input.getMoveVector().y;
      self.fallbackEnabled = input.keyPresses.backward();
      self.alternateFactor = input.getMoveVector().x;
      self.resolvedEnabled = input.keyPresses.sprint();
      self.checkedEnabled = input.hasForwardImpulse();
      self.filteredEnabled = input.keyPresses.jump();
      MixinLocalPlayer mixinLocalPlayer = (MixinLocalPlayer)player2;
      self.primaryCount = mixinLocalPlayer.nebulaClient$getSprintTriggerTime();
      self.alternateCount = mixinLocalPlayer.nebulaClient$getAutoJumpTime();
      self.compactEnabled = player2.isAutoJumpEnabled();
      self.secondaryCount = ((Number)Minecraft.getInstance().options.sprintWindow().get()).intValue();
      self.normalizedEnabled = !player2.isMobilityRestricted() && (player2.getFoodData().hasEnoughFood() || player2.getAbilities().mayfly);
      self.boundedEnabled = player2.isUsingItem() && !((UseEffects)player2.getUseItem().getOrDefault(DataComponents.USE_EFFECTS, UseEffects.DEFAULT)).canSprint();
      self.detailedEnabled = player2.getAbilities().mayfly;
      self.fallbackCount = ((MixinPlayer)player2).nebulaClient$getJumpTriggerTime();
   }

    static void processFactor(PlayerPhysicsSimulator self, float floatVal, float floatVal2) {
      if (self.compactEnabled && self.alternateCount <= 0 && self.enabled && !self.directEnabled && !self.player.isPassenger()) {
         Vec2 vec2 = self.resolveVec();
         if (!(vec2.lengthSquared() <= 0.0F) && !(self.resolveFactor() < 1.0F)) {
            Vec3 position2 = self.position;
            Vec3 vec3 = position2.add((double)floatVal, 0.0, (double)floatVal2);
            Vec3 vec4 = new Vec3((double)floatVal, 0.0, (double)floatVal2);
            float fallbackFactor2 = self.fallbackFactor;
            float amount = (float)vec4.lengthSqr();
            if (amount <= 0.001F) {
               float amount2 = fallbackFactor2 * vec2.x;
               float amount3 = fallbackFactor2 * vec2.y;
               float amount4 = Mth.sin((double)(self.factor * PlayerPhysicsSimulator.SprintSnapshot.getRATIO()));
               float amount5 = Mth.cos((double)(self.factor * PlayerPhysicsSimulator.SprintSnapshot.getRATIO()));
               vec4 = new Vec3((double)(amount2 * amount5 - amount3 * amount4), vec4.y, (double)(amount3 * amount5 + amount2 * amount4));
               amount = (float)vec4.lengthSqr();
               if (amount <= 0.001F) {
                  return;
               }
            }

            float amount6 = Mth.invSqrt(amount);
            Vec3 vec5 = vec4.scale((double)amount6);
            Vec3 vec6 = self.resolvePosition();
            if (!((float)(vec6.x * vec5.x + vec6.z * vec5.z) < -0.15F)) {
               CollisionContext collisionContext = CollisionContext.of(self.player);
               BlockPos pos = BlockPos.containing(self.position.x, self.boundingBox.maxY, self.position.z);
               if (!PlayerPhysicsSimulator.isPlayerPhysicsSimulator(self, collisionContext, pos)) {
                  pos = pos.above();
                  if (!PlayerPhysicsSimulator.isPlayerPhysicsSimulator(self, collisionContext, pos)) {
                     float amount7 = 0.0F;
                     amount7 = 1.2F;
                     MobEffectInstance mobEffectInstance = self.resolveMobEffectInstance(MobEffects.JUMP_BOOST);
                     if (mobEffectInstance != null) {
                        MobEffectInstance mobEffectInstance2 = mobEffectInstance;
                        amount7 += (float)(mobEffectInstance2.getAmplifier() + 1) * 0.75F;
                     }

                     float amount8 = Math.max(fallbackFactor2 * 7.0F, 1.0F / amount6);
                     EntityDimensions dimensions = self.player.getDimensions(self.pose);
                     float amount9 = dimensions.width();
                     float amount10 = dimensions.height();
                     Vec3 vec7 = vec3.add(vec5.scale((double)amount8));
                     AABB bounds = new AABB(position2, vec7.add(0.0, (double)amount10, 0.0)).inflate((double)amount9, 0.0, (double)amount9);
                     Vec3 vec8 = position2.add(0.0, 0.51F, 0.0);
                     Vec3 vec9 = vec7.add(0.0, 0.51F, 0.0);
                     Vec3 vec10 = vec5.cross(new Vec3(0.0, 1.0, 0.0)).scale((double)(amount9 * 0.5F));
                     Vec3 vec11 = vec8.subtract(vec10);
                     Vec3 vec12 = vec9.subtract(vec10);
                     Vec3 vec13 = vec8.add(vec10);
                     Vec3 vec14 = vec9.add(vec10);
                     float MIN_VALUE = Float.MIN_VALUE;

                     label114:
                     for (VoxelShape getCollision : self.worldLevel.getCollisions(self.player, bounds)) {
                        for (AABB toAabb : getCollision.toAabbs()) {
                           if (toAabb.intersects(vec11, vec12) || toAabb.intersects(vec13, vec14)) {
                              MIN_VALUE = (float)toAabb.maxY;
                              BlockPos pos2 = BlockPos.containing(toAabb.getCenter());

                              for (int i = 1; (float)i < amount7; i++) {
                                 BlockPos pos3 = pos2.above(i);
                                 VoxelShape collisionShape = self.worldLevel.getBlockState(pos3).getCollisionShape(self.worldLevel, pos3, collisionContext);
                                 if (!collisionShape.isEmpty()) {
                                    MIN_VALUE = (float)collisionShape.max(Axis.Y) + (float)pos3.getY();
                                    if ((double)MIN_VALUE - self.position.y > (double)amount7) {
                                       return;
                                    }
                                 }

                                 if (i > 1) {
                                    pos = pos.above();
                                    if (PlayerPhysicsSimulator.isPlayerPhysicsSimulator(self, collisionContext, pos)) {
                                       return;
                                    }
                                 }
                              }
                              break label114;
                           }
                        }
                     }

                     if (MIN_VALUE != Float.MIN_VALUE) {
                        float amount11 = (float)((double)MIN_VALUE - self.position.y);
                        if (amount11 > 0.5F && amount11 <= amount7) {
                           self.alternateCount = 1;
                        }
                     }
                  }
               }
            }
         }
      }
   }
}
