package zip.nebula.client.feature.dungeonutils.room;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.IntState;
import androidx.compose.runtime.MutableIntState;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.SnapshotIntStateKt;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationUnit;
import net.minecraft.sounds.SoundEvents;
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
import zip.nebula.client.module.dungeons.DungeonUtilsModule;
import zip.nebula.client.network.http.HypixelElectionService;
import zip.nebula.client.ui.hud.core.HudPanelEntry;
import zip.nebula.client.ui.hud.overlay.ScreenTitleManager;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.feature.dungeonutils.map.DungeonScoreHud;
public final class ScoreCalculationFeature implements FeatureBase, SettingsOwner {
   public static final ScoreCalculationFeature INSTANCE = new ScoreCalculationFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory scoreCalculationCategory = ConfigManager.getOrCreateCategoryWithDefaults(DungeonUtilsModule.INSTANCE.getConfigManager(), "Score Calculation", null, 2, null);
   public static final List ITEMS = CollectionsKt.listOf(
      new HudPanelEntry("Dungeon Score", ((kotlin.jvm.functions.Function0) ScoreCalculationFeature::shouldCalculationReadyAlt), ((kotlin.jvm.functions.Function0) ScoreCalculationFeature::shouldCalculationReadyExtended), ScoreCalculationFeature.HudContentHolder.INSTANCE.getComposableContent())
   );
   public static final ToggleSetting showScoreHudSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Score HUD", "Shows the dungeon score breakdown on screen.", null, null, 24, null
   );
   public static final MutableState uiState = ComposeStateUtils.mutableStateOf(true);
   public static final ToggleSetting toggleSetting = INSTANCE.toggleSetting(
      true,
      "Advanced Score HUD",
      "Shows the full breakdown. When off, only the total score is shown.",
      ((kotlin.jvm.functions.Function0) ScoreCalculationFeature::shouldCalculationReadyFallback),
      ((kotlin.jvm.functions.Function1) boolVal -> ScoreCalculationFeature.resolveEnabledSecondary(((java.lang.Boolean) boolVal).booleanValue()))
   );
   public static final MutableState secondaryUiState = ComposeStateUtils.mutableStateOf(true);
   public static final ToggleSetting secondaryToggleSetting = INSTANCE.toggleSetting(
      true,
      "HUD Background & Border",
      "Draws the score HUD blur, background, and outer border.",
      ((kotlin.jvm.functions.Function0) ScoreCalculationFeature::shouldCalculationReadyAuxiliary),
      ((kotlin.jvm.functions.Function1) boolVal -> ScoreCalculationFeature.resolveEnabled(((java.lang.Boolean) boolVal).booleanValue()))
   );
   public static final ToggleSetting score300TitleSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "300 Score Title", null, null, null, 28, null);
   public static final ToggleSetting score300MessageSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "300 Score Message", null, null, null, 28, null);
   public static final TextSetting score300MessageTextSetting = FeatureBase.textSettingWithDefaults(
      INSTANCE, "300", "300 Score Message Text", null, 256, ((kotlin.jvm.functions.Function0) ScoreCalculationFeature::shouldCalculationReadySecondary), null, 36, null
   );
   public static final ToggleSetting score270TitleSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "270 Score Title", null, null, null, 28, null);
   public static final ToggleSetting score270MessageSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "270 Score Message", null, null, null, 28, null);
   public static final TextSetting score270MessageTextSetting = FeatureBase.textSettingWithDefaults(
      INSTANCE, "270", "270 Score Message Text", null, 256, ((kotlin.jvm.functions.Function0) ScoreCalculationFeature::shouldCalculationReadyExtra), null, 36, null
   );
   public static final SliderSetting textSizeSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 1.0, "Title Text Size", null, 0.5, 5.0, 1, null, ((kotlin.jvm.functions.Function0) ScoreCalculationFeature::shouldCalculationReady), null, 324, null
   );
   public static final MutableIntState mutableIntState = SnapshotIntStateKt.mutableIntStateOf(0);
   public static final MutableIntState secondaryMutableIntState = SnapshotIntStateKt.mutableIntStateOf(0);
   public static final MutableIntState altMutableIntState = SnapshotIntStateKt.mutableIntStateOf(0);
   public static final MutableIntState fallbackMutableIntState = SnapshotIntStateKt.mutableIntStateOf(0);
   public static final MutableIntState extraMutableIntState = SnapshotIntStateKt.mutableIntStateOf(0);
   public static boolean active;
   public static boolean secondaryActive;

   public static final Unit resolveEnabled(boolean flag) {
      INSTANCE.updateSecondaryUi(flag);
      return Unit.INSTANCE;
   }

   public static final boolean shouldCalculationReady() {
      return !INSTANCE.getScore270Title() && !INSTANCE.getScore300Title();
   }

   private String getScore270MessageText() {
      return (String)score270MessageTextSetting.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
   }

   public final void updateScoreCalculation() {
      this.updateSecondaryMutable(this.getCount());
      this.updateAltMutable(this.getCountExtra());
      this.updateFallbackMutable(this.resolveCount(DungeonTabTracker.INSTANCE.getExtendedMutable()));
      this.updateExtraMutable(this.getCountFallback());
      this.setMutableInt(this.getSecondaryMutable() + this.getAltMutable() + this.getFallbackMutable() + this.getExtraMutable());
      if (this.getMutableInt() >= 300 && !active) {
         active = true;
         secondaryActive = true;
         if (this.getScore300Message()) {
            NebulaChatLogger.valueWithDefaults("/pc " + this.getScore300MessageText(), false, 2, null);
         }

         if (this.getScore300Title()) {
            MinecraftAccessor.getPlayer().playSound(SoundEvents.EXPERIENCE_ORB_PICKUP, 1.0F, 0.5F);
            ScreenTitleManager.showTitleDefault(
               ScreenTitleManager.INSTANCE, this, "300", ScreenTitleManager.TitlePosition.ABOVE, 40, this.getTextSize().floatValue(), 0, false, null, 224, null
            );
         }
      } else if (this.getMutableInt() >= 270 && !secondaryActive) {
         secondaryActive = true;
         if (this.getScore270Message()) {
            NebulaChatLogger.valueWithDefaults("/pc " + this.getScore270MessageText(), false, 2, null);
         }

         if (this.getScore270Title()) {
            MinecraftAccessor.getPlayer().playSound(SoundEvents.EXPERIENCE_ORB_PICKUP, 1.0F, 0.5F);
            ScreenTitleManager.showTitleDefault(
               ScreenTitleManager.INSTANCE, this, "270", ScreenTitleManager.TitlePosition.ABOVE, 40, this.getTextSize().floatValue(), 0, false, null, 224, null
            );
         }
      }
   }


   public final int getCount() {
      float amount = RangesKt.coerceAtMost(DungeonTabTracker.INSTANCE.getFactor(), 1.0F);
      int idx = RangesKt.coerceAtLeast(DungeonTabTracker.INSTANCE.getSecondaryMutable(), 0);
      int index = RangesKt.coerceIn(DungeonTabTracker.INSTANCE.getCount(), 0, idx);
      int index2 = (idx - index) * 10;
      int index3 = (int)((float)80 * RangesKt.coerceIn(amount, 0.0F, 1.0F));
      return RangesKt.coerceIn(20 + index3 - index2 - RangesKt.coerceAtLeast(this.getCountSecondary(), 0), 20, 100);
   }

   public static final boolean shouldCalculationReadySecondary() {
      return !INSTANCE.getScore300Message();
   }

   public final void updateScoreCalculationSecondary() {
      ScreenTitleManager.INSTANCE.removeTitle(this);
      this.setMutableInt(0);
      this.updateSecondaryMutable(0);
      this.updateAltMutable(0);
      this.updateFallbackMutable(0);
      this.updateExtraMutable(0);
      secondaryActive = false;
      active = false;
   }

   public final float getFactor() {
      if (DungeonBossPhaseTracker.INSTANCE.getText().startsWith("M")) {
         return 1.0F;
      } else {
         Integer secondaryUi = DungeonBossPhaseTracker.INSTANCE.getSecondaryUi();
         float amount;
         if (secondaryUi != null && secondaryUi == 0) {
            amount = 0.3F;
         } else {
            byte sizeDp = 1;
            if (secondaryUi != null && secondaryUi == sizeDp) {
               amount = 0.3F;
            } else {
               sizeDp = 2;
               if (secondaryUi != null && secondaryUi == sizeDp) {
                  amount = 0.4F;
               } else {
                  sizeDp = 3;
                  if (secondaryUi != null && secondaryUi == sizeDp) {
                     amount = 0.5F;
                  } else {
                     sizeDp = 4;
                     if (secondaryUi != null && secondaryUi == sizeDp) {
                        amount = 0.6F;
                     } else {
                        sizeDp = 5;
                        if (secondaryUi != null && secondaryUi == sizeDp) {
                           amount = 0.7F;
                        } else {
                           sizeDp = 6;
                           amount = secondaryUi != null && secondaryUi == sizeDp ? 0.85F : 1.0F;
                        }
                     }
                  }
               }
            }
         }

         return amount;
      }
   }


   public final boolean isEzpz() {
      return HypixelElectionService.INSTANCE.matchesEntriesList("EZPZ");
   }

   public final boolean getShowScoreHud() {
      return (Boolean)showScoreHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }



   private int resolveCount() {
      short mask;
      if (DungeonBossPhaseTracker.INSTANCE.getText().startsWith("M")) {
         Integer secondaryUi = DungeonBossPhaseTracker.INSTANCE.getSecondaryUi();
         byte sizeDp = 1;
         if (secondaryUi == null || secondaryUi != sizeDp) {
            sizeDp = 2;
            if (secondaryUi == null || secondaryUi != sizeDp) {
               sizeDp = 3;
               if (secondaryUi == null || secondaryUi != sizeDp) {
                  sizeDp = 4;
                  if (secondaryUi == null || secondaryUi != sizeDp) {
                     sizeDp = 5;
                     if (secondaryUi == null || secondaryUi != sizeDp) {
                        sizeDp = 6;
                        if (secondaryUi != null && secondaryUi == sizeDp) {
                           return 600;
                        }

                        return 840;
                     }
                  }
               }
            }
         }

         mask = 480;
      } else {
         Integer secondaryUi2 = DungeonBossPhaseTracker.INSTANCE.getSecondaryUi();
         if (secondaryUi2 != null && secondaryUi2 == 0) {
            mask = 1320;
         } else {
            byte sizeDp2 = 1;
            if (secondaryUi2 == null || secondaryUi2 != sizeDp2) {
               sizeDp2 = 2;
               if (secondaryUi2 == null || secondaryUi2 != sizeDp2) {
                  sizeDp2 = 3;
                  if (secondaryUi2 == null || secondaryUi2 != sizeDp2) {
                     sizeDp2 = 5;
                     if (secondaryUi2 == null || secondaryUi2 != sizeDp2) {
                        sizeDp2 = 4;
                        if (secondaryUi2 == null || secondaryUi2 != sizeDp2) {
                           sizeDp2 = 6;
                           if (secondaryUi2 == null || secondaryUi2 != sizeDp2) {
                              return 840;
                           }
                        }

                        return 720;
                     }
                  }
               }
            }

            mask = 600;
         }
      }

      return mask;
   }

   public static final boolean shouldCalculationReadyAlt() {
      return INSTANCE.getShowScoreHud();
   }

   public final int resolveCount(int idx) {
      int index = this.resolveCount();
      if (idx < index) {
         return 100;
      } else {
         float amount = (float)(idx - index) * 100.0F / (float)index;
         int index2 = RangesKt.coerceIn((int)(100.0F - this.resolveFactor(amount)), 0, 100);
         Integer secondaryUi = DungeonBossPhaseTracker.INSTANCE.getSecondaryUi();
         return secondaryUi != null && secondaryUi == 0 ? MathKt.roundToInt((double)index2 * 0.7) : index2;
      }
   }

   private String getScore300MessageText() {
      return (String)score300MessageTextSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
   }

   public static final boolean shouldCalculationReadyFallback() {
      return !INSTANCE.getShowScoreHud();
   }


   private void updateAltMutable(int idx) {
      MutableIntState intState = altMutableIntState;
      intState.setIntValue(idx);
   }

   public final int getFallbackMutable() {
      IntState intState = fallbackMutableIntState;
      return intState.getIntValue();
   }

   private void updateExtraMutable(int idx) {
      MutableIntState intState = extraMutableIntState;
      intState.setIntValue(idx);
   }

   private boolean getScore300Message() {
      return (Boolean)score300MessageSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }

   public static final Unit resolveEnabledSecondary(boolean flag) {
      INSTANCE.updateUiState(flag);
      return Unit.INSTANCE;
   }

   @Override
   public SettingCategory getSettingCategory() {
      return scoreCalculationCategory;
   }











   @Override
   public List getFeatureSettings() {
      return ITEMS;
   }

   private void updateFallbackMutable(int idx) {
      MutableIntState intState = fallbackMutableIntState;
      intState.setIntValue(idx);
   }

   private void updateSecondaryMutable(int idx) {
      MutableIntState intState = secondaryMutableIntState;
      intState.setIntValue(idx);
   }

   public final int getMutableInt() {
      IntState intState = mutableIntState;
      return intState.getIntValue();
   }

   public final int getCountSecondary() {
      return RangesKt.coerceAtLeast(DungeonTabTracker.INSTANCE.getMutableInt() * 2 - 1, 0);
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(ScoreCalculationFeature.class, "showScoreHud", "getShowScoreHud()Z", 0),
         new PropertyReference1Impl(ScoreCalculationFeature.class, "advancedHudSetting", "getAdvancedHudSetting()Z", 0),
         new PropertyReference1Impl(ScoreCalculationFeature.class, "showHudChromeSetting", "getShowHudChromeSetting()Z", 0),
         new PropertyReference1Impl(ScoreCalculationFeature.class, "score300Title", "getScore300Title()Z", 0),
         new PropertyReference1Impl(ScoreCalculationFeature.class, "score300Message", "getScore300Message()Z", 0),
         new PropertyReference1Impl(ScoreCalculationFeature.class, "score300MessageText", "getScore300MessageText()Ljava/lang/String;", 0),
         new PropertyReference1Impl(ScoreCalculationFeature.class, "score270Title", "getScore270Title()Z", 0),
         new PropertyReference1Impl(ScoreCalculationFeature.class, "score270Message", "getScore270Message()Z", 0),
         new PropertyReference1Impl(ScoreCalculationFeature.class, "score270MessageText", "getScore270MessageText()Ljava/lang/String;", 0),
         new PropertyReference1Impl(ScoreCalculationFeature.class, "textSize", "getTextSize()Ljava/lang/Number;", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
   }

   private boolean getScore300Title() {
      return (Boolean)score300TitleSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }

   private float resolveFactor(float floatVal) {
      float amount = 0.0F;
      amount += RangesKt.coerceAtMost(floatVal, 20.0F) / 2.0F;
      float amount2 = floatVal - 20.0F;
      if (amount2 <= 0.0F) {
         return amount;
      } else {
         amount += RangesKt.coerceAtMost(amount2, 20.0F) / 3.5F;
         amount2 -= 20.0F;
         if (amount2 <= 0.0F) {
            return amount;
         } else {
            amount += RangesKt.coerceAtMost(amount2, 10.0F) / 4.0F;
            amount2 -= 10.0F;
            if (amount2 <= 0.0F) {
               return amount;
            } else {
               amount += RangesKt.coerceAtMost(amount2, 10.0F) / 5.0F;
               amount2 -= 10.0F;
               return amount2 <= 0.0F ? amount : amount + amount2 / 6.0F;
            }
         }
      }
   }

   public final int getCountAlt() {
      return 13 + (this.isEzpz() ? 10 : 0);
   }

   public final int getCountFallback() {
      int idx = 0;
      idx += RangesKt.coerceAtMost(DungeonTabTracker.INSTANCE.getAltMutable(), 5);
      if (DungeonTabTracker.INSTANCE.isSecondaryUi()) {
         idx += 2;
      }

      if (DungeonTabTracker.INSTANCE.isAltUi()) {
         idx++;
      }

      idx += DungeonTabTracker.INSTANCE.getFallbackUi().size();
      if (this.isEzpz()) {
         idx += 10;
      }

      return idx;
   }

   public final int getSecondaryMutable() {
      IntState intState = secondaryMutableIntState;
      return intState.getIntValue();
   }

   public static final boolean shouldCalculationReadyExtra() {
      return !INSTANCE.getScore270Message();
   }

   private Number getTextSize() {
      return (Number)textSizeSetting.getValueDelegate(this, DELEGATED_PROPERTIES[9]);
   }

   public final int getCountExtra() {
      float amount = RangesKt.coerceAtMost(DungeonTabTracker.INSTANCE.getUiState() / this.getFactor(), 1.0F);
      float amount2 = RangesKt.coerceAtMost(DungeonTabTracker.INSTANCE.getFactor(), 1.0F);
      int idx = (int)((float)60 * RangesKt.coerceIn(amount2, 0.0F, 1.0F));
      int index = (int)((float)40 * RangesKt.coerceIn(amount, 0.0F, 1.0F));
      return idx + index;
   }

   public final void setMutableInt(int idx) {
      MutableIntState intState = mutableIntState;
      intState.setIntValue(idx);
   }

   public static final boolean shouldCalculationReadyAuxiliary() {
      return !INSTANCE.getShowScoreHud();
   }

   public static final boolean shouldCalculationReadyExtended() {
      return DungeonBossPhaseTracker.INSTANCE.isActive();
   }

   private void updateSecondaryUi(boolean flag) {
      MutableState state = secondaryUiState;
      Boolean boolVal = flag;
      state.setValue(boolVal);
   }

   private boolean getScore270Title() {
      return (Boolean)score270TitleSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
   }

   public final boolean isSecondaryUi() {
      State state = secondaryUiState;
      return (Boolean)state.getValue();
   }

   public final int getAltMutable() {
      IntState intState = altMutableIntState;
      return intState.getIntValue();
   }

   private boolean getScore270Message() {
      return (Boolean)score270MessageSetting.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
   }

   public final boolean isUiState() {
      State state = uiState;
      return (Boolean)state.getValue();
   }

   private void updateUiState(boolean flag) {
      MutableState state = uiState;
      Boolean boolVal = flag;
      state.setValue(boolVal);
   }


   public final int getExtraMutable() {
      IntState intState = extraMutableIntState;
      return intState.getIntValue();
   }

   public final static class HudContentHolder {
      public static final ScoreCalculationFeature.HudContentHolder INSTANCE = new ScoreCalculationFeature.HudContentHolder();
      public static Function2 composableContent = ComposableLambdaKt.composableLambdaInstance(-1298836999, false, ((kotlin.jvm.functions.Function2) (composer, number) -> ScoreCalculationFeature.HudContentHolder.renderContent((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public final Function2 getComposableContent() {
         return composableContent;
      }

      public static final Unit renderContent(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            DungeonScoreHud.renderContent(composer, 0);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }
   }
}
