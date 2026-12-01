package zip.nebula.client.module.general;

import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import java.util.List;
import kotlin.collections.CollectionsKt;
import zip.nebula.client.feature.dojo.ControlChallengeFeature;
import zip.nebula.client.feature.dojo.ControlScoreTickTracker;
import zip.nebula.client.feature.dojo.ControlSkeletonTracker;
import zip.nebula.client.feature.dojo.DisciplineChallengeFeature;
import zip.nebula.client.feature.dojo.DojoArenaState;
import zip.nebula.client.feature.dojo.ForceChallengeFeature;
import zip.nebula.client.feature.dojo.MasteryChallengeFeature;
import zip.nebula.client.feature.dojo.StaminaChallengeFeature;
import zip.nebula.client.feature.dojo.SwiftnessChallengeFeature;
import zip.nebula.client.feature.dojo.TenacityChallengeFeature;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.FeatureModule;

import zip.nebula.client.ui.compose.facade.ComposeGraphics;
public final class DojoModule extends FeatureModule {
   public static final DojoModule INSTANCE = new DojoModule();
   public static final String TARGET = "target";
   public static final long TINT_COLOR = ColorKt.Color(4294928957L);
   public static final Role role = Role.Premium;
   public static List items;
   @Override
   public Role getRequiredRole() {
      return role;
   }

   @Override
   public String getIconName() {
      return TARGET;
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

   public DojoModule() {
      super("General", "Dojo Module", "Solvers for the Force, Discipline, Control, Mastery, Swiftness, Stamina and Tenacity Dojo challenges.");
   }


   public long getTINT_COLOR() {
      return TINT_COLOR;
   }

   private static volatile boolean listsInitialized = false;

   private static synchronized void ensureListsInitialized() {
      if (listsInitialized) {
         return;
      }
         Object[] objs = new Object[]{
            DojoArenaState.INSTANCE,
            ForceChallengeFeature.INSTANCE,
            DisciplineChallengeFeature.INSTANCE,
            ControlSkeletonTracker.INSTANCE,
            ControlScoreTickTracker.INSTANCE,
            ControlChallengeFeature.INSTANCE,
            MasteryChallengeFeature.INSTANCE,
            SwiftnessChallengeFeature.INSTANCE,
            StaminaChallengeFeature.INSTANCE,
            TenacityChallengeFeature.INSTANCE
         };
         items = CollectionsKt.listOf(objs);
      listsInitialized = true;
   }
}
