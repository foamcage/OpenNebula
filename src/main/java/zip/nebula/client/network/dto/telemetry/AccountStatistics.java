package zip.nebula.client.network.dto.telemetry;

import java.util.Objects;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.LazyThreadSafetyMode;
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
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import zip.nebula.client.model.HypixelRank;
@Serializable
public final class AccountStatistics {
   public static final AccountStatistics.CompanionAlt Companion = new AccountStatistics.CompanionAlt(null);
   public final Integer networkLevel;
   public final HypixelRank rank;
   public final ConnectionStatistics connection;
   public static final Lazy[] $childSerializers;

   public static final Lazy[] childSerializers() {
      return $childSerializers;
   }

   public static final KSerializer _childSerializers$_anonymous_() {
      return HypixelRank.Companion.serializer();
   }

   @JvmStatic
   public static final void write$Self$zip_nebula_protocol(AccountStatistics accountStatistics, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      Lazy[] lazys = $childSerializers;
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 0)) || (accountStatistics.networkLevel != null)) {
         compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 0, IntSerializer.INSTANCE, accountStatistics.networkLevel);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 1)) || (accountStatistics.rank != null)) {
         compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 1, (SerializationStrategy)lazys[1].getValue(), accountStatistics.rank);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 2)) || (accountStatistics.connection != null)) {
         compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 2, ConnectionStatistics.Serializer.INSTANCE, accountStatistics.connection);
      }
   }

   public AccountStatistics(int idx, Integer intVal, HypixelRank hypixelRank, ConnectionStatistics connectionStatistics, SerializationConstructorMarker serializationMarker) {
      if ((0 & idx) != 0) {
         PluginExceptionsKt.throwMissingFieldException(idx, 0, AccountStatistics.Serializer.INSTANCE.getDescriptor());
      }

      super();
      if ((idx & 1) == 0) {
         this.networkLevel = null;
      } else {
         this.networkLevel = intVal;
      }

      if ((idx & 2) == 0) {
         this.rank = null;
      } else {
         this.rank = hypixelRank;
      }

      if ((idx & 4) == 0) {
         this.connection = null;
      } else {
         this.connection = connectionStatistics;
      }
   }

   public AccountStatistics() {
      this(null, null, null, 7, null);
   }

   public AccountStatistics(Integer networkLevel2, HypixelRank rank2, ConnectionStatistics connection2) {
      super();
      this.networkLevel = networkLevel2;
      this.rank = rank2;
      this.connection = connection2;
   }

   public AccountStatistics(Integer intVal, HypixelRank hypixelRank, ConnectionStatistics connectionStatistics, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 1) != 0) {
         intVal = null;
      }

      if ((idx & 2) != 0) {
         hypixelRank = null;
      }

      if ((idx & 4) != 0) {
         connectionStatistics = null;
      }

      this(intVal, hypixelRank, connectionStatistics);
   }

   static {
      Lazy[] lazys = new Lazy[]{null, LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) AccountStatistics::_childSerializers$_anonymous_)), null};
      $childSerializers = lazys;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof AccountStatistics)) {
         return false;
      } else {
         AccountStatistics accountStatistics = (AccountStatistics)other;
         if (!Objects.equals(this.networkLevel, accountStatistics.networkLevel)) {
            return false;
         } else {
            return !(this.rank != accountStatistics.rank) && (Objects.equals(this.connection, accountStatistics.connection));
         }
      }
   }

   @Override
   public String toString() {
      return "AccountStatistics(networkLevel=" + this.networkLevel + ", rank=" + this.rank + ", connection=" + this.connection + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.networkLevel == null ? 0 : this.networkLevel.hashCode();
      idx = idx * 31 + (this.rank == null ? 0 : this.rank.hashCode());
      return idx * 31 + (this.connection == null ? 0 : this.connection.hashCode());
   }

   public static final class CompanionAlt {
      public CompanionAlt() {
      }

      public CompanionAlt(DefaultConstructorMarker defaultMarker) {
         this();
      }

      public final KSerializer serializer() {
         return AccountStatistics.Serializer.INSTANCE;
      }
   }

   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public final static class Serializer implements GeneratedSerializer {
      public static final AccountStatistics.Serializer INSTANCE = new AccountStatistics.Serializer();
      public static final SerialDescriptor descriptor;

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor("zip.nebula.client.AccountStatistics", INSTANCE, 3);
         pluginGeneratedSerialDescriptor.addElement("networkLevel", true);
         pluginGeneratedSerialDescriptor.addElement("rank", true);
         pluginGeneratedSerialDescriptor.addElement("connection", true);
         descriptor = pluginGeneratedSerialDescriptor;
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      public final AccountStatistics deserialize(Decoder decoder) {
         SerialDescriptor serialDescriptor = descriptor;
         boolean flag = true;
         int idx = 0;
         Integer intVal = null;
         HypixelRank hypixelRank = null;
         ConnectionStatistics connectionStatistics = null;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         Lazy[] lazys = AccountStatistics.childSerializers();
         if (compositeDecoder.decodeSequentially()) {
            intVal = (Integer)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 0, IntSerializer.INSTANCE, intVal);
            idx |= 1;
            hypixelRank = (HypixelRank)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 1, (DeserializationStrategy)lazys[1].getValue(), hypixelRank);
            idx |= 2;
            connectionStatistics = (ConnectionStatistics)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 2, ConnectionStatistics.Serializer.INSTANCE, connectionStatistics);
            idx |= 4;
         } else {
            while (flag) {
               int index = compositeDecoder.decodeElementIndex(serialDescriptor);
               switch (index) {
                  case -1:
                     flag = false;
                     break;
                  case 0:
                     intVal = (Integer)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 0, IntSerializer.INSTANCE, intVal);
                     idx |= 1;
                     break;
                  case 1:
                     hypixelRank = (HypixelRank)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 1, (DeserializationStrategy)lazys[1].getValue(), hypixelRank);
                     idx |= 2;
                     break;
                  case 2:
                     connectionStatistics = (ConnectionStatistics)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 2, ConnectionStatistics.Serializer.INSTANCE, connectionStatistics);
                     idx |= 4;
                     break;
                  default:
                     throw new UnknownFieldException(index);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new AccountStatistics(idx, intVal, hypixelRank, connectionStatistics, null);
      }

      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serialize(encoder, (AccountStatistics)obj);
      }

      public final void serialize(Encoder encoder, AccountStatistics accountStatistics) {
         SerialDescriptor serialDescriptor = descriptor;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         AccountStatistics.write$Self$zip_nebula_protocol(accountStatistics, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }


      @Override
      public final KSerializer[] childSerializers() {
         Lazy[] lazys = AccountStatistics.childSerializers();
         return new KSerializer[]{
            BuiltinSerializersKt.getNullable(IntSerializer.INSTANCE),
            BuiltinSerializersKt.getNullable((KSerializer)lazys[1].getValue()),
            BuiltinSerializersKt.getNullable(ConnectionStatistics.Serializer.INSTANCE)
         };
      }
   }
}
