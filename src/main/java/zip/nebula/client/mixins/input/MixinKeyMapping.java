package zip.nebula.client.mixins.input;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.util.Map;
import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({KeyMapping.class})
public interface MixinKeyMapping {
   @Accessor("MAP")
   static Map getKeysMap() {
      return null;
   }

   @Accessor
   Key getKey();

   @Accessor
   int getClickCount();

   @Accessor
   void setClickCount(int idx);

   @Accessor("isDown")
   void setHeldDown(boolean flag);
}
