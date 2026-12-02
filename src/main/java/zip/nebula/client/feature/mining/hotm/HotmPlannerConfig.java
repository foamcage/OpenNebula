package zip.nebula.client.feature.mining.hotm;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.LazyThreadSafetyMode;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.StringsKt;
import kotlinx.serialization.DeserializationStrategy;
import kotlinx.serialization.KSerializer;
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
import zip.nebula.client.util.kotlin.KotlinResultUtils;
@Serializable
public final class HotmPlannerConfig {
   public static final HotmPlannerConfig.Companion COMPANION = new HotmPlannerConfig.Companion(null);
   public final int version;
   public final HotmPresetPlanType preset;
   public final HotmPlan customPlan;
   public final Map presetOverrides;
   public final List customPlans;
   public final String selectedCustomPlanId;
   public static final int COMPOSE_STABILITY = 0;
   public static final Lazy[] childSerializers;

   public final HotmPlannerConfig getHotmPlanner() {
      return this.preset == HotmPresetPlanType.CUSTOM
         ? this
         : copyWithDefaults(this, 0, null, null, MapsKt.minus(this.presetOverrides, this.preset), null, null, 55, null);
   }

   public static final KSerializer createSerializer() {
      return new LinkedHashMapSerializer(HotmPresetPlanType.Companion.getKSerializer(), HotmPlan.Serializer.INSTANCE);
   }

   public static final String resolveCustomPlan(int idx) {
      return "Custom Plan " + idx;
   }

   public final HotmPlannerConfig getHotmPlannerSecondary() {
      HotmSavedPlan hotmSaved = this.getHotmSaved();
      if (hotmSaved == null) {
         return this;
      } else {
         HotmSavedPlan hotmSavedPlan = hotmSaved;
         Iterable customPlans2 = this.customPlans;
         Collection list = new ArrayList();

         for (Object item : customPlans2) {
            HotmSavedPlan hotmSavedPlan2 = (HotmSavedPlan)item;
            if (!Objects.equals(hotmSavedPlan2.getId(), hotmSavedPlan.getId())) {
               list.add(item);
            }
         }

         List list2 = (List)list;
         return list2.isEmpty()
            ? copyWithDefaults(this, 0, HotmPresetPlanType.DWARVEN_COMMISSIONS, null, null, CollectionsKt.emptyList(), null, 13, null)
            : copyWithDefaults(this, 0, null, null, null, list2, ((HotmSavedPlan)CollectionsKt.first(list2)).getId(), 15, null);
      }
   }

   public final boolean isConfigReady() {
      return this.preset != HotmPresetPlanType.CUSTOM && this.presetOverrides.containsKey(this.preset);
   }

   public static final String resolveCustom(int idx) {
      return "custom-" + idx;
   }

   public static final Integer resolveCount(int idx) {
      return idx + 1;
   }

   public final String getText() {
      String str;
      if (this.preset == HotmPresetPlanType.CUSTOM) {
         HotmSavedPlan hotmSaved = this.getHotmSaved();
         if (hotmSaved != null) {
            str = hotmSaved.getName();
            if (str != null) {
               return str;
            }
         }

         str = "Custom Plan";
      } else {
         str = this.preset.getLabel();
      }

      return str;
   }

   public final HotmPlan getHotmPlan() {
      HotmPlan hotmPlan;
      if (this.preset == HotmPresetPlanType.CUSTOM) {
         HotmSavedPlan hotmSaved = this.getHotmSaved();
         if (hotmSaved != null) {
            hotmPlan = hotmSaved.getPlan();
            if (hotmPlan != null) {
               return hotmPlan;
            }
         }

         hotmPlan = new HotmPlan(0, null, null, null, null, null, 63, null);
      } else {
         hotmPlan = (HotmPlan)this.presetOverrides.get(this.preset);
         if (hotmPlan == null) {
            hotmPlan = this.preset.getHotmPlan();
         }
      }

      return hotmPlan;
   }

   public static HotmPlannerConfig copyWithDefaults(
      HotmPlannerConfig hotmPlannerConfig, int idx, HotmPresetPlanType hotmPresetPlanType, HotmPlan hotmPlan, Map map, List list, String str, int index, Object obj
   ) {
      if ((index & 1) != 0) {
         idx = hotmPlannerConfig.version;
      }

      if ((index & 2) != 0) {
         hotmPresetPlanType = hotmPlannerConfig.preset;
      }

      if ((index & 4) != 0) {
         hotmPlan = hotmPlannerConfig.customPlan;
      }

      if ((index & 8) != 0) {
         map = hotmPlannerConfig.presetOverrides;
      }

      if ((index & 16) != 0) {
         list = hotmPlannerConfig.customPlans;
      }

      if ((index & 32) != 0) {
         str = hotmPlannerConfig.selectedCustomPlanId;
      }

      return hotmPlannerConfig.copy(idx, hotmPresetPlanType, hotmPlan, map, list, str);
   }

   public static final String resolveCustomSecondary(int idx) {
      return "custom-" + idx;
   }

   public final HotmPlannerConfig copy(int idx, HotmPresetPlanType hotmPresetPlanType, HotmPlan hotmPlan, Map map, List list, String str) {
      return new HotmPlannerConfig(idx, hotmPresetPlanType, hotmPlan, map, list, str);
   }

   public final Map getPresetOverrides() {
      return this.presetOverrides;
   }

   public final String getSelectedCustomPlanId() {
      return this.selectedCustomPlanId;
   }

   public final HotmPresetPlanType getPreset() {
      return this.preset;
   }

   public static final Lazy[] getChildSerializers() {
      return childSerializers;
   }

   public static HotmPlannerConfig copyWithDefaults(HotmPlannerConfig hotmPlannerConfig, String str, HotmPlan hotmPlan, int idx, Object obj) {
      if ((idx & 1) != 0) {
         str = null;
      }

      if ((idx & 2) != 0) {
         hotmPlan = new HotmPlan(0, null, null, null, null, null, 63, null);
      }

      return hotmPlannerConfig.resolveHotmPlanner(str, hotmPlan);
   }

   public final HotmPlannerConfig resolveHotmPlanner(String str) {
      HotmSavedPlan hotmSaved = this.getHotmSaved();
      if (hotmSaved == null) {
         return this;
      } else {
         HotmSavedPlan hotmSavedPlan = hotmSaved;
         String text = StringsKt.trim(str).toString();
         if (text.length() == 0) {
            return this;
         } else {
            Iterable customPlans2 = this.customPlans;
            Object obj = null;
            Object item2 = null;
            Object item3 = null;
            byte sizeDp = 0;
            Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(customPlans2, 10));

            for (Object item : customPlans2) {
               HotmSavedPlan hotmSavedPlan2 = (HotmSavedPlan)item;
               list.add(
                  Objects.equals(hotmSavedPlan2.getId(), hotmSavedPlan.getId()) ? HotmSavedPlan.copyWithDefaults(hotmSavedPlan2, null, text, null, 5, null) : hotmSavedPlan2
               );
            }

            List list2 = (List)list;
            return copyWithDefaults(this, sizeDp, (HotmPresetPlanType)item3, (HotmPlan)item2, (Map)obj, list2, null, 47, null);
         }
      }
   }

   public final HotmPlannerConfig getHotmPlannerAlt() {
      HotmPlan hotmPlan = null;
      List list = this.version < 2 && this.customPlans.isEmpty()
         ? CollectionsKt.listOf(new HotmSavedPlan("custom-1", "Custom Plan", this.customPlan.getHotmPlan()))
         : this.customPlans;
      Set set = new LinkedHashSet();
      Iterable iterable = list;
      Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
      int idx = 0;

      for (Object item : iterable) {
         int index = idx++;
         if (index < 0) {
            CollectionsKt.throwIndexOverflow();
         }

         HotmSavedPlan hotmSavedPlan = (HotmSavedPlan)item;
         String str = StringsKt.trim(hotmSavedPlan.getId()).toString();
         String text;
         if (str.length() > 0 && set.add(str)) {
            text = str;
         } else {
            Sequence sequence = SequencesKt.map(
               SequencesKt.generateSequence(Integer.valueOf(index + 1), ((kotlin.jvm.functions.Function1) number -> HotmPlannerConfig.resolveCount(KotlinReflectBridge.unboxInt(number)))), ((kotlin.jvm.functions.Function1) number -> HotmPlannerConfig.resolveCustomSecondary(KotlinReflectBridge.unboxInt(number)))
            );
            Iterator it = sequence.iterator();

            Object obj;
            String text2;
            do {
               if (!it.hasNext()) {
                  throw new NoSuchElementException("Sequence contains no element matching the predicate.");
               }

               obj = it.next();
               text2 = (String)obj;
            } while (!set.add(text2));

            text = (String)obj;
         }

         String text3 = text;
         HotmSavedPlan hotmSavedPlan2 = hotmSavedPlan;
         String text4 = text3;
         CharSequence text5 = StringsKt.take(StringsKt.trim(hotmSavedPlan.getName()).toString(), 40);
         Object item2;
         if (text5.length() == 0) {
            String text6 = "Custom Plan " + (index + 1);
            hotmSavedPlan2 = hotmSavedPlan;
            text4 = text3;
            item2 = text6;
         } else {
            item2 = text5;
         }

         list2.add(hotmSavedPlan2.copy(text4, (String)item2, hotmSavedPlan.getPlan().getHotmPlan()));
      }

      List list3;
      Object text7;
      label149: {
         list3 = (List)list2;
         if (this.selectedCustomPlanId != null) {
            String selectedCustomPlanId2 = this.selectedCustomPlanId;
            String text8 = selectedCustomPlanId2;
            Iterable iterable2 = list3;
            boolean matched;
            if (iterable2 instanceof Collection && ((Collection)iterable2).isEmpty()) {
               matched = false;
            } else {
               Iterator it2 = iterable2.iterator();

               matched = false;
               while (it2.hasNext()) {

                  Object item3 = it2.next();
                  HotmSavedPlan hotmSavedPlan3 = (HotmSavedPlan)item3;
                  if (Objects.equals(hotmSavedPlan3.getId(), text8)) {
                     matched = true;
                     break;
                  }
               }
            }

            text7 = matched ? selectedCustomPlanId2 : null;
            if ((matched ? selectedCustomPlanId2 : null) != null) {
               break label149;
            }
         }

         HotmSavedPlan hotmSavedPlan4 = (HotmSavedPlan)CollectionsKt.firstOrNull(list3);
         text7 = hotmSavedPlan4 != null ? hotmSavedPlan4.getId() : null;
      }

      String text9 = ((String) text7);
      HotmPresetPlanType hotmPresetPlanType = this.preset == HotmPresetPlanType.CUSTOM && list3.isEmpty()
         ? HotmPresetPlanType.DWARVEN_COMMISSIONS
         : this.preset;
      Map presetOverrides2 = this.presetOverrides;
      Collection list4 = new ArrayList();

      for (Entry entry : ((Iterable<java.util.Map.Entry>)(presetOverrides2.entrySet()))) {
         HotmPresetPlanType key = (HotmPresetPlanType)entry.getKey();
         HotmPlan value = (HotmPlan)entry.getValue();
         Pair pair;
         if (key == HotmPresetPlanType.CUSTOM) {
            pair = null;
         } else {
            HotmPlan hotmPlan2 = value.getHotmPlan();
            HotmPlan hotmPlan3 = !Objects.equals(hotmPlan2, key.getHotmPlan()) ? hotmPlan2 : null;
            if (hotmPlan3 != null) {
               HotmPlan hotmPlan4 = hotmPlan3;
               pair = TuplesKt.to(key, hotmPlan4);
            } else {
               pair = null;
            }
         }

         if (pair != null) {
            Pair pair2 = pair;
            list4.add(pair2);
         }
      }

      Map map = MapsKt.toMap((List)list4);
      Iterable iterable3 = list3;
      Iterator it3 = iterable3.iterator();

      text7 = null;
      while (it3.hasNext()) {
            Object item4 = it3.next();
            HotmSavedPlan hotmSavedPlan5 = (HotmSavedPlan)item4;
            if (!Objects.equals(hotmSavedPlan5.getId(), text9)) {
               continue;
            }

            text7 = item4;
            break;
         }

      label114: {
         Object hotmSavedPlan6 = (text7);
         if ((HotmSavedPlan)(text7) != null) {
            hotmPlan = ((HotmSavedPlan) hotmSavedPlan6).getPlan();
            if (hotmPlan != null) {
               break label114;
            }
         }

         hotmPlan = this.customPlan.getHotmPlan();
      }

      HotmPlan hotmPlan5 = hotmPlan;
      return this.copy(2, hotmPresetPlanType, hotmPlan5, map, list3, text9);
   }

   public final List getCustomPlans() {
      return this.customPlans;
   }

   public HotmPlannerConfig() {
      this(0, null, null, null, null, null, 63, null);
   }

   public HotmPlannerConfig(int idx, int index, HotmPresetPlanType hotmPresetPlanType, HotmPlan hotmPlan, Map map, List list, String str, SerializationConstructorMarker serializationMarker) {
      if ((0 & idx) != 0) {
         PluginExceptionsKt.throwMissingFieldException(idx, 0, HotmPlannerConfig.Serializer.INSTANCE.getDescriptor());
      }

      super();
      if ((idx & 1) == 0) {
         this.version = 2;
      } else {
         this.version = index;
      }

      if ((idx & 2) == 0) {
         this.preset = HotmPresetPlanType.DWARVEN_COMMISSIONS;
      } else {
         this.preset = hotmPresetPlanType;
      }

      if ((idx & 4) == 0) {
         this.customPlan = HotmTreePresets.INSTANCE.getDWARVEN_COMMISSIONS();
      } else {
         this.customPlan = hotmPlan;
      }

      if ((idx & 8) == 0) {
         this.presetOverrides = MapsKt.emptyMap();
      } else {
         this.presetOverrides = map;
      }

      if ((idx & 16) == 0) {
         this.customPlans = CollectionsKt.emptyList();
      } else {
         this.customPlans = list;
      }

      if ((idx & 32) == 0) {
         this.selectedCustomPlanId = null;
      } else {
         this.selectedCustomPlanId = str;
      }
   }

   public HotmPlannerConfig(int idx, HotmPresetPlanType hotmPresetPlanType, HotmPlan hotmPlan, Map map, List list, String str, int index, DefaultConstructorMarker defaultMarker) {
      if ((index & 1) != 0) {
         idx = 2;
      }

      if ((index & 2) != 0) {
         hotmPresetPlanType = HotmPresetPlanType.DWARVEN_COMMISSIONS;
      }

      if ((index & 4) != 0) {
         hotmPlan = HotmTreePresets.INSTANCE.getDWARVEN_COMMISSIONS();
      }

      if ((index & 8) != 0) {
         map = MapsKt.emptyMap();
      }

      if ((index & 16) != 0) {
         list = CollectionsKt.emptyList();
      }

      if ((index & 32) != 0) {
         str = null;
      }

      this(idx, hotmPresetPlanType, hotmPlan, map, list, str);
   }

   public HotmPlannerConfig(int version2, HotmPresetPlanType preset2, HotmPlan customPlan2, Map presetOverrides2, List customPlans2, String selectedCustomPlanId2) {
      super();
      this.version = version2;
      this.preset = preset2;
      this.customPlan = customPlan2;
      this.presetOverrides = presetOverrides2;
      this.customPlans = customPlans2;
      this.selectedCustomPlanId = selectedCustomPlanId2;
   }

   static {
      Lazy[] lazys = new Lazy[]{
         null,
         LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) HotmPlannerConfig::createSerializerAlt)),
         null,
         LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) HotmPlannerConfig::createSerializer)),
         LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) HotmPlannerConfig::createSerializerSecondary)),
         null
      };
      childSerializers = lazys;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof HotmPlannerConfig)) {
         return false;
      } else {
         HotmPlannerConfig hotmPlannerConfig = (HotmPlannerConfig)other;
         if (this.version != hotmPlannerConfig.version) {
            return false;
         } else if (this.preset != hotmPlannerConfig.preset) {
            return false;
         } else if (!Objects.equals(this.customPlan, hotmPlannerConfig.customPlan)) {
            return false;
         } else if (!Objects.equals(this.presetOverrides, hotmPlannerConfig.presetOverrides)) {
            return false;
         } else {
            return (Objects.equals(this.customPlans, hotmPlannerConfig.customPlans)) && (Objects.equals(this.selectedCustomPlanId, hotmPlannerConfig.selectedCustomPlanId));
         }
      }
   }

   @Override
   public String toString() {
      String selectedCustomPlanId2 = this.selectedCustomPlanId;
      List customPlans2 = this.customPlans;
      Map presetOverrides2 = this.presetOverrides;
      HotmPlan customPlan2 = this.customPlan;
      HotmPresetPlanType preset2 = this.preset;
      int version2 = this.version;
      return "HotmPlannerConfig(version="
         + version2
         + ", preset="
         + preset2
         + ", customPlan="
         + customPlan2
         + ", presetOverrides="
         + presetOverrides2
         + ", customPlans="
         + customPlans2
         + ", selectedCustomPlanId="
         + selectedCustomPlanId2
         + ")";
   }

   @Override
   public int hashCode() {
      int idx = Integer.hashCode(this.version);
      idx = idx * 31 + this.preset.hashCode();
      idx = idx * 31 + this.customPlan.hashCode();
      idx = idx * 31 + this.presetOverrides.hashCode();
      idx = idx * 31 + this.customPlans.hashCode();
      return idx * 31 + (this.selectedCustomPlanId == null ? 0 : this.selectedCustomPlanId.hashCode());
   }

   public static final Integer resolveCountSecondary(int idx) {
      return idx + 1;
   }

   public static final KSerializer createSerializerSecondary() {
      return new ArrayListSerializer(HotmSavedPlan.Serializer.INSTANCE);
   }

   public final HotmPlannerConfig resolveHotmPlanner(String str, HotmPlan hotmPlan) {
      String text = null;
      Sequence sequence = SequencesKt.map(
         SequencesKt.generateSequence(Integer.valueOf(1), ((kotlin.jvm.functions.Function1) number -> HotmPlannerConfig.resolveCountAlt(KotlinReflectBridge.unboxInt(number)))), ((kotlin.jvm.functions.Function1) number -> HotmPlannerConfig.resolveCustom(KotlinReflectBridge.unboxInt(number)))
      );

      for (Object item : KotlinResultUtils.iterable(sequence)) {
         String text2 = (String)item;
         Iterable customPlans2 = this.customPlans;
         boolean flag;
         if (customPlans2 instanceof Collection && ((Collection)customPlans2).isEmpty()) {
            flag = true;
         } else {
            Iterator it = customPlans2.iterator();

            flag = true;
            while (it.hasNext()) {

               Object obj = it.next();
               HotmSavedPlan hotmSavedPlan = (HotmSavedPlan)obj;
               if (Objects.equals(hotmSavedPlan.getId(), text2)) {
                  flag = false;
                  break;
               }
            }
         }

         if (flag) {
            String text3 = (String)item;
            Sequence sequence2 = SequencesKt.map(
               SequencesKt.generateSequence(Integer.valueOf(1), ((kotlin.jvm.functions.Function1) number -> HotmPlannerConfig.resolveCountSecondary(KotlinReflectBridge.unboxInt(number)))), ((kotlin.jvm.functions.Function1) number -> HotmPlannerConfig.resolveCustomPlan(KotlinReflectBridge.unboxInt(number)))
            );

            for (Object var11_2 : KotlinResultUtils.iterable(sequence2)) {
               String text4 = ((java.lang.String)(var11_2));
               Iterable customPlans3 = this.customPlans;
               if (customPlans3 instanceof Collection && ((Collection)customPlans3).isEmpty()) {
                  flag = true;
               } else {
                  Iterator it2 = customPlans3.iterator();

                  flag = true;
                  while (it2.hasNext()) {

                     Object item2 = it2.next();
                     HotmSavedPlan hotmSavedPlan2 = (HotmSavedPlan)item2;
                     if (Objects.equals(hotmSavedPlan2.getName(), text4)) {
                        flag = false;
                        break;
                     }
                  }
               }

               if (flag) {
                  String text5;
                  label59: {
                     String text6 = ((java.lang.String)(text2));
                     text = text3;
                     if (str != null) {
                        text5 = StringsKt.trim(str).toString();
                        if (text5 != null) {
                           text2 = text5;
                           boolean matched = ((String)(text2)).length() > 0;
                           text = text3;
                           text5 = matched ? ((java.lang.String)(text2)) : null;
                           if ((matched ? text2 : null) != null) {
                              break label59;
                           }
                        }
                     }

                     text5 = text6;
                  }

                  String text7 = text5;
                  String text8 = text;
                  HotmSavedPlan hotmSavedPlan3 = new HotmSavedPlan(text8, text7, hotmPlan);
                  return copyWithDefaults(this, 0, HotmPresetPlanType.CUSTOM, null, null, CollectionsKt.plus(this.customPlans, hotmSavedPlan3), text3, 13, null);
               }
            }

            throw new NoSuchElementException("Sequence contains no element matching the predicate.");
         }
      }

      throw new NoSuchElementException("Sequence contains no element matching the predicate.");
   }

   public final HotmSavedPlan getHotmSaved() {
      Iterable customPlans2 = this.customPlans;
      Iterator it = customPlans2.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {
            Object item = it.next();
            HotmSavedPlan hotmSavedPlan = (HotmSavedPlan)item;
            if (!Objects.equals(hotmSavedPlan.getId(), this.selectedCustomPlanId)) {
               continue;
            }

            obj = (HotmSavedPlan)item;
            break;
         }

      if (obj == null) {
         obj = (HotmSavedPlan)CollectionsKt.firstOrNull(this.customPlans);
      }

      return ((HotmSavedPlan)(obj));
   }

   @JvmStatic
   public static final void writeSelf(HotmPlannerConfig hotmPlannerConfig, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      Lazy[] lazys = childSerializers;
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 0)) || (hotmPlannerConfig.version != 2)) {
         compositeEncoder.encodeIntElement(serialDescriptor, 0, hotmPlannerConfig.version);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 1)) || (hotmPlannerConfig.preset != HotmPresetPlanType.DWARVEN_COMMISSIONS)) {
         compositeEncoder.encodeSerializableElement(serialDescriptor, 1, (SerializationStrategy)lazys[1].getValue(), hotmPlannerConfig.preset);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 2)) || (!Objects.equals(hotmPlannerConfig.customPlan, HotmTreePresets.INSTANCE.getDWARVEN_COMMISSIONS()))) {
         compositeEncoder.encodeSerializableElement(serialDescriptor, 2, HotmPlan.Serializer.INSTANCE, hotmPlannerConfig.customPlan);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 3)) || (!Objects.equals(hotmPlannerConfig.presetOverrides, MapsKt.emptyMap()))) {
         compositeEncoder.encodeSerializableElement(serialDescriptor, 3, (SerializationStrategy)lazys[3].getValue(), hotmPlannerConfig.presetOverrides);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 4)) || (!Objects.equals(hotmPlannerConfig.customPlans, CollectionsKt.emptyList()))) {
         compositeEncoder.encodeSerializableElement(serialDescriptor, 4, (SerializationStrategy)lazys[4].getValue(), hotmPlannerConfig.customPlans);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 5)) || (hotmPlannerConfig.selectedCustomPlanId != null)) {
         compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 5, StringSerializer.INSTANCE, hotmPlannerConfig.selectedCustomPlanId);
      }
   }

   public static final KSerializer createSerializerAlt() {
      return HotmPresetPlanType.Companion.getKSerializer();
   }

   public static final Integer resolveCountAlt(int idx) {
      return idx + 1;
   }

   public final HotmPlannerConfig resolveHotmPlannerAlt(HotmPlan hotmPlan) {
      if (this.preset != HotmPresetPlanType.CUSTOM) {
         Map map = Objects.equals(hotmPlan, this.preset.getHotmPlan())
            ? MapsKt.minus(this.presetOverrides, this.preset)
            : MapsKt.plus(this.presetOverrides, TuplesKt.to(this.preset, hotmPlan));
         return copyWithDefaults(this, 0, null, null, map, null, null, 55, null);
      } else {
         HotmSavedPlan hotmSaved = this.getHotmSaved();
         if (hotmSaved == null) {
            return this;
         } else {
            HotmSavedPlan hotmSavedPlan = hotmSaved;
            Iterable customPlans2 = this.customPlans;
            Object obj = null;
            Object item2 = null;
            Object item3 = null;
            byte sizeDp = 0;
            Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(customPlans2, 10));

            for (Object item : customPlans2) {
               HotmSavedPlan hotmSavedPlan2 = (HotmSavedPlan)item;
               list.add(
                  Objects.equals(hotmSavedPlan2.getId(), hotmSavedPlan.getId()) ? HotmSavedPlan.copyWithDefaults(hotmSavedPlan2, null, null, hotmPlan, 3, null) : hotmSavedPlan2
               );
            }

            List list2 = (List)list;
            return copyWithDefaults(this, sizeDp, (HotmPresetPlanType)item3, (HotmPlan)item2, (Map)obj, list2, null, 47, null);
         }
      }
   }

   public static final class Companion {
      public final KSerializer createSerializer() {
         return HotmPlannerConfig.Serializer.INSTANCE;
      }

      public Companion() {
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }

   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public static final class Serializer implements GeneratedSerializer {
      public static final HotmPlannerConfig.Serializer INSTANCE = new HotmPlannerConfig.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final HotmPlannerConfig deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         int index = 0;
         HotmPresetPlanType hotmPresetPlanType = null;
         HotmPlan hotmPlan = null;
         Map map = null;
         List list = null;
         String str = null;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         Lazy[] childSerializers2 = HotmPlannerConfig.getChildSerializers();
         if (compositeDecoder.decodeSequentially()) {
            index = compositeDecoder.decodeIntElement(serialDescriptor, 0);
            idx |= 1;
            hotmPresetPlanType = (HotmPresetPlanType)compositeDecoder.decodeSerializableElement(serialDescriptor, 1, (DeserializationStrategy)childSerializers2[1].getValue(), hotmPresetPlanType);
            idx |= 2;
            hotmPlan = (HotmPlan)compositeDecoder.decodeSerializableElement(serialDescriptor, 2, HotmPlan.Serializer.INSTANCE, hotmPlan);
            idx |= 4;
            map = (Map)compositeDecoder.decodeSerializableElement(serialDescriptor, 3, (DeserializationStrategy)childSerializers2[3].getValue(), map);
            idx |= 8;
            list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 4, (DeserializationStrategy)childSerializers2[4].getValue(), list);
            idx |= 16;
            str = (String)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 5, StringSerializer.INSTANCE, str);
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
                     hotmPresetPlanType = (HotmPresetPlanType)compositeDecoder.decodeSerializableElement(serialDescriptor, 1, (DeserializationStrategy)childSerializers2[1].getValue(), hotmPresetPlanType);
                     idx |= 2;
                     break;
                  case 2:
                     hotmPlan = (HotmPlan)compositeDecoder.decodeSerializableElement(serialDescriptor, 2, HotmPlan.Serializer.INSTANCE, hotmPlan);
                     idx |= 4;
                     break;
                  case 3:
                     map = (Map)compositeDecoder.decodeSerializableElement(serialDescriptor, 3, (DeserializationStrategy)childSerializers2[3].getValue(), map);
                     idx |= 8;
                     break;
                  case 4:
                     list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 4, (DeserializationStrategy)childSerializers2[4].getValue(), list);
                     idx |= 16;
                     break;
                  case 5:
                     str = (String)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 5, StringSerializer.INSTANCE, str);
                     idx |= 32;
                     break;
                  default:
                     throw new UnknownFieldException(index2);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new HotmPlannerConfig(idx, index, hotmPresetPlanType, hotmPlan, map, list, str, null);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
            "zip.nebula.client.feature.mining.HotmPlannerConfig", INSTANCE, 6
         );
         pluginGeneratedSerialDescriptor.addElement("version", true);
         pluginGeneratedSerialDescriptor.addElement("preset", true);
         pluginGeneratedSerialDescriptor.addElement("customPlan", true);
         pluginGeneratedSerialDescriptor.addElement("presetOverrides", true);
         pluginGeneratedSerialDescriptor.addElement("customPlans", true);
         pluginGeneratedSerialDescriptor.addElement("selectedCustomPlanId", true);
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
         this.serializeTyped(encoder, (HotmPlannerConfig)obj);
      }

      public final void serializeTyped(Encoder encoder, HotmPlannerConfig hotmPlannerConfig) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         HotmPlannerConfig.writeSelf(hotmPlannerConfig, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }


      @Override
      public final KSerializer[] childSerializers() {
         Lazy[] childSerializers2 = HotmPlannerConfig.getChildSerializers();
         return new KSerializer[]{
            IntSerializer.INSTANCE,
            (KSerializer)childSerializers2[1].getValue(),
            HotmPlan.Serializer.INSTANCE,
            (KSerializer)childSerializers2[3].getValue(),
            (KSerializer)childSerializers2[4].getValue(),
            BuiltinSerializersKt.getNullable(StringSerializer.INSTANCE)
         };
      }
   }
}
