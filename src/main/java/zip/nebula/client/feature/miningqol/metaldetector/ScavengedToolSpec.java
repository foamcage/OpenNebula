package zip.nebula.client.feature.miningqol.metaldetector;
import java.util.Objects;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
public final class ScavengedToolSpec {
   public final String label;
   public final String activeLabel;
   public final String currentLabel;

   public final boolean canItemStack(ItemStack stack) {
      return !stack.isEmpty()
         && (
            Objects.equals(SkyBlockItemUtils.resolveText(stack), this.currentLabel)
               || NebulaRuntime.parseTextSecondary(stack.getHoverName().getString()).contains(this.activeLabel)
         );
   }

   public final String getActiveLabel() {
      return this.activeLabel;
   }

   public ScavengedToolSpec(String label2, String activeLabel2, String currentLabel2) {
      this.label = label2;
      this.activeLabel = activeLabel2;
      this.currentLabel = currentLabel2;
   }

   public final String getLabel() {
      return this.label;
   }
}
