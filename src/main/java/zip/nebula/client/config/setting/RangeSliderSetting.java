package zip.nebula.client.config.setting;

import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.RangesKt;
import kotlinx.serialization.BinaryFormat;
import kotlinx.serialization.json.Json;
import kotlinx.serialization.json.JsonElement;
import zip.nebula.client.core.NebulaRuntime;

public final class RangeSliderSetting extends Setting {
   public final Number minValue;
   public final Number maxValue;
   public final int decimalPlaces;

   @Override
   public byte[] encodeToBytes() {
      BinaryFormat cbor = NebulaRuntime.getCBOR();
      Object value = this.getValue();
      cbor.getSerializersModule();
      return cbor.encodeToByteArray(MinMaxValue.COMPANION.createSerializer(), value);
   }

   public final Number getMaxValue() {
      return this.maxValue;
   }

   public MinMaxValue clampRangeValue(MinMaxValue minMaxValue) {
      if (!(this.minValue.doubleValue() <= this.maxValue.doubleValue())) {
         String str = "Minimum slider bound must not exceed maximum bound";
         throw new IllegalArgumentException(str.toString());
      } else {
         double value = RangesKt.coerceIn(
            NebulaRuntime.computeDistance(minMaxValue.getMin(), this.decimalPlaces), this.minValue.doubleValue(), this.maxValue.doubleValue()
         );
         double value2 = RangesKt.coerceIn(NebulaRuntime.computeDistance(minMaxValue.getMax(), this.decimalPlaces), value, this.maxValue.doubleValue());
         return new MinMaxValue(value, value2);
      }
   }

   @Override
   public void decodeFromJson(JsonElement jsonElem) {
      Json json = NebulaRuntime.getJSON();
      json.getSerializersModule();
      this.setValue(json.decodeFromJsonElement(MinMaxValue.COMPANION.createSerializer(), jsonElem));
   }

   public final Number getMinValue() {
      return this.minValue;
   }

   @Override
   public JsonElement encodeToJson() {
      Json json = NebulaRuntime.getJSON();
      Object value = this.getValue();
      json.getSerializersModule();
      return json.encodeToJsonElement(MinMaxValue.COMPANION.createSerializer(), value);
   }

   @Override
   public void decodeFromBytes(byte[] byteVals) {
      BinaryFormat cbor = NebulaRuntime.getCBOR();
      cbor.getSerializersModule();
      this.setValue(cbor.decodeFromByteArray(MinMaxValue.COMPANION.createSerializer(), byteVals));
   }

   @Override
   public Object coerceValue(Object obj) {
      return this.clampRangeValue((MinMaxValue)obj);
   }

   public final int getDecimalPlaces() {
      return this.decimalPlaces;
   }

   public RangeSliderSetting(
      SettingCategory settingCategory, Number number, Number number2, String str, String str2, Number minValue2, Number maxValue2, int decimalPlaces2, Function0 action, Function1 callback
   ) {
      super(settingCategory, str, str2, new MinMaxValue(number.doubleValue(), number2.doubleValue()), action, callback, null);
      this.minValue = minValue2;
      this.maxValue = maxValue2;
      this.decimalPlaces = decimalPlaces2;
   }
}
