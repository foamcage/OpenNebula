package zip.nebula.client.feature.routes.waypoint;

import java.lang.annotation.Annotation;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.LazyThreadSafetyMode;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Reflection;
import kotlin.reflect.KClass;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.SealedClassSerializer;
import kotlinx.serialization.Serializable;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.internal.SerializationConstructorMarker;

import net.minecraft.core.BlockPos;
@Serializable
public abstract class RouteWaypoint {
   public static final RouteWaypoint.Companion COMPANION;
   public Boolean flag;
   public Boolean secondaryFlag;
   public static final int count;
   public static final Lazy lazyValue;
   public static boolean active;

   public static boolean isActive() {
      return active;
   }

   public Boolean getAllowMovement() {
      return this.secondaryFlag;
   }

   public abstract BlockPos getPos();

   @JvmStatic
   public static final void writeSelf(RouteWaypoint routeWaypoint, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
   }

   public static final Lazy getLazyValue() {
      return lazyValue;
   }

   public abstract String getTypeName();

   public static final KSerializer createSerializer() {
      KClass orCreateKotlinClass = Reflection.getOrCreateKotlinClass(RouteWaypoint.class);
      KClass[] kClassArr = new KClass[]{
         Reflection.getOrCreateKotlinClass(AotvWaypoint.class),
         Reflection.getOrCreateKotlinClass(EtherwarpWaypoint.class),
         Reflection.getOrCreateKotlinClass(ItemPlaceWaypoint.class),
         Reflection.getOrCreateKotlinClass(WaitForPositionWaypoint.class),
         Reflection.getOrCreateKotlinClass(WaitTimeWaypoint.class),
         Reflection.getOrCreateKotlinClass(WalkWaypoint.class)
      };
      KSerializer[] kSerializers = new KSerializer[]{
         AotvWaypoint.Serializer.INSTANCE,
         EtherwarpWaypoint.Serializer.INSTANCE,
         ItemPlaceWaypoint.Serializer.INSTANCE,
         WaitForPositionWaypoint.Serializer.INSTANCE,
         WaitTimeWaypoint.Serializer.INSTANCE,
         WalkWaypoint.Serializer.INSTANCE
      };
      return new SealedClassSerializer(
         "zip.nebula.client.feature.routes.RouteWaypoint", orCreateKotlinClass, kClassArr, kSerializers, new Annotation[0]
      );
   }

   public static boolean isDisabled() {
      return false;
   }

   public RouteWaypoint() {
   }

   public RouteWaypoint(int idx, SerializationConstructorMarker serializationMarker) {
      this.flag = null;
      this.secondaryFlag = null;
   }

   public RouteWaypoint(DefaultConstructorMarker defaultMarker) {
      this();
   }

   static {
      if (isDisabled()) {
         setActive(true);
      }

      COMPANION = new RouteWaypoint.Companion(null);
      count = 8;
      lazyValue = LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) RouteWaypoint::createSerializer));
   }

   public static void setActive(boolean flag2) {
      active = flag2;
   }

   public Boolean getSneak() {
      return this.flag;
   }

   public static final class Companion {
      public final KSerializer createSerializer() {
         return this.createSerializerSecondary();
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }

      public Companion() {
      }

      private KSerializer createSerializerSecondary() {
         return (KSerializer)RouteWaypoint.getLazyValue().getValue();
      }
   }
}
