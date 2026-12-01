package zip.nebula.client.module;

import dev.obliqa.ObliqaBootstrapGuard;
import java.util.List;
import kotlin.collections.CollectionsKt;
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

public final class ModuleRegistry {
   public static final ModuleRegistry INSTANCE = new ModuleRegistry();
   public static final List REGISTERED_MODULES;

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfa6770} ({@code Java_zip_nebula_client_IllIlIIlIIIlllIlIlIllIIIlIIIIIlllIIlIIlIlllIlIIlllIllIlIIlIllIII__00024obliqa})
    * Original Class: {@code zip/nebula/client/IllIlIIlIIIlllIlIlIllIIIlIIIIIlllIIlIIlIlllIlIIlllIllIlIIlIllIII}
    * @jniSymbol {@code llIIlIlIIIIIlIIIIllllllllIlIlIllIlIIlllIIIIIIlIlIlllllllIlIllllI}
    */
   public final native void registerAllModules();

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfa6770} ({@code Java_zip_nebula_client_IllIlIIlIIIlllIlIlIllIIIlIIIIIlllIIlIIlIlllIlIIlllIllIlIIlIllIII__00024obliqa})
    * Original Class: {@code zip/nebula/client/IllIlIIlIIIlllIlIlIllIIIlIIIIIlllIIlIIlIlllIlIIlllIllIlIIlIllIII}
    * @jniSymbol {@code IIllIlllIIIllllIllIlIIIlllllllIIIIIIIlIlIIIIIIlIIIllIllIIIIlIIlI}
    */
   public final native void initializeAllModules();

   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
      ModuleBase[] moduleBases = new ModuleBase[]{
         QolModule.INSTANCE,
         InventoryQolModule.INSTANCE,
         VisualsModule.INSTANCE,
         ChocolateFactoryModule.INSTANCE,
         CarnivalModule.INSTANCE,
         HuntingModule.INSTANCE,
         MuseumModule.INSTANCE,
         DojoModule.INSTANCE,
         ForagingModule.INSTANCE,
         FishingModule.INSTANCE,
         AlchemyModule.INSTANCE,
         EnchantingModule.INSTANCE,
         RiftModule.INSTANCE,
         CrimsonIsleModule.INSTANCE,
         MiningQolModule.INSTANCE,
         MiningModule.INSTANCE,
         MineshaftModule.INSTANCE,
         DwarvenCommissionsModule.INSTANCE,
         GlaciteCommissionsModule.INSTANCE,
         PowderModule.INSTANCE,
         AutoNucleusModule.INSTANCE,
         CombatModule.INSTANCE,
         BalModule.INSTANCE,
         SlayerModule.INSTANCE,
         DianaModule.INSTANCE,
         KuudraUtilsModule.INSTANCE,
         PeltHunterModule.INSTANCE,
         FarmingModule.INSTANCE,
         PestsModule.INSTANCE,
         VisitorsModule.INSTANCE,
         DungeonUtilsModule.INSTANCE,
         DungeonSolversModule.INSTANCE,
         FailsafesModule.INSTANCE,
         RoutesModule.INSTANCE,
         PathfindingModule.INSTANCE,
         MiscModule.INSTANCE,
         AuctionHelperModule.INSTANCE,
         DebugModule.INSTANCE,
         ExampleModule.INSTANCE
      };
      REGISTERED_MODULES = CollectionsKt.listOf(moduleBases);
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xfa6770}
    * JNI Export: {@code Java_zip_nebula_client_IllIlIIlIIIlllIlIlIllIIIlIIIIIlllIIlIIlIlllIlIIlllIllIlIIlIllIII__00024obliqa}
    * Original Class: {@code zip/nebula/client/IllIlIIlIIIlllIlIlIllIIIlIIIIIlllIIlIIlIlllIlIIlllIllIlIIlIllIII}
    */
   private static native void $obliqa();

   public final List getREGISTERED_MODULES() {
      return REGISTERED_MODULES;
   }
}
