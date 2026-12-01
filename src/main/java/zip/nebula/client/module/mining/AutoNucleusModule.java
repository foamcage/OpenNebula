package zip.nebula.client.module.mining;

import androidx.compose.ui.graphics.Color;
import dev.rollczi.litecommands.annotations.command.Command;
import dev.rollczi.litecommands.annotations.permission.Permission;
import java.util.List;
import java.util.Map.Entry;
import kotlin.collections.CollectionsKt;
import zip.nebula.client.feature.autonucleus.AutoNucleusFeature;
import zip.nebula.client.feature.autonucleus.setup.AutoNucleusShareCodec;
import zip.nebula.client.feature.autonucleus.crystal.CrystalPlacementTracker;
import zip.nebula.client.feature.autonucleus.crystal.CrystalZoneState;
import zip.nebula.client.feature.autonucleus.temple.JungleTempleController;
import zip.nebula.client.feature.autonucleus.setup.LobbySetupFeature;
import zip.nebula.client.feature.autonucleus.crystal.NucleusCrystalStatus;
import zip.nebula.client.feature.autonucleus.setup.NucleusRouteValidator;
import zip.nebula.client.feature.autonucleus.setup.NucleusSlotQueue;
import zip.nebula.client.feature.autonucleus.setup.NucleusWaypointRole;
import zip.nebula.client.feature.autonucleus.temple.TempleSkipController;
import zip.nebula.client.feature.autonucleus.setup.ZoneSpot;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.FeatureModule;
import zip.nebula.client.util.text.NebulaChatLogger;

import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class AutoNucleusModule extends FeatureModule {
   public static final AutoNucleusModule INSTANCE = new AutoNucleusModule();
   public static final String GEM_LABEL = "gem";
   public static final Role requiredRole = Role.Alpha;
   public static List ITEMS;
   @Override
   public Role getRequiredRole() {
      return requiredRole;
   }

   public long getTimestamp() {
      return MiningModule.INSTANCE.getTINT_COLOR();
   }

   @Override
   public String getIconName() {
      return GEM_LABEL;
   }

   @Override
   public List getEventListeners() {
      Object[] objs = new Object[]{LobbySetupFeature.INSTANCE, CrystalPlacementTracker.INSTANCE, JungleTempleController.INSTANCE, NucleusSlotQueue.INSTANCE, TempleSkipController.INSTANCE};
      return CollectionsKt.listOf(objs);
   }

   @Override
   public Color getAccentColor() {
      return ComposeGraphics.colorBox(this.getTimestamp());
   }

   @Override
   public List getMacros() {
      return CollectionsKt.listOf(AutoNucleusFeature.INSTANCE);
   }

   @Override
   public List getFeatures() {
      ensureListsInitialized();
      return ITEMS;
   }

   public AutoNucleusModule() {
      super("Mining", "Auto Nucleus", "Loops Crystal Nucleus runs in a Crystal Hollows lobby you set up once.");
   }

   @Command(
      name = "nebula nucleus"
   )
   public final static class AutoNucleusCommand {
      public static final AutoNucleusModule.AutoNucleusCommand INSTANCE = new AutoNucleusModule.AutoNucleusCommand();

      @dev.rollczi.litecommands.annotations.execute.Execute(
         name = "status"
      )
      public final void executeStatus() {
         NucleusRouteValidator uiState = LobbySetupFeature.INSTANCE.getUiState();
         if (uiState == null) {
            NebulaChatLogger.processTextSecondary("Auto Nucleus", "There's no setup for this lobby.");
         } else {
            NucleusRouteValidator nucleusRouteValidator = uiState;
            NebulaChatLogger.processText("Auto Nucleus", "Lobby " + nucleusRouteValidator.getLabel() + ", can start: " + nucleusRouteValidator.isReadyPrimary());
            Iterable stateList = nucleusRouteValidator.getStateList();
            int idx = 0;

            for (Object item : stateList) {
               int index = idx++;
               if (index < 0) {
                  CollectionsKt.throwIndexOverflow();
               }

               CrystalZoneState crystalZoneState = (CrystalZoneState)item;
               String str = KotlinStdlib.joinToString(crystalZoneState.getSpots().entrySet(), null, null, null, 0, null, ((kotlin.jvm.functions.Function1) entry -> AutoNucleusModule.AutoNucleusCommand.resolveText((java.util.Map.Entry) entry)), 31);
               int index2 = index + 1;
               String label = crystalZoneState.getZone().getLabel();
               String text = crystalZoneState.getProgress().getText();
               NucleusCrystalStatus readinessStatus = crystalZoneState.getReadinessStatus();
               String text2 = label;
               NebulaChatLogger.processText("Auto Nucleus", index2 + ". " + text2 + ": " + readinessStatus + " | " + str + " | " + text);
            }

            NebulaChatLogger.processText("Auto Nucleus", "Back: " + nucleusRouteValidator.getUiState().getText());
            String labelAlt = nucleusRouteValidator.getLabelAlt();
            if (labelAlt != null) {
               String text3 = labelAlt;
               NebulaChatLogger.processTextSecondary("Auto Nucleus", text3);
            }
         }
      }

      @dev.rollczi.litecommands.annotations.execute.Execute(
         name = "close"
      )
      public final void executeClose() {
         LobbySetupFeature.INSTANCE.updateLobbySetupSecondary();
      }

      @dev.rollczi.litecommands.annotations.execute.Execute(
         name = "skip"
      )
      @Permission({"nebula.dev"})
      public final void executeSkip() {
         TempleSkipController.INSTANCE.updateStopped();
      }

      @dev.rollczi.litecommands.annotations.execute.Execute(
         name = "setup"
      )
      public final void executeSetup() {
         LobbySetupFeature.INSTANCE.updateLobbySetupAlt();
      }

      @dev.rollczi.litecommands.annotations.execute.Execute(
         name = "export"
      )
      public final void executeExport() {
         AutoNucleusShareCodec.INSTANCE.updateShareCodec();
      }

      public static final CharSequence resolveText(Entry entry) {
         NucleusWaypointRole key = (NucleusWaypointRole)entry.getKey();
         ZoneSpot value = (ZoneSpot)entry.getValue();
         return key.getLabel() + " " + value.getPos().toShortString() + " " + value.getSource();
      }

      @dev.rollczi.litecommands.annotations.execute.Execute(
         name = "import"
      )
      public final void executeImport() {
         AutoNucleusShareCodec.INSTANCE.updateShareCodecSecondary();
      }
   }

   private static volatile boolean listsInitialized = false;

   private static synchronized void ensureListsInitialized() {
      if (listsInitialized) {
         return;
      }
         ITEMS = CollectionsKt.listOf(AutoNucleusModule.AutoNucleusCommand.INSTANCE);
      listsInitialized = true;
   }
}
