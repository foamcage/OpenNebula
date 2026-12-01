package zip.nebula.client.feature.qol.action;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.text.StringsKt;
import kotlin.time.Clock.System;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.HitResult.Type;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.ActionSetting;
import zip.nebula.client.config.setting.BannerSetting;
import zip.nebula.client.config.setting.ColorSetting;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.ItemFilterSetting;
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
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.InputEvents.HandleKeybindsEvent;
import zip.nebula.client.event.ScreenOpenEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.general.QolModule;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class AutoClickerFeature implements FeatureBase {
   public static final AutoClickerFeature INSTANCE = new AutoClickerFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory autoClickerCategory = ConfigManager.getOrCreateCategoryWithDefaults(QolModule.INSTANCE.getConfigManager(), "Auto Clicker", null, 2, null);
   public static final DropdownSetting modeDelegate;
   public static final KeybindSetting autoClickerKeybindSetting;
   public static final DropdownSetting buttonToPressDelegate;
   public static final ToggleSetting whileHoldingAttackSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "While Holding Attack", null, ((kotlin.jvm.functions.Function0) AutoClickerFeature::shouldClickerReadyAlt), null, 20, null
   );
   public static final ToggleSetting whileHoldingUseSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "While Holding Use", null, ((kotlin.jvm.functions.Function0) AutoClickerFeature::shouldClickerReadySecondary), null, 20, null
   );
   public static final RangeSliderSetting cpsSetting = FeatureBase.minMaxSettingWithDefaults(INSTANCE, 10, 15, "CPS", null, 0, 20, 0, null, null, 456, null);
   public static final ToggleSetting pauseOnInteractionSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Pause on Interaction", null, null, null, 28, null);
   public static final SliderSetting useStartDelaySetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 0, "Use Start Delay (Right Click)", null, 0, 2000, -1, null, ((kotlin.jvm.functions.Function0) AutoClickerFeature::shouldClickerReadyExtra), null, 324, null
   );
   public static final DropdownSetting itemFilterModeDelegate;
   public static final StringListSetting itemFilterListSetting = FeatureBase.listSettingWithDefaults(
      INSTANCE,
      CollectionsKt.emptyList(),
      "Item Filter List",
      "Item display names (case-insensitive, partial match)",
      0,
      0,
      ((kotlin.jvm.functions.Function0) AutoClickerFeature::shouldClickerReadyFallback),
      null,
      88,
      null
   );
   public static boolean active;
   public static final InputController.CpsClicker entry = new InputController.CpsClicker(
      (int)INSTANCE.getCps().getMin(), (int)INSTANCE.getCps().getMax()
   );
   public static boolean secondaryActive;
   public static boolean altActive;
   public static Instant instant = Instant.Companion.getDISTANT_PAST();

   @Subscribe
   private void onPost(HandleKeybindsEvent.Post post) {
      if (this.getMode() == 2 && !MacroLifecycleManager.INSTANCE.hasState()) {
         if (secondaryActive && this.getWhileHoldingAttack()) {
            MinecraftAccessor.getInstance().options.keyAttack.setDown(true);
         }

         if (altActive && this.getWhileHoldingUse()) {
            MinecraftAccessor.getInstance().options.keyUse.setDown(true);
         }

         secondaryActive = false;
         altActive = false;
      }
   }

   private MinMaxValue getCps() {
      return (MinMaxValue)cpsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
   }

   @Subscribe
   private void onPre(HandleKeybindsEvent.Pre pre) {
      if (active && !MacroLifecycleManager.INSTANCE.hasState()) {
         if (this.shouldClickerReady()) {
            entry.setMinCps((int)this.getCps().getMin());
            entry.setMaxCps((int)this.getCps().getMax());
            switch (this.getButtonToPress()) {
               case 0:
                  if (this.getPauseOnInteraction()) {
                     HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
                     if ((hitResult != null ? hitResult.getType() : null) == Type.BLOCK) {
                        break;
                     }
                  }

                  entry.tickLeftClick();
                  break;
               case 1:
                  if (!this.getPauseOnInteraction() || !MinecraftAccessor.getPlayer().isUsingItem()) {
                     entry.tickRightClick();
                  }
                  break;
               default:
                  entry.reset();
            }
         }
      }
   }

   @Subscribe
   private void onScreenOpenEvent(ScreenOpenEvent screenOpenEvent) {
      active = false;
   }

   private int getButtonToPress() {
      return ((Number)buttonToPressDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[2])).intValue();
   }

   private boolean getWhileHoldingUse() {
      return (Boolean)whileHoldingUseSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }

   private boolean shouldClickerReady() {
      if (this.getItemFilterMode() != 0 && !this.getItemFilterList().isEmpty()) {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            ItemStack mainHandItem = player.getMainHandItem();
            if (mainHandItem != null) {
               Component hoverName = mainHandItem.getHoverName();
               if (hoverName != null) {
                  String text = hoverName.getString();
                  if (text != null) {
                     String str = NebulaRuntime.parseTextSecondary(text);
                     if (str != null) {
                        String text2 = str;
                        Iterable itemFilterList = this.getItemFilterList();
                        boolean flag;
                        if (itemFilterList instanceof Collection && ((Collection)itemFilterList).isEmpty()) {
                           flag = false;
                        } else {
                           Iterator it = itemFilterList.iterator();

                           flag = false;
                           while (it.hasNext()) {

                              Object obj = it.next();
                              String text3 = (String)obj;
                              if (StringsKt.contains(text2, text3, true)) {
                                 flag = true;
                                 break;
                              }
                           }
                        }

                        boolean matched = flag;
                        return this.getItemFilterMode() == 1 ? !matched : matched;
                     }
                  }
               }
            }
         }

         return true;
      } else {
         return true;
      }
   }

   private int getMode() {
      return ((Number)modeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[0])).intValue();
   }

   private boolean getPauseOnInteraction() {
      return (Boolean)pauseOnInteractionSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
   }


   public static final boolean shouldClickerReadySecondary() {
      return INSTANCE.getMode() != 2;
   }

   public static final boolean shouldClickerReadyAlt() {
      return INSTANCE.getMode() != 2;
   }

   @Subscribe
   private void onPreAlt(HandleKeybindsEvent.Pre pre) {
      if (this.getMode() == 2 && MinecraftAccessor.getInstance().gui.screen() == null && !MacroLifecycleManager.INSTANCE.hasState()) {
         if (this.shouldClickerReady()) {
            boolean flag;
            flag = false;
            entry.setMinCps((int)this.getCps().getMin());
            entry.setMaxCps((int)this.getCps().getMax());
            label87:
            if (this.getWhileHoldingAttack()
               && (
                  MinecraftAccessor.getInstance().options.keyAttack.isDown()
                     || InputController.INSTANCE.getClickCount(MinecraftAccessor.getInstance().options.keyAttack) > 0
               )) {
               if (this.getPauseOnInteraction()) {
                  HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
                  if ((hitResult != null ? hitResult.getType() : null) == Type.BLOCK) {
                     break label87;
                  }
               }

               secondaryActive = MinecraftAccessor.getInstance().options.keyAttack.isDown();
               InputController.INSTANCE.resetKey(MinecraftAccessor.getInstance().options.keyAttack);
               entry.tickLeftClick();
               flag = true;
            }

            if (this.getWhileHoldingUse()
               && (
                  MinecraftAccessor.getInstance().options.keyUse.isDown()
                     || InputController.INSTANCE.getClickCount(MinecraftAccessor.getInstance().options.keyUse) > 0
               )) {
               if (Objects.equals(instant, Instant.Companion.getDISTANT_PAST())) {
                  instant = System.INSTANCE.now();
               }

               if (KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(System.INSTANCE.now(), instant), DurationKt.toDuration(this.getUseStartDelay().intValue(), DurationUnit.MILLISECONDS))
                     >= 0
                  && (!this.getPauseOnInteraction() || !MinecraftAccessor.getPlayer().isUsingItem())) {
                  altActive = MinecraftAccessor.getInstance().options.keyUse.isDown();
                  InputController.INSTANCE.resetKey(MinecraftAccessor.getInstance().options.keyUse);
                  entry.tickRightClick();
                  flag = true;
               }
            } else {
               instant = Instant.Companion.getDISTANT_PAST();
            }

            if (!flag) {
               entry.reset();
            }
         }
      }
   }

   public static final boolean shouldClickerReadyFallback() {
      return INSTANCE.getItemFilterMode() == 0;
   }




   public static final boolean shouldClickerReadyExtra() {
      return INSTANCE.getMode() != 2 || !INSTANCE.getWhileHoldingUse();
   }

   public static final boolean shouldClickerReadyAuxiliary() {
      return INSTANCE.getMode() == 2;
   }


   private List getItemFilterList() {
      return (List)itemFilterListSetting.getValueDelegate(this, DELEGATED_PROPERTIES[9]);
   }

   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      active = false;
   }

   @Override
   public SettingCategory getSettingCategory() {
      return autoClickerCategory;
   }




   public static final Unit resolveEnabled(boolean flag) {
      boolean matched = switch (INSTANCE.getMode()) {
         case 0 -> flag;
         case 1 -> true;
         default -> false;
      };
      if (matched) {
         active = !active;
      }

      return Unit.INSTANCE;
   }








   private int getItemFilterMode() {
      return ((Number)itemFilterModeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[8])).intValue();
   }

   private Number getUseStartDelay() {
      return (Number)useStartDelaySetting.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
   }

   private boolean getWhileHoldingAttack() {
      return (Boolean)whileHoldingAttackSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(AutoClickerFeature.class, "mode", "getMode()I", 0),
         new PropertyReference1Impl(
            AutoClickerFeature.class, "keybind", "getKeybind()Lzip/nebula/client/config/setting/Keybind;", 0
         ),
         new PropertyReference1Impl(AutoClickerFeature.class, "buttonToPress", "getButtonToPress()I", 0),
         new PropertyReference1Impl(AutoClickerFeature.class, "whileHoldingAttack", "getWhileHoldingAttack()Z", 0),
         new PropertyReference1Impl(AutoClickerFeature.class, "whileHoldingUse", "getWhileHoldingUse()Z", 0),
         new PropertyReference1Impl(AutoClickerFeature.class, "cps", "getCps()Lzip/nebula/client/config/setting/MinMaxValue;", 0),
         new PropertyReference1Impl(AutoClickerFeature.class, "pauseOnInteraction", "getPauseOnInteraction()Z", 0),
         new PropertyReference1Impl(AutoClickerFeature.class, "useStartDelay", "getUseStartDelay()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(AutoClickerFeature.class, "itemFilterMode", "getItemFilterMode()I", 0),
         new PropertyReference1Impl(AutoClickerFeature.class, "itemFilterList", "getItemFilterList()Ljava/util/List;", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      FeatureBase featureBase = INSTANCE;
      String[] strs = new String[]{"Toggle", "Hold", "While Holding Attack/Use"};
      modeDelegate = FeatureBase.selectorSettingWithDefaults(featureBase, 0, "Auto Clicker Mode", null, strs, null, null, 52, null);
      Key keyFromCode = InputController.INSTANCE.getKeyFromCode(-1);
      autoClickerKeybindSetting = FeatureBase.keybindSettingWithDefaults(
         INSTANCE, keyFromCode, "Auto Clicker Keybind", null, ((kotlin.jvm.functions.Function1) boolVal -> AutoClickerFeature.resolveEnabled(((java.lang.Boolean) boolVal).booleanValue())), ((kotlin.jvm.functions.Function0) AutoClickerFeature::shouldClickerReadyExtended), null, 36, null
      );
      featureBase = INSTANCE;
      String[] strs2 = new String[]{"Left", "Right"};
      buttonToPressDelegate = FeatureBase.selectorSettingWithDefaults(featureBase, 0, "Button to Press", null, strs2, ((kotlin.jvm.functions.Function0) AutoClickerFeature::shouldClickerReadyAuxiliary), null, 36, null);
      featureBase = INSTANCE;
      String[] strs3 = new String[]{"None", "Blacklist", "Whitelist"};
      itemFilterModeDelegate = FeatureBase.selectorSettingWithDefaults(featureBase, 0, "Item Filter", null, strs3, null, null, 52, null);
   }

   public static final boolean shouldClickerReadyExtended() {
      return INSTANCE.getMode() == 2;
   }

}
