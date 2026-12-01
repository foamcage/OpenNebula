package zip.nebula.client.mixins.duck;

import org.jspecify.annotations.Nullable;
import zip.nebula.client.ui.render.world.EntityOutlineStyle;

public interface EntityOutlineStateAccess {
   @Nullable
   EntityOutlineStyle getNebulaEntityOutline();

   void setNebulaEntityOutline(@Nullable EntityOutlineStyle entityOutlineStyle);
}
