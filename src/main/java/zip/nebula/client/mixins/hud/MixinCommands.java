package zip.nebula.client.mixins.hud;

import com.mojang.brigadier.AmbiguityConsumer;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.Commands;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({Commands.class})
public class MixinCommands {
   @Redirect(
      method = {"validate"},
      at = {@At(
         value = "INVOKE",
         target = "Lcom/mojang/brigadier/CommandDispatcher;findAmbiguities(Lcom/mojang/brigadier/AmbiguityConsumer;)V"
      )}
   )
   private static void processCommandDispatcher(CommandDispatcher commandDispatcher, AmbiguityConsumer ambiguityConsumer) {
   }
}
