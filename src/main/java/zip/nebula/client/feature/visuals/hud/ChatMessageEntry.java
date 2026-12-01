package zip.nebula.client.feature.visuals.hud;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import androidx.compose.animation.core.EasingKt;
import androidx.compose.ui.geometry.Rect;
import androidx.compose.ui.layout.LayoutCoordinates;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.LazyThreadSafetyMode;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Ref.FloatRef;
import kotlin.jvm.internal.Ref.ObjectRef;
import kotlin.ranges.RangesKt;
import net.minecraft.client.StringSplitter;
import net.minecraft.client.gui.components.ComponentRenderUtils;
import net.minecraft.client.multiplayer.chat.GuiMessage;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import zip.nebula.client.ui.compose.runtime.MinecraftTextRenderer;
import zip.nebula.client.ui.font.FontRenderStyle;
import zip.nebula.client.ui.hud.overlay.CustomChatOverlayUi;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.TextRun;
import net.minecraft.util.FormattedCharSink;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.feature.visuals.NickProtectFormatter;
public final class ChatMessageEntry {
   public static final ChatMessageEntry.Companion COMPANION = new ChatMessageEntry.Companion(null);
   public final GuiMessage chatMessage;
   public final long timestamp;
   public final Lazy lazyValue;
   public List items;
   public int count;
   public LayoutCoordinates layoutCoords;
   public int countPrimary;
   public ChatChannelTab chatChannelTab;
   public float ratio;
   public static final int COUNT = 8;
   public static long timestampPrimary;

   public final float transformRatio(float floatVal, boolean flag) {
      float amount = EasingKt.getFastOutSlowInEasing().transform(this.transformRatioPrimary(floatVal));
      if (flag) {
         return amount;
      } else {
         float amount2 = EasingKt.getFastOutLinearInEasing().transform(1.0F - RangesKt.coerceAtMost(this.transformRatio(floatVal) / 0.5F, 1.0F));
         return Math.min(amount, 1.0F - amount2);
      }
   }

   public final long getTimestamp() {
      return this.timestamp;
   }

   public final float transformRatioPrimary(float floatVal, boolean flag) {
      float amount = flag ? 1.0F : this.transformRatio(floatVal);
      return this.transformRatioPrimary(floatVal) * amount * amount;
   }

   public final List getItems() {
      return this.items;
   }

   public final void setLayoutCoords(LayoutCoordinates layoutCoords2) {
      this.layoutCoords = layoutCoords2;
   }

   public static final void processChatMessageEntry(ChatMessageEntry chatMessageEntry, float floatVal) {
      chatMessageEntry.ratio = floatVal;
   }

   public final float getRatio() {
      return this.ratio;
   }

   public final List getItemsAlt() {
      Lazy lazyValue2 = this.lazyValue;
      return (List)lazyValue2.getValue();
   }

   public final void applyCount(int idx) {
      if (idx != this.count) {
         this.items = ComponentRenderUtils.wrapComponents(this.chatMessage.content(), idx, MinecraftAccessor.getInstance().font);
         this.count = idx;
      }
   }

   public final ChatChannelTab getChatChannelTab() {
      ChatChannelTab chatChannelTab2 = this.chatChannelTab;
      if (this.chatChannelTab == null) {
         ChatChannelTab chatChannelTab3 = ChatChannelTab.Companion.computeChatChannelTab(this.chatMessage.content());
         this.chatChannelTab = chatChannelTab3;
         chatChannelTab2 = chatChannelTab3;
      }

      return chatChannelTab2;
   }

   public final void setCountPrimary(int countPrimary2) {
      this.countPrimary = countPrimary2;
   }

   public final int getCountPrimary() {
      return this.countPrimary;
   }

   public final Style resolveStyleForTimestamp(long longVal, boolean flag, int idx, float floatVal) {
      if (!flag) {
         for (ChatTextLayoutCache chatTextLayoutCache : ((Iterable<ChatTextLayoutCache>)(this.getItemsAlt()))) {
            Style style = chatTextLayoutCache.resolveStyleForTimestamp(longVal);
            if (style != null) {
               return style;
            }
         }

         return null;
      } else {
         Rect rect = CustomChatOverlayUi.resolveBoundsRect(this.layoutCoords);
         if (!ComposeUnits.rectContains(rect, longVal)) {
            return null;
         } else {
            long val = ComposeUnits.offsetMinus(longVal, ComposeTextUnitReflectBridge.Rect_getTopLeft_F1C5BW0(rect));
            int index = 0;
            int index2 = (int)(val & 4294967295L);
            FormattedCharSequence orNull = (FormattedCharSequence)CollectionsKt.getOrNull(
               this.items, (int)(Float.intBitsToFloat(index2) / floatVal / (float)idx)
            );
            if (orNull == null) {
               return null;
            } else {
               FormattedCharSequence formattedCharSequence = orNull;
               index = (int)(val >> 32);
               return ChatMessageEntry.ChatStyleHitTester.computeStylePrimary(formattedCharSequence, Float.intBitsToFloat(index) / floatVal);
            }
         }
      }
   }

   public final float transformRatio(float floatVal) {
      return RangesKt.coerceIn((this.ratio - floatVal) / 20.0F, 0.0F, 1.0F);
   }

   public final GuiMessage getChatMessage() {
      return this.chatMessage;
   }

   public static final List computeItems(ChatMessageEntry chatMessageEntry) {
      return ChatMessageEntry.ChatStyleHitTester.resolveItemsForFormattedTextPrimary(NickProtectFormatter.INSTANCE.transformFormattedText(chatMessageEntry.chatMessage.content()));
   }

   public ChatMessageEntry(GuiMessage guiMessage, ChatMessageEntry chatMessageEntry, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 2) != 0) {
         chatMessageEntry = null;
      }

      this(guiMessage, chatMessageEntry);
   }

   public ChatMessageEntry(GuiMessage chatMessage2, ChatMessageEntry chatMessageEntry) {
      super();
      this.chatMessage = chatMessage2;
      long val;
      if (chatMessageEntry != null) {
         val = chatMessageEntry.timestamp;
      } else {
         long val2 = (long)(timestampPrimary++);
         val = val2;
      }

      this.timestamp = val;
      this.lazyValue = LazyKt.lazy(LazyThreadSafetyMode.NONE, ((kotlin.jvm.functions.Function0) () -> ChatMessageEntry.computeItems(this)));
      this.items = CollectionsKt.emptyList();
      this.count = -1;
      this.countPrimary = chatMessageEntry != null ? chatMessageEntry.countPrimary : 0;
      this.chatChannelTab = chatMessageEntry != null ? chatMessageEntry.chatChannelTab : null;
      this.ratio = (float)this.chatMessage.addedTime() + 200.0F;
   }

   private float transformRatioPrimary(float floatVal) {
      return RangesKt.coerceIn((floatVal - (float)this.chatMessage.addedTime()) / 3.0F, 0.0F, 1.0F);
   }

   public static final class Companion {
      public Companion() {
      }

      public final void applyItems(List list) {
         float NEGATIVE_INFINITY = Float.NEGATIVE_INFINITY;
         int idx = list.size() + -1;
         if (0 <= idx) {
            do {
               int index = idx--;
               ChatMessageEntry chatMessageEntry = (ChatMessageEntry)list.get(index);
               ChatMessageEntry.processChatMessageEntry(chatMessageEntry, Math.max((float)chatMessageEntry.getChatMessage().addedTime() + 200.0F, NEGATIVE_INFINITY + 3.0F));
               NEGATIVE_INFINITY = chatMessageEntry.getRatio();
            } while (0 <= idx);
         }
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }

   public final static class ChatStyleHitTester {
      private static final List resolveItemsForFormattedText(FormattedText formattedText) {
         ArrayList list = new ArrayList();
         ObjectRef objectRef = new ObjectRef();
         objectRef.element = new ArrayList();
         formattedText.visit(new FormattedText.StyledContentConsumer() {
         @Override
         public java.util.Optional accept(Style style, java.lang.String str) {
            try {
               return ChatMessageEntry.ChatStyleHitTester.resolveOptionalForEntries(list, objectRef, style, str);
            } catch (Throwable _t) {
               throw KotlinResultUtils.sneakyThrow(_t);
            }
         }
      }, Style.EMPTY);
         list.add(ChatTextLayoutCache.COMPANION.computeChatTextLayoutCache((List)objectRef.element));
         return list;
      }

      private static final Style computeStyle(FormattedCharSequence formattedCharSequence, float floatVal) {
         StringSplitter splitter = MinecraftAccessor.getInstance().font.getSplitter();
         FloatRef floatRef = new FloatRef();
         ObjectRef objectRef = new ObjectRef();
         formattedCharSequence.accept(((FormattedCharSink) (arg, style, idx) -> ChatMessageEntry.ChatStyleHitTester.matchesFloatRef(floatRef, splitter, floatVal, objectRef, arg, style, idx)));
         return (Style)objectRef.element;
      }

      public static final Optional resolveOptionalForEntries(ArrayList list, ObjectRef objectRef, Style style, String str) {

         for (TextRun textRun : ((Iterable<TextRun>)(MinecraftTextRenderer.parseComponent(Component.literal(str).setStyle(style))))) {
            CharSequence text = textRun.getText();
            char[] chs = new char[]{'\n'};
            Iterator it = KotlinReflectBridge.StringsKt_split$default_2(text, chs, false, 0, 6, null).iterator();
            int idx = 0;

            while (it.hasNext()) {
               int index = idx++;
               String text2 = (String)it.next();
               if (index > 0) {
                  list.add(ChatTextLayoutCache.COMPANION.computeChatTextLayoutCache((List)objectRef.element));
                  objectRef.element = new ArrayList();
               }

               if (text2.length() > 0) {
                  ((Collection)objectRef.element)
                     .add(TuplesKt.to(TextRun.copyWithDefaults(textRun, text2, null, false, false, false, false, null, 126, null), style));
               }
            }
         }

         return Optional.empty();
      }

      public static final boolean matchesFloatRef(FloatRef floatRef, StringSplitter stringSplitter, float floatVal, ObjectRef objectRef, int idx, Style style, int index) {
         floatRef.element = floatRef.element + stringSplitter.stringWidth(FormattedCharSequence.codepoint(index, style));
         if (floatRef.element > floatVal) {
            objectRef.element = style;
         }

         return objectRef.element == null;
      }

      public static final Style computeStylePrimary(FormattedCharSequence formattedCharSequence, float floatVal) {
         return computeStyle(formattedCharSequence, floatVal);
      }

      public static final List resolveItemsForFormattedTextPrimary(FormattedText formattedText) {
         return resolveItemsForFormattedText(formattedText);
      }
   }

   public ChatMessageEntry(GuiMessage guiMessage) {
      this(guiMessage, (ChatMessageEntry) null, 2, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
