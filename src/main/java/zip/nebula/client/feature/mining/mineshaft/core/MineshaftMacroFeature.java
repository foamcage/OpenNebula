package zip.nebula.client.feature.mining.mineshaft.core;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.reflect.KClass;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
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
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.TickScheduler;
import zip.nebula.client.event.FailsafeEvents.PlayerDeathFailsafeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.combat.healing.HealingPolicy;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.mining.MineshaftModule;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.feature.mining.mineshaft.nav.MineshaftCoordinatorFeature;
public final class MineshaftMacroFeature extends MacroBase implements FeatureBase {
   public static final MineshaftMacroFeature INSTANCE = new MineshaftMacroFeature();
   public static final SettingCategory settingGroup = EnterMineshaftsFeature.INSTANCE.getSettingCategory();
   public static final Role requiredRole = Role.Beta;
   public static final KeybindSetting keybindSetting = EnterMineshaftsFeature.INSTANCE.getRunShaftKey();
   public static final List items = CollectionsKt.plus(INSTANCE.getBaseEventSubscribers(), MineshaftMacroFeature.DiedShaftSpec.INSTANCE);
   public static final AreaRequirement entry = AreaRequirement.COMPANION.ofIsland(SkyBlockProfileTracker.Stage.GLACITE_MINESHAFT);
   public static final String START_INSIDE_GLACITE_LABEL = "Start it inside a Glacite Mineshaft.";
   public static final boolean enabled = false;
   public static final boolean secondaryEnabled = false;

   @Override
   public List getEventSubscribers() {
      return items;
   }

   @Override
   public AreaRequirement getOverlayHud() {
      return entry;
   }



   @Override
   public void onDisable() {
   }



   @Override
   public String getNoReturnReason() {
      return START_INSIDE_GLACITE_LABEL;
   }

   @Override
   public boolean shouldReturnBack() {
      return enabled;
   }

   @Override
   public KeybindSetting getToggleKeybind() {
      return keybindSetting;
   }

   @Override
   public boolean onEnable() {
      if (MineshaftCoordinatorFeature.INSTANCE.isSecondaryEntrySecondary()) {
         MineshaftCoordinatorFeature.applyWithDefaults(MineshaftCoordinatorFeature.INSTANCE, null, 1, null);
         NebulaChatLogger.processText(this.getMacroName(), "Leave alerts off. Toggle again to run the shaft.");
         return false;
      } else if (SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, "ASCENSION_ROPE", false, 2, null) <= 0) {
         NebulaChatLogger.processTextSecondary(this.getMacroName(), "You need an Ascension Rope to leave the shaft.");
         return false;
      } else {
         MineshaftCoordinatorFeature.invokeWithDefaults(MineshaftCoordinatorFeature.INSTANCE, null, ((kotlin.jvm.functions.Function2) (mineshaftExitReason, str) -> MineshaftMacroFeature.resolveRope((MineshaftExitReason) mineshaftExitReason, (java.lang.String) str)), 1, null);
         return true;
      }
   }


   @Override
   public SettingCategory getSettingCategory() {
      return settingGroup;
   }





   @Override
   public Role getRequiredRole() {
      return requiredRole;
   }






   @Override
   public boolean isInCriticalAction() {
      return secondaryEnabled;
   }

   public MineshaftMacroFeature() {
      super("Mineshaft Macro", MineshaftModule.INSTANCE, null, 0L, 12, null);
   }

   @Override
   public HealingPolicy getActiveRoute() {
      return MineshaftCoordinatorFeature.INSTANCE.getHealingPolicy();
   }

   public static final Unit resolveRope(MineshaftExitReason mineshaftExitReason, String str) {
      if (mineshaftExitReason != MineshaftExitReason.WARP && mineshaftExitReason != MineshaftExitReason.DEATH && mineshaftExitReason != MineshaftExitReason.KICKED) {
         NebulaChatLogger.processTextAlternate(INSTANCE.getMacroName(), str);
      } else {
         NebulaChatLogger.processTextPrimary(INSTANCE.getMacroName(), str);
      }

      if (Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), INSTANCE)) {
         MacroLifecycleManager.INSTANCE.scheduleMacroTransition(INSTANCE, MacroLifecycleManager.Mode.AUTOMATION);
      }

      return Unit.INSTANCE;
   }


   public static final class DiedShaftSpec {
      public static final MineshaftMacroFeature.DiedShaftSpec INSTANCE = new MineshaftMacroFeature.DiedShaftSpec();

      public static final Unit resolveShaftSpec() {
         if (!Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), MineshaftMacroFeature.INSTANCE)) {
            return Unit.INSTANCE;
         } else {
            boolean isSecondaryEntry = MineshaftCoordinatorFeature.INSTANCE.isSecondaryEntry();
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(MineshaftMacroFeature.INSTANCE, MacroLifecycleManager.Mode.AUTOMATION);
            NebulaChatLogger.processTextPrimary(
               MineshaftMacroFeature.INSTANCE.getMacroName(),
               isSecondaryEntry ? "You died in the shaft. " + MineshaftCoordinatorFeature.INSTANCE.getTEXT() : "You died in the shaft."
            );
            return Unit.INSTANCE;
         }
      }

      @Subscribe(
         priority = 100
      )
      public final void onPlayerDeathFailsafeEvent(PlayerDeathFailsafeEvent playerDeathFailsafeEvent) {
         if (Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), MineshaftMacroFeature.INSTANCE)) {
            playerDeathFailsafeEvent.cancel();
            TickScheduler.COMPANION.getPostTickScheduler().scheduleDelayed(0, ((kotlin.jvm.functions.Function0) MineshaftMacroFeature.DiedShaftSpec::resolveShaftSpec));
         }
      }
   }
}
