package zip.nebula.client.feature.mining.mineshaft.plan;

import java.util.ArrayList;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.RangesKt;
import kotlinx.serialization.BinaryFormat;
import kotlinx.serialization.builtins.BuiltinSerializersKt;
import kotlinx.serialization.internal.ArrayListSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.json.Json;
import kotlinx.serialization.json.JsonElement;
import zip.nebula.client.config.setting.Setting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.core.NebulaRuntime;

public final class MineshaftPriorityOrderSetting extends Setting {
   public final String[] textArray;
   public final int count;
   public final int secondaryCount;
   public final int altCount;
   public final String text;

   @Override
   public byte[] encodeToBytes() {
      BinaryFormat cbor = NebulaRuntime.getCBOR();
      Object value = this.getValue();
      cbor.getSerializersModule();
      return cbor.encodeToByteArray(new ArrayListSerializer(BuiltinSerializersKt.getNullable(IntSerializer.INSTANCE)), value);
   }

   public final String[] getTextArray() {
      return this.textArray;
   }

   public List resolveTextArray(List list) {
      int length = this.textArray.length;
      ArrayList list2 = new ArrayList(length);

      for (int i = 0; i < length; i++) {
         Integer intVal = i < list.size() ? (Integer)list.get(i) : (Integer)CollectionsKt.getOrNull((List)this.getDefaultValue(), i);
         Integer intVal2;
         if (intVal != null) {
            intVal2 = RangesKt.coerceIn((int)(intVal), (int)(this.count), (int)(this.secondaryCount));
         } else {
            intVal2 = (Integer)CollectionsKt.getOrNull((List)this.getDefaultValue(), i);
            if (intVal2 != null) {
               Integer intVal3 = intVal2;
               int idx = intVal3.intValue();
               intVal2 = this.text == null ? intVal3 : null;
            } else {
               intVal2 = null;
            }
         }

         list2.add(intVal2);
      }

      return list2;
   }

   @Override
   public void decodeFromJson(JsonElement jsonElem) {
      Json json = NebulaRuntime.getJSON();
      json.getSerializersModule();
      this.setValue(json.decodeFromJsonElement(new ArrayListSerializer(BuiltinSerializersKt.getNullable(IntSerializer.INSTANCE)), jsonElem));
   }

   public final int getCount() {
      return this.count;
   }

   public final String getText() {
      return this.text;
   }

   @Override
   public JsonElement encodeToJson() {
      Json json = NebulaRuntime.getJSON();
      Object value = this.getValue();
      json.getSerializersModule();
      return json.encodeToJsonElement(new ArrayListSerializer(BuiltinSerializersKt.getNullable(IntSerializer.INSTANCE)), value);
   }

   @Override
   public void decodeFromBytes(byte[] byteVals) {
      BinaryFormat cbor = NebulaRuntime.getCBOR();
      cbor.getSerializersModule();
      this.setValue(cbor.decodeFromByteArray(new ArrayListSerializer(BuiltinSerializersKt.getNullable(IntSerializer.INSTANCE)), byteVals));
   }

   @Override
   public Object coerceValue(Object obj) {
      return this.resolveTextArray((List)obj);
   }

   public MineshaftPriorityOrderSetting(
      SettingCategory settingCategory, List list, String str, String str2, String[] textArray2, int count2, int secondaryCount2, int altCount2, String text2, Function0 action, Function1 callback
   ) {
      super(settingCategory, str, str2, list, action, callback, null);
      this.textArray = textArray2;
      this.count = count2;
      this.secondaryCount = secondaryCount2;
      this.altCount = altCount2;
      this.text = text2;
   }

   public final int getAltCount() {
      return this.altCount;
   }

   public final int getSecondaryCount() {
      return this.secondaryCount;
   }
}
