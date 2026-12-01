package zip.nebula.client.feature.visuals.hud;

import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.layout.ContentScale;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.style.TextAlign;
import androidx.compose.ui.text.style.TextOverflow;
import androidx.compose.ui.unit.TextUnitKt;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.ranges.RangesKt;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.hud.layout.HudResizeLayout;
import zip.nebula.client.ui.image.AnimatedImageAsset;
import zip.nebula.client.ui.image.AnimatedImageView;
import zip.nebula.client.ui.theme.ThemeColors;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationUnit;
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
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.StringListSetting;
import zip.nebula.client.config.setting.TextSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.general.VisualsModule;
import zip.nebula.client.ui.hud.layout.HudLayout;
import zip.nebula.client.ui.hud.layout.HudLayoutRegistry;
import zip.nebula.client.ui.hud.core.HudPanelEntry;
public final class CustomGifHudFeature implements FeatureBase, SettingsOwner {
   public static final CustomGifHudFeature INSTANCE = new CustomGifHudFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory customGifHudCategory = ConfigManager.getOrCreateCategoryWithDefaults(VisualsModule.INSTANCE.getConfigManager(), "Custom GIF HUD", null, 2, null);
   public static final List items = new ArrayList();
   public static final List itemsPrimary = CollectionsKt.listOf(INSTANCE.getOther());
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Show Custom GIF HUD", null, null, ((kotlin.jvm.functions.Function1) boolVal -> CustomGifHudFeature.onEnabled(((java.lang.Boolean) boolVal).booleanValue())), 12, null
   );
   public static final StringListSetting sourcesDelegate = INSTANCE.stringListSetting(
      CollectionsKt.listOf("https://cdn.nebulaclient.net/public/modules/Visuals/assets/konata.gif"),
      "GIF Source",
      "One HUD per entry. Direct image/GIF URL, absolute file path, or path relative to .minecraft/Nebula/Visuals",
      Integer.MAX_VALUE,
      1024,
      ((kotlin.jvm.functions.Function0) CustomGifHudFeature::isInactiveFallback),
      ((kotlin.jvm.functions.Function1) list -> CustomGifHudFeature.onItems((java.util.List) list))
   );
   public static final ActionSetting reloadGifsSetting = FeatureBase.buttonSettingWithDefaults(
      INSTANCE,
      ((kotlin.jvm.functions.Function0) () -> { ((CustomGifHudFeature)(INSTANCE)).updateState(); return kotlin.Unit.INSTANCE; }),
      "Reload GIFs",
      "Reloads every image or GIF source",
      null,
      ((kotlin.jvm.functions.Function0) CustomGifHudFeature::isInactive),
      null,
      40,
      null
   );
   public static final SliderSetting widthSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 128, "Max Width", null, 8, 2000, 0, null, ((kotlin.jvm.functions.Function0) CustomGifHudFeature::isInactivePrimary), null, 356, null
   );
   public static final SliderSetting heightSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 128, "Max Height", null, 8, 2000, 0, null, ((kotlin.jvm.functions.Function0) CustomGifHudFeature::isInactiveSecondary), null, 356, null
   );


   public static final Unit onItems(List list) {
      INSTANCE.applyCount(list.size());
      if (INSTANCE.getEnabled()) {
         INSTANCE.applyItems(list);
      }

      return Unit.INSTANCE;
   }

   public final Number getWidth() {
      return (Number)widthSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }

   private List getSources() {
      return (List)sourcesDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }


   public final void updateState() {
      Iterable sources = this.getSources();
      int idx = 0;

      for (Object item : sources) {
         int index = idx++;
         if (index < 0) {
            CollectionsKt.throwIndexOverflow();
         }

         String str = (String)item;
         ((CustomImageHudController)items.get(index)).applyLabel(str);
      }
   }



   public final Number getHeight() {
      return (Number)heightSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }

   private HudPanelEntry getOther() {
      int count = items.size();
      CustomImageHudController customImageHudController = new CustomImageHudController(count + 1);
      items.add(customImageHudController);
      int idx = count % 8;
      return new HudPanelEntry(count == 0 ? "Custom GIF" : "Custom GIF #" + customImageHudController.getCount(), "Custom GIF #" + customImageHudController.getCount(), ((kotlin.jvm.functions.Function0) () -> CustomGifHudFeature.matchesCount(count)), count == 0 ? null : new HudLayout(0.03F + 0.04F * (float)idx, 0.05F + 0.07F * (float)idx, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 124, null), ComposableLambdaKt.composableLambdaInstance(-1544651465, true, ((kotlin.jvm.functions.Function2) (composer, number) -> CustomGifHudFeature.composeContent(customImageHudController, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue()))));
   }

   private boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   public static final boolean matchesCount(int idx) {
      return INSTANCE.getEnabled() && idx < INSTANCE.getSources().size();
   }

   public static final Unit composeContent(CustomImageHudController customImageHudController, Composer composer, int idx) {
      if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
         CustomHudImageView.renderSection(customImageHudController, composer, 0);
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   private void applyCount(int idx) {
      while (items.size() < idx) {
         HudPanelEntry other = this.getOther();
         if (!this.hasRequiredRole()) {
            HudLayoutRegistry.INSTANCE.processHudPanelAlt((HudPanelEntry)CollectionsKt.first(this.getFeatureSettings()), other);
         }
      }
   }

   public static final boolean isInactive() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean isInactivePrimary() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean isInactiveSecondary() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean isInactiveFallback() {
      return !INSTANCE.getEnabled();
   }

   private void applyItems(List list) {
      Iterable iterable = items;
      int idx = 0;

      for (Object item : iterable) {
         int index = idx++;
         if (index < 0) {
            CollectionsKt.throwIndexOverflow();
         }

         CustomImageHudController customImageHudController = (CustomImageHudController)item;
         String orNull = (String)CollectionsKt.getOrNull(list, index);
         if (orNull == null) {
            customImageHudController.updateState();
         } else if (!Objects.equals(orNull, customImageHudController.getLabel())) {
            customImageHudController.applyLabel(orNull);
         }
      }
   }


   @Override
   public SettingCategory getSettingCategory() {
      return customGifHudCategory;
   }


   public static final Unit onEnabled(boolean flag) {
      if (flag) {
         INSTANCE.updateState();
      } else {
         INSTANCE.updateStatePrimary();
      }

      return Unit.INSTANCE;
   }










   public final void updateStatePrimary() {
      Iterable iterable = items;

      for (Object item : iterable) {
         CustomImageHudController customImageHudController = (CustomImageHudController)item;
         customImageHudController.updateState();
      }
   }

   @Override
   public List getFeatureSettings() {
      return itemsPrimary;
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(CustomGifHudFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(CustomGifHudFeature.class, "sources", "getSources()Ljava/util/List;", 0),
         new PropertyReference1Impl(CustomGifHudFeature.class, "reloadButton", "getReloadButton()Lkotlin/jvm/functions/Function0;", 0),
         new PropertyReference1Impl(CustomGifHudFeature.class, "width", "getWidth()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(CustomGifHudFeature.class, "height", "getHeight()Ljava/lang/Number;", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
   }

    public static final class CustomHudImageView {
       @Composable
       @ComposableTarget(
          applier = "androidx.compose.ui.UiComposable"
       )
       public static final void renderSection(CustomImageHudController customImageHudController, Composer composer2, int idx) {
          composer2 = composer2.startRestartGroup(1756932786);
          int index = idx;
          if ((idx & 6) == 0) {
             index = idx | (((idx & 8) == 0 ? composer2.changed(customImageHudController) : composer2.changedInstance(customImageHudController)) ? 4 : 2);
          }

          if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
             AnimatedImageAsset uiState = customImageHudController.getUiState();
             String uiStatePrimary = customImageHudController.getUiStatePrimary();
             Number width = CustomGifHudFeature.INSTANCE.getWidth();
             Number height = CustomGifHudFeature.INSTANCE.getHeight();
             boolean flag = composer2.changed(uiState) | composer2.changed(width) | composer2.changed(height);
             Object obj = composer2.rememberedValue();
             Object item;
             if (!flag && obj != Composer.Companion.getEmpty()) {
                item = obj;
             } else {
                if (uiState == null) {
                   item = TuplesKt.to(CustomGifHudFeature.INSTANCE.getWidth().doubleValue(), CustomGifHudFeature.INSTANCE.getHeight().doubleValue());
                } else {
                   double value = CustomGifHudFeature.INSTANCE.getWidth().doubleValue();
                   double value2 = CustomGifHudFeature.INSTANCE.getHeight().doubleValue();
                   double value3 = RangesKt.coerceAtLeast(Math.min(value / (double)uiState.getWidth(), value2 / (double)uiState.getHeight()), 0.001);
                   item = TuplesKt.to((double)uiState.getWidth() * value3, (double)uiState.getHeight() * value3);
                }

                Pair pair = (Pair)item;
                composer2.updateRememberedValue(pair);
                item = pair;
             }

             Pair pair2 = (Pair)item;
             HudResizeLayout.hudResizeContainer(
                null,
                Alignment.Companion.getCenter(),
                ComposableLambdaKt.rememberComposableLambda(-13914550, true, ((kotlin.jvm.functions.Function3) (boxScope, composer, number) -> CustomHudImageView.composeContent(pair2, uiState, customImageHudController, uiStatePrimary, (androidx.compose.foundation.layout.BoxScope) boxScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54),
                composer2,
                432,
                1
             );
          } else {
             composer2.skipToGroupEnd();
          }

          ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
          if (scopeUpdateScope != null) {
             scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> CustomHudImageView.composeContent(customImageHudController, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
          }
       }

       public static final Unit onCustomImageHudController(CustomImageHudController customImageHudController, AnimatedImageAsset animatedImageAsset, Exception ex) {
          customImageHudController.applyContext(animatedImageAsset, ex);
          return Unit.INSTANCE;
       }

       @Composable
       @ComposableTarget(
          applier = "androidx.compose.ui.UiComposable"
       )
       public static final Unit composeContent(Pair pair, AnimatedImageAsset animatedImageAsset, CustomImageHudController customImageHudController, String str, BoxScope boxScope, Composer composer, int idx) {
          if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
             Modifier Companion = Modifier.Companion;
             double value = ((Number)pair.getFirst()).doubleValue();
             boolean flag = false;
             float dpSize = ComposeUnits.dp((float)value + 0.0F);
             value = ((Number)pair.getSecond()).doubleValue();
             flag = false;
             Modifier modifier = ComposeLayout.sizeWH(Companion, dpSize, ComposeUnits.dp((float)value + 0.0F));
             Alignment center = Alignment.Companion.getCenter();
             byte sizeDp = 48;
             flag = false;
             MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(center, flag);
             ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier);
             BoxScope boxScope2 = BoxScopeInstance.INSTANCE;
             if (animatedImageAsset == null) {
                composer.startReplaceGroup(494468292);
                Companion = ComposeGraphics.backgroundDefault(boxScope2.matchParentSize(Modifier.Companion), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.scrim(composer, 6), 0.5F), null, 2);
                byte sizeDp2 = 8;
                Modifier modifier3 = ComposeLayout.paddingAll(Companion, ComposeUnits.dp((float)sizeDp2));
                Alignment center2 = Alignment.Companion.getCenter();
                byte sizeDp3 = 48;
                boolean matched = false;
                MeasurePolicy measurePolicy2 = BoxKt.maybeCachedBoxMeasurePolicy(center2, matched);
                ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy2, modifier3);
                String text = str;
                if (str == null) {
                   text = "Loading image...";
                }

                String text2 = text;
                long color = ThemeColors.INSTANCE.hudTextPrimary(composer, 6);
                long sp = TextUnitKt.getSp(10);
                int index = ComposeGraphics.textAlignCenter();
                int index2 = ComposeGraphics.textOverflowEllipsis();
                ComposeUiReflectBridge.TextKt_Text__4IGK_g(
                   text2,
                   null,
                   color,
                   sp,
                   null,
                   null,
                   null,
                   0L,
                   null,
                   ComposeGraphics.textAlignBox(index),
                   0L,
                   index2,
                   false,
                   6,
                   0,
                   null,
                   null,
                   composer,
                   3072,
                   3120,
                   120306
                );
                composer.endNode();
                composer.endReplaceGroup();
             } else {
                composer.startReplaceGroup(494167189);
                AnimatedImageAsset animatedImageAsset2 = animatedImageAsset;
                String text3 = "Custom HUD image";
                Modifier modifier5 = boxScope2.matchParentSize(Modifier.Companion);
                Object obj = null;
                Object item = null;
                boolean matched2 = composer.changedInstance(customImageHudController) | composer.changedInstance(animatedImageAsset);
                Object cachedValue = composer.rememberedValue();
                Object item2;
                if (!matched2 && cachedValue != Composer.Companion.getEmpty()) {
                   item2 = cachedValue;
                } else {
                   Object item3 = null;
                   Object item4 = null;
                   Modifier modifier6 = modifier5;
                   String text4 = "Custom HUD image";
                   Function1 callback = ex -> CustomHudImageView.onCustomImageHudController(customImageHudController, animatedImageAsset, (java.lang.Exception) ex);
                   animatedImageAsset2 = animatedImageAsset;
                   text3 = text4;
                   modifier5 = modifier6;
                   obj = item4;
                   item = item3;
                   composer.updateRememberedValue(callback);
                   item2 = callback;
                }

                AnimatedImageView.renderSection(
                   animatedImageAsset2, text3, modifier5, (Alignment)obj, (ContentScale)item, (Function1)item2, composer, 48 | AnimatedImageAsset.STABILITY_FLAGS, 24
                );
                composer.endReplaceGroup();
             }

             composer.endNode();
          } else {
             composer.skipToGroupEnd();
          }

          return Unit.INSTANCE;
       }

       public static final Unit composeContent(CustomImageHudController customImageHudController, int idx, Composer composer, int changed) {
          renderSection(customImageHudController, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
          return Unit.INSTANCE;
       }
    }
}
