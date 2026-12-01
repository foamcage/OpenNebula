package zip.nebula.client.util.text;
import java.util.Objects;
import kotlin.text.MatchResult;
public final class InlineMatch {
   public final MarkdownSpanStyle kind;
   public final MatchResult match;

   public InlineMatch(MarkdownSpanStyle kind2, MatchResult match2) {
      this.kind = kind2;
      this.match = match2;
   }

   public final MarkdownSpanStyle getKind() {
      return this.kind;
   }

   public final MatchResult getMatch() {
      return this.match;
   }

   @Override
   public String toString() {
      return "InlineMatch(kind=" + this.kind + ", match=" + this.match + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.kind.hashCode();
      return idx * 31 + this.match.hashCode();
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof InlineMatch)) {
         return false;
      } else {
         InlineMatch inlineMatch = (InlineMatch)other;
         return !(this.kind != inlineMatch.kind) && (Objects.equals(this.match, inlineMatch.match));
      }
   }
}
