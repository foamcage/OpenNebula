package zip.nebula.client.config.setting;

import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.text.StringsKt;
import kotlinx.serialization.BinaryFormat;
import kotlinx.serialization.internal.StringSerializer;
import kotlinx.serialization.json.Json;
import kotlinx.serialization.json.JsonElement;
import zip.nebula.client.core.NebulaRuntime;

public final class TextSetting extends Setting {
   public final int maxLength;

   @Override
   public byte[] encodeToBytes() {
      BinaryFormat cbor = NebulaRuntime.getCBOR();
      Object value = this.getValue();
      cbor.getSerializersModule();
      return cbor.encodeToByteArray(StringSerializer.INSTANCE, (String)value);
   }

   @Override
   public void decodeFromJson(JsonElement jsonElem) {
      Json json = NebulaRuntime.getJSON();
      json.getSerializersModule();
      this.setValue(json.decodeFromJsonElement(StringSerializer.INSTANCE, jsonElem));
   }

   @Override
   public JsonElement encodeToJson() {
      Json json = NebulaRuntime.getJSON();
      Object value = this.getValue();
      json.getSerializersModule();
      return json.encodeToJsonElement(StringSerializer.INSTANCE, (String)value);
   }

   @Override
   public void decodeFromBytes(byte[] byteVals) {
      BinaryFormat cbor = NebulaRuntime.getCBOR();
      cbor.getSerializersModule();
      this.setValue(cbor.decodeFromByteArray(StringSerializer.INSTANCE, byteVals));
   }

   @Override
   public Object coerceValue(Object obj) {
      return this.truncateToMaxLength((String)obj);
   }

   public String truncateToMaxLength(String str) {
      String text = str;
      if (str.length() > this.maxLength) {
         text = StringsKt.take(str, this.maxLength);
      }

      return text;
   }

   public final int getMaxLength() {
      return this.maxLength;
   }

   public TextSetting(SettingCategory settingCategory, String str, String str2, String str3, int maxLength2, Function0 action, Function1 callback) {
      super(settingCategory, str2, str3, str, action, callback, null);
      this.maxLength = maxLength2;
   }
}
