package zip.nebula.client.feature.routes.engine;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.List;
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
import kotlinx.serialization.SerialName;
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
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.feature.routes.waypoint.RouteWaypoint;
@Serializable
@SerialName("IslandRoute")
public final class IslandRoute extends RouteBase {
   public final String name;
   public final SkyBlockProfileTracker.Stage island;
   public final List waypoints;
   public static final Lazy[] childSerializers;

   @JvmStatic
   public static final void writeSelfAlt(IslandRoute islandRoute, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      RouteBase.writeSelf(islandRoute, compositeEncoder, serialDescriptor);
      Lazy[] lazys = childSerializers;
      compositeEncoder.encodeStringElement(serialDescriptor, 0, islandRoute.getDisplayName());
      compositeEncoder.encodeSerializableElement(serialDescriptor, 1, (SerializationStrategy)lazys[1].getValue(), islandRoute.island);
      compositeEncoder.encodeSerializableElement(serialDescriptor, 2, (SerializationStrategy)lazys[2].getValue(), islandRoute.getWaypoints());
   }

   public final SkyBlockProfileTracker.Stage getIsland() {
      return this.island;
   }

   @Override
   public String getDisplayName() {
      return this.name;
   }

   public static final KSerializer createSerializerAlt() {
      return new ArrayListSerializer(RouteWaypoint.COMPANION.createSerializer());
   }

   public static final KSerializer createSerializerSecondary() {
      return EnumsKt.createSimpleEnumSerializer("zip.nebula.client.utils.minecraft.skyblock.SkyblockListener.Location", SkyBlockProfileTracker.Stage.values());
   }

   @Override
   public List getWaypoints() {
      return this.waypoints;
   }

   public static IslandRoute copyWithDefaults(IslandRoute islandRoute, String str, SkyBlockProfileTracker.Stage stage, List list, int idx, Object obj) {
      if ((idx & 1) != 0) {
         str = islandRoute.name;
      }

      if ((idx & 2) != 0) {
         stage = islandRoute.island;
      }

      if ((idx & 4) != 0) {
         list = islandRoute.waypoints;
      }

      return islandRoute.copy(str, stage, list);
   }

   public static final Lazy[] getChildSerializers() {
      return childSerializers;
   }

   public IslandRoute(int idx, String name2, SkyBlockProfileTracker.Stage island2, List waypoints2, SerializationConstructorMarker serializationMarker) {
      if (7 != (7 & idx)) {
         PluginExceptionsKt.throwMissingFieldException(idx, 7, IslandRoute.Serializer.INSTANCE.getDescriptor());
      }

      super(idx, serializationMarker);
      this.name = name2;
      this.island = island2;
      this.waypoints = waypoints2;
   }

   public IslandRoute(String name2, SkyBlockProfileTracker.Stage island2, List waypoints2) {
      super(null);
      this.name = name2;
      this.island = island2;
      this.waypoints = waypoints2;
   }

   static {
      Lazy[] lazys = new Lazy[]{
         null,
         LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) IslandRoute::createSerializerSecondary)),
         LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) IslandRoute::createSerializerAlt))
      };
      childSerializers = lazys;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof IslandRoute)) {
         return false;
      } else {
         IslandRoute islandRoute = (IslandRoute)other;
         if (!Objects.equals(this.name, islandRoute.name)) {
            return false;
         } else {
            return !(this.island != islandRoute.island) && (Objects.equals(this.waypoints, islandRoute.waypoints));
         }
      }
   }

   @Override
   public String toString() {
      List waypoints2 = this.waypoints;
      SkyBlockProfileTracker.Stage island2 = this.island;
      String name2 = this.name;
      return "IslandRoute(name=" + name2 + ", island=" + island2 + ", waypoints=" + waypoints2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.name.hashCode();
      idx = idx * 31 + this.island.hashCode();
      return idx * 31 + this.waypoints.hashCode();
   }

   public final IslandRoute copy(String str, SkyBlockProfileTracker.Stage stage, List list) {
      return new IslandRoute(str, stage, list);
   }

   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public static final class Serializer implements GeneratedSerializer {
      public static final IslandRoute.Serializer INSTANCE = new IslandRoute.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final void serializeTyped(Encoder encoder, IslandRoute islandRoute) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         IslandRoute.writeSelfAlt(islandRoute, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      public final IslandRoute deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         String str = null;
         SkyBlockProfileTracker.Stage stage = null;
         List list = null;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         Lazy[] childSerializers2 = IslandRoute.getChildSerializers();
         if (compositeDecoder.decodeSequentially()) {
            str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
            idx |= 1;
            stage = (SkyBlockProfileTracker.Stage)compositeDecoder.decodeSerializableElement(serialDescriptor, 1, (DeserializationStrategy)childSerializers2[1].getValue(), stage);
            idx |= 2;
            list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 2, (DeserializationStrategy)childSerializers2[2].getValue(), list);
            idx |= 4;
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
                     stage = (SkyBlockProfileTracker.Stage)compositeDecoder.decodeSerializableElement(serialDescriptor, 1, (DeserializationStrategy)childSerializers2[1].getValue(), stage);
                     idx |= 2;
                     break;
                  case 2:
                     list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 2, (DeserializationStrategy)childSerializers2[2].getValue(), list);
                     idx |= 4;
                     break;
                  default:
                     throw new UnknownFieldException(index);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new IslandRoute(idx, str, stage, list, null);
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return DESCRIPTOR;
      }

      @Override
      public final KSerializer[] childSerializers() {
         Lazy[] childSerializers2 = IslandRoute.getChildSerializers();
         return new KSerializer[]{StringSerializer.INSTANCE, (KSerializer)childSerializers2[1].getValue(), (KSerializer)childSerializers2[2].getValue()};
      }


      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serializeTyped(encoder, (IslandRoute)obj);
      }

      @Override
      public Object deserialize(Decoder decoder) {
         return this.deserializeTyped(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor("IslandRoute", INSTANCE, 3);
         pluginGeneratedSerialDescriptor.addElement("name", false);
         pluginGeneratedSerialDescriptor.addElement("island", false);
         pluginGeneratedSerialDescriptor.addElement("waypoints", false);
         DESCRIPTOR = pluginGeneratedSerialDescriptor;
      }
   }

}
