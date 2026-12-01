package zip.nebula.client.mixins.hud;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.ImmutableStringReader;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.context.CommandContextBuilder;
import com.mojang.brigadier.tree.CommandNode;
import java.util.Map;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({CommandDispatcher.class})
public class MixinCommandDispatcher {
   @Redirect(
      method = {"parseNodes"},
      at = {@At(
         value = "NEW",
         target = "(Lcom/mojang/brigadier/context/CommandContextBuilder;Lcom/mojang/brigadier/ImmutableStringReader;Ljava/util/Map;)Lcom/mojang/brigadier/ParseResults;",
         ordinal = 1
      )}
   )
   private ParseResults resolveParseResults(CommandContextBuilder commandContextBuilder, ImmutableStringReader immutableStringReader, Map map, @Local(ordinal = 1) CommandNode commandNode) {
      CommandNode redirect = commandNode.getRedirect();
      if (redirect != null && redirect.getCommand() != null) {
         commandContextBuilder.withCommand(redirect.getCommand());
      }

      return new ParseResults(commandContextBuilder, immutableStringReader, map);
   }
}
