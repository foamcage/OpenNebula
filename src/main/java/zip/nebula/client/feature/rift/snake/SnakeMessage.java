package zip.nebula.client.feature.rift.snake;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.LazyThreadSafetyMode;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlinx.serialization.DeserializationStrategy;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.Serializable;
import kotlinx.serialization.SerializationStrategy;
import kotlinx.serialization.UnknownFieldException;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeDecoder;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.internal.ArrayListSerializer;
import kotlinx.serialization.internal.BooleanSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
import kotlinx.serialization.json.Json;
import kotlinx.serialization.json.JsonBuilder;
import zip.nebula.client.util.kotlin.JsonUtils;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import net.minecraft.core.BlockPos;
@Serializable
public final class SnakeMessage {
   public static final SnakeMessage.Companion COMPANION = new SnakeMessage.Companion(null);
   public final String type;
   public final int v;
   public final String role;
   public final String server;
   public final boolean inRift;
   public final boolean inCave;
   public final boolean ready;
   public final String mode;
   public final boolean busy;
   public final boolean calming;
   public final List snake;
   public final boolean inPlace;
   public final List stand;
   public final List skip;
   @JvmField
   public static final Lazy[] childSerializers;
   public static final Json jsonCodec = JsonUtils.json(((kotlin.jvm.functions.Function1) jsonBuilder -> SnakeMessage.resolveJsonBuilder((kotlinx.serialization.json.JsonBuilder) jsonBuilder)));
   public static final Set entries;

   public SnakeMessage(
      String type2,
      int v2,
      String role2,
      String server2,
      boolean inRift2,
      boolean inCave2,
      boolean ready2,
      String mode2,
      boolean busy2,
      boolean calming2,
      List snake2,
      boolean inPlace2,
      List stand2,
      List skip2
   ) {
      this.type = type2;
      this.v = v2;
      this.role = role2;
      this.server = server2;
      this.inRift = inRift2;
      this.inCave = inCave2;
      this.ready = ready2;
      this.mode = mode2;
      this.busy = busy2;
      this.calming = calming2;
      this.snake = snake2;
      this.inPlace = inPlace2;
      this.stand = stand2;
      this.skip = skip2;
   }

   public SnakeMessage(
      String str,
      int idx,
      String str2,
      String str3,
      boolean flag,
      boolean flag2,
      boolean flag3,
      String str4,
      boolean flag4,
      boolean flag5,
      List list,
      boolean flag6,
      List list2,
      List list3,
      int index,
      DefaultConstructorMarker defaultMarker
   ) {
      if ((index & 2) != 0) {
         idx = 1;
      }

      if ((index & 4) != 0) {
         str2 = "";
      }

      if ((index & 8) != 0) {
         str3 = "";
      }

      if ((index & 16) != 0) {
         flag = false;
      }

      if ((index & 32) != 0) {
         flag2 = false;
      }

      if ((index & 64) != 0) {
         flag3 = false;
      }

      if ((index & 128) != 0) {
         str4 = "";
      }

      if ((index & 256) != 0) {
         flag4 = false;
      }

      if ((index & 512) != 0) {
         flag5 = false;
      }

      if ((index & 1024) != 0) {
         list = CollectionsKt.emptyList();
      }

      if ((index & 2048) != 0) {
         flag6 = false;
      }

      if ((index & 4096) != 0) {
         list2 = CollectionsKt.emptyList();
      }

      if ((index & 8192) != 0) {
         list3 = CollectionsKt.emptyList();
      }

      this(str, idx, str2, str3, flag, flag2, flag3, str4, flag4, flag5, list, flag6, list2, list3);
   }

   public final String getType() {
      return this.type;
   }

   public final int getV() {
      return this.v;
   }

   public final String getRole() {
      return this.role;
   }

   public final String getServer() {
      return this.server;
   }

   public final boolean isInRift() {
      return this.inRift;
   }

   public final boolean isInCave() {
      return this.inCave;
   }

   public final boolean isReady() {
      return this.ready;
   }

   public final String getMode() {
      return this.mode;
   }

   public final boolean isBusy() {
      return this.busy;
   }

   public final boolean isCalming() {
      return this.calming;
   }

   public final List getSnake() {
      return this.snake;
   }

   public final boolean isInPlace() {
      return this.inPlace;
   }

   public final List getStand() {
      return this.stand;
   }

   public final List getSkip() {
      return this.skip;
   }

   public final List getItems() {
      return CollectionsKt.chunked(this.snake, 3, ((kotlin.jvm.functions.Function1) list -> SnakeMessage.resolveBlockPos((java.util.List) list)));
   }

   public final BlockPos getBlockPos() {
      return this.stand.size() == 3
         ? new BlockPos(
            ((Number)this.stand.get(0)).intValue(), ((Number)this.stand.get(1)).intValue(), ((Number)this.stand.get(2)).intValue()
         )
         : null;
   }

   public final BlockPos getBlockPosSecondary() {
      return this.skip.size() == 3
         ? new BlockPos(
            ((Number)this.skip.get(0)).intValue(), ((Number)this.skip.get(1)).intValue(), ((Number)this.skip.get(2)).intValue()
         )
         : null;
   }

   public final String encodeJsonCodec() {
      return jsonCodec.encodeToString(COMPANION.createSerializer(), this);
   }

   public final SnakeMessage copy(
      String str,
      int idx,
      String str2,
      String str3,
      boolean flag,
      boolean flag2,
      boolean flag3,
      String str4,
      boolean flag4,
      boolean flag5,
      List list,
      boolean flag6,
      List list2,
      List list3
   ) {
      return new SnakeMessage(str, idx, str2, str3, flag, flag2, flag3, str4, flag4, flag5, list, flag6, list2, list3);
   }

   public static SnakeMessage copyWithDefaults(
      SnakeMessage snakeMessage,
      String str,
      int idx,
      String str2,
      String str3,
      boolean flag,
      boolean flag2,
      boolean flag3,
      String str4,
      boolean flag4,
      boolean flag5,
      List list,
      boolean flag6,
      List list2,
      List list3,
      int index,
      Object obj
   ) {
      if ((index & 1) != 0) {
         str = snakeMessage.type;
      }

      if ((index & 2) != 0) {
         idx = snakeMessage.v;
      }

      if ((index & 4) != 0) {
         str2 = snakeMessage.role;
      }

      if ((index & 8) != 0) {
         str3 = snakeMessage.server;
      }

      if ((index & 16) != 0) {
         flag = snakeMessage.inRift;
      }

      if ((index & 32) != 0) {
         flag2 = snakeMessage.inCave;
      }

      if ((index & 64) != 0) {
         flag3 = snakeMessage.ready;
      }

      if ((index & 128) != 0) {
         str4 = snakeMessage.mode;
      }

      if ((index & 256) != 0) {
         flag4 = snakeMessage.busy;
      }

      if ((index & 512) != 0) {
         flag5 = snakeMessage.calming;
      }

      if ((index & 1024) != 0) {
         list = snakeMessage.snake;
      }

      if ((index & 2048) != 0) {
         flag6 = snakeMessage.inPlace;
      }

      if ((index & 4096) != 0) {
         list2 = snakeMessage.stand;
      }

      if ((index & 8192) != 0) {
         list3 = snakeMessage.skip;
      }

      return snakeMessage.copy(str, idx, str2, str3, flag, flag2, flag3, str4, flag4, flag5, list, flag6, list2, list3);
   }

   @Override
   public String toString() {
      List skip2 = this.skip;
      List stand2 = this.stand;
      boolean inPlace2 = this.inPlace;
      List snake2 = this.snake;
      boolean calming2 = this.calming;
      boolean busy2 = this.busy;
      String mode2 = this.mode;
      boolean ready2 = this.ready;
      boolean inCave2 = this.inCave;
      boolean inRift2 = this.inRift;
      String server2 = this.server;
      String role2 = this.role;
      int v2 = this.v;
      String type2 = this.type;
      return "SnakeMessage(type="
         + type2
         + ", v="
         + v2
         + ", role="
         + role2
         + ", server="
         + server2
         + ", inRift="
         + inRift2
         + ", inCave="
         + inCave2
         + ", ready="
         + ready2
         + ", mode="
         + mode2
         + ", busy="
         + busy2
         + ", calming="
         + calming2
         + ", snake="
         + snake2
         + ", inPlace="
         + inPlace2
         + ", stand="
         + stand2
         + ", skip="
         + skip2
         + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.type.hashCode();
      idx = idx * 31 + Integer.hashCode(this.v);
      idx = idx * 31 + this.role.hashCode();
      idx = idx * 31 + this.server.hashCode();
      idx = idx * 31 + Boolean.hashCode(this.inRift);
      idx = idx * 31 + Boolean.hashCode(this.inCave);
      idx = idx * 31 + Boolean.hashCode(this.ready);
      idx = idx * 31 + this.mode.hashCode();
      idx = idx * 31 + Boolean.hashCode(this.busy);
      idx = idx * 31 + Boolean.hashCode(this.calming);
      idx = idx * 31 + this.snake.hashCode();
      idx = idx * 31 + Boolean.hashCode(this.inPlace);
      idx = idx * 31 + this.stand.hashCode();
      return idx * 31 + this.skip.hashCode();
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof SnakeMessage)) {
         return false;
      } else {
         SnakeMessage snakeMessage = (SnakeMessage)other;
         if (!Objects.equals(this.type, snakeMessage.type)) {
            return false;
         } else if (this.v != snakeMessage.v) {
            return false;
         } else if (!Objects.equals(this.role, snakeMessage.role)) {
            return false;
         } else if (!Objects.equals(this.server, snakeMessage.server)) {
            return false;
         } else if (this.inRift != snakeMessage.inRift) {
            return false;
         } else if (this.inCave != snakeMessage.inCave) {
            return false;
         } else if (this.ready != snakeMessage.ready) {
            return false;
         } else if (!Objects.equals(this.mode, snakeMessage.mode)) {
            return false;
         } else if (this.busy != snakeMessage.busy) {
            return false;
         } else if (this.calming != snakeMessage.calming) {
            return false;
         } else if (!Objects.equals(this.snake, snakeMessage.snake)) {
            return false;
         } else if (this.inPlace != snakeMessage.inPlace) {
            return false;
         } else {
            return (Objects.equals(this.stand, snakeMessage.stand)) && (Objects.equals(this.skip, snakeMessage.skip));
         }
      }
   }

   @JvmStatic
   public static final void writeSelf(SnakeMessage snakeMessage, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      Lazy[] lazys = childSerializers;
      compositeEncoder.encodeStringElement(serialDescriptor, 0, snakeMessage.type);
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 1)) || (snakeMessage.v != 1)) {
         compositeEncoder.encodeIntElement(serialDescriptor, 1, snakeMessage.v);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 2)) || (!Objects.equals(snakeMessage.role, ""))) {
         compositeEncoder.encodeStringElement(serialDescriptor, 2, snakeMessage.role);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 3)) || (!Objects.equals(snakeMessage.server, ""))) {
         compositeEncoder.encodeStringElement(serialDescriptor, 3, snakeMessage.server);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 4)) || (snakeMessage.inRift)) {
         compositeEncoder.encodeBooleanElement(serialDescriptor, 4, snakeMessage.inRift);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 5)) || (snakeMessage.inCave)) {
         compositeEncoder.encodeBooleanElement(serialDescriptor, 5, snakeMessage.inCave);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 6)) || (snakeMessage.ready)) {
         compositeEncoder.encodeBooleanElement(serialDescriptor, 6, snakeMessage.ready);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 7)) || (!Objects.equals(snakeMessage.mode, ""))) {
         compositeEncoder.encodeStringElement(serialDescriptor, 7, snakeMessage.mode);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 8)) || (snakeMessage.busy)) {
         compositeEncoder.encodeBooleanElement(serialDescriptor, 8, snakeMessage.busy);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 9)) || (snakeMessage.calming)) {
         compositeEncoder.encodeBooleanElement(serialDescriptor, 9, snakeMessage.calming);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 10)) || (!Objects.equals(snakeMessage.snake, CollectionsKt.emptyList()))) {
         compositeEncoder.encodeSerializableElement(serialDescriptor, 10, (SerializationStrategy)lazys[10].getValue(), snakeMessage.snake);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 11)) || (snakeMessage.inPlace)) {
         compositeEncoder.encodeBooleanElement(serialDescriptor, 11, snakeMessage.inPlace);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 12)) || (!Objects.equals(snakeMessage.stand, CollectionsKt.emptyList()))) {
         compositeEncoder.encodeSerializableElement(serialDescriptor, 12, (SerializationStrategy)lazys[12].getValue(), snakeMessage.stand);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 13)) || (!Objects.equals(snakeMessage.skip, CollectionsKt.emptyList()))) {
         compositeEncoder.encodeSerializableElement(serialDescriptor, 13, (SerializationStrategy)lazys[13].getValue(), snakeMessage.skip);
      }
   }

   public SnakeMessage(
      int idx,
      String type2,
      int index,
      String str,
      String str2,
      boolean flag,
      boolean flag2,
      boolean flag3,
      String str3,
      boolean flag4,
      boolean flag5,
      List list,
      boolean flag6,
      List list2,
      List list3,
      SerializationConstructorMarker serializationMarker
   ) {
      if (1 != (1 & idx)) {
         PluginExceptionsKt.throwMissingFieldException(idx, 1, SnakeMessage.Serializer.INSTANCE.getDescriptor());
      }

      super();
      this.type = type2;
      if ((idx & 2) == 0) {
         this.v = 1;
      } else {
         this.v = index;
      }

      if ((idx & 4) == 0) {
         this.role = "";
      } else {
         this.role = str;
      }

      if ((idx & 8) == 0) {
         this.server = "";
      } else {
         this.server = str2;
      }

      if ((idx & 16) == 0) {
         this.inRift = false;
      } else {
         this.inRift = flag;
      }

      if ((idx & 32) == 0) {
         this.inCave = false;
      } else {
         this.inCave = flag2;
      }

      if ((idx & 64) == 0) {
         this.ready = false;
      } else {
         this.ready = flag3;
      }

      if ((idx & 128) == 0) {
         this.mode = "";
      } else {
         this.mode = str3;
      }

      if ((idx & 256) == 0) {
         this.busy = false;
      } else {
         this.busy = flag4;
      }

      if ((idx & 512) == 0) {
         this.calming = false;
      } else {
         this.calming = flag5;
      }

      if ((idx & 1024) == 0) {
         this.snake = CollectionsKt.emptyList();
      } else {
         this.snake = list;
      }

      if ((idx & 2048) == 0) {
         this.inPlace = false;
      } else {
         this.inPlace = flag6;
      }

      if ((idx & 4096) == 0) {
         this.stand = CollectionsKt.emptyList();
      } else {
         this.stand = list2;
      }

      if ((idx & 8192) == 0) {
         this.skip = CollectionsKt.emptyList();
      } else {
         this.skip = list3;
      }
   }

   public static final BlockPos resolveBlockPos(List list) {
      int idx = ((Number)list.get(0)).intValue();
      int index = ((Number)list.get(1)).intValue();
      int index2 = ((Number)list.get(2)).intValue();
      return new BlockPos(idx, index, index2);
   }

   public static final KSerializer createSerializer() {
      return new ArrayListSerializer(IntSerializer.INSTANCE);
   }

   public static final KSerializer createSerializerSecondary() {
      return new ArrayListSerializer(IntSerializer.INSTANCE);
   }

   public static final KSerializer createSerializerAlt() {
      return new ArrayListSerializer(IntSerializer.INSTANCE);
   }

   public static final Unit resolveJsonBuilder(JsonBuilder jsonBuilder) {
      jsonBuilder.setIgnoreUnknownKeys(true);
      return Unit.INSTANCE;
   }

   public static final Json getJsonCodec() {
      return jsonCodec;
   }

   public static final Set getEntries() {
      return entries;
   }

   public static final Lazy[] getChildSerializers() {
      return childSerializers;
   }

   static {
      Lazy[] lazys = new Lazy[]{
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) SnakeMessage::createSerializer)),
         null,
         LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) SnakeMessage::createSerializerSecondary)),
         LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) SnakeMessage::createSerializerAlt))
      };
      childSerializers = lazys;
      String[] strs = new String[]{"state", "bye", "warp"};
      entries = SetsKt.setOf(strs);
   }

   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public static final class Serializer implements GeneratedSerializer {
      public static final SnakeMessage.Serializer INSTANCE = new SnakeMessage.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final void serializeTyped(Encoder encoder, SnakeMessage snakeMessage) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         SnakeMessage.writeSelf(snakeMessage, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      public final SnakeMessage deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         String str = null;
         int index = 0;
         String text = null;
         String text2 = null;
         boolean matched = false;
         boolean matched2 = false;
         boolean matched3 = false;
         String text3 = null;
         boolean matched4 = false;
         boolean matched5 = false;
         List list = null;
         boolean matched6 = false;
         List list2 = null;
         List list3 = null;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         Lazy[] childSerializers2 = SnakeMessage.getChildSerializers();
         if (compositeDecoder.decodeSequentially()) {
            str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
            idx |= 1;
            index = compositeDecoder.decodeIntElement(serialDescriptor, 1);
            idx |= 2;
            text = compositeDecoder.decodeStringElement(serialDescriptor, 2);
            idx |= 4;
            text2 = compositeDecoder.decodeStringElement(serialDescriptor, 3);
            idx |= 8;
            matched = compositeDecoder.decodeBooleanElement(serialDescriptor, 4);
            idx |= 16;
            matched2 = compositeDecoder.decodeBooleanElement(serialDescriptor, 5);
            idx |= 32;
            matched3 = compositeDecoder.decodeBooleanElement(serialDescriptor, 6);
            idx |= 64;
            text3 = compositeDecoder.decodeStringElement(serialDescriptor, 7);
            idx |= 128;
            matched4 = compositeDecoder.decodeBooleanElement(serialDescriptor, 8);
            idx |= 256;
            matched5 = compositeDecoder.decodeBooleanElement(serialDescriptor, 9);
            idx |= 512;
            list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 10, (DeserializationStrategy)childSerializers2[10].getValue(), list);
            idx |= 1024;
            matched6 = compositeDecoder.decodeBooleanElement(serialDescriptor, 11);
            idx |= 2048;
            list2 = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 12, (DeserializationStrategy)childSerializers2[12].getValue(), list2);
            idx |= 4096;
            list3 = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 13, (DeserializationStrategy)childSerializers2[13].getValue(), list3);
            idx |= 8192;
         } else {
            while (flag) {
               int index2 = compositeDecoder.decodeElementIndex(serialDescriptor);
               switch (index2) {
                  case -1:
                     flag = false;
                     break;
                  case 0:
                     str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
                     idx |= 1;
                     break;
                  case 1:
                     index = compositeDecoder.decodeIntElement(serialDescriptor, 1);
                     idx |= 2;
                     break;
                  case 2:
                     text = compositeDecoder.decodeStringElement(serialDescriptor, 2);
                     idx |= 4;
                     break;
                  case 3:
                     text2 = compositeDecoder.decodeStringElement(serialDescriptor, 3);
                     idx |= 8;
                     break;
                  case 4:
                     matched = compositeDecoder.decodeBooleanElement(serialDescriptor, 4);
                     idx |= 16;
                     break;
                  case 5:
                     matched2 = compositeDecoder.decodeBooleanElement(serialDescriptor, 5);
                     idx |= 32;
                     break;
                  case 6:
                     matched3 = compositeDecoder.decodeBooleanElement(serialDescriptor, 6);
                     idx |= 64;
                     break;
                  case 7:
                     text3 = compositeDecoder.decodeStringElement(serialDescriptor, 7);
                     idx |= 128;
                     break;
                  case 8:
                     matched4 = compositeDecoder.decodeBooleanElement(serialDescriptor, 8);
                     idx |= 256;
                     break;
                  case 9:
                     matched5 = compositeDecoder.decodeBooleanElement(serialDescriptor, 9);
                     idx |= 512;
                     break;
                  case 10:
                     list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 10, (DeserializationStrategy)childSerializers2[10].getValue(), list);
                     idx |= 1024;
                     break;
                  case 11:
                     matched6 = compositeDecoder.decodeBooleanElement(serialDescriptor, 11);
                     idx |= 2048;
                     break;
                  case 12:
                     list2 = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 12, (DeserializationStrategy)childSerializers2[12].getValue(), list2);
                     idx |= 4096;
                     break;
                  case 13:
                     list3 = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 13, (DeserializationStrategy)childSerializers2[13].getValue(), list3);
                     idx |= 8192;
                     break;
                  default:
                     throw new UnknownFieldException(index2);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new SnakeMessage(idx, str, index, text, text2, matched, matched2, matched3, text3, matched4, matched5, list, matched6, list2, list3, null);
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return DESCRIPTOR;
      }

      @Override
      public final KSerializer[] childSerializers() {
         Lazy[] childSerializers2 = SnakeMessage.getChildSerializers();
         return new KSerializer[]{
            StringSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            StringSerializer.INSTANCE,
            StringSerializer.INSTANCE,
            BooleanSerializer.INSTANCE,
            BooleanSerializer.INSTANCE,
            BooleanSerializer.INSTANCE,
            StringSerializer.INSTANCE,
            BooleanSerializer.INSTANCE,
            BooleanSerializer.INSTANCE,
            (KSerializer)childSerializers2[10].getValue(),
            BooleanSerializer.INSTANCE,
            (KSerializer)childSerializers2[12].getValue(),
            (KSerializer)childSerializers2[13].getValue()
         };
      }


      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serializeTyped(encoder, (SnakeMessage)obj);
      }

      @Override
      public Object deserialize(Decoder decoder) {
         return this.deserializeTyped(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
            "zip.nebula.client.feature.rift.SnakeMessage", INSTANCE, 14
         );
         pluginGeneratedSerialDescriptor.addElement("type", false);
         pluginGeneratedSerialDescriptor.addElement("v", true);
         pluginGeneratedSerialDescriptor.addElement("role", true);
         pluginGeneratedSerialDescriptor.addElement("server", true);
         pluginGeneratedSerialDescriptor.addElement("inRift", true);
         pluginGeneratedSerialDescriptor.addElement("inCave", true);
         pluginGeneratedSerialDescriptor.addElement("ready", true);
         pluginGeneratedSerialDescriptor.addElement("mode", true);
         pluginGeneratedSerialDescriptor.addElement("busy", true);
         pluginGeneratedSerialDescriptor.addElement("calming", true);
         pluginGeneratedSerialDescriptor.addElement("snake", true);
         pluginGeneratedSerialDescriptor.addElement("inPlace", true);
         pluginGeneratedSerialDescriptor.addElement("stand", true);
         pluginGeneratedSerialDescriptor.addElement("skip", true);
         DESCRIPTOR = pluginGeneratedSerialDescriptor;
      }
   }

   public static final class Companion {
      public Companion() {
      }

      public final List resolveItems(List list) {
         Iterable iterable = CollectionsKt.take(list, 64);
         Collection list2 = new ArrayList();

         for (Object item : iterable) {
            BlockPos pos = (BlockPos)item;
            Integer[] intVals = new Integer[]{pos.getX(), pos.getY(), pos.getZ()};
            Iterable iterable2 = CollectionsKt.listOf(intVals);
            CollectionsKt.addAll(list2, iterable2);
         }

         return (List)list2;
      }

      public final SnakeMessage resolveSnakeMessage(String str) {
         if (str.length() > 4096) {
            return null;
         } else {

            Object obj;
            try {
               obj = this;
               obj = KotlinResultUtils.of((SnakeMessage)SnakeMessage.getJsonCodec().decodeFromString(((SnakeMessage.Companion)obj).createSerializer(), str));
            } catch (Throwable throwable) {
               obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
            }

            SnakeMessage snakeMessage = (SnakeMessage)(KotlinResultUtils.isFailure(obj) ? null : obj);
            if (snakeMessage != null) {
               SnakeMessage snakeMessage2 = snakeMessage;
               snakeMessage = snakeMessage2.getV() == 1
                     && SnakeMessage.getEntries().contains(snakeMessage2.getType())
                     && snakeMessage2.getRole().length() <= 16
                     && snakeMessage2.getServer().length() <= 32
                     && snakeMessage2.getMode().length() <= 16
                     && snakeMessage2.getSnake().size() <= 192
                     && snakeMessage2.getSnake().size() % 3 == 0
                     && (snakeMessage2.getStand().isEmpty() || snakeMessage2.getStand().size() == 3)
                     && (snakeMessage2.getSkip().isEmpty() || snakeMessage2.getSkip().size() == 3)
                  ? snakeMessage2
                  : null;
            } else {
               snakeMessage = null;
            }

            return snakeMessage;
         }
      }

      public final KSerializer createSerializer() {
         return SnakeMessage.Serializer.INSTANCE;
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }

   public SnakeMessage(String str, String str2, String str3, boolean flag, boolean flag2, boolean flag3, String str4, boolean flag4, boolean flag5, java.util.List list, boolean flag6, java.util.List list2, java.util.List list3) {
      this(str, 0, str2, str3, flag, flag2, flag3, str4, flag4, flag5, list, flag6, list2, list3, 2, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public SnakeMessage(String str) {
      this(str, 0, (String) null, (String) null, false, false, false, (String) null, false, false, (java.util.List) null, false, (java.util.List) null, (java.util.List) null, 16382, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
