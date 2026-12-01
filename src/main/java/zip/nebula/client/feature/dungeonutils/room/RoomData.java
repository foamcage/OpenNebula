package zip.nebula.client.feature.dungeonutils.room;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.List;
import java.util.Objects;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.LazyThreadSafetyMode;
import kotlin.collections.CollectionsKt;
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
import kotlinx.serialization.internal.EnumsKt;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
import zip.nebula.client.util.io.BlockPosSerializer;
@Serializable
public final class RoomData {
   public static final RoomData.Companion COMPANION;
   public final String name;
   public DungeonRoomCategory type;
   public final List cores;
   public final int crypts;
   public final int secrets;
   public final int trappedChests;
   public final String shape;
   public final RoomData.SecretDetails secretDetails;
   public final RoomData.SecretCoords secretCoords;
   public final int reviveStones;
   @JvmField
   public static final int count;
   @JvmField
   public static final Lazy[] childSerializers;

   public RoomData(
      String name2, DungeonRoomCategory type2, List cores2, int crypts2, int secrets2, int trappedChests2, String shape2, RoomData.SecretDetails secretDetails2, RoomData.SecretCoords secretCoords2, int reviveStones2
   ) {
      this.name = name2;
      this.type = type2;
      this.cores = cores2;
      this.crypts = crypts2;
      this.secrets = secrets2;
      this.trappedChests = trappedChests2;
      this.shape = shape2;
      this.secretDetails = secretDetails2;
      this.secretCoords = secretCoords2;
      this.reviveStones = reviveStones2;
   }

   public RoomData(
      String str,
      DungeonRoomCategory dungeonRoomCategory,
      List list,
      int idx,
      int index,
      int offset,
      String str2,
      RoomData.SecretDetails secretDetails2,
      RoomData.SecretCoords secretCoords2,
      int step,
      int cursor,
      DefaultConstructorMarker defaultMarker
   ) {
      if ((cursor & 8) != 0) {
         idx = 0;
      }

      if ((cursor & 16) != 0) {
         index = 0;
      }

      if ((cursor & 32) != 0) {
         offset = 0;
      }

      if ((cursor & 64) != 0) {
         str2 = "Unknown";
      }

      if ((cursor & 128) != 0) {
         secretDetails2 = new RoomData.SecretDetails(0, 0, 0, 0, 0, 31, (DefaultConstructorMarker)null);
      }

      if ((cursor & 256) != 0) {
         secretCoords2 = new RoomData.SecretCoords(null, null, null, null, null, 31, null);
      }

      if ((cursor & 512) != 0) {
         step = 0;
      }

      this(str, dungeonRoomCategory, list, idx, index, offset, str2, secretDetails2, secretCoords2, step);
   }

   public final String getName() {
      return this.name;
   }

   public final DungeonRoomCategory getType() {
      return this.type;
   }

   public final void setType(DungeonRoomCategory type2) {
      this.type = type2;
   }

   public final List getCores() {
      return this.cores;
   }

   public final int getCrypts() {
      return this.crypts;
   }

   public final int getSecrets() {
      return this.secrets;
   }

   public final int getTrappedChests() {
      return this.trappedChests;
   }

   public final String getShape() {
      return this.shape;
   }

   public final RoomData.SecretCoords getSecretCoords() {
      return this.secretCoords;
   }

   public final int getCount() {
      String shape2 = this.shape;
      switch (shape2.hashCode()) {
         case 76:
            if (shape2.equals("L")) {
               return 3;
            }
            break;
         case 50858:
            if (shape2.equals("1x1")) {
               return 1;
            }
            break;
         case 50859:
            if (shape2.equals("1x2")) {
               return 2;
            }
            break;
         case 50860:
            if (shape2.equals("1x3")) {
               return 3;
            }
            break;
         case 50861:
            if (shape2.equals("1x4")) {
               return 4;
            }
            break;
         case 51820:
            if (shape2.equals("2x2")) {
               return 4;
            }
      }

      return 0;
   }

   @Override
   public String toString() {
      int reviveStones2 = this.reviveStones;
      RoomData.SecretCoords secretCoords2 = this.secretCoords;
      RoomData.SecretDetails secretDetails2 = this.secretDetails;
      String shape2 = this.shape;
      int trappedChests2 = this.trappedChests;
      int secrets2 = this.secrets;
      int crypts2 = this.crypts;
      List cores2 = this.cores;
      DungeonRoomCategory type2 = this.type;
      String name2 = this.name;
      return "RoomData(name="
         + name2
         + ", type="
         + type2
         + ", cores="
         + cores2
         + ", crypts="
         + crypts2
         + ", secrets="
         + secrets2
         + ", trappedChests="
         + trappedChests2
         + ", shape="
         + shape2
         + ", secretDetails="
         + secretDetails2
         + ", secretCoords="
         + secretCoords2
         + ", reviveStones="
         + reviveStones2
         + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.name.hashCode();
      idx = idx * 31 + this.type.hashCode();
      idx = idx * 31 + this.cores.hashCode();
      idx = idx * 31 + Integer.hashCode(this.crypts);
      idx = idx * 31 + Integer.hashCode(this.secrets);
      idx = idx * 31 + Integer.hashCode(this.trappedChests);
      idx = idx * 31 + this.shape.hashCode();
      idx = idx * 31 + this.secretDetails.hashCode();
      idx = idx * 31 + this.secretCoords.hashCode();
      return idx * 31 + Integer.hashCode(this.reviveStones);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof RoomData)) {
         return false;
      } else {
         RoomData roomData = (RoomData)other;
         if (!Objects.equals(this.name, roomData.name)) {
            return false;
         } else if (this.type != roomData.type) {
            return false;
         } else if (!Objects.equals(this.cores, roomData.cores)) {
            return false;
         } else if (this.crypts != roomData.crypts) {
            return false;
         } else if (this.secrets != roomData.secrets) {
            return false;
         } else if (this.trappedChests != roomData.trappedChests) {
            return false;
         } else if (!Objects.equals(this.shape, roomData.shape)) {
            return false;
         } else if (!Objects.equals(this.secretDetails, roomData.secretDetails)) {
            return false;
         } else {
            return (Objects.equals(this.secretCoords, roomData.secretCoords)) && (this.reviveStones == roomData.reviveStones);
         }
      }
   }

   @JvmStatic
   public static final void writeSelf(RoomData roomData, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      Lazy[] lazys = childSerializers;
      compositeEncoder.encodeStringElement(serialDescriptor, 0, roomData.name);
      compositeEncoder.encodeSerializableElement(serialDescriptor, 1, (SerializationStrategy)lazys[1].getValue(), roomData.type);
      compositeEncoder.encodeSerializableElement(serialDescriptor, 2, (SerializationStrategy)lazys[2].getValue(), roomData.cores);
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 3)) || (roomData.crypts != 0)) {
         compositeEncoder.encodeIntElement(serialDescriptor, 3, roomData.crypts);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 4)) || (roomData.secrets != 0)) {
         compositeEncoder.encodeIntElement(serialDescriptor, 4, roomData.secrets);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 5)) || (roomData.trappedChests != 0)) {
         compositeEncoder.encodeIntElement(serialDescriptor, 5, roomData.trappedChests);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 6)) || (!Objects.equals(roomData.shape, "Unknown"))) {
         compositeEncoder.encodeStringElement(serialDescriptor, 6, roomData.shape);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 7)) || (!Objects.equals(roomData.secretDetails, new RoomData.SecretDetails(0, 0, 0, 0, 0, 31, (DefaultConstructorMarker)null)))) {
         compositeEncoder.encodeSerializableElement(serialDescriptor, 7, RoomData.SecretDetails.Serializer.INSTANCE, roomData.secretDetails);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 8)) || (!Objects.equals(roomData.secretCoords, new RoomData.SecretCoords(null, null, null, null, null, 31, null)))) {
         compositeEncoder.encodeSerializableElement(serialDescriptor, 8, RoomData.SecretCoords.Serializer.INSTANCE, roomData.secretCoords);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 9)) || (roomData.reviveStones != 0)) {
         compositeEncoder.encodeIntElement(serialDescriptor, 9, roomData.reviveStones);
      }
   }

   public RoomData(
      int idx,
      String name2,
      DungeonRoomCategory type2,
      List cores2,
      int index,
      int offset,
      int step,
      String str,
      RoomData.SecretDetails secretDetails2,
      RoomData.SecretCoords secretCoords2,
      int cursor,
      SerializationConstructorMarker serializationMarker
   ) {
      if (7 != (7 & idx)) {
         PluginExceptionsKt.throwMissingFieldException(idx, 7, RoomData.Serializer.INSTANCE.getDescriptor());
      }

      super();
      this.name = name2;
      this.type = type2;
      this.cores = cores2;
      if ((idx & 8) == 0) {
         this.crypts = 0;
      } else {
         this.crypts = index;
      }

      if ((idx & 16) == 0) {
         this.secrets = 0;
      } else {
         this.secrets = offset;
      }

      if ((idx & 32) == 0) {
         this.trappedChests = 0;
      } else {
         this.trappedChests = step;
      }

      if ((idx & 64) == 0) {
         this.shape = "Unknown";
      } else {
         this.shape = str;
      }

      if ((idx & 128) == 0) {
         this.secretDetails = new RoomData.SecretDetails(0, 0, 0, 0, 0, 31, (DefaultConstructorMarker)null);
      } else {
         this.secretDetails = secretDetails2;
      }

      if ((idx & 256) == 0) {
         this.secretCoords = new RoomData.SecretCoords(null, null, null, null, null, 31, null);
      } else {
         this.secretCoords = secretCoords2;
      }

      if ((idx & 512) == 0) {
         this.reviveStones = 0;
      } else {
         this.reviveStones = cursor;
      }
   }

   public static final KSerializer createSerializer() {
      return EnumsKt.createSimpleEnumSerializer("zip.nebula.client.feature.dungeonutils.DungeonRoomCategory", DungeonRoomCategory.values());
   }

   public static final KSerializer createSerializerSecondary() {
      return new ArrayListSerializer(IntSerializer.INSTANCE);
   }

   public static final Lazy[] getChildSerializers() {
      return childSerializers;
   }

   static {

      COMPANION = new RoomData.Companion(null);
      count = 8;
      Lazy[] lazys = new Lazy[]{
         null,
         LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) RoomData::createSerializer)),
         LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) RoomData::createSerializerSecondary)),
         null,
         null,
         null,
         null,
         null,
         null,
         null
      };
      childSerializers = lazys;
   }



   @Serializable
   public static final class SecretDetails {
      public final int redstoneKey;
      public final int wither;
      public final int bat;
      public final int item;
      public final int chest;

      public SecretDetails(int redstoneKey2, int wither2, int bat2, int item2, int chest2) {
         this.redstoneKey = redstoneKey2;
         this.wither = wither2;
         this.bat = bat2;
         this.item = item2;
         this.chest = chest2;
      }

      public SecretDetails(int idx, int index, int offset, int step, int cursor, int limit, DefaultConstructorMarker defaultMarker) {
         if ((limit & 1) != 0) {
            idx = 0;
         }

         if ((limit & 2) != 0) {
            index = 0;
         }

         if ((limit & 4) != 0) {
            offset = 0;
         }

         if ((limit & 8) != 0) {
            step = 0;
         }

         if ((limit & 16) != 0) {
            cursor = 0;
         }

         this(idx, index, offset, step, cursor);
      }

      @Override
      public String toString() {
         int chest2 = this.chest;
         int item2 = this.item;
         int bat2 = this.bat;
         int wither2 = this.wither;
         int redstoneKey2 = this.redstoneKey;
         return "SecretDetails(redstoneKey=" + redstoneKey2 + ", wither=" + wither2 + ", bat=" + bat2 + ", item=" + item2 + ", chest=" + chest2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = Integer.hashCode(this.redstoneKey);
         idx = idx * 31 + Integer.hashCode(this.wither);
         idx = idx * 31 + Integer.hashCode(this.bat);
         idx = idx * 31 + Integer.hashCode(this.item);
         return idx * 31 + Integer.hashCode(this.chest);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof RoomData.SecretDetails)) {
            return false;
         } else {
            RoomData.SecretDetails secretDetails2 = (RoomData.SecretDetails)other;
            if (this.redstoneKey != secretDetails2.redstoneKey) {
               return false;
            } else if (this.wither != secretDetails2.wither) {
               return false;
            } else if (this.bat != secretDetails2.bat) {
               return false;
            } else {
               return !(this.item != secretDetails2.item) && (this.chest == secretDetails2.chest);
            }
         }
      }

      @JvmStatic
      public static final void writeSelf(RoomData.SecretDetails secretDetails2, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 0)) || (secretDetails2.redstoneKey != 0)) {
            compositeEncoder.encodeIntElement(serialDescriptor, 0, secretDetails2.redstoneKey);
         }

         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 1)) || (secretDetails2.wither != 0)) {
            compositeEncoder.encodeIntElement(serialDescriptor, 1, secretDetails2.wither);
         }

         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 2)) || (secretDetails2.bat != 0)) {
            compositeEncoder.encodeIntElement(serialDescriptor, 2, secretDetails2.bat);
         }

         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 3)) || (secretDetails2.item != 0)) {
            compositeEncoder.encodeIntElement(serialDescriptor, 3, secretDetails2.item);
         }

         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 4)) || (secretDetails2.chest != 0)) {
            compositeEncoder.encodeIntElement(serialDescriptor, 4, secretDetails2.chest);
         }
      }

      public SecretDetails(int idx, int index, int offset, int step, int cursor, int limit, SerializationConstructorMarker serializationMarker) {
         if ((0 & idx) != 0) {
            PluginExceptionsKt.throwMissingFieldException(idx, 0, RoomData.SecretDetails.Serializer.INSTANCE.getDescriptor());
         }

         super();
         if ((idx & 1) == 0) {
            this.redstoneKey = 0;
         } else {
            this.redstoneKey = index;
         }

         if ((idx & 2) == 0) {
            this.wither = 0;
         } else {
            this.wither = offset;
         }

         if ((idx & 4) == 0) {
            this.bat = 0;
         } else {
            this.bat = step;
         }

         if ((idx & 8) == 0) {
            this.item = 0;
         } else {
            this.item = cursor;
         }

         if ((idx & 16) == 0) {
            this.chest = 0;
         } else {
            this.chest = limit;
         }
      }

      public SecretDetails() {
         this(0, 0, 0, 0, 0, 31, (DefaultConstructorMarker)null);
      }

      @Deprecated(
         message = "This synthesized declaration should not be used directly",
         level = DeprecationLevel.HIDDEN
      )
      public static final class Serializer implements GeneratedSerializer {
         public static final RoomData.SecretDetails.Serializer INSTANCE = new RoomData.SecretDetails.Serializer();
         public static final SerialDescriptor DESCRIPTOR;

         public final void serializeTyped(Encoder encoder, RoomData.SecretDetails secretDetails2) {
            SerialDescriptor serialDescriptor = DESCRIPTOR;
            CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
            RoomData.SecretDetails.writeSelf(secretDetails2, compositeEncoder, serialDescriptor);
            compositeEncoder.endStructure(serialDescriptor);
         }

         public final RoomData.SecretDetails deserializeTyped(Decoder decoder) {
            SerialDescriptor serialDescriptor = DESCRIPTOR;
            boolean flag = true;
            int idx = 0;
            int index = 0;
            int index2 = 0;
            int index3 = 0;
            int index4 = 0;
            int index5 = 0;
            CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
            if (compositeDecoder.decodeSequentially()) {
               index = compositeDecoder.decodeIntElement(serialDescriptor, 0);
               idx |= 1;
               index2 = compositeDecoder.decodeIntElement(serialDescriptor, 1);
               idx |= 2;
               index3 = compositeDecoder.decodeIntElement(serialDescriptor, 2);
               idx |= 4;
               index4 = compositeDecoder.decodeIntElement(serialDescriptor, 3);
               idx |= 8;
               index5 = compositeDecoder.decodeIntElement(serialDescriptor, 4);
               idx |= 16;
            } else {
               while (flag) {
                  int index6 = compositeDecoder.decodeElementIndex(serialDescriptor);
                  switch (index6) {
                     case -1:
                        flag = false;
                        break;
                     case 0:
                        index = compositeDecoder.decodeIntElement(serialDescriptor, 0);
                        idx |= 1;
                        break;
                     case 1:
                        index2 = compositeDecoder.decodeIntElement(serialDescriptor, 1);
                        idx |= 2;
                        break;
                     case 2:
                        index3 = compositeDecoder.decodeIntElement(serialDescriptor, 2);
                        idx |= 4;
                        break;
                     case 3:
                        index4 = compositeDecoder.decodeIntElement(serialDescriptor, 3);
                        idx |= 8;
                        break;
                     case 4:
                        index5 = compositeDecoder.decodeIntElement(serialDescriptor, 4);
                        idx |= 16;
                        break;
                     default:
                        throw new UnknownFieldException(index6);
                  }
               }
            }

            compositeDecoder.endStructure(serialDescriptor);
            return new RoomData.SecretDetails(idx, index, index2, index3, index4, index5, (kotlinx.serialization.internal.SerializationConstructorMarker)null);
         }

         @Override
         public final SerialDescriptor getDescriptor() {
            return DESCRIPTOR;
         }

         @Override
         public final KSerializer[] childSerializers() {
            return new KSerializer[]{IntSerializer.INSTANCE, IntSerializer.INSTANCE, IntSerializer.INSTANCE, IntSerializer.INSTANCE, IntSerializer.INSTANCE};
         }


         @Override
         public void serialize(Encoder encoder, Object obj) {
            this.serializeTyped(encoder, (RoomData.SecretDetails)obj);
         }

         @Override
         public Object deserialize(Decoder decoder) {
            return this.deserializeTyped(decoder);
         }

         static {
            PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
               "zip.nebula.client.modules.impl.dungeons.scanner.core.RoomData.SecretDetails", INSTANCE, 5
            );
            pluginGeneratedSerialDescriptor.addElement("redstoneKey", true);
            pluginGeneratedSerialDescriptor.addElement("wither", true);
            pluginGeneratedSerialDescriptor.addElement("bat", true);
            pluginGeneratedSerialDescriptor.addElement("item", true);
            pluginGeneratedSerialDescriptor.addElement("chest", true);
            DESCRIPTOR = pluginGeneratedSerialDescriptor;
         }
      }

   }

   public static final class Companion {
      public Companion() {
      }

      public final RoomData resolveUnknown(DungeonRoomCategory dungeonRoomCategory) {
         return new RoomData("Unknown", dungeonRoomCategory, CollectionsKt.emptyList(), 0, 0, 0);
      }

      public final KSerializer createSerializer() {
         return RoomData.Serializer.INSTANCE;
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }

   @Serializable
   public static final class SecretCoords {
      public final List redstoneKey;
      public final List wither;
      public final List bat;
      public final List item;
      public final List chest;
      @JvmField
      public static final Lazy[] childSerializers;

      public SecretCoords(List redstoneKey2, List wither2, List bat2, List item2, List chest2) {
         this.redstoneKey = redstoneKey2;
         this.wither = wither2;
         this.bat = bat2;
         this.item = item2;
         this.chest = chest2;
      }

      public SecretCoords(List list, List list2, List list3, List list4, List list5, int idx, DefaultConstructorMarker defaultMarker) {
         if ((idx & 1) != 0) {
            list = CollectionsKt.emptyList();
         }

         if ((idx & 2) != 0) {
            list2 = CollectionsKt.emptyList();
         }

         if ((idx & 4) != 0) {
            list3 = CollectionsKt.emptyList();
         }

         if ((idx & 8) != 0) {
            list4 = CollectionsKt.emptyList();
         }

         if ((idx & 16) != 0) {
            list5 = CollectionsKt.emptyList();
         }

         this(list, list2, list3, list4, list5);
      }

      public final List getRedstoneKey() {
         return this.redstoneKey;
      }

      public final List getWither() {
         return this.wither;
      }

      public final List getBat() {
         return this.bat;
      }

      public final List getItem() {
         return this.item;
      }

      public final List getChest() {
         return this.chest;
      }

      @Override
      public String toString() {
         List chest2 = this.chest;
         List item2 = this.item;
         List bat2 = this.bat;
         List wither2 = this.wither;
         List redstoneKey2 = this.redstoneKey;
         return "SecretCoords(redstoneKey=" + redstoneKey2 + ", wither=" + wither2 + ", bat=" + bat2 + ", item=" + item2 + ", chest=" + chest2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.redstoneKey.hashCode();
         idx = idx * 31 + this.wither.hashCode();
         idx = idx * 31 + this.bat.hashCode();
         idx = idx * 31 + this.item.hashCode();
         return idx * 31 + this.chest.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof RoomData.SecretCoords)) {
            return false;
         } else {
            RoomData.SecretCoords secretCoords2 = (RoomData.SecretCoords)other;
            if (!Objects.equals(this.redstoneKey, secretCoords2.redstoneKey)) {
               return false;
            } else if (!Objects.equals(this.wither, secretCoords2.wither)) {
               return false;
            } else if (!Objects.equals(this.bat, secretCoords2.bat)) {
               return false;
            } else {
               return (Objects.equals(this.item, secretCoords2.item)) && (Objects.equals(this.chest, secretCoords2.chest));
            }
         }
      }

      @JvmStatic
      public static final void writeSelf(RoomData.SecretCoords secretCoords2, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
         Lazy[] lazys = childSerializers;
         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 0)) || (!Objects.equals(secretCoords2.redstoneKey, CollectionsKt.emptyList()))) {
            compositeEncoder.encodeSerializableElement(serialDescriptor, 0, (SerializationStrategy)lazys[0].getValue(), secretCoords2.redstoneKey);
         }

         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 1)) || (!Objects.equals(secretCoords2.wither, CollectionsKt.emptyList()))) {
            compositeEncoder.encodeSerializableElement(serialDescriptor, 1, (SerializationStrategy)lazys[1].getValue(), secretCoords2.wither);
         }

         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 2)) || (!Objects.equals(secretCoords2.bat, CollectionsKt.emptyList()))) {
            compositeEncoder.encodeSerializableElement(serialDescriptor, 2, (SerializationStrategy)lazys[2].getValue(), secretCoords2.bat);
         }

         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 3)) || (!Objects.equals(secretCoords2.item, CollectionsKt.emptyList()))) {
            compositeEncoder.encodeSerializableElement(serialDescriptor, 3, (SerializationStrategy)lazys[3].getValue(), secretCoords2.item);
         }

         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 4)) || (!Objects.equals(secretCoords2.chest, CollectionsKt.emptyList()))) {
            compositeEncoder.encodeSerializableElement(serialDescriptor, 4, (SerializationStrategy)lazys[4].getValue(), secretCoords2.chest);
         }
      }

      public SecretCoords(int idx, List list, List list2, List list3, List list4, List list5, SerializationConstructorMarker serializationMarker) {
         if ((0 & idx) != 0) {
            PluginExceptionsKt.throwMissingFieldException(idx, 0, RoomData.SecretCoords.Serializer.INSTANCE.getDescriptor());
         }

         super();
         if ((idx & 1) == 0) {
            this.redstoneKey = CollectionsKt.emptyList();
         } else {
            this.redstoneKey = list;
         }

         if ((idx & 2) == 0) {
            this.wither = CollectionsKt.emptyList();
         } else {
            this.wither = list2;
         }

         if ((idx & 4) == 0) {
            this.bat = CollectionsKt.emptyList();
         } else {
            this.bat = list3;
         }

         if ((idx & 8) == 0) {
            this.item = CollectionsKt.emptyList();
         } else {
            this.item = list4;
         }

         if ((idx & 16) == 0) {
            this.chest = CollectionsKt.emptyList();
         } else {
            this.chest = list5;
         }
      }

      public SecretCoords() {
         this(null, null, null, null, null, 31, null);
      }

      public static final KSerializer createSerializer() {
         return new ArrayListSerializer(BlockPosSerializer.INSTANCE);
      }

      public static final KSerializer createSerializerSecondary() {
         return new ArrayListSerializer(BlockPosSerializer.INSTANCE);
      }

      public static final KSerializer createSerializerAlt() {
         return new ArrayListSerializer(BlockPosSerializer.INSTANCE);
      }

      public static final KSerializer createSerializerFallback() {
         return new ArrayListSerializer(BlockPosSerializer.INSTANCE);
      }

      public static final KSerializer createSerializerExtra() {
         return new ArrayListSerializer(BlockPosSerializer.INSTANCE);
      }

      public static final Lazy[] getChildSerializers() {
         return childSerializers;
      }

      static {
         Lazy[] lazys = new Lazy[]{
            LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) RoomData.SecretCoords::createSerializer)),
            LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) RoomData.SecretCoords::createSerializerSecondary)),
            LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) RoomData.SecretCoords::createSerializerAlt)),
            LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) RoomData.SecretCoords::createSerializerFallback)),
            LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) RoomData.SecretCoords::createSerializerExtra))
         };
         childSerializers = lazys;
      }


      @Deprecated(
         message = "This synthesized declaration should not be used directly",
         level = DeprecationLevel.HIDDEN
      )
      public static final class Serializer implements GeneratedSerializer {
         public static final RoomData.SecretCoords.Serializer INSTANCE = new RoomData.SecretCoords.Serializer();
         public static final SerialDescriptor DESCRIPTOR;

         public final void serializeTyped(Encoder encoder, RoomData.SecretCoords secretCoords2) {
            SerialDescriptor serialDescriptor = DESCRIPTOR;
            CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
            RoomData.SecretCoords.writeSelf(secretCoords2, compositeEncoder, serialDescriptor);
            compositeEncoder.endStructure(serialDescriptor);
         }

         public final RoomData.SecretCoords deserializeTyped(Decoder decoder) {
            SerialDescriptor serialDescriptor = DESCRIPTOR;
            boolean flag = true;
            int idx = 0;
            List list = null;
            List list2 = null;
            List list3 = null;
            List list4 = null;
            List list5 = null;
            CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
            Lazy[] childSerializers2 = RoomData.SecretCoords.getChildSerializers();
            if (compositeDecoder.decodeSequentially()) {
               list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 0, (DeserializationStrategy)childSerializers2[0].getValue(), list);
               idx |= 1;
               list2 = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 1, (DeserializationStrategy)childSerializers2[1].getValue(), list2);
               idx |= 2;
               list3 = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 2, (DeserializationStrategy)childSerializers2[2].getValue(), list3);
               idx |= 4;
               list4 = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 3, (DeserializationStrategy)childSerializers2[3].getValue(), list4);
               idx |= 8;
               list5 = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 4, (DeserializationStrategy)childSerializers2[4].getValue(), list5);
               idx |= 16;
            } else {
               while (flag) {
                  int index = compositeDecoder.decodeElementIndex(serialDescriptor);
                  switch (index) {
                     case -1:
                        flag = false;
                        break;
                     case 0:
                        list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 0, (DeserializationStrategy)childSerializers2[0].getValue(), list);
                        idx |= 1;
                        break;
                     case 1:
                        list2 = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 1, (DeserializationStrategy)childSerializers2[1].getValue(), list2);
                        idx |= 2;
                        break;
                     case 2:
                        list3 = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 2, (DeserializationStrategy)childSerializers2[2].getValue(), list3);
                        idx |= 4;
                        break;
                     case 3:
                        list4 = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 3, (DeserializationStrategy)childSerializers2[3].getValue(), list4);
                        idx |= 8;
                        break;
                     case 4:
                        list5 = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 4, (DeserializationStrategy)childSerializers2[4].getValue(), list5);
                        idx |= 16;
                        break;
                     default:
                        throw new UnknownFieldException(index);
                  }
               }
            }

            compositeDecoder.endStructure(serialDescriptor);
            return new RoomData.SecretCoords(idx, list, list2, list3, list4, list5, null);
         }

         @Override
         public final SerialDescriptor getDescriptor() {
            return DESCRIPTOR;
         }

         @Override
         public final KSerializer[] childSerializers() {
            Lazy[] childSerializers2 = RoomData.SecretCoords.getChildSerializers();
            return new KSerializer[]{
               (KSerializer)childSerializers2[0].getValue(),
               (KSerializer)childSerializers2[1].getValue(),
               (KSerializer)childSerializers2[2].getValue(),
               (KSerializer)childSerializers2[3].getValue(),
               (KSerializer)childSerializers2[4].getValue()
            };
         }


         @Override
         public void serialize(Encoder encoder, Object obj) {
            this.serializeTyped(encoder, (RoomData.SecretCoords)obj);
         }

         @Override
         public Object deserialize(Decoder decoder) {
            return this.deserializeTyped(decoder);
         }

         static {
            PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
               "zip.nebula.client.modules.impl.dungeons.scanner.core.RoomData.SecretCoords", INSTANCE, 5
            );
            pluginGeneratedSerialDescriptor.addElement("redstoneKey", true);
            pluginGeneratedSerialDescriptor.addElement("wither", true);
            pluginGeneratedSerialDescriptor.addElement("bat", true);
            pluginGeneratedSerialDescriptor.addElement("item", true);
            pluginGeneratedSerialDescriptor.addElement("chest", true);
            DESCRIPTOR = pluginGeneratedSerialDescriptor;
         }
      }
   }

   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public static final class Serializer implements GeneratedSerializer {
      public static final RoomData.Serializer INSTANCE = new RoomData.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final void serializeTyped(Encoder encoder, RoomData roomData) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         RoomData.writeSelf(roomData, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      public final RoomData deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         String str = null;
         DungeonRoomCategory dungeonRoomCategory = null;
         List list = null;
         int index = 0;
         int index2 = 0;
         int index3 = 0;
         String text = null;
         RoomData.SecretDetails secretDetails2 = null;
         RoomData.SecretCoords secretCoords2 = null;
         int index4 = 0;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         Lazy[] childSerializers2 = RoomData.getChildSerializers();
         if (compositeDecoder.decodeSequentially()) {
            str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
            idx |= 1;
            dungeonRoomCategory = (DungeonRoomCategory)compositeDecoder.decodeSerializableElement(serialDescriptor, 1, (DeserializationStrategy)childSerializers2[1].getValue(), dungeonRoomCategory);
            idx |= 2;
            list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 2, (DeserializationStrategy)childSerializers2[2].getValue(), list);
            idx |= 4;
            index = compositeDecoder.decodeIntElement(serialDescriptor, 3);
            idx |= 8;
            index2 = compositeDecoder.decodeIntElement(serialDescriptor, 4);
            idx |= 16;
            index3 = compositeDecoder.decodeIntElement(serialDescriptor, 5);
            idx |= 32;
            text = compositeDecoder.decodeStringElement(serialDescriptor, 6);
            idx |= 64;
            secretDetails2 = (RoomData.SecretDetails)compositeDecoder.decodeSerializableElement(serialDescriptor, 7, RoomData.SecretDetails.Serializer.INSTANCE, secretDetails2);
            idx |= 128;
            secretCoords2 = (RoomData.SecretCoords)compositeDecoder.decodeSerializableElement(serialDescriptor, 8, RoomData.SecretCoords.Serializer.INSTANCE, secretCoords2);
            idx |= 256;
            index4 = compositeDecoder.decodeIntElement(serialDescriptor, 9);
            idx |= 512;
         } else {
            while (flag) {
               int index5 = compositeDecoder.decodeElementIndex(serialDescriptor);
               switch (index5) {
                  case -1:
                     flag = false;
                     break;
                  case 0:
                     str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
                     idx |= 1;
                     break;
                  case 1:
                     dungeonRoomCategory = (DungeonRoomCategory)compositeDecoder.decodeSerializableElement(serialDescriptor, 1, (DeserializationStrategy)childSerializers2[1].getValue(), dungeonRoomCategory);
                     idx |= 2;
                     break;
                  case 2:
                     list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 2, (DeserializationStrategy)childSerializers2[2].getValue(), list);
                     idx |= 4;
                     break;
                  case 3:
                     index = compositeDecoder.decodeIntElement(serialDescriptor, 3);
                     idx |= 8;
                     break;
                  case 4:
                     index2 = compositeDecoder.decodeIntElement(serialDescriptor, 4);
                     idx |= 16;
                     break;
                  case 5:
                     index3 = compositeDecoder.decodeIntElement(serialDescriptor, 5);
                     idx |= 32;
                     break;
                  case 6:
                     text = compositeDecoder.decodeStringElement(serialDescriptor, 6);
                     idx |= 64;
                     break;
                  case 7:
                     secretDetails2 = (RoomData.SecretDetails)compositeDecoder.decodeSerializableElement(serialDescriptor, 7, RoomData.SecretDetails.Serializer.INSTANCE, secretDetails2);
                     idx |= 128;
                     break;
                  case 8:
                     secretCoords2 = (RoomData.SecretCoords)compositeDecoder.decodeSerializableElement(serialDescriptor, 8, RoomData.SecretCoords.Serializer.INSTANCE, secretCoords2);
                     idx |= 256;
                     break;
                  case 9:
                     index4 = compositeDecoder.decodeIntElement(serialDescriptor, 9);
                     idx |= 512;
                     break;
                  default:
                     throw new UnknownFieldException(index5);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new RoomData(idx, str, dungeonRoomCategory, list, index, index2, index3, text, secretDetails2, secretCoords2, index4, null);
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return DESCRIPTOR;
      }

      @Override
      public final KSerializer[] childSerializers() {
         Lazy[] childSerializers2 = RoomData.getChildSerializers();
         return new KSerializer[]{
            StringSerializer.INSTANCE,
            (KSerializer)childSerializers2[1].getValue(),
            (KSerializer)childSerializers2[2].getValue(),
            IntSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            StringSerializer.INSTANCE,
            RoomData.SecretDetails.Serializer.INSTANCE,
            RoomData.SecretCoords.Serializer.INSTANCE,
            IntSerializer.INSTANCE
         };
      }


      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serializeTyped(encoder, (RoomData)obj);
      }

      @Override
      public Object deserialize(Decoder decoder) {
         return this.deserializeTyped(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
            "zip.nebula.client.feature.dungeonutils.RoomData", INSTANCE, 10
         );
         pluginGeneratedSerialDescriptor.addElement("name", false);
         pluginGeneratedSerialDescriptor.addElement("type", false);
         pluginGeneratedSerialDescriptor.addElement("cores", false);
         pluginGeneratedSerialDescriptor.addElement("crypts", true);
         pluginGeneratedSerialDescriptor.addElement("secrets", true);
         pluginGeneratedSerialDescriptor.addElement("trappedChests", true);
         pluginGeneratedSerialDescriptor.addElement("shape", true);
         pluginGeneratedSerialDescriptor.addElement("secretDetails", true);
         pluginGeneratedSerialDescriptor.addElement("secretCoords", true);
         pluginGeneratedSerialDescriptor.addElement("reviveStones", true);
         DESCRIPTOR = pluginGeneratedSerialDescriptor;
      }
   }

   public RoomData(String str, DungeonRoomCategory dungeonRoomCategory, java.util.List list, int idx, int index, int offset) {
      this(str, dungeonRoomCategory, list, idx, index, offset, (String) null, (RoomData.SecretDetails) null, (RoomData.SecretCoords) null, 0, 960, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
