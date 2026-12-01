package zip.nebula.client.config.setting;

import java.util.LinkedHashSet;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.reflect.KProperty;
import kotlinx.serialization.json.JsonElement;
public abstract class Setting {
   public final SettingCategory category;
   public final String name;
   public final String description;
   public final Function0 hiddenSupplier;
   public final Function1 onChangeCallback;
   public final LinkedHashSet listeners;
   public final Object defaultValue;
   public Object currentValue;
   public static final int STABILITY_FLAGS;

   public abstract byte[] encodeToBytes();

   public final void setValue(Object obj) {
      Object item = this.coerceValue(obj);
      this.onChangeCallback.invoke(item);
      this.currentValue = item;
      this.notifyChangeListeners(item);
   }

   public abstract void decodeFromJson(JsonElement jsonElem);

   public void setValueDelegate(Object obj, KProperty kProperty, Object obj2) {
      this.setValue(obj2);
   }

   public Object getValueDelegate(Object obj, KProperty kProperty) {
      return this.currentValue;
   }


   public final String getName() {
      return this.name;
   }

   public abstract JsonElement encodeToJson();

   public final SettingCategory getCategory() {
      return this.category;
   }

   public final String getDescription() {
      return this.description;
   }

   public final Object getDefaultValue() {
      return this.defaultValue;
   }

   public abstract void decodeFromBytes(byte[] byteVals);

   public abstract Object coerceValue(Object obj);

   public final void addChangeListener(Function1 callback) {
      this.listeners.add(callback);
   }


   public void resetToDefault() {
      this.setValue(this.defaultValue);
   }

   private void notifyChangeListeners(Object obj) {
      if (!this.listeners.isEmpty()) {
         Iterable iterable = CollectionsKt.toList(this.listeners);

         for (Object item : iterable) {
            Function1 callback = (Function1)item;
            callback.invoke(obj);
         }
      }
   }


   public final boolean isHidden() {
      return (Boolean)this.hiddenSupplier.invoke() || this.category.isStateFallback();
   }

   public boolean isDefaultValue() {
      return Objects.equals(this.currentValue, this.defaultValue);
   }

   public Setting(SettingCategory settingCategory, String str, String str2, Object obj, Function0 action, Function1 callback, DefaultConstructorMarker defaultMarker) {
      this(settingCategory, str, str2, obj, action, callback);
   }

   public Setting(SettingCategory category2, String name2, String description2, Object defaultValue2, Function0 hiddenSupplier2, Function1 onChangeCallback2) {
      this.category = category2;
      this.name = name2;
      this.description = description2;
      this.hiddenSupplier = hiddenSupplier2;
      this.onChangeCallback = onChangeCallback2;
      this.listeners = new LinkedHashSet();
      this.defaultValue = defaultValue2;
      this.currentValue = defaultValue2;
      this.category.getSettings().add(this);
   }

   static {

      STABILITY_FLAGS = 8;
   }

   public final Object getValue() {
      return this.currentValue;
   }

   public final void removeChangeListener(Function1 callback) {
      this.listeners.remove(callback);
   }

}
