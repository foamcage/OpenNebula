package zip.nebula.client.mixins.render;

import net.minecraft.world.entity.Display.TextDisplay;
import net.minecraft.world.entity.Display.TextDisplay.CachedInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.world.entity.Display;
@Mixin({TextDisplay.class})
public interface MixinDisplay_TextDisplay {
   @Accessor("clientDisplayCache")
   void nebulaClient$setClientDisplayCache(CachedInfo cachedInfo);
}
