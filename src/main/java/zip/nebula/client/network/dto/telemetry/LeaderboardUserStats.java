package zip.nebula.client.network.dto.telemetry;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Map;
import java.util.Objects;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.LazyThreadSafetyMode;
import kotlin.collections.MapsKt;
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
import kotlinx.serialization.internal.BooleanSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.LinkedHashMapSerializer;
import kotlinx.serialization.internal.LongSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
import zip.nebula.client.assets.AssetRepository;
@Serializable
public final class LeaderboardUserStats {
   public final long totalTimeMacroed;
   public final Map topMacros;
   public final boolean isPublic;
   @JvmField
   public static final Lazy[] childSerializers;

   public LeaderboardUserStats(long totalTimeMacroed2, Map topMacros2, boolean isPublic2) {
      this.totalTimeMacroed = totalTimeMacroed2;
      this.topMacros = topMacros2;
      this.isPublic = isPublic2;
   }

   public LeaderboardUserStats(long longVal, Map map, boolean flag, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 1) != 0) {
         longVal = 0L;
      }

      if ((idx & 2) != 0) {
         map = MapsKt.emptyMap();
      }

      if ((idx & 4) != 0) {
         flag = true;
      }

      this(longVal, map, flag);
   }

   public final long getTotalTimeMacroed() {
      return this.totalTimeMacroed;
   }

   public final Map getTopMacros() {
      return this.topMacros;
   }

   public final boolean isPublic() {
      return this.isPublic;
   }

   @Override
   public String toString() {
      boolean isPublic2 = this.isPublic;
      Map topMacros2 = this.topMacros;
      long totalTimeMacroed2 = this.totalTimeMacroed;
      return "LeaderboardUserStats(totalTimeMacroed=" + totalTimeMacroed2 + ", topMacros=" + topMacros2 + ", isPublic=" + isPublic2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = Long.hashCode(this.totalTimeMacroed);
      idx = idx * 31 + this.topMacros.hashCode();
      return idx * 31 + Boolean.hashCode(this.isPublic);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof LeaderboardUserStats)) {
         return false;
      } else {
         LeaderboardUserStats leaderboardUserStats = (LeaderboardUserStats)other;
         if (this.totalTimeMacroed != leaderboardUserStats.totalTimeMacroed) {
            return false;
         } else {
            return (Objects.equals(this.topMacros, leaderboardUserStats.topMacros)) && (this.isPublic == leaderboardUserStats.isPublic);
         }
      }
   }

   @JvmStatic
   public static final void writeSelf(LeaderboardUserStats leaderboardUserStats, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      Lazy[] lazys = childSerializers;
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 0)) || (leaderboardUserStats.totalTimeMacroed != 0L)) {
         compositeEncoder.encodeLongElement(serialDescriptor, 0, leaderboardUserStats.totalTimeMacroed);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 1)) || (!Objects.equals(leaderboardUserStats.topMacros, MapsKt.emptyMap()))) {
         compositeEncoder.encodeSerializableElement(serialDescriptor, 1, (SerializationStrategy)lazys[1].getValue(), leaderboardUserStats.topMacros);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 2)) || (!leaderboardUserStats.isPublic)) {
         compositeEncoder.encodeBooleanElement(serialDescriptor, 2, leaderboardUserStats.isPublic);
      }
   }

   public LeaderboardUserStats(int idx, long longVal, Map map, boolean flag, SerializationConstructorMarker serializationMarker) {
      if ((0 & idx) != 0) {
         PluginExceptionsKt.throwMissingFieldException(idx, 0, LeaderboardUserStats.Serializer.INSTANCE.getDescriptor());
      }

      super();
      if ((idx & 1) == 0) {
         this.totalTimeMacroed = 0L;
      } else {
         this.totalTimeMacroed = longVal;
      }

      if ((idx & 2) == 0) {
         this.topMacros = MapsKt.emptyMap();
      } else {
         this.topMacros = map;
      }

      if ((idx & 4) == 0) {
         this.isPublic = true;
      } else {
         this.isPublic = flag;
      }
   }

   public LeaderboardUserStats() {
      this(0L, null, false, 7, null);
   }

   public static final KSerializer createSerializer() {
      return new LinkedHashMapSerializer(StringSerializer.INSTANCE, LongSerializer.INSTANCE);
   }

   public static final Lazy[] getChildSerializers() {
      return childSerializers;
   }

   static {
      Lazy[] lazys = new Lazy[]{null, LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) LeaderboardUserStats::createSerializer)), null};
      childSerializers = lazys;
   }


   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public static final class Serializer implements GeneratedSerializer {
      public static final LeaderboardUserStats.Serializer INSTANCE = new LeaderboardUserStats.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final void serializeTyped(Encoder encoder, LeaderboardUserStats leaderboardUserStats) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         LeaderboardUserStats.writeSelf(leaderboardUserStats, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      public final LeaderboardUserStats deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         long val = 0L;
         Map map = null;
         boolean matched = false;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         Lazy[] childSerializers2 = LeaderboardUserStats.getChildSerializers();
         if (compositeDecoder.decodeSequentially()) {
            val = compositeDecoder.decodeLongElement(serialDescriptor, 0);
            idx |= 1;
            map = (Map)compositeDecoder.decodeSerializableElement(serialDescriptor, 1, (DeserializationStrategy)childSerializers2[1].getValue(), map);
            idx |= 2;
            matched = compositeDecoder.decodeBooleanElement(serialDescriptor, 2);
            idx |= 4;
         } else {
            while (flag) {
               int index = compositeDecoder.decodeElementIndex(serialDescriptor);
               switch (index) {
                  case -1:
                     flag = false;
                     break;
                  case 0:
                     val = compositeDecoder.decodeLongElement(serialDescriptor, 0);
                     idx |= 1;
                     break;
                  case 1:
                     map = (Map)compositeDecoder.decodeSerializableElement(serialDescriptor, 1, (DeserializationStrategy)childSerializers2[1].getValue(), map);
                     idx |= 2;
                     break;
                  case 2:
                     matched = compositeDecoder.decodeBooleanElement(serialDescriptor, 2);
                     idx |= 4;
                     break;
                  default:
                     throw new UnknownFieldException(index);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new LeaderboardUserStats(idx, val, map, matched, null);
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return DESCRIPTOR;
      }

      @Override
      public final KSerializer[] childSerializers() {
         Lazy[] childSerializers2 = LeaderboardUserStats.getChildSerializers();
         return new KSerializer[]{LongSerializer.INSTANCE, (KSerializer)childSerializers2[1].getValue(), BooleanSerializer.INSTANCE};
      }


      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serializeTyped(encoder, (LeaderboardUserStats)obj);
      }

      @Override
      public Object deserialize(Decoder decoder) {
         return this.deserializeTyped(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
            "zip.nebula.client.network.dto.LeaderboardUserStats", INSTANCE, 3
         );
         pluginGeneratedSerialDescriptor.addElement("totalTimeMacroed", true);
         pluginGeneratedSerialDescriptor.addElement("topMacros", true);
         pluginGeneratedSerialDescriptor.addElement("isPublic", true);
         DESCRIPTOR = pluginGeneratedSerialDescriptor;
      }
   }
}
