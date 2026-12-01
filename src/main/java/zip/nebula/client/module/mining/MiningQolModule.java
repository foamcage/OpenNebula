package zip.nebula.client.module.mining;

import androidx.compose.ui.graphics.Color;
import java.util.List;
import kotlin.collections.CollectionsKt;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.feature.miningqol.forge.AutoForgeFeature;
import zip.nebula.client.feature.miningqol.core.CorpseEspFeature;
import zip.nebula.client.feature.miningqol.FossilExcavatorFeature;
import zip.nebula.client.feature.miningqol.core.JasperDrillExploitFeature;
import zip.nebula.client.feature.miningqol.LobbySwapperFeature;
import zip.nebula.client.feature.miningqol.MetalDetectorMacroFeature;
import zip.nebula.client.feature.miningqol.metaldetector.MetalDetectorMacroTask;
import zip.nebula.client.feature.miningqol.metaldetector.MetalDetectorSolver;
import zip.nebula.client.feature.miningqol.core.MineshaftPortalHiderFeature;
import zip.nebula.client.feature.miningqol.core.MiningConsumablesFeature;
import zip.nebula.client.feature.miningqol.RouteObstacleMinerFeature;
import zip.nebula.client.feature.miningqol.core.StructureScannerFeature;
import zip.nebula.client.feature.miningqol.core.ThystHiderFeature;
import zip.nebula.client.module.FeatureModule;

import zip.nebula.client.ui.compose.facade.ComposeGraphics;
public final class MiningQolModule extends FeatureModule {
   public static final MiningQolModule INSTANCE = new MiningQolModule();
   public static final String HARD_HAT = "hard-hat";
   public static List ITEMS;
   public static List ACTIVE_ITEMS;
   public long getMiningQol() {
      return MiningModule.INSTANCE.getTINT_COLOR();
   }

   @Override
   public String getIconName() {
      return HARD_HAT;
   }

   @Override
   public List getEventListeners() {
      ensureListsInitialized();
      return ITEMS;
   }

   @Override
   public Color getAccentColor() {
      return ComposeGraphics.colorBox(this.getMiningQol());
   }

   @Override
   public List getMacros() {
      MacroBase[] macroBases = new MacroBase[4];
      macroBases[0] = RouteObstacleMinerFeature.INSTANCE;
      macroBases[1] = FossilExcavatorFeature.INSTANCE;
      macroBases[2] = LobbySwapperFeature.INSTANCE;
      macroBases[3] = MetalDetectorMacroFeature.INSTANCE;
      return CollectionsKt.listOf(macroBases);
   }

   @Override
   public List getFeatures() {
      ensureListsInitialized();
      return ACTIVE_ITEMS;
   }

   public MiningQolModule() {
      super("Mining", "Mining QoL", "Helpers and solvers for the Crystal Hollows, Glacite Mineshafts and fossil excavation.");
   }



   private static volatile boolean listsInitialized = false;

   private static synchronized void ensureListsInitialized() {
      if (listsInitialized) {
         return;
      }
         ACTIVE_ITEMS = CollectionsKt.listOf(StructureScannerFeature.INSTANCE);
         Object[] objs = new Object[]{
            MiningConsumablesFeature.INSTANCE,
            JasperDrillExploitFeature.INSTANCE,
            CorpseEspFeature.INSTANCE,
            MineshaftPortalHiderFeature.INSTANCE,
            ThystHiderFeature.INSTANCE,
            StructureScannerFeature.INSTANCE,
            MetalDetectorSolver.INSTANCE,
            AutoForgeFeature.INSTANCE,
            MetalDetectorMacroTask.INSTANCE
         };
         ITEMS = CollectionsKt.listOf(objs);
      listsInitialized = true;
   }
}
