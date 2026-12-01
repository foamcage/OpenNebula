package zip.nebula.client.mixins.world;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Input;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({LocalPlayer.class})
public interface MixinLocalPlayer {
   @Accessor("sprintTriggerTime")
   void nebulaClient$setSprintTriggerTime(int idx);

   @Accessor("sprintTriggerTime")
   int nebulaClient$getSprintTriggerTime();

   @Accessor("autoJumpTime")
   int nebulaClient$getAutoJumpTime();

   @Accessor
   float getYRotLast();

   @Accessor
   void setYRotLast(float floatVal);

   @Accessor
   float getXRotLast();

   @Accessor
   void setXRotLast(float floatVal);

   @Accessor
   double getXLast();

   @Accessor
   void setXLast(double doubleVal);

   @Accessor
   double getYLast();

   @Accessor
   void setYLast(double doubleVal);

   @Accessor
   double getZLast();

   @Accessor
   void setZLast(double doubleVal);

   @Accessor
   boolean getLastOnGround();

   @Accessor
   void setLastOnGround(boolean flag);

   @Accessor
   boolean getLastHorizontalCollision();

   @Accessor
   void setLastHorizontalCollision(boolean flag);

   @Accessor
   int getPositionReminder();

   @Accessor
   void setPositionReminder(int idx);

   @Accessor
   Input getLastSentInput();

   @Accessor
   void setLastSentInput(Input input);

   @Accessor
   boolean getWasSprinting();

   @Accessor
   void setWasSprinting(boolean flag);

   @Invoker("canStartSprinting")
   boolean canStartSprint();
}
