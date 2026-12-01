package zip.nebula.client.util.rotation.core;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.math.MathKt;
import kotlin.random.Random;
import kotlin.ranges.IntProgression;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.Serializable;
import kotlinx.serialization.UnknownFieldException;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeDecoder;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.internal.FloatSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import zip.nebula.client.mixins.world.MixinLocalPlayer;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.pathfinding.grid.LoadedChunkBlockGetter;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import zip.nebula.client.util.rotation.human.MouseGcdGrid;
@Serializable
public final class Rotation {
   public static final Rotation.Companion COMPANION;
   public final float yaw;
   public final float pitch;
   public static final int COMPOSE_STABILITY = 0;
   public static final Rotation INSTANCE;
   public static final Rotation rotation;
   public static final Rotation secondaryRotation;
   public static final List items;
   public static int count;

   public static final List getItems() {
      return items;
   }

   public static void setCount(int idx) {
      count = idx;
   }

   public final Rotation getRotation() {
      return copyWithDefaults(this, 0.0F, RangesKt.coerceIn(this.pitch, -90.0F, 90.0F), 1, null);
   }

   public final Rotation getRotationSecondary() {
      return copyWithDefaults(this, COMPANION.resolveFactorAlt(this.yaw), 0.0F, 2, null);
   }

   public final Rotation resolveRotation(Rotation rotation2) {
      return this.resolveRotationAlt(rotation2);
   }

   public static final Rotation getINSTANCE() {
      return INSTANCE;
   }

   public final float getYaw() {
      return this.yaw;
   }

   public final float getPitch() {
      return this.pitch;
   }

   public final Rotation getRotationAlt() {
      Rotation rotationSecondary = COMPANION.getRotationSecondary();
      if (!this.isRotationReady()) {
         return rotationSecondary.isRotationReady() ? rotationSecondary.getRotation() : INSTANCE;
      } else {
         MouseGcdGrid mouseGcdGrid = MouseGcdGrid.COMPANION.forRotation(rotationSecondary);
         if (mouseGcdGrid == null) {
            return this.getRotation();
         } else {
            MouseGcdGrid mouseGcdGrid2 = mouseGcdGrid;
            return mouseGcdGrid2.snapRotation(this);
         }
      }
   }

   public final float computeDistance(Rotation rotation2) {
      Rotation rotation3 = this.resolveRotationSecondary(rotation2);
      return (float)Math.hypot((double)rotation3.yaw, (double)rotation3.pitch);
   }

   public final Rotation resolveRotationSecondary(Rotation rotation2) {
      float amount = COMPANION.resolveFactorAlt(rotation2.yaw) - COMPANION.resolveFactorAlt(this.yaw);
      if (amount <= -180.0F) {
         amount += 360.0F;
      } else if (amount > 180.0F) {
         amount -= 360.0F;
      }

      return new Rotation(amount, rotation2.pitch - this.pitch);
   }

   @JvmStatic
   public static final void writeSelf(Rotation rotation2, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      compositeEncoder.encodeFloatElement(serialDescriptor, 0, rotation2.yaw);
      compositeEncoder.encodeFloatElement(serialDescriptor, 1, rotation2.pitch);
   }

   public static int getCount() {
      return count;
   }

   public static Rotation copyWithDefaults(Rotation rotation2, float floatVal, float floatVal2, int idx, Object obj) {
      if ((idx & 1) != 0) {
         floatVal = rotation2.yaw;
      }

      if ((idx & 2) != 0) {
         floatVal2 = rotation2.pitch;
      }

      return rotation2.copy2(floatVal, floatVal2);
   }

   public final Rotation copy(float floatVal, float floatVal2) {
      return new Rotation(this.yaw + floatVal, this.pitch + floatVal2);
   }


   public final boolean isRotationReady() {
      return Math.abs(this.yaw) <= Float.MAX_VALUE && Math.abs(this.pitch) <= Float.MAX_VALUE;
   }

   public final Rotation resolveRotationAlt(Rotation rotation2) {
      return this.copy(rotation2.yaw, rotation2.pitch);
   }

   public final Rotation copy2(float floatVal, float floatVal2) {
      return new Rotation(floatVal, floatVal2);
   }

   public final Rotation resolveRotation(Rotation rotation2, float floatVal) {
      return new Rotation(this.yaw + (rotation2.yaw - this.yaw) * floatVal, this.pitch + (rotation2.pitch - this.pitch) * floatVal);
   }

   public Rotation(int idx, float yaw2, float pitch2, SerializationConstructorMarker serializationMarker) {
      if (3 != (3 & idx)) {
         PluginExceptionsKt.throwMissingFieldException(idx, 3, Rotation.Serializer.INSTANCE.getDescriptor());
      }

      super();
      this.yaw = yaw2;
      this.pitch = pitch2;
   }

   public Rotation(float yaw2, float pitch2) {
      super();
      this.yaw = yaw2;
      this.pitch = pitch2;
   }

   public Rotation(double doubleVal, double doubleVal2) {
      this((float)doubleVal, (float)doubleVal2);
   }

   static {
      if (getCount() == 0) {
         setCount(5);
      }

      COMPANION = new Rotation.Companion(null);
      INSTANCE = new Rotation(0.0F, 0.0F);
      rotation = new Rotation(0.0F, -90.0F);
      secondaryRotation = new Rotation(0.0F, 90.0F);
      Vec3[] vecs = new Vec3[]{
         new Vec3(0.5, 0.5, 0.5),
         new Vec3(0.3, 0.5, 0.3),
         new Vec3(0.7, 0.5, 0.7),
         new Vec3(0.3, 0.5, 0.7),
         new Vec3(0.7, 0.5, 0.3),
         new Vec3(0.5, 0.5, 0.3),
         new Vec3(0.5, 0.5, 0.7),
         new Vec3(0.3, 0.5, 0.5),
         new Vec3(0.7, 0.5, 0.5),
         new Vec3(0.1, 0.5, 0.1),
         new Vec3(0.9, 0.5, 0.9),
         new Vec3(0.1, 0.5, 0.9),
         new Vec3(0.9, 0.5, 0.1),
         new Vec3(0.5, 0.1, 0.5),
         new Vec3(0.3, 0.1, 0.3),
         new Vec3(0.7, 0.1, 0.7),
         new Vec3(0.3, 0.1, 0.7),
         new Vec3(0.7, 0.1, 0.3),
         new Vec3(0.1, 0.1, 0.1),
         new Vec3(0.9, 0.1, 0.9),
         new Vec3(0.1, 0.1, 0.9),
         new Vec3(0.9, 0.1, 0.1),
         new Vec3(0.5, 0.9, 0.5),
         new Vec3(0.3, 0.9, 0.3),
         new Vec3(0.7, 0.9, 0.7),
         new Vec3(0.3, 0.9, 0.7),
         new Vec3(0.7, 0.9, 0.3),
         new Vec3(0.1, 0.9, 0.1),
         new Vec3(0.9, 0.9, 0.9),
         new Vec3(0.1, 0.9, 0.9),
         new Vec3(0.9, 0.9, 0.1)
      };
      items = CollectionsKt.listOf(vecs);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof Rotation)) {
         return false;
      } else {
         Rotation rotation2 = (Rotation)other;
         return !(Float.compare(this.yaw, rotation2.yaw) != 0) && (Float.compare(this.pitch, rotation2.pitch) == 0);
      }
   }

   @Override
   public String toString() {
      return "Rotation(yaw=" + this.yaw + ", pitch=" + this.pitch + ")";
   }

   @Override
   public int hashCode() {
      int idx = Float.hashCode(this.yaw);
      return idx * 31 + Float.hashCode(this.pitch);
   }

   public final Vec3 getPosition() {
      float amount = this.pitch * (float) (Math.PI / 180.0);
      float amount2 = -this.yaw * (float) (Math.PI / 180.0);
      float amount3 = Mth.cos((double)amount2);
      float amount4 = Mth.sin((double)amount2);
      float amount5 = Mth.cos((double)amount);
      float amount6 = Mth.sin((double)amount);
      return new Vec3((double)(amount4 * amount5), (double)(-amount6), (double)(amount3 * amount5));
   }

   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public static final class Serializer implements GeneratedSerializer {
      public static final Rotation.Serializer INSTANCE = new Rotation.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final void serializeTyped(Encoder encoder, Rotation rotation2) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         Rotation.writeSelf(rotation2, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      public final Rotation deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         float amount = 0.0F;
         float amount2 = 0.0F;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         if (compositeDecoder.decodeSequentially()) {
            amount = compositeDecoder.decodeFloatElement(serialDescriptor, 0);
            idx |= 1;
            amount2 = compositeDecoder.decodeFloatElement(serialDescriptor, 1);
            idx |= 2;
         } else {
            while (flag) {
               int index = compositeDecoder.decodeElementIndex(serialDescriptor);
               switch (index) {
                  case -1:
                     flag = false;
                     break;
                  case 0:
                     amount = compositeDecoder.decodeFloatElement(serialDescriptor, 0);
                     idx |= 1;
                     break;
                  case 1:
                     amount2 = compositeDecoder.decodeFloatElement(serialDescriptor, 1);
                     idx |= 2;
                     break;
                  default:
                     throw new UnknownFieldException(index);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new Rotation(idx, amount, amount2, null);
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return DESCRIPTOR;
      }

      @Override
      public final KSerializer[] childSerializers() {
         return new KSerializer[]{FloatSerializer.INSTANCE, FloatSerializer.INSTANCE};
      }


      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serializeTyped(encoder, (Rotation)obj);
      }

      @Override
      public Object deserialize(Decoder decoder) {
         return this.deserializeTyped(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
            "zip.nebula.client.util.rotation.Rotation", INSTANCE, 2
         );
         pluginGeneratedSerialDescriptor.addElement("yaw", false);
         pluginGeneratedSerialDescriptor.addElement("pitch", false);
         DESCRIPTOR = pluginGeneratedSerialDescriptor;
      }
   }

   public static final class Companion {

      public final Rotation resolveRotation(BlockPos pos, Vec3 vec, float floatVal) {
         MouseGcdGrid mouseGcdGrid = MouseGcdGrid.Companion.forRotationDefault(MouseGcdGrid.COMPANION, null, 1, null);
         Rotation rotation2 = resolveRotationAlt(mouseGcdGrid, this.resolveRotationSecondary(WorldUtils.topCenterOf(pos).add(0.0, -0.05, 0.0), vec));
         if (RaycastUtil.INSTANCE.canEtherwarpToBlock(rotation2, pos, vec, floatVal)) {
            return rotation2;
         } else {
            Vec3 vec2 = WorldUtils.centerOf(pos);
            double value = vec2.y - vec.y;
            if (value > 0.5) {
               double value2 = vec.x - (double)pos.getX();
               double value3 = vec.z - (double)pos.getZ();
               IntProgression intProgression = value2 < 0.5 ? new IntRange(1, 9) : RangesKt.downTo(9, 1);
               IntProgression intProgression2 = value3 < 0.5 ? new IntRange(1, 9) : RangesKt.downTo(9, 1);
               int first = intProgression.getFirst();
               int last = intProgression.getLast();
               int step = intProgression.getStep();
               if (step > 0 && first <= last || step < 0 && last <= first) {
                  while (true) {
                     int first2 = intProgression2.getFirst();
                     int last2 = intProgression2.getLast();
                     int step2 = intProgression2.getStep();
                     if (step2 > 0 && first2 <= last2 || step2 < 0 && last2 <= first2) {
                        while (true) {
                           Vec3 vec3 = new Vec3((double)pos.getX() + (double)first * 0.1, (double)pos.getY(), (double)pos.getZ() + (double)first2 * 0.1);
                           Rotation rotation3 = resolveRotationAlt(mouseGcdGrid, this.resolveRotationSecondary(vec3, vec));
                           if (RaycastUtil.INSTANCE.canEtherwarpToBlock(rotation3, pos, vec, floatVal)) {
                              return rotation3;
                           }

                           if (first2 == last2) {
                              break;
                           }

                           first2 += step2;
                        }
                     }

                     if (first == last) {
                        break;
                     }

                     first += step;
                  }
               }
            }

            double[] doubleVals = new double[]{0.1, 0.5, 0.95};
            double[] doubleVals2 = doubleVals;

            for (int i = 1; i < 10; i++) {
               for (int j = 1; j < 10; j++) {
                  int idx = 0;

                  for (int k = doubleVals2.length; idx < k; idx++) {
                     double value4 = doubleVals2[idx];
                     Vec3 vec4 = new Vec3((double)pos.getX() + (double)i * 0.1, (double)pos.getY() + value4, (double)pos.getZ() + (double)j * 0.1);
                     Rotation rotation4 = resolveRotationAlt(mouseGcdGrid, this.resolveRotationSecondary(vec4, vec));
                     if (RaycastUtil.INSTANCE.canEtherwarpToBlock(rotation4, pos, vec, floatVal)) {
                        return rotation4;
                     }
                  }
               }
            }

            return null;
         }
      }

      public static Rotation applyWithDefaults(
         Rotation.Companion companion, BlockPos pos, Vec3 vec, float floatVal, int idx, Object obj
      ) {
         if ((idx & 2) != 0) {
            vec = MobHeadTextureUtil.resolveVecForPlayerAlt(MinecraftAccessor.getPlayer());
         }

         if ((idx & 4) != 0) {
            floatVal = 0.04F;
         }

         return companion.resolveRotation(pos, vec, floatVal);
      }

      public final List resolveItems(BlockPos pos, AABB bounds) {
         List listBuilder = CollectionsKt.createListBuilder(Rotation.getItems().size() + 1);
         List list = listBuilder;
         listBuilder.add(Rotation.COMPANION.resolvePosition(pos, bounds));
         Iterable items2 = Rotation.getItems();

         for (Object item : items2) {
            Vec3 vec = (Vec3)item;
            list.add(
               new Vec3(
                  (double)pos.getX() + bounds.minX + vec.x * bounds.getXsize(),
                  (double)pos.getY() + bounds.minY + vec.y * bounds.getYsize(),
                  (double)pos.getZ() + bounds.minZ + vec.z * bounds.getZsize()
               )
            );
         }

         return CollectionsKt.build(listBuilder);
      }

      public final Rotation resolveRotation(Vec3 vec, Vec3 vec2) {
         Rotation rotation2 = this.resolveRotationSecondary(vec, vec2);
         return Rotation.copyWithDefaults(
            rotation2,
            MinecraftAccessor.getPlayer().getYRot() + this.resolveFactorAlt(rotation2.getYaw() - MinecraftAccessor.getPlayer().getYRot()),
            0.0F,
            2,
            null
         );
      }


      public final Rotation getRotation() {
         return Rotation.getINSTANCE();
      }

      public static Rotation applyWithDefaults(
         Rotation.Companion companion,
         BlockPos pos,
         double doubleVal,
         Vec3 vec,
         boolean flag,
         boolean flag2,
         boolean flag3,
         boolean flag4,
         boolean flag5,
         boolean flag6,
         boolean flag7,
         Function2 block,
         int idx,
         Object obj
      ) {
         if ((idx & 4) != 0) {
            vec = MinecraftAccessor.getPlayer().getEyePosition();
         }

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
            flag4 = true;
         }

         if ((idx & 128) != 0) {
            flag5 = false;
         }

         if ((idx & 256) != 0) {
            flag6 = false;
         }

         if ((idx & 512) != 0) {
            flag7 = false;
         }

         if ((idx & 1024) != 0) {
            block = null;
         }

         return companion.resolveRotation(pos, doubleVal, vec, flag, flag2, flag3, flag4, flag5, flag6, flag7, block);
      }

      public final Rotation getRotationSecondary() {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            Rotation rotation2 = this.resolveRotationAlt(player);
            if (rotation2 != null) {
               return rotation2;
            }
         }

         return this.getRotation();
      }

      public final float resolveFactor(float floatVal) {
         return (floatVal % (float)360 + (float)360) % (float)360;
      }

      private Vec3 resolvePosition(BlockPos pos, AABB bounds) {
         return new Vec3(
            (double)pos.getX() + bounds.minX + resolveAmount() * bounds.getXsize(),
            (double)pos.getY() + bounds.minY + resolveAmount() * bounds.getYsize(),
            (double)pos.getZ() + bounds.minZ + resolveAmount() * bounds.getZsize()
         );
      }

      public final Rotation resolveRotation(LocalPlayer player) {
         return new Rotation(((MixinLocalPlayer)player).getYRotLast(), ((MixinLocalPlayer)player).getXRotLast());
      }

      public final MouseGcdGrid.GridSampleResult resolveStateTokens(BlockPos pos, Vec3 vec, float floatVal) {
         MouseGcdGrid mouseGcdGrid = MouseGcdGrid.Companion.forRotationDefault(MouseGcdGrid.COMPANION, null, 1, null);
         return mouseGcdGrid != null ? mouseGcdGrid.sampleInteriorWithMargin(new AABB(pos), vec, ((kotlin.jvm.functions.Function1) rotation -> Rotation.Companion.matchesBlockPos(pos, vec, floatVal, (Rotation) rotation))) : null;
      }

      public final float resolveFactorSecondary(float floatVal) {
         float amount = this.resolveFactorAlt(floatVal);
         Float[] floatVals = new Float[]{0.0F, 90.0F, null, null, null};
         floatVals[2] = -90.0F;
         floatVals[3] = 180.0F;
         floatVals[4] = -180.0F;
         List list = CollectionsKt.listOf(floatVals);
         Iterable iterable = list;
         Iterator it = iterable.iterator();
         Object obj;
         if (!it.hasNext()) {
            obj = null;
         } else {
            Object item = it.next();
            if (!it.hasNext()) {
               obj = item;
            } else {
               float amount2 = ((Number)item).floatValue();
               amount2 = Math.abs(amount2 - amount);

               do {
                  Object item2 = it.next();
                  float amount3 = ((Number)item2).floatValue();
                  amount3 = Math.abs(amount3 - amount);
                  if (Float.compare(amount2, amount3) > 0) {
                     item = item2;
                     amount2 = amount3;
                  }
               } while (it.hasNext());

               obj = item;
            }
         }

         return (Float)obj != null ? (Float)obj : 0.0F;
      }

      private static final boolean matchesBlockPos(
         BlockPos pos, BlockGetter blockGetter, Function2 block, boolean flag, CollisionContext collisionContext, Direction direction
      ) {
         BlockPos pos2 = pos.relative(direction);
         BlockState blockState = blockGetter.getBlockState(pos2);
         if (block != null && !(Boolean)block.invoke(pos2, blockState)) {
            return false;
         } else {
            VoxelShape voxelShape = flag ? blockState.getCollisionShape(blockGetter, pos2, collisionContext) : blockState.getShape(blockGetter, pos2, collisionContext);
            return Block.isShapeFullBlock(voxelShape);
         }
      }

      private static final Rotation resolveRotationAlt(MouseGcdGrid mouseGcdGrid, Rotation rotation2) {
         if (mouseGcdGrid != null) {
            Rotation rotation3 = mouseGcdGrid.snapRotation(rotation2);
            if (rotation3 != null) {
               return rotation3;
            }
         }

         return rotation2;
      }

      public final Rotation resolveRotation(
         BlockPos pos,
         double doubleVal,
         Vec3 vec,
         boolean flag,
         boolean flag2,
         boolean flag3,
         boolean flag4,
         boolean flag5,
         boolean flag6,
         boolean flag7,
         Function2 block
      ) {
         BlockGetter blockGetter = flag5 ? new LoadedChunkBlockGetter(MinecraftAccessor.getLevel()) : MinecraftAccessor.getLevel();
         VoxelShape shape = blockGetter.getBlockState(pos).getShape(blockGetter, pos);
         if (shape.isEmpty()) {
            return null;
         } else {
            AABB bounds = shape.bounds();
            if (bounds.move(pos).distanceToSqr(vec) > doubleVal * doubleVal) {
               return null;
            } else if (this.matchesBlockGetter(blockGetter, pos, vec, flag2, block)) {
               return null;
            } else {
               Function1 callback = rotation -> Rotation.Companion.canHandlePosition(vec, doubleVal, flag2, flag3, flag7, flag5, block, pos, flag4, (Rotation) rotation);
               if (flag6) {
                  MouseGcdGrid mouseGcdGrid = MouseGcdGrid.Companion.forRotationDefault(MouseGcdGrid.COMPANION, null, 1, null);
                  if (mouseGcdGrid != null) {
                     Rotation rotation2 = mouseGcdGrid.sampleInteriorRotation(bounds.move(pos), vec, callback);
                     if (rotation2 != null) {
                        return rotation2;
                     }
                  }
               }

               Vec3 vec2 = vec;
               Rotation rotationSecondary = this.getRotationSecondary();
               List list;
               if (flag) {
                  Iterable iterable = this.resolveItems(pos, bounds);
                  list = CollectionsKt.sortedWith(iterable, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
            Vec3 cmpVec = (Vec3)_cmpA1;
            Comparable cmpComparable = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, cmpVec, null, 2, null).computeDistance((rotationSecondary));
            cmpVec = (Vec3)_cmpB1;
            Comparable cmpComparable2 = cmpComparable;
            return ComparisonsKt.compareValues(
               cmpComparable2, Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, cmpVec, null, 2, null).computeDistance((rotationSecondary))
            );
         }));
               } else {
                  list = this.resolveItems(pos, bounds);
               }

               List list2 = list;
               MouseGcdGrid mouseGcdGrid2 = MouseGcdGrid.COMPANION.forRotation(rotationSecondary);
               Rotation rotation3;
               if (mouseGcdGrid2 == null) {
                  for (Vec3 vec3 : ((Iterable<Vec3>)(list2))) {
                     Rotation rotation4 = Rotation.COMPANION.resolveRotationSecondary(vec3, vec2);
                     Rotation rotation5 = ((Boolean)(callback.invoke(rotation4))).booleanValue() ? rotation4 : null;
                     if (rotation5 != null) {
                        return rotation5;
                     }
                  }

                  rotation3 = null;
               } else {
                  MouseGcdGrid mouseGcdGrid3 = mouseGcdGrid2;
                  HashSet set = new HashSet();
                  Iterator it = list2.iterator();

                  while (true) {
                     if (!it.hasNext()) {
                        rotation3 = MouseGcdGrid.searchBoxGridDefault(
                           mouseGcdGrid3, bounds.move(pos), vec2, flag ? rotationSecondary : null, set, 0, new Rotation.Companion.ActionCallback(callback), 16, null
                        );
                        break;
                     }

                     Vec3 vec4 = (Vec3)it.next();
                     Rotation rotation6 = this.resolveRotationSecondary(vec4, vec2);
                     int idx = MathKt.roundToInt(mouseGcdGrid3.yawToStep(rotation6.getYaw()));
                     int index = MathKt.roundToInt(mouseGcdGrid3.pitchToStep(rotation6.getPitch()));
                     if (set.add(MouseGcdGrid.COMPANION.packStep(idx, index))) {
                        Rotation rotation7 = mouseGcdGrid3.rotationAtStep(idx, index);
                        if ((Boolean)callback.invoke(rotation7)) {
                           rotation3 = rotation7;
                           break;
                        }
                     }
                  }
               }

               return rotation3;
            }
         }
      }

      public static final boolean matchesBlockPos(BlockPos pos, Vec3 vec, float floatVal, Rotation rotation2) {
         return RaycastUtil.INSTANCE.canEtherwarpToBlock(rotation2, pos, vec, floatVal);
      }

      public static Rotation invokeWithDefaults(Rotation.Companion companion, Vec3 vec, Vec3 vec2, int idx, Object obj) {
         if ((idx & 2) != 0) {
            vec2 = MinecraftAccessor.getPlayer().getEyePosition();
         }

         return companion.resolveRotation(vec, vec2);
      }

      public static MouseGcdGrid.GridSampleResult applyWithDefaultsSecondary(
         Rotation.Companion companion, BlockPos pos, Vec3 vec, float floatVal, int idx, Object obj
      ) {
         if ((idx & 2) != 0) {
            vec = MobHeadTextureUtil.resolveVecForPlayerAlt(MinecraftAccessor.getPlayer());
         }

         if ((idx & 4) != 0) {
            floatVal = 0.04F;
         }

         return companion.resolveStateTokens(pos, vec, floatVal);
      }

      public final Rotation getRotationAlt() {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            Rotation rotation2 = this.resolveRotation(player);
            if (rotation2 != null) {
               return rotation2;
            }
         }

         return this.getRotation();
      }


      public static Rotation invokeWithDefaultsSecondary(Rotation.Companion companion, Vec3 vec, Vec3 vec2, int idx, Object obj) {
         if ((idx & 2) != 0) {
            vec2 = MinecraftAccessor.getPlayer().getEyePosition();
         }

         return companion.resolveRotationSecondary(vec, vec2);
      }

      public static Rotation invokeWithDefaults(
         Rotation.Companion companion, BlockPos pos, List list, float floatVal, int idx, Object obj
      ) {
         if ((idx & 4) != 0) {
            floatVal = 0.04F;
         }

         return companion.resolveRotationAlt(pos, list, floatVal);
      }

      public final Rotation resolveRotation(BlockPos pos, Vec3 vec, boolean flag, double doubleVal, float floatVal) {
         AABB bounds = new AABB(0.0 + doubleVal, 0.0 + doubleVal, 0.0 + doubleVal, 1.0 - doubleVal, 1.0 - doubleVal, 1.0 - doubleVal);
         Vec3 vec2 = vec;
         Rotation rotationSecondary = this.getRotationSecondary();
         List list;
         if (flag) {
            Iterable iterable = this.resolveItems(pos, bounds);
            list = CollectionsKt.sortedWith(iterable, ((java.util.Comparator) (_cmpA2, _cmpB2) -> {
            Vec3 cmpVec = (Vec3)_cmpA2;
            Comparable cmpComparable = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, cmpVec, null, 2, null).computeDistance((rotationSecondary));
            cmpVec = (Vec3)_cmpB2;
            Comparable cmpComparable2 = cmpComparable;
            return ComparisonsKt.compareValues(
               cmpComparable2, Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, cmpVec, null, 2, null).computeDistance((rotationSecondary))
            );
         }));
         } else {
            list = this.resolveItems(pos, bounds);
         }

         List list2 = list;
         MouseGcdGrid mouseGcdGrid = MouseGcdGrid.COMPANION.forRotation(rotationSecondary);
         Rotation rotation2;
         if (mouseGcdGrid == null) {
            for (Vec3 vec3 : ((Iterable<Vec3>)(list2))) {
               Rotation rotation3 = Rotation.COMPANION.resolveRotationSecondary(vec3, vec2);
               Rotation rotation4 = RaycastUtil.INSTANCE.canEtherwarpToBlock(rotation3, pos, vec, floatVal) ? rotation3 : null;
               if (rotation4 != null) {
                  return rotation4;
               }
            }

            rotation2 = null;
         } else {
            MouseGcdGrid mouseGcdGrid2 = mouseGcdGrid;
            HashSet set = new HashSet();
            Iterator it = list2.iterator();

            while (true) {
               if (!it.hasNext()) {
                  rotation2 = MouseGcdGrid.searchBoxGridDefault(
                     mouseGcdGrid2, bounds.move(pos), vec2, flag ? rotationSecondary : null, set, 0, new Rotation.Companion.AltActionCallback(pos, vec, floatVal), 16, null
                  );
                  break;
               }

               Vec3 vec4 = (Vec3)it.next();
               Rotation rotation5 = this.resolveRotationSecondary(vec4, vec2);
               int idx = MathKt.roundToInt(mouseGcdGrid2.yawToStep(rotation5.getYaw()));
               int index = MathKt.roundToInt(mouseGcdGrid2.pitchToStep(rotation5.getPitch()));
               if (set.add(MouseGcdGrid.COMPANION.packStep(idx, index))) {
                  Rotation rotation6 = mouseGcdGrid2.rotationAtStep(idx, index);
                  if (RaycastUtil.INSTANCE.canEtherwarpToBlock(rotation6, pos, vec, floatVal)) {
                     rotation2 = rotation6;
                     break;
                  }
               }
            }
         }

         return rotation2;
      }

      private boolean matchesBlockGetter(BlockGetter blockGetter, BlockPos pos, Vec3 vec, boolean flag, Function2 block) {
         CollisionContext collisionContext = CollisionContext.of(MinecraftAccessor.getPlayer());
         int idx = 0;

         for (Axis axis : ((Iterable<Direction.Axis>)(Rotation.Companion.Entry.enumEntries))) {
            double value = axis.choose(vec.x, vec.y, vec.z);
            double value2 = (double)axis.choose(pos.getX(), pos.getY(), pos.getZ());
            Direction direction;
            if (value < value2) {
               direction = Direction.fromAxisAndDirection(axis, AxisDirection.NEGATIVE);
            } else {
               if (!(value > value2 + 1.0)) {
                  continue;
               }

               direction = Direction.fromAxisAndDirection(axis, AxisDirection.POSITIVE);
            }

            Direction direction2 = direction;
            if (!matchesBlockPos(pos, blockGetter, block, flag, collisionContext, direction2)) {
               return false;
            }

            idx++;
         }

         return idx > 0;
      }

      public static Rotation applyWithDefaults(
         Rotation.Companion companion, BlockPos pos, Vec3 vec, boolean flag, double doubleVal, float floatVal, int idx, Object obj
      ) {
         if ((idx & 2) != 0) {
            vec = MobHeadTextureUtil.resolveVecForPlayerAlt(MinecraftAccessor.getPlayer());
         }

         if ((idx & 4) != 0) {
            flag = false;
         }

         if ((idx & 8) != 0) {
            doubleVal = 0.0;
         }

         if ((idx & 16) != 0) {
            floatVal = 0.04F;
         }

         return companion.resolveRotation(pos, vec, flag, doubleVal, floatVal);
      }

      private static final double resolveAmount() {
         return 0.5 + Random.Default.nextDouble(0.0, 0.6) - 0.3;
      }

      public final Rotation resolveRotationSecondary(Vec3 vec, Vec3 vec2) {
         double value = vec.x - vec2.x;
         double value2 = vec.y - vec2.y;
         double value3 = vec.z - vec2.z;
         float amount = (float)(Math.atan2(value3, value) * 180.0 / Math.PI) - 90.0F;
         double value4 = Math.sqrt(value * value + value3 * value3);
         float amount2 = (float)(-(Math.atan2(value2, value4) * 180.0 / Math.PI));
         return new Rotation(this.resolveFactorAlt(amount), RangesKt.coerceIn(amount2, -90.0F, 90.0F));
      }

      public static final boolean canHandlePosition(
         Vec3 vec,
         double doubleVal,
         boolean flag,
         boolean flag2,
         boolean flag3,
         boolean flag4,
         Function2 block,
         BlockPos pos,
         boolean flag5,
         Rotation rotation2
      ) {
         BlockHitResult blockHitResult = RaycastUtil.INSTANCE.raycastBlockByRotation(vec, rotation2, doubleVal, flag, flag2, flag3, flag4, block);
         return blockHitResult.getType() == HitResult.Type.BLOCK
            && Objects.equals(blockHitResult.getBlockPos(), pos)
            && (flag5 || RaycastUtil.raycastEntityDefault(RaycastUtil.INSTANCE, vec, blockHitResult.getLocation(), null, 4, null) == null);
      }

      public final Rotation resolveRotationAlt(Entity entity) {
         return new Rotation(entity.getYRot(), entity.getXRot());
      }

      public final Rotation resolveRotationAlt(BlockPos pos, List list, float floatVal) {
         Iterable iterable = list;
         Iterator it = iterable.iterator();
         if (!it.hasNext()) {
            throw new UnsupportedOperationException("Empty collection can't be reduced.");
         } else {
            Object obj = it.next();

            while (it.hasNext()) {
               Vec3 vec = (Vec3)it.next();
               Vec3 vec2 = (Vec3)obj;
               obj = vec2.add(vec);
            }

            Vec3 vec3 = ((Vec3)obj).scale(1.0 / (double)list.size());
            AABB bounds = new AABB(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
            Vec3 vec4 = vec3;
            Rotation rotationSecondary = this.getRotationSecondary();
            List list2 = this.resolveItems(pos, bounds);
            MouseGcdGrid mouseGcdGrid = MouseGcdGrid.COMPANION.forRotation(rotationSecondary);
            Rotation rotation2;
            if (mouseGcdGrid == null) {
               Iterator it2 = list2.iterator();

               rotation2 = null;
               while (it2.hasNext()) {

                  Vec3 vec5 = (Vec3)it2.next();
                  Rotation rotation3 = Rotation.COMPANION.resolveRotationSecondary(vec5, vec4);
                  Rotation rotation4 = rotation3;
                  Iterable iterable2 = list;
                  boolean flag;
                  if (iterable2 instanceof Collection && ((Collection)iterable2).isEmpty()) {
                     flag = true;
                  } else {
                     Iterator it3 = iterable2.iterator();

                     flag = true;
                     while (it3.hasNext()) {

                        Object item = it3.next();
                        Vec3 vec6 = (Vec3)item;
                        if (!RaycastUtil.INSTANCE.canEtherwarpToBlock(rotation4, pos, vec6, floatVal)) {
                           flag = false;
                           break;
                        }
                     }
                  }

                  Rotation rotation5 = flag ? rotation3 : null;
                  if (rotation5 != null) {
                     rotation2 = rotation5;
                     break;
                  }
               }
            } else {
               MouseGcdGrid mouseGcdGrid2 = mouseGcdGrid;
               HashSet set = new HashSet();
               Iterator it4 = list2.iterator();

               while (true) {
                  if (!it4.hasNext()) {
                     rotation2 = MouseGcdGrid.searchBoxGridDefault(
                        mouseGcdGrid2, bounds.move(pos), vec4, null, set, 0, new Rotation.Companion.SecondaryActionCallback(list, pos, floatVal), 16, null
                     );
                     break;
                  }

                  Vec3 vec7 = (Vec3)it4.next();
                  Rotation rotation6 = this.resolveRotationSecondary(vec7, vec4);
                  int idx = MathKt.roundToInt(mouseGcdGrid2.yawToStep(rotation6.getYaw()));
                  int index = MathKt.roundToInt(mouseGcdGrid2.pitchToStep(rotation6.getPitch()));
                  if (set.add(MouseGcdGrid.COMPANION.packStep(idx, index))) {
                     Rotation rotation7 = mouseGcdGrid2.rotationAtStep(idx, index);
                     Rotation rotation8 = rotation7;
                     Iterable iterable3 = list;
                     boolean matched;
                     if (iterable3 instanceof Collection && ((Collection)iterable3).isEmpty()) {
                        matched = true;
                     } else {
                        Iterator it5 = iterable3.iterator();

                        matched = true;
                        while (it5.hasNext()) {

                           Object item2 = it5.next();
                           Vec3 vec8 = (Vec3)item2;
                           if (!RaycastUtil.INSTANCE.canEtherwarpToBlock(rotation8, pos, vec8, floatVal)) {
                              matched = false;
                              break;
                           }
                        }
                     }

                     if (matched) {
                        rotation2 = rotation7;
                        break;
                     }
                  }
               }
            }

            return rotation2;
         }
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }

      public Companion() {
      }

      static {
      }

      public final float resolveFactorAlt(float floatVal) {
         return Mth.wrapDegrees(floatVal);
      }

      public static final class ActionCallback implements Function1 {
         public final Function1 handler;

         public ActionCallback(Function1 handler2) {
            this.handler = handler2;
         }

         public final Boolean resolveHandler(Rotation rotation2) {
            return (Boolean)this.handler.invoke(rotation2);
         }

         @Override
         public Object invoke(Object obj) {
            return this.resolveHandler((Rotation)obj);
         }
      }

      public static final class Entry {
         public static final EnumEntries enumEntries = EnumEntriesKt.enumEntries(Axis.values());
      }

      public static final class SecondaryActionCallback implements Function1 {
         public final List items;
         public final BlockPos blockPos;
         public final float factor;

         public SecondaryActionCallback(List items2, BlockPos blockPos2, float factor2) {
            this.items = items2;
            this.blockPos = blockPos2;
            this.factor = factor2;
         }

         public final Boolean resolveFlag(Rotation rotation2) {
            Rotation rotation3 = rotation2;
            Iterable items2 = this.items;
            boolean flag;
            if (items2 instanceof Collection && ((Collection)items2).isEmpty()) {
               flag = true;
            } else {
               Iterator it = items2.iterator();

               flag = true;
               while (it.hasNext()) {

                  Object obj = it.next();
                  Vec3 vec = (Vec3)obj;
                  if (!RaycastUtil.INSTANCE.canEtherwarpToBlock(rotation3, this.blockPos, vec, this.factor)) {
                     flag = false;
                     break;
                  }
               }
            }

            return flag;
         }

         @Override
         public Object invoke(Object obj) {
            return this.resolveFlag((Rotation)obj);
         }
      }

      public static final class AltActionCallback implements Function1 {
         public final BlockPos blockPos;
         public final Vec3 position;
         public final float factor;

         public AltActionCallback(BlockPos blockPos2, Vec3 position2, float factor2) {
            this.blockPos = blockPos2;
            this.position = position2;
            this.factor = factor2;
         }

         public final Boolean resolveBlockPos(Rotation rotation2) {
            return RaycastUtil.INSTANCE.canEtherwarpToBlock(rotation2, this.blockPos, this.position, this.factor);
         }

         @Override
         public Object invoke(Object obj) {
            return this.resolveBlockPos((Rotation)obj);
         }
      }

   }
}
