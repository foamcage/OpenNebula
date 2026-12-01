package zip.nebula.client.mixins.accessor;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({Minecraft.class})
public interface MinecraftAccessor {
   @Accessor("rightClickDelay")
   void nebulaClient$setRightClickDelay(int idx);

   @Accessor("rightClickDelay")
   int nebulaClient$getRightClickDelay();

   @Accessor("missTime")
   int getMissTime();

   @Invoker("pick")
   void invokePick(float floatVal);

   @Invoker("startAttack")
   boolean invokeStartAttack();
}
