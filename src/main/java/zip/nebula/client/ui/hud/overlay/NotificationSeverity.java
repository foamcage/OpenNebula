package zip.nebula.client.ui.hud.overlay;

import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

import zip.nebula.client.ui.compose.facade.ComposeGraphics;
public enum NotificationSeverity {
   INFO(null),
   SUCCESS(ComposeGraphics.colorBox(ColorKt.Color(4279286145L))),
   WARNING(ComposeGraphics.colorBox(ColorKt.Color(4294286859L))),
   ERROR(ComposeGraphics.colorBox(ColorKt.Color(4293870660L)));

   public final Color tintColor;
   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   private NotificationSeverity(Color tintColor2) {
      this.tintColor = tintColor2;
   }

   public final Color getTintColor() {
      return this.tintColor;
   }

}
