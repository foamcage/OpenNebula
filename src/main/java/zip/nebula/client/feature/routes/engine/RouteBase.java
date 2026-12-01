package zip.nebula.client.feature.routes.engine;

import java.lang.annotation.Annotation;
import java.util.List;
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
import zip.nebula.client.config.setting.NamedSettingOption;

@Serializable
public abstract class RouteBase implements NamedSettingOption {
   public static final RouteBase.Companion COMPANION;
   public static final int count;
   public static final Lazy lazyValue;

   public static final KSerializer createSerializer() {
      KClass orCreateKotlinClass = Reflection.getOrCreateKotlinClass(RouteBase.class);
      KClass[] kClassArr = new KClass[]{
         Reflection.getOrCreateKotlinClass(ForagingRoute.class),
         Reflection.getOrCreateKotlinClass(IslandRoute.class),
         Reflection.getOrCreateKotlinClass(MiningRoute.class),
         Reflection.getOrCreateKotlinClass(SimpleRoute.class),
         Reflection.getOrCreateKotlinClass(WarpRoute.class)
      };
      KSerializer[] kSerializers = new KSerializer[]{
         ForagingRoute.Serializer.INSTANCE,
         IslandRoute.Serializer.INSTANCE,
         MiningRoute.Serializer.INSTANCE,
         SimpleRoute.Serializer.INSTANCE,
         WarpRoute.Serializer.INSTANCE
      };
      return new SealedClassSerializer(
         "zip.nebula.client.feature.routes.RouteBase", orCreateKotlinClass, kClassArr, kSerializers, new Annotation[0]
      );
   }


   public abstract List getWaypoints();

   public static final Lazy getLazyValue() {
      return lazyValue;
   }

   @JvmStatic
   public static final void writeSelf(RouteBase routeBase, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
   }


   public RouteBase() {
   }

   public RouteBase(int idx, SerializationConstructorMarker serializationMarker) {
   }

   public RouteBase(DefaultConstructorMarker defaultMarker) {
      this();
   }

   static {

      COMPANION = new RouteBase.Companion(null);
      count = 8;
      lazyValue = LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) RouteBase::createSerializer));
   }

   public static final class Companion {
      private KSerializer createSerializer() {
         return (KSerializer)RouteBase.getLazyValue().getValue();
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }

      public Companion() {
      }

      public final KSerializer createSerializerSecondary() {
         return this.createSerializer();
      }
   }
}
