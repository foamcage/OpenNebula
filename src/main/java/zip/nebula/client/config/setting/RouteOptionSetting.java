package zip.nebula.client.config.setting;

import java.util.Collection;
import java.util.Iterator;
import java.util.Objects;
import kotlin.Unit;
import kotlin.jvm.JvmClassMappingKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.reflect.KClass;
import kotlinx.serialization.BinaryFormat;
import kotlinx.serialization.internal.StringSerializer;
import kotlinx.serialization.json.Json;
import kotlinx.serialization.json.JsonElement;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.routes.engine.MultiRoute;
import zip.nebula.client.feature.routes.RouteRegistry;
public final class RouteOptionSetting extends Setting {
   public final KClass valueType;
   public final KClass routeType;
   public final boolean allowBuiltInFallback;
   public String selectedOptionName;
   public final Function0 defaultNameSupplier;

   @Override
   public byte[] encodeToBytes() {
      BinaryFormat binaryFormat;
      String str;
      label14: {
         binaryFormat = NebulaRuntime.getCBOR();
         NamedSettingOption value = (NamedSettingOption)this.getValue();
         if (value != null) {
            str = value.getDisplayName();
            if (str != null) {
               break label14;
            }
         }

         str = this.selectedOptionName;
      }

      String text = str;
      binaryFormat.getSerializersModule();
      return binaryFormat.encodeToByteArray(StringSerializer.INSTANCE, text);
   }

   private void refreshResolvedOption() {
      String selectedOptionName2 = this.selectedOptionName;
      NamedSettingOption namedSettingOption = this.resolveOptionByName(selectedOptionName2);
      if (!Objects.equals(this.getValue(), namedSettingOption)) {
         this.setValue(namedSettingOption);
         this.selectedOptionName = selectedOptionName2;
      }
   }

   public static final void invokeRefreshOption(RouteOptionSetting routeOptionSetting) {
      routeOptionSetting.refreshResolvedOption();
   }

   private NamedSettingOption resolveOptionByName(String str) {
      NamedSettingOption namedSettingOption;
      label29: {
         NamedSettingOption text = RouteRegistry.INSTANCE.getText(str);
         if (text != null) {
            NamedSettingOption namedSettingOption2 = this.isCompatibleOption(text) ? text : null;
            if (namedSettingOption2 != null) {
               Class javaClass = JvmClassMappingKt.getJavaClass(this.valueType);
               namedSettingOption = javaClass.isInstance(namedSettingOption2) ? namedSettingOption2 : null;
               break label29;
            }
         }

         namedSettingOption = null;
      }

      NamedSettingOption namedSettingOption3 = namedSettingOption;
      return namedSettingOption3 instanceof NamedSettingOption ? namedSettingOption3 : null;
   }

   public final void selectOptionByName(String selectedOptionName2) {
      this.selectedOptionName = selectedOptionName2;
      this.setValue(this.resolveOptionByName(selectedOptionName2));
      this.selectedOptionName = selectedOptionName2;
   }

   @Override
   public void decodeFromJson(JsonElement jsonElem) {
      Json json = NebulaRuntime.getJSON();
      json.getSerializersModule();
      this.selectOptionByName((String)json.decodeFromJsonElement(StringSerializer.INSTANCE, jsonElem));
   }

   public final boolean isCompatibleOption(NamedSettingOption namedSettingOption) {
      if (!JvmClassMappingKt.getJavaClass(this.routeType).isInstance(namedSettingOption)) {
         if (this.allowBuiltInFallback && namedSettingOption instanceof MultiRoute && !((MultiRoute)namedSettingOption).getRoutes().isEmpty()) {
            Iterable routes = ((MultiRoute)namedSettingOption).getRoutes();
            Class javaClass = JvmClassMappingKt.getJavaClass(this.routeType);
            boolean flag;
            if (routes instanceof Collection && ((Collection)routes).isEmpty()) {
               flag = true;
            } else {
               Iterator it = routes.iterator();

               flag = true;
               while (it.hasNext()) {

                  Object obj = it.next();
                  if (!javaClass.isInstance(obj)) {
                     flag = false;
                     break;
                  }
               }
            }

            if (flag) {
               return true;
            }
         }

         return false;
      } else {
         return true;
      }
   }

   public NamedSettingOption coerceOptionValue(NamedSettingOption namedSettingOption) {
      NamedSettingOption namedSettingOption2;
      if (namedSettingOption != null) {
         namedSettingOption2 = JvmClassMappingKt.getJavaClass(this.valueType).isInstance(namedSettingOption) && this.isCompatibleOption(namedSettingOption) ? namedSettingOption : null;
      } else {
         namedSettingOption2 = null;
      }

      NamedSettingOption namedSettingOption3 = namedSettingOption2;
      String str = namedSettingOption3 != null ? namedSettingOption3.getDisplayName() : null;
      if (str == null) {
         str = "";
      }

      this.selectedOptionName = str;
      return namedSettingOption3;
   }

   @Override
   public JsonElement encodeToJson() {
      Json json;
      String str;
      label14: {
         json = NebulaRuntime.getJSON();
         NamedSettingOption value = (NamedSettingOption)this.getValue();
         if (value != null) {
            str = value.getDisplayName();
            if (str != null) {
               break label14;
            }
         }

         str = this.selectedOptionName;
      }

      String text = str;
      json.getSerializersModule();
      return json.encodeToJsonElement(StringSerializer.INSTANCE, text);
   }

   @Override
   public void decodeFromBytes(byte[] byteVals) {
      BinaryFormat cbor = NebulaRuntime.getCBOR();
      cbor.getSerializersModule();
      this.selectOptionByName((String)cbor.decodeFromByteArray(StringSerializer.INSTANCE, byteVals));
   }

   @Override
   public Object coerceValue(Object obj) {
      return this.coerceOptionValue((NamedSettingOption)obj);
   }

   @Override
   public boolean isDefaultValue() {
      String selectedOptionName2 = this.selectedOptionName;
      NamedSettingOption defaultValue2 = (NamedSettingOption)this.getDefaultValue();
      String str = defaultValue2 != null ? defaultValue2.getDisplayName() : null;
      if (str == null) {
         str = "";
      }

      return Objects.equals(selectedOptionName2, str);
   }

   public RouteOptionSetting(
      SettingCategory settingCategory, NamedSettingOption namedSettingOption, String str, String str2, KClass valueType2, KClass routeType2, boolean allowBuiltInFallback2, Function0 action, Function1 callback
   ) {
      super(settingCategory, str, str2, namedSettingOption, action, callback, null);
      this.valueType = valueType2;
      this.routeType = routeType2;
      this.allowBuiltInFallback = allowBuiltInFallback2;
      String text = namedSettingOption != null ? namedSettingOption.getDisplayName() : null;
      if (text == null) {
         text = "";
      }

      this.selectedOptionName = text;
      this.defaultNameSupplier = ((kotlin.jvm.functions.Function0) () -> { RouteOptionSetting.invokeRefreshOption((RouteOptionSetting)(this)); return kotlin.Unit.INSTANCE; });
      RouteRegistry.INSTANCE.registerActionCallback(this.defaultNameSupplier);
   }

   public RouteOptionSetting(
      SettingCategory settingCategory,
      NamedSettingOption namedSettingOption2,
      String str,
      String str2,
      KClass kClass,
      KClass kClass2,
      boolean flag,
      Function0 action,
      Function1 callback,
      int idx,
      DefaultConstructorMarker defaultMarker
   ) {
      if ((idx & 8) != 0) {
         str2 = null;
      }

      if ((idx & 32) != 0) {
         kClass2 = kClass;
      }

      if ((idx & 64) != 0) {
         flag = false;
      }

      if ((idx & 128) != 0) {
         action = ((kotlin.jvm.functions.Function0) RouteOptionSetting::defaultOptionNotHidden);
      }

      if ((idx & 256) != 0) {
         callback = ((kotlin.jvm.functions.Function1) namedSettingOption -> RouteOptionSetting.defaultOptionNoOp((NamedSettingOption) namedSettingOption));
      }

      this(settingCategory, namedSettingOption2, str, str2, kClass, kClass2, flag, action, callback);
   }

   public static final Unit defaultOptionNoOp(NamedSettingOption namedSettingOption) {
      return Unit.INSTANCE;
   }

   public static final boolean defaultOptionNotHidden() {
      return false;
   }

   public final boolean isSelectedOptionValid() {
      return this.selectedOptionName.length() == 0 || this.resolveOptionByName(this.selectedOptionName) != null;
   }

   public final String getSelectedOptionName() {
      return this.selectedOptionName;
   }


   public RouteOptionSetting(SettingCategory settingCategory, NamedSettingOption namedSettingOption, String str, String str2, kotlin.reflect.KClass kClass, kotlin.jvm.functions.Function0 action, kotlin.jvm.functions.Function1 callback) {
      this(settingCategory, namedSettingOption, str, str2, kClass, (kotlin.reflect.KClass) null, false, action, callback, 96, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
