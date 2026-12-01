package zip.nebula.client.network.http;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.LazyThreadSafetyMode;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.JvmField;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.CoroutineScopeKt;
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
import kotlinx.serialization.internal.BooleanSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.LongSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
import kotlinx.serialization.json.Json;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class HypixelElectionService {
   public static final HypixelElectionService INSTANCE = new HypixelElectionService();
   public static HypixelElectionService.Mayor entriesList = new HypixelElectionService.Mayor("", CollectionsKt.emptyList());
   public static HypixelElectionService.Minister entry;
   public static HypixelElectionService.Election secondaryEntry;

   public final void updateHypixelElection() {
      this.updateHypixelElectionSecondary();
      CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new HypixelElectionService.AsyncTask(null));
   }

   private void updateHypixelElectionSecondary() {
      HypixelElectionService hypixelElectionService = this;

      Object obj;
      try {
         obj = hypixelElectionService;
         obj = KotlinResultUtils.of(HypixelApiClient.INSTANCE.resolveText("https://api.hypixel.net/v2/resources/skyblock/election"));
      } catch (Throwable throwable) {
         obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
      }

      String str = (String)(KotlinResultUtils.isFailure(obj) ? null : obj);
      if (str != null) {
         String text = str;
         if (!StringsKt.isBlank(text)) {
            hypixelElectionService = this;

            try {
               obj = hypixelElectionService;
               Json json = NebulaRuntime.getJSON();
               json.getSerializersModule();
               obj = KotlinResultUtils.of((HypixelElectionService.Election)json.decodeFromString(HypixelElectionService.Election.COMPANION.createSerializer(), text));
            } catch (Throwable throwable2) {
               obj = KotlinResultUtils.of(ResultKt.createFailure(throwable2));
            }

            HypixelElectionService.Election election = (HypixelElectionService.Election)(KotlinResultUtils.isFailure(obj) ? null : obj);
            if (election != null) {
               secondaryEntry = election;
               HypixelElectionService.Election election2 = secondaryEntry;
               if (secondaryEntry == null) {
                  election2 = null;
               }

               if (election2.isSuccess()) {
                  HypixelElectionService.Election election3 = secondaryEntry;
                  if (secondaryEntry == null) {
                     election3 = null;
                  }

                  str = election3.getMayor().getName();
                  HypixelElectionService.Election election4 = secondaryEntry;
                  if (secondaryEntry == null) {
                     election4 = null;
                  }

                  Iterable perks = election4.getMayor().getPerks();
                  String text2 = str;
                  Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(perks, 10));

                  for (Object item : perks) {
                     HypixelElectionService.Election.Perk perk = (HypixelElectionService.Election.Perk)item;
                     list.add(perk.getName());
                  }

                  List list2 = (List)list;
                  entriesList = new HypixelElectionService.Mayor(text2, list2);
                  HypixelElectionService.Election election5 = secondaryEntry;
                  if (secondaryEntry == null) {
                     election5 = null;
                  }

                  HypixelElectionService.Election.ElectionMinister minister = election5.getMayor().getMinister();
                  HypixelElectionService.Minister minister2;
                  if (minister != null) {
                     obj = minister;
                     minister2 = new HypixelElectionService.Minister(((HypixelElectionService.Election.ElectionMinister)(obj)).getName(), ((HypixelElectionService.Election.ElectionMinister)(obj)).getPerk().getName());
                  } else {
                     minister2 = null;
                  }

                  entry = minister2;
               }
            }
         }
      }
   }

   public final boolean matchesEntriesList(String str) {
      return entriesList.getPerks().contains(str) || Objects.equals(entry != null ? entry.getPerk() : null, str);
   }

   public static final void updateHypixelElection(HypixelElectionService hypixelElectionService) {
      hypixelElectionService.updateHypixelElectionSecondary();
   }

   public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
      public int label;
      public Object receiver;

      // $VF: Irreducible bytecode was duplicated to produce valid code
      @Override
      public final Object invokeSuspend(Object obj) {
         CoroutineScope receiver2 = (CoroutineScope)this.receiver;
         Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               break;
            case 1:
               ResultKt.throwOnFailure(obj);
               HypixelElectionService.updateHypixelElection(HypixelElectionService.INSTANCE);
               break;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }

         while (CoroutineScopeKt.isActive(receiver2)) {
            long val = DurationKt.toDuration(5, DurationUnit.MINUTES);
            Continuation continuation = this;
            this.receiver = receiver2;
            this.label = 1;
            if (KotlinStdlib.delayDuration(val, continuation) == coroutineSuspended) {
               return coroutineSuspended;
            }

            HypixelElectionService.updateHypixelElection(HypixelElectionService.INSTANCE);
         }

         return Unit.INSTANCE;
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeCoroutine((CoroutineScope)obj, (Continuation)obj2);
      }

      public AsyncTask(Continuation continuation) {
         super(2, continuation);
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         HypixelElectionService.AsyncTask asyncTask = new HypixelElectionService.AsyncTask(continuation);
         asyncTask.receiver = obj;
         return asyncTask;
      }

      public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
         return ((HypixelElectionService.AsyncTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }
   }

   public static final class Minister {
      public final String name;
      public final String perk;

      public Minister(String name2, String perk2) {
         this.name = name2;
         this.perk = perk2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof HypixelElectionService.Minister)) {
            return false;
         } else {
            HypixelElectionService.Minister minister = (HypixelElectionService.Minister)other;
            return (Objects.equals(this.name, minister.name)) && (Objects.equals(this.perk, minister.perk));
         }
      }

      @Override
      public String toString() {
         return "Minister(name=" + this.name + ", perk=" + this.perk + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.name.hashCode();
         return idx * 31 + this.perk.hashCode();
      }

      public final String getPerk() {
         return this.perk;
      }
   }

   @Serializable
   public static final class Election {
      public static final HypixelElectionService.Election.Companion COMPANION = new HypixelElectionService.Election.Companion(null);
      public final boolean success;
      public final long lastUpdated;
      public final HypixelElectionService.Election.ElectionMayor mayor;
      public final HypixelElectionService.Election.CurrentYear current;

      public final boolean isSuccess() {
         return this.success;
      }

      @JvmStatic
      public static final void writeSelf(HypixelElectionService.Election election, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
         compositeEncoder.encodeBooleanElement(serialDescriptor, 0, election.success);
         compositeEncoder.encodeLongElement(serialDescriptor, 1, election.lastUpdated);
         compositeEncoder.encodeSerializableElement(serialDescriptor, 2, HypixelElectionService.Election.ElectionMayor.Serializer.INSTANCE, election.mayor);
         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 3)) || (election.current != null)) {
            compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 3, HypixelElectionService.Election.CurrentYear.Serializer.INSTANCE, election.current);
         }
      }

      public Election(
         int idx, boolean success2, long lastUpdated2, HypixelElectionService.Election.ElectionMayor mayor2, HypixelElectionService.Election.CurrentYear currentYear, SerializationConstructorMarker serializationMarker
      ) {
         if (7 != (7 & idx)) {
            PluginExceptionsKt.throwMissingFieldException(idx, 7, HypixelElectionService.Election.Serializer.INSTANCE.getDescriptor());
         }

         super();
         this.success = success2;
         this.lastUpdated = lastUpdated2;
         this.mayor = mayor2;
         if ((idx & 8) == 0) {
            this.current = null;
         } else {
            this.current = currentYear;
         }
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof HypixelElectionService.Election)) {
            return false;
         } else {
            HypixelElectionService.Election election = (HypixelElectionService.Election)other;
            if (this.success != election.success) {
               return false;
            } else if (this.lastUpdated != election.lastUpdated) {
               return false;
            } else {
               return (Objects.equals(this.mayor, election.mayor)) && (Objects.equals(this.current, election.current));
            }
         }
      }

      @Override
      public String toString() {
         HypixelElectionService.Election.CurrentYear current2 = this.current;
         HypixelElectionService.Election.ElectionMayor mayor2 = this.mayor;
         long lastUpdated2 = this.lastUpdated;
         boolean success2 = this.success;
         return "Election(success=" + success2 + ", lastUpdated=" + lastUpdated2 + ", mayor=" + mayor2 + ", current=" + current2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = Boolean.hashCode(this.success);
         idx = idx * 31 + Long.hashCode(this.lastUpdated);
         idx = idx * 31 + this.mayor.hashCode();
         return idx * 31 + (this.current == null ? 0 : this.current.hashCode());
      }

      public final HypixelElectionService.Election.ElectionMayor getMayor() {
         return this.mayor;
      }

      @Deprecated(
         message = "This synthesized declaration should not be used directly",
         level = DeprecationLevel.HIDDEN
      )
      public static final class Serializer implements GeneratedSerializer {
         public static final HypixelElectionService.Election.Serializer INSTANCE = new HypixelElectionService.Election.Serializer();
         public static final SerialDescriptor DESCRIPTOR;

         public final HypixelElectionService.Election deserializeTyped(Decoder decoder) {
            SerialDescriptor serialDescriptor = DESCRIPTOR;
            boolean flag = true;
            int idx = 0;
            boolean matched = false;
            long val = 0L;
            HypixelElectionService.Election.ElectionMayor electionMayor = null;
            HypixelElectionService.Election.CurrentYear currentYear = null;
            CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
            if (compositeDecoder.decodeSequentially()) {
               matched = compositeDecoder.decodeBooleanElement(serialDescriptor, 0);
               idx |= 1;
               val = compositeDecoder.decodeLongElement(serialDescriptor, 1);
               idx |= 2;
               electionMayor = (HypixelElectionService.Election.ElectionMayor)compositeDecoder.decodeSerializableElement(serialDescriptor, 2, HypixelElectionService.Election.ElectionMayor.Serializer.INSTANCE, electionMayor);
               idx |= 4;
               currentYear = (HypixelElectionService.Election.CurrentYear)compositeDecoder.decodeNullableSerializableElement(
                  serialDescriptor, 3, HypixelElectionService.Election.CurrentYear.Serializer.INSTANCE, currentYear
               );
               idx |= 8;
            } else {
               while (flag) {
                  int index = compositeDecoder.decodeElementIndex(serialDescriptor);
                  switch (index) {
                     case -1:
                        flag = false;
                        break;
                     case 0:
                        matched = compositeDecoder.decodeBooleanElement(serialDescriptor, 0);
                        idx |= 1;
                        break;
                     case 1:
                        val = compositeDecoder.decodeLongElement(serialDescriptor, 1);
                        idx |= 2;
                        break;
                     case 2:
                        electionMayor = (HypixelElectionService.Election.ElectionMayor)compositeDecoder.decodeSerializableElement(
                           serialDescriptor, 2, HypixelElectionService.Election.ElectionMayor.Serializer.INSTANCE, electionMayor
                        );
                        idx |= 4;
                        break;
                     case 3:
                        currentYear = (HypixelElectionService.Election.CurrentYear)compositeDecoder.decodeNullableSerializableElement(
                           serialDescriptor, 3, HypixelElectionService.Election.CurrentYear.Serializer.INSTANCE, currentYear
                        );
                        idx |= 8;
                        break;
                     default:
                        throw new UnknownFieldException(index);
                  }
               }
            }

            compositeDecoder.endStructure(serialDescriptor);
            return new HypixelElectionService.Election(idx, matched, val, electionMayor, currentYear, null);
         }

         public final void serializeTyped(Encoder encoder, HypixelElectionService.Election election) {
            SerialDescriptor serialDescriptor = DESCRIPTOR;
            CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
            HypixelElectionService.Election.writeSelf(election, compositeEncoder, serialDescriptor);
            compositeEncoder.endStructure(serialDescriptor);
         }

         static {
            PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
               "zip.nebula.client.utils.minecraft.skyblock.MayorHandler.Election", INSTANCE, 4
            );
            pluginGeneratedSerialDescriptor.addElement("success", false);
            pluginGeneratedSerialDescriptor.addElement("lastUpdated", false);
            pluginGeneratedSerialDescriptor.addElement("mayor", false);
            pluginGeneratedSerialDescriptor.addElement("current", true);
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
            this.serializeTyped(encoder, (HypixelElectionService.Election)obj);
         }


         @Override
         public final KSerializer[] childSerializers() {
            return new KSerializer[]{
               BooleanSerializer.INSTANCE,
               LongSerializer.INSTANCE,
               HypixelElectionService.Election.ElectionMayor.Serializer.INSTANCE,
               BuiltinSerializersKt.getNullable(HypixelElectionService.Election.CurrentYear.Serializer.INSTANCE)
            };
         }
      }

      @Serializable
      public static final class Perk {
         public final String name;
         public final String description;
         public final boolean minister;

         public final String getName() {
            return this.name;
         }

         @JvmStatic
         public static final void writeSelf(HypixelElectionService.Election.Perk perk, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
            compositeEncoder.encodeStringElement(serialDescriptor, 0, perk.name);
            compositeEncoder.encodeStringElement(serialDescriptor, 1, perk.description);
            if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 2)) || (perk.minister)) {
               compositeEncoder.encodeBooleanElement(serialDescriptor, 2, perk.minister);
            }
         }

         public Perk(int idx, String name2, String description2, boolean flag, SerializationConstructorMarker serializationMarker) {
            if (3 != (3 & idx)) {
               PluginExceptionsKt.throwMissingFieldException(idx, 3, HypixelElectionService.Election.Perk.Serializer.INSTANCE.getDescriptor());
            }

            super();
            this.name = name2;
            this.description = description2;
            if ((idx & 4) == 0) {
               this.minister = false;
            } else {
               this.minister = flag;
            }
         }

         @Override
         public boolean equals(Object other) {
            if (this == other) {
               return true;
            } else if (!(other instanceof HypixelElectionService.Election.Perk)) {
               return false;
            } else {
               HypixelElectionService.Election.Perk perk = (HypixelElectionService.Election.Perk)other;
               if (!Objects.equals(this.name, perk.name)) {
                  return false;
               } else {
                  return (Objects.equals(this.description, perk.description)) && (this.minister == perk.minister);
               }
            }
         }

         @Override
         public String toString() {
            boolean minister2 = this.minister;
            String description2 = this.description;
            String name2 = this.name;
            return "Perk(name=" + name2 + ", description=" + description2 + ", minister=" + minister2 + ")";
         }

         @Override
         public int hashCode() {
            int idx = this.name.hashCode();
            idx = idx * 31 + this.description.hashCode();
            return idx * 31 + Boolean.hashCode(this.minister);
         }


         @Deprecated(
            message = "This synthesized declaration should not be used directly",
            level = DeprecationLevel.HIDDEN
         )
         public static final class Serializer implements GeneratedSerializer {
            public static final HypixelElectionService.Election.Perk.Serializer INSTANCE = new HypixelElectionService.Election.Perk.Serializer();
            public static final SerialDescriptor DESCRIPTOR;

            public final void serializeTyped(Encoder encoder, HypixelElectionService.Election.Perk perk) {
               SerialDescriptor serialDescriptor = DESCRIPTOR;
               CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
               HypixelElectionService.Election.Perk.writeSelf(perk, compositeEncoder, serialDescriptor);
               compositeEncoder.endStructure(serialDescriptor);
            }

            public final HypixelElectionService.Election.Perk deserializeTyped(Decoder decoder) {
               SerialDescriptor serialDescriptor = DESCRIPTOR;
               boolean flag = true;
               int idx = 0;
               String str = null;
               String text = null;
               boolean matched = false;
               CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
               if (compositeDecoder.decodeSequentially()) {
                  str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
                  idx |= 1;
                  text = compositeDecoder.decodeStringElement(serialDescriptor, 1);
                  idx |= 2;
                  matched = compositeDecoder.decodeBooleanElement(serialDescriptor, 2);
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
                           text = compositeDecoder.decodeStringElement(serialDescriptor, 1);
                           idx |= 2;
                           break;
                        case 2:
                           matched = compositeDecoder.decodeBooleanElement(serialDescriptor, 2);
                           idx |= 4;
                           break;
                        default:
                           throw new UnknownFieldException(index);
                     }
                  }
               }

               compositeDecoder.endStructure(serialDescriptor);
               return new HypixelElectionService.Election.Perk(idx, str, text, matched, null);
            }

            static {
               PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
                  "zip.nebula.client.utils.minecraft.skyblock.MayorHandler.Election.Perk", INSTANCE, 3
               );
               pluginGeneratedSerialDescriptor.addElement("name", false);
               pluginGeneratedSerialDescriptor.addElement("description", false);
               pluginGeneratedSerialDescriptor.addElement("minister", true);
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
               this.serializeTyped(encoder, (HypixelElectionService.Election.Perk)obj);
            }


            @Override
            public final KSerializer[] childSerializers() {
               return new KSerializer[]{StringSerializer.INSTANCE, StringSerializer.INSTANCE, BooleanSerializer.INSTANCE};
            }
         }
      }

      public static final class Companion {
         public Companion() {
         }

         public Companion(DefaultConstructorMarker defaultMarker) {
            this();
         }

         public final KSerializer createSerializer() {
            return HypixelElectionService.Election.Serializer.INSTANCE;
         }
      }

      @Serializable
      public static final class ElectionMinister {
         public final String key;
         public final String name;
         public final HypixelElectionService.Election.Perk perk;

         @JvmStatic
         public static final void writeSelf(HypixelElectionService.Election.ElectionMinister electionMinister, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
            compositeEncoder.encodeStringElement(serialDescriptor, 0, electionMinister.key);
            compositeEncoder.encodeStringElement(serialDescriptor, 1, electionMinister.name);
            compositeEncoder.encodeSerializableElement(serialDescriptor, 2, HypixelElectionService.Election.Perk.Serializer.INSTANCE, electionMinister.perk);
         }

         public final HypixelElectionService.Election.Perk getPerk() {
            return this.perk;
         }

         public ElectionMinister(int idx, String key2, String name2, HypixelElectionService.Election.Perk perk2, SerializationConstructorMarker serializationMarker) {
            if (7 != (7 & idx)) {
               PluginExceptionsKt.throwMissingFieldException(idx, 7, HypixelElectionService.Election.ElectionMinister.Serializer.INSTANCE.getDescriptor());
            }

            super();
            this.key = key2;
            this.name = name2;
            this.perk = perk2;
         }

         @Override
         public boolean equals(Object other) {
            if (this == other) {
               return true;
            } else if (!(other instanceof HypixelElectionService.Election.ElectionMinister)) {
               return false;
            } else {
               HypixelElectionService.Election.ElectionMinister electionMinister = (HypixelElectionService.Election.ElectionMinister)other;
               if (!Objects.equals(this.key, electionMinister.key)) {
                  return false;
               } else {
                  return (Objects.equals(this.name, electionMinister.name)) && (Objects.equals(this.perk, electionMinister.perk));
               }
            }
         }

         @Override
         public String toString() {
            HypixelElectionService.Election.Perk perk2 = this.perk;
            String name2 = this.name;
            String key2 = this.key;
            return "ElectionMinister(key=" + key2 + ", name=" + name2 + ", perk=" + perk2 + ")";
         }

         @Override
         public int hashCode() {
            int idx = this.key.hashCode();
            idx = idx * 31 + this.name.hashCode();
            return idx * 31 + this.perk.hashCode();
         }

         public final String getName() {
            return this.name;
         }


         @Deprecated(
            message = "This synthesized declaration should not be used directly",
            level = DeprecationLevel.HIDDEN
         )
         public static final class Serializer implements GeneratedSerializer {
            public static final HypixelElectionService.Election.ElectionMinister.Serializer INSTANCE = new HypixelElectionService.Election.ElectionMinister.Serializer();
            public static final SerialDescriptor DESCRIPTOR;

            public final HypixelElectionService.Election.ElectionMinister deserializeTyped(Decoder decoder) {
               SerialDescriptor serialDescriptor = DESCRIPTOR;
               boolean flag = true;
               int idx = 0;
               String str = null;
               String text = null;
               HypixelElectionService.Election.Perk perk2 = null;
               CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
               if (compositeDecoder.decodeSequentially()) {
                  str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
                  idx |= 1;
                  text = compositeDecoder.decodeStringElement(serialDescriptor, 1);
                  idx |= 2;
                  perk2 = (HypixelElectionService.Election.Perk)compositeDecoder.decodeSerializableElement(serialDescriptor, 2, HypixelElectionService.Election.Perk.Serializer.INSTANCE, perk2);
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
                           text = compositeDecoder.decodeStringElement(serialDescriptor, 1);
                           idx |= 2;
                           break;
                        case 2:
                           perk2 = (HypixelElectionService.Election.Perk)compositeDecoder.decodeSerializableElement(
                              serialDescriptor, 2, HypixelElectionService.Election.Perk.Serializer.INSTANCE, perk2
                           );
                           idx |= 4;
                           break;
                        default:
                           throw new UnknownFieldException(index);
                     }
                  }
               }

               compositeDecoder.endStructure(serialDescriptor);
               return new HypixelElectionService.Election.ElectionMinister(idx, str, text, perk2, null);
            }

            public final void serializeTyped(Encoder encoder, HypixelElectionService.Election.ElectionMinister electionMinister) {
               SerialDescriptor serialDescriptor = DESCRIPTOR;
               CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
               HypixelElectionService.Election.ElectionMinister.writeSelf(electionMinister, compositeEncoder, serialDescriptor);
               compositeEncoder.endStructure(serialDescriptor);
            }

            static {
               PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
                  "zip.nebula.client.utils.minecraft.skyblock.MayorHandler.Election.ElectionMinister", INSTANCE, 3
               );
               pluginGeneratedSerialDescriptor.addElement("key", false);
               pluginGeneratedSerialDescriptor.addElement("name", false);
               pluginGeneratedSerialDescriptor.addElement("perk", false);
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
               this.serializeTyped(encoder, (HypixelElectionService.Election.ElectionMinister)obj);
            }


            @Override
            public final KSerializer[] childSerializers() {
               return new KSerializer[]{StringSerializer.INSTANCE, StringSerializer.INSTANCE, HypixelElectionService.Election.Perk.Serializer.INSTANCE};
            }
         }
      }

      @Serializable
      public static final class CurrentYear {
         public final int year;
         public final List candidates;
         @JvmField
         public static final Lazy[] childSerializers;

         @Override
         public String toString() {
            return "CurrentYear(year=" + this.year + ", candidates=" + this.candidates + ")";
         }

         @Override
         public int hashCode() {
            int idx = Integer.hashCode(this.year);
            return idx * 31 + this.candidates.hashCode();
         }

         @Override
         public boolean equals(Object other) {
            if (this == other) {
               return true;
            } else if (!(other instanceof HypixelElectionService.Election.CurrentYear)) {
               return false;
            } else {
               HypixelElectionService.Election.CurrentYear currentYear = (HypixelElectionService.Election.CurrentYear)other;
               return !(this.year != currentYear.year) && (Objects.equals(this.candidates, currentYear.candidates));
            }
         }

         @JvmStatic
         public static final void writeSelf(HypixelElectionService.Election.CurrentYear currentYear, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
            Lazy[] lazys = childSerializers;
            compositeEncoder.encodeIntElement(serialDescriptor, 0, currentYear.year);
            compositeEncoder.encodeSerializableElement(serialDescriptor, 1, (SerializationStrategy)lazys[1].getValue(), currentYear.candidates);
         }

         public CurrentYear(int idx, int year2, List candidates2, SerializationConstructorMarker serializationMarker) {
            if (3 != (3 & idx)) {
               PluginExceptionsKt.throwMissingFieldException(idx, 3, HypixelElectionService.Election.CurrentYear.Serializer.INSTANCE.getDescriptor());
            }

            super();
            this.year = year2;
            this.candidates = candidates2;
         }

         public static final KSerializer createSerializer() {
            return new ArrayListSerializer(HypixelElectionService.Election.ElectionMayor.Serializer.INSTANCE);
         }

         public static final Lazy[] getChildSerializers() {
            return childSerializers;
         }

         static {
            Lazy[] lazys = new Lazy[]{null, LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) HypixelElectionService.Election.CurrentYear::createSerializer))};
            childSerializers = lazys;
         }

         @Deprecated(
            message = "This synthesized declaration should not be used directly",
            level = DeprecationLevel.HIDDEN
         )
         public static final class Serializer implements GeneratedSerializer {
            public static final HypixelElectionService.Election.CurrentYear.Serializer INSTANCE = new HypixelElectionService.Election.CurrentYear.Serializer();
            public static final SerialDescriptor DESCRIPTOR;

            public final void serializeTyped(Encoder encoder, HypixelElectionService.Election.CurrentYear currentYear) {
               SerialDescriptor serialDescriptor = DESCRIPTOR;
               CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
               HypixelElectionService.Election.CurrentYear.writeSelf(currentYear, compositeEncoder, serialDescriptor);
               compositeEncoder.endStructure(serialDescriptor);
            }

            public final HypixelElectionService.Election.CurrentYear deserializeTyped(Decoder decoder) {
               SerialDescriptor serialDescriptor = DESCRIPTOR;
               boolean flag = true;
               int idx = 0;
               int index = 0;
               List list = null;
               CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
               Lazy[] childSerializers2 = HypixelElectionService.Election.CurrentYear.getChildSerializers();
               if (compositeDecoder.decodeSequentially()) {
                  index = compositeDecoder.decodeIntElement(serialDescriptor, 0);
                  idx |= 1;
                  list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 1, (DeserializationStrategy)childSerializers2[1].getValue(), list);
                  idx |= 2;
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
                        default:
                           throw new UnknownFieldException(index2);
                     }
                  }
               }

               compositeDecoder.endStructure(serialDescriptor);
               return new HypixelElectionService.Election.CurrentYear(idx, index, list, null);
            }

            @Override
            public final SerialDescriptor getDescriptor() {
               return DESCRIPTOR;
            }

            @Override
            public final KSerializer[] childSerializers() {
               Lazy[] childSerializers2 = HypixelElectionService.Election.CurrentYear.getChildSerializers();
               return new KSerializer[]{IntSerializer.INSTANCE, (KSerializer)childSerializers2[1].getValue()};
            }


            @Override
            public void serialize(Encoder encoder, Object obj) {
               this.serializeTyped(encoder, (HypixelElectionService.Election.CurrentYear)obj);
            }

            @Override
            public Object deserialize(Decoder decoder) {
               return this.deserializeTyped(decoder);
            }

            static {
               PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
                  "zip.nebula.client.utils.minecraft.skyblock.MayorHandler.Election.CurrentYear", INSTANCE, 2
               );
               pluginGeneratedSerialDescriptor.addElement("year", false);
               pluginGeneratedSerialDescriptor.addElement("candidates", false);
               DESCRIPTOR = pluginGeneratedSerialDescriptor;
            }
         }

      }

      @Serializable
      public static final class ElectionMayor {
         public final String key;
         public final String name;
         public final List perks;
         public final HypixelElectionService.Election.ElectionMinister minister;
         public final Integer votes;
         public static final Lazy[] childSerializers;

         public final HypixelElectionService.Election.ElectionMinister getMinister() {
            return this.minister;
         }

         public final String getName() {
            return this.name;
         }

         public final List getPerks() {
            return this.perks;
         }

         public ElectionMayor(int idx, String key2, String name2, List perks2, HypixelElectionService.Election.ElectionMinister electionMinister, Integer intVal, SerializationConstructorMarker serializationMarker) {
            if (7 != (7 & idx)) {
               PluginExceptionsKt.throwMissingFieldException(idx, 7, HypixelElectionService.Election.ElectionMayor.Serializer.INSTANCE.getDescriptor());
            }

            super();
            this.key = key2;
            this.name = name2;
            this.perks = perks2;
            if ((idx & 8) == 0) {
               this.minister = null;
            } else {
               this.minister = electionMinister;
            }

            if ((idx & 16) == 0) {
               this.votes = null;
            } else {
               this.votes = intVal;
            }
         }

         static {
            Lazy[] lazys = new Lazy[]{null, null, LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) HypixelElectionService.Election.ElectionMayor::createSerializer)), null, null};
            childSerializers = lazys;
         }

         @Override
         public boolean equals(Object other) {
            if (this == other) {
               return true;
            } else if (!(other instanceof HypixelElectionService.Election.ElectionMayor)) {
               return false;
            } else {
               HypixelElectionService.Election.ElectionMayor electionMayor = (HypixelElectionService.Election.ElectionMayor)other;
               if (!Objects.equals(this.key, electionMayor.key)) {
                  return false;
               } else if (!Objects.equals(this.name, electionMayor.name)) {
                  return false;
               } else if (!Objects.equals(this.perks, electionMayor.perks)) {
                  return false;
               } else {
                  return (Objects.equals(this.minister, electionMayor.minister)) && (Objects.equals(this.votes, electionMayor.votes));
               }
            }
         }

         @Override
         public String toString() {
            Integer votes2 = this.votes;
            HypixelElectionService.Election.ElectionMinister minister2 = this.minister;
            List perks2 = this.perks;
            String name2 = this.name;
            String key2 = this.key;
            return "ElectionMayor(key=" + key2 + ", name=" + name2 + ", perks=" + perks2 + ", minister=" + minister2 + ", votes=" + votes2 + ")";
         }

         @Override
         public int hashCode() {
            int idx = this.key.hashCode();
            idx = idx * 31 + this.name.hashCode();
            idx = idx * 31 + this.perks.hashCode();
            idx = idx * 31 + (this.minister == null ? 0 : this.minister.hashCode());
            return idx * 31 + (this.votes == null ? 0 : this.votes.hashCode());
         }

         @JvmStatic
         public static final void writeSelf(HypixelElectionService.Election.ElectionMayor electionMayor, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
            Lazy[] lazys = childSerializers;
            compositeEncoder.encodeStringElement(serialDescriptor, 0, electionMayor.key);
            compositeEncoder.encodeStringElement(serialDescriptor, 1, electionMayor.name);
            compositeEncoder.encodeSerializableElement(serialDescriptor, 2, (SerializationStrategy)lazys[2].getValue(), electionMayor.perks);
            if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 3)) || (electionMayor.minister != null)) {
               compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 3, HypixelElectionService.Election.ElectionMinister.Serializer.INSTANCE, electionMayor.minister);
            }

            if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 4)) || (electionMayor.votes != null)) {
               compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 4, IntSerializer.INSTANCE, electionMayor.votes);
            }
         }

         public static final KSerializer createSerializer() {
            return new ArrayListSerializer(HypixelElectionService.Election.Perk.Serializer.INSTANCE);
         }

         public static final Lazy[] getChildSerializers() {
            return childSerializers;
         }

         @Deprecated(
            message = "This synthesized declaration should not be used directly",
            level = DeprecationLevel.HIDDEN
         )
         public static final class Serializer implements GeneratedSerializer {
            public static final HypixelElectionService.Election.ElectionMayor.Serializer INSTANCE = new HypixelElectionService.Election.ElectionMayor.Serializer();
            public static final SerialDescriptor DESCRIPTOR;

            public final void serializeTyped(Encoder encoder, HypixelElectionService.Election.ElectionMayor electionMayor) {
               SerialDescriptor serialDescriptor = DESCRIPTOR;
               CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
               HypixelElectionService.Election.ElectionMayor.writeSelf(electionMayor, compositeEncoder, serialDescriptor);
               compositeEncoder.endStructure(serialDescriptor);
            }

            public final HypixelElectionService.Election.ElectionMayor deserializeTyped(Decoder decoder) {
               SerialDescriptor serialDescriptor = DESCRIPTOR;
               boolean flag = true;
               int idx = 0;
               String str = null;
               String text = null;
               List list = null;
               HypixelElectionService.Election.ElectionMinister electionMinister = null;
               Integer intVal = null;
               CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
               Lazy[] childSerializers2 = HypixelElectionService.Election.ElectionMayor.getChildSerializers();
               if (compositeDecoder.decodeSequentially()) {
                  str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
                  idx |= 1;
                  text = compositeDecoder.decodeStringElement(serialDescriptor, 1);
                  idx |= 2;
                  list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 2, (DeserializationStrategy)childSerializers2[2].getValue(), list);
                  idx |= 4;
                  electionMinister = (HypixelElectionService.Election.ElectionMinister)compositeDecoder.decodeNullableSerializableElement(
                     serialDescriptor, 3, HypixelElectionService.Election.ElectionMinister.Serializer.INSTANCE, electionMinister
                  );
                  idx |= 8;
                  intVal = (Integer)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 4, IntSerializer.INSTANCE, intVal);
                  idx |= 16;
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
                           list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 2, (DeserializationStrategy)childSerializers2[2].getValue(), list);
                           idx |= 4;
                           break;
                        case 3:
                           electionMinister = (HypixelElectionService.Election.ElectionMinister)compositeDecoder.decodeNullableSerializableElement(
                              serialDescriptor, 3, HypixelElectionService.Election.ElectionMinister.Serializer.INSTANCE, electionMinister
                           );
                           idx |= 8;
                           break;
                        case 4:
                           intVal = (Integer)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 4, IntSerializer.INSTANCE, intVal);
                           idx |= 16;
                           break;
                        default:
                           throw new UnknownFieldException(index);
                     }
                  }
               }

               compositeDecoder.endStructure(serialDescriptor);
               return new HypixelElectionService.Election.ElectionMayor(idx, str, text, list, electionMinister, intVal, null);
            }

            static {
               PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
                  "zip.nebula.client.utils.minecraft.skyblock.MayorHandler.Election.ElectionMayor", INSTANCE, 5
               );
               pluginGeneratedSerialDescriptor.addElement("key", false);
               pluginGeneratedSerialDescriptor.addElement("name", false);
               pluginGeneratedSerialDescriptor.addElement("perks", false);
               pluginGeneratedSerialDescriptor.addElement("minister", true);
               pluginGeneratedSerialDescriptor.addElement("votes", true);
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
               this.serializeTyped(encoder, (HypixelElectionService.Election.ElectionMayor)obj);
            }


            @Override
            public final KSerializer[] childSerializers() {
               Lazy[] childSerializers2 = HypixelElectionService.Election.ElectionMayor.getChildSerializers();
               return new KSerializer[]{
                  StringSerializer.INSTANCE,
                  StringSerializer.INSTANCE,
                  (KSerializer)childSerializers2[2].getValue(),
                  BuiltinSerializersKt.getNullable(HypixelElectionService.Election.ElectionMinister.Serializer.INSTANCE),
                  BuiltinSerializersKt.getNullable(IntSerializer.INSTANCE)
               };
            }
         }

      }
   }

   public static final class Mayor {
      public final String name;
      public final List perks;

      public Mayor(String name2, List perks2) {
         this.name = name2;
         this.perks = perks2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof HypixelElectionService.Mayor)) {
            return false;
         } else {
            HypixelElectionService.Mayor mayor = (HypixelElectionService.Mayor)other;
            return (Objects.equals(this.name, mayor.name)) && (Objects.equals(this.perks, mayor.perks));
         }
      }

      @Override
      public String toString() {
         return "Mayor(name=" + this.name + ", perks=" + this.perks + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.name.hashCode();
         return idx * 31 + this.perks.hashCode();
      }

      public final List getPerks() {
         return this.perks;
      }
   }
}
