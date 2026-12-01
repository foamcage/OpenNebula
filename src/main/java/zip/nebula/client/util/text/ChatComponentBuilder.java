package zip.nebula.client.util.text;

import java.awt.Color;
import java.util.LinkedList;
import kotlin.jvm.internal.DefaultConstructorMarker;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import zip.nebula.client.ui.text.DynamicTextEffect;

public final class ChatComponentBuilder {
   public String text;
   public Color color;
   public Boolean bold;
   public Boolean italic;
   public ClickEvent clickEvent;
   public HoverEvent hoverEvent;
   public String insertion;
   public DynamicTextEffect customFont;
   public final LinkedList children;
   public static final int STABILITY = 8;

   public final Boolean isItalic() {
      return this.italic;
   }

   public final Color getColor() {
      return this.color;
   }

   public final Boolean isBold() {
      return this.bold;
   }

   public final void setText(String text2) {
      this.text = text2;
   }

   public final void setHoverEvent(HoverEvent hoverEvent2) {
      this.hoverEvent = hoverEvent2;
   }

   public final void setClickEvent(ClickEvent clickEvent2) {
      this.clickEvent = clickEvent2;
   }

   public final MutableComponent build(Style style) {
      Style style2 = this.buildStyle();
      MutableComponent mutableComponent = NebulaChatLogger.resolveLabelComponent(this.text);
      MutableComponent mutableComponent2 = mutableComponent;
      Iterable children2 = this.children;

      for (Object item : children2) {
         ChatComponentBuilder chatComponentBuilder = (ChatComponentBuilder)item;
         mutableComponent2.append(chatComponentBuilder.build(style2));
      }

      if (style != null) {
         mutableComponent2.withStyle(style);
      }

      mutableComponent2.withStyle(style2);
      return mutableComponent;
   }

   public final String getInsertion() {
      return this.insertion;
   }

   public final void setBold(Boolean bold2) {
      this.bold = bold2;
   }

   public final ChatComponentBuilder append(ChatComponentBuilder chatComponentBuilder) {
      this.children.add(chatComponentBuilder);
      return this;
   }

   public final void setColor(Color color2) {
      this.color = color2;
   }

   public final ChatComponentBuilder appendColored(String str, Color color2) {
      return this.append(new ChatComponentBuilder(str, color2, this.bold, this.italic, this.clickEvent, this.hoverEvent, this.insertion, this.customFont));
   }

   public final ClickEvent getClickEvent() {
      return this.clickEvent;
   }

   public final HoverEvent getHoverEvent() {
      return this.hoverEvent;
   }

   public final DynamicTextEffect getCustomFont() {
      return this.customFont;
   }

   public ChatComponentBuilder() {
      this(null, null, null, null, null, null, null, null, 255, null);
   }

   public ChatComponentBuilder(
      String str,
      Color color2,
      Boolean boolVal,
      Boolean boolVal2,
      ClickEvent clickEvent2,
      HoverEvent hoverEvent2,
      String str2,
      DynamicTextEffect dynamicTextEffect,
      int idx,
      DefaultConstructorMarker defaultMarker
   ) {
      if ((idx & 1) != 0) {
         str = "";
      }

      if ((idx & 2) != 0) {
         color2 = null;
      }

      if ((idx & 4) != 0) {
         boolVal = null;
      }

      if ((idx & 8) != 0) {
         boolVal2 = null;
      }

      if ((idx & 16) != 0) {
         clickEvent2 = null;
      }

      if ((idx & 32) != 0) {
         hoverEvent2 = null;
      }

      if ((idx & 64) != 0) {
         str2 = null;
      }

      if ((idx & 128) != 0) {
         dynamicTextEffect = null;
      }

      this(str, color2, boolVal, boolVal2, clickEvent2, hoverEvent2, str2, dynamicTextEffect);
   }

   public ChatComponentBuilder(String text2, Color color2, Boolean bold2, Boolean italic2, ClickEvent clickEvent2, HoverEvent hoverEvent2, String insertion2, DynamicTextEffect customFont2) {
      super();
      this.text = text2;
      this.color = color2;
      this.bold = bold2;
      this.italic = italic2;
      this.clickEvent = clickEvent2;
      this.hoverEvent = hoverEvent2;
      this.insertion = insertion2;
      this.customFont = customFont2;
      this.children = new LinkedList();
   }

   public static MutableComponent buildDefault(ChatComponentBuilder chatComponentBuilder, Style style, int idx, Object obj) {
      if ((idx & 1) != 0) {
         style = null;
      }

      return chatComponentBuilder.build(style);
   }

   public final ChatComponentBuilder appendText(String str) {
      return this.append(new ChatComponentBuilder(str, this.color, this.bold, this.italic, this.clickEvent, this.hoverEvent, this.insertion, this.customFont));
   }

   public final void setItalic(Boolean italic2) {
      this.italic = italic2;
   }

   public final Style buildStyle() {
      Style EMPTY = Style.EMPTY;
      if (this.color != null) {
         EMPTY = EMPTY.withColor(this.color.getRGB());
      }

      if (this.clickEvent != null) {
         EMPTY = EMPTY.withClickEvent(this.clickEvent);
      }

      if (this.hoverEvent != null) {
         EMPTY = EMPTY.withHoverEvent(this.hoverEvent);
      }

      if (this.bold != null) {
         EMPTY = EMPTY.withBold(this.bold);
      }

      if (this.italic != null) {
         EMPTY = EMPTY.withItalic(this.italic);
      }

      if (this.insertion != null) {
         EMPTY = EMPTY.withInsertion(this.insertion);
      }

      if (this.customFont != null) {
         EMPTY = DynamicTextStyleHelper.withDynamicTextEffect(EMPTY, this.customFont);
      }

      return EMPTY;
   }

   public ChatComponentBuilder(java.awt.Color color2, Boolean boolVal, Boolean boolVal2, ClickEvent clickEvent2, HoverEvent hoverEvent2, String str, DynamicTextEffect dynamicTextEffect) {
      this((String) null, color2, boolVal, boolVal2, clickEvent2, hoverEvent2, str, dynamicTextEffect, 1, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public ChatComponentBuilder(String str, java.awt.Color color2) {
      this(str, color2, (Boolean) null, (Boolean) null, (ClickEvent) null, (HoverEvent) null, (String) null, (DynamicTextEffect) null, 252, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public ChatComponentBuilder(String str, java.awt.Color color2, DynamicTextEffect dynamicTextEffect) {
      this(str, color2, (Boolean) null, (Boolean) null, (ClickEvent) null, (HoverEvent) null, (String) null, dynamicTextEffect, 124, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
