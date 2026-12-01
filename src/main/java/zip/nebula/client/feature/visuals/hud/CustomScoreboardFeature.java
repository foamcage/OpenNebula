package zip.nebula.client.feature.visuals.hud;

import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.runtime.snapshots.MutableSnapshot;
import androidx.compose.runtime.snapshots.Snapshot;
import androidx.compose.runtime.snapshots.Snapshot.Companion;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.SettingsOwner;
import zip.nebula.client.config.setting.ActionSetting;
import zip.nebula.client.config.setting.BannerSetting;
import zip.nebula.client.config.setting.ColorSetting;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.ItemFilterSetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.MultiSelectSetting;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.config.setting.OrderableMultiSelectSetting;
import zip.nebula.client.config.setting.RangeSliderSetting;
import zip.nebula.client.config.setting.RouteOptionSetting;
import zip.nebula.client.config.setting.Setting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.StringListSetting;
import zip.nebula.client.config.setting.TextSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.event.PacketEvents.PostPacketProcessEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.general.VisualsModule;
import zip.nebula.client.skyblock.tab.TabListStateTracker;
import zip.nebula.client.ui.hud.layout.HudLayout;
import zip.nebula.client.ui.hud.core.HudPanelEntry;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
public final class CustomScoreboardFeature implements FeatureBase, SettingsOwner {
   public static final CustomScoreboardFeature INSTANCE = new CustomScoreboardFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory customScoreboardCategory = ConfigManager.getOrCreateCategoryWithDefaults(VisualsModule.INSTANCE.getConfigManager(), "Custom Scoreboard", null, 2, null);
   public static final String[] labelArray;
   public static final MutableState uiState = ComposeStateUtils.mutableStateOf(new CustomScoreboardFeature.Style(
         null,
         null,
         null,
         false,
         null,
         null,
         null,
         null,
         null,
         false,
         false,
         false,
         null,
         null,
         0.0F,
         0.0F,
         0.0F,
         0.0F,
         false,
         0.0F,
         false,
         0.0F,
         null,
         false,
         0.0F,
         0.0F,
         false,
         134217727,
         null
      ));
   public static final MutableState uiStatePrimary = ComposeStateUtils.mutableStateOf(null);
   public static final HudLayout hudLayout = new HudLayout(0.995F, 0.5F, 1.0F, 0.5F);
   public static final HudPanelEntry scoreboard = new HudPanelEntry("Scoreboard", ((kotlin.jvm.functions.Function0) CustomScoreboardFeature::isReady), ((kotlin.jvm.functions.Function0) CustomScoreboardFeature::isReadyPrimary), hudLayout, CustomScoreboardFeature.ScoreboardHudComposables.INSTANCE.getFunction());
   public static final List items = CollectionsKt.listOf(scoreboard);
   public static final ToggleSetting enabledSetting = (ToggleSetting)INSTANCE.transformContext(
      FeatureBase.booleanSettingWithDefaults(
         INSTANCE, true, "Custom Scoreboard", "Replace the vanilla sidebar with a Nebula styled one, move and scale it in the HUD editor", null, null, 24, null
      )
   );
   public static final ActionSetting resetPositionSetting = FeatureBase.buttonSettingWithDefaults(
      INSTANCE,
      ((kotlin.jvm.functions.Function0) CustomScoreboardFeature::runCallback),
      "Reset Position",
      "Move the scoreboard back to where vanilla draws it",
      ((kotlin.jvm.functions.Function0) CustomScoreboardFeature::resolveReset),
      ((kotlin.jvm.functions.Function0) CustomScoreboardFeature::isInactiveMerged),
      null,
      32,
      null
   );
   public static final DropdownSetting titleModeDelegate;
   public static final TextSetting customTitleSetting = (TextSetting)INSTANCE.transformContext(
      FeatureBase.textSettingWithDefaults(INSTANCE, "&d&lNebula", "Custom Title", null, 0, ((kotlin.jvm.functions.Function0) CustomScoreboardFeature::isInactiveExtra), null, 44, null)
   );
   public static final DropdownSetting titleAlignmentDelegate;
   public static final ToggleSetting titleDividerSetting = (ToggleSetting)INSTANCE.transformContext(
      FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Title Divider", null, ((kotlin.jvm.functions.Function0) CustomScoreboardFeature::isInactiveFiltered), null, 20, null)
   );
   public static final DropdownSetting serverIdDelegate;
   public static final DropdownSetting footerDelegate;
   public static final TextSetting footerTextSetting = (TextSetting)INSTANCE.transformContext(
      FeatureBase.textSettingWithDefaults(INSTANCE, "&lNebula Client", "Footer Text", null, 0, ((kotlin.jvm.functions.Function0) CustomScoreboardFeature::isInactiveNext), null, 44, null)
   );
   public static final DropdownSetting footerAlignmentDelegate;
   public static final DropdownSetting blankLinesDelegate;
   public static final ToggleSetting abbreviateNumbersSetting = (ToggleSetting)INSTANCE.transformContext(
      FeatureBase.booleanSettingWithDefaults(
         INSTANCE, false, "Abbreviate Numbers", "Shorten numbers like 12,345,678 to 12.35M", ((kotlin.jvm.functions.Function0) CustomScoreboardFeature::isInactiveTracked), null, 16, null
      )
   );
   public static final ToggleSetting hideScoresSetting = (ToggleSetting)INSTANCE.transformContext(
      FeatureBase.booleanSettingWithDefaults(
         INSTANCE, true, "Hide Score Numbers", "Hide the red numbers on the right", ((kotlin.jvm.functions.Function0) CustomScoreboardFeature::isInactiveScoped), null, 16, null
      )
   );
   public static final ToggleSetting themeColorsSetting = (ToggleSetting)INSTANCE.transformContext(
      FeatureBase.booleanSettingWithDefaults(
         INSTANCE, false, "Theme Colors", "Soften Minecraft's text colors to match the Nebula theme", ((kotlin.jvm.functions.Function0) CustomScoreboardFeature::isInactiveCurrent), null, 16, null
      )
   );
   public static final DropdownSetting lineAlignmentDelegate;
   public static final DropdownSetting fontDelegate;
   public static final SliderSetting fontSizeSetting = (SliderSetting)INSTANCE.transformContext(
      FeatureBase.numberSettingWithDefaults(INSTANCE, 12, "Font Size", null, 8, 20, 0, null, ((kotlin.jvm.functions.Function0) CustomScoreboardFeature::isInactiveResolved), null, 352, null)
   );
   public static final SliderSetting lineSpacingSetting = (SliderSetting)INSTANCE.transformContext(
      FeatureBase.numberSettingWithDefaults(INSTANCE, 1, "Line Spacing", null, 0, 8, 0, null, ((kotlin.jvm.functions.Function0) CustomScoreboardFeature::isInactiveInitial), null, 352, null)
   );
   public static final SliderSetting paddingSetting = (SliderSetting)INSTANCE.transformContext(
      FeatureBase.numberSettingWithDefaults(
         INSTANCE, 10, "Padding", "Space between the edges and the text", 2, 24, 0, null, ((kotlin.jvm.functions.Function0) CustomScoreboardFeature::isInactiveAux), null, 352, null
      )
   );
   public static final SliderSetting minWidthSetting = (SliderSetting)INSTANCE.transformContext(
      FeatureBase.numberSettingWithDefaults(
         INSTANCE,
         200,
         "Minimum Width",
         "Keeps the scoreboard from shrinking when its lines get short",
         0,
         400,
         0,
         null,
         ((kotlin.jvm.functions.Function0) CustomScoreboardFeature::isInactiveMapped),
         null,
         352,
         null
      )
   );
   public static final ToggleSetting textShadowSetting = (ToggleSetting)INSTANCE.transformContext(
      FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Text Shadow", null, ((kotlin.jvm.functions.Function0) CustomScoreboardFeature::isInactiveCached), null, 16, null)
   );
   public static final SliderSetting backgroundOpacitySetting = (SliderSetting)INSTANCE.transformContext(
      FeatureBase.numberSettingWithDefaults(INSTANCE, 55, "Background Opacity", null, 0, 100, 0, null, ((kotlin.jvm.functions.Function0) CustomScoreboardFeature::isInactiveIndexed), null, 352, null)
   );
   public static final ToggleSetting blurSetting = (ToggleSetting)INSTANCE.transformContext(
      FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Background Blur", null, ((kotlin.jvm.functions.Function0) CustomScoreboardFeature::isInactive), null, 20, null)
   );
   public static final SliderSetting cornerRadiusSetting = (SliderSetting)INSTANCE.transformContext(
      FeatureBase.numberSettingWithDefaults(INSTANCE, 6, "Corner Radius", null, 0, 20, 0, null, ((kotlin.jvm.functions.Function0) CustomScoreboardFeature::isInactiveBound), null, 352, null)
   );
   public static final DropdownSetting borderDelegate;
   public static final ToggleSetting shadowSetting = (ToggleSetting)INSTANCE.transformContext(
      FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Shadow", null, ((kotlin.jvm.functions.Function0) CustomScoreboardFeature::isInactivePending), null, 20, null)
   );
   public static final SliderSetting shadowSizeSetting = (SliderSetting)INSTANCE.transformContext(
      FeatureBase.numberSettingWithDefaults(INSTANCE, 12, "Shadow Size", null, 2, 32, 0, null, ((kotlin.jvm.functions.Function0) CustomScoreboardFeature::isInactiveAlt), null, 352, null)
   );
   public static final SliderSetting shadowOpacitySetting = (SliderSetting)INSTANCE.transformContext(
      FeatureBase.numberSettingWithDefaults(INSTANCE, 50, "Shadow Opacity", null, 0, 100, 0, null, ((kotlin.jvm.functions.Function0) CustomScoreboardFeature::isInactiveSorted), null, 352, null)
   );
   public static final ToggleSetting animationsSetting = (ToggleSetting)INSTANCE.transformContext(
      FeatureBase.booleanSettingWithDefaults(
         INSTANCE, true, "Animations", "Animate size changes and fade changed lines", ((kotlin.jvm.functions.Function0) CustomScoreboardFeature::isInactiveActive), null, 16, null
      )
   );

   public static final boolean isInactive() {
      return !INSTANCE.getEnabled();
   }

   private String getFooterText() {
      return (String)footerTextSetting.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
   }


   public static final Unit onPayload(Object obj) {
      INSTANCE.updateState();
      return Unit.INSTANCE;
   }

   private Number getShadowSize() {
      return (Number)shadowSizeSetting.getValueDelegate(this, DELEGATED_PROPERTIES[26]);
   }

   public static final boolean isInactivePrimary() {
      return !INSTANCE.getEnabled() || INSTANCE.getFooter() == CustomScoreboardFeature.Mode.Hide.ordinal();
   }

   private void setUiStatePrimary(TabListStateTracker.Sidebar sidebar) {
      MutableState state = uiStatePrimary;
      state.setValue(sidebar);
   }

   public static final boolean isInactiveSecondary() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean isInactiveFallback() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean isInactiveExtra() {
      return !INSTANCE.getEnabled() || INSTANCE.getTitleMode() != CustomScoreboardFeature.ModePrimary.Custom.ordinal();
   }




   public static final boolean isInactiveAux() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean isReady() {
      return INSTANCE.getEnabled();
   }

   private boolean getShadow() {
      return (Boolean)shadowSetting.getValueDelegate(this, DELEGATED_PROPERTIES[25]);
   }

   private boolean getHideScores() {
      return (Boolean)hideScoresSetting.getValueDelegate(this, DELEGATED_PROPERTIES[12]);
   }

   public static final boolean isReadyPrimary() {
      return INSTANCE.getUiStatePrimary() != null && !MinecraftAccessor.getInstance().gui.hud.isHidden();
   }

   public final boolean isReadySecondary() {
      return this.getEnabled() && !this.hasRequiredRole();
   }

   public static final boolean isInactiveNext() {
      return !INSTANCE.getEnabled() || INSTANCE.getFooter() != CustomScoreboardFeature.Mode.Custom.ordinal();
   }

   private boolean getAbbreviateNumbers() {
      return (Boolean)abbreviateNumbersSetting.getValueDelegate(this, DELEGATED_PROPERTIES[11]);
   }

   private void setUiState(CustomScoreboardFeature.Style style) {
      MutableState state = uiState;
      state.setValue(style);
   }

   public static final boolean isInactiveAlt() {
      return !INSTANCE.getEnabled() || !INSTANCE.getShadow();
   }

   public static final boolean isInactiveActive() {
      return !INSTANCE.getEnabled();
   }


   // $VF: Could not verify finally blocks. A semaphore variable has been added to preserve control flow.
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   @Subscribe
   private void onPostPacketProcessEvent(PostPacketProcessEvent postPacketProcessEvent) {
      TabListStateTracker.Sidebar nestedState = TabListStateTracker.INSTANCE.getNestedState();
      if (nestedState != this.getUiStatePrimary()) {
         Companion Companion = Snapshot.Companion;
         MutableSnapshot mutableSnapshot = ComposeUiReflectBridge.Snapshot$Companion_takeMutableSnapshot$default(Companion, null, null, 3, null);
         boolean flag = false;
         boolean matched = false /* VF: Semaphore variable */;

         try {
            matched = true;
            Snapshot snapshot = mutableSnapshot;
            Snapshot snapshot2 = snapshot.makeCurrent();

            try {
               INSTANCE.setUiStatePrimary(nestedState);
            } finally {
               snapshot.restoreCurrent(snapshot2);
            }

            matched = false;
         } catch (Throwable throwable) {
            flag = true;
            throw throwable;
         } finally {
            if (matched) {
               if (!flag) {
                  mutableSnapshot.apply().check();
               }

               mutableSnapshot.dispose();
            }
         }

         mutableSnapshot.apply().check();
         mutableSnapshot.dispose();
      }
   }

   public static final boolean isInactiveCached() {
      return !INSTANCE.getEnabled();
   }

   @Override
   public SettingCategory getSettingCategory() {
      return customScoreboardCategory;
   }


   public static final boolean isInactivePending() {
      return !INSTANCE.getEnabled();
   }








   private int getTitleMode() {
      return ((Number)titleModeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[2])).intValue();
   }



   public static final boolean isInactiveCurrent() {
      return !INSTANCE.getEnabled();
   }

   @Override
   public List getFeatureSettings() {
      return items;
   }

   public static final boolean isInactiveInitial() {
      return !INSTANCE.getEnabled();
   }

   private int getServerId() {
      return ((Number)serverIdDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[6])).intValue();
   }

   private Number getBackgroundOpacity() {
      return (Number)backgroundOpacitySetting.getValueDelegate(this, DELEGATED_PROPERTIES[21]);
   }

   public final TabListStateTracker.Sidebar getUiStatePrimary() {
      State state = uiStatePrimary;
      return (TabListStateTracker.Sidebar)state.getValue();
   }

   private boolean getThemeColors() {
      return (Boolean)themeColorsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[13]);
   }

   private boolean getBlur() {
      return (Boolean)blurSetting.getValueDelegate(this, DELEGATED_PROPERTIES[22]);
   }

   public final CustomScoreboardFeature.Style getUiState() {
      State state = uiState;
      return (CustomScoreboardFeature.Style)state.getValue();
   }

   private Number getCornerRadius() {
      return (Number)cornerRadiusSetting.getValueDelegate(this, DELEGATED_PROPERTIES[23]);
   }

   private Setting transformContext(Setting setting) {
      setting.addChangeListener(((kotlin.jvm.functions.Function1) CustomScoreboardFeature::onPayload));
      return setting;
   }

   private int getBlankLines() {
      return ((Number)blankLinesDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[10])).intValue();
   }

   // $VF: Could not verify finally blocks. A semaphore variable has been added to preserve control flow.
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   private void updateState() {
      CustomScoreboardFeature.Style style = new CustomScoreboardFeature.Style(
         (CustomScoreboardFeature.ModePrimary)CustomScoreboardFeature.ModePrimary.getEntries().get(this.getTitleMode()),
         this.getCustomTitle(),
         (CustomScoreboardFeature.Direction)CustomScoreboardFeature.Direction.getEntries().get(this.getTitleAlignment()),
         this.getTitleDivider(),
         (CustomScoreboardFeature.ShowOption)CustomScoreboardFeature.ShowOption.getEntries().get(this.getServerId()),
         (CustomScoreboardFeature.Mode)CustomScoreboardFeature.Mode.getEntries().get(this.getFooter()),
         this.getFooterText(),
         (CustomScoreboardFeature.Direction)CustomScoreboardFeature.Direction.getEntries().get(this.getFooterAlignment()),
         (CustomScoreboardFeature.KeepOption)CustomScoreboardFeature.KeepOption.getEntries().get(this.getBlankLines()),
         this.getAbbreviateNumbers(),
         this.getHideScores(),
         this.getThemeColors(),
         (CustomScoreboardFeature.Direction)CustomScoreboardFeature.Direction.getEntries().get(this.getLineAlignment()),
         (CustomScoreboardFeature.NebulaOption)CustomScoreboardFeature.NebulaOption.getEntries().get(this.getFont()),
         this.getFontSize().floatValue(),
         this.getLineSpacing().floatValue(),
         this.getPadding().floatValue(),
         this.getMinWidth().floatValue(),
         this.getTextShadow(),
         this.getBackgroundOpacity().floatValue() / 100.0F,
         this.getBlur(),
         this.getCornerRadius().floatValue(),
         (CustomScoreboardFeature.NoneOption)CustomScoreboardFeature.NoneOption.getEntries().get(this.getBorder()),
         this.getShadow(),
         this.getShadowSize().floatValue(),
         this.getShadowOpacity().floatValue() / 100.0F,
         this.getAnimations()
      );
      Companion Companion = Snapshot.Companion;
      MutableSnapshot mutableSnapshot = ComposeUiReflectBridge.Snapshot$Companion_takeMutableSnapshot$default(Companion, null, null, 3, null);
      boolean flag = false;
      boolean matched = false /* VF: Semaphore variable */;

      try {
         matched = true;
         Snapshot snapshot = mutableSnapshot;
         Snapshot snapshot2 = snapshot.makeCurrent();

         try {
            INSTANCE.setUiState(style);
         } finally {
            snapshot.restoreCurrent(snapshot2);
         }

         matched = false;
      } catch (Throwable throwable) {
         flag = true;
         throw throwable;
      } finally {
         if (matched) {
            if (!flag) {
               mutableSnapshot.apply().check();
            }

            mutableSnapshot.dispose();
         }
      }

      mutableSnapshot.apply().check();
      mutableSnapshot.dispose();
   }

   public final boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   public static final String resolveReset() {
      return "Reset";
   }

   public static final boolean isInactiveFinal() {
      return !INSTANCE.getEnabled();
   }

   private int getBorder() {
      return ((Number)borderDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[24])).intValue();
   }

   public static final boolean isInactiveLocal() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean isInactiveShared() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean isInactiveScoped() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean isInactiveDeferred() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean isInactiveDerived() {
      return !INSTANCE.getEnabled();
   }

   private Number getPadding() {
      return (Number)paddingSetting.getValueDelegate(this, DELEGATED_PROPERTIES[18]);
   }

   public static final boolean isInactiveResolved() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean isInactiveTracked() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean isInactiveMapped() {
      return !INSTANCE.getEnabled();
   }

   private String getCustomTitle() {
      return (String)customTitleSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }

   public static final boolean isInactiveIndexed() {
      return !INSTANCE.getEnabled();
   }

   private int getFont() {
      return ((Number)fontDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[15])).intValue();
   }

   private Number getFontSize() {
      return (Number)fontSizeSetting.getValueDelegate(this, DELEGATED_PROPERTIES[16]);
   }

   public static final Unit runCallback() {
      HudPanelEntry hudPanelEntry = scoreboard;
      HudLayout hudLayout2 = hudLayout;
      HudLayout state = scoreboard.getState();
      hudPanelEntry.updateState(
         HudLayout.copyWithDefaults(
            hudLayout2, 0.0F, 0.0F, 0.0F, 0.0F, state != null ? state.getScale() : hudLayout.getScale(), 0.0F, 0.0F, 111, null
         )
      );
      scoreboard.applyEnabled(false);
      return Unit.INSTANCE;
   }

   private Number getMinWidth() {
      return (Number)minWidthSetting.getValueDelegate(this, DELEGATED_PROPERTIES[19]);
   }

   public static final boolean isInactiveFiltered() {
      return !INSTANCE.getEnabled();
   }

   private int getLineAlignment() {
      return ((Number)lineAlignmentDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[14])).intValue();
   }

   private boolean getTitleDivider() {
      return (Boolean)titleDividerSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
   }

   private Number getLineSpacing() {
      return (Number)lineSpacingSetting.getValueDelegate(this, DELEGATED_PROPERTIES[17]);
   }

   private boolean getTextShadow() {
      return (Boolean)textShadowSetting.getValueDelegate(this, DELEGATED_PROPERTIES[20]);
   }

   private boolean getAnimations() {
      return (Boolean)animationsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[28]);
   }

   private int getFooterAlignment() {
      return ((Number)footerAlignmentDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[9])).intValue();
   }

   private int getFooter() {
      return ((Number)footerDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[7])).intValue();
   }

   private int getTitleAlignment() {
      return ((Number)titleAlignmentDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[4])).intValue();
   }

   public static final boolean isInactiveSorted() {
      return !INSTANCE.getEnabled() || !INSTANCE.getShadow();
   }

   public static final boolean isInactiveGrouped() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean isInactiveBound() {
      return !INSTANCE.getEnabled();
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(CustomScoreboardFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(CustomScoreboardFeature.class, "resetPosition", "getResetPosition()Lkotlin/jvm/functions/Function0;", 0),
         new PropertyReference1Impl(CustomScoreboardFeature.class, "titleMode", "getTitleMode()I", 0),
         new PropertyReference1Impl(CustomScoreboardFeature.class, "customTitle", "getCustomTitle()Ljava/lang/String;", 0),
         new PropertyReference1Impl(CustomScoreboardFeature.class, "titleAlignment", "getTitleAlignment()I", 0),
         new PropertyReference1Impl(CustomScoreboardFeature.class, "titleDivider", "getTitleDivider()Z", 0),
         new PropertyReference1Impl(CustomScoreboardFeature.class, "serverId", "getServerId()I", 0),
         new PropertyReference1Impl(CustomScoreboardFeature.class, "footer", "getFooter()I", 0),
         new PropertyReference1Impl(CustomScoreboardFeature.class, "footerText", "getFooterText()Ljava/lang/String;", 0),
         new PropertyReference1Impl(CustomScoreboardFeature.class, "footerAlignment", "getFooterAlignment()I", 0),
         new PropertyReference1Impl(CustomScoreboardFeature.class, "blankLines", "getBlankLines()I", 0),
         new PropertyReference1Impl(CustomScoreboardFeature.class, "abbreviateNumbers", "getAbbreviateNumbers()Z", 0),
         new PropertyReference1Impl(CustomScoreboardFeature.class, "hideScores", "getHideScores()Z", 0),
         new PropertyReference1Impl(CustomScoreboardFeature.class, "themeColors", "getThemeColors()Z", 0),
         new PropertyReference1Impl(CustomScoreboardFeature.class, "lineAlignment", "getLineAlignment()I", 0),
         new PropertyReference1Impl(CustomScoreboardFeature.class, "font", "getFont()I", 0),
         new PropertyReference1Impl(CustomScoreboardFeature.class, "fontSize", "getFontSize()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(CustomScoreboardFeature.class, "lineSpacing", "getLineSpacing()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(CustomScoreboardFeature.class, "padding", "getPadding()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(CustomScoreboardFeature.class, "minWidth", "getMinWidth()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(CustomScoreboardFeature.class, "textShadow", "getTextShadow()Z", 0),
         new PropertyReference1Impl(CustomScoreboardFeature.class, "backgroundOpacity", "getBackgroundOpacity()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(CustomScoreboardFeature.class, "blur", "getBlur()Z", 0),
         new PropertyReference1Impl(CustomScoreboardFeature.class, "cornerRadius", "getCornerRadius()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(CustomScoreboardFeature.class, "border", "getBorder()I", 0),
         new PropertyReference1Impl(CustomScoreboardFeature.class, "shadow", "getShadow()Z", 0),
         new PropertyReference1Impl(CustomScoreboardFeature.class, "shadowSize", "getShadowSize()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(CustomScoreboardFeature.class, "shadowOpacity", "getShadowOpacity()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(CustomScoreboardFeature.class, "animations", "getAnimations()Z", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      String[] strs = new String[]{"Left", "Center", "Right"};
      labelArray = strs;
      CustomScoreboardFeature customScoreboardFeature = INSTANCE;
      FeatureBase featureBase = INSTANCE;
      String[] strs2 = new String[]{"Original", "Custom", "Nebula"};
      titleModeDelegate = (DropdownSetting)customScoreboardFeature.transformContext(
         FeatureBase.selectorSettingWithDefaults(
            featureBase,
            0,
            "Title",
            "Keep the server's title, write your own or show the Nebula logo",
            strs2,
            ((kotlin.jvm.functions.Function0) CustomScoreboardFeature::isInactiveSecondary),
            null,
            32,
            null
         )
      );
      titleAlignmentDelegate = (DropdownSetting)INSTANCE.transformContext(
         FeatureBase.selectorSettingWithDefaults(INSTANCE, 1, "Title Alignment", null, labelArray, ((kotlin.jvm.functions.Function0) CustomScoreboardFeature::isInactiveFallback), null, 36, null)
      );
      customScoreboardFeature = INSTANCE;
      featureBase = INSTANCE;
      String[] strs3 = new String[]{"Show", "Hide ID", "Hide Line"};
      serverIdDelegate = (DropdownSetting)customScoreboardFeature.transformContext(
         FeatureBase.selectorSettingWithDefaults(featureBase, 1, "Server ID", null, strs3, ((kotlin.jvm.functions.Function0) CustomScoreboardFeature::isInactiveFinal), null, 36, null)
      );
      customScoreboardFeature = INSTANCE;
      featureBase = INSTANCE;
      String[] strs4 = new String[]{"Original", "Custom", "Hide"};
      footerDelegate = (DropdownSetting)customScoreboardFeature.transformContext(
         FeatureBase.selectorSettingWithDefaults(featureBase, 1, "Footer", null, strs4, ((kotlin.jvm.functions.Function0) CustomScoreboardFeature::isInactiveLocal), null, 36, null)
      );
      footerAlignmentDelegate = (DropdownSetting)INSTANCE.transformContext(
         FeatureBase.selectorSettingWithDefaults(INSTANCE, 1, "Footer Alignment", null, labelArray, ((kotlin.jvm.functions.Function0) CustomScoreboardFeature::isInactivePrimary), null, 36, null)
      );
      customScoreboardFeature = INSTANCE;
      featureBase = INSTANCE;
      String[] strs5 = new String[]{"Keep", "Dividers", "Remove"};
      blankLinesDelegate = (DropdownSetting)customScoreboardFeature.transformContext(
         FeatureBase.selectorSettingWithDefaults(
            featureBase, 1, "Blank Lines", "Hypixel separates sections with blank lines", strs5, ((kotlin.jvm.functions.Function0) CustomScoreboardFeature::isInactiveShared), null, 32, null
         )
      );
      lineAlignmentDelegate = (DropdownSetting)INSTANCE.transformContext(
         FeatureBase.selectorSettingWithDefaults(INSTANCE, 0, "Line Alignment", null, labelArray, ((kotlin.jvm.functions.Function0) CustomScoreboardFeature::isInactiveDeferred), null, 36, null)
      );
      customScoreboardFeature = INSTANCE;
      featureBase = INSTANCE;
      String[] strs6 = new String[]{"Nebula", "Minecraft"};
      fontDelegate = (DropdownSetting)customScoreboardFeature.transformContext(
         FeatureBase.selectorSettingWithDefaults(featureBase, 0, "Font", null, strs6, ((kotlin.jvm.functions.Function0) CustomScoreboardFeature::isInactiveDerived), null, 36, null)
      );
      customScoreboardFeature = INSTANCE;
      featureBase = INSTANCE;
      String[] strs7 = new String[]{"None", "Subtle", "Accent", "Gradient"};
      borderDelegate = (DropdownSetting)customScoreboardFeature.transformContext(
         FeatureBase.selectorSettingWithDefaults(featureBase, 1, "Border", null, strs7, ((kotlin.jvm.functions.Function0) CustomScoreboardFeature::isInactiveGrouped), null, 36, null)
      );
      INSTANCE.updateState();
   }

   public static final boolean isInactiveMerged() {
      return !INSTANCE.getEnabled();
   }

   private Number getShadowOpacity() {
      return (Number)shadowOpacitySetting.getValueDelegate(this, DELEGATED_PROPERTIES[27]);
   }


   public static enum Mode {
      Original,
      Custom,
      Hide;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());


      public static EnumEntries getEntries() {
         return ENTRIES;
      }
   }

   public static enum Direction {
      Left,
      Center,
      Right;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());


      public static EnumEntries getEntries() {
         return ENTRIES;
      }
   }

   public static enum ModePrimary {
      Original,
      Custom,
      Nebula;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());


      public static EnumEntries getEntries() {
         return ENTRIES;
      }
   }

   public static enum NebulaOption {
      Nebula,
      Minecraft;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());


      public static EnumEntries getEntries() {
         return ENTRIES;
      }
   }

   public static enum KeepOption {
      Keep,
      Dividers,
      Remove;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());


      public static EnumEntries getEntries() {
         return ENTRIES;
      }
   }

   public static enum ShowOption {
      Show,
      HideId,
      HideLine;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());


      public static EnumEntries getEntries() {
         return ENTRIES;
      }
   }

   public static enum NoneOption {
      None,
      Subtle,
      Accent,
      Gradient;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());


      public static EnumEntries getEntries() {
         return ENTRIES;
      }
   }

   public static final class Style {
      public final CustomScoreboardFeature.ModePrimary modePrimary;
      public final String label;
      public final CustomScoreboardFeature.Direction direction;
      public final boolean enabled;
      public final CustomScoreboardFeature.ShowOption showOption;
      public final CustomScoreboardFeature.Mode mode;
      public final String labelPrimary;
      public final CustomScoreboardFeature.Direction directionPrimary;
      public final CustomScoreboardFeature.KeepOption keepOption;
      public final boolean enabledPrimary;
      public final boolean enabledSecondary;
      public final boolean enabledFallback;
      public final CustomScoreboardFeature.Direction directionSecondary;
      public final CustomScoreboardFeature.NebulaOption nebulaOption;
      public final float ratio;
      public final float ratioPrimary;
      public final float ratioSecondary;
      public final float ratioFallback;
      public final boolean enabledExtra;
      public final float ratioExtra;
      public final boolean enabledAux;
      public final float ratioAux;
      public final CustomScoreboardFeature.NoneOption noneOption;
      public final boolean enabledNext;
      public final float ratioNext;
      public final float ratioAlt;
      public final boolean enabledAlt;
      public static final int COUNT = 0;

      public final float getRatioFallback() {
         return this.ratioFallback;
      }

      public final float getRatioAlt() {
         return this.ratioAlt;
      }

      public final float getRatioExtra() {
         return this.ratioExtra;
      }

      public final boolean isEnabledAlt() {
         return this.enabledAlt;
      }

      public final boolean isEnabledSecondary() {
         return this.enabledSecondary;
      }

      public final String getLabelPrimary() {
         return this.labelPrimary;
      }

      public final String getLabel() {
         return this.label;
      }

      public final CustomScoreboardFeature.NoneOption getNoneOption() {
         return this.noneOption;
      }

      public final boolean isEnabledNext() {
         return this.enabledNext;
      }

      public final float getRatioNext() {
         return this.ratioNext;
      }

      public final CustomScoreboardFeature.KeepOption getKeepOption() {
         return this.keepOption;
      }

      public final CustomScoreboardFeature.NebulaOption getNebulaOption() {
         return this.nebulaOption;
      }

      public final CustomScoreboardFeature.ShowOption getShowOption() {
         return this.showOption;
      }

      public final CustomScoreboardFeature.Mode getMode() {
         return this.mode;
      }

      public final float getRatioPrimary() {
         return this.ratioPrimary;
      }

      public final float getRatio() {
         return this.ratio;
      }

      public final float getRatioSecondary() {
         return this.ratioSecondary;
      }

      public final boolean isEnabledPrimary() {
         return this.enabledPrimary;
      }

      public final CustomScoreboardFeature.Direction getDirectionSecondary() {
         return this.directionSecondary;
      }

      public final CustomScoreboardFeature.Direction getDirectionPrimary() {
         return this.directionPrimary;
      }

      public final CustomScoreboardFeature.Direction getDirection() {
         return this.direction;
      }

      public final boolean isEnabledExtra() {
         return this.enabledExtra;
      }

      public final float getRatioAux() {
         return this.ratioAux;
      }

      public final boolean isEnabledAux() {
         return this.enabledAux;
      }

      public final CustomScoreboardFeature.ModePrimary getModePrimary() {
         return this.modePrimary;
      }

      public Style() {
         this(
            null,
            null,
            null,
            false,
            null,
            null,
            null,
            null,
            null,
            false,
            false,
            false,
            null,
            null,
            0.0F,
            0.0F,
            0.0F,
            0.0F,
            false,
            0.0F,
            false,
            0.0F,
            null,
            false,
            0.0F,
            0.0F,
            false,
            134217727,
            null
         );
      }

      public Style(
         CustomScoreboardFeature.ModePrimary modePrimary2,
         String str,
         CustomScoreboardFeature.Direction direction2,
         boolean flag,
         CustomScoreboardFeature.ShowOption showOption2,
         CustomScoreboardFeature.Mode mode2,
         String str2,
         CustomScoreboardFeature.Direction direction3,
         CustomScoreboardFeature.KeepOption keepOption2,
         boolean flag2,
         boolean flag3,
         boolean flag4,
         CustomScoreboardFeature.Direction direction4,
         CustomScoreboardFeature.NebulaOption nebulaOption2,
         float floatVal,
         float floatVal2,
         float floatVal3,
         float floatVal4,
         boolean flag5,
         float floatVal5,
         boolean flag6,
         float floatVal6,
         CustomScoreboardFeature.NoneOption noneOption2,
         boolean flag7,
         float floatVal7,
         float floatVal8,
         boolean flag8,
         int idx,
         DefaultConstructorMarker defaultMarker
      ) {
         if ((idx & 1) != 0) {
            modePrimary2 = CustomScoreboardFeature.ModePrimary.Nebula;
         }

         if ((idx & 2) != 0) {
            str = "";
         }

         if ((idx & 4) != 0) {
            direction2 = CustomScoreboardFeature.Direction.Center;
         }

         if ((idx & 8) != 0) {
            flag = false;
         }

         if ((idx & 16) != 0) {
            showOption2 = CustomScoreboardFeature.ShowOption.HideId;
         }

         if ((idx & 32) != 0) {
            mode2 = CustomScoreboardFeature.Mode.Custom;
         }

         if ((idx & 64) != 0) {
            str2 = "&lNebula Client";
         }

         if ((idx & 128) != 0) {
            direction3 = CustomScoreboardFeature.Direction.Center;
         }

         if ((idx & 256) != 0) {
            keepOption2 = CustomScoreboardFeature.KeepOption.Dividers;
         }

         if ((idx & 512) != 0) {
            flag2 = true;
         }

         if ((idx & 1024) != 0) {
            flag3 = true;
         }

         if ((idx & 2048) != 0) {
            flag4 = false;
         }

         if ((idx & 4096) != 0) {
            direction4 = CustomScoreboardFeature.Direction.Left;
         }

         if ((idx & 8192) != 0) {
            nebulaOption2 = CustomScoreboardFeature.NebulaOption.Nebula;
         }

         if ((idx & 16384) != 0) {
            floatVal = 12.0F;
         }

         if ((idx & 32768) != 0) {
            floatVal2 = 1.0F;
         }

         if ((idx & 65536) != 0) {
            floatVal3 = 10.0F;
         }

         if ((idx & 131072) != 0) {
            floatVal4 = 200.0F;
         }

         if ((idx & 262144) != 0) {
            flag5 = false;
         }

         if ((idx & 524288) != 0) {
            floatVal5 = 0.55F;
         }

         if ((idx & 1048576) != 0) {
            flag6 = true;
         }

         if ((idx & 2097152) != 0) {
            floatVal6 = 6.0F;
         }

         if ((idx & 4194304) != 0) {
            noneOption2 = CustomScoreboardFeature.NoneOption.Subtle;
         }

         if ((idx & 8388608) != 0) {
            flag7 = true;
         }

         if ((idx & 16777216) != 0) {
            floatVal7 = 12.0F;
         }

         if ((idx & 33554432) != 0) {
            floatVal8 = 0.5F;
         }

         if ((idx & 67108864) != 0) {
            flag8 = true;
         }

         this(
            modePrimary2,
            str,
            direction2,
            flag,
            showOption2,
            mode2,
            str2,
            direction3,
            keepOption2,
            flag2,
            flag3,
            flag4,
            direction4,
            nebulaOption2,
            floatVal,
            floatVal2,
            floatVal3,
            floatVal4,
            flag5,
            floatVal5,
            flag6,
            floatVal6,
            noneOption2,
            flag7,
            floatVal7,
            floatVal8,
            flag8
         );
      }

      public Style(
         CustomScoreboardFeature.ModePrimary modePrimary2,
         String label2,
         CustomScoreboardFeature.Direction direction2,
         boolean enabled2,
         CustomScoreboardFeature.ShowOption showOption2,
         CustomScoreboardFeature.Mode mode2,
         String labelPrimary2,
         CustomScoreboardFeature.Direction directionPrimary2,
         CustomScoreboardFeature.KeepOption keepOption2,
         boolean enabledPrimary2,
         boolean enabledSecondary2,
         boolean enabledFallback2,
         CustomScoreboardFeature.Direction directionSecondary2,
         CustomScoreboardFeature.NebulaOption nebulaOption2,
         float ratio2,
         float ratioPrimary2,
         float ratioSecondary2,
         float ratioFallback2,
         boolean enabledExtra2,
         float ratioExtra2,
         boolean enabledAux2,
         float ratioAux2,
         CustomScoreboardFeature.NoneOption noneOption2,
         boolean enabledNext2,
         float ratioNext2,
         float ratioAlt2,
         boolean enabledAlt2
      ) {
         super();
         this.modePrimary = modePrimary2;
         this.label = label2;
         this.direction = direction2;
         this.enabled = enabled2;
         this.showOption = showOption2;
         this.mode = mode2;
         this.labelPrimary = labelPrimary2;
         this.directionPrimary = directionPrimary2;
         this.keepOption = keepOption2;
         this.enabledPrimary = enabledPrimary2;
         this.enabledSecondary = enabledSecondary2;
         this.enabledFallback = enabledFallback2;
         this.directionSecondary = directionSecondary2;
         this.nebulaOption = nebulaOption2;
         this.ratio = ratio2;
         this.ratioPrimary = ratioPrimary2;
         this.ratioSecondary = ratioSecondary2;
         this.ratioFallback = ratioFallback2;
         this.enabledExtra = enabledExtra2;
         this.ratioExtra = ratioExtra2;
         this.enabledAux = enabledAux2;
         this.ratioAux = ratioAux2;
         this.noneOption = noneOption2;
         this.enabledNext = enabledNext2;
         this.ratioNext = ratioNext2;
         this.ratioAlt = ratioAlt2;
         this.enabledAlt = enabledAlt2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof CustomScoreboardFeature.Style)) {
            return false;
         } else {
            CustomScoreboardFeature.Style style = (CustomScoreboardFeature.Style)other;
            if (this.modePrimary != style.modePrimary) {
               return false;
            } else if (!Objects.equals(this.label, style.label)) {
               return false;
            } else if (this.direction != style.direction) {
               return false;
            } else if (this.enabled != style.enabled) {
               return false;
            } else if (this.showOption != style.showOption) {
               return false;
            } else if (this.mode != style.mode) {
               return false;
            } else if (!Objects.equals(this.labelPrimary, style.labelPrimary)) {
               return false;
            } else if (this.directionPrimary != style.directionPrimary) {
               return false;
            } else if (this.keepOption != style.keepOption) {
               return false;
            } else if (this.enabledPrimary != style.enabledPrimary) {
               return false;
            } else if (this.enabledSecondary != style.enabledSecondary) {
               return false;
            } else if (this.enabledFallback != style.enabledFallback) {
               return false;
            } else if (this.directionSecondary != style.directionSecondary) {
               return false;
            } else if (this.nebulaOption != style.nebulaOption) {
               return false;
            } else if (Float.compare(this.ratio, style.ratio) != 0) {
               return false;
            } else if (Float.compare(this.ratioPrimary, style.ratioPrimary) != 0) {
               return false;
            } else if (Float.compare(this.ratioSecondary, style.ratioSecondary) != 0) {
               return false;
            } else if (Float.compare(this.ratioFallback, style.ratioFallback) != 0) {
               return false;
            } else if (this.enabledExtra != style.enabledExtra) {
               return false;
            } else if (Float.compare(this.ratioExtra, style.ratioExtra) != 0) {
               return false;
            } else if (this.enabledAux != style.enabledAux) {
               return false;
            } else if (Float.compare(this.ratioAux, style.ratioAux) != 0) {
               return false;
            } else if (this.noneOption != style.noneOption) {
               return false;
            } else if (this.enabledNext != style.enabledNext) {
               return false;
            } else if (Float.compare(this.ratioNext, style.ratioNext) != 0) {
               return false;
            } else {
               return !(Float.compare(this.ratioAlt, style.ratioAlt) != 0) && (this.enabledAlt == style.enabledAlt);
            }
         }
      }

      @Override
      public String toString() {
         boolean enabledAlt2 = this.enabledAlt;
         float ratioAlt2 = this.ratioAlt;
         float ratioNext2 = this.ratioNext;
         boolean enabledNext2 = this.enabledNext;
         CustomScoreboardFeature.NoneOption noneOption2 = this.noneOption;
         float ratioAux2 = this.ratioAux;
         boolean enabledAux2 = this.enabledAux;
         float ratioExtra2 = this.ratioExtra;
         boolean enabledExtra2 = this.enabledExtra;
         float ratioFallback2 = this.ratioFallback;
         float ratioSecondary2 = this.ratioSecondary;
         float ratioPrimary2 = this.ratioPrimary;
         float ratio2 = this.ratio;
         CustomScoreboardFeature.NebulaOption nebulaOption2 = this.nebulaOption;
         CustomScoreboardFeature.Direction directionSecondary2 = this.directionSecondary;
         boolean enabledFallback2 = this.enabledFallback;
         boolean enabledSecondary2 = this.enabledSecondary;
         boolean enabledPrimary2 = this.enabledPrimary;
         CustomScoreboardFeature.KeepOption keepOption2 = this.keepOption;
         CustomScoreboardFeature.Direction directionPrimary2 = this.directionPrimary;
         String labelPrimary2 = this.labelPrimary;
         CustomScoreboardFeature.Mode mode2 = this.mode;
         CustomScoreboardFeature.ShowOption showOption2 = this.showOption;
         boolean enabled2 = this.enabled;
         CustomScoreboardFeature.Direction direction2 = this.direction;
         String label2 = this.label;
         CustomScoreboardFeature.ModePrimary modePrimary2 = this.modePrimary;
         return "Style(titleMode="
            + modePrimary2
            + ", customTitle="
            + label2
            + ", titleAlignment="
            + direction2
            + ", titleDivider="
            + enabled2
            + ", serverId="
            + showOption2
            + ", footer="
            + mode2
            + ", footerText="
            + labelPrimary2
            + ", footerAlignment="
            + directionPrimary2
            + ", blankLines="
            + keepOption2
            + ", abbreviateNumbers="
            + enabledPrimary2
            + ", hideScores="
            + enabledSecondary2
            + ", themeColors="
            + enabledFallback2
            + ", lineAlignment="
            + directionSecondary2
            + ", font="
            + nebulaOption2
            + ", fontSize="
            + ratio2
            + ", lineSpacing="
            + ratioPrimary2
            + ", padding="
            + ratioSecondary2
            + ", minWidth="
            + ratioFallback2
            + ", textShadow="
            + enabledExtra2
            + ", backgroundOpacity="
            + ratioExtra2
            + ", blur="
            + enabledAux2
            + ", cornerRadius="
            + ratioAux2
            + ", border="
            + noneOption2
            + ", shadow="
            + enabledNext2
            + ", shadowSize="
            + ratioNext2
            + ", shadowOpacity="
            + ratioAlt2
            + ", animations="
            + enabledAlt2
            + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.modePrimary.hashCode();
         idx = idx * 31 + this.label.hashCode();
         idx = idx * 31 + this.direction.hashCode();
         idx = idx * 31 + Boolean.hashCode(this.enabled);
         idx = idx * 31 + this.showOption.hashCode();
         idx = idx * 31 + this.mode.hashCode();
         idx = idx * 31 + this.labelPrimary.hashCode();
         idx = idx * 31 + this.directionPrimary.hashCode();
         idx = idx * 31 + this.keepOption.hashCode();
         idx = idx * 31 + Boolean.hashCode(this.enabledPrimary);
         idx = idx * 31 + Boolean.hashCode(this.enabledSecondary);
         idx = idx * 31 + Boolean.hashCode(this.enabledFallback);
         idx = idx * 31 + this.directionSecondary.hashCode();
         idx = idx * 31 + this.nebulaOption.hashCode();
         idx = idx * 31 + Float.hashCode(this.ratio);
         idx = idx * 31 + Float.hashCode(this.ratioPrimary);
         idx = idx * 31 + Float.hashCode(this.ratioSecondary);
         idx = idx * 31 + Float.hashCode(this.ratioFallback);
         idx = idx * 31 + Boolean.hashCode(this.enabledExtra);
         idx = idx * 31 + Float.hashCode(this.ratioExtra);
         idx = idx * 31 + Boolean.hashCode(this.enabledAux);
         idx = idx * 31 + Float.hashCode(this.ratioAux);
         idx = idx * 31 + this.noneOption.hashCode();
         idx = idx * 31 + Boolean.hashCode(this.enabledNext);
         idx = idx * 31 + Float.hashCode(this.ratioNext);
         idx = idx * 31 + Float.hashCode(this.ratioAlt);
         return idx * 31 + Boolean.hashCode(this.enabledAlt);
      }

      public final boolean isEnabled() {
         return this.enabled;
      }

      public final boolean isEnabledFallback() {
         return this.enabledFallback;
      }
   }

   public final static class ScoreboardHudComposables {
      public static final CustomScoreboardFeature.ScoreboardHudComposables INSTANCE = new CustomScoreboardFeature.ScoreboardHudComposables();
      public static Function2 function = ComposableLambdaKt.composableLambdaInstance(2118865961, false, ((kotlin.jvm.functions.Function2) (composer, number) -> CustomScoreboardFeature.ScoreboardHudComposables.composeContent((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public static final Unit composeContent(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            CustomScoreboardView.renderSectionPrimary(composer, 0);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }

      public final Function2 getFunction() {
         return function;
      }
   }
}
