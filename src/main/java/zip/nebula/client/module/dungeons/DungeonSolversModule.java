package zip.nebula.client.module.dungeons;

import androidx.compose.ui.graphics.Color;
import java.util.List;
import kotlin.collections.CollectionsKt;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.dungeonsolvers.terminal.ArrowAlignDeviceFeature;
import zip.nebula.client.feature.dungeonsolvers.puzzle.BlazeSolverFeature;
import zip.nebula.client.feature.dungeonsolvers.puzzle.BoulderSolverFeature;
import zip.nebula.client.feature.dungeonsolvers.puzzle.CreeperBeamSolverFeature;
import zip.nebula.client.feature.dungeonsolvers.puzzle.IceFillSolverFeature;
import zip.nebula.client.feature.dungeonsolvers.puzzle.IcePathSolverFeature;
import zip.nebula.client.feature.dungeonsolvers.terminal.LeversDeviceFeature;
import zip.nebula.client.feature.dungeonsolvers.puzzle.LividSolverFeature;
import zip.nebula.client.feature.dungeonsolvers.puzzle.QuizSolverFeature;
import zip.nebula.client.feature.dungeonsolvers.terminal.ShootTargetsDeviceFeature;
import zip.nebula.client.feature.dungeonsolvers.terminal.SimonSaysDeviceFeature;
import zip.nebula.client.feature.dungeonsolvers.puzzle.TeleportMazeSolverFeature;
import zip.nebula.client.feature.dungeonsolvers.terminal.TerminalAuraFeature;
import zip.nebula.client.feature.dungeonsolvers.terminal.TerminalHudFeature;
import zip.nebula.client.feature.dungeonsolvers.terminal.TerminalOverlayState;
import zip.nebula.client.feature.dungeonsolvers.terminal.TerminalSolverFeature;
import zip.nebula.client.feature.dungeonsolvers.puzzle.ThreeWeirdosSolverFeature;
import zip.nebula.client.feature.dungeonsolvers.puzzle.TicTacToeSolverFeature;
import zip.nebula.client.feature.dungeonsolvers.puzzle.WaterBoardSolverFeature;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.FeatureModule;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;

import zip.nebula.client.ui.compose.facade.ComposeGraphics;
public final class DungeonSolversModule extends FeatureModule {
   public static final DungeonSolversModule INSTANCE = new DungeonSolversModule();
   public static final String PUZZLE = "puzzle";
   public static final Role role = Role.Premium;
   public static boolean active;
   public static List ITEMS;
   @Override
   public Role getRequiredRole() {
      return role;
   }

   public final boolean isActive() {
      return active;
   }

   public long getDungeonSolvers() {
      return DungeonUtilsModule.INSTANCE.getTimestamp();
   }

   @Override
   public void registerFeatures() {
      super.registerFeatures();
      active = this.isAccessible();
   }

   @Override
   public String getIconName() {
      return PUZZLE;
   }

   @Override
   public List getEventListeners() {
      ensureListsInitialized();
      return ITEMS;
   }

   @Override
   public Color getAccentColor() {
      return ComposeGraphics.colorBox(this.getDungeonSolvers());
   }

   @Override
   public void unregisterFeatures() {
      active = false;
      SimonSaysDeviceFeature.INSTANCE.updateSaysDevice();
      LeversDeviceFeature.INSTANCE.resetLeversDevice();
      ArrowAlignDeviceFeature.INSTANCE.updateAlignDeviceNow();
      ShootTargetsDeviceFeature.INSTANCE.resetTargetsDevice();
      TerminalSolverFeature.INSTANCE.updateTerminalSolver();
      TerminalOverlayState.INSTANCE.updateOverlayState();
      TerminalHudFeature.INSTANCE.updateSectionHudNow();
      TerminalAuraFeature.INSTANCE.updateComponentNow();
      super.unregisterFeatures();
   }

   public DungeonSolversModule() {
      super("Dungeons", "Dungeon Solvers", "Solvers for dungeon puzzles, F7 terminals and devices, and Livid, with optional auto mode.");
   }



   private static volatile boolean listsInitialized = false;

   private static synchronized void ensureListsInitialized() {
      if (listsInitialized) {
         return;
      }
         FeatureBase[] featureBases = new FeatureBase[]{
            BlazeSolverFeature.INSTANCE,
            BoulderSolverFeature.INSTANCE,
            CreeperBeamSolverFeature.INSTANCE,
            IceFillSolverFeature.INSTANCE,
            IcePathSolverFeature.INSTANCE,
            QuizSolverFeature.INSTANCE,
            TeleportMazeSolverFeature.INSTANCE,
            TicTacToeSolverFeature.INSTANCE,
            ThreeWeirdosSolverFeature.INSTANCE,
            WaterBoardSolverFeature.INSTANCE,
            LividSolverFeature.INSTANCE,
            SimonSaysDeviceFeature.INSTANCE,
            LeversDeviceFeature.INSTANCE,
            ArrowAlignDeviceFeature.INSTANCE,
            ShootTargetsDeviceFeature.INSTANCE,
            TerminalAuraFeature.INSTANCE,
            TerminalSolverFeature.INSTANCE,
            TerminalHudFeature.INSTANCE
         };
         ITEMS = CollectionsKt.listOf(featureBases);
      listsInitialized = true;
   }
}
