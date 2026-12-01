package zip.nebula.client.config.setting;

import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlinx.serialization.BinaryFormat;
import kotlinx.serialization.json.Json;
import kotlinx.serialization.json.JsonElement;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;

public final class ItemFilterSetting extends Setting {

   @Override
   public byte[] encodeToBytes() {
      BinaryFormat cbor = NebulaRuntime.getCBOR();
      Object value = this.getValue();
      cbor.getSerializersModule();
      return cbor.encodeToByteArray(ForgeSetup.COMPANION.createSerializer(), value);
   }

   @Override
   public void decodeFromJson(JsonElement jsonElem) {
      Json json = NebulaRuntime.getJSON();
      json.getSerializersModule();
      this.setValue(json.decodeFromJsonElement(ForgeSetup.COMPANION.createSerializer(), jsonElem));
   }

   @Override
   public JsonElement encodeToJson() {
      Json json = NebulaRuntime.getJSON();
      Object value = this.getValue();
      json.getSerializersModule();
      return json.encodeToJsonElement(ForgeSetup.COMPANION.createSerializer(), value);
   }

   @Override
   public void decodeFromBytes(byte[] byteVals) {
      BinaryFormat cbor = NebulaRuntime.getCBOR();
      cbor.getSerializersModule();
      this.setValue(cbor.decodeFromByteArray(ForgeSetup.COMPANION.createSerializer(), byteVals));
   }

   @Override
   public Object coerceValue(Object obj) {
      return this.resolveTarget((ForgeSetup)obj);
   }

   public ItemFilterSetting(SettingCategory settingCategory, ForgeSetup forgeSetup, String str, String str2, Function0 action, Function1 callback) {
      super(settingCategory, str, str2, forgeSetup, action, callback, null);
   }

   public ForgeSetup resolveTarget(ForgeSetup forgeSetup) {
      return forgeSetup.getForgeSetup();
   }
}
