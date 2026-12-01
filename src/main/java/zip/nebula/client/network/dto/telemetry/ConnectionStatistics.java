package zip.nebula.client.network.dto.telemetry;

import java.util.Objects;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.Serializable;
import kotlinx.serialization.UnknownFieldException;
import kotlinx.serialization.builtins.BuiltinSerializersKt;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeDecoder;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
@Serializable
public final class ConnectionStatistics {
   public static final ConnectionStatistics.CompanionAlt Companion = new ConnectionStatistics.CompanionAlt(null);
   public final String serverAddress;
   public final String remoteAddress;
   public final ProxyStatistics nebulaProxy;

   @JvmStatic
   public static final void write$Self$zip_nebula_protocol(ConnectionStatistics connectionStatistics, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 0)) || (connectionStatistics.serverAddress != null)) {
         compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 0, StringSerializer.INSTANCE, connectionStatistics.serverAddress);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 1)) || (connectionStatistics.remoteAddress != null)) {
         compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 1, StringSerializer.INSTANCE, connectionStatistics.remoteAddress);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 2)) || (connectionStatistics.nebulaProxy != null)) {
         compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 2, ProxyStatistics.Serializer.INSTANCE, connectionStatistics.nebulaProxy);
      }
   }

   public ConnectionStatistics(String serverAddress2, String remoteAddress2, ProxyStatistics nebulaProxy2) {
      this.serverAddress = serverAddress2;
      this.remoteAddress = remoteAddress2;
      this.nebulaProxy = nebulaProxy2;
   }

   public ConnectionStatistics(int idx, String str, String str2, ProxyStatistics proxyStatistics, SerializationConstructorMarker serializationMarker) {
      if ((0 & idx) != 0) {
         PluginExceptionsKt.throwMissingFieldException(idx, 0, ConnectionStatistics.Serializer.INSTANCE.getDescriptor());
      }

      super();
      if ((idx & 1) == 0) {
         this.serverAddress = null;
      } else {
         this.serverAddress = str;
      }

      if ((idx & 2) == 0) {
         this.remoteAddress = null;
      } else {
         this.remoteAddress = str2;
      }

      if ((idx & 4) == 0) {
         this.nebulaProxy = null;
      } else {
         this.nebulaProxy = proxyStatistics;
      }
   }

   public ConnectionStatistics() {
      this(null, null, null, 7, null);
   }

   public ConnectionStatistics(String str, String str2, ProxyStatistics proxyStatistics, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 1) != 0) {
         str = null;
      }

      if ((idx & 2) != 0) {
         str2 = null;
      }

      if ((idx & 4) != 0) {
         proxyStatistics = null;
      }

      this(str, str2, proxyStatistics);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ConnectionStatistics)) {
         return false;
      } else {
         ConnectionStatistics connectionStatistics = (ConnectionStatistics)other;
         if (!Objects.equals(this.serverAddress, connectionStatistics.serverAddress)) {
            return false;
         } else {
            return (Objects.equals(this.remoteAddress, connectionStatistics.remoteAddress)) && (Objects.equals(this.nebulaProxy, connectionStatistics.nebulaProxy));
         }
      }
   }

   @Override
   public String toString() {
      return "ConnectionStatistics(serverAddress=" + this.serverAddress + ", remoteAddress=" + this.remoteAddress + ", nebulaProxy=" + this.nebulaProxy + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.serverAddress == null ? 0 : this.serverAddress.hashCode();
      idx = idx * 31 + (this.remoteAddress == null ? 0 : this.remoteAddress.hashCode());
      return idx * 31 + (this.nebulaProxy == null ? 0 : this.nebulaProxy.hashCode());
   }

   public static final class CompanionAlt {
      public CompanionAlt() {
      }

      public CompanionAlt(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }

   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public final static class Serializer implements GeneratedSerializer {
      public static final ConnectionStatistics.Serializer INSTANCE = new ConnectionStatistics.Serializer();
      public static final SerialDescriptor descriptor;

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor("zip.nebula.client.ConnectionStatistics", INSTANCE, 3);
         pluginGeneratedSerialDescriptor.addElement("serverAddress", true);
         pluginGeneratedSerialDescriptor.addElement("remoteAddress", true);
         pluginGeneratedSerialDescriptor.addElement("nebulaProxy", true);
         descriptor = pluginGeneratedSerialDescriptor;
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      public final ConnectionStatistics deserialize(Decoder decoder) {
         SerialDescriptor serialDescriptor = descriptor;
         boolean flag = true;
         int idx = 0;
         String str = null;
         String text = null;
         ProxyStatistics proxyStatistics = null;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         if (compositeDecoder.decodeSequentially()) {
            str = (String)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 0, StringSerializer.INSTANCE, str);
            idx |= 1;
            text = (String)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 1, StringSerializer.INSTANCE, text);
            idx |= 2;
            proxyStatistics = (ProxyStatistics)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 2, ProxyStatistics.Serializer.INSTANCE, proxyStatistics);
            idx |= 4;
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
                     proxyStatistics = (ProxyStatistics)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 2, ProxyStatistics.Serializer.INSTANCE, proxyStatistics);
                     idx |= 4;
                     break;
                  default:
                     throw new UnknownFieldException(index);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new ConnectionStatistics(idx, str, text, proxyStatistics, null);
      }

      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serialize(encoder, (ConnectionStatistics)obj);
      }

      public final void serialize(Encoder encoder, ConnectionStatistics connectionStatistics) {
         SerialDescriptor serialDescriptor = descriptor;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         ConnectionStatistics.write$Self$zip_nebula_protocol(connectionStatistics, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }


      @Override
      public final KSerializer[] childSerializers() {
         return new KSerializer[]{
            BuiltinSerializersKt.getNullable(StringSerializer.INSTANCE),
            BuiltinSerializersKt.getNullable(StringSerializer.INSTANCE),
            BuiltinSerializersKt.getNullable(ProxyStatistics.Serializer.INSTANCE)
         };
      }
   }
}
