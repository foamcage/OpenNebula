package zip.nebula.client.util.text;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.FormattedCharSink;
import zip.nebula.client.feature.visuals.NickProtectFormatter;
import zip.nebula.client.ui.text.DynamicTextEffect;
import zip.nebula.client.util.player.MinecraftAccessor;
public final class RichFormattedCharSequence implements FormattedCharSequence {
   public final int[] countArray;
   public final Style[] textStyleArray;
   public final DynamicTextEffect[] clientInterfaceArray;
   public final NickProtectFormatter.LabelHolder[] nestedStateArray;
   public final int count;
   public final boolean enabled;
   public final boolean primaryEnabled;
   public final int primaryCount;
   public volatile FormattedText cachedFormattedText;

   public final int resolveCount(int idx) {
      return this.countArray[idx];
   }

   public final FormattedText getCachedFormattedText() {
      FormattedText cachedFormattedText2 = this.cachedFormattedText;
      if (this.cachedFormattedText == null) {
         List listBuilder = CollectionsKt.createListBuilder();
         List list = listBuilder;
         StringBuilder sb = new StringBuilder();
         int idx = 0;

         while (idx < this.count) {
            Style style = this.resolveTextStyle(idx);
            int index = idx;

            while (
               index < this.count
                  && Objects.equals(this.textStyleArray[index], style)
                  && Objects.equals(this.clientInterfaceArray[index], this.clientInterfaceArray[idx])
                  && this.nestedStateArray[index] == this.nestedStateArray[idx]
            ) {
               sb.appendCodePoint(this.countArray[index++]);
            }

            list.add(FormattedText.of(sb.toString(), style));
            sb.setLength(0);
            idx = index;
         }

         FormattedText formattedText = FormattedText.composite(CollectionsKt.build(listBuilder));
         this.cachedFormattedText = formattedText;
         cachedFormattedText2 = formattedText;
      }

      return cachedFormattedText2;
   }

   public static final int[] accessCountArray(RichFormattedCharSequence richFormattedCharSequence) {
      return richFormattedCharSequence.countArray;
   }

   public final Style resolveTextStyle(int idx) {
      return this.textStyleArray[idx];
   }

   public final boolean isPrimaryEnabled() {
      return this.primaryEnabled;
   }

   public final String formatText() {
      int count2 = this.count;
      StringBuilder sb = new StringBuilder(count2);
      StringBuilder stringBuilder = sb;
      int idx = 0;

      for (int i = this.count; idx < i; idx++) {
         int index = this.countArray[idx];
         stringBuilder.append(Character.isBmpCodePoint(index) ? (char)index : '\ufffd');
      }

      return sb.toString();
   }

   public final NickProtectFormatter.LabelHolder resolveCountPrimary(int idx) {
      return this.nestedStateArray[idx];
   }

   public final int getCount() {
      return this.count;
   }

   public RichFormattedCharSequence(int[] countArray2, Style[] textStyleArray2, DynamicTextEffect[] clientInterfaceArray2, NickProtectFormatter.LabelHolder[] nestedStateArray2, int count2) {
      super();
      this.countArray = countArray2;
      this.textStyleArray = textStyleArray2;
      this.clientInterfaceArray = clientInterfaceArray2;
      this.nestedStateArray = nestedStateArray2;
      this.count = count2;
      DynamicTextEffect[] clientInterfaceArray3 = this.clientInterfaceArray;
      int idx = 0;
      int length = clientInterfaceArray3.length;

      boolean matched;
      matched = ((0) != 0);
      for (; idx < length; idx++) {

         DynamicTextEffect dynamicTextEffect = clientInterfaceArray3[idx];
         if (dynamicTextEffect != null) {
            matched = ((1) != 0);
            break;
         }

         }

      boolean matched2 = (boolean)matched;
      this.enabled = matched2;
      NickProtectFormatter.LabelHolder[] nestedStateArray3 = this.nestedStateArray;
      idx = 0;
      length = nestedStateArray3.length;

      matched = false;
      for (; idx < length; idx++) {

         NickProtectFormatter.LabelHolder labelHolder = nestedStateArray3[idx];
         if (labelHolder != null) {
            matched = true;
            break;
         }

         }

      matched2 = matched;
      this.primaryEnabled = matched2;
      length = 1;
      int index = 0;

      for (int i = this.count; index < i; index++) {
         length = 31 * length + this.countArray[index];
         matched = ((31 * length) != 0);
         TextColor color = this.textStyleArray[index].getColor();
         length = ((matched) ? 1 : 0) + (color != null ? color.getValue() : 0);
      }

      this.primaryCount = length;
   }

   public RichFormattedCharSequence(int[] idxs, Style[] styles, DynamicTextEffect[] dynamicTextEffects, NickProtectFormatter.LabelHolder[] labelHolders, int idx, DefaultConstructorMarker defaultMarker) {
      this(idxs, styles, dynamicTextEffects, labelHolders, idx);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (other instanceof RichFormattedCharSequence && this.count == ((RichFormattedCharSequence)other).count && this.primaryCount == ((RichFormattedCharSequence)other).primaryCount) {
         int idx = 0;

         for (int i = this.count; idx < i; idx++) {
            if (this.countArray[idx] != ((RichFormattedCharSequence)other).countArray[idx]
               || !Objects.equals(this.textStyleArray[idx], ((RichFormattedCharSequence)other).textStyleArray[idx])
               || !Objects.equals(this.clientInterfaceArray[idx], ((RichFormattedCharSequence)other).clientInterfaceArray[idx])
               || this.nestedStateArray[idx] != ((RichFormattedCharSequence)other).nestedStateArray[idx]) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   @Override
   public int hashCode() {
      return this.primaryCount;
   }

   @Override
   public boolean accept(FormattedCharSink formattedCharSink) {
      int idx = 0;

      for (int i = this.count; idx < i; idx++) {
         if (!formattedCharSink.accept(idx, this.resolveTextStyle(idx), this.countArray[idx])) {
            return false;
         }
      }

      return true;
   }

   public final boolean isEnabled() {
      return this.enabled;
   }

   public static final class PreparedText implements FormattedCharSink {
      public int[] countArray;
      public Style[] textStyleArray;
      public DynamicTextEffect[] clientInterfaceArray;
      public NickProtectFormatter.LabelHolder[] nestedStateArray;
      public boolean enabled;
      public int count;

      public final RichFormattedCharSequence getState() {
         if (this.enabled) {
            String str = "A prepared text builder can only be built once";
            throw new IllegalStateException(str.toString());
         } else {
            this.processCount(this.count);
            this.enabled = true;
            return new RichFormattedCharSequence(this.countArray, this.textStyleArray, this.clientInterfaceArray, this.nestedStateArray, this.count, null);
         }
      }

      public final void processRichFormattedCharSequence(RichFormattedCharSequence richFormattedCharSequence, int idx, int index) {
         for (int i = idx; i < index; i++) {
            this.processTextStyle(richFormattedCharSequence.resolveTextStyle(i), RichFormattedCharSequence.accessCountArray(richFormattedCharSequence)[i]);
         }
      }

      public final int getCount() {
         return this.count;
      }

      public final void processTextStyle(Style style, int idx) {
         this.processCount(this.count + 1);
         this.countArray[this.count] = idx;
         this.textStyleArray[this.count] = style;
         this.clientInterfaceArray[this.count] = DynamicTextStyleHelper.getDynamicTextEffect(style);
         this.nestedStateArray[this.count] = DynamicTextStyleHelper.getNickMark(style);
         int index = this.count++;
      }

      public static void invokeWithDefaults(RichFormattedCharSequence.PreparedText preparedText, RichFormattedCharSequence richFormattedCharSequence, int idx, int index, int offset, Object obj) {
         if ((offset & 2) != 0) {
            idx = 0;
         }

         if ((offset & 4) != 0) {
            index = richFormattedCharSequence.getCount();
         }

         preparedText.processRichFormattedCharSequence(richFormattedCharSequence, idx, index);
      }

      @Override
      public boolean accept(int idx, Style style, int index) {
         this.processTextStyle(style, index);
         return true;
      }

      public final void processText(String str, Style style) {
         int idx = 0;

         while (idx < str.length()) {
            int index = str.codePointAt(idx);
            this.processTextStyle(style, index);
            idx += Character.charCount(index);
         }
      }

      private void processCount(int idx) {
         if (this.enabled) {
            String str = "A prepared text builder cannot be modified after build()";
            throw new IllegalStateException(str.toString());
         } else {
            int[] countArray2 = this.countArray;
            if (countArray2 == null) {
               int index = Math.max(32, idx);
               this.countArray = new int[index];
               this.textStyleArray = new Style[index];
               this.clientInterfaceArray = new DynamicTextEffect[index];
               this.nestedStateArray = new NickProtectFormatter.LabelHolder[index];
            } else if (idx > countArray2.length) {
               int index2 = Math.max(idx, countArray2.length * 2);
               this.countArray = Arrays.copyOf(countArray2, index2);
               this.textStyleArray = (Style[])Arrays.copyOf((Object[])this.textStyleArray, index2);
               this.clientInterfaceArray = (DynamicTextEffect[])Arrays.copyOf((Object[])this.clientInterfaceArray, index2);
               this.nestedStateArray = (NickProtectFormatter.LabelHolder[])Arrays.copyOf((Object[])this.nestedStateArray, index2);
            }
         }
      }
   }
}
