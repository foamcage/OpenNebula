package zip.nebula.client.mixins.hud;

import java.util.List;
import net.minecraft.client.gui.components.CommandSuggestions.SuggestionsList;
import net.minecraft.client.renderer.Rect2i;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

import net.minecraft.client.gui.components.CommandSuggestions;
@Mixin({SuggestionsList.class})
public interface MixinCommandSuggestions_SuggestionsList {
   @Accessor("rect")
   Rect2i nebulaClient$getRect();

   @Accessor("suggestionList")
   List nebulaClient$getSuggestionList();

   @Accessor("offset")
   int nebulaClient$getOffset();

   @Accessor("current")
   int nebulaClient$getCurrent();

   @Invoker("select")
   void nebulaClient$select(int idx);
}
