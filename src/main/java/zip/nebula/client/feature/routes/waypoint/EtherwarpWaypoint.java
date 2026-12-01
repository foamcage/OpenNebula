package zip.nebula.client.feature.routes.waypoint;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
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
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import zip.nebula.client.util.io.BlockPosSerializer;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpExecutorTask;
import net.minecraft.core.BlockPos;
@Serializable
@SerialName("Etherwarp")
public final class EtherwarpWaypoint extends RouteWaypoint {
   public final BlockPos pos;
   public final Boolean sneak;
   public final Boolean allowMovement;
   public final Boolean jumpAtEnd;
   public final String text;
   public static final int COMPOSE_STABILITY = 8;

   public static EtherwarpWaypoint copyWithDefaults(EtherwarpWaypoint etherwarpWaypoint, BlockPos pos2, Boolean boolVal, Boolean boolVal2, Boolean boolVal3, int idx, Object obj) {
      if ((idx & 1) != 0) {
         pos2 = etherwarpWaypoint.pos;
      }

      if ((idx & 2) != 0) {
         boolVal = etherwarpWaypoint.sneak;
      }

      if ((idx & 4) != 0) {
         boolVal2 = etherwarpWaypoint.allowMovement;
      }

      if ((idx & 8) != 0) {
         boolVal3 = etherwarpWaypoint.jumpAtEnd;
      }

      return etherwarpWaypoint.copy(pos2, boolVal, boolVal2, boolVal3);
   }

   @Override
   public Boolean getAllowMovement() {
      return this.allowMovement;
   }

   @JvmStatic
   public static final void writeSelfAlt(EtherwarpWaypoint etherwarpWaypoint, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      RouteWaypoint.writeSelf(etherwarpWaypoint, compositeEncoder, serialDescriptor);
      compositeEncoder.encodeSerializableElement(serialDescriptor, 0, BlockPosSerializer.INSTANCE, etherwarpWaypoint.getPos());
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 1)) || (etherwarpWaypoint.getSneak() != null)) {
         compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 1, BooleanSerializer.INSTANCE, etherwarpWaypoint.getSneak());
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 2)) || (etherwarpWaypoint.getAllowMovement() != null)) {
         compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 2, BooleanSerializer.INSTANCE, etherwarpWaypoint.getAllowMovement());
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 3)) || (etherwarpWaypoint.jumpAtEnd != null)) {
         compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 3, BooleanSerializer.INSTANCE, etherwarpWaypoint.jumpAtEnd);
      }
   }

   public final void setEntry(EtherwarpExecutorTask.EtherwarpSettings etherwarpSettings) {
      EtherwarpExecutorTask.INSTANCE.handleBlockPosNow(this.getPos(), etherwarpSettings);
   }

   @Override
   public BlockPos getPos() {
      return this.pos;
   }

   public final Boolean isJumpAtEnd() {
      return this.jumpAtEnd;
   }

   @Override
   public String getTypeName() {
      return this.text;
   }

   public EtherwarpWaypoint(int idx, BlockPos pos2, Boolean boolVal, Boolean boolVal2, Boolean boolVal3, SerializationConstructorMarker serializationMarker) {
      if (1 != (1 & idx)) {
         PluginExceptionsKt.throwMissingFieldException(idx, 1, EtherwarpWaypoint.Serializer.INSTANCE.getDescriptor());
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

      this.text = "Etherwarp";
   }

   public EtherwarpWaypoint(BlockPos pos2, Boolean boolVal, Boolean boolVal2, Boolean boolVal3, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 2) != 0) {
         boolVal = null;
      }

      if ((idx & 4) != 0) {
         boolVal2 = null;
      }

      if ((idx & 8) != 0) {
         boolVal3 = null;
      }

      this(pos2, boolVal, boolVal2, boolVal3);
   }

   public EtherwarpWaypoint(BlockPos pos2, Boolean sneak2, Boolean allowMovement2, Boolean jumpAtEnd2) {
      super(null);
      this.pos = pos2;
      this.sneak = sneak2;
      this.allowMovement = allowMovement2;
      this.jumpAtEnd = jumpAtEnd2;
      this.text = "Etherwarp";
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof EtherwarpWaypoint)) {
         return false;
      } else {
         EtherwarpWaypoint etherwarpWaypoint = (EtherwarpWaypoint)other;
         if (!Objects.equals(this.pos, etherwarpWaypoint.pos)) {
            return false;
         } else if (!Objects.equals(this.sneak, etherwarpWaypoint.sneak)) {
            return false;
         } else {
            return (Objects.equals(this.allowMovement, etherwarpWaypoint.allowMovement)) && (Objects.equals(this.jumpAtEnd, etherwarpWaypoint.jumpAtEnd));
         }
      }
   }

   @Override
   public String toString() {
      Boolean jumpAtEnd2 = this.jumpAtEnd;
      Boolean allowMovement2 = this.allowMovement;
      Boolean sneak2 = this.sneak;
      BlockPos pos2 = this.pos;
      return "EtherwarpWaypoint(pos=" + pos2 + ", sneak=" + sneak2 + ", allowMovement=" + allowMovement2 + ", jumpAtEnd=" + jumpAtEnd2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.pos.hashCode();
      idx = idx * 31 + (this.sneak == null ? 0 : this.sneak.hashCode());
      idx = idx * 31 + (this.allowMovement == null ? 0 : this.allowMovement.hashCode());
      return idx * 31 + (this.jumpAtEnd == null ? 0 : this.jumpAtEnd.hashCode());
   }

   public final EtherwarpWaypoint copy(BlockPos pos2, Boolean boolVal, Boolean boolVal2, Boolean boolVal3) {
      return new EtherwarpWaypoint(pos2, boolVal, boolVal2, boolVal3);
   }

   @Override
   public Boolean getSneak() {
      return this.sneak;
   }


   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public static final class Serializer implements GeneratedSerializer {
      public static final EtherwarpWaypoint.Serializer INSTANCE = new EtherwarpWaypoint.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final void serializeTyped(Encoder encoder, EtherwarpWaypoint etherwarpWaypoint) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         EtherwarpWaypoint.writeSelfAlt(etherwarpWaypoint, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      public final EtherwarpWaypoint deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean matched = true;
         int idx = 0;
         BlockPos pos2 = null;
         Boolean boolVal = null;
         Boolean boolVal2 = null;
         Boolean boolVal3 = null;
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
                  default:
                     throw new UnknownFieldException(index);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new EtherwarpWaypoint(idx, pos2, boolVal, boolVal2, boolVal3, null);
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
            BuiltinSerializersKt.getNullable(BooleanSerializer.INSTANCE)
         };
      }


      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serializeTyped(encoder, (EtherwarpWaypoint)obj);
      }

      @Override
      public Object deserialize(Decoder decoder) {
         return this.deserializeTyped(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor("Etherwarp", INSTANCE, 4);
         pluginGeneratedSerialDescriptor.addElement("pos", false);
         pluginGeneratedSerialDescriptor.addElement("sneak", true);
         pluginGeneratedSerialDescriptor.addElement("allowMovement", true);
         pluginGeneratedSerialDescriptor.addElement("jumpAtEnd", true);
         DESCRIPTOR = pluginGeneratedSerialDescriptor;
      }
   }

   public EtherwarpWaypoint(BlockPos pos2) {
      this(pos2, (Boolean) null, (Boolean) null, (Boolean) null, 14, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
