package zip.nebula.client.util.pathfinding.engine;

import zip.nebula.client.util.pathfinding.settings.EtherwarpSettings;
import zip.nebula.client.util.pathfinding.settings.WarpSettings;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KProperty;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import zip.nebula.client.config.setting.OrderableMultiSelectSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.routes.engine.TravelWeightsFeature;
import zip.nebula.client.util.rotation.core.RotationSettings;

public final class MacroTravelSettings {
   public static final KProperty[] DELEGATED_PROPERTIES;
   public final List items;
   public final Function0 actionCallback;
   public final OrderableMultiSelectSetting selectedDelegate;
   public final ToggleSetting shortcutDelegate;
   public final ToggleSetting zpewDelegate;
   public final SliderSetting zpewTimeoutDelegate;
   public final ToggleSetting blinkDelegate;
   public final SliderSetting etherwarpRotationDelegate;
   public final SliderSetting aotvRotationDelegate;
   public final SliderSetting aotvDelayDelegate;
   public static final int COUNT = SliderSetting.STABILITY_FLAGS
      | SliderSetting.STABILITY_FLAGS
      | SliderSetting.STABILITY_FLAGS
      | ToggleSetting.STABILITY_FLAGS
      | SliderSetting.STABILITY_FLAGS
      | ToggleSetting.STABILITY_FLAGS
      | ToggleSetting.STABILITY_FLAGS
      | OrderableMultiSelectSetting.STABILITY_FLAGS;

   private boolean getZpew() {
      return (Boolean)this.zpewDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }

   public static final boolean isMacroTravelSettings(MacroTravelSettings macroTravelSettings) {
      return (Boolean)macroTravelSettings.actionCallback.invoke() || !macroTravelSettings.isStateInternal();
   }

   public static final boolean isFeatureBase(FeatureBase featureBase, Function0 action) {
      return featureBase.hasRequiredRole() || (Boolean)action.invoke();
   }

   private int[] getSelected() {
      return (int[])this.selectedDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   private boolean getBlink() {
      return (Boolean)this.blinkDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }

   private boolean getShortcut() {
      return (Boolean)this.shortcutDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   private Number getEtherwarpRotation() {
      return (Number)this.etherwarpRotationDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
   }

   public final PathfindingEngine.Settings resolveTarget(PathfindingEngine.Settings settings) {
      ModeWeights modeWeights = TravelWeightsFeature.INSTANCE.getModeWeights();
      EtherwarpSettings etherwarpSettings = EtherwarpSettings.copyWithDefaults(
         settings.getEtherwarp(),
         this.isState() && this.getZpew(),
         this.getEtherwarpRotation().doubleValue(),
         DurationKt.toDuration(this.getZpewTimeout().doubleValue(), DurationUnit.SECONDS),
         this.isStateSecondary() && this.getBlink(),
         false,
         false,
         48,
         null
      );
      PathfindingEngine.AotvSettings aotvSettings = new PathfindingEngine.AotvSettings(this.getAotvRotation().doubleValue(), this.getAotvDelay().intValue());
      return PathfindingEngine.Settings.copyWithDefaults(
         settings, null, null, null, 0.0, null, null, 0.0, false, 0L, null, null, etherwarpSettings, aotvSettings, modeWeights, null, null, false, 116735, null
      );
   }

   public final boolean isState() {
      return this.isState(MacroTravelSettings.Mode.ETHERWARP);
   }

   public final boolean isStatePrimary() {
      return this.isState(MacroTravelSettings.Mode.FLY);
   }

   public final boolean isStateSecondary() {
      return this.isState() || this.getShortcut();
   }

   private boolean isState(MacroTravelSettings.Mode mode) {
      int idx = this.items.indexOf(mode);
      return idx >= 0 && ArraysKt.contains(this.getSelected(), idx);
   }

   private boolean isStateAlternate() {
      return this.isState() ? !this.getZpew() : this.getShortcut();
   }

   public static final boolean isStateFallback() {
      return false;
   }

   public final String getText() {
      return !this.isStateExtended() && !this.isStatePrimary() && !this.isStateInternal() && !this.isState()
         ? "Select at least one Travel Mode."
         : (
            this.isStatePrimary() && !PathfindingEngine.INSTANCE.hasPathfindingEngineSafe()
               ? "Fly is selected in Travel Modes, but you can't fly here."
               : (
                  this.isStateInternal() && !PathfindingEngine.INSTANCE.shouldPathfindingEngineNow()
                     ? "AOTV is selected in Travel Modes, but there's no Aspect of the Void or End in the hotbar."
                     : (
                        this.isState() && !PathfindingEngine.INSTANCE.hasPathfindingEngineDirect()
                           ? "Etherwarp is selected in Travel Modes, but there's no Aspect of the Void with Etherwarp Conduit in the hotbar."
                           : (
                              this.getShortcut() && !this.isState() && !PathfindingEngine.INSTANCE.hasPathfindingEngineDirect()
                                 ? "Etherwarp Shortcut is on, but there's no Aspect of the Void with Etherwarp Conduit in the hotbar."
                                 : null
                           )
                     )
               )
         );
   }

   private Number getAotvDelay() {
      return (Number)this.aotvDelayDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
   }

   private Number getAotvRotation() {
      return (Number)this.aotvRotationDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
   }

   public static final boolean isMacroTravelSettingsPrimary(MacroTravelSettings macroTravelSettings) {
      return (Boolean)macroTravelSettings.actionCallback.invoke() || !macroTravelSettings.isStateAlternate();
   }

   private Number getZpewTimeout() {
      return (Number)this.zpewTimeoutDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }

   public final PathTravelModes createTarget() {
      return new PathTravelModes(
         this.isStateExtended(), this.isStatePrimary(), this.isState(), this.isStateInternal(), !this.isStateExtended(), !this.isState() && this.getShortcut()
      );
   }

   public final boolean isStateExtended() {
      return this.isState(MacroTravelSettings.Mode.WALK);
   }

   public static final boolean isMacroTravelSettingsSecondary(MacroTravelSettings macroTravelSettings) {
      return (Boolean)macroTravelSettings.actionCallback.invoke() || !macroTravelSettings.isStateSecondary();
   }

   public static final boolean isMacroTravelSettingsAlternate(MacroTravelSettings macroTravelSettings) {
      return (Boolean)macroTravelSettings.actionCallback.invoke() || !macroTravelSettings.isState() || !macroTravelSettings.getZpew();
   }

   public final WarpSettings resolveTargetAlt(WarpSettings warpSettings) {
      boolean flag = this.isState() && this.getZpew();
      long val = DurationKt.toDuration(this.getZpewTimeout().doubleValue(), DurationUnit.SECONDS);
      boolean matched = this.isStateSecondary() && this.getBlink();
      RotationSettings rotationSettings = RotationSettings.copyWithDefaults(
         warpSettings.getRotationSettings(), this.getEtherwarpRotation().doubleValue(), false, false, null, null, null, null, 126, null
      );
      return WarpSettings.copyWithDefaults(warpSettings, rotationSettings, false, false, null, null, null, flag, val, matched, null, 574, null);
   }

   public static final boolean isMacroTravelSettingsFallback(MacroTravelSettings macroTravelSettings) {
      return (Boolean)macroTravelSettings.actionCallback.invoke() || !macroTravelSettings.isState();
   }

   public MacroTravelSettings(FeatureBase featureBase, SettingCategory settingCategory, Set set, Set set2, Function0 action, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 2) != 0) {
         settingCategory = featureBase.getSettingCategory().resolveSettingCategory("Macro Travel");
      }

      if ((idx & 4) != 0) {
         set = SetsKt.setOf(MacroTravelSettings.Mode.WALK);
      }

      if ((idx & 8) != 0) {
         set2 = SetsKt.setOf(MacroTravelSettings.Mode.FLY);
      }

      if ((idx & 16) != 0) {
         action = ((kotlin.jvm.functions.Function0) MacroTravelSettings::isStateFallback);
      }

      this(featureBase, settingCategory, set, set2, action);
   }

   public MacroTravelSettings(FeatureBase featureBase, SettingCategory settingCategory, Set set, Set set2, Function0 action) {
      super();
      Iterable entries = MacroTravelSettings.Mode.getEntries();
      Collection list = new ArrayList();

      for (Object item : entries) {
         MacroTravelSettings.Mode mode = (MacroTravelSettings.Mode)item;
         if (!set2.contains(mode)) {
            list.add(item);
         }
      }

      this.items = (List)list;
      this.actionCallback = ((kotlin.jvm.functions.Function0) () -> MacroTravelSettings.isFeatureBase(featureBase, action));
      entries = this.items;
      list = new ArrayList();

      for (Object item2 : entries) {
         MacroTravelSettings.Mode mode2 = (MacroTravelSettings.Mode)item2;
         if (set.contains(mode2)) {
            list.add(item2);
         }
      }

      List list2 = (List)list;
      entries = list2;
      List items2 = this.items;
      Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(entries, 10));

      for (Object item3 : entries) {
         MacroTravelSettings.Mode mode3 = (MacroTravelSettings.Mode)item3;
         list3.add(items2.indexOf(mode3));
      }

      list2 = (List)list3;
      int[] idxs = CollectionsKt.toIntArray(list2);
      entries = this.items;
      String str = "How the macro may travel. The pathfinder picks the fastest mix of them for each path.";
      String text2 = "Travel Modes";
      int[] idxs2 = idxs;
      list = new ArrayList(CollectionsKt.collectionSizeOrDefault(entries, 10));

      for (Object item4 : entries) {
         MacroTravelSettings.Mode mode4 = (MacroTravelSettings.Mode)item4;
         list.add(mode4.getText());
      }

      List list4 = (List)list;
      Collection collection = list4;
      this.selectedDelegate = SettingCategory.invokeWithDefaultsAlt(settingCategory, idxs2, text2, str, (String[])collection.toArray(new String[0]), null, this.actionCallback, null, 80, null);
      this.shortcutDelegate = SettingCategory.invokeWithDefaults(settingCategory, false, "Etherwarp Shortcut", null, ((kotlin.jvm.functions.Function0) () -> MacroTravelSettings.isMacroTravelSettingsInternal(this)), null, 20, null);
      this.zpewDelegate = SettingCategory.invokeWithDefaults(
         settingCategory,
         false,
         "ZPEW",
         "Send a path's etherwarps at once, without turning the view to each. Faster but less legit.",
         ((kotlin.jvm.functions.Function0) () -> MacroTravelSettings.isMacroTravelSettingsFallback(this)),
         null,
         16,
         null
      );
      this.zpewTimeoutDelegate = SettingCategory.invokeWithDefaults(
         settingCategory,
         1.0,
         "ZPEW Timeout",
         "How long to wait for ZPEW teleports before giving up, in seconds.",
         0.3,
         10.0,
         1,
         null,
         ((kotlin.jvm.functions.Function0) () -> MacroTravelSettings.isMacroTravelSettingsAlternate(this)),
         null,
         320,
         null
      );
      this.blinkDelegate = SettingCategory.invokeWithDefaults(
         settingCategory,
         false,
         "Blink",
         "Lands on an etherwarp's block right away and carries on from there, without waiting for the server. Works with and without ZPEW. Faster but less legit.",
         ((kotlin.jvm.functions.Function0) () -> MacroTravelSettings.isMacroTravelSettingsSecondary(this)),
         null,
         16,
         null
      );
      this.etherwarpRotationDelegate = SettingCategory.invokeWithDefaults(
         settingCategory,
         0.5,
         "Etherwarp Rotation Multiplier",
         "How long turning to each etherwarp takes.",
         0.0,
         3.0,
         1,
         null,
         ((kotlin.jvm.functions.Function0) () -> MacroTravelSettings.isMacroTravelSettingsPrimary(this)),
         null,
         320,
         null
      );
      this.aotvRotationDelegate = SettingCategory.invokeWithDefaults(
         settingCategory,
         0.3,
         "AOTV Rotation Multiplier",
         "How long turning between AOTV teleports takes. Chains fall while the view turns, so lower keeps them on track.",
         0.0,
         3.0,
         1,
         null,
         ((kotlin.jvm.functions.Function0) () -> MacroTravelSettings.isMacroTravelSettings(this)),
         null,
         320,
         null
      );
      this.aotvDelayDelegate = SettingCategory.invokeWithDefaults(
         settingCategory,
         150,
         "AOTV Delay",
         "The least time between two AOTV teleports, in milliseconds.",
         50,
         1000,
         -1,
         null,
         ((kotlin.jvm.functions.Function0) () -> MacroTravelSettings.isMacroTravelSettingsExtended(this)),
         null,
         320,
         null
      );
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(MacroTravelSettings.class, "selected", "getSelected()[I", 0),
         new PropertyReference1Impl(MacroTravelSettings.class, "shortcut", "getShortcut()Z", 0),
         new PropertyReference1Impl(MacroTravelSettings.class, "zpew", "getZpew()Z", 0),
         new PropertyReference1Impl(MacroTravelSettings.class, "zpewTimeout", "getZpewTimeout()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(MacroTravelSettings.class, "blink", "getBlink()Z", 0),
         new PropertyReference1Impl(MacroTravelSettings.class, "etherwarpRotation", "getEtherwarpRotation()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(MacroTravelSettings.class, "aotvRotation", "getAotvRotation()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(MacroTravelSettings.class, "aotvDelay", "getAotvDelay()Ljava/lang/Number;", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
   }

   public final boolean isStateInternal() {
      return this.isState(MacroTravelSettings.Mode.AOTV);
   }

   public static final boolean isMacroTravelSettingsExtended(MacroTravelSettings macroTravelSettings) {
      return (Boolean)macroTravelSettings.actionCallback.invoke() || !macroTravelSettings.isStateInternal();
   }

   public static final boolean isMacroTravelSettingsInternal(MacroTravelSettings macroTravelSettings) {
      return (Boolean)macroTravelSettings.actionCallback.invoke() || macroTravelSettings.isState();
   }

   public static enum Mode {
      WALK("Walk"),
      FLY("Fly"),
      AOTV("AOTV"),
      ETHERWARP("Etherwarp");

      public final String text;
      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

      public static EnumEntries getEntries() {
         return ENTRIES;
      }

      public final String getText() {
         return this.text;
      }

      private Mode(String text2) {
         this.text = text2;
      }

   }

   public MacroTravelSettings(FeatureBase featureBase) {
      this(featureBase, (SettingCategory) null, (java.util.Set) null, (java.util.Set) null, (kotlin.jvm.functions.Function0) null, 30, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public MacroTravelSettings(FeatureBase featureBase, SettingCategory settingCategory) {
      this(featureBase, settingCategory, (java.util.Set) null, (java.util.Set) null, (kotlin.jvm.functions.Function0) null, 28, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public MacroTravelSettings(FeatureBase featureBase, java.util.Set set, java.util.Set set2) {
      this(featureBase, (SettingCategory) null, set, set2, (kotlin.jvm.functions.Function0) null, 18, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public MacroTravelSettings(FeatureBase featureBase, SettingCategory settingCategory, java.util.Set set, java.util.Set set2) {
      this(featureBase, settingCategory, set, set2, (kotlin.jvm.functions.Function0) null, 16, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public MacroTravelSettings(FeatureBase featureBase, java.util.Set set) {
      this(featureBase, (SettingCategory) null, set, (java.util.Set) null, (kotlin.jvm.functions.Function0) null, 26, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public MacroTravelSettings(FeatureBase featureBase, SettingCategory settingCategory, java.util.Set set) {
      this(featureBase, settingCategory, set, (java.util.Set) null, (kotlin.jvm.functions.Function0) null, 24, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
