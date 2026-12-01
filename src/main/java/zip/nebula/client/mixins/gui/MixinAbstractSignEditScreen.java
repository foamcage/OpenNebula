package zip.nebula.client.mixins.gui;

import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({AbstractSignEditScreen.class})
public interface MixinAbstractSignEditScreen {
   @Invoker
   void invokeSetMessage(String str);

   @Accessor
   int getLine();

   @Accessor
   void setLine(int idx);
}
