package zip.nebula.client.feature.routes.waypoint;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.time.Duration;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.SerialName;
import kotlinx.serialization.Serializable;
import kotlinx.serialization.UnknownFieldException;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeDecoder;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.internal.BooleanSerializer;
import kotlinx.serialization.internal.DurationSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
import zip.nebula.client.util.io.BlockPosSerializer;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
@Serializable
@SerialName("ItemPlace")
public final class ItemPlaceWaypoint extends RouteWaypoint {
   public final BlockPos pos;
   public final String itemId;
   public final long cooldown;
   public final boolean aimAtCenter;
   public final String text;

   public final long getCooldown() {
      return this.cooldown;
   }

   @Override
   public BlockPos getPos() {
      return this.pos;
   }

   public final String getItemId() {
      return this.itemId;
   }

   public final boolean isAimAtCenter() {
      return this.aimAtCenter;
   }

   @Override
   public String getTypeName() {
      return this.text;
   }

   public static ItemPlaceWaypoint copyWithDefaults(ItemPlaceWaypoint itemPlaceWaypoint, BlockPos pos2, String str, long longVal, boolean flag2, int idx, Object obj) {
      if ((idx & 1) != 0) {
         pos2 = itemPlaceWaypoint.pos;
      }

      if ((idx & 2) != 0) {
         str = itemPlaceWaypoint.itemId;
      }

      if ((idx & 4) != 0) {
         longVal = itemPlaceWaypoint.cooldown;
      }

      if ((idx & 8) != 0) {
         flag2 = itemPlaceWaypoint.aimAtCenter;
      }

      return itemPlaceWaypoint.copy(pos2, str, longVal, flag2);
   }

   public ItemPlaceWaypoint(int idx, BlockPos pos2, String itemId2, Duration duration, boolean flag2, SerializationConstructorMarker serializationMarker) {
      if (3 != (3 & idx)) {
         PluginExceptionsKt.throwMissingFieldException(idx, 3, ItemPlaceWaypoint.Serializer.INSTANCE.getDescriptor());
      }

      super(idx, serializationMarker);
      this.pos = pos2;
      this.itemId = itemId2;
      if ((idx & 4) == 0) {
         this.cooldown = KotlinStdlib.durationZero();
      } else {
         this.cooldown = KotlinStdlib.durationUnbox(duration);
      }

      if ((idx & 8) == 0) {
         this.aimAtCenter = false;
      } else {
         this.aimAtCenter = flag2;
      }

      this.text = "ItemPlace";
   }

   public ItemPlaceWaypoint(
      int idx, BlockPos pos2, String str, Duration duration, boolean flag2, SerializationConstructorMarker serializationMarker, DefaultConstructorMarker defaultMarker
   ) {
      this(idx, pos2, str, duration, flag2, serializationMarker);
   }

   public ItemPlaceWaypoint(BlockPos pos2, String str, long longVal, boolean flag2, DefaultConstructorMarker defaultMarker) {
      this(pos2, str, longVal, flag2);
   }

   public ItemPlaceWaypoint(BlockPos pos2, String itemId2, long cooldown2, boolean aimAtCenter2) {
      super(null);
      this.pos = pos2;
      this.itemId = itemId2;
      this.cooldown = cooldown2;
      this.aimAtCenter = aimAtCenter2;
      this.text = "ItemPlace";
   }

   public ItemPlaceWaypoint(BlockPos pos2, String str, long longVal, boolean flag2, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 4) != 0) {
         longVal = KotlinStdlib.durationZero();
      }

      if ((idx & 8) != 0) {
         flag2 = false;
      }

      this(pos2, str, longVal, flag2, null);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ItemPlaceWaypoint)) {
         return false;
      } else {
         ItemPlaceWaypoint itemPlaceWaypoint = (ItemPlaceWaypoint)other;
         if (!Objects.equals(this.pos, itemPlaceWaypoint.pos)) {
            return false;
         } else if (!Objects.equals(this.itemId, itemPlaceWaypoint.itemId)) {
            return false;
         } else {
            return (KotlinStdlib.durationEquals(this.cooldown, itemPlaceWaypoint.cooldown)) && (this.aimAtCenter == itemPlaceWaypoint.aimAtCenter);
         }
      }
   }

   @Override
   public String toString() {
      BlockPos pos2 = this.pos;
      String itemId2 = this.itemId;
      String str = KotlinStdlib.durationToString(this.cooldown);
      boolean aimAtCenter2 = this.aimAtCenter;
      String text2 = str;
      String text3 = itemId2;
      BlockPos pos3 = pos2;
      return "ItemPlaceWaypoint(pos=" + pos3 + ", itemId=" + text3 + ", cooldown=" + text2 + ", aimAtCenter=" + aimAtCenter2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.pos.hashCode();
      idx = idx * 31 + this.itemId.hashCode();
      idx = idx * 31 + KotlinReflectBridge.Duration_hashCode_impl(this.cooldown);
      return idx * 31 + Boolean.hashCode(this.aimAtCenter);
   }

   @JvmStatic
   public static final void writeSelfAlt(ItemPlaceWaypoint itemPlaceWaypoint, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      RouteWaypoint.writeSelf(itemPlaceWaypoint, compositeEncoder, serialDescriptor);
      compositeEncoder.encodeSerializableElement(serialDescriptor, 0, BlockPosSerializer.INSTANCE, itemPlaceWaypoint.getPos());
      compositeEncoder.encodeStringElement(serialDescriptor, 1, itemPlaceWaypoint.itemId);
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 2)) || (!KotlinStdlib.durationEquals(itemPlaceWaypoint.cooldown, KotlinStdlib.durationZero()))) {
         compositeEncoder.encodeSerializableElement(serialDescriptor, 2, DurationSerializer.INSTANCE, KotlinStdlib.durationBox(itemPlaceWaypoint.cooldown));
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 3)) || (itemPlaceWaypoint.aimAtCenter)) {
         compositeEncoder.encodeBooleanElement(serialDescriptor, 3, itemPlaceWaypoint.aimAtCenter);
      }
   }

   public final ItemPlaceWaypoint copy(BlockPos pos2, String str, long longVal, boolean flag2) {
      return new ItemPlaceWaypoint(pos2, str, longVal, flag2, null);
   }

   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public static final class Serializer implements GeneratedSerializer {
      public static final ItemPlaceWaypoint.Serializer INSTANCE = new ItemPlaceWaypoint.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final void serializeTyped(Encoder encoder, ItemPlaceWaypoint itemPlaceWaypoint) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         ItemPlaceWaypoint.writeSelfAlt(itemPlaceWaypoint, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      public final ItemPlaceWaypoint deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean matched = true;
         int idx = 0;
         BlockPos pos2 = null;
         String str = null;
         Duration duration = null;
         boolean matched2 = false;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         if (compositeDecoder.decodeSequentially()) {
            pos2 = (BlockPos)compositeDecoder.decodeSerializableElement(serialDescriptor, 0, BlockPosSerializer.INSTANCE, pos2);
            idx |= 1;
            str = compositeDecoder.decodeStringElement(serialDescriptor, 1);
            idx |= 2;
            duration = (Duration)compositeDecoder.decodeSerializableElement(serialDescriptor, 2, DurationSerializer.INSTANCE, duration);
            idx |= 4;
            matched2 = compositeDecoder.decodeBooleanElement(serialDescriptor, 3);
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
                     str = compositeDecoder.decodeStringElement(serialDescriptor, 1);
                     idx |= 2;
                     break;
                  case 2:
                     duration = (Duration)compositeDecoder.decodeSerializableElement(serialDescriptor, 2, DurationSerializer.INSTANCE, duration);
                     idx |= 4;
                     break;
                  case 3:
                     matched2 = compositeDecoder.decodeBooleanElement(serialDescriptor, 3);
                     idx |= 8;
                     break;
                  default:
                     throw new UnknownFieldException(index);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new ItemPlaceWaypoint(idx, pos2, str, duration, matched2, null, null);
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return DESCRIPTOR;
      }

      @Override
      public final KSerializer[] childSerializers() {
         return new KSerializer[]{BlockPosSerializer.INSTANCE, StringSerializer.INSTANCE, DurationSerializer.INSTANCE, BooleanSerializer.INSTANCE};
      }


      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serializeTyped(encoder, (ItemPlaceWaypoint)obj);
      }

      @Override
      public Object deserialize(Decoder decoder) {
         return this.deserializeTyped(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor("ItemPlace", INSTANCE, 4);
         pluginGeneratedSerialDescriptor.addElement("pos", false);
         pluginGeneratedSerialDescriptor.addElement("itemId", false);
         pluginGeneratedSerialDescriptor.addElement("cooldown", true);
         pluginGeneratedSerialDescriptor.addElement("aimAtCenter", true);
         DESCRIPTOR = pluginGeneratedSerialDescriptor;
      }
   }


   public ItemPlaceWaypoint(BlockPos pos2, String str) {
      this(pos2, str, 0L, false, 12, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public ItemPlaceWaypoint(BlockPos pos2, String str, long longVal) {
      this(pos2, str, longVal, false, 8, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
