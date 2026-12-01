package zip.nebula.client.ui.font;

import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.FormattedCharSink;
import zip.nebula.client.ui.text.DynamicTextContext;
import zip.nebula.client.util.text.DynamicTextStyleHelper;
import zip.nebula.client.util.text.RichFormattedCharSequence;

public final class AnimatedTextStyleWrapper {
   public static final AnimatedTextStyleWrapper INSTANCE = new AnimatedTextStyleWrapper();

   public final FormattedCharSequence wrapIfAnimated(FormattedCharSequence formattedCharSequence) {
      if (formattedCharSequence instanceof AnimatedTextStyleWrapper.AnimatedSequence) {
         return formattedCharSequence;
      } else {
         return formattedCharSequence instanceof RichFormattedCharSequence && !((RichFormattedCharSequence)formattedCharSequence).isEnabled() ? formattedCharSequence : new AnimatedTextStyleWrapper.AnimatedSequence(formattedCharSequence);
      }
   }

   public static final class AnimatedCharSink implements FormattedCharSink {
      public final FormattedCharSink delegate;
      public final long frameTimeMs;
      public DynamicTextContext animationContext;

      public AnimatedCharSink(FormattedCharSink delegate2, long frameTimeMs2) {
         this.delegate = delegate2;
         this.frameTimeMs = frameTimeMs2;
      }

      @Override
      public boolean accept(int idx, Style style, int index) {
         Style style2;
         if (DynamicTextStyleHelper.getDynamicTextEffect(style) == null) {
            style2 = style;
         } else {
            DynamicTextContext animationContext2 = this.animationContext;
            if (this.animationContext == null) {
               DynamicTextContext dynamicTextContext = new DynamicTextContext(this.frameTimeMs);
               this.animationContext = dynamicTextContext;
               animationContext2 = dynamicTextContext;
            }

            DynamicTextContext dynamicTextContext2 = animationContext2;
            style2 = DynamicTextStyleHelper.resolveDynamicStyle(style, dynamicTextContext2);
         }

         Style style3 = style2;
         return this.delegate.accept(idx, style3, index);
      }
   }

   public static final class AnimatedSequence implements FormattedCharSequence {
      public final FormattedCharSequence delegate;

      public AnimatedSequence(FormattedCharSequence delegate2) {
         this.delegate = delegate2;
      }

      @Override
      public boolean accept(FormattedCharSink formattedCharSink) {
         return this.delegate.accept(new AnimatedTextStyleWrapper.AnimatedCharSink(formattedCharSink, System.currentTimeMillis()));
      }
   }
}
