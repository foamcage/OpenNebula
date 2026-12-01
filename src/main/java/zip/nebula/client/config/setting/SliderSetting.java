package zip.nebula.client.config.setting;

import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.RangesKt;
import kotlin.time.DurationUnit;
import kotlinx.serialization.BinaryFormat;
import kotlinx.serialization.internal.DoubleSerializer;
import kotlinx.serialization.json.Json;
import kotlinx.serialization.json.JsonElement;
import zip.nebula.client.core.NebulaRuntime;

public final class SliderSetting extends Setting {
   public final Number minValue;
   public final Number maxValue;
   public final int decimalPlaces;
   public final DurationUnit durationUnit;
   public static final int STABILITY_FLAGS;

   @Override
   public byte[] encodeToBytes() {
      BinaryFormat cbor = NebulaRuntime.getCBOR();
      Double value = ((Number)this.getValue()).doubleValue();
      cbor.getSerializersModule();
      return cbor.encodeToByteArray(DoubleSerializer.INSTANCE, value);
   }

   @Override
   public void decodeFromJson(JsonElement jsonElem) {
      Json json = NebulaRuntime.getJSON();
      json.getSerializersModule();
      this.setValue(json.decodeFromJsonElement(DoubleSerializer.INSTANCE, jsonElem));
   }

   @Override
   public JsonElement encodeToJson() {
      Json json = NebulaRuntime.getJSON();
      Double value = ((Number)this.getValue()).doubleValue();
      json.getSerializersModule();
      return json.encodeToJsonElement(DoubleSerializer.INSTANCE, value);
   }

   @Override
   public void decodeFromBytes(byte[] byteVals) {
      BinaryFormat cbor = NebulaRuntime.getCBOR();
      cbor.getSerializersModule();
      this.setValue(cbor.decodeFromByteArray(DoubleSerializer.INSTANCE, byteVals));
   }

   @Override
   public Object coerceValue(Object obj) {
      return this.clampNumericValue((Number)obj);
   }

   @Override
   public boolean isDefaultValue() {
      return ((Number)this.getValue()).doubleValue() == ((Number)this.getDefaultValue()).doubleValue();
   }

   public final Number getMaxValue() {
      return this.maxValue;
   }

   public final Number getMinValue() {
      return this.minValue;
   }

   public final int getDecimalPlaces() {
      return this.decimalPlaces;
   }

   public Number clampNumericValue(Number number) {
      return NebulaRuntime.computeDistance(RangesKt.coerceIn(number.doubleValue(), this.minValue.doubleValue(), this.maxValue.doubleValue()), this.decimalPlaces);
   }

   public final DurationUnit getDurationUnit() {
      return this.durationUnit;
   }



   public SliderSetting(
      SettingCategory settingCategory, Number number, String str, String str2, Number minValue2, Number maxValue2, int decimalPlaces2, DurationUnit durationUnit2, Function0 action, Function1 callback
   ) {
      super(settingCategory, str, str2, number, action, callback, null);
      this.minValue = minValue2;
      this.maxValue = maxValue2;
      this.decimalPlaces = decimalPlaces2;
      this.durationUnit = durationUnit2;
   }

   static {

      STABILITY_FLAGS = 8;
   }
}
