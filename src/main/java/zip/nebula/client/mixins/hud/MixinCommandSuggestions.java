package zip.nebula.client.mixins.hud;

import java.util.List;
import net.minecraft.client.gui.components.CommandSuggestions;
import net.minecraft.client.gui.components.CommandSuggestions.SuggestionsList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({CommandSuggestions.class})
public interface MixinCommandSuggestions {
   @Accessor("suggestions")
   SuggestionsList nebulaClient$getSuggestions();

   @Accessor("commandUsage")
   List nebulaClient$getCommandUsage();

   @Accessor("commandUsagePosition")
   int nebulaClient$getCommandUsagePosition();

   @Accessor("commandUsageWidth")
   int nebulaClient$getCommandUsageWidth();
}
