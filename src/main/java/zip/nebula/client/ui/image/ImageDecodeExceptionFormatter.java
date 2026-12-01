package zip.nebula.client.ui.image;

import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.StringsKt;

public final class ImageDecodeExceptionFormatter {
   public static final String resolveLabelForThrowable(Throwable ex, String str) {
      String message = ex.getMessage();
      if (message != null) {
         Sequence sequence = StringsKt.lineSequence(message);
         if (sequence != null) {
            String text = (String)SequencesKt.firstOrNull(sequence);
            if (text != null) {
               String text2 = StringsKt.trim(text).toString();
               if (text2 != null) {
                  String text3 = text2.length() > 0 ? text2 : null;
                  if (text3 != null) {
                     String text4 = StringsKt.take(text3, 300);
                     if (text4 != null) {
                        return text4;
                     }
                  }
               }
            }
         }
      }

      return str;
   }

   public static String resolveLabelForThrowable(Throwable ex, String str, int idx, Object obj) {
      if ((idx & 1) != 0) {
         str = "Unsupported or corrupted image";
      }

      return resolveLabelForThrowable(ex, str);
   }
}
