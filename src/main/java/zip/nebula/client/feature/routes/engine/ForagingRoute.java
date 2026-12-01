package zip.nebula.client.feature.routes.engine;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.LazyThreadSafetyMode;
import kotlin.collections.MapsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlinx.serialization.DeserializationStrategy;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.SerialName;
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
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
import zip.nebula.client.util.io.BlockPosSerializer;
import net.minecraft.core.BlockPos;
import zip.nebula.client.feature.routes.waypoint.RouteWaypoint;
@Serializable
@SerialName("ForagingRoute")
public final class ForagingRoute extends RouteBase {
   public final String name;
   public final String warpCommand;
   public final List waypoints;
   public final Map treeCenters;
   public static final Lazy[] childSerializers;

   @Override
   public String getDisplayName() {
      return this.name;
   }

   @Override
   public List getWaypoints() {
      return this.waypoints;
   }

   public final ForagingRoute copy(String str, String str2, List list, Map map) {
      return new ForagingRoute(str, str2, list, map);
   }

   public static final KSerializer createSerializerAlt() {
      return new ArrayListSerializer(RouteWaypoint.COMPANION.createSerializer());
   }

   public static final KSerializer createSerializerSecondary() {
      return new LinkedHashMapSerializer(IntSerializer.INSTANCE, BlockPosSerializer.INSTANCE);
   }

   public ForagingRoute(int idx, String name2, String str, List waypoints2, Map map, SerializationConstructorMarker serializationMarker) {
      if (5 != (5 & idx)) {
         PluginExceptionsKt.throwMissingFieldException(idx, 5, ForagingRoute.Serializer.INSTANCE.getDescriptor());
      }

      super(idx, serializationMarker);
      this.name = name2;
      if ((idx & 2) == 0) {
         this.warpCommand = null;
      } else {
         this.warpCommand = str;
      }

      this.waypoints = waypoints2;
      if ((idx & 8) == 0) {
         this.treeCenters = MapsKt.emptyMap();
      } else {
         this.treeCenters = map;
      }
   }

   public ForagingRoute(String name2, String warpCommand2, List waypoints2, Map treeCenters2) {
      super(null);
      this.name = name2;
      this.warpCommand = warpCommand2;
      this.waypoints = waypoints2;
      this.treeCenters = treeCenters2;
   }

   static {
      Lazy[] lazys = new Lazy[]{
         null,
         null,
         LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) ForagingRoute::createSerializerAlt)),
         LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) ForagingRoute::createSerializerSecondary))
      };
      childSerializers = lazys;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ForagingRoute)) {
         return false;
      } else {
         ForagingRoute foragingRoute = (ForagingRoute)other;
         if (!Objects.equals(this.name, foragingRoute.name)) {
            return false;
         } else if (!Objects.equals(this.warpCommand, foragingRoute.warpCommand)) {
            return false;
         } else {
            return (Objects.equals(this.waypoints, foragingRoute.waypoints)) && (Objects.equals(this.treeCenters, foragingRoute.treeCenters));
         }
      }
   }

   @Override
   public String toString() {
      Map treeCenters2 = this.treeCenters;
      List waypoints2 = this.waypoints;
      String warpCommand2 = this.warpCommand;
      String name2 = this.name;
      return "ForagingRoute(name=" + name2 + ", warpCommand=" + warpCommand2 + ", waypoints=" + waypoints2 + ", treeCenters=" + treeCenters2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.name.hashCode();
      idx = idx * 31 + (this.warpCommand == null ? 0 : this.warpCommand.hashCode());
      idx = idx * 31 + this.waypoints.hashCode();
      return idx * 31 + this.treeCenters.hashCode();
   }

   @JvmStatic
   public static final void writeSelfAlt(ForagingRoute foragingRoute, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      RouteBase.writeSelf(foragingRoute, compositeEncoder, serialDescriptor);
      Lazy[] lazys = childSerializers;
      compositeEncoder.encodeStringElement(serialDescriptor, 0, foragingRoute.getDisplayName());
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 1)) || (foragingRoute.warpCommand != null)) {
         compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 1, StringSerializer.INSTANCE, foragingRoute.warpCommand);
      }

      compositeEncoder.encodeSerializableElement(serialDescriptor, 2, (SerializationStrategy)lazys[2].getValue(), foragingRoute.getWaypoints());
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 3)) || (!Objects.equals(foragingRoute.treeCenters, MapsKt.emptyMap()))) {
         compositeEncoder.encodeSerializableElement(serialDescriptor, 3, (SerializationStrategy)lazys[3].getValue(), foragingRoute.treeCenters);
      }
   }

   public final BlockPos resolveBlockPos(int idx) {
      return (BlockPos)this.treeCenters.get(idx);
   }

   public final boolean canHandleCount(int idx) {
      return this.treeCenters.containsKey(idx);
   }

   public final String getWarpCommand() {
      return this.warpCommand;
   }

   public final Map getTreeCenters() {
      return this.treeCenters;
   }

   public static ForagingRoute copyWithDefaults(ForagingRoute foragingRoute, String str, String str2, List list, Map map, int idx, Object obj) {
      if ((idx & 1) != 0) {
         str = foragingRoute.name;
      }

      if ((idx & 2) != 0) {
         str2 = foragingRoute.warpCommand;
      }

      if ((idx & 4) != 0) {
         list = foragingRoute.waypoints;
      }

      if ((idx & 8) != 0) {
         map = foragingRoute.treeCenters;
      }

      return foragingRoute.copy(str, str2, list, map);
   }

   public static final Lazy[] getChildSerializers() {
      return childSerializers;
   }

   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public static final class Serializer implements GeneratedSerializer {
      public static final ForagingRoute.Serializer INSTANCE = new ForagingRoute.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final void serializeTyped(Encoder encoder, ForagingRoute foragingRoute) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         ForagingRoute.writeSelfAlt(foragingRoute, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      public final ForagingRoute deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         String str = null;
         String text = null;
         List list = null;
         Map map = null;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         Lazy[] childSerializers2 = ForagingRoute.getChildSerializers();
         if (compositeDecoder.decodeSequentially()) {
            str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
            idx |= 1;
            text = (String)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 1, StringSerializer.INSTANCE, text);
            idx |= 2;
            list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 2, (DeserializationStrategy)childSerializers2[2].getValue(), list);
            idx |= 4;
            map = (Map)compositeDecoder.decodeSerializableElement(serialDescriptor, 3, (DeserializationStrategy)childSerializers2[3].getValue(), map);
            idx |= 8;
         } else {
            while (flag) {
               int index = compositeDecoder.decodeElementIndex(serialDescriptor);
               switch (index) {
                  case -1:
                     flag = false;
                     break;
                  case 0:
                     str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
                     idx |= 1;
                     break;
                  case 1:
                     text = (String)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 1, StringSerializer.INSTANCE, text);
                     idx |= 2;
                     break;
                  case 2:
                     list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 2, (DeserializationStrategy)childSerializers2[2].getValue(), list);
                     idx |= 4;
                     break;
                  case 3:
                     map = (Map)compositeDecoder.decodeSerializableElement(serialDescriptor, 3, (DeserializationStrategy)childSerializers2[3].getValue(), map);
                     idx |= 8;
                     break;
                  default:
                     throw new UnknownFieldException(index);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new ForagingRoute(idx, str, text, list, map, null);
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return DESCRIPTOR;
      }

      @Override
      public final KSerializer[] childSerializers() {
         Lazy[] childSerializers2 = ForagingRoute.getChildSerializers();
         return new KSerializer[]{
            StringSerializer.INSTANCE,
            BuiltinSerializersKt.getNullable(StringSerializer.INSTANCE),
            (KSerializer)childSerializers2[2].getValue(),
            (KSerializer)childSerializers2[3].getValue()
         };
      }


      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serializeTyped(encoder, (ForagingRoute)obj);
      }

      @Override
      public Object deserialize(Decoder decoder) {
         return this.deserializeTyped(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor("ForagingRoute", INSTANCE, 4);
         pluginGeneratedSerialDescriptor.addElement("name", false);
         pluginGeneratedSerialDescriptor.addElement("warpCommand", true);
         pluginGeneratedSerialDescriptor.addElement("waypoints", false);
         pluginGeneratedSerialDescriptor.addElement("treeCenters", true);
         DESCRIPTOR = pluginGeneratedSerialDescriptor;
      }
   }

}
