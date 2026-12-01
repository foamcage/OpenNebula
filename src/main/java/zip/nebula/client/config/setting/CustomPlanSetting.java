package zip.nebula.client.config.setting;

import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlinx.serialization.BinaryFormat;
import kotlinx.serialization.json.Json;
import kotlinx.serialization.json.JsonElement;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.mining.hotm.HotmPlannerConfig;

public final class CustomPlanSetting extends Setting {

   @Override
   public byte[] encodeToBytes() {
      BinaryFormat cbor = NebulaRuntime.getCBOR();
      Object value = this.getValue();
      cbor.getSerializersModule();
      return cbor.encodeToByteArray(HotmPlannerConfig.COMPANION.createSerializer(), value);
   }

   @Override
   public void decodeFromJson(JsonElement jsonElem) {
      Json json = NebulaRuntime.getJSON();
      json.getSerializersModule();
      this.setValue(((HotmPlannerConfig)json.decodeFromJsonElement(HotmPlannerConfig.COMPANION.createSerializer(), jsonElem)).getHotmPlannerAlt());
   }

   @Override
   public JsonElement encodeToJson() {
      Json json = NebulaRuntime.getJSON();
      Object value = this.getValue();
      json.getSerializersModule();
      return json.encodeToJsonElement(HotmPlannerConfig.COMPANION.createSerializer(), value);
   }

   @Override
   public void decodeFromBytes(byte[] byteVals) {
      BinaryFormat cbor = NebulaRuntime.getCBOR();
      cbor.getSerializersModule();
      this.setValue(((HotmPlannerConfig)cbor.decodeFromByteArray(HotmPlannerConfig.COMPANION.createSerializer(), byteVals)).getHotmPlannerAlt());
   }

   @Override
   public Object coerceValue(Object obj) {
      return this.sanitizeValue((HotmPlannerConfig)obj);
   }

   public CustomPlanSetting(SettingCategory settingCategory, HotmPlannerConfig hotmPlannerConfig, String str, String str2, Function0 action, Function1 callback) {
      super(settingCategory, str, str2, hotmPlannerConfig, action, callback, null);
   }

   public HotmPlannerConfig sanitizeValue(HotmPlannerConfig hotmPlannerConfig) {
      return hotmPlannerConfig.getHotmPlannerAlt();
   }
}
