package zip.nebula.client.feature.rift.snake;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.text.StringsKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.StainedGlassPaneBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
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
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.skills.RiftModule;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
public final class TimiteFeature implements FeatureBase {
   public static final TimiteFeature INSTANCE = new TimiteFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory timiteCategory = ConfigManager.getOrCreateCategoryWithDefaults(RiftModule.INSTANCE.getConfigManager(), "Timite", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Timite Helper", "Auto-switches between Pickaxe and Time Gun based on ore color", null, null, 24, null
   );
   public static final ToggleSetting autoMineSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Timite Auto Mine", "Automatically mines the ore after changing it", ((kotlin.jvm.functions.Function0) TimiteFeature::shouldTimiteNow), null, 16, null
   );
   public static final DropdownSetting modeDelegate;
   public static boolean active;
   public static boolean currentActive;
   public static boolean primaryActive;

   private boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }


   public static final boolean shouldTimite() {
      return !INSTANCE.getEnabled();
   }




   private boolean getAutoMine() {
      return (Boolean)autoMineSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   public static final boolean shouldTimiteNow() {
      return !INSTANCE.getEnabled();
   }


   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (this.getEnabled()) {
         if (SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.THE_RIFT) {
            if (Objects.equals(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), "The Mountaintop")) {
               if (!MacroLifecycleManager.INSTANCE.hasState()) {
                  if (!HotbarSwapManager.INSTANCE.isState()) {
                     HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
                     BlockHitResult blockHitResult = hitResult instanceof BlockHitResult ? (BlockHitResult)hitResult : null;
                     BlockPos pos = blockHitResult != null ? blockHitResult.getBlockPos() : null;
                     BlockState blockState;
                     if (pos != null) {
                        blockState = MinecraftAccessor.getLevel().getBlockState(pos);
                     } else {
                        blockState = null;
                     }

                     BlockState blockState2 = blockState;
                     Block block = blockState2 != null ? blockState2.getBlock() : null;
                     if (!(block instanceof StainedGlassPaneBlock)) {
                        if (currentActive) {
                           InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyUse);
                           currentActive = false;
                        }

                        if (primaryActive) {
                           InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
                           primaryActive = false;
                        }
                     } else {
                        DyeColor color = ((StainedGlassPaneBlock)block).getColor();
                        DyeColor dyeColor;
                        switch (this.getMode()) {
                           case 0:
                              dyeColor = DyeColor.LIGHT_BLUE;
                              break;
                           case 1:
                              dyeColor = DyeColor.BLUE;
                              break;
                           case 2:
                              dyeColor = DyeColor.PURPLE;
                              break;
                           default:
                              return;
                        }

                        DyeColor dyeColor2 = dyeColor;
                        if (color == dyeColor2) {
                           if (MinecraftAccessor.getInstance().options.keyUse.isDown()) {
                              InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyUse);
                           }

                           if (!StringsKt.contains(MinecraftAccessor.getPlayer().getMainHandItem().getHoverName().getString(), "Pickaxe", true)) {
                              String[] strs = new String[]{"Pickaxe"};
                              Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCountExtra(strs);
                              if (intVal != null) {
                                 int idx = intVal;
                                 HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, idx, false, null, 6, null);
                              }
                           } else {
                              if (!MinecraftAccessor.getInstance().options.keyAttack.isDown()) {
                                 if (active || this.getAutoMine()) {
                                    InputController.INSTANCE.pressKey(MinecraftAccessor.getInstance().options.keyAttack);
                                    primaryActive = true;
                                 }

                                 active = false;
                              }
                           }
                        } else {
                           boolean flag = switch (this.getMode()) {
                              case 0 -> false;
                              case 1 -> color == DyeColor.LIGHT_BLUE;
                              case 2 -> color == DyeColor.LIGHT_BLUE || color == DyeColor.BLUE;
                              default -> false;
                           };
                           if (flag) {
                              if (MinecraftAccessor.getInstance().options.keyAttack.isDown()) {
                                 InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
                                 active = true;
                              }

                              String[] strs2 = new String[]{"Time Gun"};
                              Integer intVal2 = SkyBlockMenuHelper.INSTANCE.resolveCountExtra(strs2);
                              if (intVal2 == null) {
                                 return;
                              }

                              int index = intVal2;
                              if (MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() != index) {
                                 HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, index, false, null, 6, null);
                                 return;
                              }

                              if (!MinecraftAccessor.getInstance().options.keyUse.isDown()) {
                                 InputController.INSTANCE.pressKey(MinecraftAccessor.getInstance().options.keyUse);
                                 currentActive = true;
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @Override
   public SettingCategory getSettingCategory() {
      return timiteCategory;
   }











   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(TimiteFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(TimiteFeature.class, "autoMine", "getAutoMine()Z", 0),
         new PropertyReference1Impl(TimiteFeature.class, "mode", "getMode()I", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      FeatureBase featureBase = INSTANCE;
      String[] strs = new String[]{"Youngite", "Timite", "Obsolite"};
      modeDelegate = FeatureBase.selectorSettingWithDefaults(featureBase, 0, "Timite Mode", null, strs, ((kotlin.jvm.functions.Function0) TimiteFeature::shouldTimite), null, 36, null);
   }

   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      active = false;
      currentActive = false;
      primaryActive = false;
   }

   private int getMode() {
      return ((Number)modeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[2])).intValue();
   }

}
