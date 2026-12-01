package zip.nebula.client.feature.dungeonutils.route;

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
import zip.nebula.client.feature.dungeonutils.secret.DungeonBreakerDungeonNode;
import zip.nebula.client.feature.dungeonutils.secret.EtherwarpDungeonNode;
@Serializable
public abstract class DungeonNode {
   public static final DungeonNode.Companion COMPANION;
   public static final int count;
   public static final Lazy lazyValue;

   public abstract void setSecretCounter(int idx);

   public abstract void setStart(boolean flag);

   public abstract boolean isManual();


   public abstract BlockPos getPos();

   public abstract void setChain(boolean flag);

   @JvmStatic
   public static final void writeSelf(DungeonNode dungeonNode, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
   }

   public abstract boolean isChain();

   public static final KSerializer createSerializer() {
      KClass orCreateKotlinClass = Reflection.getOrCreateKotlinClass(DungeonNode.class);
      KClass[] kClassArr = new KClass[]{
         Reflection.getOrCreateKotlinClass(ChatDungeonNode.class),
         Reflection.getOrCreateKotlinClass(DungeonBreakerDungeonNode.class),
         Reflection.getOrCreateKotlinClass(EtherwarpDungeonNode.class),
         Reflection.getOrCreateKotlinClass(LeftClickItemDungeonNode.class),
         Reflection.getOrCreateKotlinClass(MovementRecorderDungeonNode.class),
         Reflection.getOrCreateKotlinClass(RightClickItemDungeonNode.class),
         Reflection.getOrCreateKotlinClass(RotateDungeonNode.class),
         Reflection.getOrCreateKotlinClass(SwapItemDungeonNode.class),
         Reflection.getOrCreateKotlinClass(WalkDungeonNode.class)
      };
      KSerializer[] kSerializers = new KSerializer[]{
         ChatDungeonNode.Serializer.INSTANCE,
         DungeonBreakerDungeonNode.Serializer.INSTANCE,
         EtherwarpDungeonNode.Serializer.INSTANCE,
         LeftClickItemDungeonNode.Serializer.INSTANCE,
         MovementRecorderDungeonNode.Serializer.INSTANCE,
         RightClickItemDungeonNode.Serializer.INSTANCE,
         RotateDungeonNode.Serializer.INSTANCE,
         SwapItemDungeonNode.Serializer.INSTANCE,
         WalkDungeonNode.Serializer.INSTANCE
      };
      return new SealedClassSerializer(
         "zip.nebula.client.feature.dungeonutils.DungeonNode", orCreateKotlinClass, kClassArr, kSerializers, new Annotation[0]
      );
   }

   public abstract int getSecretCounter();

   public abstract void setManual(boolean flag);

   public abstract boolean isAwaitBat();

   public abstract void setEnd(boolean flag);

   public DungeonNode(DefaultConstructorMarker defaultMarker) {
      this();
   }

   public DungeonNode(int idx, SerializationConstructorMarker serializationMarker) {
   }

   public DungeonNode() {
   }

   static {
      if (!isSupported()) {
      }

      COMPANION = new DungeonNode.Companion(null);
      count = 8;
      lazyValue = LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) DungeonNode::createSerializer));
   }

   public abstract int getNextDelay();

   public abstract void setAwaitBat(boolean flag);

   public abstract void setNextDelay(int idx);

   public static final Lazy getLazyValue() {
      return lazyValue;
   }

   public abstract boolean isEnd();

   public static boolean isSupported() {
      return true;
   }

   public abstract boolean isStart();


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
         return (KSerializer)DungeonNode.getLazyValue().getValue();
      }
   }
}
