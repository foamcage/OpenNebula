package zip.nebula.client.mixins.render;

import net.minecraft.client.renderer.entity.state.EntityRenderState;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import zip.nebula.client.ui.render.world.EntityOutlineStyle;

import zip.nebula.client.mixins.duck.DragonRenderStateAccess;
import zip.nebula.client.mixins.duck.EntityOutlineStateAccess;
@Mixin({EntityRenderState.class})
public abstract class MixinEntityRenderState implements EntityOutlineStateAccess, DragonRenderStateAccess {
   @Unique
   private boolean enabled;
   @Unique
   private int count = -1;
   @Unique
   @Nullable
   private EntityOutlineStyle clientClass;

   @Override
   public boolean getNebulaDungeonHidden() {
      return this.enabled;
   }

   @Override
   public void setNebulaDungeonHidden(boolean enabled2) {
      this.enabled = enabled2;
   }

   @Override
   public int getNebulaDragonTint() {
      return this.count;
   }

   @Override
   public void setNebulaDragonTint(int count2) {
      this.count = count2;
   }

   @Nullable
   @Override
   public EntityOutlineStyle getNebulaEntityOutline() {
      return this.clientClass;
   }

   @Override
   public void setNebulaEntityOutline(@Nullable EntityOutlineStyle clientClass2) {
      this.clientClass = clientClass2;
   }
}
