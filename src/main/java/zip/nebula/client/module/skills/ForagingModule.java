package zip.nebula.client.module.skills;

import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import java.util.List;
import kotlin.collections.CollectionsKt;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.feature.foraging.BeaconMenuOpener;
import zip.nebula.client.feature.foraging.BeaconSolverFeature;
import zip.nebula.client.feature.foraging.BeaconTunerSolver;
import zip.nebula.client.feature.foraging.ForagingMacroFeature;
import zip.nebula.client.feature.foraging.ForagingTreeBlacklist;
import zip.nebula.client.feature.foraging.LushlilacFeature;
import zip.nebula.client.feature.foraging.SignalEnhancerSolverFeature;
import zip.nebula.client.feature.foraging.TreeLogClusterScanner;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.FeatureModule;
import zip.nebula.client.util.rotation.core.Rotation;

import zip.nebula.client.ui.compose.facade.ComposeGraphics;
public final class ForagingModule extends FeatureModule {
   public static final ForagingModule INSTANCE = new ForagingModule();
   public static final String AXE = "axe";
   public static final long TINT_COLOR = ColorKt.Color(4291335002L);
   public static final Role role = Role.Premium;
   public static List items;
   public static List itemsPrimary;
   public long getTINT_COLOR() {
      return TINT_COLOR;
   }

   @Override
   public Role getRequiredRole() {
      return role;
   }

   @Override
   public String getIconName() {
      return AXE;
   }

   @Override
   public List getEventListeners() {
      if (items == null) {
         Object[] objs = new Object[]{
            BeaconMenuOpener.INSTANCE, BeaconSolverFeature.INSTANCE, BeaconTunerSolver.INSTANCE, ForagingMacroFeature.ForagingHudComposables.ForagingMacroHudView.ForagingStatsSection.HotfSessionTracker.INSTANCE, SignalEnhancerSolverFeature.INSTANCE, TreeLogClusterScanner.INSTANCE
         };
         items = CollectionsKt.listOf(objs);
      }
      return items;
   }

   @Override
   public Color getAccentColor() {
      return ComposeGraphics.colorBox(this.getTINT_COLOR());
   }

   @Override
   public List getMacros() {
      MacroBase[] macroBases = new MacroBase[]{ForagingMacroFeature.INSTANCE, null};
      macroBases[1] = LushlilacFeature.INSTANCE;
      return CollectionsKt.listOf(macroBases);
   }

   @Override
   public List getFeatures() {
      ensureListsInitialized();
      return itemsPrimary;
   }

   public ForagingModule() {
      super("Skills", "Foraging", "Foraging macro for every tree with axe throwing and custom route support.");
   }

   private static volatile boolean listsInitialized = false;

   private static synchronized void ensureListsInitialized() {
      if (listsInitialized) {
         return;
      }
         itemsPrimary = CollectionsKt.listOf(ForagingTreeBlacklist.INSTANCE);
      listsInitialized = true;
   }
}
