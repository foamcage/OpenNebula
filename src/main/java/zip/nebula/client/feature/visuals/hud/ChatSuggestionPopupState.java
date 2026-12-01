package zip.nebula.client.feature.visuals.hud;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.List;
import kotlin.jvm.JvmField;
import net.minecraft.client.gui.components.CommandSuggestions.SuggestionsList;

import net.minecraft.client.gui.components.CommandSuggestions;
public final class ChatSuggestionPopupState {
   public final SuggestionsList suggestionsList;
   public final List items;
   public final int count;
   public final int countPrimary;
   public final int countSecondary;
   public final int countFallback;
   public final int countExtra;
   public final int countAux;

   public ChatSuggestionPopupState(SuggestionsList suggestionsList2, List items2, int count2, int countPrimary2, int countSecondary2, int countFallback2, int countExtra2, int countAux2) {
      this.suggestionsList = suggestionsList2;
      this.items = items2;
      this.count = count2;
      this.countPrimary = countPrimary2;
      this.countSecondary = countSecondary2;
      this.countFallback = countFallback2;
      this.countExtra = countExtra2;
      this.countAux = countAux2;
   }

   public final SuggestionsList getSuggestionsList() {
      return this.suggestionsList;
   }

   public final List getItems() {
      return this.items;
   }

   public final int getCount() {
      return this.count;
   }

   public final int getCountPrimary() {
      return this.countPrimary;
   }

   public final int getCountSecondary() {
      return this.countSecondary;
   }

   public final int getCountFallback() {
      return this.countFallback;
   }

   public final int getCountExtra() {
      return this.countExtra;
   }

   public final int getCountAux() {
      return this.countAux;
   }
}
