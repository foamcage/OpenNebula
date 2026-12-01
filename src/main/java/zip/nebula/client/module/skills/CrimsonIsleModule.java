package zip.nebula.client.module.skills;

import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import java.util.List;
import kotlin.collections.CollectionsKt;
import zip.nebula.client.feature.combat.crimson.CrimsonReputationMacroFeature;
import zip.nebula.client.feature.combat.crimson.FactionQuestTracker;
import zip.nebula.client.feature.combat.core.TownBoardMenuTask;
import zip.nebula.client.feature.combat.crimson.TrophyFisherTask;
import zip.nebula.client.feature.combat.crimson.VolcanoStateTracker;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.FeatureModule;

import zip.nebula.client.ui.compose.facade.ComposeGraphics;
public final class CrimsonIsleModule extends FeatureModule {
   public static final CrimsonIsleModule INSTANCE = new CrimsonIsleModule();
   public static final String FLAME = "flame";
   public static final long LAST_TIMESTAMP = ColorKt.Color(4294924854L);
   public static final Role role = Role.Alpha;
   public static List ITEMS;
   @Override
   public Role getRequiredRole() {
      return role;
   }

   @Override
   public String getIconName() {
      return FLAME;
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
      return CollectionsKt.listOf(CrimsonReputationMacroFeature.INSTANCE);
   }

   public long getLAST_TIMESTAMP() {
      return LAST_TIMESTAMP;
   }

   public CrimsonIsleModule() {
      super("Skills", "Crimson Isle", "Gains faction reputation on the Crimson Isle from the daily quests on the Town Board.");
   }



   private static volatile boolean listsInitialized = false;

   private static synchronized void ensureListsInitialized() {
      if (listsInitialized) {
         return;
      }
         Object[] objs = new Object[]{FactionQuestTracker.INSTANCE, TownBoardMenuTask.INSTANCE, TrophyFisherTask.INSTANCE, VolcanoStateTracker.INSTANCE};
         ITEMS = CollectionsKt.listOf(objs);
      listsInitialized = true;
   }
}
