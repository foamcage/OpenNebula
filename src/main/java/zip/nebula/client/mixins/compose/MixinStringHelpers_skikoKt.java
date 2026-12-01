package zip.nebula.client.mixins.compose;

import com.ibm.icu.lang.UCharacter;
import com.ibm.icu.text.BreakIterator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   targets = {"androidx.compose.foundation.text.StringHelpers_skikoKt"},
   remap = false
)
public class MixinStringHelpers_skikoKt {
   @Unique
   private static final int count = 65039;

   @Inject(
      method = {"findPrecedingBreak(Ljava/lang/String;I)I"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 1
   )
   private static void processText(String str, int idx, CallbackInfoReturnable callbackInfoReturnable) {
      BreakIterator characterInstance = BreakIterator.getCharacterInstance();
      characterInstance.setText(str);
      callbackInfoReturnable.setReturnValue(characterInstance.preceding(Math.clamp((long)idx, 0, str.length())));
   }

   @Inject(
      method = {"findFollowingBreak(Ljava/lang/String;I)I"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 1
   )
   private static void processTextPrimary(String str, int idx, CallbackInfoReturnable callbackInfoReturnable) {
      BreakIterator characterInstance = BreakIterator.getCharacterInstance();
      characterInstance.setText(str);
      callbackInfoReturnable.setReturnValue(characterInstance.following(Math.clamp((long)idx, 0, str.length())));
   }

   @Inject(
      method = {"canBeEmojiOrPictographic(Ljava/lang/String;)Z"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 1
   )
   private static void processText(String str, CallbackInfoReturnable callbackInfoReturnable) {
      int idx = 0;

      while (idx < str.length()) {
         int index = str.codePointAt(idx);
         if (UCharacter.hasBinaryProperty(index, 58) || UCharacter.hasBinaryProperty(index, 64) || index == 65039) {
            callbackInfoReturnable.setReturnValue(true);
            return;
         }

         idx += Character.charCount(index);
      }

      callbackInfoReturnable.setReturnValue(false);
   }

   @Inject(
      method = {"findNextNonWhitespaceSymbolsSubsequenceStartOffset(ILjava/lang/String;)I"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 1
   )
   private static void processCount(int idx, String str, CallbackInfoReturnable callbackInfoReturnable) {
      BreakIterator characterInstance = BreakIterator.getCharacterInstance();
      characterInstance.setText(str);
      int index = characterInstance.next();

      while (index != -1 && index < idx) {
         index = characterInstance.next();
      }

      if (index == -1) {
         callbackInfoReturnable.setReturnValue(str.length());
      } else {
         int index2 = index;

         for (int i = characterInstance.next(); i != -1 && i < str.length(); i = characterInstance.next()) {
            if (isCount(str.codePointAt(index2)) && !isCount(str.codePointAt(i))) {
               callbackInfoReturnable.setReturnValue(i);
               return;
            }

            index2 = i;
         }

         callbackInfoReturnable.setReturnValue(index2);
      }
   }

   @Inject(
      method = {"midpointPositionWithUnicodeSymbols(Ljava/lang/String;)I"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 1
   )
   private static void processTextPrimary(String str, CallbackInfoReturnable callbackInfoReturnable) {
      int idx = str.codePointCount(0, str.length());
      BreakIterator characterInstance = BreakIterator.getCharacterInstance();
      characterInstance.setText(str);
      int index = 0;

      for (int i = 0; i <= idx / 2; i++) {
         int index2 = characterInstance.next();
         if (index2 == -1) {
            break;
         }

         index = index2;
      }

      callbackInfoReturnable.setReturnValue(index);
   }

   @Unique
   private static boolean isCount(int idx) {
      return Character.charCount(idx) == 1 && (Character.isWhitespace((char)idx) || Character.isSpaceChar((char)idx));
   }
}
