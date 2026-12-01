package zip.nebula.client.module.skills;

import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import java.util.List;
import kotlin.collections.CollectionsKt;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.feature.misc.AlchemyMacroFeature;
import zip.nebula.client.feature.misc.BottleFillerFeature;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.FeatureModule;

import zip.nebula.client.ui.compose.facade.ComposeGraphics;
public final class AlchemyModule extends FeatureModule {
   public static final AlchemyModule INSTANCE = new AlchemyModule();
   public static final String FLASK_CONICAL = "flask-conical";
   public static final long LAST_TIMESTAMP = ColorKt.Color(4282372278L);
   public static final Role role = Role.Premium;

   public long getLAST_TIMESTAMP() {
      return LAST_TIMESTAMP;
   }

   @Override
   public Role getRequiredRole() {
      return role;
   }

   @Override
   public String getIconName() {
      return FLASK_CONICAL;
   }

   @Override
   public Color getAccentColor() {
      return ComposeGraphics.colorBox(this.getLAST_TIMESTAMP());
   }

   @Override
   public List getMacros() {
      MacroBase[] macroBases = new MacroBase[]{AlchemyMacroFeature.INSTANCE, BottleFillerFeature.INSTANCE};
      return CollectionsKt.listOf(macroBases);
   }

   public AlchemyModule() {
      super("Skills", "Alchemy", "Private Island potion brewing macro that NPC-sells the finished potions.");
   }
}
