package zip.nebula.client.module.misc;

import java.util.List;
import kotlin.collections.CollectionsKt;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.economy.tracker.ProfitTrackerFeature;
import zip.nebula.client.feature.failsafes.reaction.BanwaveHandlerFeature;
import zip.nebula.client.feature.failsafes.reaction.MacroBreaksFeature;
import zip.nebula.client.feature.misc.general.AutoSellFeature;
import zip.nebula.client.feature.misc.general.HardRestartFeature;
import zip.nebula.client.feature.misc.general.JerryHandlerFeature;
import zip.nebula.client.feature.misc.general.MouseHandFeature;
import zip.nebula.client.feature.misc.general.PerformanceOptimizationFeature;
import zip.nebula.client.feature.misc.general.PrimalFearHandlerFeature;
import zip.nebula.client.feature.misc.general.SchedulerFeature;
import zip.nebula.client.module.FeatureModule;

public final class MiscModule extends FeatureModule {
   public static final MiscModule INSTANCE = new MiscModule();
   public static final String SHAPES = "shapes";
   public static List ITEMS;
   @Override
   public void registerFeatures() {
      super.registerFeatures();
      MouseHandFeature.INSTANCE.updateMouseHandFallback();
   }

   @Override
   public String getIconName() {
      return SHAPES;
   }

   @Override
   public List getEventListeners() {
      ensureListsInitialized();
      return ITEMS;
   }

   public MiscModule() {
      super("Misc", "Misc", "General macro settings like scheduling, banwave handling and detection mitigation.");
   }



   private static volatile boolean listsInitialized = false;

   private static synchronized void ensureListsInitialized() {
      if (listsInitialized) {
         return;
      }
         FeatureBase[] featureBases = new FeatureBase[]{
            SchedulerFeature.INSTANCE,
            BanwaveHandlerFeature.INSTANCE,
            MacroBreaksFeature.INSTANCE,
            AutoSellFeature.INSTANCE,
            PrimalFearHandlerFeature.INSTANCE,
            JerryHandlerFeature.INSTANCE,
            ProfitTrackerFeature.INSTANCE,
            PerformanceOptimizationFeature.INSTANCE,
            HardRestartFeature.INSTANCE,
            MouseHandFeature.INSTANCE
         };
         ITEMS = CollectionsKt.listOf(featureBases);
      listsInitialized = true;
   }
}
