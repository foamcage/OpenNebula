package zip.nebula.client.module.skills;

import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import java.util.List;
import kotlin.collections.CollectionsKt;
import zip.nebula.client.command.FishingTrashCommand;
import zip.nebula.client.feature.failsafes.detector.FailedRodCastFailsafe;
import zip.nebula.client.feature.failsafes.detector.LavaReplacedFailsafe;
import zip.nebula.client.feature.fishing.AutoBaitTask;
import zip.nebula.client.feature.fishing.AutoLotusEaterTask;
import zip.nebula.client.feature.fishing.tasks.AutoRainTask;
import zip.nebula.client.feature.fishing.tasks.BayouEntityMonitor;
import zip.nebula.client.feature.fishing.mechanics.FishingBobberOverlayRenderer;
import zip.nebula.client.feature.fishing.tasks.FishingCatchParser;
import zip.nebula.client.feature.fishing.tasks.FishingFlarePlacerTask;
import zip.nebula.client.feature.fishing.FishingMacroFeature;
import zip.nebula.client.feature.fishing.FishingPoolEscapeTask;
import zip.nebula.client.feature.fishing.FishingSpawnTracker;
import zip.nebula.client.feature.fishing.tasks.FishingTrashDropTask;
import zip.nebula.client.feature.fishing.tasks.FishingTrashManager;
import zip.nebula.client.feature.fishing.mechanics.FishingWaterChunkScanner;
import zip.nebula.client.feature.fishing.FrogglesHotspotTracker;
import zip.nebula.client.feature.fishing.PredictedHotspotOverlay;
import zip.nebula.client.feature.fishing.SeaCreatureCombatManager;
import zip.nebula.client.feature.fishing.mechanics.SeaCreatureOverlayRenderer;
import zip.nebula.client.feature.fishing.SeaCreatureSpotCache;
import zip.nebula.client.feature.fishing.SouthReachesRecoveryTask;
import zip.nebula.client.feature.fishing.mechanics.WaterSubmergeRecoveryTask;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.FeatureModule;

import zip.nebula.client.ui.compose.facade.ComposeGraphics;
public final class FishingModule extends FeatureModule {
   public static final FishingModule INSTANCE = new FishingModule();
   public static final String FISH = "fish";
   public static final long LAST_TIMESTAMP = ColorKt.Color(4282032360L);
   public static final Role role = Role.Premium;
   public static List ITEMS;
   public static List ACTIVE_ITEMS;
   @Override
   public Role getRequiredRole() {
      return role;
   }

   @Override
   public void registerFeatures() {
      if (this.isAccessible()) {
         FishingTrashManager.INSTANCE.updateFishingTrash();
      }

      super.registerFeatures();
   }

   public long getLAST_TIMESTAMP() {
      return LAST_TIMESTAMP;
   }

   @Override
   public String getIconName() {
      return FISH;
   }

   @Override
   public List getEventListeners() {
      ensureListsInitialized();
      return ITEMS;
   }

   @Override
   public Color getAccentColor() {
      return ComposeGraphics.colorBox(this.getLAST_TIMESTAMP());
   }

   @Override
   public List getMacros() {
      return CollectionsKt.listOf(FishingMacroFeature.INSTANCE);
   }

   @Override
   public List getFeatures() {
      ensureListsInitialized();
      return ACTIVE_ITEMS;
   }

   public FishingModule() {
      super("Skills", "Fishing", "A feature-rich fishing macro with support for hotspots, wormholes, trophies, worms and more.");
   }



   private static volatile boolean listsInitialized = false;

   private static synchronized void ensureListsInitialized() {
      if (listsInitialized) {
         return;
      }
         ACTIVE_ITEMS = CollectionsKt.listOf(FishingTrashCommand.INSTANCE);
         Object[] objs = new Object[]{
            FishingSpawnTracker.INSTANCE,
            SeaCreatureCombatManager.INSTANCE,
            BayouEntityMonitor.INSTANCE,
            FishingPoolEscapeTask.INSTANCE,
            PredictedHotspotOverlay.INSTANCE,
            FrogglesHotspotTracker.INSTANCE,
            SeaCreatureSpotCache.INSTANCE,
            WaterSubmergeRecoveryTask.INSTANCE,
            SouthReachesRecoveryTask.INSTANCE,
            AutoBaitTask.INSTANCE,
            AutoRainTask.INSTANCE,
            AutoLotusEaterTask.INSTANCE,
            FishingFlarePlacerTask.INSTANCE,
            FishingTrashDropTask.INSTANCE,
            FishingCatchParser.INSTANCE,
            LavaReplacedFailsafe.INSTANCE,
            FailedRodCastFailsafe.INSTANCE,
            FishingBobberOverlayRenderer.INSTANCE,
            SeaCreatureOverlayRenderer.INSTANCE,
            FishingWaterChunkScanner.INSTANCE
         };
         ITEMS = CollectionsKt.listOf(objs);
      listsInitialized = true;
   }
}
