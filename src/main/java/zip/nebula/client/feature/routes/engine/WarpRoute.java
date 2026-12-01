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
import kotlinx.serialization.builtins.BuiltinSerializersKt;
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
@SerialName("WarpRoute")
public final class WarpRoute extends RouteBase {
   public final String name;
   public final String warpCommand;
   public final SkyBlockProfileTracker.Stage island;
   public final List waypoints;
   public static final Lazy[] childSerializers;

   public final WarpRoute copy(String str, String str2, SkyBlockProfileTracker.Stage stage, List list) {
      return new WarpRoute(str, str2, stage, list);
   }

   @Override
   public String getDisplayName() {
      return this.name;
   }

   public static final KSerializer createSerializerAlt() {
      return EnumsKt.createSimpleEnumSerializer("zip.nebula.client.utils.minecraft.skyblock.SkyblockListener.Location", SkyBlockProfileTracker.Stage.values());
   }

   @Override
   public List getWaypoints() {
      return this.waypoints;
   }

   public static WarpRoute copyWithDefaults(WarpRoute warpRoute, String str, String str2, SkyBlockProfileTracker.Stage stage, List list, int idx, Object obj) {
      if ((idx & 1) != 0) {
         str = warpRoute.name;
      }

      if ((idx & 2) != 0) {
         str2 = warpRoute.warpCommand;
      }

      if ((idx & 4) != 0) {
         stage = warpRoute.island;
      }

      if ((idx & 8) != 0) {
         list = warpRoute.waypoints;
      }

      return warpRoute.copy(str, str2, stage, list);
   }

   public static final Lazy[] getChildSerializers() {
      return childSerializers;
   }

   public static final KSerializer createSerializerSecondary() {
      return new ArrayListSerializer(RouteWaypoint.COMPANION.createSerializer());
   }

   public final String getWarpCommand() {
      return this.warpCommand;
   }

   public WarpRoute(String name2, String warpCommand2, SkyBlockProfileTracker.Stage island2, List waypoints2) {
      super(null);
      this.name = name2;
      this.warpCommand = warpCommand2;
      this.island = island2;
      this.waypoints = waypoints2;
   }

   public WarpRoute(int idx, String name2, String warpCommand2, SkyBlockProfileTracker.Stage stage, List waypoints2, SerializationConstructorMarker serializationMarker) {
      if (11 != (11 & idx)) {
         PluginExceptionsKt.throwMissingFieldException(idx, 11, WarpRoute.Serializer.INSTANCE.getDescriptor());
      }

      super(idx, serializationMarker);
      this.name = name2;
      this.warpCommand = warpCommand2;
      if ((idx & 4) == 0) {
         this.island = null;
      } else {
         this.island = stage;
      }

      this.waypoints = waypoints2;
   }

   static {
      Lazy[] lazys = new Lazy[]{
         null,
         null,
         LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) WarpRoute::createSerializerAlt)),
         LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) WarpRoute::createSerializerSecondary))
      };
      childSerializers = lazys;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof WarpRoute)) {
         return false;
      } else {
         WarpRoute warpRoute = (WarpRoute)other;
         if (!Objects.equals(this.name, warpRoute.name)) {
            return false;
         } else if (!Objects.equals(this.warpCommand, warpRoute.warpCommand)) {
            return false;
         } else {
            return !(this.island != warpRoute.island) && (Objects.equals(this.waypoints, warpRoute.waypoints));
         }
      }
   }

   @Override
   public String toString() {
      List waypoints2 = this.waypoints;
      SkyBlockProfileTracker.Stage island2 = this.island;
      String warpCommand2 = this.warpCommand;
      String name2 = this.name;
      return "WarpRoute(name=" + name2 + ", warpCommand=" + warpCommand2 + ", island=" + island2 + ", waypoints=" + waypoints2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.name.hashCode();
      idx = idx * 31 + this.warpCommand.hashCode();
      idx = idx * 31 + (this.island == null ? 0 : this.island.hashCode());
      return idx * 31 + this.waypoints.hashCode();
   }

   public final SkyBlockProfileTracker.Stage getIsland() {
      return this.island;
   }

   @JvmStatic
   public static final void writeSelfAlt(WarpRoute warpRoute, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      RouteBase.writeSelf(warpRoute, compositeEncoder, serialDescriptor);
      Lazy[] lazys = childSerializers;
      compositeEncoder.encodeStringElement(serialDescriptor, 0, warpRoute.getDisplayName());
      compositeEncoder.encodeStringElement(serialDescriptor, 1, warpRoute.warpCommand);
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 2)) || (warpRoute.island != null)) {
         compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 2, (SerializationStrategy)lazys[2].getValue(), warpRoute.island);
      }

      compositeEncoder.encodeSerializableElement(serialDescriptor, 3, (SerializationStrategy)lazys[3].getValue(), warpRoute.getWaypoints());
   }

   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public static final class Serializer implements GeneratedSerializer {
      public static final WarpRoute.Serializer INSTANCE = new WarpRoute.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final void serializeTyped(Encoder encoder, WarpRoute warpRoute) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         WarpRoute.writeSelfAlt(warpRoute, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      public final WarpRoute deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         String str = null;
         String text = null;
         SkyBlockProfileTracker.Stage stage = null;
         List list = null;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         Lazy[] childSerializers2 = WarpRoute.getChildSerializers();
         if (compositeDecoder.decodeSequentially()) {
            str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
            idx |= 1;
            text = compositeDecoder.decodeStringElement(serialDescriptor, 1);
            idx |= 2;
            stage = (SkyBlockProfileTracker.Stage)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 2, (DeserializationStrategy)childSerializers2[2].getValue(), stage);
            idx |= 4;
            list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 3, (DeserializationStrategy)childSerializers2[3].getValue(), list);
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
                     text = compositeDecoder.decodeStringElement(serialDescriptor, 1);
                     idx |= 2;
                     break;
                  case 2:
                     stage = (SkyBlockProfileTracker.Stage)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 2, (DeserializationStrategy)childSerializers2[2].getValue(), stage);
                     idx |= 4;
                     break;
                  case 3:
                     list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 3, (DeserializationStrategy)childSerializers2[3].getValue(), list);
                     idx |= 8;
                     break;
                  default:
                     throw new UnknownFieldException(index);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new WarpRoute(idx, str, text, stage, list, null);
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return DESCRIPTOR;
      }

      @Override
      public final KSerializer[] childSerializers() {
         Lazy[] childSerializers2 = WarpRoute.getChildSerializers();
         return new KSerializer[]{
            StringSerializer.INSTANCE,
            StringSerializer.INSTANCE,
            BuiltinSerializersKt.getNullable((KSerializer)childSerializers2[2].getValue()),
            (KSerializer)childSerializers2[3].getValue()
         };
      }


      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serializeTyped(encoder, (WarpRoute)obj);
      }

      @Override
      public Object deserialize(Decoder decoder) {
         return this.deserializeTyped(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor("WarpRoute", INSTANCE, 4);
         pluginGeneratedSerialDescriptor.addElement("name", false);
         pluginGeneratedSerialDescriptor.addElement("warpCommand", false);
         pluginGeneratedSerialDescriptor.addElement("island", true);
         pluginGeneratedSerialDescriptor.addElement("waypoints", false);
         DESCRIPTOR = pluginGeneratedSerialDescriptor;
      }
   }

}
