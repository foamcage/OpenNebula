package zip.nebula.client.feature.miningqol.core;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.HitResult.Type;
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
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.DwarvenCommissionsMacroFeature;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.feature.mining.GlaciteCommissionsMacroFeature;
import zip.nebula.client.feature.mining.MiningMacroFeature;
import zip.nebula.client.model.MacroInterruptType;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.mining.MiningQolModule;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;

import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class MiningConsumablesFeature implements FeatureBase {
   public static final MiningConsumablesFeature INSTANCE = new MiningConsumablesFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory autoConsumablesCategory = ConfigManager.getOrCreateCategoryWithDefaults(MiningQolModule.INSTANCE.getConfigManager(), "Auto Consumables", null, 2, null);
   public static final ToggleSetting enablePieSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Powder Pie", null, null, null, 28, null);
   public static final ToggleSetting enableFiletSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Filet O' Fortune", null, null, null, 28, null);
   public static final ToggleSetting enablePotatoSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Chilled Pristine Potato", null, null, null, 28, null);
   public static boolean active;
   public static final CooldownTimer timeoutTimer = new CooldownTimer(DurationKt.toDuration(100, DurationUnit.MILLISECONDS));
   public static int selectedIndex = -1;

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (!active
         && !HotbarSwapManager.INSTANCE.isState()
         && MinecraftAccessor.getInstance().gui.screen() == null
         && CooldownTimer.hasElapsedWithDefaults(timeoutTimer, false, 1, null)) {
         HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
         if ((hitResult != null ? hitResult.getType() : null) != Type.ENTITY) {
            MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
            if (activeMacro == null) {
               return;
            }

            MacroBase macroBase = activeMacro;
            if (!macroBase.isPaused() && macroBase.shouldReturnBack()) {
               if (!(macroBase instanceof DwarvenCommissionsMacroFeature)
                  && !(macroBase instanceof GlaciteCommissionsMacroFeature)
                  && !(macroBase instanceof MiningMacroFeature)) {
                  return;
               }

               if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.DWARVEN_MINES
                  && SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.CRYSTAL_HOLLOWS
                  && SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.GLACITE_MINESHAFT) {
                  return;
               }

               Iterable entries = MiningConsumablesFeature.ConsumableBuff.getEntries();
               Collection list = new ArrayList();

               for (Object item : entries) {
                  MiningConsumablesFeature.ConsumableBuff consumableBuff = (MiningConsumablesFeature.ConsumableBuff)item;
                  Pair pair;
                  if ((Boolean)consumableBuff.getActionCallback().invoke() && CooldownTimer.hasElapsedWithDefaults(consumableBuff.getCooldownTimer(), false, 1, null)) {
                     String[] strs = new String[]{consumableBuff.getLabel()};
                     Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCountExtra(strs);
                     if (intVal != null) {
                        int idx = intVal;
                        pair = TuplesKt.to(consumableBuff, idx);
                     } else {
                        pair = null;
                     }
                  } else {
                     pair = null;
                  }

                  if (pair != null) {
                     Pair pair2 = pair;
                     list.add(pair2);
                  }
               }

               List list2 = (List)list;
               if (list2.isEmpty()) {
                  return;
               }

               active = true;
               selectedIndex = MinecraftAccessor.getPlayer().getInventory().getSelectedSlot();
               macroBase.pause(MacroInterruptType.CONSUMABLES);
               this.handleItems(list2, 0);
               return;
            }

            return;
         }
      }
   }

   private boolean getEnablePie() {
      return (Boolean)enablePieSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }


   public static final Unit updateEnablePie() {
      if (!active) {
         return Unit.INSTANCE;
      } else {
         active = false;
         selectedIndex = -1;
         MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
         if (activeMacro != null) {
            activeMacro.unpause(MacroInterruptType.CONSUMABLES);
         }

         timeoutTimer.reset();
         return Unit.INSTANCE;
      }
   }




   @Subscribe
   private void onPauseChanged(MacroLifecycleEvent.PauseChanged pauseChanged) {
      if (pauseChanged.getPreviousReason() == MacroInterruptType.CONSUMABLES) {
         active = false;
         selectedIndex = -1;
      }
   }

   private boolean getEnablePotato() {
      return (Boolean)enablePotatoSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }

   private void handleItems(List list, int idx) {
      if (active) {
         if (idx >= list.size()) {
            HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, selectedIndex, false, ((kotlin.jvm.functions.Function0) MiningConsumablesFeature::updateEnablePie), 2, null);
         } else {
            Pair pair = (Pair)list.get(idx);
            MiningConsumablesFeature.ConsumableBuff consumableBuff = (MiningConsumablesFeature.ConsumableBuff)pair.component1();
            int index = ((Number)pair.component2()).intValue();
            consumableBuff.setCooldownTimer(new CooldownTimer(DurationKt.toDuration(1, DurationUnit.HOURS)));
            HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, index, false, ((kotlin.jvm.functions.Function0) () -> MiningConsumablesFeature.handleItemsNow(list, idx)), 2, null);
         }
      }
   }

   public static final Unit handleItemsNow(List list, int idx) {
      if (!active) {
         return Unit.INSTANCE;
      } else {
         InputController.INSTANCE.rightClick();
         INSTANCE.handleItems(list, idx + 1);
         return Unit.INSTANCE;
      }
   }

   private boolean getEnableFilet() {
      return (Boolean)enableFiletSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }


   @Override
   public SettingCategory getSettingCategory() {
      return autoConsumablesCategory;
   }











   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(MiningConsumablesFeature.class, "enablePie", "getEnablePie()Z", 0),
         new PropertyReference1Impl(MiningConsumablesFeature.class, "enableFilet", "getEnableFilet()Z", 0),
         new PropertyReference1Impl(MiningConsumablesFeature.class, "enablePotato", "getEnablePotato()Z", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
   }

   public static final boolean canEnablePieFeature(MiningConsumablesFeature enablePieFeature) {
      return enablePieFeature.getEnableFilet();
   }

   public static final boolean canEnablePieFeatureNow(MiningConsumablesFeature enablePieFeature) {
      return enablePieFeature.getEnablePotato();
   }

   public static final boolean canEnablePieFeatureSafe(MiningConsumablesFeature enablePieFeature) {
      return enablePieFeature.getEnablePie();
   }


   public static enum ConsumableBuff {
      POWDER_PIE("Powder Pie", ((kotlin.jvm.functions.Function0) MiningConsumablesFeature.ConsumableBuff::shouldConsumableBuff)),
      FILET_O_FORTUNE("Filet O' Fortune", ((kotlin.jvm.functions.Function0) MiningConsumablesFeature.ConsumableBuff::shouldConsumableBuffNow)),
      CHILLED_PRISTINE_POTATO("Chilled Pristine Potato", ((kotlin.jvm.functions.Function0) MiningConsumablesFeature.ConsumableBuff::shouldConsumableBuffSafe));

      public final String label;
      public final Function0 actionCallback;
      public CooldownTimer cooldownTimer;
      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

      private ConsumableBuff(String label2, Function0 actionCallback2) {
         this.label = label2;
         this.actionCallback = actionCallback2;
         this.cooldownTimer = new CooldownTimer(KotlinStdlib.durationZero());
      }

      public final String getLabel() {
         return this.label;
      }

      public final Function0 getActionCallback() {
         return this.actionCallback;
      }

      public final CooldownTimer getCooldownTimer() {
         return this.cooldownTimer;
      }

      public final void setCooldownTimer(CooldownTimer cooldownTimer2) {
         this.cooldownTimer = cooldownTimer2;
      }

      public static EnumEntries getEntries() {
         return ENTRIES;
      }


      public static final boolean shouldConsumableBuff() {
         return MiningConsumablesFeature.canEnablePieFeatureSafe(MiningConsumablesFeature.INSTANCE);
      }

      public static final boolean shouldConsumableBuffNow() {
         return MiningConsumablesFeature.canEnablePieFeature(MiningConsumablesFeature.INSTANCE);
      }

      public static final boolean shouldConsumableBuffSafe() {
         return MiningConsumablesFeature.canEnablePieFeatureNow(MiningConsumablesFeature.INSTANCE);
      }
   }
}
