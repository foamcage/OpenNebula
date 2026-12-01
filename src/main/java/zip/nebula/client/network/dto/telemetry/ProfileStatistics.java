package zip.nebula.client.network.dto.telemetry;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.LazyThreadSafetyMode;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlinx.serialization.DeserializationStrategy;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.Serializable;
import kotlinx.serialization.SerializationStrategy;
import kotlinx.serialization.UnknownFieldException;
import kotlinx.serialization.builtins.BuiltinSerializersKt;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeDecoder;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.internal.ArrayListSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.LinkedHashMapSerializer;
import kotlinx.serialization.internal.LongSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
@Serializable
public final class ProfileStatistics {
   public static final ProfileStatistics.CompanionAlt Companion = new ProfileStatistics.CompanionAlt(null);
   public final String profileName;
   public final String gameMode;
   public final Integer skyblockLevel;
   public final Map playtimeMs;
   public final Long hypixelPlaytimeReadAtMs;
   public final Map trackedPlaytimeMs;
   public final List macroPlaytime;
   public final Map skills;
   public final Map collections;
   public static final Lazy[] $childSerializers;

   public static final KSerializer _childSerializers$_anonymous_$0() {
      return new LinkedHashMapSerializer(StringSerializer.INSTANCE, LongSerializer.INSTANCE);
   }

   public static final Lazy[] childSerializers() {
      return $childSerializers;
   }

   public static final KSerializer _childSerializers$_anonymous_() {
      return new LinkedHashMapSerializer(StringSerializer.INSTANCE, LongSerializer.INSTANCE);
   }

   public static final KSerializer _childSerializers$_anonymous_$3() {
      return new LinkedHashMapSerializer(StringSerializer.INSTANCE, LongSerializer.INSTANCE);
   }

   public static final KSerializer _childSerializers$_anonymous_$2() {
      return new LinkedHashMapSerializer(StringSerializer.INSTANCE, SkillStatistics.Serializer.INSTANCE);
   }

   public static final KSerializer _childSerializers$_anonymous_$1() {
      return new ArrayListSerializer(MacroPlaytime.Serializer.INSTANCE);
   }

   @JvmStatic
   public static final void write$Self$zip_nebula_protocol(ProfileStatistics profileStatistics, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      Lazy[] lazys = $childSerializers;
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 0)) || (profileStatistics.profileName != null)) {
         compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 0, StringSerializer.INSTANCE, profileStatistics.profileName);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 1)) || (profileStatistics.gameMode != null)) {
         compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 1, StringSerializer.INSTANCE, profileStatistics.gameMode);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 2)) || (profileStatistics.skyblockLevel != null)) {
         compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 2, IntSerializer.INSTANCE, profileStatistics.skyblockLevel);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 3)) || (!Objects.equals(profileStatistics.playtimeMs, MapsKt.emptyMap()))) {
         compositeEncoder.encodeSerializableElement(serialDescriptor, 3, (SerializationStrategy)lazys[3].getValue(), profileStatistics.playtimeMs);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 4)) || (profileStatistics.hypixelPlaytimeReadAtMs != null)) {
         compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 4, LongSerializer.INSTANCE, profileStatistics.hypixelPlaytimeReadAtMs);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 5)) || (!Objects.equals(profileStatistics.trackedPlaytimeMs, MapsKt.emptyMap()))) {
         compositeEncoder.encodeSerializableElement(serialDescriptor, 5, (SerializationStrategy)lazys[5].getValue(), profileStatistics.trackedPlaytimeMs);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 6)) || (!Objects.equals(profileStatistics.macroPlaytime, CollectionsKt.emptyList()))) {
         compositeEncoder.encodeSerializableElement(serialDescriptor, 6, (SerializationStrategy)lazys[6].getValue(), profileStatistics.macroPlaytime);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 7)) || (!Objects.equals(profileStatistics.skills, MapsKt.emptyMap()))) {
         compositeEncoder.encodeSerializableElement(serialDescriptor, 7, (SerializationStrategy)lazys[7].getValue(), profileStatistics.skills);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 8)) || (!Objects.equals(profileStatistics.collections, MapsKt.emptyMap()))) {
         compositeEncoder.encodeSerializableElement(serialDescriptor, 8, (SerializationStrategy)lazys[8].getValue(), profileStatistics.collections);
      }
   }

   public ProfileStatistics(String profileName2, String gameMode2, Integer skyblockLevel2, Map playtimeMs2, Long hypixelPlaytimeReadAtMs2, Map trackedPlaytimeMs2, List macroPlaytime2, Map skills2, Map collections2) {
      this.profileName = profileName2;
      this.gameMode = gameMode2;
      this.skyblockLevel = skyblockLevel2;
      this.playtimeMs = playtimeMs2;
      this.hypixelPlaytimeReadAtMs = hypixelPlaytimeReadAtMs2;
      this.trackedPlaytimeMs = trackedPlaytimeMs2;
      this.macroPlaytime = macroPlaytime2;
      this.skills = skills2;
      this.collections = collections2;
   }

   public ProfileStatistics(
      String str, String str2, Integer intVal, Map map, Long longVal, Map map2, List list, Map map3, Map map4, int idx, DefaultConstructorMarker defaultMarker
   ) {
      if ((idx & 1) != 0) {
         str = null;
      }

      if ((idx & 2) != 0) {
         str2 = null;
      }

      if ((idx & 4) != 0) {
         intVal = null;
      }

      if ((idx & 8) != 0) {
         map = MapsKt.emptyMap();
      }

      if ((idx & 16) != 0) {
         longVal = null;
      }

      if ((idx & 32) != 0) {
         map2 = MapsKt.emptyMap();
      }

      if ((idx & 64) != 0) {
         list = CollectionsKt.emptyList();
      }

      if ((idx & 128) != 0) {
         map3 = MapsKt.emptyMap();
      }

      if ((idx & 256) != 0) {
         map4 = MapsKt.emptyMap();
      }

      this(str, str2, intVal, map, longVal, map2, list, map3, map4);
   }

   public ProfileStatistics(
      int idx, String str, String str2, Integer intVal, Map map, Long longVal, Map map2, List list, Map map3, Map map4, SerializationConstructorMarker serializationMarker
   ) {
      if ((0 & idx) != 0) {
         PluginExceptionsKt.throwMissingFieldException(idx, 0, ProfileStatistics.Serializer.INSTANCE.getDescriptor());
      }

      super();
      if ((idx & 1) == 0) {
         this.profileName = null;
      } else {
         this.profileName = str;
      }

      if ((idx & 2) == 0) {
         this.gameMode = null;
      } else {
         this.gameMode = str2;
      }

      if ((idx & 4) == 0) {
         this.skyblockLevel = null;
      } else {
         this.skyblockLevel = intVal;
      }

      if ((idx & 8) == 0) {
         this.playtimeMs = MapsKt.emptyMap();
      } else {
         this.playtimeMs = map;
      }

      if ((idx & 16) == 0) {
         this.hypixelPlaytimeReadAtMs = null;
      } else {
         this.hypixelPlaytimeReadAtMs = longVal;
      }

      if ((idx & 32) == 0) {
         this.trackedPlaytimeMs = MapsKt.emptyMap();
      } else {
         this.trackedPlaytimeMs = map2;
      }

      if ((idx & 64) == 0) {
         this.macroPlaytime = CollectionsKt.emptyList();
      } else {
         this.macroPlaytime = list;
      }

      if ((idx & 128) == 0) {
         this.skills = MapsKt.emptyMap();
      } else {
         this.skills = map3;
      }

      if ((idx & 256) == 0) {
         this.collections = MapsKt.emptyMap();
      } else {
         this.collections = map4;
      }
   }

   public ProfileStatistics() {
      this(null, null, null, null, null, null, null, null, null, 511, null);
   }

   static {
      Lazy[] lazys = new Lazy[]{
         null,
         null,
         null,
         LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) ProfileStatistics::_childSerializers$_anonymous_)),
         null,
         LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) ProfileStatistics::_childSerializers$_anonymous_$0)),
         LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) ProfileStatistics::_childSerializers$_anonymous_$1)),
         LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) ProfileStatistics::_childSerializers$_anonymous_$2)),
         LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) ProfileStatistics::_childSerializers$_anonymous_$3))
      };
      $childSerializers = lazys;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ProfileStatistics)) {
         return false;
      } else {
         ProfileStatistics profileStatistics = (ProfileStatistics)other;
         if (!Objects.equals(this.profileName, profileStatistics.profileName)) {
            return false;
         } else if (!Objects.equals(this.gameMode, profileStatistics.gameMode)) {
            return false;
         } else if (!Objects.equals(this.skyblockLevel, profileStatistics.skyblockLevel)) {
            return false;
         } else if (!Objects.equals(this.playtimeMs, profileStatistics.playtimeMs)) {
            return false;
         } else if (!Objects.equals(this.hypixelPlaytimeReadAtMs, profileStatistics.hypixelPlaytimeReadAtMs)) {
            return false;
         } else if (!Objects.equals(this.trackedPlaytimeMs, profileStatistics.trackedPlaytimeMs)) {
            return false;
         } else if (!Objects.equals(this.macroPlaytime, profileStatistics.macroPlaytime)) {
            return false;
         } else {
            return (Objects.equals(this.skills, profileStatistics.skills)) && (Objects.equals(this.collections, profileStatistics.collections));
         }
      }
   }

   @Override
   public String toString() {
      return "ProfileStatistics(profileName="
         + this.profileName
         + ", gameMode="
         + this.gameMode
         + ", skyblockLevel="
         + this.skyblockLevel
         + ", playtimeMs="
         + this.playtimeMs
         + ", hypixelPlaytimeReadAtMs="
         + this.hypixelPlaytimeReadAtMs
         + ", trackedPlaytimeMs="
         + this.trackedPlaytimeMs
         + ", macroPlaytime="
         + this.macroPlaytime
         + ", skills="
         + this.skills
         + ", collections="
         + this.collections
         + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.profileName == null ? 0 : this.profileName.hashCode();
      idx = idx * 31 + (this.gameMode == null ? 0 : this.gameMode.hashCode());
      idx = idx * 31 + (this.skyblockLevel == null ? 0 : this.skyblockLevel.hashCode());
      idx = idx * 31 + this.playtimeMs.hashCode();
      idx = idx * 31 + (this.hypixelPlaytimeReadAtMs == null ? 0 : this.hypixelPlaytimeReadAtMs.hashCode());
      idx = idx * 31 + this.trackedPlaytimeMs.hashCode();
      idx = idx * 31 + this.macroPlaytime.hashCode();
      idx = idx * 31 + this.skills.hashCode();
      return idx * 31 + this.collections.hashCode();
   }

   public static final class CompanionAlt {
      public CompanionAlt() {
      }

      public CompanionAlt(DefaultConstructorMarker defaultMarker) {
         this();
      }

      public final KSerializer serializer() {
         return ProfileStatistics.Serializer.INSTANCE;
      }
   }

   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public final static class Serializer implements GeneratedSerializer {
      public static final ProfileStatistics.Serializer INSTANCE = new ProfileStatistics.Serializer();
      public static final SerialDescriptor descriptor;

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor("zip.nebula.client.ProfileStatistics", INSTANCE, 9);
         pluginGeneratedSerialDescriptor.addElement("profileName", true);
         pluginGeneratedSerialDescriptor.addElement("gameMode", true);
         pluginGeneratedSerialDescriptor.addElement("skyblockLevel", true);
         pluginGeneratedSerialDescriptor.addElement("playtimeMs", true);
         pluginGeneratedSerialDescriptor.addElement("hypixelPlaytimeReadAtMs", true);
         pluginGeneratedSerialDescriptor.addElement("trackedPlaytimeMs", true);
         pluginGeneratedSerialDescriptor.addElement("macroPlaytime", true);
         pluginGeneratedSerialDescriptor.addElement("skills", true);
         pluginGeneratedSerialDescriptor.addElement("collections", true);
         descriptor = pluginGeneratedSerialDescriptor;
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      public final ProfileStatistics deserialize(Decoder decoder) {
         SerialDescriptor serialDescriptor = descriptor;
         boolean flag = true;
         int idx = 0;
         String str = null;
         String text = null;
         Integer intVal = null;
         Map map = null;
         Long val = null;
         Map map2 = null;
         List list = null;
         Map map3 = null;
         Map map4 = null;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         Lazy[] lazys = ProfileStatistics.childSerializers();
         if (compositeDecoder.decodeSequentially()) {
            str = (String)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 0, StringSerializer.INSTANCE, str);
            idx |= 1;
            text = (String)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 1, StringSerializer.INSTANCE, text);
            idx |= 2;
            intVal = (Integer)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 2, IntSerializer.INSTANCE, intVal);
            idx |= 4;
            map = (Map)compositeDecoder.decodeSerializableElement(serialDescriptor, 3, (DeserializationStrategy)lazys[3].getValue(), map);
            idx |= 8;
            val = (Long)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 4, LongSerializer.INSTANCE, val);
            idx |= 16;
            map2 = (Map)compositeDecoder.decodeSerializableElement(serialDescriptor, 5, (DeserializationStrategy)lazys[5].getValue(), map2);
            idx |= 32;
            list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 6, (DeserializationStrategy)lazys[6].getValue(), list);
            idx |= 64;
            map3 = (Map)compositeDecoder.decodeSerializableElement(serialDescriptor, 7, (DeserializationStrategy)lazys[7].getValue(), map3);
            idx |= 128;
            map4 = (Map)compositeDecoder.decodeSerializableElement(serialDescriptor, 8, (DeserializationStrategy)lazys[8].getValue(), map4);
            idx |= 256;
         } else {
            while (flag) {
               int index = compositeDecoder.decodeElementIndex(serialDescriptor);
               switch (index) {
                  case -1:
                     flag = false;
                     break;
                  case 0:
                     str = (String)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 0, StringSerializer.INSTANCE, str);
                     idx |= 1;
                     break;
                  case 1:
                     text = (String)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 1, StringSerializer.INSTANCE, text);
                     idx |= 2;
                     break;
                  case 2:
                     intVal = (Integer)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 2, IntSerializer.INSTANCE, intVal);
                     idx |= 4;
                     break;
                  case 3:
                     map = (Map)compositeDecoder.decodeSerializableElement(serialDescriptor, 3, (DeserializationStrategy)lazys[3].getValue(), map);
                     idx |= 8;
                     break;
                  case 4:
                     val = (Long)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 4, LongSerializer.INSTANCE, val);
                     idx |= 16;
                     break;
                  case 5:
                     map2 = (Map)compositeDecoder.decodeSerializableElement(serialDescriptor, 5, (DeserializationStrategy)lazys[5].getValue(), map2);
                     idx |= 32;
                     break;
                  case 6:
                     list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 6, (DeserializationStrategy)lazys[6].getValue(), list);
                     idx |= 64;
                     break;
                  case 7:
                     map3 = (Map)compositeDecoder.decodeSerializableElement(serialDescriptor, 7, (DeserializationStrategy)lazys[7].getValue(), map3);
                     idx |= 128;
                     break;
                  case 8:
                     map4 = (Map)compositeDecoder.decodeSerializableElement(serialDescriptor, 8, (DeserializationStrategy)lazys[8].getValue(), map4);
                     idx |= 256;
                     break;
                  default:
                     throw new UnknownFieldException(index);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new ProfileStatistics(idx, str, text, intVal, map, val, map2, list, map3, map4, null);
      }

      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serialize(encoder, (ProfileStatistics)obj);
      }

      public final void serialize(Encoder encoder, ProfileStatistics profileStatistics) {
         SerialDescriptor serialDescriptor = descriptor;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         ProfileStatistics.write$Self$zip_nebula_protocol(profileStatistics, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }


      @Override
      public final KSerializer[] childSerializers() {
         Lazy[] lazys = ProfileStatistics.childSerializers();
         return new KSerializer[]{
            BuiltinSerializersKt.getNullable(StringSerializer.INSTANCE),
            BuiltinSerializersKt.getNullable(StringSerializer.INSTANCE),
            BuiltinSerializersKt.getNullable(IntSerializer.INSTANCE),
            (KSerializer)lazys[3].getValue(),
            BuiltinSerializersKt.getNullable(LongSerializer.INSTANCE),
            (KSerializer)lazys[5].getValue(),
            (KSerializer)lazys[6].getValue(),
            (KSerializer)lazys[7].getValue(),
            (KSerializer)lazys[8].getValue()
         };
      }
   }
}
