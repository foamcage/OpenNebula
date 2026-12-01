package zip.nebula.client.feature.farming;

import com.mojang.blaze3d.platform.InputConstants.Key;
import dev.obliqa.ObliqaBootstrapGuard;
import java.awt.Color;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.reflect.KClass;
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
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.feature.routes.engine.WarpRoute;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.farming.PestsModule;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.player.InputController;

import zip.nebula.client.feature.farming.pest.PestVacuumController;
public final class PestMacroFeature extends SkyblockMacroBase implements FeatureBase {
   public static final PestMacroFeature INSTANCE = new PestMacroFeature();
   public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), INSTANCE.getMacroName(), null, 2, null);
   public static final KeybindSetting togglePestMacroSetting = FeatureBase.keybindSettingWithDefaults(
      INSTANCE, InputController.INSTANCE.getKeyFromCode(-1), "Toggle Pest Macro", null, ((kotlin.jvm.functions.Function1) boolVal -> PestMacroFeature.resolveEnabled(((java.lang.Boolean) boolVal).booleanValue())), null, null, 52, null
   );
   public static final MacroTravelSettings macroTravel;
   public static final WarpRoute clientClass = new WarpRoute("Pest Macro Travel", "garden", SkyBlockProfileTracker.Stage.GARDEN, CollectionsKt.emptyList());
   public static final AreaRequirement primaryClientClass = AreaRequirement.COMPANION.ofIsland(SkyBlockProfileTracker.Stage.GARDEN);

   @Override
   public void onFullPause() {
      this.onDisable();
   }

   @Override
   public AreaRequirement getOverlayHud() {
      return primaryClientClass;
   }


   public static final Unit resolveEnabled(boolean flag) {
      if (flag) {
         MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
      }

      return Unit.INSTANCE;
   }


   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfc7f20} ({@code Java_zip_nebula_client_llIIIIIlllIlIlllIllllIIIIIIlIIIlIlIIlIlIlllIIllIIIIIIlIlIIlllIll__00024obliqa})
    * Original Class: {@code zip/nebula/client/llIIIIIlllIlIlllIllllIIIIIIlIIIlIlIIlIlIlllIIllIIIIIIlIlIIlllIll}
    * @jniSymbol {@code lIlIIllllllIIIlIlllIllIllIIIIlIlllllIIIlIllllIlIlIIIlIlIlIllllII}
    */
   @Override
   public native void onDisable();



   @Override
   public KeybindSetting getToggleKeybind() {
      return togglePestMacroSetting;
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfc7f20} ({@code Java_zip_nebula_client_llIIIIIlllIlIlllIllllIIIIIIlIIIlIlIIlIlIlllIIllIIIIIIlIlIIlllIll__00024obliqa})
    * Original Class: {@code zip/nebula/client/llIIIIIlllIlIlllIllllIIIIIIlIIIlIlIIlIlIlllIIllIIIIIIlIlIIlllIll}
    * @jniSymbol {@code lIIllIIlllIlIlIIlIllIIIllIlIllllllIllIIIlIllIIlIlIIlIIlIlllIlIlI}
    */
   @Override
   public native boolean onEnable();

   @Override
   public NamedSettingOption getTargetLocation() {
      return this.getClientClass();
   }


   @Override
   public void onSchedulerBreakStart() {
      PestVacuumController.INSTANCE.stopIfRunning();
   }

   @Override
   public SettingCategory getSettingCategory() {
      return mainCategory;
   }











   public PestMacroFeature() {
      super("Pest Macro", PestsModule.INSTANCE, null, 0L, 12, null);
   }

   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
      FeatureBase featureBase = INSTANCE;
      MacroTravelSettings.Mode[] modes = new MacroTravelSettings.Mode[]{MacroTravelSettings.Mode.WALK, MacroTravelSettings.Mode.FLY};
      macroTravel = new MacroTravelSettings(featureBase, SetsKt.setOf(modes), SetsKt.emptySet());
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xfc7f20}
    * JNI Export: {@code Java_zip_nebula_client_llIIIIIlllIlIlllIllllIIIIIIlIIIlIlIIlIlIlllIIllIIIIIIlIlIIlllIll__00024obliqa}
    * Original Class: {@code zip/nebula/client/llIIIIIlllIlIlllIllllIIIIIIlIIIlIlIIlIlIlllIIllIIIIIIlIlIIlllIll}
    */
   private static native void $obliqa();

   @Override
   public MacroTravelSettings getTravelConfig() {
      return macroTravel;
   }

   public WarpRoute getClientClass() {
      return clientClass;
   }

   public static final void processTarget() {
      MacroLifecycleManager.INSTANCE.scheduleMacroTransition(INSTANCE, MacroLifecycleManager.Mode.ERROR);
   }

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (!PestVacuumController.INSTANCE.isRunning()) {
         PestVacuumController.INSTANCE
            .processUnit(Unit.INSTANCE, new PestVacuumController.Settings(((Runnable) PestMacroFeature::processTarget)));
      }
   }

}
