package zip.nebula.client.feature.mining.hotm;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.LazyThreadSafetyMode;
import kotlin.NoWhenBranchMatchedException;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.IntRange;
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
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
@Serializable
public final class HotmPlan {
   public final int version;
   public final List unlocks;
   public final List mithril;
   public final List gemstone;
   public final List glacite;
   public final List core;
   public static final int COMPOSE_STABILITY = 0;
   public static final Lazy[] childSerializers;

   public static final KSerializer createSerializer() {
      return new ArrayListSerializer(HotmMilestone.Serializer.INSTANCE);
   }

   public final HotmPlan resolveHotmPlan(HotmPowderType hotmPowderType, List list) {
      return switch (hotmPowderType) {
         case MITHRIL -> copyWithDefaults(this, 0, null, list, null, null, null, 59, null);
         case GEMSTONE -> copyWithDefaults(this, 0, null, null, list, null, null, 55, null);
         case GLACITE -> copyWithDefaults(this, 0, null, null, null, list, null, 47, null);
         default -> throw new NoWhenBranchMatchedException();
      };
   }

   public static HotmPlan copyWithDefaults(HotmPlan hotmPlan, int idx, List list, List list2, List list3, List list4, List list5, int index, Object obj) {
      if ((index & 1) != 0) {
         idx = hotmPlan.version;
      }

      if ((index & 2) != 0) {
         list = hotmPlan.unlocks;
      }

      if ((index & 4) != 0) {
         list2 = hotmPlan.mithril;
      }

      if ((index & 8) != 0) {
         list3 = hotmPlan.gemstone;
      }

      if ((index & 16) != 0) {
         list4 = hotmPlan.glacite;
      }

      if ((index & 32) != 0) {
         list5 = hotmPlan.core;
      }

      return hotmPlan.copy(idx, list, list2, list3, list4, list5);
   }

   public static final KSerializer createSerializerSecondary() {
      return new ArrayListSerializer(HotmMilestone.Serializer.INSTANCE);
   }

   private static final List resolveItems(HotmPlan hotmPlan, HotmPowderType hotmPowderType) {
      boolean flag = false;
      Map map = new LinkedHashMap();
      Iterable iterable = hotmPlan.resolveItems(hotmPowderType);
      Collection list = new ArrayList();

      for (Object item : iterable) {
         HotmMilestone hotmMilestone = (HotmMilestone)item;
         HotmPerkId hotmPerkId = HotmPerkId.Companion.resolveHotmPerkIdForLabelPrimary(hotmMilestone.getPerkId());
         boolean matched;
         if (hotmPerkId == null) {
            matched = false;
         } else {
            label51: {
               HotmPerkId hotmPerkId2 = hotmPerkId;
               if (hotmPerkId2.resolveHotmPowderTypeForCount(hotmMilestone.getTargetLevel()) == hotmPowderType) {
                  Integer index = hotmPerkId2.getIndex();
                  int idx = index != null ? index : 0;
                  int targetLevel = hotmMilestone.getTargetLevel();
                  if (((1 <= targetLevel) && (targetLevel <= idx)) && hotmMilestone.getTargetLevel() > ((Number)map.getOrDefault(hotmMilestone.getPerkId(), 0)).intValue()) {
                     flag = true;
                     break label51;
                  }
               }

               flag = false;
            }

            boolean matched2 = flag;
            if (matched2) {
               map.put(hotmMilestone.getPerkId(), hotmMilestone.getTargetLevel());
            }

            matched = matched2;
         }

         if (matched) {
            list.add(item);
         }
      }

      return (List)list;
   }

   public final List getItems() {
      List listBuilder = CollectionsKt.createListBuilder();
      List list = listBuilder;
      Set set = new LinkedHashSet();
      Iterable unlocks2 = this.unlocks;

      for (Object item : unlocks2) {
         String str = (String)item;
         HotmPerkId hotmPerkId = HotmPerkId.Companion.resolveHotmPerkIdForLabelPrimary(str);
         if (hotmPerkId == null) {
            list.add("Unknown unlock: " + str);
         } else if (!set.add(str)) {
            list.add("Duplicate unlock: " + hotmPerkId.getLabelPrimary());
         }
      }

      unlocks2 = HotmPowderType.getEntries();

      for (Object item2 : unlocks2) {
         HotmPowderType hotmPowderType = (HotmPowderType)item2;
         Map map = new LinkedHashMap();
         Iterable iterable = this.resolveItems(hotmPowderType);

         for (Object item3 : iterable) {
            HotmMilestone hotmMilestone = (HotmMilestone)item3;
            HotmPerkId hotmPerkId2 = HotmPerkId.Companion.resolveHotmPerkIdForLabelPrimary(hotmMilestone.getPerkId());
            if (hotmPerkId2 == null) {
               list.add("Unknown " + hotmPowderType.getLabel() + " perk: " + hotmMilestone.getPerkId());
            } else if (hotmPerkId2.resolveHotmPowderTypeForCount(hotmMilestone.getTargetLevel()) != hotmPowderType) {
               list.add(hotmPerkId2.getLabelPrimary() + " level " + hotmMilestone.getTargetLevel() + " does not belong in the " + hotmPowderType.getLabel() + " queue");
            } else {
               if (hotmPerkId2.getIndex() != null) {
                  int index = hotmPerkId2.getIndex();
                  int targetLevel = hotmMilestone.getTargetLevel();
                  if ((1 <= targetLevel) && (targetLevel <= index)) {
                     if (hotmMilestone.getTargetLevel() <= ((Number)map.getOrDefault(hotmMilestone.getPerkId(), 0)).intValue()) {
                        list.add(hotmPerkId2.getLabelPrimary() + " targets must increase");
                     } else {
                        map.put(hotmMilestone.getPerkId(), hotmMilestone.getTargetLevel());
                     }
                     continue;
                  }
               }

               list.add("Invalid target for " + hotmPerkId2.getLabelPrimary() + ": " + hotmMilestone.getTargetLevel());
            }
         }
      }

      return CollectionsKt.build(listBuilder);
   }

   public final List resolveItems(HotmPowderType hotmPowderType) {
      return switch (hotmPowderType) {
         case MITHRIL -> this.mithril;
         case GEMSTONE -> this.gemstone;
         case GLACITE -> this.glacite;
         default -> throw new NoWhenBranchMatchedException();
      };
   }

   public final HotmPlan getHotmPlan() {
      if (this.core.isEmpty()) {
         Iterable iterable = CollectionsKt.distinct(this.unlocks);
         Collection list = new ArrayList();

         for (Object item : iterable) {
            String str = (String)item;
            if (HotmPerkId.Companion.resolveHotmPerkIdForLabelPrimary(str) != null) {
               list.add(item);
            }
         }

         List list2 = (List)list;
         return copyWithDefaults(
            this,
            1,
            list2,
            resolveItems(this, HotmPowderType.MITHRIL),
            resolveItems(this, HotmPowderType.GEMSTONE),
            resolveItems(this, HotmPowderType.GLACITE),
            null,
            32,
            null
         );
      } else {
         HotmPlan hotmPlan = null;
         hotmPlan = copyWithDefaults(this, 0, null, null, null, null, CollectionsKt.emptyList(), 31, null).getHotmPlan();
         Iterable core2 = this.core;
         Collection list3 = new ArrayList();

         for (Object item2 : core2) {
            boolean matched;
            label66: {
               HotmMilestone hotmMilestone = (HotmMilestone)item2;
               if (Objects.equals(hotmMilestone.getPerkId(), HotmPerkId.CORE_OF_THE_MOUNTAIN.getLabel())) {
                  int targetLevel = hotmMilestone.getTargetLevel();
                  if ((1 <= targetLevel) && (targetLevel < 11)) {
                     matched = true;
                     break label66;
                  }
               }

               matched = false;
            }

            if (matched) {
               list3.add(item2);
            }
         }

         core2 = (List)list3;
         core2 = CollectionsKt.sortedWith(core2, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         HotmMilestone cmpHotmMilestone = (HotmMilestone)_cmpA1;
         Comparable cmpTargetLevel = cmpHotmMilestone.getTargetLevel();
         cmpHotmMilestone = (HotmMilestone)_cmpB1;
         Comparable cmpComparable = cmpTargetLevel;
         return ComparisonsKt.compareValues(cmpComparable, cmpHotmMilestone.getTargetLevel());
      }));

         for (Object item3 : core2) {
            HotmMilestone hotmMilestone2 = (HotmMilestone)item3;
            hotmPlan = hotmPlan.resolveHotmPlanAlt(HotmPerkId.CORE_OF_THE_MOUNTAIN, hotmMilestone2.getTargetLevel());
         }

         return hotmPlan.getHotmPlan();
      }
   }

   public final List getUnlocks() {
      return this.unlocks;
   }

   public HotmPlan() {
      this(0, null, null, null, null, null, 63, null);
   }

   public HotmPlan(int idx, int index, List list, List list2, List list3, List list4, List list5, SerializationConstructorMarker serializationMarker) {
      if ((0 & idx) != 0) {
         PluginExceptionsKt.throwMissingFieldException(idx, 0, HotmPlan.Serializer.INSTANCE.getDescriptor());
      }

      super();
      if ((idx & 1) == 0) {
         this.version = 1;
      } else {
         this.version = index;
      }

      if ((idx & 2) == 0) {
         this.unlocks = CollectionsKt.emptyList();
      } else {
         this.unlocks = list;
      }

      if ((idx & 4) == 0) {
         this.mithril = CollectionsKt.emptyList();
      } else {
         this.mithril = list2;
      }

      if ((idx & 8) == 0) {
         this.gemstone = CollectionsKt.emptyList();
      } else {
         this.gemstone = list3;
      }

      if ((idx & 16) == 0) {
         this.glacite = CollectionsKt.emptyList();
      } else {
         this.glacite = list4;
      }

      if ((idx & 32) == 0) {
         this.core = CollectionsKt.emptyList();
      } else {
         this.core = list5;
      }
   }

   public HotmPlan(int idx, List list, List list2, List list3, List list4, List list5, int index, DefaultConstructorMarker defaultMarker) {
      if ((index & 1) != 0) {
         idx = 1;
      }

      if ((index & 2) != 0) {
         list = CollectionsKt.emptyList();
      }

      if ((index & 4) != 0) {
         list2 = CollectionsKt.emptyList();
      }

      if ((index & 8) != 0) {
         list3 = CollectionsKt.emptyList();
      }

      if ((index & 16) != 0) {
         list4 = CollectionsKt.emptyList();
      }

      if ((index & 32) != 0) {
         list5 = CollectionsKt.emptyList();
      }

      this(idx, list, list2, list3, list4, list5);
   }

   public HotmPlan(int version2, List unlocks2, List mithril2, List gemstone2, List glacite2, List core2) {
      super();
      this.version = version2;
      this.unlocks = unlocks2;
      this.mithril = mithril2;
      this.gemstone = gemstone2;
      this.glacite = glacite2;
      this.core = core2;
   }

   static {
      Lazy[] lazys = new Lazy[]{
         null,
         LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) HotmPlan::createSerializerAlt)),
         LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) HotmPlan::createSerializerFallback)),
         LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) HotmPlan::createSerializerExtra)),
         LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) HotmPlan::createSerializerSecondary)),
         LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) HotmPlan::createSerializer))
      };
      childSerializers = lazys;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof HotmPlan)) {
         return false;
      } else {
         HotmPlan hotmPlan = (HotmPlan)other;
         if (this.version != hotmPlan.version) {
            return false;
         } else if (!Objects.equals(this.unlocks, hotmPlan.unlocks)) {
            return false;
         } else if (!Objects.equals(this.mithril, hotmPlan.mithril)) {
            return false;
         } else if (!Objects.equals(this.gemstone, hotmPlan.gemstone)) {
            return false;
         } else {
            return (Objects.equals(this.glacite, hotmPlan.glacite)) && (Objects.equals(this.core, hotmPlan.core));
         }
      }
   }

   @Override
   public String toString() {
      List core2 = this.core;
      List glacite2 = this.glacite;
      List gemstone2 = this.gemstone;
      List mithril2 = this.mithril;
      List unlocks2 = this.unlocks;
      int version2 = this.version;
      return "HotmPlan(version=" + version2 + ", unlocks=" + unlocks2 + ", mithril=" + mithril2 + ", gemstone=" + gemstone2 + ", glacite=" + glacite2 + ", core=" + core2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = Integer.hashCode(this.version);
      idx = idx * 31 + this.unlocks.hashCode();
      idx = idx * 31 + this.mithril.hashCode();
      idx = idx * 31 + this.gemstone.hashCode();
      idx = idx * 31 + this.glacite.hashCode();
      return idx * 31 + this.core.hashCode();
   }

   public static final KSerializer createSerializerAlt() {
      return new ArrayListSerializer(StringSerializer.INSTANCE);
   }

   public final List resolveItemsAlt(HotmPerkId hotmPerkId) {
      Iterable entries = HotmPowderType.getEntries();
      Collection list = new ArrayList();

      for (Object item : entries) {
         HotmPowderType hotmPowderType = (HotmPowderType)item;
         Iterable iterable = this.resolveItems(hotmPowderType);
         CollectionsKt.addAll(list, iterable);
      }

      entries = (List)list;
      list = new ArrayList();

      for (Object item2 : entries) {
         HotmMilestone hotmMilestone = (HotmMilestone)item2;
         if (Objects.equals(hotmMilestone.getPerkId(), hotmPerkId.getLabel())) {
            list.add(item2);
         }
      }

      entries = (List)list;
      list = new ArrayList(CollectionsKt.collectionSizeOrDefault(entries, 10));

      for (Object item3 : entries) {
         HotmMilestone hotmMilestone2 = (HotmMilestone)item3;
         list.add(hotmMilestone2.getTargetLevel());
      }

      return (List)list;
   }

   public static final Lazy[] getChildSerializers() {
      return childSerializers;
   }

   @JvmStatic
   public static final void writeSelf(HotmPlan hotmPlan, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      Lazy[] lazys = childSerializers;
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 0)) || (hotmPlan.version != 1)) {
         compositeEncoder.encodeIntElement(serialDescriptor, 0, hotmPlan.version);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 1)) || (!Objects.equals(hotmPlan.unlocks, CollectionsKt.emptyList()))) {
         compositeEncoder.encodeSerializableElement(serialDescriptor, 1, (SerializationStrategy)lazys[1].getValue(), hotmPlan.unlocks);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 2)) || (!Objects.equals(hotmPlan.mithril, CollectionsKt.emptyList()))) {
         compositeEncoder.encodeSerializableElement(serialDescriptor, 2, (SerializationStrategy)lazys[2].getValue(), hotmPlan.mithril);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 3)) || (!Objects.equals(hotmPlan.gemstone, CollectionsKt.emptyList()))) {
         compositeEncoder.encodeSerializableElement(serialDescriptor, 3, (SerializationStrategy)lazys[3].getValue(), hotmPlan.gemstone);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 4)) || (!Objects.equals(hotmPlan.glacite, CollectionsKt.emptyList()))) {
         compositeEncoder.encodeSerializableElement(serialDescriptor, 4, (SerializationStrategy)lazys[4].getValue(), hotmPlan.glacite);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 5)) || (!Objects.equals(hotmPlan.core, CollectionsKt.emptyList()))) {
         compositeEncoder.encodeSerializableElement(serialDescriptor, 5, (SerializationStrategy)lazys[5].getValue(), hotmPlan.core);
      }
   }

   public static final KSerializer createSerializerFallback() {
      return new ArrayListSerializer(HotmMilestone.Serializer.INSTANCE);
   }

   public static final KSerializer createSerializerExtra() {
      return new ArrayListSerializer(HotmMilestone.Serializer.INSTANCE);
   }

   public final HotmPlan resolveHotmPlanAlt(HotmPerkId hotmPerkId, int idx) {
      boolean flag;
      if (1 <= idx) {
         Integer index = hotmPerkId.getIndex();
         flag = idx <= (index != null ? index : 0);
      } else {
         flag = ((0) != 0);
      }

      if (!flag) {
         String str = "Failed requirement.";
         throw new IllegalArgumentException(str.toString());
      } else {
         Object intVal = (CollectionsKt.maxOrNull(((Iterable<Comparable>)(this.resolveItemsAlt(hotmPerkId)))));
         int index2 = intVal != null ? ((Integer) intVal) : 0;
         if (hotmPerkId != HotmPerkId.CORE_OF_THE_MOUNTAIN && idx <= index2) {
            return this;
         } else {
            Object obj = null;
            obj = this;
            Iterable entries = HotmPowderType.getEntries();

            for (Object item : entries) {
               HotmPowderType hotmPowderType = (HotmPowderType)item;
               IntRange intRange = hotmPerkId.computeIntRange(hotmPowderType);
               if (!intRange.isEmpty()) {
                  int index3 = Math.min(idx, intRange.getLast());
                  if (index3 >= intRange.getFirst()) {
                     List list = CollectionsKt.toMutableList(((HotmPlan)obj).resolveItems(hotmPowderType));
                     int index4 = 0;
                     Iterator it = list.iterator();

                     flag = ((-1) != 0);
                     while (it.hasNext()) {

                        Object item2 = it.next();
                        HotmMilestone hotmMilestone = (HotmMilestone)item2;
                        if (Objects.equals(hotmMilestone.getPerkId(), hotmPerkId.getLabel()) && hotmMilestone.getTargetLevel() >= index3) {
                           flag = ((index4) != 0);
                           break;
                        }

                        index4++;
                     }

                     int index5 = ((flag) ? 1 : 0);
                     if (index5 < 0 || ((HotmMilestone)list.get(index5)).getTargetLevel() != index3 && hotmPowderType == hotmPerkId.resolveHotmPowderTypeForCount(idx)) {
                        list.add(index5 >= 0 ? index5 : list.size(), new HotmMilestone(hotmPerkId.getLabel(), index3));
                        obj = ((HotmPlan)obj).resolveHotmPlan(hotmPowderType, list);
                     }
                  }
               }
            }

            return (HotmPlan)obj;
         }
      }
   }

   public final HotmPlan copy(int idx, List list, List list2, List list3, List list4, List list5) {
      return new HotmPlan(idx, list, list2, list3, list4, list5);
   }

   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public static final class Serializer implements GeneratedSerializer {
      public static final HotmPlan.Serializer INSTANCE = new HotmPlan.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final HotmPlan deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         int index = 0;
         List list = null;
         List list2 = null;
         List list3 = null;
         List list4 = null;
         List list5 = null;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         Lazy[] childSerializers2 = HotmPlan.getChildSerializers();
         if (compositeDecoder.decodeSequentially()) {
            index = compositeDecoder.decodeIntElement(serialDescriptor, 0);
            idx |= 1;
            list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 1, (DeserializationStrategy)childSerializers2[1].getValue(), list);
            idx |= 2;
            list2 = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 2, (DeserializationStrategy)childSerializers2[2].getValue(), list2);
            idx |= 4;
            list3 = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 3, (DeserializationStrategy)childSerializers2[3].getValue(), list3);
            idx |= 8;
            list4 = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 4, (DeserializationStrategy)childSerializers2[4].getValue(), list4);
            idx |= 16;
            list5 = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 5, (DeserializationStrategy)childSerializers2[5].getValue(), list5);
            idx |= 32;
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
                     list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 1, (DeserializationStrategy)childSerializers2[1].getValue(), list);
                     idx |= 2;
                     break;
                  case 2:
                     list2 = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 2, (DeserializationStrategy)childSerializers2[2].getValue(), list2);
                     idx |= 4;
                     break;
                  case 3:
                     list3 = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 3, (DeserializationStrategy)childSerializers2[3].getValue(), list3);
                     idx |= 8;
                     break;
                  case 4:
                     list4 = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 4, (DeserializationStrategy)childSerializers2[4].getValue(), list4);
                     idx |= 16;
                     break;
                  case 5:
                     list5 = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 5, (DeserializationStrategy)childSerializers2[5].getValue(), list5);
                     idx |= 32;
                     break;
                  default:
                     throw new UnknownFieldException(index2);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new HotmPlan(idx, index, list, list2, list3, list4, list5, null);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
            "zip.nebula.client.feature.mining.HotmPlan", INSTANCE, 6
         );
         pluginGeneratedSerialDescriptor.addElement("version", true);
         pluginGeneratedSerialDescriptor.addElement("unlocks", true);
         pluginGeneratedSerialDescriptor.addElement("mithril", true);
         pluginGeneratedSerialDescriptor.addElement("gemstone", true);
         pluginGeneratedSerialDescriptor.addElement("glacite", true);
         pluginGeneratedSerialDescriptor.addElement("core", true);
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
         this.serializeTyped(encoder, (HotmPlan)obj);
      }

      public final void serializeTyped(Encoder encoder, HotmPlan hotmPlan) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         HotmPlan.writeSelf(hotmPlan, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }


      @Override
      public final KSerializer[] childSerializers() {
         Lazy[] childSerializers2 = HotmPlan.getChildSerializers();
         return new KSerializer[]{
            IntSerializer.INSTANCE,
            (KSerializer)childSerializers2[1].getValue(),
            (KSerializer)childSerializers2[2].getValue(),
            (KSerializer)childSerializers2[3].getValue(),
            (KSerializer)childSerializers2[4].getValue(),
            (KSerializer)childSerializers2[5].getValue()
         };
      }
   }


   


   public HotmPlan(java.util.List list, java.util.List list2) {
      this(0, list, list2, (java.util.List) null, (java.util.List) null, (java.util.List) null, 57, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public HotmPlan(java.util.List list, java.util.List list2, java.util.List list3, java.util.List list4) {
      this(0, list, list2, list3, list4, (java.util.List) null, 33, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
