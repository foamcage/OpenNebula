package zip.nebula.client.config.setting;

import com.mojang.blaze3d.platform.InputConstants.Key;
import dev.obliqa.ObliqaBootstrapGuard;
import java.awt.Color;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Reflection;
import kotlin.reflect.KClass;
import kotlin.time.DurationUnit;
import kotlinx.serialization.json.JsonObject;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.feature.mining.hotm.HotmPlannerConfig;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftPriorityOrderSetting;
public final class SettingCategory {
   public final ConfigManager configManager;
   public final String categoryName;
   public final Function0 visibilityCondition;
   public final Set settings;
   public static final int STABILITY_FLAGS = ConfigManager.STABILITY_FLAGS;

   public final RouteOptionSetting createRouteSetting(NamedSettingOption namedSettingOption, String str, String str2, KClass kClass, boolean flag, Function0 action, Function1 callback) {
      return new RouteOptionSetting(this, namedSettingOption, str, str2, Reflection.getOrCreateKotlinClass(NamedSettingOption.class), kClass, flag, action, callback);
   }

   public final ItemFilterSetting createTarget(ForgeSetup forgeSetup, String str, String str2, Function0 action, Function1 callback) {
      return new ItemFilterSetting(this, forgeSetup, str, str2, action, callback);
   }

   public static final boolean isState() {
      return false;
   }

   public static final boolean isStatePrimary() {
      return false;
   }

   public static final Unit resolveNumber(Number number) {
      return Unit.INSTANCE;
   }

   public static final Unit resolveInt(int[] idxs) {
      return Unit.INSTANCE;
   }

   public static final boolean isStateSecondary() {
      return false;
   }

   public static final Unit resolveItems(List list) {
      return Unit.INSTANCE;
   }

   public final Set getSettings() {
      return this.settings;
   }

   public final Setting resolveSetting(String str) {
      Iterable settings2 = this.settings;
      Iterator it = settings2.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {
            Object item = it.next();
            Setting setting = (Setting)item;
            if (!Objects.equals(setting.getName(), str)) {
               continue;
            }

            obj = item;
            break;
         }

      return (Setting)obj;
   }

   public final SettingCategory resolveSettingCategory(String str) {
      return this.configManager.getOrCreateCategory(str, this.visibilityCondition);
   }

   public static final boolean isStateAlternate() {
      return false;
   }

   public static final Unit resolveEnabled(boolean flag) {
      return Unit.INSTANCE;
   }

   public final SliderSetting createNumber(
      Number number, String str, String str2, Number number2, Number number3, int idx, DurationUnit durationUnit, Function0 action, Function1 callback
   ) {
      return new SliderSetting(this, number, str, str2, number2, number3, idx, durationUnit, action, callback);
   }

   public final boolean isStateFallback() {
      return (Boolean)this.visibilityCondition.invoke();
   }

   public final ToggleSetting createEnabled(boolean flag, String str, String str2, Function0 action, Function1 callback) {
      return new ToggleSetting(this, flag, str, str2, action, callback);
   }

   public static ToggleSetting invokeWithDefaults(SettingCategory settingCategory, boolean flag, String str, String str2, Function0 action, Function1 callback, int idx, Object obj) {
      if ((idx & 4) != 0) {
         str2 = null;
      }

      if ((idx & 8) != 0) {
         action = ((kotlin.jvm.functions.Function0) SettingCategory::isStateAlternate);
      }

      if ((idx & 16) != 0) {
         callback = ((kotlin.jvm.functions.Function1) boolVal -> SettingCategory.resolveEnabled(((java.lang.Boolean) boolVal).booleanValue()));
      }

      return settingCategory.createEnabled(flag, str, str2, action, callback);
   }

   public static TextSetting invokeWithDefaults(
      SettingCategory settingCategory, String str2, String str3, String str4, int idx, Function0 action, Function1 callback, int index, Object obj
   ) {
      if ((index & 4) != 0) {
         str4 = null;
      }

      if ((index & 8) != 0) {
         idx = 128;
      }

      if ((index & 16) != 0) {
         action = ((kotlin.jvm.functions.Function0) SettingCategory::isStateDetailed);
      }

      if ((index & 32) != 0) {
         callback = ((kotlin.jvm.functions.Function1) str -> SettingCategory.resolveText((java.lang.String) str));
      }

      return settingCategory.createText(str2, str3, str4, idx, action, callback);
   }

   public static ActionSetting invokeWithDefaultsAlt(
      SettingCategory settingCategory, Function0 action2, String str, String str2, Function0 action3, Function0 action4, Function1 callback, int idx, Object obj
   ) {
      if ((idx & 4) != 0) {
         str2 = null;
      }

      if ((idx & 8) != 0) {
         action3 = ((kotlin.jvm.functions.Function0) SettingCategory::resolveExecute);
      }

      if ((idx & 16) != 0) {
         action4 = ((kotlin.jvm.functions.Function0) SettingCategory::isStateResolved);
      }

      if ((idx & 32) != 0) {
         callback = ((kotlin.jvm.functions.Function1) action -> SettingCategory.resolveActionCallback((kotlin.jvm.functions.Function0) action));
      }

      return settingCategory.createActionCallback(action2, str, str2, action3, action4, callback);
   }

   public final TextSetting createText(String str, String str2, String str3, int idx, Function0 action, Function1 callback) {
      return new TextSetting(this, str, str2, str3, idx, action, callback);
   }

   public static SliderSetting invokeWithDefaults(
      SettingCategory settingCategory,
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
         action = ((kotlin.jvm.functions.Function0) SettingCategory::isState);
      }

      if ((index & 256) != 0) {
         callback = ((kotlin.jvm.functions.Function1) number -> SettingCategory.resolveNumber((java.lang.Number) number));
      }

      return settingCategory.createNumber(number2, str, str2, number3, number4, idx, durationUnit, action, callback);
   }

   public static DropdownSetting invokeWithDefaultsExtra(
      SettingCategory settingCategory, int idx, String str, String str2, String[] strs, Function0 action, Function1 callback, int index, Object obj
   ) {
      if ((index & 4) != 0) {
         str2 = null;
      }

      if ((index & 16) != 0) {
         action = ((kotlin.jvm.functions.Function0) SettingCategory::isStateExtended);
      }

      if ((index & 32) != 0) {
         callback = ((kotlin.jvm.functions.Function1) number -> SettingCategory.resolveCount(((java.lang.Number) number).intValue()));
      }

      return settingCategory.createNone(idx, str, str2, strs, action, callback);
   }

   public final DropdownSetting createNone(int idx, String str, String str2, String[] strs, Function0 action, Function1 callback) {
      return new DropdownSetting(this, idx, str, str2, strs, action, callback);
   }

   public static MineshaftPriorityOrderSetting invokeWithDefaults(
      SettingCategory settingCategory,
      List list2,
      String str,
      String str2,
      String[] strs,
      int idx,
      int index,
      int offset,
      String str3,
      Function0 action,
      Function1 callback,
      int step,
      Object obj
   ) {
      if ((step & 4) != 0) {
         str2 = null;
      }

      if ((step & 128) != 0) {
         str3 = null;
      }

      if ((step & 256) != 0) {
         action = ((kotlin.jvm.functions.Function0) SettingCategory::isStateNormalized);
      }

      if ((step & 512) != 0) {
         callback = ((kotlin.jvm.functions.Function1) list -> SettingCategory.resolveItemsPrimary((java.util.List) list));
      }

      return settingCategory.createItems(list2, str, str2, strs, idx, index, offset, str3, action, callback);
   }

   public static final boolean isStateExtended() {
      return false;
   }

   public final ActionSetting createActionCallback(Function0 action, String str, String str2, Function0 action2, Function0 action3, Function1 callback) {
      return new ActionSetting(this, action, str, str2, action2, action3, callback);
   }

   public static final Unit resolveTarget(NamedSettingOption namedSettingOption) {
      return Unit.INSTANCE;
   }

   public static final boolean isStateInternal() {
      return false;
   }

   public static final boolean isStateDirect() {
      return false;
   }

   public final KeybindSetting createKey(Key key, String str, String str2, Function1 callback, Function0 action, Function1 callback2) {
      return new KeybindSetting(this, key, str, str2, callback, action, callback2);
   }

   public final BannerSetting createTextAlt(String str, String str2, BannerSetting.BannerLevel bannerLevel, Unit unit, Function0 action, Function1 callback) {
      return new BannerSetting(this, str, str2, bannerLevel, unit, action, callback);
   }

   public static RangeSliderSetting invokeWithDefaultsAlt(
      SettingCategory settingCategory,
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
         action = ((kotlin.jvm.functions.Function0) SettingCategory::isStateInternal);
      }

      if ((index & 256) != 0) {
         callback = ((kotlin.jvm.functions.Function1) minMaxValue -> SettingCategory.resolveTargetAlt((MinMaxValue) minMaxValue));
      }

      return settingCategory.createNumberAlt(number, number2, str, str2, number3, number4, idx, action, callback);
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf8bd00} ({@code Java_zip_nebula_client_IIIllIllllIIIllllIIlIllIllIlllIllIIlIlIIllIIlIIIllIlIlIIIIIIIIIl__00024obliqa})
    * Original Class: {@code zip/nebula/client/IIIllIllllIIIllllIIlIllIllIlllIllIIlIlIIllIIlIIIllIlIlIIIIIIIIIl}
    * @jniSymbol {@code IIlIlllIllIlllIIllllIIlIIllllIlIllIIllIlIIIllIllllIlIIlIIIllllll}
    */
   public final native void deserializeSettingsJson(JsonObject jsonObj);

   public static final boolean isStateCached() {
      return false;
   }

   public static CustomPlanSetting invokeWithDefaultsAlt(
      SettingCategory settingCategory, HotmPlannerConfig hotmPlannerConfig2, String str, String str2, Function0 action, Function1 callback, int idx, Object obj
   ) {
      if ((idx & 4) != 0) {
         str2 = null;
      }

      if ((idx & 8) != 0) {
         action = ((kotlin.jvm.functions.Function0) SettingCategory::isStateChecked);
      }

      if ((idx & 16) != 0) {
         callback = ((kotlin.jvm.functions.Function1) hotmPlannerConfig -> SettingCategory.resolveCustomPlan((HotmPlannerConfig) hotmPlannerConfig));
      }

      return settingCategory.createCustomPlan(hotmPlannerConfig2, str, str2, action, callback);
   }

   public static final Unit resolveTargetAlt(MinMaxValue minMaxValue) {
      return Unit.INSTANCE;
   }

   public static final Unit resolveTargetPrimary(NamedSettingOption namedSettingOption) {
      return Unit.INSTANCE;
   }

   public static GridIntArraySetting invokeWithDefaultsAlt(
      SettingCategory settingCategory,
      int[] idxs,
      String str,
      String str2,
      String[] strs,
      int idx,
      int index,
      Set set,
      int offset,
      Function0 action,
      Function1 callback,
      int step,
      Object obj
   ) {
      if ((step & 4) != 0) {
         str2 = null;
      }

      if ((step & 64) != 0) {
         set = SetsKt.emptySet();
      }

      if ((step & 128) != 0) {
         offset = 1;
      }

      if ((step & 256) != 0) {
         action = ((kotlin.jvm.functions.Function0) SettingCategory::isStateActive);
      }

      if ((step & 512) != 0) {
         callback = ((kotlin.jvm.functions.Function1) arg -> SettingCategory.resolveInt(((int[]) arg)));
      }

      return settingCategory.createInt(idxs, str, str2, strs, idx, index, set, offset, action, callback);
   }

   public static ColorSetting invokeWithDefaultsExtra(
      SettingCategory settingCategory, Color color2, String str, String str2, Function0 action, Function1 callback, int idx, Object obj
   ) {
      if ((idx & 4) != 0) {
         str2 = null;
      }

      if ((idx & 8) != 0) {
         action = ((kotlin.jvm.functions.Function0) SettingCategory::isStateCompact);
      }

      if ((idx & 16) != 0) {
         callback = ((kotlin.jvm.functions.Function1) color -> SettingCategory.resolveAccentColor((java.awt.Color) color));
      }

      return settingCategory.createFailedToDecodeColor(color2, str, str2, action, callback);
   }

   public final MultiSelectSetting createInt(int[] idxs, String str, String str2, String[] strs, List list, Function0 action, Function1 callback) {
      return new MultiSelectSetting(this, idxs, str, str2, strs, list, action, callback);
   }

   public static RouteOptionSetting invokeWithDefaultsSecondary(
      SettingCategory settingCategory, NamedSettingOption namedSettingOption2, String str, String str2, KClass kClass, Function0 action, Function1 callback, int idx, Object obj
   ) {
      if ((idx & 1) != 0) {
         namedSettingOption2 = null;
      }

      if ((idx & 4) != 0) {
         str2 = null;
      }

      if ((idx & 16) != 0) {
         action = ((kotlin.jvm.functions.Function0) SettingCategory::isStatePrimary);
      }

      if ((idx & 32) != 0) {
         callback = ((kotlin.jvm.functions.Function1) namedSettingOption -> SettingCategory.resolveTargetPrimary((NamedSettingOption) namedSettingOption));
      }

      return settingCategory.createRouteSetting(namedSettingOption2, str, str2, kClass, action, callback);
   }

   public static final boolean isStateResolved() {
      return false;
   }

   public static final Unit resolveActionCallback(Function0 action) {
      return Unit.INSTANCE;
   }

   public static StringListSetting invokeWithDefaults(
      SettingCategory settingCategory, List list2, String str, String str2, int idx, int index, Function0 action, Function1 callback, int offset, Object obj
   ) {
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
         action = ((kotlin.jvm.functions.Function0) SettingCategory::isStatePending);
      }

      if ((offset & 64) != 0) {
         callback = ((kotlin.jvm.functions.Function1) list -> SettingCategory.resolveItems((java.util.List) list));
      }

      return settingCategory.createItems(list2, str, str2, idx, index, action, callback);
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf8bd00} ({@code Java_zip_nebula_client_IIIllIllllIIIllllIIlIllIllIlllIllIIlIlIIllIIlIIIllIlIlIIIIIIIIIl__00024obliqa})
    * Original Class: {@code zip/nebula/client/IIIllIllllIIIllllIIlIllIllIlllIllIIlIlIIllIIlIIIllIlIlIIIIIIIIIl}
    * @jniSymbol {@code IIlIIllIIIllIlIIllIIlIlIIIIlIIlIlIIIIlllllIIIIlllIIIIllIlIIIllIl}
    */
   public final native JsonObject serializeSettingsJson();

   public final RangeSliderSetting createNumberAlt(
      Number number, Number number2, String str, String str2, Number number3, Number number4, int idx, Function0 action, Function1 callback
   ) {
      return new RangeSliderSetting(this, number, number2, str, str2, number3, number4, idx, action, callback);
   }

   public static final boolean isStateChecked() {
      return false;
   }

   public final StringListSetting createItems(List list, String str, String str2, int idx, int index, Function0 action, Function1 callback) {
      return new StringListSetting(this, list, str, str2, idx, index, action, callback);
   }

   public final ColorSetting createFailedToDecodeColor(Color color, String str, String str2, Function0 action, Function1 callback) {
      return new ColorSetting(this, color, str, str2, action, callback);
   }

   public static OrderableMultiSelectSetting invokeWithDefaultsAlt(
      SettingCategory settingCategory, int[] idxs, String str, String str2, String[] strs, List list, Function0 action, Function1 callback, int idx, Object obj
   ) {
      if ((idx & 4) != 0) {
         str2 = null;
      }

      if ((idx & 16) != 0) {
         list = CollectionsKt.emptyList();
      }

      if ((idx & 32) != 0) {
         action = ((kotlin.jvm.functions.Function0) SettingCategory::isStateFiltered);
      }

      if ((idx & 64) != 0) {
         callback = ((kotlin.jvm.functions.Function1) arg -> SettingCategory.resolveIntPrimary(((int[]) arg)));
      }

      return settingCategory.createIntPrimary(idxs, str, str2, strs, list, action, callback);
   }

   public static final Unit resolveIntPrimary(int[] idxs) {
      return Unit.INSTANCE;
   }

   public static final boolean isStateFiltered() {
      return false;
   }

   public static BannerSetting invokeWithDefaultsEntry(
      SettingCategory settingCategory, String str, String str2, BannerSetting.BannerLevel bannerLevel, Unit unit2, Function0 action, Function1 callback, int idx, Object obj
   ) {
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
         action = ((kotlin.jvm.functions.Function0) SettingCategory::isStateDirect);
      }

      if ((idx & 32) != 0) {
         callback = ((kotlin.jvm.functions.Function1) unit -> SettingCategory.resolveUnit((kotlin.Unit) unit));
      }

      return settingCategory.createTextAlt(str, str2, bannerLevel, unit2, action, callback);
   }

   public static final boolean isStateNormalized() {
      return false;
   }

   public static final Unit resolveItemsPrimary(List list) {
      return Unit.INSTANCE;
   }

   public static final Unit resolveUnit(Unit unit) {
      return Unit.INSTANCE;
   }

   public static final Unit resolveAccentColor(Color color) {
      return Unit.INSTANCE;
   }

   public final CustomPlanSetting createCustomPlan(HotmPlannerConfig hotmPlannerConfig, String str, String str2, Function0 action, Function1 callback) {
      return new CustomPlanSetting(this, hotmPlannerConfig, str, str2, action, callback);
   }

   public static final Unit resolveText(String str) {
      return Unit.INSTANCE;
   }

   public static RouteOptionSetting invokeWithDefaultsExtra(
      SettingCategory settingCategory, NamedSettingOption namedSettingOption2, String str, String str2, KClass kClass, boolean flag, Function0 action, Function1 callback, int idx, Object obj
   ) {
      if ((idx & 1) != 0) {
         namedSettingOption2 = null;
      }

      if ((idx & 4) != 0) {
         str2 = null;
      }

      if ((idx & 32) != 0) {
         action = ((kotlin.jvm.functions.Function0) SettingCategory::isStateBounded);
      }

      if ((idx & 64) != 0) {
         callback = ((kotlin.jvm.functions.Function1) namedSettingOption -> SettingCategory.resolveTarget((NamedSettingOption) namedSettingOption));
      }

      return settingCategory.createRouteSetting(namedSettingOption2, str, str2, kClass, flag, action, callback);
   }

   public static final boolean isStateBounded() {
      return false;
   }

   public final GridIntArraySetting createInt(
      int[] idxs, String str, String str2, String[] strs, int idx, int index, Set set, int offset, Function0 action, Function1 callback
   ) {
      return new GridIntArraySetting(this, idxs, str, str2, strs, idx, index, set, offset, action, callback);
   }

   public final MineshaftPriorityOrderSetting createItems(
      List list, String str, String str2, String[] strs, int idx, int index, int offset, String str3, Function0 action, Function1 callback
   ) {
      return new MineshaftPriorityOrderSetting(this, list, str, str2, strs, idx, index, offset, str3, action, callback);
   }

   public static final boolean isStateCompact() {
      return false;
   }

   public static final String resolveExecute() {
      return "Execute";
   }

   public static final boolean isStateDetailed() {
      return false;
   }

   public static final Unit resolveKeybind(Keybind keybind) {
      return Unit.INSTANCE;
   }

   public SettingCategory(ConfigManager configManager2, String categoryName2, Function0 visibilityCondition2) {
      this.configManager = configManager2;
      this.categoryName = categoryName2;
      this.visibilityCondition = visibilityCondition2;
      this.settings = new LinkedHashSet();
      this.configManager.getCategories().add(this);
   }

   public SettingCategory(ConfigManager configManager2, String str, Function0 action, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 4) != 0) {
         action = ((kotlin.jvm.functions.Function0) SettingCategory::isStateSecondary);
      }

      this(configManager2, str, action);
   }

   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xf8bd00}
    * JNI Export: {@code Java_zip_nebula_client_IIIllIllllIIIllllIIlIllIllIlllIllIIlIlIIllIIlIIIllIlIlIIIIIIIIIl__00024obliqa}
    * Original Class: {@code zip/nebula/client/IIIllIllllIIIllllIIlIllIllIlllIllIIlIlIIllIIlIIIllIlIlIIIIIIIIIl}
    */
   private static native void $obliqa();

   public final RouteOptionSetting createRouteSetting(NamedSettingOption namedSettingOption, String str, String str2, KClass kClass, Function0 action, Function1 callback) {
      return new RouteOptionSetting(this, namedSettingOption, str, str2, kClass, action, callback);
   }

   public static final Unit resolveCount(int idx) {
      return Unit.INSTANCE;
   }

   public static final boolean isStateActive() {
      return false;
   }

   public static final boolean isStatePending() {
      return false;
   }

   public static KeybindSetting invokeWithDefaultsItem(
      SettingCategory settingCategory, Key key, String str, String str2, Function1 callback, Function0 action, Function1 callback2, int idx, Object obj
   ) {
      if ((idx & 4) != 0) {
         str2 = null;
      }

      if ((idx & 8) != 0) {
         callback = null;
      }

      if ((idx & 16) != 0) {
         action = ((kotlin.jvm.functions.Function0) SettingCategory::isStateCached);
      }

      if ((idx & 32) != 0) {
         callback2 = ((kotlin.jvm.functions.Function1) keybind -> SettingCategory.resolveKeybind((Keybind) keybind));
      }

      return settingCategory.createKey(key, str, str2, callback, action, callback2);
   }

   public static final Unit resolveCustomPlan(HotmPlannerConfig hotmPlannerConfig) {
      return Unit.INSTANCE;
   }

   public final OrderableMultiSelectSetting createIntPrimary(int[] idxs, String str, String str2, String[] strs, List list, Function0 action, Function1 callback) {
      return new OrderableMultiSelectSetting(this, idxs, str, str2, strs, list, action, callback);
   }

   public final String getCategoryName() {
      return this.categoryName;
   }

   public SettingCategory(ConfigManager configManager2, String str) {
      this(configManager2, str, (kotlin.jvm.functions.Function0) null, 4, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
