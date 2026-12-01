package zip.nebula.client.feature;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.reflect.KClass;
import kotlin.time.DurationUnit;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.config.setting.ActionSetting;
import zip.nebula.client.config.setting.BannerSetting;
import zip.nebula.client.config.setting.ColorSetting;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.ItemFilterSetting;
import zip.nebula.client.config.setting.Keybind;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.MinMaxValue;
import zip.nebula.client.config.setting.MultiSelectSetting;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.config.setting.OrderableMultiSelectSetting;
import zip.nebula.client.config.setting.RangeSliderSetting;
import zip.nebula.client.config.setting.RouteOptionSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.StringListSetting;
import zip.nebula.client.config.setting.TextSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.restoration.OfflineFeatureAvailability;

public interface FeatureBase {
   static boolean defaultSliderNotHidden() {
      return false;
   }

   static Unit defaultTextNoOp(String str) {
      return Unit.INSTANCE;
   }

   static SliderSetting numberSettingWithDefaults(
      FeatureBase featureBase,
      Number number2,
      String str,
      String str2,
      Number number3,
      Number number4,
      int idx,
      DurationUnit durationUnit,
      Function0 action,
      Function1 callback,
      int index,
      Object obj
   ) {
      if (obj != null) {
         throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: numberSetting");
      } else {
         if ((index & 4) != 0) {
            str2 = null;
         }

         if ((index & 8) != 0) {
            number3 = 0;
         }

         if ((index & 16) != 0) {
            number4 = 100;
         }

         if ((index & 32) != 0) {
            idx = 0;
         }

         if ((index & 64) != 0) {
            durationUnit = null;
         }

         if ((index & 128) != 0) {
            action = ((kotlin.jvm.functions.Function0) FeatureBase::defaultStringListNotHidden);
         }

         if ((index & 256) != 0) {
            callback = ((kotlin.jvm.functions.Function1) number -> FeatureBase.defaultSliderNoOp((java.lang.Number) number));
         }

         return featureBase.sliderSetting(number2, str, str2, number3, number4, idx, durationUnit, action, callback);
      }
   }

   default RangeSliderSetting rangeSliderSetting(Number number, Number number2, String str, String str2, Number number3, Number number4, int idx, Function0 action, Function1 callback) {
      return this.getSettingCategory().createNumberAlt(number, number2, str, str2, number3, number4, idx, ((kotlin.jvm.functions.Function0) () -> FeatureBase.isMultiSelectHidden(this, action)), callback);
   }

   default ItemFilterSetting hudPositionSetting(ForgeSetup forgeSetup, String str, String str2, Function0 action, Function1 callback) {
      return this.getSettingCategory().createTarget(forgeSetup, str, str2, ((kotlin.jvm.functions.Function0) () -> FeatureBase.isStringListHidden(this, action)), callback);
   }

   static boolean defaultToggleNotHidden() {
      return false;
   }

   default BannerSetting buttonSetting(String str, String str2, BannerSetting.BannerLevel bannerLevel, Unit unit, Function0 action, Function1 callback) {
      return this.getSettingCategory().createTextAlt(str, str2, bannerLevel, unit, ((kotlin.jvm.functions.Function0) () -> FeatureBase.isBannerHidden(this, action)), callback);
   }

   default ColorSetting colorSetting(Color color, String str, String str2, Function0 action, Function1 callback) {
      return this.getSettingCategory().createFailedToDecodeColor(color, str, str2, ((kotlin.jvm.functions.Function0) () -> FeatureBase.isTextHidden(this, action)), callback);
   }

   static boolean defaultSelectorNotHidden() {
      return false;
   }

   static KeybindSetting keybindSettingWithDefaults(
      FeatureBase featureBase, Key key, String str, String str2, Function1 callback, Function0 action, Function1 callback2, int idx, Object obj
   ) {
      if (obj != null) {
         throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: keybindSetting");
      } else {
         if ((idx & 4) != 0) {
            str2 = null;
         }

         if ((idx & 8) != 0) {
            callback = null;
         }

         if ((idx & 16) != 0) {
            action = ((kotlin.jvm.functions.Function0) FeatureBase::defaultEnumNotHidden);
         }

         if ((idx & 32) != 0) {
            callback2 = ((kotlin.jvm.functions.Function1) keybind -> FeatureBase.defaultKeybindNoOp((Keybind) keybind));
         }

         return featureBase.keybindSetting(key, str, str2, callback, action, callback2);
      }
   }

   static boolean isSliderHidden(FeatureBase featureBase, Function0 action) {
      return featureBase.hasRequiredRole() || (Boolean)action.invoke();
   }

   static Unit defaultHudPosNoOp(ForgeSetup forgeSetup) {
      return Unit.INSTANCE;
   }

   static boolean isRangeSliderHidden(FeatureBase featureBase, Function0 action) {
      return featureBase.hasRequiredRole() || (Boolean)action.invoke();
   }

   default MultiSelectSetting multiSelectSetting(int[] idxs, String str, String str2, String[] strs, List list, Function0 action, Function1 callback) {
      return this.getSettingCategory().createInt(idxs, str, str2, strs, list, ((kotlin.jvm.functions.Function0) () -> FeatureBase.isToggleHidden(this, action)), callback);
   }

   static Unit defaultColorNoOp(Color color) {
      return Unit.INSTANCE;
   }

   static Unit defaultRangeSliderNoOp(MinMaxValue minMaxValue) {
      return Unit.INSTANCE;
   }

   SettingCategory getSettingCategory();

   private boolean lacksRequiredRoleLocal() {
      return !NebulaClient.INSTANCE.hasRole(this.getRequiredRole());
   }

   static boolean isToggleHidden(FeatureBase featureBase, Function0 action) {
      return featureBase.hasRequiredRole() || (Boolean)action.invoke();
   }

   static Unit defaultSliderNoOp(Number number) {
      return Unit.INSTANCE;
   }

   static boolean isSelectorHidden(FeatureBase featureBase, Function0 action) {
      return featureBase.hasRequiredRole() || (Boolean)action.invoke();
   }

   static boolean defaultColorNotHidden() {
      return false;
   }

   static boolean isColorHidden(FeatureBase featureBase, Function0 action) {
      return featureBase.hasRequiredRole() || (Boolean)action.invoke();
   }

   static Unit defaultStringListNoOp(List list) {
      return Unit.INSTANCE;
   }

   default KeybindSetting keybindSetting(Key key, String str, String str2, Function1 callback, Function0 action, Function1 callback2) {
      return this.getSettingCategory().createKey(key, str, str2, callback, ((kotlin.jvm.functions.Function0) () -> FeatureBase.isKeybindHidden(this, action)), callback2);
   }

   default OrderableMultiSelectSetting orderableMultiSelectSetting(int[] idxs, String str, String str2, String[] strs, List list, Function0 action, Function1 callback) {
      return this.getSettingCategory().createIntPrimary(idxs, str, str2, strs, list, ((kotlin.jvm.functions.Function0) () -> FeatureBase.isOrderableHidden(this, action)), callback);
   }

   static boolean isStringListHidden(FeatureBase featureBase, Function0 action) {
      return featureBase.hasRequiredRole() || (Boolean)action.invoke();
   }

   static Unit defaultMultiSelectNoOp(int[] idxs) {
      return Unit.INSTANCE;
   }

   static boolean isMultiSelectHidden(FeatureBase featureBase, Function0 action) {
      return featureBase.hasRequiredRole() || (Boolean)action.invoke();
   }

   static boolean defaultTextNotHidden() {
      return false;
   }

   default StringListSetting stringListSetting(List list, String str, String str2, int idx, int index, Function0 action, Function1 callback) {
      return this.getSettingCategory().createItems(list, str, str2, idx, index, ((kotlin.jvm.functions.Function0) () -> FeatureBase.isSliderHidden(this, action)), callback);
   }

   static DropdownSetting selectorSettingWithDefaults(FeatureBase featureBase, int idx, String str, String str2, String[] strs, Function0 action, Function1 callback, int index, Object obj) {
      if (obj != null) {
         throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: selectorSetting");
      } else {
         if ((index & 4) != 0) {
            str2 = null;
         }

         if ((index & 16) != 0) {
            action = ((kotlin.jvm.functions.Function0) FeatureBase::defaultHudPosNotHidden);
         }

         if ((index & 32) != 0) {
            callback = ((kotlin.jvm.functions.Function1) number -> FeatureBase.defaultSelectorNoOp(((java.lang.Number) number).intValue()));
         }

         return featureBase.selectorSetting(idx, str, str2, strs, action, callback);
      }
   }

   static RouteOptionSetting routeSettingWithDefaults(
      FeatureBase featureBase, NamedSettingOption namedSettingOption2, String str, String str2, KClass kClass, Function0 action, Function1 callback, int idx, Object obj
   ) {
      if (obj != null) {
         throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: routeSetting");
      } else {
         if ((idx & 1) != 0) {
            namedSettingOption2 = null;
         }

         if ((idx & 4) != 0) {
            str2 = null;
         }

         if ((idx & 16) != 0) {
            action = ((kotlin.jvm.functions.Function0) FeatureBase::defaultColorNotHidden);
         }

         if ((idx & 32) != 0) {
            callback = ((kotlin.jvm.functions.Function1) namedSettingOption -> FeatureBase.defaultEnumNoOp((NamedSettingOption) namedSettingOption));
         }

         return featureBase.enumSetting(namedSettingOption2, str, str2, kClass, action, callback);
      }
   }

   static boolean defaultKeybindNotHidden() {
      return false;
   }

   default Role getRequiredRole() {
      return Role.Premium;
   }

   default RouteOptionSetting enumSetting(NamedSettingOption namedSettingOption, String str, String str2, KClass kClass, Function0 action, Function1 callback) {
      return this.getSettingCategory().createRouteSetting(namedSettingOption, str, str2, kClass, ((kotlin.jvm.functions.Function0) () -> FeatureBase.isRangeSliderHidden(this, action)), callback);
   }

   static boolean isKeybindHidden(FeatureBase featureBase, Function0 action) {
      return featureBase.hasRequiredRole() || (Boolean)action.invoke();
   }

   static boolean defaultEnumNotHidden() {
      return false;
   }

   static boolean isEnumHidden(FeatureBase featureBase, Function0 action) {
      return featureBase.hasRequiredRole() || (Boolean)action.invoke();
   }

   static Unit defaultEnumNoOp(NamedSettingOption namedSettingOption) {
      return Unit.INSTANCE;
   }

   default TextSetting textSetting(String str, String str2, String str3, int idx, Function0 action, Function1 callback) {
      return this.getSettingCategory().createText(str, str2, str3, idx, ((kotlin.jvm.functions.Function0) () -> FeatureBase.isSelectorHidden(this, action)), callback);
   }

   static RangeSliderSetting minMaxSettingWithDefaults(
      FeatureBase featureBase,
      Number number,
      Number number2,
      String str,
      String str2,
      Number number3,
      Number number4,
      int idx,
      Function0 action,
      Function1 callback,
      int index,
      Object obj
   ) {
      if (obj != null) {
         throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: minMaxSetting");
      } else {
         if ((index & 8) != 0) {
            str2 = null;
         }

         if ((index & 16) != 0) {
            number3 = 0;
         }

         if ((index & 32) != 0) {
            number4 = 100;
         }

         if ((index & 64) != 0) {
            idx = 0;
         }

         if ((index & 128) != 0) {
            action = ((kotlin.jvm.functions.Function0) FeatureBase::defaultSliderNotHidden);
         }

         if ((index & 256) != 0) {
            callback = ((kotlin.jvm.functions.Function1) minMaxValue -> FeatureBase.defaultRangeSliderNoOp((MinMaxValue) minMaxValue));
         }

         return featureBase.rangeSliderSetting(number, number2, str, str2, number3, number4, idx, action, callback);
      }
   }

   default DropdownSetting selectorSetting(int idx, String str, String str2, String[] strs, Function0 action, Function1 callback) {
      return this.getSettingCategory().createNone(idx, str, str2, strs, ((kotlin.jvm.functions.Function0) () -> FeatureBase.isColorHidden(this, action)), callback);
   }

   static boolean defaultOrderableNotHidden() {
      return false;
   }

   static boolean defaultHudPosNotHidden() {
      return false;
   }

   static boolean isOrderableHidden(FeatureBase featureBase, Function0 action) {
      return featureBase.hasRequiredRole() || (Boolean)action.invoke();
   }

   static Unit defaultSelectorNoOp(int idx) {
      return Unit.INSTANCE;
   }

   static boolean defaultStringListNotHidden() {
      return false;
   }

   static boolean defaultActionNotHidden() {
      return false;
   }

   static Unit defaultOrderableNoOp(int[] idxs) {
      return Unit.INSTANCE;
   }

   static StringListSetting listSettingWithDefaults(
      FeatureBase featureBase, List list2, String str, String str2, int idx, int index, Function0 action, Function1 callback, int offset, Object obj
   ) {
      if (obj != null) {
         throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: listSetting");
      } else {
         if ((offset & 4) != 0) {
            str2 = null;
         }

         if ((offset & 8) != 0) {
            idx = 64;
         }

         if ((offset & 16) != 0) {
            index = 128;
         }

         if ((offset & 32) != 0) {
            action = ((kotlin.jvm.functions.Function0) FeatureBase::defaultSelectorNotHidden);
         }

         if ((offset & 64) != 0) {
            callback = ((kotlin.jvm.functions.Function1) list -> FeatureBase.defaultStringListNoOp((java.util.List) list));
         }

         return featureBase.stringListSetting(list2, str, str2, idx, index, action, callback);
      }
   }

   static ItemFilterSetting forgeSetupSettingWithDefaults(
      FeatureBase featureBase, ForgeSetup forgeSetup2, String str, String str2, Function0 action, Function1 callback, int idx, Object obj
   ) {
      if (obj != null) {
         throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: forgeSetupSetting");
      } else {
         if ((idx & 4) != 0) {
            str2 = null;
         }

         if ((idx & 8) != 0) {
            action = ((kotlin.jvm.functions.Function0) FeatureBase::defaultBannerNotHidden);
         }

         if ((idx & 16) != 0) {
            callback = ((kotlin.jvm.functions.Function1) forgeSetup -> FeatureBase.defaultHudPosNoOp((ForgeSetup) forgeSetup));
         }

         return featureBase.hudPositionSetting(forgeSetup2, str, str2, action, callback);
      }
   }

   static boolean defaultBannerNotHidden() {
      return false;
   }

   static MultiSelectSetting prioritySettingWithDefaults(
      FeatureBase featureBase, int[] idxs, String str, String str2, String[] strs, List list, Function0 action, Function1 callback, int idx, Object obj
   ) {
      if (obj != null) {
         throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: prioritySetting");
      } else {
         if ((idx & 4) != 0) {
            str2 = null;
         }

         if ((idx & 16) != 0) {
            list = CollectionsKt.emptyList();
         }

         if ((idx & 32) != 0) {
            action = ((kotlin.jvm.functions.Function0) FeatureBase::defaultKeybindNotHidden);
         }

         if ((idx & 64) != 0) {
            callback = ((kotlin.jvm.functions.Function1) arg -> FeatureBase.defaultOrderableNoOp(((int[]) arg)));
         }

         return featureBase.multiSelectSetting(idxs, str, str2, strs, list, action, callback);
      }
   }

   static Unit defaultKeybindNoOp(Keybind keybind) {
      return Unit.INSTANCE;
   }

   static boolean isTextHidden(FeatureBase featureBase, Function0 action) {
      return featureBase.hasRequiredRole() || (Boolean)action.invoke();
   }

   static ColorSetting colorSettingWithDefaults(FeatureBase featureBase, Color color2, String str, String str2, Function0 action, Function1 callback, int idx, Object obj) {
      if (obj != null) {
         throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: colorSetting");
      } else {
         if ((idx & 4) != 0) {
            str2 = null;
         }

         if ((idx & 8) != 0) {
            action = ((kotlin.jvm.functions.Function0) FeatureBase::defaultToggleNotHidden);
         }

         if ((idx & 16) != 0) {
            callback = ((kotlin.jvm.functions.Function1) color -> FeatureBase.defaultColorNoOp((java.awt.Color) color));
         }

         return featureBase.colorSetting(color2, str, str2, action, callback);
      }
   }

   default ToggleSetting toggleSetting(boolean flag, String str, String str2, Function0 action, Function1 callback) {
      return this.getSettingCategory().createEnabled(flag, str, str2, ((kotlin.jvm.functions.Function0) () -> FeatureBase.isEnumHidden(this, action)), callback);
   }

   static boolean isHudPosHidden(FeatureBase featureBase, Function0 action) {
      return featureBase.hasRequiredRole() || (Boolean)action.invoke();
   }

   static String defaultActionLabel() {
      return "Execute";
   }

   static boolean defaultRangeNotHidden() {
      return false;
   }

   static Unit defaultToggleNoOp(boolean flag) {
      return Unit.INSTANCE;
   }

   static TextSetting textSettingWithDefaults(
      FeatureBase featureBase, String str2, String str3, String str4, int idx, Function0 action, Function1 callback, int index, Object obj
   ) {
      if (obj != null) {
         throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: textSetting");
      } else {
         if ((index & 4) != 0) {
            str4 = null;
         }

         if ((index & 8) != 0) {
            idx = 128;
         }

         if ((index & 16) != 0) {
            action = ((kotlin.jvm.functions.Function0) FeatureBase::defaultActionNotHidden);
         }

         if ((index & 32) != 0) {
            callback = ((kotlin.jvm.functions.Function1) str -> FeatureBase.defaultTextNoOp((java.lang.String) str));
         }

         return featureBase.textSetting(str2, str3, str4, idx, action, callback);
      }
   }

   static OrderableMultiSelectSetting multiSelectorSettingWithDefaults(
      FeatureBase featureBase, int[] idxs, String str, String str2, String[] strs, List list, Function0 action, Function1 callback, int idx, Object obj
   ) {
      if (obj != null) {
         throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: multiSelectorSetting");
      } else {
         if ((idx & 4) != 0) {
            str2 = null;
         }

         if ((idx & 16) != 0) {
            list = CollectionsKt.emptyList();
         }

         if ((idx & 32) != 0) {
            action = ((kotlin.jvm.functions.Function0) FeatureBase::defaultTextNotHidden);
         }

         if ((idx & 64) != 0) {
            callback = ((kotlin.jvm.functions.Function1) arg -> FeatureBase.defaultMultiSelectNoOp(((int[]) arg)));
         }

         return featureBase.orderableMultiSelectSetting(idxs, str, str2, strs, list, action, callback);
      }
   }

   default SliderSetting sliderSetting(
      Number number, String str, String str2, Number number2, Number number3, int idx, DurationUnit durationUnit, Function0 action, Function1 callback
   ) {
      return this.getSettingCategory().createNumber(number, str, str2, number2, number3, idx, durationUnit, ((kotlin.jvm.functions.Function0) () -> FeatureBase.isActionHidden(this, action)), callback);
   }

   static boolean isActionHidden(FeatureBase featureBase, Function0 action) {
      return featureBase.hasRequiredRole() || (Boolean)action.invoke();
   }

   static Unit defaultActionNoOp(Function0 action) {
      return Unit.INSTANCE;
   }

   static boolean isBannerHidden(FeatureBase featureBase, Function0 action) {
      return featureBase.hasRequiredRole() || (Boolean)action.invoke();
   }

   static boolean defaultMultiSelectNotHidden() {
      return false;
   }

   static Unit defaultBannerNoOp(Unit unit) {
      return Unit.INSTANCE;
   }

   static BannerSetting decoratorSettingWithDefaults(
      FeatureBase featureBase, String str, String str2, BannerSetting.BannerLevel bannerLevel, Unit unit2, Function0 action, Function1 callback, int idx, Object obj
   ) {
      if (obj != null) {
         throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: decoratorSetting");
      } else {
         if ((idx & 2) != 0) {
            str2 = null;
         }

         if ((idx & 4) != 0) {
            bannerLevel = BannerSetting.BannerLevel.INFO;
         }

         if ((idx & 8) != 0) {
            unit2 = Unit.INSTANCE;
         }

         if ((idx & 16) != 0) {
            action = ((kotlin.jvm.functions.Function0) FeatureBase::defaultMultiSelectNotHidden);
         }

         if ((idx & 32) != 0) {
            callback = ((kotlin.jvm.functions.Function1) unit -> FeatureBase.defaultBannerNoOp((kotlin.Unit) unit));
         }

         return featureBase.buttonSetting(str, str2, bannerLevel, unit2, action, callback);
      }
   }

   static ToggleSetting booleanSettingWithDefaults(FeatureBase featureBase, boolean flag, String str, String str2, Function0 action, Function1 callback, int idx, Object obj) {
      if (obj != null) {
         throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: booleanSetting");
      } else {
         if ((idx & 4) != 0) {
            str2 = null;
         }

         if ((idx & 8) != 0) {
            action = ((kotlin.jvm.functions.Function0) FeatureBase::defaultOrderableNotHidden);
         }

         if ((idx & 16) != 0) {
            callback = ((kotlin.jvm.functions.Function1) boolVal -> FeatureBase.defaultToggleNoOp(((java.lang.Boolean) boolVal).booleanValue()));
         }

         return featureBase.toggleSetting(flag, str, str2, action, callback);
      }
   }

   static ActionSetting buttonSettingWithDefaults(
      FeatureBase featureBase, Function0 action2, String str, String str2, Function0 action3, Function0 action4, Function1 callback, int idx, Object obj
   ) {
      if (obj != null) {
         throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: buttonSetting");
      } else {
         if ((idx & 4) != 0) {
            str2 = null;
         }

         if ((idx & 8) != 0) {
            action3 = ((kotlin.jvm.functions.Function0) FeatureBase::defaultActionLabel);
         }

         if ((idx & 16) != 0) {
            action4 = ((kotlin.jvm.functions.Function0) FeatureBase::defaultRangeNotHidden);
         }

         if ((idx & 32) != 0) {
            callback = ((kotlin.jvm.functions.Function1) action -> FeatureBase.defaultActionNoOp((kotlin.jvm.functions.Function0) action));
         }

         return featureBase.actionSetting(action2, str, str2, action3, action4, callback);
      }
   }

   default ActionSetting actionSetting(Function0 action, String str, String str2, Function0 action2, Function0 action3, Function1 callback) {
      return this.getSettingCategory().createActionCallback(action, str, str2, action2, ((kotlin.jvm.functions.Function0) () -> FeatureBase.isHudPosHidden(this, action3)), callback);
   }

   default boolean hasRequiredRole() {
      boolean flag = this.lacksRequiredRoleLocal();
      return !(OfflineFeatureAvailability.isInstalledFeature(this)) && (flag);
   }
}
