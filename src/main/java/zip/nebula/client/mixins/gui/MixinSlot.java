package zip.nebula.client.mixins.gui;

import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({Slot.class})
public interface MixinSlot {
   @Mutable
   @Accessor("x")
   void nebulaClient$setX(int idx);
}
