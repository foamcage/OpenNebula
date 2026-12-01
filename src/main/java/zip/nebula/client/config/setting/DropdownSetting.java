package zip.nebula.client.config.setting;

import androidx.compose.runtime.MutableState;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.math.MathKt;
import kotlinx.serialization.BinaryFormat;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.json.Json;
import kotlinx.serialization.json.JsonElement;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
public final class DropdownSetting extends Setting {
   public MutableState uiState;
   public static final int COUNT;

   @Override
   public byte[] encodeToBytes() {
      BinaryFormat cbor = NebulaRuntime.getCBOR();
      Object value = this.getValue();
      cbor.getSerializersModule();
      return cbor.encodeToByteArray(IntSerializer.INSTANCE, (Integer) value);
   }

   @Override
   public void decodeFromJson(JsonElement jsonElem) {
      Json json = NebulaRuntime.getJSON();
      json.getSerializersModule();
      this.setValue(json.decodeFromJsonElement(IntSerializer.INSTANCE, jsonElem));
   }

   public final String[] getText() {
      androidx.compose.runtime.State uiState2 = this.uiState;
      return (String[])uiState2.getValue();
   }

   @Override
   public JsonElement encodeToJson() {
      Json json = NebulaRuntime.getJSON();
      Object value = this.getValue();
      json.getSerializersModule();
      return json.encodeToJsonElement(IntSerializer.INSTANCE, (Integer) value);
   }

   @Override
   public void decodeFromBytes(byte[] byteVals) {
      BinaryFormat cbor = NebulaRuntime.getCBOR();
      cbor.getSerializersModule();
      this.setValue(cbor.decodeFromByteArray(IntSerializer.INSTANCE, byteVals));
   }

   @Override
   public Object coerceValue(Object obj) {
      return this.resolveIndex(((Number)obj).intValue());
   }

   public Integer resolveIndex(int idx) {
      return idx % this.getText().length * MathKt.getSign(idx);
   }



   public DropdownSetting(SettingCategory settingCategory, int idx, String str, String str2, String[] strs, Function0 action, Function1 callback) {
      super(settingCategory, str, str2, idx, action, callback, null);
      DropdownSetting dropdownSetting = this;
      String[] strs2;
      if (strs.length == 0) {
         String[] strs3 = new String[]{"None"};
         strs2 = strs3;
         dropdownSetting = this;
      } else {
         strs2 = strs;
      }

      dropdownSetting.uiState = ComposeStateUtils.mutableStateOf(strs2);
   }

   static {

      COUNT = 8;
   }

   public final void updateString(String[] strs) {
      MutableState uiState2 = this.uiState;
      uiState2.setValue(strs);
   }
}
