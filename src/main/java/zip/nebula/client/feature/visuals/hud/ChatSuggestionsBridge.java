package zip.nebula.client.feature.visuals.hud;

import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.internal.StabilityInferred;
import androidx.compose.ui.geometry.Rect;
import com.mojang.blaze3d.platform.Window;
import com.mojang.brigadier.Message;
import com.mojang.brigadier.suggestion.Suggestion;
import java.util.ArrayList;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmStatic;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.CommandSuggestions;
import net.minecraft.client.gui.components.CommandSuggestions.SuggestionsList;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.ComponentUtils;
import zip.nebula.client.mixins.hud.MixinCommandSuggestions;
import zip.nebula.client.mixins.hud.MixinCommandSuggestions_SuggestionsList;
import zip.nebula.client.ui.font.FontRenderStyle;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
public final class ChatSuggestionsBridge {
   public static final ChatSuggestionsBridge INSTANCE = new ChatSuggestionsBridge();
   public static final MutableState uiState = ComposeStateUtils.mutableStateOf(null);
   public static final MutableState uiStatePrimary = ComposeStateUtils.mutableStateOf(null);
   public static int count;
   public static int countPrimary;
   public static SuggestionsList suggestionsList;
   public static int countSecondary;
   public static int countFallback;
   public static int countExtra;
   public static int countAux = Integer.MIN_VALUE;
   public static int countNext = Integer.MIN_VALUE;
   public static final ArrayList entries = new ArrayList();

   public final ChatSuggestionPopupState getUiState() {
      androidx.compose.runtime.State state = uiState;
      return (ChatSuggestionPopupState)state.getValue();
   }

   private void setUiState(ChatSuggestionPopupState chatSuggestionPopupState) {
      MutableState state = uiState;
      state.setValue(chatSuggestionPopupState);
   }

   public final ChatUsageHintState getUiStatePrimary() {
      androidx.compose.runtime.State state = uiStatePrimary;
      return (ChatUsageHintState)state.getValue();
   }

   private void setUiStatePrimary(ChatUsageHintState chatUsageHintState) {
      MutableState state = uiStatePrimary;
      state.setValue(chatUsageHintState);
   }

   public final void setCount(int idx) {
      count = idx;
   }

   public final void setCountPrimary(int idx) {
      countPrimary = idx;
   }

   @JvmStatic
   public static final void processCommandSuggestions(CommandSuggestions commandSuggestions, GuiGraphicsExtractor graphics) {
      MixinCommandSuggestions mixinCommandSuggestions = (MixinCommandSuggestions)commandSuggestions;
      Rect rect = CustomChatFeature.INSTANCE.getRect();
      SuggestionsList suggestionsList2 = mixinCommandSuggestions.nebulaClient$getSuggestions();
      if (suggestionsList2 == null) {
         suggestionsList = null;
         INSTANCE.setUiState(null);
         INSTANCE.applyMixinCommandSuggestions(mixinCommandSuggestions, rect);
      } else {
         INSTANCE.setUiStatePrimary(null);
         entries.clear();
         INSTANCE.applySuggestionsList(suggestionsList2, rect, graphics);
      }
   }

   private void applySuggestionsList(SuggestionsList suggestionsList2, Rect rect, GuiGraphicsExtractor graphics) {
      MixinCommandSuggestions_SuggestionsList mixinCommandSuggestions_SuggestionsList = (MixinCommandSuggestions_SuggestionsList)suggestionsList2;
      Rect2i rect2i = mixinCommandSuggestions_SuggestionsList.nebulaClient$getRect();
      if (suggestionsList2 != suggestionsList) {
         suggestionsList = suggestionsList2;
         countSecondary = rect2i.getX();
         countFallback = rect2i.getWidth() + 6;
         countExtra = rect2i.getHeight() / 12;
         count = 0;
         countAux = Integer.MIN_VALUE;
         countNext = Integer.MIN_VALUE;
      }

      int idx = Math.max(count, countFallback + 4);
      int index = this.transformCount(countSecondary - 3 - 2, idx, rect);
      int index2 = MathKt.roundToInt(rect.getBottom() - (float)(countExtra * 12) - (float)4);
      rect2i.setPosition(index + 2, index2 + 2);
      rect2i.setWidth(idx - 4);
      this.applyMixinCommandSuggestionsSuggestionsList(mixinCommandSuggestions_SuggestionsList, rect2i, graphics);
      List list = mixinCommandSuggestions_SuggestionsList.nebulaClient$getSuggestionList();
      int index3 = mixinCommandSuggestions_SuggestionsList.nebulaClient$getOffset();
      int index4 = mixinCommandSuggestions_SuggestionsList.nebulaClient$getCurrent() - index3;
      ChatSuggestionPopupState uiState2 = this.getUiState();
      if (uiState2 == null
         || uiState2.getSuggestionsList() != suggestionsList2
         || uiState2.getCountPrimary() != index3
         || uiState2.getCount() != index4
         || uiState2.getCountExtra() != index
         || uiState2.getCountAux() != index2) {
         ArrayList list2 = new ArrayList(countExtra);
         int index5 = index3;

         for (int i = Math.min(index3 + countExtra, list.size()); index5 < i; index5++) {
            list2.add(((Suggestion)list.get(index5)).getText());
         }

         this.setUiState(new ChatSuggestionPopupState(suggestionsList2, list2, index4, index3, list.size(), countFallback, index, index2));
      }
   }

   private void applyMixinCommandSuggestionsSuggestionsList(MixinCommandSuggestions_SuggestionsList mixinCommandSuggestions_SuggestionsList, Rect2i rect2i, GuiGraphicsExtractor graphics) {
      Window window = MinecraftAccessor.getInstance().getWindow();
      int scaledXPos = (int)MinecraftAccessor.getInstance().mouseHandler.getScaledXPos(window);
      int scaledYPos = (int)MinecraftAccessor.getInstance().mouseHandler.getScaledYPos(window);
      boolean flag = scaledXPos != countAux || scaledYPos != countNext;
      countAux = scaledXPos;
      countNext = scaledYPos;
      if (rect2i.contains(scaledXPos, scaledYPos)) {
         List list = mixinCommandSuggestions_SuggestionsList.nebulaClient$getSuggestionList();
         int idx = mixinCommandSuggestions_SuggestionsList.nebulaClient$getOffset() + (scaledYPos - rect2i.getY()) / 12;
         if (flag && idx < list.size()) {
            mixinCommandSuggestions_SuggestionsList.nebulaClient$select(idx);
         }

         Suggestion orNull = (Suggestion)CollectionsKt.getOrNull(list, mixinCommandSuggestions_SuggestionsList.nebulaClient$getCurrent());
         if (orNull != null) {
            Message tooltip = orNull.getTooltip();
            if (tooltip != null) {
               Message message = tooltip;
               graphics.setTooltipForNextFrame(MinecraftAccessor.getInstance().font, ComponentUtils.fromMessage(message), scaledXPos, scaledYPos);
               return;
            }
         }
      }
   }

   private void applyMixinCommandSuggestions(MixinCommandSuggestions mixinCommandSuggestions, Rect rect) {
      List list = mixinCommandSuggestions.nebulaClient$getCommandUsage();
      if (list.isEmpty()) {
         this.setUiStatePrimary(null);
         entries.clear();
      } else {
         int idx = countPrimary > 0 ? countPrimary : mixinCommandSuggestions.nebulaClient$getCommandUsageWidth() + 10;
         int index = this.transformCount(mixinCommandSuggestions.nebulaClient$getCommandUsagePosition() - 3 - 2, idx, rect);
         int index2 = MathKt.roundToInt(rect.getBottom() - (float)(list.size() * 12) - (float)4);
         ChatUsageHintState uiStatePrimary2 = this.getUiStatePrimary();
         if (uiStatePrimary2 == null || uiStatePrimary2.getCount() != index || uiStatePrimary2.getCountPrimary() != index2 || !this.canHandleItems(list)) {
            entries.clear();
            entries.addAll(list);
            this.setUiStatePrimary(new ChatUsageHintState(CollectionsKt.toList(CollectionsKt.asReversedMutable(list)), index, index2));
         }
      }
   }

   private boolean canHandleItems(List list) {
      if (list.size() != entries.size()) {
         return false;
      } else {
         int idx = 0;

         for (int i = list.size(); idx < i; idx++) {
            if (list.get(idx) != entries.get(idx)) {
               return false;
            }
         }

         return true;
      }
   }

   private int transformCount(int idx, int index, Rect rect) {
      return MathKt.roundToInt(RangesKt.coerceIn((float)idx, rect.getLeft(), Math.max(rect.getLeft(), rect.getRight() - (float)index)));
   }

   public final boolean canHandleDistance(double doubleVal, double doubleVal2) {
      ChatSuggestionPopupState uiState2 = this.getUiState();
      if (uiState2 != null) {
         return this.canHandleDistance(
            doubleVal, doubleVal2, uiState2.getCountExtra(), uiState2.getCountAux(), Math.max(count, uiState2.getCountFallback() + 4), uiState2.getItems().size()
         );
      } else {
         ChatUsageHintState uiStatePrimary2 = this.getUiStatePrimary();
         if (uiStatePrimary2 == null) {
            return false;
         } else {
            ChatUsageHintState chatUsageHintState = uiStatePrimary2;
            return this.canHandleDistance(doubleVal, doubleVal2, chatUsageHintState.getCount(), chatUsageHintState.getCountPrimary(), countPrimary, chatUsageHintState.getItems().size());
         }
      }
   }

   private boolean canHandleDistance(double doubleVal, double doubleVal2, int idx, int index, int offset, int step) {
      return doubleVal >= (double)idx && doubleVal < (double)(idx + offset) && doubleVal2 >= (double)index && doubleVal2 < (double)(index + step * 12 + 4);
   }
}
