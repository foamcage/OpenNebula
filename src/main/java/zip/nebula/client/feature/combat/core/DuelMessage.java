package zip.nebula.client.feature.combat.core;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.List;
import java.util.Objects;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.LazyThreadSafetyMode;
import kotlin.collections.CollectionsKt;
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
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
@Serializable
public final class DuelMessage {
   public static final DuelMessage.Companion COMPANION = new DuelMessage.Companion(null);
   public final String type;
   public final String duelId;
   public final int v;
   public final String game;
   public final String name;
   public final int ply;
   public final String hash;
   public final int move;
   public final List moves;
   public final String reason;
   public static final Lazy[] childSerializers;

   @JvmStatic
   public static final void writeSelf(DuelMessage duelMessage, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      Lazy[] lazys = childSerializers;
      compositeEncoder.encodeStringElement(serialDescriptor, 0, duelMessage.type);
      compositeEncoder.encodeStringElement(serialDescriptor, 1, duelMessage.duelId);
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 2)) || (duelMessage.v != 1)) {
         compositeEncoder.encodeIntElement(serialDescriptor, 2, duelMessage.v);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 3)) || (!Objects.equals(duelMessage.game, ""))) {
         compositeEncoder.encodeStringElement(serialDescriptor, 3, duelMessage.game);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 4)) || (!Objects.equals(duelMessage.name, ""))) {
         compositeEncoder.encodeStringElement(serialDescriptor, 4, duelMessage.name);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 5)) || (duelMessage.ply != 0)) {
         compositeEncoder.encodeIntElement(serialDescriptor, 5, duelMessage.ply);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 6)) || (!Objects.equals(duelMessage.hash, ""))) {
         compositeEncoder.encodeStringElement(serialDescriptor, 6, duelMessage.hash);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 7)) || (duelMessage.move != -1)) {
         compositeEncoder.encodeIntElement(serialDescriptor, 7, duelMessage.move);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 8)) || (!Objects.equals(duelMessage.moves, CollectionsKt.emptyList()))) {
         compositeEncoder.encodeSerializableElement(serialDescriptor, 8, (SerializationStrategy)lazys[8].getValue(), duelMessage.moves);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 9)) || (!Objects.equals(duelMessage.reason, ""))) {
         compositeEncoder.encodeStringElement(serialDescriptor, 9, duelMessage.reason);
      }
   }

   public final int getV() {
      return this.v;
   }

   public final List getMoves() {
      return this.moves;
   }

   public final String getReason() {
      return this.reason;
   }

   public final String getDuelId() {
      return this.duelId;
   }

   public final String getType() {
      return this.type;
   }

   public static final KSerializer createSerializer() {
      return new ArrayListSerializer(IntSerializer.INSTANCE);
   }

   public final int getPly() {
      return this.ply;
   }

   public final int getMove() {
      return this.move;
   }

   public static final Lazy[] getChildSerializers() {
      return childSerializers;
   }

   public DuelMessage(
      int idx,
      String type2,
      String duelId2,
      int index,
      String str,
      String str2,
      int offset,
      String str3,
      int step,
      List list,
      String str4,
      SerializationConstructorMarker serializationMarker
   ) {
      if (3 != (3 & idx)) {
         PluginExceptionsKt.throwMissingFieldException(idx, 3, DuelMessage.Serializer.INSTANCE.getDescriptor());
      }

      super();
      this.type = type2;
      this.duelId = duelId2;
      if ((idx & 4) == 0) {
         this.v = 1;
      } else {
         this.v = index;
      }

      if ((idx & 8) == 0) {
         this.game = "";
      } else {
         this.game = str;
      }

      if ((idx & 16) == 0) {
         this.name = "";
      } else {
         this.name = str2;
      }

      if ((idx & 32) == 0) {
         this.ply = 0;
      } else {
         this.ply = offset;
      }

      if ((idx & 64) == 0) {
         this.hash = "";
      } else {
         this.hash = str3;
      }

      if ((idx & 128) == 0) {
         this.move = -1;
      } else {
         this.move = step;
      }

      if ((idx & 256) == 0) {
         this.moves = CollectionsKt.emptyList();
      } else {
         this.moves = list;
      }

      if ((idx & 512) == 0) {
         this.reason = "";
      } else {
         this.reason = str4;
      }
   }

   public DuelMessage(String type2, String duelId2, int v2, String game2, String name2, int ply2, String hash2, int move2, List moves2, String reason2) {
      super();
      this.type = type2;
      this.duelId = duelId2;
      this.v = v2;
      this.game = game2;
      this.name = name2;
      this.ply = ply2;
      this.hash = hash2;
      this.move = move2;
      this.moves = moves2;
      this.reason = reason2;
   }

   public DuelMessage(
      String str,
      String str2,
      int idx,
      String str3,
      String str4,
      int index,
      String str5,
      int offset,
      List list,
      String str6,
      int step,
      DefaultConstructorMarker defaultMarker
   ) {
      if ((step & 4) != 0) {
         idx = 1;
      }

      if ((step & 8) != 0) {
         str3 = "";
      }

      if ((step & 16) != 0) {
         str4 = "";
      }

      if ((step & 32) != 0) {
         index = 0;
      }

      if ((step & 64) != 0) {
         str5 = "";
      }

      if ((step & 128) != 0) {
         offset = -1;
      }

      if ((step & 256) != 0) {
         list = CollectionsKt.emptyList();
      }

      if ((step & 512) != 0) {
         str6 = "";
      }

      this(str, str2, idx, str3, str4, index, str5, offset, list, str6);
   }

   static {
      Lazy[] lazys = new Lazy[]{
         null, null, null, null, null, null, null, null, LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) DuelMessage::createSerializer)), null
      };
      childSerializers = lazys;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof DuelMessage)) {
         return false;
      } else {
         DuelMessage duelMessage = (DuelMessage)other;
         if (!Objects.equals(this.type, duelMessage.type)) {
            return false;
         } else if (!Objects.equals(this.duelId, duelMessage.duelId)) {
            return false;
         } else if (this.v != duelMessage.v) {
            return false;
         } else if (!Objects.equals(this.game, duelMessage.game)) {
            return false;
         } else if (!Objects.equals(this.name, duelMessage.name)) {
            return false;
         } else if (this.ply != duelMessage.ply) {
            return false;
         } else if (!Objects.equals(this.hash, duelMessage.hash)) {
            return false;
         } else if (this.move != duelMessage.move) {
            return false;
         } else {
            return (Objects.equals(this.moves, duelMessage.moves)) && (Objects.equals(this.reason, duelMessage.reason));
         }
      }
   }

   @Override
   public String toString() {
      String reason2 = this.reason;
      List moves2 = this.moves;
      int move2 = this.move;
      String hash2 = this.hash;
      int ply2 = this.ply;
      String name2 = this.name;
      String game2 = this.game;
      int v2 = this.v;
      String duelId2 = this.duelId;
      String type2 = this.type;
      return "DuelMessage(type="
         + type2
         + ", duelId="
         + duelId2
         + ", v="
         + v2
         + ", game="
         + game2
         + ", name="
         + name2
         + ", ply="
         + ply2
         + ", hash="
         + hash2
         + ", move="
         + move2
         + ", moves="
         + moves2
         + ", reason="
         + reason2
         + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.type.hashCode();
      idx = idx * 31 + this.duelId.hashCode();
      idx = idx * 31 + Integer.hashCode(this.v);
      idx = idx * 31 + this.game.hashCode();
      idx = idx * 31 + this.name.hashCode();
      idx = idx * 31 + Integer.hashCode(this.ply);
      idx = idx * 31 + this.hash.hashCode();
      idx = idx * 31 + Integer.hashCode(this.move);
      idx = idx * 31 + this.moves.hashCode();
      return idx * 31 + this.reason.hashCode();
   }

   public final String getHash() {
      return this.hash;
   }

   public final String getGame() {
      return this.game;
   }

   public final String getName() {
      return this.name;
   }

   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public static final class Serializer implements GeneratedSerializer {
      public static final DuelMessage.Serializer INSTANCE = new DuelMessage.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final void serializeTyped(Encoder encoder, DuelMessage duelMessage) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         DuelMessage.writeSelf(duelMessage, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      public final DuelMessage deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         String str = null;
         String text = null;
         int index = 0;
         String text2 = null;
         String text3 = null;
         int index2 = 0;
         String text4 = null;
         int index3 = 0;
         List list = null;
         String text5 = null;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         Lazy[] childSerializers2 = DuelMessage.getChildSerializers();
         if (compositeDecoder.decodeSequentially()) {
            str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
            idx |= 1;
            text = compositeDecoder.decodeStringElement(serialDescriptor, 1);
            idx |= 2;
            index = compositeDecoder.decodeIntElement(serialDescriptor, 2);
            idx |= 4;
            text2 = compositeDecoder.decodeStringElement(serialDescriptor, 3);
            idx |= 8;
            text3 = compositeDecoder.decodeStringElement(serialDescriptor, 4);
            idx |= 16;
            index2 = compositeDecoder.decodeIntElement(serialDescriptor, 5);
            idx |= 32;
            text4 = compositeDecoder.decodeStringElement(serialDescriptor, 6);
            idx |= 64;
            index3 = compositeDecoder.decodeIntElement(serialDescriptor, 7);
            idx |= 128;
            list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 8, (DeserializationStrategy)childSerializers2[8].getValue(), list);
            idx |= 256;
            text5 = compositeDecoder.decodeStringElement(serialDescriptor, 9);
            idx |= 512;
         } else {
            while (flag) {
               int index4 = compositeDecoder.decodeElementIndex(serialDescriptor);
               switch (index4) {
                  case -1:
                     flag = false;
                     break;
                  case 0:
                     str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
                     idx |= 1;
                     break;
                  case 1:
                     text = compositeDecoder.decodeStringElement(serialDescriptor, 1);
                     idx |= 2;
                     break;
                  case 2:
                     index = compositeDecoder.decodeIntElement(serialDescriptor, 2);
                     idx |= 4;
                     break;
                  case 3:
                     text2 = compositeDecoder.decodeStringElement(serialDescriptor, 3);
                     idx |= 8;
                     break;
                  case 4:
                     text3 = compositeDecoder.decodeStringElement(serialDescriptor, 4);
                     idx |= 16;
                     break;
                  case 5:
                     index2 = compositeDecoder.decodeIntElement(serialDescriptor, 5);
                     idx |= 32;
                     break;
                  case 6:
                     text4 = compositeDecoder.decodeStringElement(serialDescriptor, 6);
                     idx |= 64;
                     break;
                  case 7:
                     index3 = compositeDecoder.decodeIntElement(serialDescriptor, 7);
                     idx |= 128;
                     break;
                  case 8:
                     list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 8, (DeserializationStrategy)childSerializers2[8].getValue(), list);
                     idx |= 256;
                     break;
                  case 9:
                     text5 = compositeDecoder.decodeStringElement(serialDescriptor, 9);
                     idx |= 512;
                     break;
                  default:
                     throw new UnknownFieldException(index4);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new DuelMessage(idx, str, text, index, text2, text3, index2, text4, index3, list, text5, null);
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return DESCRIPTOR;
      }

      @Override
      public final KSerializer[] childSerializers() {
         Lazy[] childSerializers2 = DuelMessage.getChildSerializers();
         return new KSerializer[]{
            StringSerializer.INSTANCE,
            StringSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            StringSerializer.INSTANCE,
            StringSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            StringSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            (KSerializer)childSerializers2[8].getValue(),
            StringSerializer.INSTANCE
         };
      }


      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serializeTyped(encoder, (DuelMessage)obj);
      }

      @Override
      public Object deserialize(Decoder decoder) {
         return this.deserializeTyped(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
            "zip.nebula.client.feature.combat.DuelMessage", INSTANCE, 10
         );
         pluginGeneratedSerialDescriptor.addElement("type", false);
         pluginGeneratedSerialDescriptor.addElement("duelId", false);
         pluginGeneratedSerialDescriptor.addElement("v", true);
         pluginGeneratedSerialDescriptor.addElement("game", true);
         pluginGeneratedSerialDescriptor.addElement("name", true);
         pluginGeneratedSerialDescriptor.addElement("ply", true);
         pluginGeneratedSerialDescriptor.addElement("hash", true);
         pluginGeneratedSerialDescriptor.addElement("move", true);
         pluginGeneratedSerialDescriptor.addElement("moves", true);
         pluginGeneratedSerialDescriptor.addElement("reason", true);
         DESCRIPTOR = pluginGeneratedSerialDescriptor;
      }
   }

   public static final class Companion {
      public Companion() {
      }

      public final KSerializer createSerializer() {
         return DuelMessage.Serializer.INSTANCE;
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }

   public DuelMessage(String str, String str2, int idx, String str3, int index) {
      this(str, str2, 0, (String) null, (String) null, idx, str3, index, (java.util.List) null, (String) null, 796, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public DuelMessage(String str, String str2, int idx, String str3, java.util.List list) {
      this(str, str2, 0, (String) null, (String) null, idx, str3, 0, list, (String) null, 668, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public DuelMessage(String str, String str2) {
      this(str, str2, 0, (String) null, (String) null, 0, (String) null, 0, (java.util.List) null, (String) null, 1020, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public DuelMessage(String str, String str2, String str3) {
      this(str, str2, 0, str3, (String) null, 0, (String) null, 0, (java.util.List) null, (String) null, 1012, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public DuelMessage(String str, String str2, java.util.List list, String str3) {
      this(str, str2, 0, (String) null, (String) null, 0, (String) null, 0, list, str3, 252, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public DuelMessage(String str, String str2, String str3, String str4) {
      this(str, str2, 0, str3, str4, 0, (String) null, 0, (java.util.List) null, (String) null, 996, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
