package zip.nebula.client.ui.hud.layout;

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
import kotlin.collections.SetsKt;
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
import kotlinx.serialization.internal.ArrayListSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.LinkedHashMapSerializer;
import kotlinx.serialization.internal.LinkedHashSetSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
@Serializable
public final class HudSaveData {
   public static final HudSaveData.Companion COMPANION = new HudSaveData.Companion(null);
   public final int version;
   public final Map layouts;
   public final Set hiddenInEditor;
   public final List modules;
   public static final Lazy[] childSerializers;

   public static final KSerializer createSerializer() {
      return new LinkedHashMapSerializer(StringSerializer.INSTANCE, HudLayout.Serializer.INSTANCE);
   }

   public final Map getLayouts() {
      return this.layouts;
   }

   public final Set getHiddenInEditor() {
      return this.hiddenInEditor;
   }

   public static final Lazy[] getChildSerializers() {
      return childSerializers;
   }

   @JvmStatic
   public static final void writeSelf(HudSaveData hudSaveData, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      Lazy[] lazys = childSerializers;
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 0)) || (hudSaveData.version != 2)) {
         compositeEncoder.encodeIntElement(serialDescriptor, 0, hudSaveData.version);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 1)) || (!Objects.equals(hudSaveData.layouts, MapsKt.emptyMap()))) {
         compositeEncoder.encodeSerializableElement(serialDescriptor, 1, (SerializationStrategy)lazys[1].getValue(), hudSaveData.layouts);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 2)) || (!Objects.equals(hudSaveData.hiddenInEditor, SetsKt.emptySet()))) {
         compositeEncoder.encodeSerializableElement(serialDescriptor, 2, (SerializationStrategy)lazys[2].getValue(), hudSaveData.hiddenInEditor);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 3)) || (!Objects.equals(hudSaveData.modules, CollectionsKt.emptyList()))) {
         compositeEncoder.encodeSerializableElement(serialDescriptor, 3, (SerializationStrategy)lazys[3].getValue(), hudSaveData.modules);
      }
   }

   public final List getModules() {
      return this.modules;
   }

   public HudSaveData(int version2, Map layouts2, Set hiddenInEditor2, List modules2) {
      this.version = version2;
      this.layouts = layouts2;
      this.hiddenInEditor = hiddenInEditor2;
      this.modules = modules2;
   }

   public HudSaveData(int idx, int index, Map map, Set set, List list, SerializationConstructorMarker serializationMarker) {
      if ((0 & idx) != 0) {
         PluginExceptionsKt.throwMissingFieldException(idx, 0, HudSaveData.Serializer.INSTANCE.getDescriptor());
      }

      super();
      if ((idx & 1) == 0) {
         this.version = 2;
      } else {
         this.version = index;
      }

      if ((idx & 2) == 0) {
         this.layouts = MapsKt.emptyMap();
      } else {
         this.layouts = map;
      }

      if ((idx & 4) == 0) {
         this.hiddenInEditor = SetsKt.emptySet();
      } else {
         this.hiddenInEditor = set;
      }

      if ((idx & 8) == 0) {
         this.modules = CollectionsKt.emptyList();
      } else {
         this.modules = list;
      }
   }

   public HudSaveData() {
      this(0, null, null, null, 15, null);
   }

   public HudSaveData(int idx, Map map, Set set, List list, int index, DefaultConstructorMarker defaultMarker) {
      if ((index & 1) != 0) {
         idx = 2;
      }

      if ((index & 2) != 0) {
         map = MapsKt.emptyMap();
      }

      if ((index & 4) != 0) {
         set = SetsKt.emptySet();
      }

      if ((index & 8) != 0) {
         list = CollectionsKt.emptyList();
      }

      this(idx, map, set, list);
   }

   static {
      Lazy[] lazys = new Lazy[]{
         null,
         LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) HudSaveData::createSerializer)),
         LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) HudSaveData::createSerializerSecondary)),
         LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) HudSaveData::createSerializerAlt))
      };
      childSerializers = lazys;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof HudSaveData)) {
         return false;
      } else {
         HudSaveData hudSaveData = (HudSaveData)other;
         if (this.version != hudSaveData.version) {
            return false;
         } else if (!Objects.equals(this.layouts, hudSaveData.layouts)) {
            return false;
         } else {
            return (Objects.equals(this.hiddenInEditor, hudSaveData.hiddenInEditor)) && (Objects.equals(this.modules, hudSaveData.modules));
         }
      }
   }

   @Override
   public String toString() {
      List modules2 = this.modules;
      Set hiddenInEditor2 = this.hiddenInEditor;
      Map layouts2 = this.layouts;
      int version2 = this.version;
      return "HudSaveData(version=" + version2 + ", layouts=" + layouts2 + ", hiddenInEditor=" + hiddenInEditor2 + ", modules=" + modules2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = Integer.hashCode(this.version);
      idx = idx * 31 + this.layouts.hashCode();
      idx = idx * 31 + this.hiddenInEditor.hashCode();
      return idx * 31 + this.modules.hashCode();
   }

   public static final KSerializer createSerializerSecondary() {
      return new LinkedHashSetSerializer(StringSerializer.INSTANCE);
   }

   public static final KSerializer createSerializerAlt() {
      return new ArrayListSerializer(LegacyHudState.Serializer.INSTANCE);
   }

   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public static final class Serializer implements GeneratedSerializer {
      public static final HudSaveData.Serializer INSTANCE = new HudSaveData.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final HudSaveData deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         int index = 0;
         Map map = null;
         Set set = null;
         List list = null;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         Lazy[] childSerializers2 = HudSaveData.getChildSerializers();
         if (compositeDecoder.decodeSequentially()) {
            index = compositeDecoder.decodeIntElement(serialDescriptor, 0);
            idx |= 1;
            map = (Map)compositeDecoder.decodeSerializableElement(serialDescriptor, 1, (DeserializationStrategy)childSerializers2[1].getValue(), map);
            idx |= 2;
            set = (Set)compositeDecoder.decodeSerializableElement(serialDescriptor, 2, (DeserializationStrategy)childSerializers2[2].getValue(), set);
            idx |= 4;
            list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 3, (DeserializationStrategy)childSerializers2[3].getValue(), list);
            idx |= 8;
         } else {
            while (flag) {
               int index2 = compositeDecoder.decodeElementIndex(serialDescriptor);
               switch (index2) {
                  case -1:
                     flag = false;
                     break;
                  case 0:
                     index = compositeDecoder.decodeIntElement(serialDescriptor, 0);
                     idx |= 1;
                     break;
                  case 1:
                     map = (Map)compositeDecoder.decodeSerializableElement(serialDescriptor, 1, (DeserializationStrategy)childSerializers2[1].getValue(), map);
                     idx |= 2;
                     break;
                  case 2:
                     set = (Set)compositeDecoder.decodeSerializableElement(serialDescriptor, 2, (DeserializationStrategy)childSerializers2[2].getValue(), set);
                     idx |= 4;
                     break;
                  case 3:
                     list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 3, (DeserializationStrategy)childSerializers2[3].getValue(), list);
                     idx |= 8;
                     break;
                  default:
                     throw new UnknownFieldException(index2);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new HudSaveData(idx, index, map, set, list, null);
      }

      public final void serializeTyped(Encoder encoder, HudSaveData hudSaveData) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         HudSaveData.writeSelf(hudSaveData, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
            "zip.nebula.client.ui.hud.HudSaveData", INSTANCE, 4
         );
         pluginGeneratedSerialDescriptor.addElement("version", true);
         pluginGeneratedSerialDescriptor.addElement("layouts", true);
         pluginGeneratedSerialDescriptor.addElement("hiddenInEditor", true);
         pluginGeneratedSerialDescriptor.addElement("modules", true);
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
         this.serializeTyped(encoder, (HudSaveData)obj);
      }


      @Override
      public final KSerializer[] childSerializers() {
         Lazy[] childSerializers2 = HudSaveData.getChildSerializers();
         return new KSerializer[]{IntSerializer.INSTANCE, (KSerializer)childSerializers2[1].getValue(), (KSerializer)childSerializers2[2].getValue(), (KSerializer)childSerializers2[3].getValue()};
      }
   }

   public static final class Companion {
      public Companion() {
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }

      public final KSerializer createSerializer() {
         return HudSaveData.Serializer.INSTANCE;
      }
   }

   public HudSaveData(java.util.Map map, java.util.Set set) {
      this(0, map, set, (java.util.List) null, 9, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
