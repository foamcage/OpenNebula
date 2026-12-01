package zip.nebula.client.network.proxy;

import io.netty.handler.proxy.HttpProxyHandler;
import io.netty.handler.proxy.ProxyHandler;
import io.netty.handler.proxy.Socks4ProxyHandler;
import io.netty.handler.proxy.Socks5ProxyHandler;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.Objects;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.LazyThreadSafetyMode;
import kotlin.NoWhenBranchMatchedException;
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
import kotlinx.serialization.internal.EnumsKt;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
@Serializable
public final class ProxyEntry {
   public final String name;
   public final String host;
   public final int port;
   public final ProxyProtocol type;
   public final String username;
   public final String password;
   public static final int COMPOSE_STABILITY = 0;
   public static final Lazy[] childSerializers;


   public static int resolveCount() {
      return 0;
   }

   public final int getPort() {
      return this.port;
   }

   public final ProxyHandler getProxyHandler() {
      InetSocketAddress inetSocketAddress = new InetSocketAddress(this.host, this.port);

      return switch (this.type) {
         case SOCKS5 -> (ProxyHandler)(this.isEntryReady() ? new Socks5ProxyHandler(inetSocketAddress, this.username, this.password) : new Socks5ProxyHandler(inetSocketAddress));
         case SOCKS4 -> {
            SocketAddress socketAddress = inetSocketAddress;
            CharSequence username2 = this.username;
            CharSequence str;
            if (username2.length() == 0) {
               SocketAddress socketAddress2 = socketAddress;
               str = null;
               socketAddress = socketAddress2;
            } else {
               str = username2;
            }

            String text = (String)str;
            SocketAddress socketAddress3 = socketAddress;
            yield new Socks4ProxyHandler(socketAddress3, text);
         }
         case HTTP -> (ProxyHandler)(this.isEntryReady() ? new HttpProxyHandler(inetSocketAddress, this.username, this.password) : new HttpProxyHandler(inetSocketAddress));
         default -> throw new NoWhenBranchMatchedException();
      };
   }

   public static final Lazy[] getChildSerializers() {
      return childSerializers;
   }

   @JvmStatic
   public static final void writeSelf(ProxyEntry proxyEntry, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      Lazy[] lazys = childSerializers;
      compositeEncoder.encodeStringElement(serialDescriptor, 0, proxyEntry.name);
      compositeEncoder.encodeStringElement(serialDescriptor, 1, proxyEntry.host);
      compositeEncoder.encodeIntElement(serialDescriptor, 2, proxyEntry.port);
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 3)) || (proxyEntry.type != ProxyProtocol.SOCKS5)) {
         compositeEncoder.encodeSerializableElement(serialDescriptor, 3, (SerializationStrategy)lazys[3].getValue(), proxyEntry.type);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 4)) || (!Objects.equals(proxyEntry.username, ""))) {
         compositeEncoder.encodeStringElement(serialDescriptor, 4, proxyEntry.username);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 5)) || (!Objects.equals(proxyEntry.password, ""))) {
         compositeEncoder.encodeStringElement(serialDescriptor, 5, proxyEntry.password);
      }
   }

   public final String getUsername() {
      return this.username;
   }

   public final ProxyProtocol getType() {
      return this.type;
   }

   public final boolean isEntryReady() {
      return this.username.length() > 0;
   }

   public final String getHost() {
      return this.host;
   }

   public final ProxyEntry copy(String str, String str2, int idx, ProxyProtocol proxyProtocol, String str3, String str4) {
      return new ProxyEntry(str, str2, idx, proxyProtocol, str3, str4);
   }


   public ProxyEntry(int idx, String name2, String host2, int port2, ProxyProtocol proxyProtocol, String str, String str2, SerializationConstructorMarker serializationMarker) {
      if (7 != (7 & idx)) {
         PluginExceptionsKt.throwMissingFieldException(idx, 7, ProxyEntry.Serializer.INSTANCE.getDescriptor());
      }

      super();
      this.name = name2;
      this.host = host2;
      this.port = port2;
      if ((idx & 8) == 0) {
         this.type = ProxyProtocol.SOCKS5;
      } else {
         this.type = proxyProtocol;
      }

      if ((idx & 16) == 0) {
         this.username = "";
      } else {
         this.username = str;
      }

      if ((idx & 32) == 0) {
         this.password = "";
      } else {
         this.password = str2;
      }
   }

   public ProxyEntry(String str, String str2, int idx, ProxyProtocol proxyProtocol, String str3, String str4, int index, DefaultConstructorMarker defaultMarker) {
      if ((index & 8) != 0) {
         proxyProtocol = ProxyProtocol.SOCKS5;
      }

      if ((index & 16) != 0) {
         str3 = "";
      }

      if ((index & 32) != 0) {
         str4 = "";
      }

      this(str, str2, idx, proxyProtocol, str3, str4);
   }

   public ProxyEntry(String name2, String host2, int port2, ProxyProtocol type2, String username2, String password2) {
      super();
      this.name = name2;
      this.host = host2;
      this.port = port2;
      this.type = type2;
      this.username = username2;
      this.password = password2;
   }

   static {
      if (resolveCount() != 0) {
      }

      Lazy[] lazys = new Lazy[]{null, null, null, LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) ProxyEntry::createSerializer)), null, null};
      childSerializers = lazys;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ProxyEntry)) {
         return false;
      } else {
         ProxyEntry proxyEntry = (ProxyEntry)other;
         if (!Objects.equals(this.name, proxyEntry.name)) {
            return false;
         } else if (!Objects.equals(this.host, proxyEntry.host)) {
            return false;
         } else if (this.port != proxyEntry.port) {
            return false;
         } else if (this.type != proxyEntry.type) {
            return false;
         } else {
            return (Objects.equals(this.username, proxyEntry.username)) && (Objects.equals(this.password, proxyEntry.password));
         }
      }
   }

   @Override
   public String toString() {
      String password2 = this.password;
      String username2 = this.username;
      ProxyProtocol type2 = this.type;
      int port2 = this.port;
      String host2 = this.host;
      String name2 = this.name;
      return "ProxyEntry(name=" + name2 + ", host=" + host2 + ", port=" + port2 + ", type=" + type2 + ", username=" + username2 + ", password=" + password2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.name.hashCode();
      idx = idx * 31 + this.host.hashCode();
      idx = idx * 31 + Integer.hashCode(this.port);
      idx = idx * 31 + this.type.hashCode();
      idx = idx * 31 + this.username.hashCode();
      return idx * 31 + this.password.hashCode();
   }

   public final String getPassword() {
      return this.password;
   }

   public final boolean isEntryReadySecondary() {
      int port2 = this.port;
      return (1 <= port2) && (port2 < 65536);
   }

   public static final KSerializer createSerializer() {
      return EnumsKt.createSimpleEnumSerializer("zip.nebula.client.network.proxy.ProxyProtocol", ProxyProtocol.values());
   }

   public static ProxyEntry copyWithDefaults(
      ProxyEntry proxyEntry, String str, String str2, int idx, ProxyProtocol proxyProtocol, String str3, String str4, int index, Object obj
   ) {
      if ((index & 1) != 0) {
         str = proxyEntry.name;
      }

      if ((index & 2) != 0) {
         str2 = proxyEntry.host;
      }

      if ((index & 4) != 0) {
         idx = proxyEntry.port;
      }

      if ((index & 8) != 0) {
         proxyProtocol = proxyEntry.type;
      }

      if ((index & 16) != 0) {
         str3 = proxyEntry.username;
      }

      if ((index & 32) != 0) {
         str4 = proxyEntry.password;
      }

      return proxyEntry.copy(str, str2, idx, proxyProtocol, str3, str4);
   }

   public final String getName() {
      return this.name;
   }

   

   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public static final class Serializer implements GeneratedSerializer {
      public static final ProxyEntry.Serializer INSTANCE = new ProxyEntry.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final ProxyEntry deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         String str = null;
         String text = null;
         int index = 0;
         ProxyProtocol proxyProtocol = null;
         String text2 = null;
         String text3 = null;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         Lazy[] childSerializers2 = ProxyEntry.getChildSerializers();
         if (compositeDecoder.decodeSequentially()) {
            str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
            idx |= 1;
            text = compositeDecoder.decodeStringElement(serialDescriptor, 1);
            idx |= 2;
            index = compositeDecoder.decodeIntElement(serialDescriptor, 2);
            idx |= 4;
            proxyProtocol = (ProxyProtocol)compositeDecoder.decodeSerializableElement(serialDescriptor, 3, (DeserializationStrategy)childSerializers2[3].getValue(), proxyProtocol);
            idx |= 8;
            text2 = compositeDecoder.decodeStringElement(serialDescriptor, 4);
            idx |= 16;
            text3 = compositeDecoder.decodeStringElement(serialDescriptor, 5);
            idx |= 32;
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
                     proxyProtocol = (ProxyProtocol)compositeDecoder.decodeSerializableElement(serialDescriptor, 3, (DeserializationStrategy)childSerializers2[3].getValue(), proxyProtocol);
                     idx |= 8;
                     break;
                  case 4:
                     text2 = compositeDecoder.decodeStringElement(serialDescriptor, 4);
                     idx |= 16;
                     break;
                  case 5:
                     text3 = compositeDecoder.decodeStringElement(serialDescriptor, 5);
                     idx |= 32;
                     break;
                  default:
                     throw new UnknownFieldException(index2);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new ProxyEntry(idx, str, text, index, proxyProtocol, text2, text3, null);
      }

      public final void serializeTyped(Encoder encoder, ProxyEntry proxyEntry) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         ProxyEntry.writeSelf(proxyEntry, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
            "zip.nebula.client.network.proxy.ProxyEntry", INSTANCE, 6
         );
         pluginGeneratedSerialDescriptor.addElement("name", false);
         pluginGeneratedSerialDescriptor.addElement("host", false);
         pluginGeneratedSerialDescriptor.addElement("port", false);
         pluginGeneratedSerialDescriptor.addElement("type", true);
         pluginGeneratedSerialDescriptor.addElement("username", true);
         pluginGeneratedSerialDescriptor.addElement("password", true);
         DESCRIPTOR = pluginGeneratedSerialDescriptor;
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return DESCRIPTOR;
      }

      @Override
      public Object deserialize(Decoder decoder) {
         return this.deserializeTyped(decoder);
      }

      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serializeTyped(encoder, (ProxyEntry)obj);
      }


      @Override
      public final KSerializer[] childSerializers() {
         Lazy[] childSerializers2 = ProxyEntry.getChildSerializers();
         return new KSerializer[]{
            StringSerializer.INSTANCE,
            StringSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            (KSerializer)childSerializers2[3].getValue(),
            StringSerializer.INSTANCE,
            StringSerializer.INSTANCE
         };
      }
   }


   public ProxyEntry(String str, String str2, int idx) {
      this(str, str2, idx, (ProxyProtocol) null, (String) null, (String) null, 56, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
