package zip.nebula.restoration;

import java.util.Set;
import zip.nebula.client.module.ModuleBase;
import zip.nebula.client.module.combat.BalModule;
import zip.nebula.client.module.combat.CombatModule;
import zip.nebula.client.module.combat.DianaModule;
import zip.nebula.client.module.combat.KuudraUtilsModule;
import zip.nebula.client.module.combat.PeltHunterModule;
import zip.nebula.client.module.combat.SlayerModule;
import zip.nebula.client.module.dev.DebugModule;
import zip.nebula.client.module.dev.ExampleModule;
import zip.nebula.client.module.dungeons.DungeonSolversModule;
import zip.nebula.client.module.dungeons.DungeonUtilsModule;
import zip.nebula.client.module.farming.FarmingModule;
import zip.nebula.client.module.farming.PestsModule;
import zip.nebula.client.module.farming.VisitorsModule;
import zip.nebula.client.module.general.AuctionHelperModule;
import zip.nebula.client.module.general.CarnivalModule;
import zip.nebula.client.module.general.ChocolateFactoryModule;
import zip.nebula.client.module.general.DojoModule;
import zip.nebula.client.module.general.InventoryQolModule;
import zip.nebula.client.module.general.MuseumModule;
import zip.nebula.client.module.general.QolModule;
import zip.nebula.client.module.general.VisualsModule;
import zip.nebula.client.module.mining.AutoNucleusModule;
import zip.nebula.client.module.mining.DwarvenCommissionsModule;
import zip.nebula.client.module.mining.GlaciteCommissionsModule;
import zip.nebula.client.module.mining.MineshaftModule;
import zip.nebula.client.module.mining.MiningModule;
import zip.nebula.client.module.mining.MiningQolModule;
import zip.nebula.client.module.mining.PowderModule;
import zip.nebula.client.module.misc.FailsafesModule;
import zip.nebula.client.module.misc.MiscModule;
import zip.nebula.client.module.misc.PathfindingModule;
import zip.nebula.client.module.misc.RoutesModule;
import zip.nebula.client.module.skills.AlchemyModule;
import zip.nebula.client.module.skills.CrimsonIsleModule;
import zip.nebula.client.module.skills.EnchantingModule;
import zip.nebula.client.module.skills.FishingModule;
import zip.nebula.client.module.skills.ForagingModule;
import zip.nebula.client.module.skills.HuntingModule;
import zip.nebula.client.module.skills.RiftModule;

public final class OfflineModuleAvailability {
   public static final Set<Class<?>> INSTALLED_TYPES = Set.of(
      DungeonSolversModule.class,
      SlayerModule.class,
      CombatModule.class,
      ChocolateFactoryModule.class,
      AlchemyModule.class,
      FarmingModule.class,
      DungeonUtilsModule.class,
      ForagingModule.class,
      RoutesModule.class,
      BalModule.class,
      ExampleModule.class,
      AuctionHelperModule.class,
      VisitorsModule.class,
      DwarvenCommissionsModule.class,
      AutoNucleusModule.class,
      DebugModule.class,
      PowderModule.class,
      DojoModule.class,
      DianaModule.class,
      InventoryQolModule.class,
      HuntingModule.class,
      RiftModule.class,
      MuseumModule.class,
      GlaciteCommissionsModule.class,
      EnchantingModule.class,
      KuudraUtilsModule.class,
      MiningModule.class,
      FishingModule.class,
      PestsModule.class,
      PathfindingModule.class,
      MiscModule.class,
      VisualsModule.class,
      CrimsonIsleModule.class,
      MiningQolModule.class,
      QolModule.class,
      PeltHunterModule.class,
      MineshaftModule.class,
      CarnivalModule.class,
      FailsafesModule.class
   );

   public static boolean isInstalledType(Class<?> classVal) {
      return classVal != null
         && ModuleBase.class.isAssignableFrom(classVal)
         && classVal.getClassLoader() == ModuleBase.class.getClassLoader()
         && INSTALLED_TYPES.contains(classVal);
   }

   public static boolean isInstalledModule(Object obj) {
      return obj != null && isInstalledType(obj.getClass());
   }
}
