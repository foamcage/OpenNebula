package zip.nebula.client.feature.kuudrautils;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.world.entity.monster.cubemob.MagmaCube;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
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
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.combat.KuudraUtilsModule;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.skyblock.wardrobe.WardrobeSwapperTask;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
public final class AutoRendFeature implements FeatureBase {
   public static final AutoRendFeature INSTANCE = new AutoRendFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory autoRendCategory = ConfigManager.getOrCreateCategoryWithDefaults(KuudraUtilsModule.INSTANCE.getConfigManager(), "Auto Rend", null, 2, null);
   public static final KeybindSetting autoRendSetting = FeatureBase.keybindSettingWithDefaults(
      INSTANCE,
      InputController.INSTANCE.getKeyFromCode(-1),
      "Auto Rend",
      "Automatically use Bone Boomerang, Atomsplit Katana, End Stone Sword and optionally Hyperion to kill Kuudra quickly.",
      ((kotlin.jvm.functions.Function1) boolVal -> AutoRendFeature.handleKeybind(((java.lang.Boolean) boolVal).booleanValue())),
      null,
      null,
      48,
      null
   );
   public static final SliderSetting wardrobeSlotSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 0, "Wardrobe Slot", null, 0, 9, 0, null, null, null, 484, null
   );
   public static final SliderSetting wardrobeSlotSwitchBackSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 0, "Wardrobe Slot Switch Back", null, 0, 18, 0, null, ((kotlin.jvm.functions.Function0) AutoRendFeature::isKeybind), null, 356, null
   );
   public static boolean active;
   public static int counter;
   public static int activeCounter;


   private Number getWardrobeSlot() {
      return (Number)wardrobeSlotSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   private Number getWardrobeSlotSwitchBack() {
      return (Number)wardrobeSlotSwitchBackSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }




   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (active) {
         if (!this.hasKeybind()) {
            this.handleAutoRend("Disabled");
         } else {
            activeCounter += -1;
            if (activeCounter <= 0 && !WardrobeSwapperTask.INSTANCE.isRunning() && !HotbarSwapManager.INSTANCE.isState()) {
               SkyBlockMenuHelper skyBlockMenuHelper = SkyBlockMenuHelper.INSTANCE;
               String[] strs = new String[]{"STARRED_BONE_BOOMERANG", "BONE_BOOMERANG"};
               Integer intVal = skyBlockMenuHelper.resolveCount(strs);
               if (intVal != null) {
                  int idx = intVal;
                  skyBlockMenuHelper = SkyBlockMenuHelper.INSTANCE;
                  String[] strs2 = new String[]{"ATOMSPLIT_KATANA"};
                  Integer intVal2 = skyBlockMenuHelper.resolveCount(strs2);
                  if (intVal2 == null) {
                     this.handleAutoRend("You don't have Atomsplit Katana in your hotbar!");
                  } else {
                     int index = intVal2;
                     skyBlockMenuHelper = SkyBlockMenuHelper.INSTANCE;
                     String[] strs3 = new String[]{"END_STONE_SWORD"};
                     Integer intVal3 = skyBlockMenuHelper.resolveCount(strs3);
                     if (intVal3 != null) {
                        int index2 = intVal3;
                        if (this.getWardrobeSlot().intValue() == 0) {
                           this.handleAutoRend("You need to set up wardrobe slot(s) in the config!");
                        } else {
                           switch (counter) {
                              case 0:
                                 HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, idx, false, null, 6, null);
                                 counter = 1;
                                 break;
                              case 1:
                                 InputController.INSTANCE.rightClick();
                                 counter = 2;
                                 break;
                              case 2:
                                 HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, index, false, null, 6, null);
                                 counter = 3;
                                 break;
                              case 3:
                                 if (MinecraftAccessor.getInstance().gui.screen() != null) {
                                    this.handleAutoRend("Interrupted! Other GUI screen is open.");
                                    return;
                                 }

                                 NebulaChatLogger.valueWithDefaults("/wd", false, 2, null);
                                 counter = 4;
                                 break;
                              case 4:
                                 if (SkyBlockMenuHelper.INSTANCE.getTextAlt() == null) {
                                    return;
                                 }

                                 activeCounter = 3;
                                 counter = 5;
                                 break;
                              case 5:
                                 skyBlockMenuHelper = SkyBlockMenuHelper.INSTANCE;
                                 String[] strs4 = new String[]{"Slot " + this.getWardrobeSlot().intValue() + ":"};
                                 Integer intVal4 = skyBlockMenuHelper.resolveCountFallback(strs4);
                                 if (intVal4 == null) {
                                    SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
                                    this.handleAutoRend("Could not find wardrobe slot!");
                                    return;
                                 }

                                 ItemStack stack = SkyBlockMenuHelper.INSTANCE.resolveItemStack(intVal4);
                                 if (stack == null || stack.isEmpty()) {
                                    return;
                                 }

                                 Item itemStack = stack.getItem();
                                 if (!(itemStack instanceof DyeItem)) {
                                    return;
                                 }

                                 DyeColor dyeColor = SkyBlockItemUtils.resolveDyeColor(stack);
                                 switch (dyeColor) {
                                    case LIME:
                                       SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
                                       this.handleAutoRend("Interrupted! Wardrobe slot is already equipped!");
                                       return;
                                    case RED:
                                       SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
                                       this.handleAutoRend("Interrupted! Wardrobe slot is locked!");
                                       return;
                                    case PINK:
                                       SkyBlockMenuHelper.applyWithDefaults(SkyBlockMenuHelper.INSTANCE, intVal4, ClickAction.PRIMARY, null, 4, null);
                                       activeCounter = 2;
                                       counter = 6;
                                       return;
                                    case null:
            default:
                                       SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
                                       this.handleAutoRend("Interrupted! Could not determine slot status!");
                                       return;
                                 }
                              case 6:
                                 SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
                                 counter = 7;
                                 break;
                              case 7:
                                 if (!Objects.equals(MinecraftAccessor.getPlayer().getInventory().getItem(idx).getItem(), Items.BONE)) {
                                    return;
                                 }

                                 HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, index2, false, null, 6, null);
                                 counter = 8;
                                 break;
                              case 8:
                                 InputController.INSTANCE.rightClick();
                                 counter = 9;
                                 break;
                              case 9:
                                 HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, idx, false, null, 6, null);
                                 counter = 10;
                                 break;
                              case 10:
                                 InputController.INSTANCE.leftClick();
                                 counter = this.getWardrobeSlotSwitchBack().intValue() != 0 ? 11 : 12;
                                 break;
                              case 11:
                                 WardrobeSwapperTask.INSTANCE.applyCount(this.getWardrobeSlotSwitchBack().intValue(), new WardrobeSwapperTask.WardrobeSettings(null, null, 3, null));
                                 counter = 12;
                                 break;
                              case 12:
                                 AABB bounds = MinecraftAccessor.getPlayer().getBoundingBox().inflate(10.0, 10.0, 10.0);
                                 boolean flag = false;
                                 Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
                                 boolean matched = false;
                                 Sequence sequence2 = SequencesKt.filter(sequence, AutoRendFeature.MagmaCubeFilter.INSTANCE);
                                 flag = false;
                                 Iterator it = sequence2.iterator();

                                 while (true) {
                                    boolean matched2;
                                    if (it.hasNext()) {
                                       Object obj = it.next();
                                       MagmaCube magmaCube = (MagmaCube)obj;
                                       if (!magmaCube.isAlive()) {
                                          continue;
                                       }

                                       matched2 = true;
                                    } else {
                                       matched2 = false;
                                    }

                                    boolean matched3 = matched2;
                                    skyBlockMenuHelper = SkyBlockMenuHelper.INSTANCE;
                                    String[] strs5 = new String[]{"HYPERION"};
                                    Integer intVal5 = skyBlockMenuHelper.resolveCount(strs5);
                                    if (!matched3 || intVal5 == null) {
                                       this.handleAutoRend("Completed Auto Rend sequence!");
                                       return;
                                    }

                                    HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, intVal5, false, null, 6, null);
                                    counter = 13;
                                    return;
                                 }
                              case 13:
                                 InputController.INSTANCE.rightClick();
                                 this.handleAutoRend("Completed Auto Rend sequence!");
                           }
                        }
                     } else {
                        this.handleAutoRend("You don't have End Stone Sword in your hotbar!");
                     }
                  }
               } else {
                  this.handleAutoRend("You don't have (Starred) Bone Boomerang in your hotbar!");
               }
            }
         }
      }
   }


   @Override
   public SettingCategory getSettingCategory() {
      return autoRendCategory;
   }











   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(
            AutoRendFeature.class, "keybind", "getKeybind()Lzip/nebula/client/config/setting/Keybind;", 0
         ),
         new PropertyReference1Impl(AutoRendFeature.class, "wardrobeSlot", "getWardrobeSlot()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(AutoRendFeature.class, "wardrobeSlotSwitchBack", "getWardrobeSlotSwitchBack()Ljava/lang/Number;", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
   }

   public static final boolean isKeybind() {
      return INSTANCE.getWardrobeSlot().intValue() == 0;
   }

   private void handleAutoRend(String str) {
      active = false;
      counter = 0;
      activeCounter = 0;
      NebulaChatLogger.processText("Auto Rend", str);
   }

   public final void updateDisabled() {
      if (active) {
         this.handleAutoRend("Disabled");
      } else if (this.hasKeybind()) {
         active = true;
         counter = 0;
         activeCounter = 0;
         NebulaChatLogger.processText("Auto Rend", "Running Auto Rend sequence...");
      }
   }


   private boolean hasKeybind() {
      return MinecraftAccessor.getPlayer() != null
         && MinecraftAccessor.getLevel() != null
         && SkyBlockProfileTracker.INSTANCE.isSecondaryActive()
         && (SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.KUUDRAS_HOLLOW || SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.PRIVATE_ISLAND);
   }

   public static final Unit handleKeybind(boolean flag) {
      if (flag && MinecraftAccessor.getInstance().gui.screen() == null) {
         INSTANCE.updateDisabled();
      }

      return Unit.INSTANCE;
   }

   public static final class MagmaCubeFilter implements Function1 {
      public static final AutoRendFeature.MagmaCubeFilter INSTANCE;
      public static int counter;

      public final Boolean canCubeFilter(Object obj) {
         return obj instanceof MagmaCube;
      }

      @Override
      public Object invoke(Object obj) {
         return this.canCubeFilter(obj);
      }

      static {
         if (getCounter() == 0) {
            setCounter(49);
         }

         INSTANCE = new AutoRendFeature.MagmaCubeFilter();
      }

      public static void setCounter(int idx) {
         counter = idx;
      }

      public static int getCounter() {
         return counter;
      }

      public static int resolveCubeFilter() {
         return 0;
      }
   }

   
}
