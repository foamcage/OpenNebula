package zip.nebula.client.module.farming;

import androidx.compose.ui.graphics.Color;
import java.util.List;
import kotlin.collections.CollectionsKt;
import zip.nebula.client.feature.farming.VisitorMenuParser;
import zip.nebula.client.feature.farming.VisitorServiceTask;
import zip.nebula.client.feature.farming.VisitorsMacroFeature;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.FeatureModule;

import zip.nebula.client.ui.compose.facade.ComposeGraphics;
public final class VisitorsModule extends FeatureModule {
   public static final VisitorsModule INSTANCE = new VisitorsModule();
   public static final String USERS = "users";
   public static final Role role = Role.Beta;
   public static final List items;
   public static final List itemsPrimary = CollectionsKt.listOf(VisitorsMacroFeature.INSTANCE);

   @Override
   public Role getRequiredRole() {
      return role;
   }

   @Override
   public String getIconName() {
      return USERS;
   }

   @Override
   public List getEventListeners() {
      return items;
   }

   @Override
   public Color getAccentColor() {
      return ComposeGraphics.colorBox(this.getTimestamp());
   }

   @Override
   public List getMacros() {
      return itemsPrimary;
   }

   public VisitorsModule() {
      super("Farming", "Visitors", "Garden visitor macro that accepts or refuses offers by rarity and cost.");
   }

   static {
      Object[] objs = new Object[]{VisitorServiceTask.INSTANCE, VisitorMenuParser.INSTANCE};
      items = CollectionsKt.listOf(objs);
   }

   public long getTimestamp() {
      return FarmingModule.INSTANCE.getTINT_COLOR();
   }
}
