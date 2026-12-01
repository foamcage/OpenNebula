package zip.nebula.client.network.dto.telemetry;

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
import kotlinx.serialization.internal.StringSerializer;
@Serializable
public final class ProxyStatistics {
   public static final ProxyStatistics.CompanionAlt Companion = new ProxyStatistics.CompanionAlt(null);
   public final String name;
   public final String host;
   public final int port;
   public final String type;

   public ProxyStatistics(String name2, String host2, int port2, String type2) {
      this.name = name2;
      this.host = host2;
      this.port = port2;
      this.type = type2;
   }

   @Override
   public String toString() {
      return "ProxyStatistics(name=" + this.name + ", host=" + this.host + ", port=" + this.port + ", type=" + this.type + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.name.hashCode();
      idx = idx * 31 + this.host.hashCode();
      idx = idx * 31 + Integer.hashCode(this.port);
      return idx * 31 + this.type.hashCode();
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ProxyStatistics)) {
         return false;
      } else {
         ProxyStatistics proxyStatistics = (ProxyStatistics)other;
         if (!Objects.equals(this.name, proxyStatistics.name)) {
            return false;
         } else if (!Objects.equals(this.host, proxyStatistics.host)) {
            return false;
         } else {
            return !(this.port != proxyStatistics.port) && (Objects.equals(this.type, proxyStatistics.type));
         }
      }
   }

   @JvmStatic
   public static final void write$Self$zip_nebula_protocol(ProxyStatistics proxyStatistics, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      compositeEncoder.encodeStringElement(serialDescriptor, 0, proxyStatistics.name);
      compositeEncoder.encodeStringElement(serialDescriptor, 1, proxyStatistics.host);
      compositeEncoder.encodeIntElement(serialDescriptor, 2, proxyStatistics.port);
      compositeEncoder.encodeStringElement(serialDescriptor, 3, proxyStatistics.type);
   }

   public ProxyStatistics(int idx, String name2, String host2, int port2, String type2, SerializationConstructorMarker serializationMarker) {
      if (15 != (15 & idx)) {
         PluginExceptionsKt.throwMissingFieldException(idx, 15, ProxyStatistics.Serializer.INSTANCE.getDescriptor());
      }

      super();
      this.name = name2;
      this.host = host2;
      this.port = port2;
      this.type = type2;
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
      public static final ProxyStatistics.Serializer INSTANCE = new ProxyStatistics.Serializer();
      public static final SerialDescriptor descriptor;

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor("zip.nebula.client.ProxyStatistics", INSTANCE, 4);
         pluginGeneratedSerialDescriptor.addElement("name", false);
         pluginGeneratedSerialDescriptor.addElement("host", false);
         pluginGeneratedSerialDescriptor.addElement("port", false);
         pluginGeneratedSerialDescriptor.addElement("type", false);
         descriptor = pluginGeneratedSerialDescriptor;
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      public final ProxyStatistics deserialize(Decoder decoder) {
         SerialDescriptor serialDescriptor = descriptor;
         boolean flag = true;
         int idx = 0;
         String str = null;
         String text = null;
         int index = 0;
         String text2 = null;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         if (compositeDecoder.decodeSequentially()) {
            str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
            idx |= 1;
            text = compositeDecoder.decodeStringElement(serialDescriptor, 1);
            idx |= 2;
            index = compositeDecoder.decodeIntElement(serialDescriptor, 2);
            idx |= 4;
            text2 = compositeDecoder.decodeStringElement(serialDescriptor, 3);
            idx |= 8;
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
                  default:
                     throw new UnknownFieldException(index2);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new ProxyStatistics(idx, str, text, index, text2, null);
      }

      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serialize(encoder, (ProxyStatistics)obj);
      }

      public final void serialize(Encoder encoder, ProxyStatistics proxyStatistics) {
         SerialDescriptor serialDescriptor = descriptor;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         ProxyStatistics.write$Self$zip_nebula_protocol(proxyStatistics, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }


      @Override
      public final KSerializer[] childSerializers() {
         return new KSerializer[]{StringSerializer.INSTANCE, StringSerializer.INSTANCE, IntSerializer.INSTANCE, StringSerializer.INSTANCE};
      }
   }
}
