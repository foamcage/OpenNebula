package zip.nebula.client.config.setting;

import kotlin.Unit;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlinx.serialization.json.JsonElement;
import zip.nebula.client.event.ClientEvent;

public final class BannerSetting extends Setting {
   public final BannerSetting.BannerLevel level;
   public static final int STABILITY_FLAGS;
   public static int flowSentinel;

   @Override
   public byte[] encodeToBytes() {
      return null;
   }

   @Override
   public void decodeFromJson(JsonElement jsonElem) {
   }

   public static int getFlowSentinel() {
      return 42;
   }

   public Void getBannerNullValue() {
      return null;
   }

   public void ignoreUnitValue(Unit unit) {
   }

   public static void setFlowSentinelAlt(int idx) {
      flowSentinel = idx;
   }

   @Override
   public JsonElement encodeToJson() {
      this.getBannerNullValue();
      return null;
   }

   @Override
   public void decodeFromBytes(byte[] byteVals) {
   }

   @Override
   public Object coerceValue(Object obj) {
      this.ignoreUnitValue((Unit) obj);
      return Unit.INSTANCE;
   }

   public final BannerSetting.BannerLevel getLevel() {
      return this.level;
   }

   public static int getFlowSentinelAlt() {
      return flowSentinel;
   }

   public BannerSetting(SettingCategory settingCategory, String str, String str2, BannerSetting.BannerLevel level2,
         Unit unit, Function0 action, Function1 callback) {
      super(settingCategory, str, str2, unit, action, callback, null);
      this.level = level2;
   }

   static {
      if (getFlowSentinelAlt() != 0) {
         setFlowSentinelAlt(58);
      }

      STABILITY_FLAGS = 8;
   }

   public static enum BannerLevel {
      INFO,
      WARNING,
      ERROR;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
      public static ClientEvent[] flowSentinel;

      public static void setFlowSentinel(ClientEvent[] clientEvents) {
         flowSentinel = clientEvents;
      }

      public static ClientEvent[] getFlowSentinel() {
         return flowSentinel;
      }
   }
}
