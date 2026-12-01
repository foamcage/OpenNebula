package zip.nebula.client.config.setting;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlinx.serialization.BinaryFormat;
import kotlinx.serialization.internal.ArrayListSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.json.Json;
import kotlinx.serialization.json.JsonElement;
import zip.nebula.client.core.NebulaRuntime;

public final class OrderableMultiSelectSetting extends Setting {
   public final String[] optionLabels;
   public final List optionMetadata;
   public static final int STABILITY_FLAGS = 8;

   @Override
   public byte[] encodeToBytes() {
      BinaryFormat cbor = NebulaRuntime.getCBOR();
      List list = ArraysKt.toList((int[])this.getValue());
      cbor.getSerializersModule();
      return cbor.encodeToByteArray(new ArrayListSerializer(IntSerializer.INSTANCE), list);
   }

   public final String[] getOptionLabels() {
      return this.optionLabels;
   }

   public final List getOptionMetadata() {
      return this.optionMetadata;
   }

   public int[] sanitizeOrderedIndices(int[] idxs) {
      int[] idxs2 = idxs;
      Collection list = new ArrayList();
      int idx = 0;

      for (int i = idxs.length; idx < i; idx++) {
         int index = idxs2[idx];
         if ((0 <= index) && (index < this.optionLabels.length)) {
            list.add(index);
         }
      }

      return CollectionsKt.toIntArray(CollectionsKt.sorted(CollectionsKt.toSet((List)list)));
   }

   @Override
   public void decodeFromJson(JsonElement jsonElem) {
      Json json = NebulaRuntime.getJSON();
      json.getSerializersModule();
      this.setValue(CollectionsKt.toIntArray((Collection)json.decodeFromJsonElement(new ArrayListSerializer(IntSerializer.INSTANCE), jsonElem)));
   }

   @Override
   public JsonElement encodeToJson() {
      Json json = NebulaRuntime.getJSON();
      List list = ArraysKt.toList((int[])this.getValue());
      json.getSerializersModule();
      return json.encodeToJsonElement(new ArrayListSerializer(IntSerializer.INSTANCE), list);
   }

   @Override
   public void decodeFromBytes(byte[] byteVals) {
      BinaryFormat cbor = NebulaRuntime.getCBOR();
      cbor.getSerializersModule();
      this.setValue(CollectionsKt.toIntArray((Collection)cbor.decodeFromByteArray(new ArrayListSerializer(IntSerializer.INSTANCE), byteVals)));
   }

   @Override
   public Object coerceValue(Object obj) {
      return this.sanitizeOrderedIndices((int[])obj);
   }

   @Override
   public boolean isDefaultValue() {
      return Arrays.equals((int[])this.getValue(), (int[])this.getDefaultValue());
   }

   public OrderableMultiSelectSetting(SettingCategory settingCategory, int[] idxs, String str, String str2, String[] optionLabels2, List optionMetadata2, Function0 action, Function1 callback) {
      super(settingCategory, str, str2, idxs, action, callback, null);
      this.optionLabels = optionLabels2;
      this.optionMetadata = optionMetadata2;
   }
}
