package zip.nebula.client.config.setting;

import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlinx.serialization.json.JsonElement;

public final class ActionSetting extends Setting {
   public final Function0 actionCallback;

   @Override
   public byte[] encodeToBytes() {
      return null;
   }

   @Override
   public void decodeFromJson(JsonElement jsonElem) {
   }

   @Override
   public JsonElement encodeToJson() {
      this.getVoid();
      return null;
   }

   @Override
   public void decodeFromBytes(byte[] byteVals) {
   }

   @Override
   public Object coerceValue(Object obj) {
      return this.resolveActionCallback((Function0)obj);
   }

   public final Function0 getActionCallback() {
      return this.actionCallback;
   }

   public Void getVoid() {
      return null;
   }

   public ActionSetting(SettingCategory settingCategory, Function0 action, String str, String str2, Function0 actionCallback2, Function0 action2, Function1 callback) {
      super(settingCategory, str, str2, action, action2, callback, null);
      this.actionCallback = actionCallback2;
   }

   public Function0 resolveActionCallback(Function0 action) {
      return action;
   }
}
