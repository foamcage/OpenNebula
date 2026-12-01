package zip.nebula.client.feature.routes.engine;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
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
import zip.nebula.client.feature.routes.waypoint.RouteWaypoint;
@Serializable
@SerialName("MiningRoute")
public final class MiningRoute extends RouteBase {
   public final String name;
   public final String warpCommand;
   public final List waypoints;
   public final Map waypointAnchors;
   public static final Lazy[] childSerializers;

   public final String getWarpCommand() {
      return this.warpCommand;
   }

   public final Map getWaypointAnchors() {
      return this.waypointAnchors;
   }

   @Override
   public String getDisplayName() {
      return this.name;
   }

   @Override
   public List getWaypoints() {
      return this.waypoints;
   }

   public final List resolveItems(int idx) {
      List list = (List)this.waypointAnchors.get(idx);
      if (list == null) {
         list = CollectionsKt.emptyList();
      }

      return list;
   }

   public static final KSerializer createSerializerAlt() {
      return new ArrayListSerializer(RouteWaypoint.COMPANION.createSerializer());
   }

   public MiningRoute(int idx, String name2, String str, List waypoints2, Map map, SerializationConstructorMarker serializationMarker) {
      if (5 != (5 & idx)) {
         PluginExceptionsKt.throwMissingFieldException(idx, 5, MiningRoute.Serializer.INSTANCE.getDescriptor());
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
         this.waypointAnchors = MapsKt.emptyMap();
      } else {
         this.waypointAnchors = map;
      }
   }

   public MiningRoute(String name2, String warpCommand2, List waypoints2, Map waypointAnchors2) {
      super(null);
      this.name = name2;
      this.warpCommand = warpCommand2;
      this.waypoints = waypoints2;
      this.waypointAnchors = waypointAnchors2;
   }

   static {
      Lazy[] lazys = new Lazy[]{
         null,
         null,
         LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) MiningRoute::createSerializerAlt)),
         LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) MiningRoute::createSerializerSecondary))
      };
      childSerializers = lazys;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof MiningRoute)) {
         return false;
      } else {
         MiningRoute miningRoute = (MiningRoute)other;
         if (!Objects.equals(this.name, miningRoute.name)) {
            return false;
         } else if (!Objects.equals(this.warpCommand, miningRoute.warpCommand)) {
            return false;
         } else {
            return (Objects.equals(this.waypoints, miningRoute.waypoints)) && (Objects.equals(this.waypointAnchors, miningRoute.waypointAnchors));
         }
      }
   }

   @Override
   public String toString() {
      Map waypointAnchors2 = this.waypointAnchors;
      List waypoints2 = this.waypoints;
      String warpCommand2 = this.warpCommand;
      String name2 = this.name;
      return "MiningRoute(name=" + name2 + ", warpCommand=" + warpCommand2 + ", waypoints=" + waypoints2 + ", waypointAnchors=" + waypointAnchors2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.name.hashCode();
      idx = idx * 31 + (this.warpCommand == null ? 0 : this.warpCommand.hashCode());
      idx = idx * 31 + this.waypoints.hashCode();
      return idx * 31 + this.waypointAnchors.hashCode();
   }

   public static final KSerializer createSerializerSecondary() {
      return new LinkedHashMapSerializer(IntSerializer.INSTANCE, new ArrayListSerializer(BlockPosSerializer.INSTANCE));
   }

   public static final Lazy[] getChildSerializers() {
      return childSerializers;
   }

   public static MiningRoute copyWithDefaults(MiningRoute miningRoute, String str, String str2, List list, Map map, int idx, Object obj) {
      if ((idx & 1) != 0) {
         str = miningRoute.name;
      }

      if ((idx & 2) != 0) {
         str2 = miningRoute.warpCommand;
      }

      if ((idx & 4) != 0) {
         list = miningRoute.waypoints;
      }

      if ((idx & 8) != 0) {
         map = miningRoute.waypointAnchors;
      }

      return miningRoute.copy(str, str2, list, map);
   }

   public final MiningRoute copy(String str, String str2, List list, Map map) {
      return new MiningRoute(str, str2, list, map);
   }

   public final Set getEntries() {
      Iterable values = this.waypointAnchors.values();
      Collection set = new HashSet();

      for (Object item : values) {
         List list = (List)item;
         Iterable iterable = list;
         CollectionsKt.addAll(set, iterable);
      }

      return (Set)set;
   }

   @JvmStatic
   public static final void writeSelfAlt(MiningRoute miningRoute, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      RouteBase.writeSelf(miningRoute, compositeEncoder, serialDescriptor);
      Lazy[] lazys = childSerializers;
      compositeEncoder.encodeStringElement(serialDescriptor, 0, miningRoute.getDisplayName());
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 1)) || (miningRoute.warpCommand != null)) {
         compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 1, StringSerializer.INSTANCE, miningRoute.warpCommand);
      }

      compositeEncoder.encodeSerializableElement(serialDescriptor, 2, (SerializationStrategy)lazys[2].getValue(), miningRoute.getWaypoints());
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 3)) || (!Objects.equals(miningRoute.waypointAnchors, MapsKt.emptyMap()))) {
         compositeEncoder.encodeSerializableElement(serialDescriptor, 3, (SerializationStrategy)lazys[3].getValue(), miningRoute.waypointAnchors);
      }
   }

   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public static final class Serializer implements GeneratedSerializer {
      public static final MiningRoute.Serializer INSTANCE = new MiningRoute.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final void serializeTyped(Encoder encoder, MiningRoute miningRoute) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         MiningRoute.writeSelfAlt(miningRoute, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      public final MiningRoute deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         String str = null;
         String text = null;
         List list = null;
         Map map = null;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         Lazy[] childSerializers2 = MiningRoute.getChildSerializers();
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
         return new MiningRoute(idx, str, text, list, map, null);
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return DESCRIPTOR;
      }

      @Override
      public final KSerializer[] childSerializers() {
         Lazy[] childSerializers2 = MiningRoute.getChildSerializers();
         return new KSerializer[]{
            StringSerializer.INSTANCE,
            BuiltinSerializersKt.getNullable(StringSerializer.INSTANCE),
            (KSerializer)childSerializers2[2].getValue(),
            (KSerializer)childSerializers2[3].getValue()
         };
      }


      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serializeTyped(encoder, (MiningRoute)obj);
      }

      @Override
      public Object deserialize(Decoder decoder) {
         return this.deserializeTyped(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor("MiningRoute", INSTANCE, 4);
         pluginGeneratedSerialDescriptor.addElement("name", false);
         pluginGeneratedSerialDescriptor.addElement("warpCommand", true);
         pluginGeneratedSerialDescriptor.addElement("waypoints", false);
         pluginGeneratedSerialDescriptor.addElement("waypointAnchors", true);
         DESCRIPTOR = pluginGeneratedSerialDescriptor;
      }
   }

}
