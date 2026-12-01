package zip.nebula.client.feature.qol.action;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.text.StringsKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.world.item.ItemStack;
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
import zip.nebula.client.core.ActionLockRegistry;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.InputEvents.ClickInteractionEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.general.QolModule;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.MinecraftAccessor;

public final class ClickBlockerFeature implements FeatureBase {
   public static final ClickBlockerFeature INSTANCE = new ClickBlockerFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory clickBlockerCategory = ConfigManager.getOrCreateCategoryWithDefaults(QolModule.INSTANCE.getConfigManager(), "Click Blocker", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Enable Click Blocker", null, null, null, 28, null);
   public static final StringListSetting leftClickItemsSetting = FeatureBase.listSettingWithDefaults(
      INSTANCE, CollectionsKt.emptyList(), "Block Left Click", "Item display names (case-insensitive, partial match)", 0, 0, null, null, 120, null
   );
   public static final StringListSetting rightClickItemsSetting = FeatureBase.listSettingWithDefaults(
      INSTANCE, CollectionsKt.emptyList(), "Block Right Click", "Item display names (case-insensitive, partial match)", 0, 0, null, null, 120, null
   );

   @Subscribe(
      priority = 1000
   )
   private void onStartUseItem(ClickInteractionEvent.StartUseItem startUseItem) {
      if (this.canHandleItems(this.getRightClickItems())) {
         startUseItem.cancel();
      }
   }

   private List getLeftClickItems() {
      return (List)leftClickItemsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   @Subscribe(
      priority = 1000
   )
   private void onStartAttack(ClickInteractionEvent.StartAttack startAttack) {
      if (this.canHandleItems(this.getLeftClickItems())) {
         startAttack.cancel();
      }
   }


   @Subscribe(
      priority = 1000
   )
   private void onContinueAttack(ClickInteractionEvent.ContinueAttack continueAttack) {
      if (this.canHandleItems(this.getLeftClickItems())) {
         continueAttack.cancel();
      }
   }




   private boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }


   @Override
   public SettingCategory getSettingCategory() {
      return clickBlockerCategory;
   }

   private boolean canHandleItems(List list) {
      if (this.getEnabled()
         && !list.isEmpty()
         && !MacroLifecycleManager.INSTANCE.hasState()
         && !PathfindingEngine.INSTANCE.hasPathfindingEngine()
         && !ActionLockRegistry.INSTANCE.isAnyLockActive()) {
         ItemStack mainHandItem = MinecraftAccessor.getPlayer().getMainHandItem();
         if (mainHandItem.isEmpty()) {
            return false;
         } else {
            String str = NebulaRuntime.parseTextSecondary(mainHandItem.getHoverName().getString());
            Iterable iterable = list;
            boolean flag;
            if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
               flag = false;
            } else {
               Iterator it = iterable.iterator();

               flag = false;
               while (it.hasNext()) {

                  Object obj = it.next();
                  String text = (String)obj;
                  if (StringsKt.contains(str, text, true)) {
                     flag = true;
                     break;
                  }
               }
            }

            return flag;
         }
      } else {
         return false;
      }
   }







   private List getRightClickItems() {
      return (List)rightClickItemsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }





   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(ClickBlockerFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(ClickBlockerFeature.class, "leftClickItems", "getLeftClickItems()Ljava/util/List;", 0),
         new PropertyReference1Impl(ClickBlockerFeature.class, "rightClickItems", "getRightClickItems()Ljava/util/List;", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
   }

}
