package zip.nebula.client.feature.routes.waypoint;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.jvm.JvmField;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.SerialName;
import kotlinx.serialization.Serializable;
import kotlinx.serialization.UnknownFieldException;
import kotlinx.serialization.builtins.BuiltinSerializersKt;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeDecoder;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.internal.BooleanSerializer;
import kotlinx.serialization.internal.DoubleSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import zip.nebula.client.util.io.BlockPosSerializer;
import zip.nebula.client.util.pathfinding.engine.PathTravelModes;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import net.minecraft.core.BlockPos;
@Serializable
@SerialName("Aotv")
public final class AotvWaypoint extends RouteWaypoint {
   public final BlockPos pos;
   public final Boolean sneak;
   public final Boolean allowMovement;
   public final Boolean jumpAtEnd;
   public final double reachDistance;
   public final String text;
   @JvmField
   public static final int COMPOSE_STABILITY = 8;
   public static final PathTravelModes entry = new PathTravelModes(false, true, true);

   public AotvWaypoint(BlockPos pos2, Boolean sneak2, Boolean allowMovement2, Boolean jumpAtEnd2, double reachDistance2) {
      super(null);
      this.pos = pos2;
      this.sneak = sneak2;
      this.allowMovement = allowMovement2;
      this.jumpAtEnd = jumpAtEnd2;
      this.reachDistance = reachDistance2;
      this.text = "AOTV";
   }

   public AotvWaypoint(BlockPos pos2, Boolean boolVal, Boolean boolVal2, Boolean boolVal3, double doubleVal, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 2) != 0) {
         boolVal = null;
      }

      if ((idx & 4) != 0) {
         boolVal2 = null;
      }

      if ((idx & 8) != 0) {
         boolVal3 = null;
      }

      if ((idx & 16) != 0) {
         doubleVal = 0.5;
      }

      this(pos2, boolVal, boolVal2, boolVal3, doubleVal);
   }

   @Override
   public BlockPos getPos() {
      return this.pos;
   }

   @Override
   public Boolean getSneak() {
      return this.sneak;
   }

   @Override
   public Boolean getAllowMovement() {
      return this.allowMovement;
   }

   public final Boolean isJumpAtEnd() {
      return this.jumpAtEnd;
   }

   public final double getReachDistance() {
      return this.reachDistance;
   }

   @Override
   public String getTypeName() {
      return this.text;
   }

   public final void setEntry(PathfindingEngine.Settings settings) {
      PathfindingEngine.handlePathfindingEngineAlt(PathfindingEngine.INSTANCE, SpatialTargetFactory.fromBlockPos(this.getPos()), entry, settings, null, 8, null);
   }

   public final AotvWaypoint copy(BlockPos pos2, Boolean boolVal, Boolean boolVal2, Boolean boolVal3, double doubleVal) {
      return new AotvWaypoint(pos2, boolVal, boolVal2, boolVal3, doubleVal);
   }

   public static AotvWaypoint copyWithDefaults(
      AotvWaypoint aotvWaypoint, BlockPos pos2, Boolean boolVal, Boolean boolVal2, Boolean boolVal3, double doubleVal, int idx, Object obj
   ) {
      if ((idx & 1) != 0) {
         pos2 = aotvWaypoint.pos;
      }

      if ((idx & 2) != 0) {
         boolVal = aotvWaypoint.sneak;
      }

      if ((idx & 4) != 0) {
         boolVal2 = aotvWaypoint.allowMovement;
      }

      if ((idx & 8) != 0) {
         boolVal3 = aotvWaypoint.jumpAtEnd;
      }

      if ((idx & 16) != 0) {
         doubleVal = aotvWaypoint.reachDistance;
      }

      return aotvWaypoint.copy(pos2, boolVal, boolVal2, boolVal3, doubleVal);
   }

   @Override
   public String toString() {
      double reachDistance2 = this.reachDistance;
      Boolean jumpAtEnd2 = this.jumpAtEnd;
      Boolean allowMovement2 = this.allowMovement;
      Boolean sneak2 = this.sneak;
      BlockPos pos2 = this.pos;
      return "AotvWaypoint(pos=" + pos2 + ", sneak=" + sneak2 + ", allowMovement=" + allowMovement2 + ", jumpAtEnd=" + jumpAtEnd2 + ", reachDistance=" + reachDistance2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.pos.hashCode();
      idx = idx * 31 + (this.sneak == null ? 0 : this.sneak.hashCode());
      idx = idx * 31 + (this.allowMovement == null ? 0 : this.allowMovement.hashCode());
      idx = idx * 31 + (this.jumpAtEnd == null ? 0 : this.jumpAtEnd.hashCode());
      return idx * 31 + Double.hashCode(this.reachDistance);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof AotvWaypoint)) {
         return false;
      } else {
         AotvWaypoint aotvWaypoint = (AotvWaypoint)other;
         if (!Objects.equals(this.pos, aotvWaypoint.pos)) {
            return false;
         } else if (!Objects.equals(this.sneak, aotvWaypoint.sneak)) {
            return false;
         } else if (!Objects.equals(this.allowMovement, aotvWaypoint.allowMovement)) {
            return false;
         } else {
            return (Objects.equals(this.jumpAtEnd, aotvWaypoint.jumpAtEnd)) && (Double.compare(this.reachDistance, aotvWaypoint.reachDistance) == 0);
         }
      }
   }

   @JvmStatic
   public static final void writeSelfAlt(AotvWaypoint aotvWaypoint, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      RouteWaypoint.writeSelf(aotvWaypoint, compositeEncoder, serialDescriptor);
      compositeEncoder.encodeSerializableElement(serialDescriptor, 0, BlockPosSerializer.INSTANCE, aotvWaypoint.getPos());
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 1)) || (aotvWaypoint.getSneak() != null)) {
         compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 1, BooleanSerializer.INSTANCE, aotvWaypoint.getSneak());
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 2)) || (aotvWaypoint.getAllowMovement() != null)) {
         compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 2, BooleanSerializer.INSTANCE, aotvWaypoint.getAllowMovement());
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 3)) || (aotvWaypoint.jumpAtEnd != null)) {
         compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 3, BooleanSerializer.INSTANCE, aotvWaypoint.jumpAtEnd);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 4)) || (Double.compare(aotvWaypoint.reachDistance, 0.5) != 0)) {
         compositeEncoder.encodeDoubleElement(serialDescriptor, 4, aotvWaypoint.reachDistance);
      }
   }

   public AotvWaypoint(int idx, BlockPos pos2, Boolean boolVal, Boolean boolVal2, Boolean boolVal3, double doubleVal, SerializationConstructorMarker serializationMarker) {
      if (1 != (1 & idx)) {
         PluginExceptionsKt.throwMissingFieldException(idx, 1, AotvWaypoint.Serializer.INSTANCE.getDescriptor());
      }

      super(idx, serializationMarker);
      this.pos = pos2;
      if ((idx & 2) == 0) {
         this.sneak = null;
      } else {
         this.sneak = boolVal;
      }

      if ((idx & 4) == 0) {
         this.allowMovement = null;
      } else {
         this.allowMovement = boolVal2;
      }

      if ((idx & 8) == 0) {
         this.jumpAtEnd = null;
      } else {
         this.jumpAtEnd = boolVal3;
      }

      if ((idx & 16) == 0) {
         this.reachDistance = 0.5;
      } else {
         this.reachDistance = doubleVal;
      }

      this.text = "AOTV";
   }

   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public static final class Serializer implements GeneratedSerializer {
      public static final AotvWaypoint.Serializer INSTANCE = new AotvWaypoint.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final void serializeTyped(Encoder encoder, AotvWaypoint aotvWaypoint) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         AotvWaypoint.writeSelfAlt(aotvWaypoint, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      public final AotvWaypoint deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean matched = true;
         int idx = 0;
         BlockPos pos2 = null;
         Boolean boolVal = null;
         Boolean boolVal2 = null;
         Boolean boolVal3 = null;
         double value = 0.0;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         if (compositeDecoder.decodeSequentially()) {
            pos2 = (BlockPos)compositeDecoder.decodeSerializableElement(serialDescriptor, 0, BlockPosSerializer.INSTANCE, pos2);
            idx |= 1;
            boolVal = (Boolean)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 1, BooleanSerializer.INSTANCE, boolVal);
            idx |= 2;
            boolVal2 = (Boolean)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 2, BooleanSerializer.INSTANCE, boolVal2);
            idx |= 4;
            boolVal3 = (Boolean)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 3, BooleanSerializer.INSTANCE, boolVal3);
            idx |= 8;
            value = compositeDecoder.decodeDoubleElement(serialDescriptor, 4);
            idx |= 16;
         } else {
            while (matched) {
               int index = compositeDecoder.decodeElementIndex(serialDescriptor);
               switch (index) {
                  case -1:
                     matched = false;
                     break;
                  case 0:
                     pos2 = (BlockPos)compositeDecoder.decodeSerializableElement(serialDescriptor, 0, BlockPosSerializer.INSTANCE, pos2);
                     idx |= 1;
                     break;
                  case 1:
                     boolVal = (Boolean)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 1, BooleanSerializer.INSTANCE, boolVal);
                     idx |= 2;
                     break;
                  case 2:
                     boolVal2 = (Boolean)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 2, BooleanSerializer.INSTANCE, boolVal2);
                     idx |= 4;
                     break;
                  case 3:
                     boolVal3 = (Boolean)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 3, BooleanSerializer.INSTANCE, boolVal3);
                     idx |= 8;
                     break;
                  case 4:
                     value = compositeDecoder.decodeDoubleElement(serialDescriptor, 4);
                     idx |= 16;
                     break;
                  default:
                     throw new UnknownFieldException(index);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new AotvWaypoint(idx, pos2, boolVal, boolVal2, boolVal3, value, null);
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return DESCRIPTOR;
      }

      @Override
      public final KSerializer[] childSerializers() {
         return new KSerializer[]{
            BlockPosSerializer.INSTANCE,
            BuiltinSerializersKt.getNullable(BooleanSerializer.INSTANCE),
            BuiltinSerializersKt.getNullable(BooleanSerializer.INSTANCE),
            BuiltinSerializersKt.getNullable(BooleanSerializer.INSTANCE),
            DoubleSerializer.INSTANCE
         };
      }


      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serializeTyped(encoder, (AotvWaypoint)obj);
      }

      @Override
      public Object deserialize(Decoder decoder) {
         return this.deserializeTyped(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor("Aotv", INSTANCE, 5);
         pluginGeneratedSerialDescriptor.addElement("pos", false);
         pluginGeneratedSerialDescriptor.addElement("sneak", true);
         pluginGeneratedSerialDescriptor.addElement("allowMovement", true);
         pluginGeneratedSerialDescriptor.addElement("jumpAtEnd", true);
         pluginGeneratedSerialDescriptor.addElement("reachDistance", true);
         DESCRIPTOR = pluginGeneratedSerialDescriptor;
      }
   }


   public AotvWaypoint(BlockPos pos2) {
      this(pos2, (Boolean) null, (Boolean) null, (Boolean) null, 0.0, 30, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
