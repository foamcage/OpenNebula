package zip.nebula.client.config.setting;

import java.awt.Color;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlinx.serialization.BinaryFormat;
import kotlinx.serialization.SerializationException;
import kotlinx.serialization.internal.StringSerializer;
import kotlinx.serialization.json.Json;
import kotlinx.serialization.json.JsonElement;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.util.render.ColorUtil;

public final class ColorSetting extends Setting {
   public static final int STABILITY_FLAGS = 8;

   @Override
   public byte[] encodeToBytes() {
      BinaryFormat cbor = NebulaRuntime.getCBOR();
      String str = ColorUtil.toHexArgb((Color)this.getValue());
      cbor.getSerializersModule();
      return cbor.encodeToByteArray(StringSerializer.INSTANCE, str);
   }

   @Override
   public void decodeFromJson(JsonElement jsonElem) {
      Json json = NebulaRuntime.getJSON();
      json.getSerializersModule();
      Color color = ColorUtil.parseHexColor((String)json.decodeFromJsonElement(StringSerializer.INSTANCE, jsonElem));
      if (color == null) {
         throw new SerializationException("Failed to decode color " + jsonElem);
      } else {
         this.setValue(color);
      }
   }

   @Override
   public JsonElement encodeToJson() {
      Json json = NebulaRuntime.getJSON();
      String str = ColorUtil.toHexArgb((Color)this.getValue());
      json.getSerializersModule();
      return json.encodeToJsonElement(StringSerializer.INSTANCE, str);
   }

   @Override
   public void decodeFromBytes(byte[] byteVals) {
      BinaryFormat cbor = NebulaRuntime.getCBOR();
      cbor.getSerializersModule();
      Color color = ColorUtil.parseHexColor((String)cbor.decodeFromByteArray(StringSerializer.INSTANCE, byteVals));
      if (color == null) {
         throw new SerializationException("Failed to decode color from CBOR");
      } else {
         this.setValue(color);
      }
   }

   @Override
   public Object coerceValue(Object obj) {
      return this.resolveAccentColor((Color)obj);
   }

   public ColorSetting(SettingCategory settingCategory, Color color, String str, String str2, Function0 action, Function1 callback) {
      super(settingCategory, str, str2, color, action, callback, null);
   }

   public Color resolveAccentColor(Color color) {
      return color;
   }
}
