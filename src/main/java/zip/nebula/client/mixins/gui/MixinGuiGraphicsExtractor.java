package zip.nebula.client.mixins.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Style;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({GuiGraphicsExtractor.class})
public interface MixinGuiGraphicsExtractor {
   @Accessor("hoveredTextStyle")
   void nebulaClient$setHoveredTextStyle(Style style);

   @Accessor("clickableTextStyle")
   void nebulaClient$setClickableTextStyle(Style style);
}
