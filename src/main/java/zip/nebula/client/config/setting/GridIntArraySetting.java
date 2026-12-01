package zip.nebula.client.config.setting;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.RangesKt;
import kotlinx.serialization.BinaryFormat;
import kotlinx.serialization.internal.ArrayListSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.json.Json;
import kotlinx.serialization.json.JsonElement;
import zip.nebula.client.core.NebulaRuntime;

public final class GridIntArraySetting extends Setting {
   public final String[] cellLabels;
   public final int columns;
   public final int rows;
   public final Set disabledCells;
   public final int maxCellState;

   @Override
   public byte[] encodeToBytes() {
      BinaryFormat cbor = NebulaRuntime.getCBOR();
      List list = ArraysKt.toList((int[])this.getValue());
      cbor.getSerializersModule();
      return cbor.encodeToByteArray(new ArrayListSerializer(IntSerializer.INSTANCE), list);
   }

   public final Set getDisabledCells() {
      return this.disabledCells;
   }

   public final void cycleCellState(int idx) {
      int[] value = (int[])this.getValue();
      int[] idxs = Arrays.copyOf(value, value.length);
      idxs[idx] = (idxs[idx] + 1) % (this.maxCellState + 1);
      this.setValue(idxs);
   }

   public int[] sanitizeValue(int[] idxs) {
      int idx = 0;
      int length = this.cellLabels.length;

      int[] idxs2;
      for (idxs2 = new int[length]; idx < length; idx++) {
         Integer orNull = ArraysKt.getOrNull(idxs, idx);
         idxs2[idx] = orNull != null ? RangesKt.coerceIn((int)(orNull), (int)(0), (int)(this.maxCellState)) : 0;
      }

      return idxs2;
   }

   @Override
   public void decodeFromJson(JsonElement jsonElem) {
      Json json = NebulaRuntime.getJSON();
      json.getSerializersModule();
      this.setValue(CollectionsKt.toIntArray((Collection)json.decodeFromJsonElement(new ArrayListSerializer(IntSerializer.INSTANCE), jsonElem)));
   }

   public final String[] getCellLabels() {
      return this.cellLabels;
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
      return this.sanitizeValue((int[])obj);
   }

   @Override
   public boolean isDefaultValue() {
      return Arrays.equals((int[])this.getValue(), (int[])this.getDefaultValue());
   }

   public final int getColumns() {
      return this.columns;
   }

   public GridIntArraySetting(
      SettingCategory settingCategory, int[] idxs, String str, String str2, String[] cellLabels2, int columns2, int rows2, Set disabledCells2, int maxCellState2, Function0 action, Function1 callback
   ) {
      super(settingCategory, str, str2, idxs, action, callback, null);
      this.cellLabels = cellLabels2;
      this.columns = columns2;
      this.rows = rows2;
      this.disabledCells = disabledCells2;
      this.maxCellState = maxCellState2;
   }

   public final int getRows() {
      return this.rows;
   }
}
