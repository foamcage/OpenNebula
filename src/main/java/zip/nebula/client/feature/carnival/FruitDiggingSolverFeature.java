package zip.nebula.client.feature.carnival;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.List;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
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
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.general.CarnivalModule;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;

public final class FruitDiggingSolverFeature implements FeatureBase {
   public static final FruitDiggingSolverFeature INSTANCE = new FruitDiggingSolverFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory fruitDiggingSolverCategory = ConfigManager.getOrCreateCategoryWithDefaults(CarnivalModule.INSTANCE.getConfigManager(), "Fruit Digging Solver", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE,
      false,
      "Fruit Digging Solver",
      "While you play Fruit Digging yourself, marks the cell to dig next with the shovel mode to use, and shows the clues over the board.",
      null,
      null,
      24,
      null
   );
   public static boolean solverActive;

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      boolean flag;
      label20: {
         if (this.getEnabled() && MacroLifecycleManager.INSTANCE.getActiveMacro() != CarnivalMacroFeature.INSTANCE) {
            String[] strs = new String[]{FruitDiggingGame.INSTANCE.getStartChatTrigger()};
            if (SkyBlockMenuHelper.INSTANCE.resolveCount(strs) != null) {
               flag = true;
               break label20;
            }
         }

         flag = false;
      }

      boolean matched = flag;
      if (!matched) {
         this.deactivateSolver();
      } else {
         solverActive = true;
         FruitDiggingGame.INSTANCE.tickSolverOnly();
      }
   }

   @Subscribe
   private void onReceive(ChatEvent.Receive receive) {
      if (solverActive) {
         FruitDiggingGame.INSTANCE.onChatMessage(receive);
      }
   }

   private boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }





   @Subscribe
   private void onPre(PacketProcessEvent.Pre pre) {
      if (solverActive) {
         FruitDiggingGame.INSTANCE.onPacketReceive(pre);
      }
   }

   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      this.deactivateSolver();
   }


   @Override
   public SettingCategory getSettingCategory() {
      return fruitDiggingSolverCategory;
   }











   @Subscribe
   private void onRender3DEvent(Render3DEvent render3DEvent) {
      if (solverActive) {
         FruitDiggingGame.INSTANCE.onRenderWorld(render3DEvent);
      }
   }

   static {
      KProperty[] kPropertys = new KProperty[]{new PropertyReference1Impl(FruitDiggingSolverFeature.class, "enabled", "getEnabled()Z", 0)};
      DELEGATED_PROPERTIES = kPropertys;
   }

   private void deactivateSolver() {
      if (solverActive) {
         FruitDiggingGame.INSTANCE.onGameStop();
      }

      solverActive = false;
   }

   @Subscribe
   private void onSend(PacketEvent.Send send) {
      if (solverActive) {
         FruitDiggingGame.INSTANCE.onClientTick(send);
      }
   }

   @Subscribe
   private void onChanged(BlockUpdateEvent.Changed changed) {
      if (solverActive) {
         FruitDiggingGame.INSTANCE.onBlockUpdate(changed);
      }
   }

}
