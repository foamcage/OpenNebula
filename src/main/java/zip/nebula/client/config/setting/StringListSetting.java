package zip.nebula.client.config.setting;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.text.StringsKt;
import kotlinx.serialization.BinaryFormat;
import kotlinx.serialization.internal.ArrayListSerializer;
import kotlinx.serialization.internal.StringSerializer;
import kotlinx.serialization.json.Json;
import kotlinx.serialization.json.JsonElement;
import kotlinx.serialization.json.JsonPrimitive;
import zip.nebula.client.core.NebulaRuntime;

public final class StringListSetting extends Setting {
   public final int count;
   public final int primaryCount;

   @Override
   public byte[] encodeToBytes() {
      BinaryFormat cbor = NebulaRuntime.getCBOR();
      Object value = this.getValue();
      cbor.getSerializersModule();
      return cbor.encodeToByteArray(new ArrayListSerializer(StringSerializer.INSTANCE), value);
   }

   @Override
   public void decodeFromJson(JsonElement jsonElem) {
      StringListSetting stringListSetting = this;
      List list;
      if (jsonElem instanceof JsonPrimitive && ((JsonPrimitive)jsonElem).isString()) {
         Iterable iterable = CollectionsKt.listOf(((JsonPrimitive)jsonElem).getContent());
         Collection list2 = new ArrayList();

         for (Object item : iterable) {
            String str = (String)item;
            if (!StringsKt.isBlank(str)) {
               list2.add(item);
            }
         }

         list = (List)list2;
         stringListSetting = this;
      } else {
         Json json = NebulaRuntime.getJSON();
         json.getSerializersModule();
         list = (List)json.decodeFromJsonElement(new ArrayListSerializer(StringSerializer.INSTANCE), jsonElem);
      }

      stringListSetting.setValue(list);
   }

   public final int getPrimaryCount() {
      return this.primaryCount;
   }

   public final int getCount() {
      return this.count;
   }

   public List resolveItems(List list) {
      List list2 = list;
      if (list.size() > this.count) {
         list2 = CollectionsKt.take(list, this.count);
      }

      Iterable iterable = list2;
      Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item : iterable) {
         String str = (String)item;
         list3.add(str.length() > this.primaryCount ? StringsKt.take(str, this.primaryCount) : str);
      }

      return (List)list3;
   }

   @Override
   public JsonElement encodeToJson() {
      Json json = NebulaRuntime.getJSON();
      Object value = this.getValue();
      json.getSerializersModule();
      return json.encodeToJsonElement(new ArrayListSerializer(StringSerializer.INSTANCE), value);
   }

   @Override
   public void decodeFromBytes(byte[] byteVals) {
      BinaryFormat cbor = NebulaRuntime.getCBOR();
      cbor.getSerializersModule();
      this.setValue(cbor.decodeFromByteArray(new ArrayListSerializer(StringSerializer.INSTANCE), byteVals));
   }

   @Override
   public Object coerceValue(Object obj) {
      return this.resolveItems((List)obj);
   }

   public StringListSetting(SettingCategory settingCategory, List list, String str, String str2, int count2, int primaryCount2, Function0 action, Function1 callback) {
      super(settingCategory, str, str2, list, action, callback, null);
      this.count = count2;
      this.primaryCount = primaryCount2;
   }
}
