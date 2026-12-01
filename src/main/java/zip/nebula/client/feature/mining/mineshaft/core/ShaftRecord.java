package zip.nebula.client.feature.mining.mineshaft.core;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.LazyThreadSafetyMode;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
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
import kotlinx.serialization.internal.DoubleSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.LinkedHashMapSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
import zip.nebula.client.feature.mining.mineshaft.combat.LittlefootRecord;
import zip.nebula.client.feature.mining.mineshaft.corpse.CorpseCount;
import zip.nebula.client.feature.mining.vein.route.FightRecord;
import zip.nebula.client.feature.mining.vein.route.InterruptRecord;
import zip.nebula.client.feature.mining.vein.route.KeysRecord;
import zip.nebula.client.feature.mining.vein.route.LeapRecord;
import zip.nebula.client.feature.mining.vein.route.MineRecord;
import zip.nebula.client.feature.mining.vein.route.StepRecord;
@Serializable
public final class ShaftRecord {
   public static final ShaftRecord.Companion COMPANION = new ShaftRecord.Companion(null);
   public final String time;
   public final String code;
   public final String plan;
   public final String rule;
   public final double seconds;
   public final List steps;
   public final List interrupts;
   public final Map corpses;
   public final int keysUsed;
   public final int coldAtExit;
   public final String exit;
   public final String warpRule;
   public final int bonusPowder;
   public final String host;
   public final int hurts;
   public final Double minHealth;
   public final int sweepSwitches;
   public final MineRecord mine;
   public final List fights;
   public final LittlefootRecord littlefoot;
   public final String leaveRule;
   public final List leaps;
   public final Double walkPace;
   public final KeysRecord keys;
   @JvmField
   public static final Lazy[] childSerializers;

   public ShaftRecord(
      String time2,
      String code2,
      String plan2,
      String rule2,
      double seconds2,
      List steps2,
      List interrupts2,
      Map corpses2,
      int keysUsed2,
      int coldAtExit2,
      String exit2,
      String warpRule2,
      int bonusPowder2,
      String host2,
      int hurts2,
      Double minHealth2,
      int sweepSwitches2,
      MineRecord mine2,
      List fights2,
      LittlefootRecord littlefoot2,
      String leaveRule2,
      List leaps2,
      Double walkPace2,
      KeysRecord keys2
   ) {
      this.time = time2;
      this.code = code2;
      this.plan = plan2;
      this.rule = rule2;
      this.seconds = seconds2;
      this.steps = steps2;
      this.interrupts = interrupts2;
      this.corpses = corpses2;
      this.keysUsed = keysUsed2;
      this.coldAtExit = coldAtExit2;
      this.exit = exit2;
      this.warpRule = warpRule2;
      this.bonusPowder = bonusPowder2;
      this.host = host2;
      this.hurts = hurts2;
      this.minHealth = minHealth2;
      this.sweepSwitches = sweepSwitches2;
      this.mine = mine2;
      this.fights = fights2;
      this.littlefoot = littlefoot2;
      this.leaveRule = leaveRule2;
      this.leaps = leaps2;
      this.walkPace = walkPace2;
      this.keys = keys2;
   }

   @Override
   public String toString() {
      KeysRecord keys2 = this.keys;
      Double walkPace2 = this.walkPace;
      List leaps2 = this.leaps;
      String leaveRule2 = this.leaveRule;
      LittlefootRecord littlefoot2 = this.littlefoot;
      List fights2 = this.fights;
      MineRecord mine2 = this.mine;
      int sweepSwitches2 = this.sweepSwitches;
      Double minHealth2 = this.minHealth;
      int hurts2 = this.hurts;
      String host2 = this.host;
      int bonusPowder2 = this.bonusPowder;
      String warpRule2 = this.warpRule;
      String exit2 = this.exit;
      int coldAtExit2 = this.coldAtExit;
      int keysUsed2 = this.keysUsed;
      Map corpses2 = this.corpses;
      List interrupts2 = this.interrupts;
      List steps2 = this.steps;
      double seconds2 = this.seconds;
      String rule2 = this.rule;
      String plan2 = this.plan;
      String code2 = this.code;
      String time2 = this.time;
      return "ShaftRecord(time="
         + time2
         + ", code="
         + code2
         + ", plan="
         + plan2
         + ", rule="
         + rule2
         + ", seconds="
         + seconds2
         + ", steps="
         + steps2
         + ", interrupts="
         + interrupts2
         + ", corpses="
         + corpses2
         + ", keysUsed="
         + keysUsed2
         + ", coldAtExit="
         + coldAtExit2
         + ", exit="
         + exit2
         + ", warpRule="
         + warpRule2
         + ", bonusPowder="
         + bonusPowder2
         + ", host="
         + host2
         + ", hurts="
         + hurts2
         + ", minHealth="
         + minHealth2
         + ", sweepSwitches="
         + sweepSwitches2
         + ", mine="
         + mine2
         + ", fights="
         + fights2
         + ", littlefoot="
         + littlefoot2
         + ", leaveRule="
         + leaveRule2
         + ", leaps="
         + leaps2
         + ", walkPace="
         + walkPace2
         + ", keys="
         + keys2
         + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.time.hashCode();
      idx = idx * 31 + this.code.hashCode();
      idx = idx * 31 + this.plan.hashCode();
      idx = idx * 31 + this.rule.hashCode();
      idx = idx * 31 + Double.hashCode(this.seconds);
      idx = idx * 31 + this.steps.hashCode();
      idx = idx * 31 + this.interrupts.hashCode();
      idx = idx * 31 + this.corpses.hashCode();
      idx = idx * 31 + Integer.hashCode(this.keysUsed);
      idx = idx * 31 + Integer.hashCode(this.coldAtExit);
      idx = idx * 31 + this.exit.hashCode();
      idx = idx * 31 + (this.warpRule == null ? 0 : this.warpRule.hashCode());
      idx = idx * 31 + Integer.hashCode(this.bonusPowder);
      idx = idx * 31 + (this.host == null ? 0 : this.host.hashCode());
      idx = idx * 31 + Integer.hashCode(this.hurts);
      idx = idx * 31 + (this.minHealth == null ? 0 : this.minHealth.hashCode());
      idx = idx * 31 + Integer.hashCode(this.sweepSwitches);
      idx = idx * 31 + (this.mine == null ? 0 : this.mine.hashCode());
      idx = idx * 31 + this.fights.hashCode();
      idx = idx * 31 + (this.littlefoot == null ? 0 : this.littlefoot.hashCode());
      idx = idx * 31 + (this.leaveRule == null ? 0 : this.leaveRule.hashCode());
      idx = idx * 31 + this.leaps.hashCode();
      idx = idx * 31 + (this.walkPace == null ? 0 : this.walkPace.hashCode());
      return idx * 31 + (this.keys == null ? 0 : this.keys.hashCode());
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ShaftRecord)) {
         return false;
      } else {
         ShaftRecord shaftRecord = (ShaftRecord)other;
         if (!Objects.equals(this.time, shaftRecord.time)) {
            return false;
         } else if (!Objects.equals(this.code, shaftRecord.code)) {
            return false;
         } else if (!Objects.equals(this.plan, shaftRecord.plan)) {
            return false;
         } else if (!Objects.equals(this.rule, shaftRecord.rule)) {
            return false;
         } else if (Double.compare(this.seconds, shaftRecord.seconds) != 0) {
            return false;
         } else if (!Objects.equals(this.steps, shaftRecord.steps)) {
            return false;
         } else if (!Objects.equals(this.interrupts, shaftRecord.interrupts)) {
            return false;
         } else if (!Objects.equals(this.corpses, shaftRecord.corpses)) {
            return false;
         } else if (this.keysUsed != shaftRecord.keysUsed) {
            return false;
         } else if (this.coldAtExit != shaftRecord.coldAtExit) {
            return false;
         } else if (!Objects.equals(this.exit, shaftRecord.exit)) {
            return false;
         } else if (!Objects.equals(this.warpRule, shaftRecord.warpRule)) {
            return false;
         } else if (this.bonusPowder != shaftRecord.bonusPowder) {
            return false;
         } else if (!Objects.equals(this.host, shaftRecord.host)) {
            return false;
         } else if (this.hurts != shaftRecord.hurts) {
            return false;
         } else if (!Intrinsics.areEqual(this.minHealth, shaftRecord.minHealth)) {
            return false;
         } else if (this.sweepSwitches != shaftRecord.sweepSwitches) {
            return false;
         } else if (!Objects.equals(this.mine, shaftRecord.mine)) {
            return false;
         } else if (!Objects.equals(this.fights, shaftRecord.fights)) {
            return false;
         } else if (!Objects.equals(this.littlefoot, shaftRecord.littlefoot)) {
            return false;
         } else if (!Objects.equals(this.leaveRule, shaftRecord.leaveRule)) {
            return false;
         } else if (!Objects.equals(this.leaps, shaftRecord.leaps)) {
            return false;
         } else {
            return (Intrinsics.areEqual(this.walkPace, shaftRecord.walkPace)) && (Objects.equals(this.keys, shaftRecord.keys));
         }
      }
   }

   @JvmStatic
   public static final void writeSelf(ShaftRecord shaftRecord, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      Lazy[] lazys = childSerializers;
      compositeEncoder.encodeStringElement(serialDescriptor, 0, shaftRecord.time);
      compositeEncoder.encodeStringElement(serialDescriptor, 1, shaftRecord.code);
      compositeEncoder.encodeStringElement(serialDescriptor, 2, shaftRecord.plan);
      compositeEncoder.encodeStringElement(serialDescriptor, 3, shaftRecord.rule);
      compositeEncoder.encodeDoubleElement(serialDescriptor, 4, shaftRecord.seconds);
      compositeEncoder.encodeSerializableElement(serialDescriptor, 5, (SerializationStrategy)lazys[5].getValue(), shaftRecord.steps);
      compositeEncoder.encodeSerializableElement(serialDescriptor, 6, (SerializationStrategy)lazys[6].getValue(), shaftRecord.interrupts);
      compositeEncoder.encodeSerializableElement(serialDescriptor, 7, (SerializationStrategy)lazys[7].getValue(), shaftRecord.corpses);
      compositeEncoder.encodeIntElement(serialDescriptor, 8, shaftRecord.keysUsed);
      compositeEncoder.encodeIntElement(serialDescriptor, 9, shaftRecord.coldAtExit);
      compositeEncoder.encodeStringElement(serialDescriptor, 10, shaftRecord.exit);
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 11)) || (shaftRecord.warpRule != null)) {
         compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 11, StringSerializer.INSTANCE, shaftRecord.warpRule);
      }

      compositeEncoder.encodeIntElement(serialDescriptor, 12, shaftRecord.bonusPowder);
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 13)) || (shaftRecord.host != null)) {
         compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 13, StringSerializer.INSTANCE, shaftRecord.host);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 14)) || (shaftRecord.hurts != 0)) {
         compositeEncoder.encodeIntElement(serialDescriptor, 14, shaftRecord.hurts);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 15)) || (shaftRecord.minHealth != null)) {
         compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 15, DoubleSerializer.INSTANCE, shaftRecord.minHealth);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 16)) || (shaftRecord.sweepSwitches != 0)) {
         compositeEncoder.encodeIntElement(serialDescriptor, 16, shaftRecord.sweepSwitches);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 17)) || (shaftRecord.mine != null)) {
         compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 17, MineRecord.Serializer.INSTANCE, shaftRecord.mine);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 18)) || (!Objects.equals(shaftRecord.fights, CollectionsKt.emptyList()))) {
         compositeEncoder.encodeSerializableElement(serialDescriptor, 18, (SerializationStrategy)lazys[18].getValue(), shaftRecord.fights);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 19)) || (shaftRecord.littlefoot != null)) {
         compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 19, LittlefootRecord.Serializer.INSTANCE, shaftRecord.littlefoot);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 20)) || (shaftRecord.leaveRule != null)) {
         compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 20, StringSerializer.INSTANCE, shaftRecord.leaveRule);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 21)) || (!Objects.equals(shaftRecord.leaps, CollectionsKt.emptyList()))) {
         compositeEncoder.encodeSerializableElement(serialDescriptor, 21, (SerializationStrategy)lazys[21].getValue(), shaftRecord.leaps);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 22)) || (shaftRecord.walkPace != null)) {
         compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 22, DoubleSerializer.INSTANCE, shaftRecord.walkPace);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 23)) || (shaftRecord.keys != null)) {
         compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 23, KeysRecord.Serializer.INSTANCE, shaftRecord.keys);
      }
   }

   public ShaftRecord(
      int idx,
      String time2,
      String code2,
      String plan2,
      String rule2,
      double seconds2,
      List steps2,
      List interrupts2,
      Map corpses2,
      int keysUsed2,
      int coldAtExit2,
      String exit2,
      String str,
      int bonusPowder2,
      String str2,
      int index,
      Double doubleVal,
      int offset,
      MineRecord mineRecord,
      List list,
      LittlefootRecord littlefootRecord,
      String str3,
      List list2,
      Double doubleVal2,
      KeysRecord keysRecord,
      SerializationConstructorMarker serializationMarker
   ) {
      if (6143 != (6143 & idx)) {
         PluginExceptionsKt.throwMissingFieldException(idx, 6143, ShaftRecord.Serializer.INSTANCE.getDescriptor());
      }

      super();
      this.time = time2;
      this.code = code2;
      this.plan = plan2;
      this.rule = rule2;
      this.seconds = seconds2;
      this.steps = steps2;
      this.interrupts = interrupts2;
      this.corpses = corpses2;
      this.keysUsed = keysUsed2;
      this.coldAtExit = coldAtExit2;
      this.exit = exit2;
      if ((idx & 2048) == 0) {
         this.warpRule = null;
      } else {
         this.warpRule = str;
      }

      this.bonusPowder = bonusPowder2;
      if ((idx & 8192) == 0) {
         this.host = null;
      } else {
         this.host = str2;
      }

      if ((idx & 16384) == 0) {
         this.hurts = 0;
      } else {
         this.hurts = index;
      }

      if ((idx & 32768) == 0) {
         this.minHealth = null;
      } else {
         this.minHealth = doubleVal;
      }

      if ((idx & 65536) == 0) {
         this.sweepSwitches = 0;
      } else {
         this.sweepSwitches = offset;
      }

      if ((idx & 131072) == 0) {
         this.mine = null;
      } else {
         this.mine = mineRecord;
      }

      if ((idx & 262144) == 0) {
         this.fights = CollectionsKt.emptyList();
      } else {
         this.fights = list;
      }

      if ((idx & 524288) == 0) {
         this.littlefoot = null;
      } else {
         this.littlefoot = littlefootRecord;
      }

      if ((idx & 1048576) == 0) {
         this.leaveRule = null;
      } else {
         this.leaveRule = str3;
      }

      if ((idx & 2097152) == 0) {
         this.leaps = CollectionsKt.emptyList();
      } else {
         this.leaps = list2;
      }

      if ((idx & 4194304) == 0) {
         this.walkPace = null;
      } else {
         this.walkPace = doubleVal2;
      }

      if ((idx & 8388608) == 0) {
         this.keys = null;
      } else {
         this.keys = keysRecord;
      }
   }

   public static final KSerializer createSerializer() {
      return new ArrayListSerializer(StepRecord.Serializer.INSTANCE);
   }

   public static final KSerializer createSerializerSecondary() {
      return new ArrayListSerializer(InterruptRecord.Serializer.INSTANCE);
   }

   public static final KSerializer createSerializerAlt() {
      return new LinkedHashMapSerializer(StringSerializer.INSTANCE, CorpseCount.Serializer.INSTANCE);
   }

   public static final KSerializer createSerializerFallback() {
      return new ArrayListSerializer(FightRecord.Serializer.INSTANCE);
   }

   public static final KSerializer createSerializerExtra() {
      return new ArrayListSerializer(LeapRecord.Serializer.INSTANCE);
   }

   public static final Lazy[] getChildSerializers() {
      return childSerializers;
   }

   static {
      Lazy[] lazys = new Lazy[]{
         null,
         null,
         null,
         null,
         null,
         LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) ShaftRecord::createSerializer)),
         LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) ShaftRecord::createSerializerSecondary)),
         LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) ShaftRecord::createSerializerAlt)),
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) ShaftRecord::createSerializerFallback)),
         null,
         null,
         LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) ShaftRecord::createSerializerExtra)),
         null,
         null
      };
      childSerializers = lazys;
   }

   public static final class Companion {
      public Companion() {
      }

      public final KSerializer createSerializer() {
         return ShaftRecord.Serializer.INSTANCE;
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
      public static final ShaftRecord.Serializer INSTANCE = new ShaftRecord.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final void serializeTyped(Encoder encoder, ShaftRecord shaftRecord) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         ShaftRecord.writeSelf(shaftRecord, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      public final ShaftRecord deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         String str = null;
         String text = null;
         String text2 = null;
         String text3 = null;
         double value = 0.0;
         List list = null;
         List list2 = null;
         Map map = null;
         int index = 0;
         int index2 = 0;
         String text4 = null;
         String text5 = null;
         int index3 = 0;
         String text6 = null;
         int index4 = 0;
         Double value2 = null;
         int index5 = 0;
         MineRecord mineRecord = null;
         List list3 = null;
         LittlefootRecord littlefootRecord = null;
         String text7 = null;
         List list4 = null;
         Double value3 = null;
         KeysRecord keysRecord = null;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         Lazy[] childSerializers2 = ShaftRecord.getChildSerializers();
         if (compositeDecoder.decodeSequentially()) {
            str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
            idx |= 1;
            text = compositeDecoder.decodeStringElement(serialDescriptor, 1);
            idx |= 2;
            text2 = compositeDecoder.decodeStringElement(serialDescriptor, 2);
            idx |= 4;
            text3 = compositeDecoder.decodeStringElement(serialDescriptor, 3);
            idx |= 8;
            value = compositeDecoder.decodeDoubleElement(serialDescriptor, 4);
            idx |= 16;
            list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 5, (DeserializationStrategy)childSerializers2[5].getValue(), list);
            idx |= 32;
            list2 = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 6, (DeserializationStrategy)childSerializers2[6].getValue(), list2);
            idx |= 64;
            map = (Map)compositeDecoder.decodeSerializableElement(serialDescriptor, 7, (DeserializationStrategy)childSerializers2[7].getValue(), map);
            idx |= 128;
            index = compositeDecoder.decodeIntElement(serialDescriptor, 8);
            idx |= 256;
            index2 = compositeDecoder.decodeIntElement(serialDescriptor, 9);
            idx |= 512;
            text4 = compositeDecoder.decodeStringElement(serialDescriptor, 10);
            idx |= 1024;
            text5 = (String)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 11, StringSerializer.INSTANCE, text5);
            idx |= 2048;
            index3 = compositeDecoder.decodeIntElement(serialDescriptor, 12);
            idx |= 4096;
            text6 = (String)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 13, StringSerializer.INSTANCE, text6);
            idx |= 8192;
            index4 = compositeDecoder.decodeIntElement(serialDescriptor, 14);
            idx |= 16384;
            value2 = (Double)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 15, DoubleSerializer.INSTANCE, value2);
            idx |= 32768;
            index5 = compositeDecoder.decodeIntElement(serialDescriptor, 16);
            idx |= 65536;
            mineRecord = (MineRecord)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 17, MineRecord.Serializer.INSTANCE, mineRecord);
            idx |= 131072;
            list3 = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 18, (DeserializationStrategy)childSerializers2[18].getValue(), list3);
            idx |= 262144;
            littlefootRecord = (LittlefootRecord)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 19, LittlefootRecord.Serializer.INSTANCE, littlefootRecord);
            idx |= 524288;
            text7 = (String)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 20, StringSerializer.INSTANCE, text7);
            idx |= 1048576;
            list4 = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 21, (DeserializationStrategy)childSerializers2[21].getValue(), list4);
            idx |= 2097152;
            value3 = (Double)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 22, DoubleSerializer.INSTANCE, value3);
            idx |= 4194304;
            keysRecord = (KeysRecord)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 23, KeysRecord.Serializer.INSTANCE, keysRecord);
            idx |= 8388608;
         } else {
            while (flag) {
               int index6 = compositeDecoder.decodeElementIndex(serialDescriptor);
               switch (index6) {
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
                     text2 = compositeDecoder.decodeStringElement(serialDescriptor, 2);
                     idx |= 4;
                     break;
                  case 3:
                     text3 = compositeDecoder.decodeStringElement(serialDescriptor, 3);
                     idx |= 8;
                     break;
                  case 4:
                     value = compositeDecoder.decodeDoubleElement(serialDescriptor, 4);
                     idx |= 16;
                     break;
                  case 5:
                     list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 5, (DeserializationStrategy)childSerializers2[5].getValue(), list);
                     idx |= 32;
                     break;
                  case 6:
                     list2 = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 6, (DeserializationStrategy)childSerializers2[6].getValue(), list2);
                     idx |= 64;
                     break;
                  case 7:
                     map = (Map)compositeDecoder.decodeSerializableElement(serialDescriptor, 7, (DeserializationStrategy)childSerializers2[7].getValue(), map);
                     idx |= 128;
                     break;
                  case 8:
                     index = compositeDecoder.decodeIntElement(serialDescriptor, 8);
                     idx |= 256;
                     break;
                  case 9:
                     index2 = compositeDecoder.decodeIntElement(serialDescriptor, 9);
                     idx |= 512;
                     break;
                  case 10:
                     text4 = compositeDecoder.decodeStringElement(serialDescriptor, 10);
                     idx |= 1024;
                     break;
                  case 11:
                     text5 = (String)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 11, StringSerializer.INSTANCE, text5);
                     idx |= 2048;
                     break;
                  case 12:
                     index3 = compositeDecoder.decodeIntElement(serialDescriptor, 12);
                     idx |= 4096;
                     break;
                  case 13:
                     text6 = (String)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 13, StringSerializer.INSTANCE, text6);
                     idx |= 8192;
                     break;
                  case 14:
                     index4 = compositeDecoder.decodeIntElement(serialDescriptor, 14);
                     idx |= 16384;
                     break;
                  case 15:
                     value2 = (Double)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 15, DoubleSerializer.INSTANCE, value2);
                     idx |= 32768;
                     break;
                  case 16:
                     index5 = compositeDecoder.decodeIntElement(serialDescriptor, 16);
                     idx |= 65536;
                     break;
                  case 17:
                     mineRecord = (MineRecord)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 17, MineRecord.Serializer.INSTANCE, mineRecord);
                     idx |= 131072;
                     break;
                  case 18:
                     list3 = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 18, (DeserializationStrategy)childSerializers2[18].getValue(), list3);
                     idx |= 262144;
                     break;
                  case 19:
                     littlefootRecord = (LittlefootRecord)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 19, LittlefootRecord.Serializer.INSTANCE, littlefootRecord);
                     idx |= 524288;
                     break;
                  case 20:
                     text7 = (String)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 20, StringSerializer.INSTANCE, text7);
                     idx |= 1048576;
                     break;
                  case 21:
                     list4 = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 21, (DeserializationStrategy)childSerializers2[21].getValue(), list4);
                     idx |= 2097152;
                     break;
                  case 22:
                     value3 = (Double)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 22, DoubleSerializer.INSTANCE, value3);
                     idx |= 4194304;
                     break;
                  case 23:
                     keysRecord = (KeysRecord)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 23, KeysRecord.Serializer.INSTANCE, keysRecord);
                     idx |= 8388608;
                     break;
                  default:
                     throw new UnknownFieldException(index6);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new ShaftRecord(
            idx,
            str,
            text,
            text2,
            text3,
            value,
            list,
            list2,
            map,
            index,
            index2,
            text4,
            text5,
            index3,
            text6,
            index4,
            value2,
            index5,
            mineRecord,
            list3,
            littlefootRecord,
            text7,
            list4,
            value3,
            keysRecord,
            null
         );
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return DESCRIPTOR;
      }

      @Override
      public final KSerializer[] childSerializers() {
         Lazy[] childSerializers2 = ShaftRecord.getChildSerializers();
         return new KSerializer[]{
            StringSerializer.INSTANCE,
            StringSerializer.INSTANCE,
            StringSerializer.INSTANCE,
            StringSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            (KSerializer)childSerializers2[5].getValue(),
            (KSerializer)childSerializers2[6].getValue(),
            (KSerializer)childSerializers2[7].getValue(),
            IntSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            StringSerializer.INSTANCE,
            BuiltinSerializersKt.getNullable(StringSerializer.INSTANCE),
            IntSerializer.INSTANCE,
            BuiltinSerializersKt.getNullable(StringSerializer.INSTANCE),
            IntSerializer.INSTANCE,
            BuiltinSerializersKt.getNullable(DoubleSerializer.INSTANCE),
            IntSerializer.INSTANCE,
            BuiltinSerializersKt.getNullable(MineRecord.Serializer.INSTANCE),
            (KSerializer)childSerializers2[18].getValue(),
            BuiltinSerializersKt.getNullable(LittlefootRecord.Serializer.INSTANCE),
            BuiltinSerializersKt.getNullable(StringSerializer.INSTANCE),
            (KSerializer)childSerializers2[21].getValue(),
            BuiltinSerializersKt.getNullable(DoubleSerializer.INSTANCE),
            BuiltinSerializersKt.getNullable(KeysRecord.Serializer.INSTANCE)
         };
      }


      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serializeTyped(encoder, (ShaftRecord)obj);
      }

      @Override
      public Object deserialize(Decoder decoder) {
         return this.deserializeTyped(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
            "zip.nebula.client.feature.mining.ShaftRecord", INSTANCE, 24
         );
         pluginGeneratedSerialDescriptor.addElement("time", false);
         pluginGeneratedSerialDescriptor.addElement("code", false);
         pluginGeneratedSerialDescriptor.addElement("plan", false);
         pluginGeneratedSerialDescriptor.addElement("rule", false);
         pluginGeneratedSerialDescriptor.addElement("seconds", false);
         pluginGeneratedSerialDescriptor.addElement("steps", false);
         pluginGeneratedSerialDescriptor.addElement("interrupts", false);
         pluginGeneratedSerialDescriptor.addElement("corpses", false);
         pluginGeneratedSerialDescriptor.addElement("keysUsed", false);
         pluginGeneratedSerialDescriptor.addElement("coldAtExit", false);
         pluginGeneratedSerialDescriptor.addElement("exit", false);
         pluginGeneratedSerialDescriptor.addElement("warpRule", true);
         pluginGeneratedSerialDescriptor.addElement("bonusPowder", false);
         pluginGeneratedSerialDescriptor.addElement("host", true);
         pluginGeneratedSerialDescriptor.addElement("hurts", true);
         pluginGeneratedSerialDescriptor.addElement("minHealth", true);
         pluginGeneratedSerialDescriptor.addElement("sweepSwitches", true);
         pluginGeneratedSerialDescriptor.addElement("mine", true);
         pluginGeneratedSerialDescriptor.addElement("fights", true);
         pluginGeneratedSerialDescriptor.addElement("littlefoot", true);
         pluginGeneratedSerialDescriptor.addElement("leaveRule", true);
         pluginGeneratedSerialDescriptor.addElement("leaps", true);
         pluginGeneratedSerialDescriptor.addElement("walkPace", true);
         pluginGeneratedSerialDescriptor.addElement("keys", true);
         DESCRIPTOR = pluginGeneratedSerialDescriptor;
      }
   }
}
