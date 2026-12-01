package zip.nebula.client.module.combat;

import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import java.util.List;
import kotlin.collections.CollectionsKt;
import zip.nebula.client.feature.combat.healing.AutoHealFeature;
import zip.nebula.client.feature.combat.core.AutoSaltFeature;
import zip.nebula.client.feature.combat.core.CombatDebugCommand;
import zip.nebula.client.feature.combat.CombatMacroFeature;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.core.FlamingFlayController;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.FeatureModule;

import zip.nebula.client.ui.compose.facade.ComposeGraphics;
public final class CombatModule extends FeatureModule {
   public static final CombatModule INSTANCE = new CombatModule();
   public static final String SWORDS_LABEL = "swords";
   public static final long timestamp = ColorKt.Color(4293950024L);
   public static final Role requiredRole = Role.Premium;
   public static final List items;
   public static final List ITEMS = CollectionsKt.listOf(CombatDebugCommand.INSTANCE);

   @Override
   public Role getRequiredRole() {
      return requiredRole;
   }

   public long getTimestamp() {
      return timestamp;
   }

   @Override
   public String getIconName() {
      return SWORDS_LABEL;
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
      return CollectionsKt.listOf(CombatMacroFeature.INSTANCE);
   }

   @Override
   public List getFeatures() {
      return ITEMS;
   }

   public CombatModule() {
      super("Combat", "Combat Module", "Mob grinding macro for any weapon type, with zombie, spider, zealot, ghost and wolf presets.");
   }

   static {
      Object[] objs = new Object[]{FireVeilController.INSTANCE, FlamingFlayController.INSTANCE, AutoHealFeature.INSTANCE, AutoSaltFeature.INSTANCE};
      items = CollectionsKt.listOf(objs);
   }
}
