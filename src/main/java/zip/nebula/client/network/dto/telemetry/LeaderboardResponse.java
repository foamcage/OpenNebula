package zip.nebula.client.network.dto.telemetry;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.Serializable;
import kotlinx.serialization.UnknownFieldException;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeDecoder;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
@Serializable
public final class LeaderboardResponse {
   public static final LeaderboardResponse.Companion COMPANION = new LeaderboardResponse.Companion(null);
   public final LeaderboardUserStats userStats;
   public final int userRank;
   public final int totalUsers;

   public LeaderboardResponse(LeaderboardUserStats userStats2, int userRank2, int totalUsers2) {
      this.userStats = userStats2;
      this.userRank = userRank2;
      this.totalUsers = totalUsers2;
   }

   public LeaderboardResponse(LeaderboardUserStats leaderboardUserStats, int idx, int index, int offset, DefaultConstructorMarker defaultMarker) {
      if ((offset & 1) != 0) {
         leaderboardUserStats = new LeaderboardUserStats(0L, null, false, 7, null);
      }

      if ((offset & 2) != 0) {
         idx = 0;
      }

      if ((offset & 4) != 0) {
         index = 0;
      }

      this(leaderboardUserStats, idx, index);
   }

   public final LeaderboardUserStats getUserStats() {
      return this.userStats;
   }

   public final int getUserRank() {
      return this.userRank;
   }

   public final int getTotalUsers() {
      return this.totalUsers;
   }

   @Override
   public String toString() {
      int totalUsers2 = this.totalUsers;
      int userRank2 = this.userRank;
      LeaderboardUserStats userStats2 = this.userStats;
      return "LeaderboardResponse(userStats=" + userStats2 + ", userRank=" + userRank2 + ", totalUsers=" + totalUsers2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.userStats.hashCode();
      idx = idx * 31 + Integer.hashCode(this.userRank);
      return idx * 31 + Integer.hashCode(this.totalUsers);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof LeaderboardResponse)) {
         return false;
      } else {
         LeaderboardResponse leaderboardResponse = (LeaderboardResponse)other;
         if (!Objects.equals(this.userStats, leaderboardResponse.userStats)) {
            return false;
         } else {
            return !(this.userRank != leaderboardResponse.userRank) && (this.totalUsers == leaderboardResponse.totalUsers);
         }
      }
   }

   @JvmStatic
   public static final void writeSelf(LeaderboardResponse leaderboardResponse, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 0)) || (!Objects.equals(leaderboardResponse.userStats, new LeaderboardUserStats(0L, null, false, 7, null)))) {
         compositeEncoder.encodeSerializableElement(serialDescriptor, 0, LeaderboardUserStats.Serializer.INSTANCE, leaderboardResponse.userStats);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 1)) || (leaderboardResponse.userRank != 0)) {
         compositeEncoder.encodeIntElement(serialDescriptor, 1, leaderboardResponse.userRank);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 2)) || (leaderboardResponse.totalUsers != 0)) {
         compositeEncoder.encodeIntElement(serialDescriptor, 2, leaderboardResponse.totalUsers);
      }
   }

   public LeaderboardResponse(int idx, LeaderboardUserStats leaderboardUserStats, int index, int offset, SerializationConstructorMarker serializationMarker) {
      if ((0 & idx) != 0) {
         PluginExceptionsKt.throwMissingFieldException(idx, 0, LeaderboardResponse.Serializer.INSTANCE.getDescriptor());
      }

      super();
      if ((idx & 1) == 0) {
         this.userStats = new LeaderboardUserStats(0L, null, false, 7, null);
      } else {
         this.userStats = leaderboardUserStats;
      }

      if ((idx & 2) == 0) {
         this.userRank = 0;
      } else {
         this.userRank = index;
      }

      if ((idx & 4) == 0) {
         this.totalUsers = 0;
      } else {
         this.totalUsers = offset;
      }
   }

   public LeaderboardResponse() {
      this(null, 0, 0, 7, null);
   }

   public static final class Companion {
      public Companion() {
      }

      public final KSerializer createSerializer() {
         return LeaderboardResponse.Serializer.INSTANCE;
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }

   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public static final class Serializer implements GeneratedSerializer {
      public static final LeaderboardResponse.Serializer INSTANCE = new LeaderboardResponse.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final void serializeTyped(Encoder encoder, LeaderboardResponse leaderboardResponse) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         LeaderboardResponse.writeSelf(leaderboardResponse, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      public final LeaderboardResponse deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         LeaderboardUserStats leaderboardUserStats = null;
         int index = 0;
         int index2 = 0;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         if (compositeDecoder.decodeSequentially()) {
            leaderboardUserStats = (LeaderboardUserStats)compositeDecoder.decodeSerializableElement(serialDescriptor, 0, LeaderboardUserStats.Serializer.INSTANCE, leaderboardUserStats);
            idx |= 1;
            index = compositeDecoder.decodeIntElement(serialDescriptor, 1);
            idx |= 2;
            index2 = compositeDecoder.decodeIntElement(serialDescriptor, 2);
            idx |= 4;
         } else {
            while (flag) {
               int index3 = compositeDecoder.decodeElementIndex(serialDescriptor);
               switch (index3) {
                  case -1:
                     flag = false;
                     break;
                  case 0:
                     leaderboardUserStats = (LeaderboardUserStats)compositeDecoder.decodeSerializableElement(serialDescriptor, 0, LeaderboardUserStats.Serializer.INSTANCE, leaderboardUserStats);
                     idx |= 1;
                     break;
                  case 1:
                     index = compositeDecoder.decodeIntElement(serialDescriptor, 1);
                     idx |= 2;
                     break;
                  case 2:
                     index2 = compositeDecoder.decodeIntElement(serialDescriptor, 2);
                     idx |= 4;
                     break;
                  default:
                     throw new UnknownFieldException(index3);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new LeaderboardResponse(idx, leaderboardUserStats, index, index2, null);
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return DESCRIPTOR;
      }

      @Override
      public final KSerializer[] childSerializers() {
         return new KSerializer[]{LeaderboardUserStats.Serializer.INSTANCE, IntSerializer.INSTANCE, IntSerializer.INSTANCE};
      }


      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serializeTyped(encoder, (LeaderboardResponse)obj);
      }

      @Override
      public Object deserialize(Decoder decoder) {
         return this.deserializeTyped(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
            "zip.nebula.client.network.dto.LeaderboardResponse", INSTANCE, 3
         );
         pluginGeneratedSerialDescriptor.addElement("userStats", true);
         pluginGeneratedSerialDescriptor.addElement("userRank", true);
         pluginGeneratedSerialDescriptor.addElement("totalUsers", true);
         DESCRIPTOR = pluginGeneratedSerialDescriptor;
      }
   }
}
