package zip.nebula.client.feature.mining.mineshaft.corpse;

import androidx.compose.runtime.internal.StabilityInferred;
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

@Serializable
public final class CorpseCount {
   public final int tab;
   public final int looted;
   public final int givenUp;

   public CorpseCount(int tab2, int looted2, int givenUp2) {
      this.tab = tab2;
      this.looted = looted2;
      this.givenUp = givenUp2;
   }

   public final int getTab() {
      return this.tab;
   }

   public final int getLooted() {
      return this.looted;
   }

   @Override
   public String toString() {
      int givenUp2 = this.givenUp;
      int looted2 = this.looted;
      int tab2 = this.tab;
      return "CorpseCount(tab=" + tab2 + ", looted=" + looted2 + ", givenUp=" + givenUp2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = Integer.hashCode(this.tab);
      idx = idx * 31 + Integer.hashCode(this.looted);
      return idx * 31 + Integer.hashCode(this.givenUp);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof CorpseCount)) {
         return false;
      } else {
         CorpseCount corpseCount = (CorpseCount)other;
         if (this.tab != corpseCount.tab) {
            return false;
         } else {
            return !(this.looted != corpseCount.looted) && (this.givenUp == corpseCount.givenUp);
         }
      }
   }

   @JvmStatic
   public static final void writeSelf(CorpseCount corpseCount, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      compositeEncoder.encodeIntElement(serialDescriptor, 0, corpseCount.tab);
      compositeEncoder.encodeIntElement(serialDescriptor, 1, corpseCount.looted);
      compositeEncoder.encodeIntElement(serialDescriptor, 2, corpseCount.givenUp);
   }

   public CorpseCount(int idx, int tab2, int looted2, int givenUp2, SerializationConstructorMarker serializationMarker) {
      if (7 != (7 & idx)) {
         PluginExceptionsKt.throwMissingFieldException(idx, 7, CorpseCount.Serializer.INSTANCE.getDescriptor());
      }

      super();
      this.tab = tab2;
      this.looted = looted2;
      this.givenUp = givenUp2;
   }


   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public static final class Serializer implements GeneratedSerializer {
      public static final CorpseCount.Serializer INSTANCE = new CorpseCount.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final void serializeTyped(Encoder encoder, CorpseCount corpseCount) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         CorpseCount.writeSelf(corpseCount, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      public final CorpseCount deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         int index = 0;
         int index2 = 0;
         int index3 = 0;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         if (compositeDecoder.decodeSequentially()) {
            index = compositeDecoder.decodeIntElement(serialDescriptor, 0);
            idx |= 1;
            index2 = compositeDecoder.decodeIntElement(serialDescriptor, 1);
            idx |= 2;
            index3 = compositeDecoder.decodeIntElement(serialDescriptor, 2);
            idx |= 4;
         } else {
            while (flag) {
               int index4 = compositeDecoder.decodeElementIndex(serialDescriptor);
               switch (index4) {
                  case -1:
                     flag = false;
                     break;
                  case 0:
                     index = compositeDecoder.decodeIntElement(serialDescriptor, 0);
                     idx |= 1;
                     break;
                  case 1:
                     index2 = compositeDecoder.decodeIntElement(serialDescriptor, 1);
                     idx |= 2;
                     break;
                  case 2:
                     index3 = compositeDecoder.decodeIntElement(serialDescriptor, 2);
                     idx |= 4;
                     break;
                  default:
                     throw new UnknownFieldException(index4);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new CorpseCount(idx, index, index2, index3, null);
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return DESCRIPTOR;
      }

      @Override
      public final KSerializer[] childSerializers() {
         return new KSerializer[]{IntSerializer.INSTANCE, IntSerializer.INSTANCE, IntSerializer.INSTANCE};
      }


      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serializeTyped(encoder, (CorpseCount)obj);
      }

      @Override
      public Object deserialize(Decoder decoder) {
         return this.deserializeTyped(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
            "zip.nebula.client.feature.mining.CorpseCount", INSTANCE, 3
         );
         pluginGeneratedSerialDescriptor.addElement("tab", false);
         pluginGeneratedSerialDescriptor.addElement("looted", false);
         pluginGeneratedSerialDescriptor.addElement("givenUp", false);
         DESCRIPTOR = pluginGeneratedSerialDescriptor;
      }
   }
}
