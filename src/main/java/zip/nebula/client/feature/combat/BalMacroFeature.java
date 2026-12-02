package zip.nebula.client.feature.combat;

import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import kotlin.time.DurationKt;
import zip.nebula.client.ui.hud.layout.HudLayoutRegistry;
import zip.nebula.client.ui.hud.core.HudStat;
import zip.nebula.client.ui.hud.core.MacroHudComponents;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import zip.nebula.client.config.ConfigManager;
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
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.feature.mining.HeatManagementTask;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.combat.BalModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.item.ArrowQuiverRefillTask;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.skyblock.wardrobe.LoadoutSwapperTask;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.feature.combat.bal.BalBossFightTask;
import zip.nebula.client.feature.dungeonsolvers.puzzle.ShortbowEtherwarpSolver;
import zip.nebula.client.feature.slayer.VoidgloomSummonController;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.util.player.MinecraftAccessor;
public final class BalMacroFeature extends SkyblockMacroBase implements FeatureBase {
   public static final BalMacroFeature INSTANCE = new BalMacroFeature();
   public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{
         new PropertyReference1Impl(BalMacroFeature.class, "shortbowSlot", "getShortbowSlot()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(BalMacroFeature.class, "witherCloak", "getWitherCloak()Z", 0),
         new PropertyReference1Impl(BalMacroFeature.class, "autoRefillArrows", "getAutoRefillArrows()Z", 0),
         new PropertyReference1Impl(BalMacroFeature.class, "arrowType", "getArrowType()I", 0),
         new PropertyReference1Impl(BalMacroFeature.class, "arrowMaterialsFromSacks", "getArrowMaterialsFromSacks()Z", 0),
         new PropertyReference1Impl(BalMacroFeature.class, "loadout", "getLoadout()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(BalMacroFeature.class, "heatManagement", "getHeatManagement()Z", 0),
         new PropertyReference1Impl(BalMacroFeature.class, "heatTrigger", "getHeatTrigger()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(BalMacroFeature.class, "heatBottleCount", "getHeatBottleCount()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(BalMacroFeature.class, "showHud", "getShowHud()Z", 0)
      };
   public static final SettingCategory balMacroCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Bal Macro", null, 2, null);
   public static final SettingCategory heatManagementCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Heat Management", null, 2, null);
   public static final Role role = Role.Alpha;
   public static final AreaRequirement component = new AreaRequirement("Khazad-d\u00fbm", ((kotlin.jvm.functions.Function0) BalMacroFeature::shouldBalMacro));
   public static final String LABEL = "Go to Khazad-d\u00fbm and start it there.";
   public static final boolean ACTIVE = false;
   public static final KeybindSetting toggleBalMacroSetting = FeatureBase.keybindSettingWithDefaults(
      INSTANCE, InputController.INSTANCE.getKeyFromCode(-1), "Toggle Bal Macro", null, ((kotlin.jvm.functions.Function1) boolVal -> BalMacroFeature.handleBalMacroAlt(((java.lang.Boolean) boolVal).booleanValue())), null, null, 52, null
   );
   public static final SliderSetting shortbowSlotSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 1.0, "Shortbow Slot", "The hotbar slot of your shortbow (Terminator, Juju...).", 1.0, 8.0, 0, null, null, null, 448, null
   );
   public static final ToggleSetting witherCloakSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE,
      false,
      "Use Wither Cloak",
      "Turns on the Wither Cloak Sword's Creeper Veil when shooting at Bal starts and off again when it stops. Needs the sword in your hotbar.",
      null,
      null,
      24,
      null
   );
   public static final ToggleSetting autoRefillArrowsSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Auto Refill Arrows", "Automatically refill arrows via Jax when arrow count drops below 64.", null, null, 24, null
   );
   public static final DropdownSetting arrowTypeSetting = FeatureBase.selectorSettingWithDefaults(
      INSTANCE, 0, "Arrow Type", "Arrow type to refill via Jax.", ArrowQuiverRefillTask.INSTANCE.getLabelArray(), ((kotlin.jvm.functions.Function0) BalMacroFeature::shouldBalMacroFast), null, 32, null
   );
   public static final ToggleSetting arrowMaterialsFromSacksSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE,
      false,
      "Use Items From Sacks",
      "Skip buying materials on the Bazaar and fill the quiver at Jax straight from your sacks.",
      ((kotlin.jvm.functions.Function0) BalMacroFeature::isBalMacro),
      null,
      16,
      null
   );
   public static final SliderSetting loadoutSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 0, "Loadout", "Loadout slot swapped in when the macro starts. 0 disables swapping.", 0, 27, 0, null, null, null, 480, null
   );
   public static final ToggleSetting heatManagementSetting = SettingCategory.invokeWithDefaults(
      heatManagementCategory,
      false,
      "Enable Heat Management",
      "Drinks Water Bottles bought from the Alchemist when Heat gets high, between fights. Requires an Abiphone with the Alchemist contact",
      null,
      null,
      24,
      null
   );
   public static final SliderSetting heatTriggerSetting = SettingCategory.invokeWithDefaults(
      heatManagementCategory, 80.0, "Heat Trigger", null, 50.0, 100.0, 0, null, ((kotlin.jvm.functions.Function0) BalMacroFeature::shouldBalMacroSafe), null, 324, null
   );
   public static final SliderSetting heatBottleCountSetting = SettingCategory.invokeWithDefaults(
      heatManagementCategory, 3.0, "Bottle Count", null, 1.0, 5.0, 0, null, ((kotlin.jvm.functions.Function0) BalMacroFeature::shouldBalMacroNow), null, 324, null
   );
   public static final ToggleSetting showHudSetting = SettingCategory.invokeWithDefaults(INSTANCE.getSettingCategory(), true, "Show Stats HUD", null, null, null, 28, null);
   public static final List ITEMS = CollectionsKt.listOf(
      HudComposeLocals.createFeatureHudElementDefault(
         INSTANCE, "Bal Stats", null, ((kotlin.jvm.functions.Function0) BalMacroFeature::shouldBalMacroDirect), null, BalMacroFeature.BalHudSingletons.INSTANCE.getComposableContent(), 10, null
      )
   );
   public static final MacroStatsTracker.NamedEntry killsStat = INSTANCE.getSessionStats().getText("Kills");
   public static long lastTimestamp;
   public static long activeLastTimestamp;

   private static final Unit handleBalMacro(int idx) {
      INSTANCE.handleText("Couldn't swap to loadout " + idx + ".");
      return Unit.INSTANCE;
   }

   public static final void updateBalMacro() {
      killsStat.applyDistance(1.0);
      lastTimestamp = lastTimestamp + BalBossFightTask.INSTANCE.getActiveLastTimestamp();
      activeLastTimestamp = System.currentTimeMillis();
   }

   private Number getHeatTrigger() {
      return (Number)heatTriggerSetting.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
   }

   public final long getActiveLastTimestamp() {
      return activeLastTimestamp;
   }

   private int getArrowType() {
      return ((Number)arrowTypeSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3])).intValue();
   }

   public static final void updateBalMacroNow() {
      MacroLifecycleManager.INSTANCE.scheduleMacroTransition(INSTANCE, MacroLifecycleManager.Mode.AUTOMATION);
   }

   @Override
   public void onFullPause() {
      this.onDisable();
   }

   public static final void handleBalMacroFeature(BalMacroFeature balMacroFeature, String str) {
      balMacroFeature.handleText(str);
   }

   @Override
   public AreaRequirement getOverlayHud() {
      return component;
   }

   private boolean getShowHud() {
      return (Boolean)showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[9]);
   }

   private void handleText(String str) {
      NebulaChatLogger.processTextSecondary(this.getMacroName(), str);
      NebulaRuntime.processCompletionCallbackSecondary(((Runnable) BalMacroFeature::updateBalMacroNow));
   }


   public static final boolean shouldBalMacro() {
      return Objects.equals(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), "Khazad-d\u00fbm");
   }

   public static final boolean shouldBalMacroNow() {
      return !INSTANCE.getHeatManagement();
   }

   private boolean getHeatManagement() {
      return (Boolean)heatManagementSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
   }


   @Override
   public void onDisable() {
      LoadoutSwapperTask.INSTANCE.stopTask();
      BalBossFightTask.INSTANCE.stopTask();
   }



   @Override
   public String getNoReturnReason() {
      return LABEL;
   }

   private Number getLoadout() {
      return (Number)loadoutSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
   }

   @Override
   public boolean shouldReturnBack() {
      return ACTIVE;
   }

   @Override
   public KeybindSetting getToggleKeybind() {
      return toggleBalMacroSetting;
   }

   private Number getShortbowSlot() {
      return (Number)shortbowSlotSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   @Override
   public boolean onEnable() {
      int shortbowSlot = this.getShortbowSlot().intValue();
      if (!ShortbowEtherwarpSolver.COMPANION.isShortbow(MinecraftAccessor.getPlayer().getInventory().getItem(shortbowSlot - 1))) {
         NebulaChatLogger.processTextSecondary(this.getMacroName(), "Put a shortbow in slot " + shortbowSlot + ".");
         return false;
      }
      if (!BalBossFightTask.INSTANCE.shouldBossFight()) {
         NebulaChatLogger.processTextSecondary(this.getMacroName(), "Stand on top of the Topaz crystal's barrier box, then start.");
         return false;
      }
      if (this.getHeatManagement() && SkyBlockMenuHelper.INSTANCE.resolveCount("ABIPHONE", true) <= 0) {
         NebulaChatLogger.processTextSecondary(this.getMacroName(), "Heat Management needs an Abiphone in your inventory!");
         return false;
      }
      if (this.getWitherCloak() && VoidgloomSummonController.INSTANCE.getWitherCloak() == null) {
         NebulaChatLogger.processTextSecondary(this.getMacroName(), "Use Wither Cloak is on, but there's no Wither Cloak Sword in your hotbar!");
         return false;
      }
      int loadout = this.getLoadout().intValue();
      if (loadout > 0) {
         LoadoutSwapperTask.INSTANCE.applyCountPrimary(
            loadout,
            new LoadoutSwapperTask.LoadoutSettings(
               BalMacroFeature::updateBalMacroSafe,
               () -> BalMacroFeature.handleBalMacro(loadout)
            )
         );
      }
      return true;
   }


   public final long getLastTimestamp() {
      return lastTimestamp;
   }

   public final MacroStatsTracker.NamedEntry getKillsStat() {
      return killsStat;
   }

   @Override
   public void onSchedulerBreakStart() {
   }

   @Override
   public SettingCategory getSettingCategory() {
      return balMacroCategory;
   }

   public static final boolean shouldBalMacroSafe() {
      return !INSTANCE.getHeatManagement();
   }





   @Override
   public Role getRequiredRole() {
      return role;
   }






   @Override
   public List getFeatureSettings() {
      return ITEMS;
   }

   private boolean getWitherCloak() {
      return (Boolean)witherCloakSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   public static final Unit handleBalMacroAlt(boolean flag) {
      if (flag) {
         MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
      }

      return Unit.INSTANCE;
   }

   public BalMacroFeature() {
      super("Bal Macro", BalModule.INSTANCE, null, 0L, 12, null);
   }

private Number getHeatBottleCount() {
      return (Number)heatBottleCountSetting.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
   }

   public static final boolean isBalMacro() {
      return !INSTANCE.getAutoRefillArrows() || ArrowQuiverRefillTask.INSTANCE.resolveFlintOptionForCount(INSTANCE.getArrowType()).getIngredient() == null;
   }

   private boolean getArrowMaterialsFromSacks() {
      return (Boolean)arrowMaterialsFromSacksSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }

   public static final boolean shouldBalMacroDirect() {
      return INSTANCE.getShowHud();
   }

   private boolean getAutoRefillArrows() {
      return (Boolean)autoRefillArrowsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }

   public static final boolean shouldBalMacroFast() {
      return !INSTANCE.getAutoRefillArrows();
   }

   @Subscribe
   public final void onStart(ClientTickEvent.Start start) {
      if (!BalBossFightTask.INSTANCE.isRunning() && !LoadoutSwapperTask.INSTANCE.isRunning()) {
         int idx = this.getShortbowSlot().intValue() - 1;
         String macroName2 = this.getMacroName();
         boolean witherCloak = this.getWitherCloak();
         ArrowQuiverRefillTask.Settings settings = this.getAutoRefillArrows()
            ? new ArrowQuiverRefillTask.Settings(ArrowQuiverRefillTask.INSTANCE.resolveFlintOptionForCount(this.getArrowType()), this.getArrowMaterialsFromSacks())
            : null;
         HeatManagementTask.Settings settings2 = this.getHeatManagement()
            ? new HeatManagementTask.Settings(this.getHeatTrigger().intValue(), this.getHeatBottleCount().intValue())
            : null;
         Runnable task = BalMacroFeature::updateBalMacro;
         kotlin.jvm.functions.Function1 stopRef = ((kotlin.jvm.functions.Function1) obj -> { BalMacroFeature.handleBalMacroFeature((BalMacroFeature)this, ((String)obj)); return kotlin.Unit.INSTANCE; });
         BalBossFightTask.INSTANCE.handleResult(Unit.INSTANCE, new BalBossFightTask.Settings(idx, macroName2, settings2, witherCloak, settings, task, (Function1)stopRef));
      }
   }

   private static final Unit updateBalMacroSafe() {
      return Unit.INSTANCE;
   }



   public final static class BalHudSingletons {
      public static final BalMacroFeature.BalHudSingletons INSTANCE = new BalMacroFeature.BalHudSingletons();
      public static Function2 composableContent = ComposableLambdaKt.composableLambdaInstance(1171249653, false, ((kotlin.jvm.functions.Function2) (composer, number) -> BalMacroFeature.BalHudSingletons.renderBalHud((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public static final Unit renderBalHud(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            BalMacroHudOverlay.renderBalMacro(composer, 0);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }

      public final Function2 getComposableContent() {
         return composableContent;
      }
   }

    public static final class BalMacroHudOverlay {
       @Composable
       @ComposableTarget(
          applier = "androidx.compose.ui.UiComposable"
       )
       public static final void renderBalMacro(Composer composer2, int idx) {
          composer2 = composer2.startRestartGroup(2020889501);
          if (composer2.shouldExecute(idx != 0, idx & 1)) {
             HudLayoutRegistry.INSTANCE.getTimestampSecondary();
             CompositionLocal local_hud_edit_mode = HudComposeLocals.getLOCAL_HUD_EDIT_MODE();
             Object obj = composer2.consume(local_hud_edit_mode);
             boolean flag = (Boolean)obj;
             long distance = (long)BalMacroFeature.INSTANCE.getKillsStat().getDistance();
             String str = flag
                ? "38s"
                : (
                   distance > 0L
                      ? NebulaRuntime.resolveTextExtra(DurationKt.toDuration(BalMacroFeature.INSTANCE.getLastTimestamp() / distance, DurationUnit.MILLISECONDS))
                      : "-"
                );
             String text = flag
                ? "52s"
                : (
                   BalMacroFeature.INSTANCE.getActiveLastTimestamp() > 0L
                      ? NebulaRuntime.resolveTextExtra(
                         DurationKt.toDuration(System.currentTimeMillis() - BalMacroFeature.INSTANCE.getActiveLastTimestamp(), DurationUnit.MILLISECONDS)
                      )
                      : "-"
                );
             MacroHudComponents.renderSection(
                "Bal Macro",
                "diamond_sword.png",
                null,
                flag ? BalBossFightTask.FightPhase.SHOOTING.getLabel() : BalBossFightTask.INSTANCE.getFightPhase().getLabel(),
                0L,
                null,
                null,
                0.0F,
                false,
                false,
                ComposableLambdaKt.rememberComposableLambda(-481374148, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> BalMacroHudOverlay.renderBalMacro(flag, str, text, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54),
                composer2,
                54,
                6,
                1012
             );
          } else {
             composer2.skipToGroupEnd();
          }

          ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
          if (scopeUpdateScope != null) {
             scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> BalMacroHudOverlay.renderBalMacro(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
          }
       }

       @Composable
       @ComposableTarget(
          applier = "androidx.compose.ui.UiComposable"
       )
       public static final Unit renderBalMacro(boolean flag, String str, String str2, ColumnScope columnScope, Composer composer, int idx) {
          if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
             HudStat[] hudStats = new HudStat[]{
                flag
                   ? new HudStat("Kills", "24 (41/h)")
                   : MacroHudComponents.resolveText("Kills", BalMacroFeature.INSTANCE.getKillsStat()),
                new HudStat("Avg Fight", str),
                new HudStat("Since Last Kill", str2)
             };
             MacroHudComponents.renderSectionExtra(
                CollectionsKt.listOf(hudStats),
                CollectionsKt.listOf(MacroHudComponents.createSessionTime(BalMacroFeature.INSTANCE.getSessionStats())),
                composer,
                HudStat.COMPOSE_STABILITY | HudStat.COMPOSE_STABILITY << 3
             );
          } else {
             composer.skipToGroupEnd();
          }

          return Unit.INSTANCE;
       }

       public static final Unit renderBalMacro(int idx, Composer composer, int changed) {
          renderBalMacro(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
          return Unit.INSTANCE;
       }
    }
}
