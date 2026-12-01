package zip.nebula.client.module.mining;

import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import dev.rollczi.litecommands.annotations.argument.Arg;
import dev.rollczi.litecommands.annotations.command.Command;
import dev.rollczi.litecommands.annotations.permission.Permission;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Inventory;
import zip.nebula.client.feature.economy.tracker.LootValueTracker;
import zip.nebula.client.feature.mining.AutoDrillRefuelTask;
import zip.nebula.client.feature.mining.BlockMiningController;
import zip.nebula.client.feature.mining.HeatManagementTask;
import zip.nebula.client.feature.mining.MiningMacroFeature;
import zip.nebula.client.feature.mining.MithrilGourmandHandler;
import zip.nebula.client.feature.mining.core.PristineDropTracker;
import zip.nebula.client.feature.miningqol.forge.AutoForgeFeature;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.FeatureModule;
import zip.nebula.client.util.player.MinecraftAccessor;

import zip.nebula.client.ui.compose.facade.ComposeGraphics;
public final class MiningModule extends FeatureModule {
   public static final MiningModule INSTANCE = new MiningModule();
   public static final String PICKAXE = "pickaxe";
   public static final long TINT_COLOR = ColorKt.Color(4286356735L);
   public static final Role role = Role.Premium;
   public static List items;
   public static List itemsPrimary;
   @Override
   public Role getRequiredRole() {
      return role;
   }

   public long getTINT_COLOR() {
      return TINT_COLOR;
   }

   @Override
   public String getIconName() {
      return PICKAXE;
   }

   @Override
   public List getEventListeners() {
      ensureListsInitialized();
      return items;
   }

   @Override
   public Color getAccentColor() {
      return ComposeGraphics.colorBox(this.getTINT_COLOR());
   }

   @Override
   public List getMacros() {
      return CollectionsKt.listOf(MiningMacroFeature.INSTANCE);
   }

   @Override
   public List getFeatures() {
      ensureListsInitialized();
      return itemsPrimary;
   }

   public MiningModule() {
      super("Mining", "Mining", "Mithril, gemstone, pure ore, glacite, umber and tungsten mining macro with custom routes.");
   }


   @Command(
      name = "nebula mining",
      aliases = {"nebula mine"}
   )
   public final static class MiningCommandHandler {
      public static final MiningModule.MiningCommandHandler INSTANCE = new MiningModule.MiningCommandHandler();

      @dev.rollczi.litecommands.annotations.execute.Execute(
         name = "autorefuel"
      )
      @Permission({"nebula.alpha"})
      public final void executeAutorefuel(@Arg("fuelId") String str) {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            Inventory inventory = player.getInventory();
            if (inventory != null) {
               int selectedSlot = inventory.getSelectedSlot();
               AutoDrillRefuelTask.INSTANCE.executeNativeUnit(Unit.INSTANCE, new AutoDrillRefuelTask.Settings(str, true, selectedSlot));
               return;
            }
         }
      }

      @dev.rollczi.litecommands.annotations.execute.Execute(
         name = "resetprofit"
      )
      public final void executeResetprofit() {
         MiningMacroFeature.INSTANCE.getSessionStats().processTargetSecondary();
         PristineDropTracker.INSTANCE.updateStatePrimary();
         LootValueTracker.INSTANCE.resetState();
      }

      @dev.rollczi.litecommands.annotations.execute.Execute(
         name = "forge"
      )
      public final void executeForge() {
         AutoForgeFeature.INSTANCE.updateAutoForgeNow();
      }
   }

   private static volatile boolean listsInitialized = false;

   private static synchronized void ensureListsInitialized() {
      if (listsInitialized) {
         return;
      }
         itemsPrimary = CollectionsKt.listOf(MiningModule.MiningCommandHandler.INSTANCE);
         Object[] objs = new Object[]{BlockMiningController.INSTANCE, AutoDrillRefuelTask.INSTANCE, MithrilGourmandHandler.INSTANCE, HeatManagementTask.INSTANCE, PristineDropTracker.INSTANCE};
         items = CollectionsKt.listOf(objs);
      listsInitialized = true;
   }
}
