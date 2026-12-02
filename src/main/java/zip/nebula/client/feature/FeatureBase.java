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
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public interface FeatureBase {
    int DEFAULT_SLIDER_MIN = 0;
    int DEFAULT_SLIDER_MAX = 100;
    int DEFAULT_LIST_MIN_LENGTH = 64;
    int DEFAULT_LIST_MAX_LENGTH = 128;
    int DEFAULT_TEXT_MAX_LENGTH = 128;

    SettingCategory getSettingCategory();

    default Role getRequiredRole() {
        return Role.Premium;
    }

    default boolean hasRequiredRole() {
        return false;
    }

    private static boolean isSettingHidden(FeatureBase featureBase, Function0 action) {
        return featureBase.hasRequiredRole() || (Boolean) action.invoke();
    }

    private static void ensureNoSuperDefaultCall(Object superCallMarker, String functionName) {
        if (superCallMarker != null) {
            throw new UnsupportedOperationException(
                "Super calls with default arguments not supported in this target, function: " + functionName
            );
        }
    }

    static boolean defaultSliderNotHidden() { return false; }
    static boolean defaultToggleNotHidden() { return false; }
    static boolean defaultSelectorNotHidden() { return false; }
    static boolean defaultColorNotHidden() { return false; }
    static boolean defaultTextNotHidden() { return false; }
    static boolean defaultKeybindNotHidden() { return false; }
    static boolean defaultEnumNotHidden() { return false; }
    static boolean defaultOrderableNotHidden() { return false; }
    static boolean defaultHudPosNotHidden() { return false; }
    static boolean defaultStringListNotHidden() { return false; }
    static boolean defaultActionNotHidden() { return false; }
    static boolean defaultBannerNotHidden() { return false; }
    static boolean defaultRangeNotHidden() { return false; }
    static boolean defaultMultiSelectNotHidden() { return false; }
    static String defaultActionLabel() { return "Execute"; }

    static Unit defaultTextNoOp(String value) { return Unit.INSTANCE; }
    static Unit defaultHudPosNoOp(ForgeSetup forgeSetup) { return Unit.INSTANCE; }
    static Unit defaultColorNoOp(Color color) { return Unit.INSTANCE; }
    static Unit defaultRangeSliderNoOp(MinMaxValue minMaxValue) { return Unit.INSTANCE; }
    static Unit defaultSliderNoOp(Number number) { return Unit.INSTANCE; }
    static Unit defaultStringListNoOp(List list) { return Unit.INSTANCE; }
    static Unit defaultMultiSelectNoOp(int[] indices) { return Unit.INSTANCE; }
    static Unit defaultEnumNoOp(NamedSettingOption option) { return Unit.INSTANCE; }
    static Unit defaultSelectorNoOp(int index) { return Unit.INSTANCE; }
    static Unit defaultOrderableNoOp(int[] indices) { return Unit.INSTANCE; }
    static Unit defaultKeybindNoOp(Keybind keybind) { return Unit.INSTANCE; }
    static Unit defaultToggleNoOp(boolean enabled) { return Unit.INSTANCE; }
    static Unit defaultActionNoOp(Function0 action) { return Unit.INSTANCE; }
    static Unit defaultBannerNoOp(Unit unit) { return Unit.INSTANCE; }

    static boolean isSliderHidden(FeatureBase fb, Function0 action) { return isSettingHidden(fb, action); }
    static boolean isRangeSliderHidden(FeatureBase fb, Function0 action) { return isSettingHidden(fb, action); }
    static boolean isToggleHidden(FeatureBase fb, Function0 action) { return isSettingHidden(fb, action); }
    static boolean isSelectorHidden(FeatureBase fb, Function0 action) { return isSettingHidden(fb, action); }
    static boolean isColorHidden(FeatureBase fb, Function0 action) { return isSettingHidden(fb, action); }
    static boolean isStringListHidden(FeatureBase fb, Function0 action) { return isSettingHidden(fb, action); }
    static boolean isMultiSelectHidden(FeatureBase fb, Function0 action) { return isSettingHidden(fb, action); }
    static boolean isKeybindHidden(FeatureBase fb, Function0 action) { return isSettingHidden(fb, action); }
    static boolean isEnumHidden(FeatureBase fb, Function0 action) { return isSettingHidden(fb, action); }
    static boolean isOrderableHidden(FeatureBase fb, Function0 action) { return isSettingHidden(fb, action); }
    static boolean isTextHidden(FeatureBase fb, Function0 action) { return isSettingHidden(fb, action); }
    static boolean isHudPosHidden(FeatureBase fb, Function0 action) { return isSettingHidden(fb, action); }
    static boolean isActionHidden(FeatureBase fb, Function0 action) { return isSettingHidden(fb, action); }
    static boolean isBannerHidden(FeatureBase fb, Function0 action) { return isSettingHidden(fb, action); }

    default SliderSetting sliderSetting(
        Number defaultValue, String name, String description, Number minValue, Number maxValue,
        int decimals, DurationUnit durationUnit, Function0 hiddenCondition, Function1 changeCallback
    ) {
        Function0 wrappedHidden = () -> FeatureBase.isActionHidden(this, hiddenCondition);
        return this.getSettingCategory().createNumber(
            defaultValue, name, description, minValue, maxValue, decimals, durationUnit, wrappedHidden, changeCallback
        );
    }

    default RangeSliderSetting rangeSliderSetting(
        Number defaultMin, Number defaultMax, String name, String description, Number minBound, Number maxBound,
        int decimals, Function0 hiddenCondition, Function1 changeCallback
    ) {
        Function0 wrappedHidden = () -> FeatureBase.isMultiSelectHidden(this, hiddenCondition);
        return this.getSettingCategory().createNumberAlt(
            defaultMin, defaultMax, name, description, minBound, maxBound, decimals, wrappedHidden, changeCallback
        );
    }

    default ToggleSetting toggleSetting(
        boolean defaultValue, String name, String description, Function0 hiddenCondition, Function1 changeCallback
    ) {
        Function0 wrappedHidden = () -> FeatureBase.isEnumHidden(this, hiddenCondition);
        return this.getSettingCategory().createEnabled(defaultValue, name, description, wrappedHidden, changeCallback);
    }

    default DropdownSetting selectorSetting(
        int defaultIndex, String name, String description, String[] options,
        Function0 hiddenCondition, Function1 changeCallback
    ) {
        Function0 wrappedHidden = () -> FeatureBase.isColorHidden(this, hiddenCondition);
        return this.getSettingCategory().createNone(defaultIndex, name, description, options, wrappedHidden, changeCallback);
    }

    default ColorSetting colorSetting(
        Color defaultColor, String name, String description, Function0 hiddenCondition, Function1 changeCallback
    ) {
        Function0 wrappedHidden = () -> FeatureBase.isTextHidden(this, hiddenCondition);
        return this.getSettingCategory().createFailedToDecodeColor(
            defaultColor, name, description, wrappedHidden, changeCallback
        );
    }

    default TextSetting textSetting(
        String defaultValue, String name, String description, int maxLength,
        Function0 hiddenCondition, Function1 changeCallback
    ) {
        Function0 wrappedHidden = () -> FeatureBase.isSelectorHidden(this, hiddenCondition);
        return this.getSettingCategory().createText(defaultValue, name, description, maxLength, wrappedHidden, changeCallback);
    }

    default StringListSetting stringListSetting(
        List defaultValues, String name, String description, int minLength, int maxLength,
        Function0 hiddenCondition, Function1 changeCallback
    ) {
        Function0 wrappedHidden = () -> FeatureBase.isSliderHidden(this, hiddenCondition);
        return this.getSettingCategory().createItems(
            defaultValues, name, description, minLength, maxLength, wrappedHidden, changeCallback
        );
    }

    default MultiSelectSetting multiSelectSetting(
        int[] defaultSelected, String name, String description, String[] options, List extraOptions,
        Function0 hiddenCondition, Function1 changeCallback
    ) {
        Function0 wrappedHidden = () -> FeatureBase.isToggleHidden(this, hiddenCondition);
        return this.getSettingCategory().createInt(
            defaultSelected, name, description, options, extraOptions, wrappedHidden, changeCallback
        );
    }

    default OrderableMultiSelectSetting orderableMultiSelectSetting(
        int[] defaultOrder, String name, String description, String[] options, List extraOptions,
        Function0 hiddenCondition, Function1 changeCallback
    ) {
        Function0 wrappedHidden = () -> FeatureBase.isOrderableHidden(this, hiddenCondition);
        return this.getSettingCategory().createIntPrimary(
            defaultOrder, name, description, options, extraOptions, wrappedHidden, changeCallback
        );
    }

    default KeybindSetting keybindSetting(
        Key defaultKey, String name, String description, Function1 pressCallback,
        Function0 hiddenCondition, Function1 changeCallback
    ) {
        Function0 wrappedHidden = () -> FeatureBase.isKeybindHidden(this, hiddenCondition);
        return this.getSettingCategory().createKey(defaultKey, name, description, pressCallback, wrappedHidden, changeCallback);
    }

    default RouteOptionSetting enumSetting(
        NamedSettingOption defaultOption, String name, String description, KClass optionClass,
        Function0 hiddenCondition, Function1 changeCallback
    ) {
        Function0 wrappedHidden = () -> FeatureBase.isRangeSliderHidden(this, hiddenCondition);
        return this.getSettingCategory().createRouteSetting(
            defaultOption, name, description, optionClass, wrappedHidden, changeCallback
        );
    }

    default ItemFilterSetting hudPositionSetting(
        ForgeSetup defaultSetup, String name, String description, Function0 hiddenCondition, Function1 changeCallback
    ) {
        Function0 wrappedHidden = () -> FeatureBase.isStringListHidden(this, hiddenCondition);
        return this.getSettingCategory().createTarget(defaultSetup, name, description, wrappedHidden, changeCallback);
    }

    default BannerSetting buttonSetting(
        String title, String description, BannerSetting.BannerLevel bannerLevel, Unit unit,
        Function0 hiddenCondition, Function1 changeCallback
    ) {
        Function0 wrappedHidden = () -> FeatureBase.isBannerHidden(this, hiddenCondition);
        return this.getSettingCategory().createTextAlt(title, description, bannerLevel, unit, wrappedHidden, changeCallback);
    }

    default ActionSetting actionSetting(
        Function0 clickAction, String name, String description, Function0 labelProvider,
        Function0 hiddenCondition, Function1 changeCallback
    ) {
        Function0 wrappedHidden = () -> FeatureBase.isHudPosHidden(this, hiddenCondition);
        return this.getSettingCategory().createActionCallback(
            clickAction, name, description, labelProvider, wrappedHidden, changeCallback
        );
    }

    static SliderSetting numberSettingWithDefaults(
        FeatureBase featureBase, Number defaultValue, String name, String description, Number minValue,
        Number maxValue, int decimals, DurationUnit durationUnit, Function0 hiddenCondition,
        Function1 changeCallback, int mask, Object superCallMarker
    ) {
        ensureNoSuperDefaultCall(superCallMarker, "numberSetting");
        String resolvedDesc = (mask & 4) != 0 ? null : description;
        Number resolvedMin = (mask & 8) != 0 ? DEFAULT_SLIDER_MIN : minValue;
        Number resolvedMax = (mask & 16) != 0 ? DEFAULT_SLIDER_MAX : maxValue;
        int resolvedDecimals = (mask & 32) != 0 ? 0 : decimals;
        DurationUnit resolvedUnit = (mask & 64) != 0 ? null : durationUnit;
        Function0 resolvedHidden = (mask & 128) != 0 ? FeatureBase::defaultStringListNotHidden : hiddenCondition;
        Function1 resolvedCallback = (mask & 256) != 0
            ? number -> FeatureBase.defaultSliderNoOp((Number) number)
            : changeCallback;
        return featureBase.sliderSetting(
            defaultValue, name, resolvedDesc, resolvedMin, resolvedMax,
            resolvedDecimals, resolvedUnit, resolvedHidden, resolvedCallback
        );
    }

    static RangeSliderSetting minMaxSettingWithDefaults(
        FeatureBase featureBase, Number defaultMin, Number defaultMax, String name, String description,
        Number minBound, Number maxBound, int decimals, Function0 hiddenCondition,
        Function1 changeCallback, int mask, Object superCallMarker
    ) {
        ensureNoSuperDefaultCall(superCallMarker, "minMaxSetting");
        String resolvedDesc = (mask & 8) != 0 ? null : description;
        Number resolvedMin = (mask & 16) != 0 ? DEFAULT_SLIDER_MIN : minBound;
        Number resolvedMax = (mask & 32) != 0 ? DEFAULT_SLIDER_MAX : maxBound;
        int resolvedDecimals = (mask & 64) != 0 ? 0 : decimals;
        Function0 resolvedHidden = (mask & 128) != 0 ? FeatureBase::defaultSliderNotHidden : hiddenCondition;
        Function1 resolvedCallback = (mask & 256) != 0
            ? minMaxValue -> FeatureBase.defaultRangeSliderNoOp((MinMaxValue) minMaxValue)
            : changeCallback;
        return featureBase.rangeSliderSetting(
            defaultMin, defaultMax, name, resolvedDesc, resolvedMin, resolvedMax,
            resolvedDecimals, resolvedHidden, resolvedCallback
        );
    }

    static ToggleSetting booleanSettingWithDefaults(
        FeatureBase featureBase, boolean defaultValue, String name, String description,
        Function0 hiddenCondition, Function1 changeCallback, int mask, Object superCallMarker
    ) {
        ensureNoSuperDefaultCall(superCallMarker, "booleanSetting");
        String resolvedDesc = (mask & 4) != 0 ? null : description;
        Function0 resolvedHidden = (mask & 8) != 0 ? FeatureBase::defaultOrderableNotHidden : hiddenCondition;
        Function1 resolvedCallback = (mask & 16) != 0
            ? boolVal -> FeatureBase.defaultToggleNoOp((Boolean) boolVal)
            : changeCallback;
        return featureBase.toggleSetting(defaultValue, name, resolvedDesc, resolvedHidden, resolvedCallback);
    }

    static DropdownSetting selectorSettingWithDefaults(
        FeatureBase featureBase, int defaultIndex, String name, String description, String[] options,
        Function0 hiddenCondition, Function1 changeCallback, int mask, Object superCallMarker
    ) {
        ensureNoSuperDefaultCall(superCallMarker, "selectorSetting");
        String resolvedDesc = (mask & 4) != 0 ? null : description;
        Function0 resolvedHidden = (mask & 16) != 0 ? FeatureBase::defaultHudPosNotHidden : hiddenCondition;
        Function1 resolvedCallback = (mask & 32) != 0
            ? number -> FeatureBase.defaultSelectorNoOp(KotlinReflectBridge.unboxInt(number))
            : changeCallback;
        return featureBase.selectorSetting(defaultIndex, name, resolvedDesc, options, resolvedHidden, resolvedCallback);
    }

    static ColorSetting colorSettingWithDefaults(
        FeatureBase featureBase, Color defaultColor, String name, String description,
        Function0 hiddenCondition, Function1 changeCallback, int mask, Object superCallMarker
    ) {
        ensureNoSuperDefaultCall(superCallMarker, "colorSetting");
        String resolvedDesc = (mask & 4) != 0 ? null : description;
        Function0 resolvedHidden = (mask & 8) != 0 ? FeatureBase::defaultToggleNotHidden : hiddenCondition;
        Function1 resolvedCallback = (mask & 16) != 0
            ? color -> FeatureBase.defaultColorNoOp((Color) color)
            : changeCallback;
        return featureBase.colorSetting(defaultColor, name, resolvedDesc, resolvedHidden, resolvedCallback);
    }

    static TextSetting textSettingWithDefaults(
        FeatureBase featureBase, String defaultValue, String name, String description, int maxLength,
        Function0 hiddenCondition, Function1 changeCallback, int mask, Object superCallMarker
    ) {
        ensureNoSuperDefaultCall(superCallMarker, "textSetting");
        String resolvedDesc = (mask & 4) != 0 ? null : description;
        int resolvedMaxLen = (mask & 8) != 0 ? DEFAULT_TEXT_MAX_LENGTH : maxLength;
        Function0 resolvedHidden = (mask & 16) != 0 ? FeatureBase::defaultActionNotHidden : hiddenCondition;
        Function1 resolvedCallback = (mask & 32) != 0
            ? str -> FeatureBase.defaultTextNoOp((String) str)
            : changeCallback;
        return featureBase.textSetting(defaultValue, name, resolvedDesc, resolvedMaxLen, resolvedHidden, resolvedCallback);
    }

    static StringListSetting listSettingWithDefaults(
        FeatureBase featureBase, List defaultValues, String name, String description, int minLength,
        int maxLength, Function0 hiddenCondition, Function1 changeCallback, int mask, Object superCallMarker
    ) {
        ensureNoSuperDefaultCall(superCallMarker, "listSetting");
        String resolvedDesc = (mask & 4) != 0 ? null : description;
        int resolvedMinLen = (mask & 8) != 0 ? DEFAULT_LIST_MIN_LENGTH : minLength;
        int resolvedMaxLen = (mask & 16) != 0 ? DEFAULT_LIST_MAX_LENGTH : maxLength;
        Function0 resolvedHidden = (mask & 32) != 0 ? FeatureBase::defaultSelectorNotHidden : hiddenCondition;
        Function1 resolvedCallback = (mask & 64) != 0
            ? list -> FeatureBase.defaultStringListNoOp((List) list)
            : changeCallback;
        return featureBase.stringListSetting(
            defaultValues, name, resolvedDesc, resolvedMinLen, resolvedMaxLen, resolvedHidden, resolvedCallback
        );
    }

    static MultiSelectSetting prioritySettingWithDefaults(
        FeatureBase featureBase, int[] defaultSelected, String name, String description, String[] options,
        List extraOptions, Function0 hiddenCondition, Function1 changeCallback, int mask, Object superCallMarker
    ) {
        ensureNoSuperDefaultCall(superCallMarker, "prioritySetting");
        String resolvedDesc = (mask & 4) != 0 ? null : description;
        List resolvedExtras = (mask & 16) != 0 ? CollectionsKt.emptyList() : extraOptions;
        Function0 resolvedHidden = (mask & 32) != 0 ? FeatureBase::defaultKeybindNotHidden : hiddenCondition;
        Function1 resolvedCallback = (mask & 64) != 0
            ? arg -> FeatureBase.defaultOrderableNoOp((int[]) arg)
            : changeCallback;
        return featureBase.multiSelectSetting(
            defaultSelected, name, resolvedDesc, options, resolvedExtras, resolvedHidden, resolvedCallback
        );
    }

    static OrderableMultiSelectSetting multiSelectorSettingWithDefaults(
        FeatureBase featureBase, int[] defaultOrder, String name, String description, String[] options,
        List extraOptions, Function0 hiddenCondition, Function1 changeCallback, int mask, Object superCallMarker
    ) {
        ensureNoSuperDefaultCall(superCallMarker, "multiSelectorSetting");
        String resolvedDesc = (mask & 4) != 0 ? null : description;
        List resolvedExtras = (mask & 16) != 0 ? CollectionsKt.emptyList() : extraOptions;
        Function0 resolvedHidden = (mask & 32) != 0 ? FeatureBase::defaultTextNotHidden : hiddenCondition;
        Function1 resolvedCallback = (mask & 64) != 0
            ? arg -> FeatureBase.defaultMultiSelectNoOp((int[]) arg)
            : changeCallback;
        return featureBase.orderableMultiSelectSetting(
            defaultOrder, name, resolvedDesc, options, resolvedExtras, resolvedHidden, resolvedCallback
        );
    }

    static KeybindSetting keybindSettingWithDefaults(
        FeatureBase featureBase, Key defaultKey, String name, String description, Function1 pressCallback,
        Function0 hiddenCondition, Function1 changeCallback, int mask, Object superCallMarker
    ) {
        ensureNoSuperDefaultCall(superCallMarker, "keybindSetting");
        String resolvedDesc = (mask & 4) != 0 ? null : description;
        Function1 resolvedPress = (mask & 8) != 0 ? null : pressCallback;
        Function0 resolvedHidden = (mask & 16) != 0 ? FeatureBase::defaultEnumNotHidden : hiddenCondition;
        Function1 resolvedChange = (mask & 32) != 0
            ? keybind -> FeatureBase.defaultKeybindNoOp((Keybind) keybind)
            : changeCallback;
        return featureBase.keybindSetting(defaultKey, name, resolvedDesc, resolvedPress, resolvedHidden, resolvedChange);
    }

    static RouteOptionSetting routeSettingWithDefaults(
        FeatureBase featureBase, NamedSettingOption defaultOption, String name, String description,
        KClass optionClass, Function0 hiddenCondition, Function1 changeCallback, int mask, Object superCallMarker
    ) {
        ensureNoSuperDefaultCall(superCallMarker, "routeSetting");
        NamedSettingOption resolvedDefault = (mask & 1) != 0 ? null : defaultOption;
        String resolvedDesc = (mask & 4) != 0 ? null : description;
        Function0 resolvedHidden = (mask & 16) != 0 ? FeatureBase::defaultColorNotHidden : hiddenCondition;
        Function1 resolvedCallback = (mask & 32) != 0
            ? option -> FeatureBase.defaultEnumNoOp((NamedSettingOption) option)
            : changeCallback;
        return featureBase.enumSetting(resolvedDefault, name, resolvedDesc, optionClass, resolvedHidden, resolvedCallback);
    }

    static ItemFilterSetting forgeSetupSettingWithDefaults(
        FeatureBase featureBase, ForgeSetup defaultSetup, String name, String description,
        Function0 hiddenCondition, Function1 changeCallback, int mask, Object superCallMarker
    ) {
        ensureNoSuperDefaultCall(superCallMarker, "forgeSetupSetting");
        String resolvedDesc = (mask & 4) != 0 ? null : description;
        Function0 resolvedHidden = (mask & 8) != 0 ? FeatureBase::defaultBannerNotHidden : hiddenCondition;
        Function1 resolvedCallback = (mask & 16) != 0
            ? setup -> FeatureBase.defaultHudPosNoOp((ForgeSetup) setup)
            : changeCallback;
        return featureBase.hudPositionSetting(defaultSetup, name, resolvedDesc, resolvedHidden, resolvedCallback);
    }

    static BannerSetting decoratorSettingWithDefaults(
        FeatureBase featureBase, String title, String description, BannerSetting.BannerLevel bannerLevel,
        Unit unit, Function0 hiddenCondition, Function1 changeCallback, int mask, Object superCallMarker
    ) {
        ensureNoSuperDefaultCall(superCallMarker, "decoratorSetting");
        String resolvedDesc = (mask & 2) != 0 ? null : description;
        BannerSetting.BannerLevel resolvedLevel = (mask & 4) != 0 ? BannerSetting.BannerLevel.INFO : bannerLevel;
        Unit resolvedUnit = (mask & 8) != 0 ? Unit.INSTANCE : unit;
        Function0 resolvedHidden = (mask & 16) != 0 ? FeatureBase::defaultMultiSelectNotHidden : hiddenCondition;
        Function1 resolvedCallback = (mask & 32) != 0
            ? value -> FeatureBase.defaultBannerNoOp((Unit) value)
            : changeCallback;
        return featureBase.buttonSetting(title, resolvedDesc, resolvedLevel, resolvedUnit, resolvedHidden, resolvedCallback);
    }

    static ActionSetting buttonSettingWithDefaults(
        FeatureBase featureBase, Function0 clickAction, String name, String description, Function0 labelProvider,
        Function0 hiddenCondition, Function1 changeCallback, int mask, Object superCallMarker
    ) {
        ensureNoSuperDefaultCall(superCallMarker, "buttonSetting");
        String resolvedDesc = (mask & 4) != 0 ? null : description;
        Function0 resolvedLabel = (mask & 8) != 0 ? FeatureBase::defaultActionLabel : labelProvider;
        Function0 resolvedHidden = (mask & 16) != 0 ? FeatureBase::defaultRangeNotHidden : hiddenCondition;
        Function1 resolvedCallback = (mask & 32) != 0
            ? action -> FeatureBase.defaultActionNoOp((Function0) action)
            : changeCallback;
        return featureBase.actionSetting(clickAction, name, resolvedDesc, resolvedLabel, resolvedHidden, resolvedCallback);
    }
}
