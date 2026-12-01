package zip.nebula.client.feature.combat.crimson;

import androidx.compose.runtime.internal.StabilityInferred;
import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.LazyThreadSafetyMode;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.io.FilesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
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
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.HashMapSerializer;
import kotlinx.serialization.internal.LinkedHashMapSerializer;
import kotlinx.serialization.internal.LinkedHashSetSerializer;
import kotlinx.serialization.internal.LongSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
import kotlinx.serialization.json.Json;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ClientEvent;
import zip.nebula.client.skyblock.area.CrimsonFaction;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.skyblock.wardrobe.StashedKit;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.text.NebulaChatLogger;
import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class CrimsonFactionProgressStore {
   public static final CrimsonFactionProgressStore INSTANCE = new CrimsonFactionProgressStore();
   public static final Lazy lazyValue = LazyKt.lazy(((kotlin.jvm.functions.Function0) CrimsonFactionProgressStore::resolveCrimsonFaction));
   public static final Lazy primaryLazyValue = LazyKt.lazy(((kotlin.jvm.functions.Function0) CrimsonFactionProgressStore::resolveEntryMapPrimary));

   private File getTargetFile() {
      Lazy lazy = lazyValue;
      return (File)lazy.getValue();
   }

   private HashMap getEntryMap() {
      Lazy lazy = primaryLazyValue;
      return (HashMap)lazy.getValue();
   }

   private CrimsonFactionProgressStore.Profile getState() {
      CrimsonFactionProgressStore.Profile profile = (CrimsonFactionProgressStore.Profile)this.getEntryMap().get(this.resolveText());
      if (profile == null) {
         profile = new CrimsonFactionProgressStore.Profile(null, null, null, null, null, null, null, null, 255, null);
      }

      return profile;
   }

   public final CrimsonFaction getBARBARIANEnum() {
      String faction = this.getState().getFaction();
      CrimsonFaction crimsonFaction;
      if (faction != null) {
         String str = faction;
         CrimsonFaction.CompanionHandler Companion = CrimsonFaction.Companion;
         crimsonFaction = Companion.saveData(str);
      } else {
         crimsonFaction = null;
      }

      return crimsonFaction;
   }

   public final void applyBARBARIANEnum(CrimsonFaction crimsonFaction) {
      this.registerTarget(
         CrimsonFactionProgressStore.Profile.copyWithDefaults(
            this.getState(), crimsonFaction != null ? crimsonFaction.getLabel() : null, null, null, null, null, null, null, null, 254, null
         )
      );
   }

   public final Long getTimestamp() {
      return this.getState().getResetOffset();
   }

   public final void applyTimestamp(Long longVal) {
      this.registerTarget(CrimsonFactionProgressStore.Profile.copyWithDefaults(this.getState(), null, null, null, null, null, null, longVal, null, 191, null));
   }

   public final String getText() {
      return this.getState().getToyMob();
   }

   public final void logText(String str) {
      if (!Objects.equals(str, this.getState().getToyMob())) {
         NebulaChatLogger.logText("Faction Save", "The Toy's mob: " + this.getState().getToyMob() + " -> " + str);
      }

      this.registerTarget(CrimsonFactionProgressStore.Profile.copyWithDefaults(this.getState(), null, null, null, null, null, str, null, null, 223, null));
   }

   public final StashedKit getStatePrimary() {
      return this.getState().getKit();
   }

   public final void applyTransformCallback(Function1 callback) {
      StashedKit kit = this.getState().getKit();
      if (kit == null) {
         kit = new StashedKit(null, null, null, null, null, null, 63, null);
      }

      StashedKit stashedKit = (StashedKit)callback.invoke(kit);
      NebulaChatLogger.logText("Faction Save", "The kit away: " + stashedKit);
      CrimsonFactionProgressStore.Profile state = this.getState();
      Object obj = null;
      Object item = null;
      Object item2 = null;
      Object item3 = null;
      Object item4 = null;
      Object item5 = null;
      Object item6 = null;
      CrimsonFactionProgressStore.Profile profile = state;
      boolean isKitReady = stashedKit.isKitReady();
      this.registerTarget(
         CrimsonFactionProgressStore.Profile.copyWithDefaults(
            profile, (String)item6, (Set)item5, (Set)item4, (Map)item3, (Map)item2, (String)item, (Long)obj, !isKitReady ? stashedKit : null, 127, null
         )
      );
   }

   public final Set resolveItemSet(Set set) {
      return this.resolveItemSetPrimary(set).getCollected();
   }

   public final void processItemSet(Set set, String str) {
      CrimsonFactionProgressStore.Profile profile = this.resolveItemSetPrimary(set);
      if (!profile.getCollected().contains(str)) {
         Set collected = profile.getCollected();
         Set day = this.getState().getDay();
         Set set2 = collected;
         NebulaChatLogger.logText("Faction Save", "Collected today: " + str + ", on top of " + set2 + ", the day is " + set + ", saved as " + day);
         this.registerTarget(
            CrimsonFactionProgressStore.Profile.copyWithDefaults(profile, null, null, SetsKt.plus(profile.getCollected(), str), null, null, null, null, null, 251, null)
         );
      }
   }

   public final Map resolveLookupMap(Set set) {
      Map board = this.resolveItemSetPrimary(set).getBoard();
      Collection list = new ArrayList();

      for (Entry entry : ((Iterable<java.util.Map.Entry>)(board.entrySet()))) {
         String key = (String)entry.getKey();
         long val = ((Number)entry.getValue()).longValue();
         CrimsonQuestCategory crimsonQuestCategory = CrimsonQuestCategory.Companion.saveData(key);
         Pair pair;
         if (crimsonQuestCategory != null) {
            CrimsonQuestCategory crimsonQuestCategory2 = crimsonQuestCategory;
            pair = TuplesKt.to(crimsonQuestCategory2, BlockPos.of(val));
         } else {
            pair = null;
         }

         if (pair != null) {
            Pair pair2 = pair;
            list.add(pair2);
         }
      }

      return MapsKt.toMap((List)list);
   }

   public final void processItemSet(Set set, CrimsonQuestCategory crimsonQuestCategory, BlockPos pos) {
      CrimsonFactionProgressStore.Profile profile = this.resolveItemSetPrimary(set);
      long val = pos.asLong();
      Long val2 = (Long)profile.getBoard().get(crimsonQuestCategory.getLabel());
      if (val2 == null || val2 != val) {
         NebulaChatLogger.logText("Faction Save", crimsonQuestCategory + " is in the frame at " + pos.toShortString());
         Map board = profile.getBoard();
         Object obj = null;
         Object item = null;
         Object item2 = null;
         LinkedHashMap map = new LinkedHashMap();

         for (Entry entry : ((Iterable<java.util.Map.Entry>)(board.entrySet()))) {
            long val3 = ((Number)entry.getValue()).longValue();
            if (val3 != val) {
               map.put(entry.getKey(), entry.getValue());
            }
         }

         Map map2 = map;
         this.registerTarget(
            CrimsonFactionProgressStore.Profile.copyWithDefaults(
               profile, (String)item2, (Set)item, (Set)obj, MapsKt.plus(map2, TuplesKt.to(crimsonQuestCategory.getLabel(), val)), null, null, null, null, 247, null
            )
         );
      }
   }

   private CrimsonFactionProgressStore.Profile resolveItemSetPrimary(Set set) {
      CrimsonFactionProgressStore.Profile state = this.getState();
      CrimsonFactionProgressStore.Profile profile = Objects.equals(state.getDay(), set) ? state : null;
      if (profile == null) {
         profile = CrimsonFactionProgressStore.Profile.copyWithDefaults(
            this.getState(), null, set, SetsKt.emptySet(), MapsKt.emptyMap(), null, null, null, null, 241, null
         );
      }

      return profile;
   }

   public final boolean isAVORIUSEnum(CrimsonFetchNpc crimsonFetchNpc) {
      return this.getTimestamp(crimsonFetchNpc) <= 0L;
   }

   public final long getTimestamp(CrimsonFetchNpc crimsonFetchNpc) {
      Long val = (Long)this.getState().getNpcs().get(crimsonFetchNpc.getLabel());
      return (val != null ? val : 0L) - System.currentTimeMillis();
   }

   public final void processAVORIUSEnum(CrimsonFetchNpc crimsonFetchNpc, long longVal) {
      long val = System.currentTimeMillis() + KotlinStdlib.durationInWholeMillis(longVal);
      String label = crimsonFetchNpc.getLabel();
      String str = KotlinStdlib.durationToString(longVal);
      long val2 = this.getTimestamp(crimsonFetchNpc) / (long)1000;
      String text = str;
      NebulaChatLogger.logText("Faction Save", label + " is left alone for " + text + ", it had " + val2 + " s left");
      this.registerTarget(
         CrimsonFactionProgressStore.Profile.copyWithDefaults(
            this.getState(),
            null,
            null,
            null,
            null,
            MapsKt.plus(this.getState().getNpcs(), TuplesKt.to(crimsonFetchNpc.getLabel(), val)),
            null,
            null,
            null,
            239,
            null
         )
      );
   }

   private void registerTarget(CrimsonFactionProgressStore.Profile profile) {
      this.getEntryMap().put(this.resolveText(), profile);
      this.processTarget();
   }

   private String resolveText() {
      String extended_text = SkyBlockProfileTracker.INSTANCE.getEXTENDED_TEXT();
      if (extended_text.length() == 0) {
         return extended_text;
      } else {
         CrimsonFactionProgressStore.Profile profile = (CrimsonFactionProgressStore.Profile)this.getEntryMap().remove("");
         if (profile == null) {
            return extended_text;
         } else {
            CrimsonFactionProgressStore.Profile profile2 = profile;
            boolean flag = this.getEntryMap().putIfAbsent(extended_text, profile2) == null;
            this.processTarget();
            NebulaClient.INSTANCE
               .getLOGGER()
               .info(
                  flag
                     ? "Moved the faction state saved without a profile to " + extended_text
                     : "Dropped the faction state saved without a profile, " + extended_text + " has its own"
               );
            return extended_text;
         }
      }
   }

   private HashMap resolveEntryMap() {

      Object obj;
      try {
         obj = this;
         HashMap map;
         if (((CrimsonFactionProgressStore)obj).getTargetFile().exists()) {
            Json json = NebulaRuntime.getJSON();
            String str = KotlinStdlib.readText(((CrimsonFactionProgressStore)obj).getTargetFile(), null, 1);
            json.getSerializersModule();
            map = (HashMap)json.decodeFromString(new HashMapSerializer(StringSerializer.INSTANCE, CrimsonFactionProgressStore.Profile.COMPANION.getKSerializer()), str);
         } else {
            map = new HashMap();
         }

         obj = KotlinResultUtils.of(map);
      } catch (Throwable throwable) {
         obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
      }

      Throwable ex = KotlinResultUtils.exceptionOrNull(obj);
      if (ex != null) {
         obj = ex;
         NebulaClient.INSTANCE.getLOGGER().error("Failed to load faction_state.json, starting empty", (Throwable)obj);
      }

      HashMap map2 = new HashMap();
      return (HashMap)(KotlinResultUtils.isFailure(obj) ? map2 : obj);
   }

   private void processTarget() {

      Object crimsonFactionProgressStore;
      try {
         crimsonFactionProgressStore = this;
         File parentFile = ((CrimsonFactionProgressStore) crimsonFactionProgressStore).getTargetFile().getParentFile();
         if (parentFile != null) {
            parentFile.mkdirs();
         }

         parentFile = ((CrimsonFactionProgressStore) crimsonFactionProgressStore).getTargetFile();
         Json json = NebulaRuntime.getJSON();
         HashMap entryMap = ((CrimsonFactionProgressStore) crimsonFactionProgressStore).getEntryMap();
         json.getSerializersModule();
         KotlinStdlib.writeText(parentFile, json.encodeToString(new HashMapSerializer(StringSerializer.INSTANCE, CrimsonFactionProgressStore.Profile.COMPANION.getKSerializer()), entryMap), null, 2);
         crimsonFactionProgressStore = KotlinResultUtils.of(Unit.INSTANCE);
      } catch (Throwable throwable) {
         crimsonFactionProgressStore = KotlinResultUtils.of(ResultKt.createFailure(throwable));
      }

      Throwable ex = KotlinResultUtils.exceptionOrNull(crimsonFactionProgressStore);
      if (ex != null) {
         Throwable ex2 = ex;
         NebulaClient.INSTANCE.getLOGGER().error("Failed to save faction_state.json", ex2);
      }
   }

   public static final File resolveCrimsonFaction() {
      return FilesKt.resolve(NebulaClient.INSTANCE.getConfigDir(), "crimson/faction_state.json");
   }

   public static final HashMap resolveEntryMapPrimary() {
      return INSTANCE.resolveEntryMap();
   }

   static {
   }



   @Serializable
   public static final class Profile {
      public static final CrimsonFactionProgressStore.Profile.Companion COMPANION = new CrimsonFactionProgressStore.Profile.Companion(null);
      public final String faction;
      public final Set day;
      public final Set collected;
      public final Map board;
      public final Map npcs;
      public final String toyMob;
      public final Long resetOffset;
      public final StashedKit kit;
      @JvmField
      public static final Lazy[] lazyValueArray;

      public Profile(String faction2, Set day2, Set collected2, Map board2, Map npcs2, String toyMob2, Long resetOffset2, StashedKit kit2) {
         this.faction = faction2;
         this.day = day2;
         this.collected = collected2;
         this.board = board2;
         this.npcs = npcs2;
         this.toyMob = toyMob2;
         this.resetOffset = resetOffset2;
         this.kit = kit2;
      }

      public Profile(
         String str, Set set, Set set2, Map map, Map map2, String str2, Long longVal, StashedKit stashedKit, int idx, DefaultConstructorMarker defaultMarker
      ) {
         if ((idx & 1) != 0) {
            str = null;
         }

         if ((idx & 2) != 0) {
            set = SetsKt.emptySet();
         }

         if ((idx & 4) != 0) {
            set2 = SetsKt.emptySet();
         }

         if ((idx & 8) != 0) {
            map = MapsKt.emptyMap();
         }

         if ((idx & 16) != 0) {
            map2 = MapsKt.emptyMap();
         }

         if ((idx & 32) != 0) {
            str2 = null;
         }

         if ((idx & 64) != 0) {
            longVal = null;
         }

         if ((idx & 128) != 0) {
            stashedKit = null;
         }

         this(str, set, set2, map, map2, str2, longVal, stashedKit);
      }

      public final String getFaction() {
         return this.faction;
      }

      public final Set getDay() {
         return this.day;
      }

      public final Set getCollected() {
         return this.collected;
      }

      public final Map getBoard() {
         return this.board;
      }

      public final Map getNpcs() {
         return this.npcs;
      }

      public final String getToyMob() {
         return this.toyMob;
      }

      public final Long getResetOffset() {
         return this.resetOffset;
      }

      public final StashedKit getKit() {
         return this.kit;
      }

      public final CrimsonFactionProgressStore.Profile createText(String str, Set set, Set set2, Map map, Map map2, String str2, Long longVal, StashedKit stashedKit) {
         return new CrimsonFactionProgressStore.Profile(str, set, set2, map, map2, str2, longVal, stashedKit);
      }

      public static CrimsonFactionProgressStore.Profile copyWithDefaults(
         CrimsonFactionProgressStore.Profile profile, String str, Set set, Set set2, Map map, Map map2, String str2, Long longVal, StashedKit stashedKit, int idx, Object obj
      ) {
         if ((idx & 1) != 0) {
            str = profile.faction;
         }

         if ((idx & 2) != 0) {
            set = profile.day;
         }

         if ((idx & 4) != 0) {
            set2 = profile.collected;
         }

         if ((idx & 8) != 0) {
            map = profile.board;
         }

         if ((idx & 16) != 0) {
            map2 = profile.npcs;
         }

         if ((idx & 32) != 0) {
            str2 = profile.toyMob;
         }

         if ((idx & 64) != 0) {
            longVal = profile.resetOffset;
         }

         if ((idx & 128) != 0) {
            stashedKit = profile.kit;
         }

         return profile.createText(str, set, set2, map, map2, str2, longVal, stashedKit);
      }

      @Override
      public String toString() {
         StashedKit kit2 = this.kit;
         Long resetOffset2 = this.resetOffset;
         String toyMob2 = this.toyMob;
         Map npcs2 = this.npcs;
         Map board2 = this.board;
         Set collected2 = this.collected;
         Set day2 = this.day;
         String faction2 = this.faction;
         return "Profile(faction="
            + faction2
            + ", day="
            + day2
            + ", collected="
            + collected2
            + ", board="
            + board2
            + ", npcs="
            + npcs2
            + ", toyMob="
            + toyMob2
            + ", resetOffset="
            + resetOffset2
            + ", kit="
            + kit2
            + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.faction == null ? 0 : this.faction.hashCode();
         idx = idx * 31 + this.day.hashCode();
         idx = idx * 31 + this.collected.hashCode();
         idx = idx * 31 + this.board.hashCode();
         idx = idx * 31 + this.npcs.hashCode();
         idx = idx * 31 + (this.toyMob == null ? 0 : this.toyMob.hashCode());
         idx = idx * 31 + (this.resetOffset == null ? 0 : this.resetOffset.hashCode());
         return idx * 31 + (this.kit == null ? 0 : this.kit.hashCode());
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof CrimsonFactionProgressStore.Profile)) {
            return false;
         } else {
            CrimsonFactionProgressStore.Profile profile = (CrimsonFactionProgressStore.Profile)other;
            if (!Objects.equals(this.faction, profile.faction)) {
               return false;
            } else if (!Objects.equals(this.day, profile.day)) {
               return false;
            } else if (!Objects.equals(this.collected, profile.collected)) {
               return false;
            } else if (!Objects.equals(this.board, profile.board)) {
               return false;
            } else if (!Objects.equals(this.npcs, profile.npcs)) {
               return false;
            } else if (!Objects.equals(this.toyMob, profile.toyMob)) {
               return false;
            } else {
               return (Objects.equals(this.resetOffset, profile.resetOffset)) && (Objects.equals(this.kit, profile.kit));
            }
         }
      }

      @JvmStatic
      public static final void writeSelf(CrimsonFactionProgressStore.Profile profile, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
         Lazy[] lazys = lazyValueArray;
         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 0)) || (profile.faction != null)) {
            compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 0, StringSerializer.INSTANCE, profile.faction);
         }

         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 1)) || (!Objects.equals(profile.day, SetsKt.emptySet()))) {
            compositeEncoder.encodeSerializableElement(serialDescriptor, 1, (SerializationStrategy)lazys[1].getValue(), profile.day);
         }

         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 2)) || (!Objects.equals(profile.collected, SetsKt.emptySet()))) {
            compositeEncoder.encodeSerializableElement(serialDescriptor, 2, (SerializationStrategy)lazys[2].getValue(), profile.collected);
         }

         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 3)) || (!Objects.equals(profile.board, MapsKt.emptyMap()))) {
            compositeEncoder.encodeSerializableElement(serialDescriptor, 3, (SerializationStrategy)lazys[3].getValue(), profile.board);
         }

         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 4)) || (!Objects.equals(profile.npcs, MapsKt.emptyMap()))) {
            compositeEncoder.encodeSerializableElement(serialDescriptor, 4, (SerializationStrategy)lazys[4].getValue(), profile.npcs);
         }

         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 5)) || (profile.toyMob != null)) {
            compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 5, StringSerializer.INSTANCE, profile.toyMob);
         }

         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 6)) || (profile.resetOffset != null)) {
            compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 6, LongSerializer.INSTANCE, profile.resetOffset);
         }

         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 7)) || (profile.kit != null)) {
            compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 7, StashedKit.Serializer.INSTANCE, profile.kit);
         }
      }

      public Profile(
         int idx, String str, Set set, Set set2, Map map, Map map2, String str2, Long longVal, StashedKit stashedKit, SerializationConstructorMarker serializationMarker
      ) {
         if ((0 & idx) != 0) {
            PluginExceptionsKt.throwMissingFieldException(idx, 0, CrimsonFactionProgressStore.Profile.Serializer.INSTANCE.getDescriptor());
         }

         super();
         if ((idx & 1) == 0) {
            this.faction = null;
         } else {
            this.faction = str;
         }

         if ((idx & 2) == 0) {
            this.day = SetsKt.emptySet();
         } else {
            this.day = set;
         }

         if ((idx & 4) == 0) {
            this.collected = SetsKt.emptySet();
         } else {
            this.collected = set2;
         }

         if ((idx & 8) == 0) {
            this.board = MapsKt.emptyMap();
         } else {
            this.board = map;
         }

         if ((idx & 16) == 0) {
            this.npcs = MapsKt.emptyMap();
         } else {
            this.npcs = map2;
         }

         if ((idx & 32) == 0) {
            this.toyMob = null;
         } else {
            this.toyMob = str2;
         }

         if ((idx & 64) == 0) {
            this.resetOffset = null;
         } else {
            this.resetOffset = longVal;
         }

         if ((idx & 128) == 0) {
            this.kit = null;
         } else {
            this.kit = stashedKit;
         }
      }

      public Profile() {
         this(null, null, null, null, null, null, null, null, 255, null);
      }

      public static final KSerializer createKSerializer() {
         return new LinkedHashSetSerializer(StringSerializer.INSTANCE);
      }

      public static final KSerializer createKSerializerPrimary() {
         return new LinkedHashSetSerializer(StringSerializer.INSTANCE);
      }

      public static final KSerializer createKSerializerSecondary() {
         return new LinkedHashMapSerializer(StringSerializer.INSTANCE, LongSerializer.INSTANCE);
      }

      public static final KSerializer createKSerializerAlternate() {
         return new LinkedHashMapSerializer(StringSerializer.INSTANCE, LongSerializer.INSTANCE);
      }

      public static final Lazy[] getLazyValueArray() {
         return lazyValueArray;
      }

      static {
         Lazy[] lazys = new Lazy[]{
            null,
            LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) CrimsonFactionProgressStore.Profile::createKSerializer)),
            LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) CrimsonFactionProgressStore.Profile::createKSerializerPrimary)),
            LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) CrimsonFactionProgressStore.Profile::createKSerializerSecondary)),
            LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) CrimsonFactionProgressStore.Profile::createKSerializerAlternate)),
            null,
            null,
            null
         };
         lazyValueArray = lazys;
      }

      public static final class Companion {
         public Companion() {
         }

         public final KSerializer getKSerializer() {
            return CrimsonFactionProgressStore.Profile.Serializer.INSTANCE;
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
         public static final CrimsonFactionProgressStore.Profile.Serializer INSTANCE = new CrimsonFactionProgressStore.Profile.Serializer();
         public static final SerialDescriptor DESCRIPTOR;

         public final void serializeTyped(Encoder encoder, CrimsonFactionProgressStore.Profile profile) {
            SerialDescriptor serialDescriptor = DESCRIPTOR;
            CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
            CrimsonFactionProgressStore.Profile.writeSelf(profile, compositeEncoder, serialDescriptor);
            compositeEncoder.endStructure(serialDescriptor);
         }

         public final CrimsonFactionProgressStore.Profile deserializeTyped(Decoder decoder) {
            SerialDescriptor serialDescriptor = DESCRIPTOR;
            boolean flag = true;
            int idx = 0;
            String str = null;
            Set set = null;
            Set set2 = null;
            Map map = null;
            Map map2 = null;
            String text = null;
            Long val = null;
            StashedKit stashedKit = null;
            CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
            Lazy[] lazyValueArray2 = CrimsonFactionProgressStore.Profile.getLazyValueArray();
            if (compositeDecoder.decodeSequentially()) {
               str = (String)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 0, StringSerializer.INSTANCE, str);
               idx |= 1;
               set = (Set)compositeDecoder.decodeSerializableElement(serialDescriptor, 1, (DeserializationStrategy)lazyValueArray2[1].getValue(), set);
               idx |= 2;
               set2 = (Set)compositeDecoder.decodeSerializableElement(serialDescriptor, 2, (DeserializationStrategy)lazyValueArray2[2].getValue(), set2);
               idx |= 4;
               map = (Map)compositeDecoder.decodeSerializableElement(serialDescriptor, 3, (DeserializationStrategy)lazyValueArray2[3].getValue(), map);
               idx |= 8;
               map2 = (Map)compositeDecoder.decodeSerializableElement(serialDescriptor, 4, (DeserializationStrategy)lazyValueArray2[4].getValue(), map2);
               idx |= 16;
               text = (String)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 5, StringSerializer.INSTANCE, text);
               idx |= 32;
               val = (Long)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 6, LongSerializer.INSTANCE, val);
               idx |= 64;
               stashedKit = (StashedKit)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 7, StashedKit.Serializer.INSTANCE, stashedKit);
               idx |= 128;
            } else {
               while (flag) {
                  int index = compositeDecoder.decodeElementIndex(serialDescriptor);
                  switch (index) {
                     case -1:
                        flag = false;
                        break;
                     case 0:
                        str = (String)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 0, StringSerializer.INSTANCE, str);
                        idx |= 1;
                        break;
                     case 1:
                        set = (Set)compositeDecoder.decodeSerializableElement(serialDescriptor, 1, (DeserializationStrategy)lazyValueArray2[1].getValue(), set);
                        idx |= 2;
                        break;
                     case 2:
                        set2 = (Set)compositeDecoder.decodeSerializableElement(serialDescriptor, 2, (DeserializationStrategy)lazyValueArray2[2].getValue(), set2);
                        idx |= 4;
                        break;
                     case 3:
                        map = (Map)compositeDecoder.decodeSerializableElement(serialDescriptor, 3, (DeserializationStrategy)lazyValueArray2[3].getValue(), map);
                        idx |= 8;
                        break;
                     case 4:
                        map2 = (Map)compositeDecoder.decodeSerializableElement(serialDescriptor, 4, (DeserializationStrategy)lazyValueArray2[4].getValue(), map2);
                        idx |= 16;
                        break;
                     case 5:
                        text = (String)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 5, StringSerializer.INSTANCE, text);
                        idx |= 32;
                        break;
                     case 6:
                        val = (Long)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 6, LongSerializer.INSTANCE, val);
                        idx |= 64;
                        break;
                     case 7:
                        stashedKit = (StashedKit)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 7, StashedKit.Serializer.INSTANCE, stashedKit);
                        idx |= 128;
                        break;
                     default:
                        throw new UnknownFieldException(index);
                  }
               }
            }

            compositeDecoder.endStructure(serialDescriptor);
            return new CrimsonFactionProgressStore.Profile(idx, str, set, set2, map, map2, text, val, stashedKit, null);
         }

         @Override
         public final SerialDescriptor getDescriptor() {
            return DESCRIPTOR;
         }

         @Override
         public final KSerializer[] childSerializers() {
            Lazy[] lazyValueArray2 = CrimsonFactionProgressStore.Profile.getLazyValueArray();
            return new KSerializer[]{
               BuiltinSerializersKt.getNullable(StringSerializer.INSTANCE),
               (KSerializer)lazyValueArray2[1].getValue(),
               (KSerializer)lazyValueArray2[2].getValue(),
               (KSerializer)lazyValueArray2[3].getValue(),
               (KSerializer)lazyValueArray2[4].getValue(),
               BuiltinSerializersKt.getNullable(StringSerializer.INSTANCE),
               BuiltinSerializersKt.getNullable(LongSerializer.INSTANCE),
               BuiltinSerializersKt.getNullable(StashedKit.Serializer.INSTANCE)
            };
         }


         @Override
         public void serialize(Encoder encoder, Object obj) {
            this.serializeTyped(encoder, (CrimsonFactionProgressStore.Profile)obj);
         }

         @Override
         public Object deserialize(Decoder decoder) {
            return this.deserializeTyped(decoder);
         }

         static {
            PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
               "zip.nebula.client.modules.impl.crimson.FactionSave.Profile", INSTANCE, 8
            );
            pluginGeneratedSerialDescriptor.addElement("faction", true);
            pluginGeneratedSerialDescriptor.addElement("day", true);
            pluginGeneratedSerialDescriptor.addElement("collected", true);
            pluginGeneratedSerialDescriptor.addElement("board", true);
            pluginGeneratedSerialDescriptor.addElement("npcs", true);
            pluginGeneratedSerialDescriptor.addElement("toyMob", true);
            pluginGeneratedSerialDescriptor.addElement("resetOffset", true);
            pluginGeneratedSerialDescriptor.addElement("kit", true);
            DESCRIPTOR = pluginGeneratedSerialDescriptor;
         }
      }
   }
}
