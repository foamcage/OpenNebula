package zip.nebula.client.config.setting;

import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlinx.serialization.BinaryFormat;
import kotlinx.serialization.internal.BooleanSerializer;
import kotlinx.serialization.json.Json;
import kotlinx.serialization.json.JsonElement;
import zip.nebula.client.core.NebulaRuntime;

public final class ToggleSetting extends Setting {
   public static final int STABILITY_FLAGS;

   @Override
   public byte[] encodeToBytes() {
      BinaryFormat cbor = NebulaRuntime.getCBOR();
      Object value = this.getValue();
      cbor.getSerializersModule();
      return cbor.encodeToByteArray(BooleanSerializer.INSTANCE, (Boolean)value);
   }

   @Override
   public void decodeFromJson(JsonElement jsonElem) {
      Json json = NebulaRuntime.getJSON();
      json.getSerializersModule();
      this.setValue(json.decodeFromJsonElement(BooleanSerializer.INSTANCE, jsonElem));
   }


   @Override
   public JsonElement encodeToJson() {
      Json json = NebulaRuntime.getJSON();
      Object value = this.getValue();
      json.getSerializersModule();
      return json.encodeToJsonElement(BooleanSerializer.INSTANCE, (Boolean)value);
   }

   public Boolean coerceBoolean(boolean flag) {
      return flag;
   }

   @Override
   public void decodeFromBytes(byte[] byteVals) {
      BinaryFormat cbor = NebulaRuntime.getCBOR();
      cbor.getSerializersModule();
      this.setValue(cbor.decodeFromByteArray(BooleanSerializer.INSTANCE, byteVals));
   }

   @Override
   public Object coerceValue(Object obj) {
      return this.coerceBoolean((Boolean)obj);
   }



   public ToggleSetting(SettingCategory settingCategory, boolean flag, String str, String str2, Function0 action, Function1 callback) {
      super(settingCategory, str, str2, flag, action, callback, null);
   }

   static {

      STABILITY_FLAGS = 8;
   }
}
